package es.caib.ripea.persistence.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientEstatEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.MetaNodeEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.PrioritatEnumDto;

@Component
public interface ExpedientRepository extends JpaRepository<ExpedientEntity, Long> {

	/**
	 * Subconsulta JPQL amb els ids dels expedients no esborrats de l'entitat que l'usuari pot veure: són els
	 * mateixos predicats de permisos (5 vies + restriccions A, B i C) que findByEntitatAndPermesosAndFiltre
	 * (llistat d'expedients JSP), i s'han de mantenir iguals. La fan servir els llistats JSP que pengen d'un
	 * expedient (seguiment d'enviaments a Portafirmes i NOTIB): un element es veu si es veu el seu expedient.
	 *
	 * Paràmetres: entitat, les llistes de PermisosPerExpedientsDto amb els mateixos noms que al llistat
	 * (idsMetaExpedientsPermesos0..3, idsOrgansPermesos0..3, idsMetaExpedientOrganPairsPermesos,
	 * idsOrgansAmbProcedimentsComunsPermesos, idsProcedimentsComuns, idsGrupsPermesos i els seus esNull*),
	 * isAdmin (no aplica la restricció de permís directe) i noFiltreGrups (no aplica la restricció de grups).
	 */
	String SUBCONSULTA_EXPEDIENTS_PERMESOS =
			"select e.id " +
			"from " +
			"    ExpedientEntity e " +
			"    left join e.metaexpedientOrganGestorPares meogp " +
			"where	e.esborrat = 0 " +
			"and	e.entitat = :entitat " +
			"and (" +
			"     (:esNullIdsMetaExpedientsPermesos = false and (e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos3))) " +
			"     or (:esNullIdsOrgansPermesos = false and (meogp.organGestor.id in (:idsOrgansPermesos0)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos1)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos2)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos3))) " +
			"     or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)) " +
			"     or (:esNullIdsOrgansAmbProcedimentsComunsPermesos = false and meogp.organGestor.id in (:idsOrgansAmbProcedimentsComunsPermesos) and e.metaExpedient.id in (:idsProcedimentsComuns)) " +
			"     or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos) and e.metaExpedient.permisDirecte = false)) " +
			"and (:isAdmin = true or e.metaExpedient.permisDirecte = false " +
			"	or (:esNullIdsMetaExpedientsPermesos = false and ("+
			"				e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
			"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
			"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
			"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos3)))" +
			"	or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos))) " +
			"and (:esNullIdsOrgansPermesos = true " +
			"			or e.organGestor.id in (:idsOrgansPermesos0)" +
			"			or e.organGestor.id in (:idsOrgansPermesos1)" +
			"			or e.organGestor.id in (:idsOrgansPermesos2)" +
			"			or e.organGestor.id in (:idsOrgansPermesos3)) " +
			"and (:noFiltreGrups = true or (e.grup is null or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos)))) ";

	ExpedientEntity findByMetaExpedientAndPareAndNomAndEsborrat(
			MetaExpedientEntity metaExpedient,
			ContingutEntity pare,
			String nom,
			int esborrat);

	List<ExpedientEntity> findByMetaExpedient(MetaExpedientEntity metaExpedient);

	List<ExpedientEntity> findByEntitatOrderByNomAsc(EntitatEntity entitat);

	@Query(	"select e.relacionatsPer from ExpedientEntity e where e.id = :expedientId")
	List<ExpedientEntity> findRelacionatsPer(@Param("expedientId") Long expedientId);

	@Query(	"select e.relacionatsAmb from ExpedientEntity e where e.id = :expedientId")
	List<ExpedientEntity> findRelacionatsAmb(@Param("expedientId") Long expedientId);

	@Query("SELECT DISTINCT e.metaNode.id FROM ExpedientEntity e WHERE e.id IN :expedientIds")
    List<Long> findDistinctProcedimentIds(@Param("expedientIds") Set<Long> expedientIds);

