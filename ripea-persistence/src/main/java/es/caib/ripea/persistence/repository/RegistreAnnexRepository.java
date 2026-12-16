package es.caib.ripea.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.RegistreAnnexEntity;

@Component
public interface RegistreAnnexRepository extends JpaRepository<RegistreAnnexEntity, Long> {
	
	@Query(	"select " +
			"    a.document.expedient.id " +
			"from " +
			"    RegistreAnnexEntity a  " +
			"where " +
			"    a.id = :id ")
	public Long findExpedientId(
			@Param("id") Long id);
	
	@Query(	"select " +
			"    a " +
			"from " +
			"    RegistreAnnexEntity a left join a.registre.expedientPeticions ep " +
			"where " +
			"    ep.expedient = :expedient " +
			"and (a.document is null or a.error is not null)" )
	List<RegistreAnnexEntity> findDocumentsDeAnotacionesNoMogutsASerieFinal(@Param("expedient") ExpedientEntity expedient);

	@Query(	"select " +
			"    a " +
			"from " +
			"    RegistreAnnexEntity a left join a.registre.expedientPeticions ep " +
			"where " +
			"    ep.expedient.id = :expedientId " +
			"and (a.document is null or a.error is not null)" )
	List<RegistreAnnexEntity> findDocumentsDeAnotacionesNoMogutsASerieFinalByExpedientId(@Param("expedientId") Long expedientId);
	
	@Query(	"select " +
			"    a " +
			"from " +
			"    RegistreAnnexEntity a left join a.registre.expedientPeticions e " +
			"where " +
			"    a.registre.entitat = :entitat " +
			"and ((:rolActual = 'IPA_ADMIN') " +
			"	or (:rolActual = 'IPA_ORGAN_ADMIN' and ((e.metaExpedient.organGestor is not null and e.metaExpedient in (:metaExpedientsPermesos)) or (e.metaExpedient.organGestor is null and :hasPermisAdminComu = true and e.registre.destiCodi in (:organsPermesos)))) " +
			"	or (:rolActual = 'tothom' and e.metaExpedient in (:metaExpedientsPermesos))) " +				
			"and e.expedient is not null " +
			"and e.expedient.esborrat = 0 " +
			"and (a.document is null) " +
			"and (:esNullMetaExpedient = true or e.expedient.metaExpedient = :metaExpedient) " +
			"and (:esNullExpedient = true or e.expedient = :expedient) " +
			"and (:esNullNom = true or lower(a.titol) like lower('%'||:nom||'%')) " +
			"and (:esNullNumero = true or lower(a.registre.identificador) like lower('%'||:numero||'%')) " +
			"and (:esNullDataInici = true or e.expedient.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.expedient.createdDate <= :dataFi) ")
	public Page<RegistreAnnexEntity> findPendentsProcesar(
			@Param("entitat") EntitatEntity entitat,
			@Param("rolActual") String rolActual,
			@Param("metaExpedientsPermesos") List<MetaExpedientEntity> metaExpedientsPermesos,
			@Param("organsPermesos") List<String> organsPermesos,
			@Param("hasPermisAdminComu") boolean hasPermisAdminComu,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient,
			@Param("esNullExpedient") boolean esNullExpedient,
			@Param("expedient") ExpedientEntity expedient,
			Pageable pageable);	

	// El llistat REACT d'annexos pendents de processar aplica aquestes mateixes condicions amb una Specification
	// (RegistreAnnexResourceServiceImpl.annexosPendentsProcessarSpecification). Si se'n canvia alguna, cal canviar-la
	// també allà.
	@Query(	"select " +
			"    a.id " +
			"from " +
			"    RegistreAnnexEntity a left join a.registre.expedientPeticions e " +
			"where " +
			"    a.registre.entitat = :entitat " +
			"and ((:rolActual = 'IPA_ADMIN') " +
			"	or (:rolActual = 'IPA_ORGAN_ADMIN' and ((e.metaExpedient.organGestor is not null and e.metaExpedient in (:metaExpedientsPermesos)) or (e.metaExpedient.organGestor is null and :hasPermisAdminComu = true and e.registre.destiCodi in (:organsPermesos)))) " +
			"	or (:rolActual = 'tothom' and e.metaExpedient in (:metaExpedientsPermesos))) " +	
			"and e.expedient is not null " +
			"and e.expedient.esborrat = 0 " +
			"and (a.document is null) " +
			"and (:esNullMetaExpedient = true or e.expedient.metaExpedient = :metaExpedient) " +
			"and (:esNullExpedient = true or e.expedient = :expedient) " +
			"and (:esNullNom = true or lower(a.titol) like lower('%'||:nom||'%')) " +
			"and (:esNullNumero = true or lower(a.registre.identificador) like lower('%'||:numero||'%')) " +
			"and (:esNullDataInici = true or e.expedient.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.expedient.createdDate <= :dataFi) ")
	public List<Long> findIdsPendentsProcesar(
			@Param("entitat") EntitatEntity entitat,
			@Param("rolActual") String rolActual,
			@Param("metaExpedientsPermesos") List<MetaExpedientEntity> metaExpedientsPermesos,
			@Param("organsPermesos") List<String> organsPermesos,
			@Param("hasPermisAdminComu") boolean hasPermisAdminComu,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient,
			@Param("esNullExpedient") boolean esNullExpedient,
			@Param("expedient") ExpedientEntity expedient);

	@Query(	"select a.id " +
			"from RegistreAnnexEntity a " +
			"where a.annexArxiuEstat = es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto.ESBORRANY " +
			"and a.document is not null " )
	public List<Long> findIdsEsborranysAmbDocument();
	
	@Modifying
 	@Query(value = "UPDATE IPA_REGISTRE_ANNEX " +
 			"SET CREATEDBY_CODI = CASE WHEN CREATEDBY_CODI = :codiAntic THEN :codiNou ELSE CREATEDBY_CODI END, " +
 			"    LASTMODIFIEDBY_CODI = CASE WHEN LASTMODIFIEDBY_CODI = :codiAntic THEN :codiNou ELSE LASTMODIFIEDBY_CODI END " +
 			"WHERE CREATEDBY_CODI = :codiAntic OR LASTMODIFIEDBY_CODI = :codiAntic",
 			nativeQuery = true)
	public int updateUsuariAuditoria(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}