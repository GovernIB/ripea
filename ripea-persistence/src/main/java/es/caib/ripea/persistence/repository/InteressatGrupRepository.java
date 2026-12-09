package es.caib.ripea.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.InteressatGrupEntity;

@Component
public interface InteressatGrupRepository  extends JpaRepository<InteressatGrupEntity, Long> {

	List<InteressatGrupEntity> findByIdIn(List<Long> ids);

	Optional<InteressatGrupEntity> findByExpedientIdAndNom(Long id, String nom);

	@Modifying
	@Query(value = "DELETE FROM IPA_INTERESSAT_GRUP_REL WHERE INTERESSAT_ID = :interessatId", nativeQuery = true)
	void deleteRelacionsInteressatGrup(@Param("interessatId") Long interessatId);

	@Modifying
 	@Query(value = "UPDATE IPA_INTERESSAT_GRUP " +
 			"SET CREATEDBY_CODI = CASE WHEN CREATEDBY_CODI = :codiAntic THEN :codiNou ELSE CREATEDBY_CODI END, " +
 			"    LASTMODIFIEDBY_CODI = CASE WHEN LASTMODIFIEDBY_CODI = :codiAntic THEN :codiNou ELSE LASTMODIFIEDBY_CODI END " +
 			"WHERE CREATEDBY_CODI = :codiAntic OR LASTMODIFIEDBY_CODI = :codiAntic",
 			nativeQuery = true)
	public int updateUsuariAuditoria(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}