	@Query(	"select " +
			"    e.id " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.numero is null")
	List<Long> findAllIdsNumeroNotNull();


	@Query(	"from" +
			"    ExpedientEntity e "
			+ "where "
			+ "	 e.entitat = :entitat "
			+ "	and e.metaNode = :metaNode " +
			"and e.numero = :numero")
	ExpedientEntity findByEntitatAndMetaNodeAndNumero(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("numero") String numero);

	@Query(	"select " +
			"    distinct e " +
			"from " +
			"    ExpedientEntity e " +
			"    left join e.metaexpedientOrganGestorPares meogp " +
			"where	e.esborrat = 0 " +
			"and	e.entitat = :entitat " +
			"and (" +
			"     (:esNullIdsMetaExpedientsPermesos = false and (e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos3))) " +
			"     or (:esNullIdsOrgansPermesos = false and (meogp.organGestor.id in (:idsOrgansPermesos0)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos1)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos2)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos3))) " +
			"     or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)) " +
			"     or (:esNullIdsOrgansAmbProcedimentsComunsPermesos = false and meogp.organGestor.id in (:idsOrgansAmbProcedimentsComunsPermesos) and e.metaExpedient.id in (:idsProcedimentsComuns)) " +
				// VIA 5: el grup de l'expedient dona acces, pero nomes per procediments SENSE permis directe.
				// Els procediments amb permisDirecte=true s'accedeixen exclusivament per la VIA 1
				// (permis directe real de l'usuari), validada a mes pel filtre permisDirecte de mes avall.
				"     or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos) and e.metaExpedient.permisDirecte = false)) " +
			// Un cop superada la select anterior, es procedeix a afinar per permisos per procediment:
			// - Per admin i superadmin: es compleix la primera condicio = No filtra
			// - Per la resta: el procediment no ha de requerir permis directe o en cas contrari, s'ha de tenir el permis directe de lectura.

			// Son permis directe sobre el procediment (issue #1633): el permis sobre el MetaExpedient (VIA 1) i el
			// permis sobre la parella procediment-organ (VIA 3, procediments comuns amb organ). NO ho es el permis
			// sobre l'organ gestor (vies 2/4), que es precisament el cas que aquesta restriccio ha de tallar.
			// Es el mateix criteri que aplica EntityComprovarHelper.comprovarPermisExpedient al detall de l'expedient.
			// Amb les llistes buides el filtre NO es desactiva: nomes passen els procediments sense permisDirecte.
			"and (:isAdmin = true or e.metaExpedient.permisDirecte = false " +
					"	or (:esNullIdsMetaExpedientsPermesos = false and ("+
					"				e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos3)))" +
					"	or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)))" +
			"and (:esNullMetaNode = true or e.metaNode = :metaNode) " +
			"and (:esNullMetaExpedientIdDomini = true or e.metaExpedient.id in (:metaExpedientIdDomini)) " +
			"and (:esNullOrganGestor = true or e.organGestor = :organGestor) " + //Organ gestor del filtre
			"and (:esNullIdsOrgansPermesos = true " +
			"			or e.organGestor.id in (:idsOrgansPermesos0)" +
			"			or e.organGestor.id in (:idsOrgansPermesos1)" +
			"			or e.organGestor.id in (:idsOrgansPermesos2)" +
			"			or e.organGestor.id in (:idsOrgansPermesos3)) " +
			"and (:esNullNumero = true or lower(e.numero) like lower('%'||:numero||'%')) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullCreacioInici = true or e.createdDate >= :creacioInici) " +
			"and (:esNullCreacioFi = true or e.createdDate <= :creacioFi) " +
			"and (:esNullTancatInici = true or e.tancatData >= :tancatInici) " +
			"and (:esNullTancatFi = true or e.tancatData <= :tancatFi) " +
			"and (:esNullEstatEnum = true or (e.estat = :estatEnum and (e.estatAdditional is null or :esNullMetaNode = true))) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) " +
			"and (:esNullAgafatPer = true or e.agafatPer = :agafatPer or e.agafatPer = :agafatPerActual) " +
			"and (:esNullSeguitPer = true or :seguitPer MEMBER OF e.seguidors) " +
			"and (:esNullTipusId = true or e.metaNode.id = :tipusId) " +
			"and (:esNullExpedientsToBeExcluded = true or e not in (:expedientsToBeExluded)) " +
			"and (:esNullInteressat = true " +
			"		or  e.id in (" +
			"			select interessat.expedient.id " +
			"			from InteressatEntity interessat " +
			"			where interessat.esRepresentant = false " +
			"				and (lower(interessat.documentNum||' '||interessat.nom||' '||interessat.llinatge1||' '||interessat.llinatge2) like lower('%'||:interessat||'%')" +
			"					or lower(interessat.raoSocial) like lower('%'||:interessat||'%')" +
			"					or lower(interessat.organNom) like lower('%'||:interessat||'%')))) " +
			"and (:esNullMetaExpedientDominiValor = true " +
			"		or  (select count(*) from DadaEntity dada " +
			"				where dada.metaDada.codi = :metaExpedientDominiCodi " +
			"				and dada.node = e.id " +
			"				and (" +
			"						dada.valor = :metaExpedientDominiValor" +
			"					 	or dada.valor like '%'  || :metaExpedientDominiValor || ',%'" +
			"						or dada.valor like '%,' || :metaExpedientDominiValor || ',%'" +
			"						or dada.valor like '%,' || :metaExpedientDominiValor || '%')"	+
			"					 ) != 0) " +
			"and (:noFiltreGrups = true or (e.grup is null or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos)))) " +
			"and (:esFiltrarExpedientsAmbFirmaPendent != true " +
			"		or e.id in (" +
			"			select dp.expedient.id " +
			"			from DocumentPortafirmesEntity dp " +
			"			where (dp.estat = es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto.PENDENT or " +
			"				   dp.estat = es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto.ENVIAT) " +
			"				   and dp.error = false)) " +
			"and (:esNullNumeroRegistre = true " +
			"		or lower(e.registresImportats) like lower('%'||:numeroRegistre||'%'))" +
			"and (:esNullGrup = true or e.grup = :grup) "
			)
	Page<ExpedientEntity> findByEntitatAndPermesosAndFiltre(
			@Param("entitat") EntitatEntity entitat,
			@Param("esNullIdsMetaExpedientsPermesos") boolean esNullIdsMetaExpedientsPermesos,
			@Param("idsMetaExpedientsPermesos0") List<Long> idsMetaExpedientsPermesos0,
			@Param("idsMetaExpedientsPermesos1") List<Long> idsMetaExpedientsPermesos1,
			@Param("idsMetaExpedientsPermesos2") List<Long> idsMetaExpedientsPermesos2,
			@Param("idsMetaExpedientsPermesos3") List<Long> idsMetaExpedientsPermesos3,
			@Param("esNullIdsOrgansPermesos") boolean esNullIdsOrgansPermesos,
			@Param("idsOrgansPermesos0") List<Long> idsOrgansPermesos0,
			@Param("idsOrgansPermesos1") List<Long> idsOrgansPermesos1,
			@Param("idsOrgansPermesos2") List<Long> idsOrgansPermesos2,
			@Param("idsOrgansPermesos3") List<Long> idsOrgansPermesos3,
			@Param("esNullIdsMetaExpedientOrganPairsPermesos") boolean esNullIdsMetaExpedientOrganPairsPermesos,
			@Param("idsMetaExpedientOrganPairsPermesos") List<Long> idsMetaExpedientOrganPairsPermesos,
			@Param("esNullIdsOrgansAmbProcedimentsComunsPermesos") boolean esNullIdsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsOrgansAmbProcedimentsComunsPermesos") List<Long> idsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsProcedimentsComuns") List<Long> idsProcedimentsComuns,
			@Param("esNullMetaNode") boolean esNullMetaNode,
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("esNullMetaExpedientIdDomini") boolean esNullMetaExpedientIdDomini,
			@Param("metaExpedientIdDomini") List<Long> metaExpedientIdDomini,
			@Param("esNullOrganGestor") boolean esNullOrganGestor,
			@Param("organGestor") OrganGestorEntity organGestor,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullCreacioInici") boolean esNullCreacioInici,
			@Param("creacioInici") LocalDateTime creacioInici,
			@Param("esNullCreacioFi") boolean esNullCreacioFi,
			@Param("creacioFi") LocalDateTime creacioFi,
			@Param("esNullTancatInici") boolean esNullTancatInici,
			@Param("tancatInici") Date tancatInici,
			@Param("esNullTancatFi") boolean esNullTancatFi,
			@Param("tancatFi") Date tancatFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullAgafatPer") boolean esNullAgafatPer,
			@Param("agafatPer") UsuariEntity agafatPer,
			@Param("agafatPerActual") UsuariEntity agafatPerActual,
			@Param("esNullSeguitPer") boolean esNullSeguitPer,
			@Param("seguitPer") UsuariEntity seguitPer,
			@Param("esNullTipusId") boolean esNullTipusId,
			@Param("tipusId") Long tipusId,
			@Param("esNullExpedientsToBeExcluded") boolean esNullExpedientsToBeExcluded,
			@Param("expedientsToBeExluded") List<ExpedientEntity> expedientsToBeExluded,
			@Param("esNullInteressat") boolean esNullInteressat,
			@Param("interessat") String interessat,
			@Param("metaExpedientDominiCodi") String metaExpedientDominiCodi,
			@Param("esNullMetaExpedientDominiValor") boolean esNullMetaExpedientDominiValor,
			@Param("metaExpedientDominiValor") String metaExpedientDominiValor,
			@Param("esNullIdsGrupsPermesos") boolean esNullIdsGrupsPermesos,
			@Param("idsGrupsPermesos") List<Long> idsGrupsPermesos,
			@Param("isAdmin") boolean isAdmin,
			@Param("noFiltreGrups") boolean noFiltreGrups,
			@Param("esFiltrarExpedientsAmbFirmaPendent") boolean esFiltrarExpedientsAmbFirmaPendent,
			@Param("esNullNumeroRegistre") boolean esNullNumeroRegistre,
			@Param("numeroRegistre") String numeroRegistre,
			@Param("esNullGrup") boolean esNullGrup,
			@Param("grup") GrupEntity grup,
			Pageable pageable);


