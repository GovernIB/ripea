package es.caib.ripea.service.resourceservice;

import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.apache.commons.collections4.ListUtils;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.turkraft.springfilter.FilterBuilder;
import com.turkraft.springfilter.parser.Filter;

import es.caib.plugins.arxiu.api.Document;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.resourceentity.ExpedientPeticioResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.ExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.RegistreAnnexResourceEntity;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.service.base.service.BaseMutableResourceService;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.ExecucioMassivaHelper;
import es.caib.ripea.service.helper.ExpedientHelper;
import es.caib.ripea.service.helper.ExpedientPeticioHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.PermisosPerAnotacions;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.service.intf.base.exception.ActionExecutionException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException.AnswerValue;
import es.caib.ripea.service.intf.base.exception.PerspectiveApplicationException;
import es.caib.ripea.service.intf.base.exception.ReportGenerationException;
import es.caib.ripea.service.intf.base.model.DownloadableFile;
import es.caib.ripea.service.intf.base.model.ReportFileType;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.model.ContingutResource;
import es.caib.ripea.service.intf.model.EntitatResource;
import es.caib.ripea.service.intf.model.ExpedientResource;
import es.caib.ripea.service.intf.model.RegistreAnnexResource;
import es.caib.ripea.service.intf.model.RegistreAnnexResource.ReintentarAnnexPendentForm;
import es.caib.ripea.service.intf.model.RegistreResource;
import es.caib.ripea.service.intf.resourceservice.RegistreAnnexResourceService;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.resourcehelper.PerspectivesLotHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistreAnnexResourceServiceImpl extends BaseMutableResourceService<RegistreAnnexResource, Long, RegistreAnnexResourceEntity> implements RegistreAnnexResourceService {

	private final PluginHelper pluginHelper;
	private final PerspectivesLotHelper perspectivesLotHelper;
	private final ConfigHelper configHelper;
	private final MessageHelper messageHelper;
	private final ExpedientHelper expedientHelper;
	private final ExcepcioLogHelper excepcioLogHelper;
	private final EntityComprovarHelper entityComprovarHelper;
	private final ExpedientPeticioHelper expedientPeticioHelper;
	private final ExecucioMassivaHelper execucioMassivaHelper;
	private final ExecucioMassivaContingutRepository execucioMassivaContingutRepository;

	private final OrganGestorRepository organGestorRepository;

    @PostConstruct
    public void init() {
    	register(RegistreAnnexResource.REPORT_DOWNLOAD_ANNEX, new DescarregarAnnexReportGenerator());
        register(RegistreAnnexResource.PERSPECTIVE_FIRMES, new AnnexFirmesPerspectiveApplicator());
        register(RegistreAnnexResource.PERSPECTIVE_REGISTRE, new AnnexRegistrePerspectiveApplicator());
        register(RegistreAnnexResource.PERSPECTIVE_EN_PROCES_ADJUNTAR_ANNEXOS_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.ANNEX, ExecucioMassivaTipusDto.ADJUNTAR_ANNEXOS_PENDENTS, RegistreAnnexResource::setExecucioMassivaAdjuntarAnnexosId));
        register(RegistreAnnexResource.PERSPECTIVE_DOCUMENT_METADOC_CODE, new DocumentMetaDocPerspectiveApplicator());
        register(RegistreAnnexResource.ACTION_REINTENTAR_CODE, new ReintentarArxiuActionExecutor());
    }
    
    @Override
    protected String additionalSpringFilter(String currentSpringFilter, String[] namedQueries) {

    	String entitatActualCodi = configHelper.getEntitatActualCodi();
    	entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);

        Filter filtreBase = FilterBuilder.and(
                FilterBuilder.equal(RegistreAnnexResource.Fields.registre + "." +ContingutResource.Fields.entitat + "." + EntitatResource.Fields.codi,
                		entitatActualCodi != null?entitatActualCodi:"................................................................................")
        );

        //Amb MASSIU_PENDENT_PROCESSAR, la condició d'annex pendent i els permisos els afegeix additionalSpecification.
    	return filtreBase.generate();
    }

    @Override
    protected Specification<RegistreAnnexResourceEntity> additionalSpecification(String[] namedQueries) {
    	if (!Utils.namedQueriesToMap(namedQueries).containsKey("MASSIU_PENDENT_PROCESSAR")) {
    		return null;
    	}
    	String rolActual = configHelper.getRolActual();
    	EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true,false);
    	OrganGestorEntity ogEntity = organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), configHelper.getOrganActualCodi());
    	PermisosPerAnotacions permisosPerAnotacions = expedientPeticioHelper.findPermisosPerAnotacions(
    			entitat.getId(),
    			null,
    			rolActual,
    			ogEntity!=null ?ogEntity.getId() :null);
    	List<Long> procedimentsPermesosIds = new ArrayList<>();
    	if (permisosPerAnotacions.getProcedimentsPermesos() != null) {
    		for (MetaExpedientEntity procedimentPermes: permisosPerAnotacions.getProcedimentsPermesos()) {
    			procedimentsPermesosIds.add(procedimentPermes.getId());
    		}
    	}
    	return annexosPendentsProcessarSpecification(
    			rolActual,
    			procedimentsPermesosIds,
    			permisosPerAnotacions.getAdminOrganCodisOrganAmbDescendents(),
    			permisosPerAnotacions.isAdminOrganHasPermisAdminComu());
    }

    /**
     * Annexos d'anotacions incorporades a un expedient que estan pendents de processar (sense document): la mateixa
     * condició que RegistreAnnexRepository.findIdsPendentsProcesar (JSP), aplicada dins la mateixa select del llistat.
     * Abans s'obtenien els ids amb aquella consulta i s'afegien al filtre com a "id IN (...)": amb volum (210.217
     * annexos a RIPEA_PERF, 14/12/2026) el llistat retornava un 500.
     * El "left join a.registre.expedientPeticions e" de la consulta del JSP aquí és un EXISTS sobre les peticions del
     * registre. A la consulta del JSP, "e.expedient.esborrat" i "e.metaExpedient.organGestor" són joins implícits que
     * Hibernate genera com a joins interiors per a tots els rols, també per a IPA_ADMIN (comprovat a la SQL del log de
     * PRO): per això aquí la petició ha de tenir expedient i procediment. L'entitat ja l'aplica additionalSpringFilter.
     * Si es canvia alguna condició, cal canviar-la també a la consulta del JSP.
     */
    private Specification<RegistreAnnexResourceEntity> annexosPendentsProcessarSpecification(
    		String rolActual,
    		List<Long> procedimentsPermesosIds,
    		List<String> organsPermesosCodis,
    		boolean hasPermisAdminComu) {
    	return (root, query, cb) -> {
    		Subquery<Long> peticions = query.subquery(Long.class);
    		Root<ExpedientPeticioResourceEntity> peticio = peticions.from(ExpedientPeticioResourceEntity.class);
    		Join<ExpedientPeticioResourceEntity, ExpedientResourceEntity> expedient = peticio.join("expedient");
    		Join<ExpedientPeticioResourceEntity, MetaExpedientResourceEntity> procediment = peticio.join("metaExpedient");
    		List<Predicate> condicions = new ArrayList<>();
    		condicions.add(cb.equal(peticio.get("registre").get("id"), root.get("registre").get("id")));
    		condicions.add(cb.equal(expedient.get("esborrat"), 0));
    		if (RolHelper.isAdminOrgan(rolActual)) {
    			Predicate procedimentOrgan = cb.and(
    					cb.isNotNull(procediment.get("organGestor")),
    					inEnGrupsDeMil(cb, peticio.get("metaExpedient").get("id"), procedimentsPermesosIds));
    			Predicate procedimentComu = hasPermisAdminComu
    					? cb.and(
    							cb.isNull(procediment.get("organGestor")),
    							inEnGrupsDeMil(cb, peticio.join("registre").get("destiCodi"), organsPermesosCodis))
    					: cb.disjunction();
    			condicions.add(cb.or(procedimentOrgan, procedimentComu));
    		} else if (RolHelper.isUsuari(rolActual)) {
    			condicions.add(inEnGrupsDeMil(cb, peticio.get("metaExpedient").get("id"), procedimentsPermesosIds));
    		} else if (!RolHelper.isAdminEntitat(rolActual)) {
    			//Cap altre rol veu annexos pendents (com a la consulta del JSP)
    			condicions.add(cb.disjunction());
    		}
    		peticions.select(peticio.<Long>get("id")).where(condicions.toArray(new Predicate[0]));
    		return cb.and(
    				cb.isNull(root.get("document")),
    				cb.exists(peticions));
    	};
    }

    /**
     * "expressio IN (valors)" en grups de 1.000 valors units amb OR (límit d'Oracle per llista). Sense valors, fals.
     */
    private static Predicate inEnGrupsDeMil(CriteriaBuilder cb, Expression<?> expressio, List<?> valors) {
    	if (valors == null || valors.isEmpty()) {
    		return cb.disjunction();
    	}
    	List<Predicate> grups = new ArrayList<>();
    	for (List<?> grup: ListUtils.partition(valors, 1000)) {
    		grups.add(expressio.in(grup));
    	}
    	return cb.or(grups.toArray(new Predicate[0]));
    }
    
    private class AnnexFirmesPerspectiveApplicator implements PerspectiveApplicator<RegistreAnnexResourceEntity, RegistreAnnexResource> {
        @Override
        public void applySingle(String code, RegistreAnnexResourceEntity entity, RegistreAnnexResource resource) throws PerspectiveApplicationException {
        	try {
        		resource.setFirmes(pluginHelper.validaSignaturaObtenirFirmes(entity.getUuid(), false));
        	} catch (Exception ex) {
        		//No s'han pogut obtenir les firmes del document en aquets moments, no ha de impedir que es mostri el document.
        	}
        }
    }

    private class AnnexRegistrePerspectiveApplicator implements PerspectiveApplicator<RegistreAnnexResourceEntity, RegistreAnnexResource> {
        @Override
        public void applySingle(String code, RegistreAnnexResourceEntity entity, RegistreAnnexResource resource) throws PerspectiveApplicationException {
        	if (entity.getRegistre() != null) {
                resource.setRegistreInfo(objectMappingHelper.newInstanceMap(entity.getRegistre(), RegistreResource.class));
                List<ExpedientPeticioResourceEntity> expedientPeticioList = entity.getRegistre().getExpedientPeticions();
                if (!expedientPeticioList.isEmpty()) {
                    resource.setExpedientInfo(objectMappingHelper.newInstanceMap(Hibernate.unproxy(expedientPeticioList.get(0).getExpedient()), ExpedientResource.class));
                }
            }
        }
    }
    
    private class DocumentMetaDocPerspectiveApplicator implements PerspectiveApplicator<RegistreAnnexResourceEntity, RegistreAnnexResource> {
        @Override
        public void applySingle(String code, RegistreAnnexResourceEntity entity, RegistreAnnexResource resource) throws PerspectiveApplicationException {
            if (entity.getDocument() != null && entity.getDocument().getMetaDocument() != null) {
                resource.setDocumentMetaDocumentId(entity.getDocument().getMetaDocument().getId());
            }
        }
    }


    private class DescarregarAnnexReportGenerator implements ReportGenerator<RegistreAnnexResourceEntity, Serializable, Serializable> {

		@Override
		public void onChange(Serializable id, Serializable previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, Serializable target) {}

        @Override
        public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {
        	Document document = pluginHelper.arxiuDocumentConsultar(null, data.get(0).toString(), null, true, true);
            return new DownloadableFile(
            		document.getNom(),
            		document.getContingut().getTipusMime(),
            		document.getContingut().getContingut());
        }
		
		@Override
		public List<Serializable> generateData(String code, RegistreAnnexResourceEntity entity, Serializable params) throws ReportGenerationException {
            List<Serializable> parametres = new ArrayList<Serializable>();
            parametres.add(entity.getUuid());
            return parametres;
		}
    }
    
    private class ReintentarArxiuActionExecutor implements ActionExecutor<RegistreAnnexResourceEntity, ReintentarAnnexPendentForm, Serializable> {

		@Override
		public void onChange(Serializable id, ReintentarAnnexPendentForm previous, String fieldName, Object fieldValue,Map<String, AnswerValue> answers, String[] previousFieldNames, ReintentarAnnexPendentForm target) {}

		@Override
		public Serializable exec(String code, RegistreAnnexResourceEntity entity, ReintentarAnnexPendentForm params) throws ActionExecutionException {
			try {
				
				if (!params.isMassivo()) {
					expedientHelper.retryCreateDocFromAnnex(
							params.getIds().get(0),
							params.getMetaDocument().getId(),
							configHelper.getRolActual());
				} else {
					ExecucioMassivaDto dto = new ExecucioMassivaDto();
					dto.setTipus(ExecucioMassivaTipusDto.ADJUNTAR_ANNEXOS_PENDENTS);
					dto.setContingutIds(params.getIds());
					dto.setIdentificadorAuxiliar(params.getMetaDocument().getId());
					dto.setRolActual(configHelper.getRolActual());
					
			        String entitatActualCodi = configHelper.getEntitatActualCodi();
			        EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);
					
					execucioMassivaHelper.crearExecucioMassiva(entitat.getId(), dto, ElementTipusEnumDto.ANNEX);
				}

				int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
				return "{\"num\": \""+numElem+"\"}";
				
			} catch (Exception e) {
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/annexPeticio/ReintentarArxiuActionExecutor",e,ids,"massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), ids, code, message);
			}
		}
    }
}