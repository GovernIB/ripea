package es.caib.ripea.service.resourceservice;

import java.io.OutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

import com.turkraft.springfilter.FilterBuilder;
import com.turkraft.springfilter.parser.Filter;

import es.caib.plugins.arxiu.api.ContingutOrigen;
import es.caib.plugins.arxiu.api.Document;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientPeticioEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.resourceentity.ExpedientPeticioResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.RegistreAnnexResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.RegistreInteressatResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.RegistreResourceEntity;
import es.caib.ripea.persistence.entity.resourcerepository.MetaExpedientResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.MetaExpedientSequenciaResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.RegistreAnnexResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.RegistreResourceRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.MetaExpedientRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.service.base.service.BaseMutableResourceService;
import es.caib.ripea.service.helper.AnotacioDistribucioHelper;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.EmailHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.EventHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.ExecucioMassivaHelper;
import es.caib.ripea.service.helper.ExpedientHelper;
import es.caib.ripea.service.helper.ExpedientPeticioHelper;
import es.caib.ripea.service.helper.GrupHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.MetaDocumentHelper;
import es.caib.ripea.service.helper.PermisosPerAnotacions;
import es.caib.ripea.service.resourcehelper.AnotacioPermisosFiltreHelper;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.RegistreJustificantHelper;
import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.service.intf.base.exception.ActionExecutionException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException.AnswerValue;
import es.caib.ripea.service.intf.base.exception.PerspectiveApplicationException;
import es.caib.ripea.service.intf.base.exception.ReportGenerationException;
import es.caib.ripea.service.intf.base.exception.ResourceNotFoundException;
import es.caib.ripea.service.intf.base.model.DownloadableFile;
import es.caib.ripea.service.intf.base.model.FieldOption;
import es.caib.ripea.service.intf.base.model.ReportFileType;
import es.caib.ripea.service.intf.base.model.ResourceReference;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioAccioEnumDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioEstatEnumDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioEstatViewEnumDto;
import es.caib.ripea.service.intf.dto.InteressatAssociacioAccioEnum;
import es.caib.ripea.service.intf.dto.MetaDocumentPerDefecteEnumDto;
import es.caib.ripea.service.intf.dto.NtiTipoDocumentoEnumDto;
import es.caib.ripea.service.intf.dto.PermissionEnumDto;
import es.caib.ripea.service.intf.dto.SiNoEnumDto;
import es.caib.ripea.service.intf.model.ExpedientPeticioResource;
import es.caib.ripea.service.intf.model.ExpedientPeticioResource.AcceptarAnotacioForm;
import es.caib.ripea.service.intf.model.ExpedientPeticioResource.AfegirJustificantForm;
import es.caib.ripea.service.intf.model.ExpedientPeticioResource.RebutjarAnotacioForm;
import es.caib.ripea.service.intf.model.ExpedientPeticioResource.SubsanarAnnexosForm;
import es.caib.ripea.service.intf.model.MetaExpedientResource;
import es.caib.ripea.service.intf.model.NodeResource.MassiveAction;
import es.caib.ripea.service.intf.model.RegistreAnnexResource;
import es.caib.ripea.service.intf.model.RegistreInteressatResource;
import es.caib.ripea.service.intf.model.RegistreResource;
import es.caib.ripea.service.intf.registre.RegistreAnnexFirmaTipusEnum;
import es.caib.ripea.service.intf.registre.RegistreAnnexNtiEstadoElaboracionEnum;
import es.caib.ripea.service.intf.registre.RegistreAnnexNtiOrigenEnum;
import es.caib.ripea.service.intf.resourceservice.ExpedientPeticioResourceService;
import es.caib.ripea.service.intf.utils.RegistreJustificantUtils;
import es.caib.ripea.service.intf.utils.TempsTraca;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.intf.model.UsuariResource;
import es.caib.ripea.service.resourcehelper.PerspectivesLotHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpedientPeticioResourceServiceImpl extends BaseMutableResourceService<ExpedientPeticioResource, Long, ExpedientPeticioResourceEntity> implements ExpedientPeticioResourceService {

	private final ConfigHelper configHelper;
	private final PerspectivesLotHelper perspectivesLotHelper;
	private final PluginHelper pluginHelper;
	private final EventHelper eventHelper;
	private final EmailHelper emailHelper;
	private final ExcepcioLogHelper excepcioLogHelper;
	private final ExpedientPeticioHelper expedientPeticioHelper;
	private final AnotacioPermisosFiltreHelper anotacioPermisosFiltreHelper;
	private final EntityComprovarHelper entityComprovarHelper;
	private final MetaDocumentHelper metaDocumentHelper;
	private final ExpedientHelper expedientHelper;
	private final RegistreJustificantHelper registreJustificantHelper;
	private final MessageHelper messageHelper;
	private final AnotacioDistribucioHelper anotacioDistribucioHelper;
	private final ExecucioMassivaHelper execucioMassivaHelper;
	private final ExecucioMassivaContingutRepository execucioMassivaContingutRepository;

	private final OrganGestorRepository organGestorRepository;
	private final MetaExpedientRepository metaExpedientRepository;
	private final ExpedientPeticioRepository expedientPeticioRepository;
	private final ExpedientRepository expedientRepository;
	private final RegistreResourceRepository registreResourceRepository;
	private final GrupHelper grupHelper;

	private final RegistreAnnexResourceRepository registreAnnexResourceRepository;

	private final MetaExpedientSequenciaResourceRepository metaExpedientSequenciaResourceRepository;
	private final MetaExpedientResourceRepository metaExpedientResourceRepository;

    @PostConstruct
    public void init() {
        register(ExpedientPeticioResource.PERSPECTIVE_REGISTRE_CODE, new RegistrePerspectiveApplicator());
        register(ExpedientPeticioResource.PERSPECTIVE_JUSTIFICANT_CODE, new JustificantPerspectiveApplicator());
        register(ExpedientPeticioResource.PERSPECTIVE_ESTAT_VIEW_CODE, new EstatViewPerspectiveApplicator());
        register(ExpedientPeticioResource.PERSPECTIVE_EN_PROCES_ACTUALITZAR_ESTAT_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.ANOTACIO, ExecucioMassivaTipusDto.ACTUALITZAR_ESTAT_ANOTACIONS, ExpedientPeticioResource::setExecucioMassivaActualitzarEstatId));
        register(ExpedientPeticioResource.REPORT_DOWNLOAD_JUSTIFICANT, new DescarregarJustificantReportGenerator());
        register(ExpedientPeticioResource.ACTION_REVERT_REBUTJAR_ANOTACIO, new RevertRebutjarAnotacioActionExecutor());
        register(ExpedientPeticioResource.ACTION_REBUTJAR_ANOTACIO, new RebutjarAnotacioActionExecutor());
        register(ExpedientPeticioResource.ACTION_ACCEPTAR_ANOTACIO, new AcceptarAnotacioActionExecutor());
        register(ExpedientPeticioResource.ACTION_ESTAT_DISTRIBUCIO, new CanviEstatDistribucioActionExecutor());
        register(ExpedientPeticioResource.ACTION_CONSULTAR_I_GUARDAR, new ConsultarGuardarAnotacioPendentActionExecutor());
        register(ExpedientPeticioResource.PERSPECTIVE_ANNEXOS_ERROR_CODE, new AnnexosErrorPerspectiveApplicator());
        register(ExpedientPeticioResource.ACTION_SUBSANAR_ANNEXOS, new SubsanarAnnexosActionExecutor());
        register(ExpedientPeticioResource.ACTION_AFEGIR_JUSTIFICANT, new AfegirJustificantActionExecutor());

        register(ExpedientPeticioResource.Fields.metaExpedient, new MetaExpedientOnchangeLogicProcessor());
        register(null, new InitialOnChangeDocumentResourceLogicProcessor());
    }

    public class InitialOnChangeDocumentResourceLogicProcessor implements OnChangeLogicProcessor<ExpedientPeticioResource> {
		@Override
		public void onChange(Serializable id, ExpedientPeticioResource previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, ExpedientPeticioResource target) {
			setGrupsFromProcediment(previous.getMetaExpedient(), target);

			RegistreResourceEntity rre = registreResourceRepository.findById(previous.getRegistre().getId()).get();
			target.setRegistreExtracte(rre.getExtracte());
		}
    }

    private class MetaExpedientOnchangeLogicProcessor implements OnChangeLogicProcessor<ExpedientPeticioResource> {
		@Override
		public void onChange(Serializable id, ExpedientPeticioResource previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, ExpedientPeticioResource target) {
			setGrupsFromProcediment(fieldValue, target);
		}
    }

    private void setGrupsFromProcediment(Object fieldValue, ExpedientPeticioResource target) {

		if (fieldValue!=null) {

			ResourceReference<MetaExpedientResource, Long> metaExpRR = (ResourceReference<MetaExpedientResource, Long>)fieldValue;

			if (metaExpRR!=null && metaExpRR.getId()!=null) {

				String entitatActualCodi = configHelper.getEntitatActualCodi();
		        EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);

		        Long organGestorId = null;

		        if (configHelper.isRolActualTreballaAmbOrgan()) {
		        	OrganGestorEntity ogEntity	= organGestorRepository.findByEntitatIdAndCodi(
		        			entitat.getId(),
		        			configHelper.getOrganActualCodi());
		        	if (ogEntity!=null) {
		        		organGestorId = ogEntity.getId();
		        	}
		        }

		        List<GrupEntity> grupsProcediment = grupHelper.findGrups(entitat.getId(), organGestorId, metaExpRR.getId());
		        target.setMostrarGrups(grupsProcediment.size()>0);

			} else {
				target.setMostrarGrups(false);
			}
		} else {
			target.setMostrarGrups(false);
		}
    }

    @Override
    protected String additionalSpringFilter(String currentSpringFilter, String[] namedQueries) {
        List<Filter> filters = new ArrayList<>();

        Map<String, String> mapaNamedQueries =  Utils.namedQueriesToMap(namedQueries);

        //Selector d'anotacions del simulador de permisos: el superusuari ha de poder triar qualsevol anotació
        //de qualsevol entitat (no treballa amb entitat actual) sense que hi intervinguin els seus permisos ACL.
        //Per a qualsevol altre rol la named query s'ignora i s'aplica el filtre habitual.
        if (mapaNamedQueries.containsKey(UsuariResource.SIMULADOR_PERMISOS_NAMED_QUERY) && configHelper.isRolActualSuper()) {
        	List<Filter> filtresSimulador = filters.stream().filter(Objects::nonNull).collect(Collectors.toList());
        	return filtresSimulador.isEmpty() ? null : FilterBuilder.and(filtresSimulador).generate();
        }

        String entitatActualCodi = configHelper.getEntitatActualCodi();
        EntitatEntity entitat = TempsTraca.mesura("entityComprovarHelper.comprovarEntitat", () -> entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false));

        //El filtre per entitat s'aplica sempre (consulta genèrica i named queries),
        //excepte el llistat del menú "Consulta > Anotacions comunicades", que no filtra per entitat.
        if (!mapaNamedQueries.containsKey("CONSULTA_COMUNICADES")) {
	        filters.add(FilterBuilder.equal(
	        		ExpedientPeticioResource.Fields.registre + "." + RegistreResource.Fields.entitatCodi,
	        		entitat!=null?entitat.getUnitatArrel():"................................................................................"));
        }

    	if (!mapaNamedQueries.isEmpty()) {

    		if (mapaNamedQueries.containsKey("ESTAT_PENDENT")) {
    			filters.add(FilterBuilder.equal(ExpedientPeticioResource.Fields.estat, ExpedientPeticioEstatEnumDto.PENDENT));
    		}

    		if (mapaNamedQueries.containsKey("LLISTAT_ANOTACIONS")) {

    			String organActualCodi	 = configHelper.getOrganActualCodi();
    			String rolActual		 = configHelper.getRolActual();
    			TempsTraca.anota("rol " + rolActual);
    			TempsTraca.anota("organ " + organActualCodi);

    			//La part de permisos es defineix a AnotacioPermisosFiltreHelper, compartit amb el simulador
    			//de permisos del superusuari. Admin no aplica filtres de permisos.
    			if (anotacioPermisosFiltreHelper.isAplicaFiltrePermisos(rolActual)) {

	    			OrganGestorEntity ogEntity	= TempsTraca.mesura("organGestorRepository.findByEntitatIdAndCodi", () -> organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), organActualCodi));
					PermisosPerAnotacions permisosPerAnotacions = TempsTraca.mesura("expedientPeticioHelper.findPermisosPerAnotacions", () -> expedientPeticioHelper.findPermisosPerAnotacions(
							entitat.getId(),
							null, //UsuariActual, agafa el autenticat
							rolActual,
							ogEntity!=null?ogEntity.getId():null));

					filters.add(anotacioPermisosFiltreHelper.filtrePermisos(rolActual, permisosPerAnotacions));
    			}
    		} else if (mapaNamedQueries.containsKey("MASSIU_ANOTACIONS_ESTAT")) {
                filters.add(FilterBuilder.notEqual(ExpedientPeticioResource.Fields.estat, ExpedientPeticioEstatEnumDto.CREAT));
    		}
    	}

        List<Filter> result = filters.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        String filtreGenerat = result.isEmpty() ? null : TempsTraca.mesura("Filter.generate", () -> FilterBuilder.and(result).generate());
        if (filtreGenerat != null) TempsTraca.anota("additionalSpringFilter " + filtreGenerat.length() + " caracters");
        return filtreGenerat;
    }

    @Override
	public ExpedientPeticioResource update(Long id, ExpedientPeticioResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) throws ResourceNotFoundException {
    	try {
    		expedientPeticioHelper.canviarProcediment(
    				resource.getId(),
    				resource.getMetaExpedient().getId(),
    				resource.getGrup()!=null?resource.getGrup().getId():null);
    		return resource;
    	} catch (Exception ex) {
    		excepcioLogHelper.addExcepcio("/anotacio/"+resource.getId()+"/update", ex);
    	}
    	return null;
    }

    /** Ids dels registres de les anotacions (sense inicialitzar els proxies). */
    private static List<Long> registreIds(List<ExpedientPeticioResourceEntity> entities) {
        return entities.stream()
                .filter(entity -> entity.getRegistre() != null)
                .map(entity -> entity.getRegistre().getId())
                .distinct()
                .collect(Collectors.toList());
    }

    private class RegistrePerspectiveApplicator implements PerspectiveApplicator<ExpedientPeticioResourceEntity, ExpedientPeticioResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientPeticioResourceEntity> entities, List<ExpedientPeticioResource> resources) throws PerspectiveApplicationException {
            //Carrega d'una vegada els registres de la pàgina amb els seus interessats: els proxies i la col·lecció
            //d'interessats de cada fila es resolen des de la sessió sense una consulta per anotació.
            for (List<Long> lot: PerspectivesLotHelper.lots(registreIds(entities))) {
                registreResourceRepository.fetchAmbInteressats(lot);
            }
            for (int i = 0; i < entities.size(); i++) {
                applySingle(code, entities.get(i), resources.get(i));
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientPeticioResourceEntity entity, ExpedientPeticioResource resource) throws PerspectiveApplicationException {

        	RegistreResource rr = TempsTraca.mesura("mapeig registre (getRegistre lazy + newInstanceMap)", () -> objectMappingHelper.newInstanceMap(Hibernate.unproxy(entity.getRegistre()), RegistreResource.class));
        	resource.setRegistreInfo(rr);

        	try (TempsTraca.Tram tram = TempsTraca.inicia("registre.getInteressats (lazy) + mapeig")) {
        	if (entity.getRegistre().getInteressats()!=null) {
	            resource.getRegistreInfo().setInteressats(
	                    entity.getRegistre().getInteressats().stream()
	                            .map(interessat -> {
	                                RegistreInteressatResource interessatResource = objectMappingHelper.newInstanceMap(interessat, RegistreInteressatResource.class);
	                                return ResourceReference.<RegistreInteressatResource, Long>toResourceReference(interessatResource.getId(), interessatResource.getCodiNom());
	                            })
	                            .collect(Collectors.toList())
	            );
	            resource.getRegistreInfo().setInteressatsInfo(
	                    entity.getRegistre().getInteressats().stream()
	                            .map(this::toInteressatResum)
	                            .collect(Collectors.toList())
	            );
        	}
        	}

            //Només s'indica si hi ha justificant per incorporar. Les metadades es carreguen a la perspectiva
            //JUSTIFICANT, que consulta l'Arxiu i per això no es pot aplicar a cada fila d'un llistat.
            resource.setTeJustificant(TempsTraca.mesura("teJustificant (configHelper.getConfig)", () -> teJustificant(resource.getRegistreInfo().getJustificantArxiuUuid())));
            //Només una anotació acceptada (amb expedient) pot tenir pendent tornar a incorporar el justificant.
            resource.setTeJustificantAmbError(TempsTraca.mesura("getExpedient (lazy) + justificantError", () -> entity.getExpedient() != null && entity.getRegistre().getJustificantError() != null));
        }

        //Els representants no formen part dels interessats del registre: van dins de cada representat
        private RegistreResource.InteressatResum toInteressatResum(RegistreInteressatResourceEntity interessat) {
        	if (interessat == null) {
        		return null;
        	}
        	RegistreInteressatResource interessatResource = objectMappingHelper.newInstanceMap(
        			Hibernate.unproxy(interessat),
        			RegistreInteressatResource.class);
        	return new RegistreResource.InteressatResum(
        			interessatResource.getId(),
        			interessatResource.getTipus(),
        			interessatResource.getDocumentNumero(),
        			interessatResource.getNomComplet(),
        			interessatResource.getRepresentant(),
        			toInteressatResum(interessat.getRepresentant()));
        }
    }

    /**
     * Carrega les metadades del justificant de registre consultant-les a l'Arxiu. És una crida remota per
     * anotació: aquesta perspectiva només s'ha de demanar en obrir un detall (pestanya "Justificant" o
     * diàleg d'acceptació), mai des d'un llistat.
     */
    private class JustificantPerspectiveApplicator implements PerspectiveApplicator<ExpedientPeticioResourceEntity, ExpedientPeticioResource> {
        @Override
        public void applySingle(String code, ExpedientPeticioResourceEntity entity, ExpedientPeticioResource resource) throws PerspectiveApplicationException {

            if (entity.getRegistre() == null) {
                return;
            }
            //El justificant penja del registre, així que si la perspectiva es demana sense REGISTRE s'ha de mapar aquí.
            if (resource.getRegistreInfo() == null) {
                resource.setRegistreInfo(objectMappingHelper.newInstanceMap(Hibernate.unproxy(entity.getRegistre()), RegistreResource.class));
            }

            String justificantArxiuUuid = resource.getRegistreInfo().getJustificantArxiuUuid();
            if (!teJustificant(justificantArxiuUuid)) {
                return;
            }
            resource.setTeJustificant(true);
            resource.getRegistreInfo().setJustificant(TempsTraca.mesura("justificantArxiuConsultar (Arxiu)", () -> justificantArxiuConsultar(justificantArxiuUuid)));
        }
    }

    /**
     * Hi ha justificant a incorporar si el registre en té un a l'Arxiu i la incorporació està activada.
     * No fa cap consulta remota, per això la pot resoldre la perspectiva del llistat.
     */
    private boolean teJustificant(String justificantArxiuUuid) {
        return justificantArxiuUuid != null
                && Boolean.parseBoolean(configHelper.getConfig(PropertyConfig.INCORPORAR_JUSTIFICANT));
    }

    private RegistreAnnexResource justificantArxiuConsultar(String justificantArxiuUuid) {

    	RegistreAnnexResource justificant = new RegistreAnnexResource();
    	Document documentDetalls = pluginHelper.arxiuDocumentConsultar(
				null,
				justificantArxiuUuid,
				null,
				true,
				false);
    	justificant.setTitol(documentDetalls.getNom());
    	if (documentDetalls.getContingut()!=null) {
    		justificant.setTamany(documentDetalls.getContingut().getTamany());
    		justificant.setTipusMime(documentDetalls.getContingut().getTipusMime());
    	}
    	justificant.setObservacions(documentDetalls.getDescripcio());
    	//Millora: es fan conversions d'enumerats que no farien falta si la classe destí tengues com a tipus d'atribut la clase enum del origen
    	try {
    		ArxiuEstatEnumDto estatArxiu = ArxiuEstatEnumDto.valueOf(documentDetalls.getEstat().toString());
    		justificant.setAnnexArxiuEstat(estatArxiu);
    	} catch (Exception ex) {}
    	if (documentDetalls.getMetadades()!=null) {
    		String extensio = documentDetalls.getMetadades().getExtensio()!=null?documentDetalls.getMetadades().getExtensio().toString():".pdf";
    		justificant.setNom(documentDetalls.getNom()+extensio);
    		justificant.setNtiFechaCaptura(documentDetalls.getMetadades().getDataCaptura());
    		if (ContingutOrigen.ADMINISTRACIO.equals(documentDetalls.getMetadades().getOrigen())) {
    			justificant.setNtiOrigen(RegistreAnnexNtiOrigenEnum.ADMINISTRACIO);
    		} else {
    			justificant.setNtiOrigen(RegistreAnnexNtiOrigenEnum.CIUTADA);
    		}
    		try {
    			NtiTipoDocumentoEnumDto enumTD = NtiTipoDocumentoEnumDto.valueOf(documentDetalls.getMetadades().getTipusDocumental().name());
    			justificant.setNtiTipoDocumental(enumTD);
    		} catch (Exception ex) {}
    		justificant.setUuid(documentDetalls.getIdentificador());
    		if (documentDetalls.getFirmes() != null && !documentDetalls.getFirmes().isEmpty()) {
    			justificant.setFirmaPerfil(documentDetalls.getFirmes().get(0).getPerfil().name());
    			try {
    				RegistreAnnexFirmaTipusEnum enumTF = RegistreAnnexFirmaTipusEnum.valueOf(documentDetalls.getFirmes().get(0).getTipus().name());
    				justificant.setFirmaTipus(enumTF);
    			} catch (Exception ex) {}
    		}
    		try {
    			RegistreAnnexNtiEstadoElaboracionEnum enumEE = RegistreAnnexNtiEstadoElaboracionEnum.valueOf(documentDetalls.getMetadades().getEstatElaboracio().name());
    			justificant.setNtiEstadoElaboracion(enumEE);
    		} catch (Exception ex) {}
    	}
    	return justificant;
    }

    private class EstatViewPerspectiveApplicator implements PerspectiveApplicator<ExpedientPeticioResourceEntity, ExpedientPeticioResource> {
        @Override
        public void applySingle(String code, ExpedientPeticioResourceEntity entity, ExpedientPeticioResource resource) throws PerspectiveApplicationException {
            if (resource.getEstat() != null) {
                switch (resource.getEstat()) {
                    case PENDENT:
                        resource.setEstatView(ExpedientPeticioEstatViewEnumDto.PENDENT);
                        break;
                    case PROCESSAT_PENDENT:
                    case PROCESSAT_NOTIFICAT:
                        resource.setEstatView(ExpedientPeticioEstatViewEnumDto.ACCEPTAT);
                        break;
                    case REBUTJAT:
                        resource.setEstatView(ExpedientPeticioEstatViewEnumDto.REBUTJAT);
                        break;
                }
            }
        }
    }


    private class AnnexosErrorPerspectiveApplicator implements PerspectiveApplicator<ExpedientPeticioResourceEntity, ExpedientPeticioResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientPeticioResourceEntity> entities, List<ExpedientPeticioResource> resources) throws PerspectiveApplicationException {
            //Només les anotacions acceptades (amb expedient associat) poden tenir annexos en error pendents de subsanar.
            List<ExpedientPeticioResourceEntity> acceptades = entities.stream()
                    .filter(entity -> entity.getExpedient() != null && entity.getRegistre() != null)
                    .collect(Collectors.toList());
            Set<Long> registresAmbAnnexosAmbError = PerspectivesLotHelper.setPerLots(
                    registreIds(acceptades),
                    registreAnnexResourceRepository::findRegistreIdsAmbAnnexosAmbError);
            for (int i = 0; i < entities.size(); i++) {
                ExpedientPeticioResourceEntity entity = entities.get(i);
                if (entity.getExpedient() != null && entity.getRegistre() != null) {
                    resources.get(i).setTeAnnexosAmbError(registresAmbAnnexosAmbError.contains(entity.getRegistre().getId()));
                }
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientPeticioResourceEntity entity, ExpedientPeticioResource resource) throws PerspectiveApplicationException {
            applyMultiple(code, Collections.singletonList(entity), Collections.singletonList(resource));
        }
    }

    private class AcceptarAnotacioActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, AcceptarAnotacioForm, Serializable> {

        private Map<String, String> parseToMap(String input){
            String[] tokens = input.split(",", -1); // split preservando vacíos

            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < tokens.length - 1; i += 2) {
                String key = tokens[i].trim();
                String value = tokens[i + 1].trim();
                map.put(key, value);
            }
            return map;
        }

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<>();
            if (ExpedientPeticioResource.AcceptarAnotacioForm.Fields.tipusDocument.equals(fieldName)){
                MetaExpedientEntity metaExpedientEntity = metaExpedientRepository.findById(Long.parseLong(requestParameterMap.get("metaExpedientId")[0])).get();
            	List<MetaDocumentEntity>  metaDocsPermesos = metaDocumentHelper.findMetaDocumentsDisponiblesPerCreacio(
            			metaExpedientEntity.getEntitat(),
                        null,
                        metaExpedientEntity,
                        false);
            	if (metaDocsPermesos!=null) {
            		//Rebem per parametre els ids dels metadocuments ja utilitzats per algun dels annexes
                    Map<String, String> additionalOption = parseToMap(requestParameterMap.get("annexos")[0]);
                    String annex = requestParameterMap.get("annex")[0];

            		for (MetaDocumentEntity metaDoc: metaDocsPermesos) {
                        if ( metaDoc.isMultiple() ||
                                (
                                    !additionalOption.containsValue(String.valueOf(metaDoc.getId())) ||
                                    String.valueOf(metaDoc.getId()).equals(additionalOption.get(annex))
                                )
                        ) {
                            resultat.add(new FieldOption(metaDoc.getId().toString(), metaDoc.getNom()));
                        }
            		}
                    resultat.sort(Comparator.comparing(FieldOption::getDescription));
            	}
            }
            return resultat;
        }

        @Override
		public void onChange(Serializable id, AcceptarAnotacioForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, AcceptarAnotacioForm target) {
            if (fieldName!=null){
                switch (fieldName){
                    case AcceptarAnotacioForm.Fields.metaExpedient:
                        if (fieldValue != null) {
                            ResourceReference<MetaExpedientResource, Long> reference =
                                    (ResourceReference<MetaExpedientResource, Long>) fieldValue;
                            Optional<MetaExpedientResourceEntity> metaExpedientResourceOptional =
                                    metaExpedientResourceRepository.findById(reference.getId());

                            metaExpedientResourceOptional.ifPresent((metaExpedientResourceEntity) -> {
                                MetaExpedientResource metaExpedientResource =
                                        objectMappingHelper.newInstanceMap(metaExpedientResourceEntity, MetaExpedientResource.class);

                                if (metaExpedientResource.isGestioAmbGrupsActiva()) {
                                    target.setGestioAmbGrupsActiva(true);
                                } else {
                                    target.setGestioAmbGrupsActiva(false);
                                    target.setGrup(null);
                                }

                                if (previous.getAny() != null) {
                                    Optional<Long> sequencia = metaExpedientSequenciaResourceRepository
                                            .findValorByMetaExpedientAndAny(metaExpedientResourceEntity, previous.getAny());

                                    sequencia.ifPresentOrElse(
                                            (value) -> target.setSequencia(value + 1),
                                            () -> target.setSequencia(1L)
                                    );
                                }

                                if (metaExpedientResource.getOrganGestor() != null) {
                                    target.setOrganGestor(metaExpedientResource.getOrganGestor());
                                    target.setDisableOrganGestor(true);
                                } else {
                                    //Procediment comú
                                    target.setDisableOrganGestor(false);
                                }

                                Long metaDocJustificantId = metaDocumentJustificantId(metaExpedientResourceEntity.getId());
                                target.setMetaDocumentJustificantId(metaDocJustificantId);
                                target.setAnnexos(annexosReiniciats(previous.getAnnexos(), metaDocJustificantId));

                                actualitzarAccionsPermeses(target, metaExpedientResourceEntity.getId());
                            });
                        } else {
                            target.setGestioAmbGrupsActiva(false);
                            target.setOrganGestor(null);
                            target.setDisableOrganGestor(true);
                            target.setSequencia(null);
                            target.setMetaDocumentJustificantId(null);
                            target.setAnnexos(annexosReiniciats(previous.getAnnexos(), null));
                            //Sense procediment no es pot saber què es permet: s'ofereixen les dues accions.
                            target.setPotCrear(true);
                            target.setPotIncorporar(true);
                        }
                        break;
                    case AcceptarAnotacioForm.Fields.any:
                        if (fieldValue != null && previous.getMetaExpedient() != null) {
                            Optional<MetaExpedientResourceEntity> metaExpedientResourceOptional =
                                    metaExpedientResourceRepository.findById(previous.getMetaExpedient().getId());

                            metaExpedientResourceOptional.ifPresent((metaExpedientResourceEntity) -> {
                                MetaExpedientResource metaExpedientResource =
                                        objectMappingHelper.newInstanceMap(metaExpedientResourceEntity, MetaExpedientResource.class);
                                if (metaExpedientResource.getOrganGestor() != null) {
                                    Optional<Long> sequencia = metaExpedientSequenciaResourceRepository
                                            .findValorByMetaExpedientAndAny(metaExpedientResourceEntity, (Integer) fieldValue);

                                    sequencia.ifPresentOrElse(
                                            (value) -> target.setSequencia(value + 1),
                                            () -> target.setSequencia(1L)
                                    );
                                }
                            });
                        } else {
                            target.setSequencia(null);
                        }
                        break;
                }
            } else {
                if (previous.getAny() != null) {
                    onChange(id, previous, AcceptarAnotacioForm.Fields.any, previous.getAny(), answers, previousFieldNames, target);
                }
                if (previous.getMetaExpedient() != null) {
                    onChange(id, previous, AcceptarAnotacioForm.Fields.metaExpedient, previous.getMetaExpedient(), answers, previousFieldNames, target);
                }
                comprovarExpedientReferenciat(id, target);
            }
        }

        /**
         * Determina quines de les dues accions pot triar l'usuari sobre el procediment seleccionat i,
         * si només n'hi ha una, la deixa seleccionada. És l'equivalent de les crides
         * comprovarPermisCreate/comprovarPermisWrite que fa el JSP cada vegada que es canvia de
         * procediment (veure ExpedientPeticioController i expedientPeticioAccept.jsp), amb el mateix
         * criteri: els rols d'administrador d'entitat i d'òrgan tenen totes dues accions.
         * <p>
         * Si no se'n permet cap no s'amaga res —el formulari no pot quedar sense cap opció triable—,
         * igual que al JSP; l'execució de l'acció ja comprova els permisos pel seu compte.
         */
        private void actualitzarAccionsPermeses(AcceptarAnotacioForm target, Long metaExpedientId) {
            String rolActual = configHelper.getRolActual();
            boolean esAdministrador = RolHelper.isAdminOrAdminOrgan(rolActual);
            boolean potCrear = true;
            boolean potIncorporar = true;
            if (!esAdministrador) {
                EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(
                        configHelper.getEntitatActualCodi(), false, false, false, true, false);
                potCrear = entityComprovarHelper.tePermisMetaExpedient(entitat, metaExpedientId, PermissionEnumDto.CREATE);
                potIncorporar = entityComprovarHelper.tePermisMetaExpedient(entitat, metaExpedientId, PermissionEnumDto.WRITE);
                if (!potCrear && !potIncorporar) {
                    potCrear = true;
                    potIncorporar = true;
                }
            }
            target.setPotCrear(potCrear);
            target.setPotIncorporar(potIncorporar);
            if (potCrear != potIncorporar) {
                target.setAccio(potCrear ? ExpedientPeticioAccioEnumDto.CREAR : ExpedientPeticioAccioEnumDto.INCORPORAR);
            }
        }

        /**
         * En canviar de procediment els tipus de document ja triats deixen de ser vàlids —són del
         * procediment anterior i el desplegable els torna a carregar amb els del nou—, així que es buiden.
         * S'hi manté el joc de claus perquè les files de la graella no han canviat, i la del justificant
         * es torna a proposar amb el tipus per defecte del procediment nou.
         */
        private Map<Long, String> annexosReiniciats(Map<Long, String> annexos, Long metaDocumentJustificantId) {
            Map<Long, String> reiniciats = new HashMap<>();
            if (annexos != null) {
                annexos.keySet().forEach(annexId -> reiniciats.put(annexId, ""));
            }
            if (metaDocumentJustificantId != null && reiniciats.containsKey(ExpedientPeticioResource.ANNEX_ID_JUSTIFICANT)) {
                reiniciats.put(ExpedientPeticioResource.ANNEX_ID_JUSTIFICANT, String.valueOf(metaDocumentJustificantId));
            }
            return reiniciats;
        }

        /**
         * Id del tipus de document REGISTRE_JUSTIFICANT_ENTRADA del procediment, que el front proposa com a
         * valor per defecte de la fila del justificant. Retorna null si el procediment no en té o si no està
         * actiu: en aquest cas no sortiria a les opcions del desplegable ({@link #getOptions}) i el valor
         * proposat no seria seleccionable.
         */
        private Long metaDocumentJustificantId(Long metaExpedientId) {
            if (metaExpedientId == null) {
                return null;
            }
            //Si el procediment no te el tipus de document propi del justificant es crea ara. Cal fer-ho
            //en una transaccio a part perque l onChange dels formularis es de nomes lectura.
            MetaDocumentEntity metaDocument = metaDocumentHelper.getOrCreateMetaDocumentPerDefecteNewTransaction(
                    metaExpedientId,
                    MetaDocumentPerDefecteEnumDto.REGISTRE_JUSTIFICANT_ENTRADA);
            return metaDocument != null && metaDocument.isActiu() ? metaDocument.getId() : null;
        }

        /**
         * Si l'anotació porta informat un número d'expedient de referència, cerca l'expedient
         * amb aquest número dins el procediment de l'anotació. Si no el troba, deixa un missatge
         * d'avís al formulari perquè el front el mostri (equival al warning del JSP a
         * {@code ExpedientPeticioController.omplirModel}).
         */
        private void comprovarExpedientReferenciat(Serializable id, AcceptarAnotacioForm target) {
            if (id == null) {
                return;
            }
            ExpedientPeticioEntity expedientPeticio = expedientPeticioRepository.findById(Long.valueOf(id.toString())).orElse(null);
            if (expedientPeticio == null || expedientPeticio.getMetaExpedient() == null || expedientPeticio.getRegistre() == null) {
                return;
            }
            String expedientNumero = expedientPeticio.getRegistre().getExpedientNumero();
            if (expedientNumero == null || expedientNumero.isEmpty()) {
                return;
            }
            EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
            ExpedientEntity expedient = expedientRepository.findByEntitatAndMetaNodeAndNumero(
                    entitat,
                    expedientPeticio.getMetaExpedient(),
                    expedientNumero);
            if (expedient == null) {
                target.setExpedientNoTrobatMissatge(
                        messageHelper.getMessage("expedient.peticio.form.acceptar.expedient.noTorbat") + ": " + expedientNumero);
            }
        }

		@Override
		public Serializable exec(String code, ExpedientPeticioResourceEntity entity, AcceptarAnotacioForm params) throws ActionExecutionException {
			try {

				Long expedientPeticioId = entity.getId();
				String rolActual = configHelper.getRolActual();
                String entitatActualCodi = configHelper.getEntitatActualCodi();
                EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);
                boolean expCreatArxiuOk = true;
                Long expedientId = null;

                Map<String, InteressatAssociacioAccioEnum> interessatsAccionsMap = new HashMap<>();
                if (params.getInteressats()!=null && entity.getRegistre().getInteressats()!=null) {
                	for(Long interessatId: params.getInteressats()) {
                		for(RegistreInteressatResourceEntity registreInteressatResourceEntity: entity.getRegistre().getInteressats()) {
                			if (registreInteressatResourceEntity.getId().equals(interessatId)) {
                				interessatsAccionsMap.put(registreInteressatResourceEntity.getDocumentNumero(), InteressatAssociacioAccioEnum.ASSOCIAR);
                				break;
                			}
                		}
                	}
                }

				if (ExpedientPeticioAccioEnumDto.CREAR.equals(params.getAccio())) {
	                /**
	                 * ExpedientServiceImpl.create
	                 */
					expedientId = expedientHelper.create(
							entitatEntity.getId(),
							params.getMetaExpedient().getId(),
							null,
							params.getOrganGestor().getId(),
                            params.getAny(),
							params.getNewExpedientTitol(),
							expedientPeticioId,
							params.isAssociarInteressats(),
							interessatsAccionsMap,
							entity.getGrup()!=null?entity.getGrup().getId():null,
							rolActual,
							params.getPrioritat(),
							params.getPrioritatMotiu(),
							params.isSeguidor()?SiNoEnumDto.SI:SiNoEnumDto.NO);
				} else {
	                /**
	                 * ExpedientServiceImpl.incorporar
	                 */
					expedientId = params.getExpedient().getId();
					expedientHelper.relateExpedientWithPeticioAndSetAnnexosPendentNewTransaction(
							expedientPeticioId,
							params.getExpedient().getId(),
							rolActual,
							entitatEntity.getId(),
							params.isAssociarInteressats(),
							interessatsAccionsMap,
							params.isAgafarExpedient(),
							false);
				}

				//Crea l'expedient a arxiu amb les metadades dels interessats.
				expCreatArxiuOk = expedientHelper.arxiuPropagarExpedientAmbInteressatsNewTransaction(expedientId);

				// Carpetes per defecte del procediment: només en l'acció de crear (no en incorporar a un
				// expedient existent) i només si l'expedient s'ha propagat correctament a l'Arxiu (ja té
				// UUID). Un error creant-les no ha de fer fallar el processament de l'anotació.
				if (expCreatArxiuOk && ExpedientPeticioAccioEnumDto.CREAR.equals(params.getAccio())) {
					try {
						expedientHelper.crearCarpetesMetaExpedientNewTransaction(entitatEntity.getId(), expedientId);
					} catch (Exception e) {
						excepcioLogHelper.addExcepcio("/expedient/" + expedientId + "/crearCarpetesMetaExpedient", e);
						log.error("No s'han pogut crear les carpetes per defecte de l'expedient " + expedientId, e);
					}
				}

				if (expCreatArxiuOk) {

					expedientHelper.inicialitzarExpedientsWithImportacio();

					for (Map.Entry<Long, String> entry : params.getAnnexos().entrySet()) {
						try {

							if (entry.getKey()>0) {

								//És un annex
								Exception errorMoguentAnnex = expedientHelper.crearDocFromAnnex(
										expedientId,
										entry.getKey(),
										expedientPeticioId,
										Long.parseLong(entry.getValue()),
										rolActual);

								if (errorMoguentAnnex!=null) {
									expedientHelper.updateRegistreAnnexError(entry.getKey(), ExceptionUtils.getStackTrace(errorMoguentAnnex));
								}

							} else {

								//És un justificant
								String justificantArxiuUuid = entity.getRegistre().getJustificantArxiuUuid();
								if (justificantArxiuUuid != null && configHelper.getAsBoolean(PropertyConfig.INCORPORAR_JUSTIFICANT)) {
									//Mateix nom i títol que el procés automàtic, perquè el document sigui idèntic
									//s'incorpori per on s'incorpori i la detecció de duplicats funcioni entre vies.
									String registreIdentificador = entity.getRegistre().getIdentificador();
									expedientHelper.crearDocFromJustificantRegistreUuid(
											expedientId,
											justificantArxiuUuid,
											expedientPeticioId,
											Long.parseLong(entry.getValue()),
											RegistreJustificantUtils.nomFitxerJustificant(expedientPeticioId, registreIdentificador),
											RegistreJustificantUtils.titolJustificant(registreIdentificador));
								}
							}

						} catch (Exception e) {
							if (entry.getKey()>0) {
								expedientHelper.updateRegistreAnnexError(entry.getKey(), ExceptionUtils.getStackTrace(e));
							} else {
								//La clau del justificant (ANNEX_ID_JUSTIFICANT) no és cap annex: l'error es desa al registre.
								log.error("Error incorporant el justificant de l'anotació " + expedientPeticioId, e);
								expedientHelper.updateRegistreJustificantErrorNewTransaction(expedientPeticioId, ExceptionUtils.getStackTrace(e));
							}
						}
					}

					ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
					try {
						expedientHelper.notificarICanviEstatToProcessatNotificat(expedientPeticioEntity);
					} catch (Exception e) {
						expedientPeticioEntity.setEstatCanviatDistribucio(false);
						expedientHelper.updateNotificarError(expedientPeticioEntity.getId(), ExceptionUtils.getStackTrace(e)); // this will be replaced by expedientPeticioEntity.setPendentCanviarEstatDistribucio(true, false);
					}

					expedientHelper.updateRegistresImportats(expedientId, expedientPeticioEntity.getIdentificador());

					try {
						eventHelper.notifyAnotacionsPendents(emailHelper.dadesUsuarisAfectatsAnotacio(expedientPeticioId));
					} catch (Exception ex) {}

				} else {
					//Si ha donat error arxiu, marcam els annexos com a pendents
	                if (params.getAnnexos()!=null) {
	                	for (Map.Entry<Long, String> entry : params.getAnnexos().entrySet()) {
	                		if (entry.getKey()>0) {
		                		registreAnnexResourceRepository.findById(entry.getKey()).get().setError(
		                				"Annex no processat perque l'expedient no s'ha creat a l'Arxiu");
	                		} else if (entity.getRegistre().getJustificantArxiuUuid() != null
	                				&& configHelper.getAsBoolean(PropertyConfig.INCORPORAR_JUSTIFICANT)) {
	                			expedientHelper.updateRegistreJustificantErrorNewTransaction(
	                					expedientPeticioId,
	                					"Justificant no processat perque l'expedient no s'ha creat a l'Arxiu");
	                		}
	                	}
	                }
				}

				return objectMappingHelper.newInstanceMap(entity, ExpedientPeticioResource.class);

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/anotacio/"+entity.getId()+"/AcceptarAnotacioActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedientPeticio.acceptarAnotacio.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class SubsanarAnnexosActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, SubsanarAnnexosForm, Serializable> {

        private Map<String, String> parseToMap(String input) {
            String[] tokens = input.split(",", -1); // split preservant buits
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < tokens.length - 1; i += 2) {
                map.put(tokens[i].trim(), tokens[i + 1].trim());
            }
            return map;
        }

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<>();
            if (SubsanarAnnexosForm.Fields.tipusDocument.equals(fieldName)) {

                String entitatActualCodi = configHelper.getEntitatActualCodi();
                EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true, false);

                String annex = requestParameterMap.get("annex")[0];
                RegistreAnnexResourceEntity annexEntity = registreAnnexResourceRepository.findById(Long.parseLong(annex)).orElse(null);

                //L'expedient ja existeix (anotació acceptada). Si l'annex ja té document creat (només va fallar el
                //moviment a l'Arxiu) s'usen els meta-documents per a modificació, que inclouen el tipus actual del
                //document encara que la multiplicitat l'excluiria. Si no, els disponibles per creació dins l'expedient.
                List<MetaDocumentEntity> metaDocsPermesos;
                if (annexEntity != null && annexEntity.getDocument() != null) {
                    metaDocsPermesos = metaDocumentHelper.findActiusPerModificacio(entitat, annexEntity.getDocument().getId());
                } else {
                    Long expedientId = Long.parseLong(requestParameterMap.get("expedientId")[0]);
                    metaDocsPermesos = metaDocumentHelper.findActiusPerCreacio(entitat, expedientId, null, false);
                }

                if (metaDocsPermesos != null) {
                    //Rebem per paràmetre els ids dels meta-documents ja seleccionats per algun dels annexos
                    Map<String, String> additionalOption = parseToMap(requestParameterMap.get("annexos")[0]);

                    for (MetaDocumentEntity metaDoc : metaDocsPermesos) {
                        if (metaDoc.isMultiple() ||
                                (
                                    !additionalOption.containsValue(String.valueOf(metaDoc.getId())) ||
                                    String.valueOf(metaDoc.getId()).equals(additionalOption.get(annex))
                                )
                        ) {
                            resultat.add(new FieldOption(metaDoc.getId().toString(), metaDoc.getNom()));
                        }
                    }
                    resultat.sort(Comparator.comparing(FieldOption::getDescription));
                }
            }
            return resultat;
        }

        @Override
        public void onChange(Serializable id, SubsanarAnnexosForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, SubsanarAnnexosForm target) {}

        @Override
        public Serializable exec(String code, ExpedientPeticioResourceEntity entity, SubsanarAnnexosForm params) throws ActionExecutionException {
            String rolActual = configHelper.getRolActual();

            //Si el expedient no s'ha creat al arxiu, ha de crear-se abans de res.
            if (entity.getExpedient().getArxiuUuid()==null) {
            	expedientHelper.guardarExpedientArxiu(entity.getExpedient().getId());
            }

            Exception darrerError = null;
            for (Map.Entry<Long, String> entry : params.getAnnexos().entrySet()) {
                Long registreAnnexId = entry.getKey();
                Long metaDocumentId = (entry.getValue() != null && !entry.getValue().isEmpty()) ? Long.parseLong(entry.getValue()) : null;
                try {
                    //Per als annexos que ja tenen document es modifica el tipus abans de tornar a intentar el moviment.
                    Exception ex = expedientHelper.retryCreateDocFromAnnex(registreAnnexId, metaDocumentId, rolActual, true);
                    if (ex != null) {
                        darrerError = ex;
                    }
                } catch (Exception e) {
                    //Cada annex es processa de manera aïllada: un error no atura la resta.
                    darrerError = e;
                }
            }
            if (darrerError != null) {
                excepcioLogHelper.addExcepcio("/anotacio/" + entity.getId() + "/SubsanarAnnexosActionExecutor", darrerError);
                String message = messageHelper.getMessage("message.common.action.error") + ": " + ExceptionUtils.getRootCauseMessage(darrerError);
                throw new ActionExecutionException(getResourceClass(), entity.getId(), code, message);
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientPeticioResource.class);
        }
    }

    /**
     * Torna a intentar incorporar a l'expedient el justificant de registre d'una anotació acceptada, quan la
     * incorporació va fallar i l'error va quedar desat al registre (IPA_REGISTRE.JUSTIFICANT_ERROR). Si va bé,
     * l'error es buida; si torna a fallar, s'hi desa el nou error.
     */
    private class AfegirJustificantActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, AfegirJustificantForm, Serializable> {

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<>();
            if (AfegirJustificantForm.Fields.metaDocument.equals(fieldName)) {
                String[] expedientIdParam = requestParameterMap.get("expedientId");
                if (expedientIdParam != null && expedientIdParam.length > 0 && !expedientIdParam[0].isEmpty()) {
                    for (MetaDocumentEntity metaDoc : metaDocumentsDisponibles(Long.parseLong(expedientIdParam[0]))) {
                        resultat.add(new FieldOption(metaDoc.getId().toString(), metaDoc.getNom()));
                    }
                    resultat.sort(Comparator.comparing(FieldOption::getDescription));
                }
            }
            return resultat;
        }

        @Override
        public void onChange(Serializable id, AfegirJustificantForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, AfegirJustificantForm target) {
            //En obrir el diàleg es proposa el tipus de document propi del justificant, si es pot seleccionar.
            if (fieldName == null && id != null && previous.getMetaDocument() == null) {
                ExpedientPeticioEntity peticio = expedientPeticioRepository.findById(Long.valueOf(id.toString())).orElse(null);
                if (peticio == null || peticio.getExpedient() == null) {
                    return;
                }
                ExpedientEntity expedient = peticio.getExpedient();
                //Si el procediment no té el tipus de document propi del justificant es crea ara. Cal fer-ho en
                //una transacció a part perquè l'onChange dels formularis és de només lectura.
                MetaDocumentEntity metaDocJustificant = metaDocumentHelper.getOrCreateMetaDocumentPerDefecteNewTransaction(
                        expedient.getMetaExpedient().getId(),
                        MetaDocumentPerDefecteEnumDto.REGISTRE_JUSTIFICANT_ENTRADA);
                if (metaDocJustificant != null && metaDocumentsDisponibles(expedient.getId()).stream()
                        .anyMatch(metaDoc -> metaDoc.getId().equals(metaDocJustificant.getId()))) {
                    target.setMetaDocument(String.valueOf(metaDocJustificant.getId()));
                }
            }
        }

        /** Tipus de document actius amb què es pot crear un document dins l'expedient, com al subsanar annexos. */
        private List<MetaDocumentEntity> metaDocumentsDisponibles(Long expedientId) {
            EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
            List<MetaDocumentEntity> metaDocuments = metaDocumentHelper.findActiusPerCreacio(entitat, expedientId, null, false);
            return metaDocuments != null ? metaDocuments : new ArrayList<>();
        }

        @Override
        public Serializable exec(String code, ExpedientPeticioResourceEntity entity, AfegirJustificantForm params) throws ActionExecutionException {
            ExpedientPeticioEntity peticio = expedientPeticioRepository.findById(entity.getId()).orElse(null);
            if (peticio == null || peticio.getExpedient() == null || peticio.getRegistre() == null
                    || peticio.getRegistre().getJustificantArxiuUuid() == null || peticio.getRegistre().getJustificantError() == null) {
                throw new ActionExecutionException(getResourceClass(), entity.getId(), code,
                        messageHelper.getMessage("expedientPeticio.afegirJustificant.noPendent"));
            }
            try {
                //Si l'expedient no s'ha creat a l'Arxiu, s'ha de crear abans de res (com al subsanar annexos).
                if (peticio.getExpedient().getArxiuUuid() == null) {
                    Exception errorArxiu = expedientHelper.guardarExpedientArxiu(peticio.getExpedient().getId());
                    if (errorArxiu != null) {
                        throw errorArxiu;
                    }
                }
                //Si ja hi és (per exemple, incorporat pel procés massiu) no el torna a crear i només buida l'error.
                registreJustificantHelper.incorporarJustificantRegistreExpedient(
                        peticio.getId(),
                        peticio,
                        Long.parseLong(params.getMetaDocument()));
            } catch (Exception e) {
                expedientHelper.updateRegistreJustificantErrorNewTransaction(peticio.getId(), ExceptionUtils.getStackTrace(e));
                excepcioLogHelper.addExcepcio("/anotacio/" + entity.getId() + "/AfegirJustificantActionExecutor", e);
                throw new ActionExecutionException(getResourceClass(), entity.getId(), code,
                        messageHelper.getMessage("expedientPeticio.afegirJustificant.reject", new Object[]{ExceptionUtils.getRootCauseMessage(e)}));
            }
            notificarDistribucioSiPendent(peticio.getId());
            return objectMappingHelper.newInstanceMap(entity, ExpedientPeticioResource.class);
        }

        /**
         * Si l'anotació havia quedat pendent de notificar a Distribució (abans un error del justificant ho impedia
         * en crear l'expedient des del JSP) i ja no li queda cap annex amb error, es notifica com a processada.
         * Un error aquí no desfà la incorporació del justificant, que ja s'ha fet.
         */
        private void notificarDistribucioSiPendent(Long expedientPeticioId) {
            ExpedientPeticioEntity peticio = expedientPeticioRepository.getReferenceById(expedientPeticioId);
            if (!ExpedientPeticioEstatEnumDto.PROCESSAT_PENDENT.equals(peticio.getEstat())
                    || registreAnnexResourceRepository.countAnnexosAmbErrorByRegistreId(peticio.getRegistre().getId()) > 0) {
                return;
            }
            try {
                expedientHelper.notificarICanviEstatToProcessatNotificat(peticio);
            } catch (Exception e) {
                log.error("No s'ha pogut notificar a Distribució l'anotació " + expedientPeticioId + " com a processada", e);
                peticio.setEstatCanviatDistribucio(false);
                expedientHelper.updateNotificarError(expedientPeticioId, ExceptionUtils.getStackTrace(e));
            }
        }
    }

    private class RebutjarAnotacioActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, ExpedientPeticioResource.RebutjarAnotacioForm, Serializable> {

		@Override
		public void onChange(Serializable id, RebutjarAnotacioForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, RebutjarAnotacioForm target) {}

		@Override
		public Serializable exec(String code, ExpedientPeticioResourceEntity entity, RebutjarAnotacioForm params) throws ActionExecutionException {
			try {
				expedientPeticioHelper.rebutjar(entity.getId(), params.getMotiu());
				try {
					eventHelper.notifyAnotacionsPendents(entity.getId());
				} catch (Exception ex) {}
				return objectMappingHelper.newInstanceMap(entity, ExpedientPeticioResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/anotacio/"+entity.getId()+"/RebutjarAnotacioActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedientPeticio.rebutjarAnotacio.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class RevertRebutjarAnotacioActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, ExpedientPeticioResource.RebutjarAnotacioForm, Serializable> {

		@Override
		public void onChange(Serializable id, RebutjarAnotacioForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, RebutjarAnotacioForm target) {}

		@Override
		public Serializable exec(String code, ExpedientPeticioResourceEntity entity, RebutjarAnotacioForm params) throws ActionExecutionException {
			try {
				expedientPeticioHelper.revertirRebutjament(entity.getId(), params.getMotiu());
				try {
					eventHelper.notifyAnotacionsPendents(entity.getId());
				} catch (Exception ex) {}
				return objectMappingHelper.newInstanceMap(entity, ExpedientPeticioResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/anotacio/"+entity.getId()+"/RevertRebutjarAnotacioActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedientPeticio.revertRebutjarAnotacio.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class ConsultarGuardarAnotacioPendentActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, ExpedientPeticioResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				for (Long petId: params.getIds()) {
					anotacioDistribucioHelper.consultarIGuardarAnotacioPeticioPendent(petId, true);
				}
				int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
				return "{\"num\": \""+numElem+"\"}";
			} catch (Exception e) {
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/anotacio/ConsultarGuardarAnotacioPendentActionExecutor", e, ids, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), ids, code, message);
			} catch (Throwable e) {
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/anotacio/ConsultarGuardarAnotacioPendentActionExecutor", e, ids, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), ids, code, message);
			}
		}
    }

    private class CanviEstatDistribucioActionExecutor implements ActionExecutor<ExpedientPeticioResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, ExpedientPeticioResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				if (!params.isMassivo()) {
					//En teoria només hauria de arribar un element
					Exception exCanviEstat = expedientPeticioHelper.reintentarCanviEstatDistribucio(params.getIds().get(0));

					if (exCanviEstat!=null) {
						throw exCanviEstat;
					}

				} else {
					ExecucioMassivaDto dto = new ExecucioMassivaDto();
					dto.setTipus(ExecucioMassivaTipusDto.ACTUALITZAR_ESTAT_ANOTACIONS);
					dto.setContingutIds(params.getIds());
					dto.setRolActual(configHelper.getRolActual());

			        String entitatActualCodi = configHelper.getEntitatActualCodi();
			        EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);

			        execucioMassivaHelper.crearExecucioMassiva(entitat.getId(), dto, ElementTipusEnumDto.ANOTACIO);
				}

				int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
				return "{\"num\": \""+numElem+"\"}";

			} catch (Exception e) {
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/anotacio/CanviEstatDistribucioActionExecutor", e, ids, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), ids, code, message);
			}
		}
    }

    private class DescarregarJustificantReportGenerator implements ReportGenerator<ExpedientPeticioResourceEntity, Serializable, Serializable> {

    	@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {

    		try {

            	Document documentDetalls = pluginHelper.arxiuDocumentConsultar(
    					null,
    					data.get(0).toString(),
    					null,
    					true,
    					false);

        		String extensio = documentDetalls.getMetadades().getExtensio()!=null?documentDetalls.getMetadades().getExtensio().toString():".pdf";

                return new DownloadableFile(
            			documentDetalls.getNom()+extensio,
            			documentDetalls.getContingut().getTipusMime(),
            			documentDetalls.getContingut().getContingut());

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedientPeticio/"+data.get(1)+"/DescarregarJustificantReportGenerator", e);
				throw new ReportGenerationException(getResourceClass(), data.get(1).toString(), code, "expedientPeticio.justificant.reject");
			}
		}

		@Override
		public List<Serializable> generateData(String code, ExpedientPeticioResourceEntity entity, Serializable params) throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(entity.getRegistre().getJustificantArxiuUuid());
			parametres.add(entity.getId());
			return parametres;
		}

		@Override
		public void onChange(Serializable id, Serializable previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, Serializable target) {}
    }
}
