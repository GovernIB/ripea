package es.caib.ripea.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;
import es.caib.ripea.persistence.entity.ExplotacioDimensioEntity;

@Component
public interface ExplotacioDimensioRepository extends JpaRepository<ExplotacioDimensioEntity, Long> {
	public ExplotacioDimensioEntity findByEntitatIdAndProcedimentIdAndOrganGestorIdAndUsuariCodi(
			@Param("entitatId") Long entitatId,
			@Param("procedimentId") Long procedimentId,
			@Param("organGestorId") Long organGestorId,
			@Param("usuariCodi") String usuariCodi);

	/**
	 * Canvi de codi d'usuari: dimensions d'explotació de l'usuari (sense FK a IPA_USUARI).
	 * USUARI_CODI forma part de IPA_EXPLOT_DIM_UK. Si el codi nou ja té dimensió per a la mateixa entitat,
	 * procediment i òrgan (fusió), la de l'antic es deixa amb el codi antic: l'històric d'aquella combinació
	 * queda repartit entre els dos codis, però no es perd res ni falla el canvi. Els nuls es comparen com a
	 * iguals perquè Oracle també els considera duplicats a la UK quan la resta de valors coincideixen.
	 */
	@Modifying
	@Query(value = "UPDATE IPA_EXPLOT_DIM d SET USUARI_CODI = :codiNou WHERE d.USUARI_CODI = :codiAntic"
			+ " AND NOT EXISTS (SELECT 1 FROM IPA_EXPLOT_DIM n WHERE n.USUARI_CODI = :codiNou"
			+ "  AND (n.ENTITAT_ID = d.ENTITAT_ID OR (n.ENTITAT_ID IS NULL AND d.ENTITAT_ID IS NULL))"
			+ "  AND (n.PROCEDIMENT_ID = d.PROCEDIMENT_ID OR (n.PROCEDIMENT_ID IS NULL AND d.PROCEDIMENT_ID IS NULL))"
			+ "  AND (n.ORGAN_CODI = d.ORGAN_CODI OR (n.ORGAN_CODI IS NULL AND d.ORGAN_CODI IS NULL)))", nativeQuery = true)
	public int updateUsuariCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}