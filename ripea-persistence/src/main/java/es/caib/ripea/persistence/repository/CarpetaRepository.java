package es.caib.ripea.persistence.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.CarpetaEntity;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;

@Component
public interface CarpetaRepository extends JpaRepository<CarpetaEntity, Long> {
	List<CarpetaEntity> findByPare(ExpedientEntity expedient);
	
	List<CarpetaEntity> findByPareAndEsborrat(
			CarpetaEntity expedient, 
			int esborrat, 
			Sort sort); 
	CarpetaEntity findByPareAndExpedientRelacionatAndEsborrat(
			ContingutEntity pare,
			ExpedientEntity expedient, 
			int esborrat);

    List<CarpetaEntity> findByExpedientAndEsborrat(ExpedientEntity expedient, int esborrat);
    
    CarpetaEntity findByNomAndPareAndEsborrat(String nom, ContingutEntity pare, int esborrat);

	/** Canvi de codi d'usuari: responsable de les carpetes amb accés restringit. */
	@Modifying
	@Query(value = "UPDATE IPA_CARPETA SET RESPONSABLE_RESTRICCIO_CODI = :codiNou WHERE RESPONSABLE_RESTRICCIO_CODI = :codiAntic", nativeQuery = true)
	public int updateResponsableRestriccio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/**
	 * Canvi de codi d'usuari quan el codi nou ja existeix (fusió), abans d'updateUsuariRestriccio: esborra
	 * l'accés de l'antic a les carpetes on el nou ja en té, que trencaria la PK (CARPETA_ID, USUARI_CODI).
	 */
	@Modifying
	@Query(value = "DELETE FROM IPA_CARPETA_USUARI_REL c WHERE c.USUARI_CODI = :codiAntic"
			+ " AND EXISTS (SELECT 1 FROM IPA_CARPETA_USUARI_REL n WHERE n.CARPETA_ID = c.CARPETA_ID AND n.USUARI_CODI = :codiNou)", nativeQuery = true)
	public int deleteUsuariRestriccioDuplicatFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/** Canvi de codi d'usuari: usuaris amb accés a les carpetes restringides (PK CARPETA_ID, USUARI_CODI). */
	@Modifying
	@Query(value = "UPDATE IPA_CARPETA_USUARI_REL SET USUARI_CODI = :codiNou WHERE USUARI_CODI = :codiAntic", nativeQuery = true)
	public int updateUsuariRestriccio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}
