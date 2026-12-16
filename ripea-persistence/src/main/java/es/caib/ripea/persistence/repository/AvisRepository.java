package es.caib.ripea.persistence.repository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.AvisEntity;

@Component
public interface AvisRepository extends JpaRepository<AvisEntity, Long> {

	/*
	 * Vigència d'un avís: es compara per DIES SENCERS, amb un interval semiobert [avui 00:00, demà 00:00).
	 *
	 * Les dates d'inici i final són dates "de calendari", però es desen en una columna TIMESTAMP i l'hora amb què
	 * queden depèn del canal (el front REACT envia la mitjanit UTC, que a la península és la 01:00 o les 02:00),
	 * del driver JDBC i de la zona horària de la JVM. Per això no es compara "dataInici <= avui 00:00": un avís
	 * que comença avui i s'ha desat amb qualsevol hora posterior a les 00:00 no es mostrava fins l'endemà
	 * (passava a DEV el 16/12/2026). Amb "dataInici < demà 00:00" i "dataFinal >= avui 00:00" n'hi ha prou que
	 * la data desada caigui dins el dia correcte, sigui quina sigui l'hora.
	 *
	 * Els límits del dia es calculen a la zona horària de la JVM (classe Dia). Les consultes amb paràmetres de
	 * data no s'han de cridar directament: feu servir els mètodes default sense data.
	 */

	@Query(	"from " +
			"    AvisEntity a " +
			"where " +
			"    a.actiu = true " +
			"and (a.entitatId is null or a.entitatId = :entitatId) " +
			"and a.dataInici < :diaSeguent " +
			"and (a.dataFinal >= :diaActual or a.dataFinal is null)")
	List<AvisEntity> findActiveAdmin(@Param("diaActual") Date diaActual, @Param("diaSeguent") Date diaSeguent, @Param("entitatId") Long entitatId);

	@Query(	"from " +
			"    AvisEntity a " +
			"where " +
			"    a.actiu = true " +
			"and a.avisAdministrador = false " +
			"and a.dataInici < :diaSeguent " +
			"and (a.dataFinal >= :diaActual or a.dataFinal is null)")
	List<AvisEntity> findActive(@Param("diaActual") Date diaActual, @Param("diaSeguent") Date diaSeguent);

	@Query("from AvisEntity a where a.actiu = true " +
			"and a.entitatId is null " +
			"and a.dataInici < :diaSeguent " +
			"and (a.dataFinal >= :diaActual or a.dataFinal is null)")
	List<AvisEntity> findActiveGlobal(@Param("diaActual") Date diaActual, @Param("diaSeguent") Date diaSeguent);

	// Avisos globals O d'una entitat específica
	@Query("from AvisEntity a where a.actiu = true " +
			"and (a.entitatId is null or a.entitatId = :entitatId) " +
			"and a.dataInici < :diaSeguent " +
			"and (a.dataFinal >= :diaActual or a.dataFinal is null)")
	List<AvisEntity> findActivePerEntitat(@Param("diaActual") Date diaActual, @Param("diaSeguent") Date diaSeguent, @Param("entitatId") Long entitatId);

	@Query(	"from AvisEntity a where a.actiu = true " +
			"and a.dataInici < :diaSeguent " +
			"and (a.dataFinal >= :diaActual or a.dataFinal is null)")
	List<AvisEntity> findAllActives(@Param("diaActual") Date diaActual, @Param("diaSeguent") Date diaSeguent);

	/** Avisos vigents avui (no d'administrador). */
	default List<AvisEntity> findActive() {
		Dia avui = Dia.avui();
		return findActive(avui.inici, avui.seguent);
	}

	/** Avisos vigents avui, globals o de l'entitat indicada (inclosos els d'administrador). */
	default List<AvisEntity> findActiveAdmin(Long entitatId) {
		Dia avui = Dia.avui();
		return findActiveAdmin(avui.inici, avui.seguent, entitatId);
	}

	/** Avisos globals (sense entitat) vigents avui. */
	default List<AvisEntity> findActiveGlobal() {
		Dia avui = Dia.avui();
		return findActiveGlobal(avui.inici, avui.seguent);
	}

	/** Avisos vigents avui, globals o de l'entitat indicada. */
	default List<AvisEntity> findActivePerEntitat(Long entitatId) {
		Dia avui = Dia.avui();
		return findActivePerEntitat(avui.inici, avui.seguent, entitatId);
	}

	/** Tots els avisos actius vigents avui. */
	default List<AvisEntity> findAllActives() {
		Dia avui = Dia.avui();
		return findAllActives(avui.inici, avui.seguent);
	}

	/**
	 * Límits d'un dia a la zona horària de la JVM: inici (00:00, inclòs) i inici del dia següent (exclòs).
	 * Es calculen a partir d'un sol LocalDate perquè els dos límits siguin del mateix dia encara que la
	 * crida coincideixi amb la mitjanit. És una classe niuada (i no un mètode static del repositori) perquè
	 * Spring Data no la consideri candidata a mètode de consulta.
	 */
	final class Dia {
		final Date inici;
		final Date seguent;

		private Dia(LocalDate dia) {
			ZoneId zona = ZoneId.systemDefault();
			this.inici = Date.from(dia.atStartOfDay(zona).toInstant());
			this.seguent = Date.from(dia.plusDays(1).atStartOfDay(zona).toInstant());
		}

		static Dia avui() {
			return new Dia(LocalDate.now());
		}
	}

	List<AvisEntity> findByEntitatIdAndAssumpte(Long entitatId, String assumpte);
	
	@Modifying
 	@Query(value = "UPDATE IPA_AVIS " +
 			"SET CREATEDBY_CODI = CASE WHEN CREATEDBY_CODI = :codiAntic THEN :codiNou ELSE CREATEDBY_CODI END, " +
 			"    LASTMODIFIEDBY_CODI = CASE WHEN LASTMODIFIEDBY_CODI = :codiAntic THEN :codiNou ELSE LASTMODIFIEDBY_CODI END " +
 			"WHERE CREATEDBY_CODI = :codiAntic OR LASTMODIFIEDBY_CODI = :codiAntic",
 			nativeQuery = true)
	public int updateUsuariAuditoria(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}