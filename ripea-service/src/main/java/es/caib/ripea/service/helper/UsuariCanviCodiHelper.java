package es.caib.ripea.service.helper;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.acls.model.AclCache;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.ExecucioMassivaRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.service.intf.dto.ExecucioMassivaProcesEstatDto;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.utils.Utils;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Bloqueig dels dos usuaris d'un canvi de codi (AplicacioServiceImpl.updateUsuariCodi) mentre dura.
 *
 * El bloqueig es desa a la fila de l'usuari antic (IPA_USUARI.CODI_NOU i DATA_CANVI_CODI) en una transacció
 * pròpia, abans del canvi, i bloqueja el codi antic i el nou:
 * <ul>
 * <li>Les peticions de la interfície (SessioHelper) i l'inici de sessió (processarAutenticacioUsuari) el comproven
 * contra els codis bloquejats en memòria, sense accedir a la BD. <b>Només val amb un sol node</b>: amb més d'un,
 * els altres nodes no veurien el bloqueig.</li>
 * <li>La cua d'execucions massives ajorna les dels dos usuaris, segons la BD
 * (ExecucioMassivaRepository.CONDICIO_PROCESSABLE). Com que el canvi actualitza CREATEDBY, després s'executen amb
 * el codi nou.</li>
 * </ul>
 * El canvi espera {@link #MARGE_MS} abans de començar. Quan es confirma, s'esborra la fila de l'antic i, amb ella,
 * el bloqueig, i l'usuari nou queda amb CODI_ANTIC i DATA_CANVI_CODI. Si falla, el bloqueig es desfà en una
 * transacció pròpia; si el servidor cau a mitges, el de la BD caduca sol als {@link #CADUCITAT_MS} (el de memòria
 * es perd amb el reinici).
 */
@Component
public class UsuariCanviCodiHelper {

	/** Espera entre bloquejar i fer el canvi, perquè acabin les peticions dels dos usuaris que ja estaven en curs. */
	public static final long MARGE_MS = 15 * 1000L;
	/** Timeout (en segons) de la transacció del canvi. */
	public static final int TIMEOUT_CANVI_S = 1200;
	/** Caducitat del bloqueig de la BD si el servidor cau a mitges. Ha de ser més gran que {@link #MARGE_MS} més
	 * {@link #TIMEOUT_CANVI_S}: el bloqueig no pot caducar mentre el canvi encara es pot confirmar. */
	public static final long CADUCITAT_MS = 30 * 60 * 1000L;

	@Autowired private UsuariRepository usuariRepository;
	@Autowired private ExecucioMassivaRepository execucioMassivaRepository;
	@Autowired private MessageHelper messageHelper;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private AclCache aclCache;

	/** Codis bloquejats per un canvi en curs, antics i nous. */
	private final Set<String> codisBloquejats = ConcurrentHashMap.newKeySet();

	/** Límit de caducitat: els bloquejos iniciats abans d'aquesta data ja no compten. */
	public static Date getLimitCaducitat(Date ara) {
		return new Date(ara.getTime() - CADUCITAT_MS);
	}

	/**
	 * Bloqueja els dos codis a la BD en una transacció pròpia: quan torna, el bloqueig ja està confirmat. Comprova
	 * que l'usuari antic existeixi, que cap dels dos codis tingui un altre canvi en curs i que no tinguin execucions
	 * massives en curs. La fila de l'antic queda bloquejada mentre es fa, perquè dos canvis del mateix usuari
	 * no puguin començar alhora. Després cal {@link #activarBloqueig}.
	 */
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public Bloqueig bloquejar(String codiAntic, String codiNou) {
		UsuariEntity usuariAntic = usuariRepository.findByCodiPerActualitzar(codiAntic);
		if (usuariAntic == null) {
			throw new ValidationException(messageHelper.getMessage("usuari.antic.not.found"));
		}
		Date ara = new Date();
		if (usuariRepository.countCanvisCodiEnCurs(Arrays.asList(codiAntic, codiNou), getLimitCaducitat(ara)) > 0) {
			throw new ValidationException(messageHelper.getMessage("usuari.canvi.codi.en.curs"));
		}
		comprovarExecucionsMassivesEnCurs(codiAntic, codiNou);
		// DATA_CANVI_CODI només és una dada d'historial si l'usuari va rebre el codi d'un canvi anterior
		Date dataAnterior = usuariAntic.getCodiAntic() != null ? usuariAntic.getDataCanviCodi() : null;
		usuariRepository.bloquejarCanviCodi(codiAntic, codiNou, ara);
		return new Bloqueig(codiAntic, codiNou, ara, dataAnterior);
	}

	/** Bloqueja els dos codis per a les peticions, un cop confirmat el bloqueig a la BD. */
	public void activarBloqueig(Bloqueig bloqueig) {
		codisBloquejats.add(bloqueig.getCodiAntic());
		codisBloquejats.add(bloqueig.getCodiNou());
	}

	/** Desbloqueja els dos codis per a les peticions, quan el canvi ha acabat (bé o malament). */
	public void desactivarBloqueig(Bloqueig bloqueig) {
		codisBloquejats.remove(bloqueig.getCodiAntic());
		codisBloquejats.remove(bloqueig.getCodiNou());
	}

	/**
	 * Comprovacions al principi de la transacció del canvi: que el bloqueig encara sigui el nostre i no hagi
	 * caducat, que no hi hagi cap altre canvi en curs amb algun dels dos codis i que, durant el marge, la cua no
	 * hagi agafat una execució massiva seva.
	 */
	public void comprovarAbansDelCanvi(Bloqueig bloqueig) {
		Date limitCaducitat = getLimitCaducitat(new Date());
		UsuariEntity usuariAntic = usuariRepository.findByCodiPerActualitzar(bloqueig.getCodiAntic());
		if (usuariAntic == null
				|| !bloqueig.getCodiNou().equals(usuariAntic.getCodiNou())
				|| usuariAntic.getDataCanviCodi() == null
				|| !usuariAntic.getDataCanviCodi().after(limitCaducitat)) {
			throw new ValidationException(messageHelper.getMessage("usuari.canvi.codi.bloqueig.perdut"));
		}
		if (usuariRepository.countAltresCanvisCodiEnCurs(bloqueig.getCodiAntic(), bloqueig.getCodiNou(), limitCaducitat) > 0) {
			throw new ValidationException(messageHelper.getMessage("usuari.canvi.codi.en.curs"));
		}
		comprovarExecucionsMassivesEnCurs(bloqueig.getCodiAntic(), bloqueig.getCodiNou());
	}

	/** Al final de la transacció del canvi: deixa constància a l'usuari nou del codi antic i de la data. */
	public void registrarCanviFet(Bloqueig bloqueig) {
		usuariRepository.registrarCanviCodi(bloqueig.getCodiAntic(), bloqueig.getCodiNou(), bloqueig.getInici());
	}

	/** Desfà a la BD, en una transacció pròpia, el bloqueig d'un canvi que no s'ha fet. */
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void desbloquejar(Bloqueig bloqueig) {
		if (bloqueig.getDataAnterior() != null) {
			usuariRepository.desbloquejarCanviCodi(bloqueig.getCodiAntic(), bloqueig.getCodiNou(), bloqueig.getDataAnterior());
		} else {
			usuariRepository.desbloquejarCanviCodiSenseData(bloqueig.getCodiAntic(), bloqueig.getCodiNou());
		}
	}

	/** Si el codi té un canvi en curs, com a antic o com a nou. Es consulta a cada petició: no accedeix a la BD. */
	public boolean isCodiBloquejat(String codi) {
		String codiNormalitzat = Utils.normalitzarCodiUsuari(codi);
		return codiNormalitzat != null && codisBloquejats.contains(codiNormalitzat);
	}

	/** Esborra, després del commit del canvi, les caches que depenen dels dos codis i les d'ACL. */
	public void netejarCachesCanviFet(Bloqueig bloqueig) {
		cacheHelper.evictCachesUsuari(bloqueig.getCodiAntic());
		cacheHelper.evictCachesUsuari(bloqueig.getCodiNou());
		cacheHelper.evictAllReadAclById();
		aclCache.clearCache();
	}

	private void comprovarExecucionsMassivesEnCurs(String codiAntic, String codiNou) {
		List<Long> ids = execucioMassivaRepository.findIdsEnCursByCreatedBy(
				Arrays.asList(codiAntic, codiNou),
				ExecucioMassivaProcesEstatDto.EN_CURS);
		if (!ids.isEmpty()) {
			throw new ValidationException(messageHelper.getMessage(
					"usuari.canvi.codi.massiva.en.curs",
					new Object[] {StringUtils.join(ids, ", ")}));
		}
	}

	@Getter
	@AllArgsConstructor
	public static class Bloqueig {
		private final String codiAntic;
		private final String codiNou;
		/** Inici del canvi: DATA_CANVI_CODI de l'usuari antic mentre dura i de l'usuari nou quan s'ha fet. */
		private final Date inici;
		/** DATA_CANVI_CODI que tenia l'usuari antic, per tornar-la a posar si el canvi no es fa. */
		private final Date dataAnterior;
	}

}
