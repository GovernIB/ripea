package es.caib.ripea.service.helper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import es.caib.pinbal.client.recobriment.v2.Titular.DocumentTipus;
import es.caib.pinbal.client.serveis.ServeiBasic;
import es.caib.ripea.service.intf.dto.PinbalServeiDocPermesEnumDto;

/**
 * Funcions sense estat per donar d'alta serveis de PINBAL a RIPEA i per mantenir-ne els tipus de document permesos,
 * a partir dels serveis de l'API v2 de recobriment (getServeis).
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
public final class PinbalServeiUtils {

	/** Longitud màxima del nom del servei a RIPEA (columna NOM de IPA_PINBAL_SERVEI). */
	public static final int NOM_MAX_LENGTH = 256;

	private PinbalServeiUtils() {
	}

	/**
	 * Serveis actius de PINBAL que encara no estan donats d'alta a RIPEA. La comparació de codis no distingeix
	 * majúscules ni espais. Si PINBAL torna un codi repetit (la seva BD no ho impedeix), només s'ofereix el primer
	 * servei actiu amb aquest codi.
	 *
	 * @return els serveis nous, ordenats per codi.
	 */
	public static List<ServeiBasic> filtrarServeisNous(List<ServeiBasic> serveisPinbal, Collection<String> codisRipea) {
		List<ServeiBasic> resultat = new ArrayList<>();
		if (serveisPinbal == null) {
			return resultat;
		}
		// Codis que no s'han d'oferir: els de RIPEA i, a mesura que s'afegeixen, els ja oferits.
		Set<String> codisExclosos = new HashSet<>();
		if (codisRipea != null) {
			codisRipea.stream()
					.map(PinbalServeiUtils::normalitzar)
					.filter(Objects::nonNull)
					.forEach(codisExclosos::add);
		}
		for (ServeiBasic servei: serveisPinbal) {
			String codi = servei != null ? normalitzar(servei.getCodi()) : null;
			if (codi != null && Boolean.TRUE.equals(servei.getActiu()) && codisExclosos.add(codi)) {
				resultat.add(servei);
			}
		}
		resultat.sort(Comparator.comparing(ServeiBasic::getCodi));
		return resultat;
	}

	/**
	 * Converteix els tipus de document permesos de PINBAL als de RIPEA. Els que RIPEA no contempla (CSV,
	 * NumeroIdentificacion i Otros) s'ignoren. Una llista buida a RIPEA vol dir que el servei no restringeix el
	 * tipus de document del titular.
	 */
	public static List<PinbalServeiDocPermesEnumDto> toDocsPermesos(List<DocumentTipus> tipusPinbal) {
		List<PinbalServeiDocPermesEnumDto> resultat = new ArrayList<>();
		if (tipusPinbal == null) {
			return resultat;
		}
		for (DocumentTipus tipus : tipusPinbal) {
			PinbalServeiDocPermesEnumDto docPermes = toDocPermes(tipus);
			if (docPermes != null && !resultat.contains(docPermes)) {
				resultat.add(docPermes);
			}
		}
		return resultat;
	}

	/**
	 * Tipus de document permesos que canvien als serveis de RIPEA perquè siguin els de PINBAL (getServeis amb
	 * ambPermisos=true). Els serveis es busquen pel codi, sense distingir majúscules ni espais. No canvien:
	 * <ul>
	 * <li>Els serveis que PINBAL no torna.</li>
	 * <li>Els serveis pels quals PINBAL no torna cap tipus permès dels que RIPEA contempla: probablement no estan
	 * configurats a PINBAL i, a RIPEA, cap tipus permès vol dir que el servei no restringeix el titular.</li>
	 * <li>Els serveis que ja tenen els mateixos tipus, en qualsevol ordre.</li>
	 * </ul>
	 *
	 * @param docsPermesosRipea
	 *            tipus permesos actuals de cada servei de RIPEA, pel codi del servei a RIPEA.
	 * @param serveisPinbal
	 *            serveis de PINBAL amb els seus tipus de document permesos.
	 * @return els tipus permesos nous dels serveis que canvien, pel codi del servei a RIPEA i ordenats per codi.
	 */
	public static Map<String, List<PinbalServeiDocPermesEnumDto>> canvisDocsPermesos(
			Map<String, List<PinbalServeiDocPermesEnumDto>> docsPermesosRipea,
			List<ServeiBasic> serveisPinbal) {
		Map<String, List<PinbalServeiDocPermesEnumDto>> resultat = new TreeMap<>();
		if (docsPermesosRipea == null || serveisPinbal == null) {
			return resultat;
		}
		Map<String, ServeiBasic> serveisPinbalPerCodi = new HashMap<>();
		for (ServeiBasic servei: serveisPinbal) {
			String codi = servei != null ? normalitzar(servei.getCodi()) : null;
			if (codi != null) {
				serveisPinbalPerCodi.putIfAbsent(codi, servei);
			}
		}
		docsPermesosRipea.forEach((codiRipea, docsActuals) -> {
			ServeiBasic serveiPinbal = serveisPinbalPerCodi.get(normalitzar(codiRipea));
			if (serveiPinbal == null) {
				return;
			}
			List<PinbalServeiDocPermesEnumDto> docsPinbal = toDocsPermesos(serveiPinbal.getDocumentsTipusPermesos());
			if (docsPinbal.isEmpty()) {
				return;
			}
			Set<PinbalServeiDocPermesEnumDto> actuals = docsActuals != null && !docsActuals.isEmpty()
					? EnumSet.copyOf(docsActuals)
					: EnumSet.noneOf(PinbalServeiDocPermesEnumDto.class);
			if (!actuals.equals(EnumSet.copyOf(docsPinbal))) {
				resultat.put(codiRipea, docsPinbal);
			}
		});
		return resultat;
	}

	/** Descripció del servei a PINBAL retallada a la longitud del nom a RIPEA. */
	public static String retallarNom(String descripcio) {
		if (descripcio == null) {
			return null;
		}
		String nom = descripcio.trim();
		return nom.length() > NOM_MAX_LENGTH ? nom.substring(0, NOM_MAX_LENGTH) : nom;
	}

	private static PinbalServeiDocPermesEnumDto toDocPermes(DocumentTipus tipus) {
		if (tipus == null) {
			return null;
		}
		switch (tipus) {
			case DNI: return PinbalServeiDocPermesEnumDto.DNI;
			case NIF: return PinbalServeiDocPermesEnumDto.NIF;
			case CIF: return PinbalServeiDocPermesEnumDto.CIF;
			case NIE: return PinbalServeiDocPermesEnumDto.NIE;
			case Pasaporte: return PinbalServeiDocPermesEnumDto.PASSAPORT;
			default: return null;
		}
	}

	private static String normalitzar(String valor) {
		if (valor == null) {
			return null;
		}
		String normalitzat = valor.trim().toUpperCase(Locale.ROOT);
		return normalitzat.isEmpty() ? null : normalitzat;
	}

}
