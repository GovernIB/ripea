package es.caib.ripea.service.resourceservice;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.time.chrono.ChronoLocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.turkraft.springfilter.FilterBuilder;
import com.turkraft.springfilter.parser.Filter;

import es.caib.plugins.arxiu.api.Expedient;
import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientEstatEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.entity.resourceentity.DadaResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.DocumentResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.ExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaDadaResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaDocumentResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourcerepository.AlertaResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.DocumentResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.ExpedientComentariResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.ExpedientResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.MetaExpedientEstatResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.MetaExpedientResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.MetaExpedientSequenciaResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.UsuariResourceRepository;
import es.caib.ripea.persistence.repository.ContingutMovimentRepository;
import es.caib.ripea.persistence.repository.ContingutRepository;
import es.caib.ripea.persistence.repository.DadaRepository;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaRepository;
import es.caib.ripea.persistence.repository.ExpedientEstatRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.MetaExpedientRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.plugin.registre.RespostaConsultaRegistre;
import es.caib.ripea.service.base.service.BaseMutableResourceService;
import es.caib.ripea.service.helper.ApplicationHelper;
import es.caib.ripea.service.helper.CacheHelper;
import es.caib.ripea.service.helper.CarpetaHelper;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.ContingutHelper;
import es.caib.ripea.service.helper.ContingutImportacioHelper;
import es.caib.ripea.service.helper.DocumentHelper;
import es.caib.ripea.service.helper.DominiHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.ExecucioMassivaHelper;
import es.caib.ripea.service.helper.ExpedientEstatHelper;
import es.caib.ripea.service.helper.ExpedientHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.MetaDocumentHelper;
import es.caib.ripea.service.helper.MetaExpedientHelper;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.ProcesSegonPlaHelper;
import es.caib.ripea.service.helper.ZipImportacioHelper;
import es.caib.ripea.service.intf.base.exception.ActionExecutionException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException.AnswerValue;
import es.caib.ripea.service.intf.base.exception.ArtifactNotFoundException;
import es.caib.ripea.service.intf.base.exception.PerspectiveApplicationException;
import es.caib.ripea.service.intf.base.exception.ReportGenerationException;
import es.caib.ripea.service.intf.base.exception.ResourceNotFoundException;
import es.caib.ripea.service.intf.base.model.BaseAuditableResource;
import es.caib.ripea.service.intf.base.model.DownloadableFile;
import es.caib.ripea.service.intf.base.model.FieldOption;
import es.caib.ripea.service.intf.base.model.FileReference;
import es.caib.ripea.service.intf.base.model.ReportFileType;
import es.caib.ripea.service.intf.base.model.ResourceReference;
import es.caib.ripea.service.intf.dto.ArxiuDetallDto;
import es.caib.ripea.service.intf.dto.CodiValorDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.DocumentEstatEnumDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaContingutDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaEstatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.FileNameOption;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.ImportacioRegistreParamsDto;
import es.caib.ripea.service.intf.dto.MultiplicitatEnumDto;
import es.caib.ripea.service.intf.dto.PermisosPerExpedientsDto;
import es.caib.ripea.service.intf.dto.PrioritatEnumDto;
import es.caib.ripea.service.intf.dto.ProcesSegonPlaTipusEnumDto;
import es.caib.ripea.service.intf.dto.ProgresImportacioSgdDto;
import es.caib.ripea.service.intf.dto.ProgresProcessamentZipDto;
import es.caib.ripea.service.intf.dto.ResultatConsultaDto;
import es.caib.ripea.service.intf.dto.SiNoEnumDto;
import es.caib.ripea.service.intf.dto.TipusRegistreEnumDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.exception.FirmaServidorException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.model.ContingutResource;
import es.caib.ripea.service.intf.model.DocumentResource;
import es.caib.ripea.service.intf.model.EntitatResource;
import es.caib.ripea.service.intf.model.ExpedientResource;
import es.caib.ripea.service.intf.model.ExpedientResource.CanviEstatExpedientFormAction;
import es.caib.ripea.service.intf.model.ExpedientResource.CanviPrioritatExpedientFormAction;
import es.caib.ripea.service.intf.model.ExpedientResource.CercaDocumentsFormAction;
import es.caib.ripea.service.intf.model.ExpedientResource.ExpedientFilterForm;
import es.caib.ripea.service.intf.model.ExpedientResource.ExportGenericForm;
import es.caib.ripea.service.intf.model.ExpedientResource.ExportarDocumentMassiu;
import es.caib.ripea.service.intf.model.ExpedientResource.ImportarDocumentsForm;
import es.caib.ripea.service.intf.model.ExpedientResource.ImportarDocumentsZipForm;
import es.caib.ripea.service.intf.model.ExpedientResource.ImportarExpedientFormAction;
import es.caib.ripea.service.intf.model.ExpedientResource.MassiveImportDocsAction;
import es.caib.ripea.service.intf.model.ExpedientResource.MoureTotFormAction;
import es.caib.ripea.service.intf.model.ExpedientResource.TancarExpedientFormAction;
import es.caib.ripea.service.intf.model.ImportacioZipDocument;
import es.caib.ripea.service.intf.model.InteressatResource;
import es.caib.ripea.service.intf.model.MetaExpedientEstatResource;
import es.caib.ripea.service.intf.model.MetaExpedientResource;
import es.caib.ripea.service.intf.model.NodeResource.MassiveAction;
import es.caib.ripea.service.intf.model.UsuariResource;
import es.caib.ripea.service.intf.resourceservice.ExpedientResourceService;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.utils.TempsTraca;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.resourcehelper.ExpedientPermisosFiltreHelper;
import es.caib.ripea.service.resourcehelper.inici.ConsultesInici;
import es.caib.ripea.service.resourcehelper.inici.ExpedientsPerTancarRecurs;
import es.caib.ripea.service.resourcehelper.inici.VisibilitatRecurs;
import es.caib.ripea.service.intf.utils.ZipDocumentExtractor;
import es.caib.ripea.service.permission.ExtendedPermission;
import es.caib.ripea.service.resourcehelper.ContingutResourceHelper;
import es.caib.ripea.service.resourcehelper.PerspectivesLotHelper;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpedientResourceServiceImpl extends BaseMutableResourceService<ExpedientResource, Long, ExpedientResourceEntity> implements ExpedientResourceService, VisibilitatRecurs<ExpedientResourceEntity>, ExpedientsPerTancarRecurs {

	private final EntitatRepository entitatRepository;
	private final ExpedientRepository expedientRepository;
	private final OrganGestorRepository organGestorRepository;
	private final ExpedientEstatRepository expedientEstatRepository;
	private final ExpedientPermisosFiltreHelper expedientPermisosFiltreHelper;
    private final DocumentResourceRepository documentResourceRepository;
	private final DadaRepository dadaRepository;
	private final ContingutRepository contingutRepository;
	private final ContingutMovimentRepository contingutMovimentRepository;

    private final UsuariResourceRepository usuariResourceRepository;
    private final UsuariRepository usuariRepository;
    private final ExpedientResourceRepository expedientResourceRepository;
    private final MetaExpedientResourceRepository metaExpedientResourceRepository;
    private final MetaExpedientSequenciaResourceRepository metaExpedientSequenciaResourceRepository;
    private final MetaExpedientRepository metaExpedientRepository;
    private final MetaExpedientEstatResourceRepository metaExpedientEstatResourceRepository;
    private final ExpedientComentariResourceRepository expedientComentariResourceRepository;
    private final AlertaResourceRepository alertaResourceRepository;
    private final ExecucioMassivaRepository execucioMassivaRepository;

    private final ContingutResourceHelper contingutResourceHelper;
    private final PerspectivesLotHelper perspectivesLotHelper;
    private final ConsultesInici consultesInici;
    private final ApplicationHelper applicationHelper;
    private final PluginHelper pluginHelper;
    private final CacheHelper cacheHelper;
    private final DominiHelper dominiHelper;
    private final ConfigHelper configHelper;
    private final CarpetaHelper carpetaHelper;
    private final ExpedientHelper expedientHelper;
    private final ExpedientEstatHelper expedientEstatHelper;
    private final MetaExpedientHelper metaExpedientHelper;
    private final ContingutHelper contingutHelper;
    private final ContingutImportacioHelper contingutImportacioHelper;
    private final DocumentHelper documentHelper;
    private final EntityComprovarHelper entityComprovarHelper;
    private final ExcepcioLogHelper excepcioLogHelper;
    private final ExecucioMassivaHelper execucioMassivaHelper;
    private final ExecucioMassivaContingutRepository execucioMassivaContingutRepository;
    private final MetaDocumentHelper metaDocumentHelper;
    private final ZipImportacioHelper zipImportacioHelper;
    private final MessageHelper messageHelper;
    private final AplicacioService aplicacioService;
    private final ProcesSegonPlaHelper procesSegonPlaHelper;

    /**
     * Accions que es poden executar sobre un expedient encara que tingui un procés en segon pla en curs (veure
     * artifactActionExec): les que no el modifiquen.
     */
    private static final Set<String> ACCIONS_PERMESES_AMB_PROCES_EN_CURS = new HashSet<>(Arrays.asList(
    		ExpedientResource.ACTION_MASSIVE_FOLLOW_CODE,
    		ExpedientResource.ACTION_MASSIVE_UNFOLLOW_CODE,
    		ExpedientResource.ACTION_CERCA_DOCUMENTS_CODE,
    		ExpedientResource.ACTION_GET_PROGRES_SGD,
    		ExpedientResource.ACTION_CANCEL_IMPORT_SGD,
    		ExpedientResource.ACTION_GET_PROGRES_ZIP,
    		ExpedientResource.ACTION_CANCEL_IMPORT_ZIP));

    @PostConstruct
    public void init() {

    	//Exportar docs a ZIP amb formulari previ. Massiu o individual.
    	register(ExpedientResource.REPORT_MASSIVE_EXPORT_PDF_CODE,	new ExportZipGenerator());
    	//Exportar info expedients a EXCEL sense formulari previ. Nomes massiu de moment.
        register(ExpedientResource.REPORT_MASSIVE_EXPORT_GENERIC,	new ExportGenericGenerator());
        //Genera els indexos dels expedients seleccionats en PDF i els comprimeix en ZIP. Nomes individual.
        register(ExpedientResource.REPORT_MASSIVE_EXPORT_INDEX_ENI, new ExportIndexEniGenerator());
        register(ExpedientResource.REPORT_PLANTILLA_EXCEL_INTERESSATS, 	new PlantillaExcelInteressatsReportGenerator());
        register(ExpedientResource.REPORT_PLANTILLA_DADES_CSV, 	new PlantillaDadesCsvReportGenerator());
        //Genera un Zip de los documentos seleccionados para un expediente concreto
        register(ExpedientResource.REPORT_EXPORT_SELECTED_DOCS, new ExportSelectedDocsGenerator());

        register(ExpedientResource.ACTION_MASSIVE_AGAFAR_CODE, new AgafarActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_ALLIBERAR_CODE, new AlliberarActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_RETORNAR_CODE, new RetornarActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_FOLLOW_CODE, new FollowActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_UNFOLLOW_CODE, new UnFollowActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_DELETE_CODE, new DeleteActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_REOBRIR_CODE, new ReobrirActionExecutor());
        register(ExpedientResource.ACTION_MASSIVE_IMPORT_DOCS, new ImportarDocumentsMassiu());
        register(ExpedientResource.ACTION_MASSIVE_RELACIONAR_CODE, new RelacionarActionExecutor());

        register(ExpedientResource.ACTION_TANCAR_CODE, new TancarActionExecutor());
        register(ExpedientResource.ACTION_CANVI_ESTAT_CODE, new CanviEstatActionExecutor());
        register(ExpedientResource.ACTION_CANVI_PRIORITAT_CODE, new CanviPrioritatActionExecutor());
        register(ExpedientResource.ACTION_IMPORTAR_CODE, new ImportarActionExecutor());
        register(ExpedientResource.ACTION_SYNC_ARXIU, new SincronitzarArxiuActionExecutor());
        register(ExpedientResource.ACTION_GUARDAR_ARXIU, new GuardarArxiuActionExecutor());
        register(ExpedientResource.ACTION_IMPORT_DOCS, new ImportarDocumentsArxiuActionExecutor());
        register(ExpedientResource.ACTION_IMPORT_INTE, new ImportarInteressatsRegistreActionExecutor());
        register(ExpedientResource.ACTION_GET_PROGRES_SGD, new GetProgresImportacioActionExecutor());
        register(ExpedientResource.ACTION_CANCEL_IMPORT_SGD, new CancelarImportSgdActionExecutor());
        register(ExpedientResource.ACTION_IMPORT_DOCS_ZIP, new ImportarDocumentsZipArxiuActionExecutor());
        register(ExpedientResource.ACTION_GET_PROGRES_ZIP, new GetProgresZipActionExecutor());
        register(ExpedientResource.ACTION_CANCEL_IMPORT_ZIP, new CancelarImportZipActionExecutor());
        register(ExpedientResource.ACTION_MOURE_TOT_CODE, new MoureTotActionExecutor());
        register(ExpedientResource.ACTION_CERCA_DOCUMENTS_CODE, new CercaDocumentsActionExecutor());

        register(ExpedientResource.PERSPECTIVE_BASE_CODE, new BasicPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_AVISOS_CODE, new AvisosPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_PERMIS_CONTINGUT, new PermisContingutPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_AMB_PINBAL_CODE, new AmbDocumentsPinbalPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_FOLLOWERS, new FollowersPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_COUNT, new CountPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_COUNT_RESUM, new CountResumPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_INTERESSATS_CODE, new InteressatsPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_ESTAT_CODE, new EstatPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_META_EXPEDIENT_CODE, new MetaExpedientPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_RELACIONAT_CODE, new RelacionatPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_ARXIU_EXPEDIENT, new ArxiuExpedientPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_NOTIFICACIONS_CADUCADES, new NotificacionsCaducadesPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_DOCUMENTS_NO_MOGUTS, new DocumentsNoMogutsPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_DOCUMENTS_OBLIGATORIS_TANCAR, new DocumentsObligatorisAlTancarPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_PATH_CODE, new PathPerspectiveApplicator());
        register(ExpedientResource.PERSPECTIVE_AUDIT_CODE, perspectivesLotHelper.auditoria());
        register(ExpedientResource.PERSPECTIVE_EN_PROCES_CANVI_ESTAT_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.EXPEDIENT, ExecucioMassivaTipusDto.CANVI_ESTAT, ExpedientResource::setExecucioMassivaCanviEstatId));
        register(ExpedientResource.PERSPECTIVE_EN_PROCES_TANCAMENT_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.EXPEDIENT, ExecucioMassivaTipusDto.TANCAMENT, ExpedientResource::setExecucioMassivaTancamentId));
        register(ExpedientResource.PERSPECTIVE_EN_PROCES_CUSTODIAR_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.EXPEDIENT, ExecucioMassivaTipusDto.CUSTODIAR_ELEMENTS_PENDENTS, ExpedientResource::setExecucioMassivaCustodiarId));
        register(ExpedientResource.PERSPECTIVE_PROCES_SEGON_PLA_CODE, new ProcesSegonPlaPerspectiveApplicator());

        register(ExpedientResource.Fields.metaExpedient, new MetaExpedientOnchangeLogicProcessor());
        register(ExpedientResource.Fields.any, new AnyOnchangeLogicProcessor());
        register(ExpedientResource.FILTER_CODE, new FilterOnchangeLogicProcessor());
        register(ExpedientResource.MASSIVE_CANVI_ESTAT_FILTER_CODE, new FilterOnchangeLogicProcessor());
    }

    @Override
    protected <P> Specification<P> toFindProcessedSpecification(
        String quickFilter,
        String filter,
        String[] namedFilters) {

		Specification<P> processedSpecification = getSpringFilterSpecification(
				TempsTraca.mesura("buildSpringFilterForQuickFilter", () -> buildSpringFilterForQuickFilter(
						getResourceClass(),
						null,
						quickFilter)));

		processedSpecification = appendSpecificationWithAnd(processedSpecification, getSpringFilterSpecification(filter));
		processedSpecification = appendSpecificationWithAnd(processedSpecification,
				getSpringFilterSpecification(
						TempsTraca.mesura("additionalSpringFilter", () -> additionalSpringFilter(filter, namedFilters))));
		processedSpecification = appendSpecificationWithAnd(processedSpecification,
				(Specification<P>)TempsTraca.mesura("additionalSpecification", () -> additionalSpecification(namedFilters)));

		if (namedFilters != null) {
			for (String namedFilter: namedFilters) {
				Specification<P> namedSpecification = null;
				String namedSpringFilter = namedQueryToSpringFilter(namedFilter);
				if (namedSpringFilter != null) {
					namedSpecification = getSpringFilterSpecification(namedSpringFilter);
				} else {
					namedSpecification = namedQueryToSpecification(namedFilter);
				}
				processedSpecification = appendSpecificationWithAnd(processedSpecification, namedSpecification);
			}
		}
		Specification<P> finalSpecification = processSpecification(processedSpecification);

		//Les accions massives no fan join amb cap col·lecció (ni els filtres del grid ni els d'additionalSpringFilter
		//ni els d'additionalSpecification): no hi pot haver files repetides i el DISTINCT no fa falta. A més, el
		//DISTINCT obliga Oracle a calcular totes les files abans de tallar la pàgina: al tancament massiu (120.000
		//expedients a RIPEA_PERF, 14/12/2026) la consulta de la pàgina passava de 33 s amb DISTINCT a 7-10 s sense.
		//Si s'afegeix un filtre sobre una col·lecció a les accions massives, cal tornar a aplicar el DISTINCT.
		boolean ambDistinct = !Utils.namedQueriesToMap(namedFilters).containsKey("MASSIVE_ACTION_QUERY");

		Specification<P> distinctSpecification = (root, query, criteriaBuilder) -> {
			if (finalSpecification!=null) {
				query.distinct(ambDistinct);
				return finalSpecification.toPredicate(root, query, criteriaBuilder);
			} else {
				return null;
			}
		};

		return distinctSpecification != null ? distinctSpecification : Specification.where(null);
    }

    /**
     * Consultes de la pantalla d'inici amb la visibilitat del llistat. Els permisos (additionalSpringFilter) es calculen un sol cop
     * per a totes les consultes (veure VisibilitatRecurs).
     */
    @Override
    @Transactional(readOnly = true)
    public <T> T ambVisibles(String[] namedQueries, Function<Specification<ExpedientResourceEntity>, T> consulta) {
        return consulta.apply(this.<ExpedientResourceEntity>toFindProcessedSpecification(null, null, namedQueries));
    }

    /**
     * Expedients més antics que l'acció massiva de tancament permet tancar: els mateixos que el seu llistat (named
     * queries MASSIVE_ACTION_QUERY + MASSIVE_ACTION_TANCAR) i amb la mateixa especificació, però ordenats per data de
     * creació i limitats a la base de dades.
     *
     * Abans es feia amb la JPQL del JSP (ExpedientRepository.CONSULTA_IDS_EXPEDIENTS_PER_TANCAMENT_MASSIU): els seus
     * filtres opcionals «(:esNull... = true or ...)» van com a variables d'enllaç i Oracle no els pot descartar en
     * preparar el pla. Amb el volum de RIPEA_PERF (16/12/2026) la consulta passava de 28 s i la llista sempre sortia
     * amb temps esgotat; la mateixa SQL sense aquests filtres en tarda ~6.
     *
     * No es carrega el procediment amb LEFT JOIN FETCH: amb aquest join, preparar el pla (hard parse) d'aquesta
     * consulta costava 23-28 s a Oracle (sense, 3,5 s) i el límit de temps la cancel·lava abans d'acabar de
     * preparar-lo, de manera que el pla no quedava mai guardat. El nom del procediment surt de la fórmula
     * metaExpedientNom de la mateixa select.
     */
    @Override
    @Transactional(readOnly = true)
    public <F> List<F> mesAnticsPerTancar(int maxim, Function<ExpedientResourceEntity, F> fila) {
        Specification<ExpedientResourceEntity> tancables = this.<ExpedientResourceEntity>toFindProcessedSpecification(
                null,
                null,
                new String[] { "MASSIVE_ACTION_QUERY", "MASSIVE_ACTION_TANCAR" });
        // Amb el límit de temps de la pantalla d'inici (el llistat de l'acció massiva no en té)
        return consultesInici.primeres(
                ExpedientResourceEntity.class,
                tancables,
                (root, cb) -> Arrays.asList(cb.asc(root.get("createdDate")), cb.asc(root.get("id"))),
                maxim).stream()
                .map(fila)
                .collect(Collectors.toList());
    }

    /** Amb l'acció massiva, els rols que no són administradors només hi veuen els expedients que tenen agafats. */
    private static boolean isNomesAgafatsAccioMassiva(String rolActual) {
        return RolHelper.isNotAdminNiAdminOrgan(rolActual);
    }

    @Override
    protected Sort processSort(Sort sort) {
        if (sort == null || sort.isUnsorted()) return sort;
        List<Sort.Order> orders = new ArrayList<>();
        for (Sort.Order order : sort) {
            if ("estatAdditional".equals(order.getProperty())) {
                // estatAdditional.id requereix JOIN amb DISTINCT i provoca ORA-01791 a Oracle.
                // estatAdditionalId mapeja la mateixa columna FK directament, sense JOIN.
                orders.add(order.withProperty("estatAdditionalId"));
            } else if ("agafatPer".equals(order.getProperty())) {
                // agafatPer.id requereix JOIN amb DISTINCT i provoca ORA-01791 a Oracle.
                // agafatPerCodi mapeja la mateixa columna FK directament, sense JOIN.
                orders.add(order.withProperty("agafatPerCodi"));
            } else if ("metaExpedient".equals(order.getProperty())) {
                // metaExpedient.nom requereix JOIN amb DISTINCT i provoca ORA-01791 a Oracle.
                // metaExpedientNom es una subconsulta escalar (@Formula), admesa dins l'ORDER BY
                // d'un SELECT DISTINCT, i ordena pel nom que realment es mostra a la columna
                // en comptes de per l'id del procediment.
                orders.add(order.withProperty("metaExpedientNom"));
            } else {
                orders.add(order);
            }
        }
        return Sort.by(orders);
    }

    @Override
    protected String additionalSpringFilter(String currentSpringFilter, String[] namedQueries) {

        Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());

        try {

            // En cas de no disposar d'entitat actual, filtrarem per un string "................................................................................"
            // amb una mida superior a la mida màxima del camp codi de manera que asseguram que no es retornin resultats un cop aplicat el filtre
            String entitatActualCodi = configHelper.getEntitatActualCodi();
            String organActualCodi	 = configHelper.getOrganActualCodi();
            String rolActual		 = configHelper.getRolActual();
            TempsTraca.anota("rol " + rolActual);
            TempsTraca.anota("organ " + organActualCodi);

            Filter filtreFrontAndEntitat = FilterBuilder.and(
                    FilterBuilder.equal(ContingutResource.Fields.entitat + "." + EntitatResource.Fields.codi,
                    		entitatActualCodi != null?entitatActualCodi:"................................................................................")
            );

        	Map<String, String> mapaNamedQueries =  Utils.namedQueriesToMap(namedQueries);
        	if (mapaNamedQueries.containsKey("WITHOUT_PERMISION_CHECK")) {
                return filtreFrontAndEntitat.generate();
        	}

        	//Selector d'expedients del simulador de permisos: el superusuari ha de poder triar qualsevol expedient
        	//de qualsevol entitat (no treballa amb entitat actual) sense que hi intervinguin els seus permisos ACL.
        	//Per a qualsevol altre rol la named query s'ignora i s'aplica el filtre habitual.
        	if (mapaNamedQueries.containsKey(UsuariResource.SIMULADOR_PERMISOS_NAMED_QUERY) && RolHelper.isSuper(rolActual)) {
        		//El filtre del client (currentSpringFilter) ja l'aplica la classe base (fase 5).
        		return FilterBuilder.equal(ContingutResource.Fields.esborrat, "0").generate();
        	}

        	EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true, false);
        	Filter filtreNoEliminats = FilterBuilder.and(FilterBuilder.equal(ContingutResource.Fields.esborrat, "0"));

        	//Expedients sobre els quals l'usuari pot escriure: mateix criteri de permisos que les accions
        	//massives (findPermesosAccioMassiva), sense restringir a un procediment concret. S'utilitza pels
        	//selectors d'expedient destí, on el destí pot ser d'un procediment diferent al de l'origen (#1888).
        	if (mapaNamedQueries.containsKey("PERMIS_ESCRIPTURA")) {

        		List<MetaExpedientEntity> procedimentsPermesos = metaExpedientHelper.findPermesosAccioMassiva(
        				entitatEntity.getId(),
        				rolActual);

        		if (procedimentsPermesos == null || procedimentsPermesos.isEmpty()) {
        			return FilterBuilder.equal("id", 0).generate();
        		}

        		List<Long> procedimentsPermesosIds = new ArrayList<Long>();
        		for (MetaExpedientEntity meePe: procedimentsPermesos) {
        			procedimentsPermesosIds.add(meePe.getId());
        		}

        		String procedimentId = ExpedientResource.Fields.metaExpedient + ".id";
        		Filter filtreProcedimentsPermesos = null;
        		List<String> permesosClausulesIn = Utils.getIdsEnGruposMil(procedimentsPermesosIds);
        		if (permesosClausulesIn!=null) {
        			for (String aux: permesosClausulesIn) {
        				if (aux != null && !aux.isEmpty()) {
        					filtreProcedimentsPermesos = FilterBuilder.or(filtreProcedimentsPermesos, Filter.parse(procedimentId + " IN (" + aux + ")"));
        				}
        			}
        		}

        		Filter filtrePermisEscriptura = FilterBuilder.and(
        				filtreFrontAndEntitat,
        				filtreProcedimentsPermesos,
        				filtreNoEliminats);

        		return filtrePermisEscriptura.generate();
        	}

        	if (mapaNamedQueries.containsKey("MASSIVE_ACTION_QUERY")) {

        		String codiUsuariActual = SecurityContextHolder.getContext().getAuthentication().getName();
        		boolean nomesAgafats = isNomesAgafatsAccioMassiva(rolActual);

        		List<MetaExpedientEntity> procedimentsPermesosAccioMass = metaExpedientHelper.findPermesosAccioMassiva(
        				entitatEntity.getId(),
        				rolActual);

        		if (procedimentsPermesosAccioMass!=null && procedimentsPermesosAccioMass.size()>0) {

        			List<Long> procedimentsPermesosAccioMassIds = new ArrayList<Long>();
        			for (MetaExpedientEntity meeAm: procedimentsPermesosAccioMass) {
        				procedimentsPermesosAccioMassIds.add(meeAm.getId());
        			}

	            	Filter filtreAgafatsUsuariActual = null;
	            	if (nomesAgafats) {
	            		String agafatPerCodi = ExpedientResource.Fields.agafatPer + "." + UsuariResource.Fields.codi;
	            		filtreAgafatsUsuariActual = Filter.parse(agafatPerCodi+":'" + codiUsuariActual +  "'");
	            	}

	            	Filter filtreArxiuPendents = null;
	            	if (mapaNamedQueries.containsKey("MASSIVE_ARXIU_PENDENT")) {
	            		filtreArxiuPendents = FilterBuilder.or(
        					Filter.parse(ContingutResource.Fields.arxiuUuid+" IS NULL"),
        					Filter.parse(ExpedientResource.Fields.arxiuPropagat + "!true")
        				);
	            	}

	            	//El filtre del front nomes inclou estat=OBERT si filtres, no per defecte
	            	Filter filtreNoTancats = FilterBuilder.and(FilterBuilder.equal(ExpedientResource.Fields.estat, ExpedientEstatEnumDto.OBERT));

	            	//Procediments permesos per a l'acció massiva. Amb MASSIVE_ACTION_TANCAR, les condicions de documents
	            	//i metadades per poder tancar l'expedient les afegeix additionalSpecification dins la mateixa select.
	            	Filter filtreProcedimentPermesosAccioMass = null;
	            	String procedimentId = ExpedientResource.Fields.metaExpedient + ".id";
	            	List<String> permesosClausulesIn = Utils.getIdsEnGruposMil(procedimentsPermesosAccioMassIds);
	            	if (permesosClausulesIn!=null) {
	        	        for (String aux: permesosClausulesIn) {
	        		        if (aux != null && !aux.isEmpty()) {
	        		        	filtreProcedimentPermesosAccioMass = FilterBuilder.or(filtreProcedimentPermesosAccioMass, Filter.parse(procedimentId + " IN (" + aux + ")"));
	        		        }
	        	        }
	            	}

	            	Filter filtreAccioMassiva = FilterBuilder.and(
	            			filtreProcedimentPermesosAccioMass,
	            			filtreAgafatsUsuariActual,
	            			filtreFrontAndEntitat,
	            			filtreArxiuPendents,
	            			filtreNoTancats,
	            			filtreNoEliminats);

	            	return filtreAccioMassiva.generate();

        		} else {
        			return FilterBuilder.equal("id", 0).generate();
        		}
        	}

            OrganGestorEntity ogEntity	= organGestorRepository.findByEntitatIdAndCodi(entitatEntity.getId(), organActualCodi);

    		PermisosPerExpedientsDto permisosPerExpedients = expedientHelper.findPermisosPerExpedients(
    				entitatEntity.getId(),
    				rolActual,
    				ogEntity!=null?ogEntity.getId():null);

    		//Si no es té permis per cap banda, no retornam resultats
    		if (expedientPermisosFiltreHelper.isCapPermis(permisosPerExpedients, rolActual)) {
    			return FilterBuilder.equal("id", 0).generate();
    		}

			//Les vies (OR que concedeixen) i les restriccions (AND que retallen) es defineixen a
			//ExpedientPermisosFiltreHelper, compartit amb el simulador de permisos del superusuari i
			//amb els llistats d'enviaments (Portafirmes i NOTIB), que el reutilitzen amb prefix "expedient.".
			Filter filtreResultat = FilterBuilder.and(
					filtreFrontAndEntitat,
					filtreNoEliminats,
					expedientPermisosFiltreHelper.filtrePermisos(permisosPerExpedients, rolActual, ""));

			return filtreResultat.generate();

    	} catch (Exception e) {
    		applicationHelper.stopTimer(sample, "METRICS@Subsystem_Expedient.list", "resultado", "error");
    		throw e;
    	}
    }

    @Override
    protected Specification<ExpedientResourceEntity> additionalSpecification(String[] namedQueries) {
    	Map<String, String> mapaNamedQueries = Utils.namedQueriesToMap(namedQueries);
    	if (mapaNamedQueries.containsKey("MASSIVE_ACTION_QUERY") && mapaNamedQueries.containsKey("MASSIVE_ACTION_TANCAR")) {
    		return expedientsTancablesSpecification();
    	}
    	return null;
    }

    /**
     * Expedients que es poden tancar (acció massiva de tancament). Són les condicions de documents i metadades de
     * ExpedientRepository.findIdsExpedientsPerTancamentMassiu (JSP), aplicades dins la mateixa select del llistat.
     * Abans s'obtenien els ids amb aquella consulta i s'afegien al filtre com a "id IN (...)": amb volum (~99.000
     * expedients a PRO, 11/12/2026) la SQL superava els límits d'Oracle (ORA-00913) i el llistat retornava un 500.
     * Els "(select count(...)) = 0" i "> 0" de la consulta del JSP aquí són NOT EXISTS i EXISTS (equivalents, però
     * la base de dades s'atura a la primera fila trobada). Els "not in" interiors es mantenen tal qual per no canviar
     * el resultat. L'entitat, l'estat obert, no esborrat, els procediments permesos i "només agafats" ja els aplica
     * additionalSpringFilter. Si es canvia alguna condició, cal canviar-la també a la consulta del JSP.
     */
    private Specification<ExpedientResourceEntity> expedientsTancablesSpecification() {
    	return (root, query, cb) -> {
    		//Cap document en procés de firma
    		Subquery<Long> documentsEnFirma = query.subquery(Long.class);
    		Root<DocumentResourceEntity> documentEnFirma = documentsEnFirma.from(DocumentResourceEntity.class);
    		documentsEnFirma.select(documentEnFirma.<Long>get("id")).where(
    				cb.equal(documentEnFirma.get("expedient").get("id"), root.get("id")),
    				documentEnFirma.get("estat").in(
    						DocumentEstatEnumDto.FIRMA_PENDENT,
    						DocumentEstatEnumDto.FIRMA_PENDENT_VIAFIRMA,
    						DocumentEstatEnumDto.FIRMA_PARCIAL));
    		//Almenys un document no esborrat
    		Subquery<Long> documentsNoEsborrats = query.subquery(Long.class);
    		Root<DocumentResourceEntity> documentNoEsborrat = documentsNoEsborrats.from(DocumentResourceEntity.class);
    		documentsNoEsborrats.select(documentNoEsborrat.<Long>get("id")).where(
    				cb.equal(documentNoEsborrat.get("expedient").get("id"), root.get("id")),
    				cb.equal(documentNoEsborrat.get("esborrat"), 0));
    		//Cap document sense tipus de document
    		Subquery<Long> documentsSenseTipus = query.subquery(Long.class);
    		Root<DocumentResourceEntity> documentSenseTipus = documentsSenseTipus.from(DocumentResourceEntity.class);
    		documentsSenseTipus.select(documentSenseTipus.<Long>get("id")).where(
    				cb.equal(documentSenseTipus.get("expedient").get("id"), root.get("id")),
    				cb.isNull(documentSenseTipus.get("metaDocument")));
    		//Cap metadada obligatòria i activa del procediment sense valor a l'expedient
    		Subquery<Long> metaDadesSenseValor = query.subquery(Long.class);
    		Root<MetaDadaResourceEntity> metaDada = metaDadesSenseValor.from(MetaDadaResourceEntity.class);
    		Subquery<Long> metaDadesAmbValor = metaDadesSenseValor.subquery(Long.class);
    		Root<DadaResourceEntity> dada = metaDadesAmbValor.from(DadaResourceEntity.class);
    		metaDadesAmbValor.select(dada.get("metaDada").<Long>get("id")).where(
    				cb.equal(dada.get("node").get("id"), root.get("id")));
    		metaDadesSenseValor.select(metaDada.<Long>get("id")).where(
    				cb.isTrue(metaDada.<Boolean>get("activa")),
    				cb.equal(metaDada.get("metaNode").get("id"), root.get("metaNode").get("id")),
    				metaDada.get("multiplicitat").in(MultiplicitatEnumDto.M_1, MultiplicitatEnumDto.M_1_N),
    				cb.not(metaDada.get("id").in(metaDadesAmbValor)));
    		//Cap tipus de document obligatori del procediment sense cap document a l'expedient
    		Subquery<Long> metaDocumentsSenseDocument = query.subquery(Long.class);
    		Root<MetaDocumentResourceEntity> metaDocument = metaDocumentsSenseDocument.from(MetaDocumentResourceEntity.class);
    		Subquery<Long> metaDocumentsAmbDocument = metaDocumentsSenseDocument.subquery(Long.class);
    		Root<DocumentResourceEntity> documentAmbTipus = metaDocumentsAmbDocument.from(DocumentResourceEntity.class);
    		metaDocumentsAmbDocument.select(documentAmbTipus.get("metaNode").<Long>get("id")).where(
    				cb.equal(documentAmbTipus.get("expedient").get("id"), root.get("id")));
    		metaDocumentsSenseDocument.select(metaDocument.<Long>get("id")).where(
    				cb.equal(metaDocument.get("metaExpedient").get("id"), root.get("metaExpedient").get("id")),
    				metaDocument.get("multiplicitat").in(MultiplicitatEnumDto.M_1, MultiplicitatEnumDto.M_1_N),
    				cb.not(metaDocument.get("id").in(metaDocumentsAmbDocument)));
    		return cb.and(
    				cb.not(cb.exists(documentsEnFirma)),
    				cb.exists(documentsNoEsborrats),
    				cb.not(cb.exists(documentsSenseTipus)),
    				cb.not(cb.exists(metaDadesSenseValor)),
    				cb.not(cb.exists(metaDocumentsSenseDocument)));
    	};
    }

    @Override
    public ExpedientResource create(ExpedientResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) {
    	try {
    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

			Long expedientId = expedientHelper.create(
					entitatEntity.getId(),
					resource.getMetaExpedient().getId(), //Not pot ser null
					null,
					resource.getOrganGestor().getId(), //Not pot ser null
					resource.getAny(),
					resource.getNom(),
					null,
					false,
					null,
					resource.getGrup()!=null?resource.getGrup().getId():null,
					configHelper.getRolActual(),
					resource.getPrioritat(),
					resource.getPrioritatMotiu(),
					resource.isAsignarSeguidor()?SiNoEnumDto.SI:SiNoEnumDto.NO);

			boolean expCreatArxiuOk = expedientHelper.arxiuPropagarExpedientAmbInteressatsNewTransaction(expedientId);

			// Carpetes per defecte del procediment: només si l'expedient s'ha propagat correctament a
			// l'Arxiu (ja té UUID). Un error creant-les no ha de fer fallar la creació de l'expedient.
			if (expCreatArxiuOk) {
				try {
					expedientHelper.crearCarpetesMetaExpedientNewTransaction(entitatEntity.getId(), expedientId);
				} catch (Exception e) {
					excepcioLogHelper.addExcepcio("/expedient/" + expedientId + "/crearCarpetesMetaExpedient", e);
					log.error("No s'han pogut crear les carpetes per defecte de l'expedient " + expedientId, e);
				}
			}

			ExpedientResource resultat = new ExpedientResource();
			resultat.setId(expedientId);
			resultat.setNom(resource.getNom());
			return resultat;

    	} catch (Exception ex) {
    		excepcioLogHelper.addExcepcio("/expedient/create", ex);
    		throw ex;
    	}
    }

    @Override
	public ExpedientResource update(Long id, ExpedientResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) throws ResourceNotFoundException {
    	try {
    		procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, id);
    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
    		entityComprovarHelper.comprovarEstatExpedient(entitatEntity.getId(), id, ExpedientEstatEnumDto.OBERT);
    		String rolActual = configHelper.getRolActual();
    		ExpedientEntity expedient = entityComprovarHelper.comprovarExpedient(id, false, false, true, false, false, rolActual);
    		expedient = expedientHelper.updateExpedient(
    				expedient,
    				resource.getNom(),
    				resource.getAny(),
    				resource.getOrganGestor()!=null?resource.getOrganGestor().getId():null,
    				rolActual,
    				resource.getGrup()!=null?resource.getGrup().getId():null,
    				resource.getPrioritat(),
    				resource.getPrioritatMotiu());
    		contingutHelper.arxiuPropagarModificacio(expedient);
    		return resource;
    	} catch (Exception ex) {
    		excepcioLogHelper.addExcepcio("/expedient/update", ex);
    		throw ex;
    	}
    }

    /**
     * Cap acció pot modificar un expedient mentre s'hi executa un procés en segon pla (p.ex. el tancament llançat
     * per un altre usuari). La comprovació es fa aquí, abans de l'executor, perquè la majoria d'accions no passen per
     * les comprovacions de contingut modificable del ContingutHelper.
     *
     * Es comprova l'expedient de l'acció (id) o, en les accions individuals que el passen com a llista d'un sol
     * element, els ids del formulari. Les accions massives (massivo=true) no es comproven aquí: en segon pla, cada
     * element falla per separat en arribar a les comprovacions del helper.
     */
    @Override
    @Transactional
    public <P extends Serializable> Serializable artifactActionExec(Long id, String code, P params) throws ArtifactNotFoundException, ActionExecutionException {
    	if (!ACCIONS_PERMESES_AMB_PROCES_EN_CURS.contains(code)) {
    		List<Long> expedientIds = new ArrayList<>();
    		if (id != null) {
    			expedientIds.add(id);
    		} else if (params instanceof MassiveAction && !((MassiveAction)params).isMassivo() && ((MassiveAction)params).getIds() != null) {
    			expedientIds.addAll(((MassiveAction)params).getIds());
    		}
    		for (Long expedientId: expedientIds) {
    			try {
    				procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, expedientId);
    			} catch (ValidationException ex) {
    				throw new ActionExecutionException(getResourceClass(), expedientId, code, ex.getMessage());
    			}
    		}
    	}
    	return super.artifactActionExec(id, code, params);
    }

    private class AmbDocumentsPinbalPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            List<MetaDocumentEntity> metaDocuments = TempsTraca.mesura("metaDocumentHelper.findMetaDocumentsPinbalDisponiblesPerCreacio", () -> metaDocumentHelper.findMetaDocumentsPinbalDisponiblesPerCreacio(entity.getId()));
            resource.setAmbDocumentsPinbal(metaDocuments!=null && !metaDocuments.isEmpty());
        }
    }

    private void aplicarDocumentsFaltants(ExpedientEntity expedientEntity, ExpedientResource resource) {
        try (TempsTraca.Tram tram = TempsTraca.inicia("aplicarDocumentsFaltants")) {
        resource.setMetaDocumentsFaltants(TempsTraca.mesura("EntityComprovarHelper.getNomsDocumentsFaltants", () -> EntityComprovarHelper.getNomsDocumentsFaltants(resource.getErrors())));
        resource.setPotTancarAmbDocumentsFaltants(TempsTraca.mesura("entityComprovarHelper.comprovarSiEsPotTancarAmbDocumentsFaltants", () -> entityComprovarHelper.comprovarSiEsPotTancarAmbDocumentsFaltants(expedientEntity, resource.getErrors())));
        }
    }

    /**
     * Carrega d'una vegada les entitats ExpedientEntity (les que fan servir els helpers) dels expedients de la pàgina.
     * Les cerques posteriors per id dins la mateixa transacció (també les dels helpers de permisos) ja no van a BD.
     */
    private Map<Long, ExpedientEntity> findExpedientEntities(List<Long> expedientIds) {
        Map<Long, ExpedientEntity> expedients = new HashMap<>();
        for (List<Long> lot: PerspectivesLotHelper.lots(expedientIds)) {
            for (ExpedientEntity expedient: expedientRepository.findAllById(lot)) {
                expedients.put(expedient.getId(), expedient);
            }
        }
        return expedients;
    }

    /**
     * Carrega d'una vegada els procediments dels expedients (entitat de recurs i entitat de negoci) perquè els proxies
     * lazy de cada fila es resolguin des de la sessió sense una consulta per procediment.
     */
    private void carregarProcediments(List<ExpedientResourceEntity> entities) {
        Set<Long> metaExpedientIds = entities.stream()
                .map(ExpedientResourceEntity::getMetaExpedientId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        for (List<Long> lot: PerspectivesLotHelper.lots(metaExpedientIds)) {
            metaExpedientResourceRepository.findAllById(lot);
            metaExpedientRepository.findAllById(lot);
        }
    }

    /**
     * Els indicadors de notificacions i portafirmes van per cache (CacheHelper) i es consulten per fila; la resta
     * (expedient, alertes) es carrega per lots per a tota la pàgina.
     */
    private class AvisosPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            List<Long> expedientIds = PerspectivesLotHelper.ids(entities);
            Map<Long, ExpedientEntity> expedients = findExpedientEntities(expedientIds);
            //Mateix criteri que la col·lecció ContingutResourceEntity.alertes (només les no llegides)
            Map<Long, Long> numAlertes = PerspectivesLotHelper.mapPerLots(expedientIds, alertaResourceRepository::countNoLlegidesByContingutIds);
            for (int i = 0; i < entities.size(); i++) {
                ExpedientResourceEntity entity = entities.get(i);
                ExpedientResource resource = resources.get(i);
                ExpedientEntity expedientEntity = expedients.get(entity.getId());
                resource.setErrors(cacheHelper.findErrorsValidacioPerNode(entity.getId()));
                resource.setValid(resource.getErrors().isEmpty());
                resource.setErrorLastEnviament(cacheHelper.hasEnviamentsPortafirmesAmbErrorPerExpedient(expedientEntity));
                resource.setErrorLastNotificacio(cacheHelper.hasNotificacionsAmbErrorPerExpedient(expedientEntity));
                resource.setAmbEnviamentsPendents(cacheHelper.hasEnviamentsPortafirmesPendentsPerExpedient(expedientEntity.getId()));
                resource.setAmbNotificacionsPendents(cacheHelper.hasNotificacionsPendentsPerExpedient(expedientEntity));
                resource.setNumAlert(numAlertes.getOrDefault(entity.getId(), 0L).intValue());
                aplicarDocumentsFaltants(expedientEntity, resource);
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            applyMultiple(code, Collections.singletonList(entity), Collections.singletonList(resource));
        }
    }

    /**
     * Les comprovacions de documents, seguidor i execució massiva es fan amb una consulta per lot per a tota la pàgina.
     * Les de permisos (comprovarPermisExpedient, comprovarSiEsPotModificarExpedient) i les que van per cache
     * continuen per fila, sense canvis.
     */
    private class BasicPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            List<Long> expedientIds = PerspectivesLotHelper.ids(entities);
            carregarProcediments(entities);
            Map<Long, ExpedientEntity> expedients = findExpedientEntities(expedientIds);
            String usuariCodi = SecurityContextHolder.getContext().getAuthentication().getName();
            //Com abans: el camp seguidor només s'informa si l'usuari actual existeix a la taula d'usuaris
            boolean usuariExisteix = usuariResourceRepository.existsById(usuariCodi);
            Set<Long> ambSeguidor = usuariExisteix
                    ? PerspectivesLotHelper.setPerLots(expedientIds, lot -> expedientResourceRepository.findIdsAmbSeguidor(lot, usuariCodi))
                    : Collections.emptySet();
            Set<Long> ambDocuments = PerspectivesLotHelper.setPerLots(expedientIds, documentResourceRepository::findExpedientIdsAmbDocuments);
            Set<Long> ambDocumentsDefinitius = PerspectivesLotHelper.setPerLots(expedientIds, documentResourceRepository::findExpedientIdsAmbDocumentsDefinitius);
            Set<Long> ambDocumentsEnProcesDeFirma = PerspectivesLotHelper.setPerLots(expedientIds, documentResourceRepository::findExpedientIdsAmbDocumentsEnProcesDeFirma);
            Set<Long> ambDocumentsDePortafirmesNoCustodiats = PerspectivesLotHelper.setPerLots(expedientIds, documentResourceRepository::findExpedientIdsAmbDocumentsDePortafirmesNoCustodiats);
            int arxiuMaxReintentsDocuments = contingutHelper.getArxiuMaxReintentsDocuments();
            Set<Long> ambDocumentsPendentsReintentsArxiu = PerspectivesLotHelper.setPerLots(
                    expedientIds,
                    lot -> documentResourceRepository.findExpedientIdsAmbDocumentsPendentsReintentsArxiu(lot, arxiuMaxReintentsDocuments));
            Set<Long> ambEsborranys = PerspectivesLotHelper.setPerLots(expedientIds, documentResourceRepository::findExpedientIdsAmbFillsEsborranys);
            Map<Long, Long> execucionsMoureTot = PerspectivesLotHelper.mapPerLots(
                    expedientIds,
                    lot -> execucioMassivaRepository.countByExpedientOrigenIdsAndTipusAndDataFiNull(lot, ExecucioMassivaTipusDto.MOURE_EXPEDIENT));

            for (int i = 0; i < entities.size(); i++) {
                ExpedientResourceEntity entity = entities.get(i);
                ExpedientResource resource = resources.get(i);
                ExpedientEntity expedientEntity = expedients.get(entity.getId());
                applyBasic(entity, resource, expedientEntity,
                        usuariExisteix ? ambSeguidor.contains(entity.getId()) : null,
                        ambDocuments.contains(entity.getId()),
                        ambDocumentsDefinitius.contains(entity.getId()),
                        ambDocumentsEnProcesDeFirma.contains(entity.getId()),
                        ambDocumentsDePortafirmesNoCustodiats.contains(entity.getId()),
                        ambDocumentsPendentsReintentsArxiu.contains(entity.getId()),
                        ambEsborranys.contains(entity.getId()),
                        //Equival a ExpedientHelper.isExpedientPendentExecucioMassivaMourerTot: si hi ha més d'una
                        //execució sense acabar, la consulta individual (Optional) falla i el mètode retorna false.
                        execucionsMoureTot.getOrDefault(entity.getId(), 0L) == 1L);
            }
            return true;
        }

        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            applyMultiple(code, Collections.singletonList(entity), Collections.singletonList(resource));
        }

        private void applyBasic(
                ExpedientResourceEntity entity,
                ExpedientResource resource,
                ExpedientEntity expedientEntity,
                Boolean seguidor,
                boolean conteDocuments,
                boolean conteDocumentsDefinitius,
                boolean conteDocumentsEnProcessDeFirma,
                boolean conteDocumentsDePortafirmesNoCustodiats,
                boolean conteDocumentsPendentsReintentsArxiu,
                boolean hasEsborranys,
                boolean pendentExecucioMassiva) {
	        resource.setGestioAmbGrupsActiva(entity.getMetaExpedient().isGestioAmbGrupsActiva());
	        if (seguidor != null) {
	            resource.setSeguidor(seguidor);
	        }
	        resource.setUsuariActualWrite(entityComprovarHelper.comprovarPermisExpedient(entity.getId(), ExtendedPermission.WRITE, "WRITE", false));

	        //Calcular esValid, s'utilitza posteriorment
	        resource.setErrors(TempsTraca.mesura("cacheHelper.findErrorsValidacioPerNode", () -> cacheHelper.findErrorsValidacioPerNode(entity.getId())));
	        resource.setValid(resource.getErrors().isEmpty());
	        aplicarDocumentsFaltants(expedientEntity, resource);

	        resource.setConteDocuments(conteDocuments);
	        resource.setConteDocumentsDefinitius(conteDocumentsDefinitius);
	        resource.setConteDocumentsEnProcessDeFirma(conteDocumentsEnProcessDeFirma);
	        resource.setConteDocumentsDePortafirmesNoCustodiats(conteDocumentsDePortafirmesNoCustodiats);
	        resource.setConteDocumentsPendentsReintentsArxiu(conteDocumentsPendentsReintentsArxiu);
	        resource.setPotTancar(
	                (resource.isValid() || resource.isPotTancarAmbDocumentsFaltants())
	                        && resource.isConteDocuments()
	                        && !resource.isConteDocumentsEnProcessDeFirma()
	                        && !resource.isConteDocumentsDePortafirmesNoCustodiats()
	                        && !resource.isConteDocumentsPendentsReintentsArxiu()
//	                        && !resource.isConteDocumentsDeAnotacionesNoMogutsASerieFinal()
	        );
	        if(!resource.isPotTancar()) {
	            if (!resource.isValid() && !resource.isPotTancarAmbDocumentsFaltants()) resource.setTancarDisabledMessage(messageHelper.getMessage("contingut.errors.expedient.validacio"));
	            if (!resource.isConteDocuments()) resource.setTancarDisabledMessage(messageHelper.getMessage("disabled.button.msg.noConteCapDocument"));
	            if (resource.isConteDocumentsEnProcessDeFirma()) resource.setTancarDisabledMessage(messageHelper.getMessage("disabled.button.msg.conteDocumentsEnProcessDeFirma"));
	            if (resource.isConteDocumentsDePortafirmesNoCustodiats()) resource.setTancarDisabledMessage(messageHelper.getMessage("disabled.button.msg.conteDocumentsDePortafirmesNoCustodiats"));
	            if (resource.isConteDocumentsPendentsReintentsArxiu()) resource.setTancarDisabledMessage(messageHelper.getMessage("disabled.button.msg.conteDocumentsPendentsReintentsArxiu"));
//	            if (resource.isConteDocumentsDeAnotacionesNoMogutsASerieFinal()) resource.setTancarDisabledMessage(messageHelper.getMessage("disabled.button.msg.conteDocumentsDeAnotacionesNoMogutsASerieFinal"));
	        }

			resource.setDataDarrerEnviament(cacheHelper.getDataDarrerEnviament(expedientEntity));
			// Amb un procés en segon pla en curs (p.ex. el tancament) l'expedient no es pot modificar. És el mateix
			// criteri que comprovarSiEsPotModificarExpedient, però calculant els permisos una sola vegada.
			resource.setProcesSegonPla(procesSegonPlaHelper.getEnCurs(ElementTipusEnumDto.EXPEDIENT, entity.getId()));
			resource.setPotModificarSiNoBloquejat(entityComprovarHelper.comprovarSiEsPotModificarExpedientSiNoBloquejat(expedientEntity));
			resource.setPotModificar(resource.isPotModificarSiNoBloquejat() && resource.getProcesSegonPla() == null);
			boolean potRelacionarTancat = entityComprovarHelper.comprovarSiEsPotRelacionarExpedientTancat(expedientEntity);
			resource.setPotRelacionar(resource.isPotModificar() || potRelacionarTancat);
			resource.setHasEsborranys(hasEsborranys);
			resource.setPendentExecucioMassiva(pendentExecucioMassiva);

			if (expedientEntity.getMetaExpedient()!=null) {
				resource.setDisableOrganGestor(!expedientEntity.getMetaExpedient().isComu());
			}
		}
    }

    private class PermisContingutPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
    		UsuariEntity usuariEntity = TempsTraca.mesura("usuariRepository.findById", () -> usuariRepository.findById(SecurityContextHolder.getContext().getAuthentication().getName()).orElse(null));
    		if (usuariEntity!=null && entity.getId()!=null && ExpedientEstatEnumDto.OBERT.equals(entity.getEstat())) {
    			try {
    				ContingutEntity contingutEntity = TempsTraca.mesura("contingutHelper.comprovarContingutDinsExpedientModificable", () -> contingutHelper.comprovarContingutDinsExpedientModificable(
    						entity.getEntitat().getId(),
    						entity.getId(),
    						false, //comprovarPermisRead
    						false, //comprovarPermisWrite
    						false, //comprovarPermisCreate
    						false, //comprovarPermisDelete
    						false, //checkPerMassiuAdmin
    						true, //comprovarAgafatPerUsuariActual
    						configHelper.getRolActual()));
    				boolean isExpedientPendentExecucioMassiva = TempsTraca.mesura("expedientHelper.isExpedientPendentExecucioMassivaMourerTot", () -> expedientHelper.isExpedientPendentExecucioMassivaMourerTot(contingutEntity.getId()));
    				resource.setPotModificarContingut(contingutEntity!=null && !isExpedientPendentExecucioMassiva);
    			}catch (Exception ex) {
    				resource.setPotModificarContingut(false);
    			}
        	}
        }
    }

    private class PathPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            resource.setTreePath(contingutResourceHelper.getTreePath(entity));
        }
    }

    /** Procés en segon pla en curs sobre l'expedient (és en memòria: no fa cap consulta a BD). */
    private class ProcesSegonPlaPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            resource.setProcesSegonPla(procesSegonPlaHelper.getEnCurs(ElementTipusEnumDto.EXPEDIENT, entity.getId()));
        }
    }

    private class CountPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            resource.setNumInteressats(TempsTraca.mesura("entity.getInteressats (lazy)", () -> (int) entity.getInteressats().stream().filter(interessatResourceEntity -> !interessatResourceEntity.isEsRepresentant()).count()));
            resource.setNumTasques(TempsTraca.mesura("entity.getTasques (lazy)", () -> entity.getTasques().size()));
            resource.setNumAnotacions(TempsTraca.mesura("entity.getPeticions (lazy)", () -> entity.getPeticions().size()));
            resource.setNumPublicacions(TempsTraca.mesura("entity.getPublicacions (lazy)", () -> entity.getPublicacions().size()));
            resource.setNumRemeses(TempsTraca.mesura("entity.getNotificacions (lazy)", () -> entity.getNotificacions().size()));
            resource.setNumMetaDades(TempsTraca.mesura("entity.getMetaExpedient().getMetaDades (lazy)", () -> entity.getMetaExpedient().getMetaDades()!=null?entity.getMetaExpedient().getMetaDades().size():0));
            resource.setNumDades(TempsTraca.mesura("dadaRepository.countByNodeId", () -> dadaRepository.countByNodeId(entity.getId())));
            resource.setNumContingut(TempsTraca.mesura("documentResourceRepository.countAllByExpedientIdAndEsborrat", () -> documentResourceRepository.countAllByExpedientIdAndEsborrat(entity.getId(), 0)));
            resource.setNumMoviments(TempsTraca.mesura("contingutMovimentRepository.countByContingutId", () -> contingutMovimentRepository.countByContingutId(entity.getId())));
            resource.setNumComentaris(TempsTraca.mesura("entity.getComentaris (lazy)", () -> entity.getComentaris().size()));
            resource.setNumSeguidors(TempsTraca.mesura("entity.getSeguidors (lazy)", () -> entity.getSeguidors().size()));
        }
    }

    /**
     * Versió lleugera de {@link CountPerspectiveApplicator} per al llistat d'expedients.
     * El grid només mostra els badges de comentaris i seguidors, així evitam calcular
     * els 11 comptadors (i les seves consultes/càrregues lazy) per cada fila.
     */
    private class CountResumPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            //Es compten per lots en lloc de carregar les col·leccions de cada expedient
            List<Long> expedientIds = PerspectivesLotHelper.ids(entities);
            Map<Long, Long> numComentaris = PerspectivesLotHelper.mapPerLots(expedientIds, expedientComentariResourceRepository::countByExpedientIds);
            Map<Long, Long> numSeguidors = PerspectivesLotHelper.mapPerLots(expedientIds, expedientResourceRepository::countSeguidorsByExpedientIds);
            for (int i = 0; i < entities.size(); i++) {
                Long expedientId = entities.get(i).getId();
                resources.get(i).setNumComentaris(numComentaris.getOrDefault(expedientId, 0L).intValue());
                resources.get(i).setNumSeguidors(numSeguidors.getOrDefault(expedientId, 0L).intValue());
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            applyMultiple(code, Collections.singletonList(entity), Collections.singletonList(resource));
        }
    }

    private class InteressatsPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            //Inicialitza d'una vegada la col·lecció d'interessats de tots els expedients de la pàgina
            for (List<Long> lot: PerspectivesLotHelper.lots(PerspectivesLotHelper.ids(entities))) {
                expedientResourceRepository.fetchInteressats(lot);
            }
            for (int i = 0; i < entities.size(); i++) {
                applySingle(code, entities.get(i), resources.get(i));
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            List<InteressatResource> interessats = TempsTraca.mesura("entity.getInteressats (lazy) + mapeig", () -> entity.getInteressats().stream()
                    .map(interessatResourceEntity -> objectMappingHelper.newInstanceMap(interessatResourceEntity, InteressatResource.class))
                    .collect(Collectors.toList()));
            resource.setInteressats(interessats);
        }
    }

    private class MetaExpedientPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
        	resource.setMetaExpedientInfo(TempsTraca.mesura("mapeig metaExpedient (unproxy + newInstanceMap)", () -> objectMappingHelper.newInstanceMap(Hibernate.unproxy(entity.getMetaExpedient()), MetaExpedientResource.class)));
        	resource.setHideTasca(!TempsTraca.mesura("expedientHelper.expedientOProcedimentTeTasques", () -> expedientHelper.expedientOProcedimentTeTasques(entity.getId(), entity.getMetaExpedient().getId())));
        }
    }

    private class EstatPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            //Carrega d'una vegada els estats perquè els proxies de cada fila es resolguin des de la sessió
            Set<Long> estatIds = entities.stream()
                    .map(ExpedientResourceEntity::getEstatAdditionalId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            for (List<Long> lot: PerspectivesLotHelper.lots(estatIds)) {
                metaExpedientEstatResourceRepository.findAllById(lot);
            }
            for (int i = 0; i < entities.size(); i++) {
                applySingle(code, entities.get(i), resources.get(i));
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            if (entity.getEstatAdditional()!=null) {
                resource.setEstatAdditionalInfo(objectMappingHelper.newInstanceMap(Hibernate.unproxy(entity.getEstatAdditional()), MetaExpedientEstatResource.class));
            }
        }
    }

    private class RelacionatPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public boolean applyMultiple(String code, List<ExpedientResourceEntity> entities, List<ExpedientResource> resources) throws PerspectiveApplicationException {
            //Inicialitza d'una vegada les dues col·leccions de relacionats de tots els expedients de la pàgina
            for (List<Long> lot: PerspectivesLotHelper.lots(PerspectivesLotHelper.ids(entities))) {
                expedientResourceRepository.fetchRelacionatsAmb(lot);
                expedientResourceRepository.fetchRelacionatsPer(lot);
            }
            for (int i = 0; i < entities.size(); i++) {
                applySingle(code, entities.get(i), resources.get(i));
            }
            return true;
        }
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            List<ResourceReference<ExpedientResource, Long>> relacionatsAmb = TempsTraca.mesura("entity.getRelacionatsAmb (lazy) + mapeig", () -> entity.getRelacionatsAmb().stream()
                    .filter(expedientResourceEntity -> expedientResourceEntity.getEsborrat()==0)
                    .map(expedientResourceEntity -> objectMappingHelper.newInstanceMap(expedientResourceEntity, ExpedientResource.class))
                    .map(expedientResource -> ResourceReference.<ExpedientResource, Long>toResourceReference(
                            expedientResource.getId(),
                            "["+ expedientResource.getSequencia() +"/"+ expedientResource.getAny() +"] "+ expedientResource.getNom()
                    ))
                    .collect(Collectors.toList()));
            resource.setRelacionatsAmb(relacionatsAmb);

            List<ResourceReference<ExpedientResource, Long>> relacionatsPer = TempsTraca.mesura("entity.getRelacionatsPer (lazy) + mapeig", () -> entity.getRelacionatsPer().stream()
                    .filter(expedientResourceEntity -> expedientResourceEntity.getEsborrat()==0)
                    .map(expedientResourceEntity -> objectMappingHelper.newInstanceMap(expedientResourceEntity, ExpedientResource.class))
                    .map(expedientResource -> ResourceReference.<ExpedientResource, Long>toResourceReference(
                            expedientResource.getId(),
                            "["+ expedientResource.getSequencia() +"/"+ expedientResource.getAny() +"] "+ expedientResource.getNom()
                    ))
                    .collect(Collectors.toList()));
            resource.setRelacionatsPer(relacionatsPer);
        }
    }

    private class ArxiuExpedientPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            Expedient arxiuExpedient = pluginHelper.arxiuExpedientConsultar(
                    entity.getId(), entity.getNom(), entity.getMetaExpedient().getNom(), entity.getArxiuUuid());
            EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi());
            ArxiuDetallDto arxiu = contingutResourceHelper.getArxiuExpedientDetall(entitatEntity.getId(), arxiuExpedient);
