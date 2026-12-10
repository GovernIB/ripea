package es.caib.ripea.service.helper;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.persistence.entity.resourceentity.IntegracioResourceEntity;
import es.caib.ripea.persistence.entity.resourcerepository.IntegracioResourceRepository;
import es.caib.ripea.service.intf.dto.IntegracioAccioDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioEstatEnumDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.ripea.service.intf.dto.IntegracioCodiEnum;
import es.caib.ripea.service.intf.dto.IntegracioDto;
import es.caib.ripea.service.intf.dto.IntegracioFiltreDto;
import es.caib.ripea.service.intf.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class IntegracioHelper {

	private final IntegracioResourceRepository integracioResourceRepository;
	private final CacheHelper cacheHelper;
	private final ConfigHelper configHelper;
	private final MessageHelper messageHelper;

	// Cal passar pel proxy perquè el guard de addAccioOk/addAccioError quedi FORA del límit
	// transaccional: l'error d'inserció es manifesta al commit, quan el mètode @Transactional
	// ja ha retornat i un try/catch intern ja no el veuria.
	@Lazy @Autowired private IntegracioHelper self;

	/** Longituds de les columnes de IPA_INTEGRACIO_ACCIO. Es retalla també per bytes: amb AL32UTF8 un VARCHAR2
	 *  no admet més de 4000 bytes i un missatge d'error massa llarg (p.ex. amb l'stacktrace d'un servei extern)
	 *  feia fallar l'insert (ORA-12899 / ORA-01461) i l'acció no quedava registrada al monitor. */
	private static final int LONGITUD_DESCRIPCIO = 1024;
	private static final int LONGITUD_ENDPOINT = 1024;
	private static final int LONGITUD_ERROR = 2000;
	private static final int MAX_BYTES_VARCHAR = 4000;

	public static final String INTCODI_USUARIS        = IntegracioCodiEnum.USUARIS.name();
	public static final String INTCODI_UNITATS        = IntegracioCodiEnum.ORGANISMES.name();
	public static final String INTCODI_CIUTADA        = IntegracioCodiEnum.CIUTADA.name();
	public static final String INTCODI_PFIRMA         = IntegracioCodiEnum.PORTAFIRMES.name();
	public static final String INTCODI_FIRMASIMPLE    = IntegracioCodiEnum.FIRMA_SIMPLE_WEB.name();
	public static final String INTCODI_ARXIU          = IntegracioCodiEnum.ARXIU.name();
	public static final String INTCODI_CONCSV         = IntegracioCodiEnum.CONCSV.name();
	public static final String INTCODI_PINBAL         = IntegracioCodiEnum.PINBAL.name();
	public static final String INTCODI_CONVERT        = IntegracioCodiEnum.CONVERSIO.name();
	public static final String INTCODI_CALLBACK       = IntegracioCodiEnum.CALLBACK.name();
	public static final String INTCODI_DADESEXT       = IntegracioCodiEnum.DADESEXT.name();
	public static final String INTCODI_VALIDASIG      = IntegracioCodiEnum.VALIDATE_SIGNATURE.name();
	public static final String INTCODI_FIRMAAGIL      = IntegracioCodiEnum.FIRMA_AGIL.name();
	public static final String INTCODI_NOTIFICACIO    = IntegracioCodiEnum.NOTIB.name();
	public static final String INTCODI_GESDOC         = IntegracioCodiEnum.GES_DOC.name();
	public static final String INTCODI_FIRMASERV      = IntegracioCodiEnum.FIRMA_SERVIDOR.name();
	public static final String INTCODI_VIAFIRMA       = IntegracioCodiEnum.FIRMA_VIAFIRMA.name();
	public static final String INTCODI_DIGITALITZACIO = IntegracioCodiEnum.DIGITALITZACIO.name();
	public static final String INTCODI_PROCEDIMENT    = IntegracioCodiEnum.GESCONADM.name();
	public static final String INTCODI_SUMMARIZE      = IntegracioCodiEnum.SUMMARIZE.name();
	public static final String INTCODI_DISTRIBUCIO    = IntegracioCodiEnum.DISTRIBUCIO.name();
	public static final String INTCODI_COMANDA        = IntegracioCodiEnum.COMANDA.name();
	public static final String INTCODI_REGISTRE       = IntegracioCodiEnum.REGISTRE.name();

	public List<IntegracioDto> findAll() {
		List<IntegracioDto> integracions = new ArrayList<IntegracioDto>();
		integracions.add(novaIntegracio(INTCODI_PFIRMA));
		integracions.add(novaIntegracio(INTCODI_FIRMASIMPLE));
		integracions.add(novaIntegracio(INTCODI_FIRMASERV));
		integracions.add(novaIntegracio(INTCODI_CALLBACK));
		integracions.add(novaIntegracio(INTCODI_ARXIU));
		integracions.add(novaIntegracio(INTCODI_CONCSV));
		integracions.add(novaIntegracio(INTCODI_GESDOC));
		integracions.add(novaIntegracio(INTCODI_PINBAL));
		integracions.add(novaIntegracio(INTCODI_DISTRIBUCIO));
		integracions.add(novaIntegracio(INTCODI_USUARIS));
		integracions.add(novaIntegracio(INTCODI_CONVERT));
		integracions.add(novaIntegracio(INTCODI_UNITATS));
		integracions.add(novaIntegracio(INTCODI_DADESEXT));
		integracions.add(novaIntegracio(INTCODI_NOTIFICACIO));
		integracions.add(novaIntegracio(INTCODI_VIAFIRMA));
		integracions.add(novaIntegracio(INTCODI_DIGITALITZACIO));
		integracions.add(novaIntegracio(INTCODI_VALIDASIG));
		integracions.add(novaIntegracio(INTCODI_PROCEDIMENT));
		integracions.add(novaIntegracio(INTCODI_COMANDA));
		integracions.add(novaIntegracio(INTCODI_FIRMAAGIL));
		integracions.add(novaIntegracio(INTCODI_REGISTRE));
		return integracions;
	}
	public List<IntegracioDto> findEstructure() {
		List<IntegracioDto> integracions = new ArrayList<IntegracioDto>();
		integracions.add(novaIntegracio("FIRMA", List.of(
            novaIntegracio(INTCODI_PFIRMA),
            novaIntegracio(INTCODI_FIRMASIMPLE),
            novaIntegracio(INTCODI_FIRMASERV),
            novaIntegracio(INTCODI_CALLBACK),
            novaIntegracio(INTCODI_VIAFIRMA),
            novaIntegracio(INTCODI_VALIDASIG),
            novaIntegracio(INTCODI_FIRMAAGIL)
        )));
		integracions.add(novaIntegracio(INTCODI_ARXIU));
		integracions.add(novaIntegracio(INTCODI_CONCSV));
		integracions.add(novaIntegracio(INTCODI_GESDOC));
		integracions.add(novaIntegracio(INTCODI_PINBAL));
		integracions.add(novaIntegracio(INTCODI_DISTRIBUCIO));
		integracions.add(novaIntegracio(INTCODI_USUARIS));
		integracions.add(novaIntegracio(INTCODI_CONVERT));
		integracions.add(novaIntegracio(INTCODI_UNITATS));
		integracions.add(novaIntegracio(INTCODI_DADESEXT));
		integracions.add(novaIntegracio(INTCODI_NOTIFICACIO));
		integracions.add(novaIntegracio(INTCODI_DIGITALITZACIO));
		integracions.add(novaIntegracio(INTCODI_PROCEDIMENT));
		integracions.add(novaIntegracio(INTCODI_COMANDA));
		integracions.add(novaIntegracio(INTCODI_REGISTRE));
		return integracions;
	}

	public List<IntegracioAccioDto> findAccionsByIntegracioCodi(String integracioCodi, IntegracioFiltreDto filtre) {
		IntegracioCodiEnum codi = toIntegracioCodi(integracioCodi);
		if (codi == null) {
			return new ArrayList<>();
		}
		List<IntegracioResourceEntity> entities = integracioResourceRepository.findByCodiOrderByDataDesc(codi);
		List<IntegracioAccioDto> result = new ArrayList<>();
		for (IntegracioResourceEntity entity : entities) {
			IntegracioAccioDto accio = toDto(entity);
			if (matchesFiltre(accio, filtre)) {
				result.add(accio);
			}
		}
		return result;
	}

	/**
	 * Darreres accions d'una integració, de la més recent a la més antiga. El límit s'aplica a la consulta: una
	 * integració pot tenir centenars de milers d'accions amb els seus CLOB, i qui la crida només en necessita unes
	 * poques (p.ex. /salut calcula l'estat de cada integració amb les 10 darreres). La consulta fa servir l'índex
	 * IPA_INTACC_CODI_DATA_I (Versio_1.0.8_DDL_11); sense aquest índex, cada consulta recorre tota la taula.
	 */
	public List<IntegracioAccioDto> findDarreresAccionsByIntegracioCodi(String integracioCodi, int numElements) {
		IntegracioCodiEnum codi = toIntegracioCodi(integracioCodi);
		if (codi == null || numElements <= 0) {
			return new ArrayList<>();
		}
		List<IntegracioResourceEntity> entities = integracioResourceRepository.findByCodiOrderByDataDesc(
				codi,
				PageRequest.of(0, numElements));
		List<IntegracioAccioDto> result = new ArrayList<>();
		for (IntegracioResourceEntity entity : entities) {
			result.add(toDto(entity));
		}
		return result;
	}

	private IntegracioCodiEnum toIntegracioCodi(String integracioCodi) {
		try {
			return IntegracioCodiEnum.valueOf(integracioCodi);
		} catch (IllegalArgumentException e) {
			log.warn("Codi d'integració desconegut: {}", integracioCodi);
			return null;
		}
	}

	/**
	 * Accions d'integració (crides als serveis externs) de cada fil, registrades al monitor o no. Només en
	 * compta la diferència: p.ex. el procés de justificants en segon pla no espera entre elements si l'anterior no ha
	 * cridat cap servei extern (veure IncorporacioDocumentsSegonPlaHelper). Les crides del PluginHelper es registren
	 * amb addAccioOk o addAccioError (comprovat per a les de l'Arxiu que fa aquest procés).
	 */
	private static final ThreadLocal<long[]> ACCIONS_FIL = ThreadLocal.withInitial(() -> new long[1]);

	/** Nombre d'accions d'integració fetes pel fil actual des que es va crear. */
	public static long getNumAccionsFil() {
		return ACCIONS_FIL.get()[0];
	}

	private static void comptarAccioFil() {
		ACCIONS_FIL.get()[0]++;
	}

	public void addAccioOk(
			String integracioCodi,
			String descripcio,
			String endpoint,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta) {
		comptarAccioFil();
		if (SenseMonitorsUtils.isActiu()) {
			return;
		}
		try {
			self.guardarAccioOk(integracioCodi, descripcio, endpoint, parametres, tipus, tempsResposta);
		} catch (Throwable th) {
			logErrorMonitor(integracioCodi, descripcio, th);
		}
	}

	public void addAccioError(
			String integracioCodi,
			String descripcio,
			String endpoint,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String errorDescripcio,
			Throwable throwable) {
		comptarAccioFil();
		if (SenseMonitorsUtils.isActiu()) {
			// Una línia sense stacktrace: deixa constància de l'error encara que el codi que l'ha provocat se
			// l'empassi, sense omplir el log en els processos massius
			log.warn("Error d'integració no registrat al monitor perquè l'acció s'executa sense monitors (integracioCodi={}, descripcio={}): {}",
					integracioCodi,
					descripcio,
					Utils.left(errorDescripcio, LONGITUD_ERROR));
			return;
		}
		try {
			self.guardarAccioError(integracioCodi, descripcio, endpoint, parametres, tipus, tempsResposta, errorDescripcio, throwable);
		} catch (Throwable th) {
			logErrorMonitor(integracioCodi, descripcio, th);
		}
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void guardarAccioOk(
			String integracioCodi,
			String descripcio,
			String endpoint,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta) {
		IntegracioResourceEntity entity = buildEntity(integracioCodi, descripcio, endpoint, parametres, tipus, tempsResposta, IntegracioAccioEstatEnumDto.OK);
		if (entity != null) {
			integracioResourceRepository.save(entity);
		}
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void guardarAccioError(
			String integracioCodi,
			String descripcio,
			String endpoint,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String errorDescripcio,
			Throwable throwable) {
		IntegracioResourceEntity entity = buildEntity(integracioCodi, descripcio, endpoint, parametres, tipus, tempsResposta, IntegracioAccioEstatEnumDto.ERROR);
		if (entity != null) {
			entity.setErrorDescripcio(Utils.leftBytes(errorDescripcio, LONGITUD_ERROR, MAX_BYTES_VARCHAR));
			if (throwable != null) {
				entity.setExcepcioMessage(Utils.leftBytes(ExceptionUtils.getMessage(throwable), LONGITUD_ERROR, MAX_BYTES_VARCHAR));
				entity.setExcepcioStacktrace(ExceptionUtils.getStackTrace(throwable));
			}
			integracioResourceRepository.save(entity);
		}
	}

	/**
	 * El registre al monitor d'integracions és informatiu: si falla (p.ex. ORA-01691 per manca
	 * d'espai al tablespace) no ha de tombar l'operació de negoci que l'ha provocat.
	 *
	 * Només es deixa constància al log de l'aplicació. No es fa servir ExcepcioLogHelper
	 * expressament: si no s'ha pogut inserir a IPA_INTEGRACIO_ACCIO, molt probablement
	 * tampoc es podria inserir a IPA_EXCEPCIO_LOG i l'error es tornaria a propagar.
	 */
	private void logErrorMonitor(String integracioCodi, String descripcio, Throwable th) {
		log.error("No s'ha pogut registrar l'acció al monitor d'integracions (integracioCodi={}, descripcio={})", integracioCodi, descripcio, th);
	}

	public IntegracioAccioDto findOne(Long id) {
		return integracioResourceRepository.findById(id).map(this::toDto).orElse(null);
	}

	/**
	 * Esborra les accions registrades fa més de {@code dies} dies. Els dies els decideix qui la crida: la tasca setmanal
	 * en segon pla els llegeix de la propietat es.caib.ripea.segonpla.monitor.integracions.dies (veure SchedulingConfig).
	 *
	 * @throws IllegalArgumentException si dies és inferior a 1 (no s'esborra res).
	 */
	@Transactional
	public int esborrarAccionsAntigues(int dies) {
		return integracioResourceRepository.deleteByDataBefore(DateHelper.dataLimitConservacio(dies));
	}

	private IntegracioResourceEntity buildEntity(
			String integracioCodi,
			String descripcio,
			String endpoint,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			IntegracioAccioEstatEnumDto estat) {
		IntegracioCodiEnum codi;
		try {
			codi = IntegracioCodiEnum.valueOf(integracioCodi);
		} catch (IllegalArgumentException e) {
			log.warn("Codi d'integració desconegut, no es guarda l'acció: {}", integracioCodi);
			return null;
		}
		if (cacheHelper.mostrarLogsIntegracio()) {
			log.info("Nova integracio en monitor: integracioCodi={}, descripcio={}", integracioCodi, descripcio);
		}
		IntegracioResourceEntity entity = new IntegracioResourceEntity();
		entity.setData(new Date());
		entity.setCodi(codi);
		entity.setDescripcio(Utils.leftBytes(descripcio, LONGITUD_DESCRIPCIO, MAX_BYTES_VARCHAR));
		entity.setEndpoint(Utils.leftBytes(endpoint, LONGITUD_ENDPOINT, MAX_BYTES_VARCHAR));
		entity.setParametres(afegirParametreUsuari(parametres));
		entity.setTipus(tipus);
		entity.setTempsResposta(tempsResposta);
		entity.setEstat(estat);
		entity.setEntitatCodi(configHelper.getEntitatActualCodi());
		return entity;
	}

	private boolean matchesFiltre(IntegracioAccioDto accio, IntegracioFiltreDto filtre) {
		if (filtre == null) return true;
		return (Utils.isEmpty(filtre.getEntitatCodi()) || Utils.containsIgnoreCase(accio.getEntitatCodi(), filtre.getEntitatCodi())) &&
			   (filtre.getDataInici() == null || !filtre.getDataInici().after(accio.getData())) &&
			   (filtre.getDataFi() == null || !DateHelper.toDateFinalDia(filtre.getDataFi()).before(accio.getData())) &&
			   (filtre.getTipus() == null || filtre.getTipus() == accio.getTipus()) &&
			   (Utils.isEmpty(filtre.getDescripcio()) || Utils.containsIgnoreCase(accio.getDescripcio(), filtre.getDescripcio())) &&
			   (filtre.getEstat() == null || filtre.getEstat() == accio.getEstat());
	}

	private IntegracioAccioDto toDto(IntegracioResourceEntity entity) {
		IntegracioAccioDto dto = new IntegracioAccioDto();
		dto.setId(entity.getId());
		dto.setData(entity.getData());
		dto.setDescripcio(entity.getDescripcio());
		dto.setEndpoint(entity.getEndpoint());
		dto.setParametres(entity.getParametres());
		dto.setTipus(entity.getTipus());
		dto.setTempsResposta(entity.getTempsResposta());
		dto.setEstat(entity.getEstat());
		dto.setEntitatCodi(entity.getEntitatCodi());
		dto.setErrorDescripcio(entity.getErrorDescripcio());
		dto.setExcepcioMessage(entity.getExcepcioMessage());
		dto.setExcepcioStacktrace(entity.getExcepcioStacktrace());
		if (entity.getCodi() != null) {
			dto.setIntegracio(novaIntegracio(entity.getCodi().name()));
		}
		return dto;
	}

	private Map<String, String> afegirParametreUsuari(Map<String, String> parametres) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null) {
			return parametres;
		}
		Map<String, String> result = parametres != null ? new HashMap<>(parametres) : new HashMap<>();
		result.put("usuari", auth.getName());
		return result;
	}

	public IntegracioDto novaIntegracio(String codi) {
		IntegracioDto integracio = new IntegracioDto();
		integracio.setCodi(codi);
		integracio.setNom(messageHelper.getMessage("sistema.extern.codi." + codi));
		return integracio;
	}

	public IntegracioDto novaIntegracio(String codi, List<IntegracioDto> subConjunt) {
		IntegracioDto integracio = new IntegracioDto();
		integracio.setCodi(codi);
		integracio.setNom(messageHelper.getMessage("sistema.extern.codi." + codi));
        integracio.setSubConjunt(subConjunt);
		return integracio;
	}
}