	@Query(	"select " +
			"    distinct e.id " +
			"from " +
			"    ExpedientEntity e " +
			"    left join e.metaexpedientOrganGestorPares meogp " +
			"where	e.esborrat = 0 " +
			"and	e.entitat = :entitat " +
			"and (" +
			"     (:esNullIdsMetaExpedientsPermesos = false and (e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos3))) " +
			"     or (:esNullIdsOrgansPermesos = false and (meogp.organGestor.id in (:idsOrgansPermesos0)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos1)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos2)" +
			"			or meogp.organGestor.id in (:idsOrgansPermesos3))) " +
			"     or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)) " +
			"     or (:esNullIdsOrgansAmbProcedimentsComunsPermesos = false and meogp.organGestor.id in (:idsOrgansAmbProcedimentsComunsPermesos) and e.metaExpedient.id in (:idsProcedimentsComuns)) " +
				// VIA 5: el grup de l'expedient dona acces, pero nomes per procediments SENSE permis directe.
				// Els procediments amb permisDirecte=true s'accedeixen exclusivament per la VIA 1
				// (permis directe real de l'usuari), validada a mes pel filtre permisDirecte de mes avall.
				"     or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos) and e.metaExpedient.permisDirecte = false)) " +
			// Un cop superada la select anterior, es procedeix a afinar per permisos per procediment:
			// - Per admin i superadmin: es compleix la primera condicio = No filtra
			// - Per la resta: el procediment no ha de requerir permis directe o en cas contrari, s'ha de tenir el permis directe de lectura.

			// Son permis directe sobre el procediment (issue #1633): el permis sobre el MetaExpedient (VIA 1) i el
			// permis sobre la parella procediment-organ (VIA 3, procediments comuns amb organ). NO ho es el permis
			// sobre l'organ gestor (vies 2/4), que es precisament el cas que aquesta restriccio ha de tallar.
			// Es el mateix criteri que aplica EntityComprovarHelper.comprovarPermisExpedient al detall de l'expedient.
			// Amb les llistes buides el filtre NO es desactiva: nomes passen els procediments sense permisDirecte.
			"and (:isAdmin = true or e.metaExpedient.permisDirecte = false " +
					"	or (:esNullIdsMetaExpedientsPermesos = false and ("+
					"				e.metaExpedient.id in (:idsMetaExpedientsPermesos0)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos1)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos2)" +
					"			or	e.metaExpedient.id in (:idsMetaExpedientsPermesos3)))" +
					"	or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)))" +
			"and (:esNullMetaNode = true or e.metaNode = :metaNode) " +
			"and (:esNullMetaExpedientIdDomini = true or e.metaExpedient.id in (:metaExpedientIdDomini)) " +
			"and (:esNullOrganGestor = true or e.organGestor = :organGestor) " + //Organ gestor del filtre
			"and (:esNullIdsOrgansPermesos = true " +
			"			or e.organGestor.id in (:idsOrgansPermesos0)" +
			"			or e.organGestor.id in (:idsOrgansPermesos1)" +
			"			or e.organGestor.id in (:idsOrgansPermesos2)" +
			"			or e.organGestor.id in (:idsOrgansPermesos3)) " +
			"and (:esNullNumero = true or lower(e.numero) like lower('%'||:numero||'%')) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullCreacioInici = true or e.createdDate >= :creacioInici) " +
			"and (:esNullCreacioFi = true or e.createdDate <= :creacioFi) " +
			"and (:esNullTancatInici = true or e.tancatData >= :tancatInici) " +
			"and (:esNullTancatFi = true or e.tancatData <= :tancatFi) " +
			"and (:esNullEstatEnum = true or (e.estat = :estatEnum and (e.estatAdditional is null or :esNullMetaNode = true))) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) " +
			"and (:esNullAgafatPer = true or e.agafatPer = :agafatPer or e.agafatPer = :agafatPerActual) " +
			"and (:esNullSeguitPer = true or :seguitPer MEMBER OF e.seguidors) " +
			"and (:esNullTipusId = true or e.metaNode.id = :tipusId) " +
			"and (:esNullExpedientsToBeExcluded = true or e not in (:expedientsToBeExluded)) " +
			"and (:esNullInteressat = true " +
			"		or  e.id in (" +
			"			select interessat.expedient.id " +
			"			from InteressatEntity interessat " +
			"			where interessat.esRepresentant = false " +
			"				and (lower(interessat.documentNum||' '||interessat.nom||' '||interessat.llinatge1||' '||interessat.llinatge2) like lower('%'||:interessat||'%')" +
			"					or lower(interessat.raoSocial) like lower('%'||:interessat||'%')" +
			"					or lower(interessat.organNom) like lower('%'||:interessat||'%')))) " +
			"and (:esNullMetaExpedientDominiValor = true " +
			"		or  (select count(*) from DadaEntity dada " +
			"				where dada.metaDada.codi = :metaExpedientDominiCodi " +
			"				and dada.node = e.id " +
			"				and (" +
			"						dada.valor = :metaExpedientDominiValor" +
			"					 	or dada.valor like '%'  || :metaExpedientDominiValor || ',%'" +
			"						or dada.valor like '%,' || :metaExpedientDominiValor || ',%'" +
			"						or dada.valor like '%,' || :metaExpedientDominiValor || '%')"	+
			"					 ) != 0) " +
			"and (:noFiltreGrups = true or (e.grup is null or (:esNullIdsGrupsPermesos = false and e.grup.id in (:idsGrupsPermesos)))) " +
			"and (:esFiltrarExpedientsAmbFirmaPendent != true " +
			"		or e.id in (" +
			"			select dp.expedient.id " +
			"			from DocumentPortafirmesEntity dp " +
			"			where (dp.estat = es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto.PENDENT or " +
			"				   dp.estat = es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto.ENVIAT) " +
			"				   and dp.error = false)) " +
			"and (:esNullNumeroRegistre = true " +
			"		or lower(e.registresImportats) like lower('%'||:numeroRegistre||'%'))" +
			"and (:esNullGrup = true or e.grup = :grup) "
			)
	List<Long> findIdsByEntitatAndFiltre(
			@Param("entitat") EntitatEntity entitat,
			@Param("esNullIdsMetaExpedientsPermesos") boolean esNullIdsMetaExpedientsPermesos,
			@Param("idsMetaExpedientsPermesos0") List<Long> idsMetaExpedientsPermesos0,
			@Param("idsMetaExpedientsPermesos1") List<Long> idsMetaExpedientsPermesos1,
			@Param("idsMetaExpedientsPermesos2") List<Long> idsMetaExpedientsPermesos2,
			@Param("idsMetaExpedientsPermesos3") List<Long> idsMetaExpedientsPermesos3,
			@Param("esNullIdsOrgansPermesos") boolean esNullIdsOrgansPermesos,
			@Param("idsOrgansPermesos0") List<Long> idsOrgansPermesos0,
			@Param("idsOrgansPermesos1") List<Long> idsOrgansPermesos1,
			@Param("idsOrgansPermesos2") List<Long> idsOrgansPermesos2,
			@Param("idsOrgansPermesos3") List<Long> idsOrgansPermesos3,
			@Param("esNullIdsMetaExpedientOrganPairsPermesos") boolean esNullIdsMetaExpedientOrganPairsPermesos,
			@Param("idsMetaExpedientOrganPairsPermesos") List<Long> idsMetaExpedientOrganPairsPermesos,
			@Param("esNullIdsOrgansAmbProcedimentsComunsPermesos") boolean esNullIdsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsOrgansAmbProcedimentsComunsPermesos") List<Long> idsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsProcedimentsComuns") List<Long> idsProcedimentsComuns,
			@Param("esNullMetaNode") boolean esNullMetaNode,
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("esNullMetaExpedientIdDomini") boolean esNullMetaExpedientIdDomini,
			@Param("metaExpedientIdDomini") List<Long> metaExpedientIdDomini,
			@Param("esNullOrganGestor") boolean esNullOrganGestor,
			@Param("organGestor") OrganGestorEntity organGestor,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullCreacioInici") boolean esNullCreacioInici,
			@Param("creacioInici") LocalDateTime creacioInici,
			@Param("esNullCreacioFi") boolean esNullCreacioFi,
			@Param("creacioFi") LocalDateTime creacioFi,
			@Param("esNullTancatInici") boolean esNullTancatInici,
			@Param("tancatInici") Date tancatInici,
			@Param("esNullTancatFi") boolean esNullTancatFi,
			@Param("tancatFi") Date tancatFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullAgafatPer") boolean esNullAgafatPer,
			@Param("agafatPer") UsuariEntity agafatPer,
			@Param("agafatPerActual") UsuariEntity agafatPerActual,
			@Param("esNullSeguitPer") boolean esNullSeguitPer,
			@Param("seguitPer") UsuariEntity seguitPer,
			@Param("esNullTipusId") boolean esNullTipusId,
			@Param("tipusId") Long tipusId,
			@Param("esNullExpedientsToBeExcluded") boolean esNullExpedientsToBeExcluded,
			@Param("expedientsToBeExluded") List<ExpedientEntity> expedientsToBeExluded,
			@Param("esNullInteressat") boolean esNullInteressat,
			@Param("interessat") String interessat,
			@Param("metaExpedientDominiCodi") String metaExpedientDominiCodi,
			@Param("esNullMetaExpedientDominiValor") boolean esNullMetaExpedientDominiValor,
			@Param("metaExpedientDominiValor") String metaExpedientDominiValor,
			@Param("esNullIdsGrupsPermesos") boolean esNullIdsGrupsPermesos,
			@Param("idsGrupsPermesos") List<Long> idsGrupsPermesos,
			@Param("isAdmin") boolean isAdmin,
			@Param("noFiltreGrups") boolean noFiltreGrups,
			@Param("esFiltrarExpedientsAmbFirmaPendent") boolean esFiltrarExpedientsAmbFirmaPendent,
			@Param("esNullNumeroRegistre") boolean esNullNumeroRegistre,
			@Param("numeroRegistre") String numeroRegistre,
			@Param("esNullGrup") boolean esNullGrup,
			@Param("grup") GrupEntity grup);

	static final String FIND_BY_RELACIONATS = "select " +
			"    distinct e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and (:esNullMetaNode = true or e.metaNode = :metaNode) " +
			"and (:esNullNumero = true or lower(e.numero) like lower('%'||:numero||'%')) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullEstatEnum = true or e.estat = :estatEnum) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) " +
			"and (e.id in (:expedientsRelacionatsIdx)) ";

	@Query(FIND_BY_RELACIONATS)
	Page<ExpedientEntity> findExpedientsRelacionatsByIdIn(
			@Param("entitat") EntitatEntity entitat,
			@Param("esNullMetaNode") boolean esNullMetaNode,
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("expedientsRelacionatsIdx") Collection<Long> ids,
			Pageable pageable);

	@Query(FIND_BY_RELACIONATS)
	List<ExpedientEntity> findExpedientsRelacionatsByIdIn(
			@Param("entitat") EntitatEntity entitat,
			@Param("esNullMetaNode") boolean esNullMetaNode,
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("esNullNumero") boolean esNullNumero,
			@Param("numero") String numero,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("expedientsRelacionatsIdx") Collection<Long> ids);


	@Query(	"select e " +
			"from ExpedientEntity e " +
			"where e.entitat = :entitat " +
			"and e.id in (:ids)")
	List<ExpedientEntity> findByEntitatAndIdInOrderByIdAsc(
			@Param("entitat") EntitatEntity entitat,
			@Param("ids") Collection<Long> id);


	List<ExpedientEntity> findByOrganGestorAndEstat(
			OrganGestorEntity organGestor,
			ExpedientEstatEnumDto estat);


	@Query(	"select" +
			"    e " +
			"from" +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and (e.metaNode is null or e.metaNode in (:metaNodesPermesos)) " +
			"and (:esNullMetaNode = true or e.metaNode = :metaNode)")
	List<ExpedientEntity> findByEntitatAndMetaExpedientOrderByNomAsc(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaNodesPermesos") List<? extends MetaNodeEntity> metaNodesPermesos,
			@Param("esNullMetaNode") boolean esNullMetaNode,
			@Param("metaNode") MetaNodeEntity metaNode);

	static final String FIND_BY_META_EXPEDIENTS_PERMESOS_I_TEXT = "select " +
			"    e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and (e.metaNode is null or e.metaNode in (:metaNodesPermesos)) " +
			"and (:esNullExpedientExclos = true or e.id <> :expedientExclosId) " +
			"and (:esNullText = true or lower(e.nom) like lower('%'||:text||'%') or lower(e.numero) like lower('%'||:text||'%'))";

	@Query(FIND_BY_META_EXPEDIENTS_PERMESOS_I_TEXT)
	List<ExpedientEntity> findByEntitatAndMetaExpedientsPermesosAndText(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaNodesPermesos") List<? extends MetaNodeEntity> metaNodesPermesos,
			@Param("esNullExpedientExclos") boolean esNullExpedientExclos,
			@Param("expedientExclosId") Long expedientExclosId,
			@Param("esNullText") boolean esNullText,
			@Param("text") String text);

	@Query(FIND_BY_META_EXPEDIENTS_PERMESOS_I_TEXT)
	Page<ExpedientEntity> findByEntitatAndMetaExpedientsPermesosAndText(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaNodesPermesos") List<? extends MetaNodeEntity> metaNodesPermesos,
			@Param("esNullExpedientExclos") boolean esNullExpedientExclos,
			@Param("expedientExclosId") Long expedientExclosId,
			@Param("esNullText") boolean esNullText,
			@Param("text") String text,
			Pageable pageable);

	Page<ExpedientEntity> findByMetaExpedientAndEsborrat(MetaExpedientEntity metaExpedient, int esborrat, Pageable pageable);

	static final String FIND_BY_CANVI_ESTAT_MASSIU = "select " +
			"    e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and e.estat = 0 " +
			"and (:nomesAgafats = false or e.agafatPer = :usuariActual) " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:esNullMetaExpedient = true or e.metaNode = :metaExpedient) " +
			"and (:esNullExpedient = true or e = :expedient) " +
			"and (:esNullDataInici = true or e.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.createdDate <= :dataFi) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullEstatEnum = true or (e.estat = :estatEnum and (e.estatAdditional is null or :esNullMetaExpedient = true))) " +
			"and (:esNullPrioritat = true or e.prioritat = :prioritatEnum) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) ";

	@Query(FIND_BY_CANVI_ESTAT_MASSIU)
	public Page<ExpedientEntity> findExpedientsPerCanviEstatMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullExpedient") boolean esNullExpedient,
			@Param("expedient") ExpedientEntity expedient,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullPrioritat") boolean esNullPrioritat,
			@Param("prioritatEnum") PrioritatEnumDto prioritatEnum,
			Pageable pageable);

	@Query(FIND_BY_CANVI_ESTAT_MASSIU)
	public List<ExpedientEntity> findExpedientsPerCanviEstatMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullExpedient") boolean esNullExpedient,
			@Param("expedient") ExpedientEntity expedient,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") Date dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") Date dataFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullPrioritat") boolean esNullPrioritat,
			@Param("prioritatEnum") PrioritatEnumDto prioritatEnum);

	@Query(	"select " +
			"    e.id " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and e.estat = 0 " +
			"and (:nomesAgafats = false or e.agafatPer = :usuariActual) " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:esNullMetaExpedient = true or e.metaNode = :metaExpedient) " +
			"and (:esNullExpedient = true or e = :expedient) " +
			"and (:esNullDataInici = true or e.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.createdDate <= :dataFi) " +
			"and (:esNullEstatEnum = true or (e.estat = :estatEnum and (e.estatAdditional is null or :esNullMetaExpedient = true))) " +
			"and (:esNullPrioritat = true or e.prioritat = :prioritatEnum) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) ")
	public List<Long> findIdsExpedientsPerCanviEstatMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullExpedient") boolean esNullExpedient,
			@Param("expedient") ExpedientEntity expedient,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullPrioritat") boolean esNullPrioritat,
			@Param("prioritatEnum") PrioritatEnumDto prioritatEnum);

	static final String FIND_BY_TANCAMENT_MASSIU = "select " +
			"    e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and e.estat = 0 " +
			"and (:nomesAgafats = false or e.agafatPer = :usuariActual) " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:esNullMetaExpedient = true or e.metaNode = :metaExpedient) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullDataInici = true or e.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.createdDate <= :dataFi) " +
			"and (:esNullPrioritat = true or e.prioritat = :prioritatEnum) " +
			"and (:esNullEstatEnum = true or (e.estat = :estatEnum and (e.estatAdditional is null or :esNullMetaExpedient = true))) " +
			"and (:esNullEstat = true or e.estatAdditional = :estat) " +
			"and (select count(document) from DocumentEntity document where " + // no documents en process de firma
			"	document.expedient = e " +
			"	and (document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PENDENT " +
			"		or document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PENDENT_VIAFIRMA " +
			"		or document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PARCIAL)) = 0 " +
			"and (select count(document) from DocumentEntity document where document.expedient = e and document.esborrat = 0) > 0 " +   // at least one document no esborrat
			"and (select " +																										// all dades obligatoris created
			"	     	count(metaDada) " +
			"	  from " +
			"			MetaDadaEntity metaDada" +
			"	  where " +
			"			metaDada.activa = true " +
			"			and metaDada.metaNode = e.metaNode " +
			"			and (metaDada.multiplicitat = 0 or metaDada.multiplicitat = 3) " +
			"			and metaDada not in (select dada.metaDada from DadaEntity dada where e.id = dada.node.id)) = 0 " +
			"and (select " +																									// all documents obligatoris created
			"	     	count(metaDocument) " +
			"	  from " +
			"			MetaDocumentEntity metaDocument" +
			"	  where " +
			"			metaDocument.metaExpedient = e.metaExpedient " +
			"			and (metaDocument.multiplicitat = 0 or metaDocument.multiplicitat = 3) " +
			"			and metaDocument.id not in (select doc.metaNode.id from DocumentEntity doc where e.id = doc.expedient.id)) = 0";

	@Query(FIND_BY_TANCAMENT_MASSIU)
	public Page<ExpedientEntity> findExpedientsPerTancamentMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullPrioritat") boolean esNullPrioritat,
			@Param("prioritatEnum") PrioritatEnumDto prioritatEnum,
			Pageable pageable);

	@Query(FIND_BY_TANCAMENT_MASSIU)
	public List<ExpedientEntity> findExpedientsPerTancamentMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") Date dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") Date dataFi,
			@Param("esNullEstatEnum") boolean esNullEstatEnum,
			@Param("estatEnum") ExpedientEstatEnumDto estatEnum,
			@Param("esNullEstat") boolean esNullEstat,
			@Param("estat") ExpedientEstatEntity estat,
			@Param("esNullPrioritat") boolean esNullPrioritat,
			@Param("prioritatEnum") PrioritatEnumDto prioritatEnum);

	// El llistat REACT de tancament massiu aplica aquestes mateixes condicions de documents i metadades amb una
	// Specification (ExpedientResourceServiceImpl.expedientsTancablesSpecification). Si se'n canvia alguna, cal
	// canviar-la també allà perquè les dues interfícies retornin els mateixos expedients.
	String CONSULTA_IDS_EXPEDIENTS_PER_TANCAMENT_MASSIU = "select " +
			"    e.id " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.entitat = :entitat " +
			"and e.esborrat = 0 " +
			"and e.estat = 0 " +
			"and (:nomesAgafats = false or e.agafatPer = :usuariActual) " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:esNullMetaExpedient = true or e.metaNode = :metaExpedient) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullDataInici = true or e.createdDate >= :dataInici) " +
			"and (:esNullDataFi = true or e.createdDate <= :dataFi) " +
			"and (select count(document) from DocumentEntity document where " + // no documents en process de firma
			"	document.expedient = e " +
			"	and (document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PENDENT " +
			"		or document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PENDENT_VIAFIRMA " +
			"		or document.estat = es.caib.ripea.service.intf.dto.DocumentEstatEnumDto.FIRMA_PARCIAL)) = 0 " +
			"and (select count(document) from DocumentEntity document where document.expedient = e and document.esborrat = 0) > 0 " +   // at least one document no esborrat
			"and (select count(document) from DocumentEntity document where " + // no documents sense metadocument
			"	document.expedient = e and document.metaDocument is null) = 0 " +
			"and (select " +
			"	     	count(metaDada) " +
			"	  from " +
			"			MetaDadaEntity metaDada" +
			"	  where " +
			"			metaDada.activa = true " +
			"			and metaDada.metaNode = e.metaNode " +
			"			and (metaDada.multiplicitat = 0 or metaDada.multiplicitat = 3) " +
			"			and metaDada not in (select dada.metaDada from DadaEntity dada where e.id = dada.node.id)) = 0 " +
			"and (select " +
			"	     	count(metaDocument) " +
			"	  from " +
			"			MetaDocumentEntity metaDocument" +
			"	  where " +
			"			metaDocument.metaExpedient = e.metaExpedient " +
			"			and (metaDocument.multiplicitat = 0 or metaDocument.multiplicitat = 3) " +
			"			and metaDocument.id not in (select doc.metaNode.id from DocumentEntity doc where e.id = doc.expedient.id)) = 0";

	@Query(CONSULTA_IDS_EXPEDIENTS_PER_TANCAMENT_MASSIU)
	public List<Long> findIdsExpedientsPerTancamentMassiu(
			@Param("entitat") EntitatEntity entitat,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") UsuariEntity usuariActual,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaNodeEntity metaExpedient,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullDataInici") boolean esNullDataInici,
			@Param("dataInici") LocalDateTime dataInici,
			@Param("esNullDataFi") boolean esNullDataFi,
			@Param("dataFi") LocalDateTime dataFi);


	static final String FIND_BY_ARXIU_PENDENT =	"select " +
			"    e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"	 (e.arxiuUuid = null or e.arxiuPropagat = false) " +
			"and e.esborrat = 0 " +
			"and e.estat = es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto.OBERT " +
			"and e.entitat = :entitat " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:nomesAgafats = false or e.agafatPer.codi = :usuariActual) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullMetaExpedient = true or e.metaExpedient = :metaExpedient) " +
			"and (:esNullCreacioInici = true or e.createdDate >= :creacioInici) " +
			"and (:esNullCreacioFi = true or e.createdDate <= :creacioFi)";

	@Query(FIND_BY_ARXIU_PENDENT)
	public Page<ExpedientEntity> findArxiuPendents(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") String usuariActual,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient,
			@Param("esNullCreacioInici") boolean esNullCreacioInici,
			@Param("creacioInici") LocalDateTime creacioInici,
			@Param("esNullCreacioFi") boolean esNullCreacioFi,
			@Param("creacioFi") LocalDateTime creacioFi,
			Pageable pageable);

	@Query(FIND_BY_ARXIU_PENDENT)
	public List<ExpedientEntity> findArxiuPendents(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") String usuariActual,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient,
			@Param("esNullCreacioInici") boolean esNullCreacioInici,
			@Param("creacioInici") LocalDateTime creacioInici,
			@Param("esNullCreacioFi") boolean esNullCreacioFi,
			@Param("creacioFi") LocalDateTime creacioFi);


	@Query(	"select " +
			"    e.id " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"	 e.arxiuUuid = null " +
			"and e.estat = es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto.OBERT " +
			"and e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and (e.metaNode in (:metaExpedientsPermesos)) " +
			"and (:nomesAgafats = false or e.agafatPer.codi = :usuariActual) " +
			"and (:esNullNom = true or lower(e.nom) like lower('%'||:nom||'%')) " +
			"and (:esNullMetaExpedient = true or e.metaExpedient = :metaExpedient) " +
			"and (:esNullCreacioInici = true or e.createdDate >= :creacioInici) " +
			"and (:esNullCreacioFi = true or e.createdDate <= :creacioFi) ")
	public List<Long> findIdsArxiuPendents(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaExpedientsPermesos") List<? extends MetaNodeEntity> metaExpedientsPermesos,
			@Param("nomesAgafats") boolean nomesAgafats,
			@Param("usuariActual") String usuariActual,
			@Param("esNullNom") boolean esNullNom,
			@Param("nom") String nom,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient,
			@Param("esNullCreacioInici") boolean esNullCreacioInici,
			@Param("creacioInici") LocalDateTime creacioInici,
			@Param("esNullCreacioFi") boolean esNullCreacioFi,
			@Param("creacioFi") LocalDateTime creacioFi);


	@Query(	"select " +
			"    distinct e " +
			"from " +
			"    ExpedientEntity e " +
			"    left join e.metaexpedientOrganGestorPares meogp " +
			"where " +
			"    e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and (" +
			"     (:esNullIdsMetaExpedientsPermesos = false and (e.metaExpedient.id in (:idsMetaExpedientsPermesos0) " +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos1) " +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos2) " +
			"			or e.metaExpedient.id in (:idsMetaExpedientsPermesos3))) " +
			"     or (:esNullIdsOrgansPermesos = false and (meogp.organGestor.id in (:idsOrgansPermesos0) " +
			"			or meogp.organGestor.id in (:idsOrgansPermesos1) " +
			"			or meogp.organGestor.id in (:idsOrgansPermesos2) " +
			"			or meogp.organGestor.id in (:idsOrgansPermesos3)))" +
			"     or (:esNullIdsMetaExpedientOrganPairsPermesos = false and meogp.id in (:idsMetaExpedientOrganPairsPermesos)) " +
			"     or (:esNullIdsOrgansAmbProcedimentsComunsPermesos = false and meogp.organGestor.id in (:idsOrgansAmbProcedimentsComunsPermesos) and e.metaExpedient.id in (:idsProcedimentsComuns))) " +
		//TODO if organ is in :idsOrgansAmbProcedimentsComunsPermesos it is also already in :idsOrgansPermesos as well so check :idsOrgansAmbProcedimentsComunsPermesos doesn't do anything, probably :idsOrgansPermesos check should be only allowed for procediments no comuns
			"and (lower(e.nom) like lower('%'||:text||'%') or lower(e.numero) like lower('%'||:text||'%')) " +
			"and (:isAdmin = true or (e.grup is null or (:esNullRolsCurrentUser = false and e.grup in (select grup from GrupEntity grup where grup.rol in (:rolsCurrentUser))))) " +
			"and (:esNullMetaExpedient = true or e.metaExpedient = :metaExpedient) "
			)
	List<ExpedientEntity> findByTextAndFiltre(
			@Param("entitat") EntitatEntity entitat,
			@Param("esNullIdsMetaExpedientsPermesos") boolean esNullIdsMetaExpedientsPermesos,
			@Param("idsMetaExpedientsPermesos0") List<Long> idsMetaExpedientsPermesos0,
			@Param("idsMetaExpedientsPermesos1") List<Long> idsMetaExpedientsPermesos1,
			@Param("idsMetaExpedientsPermesos2") List<Long> idsMetaExpedientsPermesos2,
			@Param("idsMetaExpedientsPermesos3") List<Long> idsMetaExpedientsPermesos3,
			@Param("esNullIdsOrgansPermesos") boolean esNullIdsOrgansPermesos,
			@Param("idsOrgansPermesos0") List<Long> idsOrgansPermesos0,
			@Param("idsOrgansPermesos1") List<Long> idsOrgansPermesos1,
			@Param("idsOrgansPermesos2") List<Long> idsOrgansPermesos2,
			@Param("idsOrgansPermesos3") List<Long> idsOrgansPermesos3,
			@Param("esNullIdsMetaExpedientOrganPairsPermesos") boolean esNullIdsMetaExpedientOrganPairsPermesos,
			@Param("idsMetaExpedientOrganPairsPermesos") List<Long> idsMetaExpedientOrganPairsPermesos,
			@Param("esNullIdsOrgansAmbProcedimentsComunsPermesos") boolean esNullIdsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsOrgansAmbProcedimentsComunsPermesos") List<Long> idsOrgansAmbProcedimentsComunsPermesos,
			@Param("idsProcedimentsComuns") List<Long> idsProcedimentsComuns,
			@Param("text") String text,
			@Param("esNullRolsCurrentUser") boolean esNullRolsCurrentUser,
			@Param("rolsCurrentUser") List<String> rolsCurrentUser,
			@Param("isAdmin") boolean isAdmin,
			@Param("esNullMetaExpedient") boolean esNullMetaExpedient,
			@Param("metaExpedient") MetaExpedientEntity metaExpedient);

	@Query(	"select" +
			"    e " +
			"from" +
			"    ExpedientEntity e " +
			"where " +
			"e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and e.metaNode = :metaNode ORDER BY e.nom DESC")
	List<ExpedientEntity> findByEntitatAndMetaExpedient(
			@Param("entitat") EntitatEntity entitat,
			@Param("metaNode") MetaNodeEntity metaNode);

	@Query(	"select" +
			"    e " +
			"from" +
			"    ExpedientEntity e " +
			"	left outer join e.organGestor og " +
			"where " +
			"e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and og.codi in (:organsCodisPermitted) " +
			"and e.metaNode = :metaNode ORDER BY e.nom DESC")
	List<ExpedientEntity> findByEntitatAndMetaExpedientAndOrgans(
			@Param("entitat") EntitatEntity entitat,
			@Param("organsCodisPermitted") List<String> organsCodisPermitted,
			@Param("metaNode") MetaNodeEntity metaNode);

	@Query(	"select" +
			"    max(e.sequencia) " +
			"from" +
			"    ExpedientEntity e " +
			"where " +
			"e.metaNode = :metaNode " +
			"and e.any = :any")
	Long findMaxSequencia(
			@Param("metaNode") MetaNodeEntity metaNode,
			@Param("any") int any);

	@Query(	"select count(e.id) from ExpedientEntity e where e.organGestor = :organGestor")
	Integer countByOrganGestor(@Param("organGestor") OrganGestorEntity organGestor);

	/** Expedients (oberts, tancats i esborrats) dels òrgans indicats. Màxim 1000 òrgans per crida (Oracle). */
	@Query(	"select e.id from ExpedientEntity e where e.organGestor.id in (:organIds) order by e.id")
	List<Long> findIdsByOrganGestorIdIn(@Param("organIds") Collection<Long> organIds);

	@Query(	"from" +
			"    ExpedientEntity e "
			+ "where " +
			"e.esborrat = 0 " +
			"and e.estat = :estat " +
			"and e.entitat = :entitat " +
			"and e.tancatData is null " +
			"and e.tancatProgramat = :tancatProgramat ORDER BY e.tancatProgramat DESC")
	List<ExpedientEntity> findByEstatAndTancatLogicOrderByTancatProgramat(
			@Param("estat") ExpedientEstatEnumDto estat,
			@Param("entitat") EntitatEntity entitat,
			@Param("tancatProgramat") Date tancatProgramat);

	@Modifying
	@Query(value = "update ipa_expedient set prioritat = :prioritat where id in (:expedientsId)", nativeQuery = true)
    void updatePrioritats(
			@Param("expedientsId") Collection<Long> expedientsId,
			@Param("prioritat") String  prioritat);

	List<ExpedientEntity> findByMetaExpedientIdAndEsborrat(Long metaExpedientId, int esborrat);

	@Query(	"select e.id from ExpedientEntity e " +
			"where e.metaExpedient.id = :metaExpedientId " +
			"and (:estat is null or e.estat = :estat) " +
			"and e.esborrat = 0")
	List<Long> findIdsByMetaExpedientIdAndEstatAndNoEsborrat(
			@Param("metaExpedientId") Long metaExpedientId,
			@Param("estat") ExpedientEstatEnumDto estat);

	List<ExpedientEntity> findByEntitatAndMetaExpedientAndEstatAndEsborrat(
			EntitatEntity entitat,
			MetaExpedientEntity metaExpedient,
			ExpedientEstatEnumDto estat,
			int esborrat);

	@Query(	"select " +
			"    distinct e " +
			"from " +
			"    ExpedientEntity e " +
			"where " +
			"    e.esborrat = 0 " +
			"and e.entitat = :entitat " +
			"and (lower(e.numero) like lower(:numeroExpedient)) "
			)
	ExpedientEntity findByNumeroExpedientAndFiltre(
			@Param("entitat") EntitatEntity entitat,
			@Param("numeroExpedient") String numeroExpedient);

	@Query(	"select distinct e.id " +
			"from ExpedientEntity e " +
			"where e.esborrat = 0 and e.tancatData is null and e.createdDate >= :creacioInici"
			)
	public List<Long> findNotEsborratDarrersMesos(@Param("creacioInici") LocalDateTime creacioInici);

    /** Expedients oberts agafats per l'usuari, creats abans de la data límit i amb tots els documents obligatoris afegits. */
    String WHERE_EXPEDIENTS_ANTICS = "where e.agafatPer = :usuari " +
        "and e.entitat.id = :entitatId " +
        "and e.esborrat = 0 " +
        "and e.estat = es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto.OBERT " +
        "and e.createdDate <= :dataLimit " +
        "and (select count(metaDocument) " +
        "     from MetaDocumentEntity metaDocument " +
        "     where metaDocument.metaExpedient = e.metaExpedient " +
        "     and (metaDocument.multiplicitat = 0 or metaDocument.multiplicitat = 3) " +
        "     and metaDocument.id not in (" +
        "         select doc.metaNode.id from DocumentEntity doc where e.id = doc.expedient.id and doc.esborrat = 0" +
        "     )) = 0 ";

    @Query("select count(e) from ExpedientEntity e " + WHERE_EXPEDIENTS_ANTICS)
    long countExpedientsAntics(
        @Param("usuari") UsuariEntity usuari,
        @Param("entitatId") Long entitatId,
        @Param("dataLimit") LocalDateTime dataLimit);

    /** Els expedients antics de més antic a més nou; la pàgina limita quants se'n carreguen. */
    @Query("select e from ExpedientEntity e " + WHERE_EXPEDIENTS_ANTICS + "order by e.createdDate asc, e.id asc")
    List<ExpedientEntity> findExpedientsAntics(
        @Param("usuari") UsuariEntity usuari,
        @Param("entitatId") Long entitatId,
        @Param("dataLimit") LocalDateTime dataLimit,
        Pageable pageable);

	/**
	 * ACTUALITZACIO CODU USUARI
	 */

	 @Modifying
     @Query(value = "UPDATE IPA_EXPEDIENT SET AGAFAT_PER_CODI = :codiNou WHERE AGAFAT_PER_CODI = :codiAntic", nativeQuery = true)
	 public int updateAgaftPer(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 @Modifying
	 @Query(value = "UPDATE IPA_EXPEDIENT_TASCA " +
	 			"SET RESPONSABLE_ACTUAL_CODI = CASE WHEN RESPONSABLE_ACTUAL_CODI = :codiAntic THEN :codiNou ELSE RESPONSABLE_ACTUAL_CODI END, " +
	 			"    DELEGAT = CASE WHEN DELEGAT = :codiAntic THEN :codiNou ELSE DELEGAT END " +
	 			"WHERE RESPONSABLE_ACTUAL_CODI = :codiAntic OR DELEGAT = :codiAntic", nativeQuery = true)
	 public int updateExpTasca(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 @Modifying
     @Query(value = "UPDATE IPA_EXPEDIENT_TASCA_RESP SET RESPONSABLE_CODI = :codiNou WHERE RESPONSABLE_CODI = :codiAntic", nativeQuery = true)
	 public int updateExpTascaResponsable(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 @Modifying
     @Query(value = "UPDATE IPA_EXPEDIENT_TASCA_OBSE SET OBSERVADOR_CODI = :codiNou WHERE OBSERVADOR_CODI = :codiAntic", nativeQuery = true)
	 public int updateExpTascaObservador(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 @Modifying
     @Query(value = "UPDATE IPA_EXPEDIENT_SEGUIDOR SET SEGUIDOR_CODI = :codiNou WHERE SEGUIDOR_CODI = :codiAntic", nativeQuery = true)
	 public int updateExpSeguidorCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 /*
	  * Canvi de codi d'usuari quan el codi nou ja existeix (fusió). S'executen ABANS dels UPDATE corresponents:
	  * esborren les files de l'usuari antic que l'UPDATE convertiria en duplicats de les del nou (i trencarien
	  * la PK), o que deixarien el mateix usuari en dos papers incompatibles d'una tasca.
	  */

	 /** Fusió: seguiments de l'antic en expedients que el nou ja segueix (IPA_EXPEDIENT_SEGUIDOR_PK). */
	 @Modifying
	 @Query(value = "DELETE FROM IPA_EXPEDIENT_SEGUIDOR s WHERE s.SEGUIDOR_CODI = :codiAntic"
	 		+ " AND EXISTS (SELECT 1 FROM IPA_EXPEDIENT_SEGUIDOR n WHERE n.EXPEDIENT_ID = s.EXPEDIENT_ID AND n.SEGUIDOR_CODI = :codiNou)", nativeQuery = true)
	 public int deleteExpSeguidorDuplicatFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 /** Fusió: l'antic com a responsable de tasques on el nou ja ho és (IPA_EXPEDIENT_TASCA_RESP_PK). */
	 @Modifying
	 @Query(value = "DELETE FROM IPA_EXPEDIENT_TASCA_RESP r WHERE r.RESPONSABLE_CODI = :codiAntic"
	 		+ " AND EXISTS (SELECT 1 FROM IPA_EXPEDIENT_TASCA_RESP n WHERE n.TASCA_ID = r.TASCA_ID AND n.RESPONSABLE_CODI = :codiNou)", nativeQuery = true)
	 public int deleteExpTascaResponsableDuplicatFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 /** Fusió: l'antic com a observador de tasques on el nou ja ho és (IPA_EXPEDIENT_TASCA_OBSE_PK). */
	 @Modifying
	 @Query(value = "DELETE FROM IPA_EXPEDIENT_TASCA_OBSE o WHERE o.OBSERVADOR_CODI = :codiAntic"
	 		+ " AND EXISTS (SELECT 1 FROM IPA_EXPEDIENT_TASCA_OBSE n WHERE n.TASCA_ID = o.TASCA_ID AND n.OBSERVADOR_CODI = :codiNou)", nativeQuery = true)
	 public int deleteExpTascaObservadorDuplicatFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 /**
	  * Fusió: si en una tasca un dels dos codis és responsable i l'altre observador, després del canvi la persona
	  * seria totes dues coses. Es conserva com a responsable i es treu dels observadors.
	  */
	 @Modifying
	 @Query(value = "DELETE FROM IPA_EXPEDIENT_TASCA_OBSE o WHERE"
	 		+ " (o.OBSERVADOR_CODI = :codiAntic AND EXISTS (SELECT 1 FROM IPA_EXPEDIENT_TASCA_RESP r WHERE r.TASCA_ID = o.TASCA_ID AND r.RESPONSABLE_CODI = :codiNou))"
	 		+ " OR (o.OBSERVADOR_CODI = :codiNou AND EXISTS (SELECT 1 FROM IPA_EXPEDIENT_TASCA_RESP r WHERE r.TASCA_ID = o.TASCA_ID AND r.RESPONSABLE_CODI = :codiAntic))", nativeQuery = true)
	 public int deleteExpTascaObservadorResponsableFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 /**
	  * Fusió: si un dels dos codis havia delegat una tasca a l'altre, després del canvi la persona en seria
	  * responsable i delegada alhora. Es treu la delegació (com fa «retomar»).
	  */
	 @Modifying
	 @Query(value = "UPDATE IPA_EXPEDIENT_TASCA SET DELEGAT = NULL WHERE"
	 		+ " (RESPONSABLE_ACTUAL_CODI = :codiAntic AND DELEGAT = :codiNou)"
	 		+ " OR (RESPONSABLE_ACTUAL_CODI = :codiNou AND DELEGAT = :codiAntic)", nativeQuery = true)
	 public int updateExpTascaTreureDelegacioFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	 @Modifying
     @Query(value = "UPDATE IPA_EXPEDIENT_PETICIO SET USUARI_ACTUALITZACIO = :codiNou WHERE USUARI_ACTUALITZACIO = :codiAntic", nativeQuery = true)
	 public int updateExpPeticio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}