//            ArxiuDetallDto arxiu = contingutResourceHelper.getArxiuDetall(entity.getEntitat().getId(), entity.getId());
            resource.setArxiu(arxiu);
        }
    }

    private class NotificacionsCaducadesPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            resource.setConteNotificacionsCaducades(expedientHelper.expedientTeNotificacionsCaducades(entity.getId()));
        }
    }

    private class DocumentsNoMogutsPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            resource.setConteDocumentsDeAnotacionesNoMogutsASerieFinal(expedientHelper.expedientTeDocumentsDeAnotacionesNoMogutsASerieFinal(entity.getId()));
        }
    }

    private class DocumentsObligatorisAlTancarPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {

        	EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
        	List <DocumentEntity> documentsPendents = documentHelper.findDocumentsNoFirmatsOAmbFirmaInvalidaONoGuardatsEnArxiu(entitatEntity.getId(), entity.getId());
        	List<ResourceReference<DocumentResource, Long>> resultat = new ArrayList<ResourceReference<DocumentResource, Long>>();

        	if (documentsPendents!=null) {
        		for (DocumentEntity documentEntity: documentsPendents) {
        			if (documentEntity.isDocFromAnnex() ||
        				MultiplicitatEnumDto.M_1.equals(documentEntity.getMetaDocument().getMultiplicitat()) ||
        				MultiplicitatEnumDto.M_1_N.equals(documentEntity.getMetaDocument().getMultiplicitat())) {
        					resultat.add(ResourceReference.toResourceReference(documentEntity.getId(),  documentEntity.getNom()));
        			}
        		}
        	}

        	resource.setDocumentObligatorisAlTancar(resultat);
        }
    }

    private class FollowersPerspectiveApplicator implements PerspectiveApplicator<ExpedientResourceEntity, ExpedientResource> {
        @Override
        public void applySingle(String code, ExpedientResourceEntity entity, ExpedientResource resource) throws PerspectiveApplicationException {
            List<ResourceReference<UsuariResource, String>> seguidors = entity.getSeguidors().stream()
                    .map(usuariResourceEntity -> {
                        UsuariResource usuariResource = objectMappingHelper.newInstanceMap(usuariResourceEntity, UsuariResource.class);
                        return ResourceReference.<UsuariResource, String>toResourceReference(usuariResource.getId(), usuariResource.getCodiAndNom());
                    })
                    .collect(Collectors.toList());
            resource.setSeguidors(seguidors);
        }
    }

    private class RelacionarActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.RelacionarAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, ExpedientResource.RelacionarAction params) throws ActionExecutionException {
            List<ExpedientResourceEntity> expedientResourceEntityList = expedientResourceRepository.findAllById(params.getIds());
            Long entitatId = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi()).getId();
            String rolActual = configHelper.getRolActual();
            if (ExpedientResource.RelacionarAction.Action.ADD.equals(params.getAction())) {
                boolean relacioPermesa = expedientHelper.isRelacioPermesa(entity.getEstat());
                if (!relacioPermesa) {
                    throw new ActionExecutionException(getResourceClass(), entity.getId(), code, "No es permet relacionar expedients tancats");
                }
                List<ExpedientResourceEntity> toAdd = new ArrayList<>();
                for (ExpedientResourceEntity expedientResourceEntity : expedientResourceEntityList) {
                    if (!entity.getRelacionatsAmb().contains(expedientResourceEntity)) {
                        toAdd.add(expedientResourceEntity);
                    }
                }
                // REMOVE IF UNSELECT
                List<ExpedientResourceEntity> toRemove = new ArrayList<>();
                for (ExpedientResourceEntity expedientResourceEntity : entity.getRelacionatsAmb()) {
                    if (!expedientResourceEntityList.contains(expedientResourceEntity)) {
                        toRemove.add(expedientResourceEntity);
                    }
                }
                for (ExpedientResourceEntity expedientResourceEntity : toAdd) {
                    expedientHelper.relacioCreate(entitatId, entity.getId(), expedientResourceEntity.getId(), rolActual);
                }
                for (ExpedientResourceEntity expedientResourceEntity : toRemove) {
                    expedientHelper.relacioDelete(entitatId, entity.getId(), expedientResourceEntity.getId(), rolActual);
                }
            } else {
                for (ExpedientResourceEntity expedientResourceEntity : expedientResourceEntityList) {
                    boolean relacionat = entity.getRelacionatsAmb().contains(expedientResourceEntity)
                            || entity.getRelacionatsPer().contains(expedientResourceEntity);
                    if (relacionat) {
                        expedientHelper.relacioDelete(entitatId, entity.getId(), expedientResourceEntity.getId(), rolActual);
                    }
                }
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, ExpedientResource.RelacionarAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, ExpedientResource.RelacionarAction target) {}
    }

    private class AgafarActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.AGAFAR_EXPEDIENT, new Date(), null, configHelper.getRolActual());
	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
            		entityComprovarHelper.comprovarExpedient(
            				params.getIds().get(0),
            				false,
            				false,
            				true,
            				false,
            				false,
            				null);
            		expedientHelper.agafar(params.getIds().get(0), auth.getName(), null);
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }
    private class AlliberarActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.ALLIBERAR_EXPEDIENT, new Date(), null, configHelper.getRolActual());
	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
            		entityComprovarHelper.comprovarExpedient(
            				params.getIds().get(0),
            				false, //Agafat per usuari actual
            				false, //Permis read
            				true,  //Permis write
            				false, //Permis create
            				false, //Permis delete
            				null);
            		expedientHelper.alliberar(params.getIds().get(0));
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }
    private class RetornarActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.RETORNAR_EXPEDIENT, new Date(), null, configHelper.getRolActual());
	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
            		//Comprovam que l'expedient esta agafat per el usuari actual.
		        	entityComprovarHelper.comprovarExpedient(
		        			params.getIds().get(0),
		        			true,
		        			false,
		        			false,
		        			false,
		        			false,
		        			configHelper.getRolActual());
            		expedientHelper.retornar(params.getIds().get(0));
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
		}

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class FollowActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.SEGUIR_EXPEDIENT, new Date(), null, configHelper.getRolActual());
	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
            		expedientHelper.follow(params.getIds().get(0), auth.getName());
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class UnFollowActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.UNFOLLOW_EXPEDIENT, new Date(), null, configHelper.getRolActual());
	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
            		expedientHelper.unfollow(params.getIds().get(0), auth.getName());
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class ImportarDocumentsMassiu implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.MassiveImportDocsAction, Serializable> {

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

            if (MassiveImportDocsAction.Fields.tipusDocument.equals(fieldName)) {

                MetaExpedientEntity metaExpedientEntity = metaExpedientRepository.findById(Long.parseLong(requestParameterMap.get(MassiveImportDocsAction.Fields.metaExpedientId)[0])).get();

//                String entitatActualCodi = configHelper.getEntitatActualCodi(); //Arribava null per la darrera fila
//                EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true,false);

                EntitatEntity entitat = metaExpedientEntity.getEntitat();
                List<MetaDocumentEntity>  metaDocsPermesos = metaDocumentHelper.findMetaDocumentsDisponiblesPerCreacio(
                        entitat,
                        null,
                        metaExpedientEntity,
                        false);
                if (metaDocsPermesos!=null) {
                    String[] additionalOptionArr = requestParameterMap.get("tipusDocument")[0].split(",", -1);
                    List<String> additionalOption = Arrays.asList(additionalOptionArr);

                    String value = requestParameterMap.containsKey("value")
                            ? requestParameterMap.get("value")[0]
                            : null;

                    for (MetaDocumentEntity metaDoc : metaDocsPermesos) {
                        if (metaDoc.isMultiple() ||
                                (
                                        !additionalOption.contains(String.valueOf(metaDoc.getId())) ||
                                                String.valueOf(metaDoc.getId()).equals(value)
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
		public void onChange(Serializable id, MassiveImportDocsAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveImportDocsAction target) {
            if (fieldName == null) {
                if (!previous.getIds().isEmpty()) {
                    List<ExpedientResourceEntity> expedients = expedientResourceRepository.findAllById(previous.getIds());
                    Long metaExpedientId = expedients.get(0).getMetaExpedient().getId();
                    target.setMetaExpedientId(metaExpedientId);

                    boolean allSame = expedients.stream()
                            .allMatch(e -> Objects.equals(e.getMetaExpedient().getId(), metaExpedientId));

                    target.setTotsExpedientsMateixProcediment(allSame);
                } else {
                    target.setTotsExpedientsMateixProcediment(false);
                }
            }
        }

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MassiveImportDocsAction params) throws ActionExecutionException {

			try {

				if (params!=null && params.getDocuments()!=null && params.getDocuments().size()>0) {

					//1.- Guardar fitxers temporalment a disc: en un sol fitxer ZIP amb els objectes passats a fitxers JSON
					String gestioDocumentalAdjuntId = expedientHelper.saveImportacioMassivaDocsTemporal(params.getDocuments());

					//2.- Programar la acció massiva per els expedient seleccionats.
					List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
					ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(
							ExecucioMassivaTipusDto.IMPORTAR_DOCS,
							new Date(),
							null,
							configHelper.getRolActual());
					execMassDto.setDocumentNom(gestioDocumentalAdjuntId);

		        	String entitatActual = configHelper.getEntitatActualCodi();
		        	EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);
					execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
				}
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/"+entity.getId()+"/ImportarDocumentsMassiu", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("message.common.action.error")+": "+e.getMessage());
			}
			return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
		}
    }

    private class ReobrirActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				String entitatActual = configHelper.getEntitatActualCodi();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);
	        	if (params.isMassivo()) {
	        		//Reobrir expedient massiu no esta soportada, pero deixam la porta oberta a futures implementacións. Tendria sentit.
	        		throw new ActionExecutionException(getResourceClass(), null, code, "expedient.reobrir.massive.notSupported");
	        	} else {
	        		expedientHelper.reobrir(entitatEntity.getId(), params.getIds().get(0));
	        	}
	        	return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
			} catch (Exception ex) {
				excepcioLogHelper.addExcepcio("/expedient/ReobrirActionExecutor", ex);
				String message = messageHelper.getMessage("message.common.action.error")+": "+ex.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity==null?null:entity.getId(), code, message);
			}
		}
    }

    private class DeleteActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
        	Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth!=null) {
            	String rolActual = configHelper.getRolActual();
            	String entitatActual = configHelper.getEntitatActualCodi();
            	EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);
            	if (params.isMassivo()) {
	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.ESBORRAR_EXPEDIENT, new Date(), null, rolActual);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            	} else {
           			try {
						contingutHelper.deleteReversible(entitatEntity.getId(), params.getIds().get(0), null, code);
					} catch (IOException e) {
						excepcioLogHelper.addExcepcio("/expedient/"+entity.getId()+"/delete", e);
						String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
						throw new ActionExecutionException(getResourceClass(), entity==null?null:entity.getId(), code, message);
					}
            	}
            }
            return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

        @Override
        public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class TancarActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.TancarExpedientFormAction, Serializable> {

    	@Override
		public void onChange(Serializable id, TancarExpedientFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, TancarExpedientFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, TancarExpedientFormAction params) throws ActionExecutionException {

			try {
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
				if (!params.isMassivo()) {
					Long entitatId = entitatEntity.getId();
					Long expedientId = params.getIds().get(0);
					String motiu = params.getMotiu();
					Long[] documentsPerFirmar = params.getDocumentsPerFirmar()!=null?params.getDocumentsPerFirmar().toArray(new Long[0]):null;
					// Les comprovacions es fan ara, de manera síncrona, perquè els errors es vegin a la mateixa modal.
					expedientHelper.comprovarSiEsPotTancar(entitatId, expedientId, documentsPerFirmar);
					// La resta del tancament (firmes en servidor, Arxiu...) pot tardar molt: s'executa en segon pla,
					// l'expedient queda bloquejat mentre dura i l'usuari en segueix el progrés amb l'operacioId (#1903).
					return procesSegonPlaHelper.iniciar(
							ProcesSegonPlaTipusEnumDto.TANCAMENT_EXPEDIENT,
							ElementTipusEnumDto.EXPEDIENT,
							expedientId,
							() -> expedientHelper.tancar(entitatId, expedientId, motiu, documentsPerFirmar, false));
				} else {
					Map<Long, List<Long>> documentsPerExpedient = new HashMap<Long, List<Long>>();
					if(params.getIds()!=null && params.getIds().size()>0) {
						for (Long idDocument: params.getDocumentsPerFirmar()) {
							DocumentResourceEntity dre = documentResourceRepository.findById(idDocument).get();
							List<Long> documentsExpActual = new ArrayList<Long>();
							if (documentsPerExpedient.containsKey(dre.getExpedient().getId())) {
								documentsExpActual = documentsPerExpedient.get(dre.getExpedient().getId());
							}
							documentsExpActual.add(dre.getId());
							documentsPerExpedient.put(dre.getExpedient().getId(), documentsExpActual);
						}
					}

					if (!documentsPerExpedient.isEmpty()) {
						//Els continguts de l'execució massiva son els expedients.
						//Els documents seleccionats per fimar en servidor, els passam com a CSV.
						List<ExecucioMassivaContingutDto> elementsMassiva = new ArrayList<ExecucioMassivaContingutDto>();
						for (Map.Entry<Long, List<Long>> entry : documentsPerExpedient.entrySet()) {

							ExecucioMassivaContingutDto execMass = new ExecucioMassivaContingutDto(
									new Date(),
									null,
									entry.getKey(),
									ExecucioMassivaEstatDto.ESTAT_PENDENT);
							execMass.setElementTipus(ElementTipusEnumDto.EXPEDIENT);
							execMass.setError(Utils.getIdsSeparatsComa(entry.getValue()));

							elementsMassiva.add(execMass);
						}

		    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.TANCAMENT, new Date(), null, configHelper.getRolActual());
		    			execMassDto.setMotiu(params.getMotiu());
						execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
					}
				}
				return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
			} catch (Exception e) {
				// El missatge es calcula abans de res: qualsevol fallada registrant l'excepció no ha de
				// substituir l'error original, o l'usuari es queda sense cap informació del que ha passat.
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				String missatge;
				int indexFirmaServidor = ExceptionUtils.indexOfThrowable(e, FirmaServidorException.class);
				if (indexFirmaServidor >= 0) {
					//Mateix missatge que el JSP: document que no s'ha pogut firmar en servidor i la causa
					FirmaServidorException fe = (FirmaServidorException) ExceptionUtils.getThrowableList(e).get(indexFirmaServidor);
					missatge = messageHelper.getMessage("expedient.controller.tancar.error", new Object[]{fe.getDocumentNom(), fe.getErrorMsg()});
				} else {
					missatge = messageHelper.getMessage("expedient.tancar.reject", new Object[]{e.getMessage()});
				}
				try {
					excepcioLogHelper.addExcepcio(
							"/expedient/TancarActionExecutor", e,
							ids,
							"massiu="+params.isMassivo());
				} catch (Exception logEx) {
					log.error("No s'ha pogut registrar l'excepció del tancament de l'expedient (ids=" + ids + ")", logEx);
				}
				throw new ActionExecutionException(getResourceClass(), ids, code, missatge);
			}
		}
    }

    private class CanviPrioritatActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.CanviPrioritatExpedientFormAction, Serializable> {

		@Override
		public void onChange(Serializable id, CanviPrioritatExpedientFormAction previous, String fieldName,Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames,CanviPrioritatExpedientFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, CanviPrioritatExpedientFormAction params) throws ActionExecutionException {
			try {

				if (!PrioritatEnumDto.B_NORMAL.equals(params.getPrioritat()) && !Utils.hasValue(params.getPrioritatMotiu())) {
					throw new Exception("Motiu obligatori.");
				}
				String nomExp = "";
				if (params!=null && params.getIds()!=null) {
					for (Long idExpedient: params.getIds()) {
						ExpedientEntity ee = expedientRepository.findById(idExpedient).get();
						nomExp = ee.getNom();
						expedientHelper.updatePrioritat(ee, params.getPrioritat(), params.getPrioritatMotiu());
					}
				}

				if (params.isMassivo()) {
					int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
					return "{\"num\": \""+numElem+"\"}";
				} else {
					return "{\"nom\": \""+nomExp+"\"}";
				}
			} catch (Exception e) {
				String ids = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio(
						"/expedient/CanviPrioritatActionExecutor", e,
						ids,
						"massiu="+params.isMassivo());
				throw new ActionExecutionException(getResourceClass(), ids, code, messageHelper.getMessage("expedient.prioritat.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class CanviEstatActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.CanviEstatExpedientFormAction, Serializable> {

		@Override
		public void onChange(Serializable id, CanviEstatExpedientFormAction previous, String fieldName,Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames,CanviEstatExpedientFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, CanviEstatExpedientFormAction params) throws ActionExecutionException {
			try {
				String nomExp = "";
				if (params!=null && params.getIds()!=null) {
					for (Long idExpedient: params.getIds()) {
						EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
						nomExp = expedientEstatHelper.updateEstatAdditional(
								entitatEntity.getId(),
								idExpedient,
								params.getEstatAdditional().getId()).getNom();
					}
				}
				if (params.isMassivo()) {
					int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
					return "{\"num\": \""+numElem+"\"}";
				} else {
					return "{\"nom\": \""+nomExp+"\"}";
				}
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio(
						"/expedient/CanviEstatActionExecutor", e,
						Utils.getIdsSeparatsComa(params.getIds()),
						"massiu="+params.isMassivo());
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedient.estat.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class ImportarActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.ImportarExpedientFormAction, Serializable> {

		@Override
		public void onChange(Serializable id, ImportarExpedientFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ImportarExpedientFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, ImportarExpedientFormAction params) throws ActionExecutionException {
			try {
            	String rolActual = configHelper.getRolActual();
            	String entitatActual = configHelper.getEntitatActualCodi();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);
				expedientHelper.importarExpedient(entitatEntity.getId(), entity.getId(), params.getExpedientOrigen().getId(), rolActual);
				return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/"+entity.getId()+"/TancarActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedient.importar.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private <T extends BaseAuditableResource<Long>> Long[] getIdsFromResources(List<ResourceReference<T, Long>> resourcesPerFirmar) {
        List<Long> resultat = new ArrayList<>();
        if (resourcesPerFirmar != null) {
            for (ResourceReference<T, Long> resource : resourcesPerFirmar) {
                resultat.add(resource.getId());
            }
        }
        return resultat.toArray(new Long[0]);
    }

    private class ExportSelectedDocsGenerator implements ReportGenerator<ExpedientResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, MassiveAction params) throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(entity!=null?entity.getId():0l);
			parametres.add(params);
			return parametres;
		}

    	@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {

    		Long expedientId = data.get(0)!=null?(Long)data.get(0):null;

    		try {

	    		MassiveAction params = (MassiveAction)data.get(1);

	    		entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

	        	ExpedientEntity expedientEntity = entityComprovarHelper.comprovarExpedient(
	        			expedientId,
	        			false,
	        			true,
	        			false,
	        			false,
	        			false,
	        			configHelper.getRolActual());

	        	//Aprofitam la mateixa funció que la de exportar documents de expedient a ZIP, pero modificada per nomes exportar els IDs seleccionats.
	    		return getZipFileDocumentsExpedient(expedientEntity, FileNameOption.ORIGINAL, false, true, params.getIds());

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/"+expedientId+"/exportarZipMassiu", e);
				throw new ReportGenerationException(getResourceClass(), expedientId, code, messageHelper.getMessage("expedient.export.indexPdf.reject", new Object[]{e.getMessage()}));
			}
    	}
    }

    private class ImportarDocumentsZipArxiuActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.ImportarDocumentsZipForm, Serializable> {

		@Override
		public void onChange(Serializable id, ImportarDocumentsZipForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ImportarDocumentsZipForm target) {
			if (ImportarDocumentsZipForm.Fields.documentZip.equals(fieldName)) {
				if (fieldValue!=null) {
					ZipDocumentExtractor extractor = new ZipDocumentExtractor();
					File tempFile = null;
					try {

		                FileReference fileRef = (FileReference) fieldValue;

		                // Crear archivo temporal
		                tempFile = File.createTempFile("upload_", ".zip");

		                // Escribir el contenido al archivo temporal
		                try (FileOutputStream fos = new FileOutputStream(tempFile)) {
		                    fos.write(fileRef.getContent());
		                }

						List<ImportacioZipDocument> documents = extractor.extractDocuments(tempFile);
						Collections.sort(documents);
						target.setDocumentsZip(documents);
					} catch (Exception ex) {
				        excepcioLogHelper.addExcepcio("/expedient/" + id + "ImportarDocumentsZipArxiuActionExecutor.onChange", ex);
				        String message = messageHelper.getMessage("message.common.action.error") + ": " + ex.getMessage();
				        throw new ActionExecutionException(getResourceClass(), id, fieldName, message);
		            } finally {
		                // Limpiar archivo temporal
		                if (tempFile != null && tempFile.exists()) {
		                    tempFile.delete();
		                }
		            }
				}
			}
		}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, ImportarDocumentsZipForm params) throws ActionExecutionException {
		    try {

		        if (params.getDocumentsZip()!=null && params.getDocumentsZip().size()>0) {

			        EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
			        Long pareContingutId = (params.getCarpeta() != null && params.getCarpeta().getId() != null)
			        		? params.getCarpeta().getId()
			        		: entity.getId();
			        ContingutEntity pare = contingutRepository.findById(pareContingutId).orElseThrow();

			        EntitatDto entitatActual = new EntitatDto();
			        entitatActual.setCodi(entitatEntity.getCodi());
			        entitatActual.setId(entitatEntity.getId());
			        entitatActual.setNom(entitatEntity.getNom());

		        	zipImportacioHelper.processarZipReact(
		        			entitatActual,
		        			params.getDocumentsZip(),
		        			pare.getId(),
		        			aplicacioService.getUsuariActual(),
		        			configHelper.getRolActual());

			        return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
		        } else {
		        	throw new ActionExecutionException(getResourceClass(), entity.getId(), code, "No s'han seleccionat documents per importar.");
		        }
		    } catch (Exception ex) {
		        excepcioLogHelper.addExcepcio("/expedient/" + entity.getId() + "/ImportarDocumentsZipArxiuActionExecutor", ex);
		        String message = messageHelper.getMessage("message.common.action.error") + ": " + ex.getMessage();
		        throw new ActionExecutionException(getResourceClass(), entity.getId(), code, message);
		    }
		}
    }

    private class GetProgresZipActionExecutor implements ActionExecutor<ExpedientResourceEntity, Long, ProgresProcessamentZipDto> {

        @Override
        public ProgresProcessamentZipDto exec(String code, ExpedientResourceEntity entity, Long id)
                throws ActionExecutionException {
        	ProgresProcessamentZipDto progres = zipImportacioHelper.obtenirProgresActual(entity.getId());
        	return progres;
        }

		@Override
		public void onChange(Serializable id, Long previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, Long target) {}

    }

    private class CancelarImportZipActionExecutor implements ActionExecutor<ExpedientResourceEntity, Long, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, Long id)
                throws ActionExecutionException {
        	zipImportacioHelper.cancelarProcessamentZip(entity.getId());

        	return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

		@Override
		public void onChange(Serializable id, Long previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, Long target) {}

    }

    private class ImportarDocumentsArxiuActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.ImportarDocumentsForm, Serializable> {

		@Override
		public void onChange(Serializable id, ImportarDocumentsForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ImportarDocumentsForm target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, ImportarDocumentsForm params) throws ActionExecutionException {
			try {
				String rolActual = configHelper.getRolActual();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
				Long expedientId = entity.getId();
				Long destiId = expedientId;

				contingutImportacioHelper.inicialitzarProgres(expedientId);

				if (params.getCarpeta()==null) {
					if (Utils.hasValue(params.getNovaCarpetaNom())) {
						destiId = carpetaHelper.create(
								entitatEntity.getId(),
								entity.getId(),
								params.getNovaCarpetaNom(),
								false,
								null,
								false,
								null,
								false,
								null,
								true).getId();
					}
				} else {
					destiId = params.getCarpeta().getId();
				}

		        UsuariDto usuariActual = aplicacioService.getUsuariActual();
		        EntitatDto entitatActual = new EntitatDto();
		        entitatActual.setCodi(entitatEntity.getCodi());
		        entitatActual.setId(entitatEntity.getId());

				ImportacioRegistreParamsDto importacioDto = new ImportacioRegistreParamsDto();
				importacioDto.setInteressats(params.getInteressats());
				importacioDto.setTipusImportacio(params.getTipusImportacio());
				importacioDto.setNumeroRegistre(params.getNumeroRegistre());
				importacioDto.setCodiEni(params.getCodiEni());
				importacioDto.setDataPresentacioFormatted(params.getDataPresentacio());
				importacioDto.setTipusRegistre(TipusRegistreEnumDto.ENTRADA);
				importacioDto.setDestiId(String.valueOf(destiId));

				contingutImportacioHelper.processarRegistreAsync(
						usuariActual,
						entitatActual,
						rolActual,
						expedientId,
						importacioDto);

				return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
			} catch (Exception ex) {
				excepcioLogHelper.addExcepcio("/expedient/"+entity.getId()+"ImportarDocumentsArxiuActionExecutor", ex);
				String message = messageHelper.getMessage("message.common.action.error")+": "+ex.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, message);
			}
		}
    }

    private class ImportarInteressatsRegistreActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.ImportarInteressatsForm, Serializable> {

		@Override
		public void onChange(Serializable id, ExpedientResource.ImportarInteressatsForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ExpedientResource.ImportarInteressatsForm target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, ExpedientResource.ImportarInteressatsForm params) throws ActionExecutionException {
			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
			RespostaConsultaRegistre resposta = pluginHelper.obtenerAsientoRegistral(
					entitatEntity.getUnitatArrel(),
					params.getNumeroRegistre(),
					1L,
					false);

			return resposta;
		}
    }

    private class GetProgresImportacioActionExecutor implements ActionExecutor<ExpedientResourceEntity, Long, ProgresImportacioSgdDto> {

        @Override
        public ProgresImportacioSgdDto exec(String code, ExpedientResourceEntity entity, Long id)
                throws ActionExecutionException {
        	ProgresImportacioSgdDto progres = contingutImportacioHelper.obtenirProgresActual(entity.getId());

        	return progres;
        }

		@Override
		public void onChange(Serializable id, Long previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, Long target) {}

    }

    private class CancelarImportSgdActionExecutor implements ActionExecutor<ExpedientResourceEntity, Long, Serializable> {

        @Override
        public Serializable exec(String code, ExpedientResourceEntity entity, Long id)
                throws ActionExecutionException {
        	contingutImportacioHelper.cancelarProcessament(entity.getId());

        	return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
        }

		@Override
		public void onChange(Serializable id, Long previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, Long target) {}

    }

//    private class ImportarInteressatsArxiuActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.ImportarInteressatsForm, Serializable> {
//
//		@Override
//		public void onChange(Serializable id, ExpedientResource.ImportarInteressatsForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ExpedientResource.ImportarInteressatsForm target) {}
//
//		@Override
//		public Serializable exec(String code, ExpedientResourceEntity entity, ExpedientResource.ImportarInteressatsForm params) throws ActionExecutionException {
//			return null;
//		}
//    }

    private class MoureTotActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.MoureTotFormAction, Serializable> {

    	@Override
		public void onChange(Serializable id, MoureTotFormAction previous, String fieldName,Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames,MoureTotFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MoureTotFormAction params) throws ActionExecutionException {
			try {
				String rolActual = configHelper.getRolActual();
            	String entitatActual = configHelper.getEntitatActualCodi();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);
				expedientHelper.moureEntreExpedients(entitatEntity.getId(),	entity.getId(), params.getExpedientDesti().getId(), rolActual);
				return objectMappingHelper.newInstanceMap(entity, ExpedientResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/MoureTotActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, messageHelper.getMessage("expedient.moure.tot.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class CercaDocumentsActionExecutor implements ActionExecutor<ExpedientResourceEntity, ExpedientResource.CercaDocumentsFormAction, Serializable> {

    	@Override
		public void onChange(Serializable id, CercaDocumentsFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, CercaDocumentsFormAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, CercaDocumentsFormAction params) throws ActionExecutionException {
			try {
				ExpedientEntity expedient = entityComprovarHelper.comprovarExpedient(
						entity.getId(),
						false,
						true,
						false,
						false,
						false,
						configHelper.getRolActual());
				return documentHelper.cercaDocumentsExpedient(
						expedient,
						params.getText(),
						params.getPage(),
						params.getPageSize());
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/CercaDocumentsActionExecutor", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, e.getMessage());
			}
		}
    }

    private class GuardarArxiuActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				List<CodiValorDto> resultat = new ArrayList<>();
				String entitatActual = configHelper.getEntitatActualCodi();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);

				if (params.isMassivo()) {
					List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
					ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(
							ExecucioMassivaTipusDto.CUSTODIAR_ELEMENTS_PENDENTS,
							new Date(),
							null,
							configHelper.getRolActual());
					execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
	        	} else {

	        		Exception errorGuardant = expedientHelper.guardarExpedientArxiu(params.getIds().get(0));

					if (errorGuardant!=null) {
						String message = messageHelper.getMessage("message.common.action.error")+": "+errorGuardant.getMessage();
						throw new ActionExecutionException(getResourceClass(), params.getIds().get(0), code, message);
					}
	        	}

	        	return (Serializable)resultat;
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio(
						"/expedient/SincronitzarArxiuActionExecutor",
						e,
						Utils.getIdsSeparatsComa(params.getIds()),
						"massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity==null?null:entity.getId(), code, message);
			}
		}

    }

    private class SincronitzarArxiuActionExecutor implements ActionExecutor<ExpedientResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, ExpedientResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				List<CodiValorDto> resultat = new ArrayList<>();
				String entitatActual = configHelper.getEntitatActualCodi();
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActual, false, false, false, true, false);

				if (params.isMassivo()) {
					//TODO: No hi ha accio massiva per sincronitzar un expedient a arxiu. Veurer GuardarArxiuActionExecutor
	        	} else {
	        		resultat = contingutHelper.sincronitzarEstatArxiu(entitatEntity.getId(), params.getIds().get(0));
	        	}

	        	return (Serializable)resultat;

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio(
						"/expedient/SincronitzarArxiuActionExecutor",
						e,
						Utils.getIdsSeparatsComa(params.getIds()),
						"massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity==null?null:entity.getId(), code, message);
			}
		}
    }

    private class ExportZipGenerator implements ReportGenerator<ExpedientResourceEntity, ExpedientResource.ExportarDocumentMassiu, Serializable> {

    	@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {
    		DownloadableFile resultat = null;
    		ExpedientResource.ExportarDocumentMassiu params = (ExpedientResource.ExportarDocumentMassiu)data.get(0);

            if (params.isMassivo()) {
                resultat = new DownloadableFile("BACKGROUND", "application/"+fileType, null);
                List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
                ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.EXPORTAR_ZIP, new Date(), null, configHelper.getRolActual());
                execMassDto.setCarpetes(params.isCarpetes());
                execMassDto.setVersioImprimible(params.isVersioImprimible());
                execMassDto.setNomFitxer(params.getNomFitxer());
                EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
                execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
            } else {
                Long expedientId = params.getIds().get(0);
            	try {
		        	ExpedientEntity expedientEntity = entityComprovarHelper.comprovarExpedient(
		        			expedientId,
		        			false,
		        			true,
		        			false,
		        			false,
		        			false,
		        			configHelper.getRolActual());

		        	return getZipFileDocumentsExpedient(
		        			expedientEntity,
		        			params.getNomFitxer(),
		        			params.isVersioImprimible(),
		        			params.isCarpetes(),
		        			null);

				} catch (Exception e) {
					excepcioLogHelper.addExcepcio("/expedient/"+expedientId+"/exportarZipMassiu", e);
					throw new ReportGenerationException(getResourceClass(), expedientId, code, messageHelper.getMessage("expedient.export.zip.reject", new Object[]{e.getMessage()}));
				}
            }

            return resultat;
		}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, ExpedientResource.ExportarDocumentMassiu params)
				throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(params);
			return parametres;
		}

		@Override
		public void onChange(Serializable id, ExportarDocumentMassiu previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ExportarDocumentMassiu target) {}
    }

	private DownloadableFile getZipFileDocumentsExpedient(
			ExpedientEntity expedientEntity,
			FileNameOption nomFitxer,
			boolean versioImprimible,
			boolean carpetes,
			List<Long> idsInclosos) throws IOException {
    	double actualMbFitxer = 0;
    	List<DocumentDto> docsZip = execucioMassivaHelper.getDocumentsForExportacioZip(
    			expedientEntity, nomFitxer, versioImprimible, carpetes, actualMbFitxer, idsInclosos);

		ByteArrayOutputStream baos = execucioMassivaHelper.getZipFromDocuments(docsZip);
    	return new DownloadableFile(
        		"documentsExpedient_" + expedientEntity.getNumero() + "_" + Calendar.getInstance().getTimeInMillis() + ".zip",
        		"application/zip",
        		baos.toByteArray());
	}

    private class ExportGenericGenerator implements ReportGenerator<ExpedientResourceEntity, ExportGenericForm, Serializable> {

    	@Override
    	public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {

    		ExportGenericForm params = (ExportGenericForm)data.get(1);

    		try {

	    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    		DownloadableFile resultat = new DownloadableFile("BACKGROUND", "application/pdf", null);

	            if (params.isMassivo()) {
                    resultat = new DownloadableFile("BACKGROUND", "application/"+fileType, null);
                    List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
                    ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(ExecucioMassivaTipusDto.EXPORTAR_GENERIC, new Date(), null, configHelper.getRolActual());
                    ObjectMapper mapper = new ObjectMapper();
                    //Variable utilitzada de forma auxiliar per passar els format seleccionats.
                    execMassDto.setMotiu(mapper.writeValueAsString(params));
                    execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.EXPEDIENT);
	            } else {
	            	resultat = execucioMassivaHelper.getDownloadableFileFromExport(entitatEntity.getId(), params);
	            }

	            return resultat;

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio(
						"/expedient/ExportGenericGenerator", e,
						Utils.getIdsSeparatsComa(params.getIds()),
						"massiu="+params.isMassivo());
				throw new ReportGenerationException(
						getResourceClass(),
						params.getIds().toString(),
						code,
						messageHelper.getMessage("expedient.export.generic.reject", new Object[]{e.getMessage()}));
			}
    	}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, ExportGenericForm params) throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(entity!=null?entity.getId():0l);
			parametres.add(params);
			return parametres;
		}

		@Override
		public void onChange(Serializable id, ExportGenericForm previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, ExportGenericForm target) {

		}
    }

    private class ExportIndexEniGenerator implements ReportGenerator<ExpedientResourceEntity, MassiveAction, Serializable> {

    	@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {

    		DownloadableFile resultat = null;
    		Long expedientId = data.get(0)!=null?(Long)data.get(0):null;

    		try {

	    		MassiveAction params = (MassiveAction)data.get(1);
	    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

	            if (params.isMassivo()) {
					throw new ReportGenerationException(getResourceClass(), expedientId, code, "expedient.export.pdfeni.massive.reject");
	            } else {
	        		FitxerDto fitxerDto = expedientHelper.generarIndexExpedients(
	        				entitatEntity.getId(),
	        				new HashSet<>(params.getIds()),
	        				true,
	        				"PDF");
	            	resultat = new DownloadableFile(
	            			fitxerDto.getNom(),
	            			fitxerDto.getContentType(),
		            		fitxerDto.getContingut());
	            }

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/"+expedientId+"/exportarEni", e);
				throw new ReportGenerationException(getResourceClass(), expedientId, code, "expedient.export.eni.reject");
			}

            return resultat;
		}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, MassiveAction params)
				throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(entity!=null?entity.getId():0l);
			parametres.add(params);
			return parametres;
		}

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class PlantillaDadesCsvReportGenerator implements ReportGenerator<ExpedientResourceEntity, Serializable, Serializable> {

		@Override
		public void onChange(Serializable id, Serializable previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, Serializable target) {}

		@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {
			try {
				DownloadableFile resultat = new DownloadableFile(
	        			"model_dades_importacio_zip.csv",
	        			"text/csv",
	        			this.getClass().getResourceAsStream("/es/caib/ripea/core/templates/model_dades_importacio_zip.csv").readAllBytes());
				return resultat;
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/PlantillaDadesCsvReportGenerator", e);
				throw new ReportGenerationException(getResourceClass(), 0, code, "expedient.export.plantillaExcelInteressats.reject");
			}
		}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, Serializable params) throws ReportGenerationException {
			return null;
		}
    }

    private class PlantillaExcelInteressatsReportGenerator implements ReportGenerator<ExpedientResourceEntity, Serializable, Serializable> {

		@Override
		public void onChange(Serializable id, Serializable previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, Serializable target) {}

		@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {
			try {
				DownloadableFile resultat = new DownloadableFile(
	        			"model_dades_interessats.xlsx",
	        			"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
	        			this.getClass().getResourceAsStream("/es/caib/ripea/core/templates/model_dades_interessats.xlsx").readAllBytes());
				return resultat;
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/PlantillaExcelInteressatsReportGenerator", e);
				throw new ReportGenerationException(getResourceClass(), 0, code, "expedient.export.plantillaExcelInteressats.reject");
			}
		}

		@Override
		public List<Serializable> generateData(String code, ExpedientResourceEntity entity, Serializable params) throws ReportGenerationException {
			return null;
		}
    }

    // OnChangeLogicProcessor
    private class MetaExpedientOnchangeLogicProcessor implements OnChangeLogicProcessor<ExpedientResource> {
        @Override
        public void onChange(
		        Serializable id,
		        ExpedientResource previous,
                String fieldName,
                Object fieldValue,
                Map<String, AnswerRequiredException.AnswerValue> answers,
                String[] previousFieldNames,
                ExpedientResource target) {

            if (fieldValue != null) {

                ResourceReference<MetaExpedientResource, Long> reference = (ResourceReference<MetaExpedientResource, Long>) fieldValue;
                Optional<MetaExpedientResourceEntity> metaExpedientResourceOptional = metaExpedientResourceRepository.findById(reference.getId());

                metaExpedientResourceOptional.ifPresent((metaExpedientResourceEntity) -> {

                	MetaExpedientResource metaExpedientResource = objectMappingHelper.newInstanceMap(metaExpedientResourceEntity, MetaExpedientResource.class);
                    if (metaExpedientResource.isGestioAmbGrupsActiva()) {
                    	target.setGestioAmbGrupsActiva(true);
                    } else {
                    	target.setGestioAmbGrupsActiva(false);
                    	target.setGrup(null);
                    }

                    //Calcular la sequència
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
                });
            } else {
            	//Sense procediment seleccionat al formulari
                target.setGestioAmbGrupsActiva(false);
                target.setOrganGestor(null);
                target.setDisableOrganGestor(true);
                target.setSequencia(null);
            }
        }
    }
    private class AnyOnchangeLogicProcessor implements OnChangeLogicProcessor<ExpedientResource> {

    	private boolean isSameValue(Integer año, Object fieldValue) {
    	    if (año == null && fieldValue == null) return true;
    	    if (año == null || fieldValue == null) return false;
    	    return año.toString().equals(fieldValue.toString());
    	}

        @Override
        public void onChange(
		        Serializable id,
		        ExpedientResource previous,
                String fieldName,
                Object fieldValue,
                Map<String, AnswerRequiredException.AnswerValue> answers,
                String[] previousFieldNames,
                ExpedientResource target) {

        	if (id!=null && isSameValue(previous.getAny(), fieldValue)) {
        		return; //Estam modificant un expedient, l'any no ha canviat
        	}

            if (fieldValue!=null && previous.getMetaExpedient() != null) {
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
        }
    }

    private class FilterOnchangeLogicProcessor implements FilterProcessor<ExpedientFilterForm> {

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<FieldOption>();
            if(ExpedientResource.ExpedientFilterForm.Fields.estatCustom.equals(fieldName)) {
                resultat.add(new FieldOption("0", messageHelper.getMessage("es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto.OBERT")));
                if (!requestParameterMap.containsKey("withoutTancar"))
                    resultat.add(new FieldOption("-1", messageHelper.getMessage("es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto.TANCAT")));

                if (requestParameterMap.containsKey("metaExpedientId") && requestParameterMap.get("metaExpedientId").length>0){
                    Long metaExpedientId = Long.valueOf(requestParameterMap.get("metaExpedientId")[0]);
                    List<ExpedientEstatEntity> estatsProcediment = expedientEstatRepository.findByMetaExpedientIdOrderByOrdreAsc(metaExpedientId);

                    for (ExpedientEstatEntity dsp : estatsProcediment) {
                        resultat.add(new FieldOption(dsp.getId().toString(), dsp.getNom()));
                    }
                }
            } else if(ExpedientResource.ExpedientFilterForm.Fields.dominiValor.equals(fieldName)) {
            	String nomCampDomini = ExpedientResource.ExpedientFilterForm.Fields.domini;
            	if (requestParameterMap.containsKey(nomCampDomini) && requestParameterMap.get(nomCampDomini).length>0){
            		Long dominiId = Long.valueOf(requestParameterMap.get(nomCampDomini)[0]);
                    EntitatEntity entitatEntity = entitatRepository.findByCodi(configHelper.getEntitatActualCodi());
                    List<ResultatConsultaDto> dominiValors = dominiHelper.getResultDomini(entitatEntity.getId(), dominiId, "", 1, Integer.MAX_VALUE).getResultat();
                    if (dominiValors!=null) {
                        for (ResultatConsultaDto flx: dominiValors) {
                            resultat.add(new FieldOption(flx.getId(), flx.getText()));
                        }
                    }
            	}
            }
            return resultat;
        }

        @Override
        public void onChange(Serializable id, ExpedientFilterForm previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, ExpedientFilterForm target) {
            switch (fieldName) {
                case ExpedientFilterForm.Fields.dataCreacioInici:
                    if (fieldValue != null && previous.getDataCreacioFinal() != null
                            && previous.getDataCreacioFinal().isBefore((ChronoLocalDateTime<?>) fieldValue)) {
                        target.setDataCreacioInici(null);
                    }
                    break;
                case ExpedientFilterForm.Fields.dataCreacioFinal:
                    if (fieldValue != null && previous.getDataCreacioInici() != null
                            && previous.getDataCreacioInici().isAfter((ChronoLocalDateTime<?>) fieldValue)) {
                        target.setDataCreacioFinal(null);
                    }
                    break;
                // "Agafat per" (usuari seleccionat) i el pulsador "Agafats per mi" (camp agafat)
                // poden estar actius simultàniament: el springFilterBuilder del frontend els
                // combina amb OR. Per això no es neteja cap dels dos quan canvia l'altre.
            }
        }
    }
}
