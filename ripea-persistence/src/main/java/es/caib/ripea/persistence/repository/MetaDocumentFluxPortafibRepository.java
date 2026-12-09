package es.caib.ripea.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.MetaDocumentFluxPortafibEntity;

@Component
public interface MetaDocumentFluxPortafibRepository extends JpaRepository<MetaDocumentFluxPortafibEntity, Long> {

	public List<MetaDocumentFluxPortafibEntity> findByMetaDocumentId(Long metaDocumentId);

	public MetaDocumentFluxPortafibEntity findByMetaDocumentIdAndPortafirmesFluxId(Long metaDocumentId, String portafirmesFluxId);

	public MetaDocumentFluxPortafibEntity findByMetaDocumentIsNullAndPortafirmesFluxId(String portafirmesFluxId);

	@Modifying
 	@Query(value = "UPDATE IPA_METADOCUMENTFLUX " +
 			"SET CREATEDBY_CODI = CASE WHEN CREATEDBY_CODI = :codiAntic THEN :codiNou ELSE CREATEDBY_CODI END, " +
 			"    LASTMODIFIEDBY_CODI = CASE WHEN LASTMODIFIEDBY_CODI = :codiAntic THEN :codiNou ELSE LASTMODIFIEDBY_CODI END " +
 			"WHERE CREATEDBY_CODI = :codiAntic OR LASTMODIFIEDBY_CODI = :codiAntic",
 			nativeQuery = true)
	public int updateUsuariAuditoria(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}