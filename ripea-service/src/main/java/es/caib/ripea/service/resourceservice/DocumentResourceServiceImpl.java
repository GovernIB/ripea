package es.caib.ripea.service.resourceservice;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;

import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.fundaciobit.apisib.apifirmasimple.v1.beans.FirmaSimpleStartTransactionRequest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turkraft.springfilter.FilterBuilder;
import com.turkraft.springfilter.parser.Filter;

import es.caib.pinbal.client.recobriment.v2.ValorEnum;
import es.caib.plugins.arxiu.api.Document;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.MetaDocumentFluxPortafibEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.ViaFirmaUsuariEntity;
import es.caib.ripea.persistence.entity.resourceentity.DocumentResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.ExpedientResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.InteressatGrupResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.InteressatResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.MetaDocumentResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.RegistreAnnexResourceEntity;
import es.caib.ripea.persistence.entity.resourceentity.UsuariResourceEntity;
import es.caib.ripea.persistence.entity.resourcerepository.DocumentResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.InteressatGrupResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.InteressatResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.MetaDocumentResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.RegistreAnnexResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.UsuariResourceRepository;
import es.caib.ripea.persistence.repository.ContingutMovimentRepository;
import es.caib.ripea.persistence.repository.ContingutRepository;
import es.caib.ripea.persistence.repository.DocumentNotificacioRepository;
import es.caib.ripea.persistence.repository.DocumentPortafirmesRepository;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.MetaDocumentFluxPortafibRepository;
import es.caib.ripea.service.base.service.BaseMutableResourceService;
import es.caib.ripea.service.firma.DocumentFirmaPortafirmesHelper;
import es.caib.ripea.service.firma.DocumentFirmaViaFirmaHelper;
import es.caib.ripea.service.helper.CacheHelper;
import es.caib.ripea.service.helper.CarpetaHelper;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.ContingutHelper;
import es.caib.ripea.service.helper.DocumentHelper;
import es.caib.ripea.service.helper.DocumentNotificacioHelper;
import es.caib.ripea.service.helper.EmailHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.ExecucioMassivaHelper;
import es.caib.ripea.service.helper.ExpedientHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.MetaExpedientHelper;
import es.caib.ripea.service.helper.PinbalFormulariUtils;
import es.caib.ripea.service.helper.PinbalHelper;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.ProcesSegonPlaHelper;
import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.service.helper.UsuariHelper;
import es.caib.ripea.service.helper.ValidacioPostCommitHelper;
import es.caib.ripea.service.intf.base.exception.ActionExecutionException;
import es.caib.ripea.service.intf.base.exception.ArtifactNotFoundException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException.AnswerValue;
import es.caib.ripea.service.intf.base.exception.PerspectiveApplicationException;
import es.caib.ripea.service.intf.base.exception.ReportGenerationException;
import es.caib.ripea.service.intf.base.exception.ResourceNotDeletedException;
import es.caib.ripea.service.intf.base.exception.ResourceNotFoundException;
import es.caib.ripea.service.intf.base.model.DownloadableFile;
import es.caib.ripea.service.intf.base.model.FieldOption;
import es.caib.ripea.service.intf.base.model.FileReference;
import es.caib.ripea.service.intf.base.model.ReportFileType;
import es.caib.ripea.service.intf.base.model.ResourceReference;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArxiuDetallDto;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaDto;
import es.caib.ripea.service.intf.dto.ContingutTipusEnumDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioPerfilDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioTransaccioRespostaDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.DocumentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentFirmaTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentPublicacioDto;
import es.caib.ripea.service.intf.dto.DocumentTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentVersioDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaContingutDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.InteressatDocumentTipusEnumDto;
import es.caib.ripea.service.intf.dto.InteressatTipusEnum;
import es.caib.ripea.service.intf.dto.InteressatTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDocumentFirmaFluxTipusEnumDto;
import es.caib.ripea.service.intf.dto.PinbalFormulariDto;
import es.caib.ripea.service.intf.dto.PinbalServeiDocPermesEnumDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxRespostaDto;
import es.caib.ripea.service.intf.dto.PortafirmesIniciFluxRespostaDto;
import es.caib.ripea.service.intf.dto.Resum;
import es.caib.ripea.service.intf.dto.SignatureInfoDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.dto.VersioDocumentEnum;
import es.caib.ripea.service.intf.dto.ViaFirmaDispositiuDto;
import es.caib.ripea.service.intf.dto.ViaFirmaEnviarDto;
import es.caib.ripea.service.intf.exception.AccioValidacioException;
import es.caib.ripea.service.intf.exception.PinbalValidacioException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.model.ContingutResource;
import es.caib.ripea.service.intf.model.DocumentResource;
import es.caib.ripea.service.intf.model.DocumentResource.IniciarFirmaNavegador;
import es.caib.ripea.service.intf.model.DocumentResource.NewDocPinbalForm;
import es.caib.ripea.service.intf.model.DocumentResource.NotificarDocumentsFormAction;
import es.caib.ripea.service.intf.model.DocumentResource.NotificarFormAction;
import es.caib.ripea.service.intf.model.DocumentResource.UpdateTipusDocumentFormAction;
import es.caib.ripea.service.intf.model.DocumentResource.ViaFirmaForm;
import es.caib.ripea.service.intf.model.EntitatResource;
import es.caib.ripea.service.intf.model.ExpedientResource;
import es.caib.ripea.service.intf.model.InteressatGrupResource;
import es.caib.ripea.service.intf.model.InteressatResource;
import es.caib.ripea.service.intf.model.MetaDocumentResource;
import es.caib.ripea.service.intf.model.NodeResource.MassiveAction;
import es.caib.ripea.service.intf.model.UsuariResource;
import es.caib.ripea.service.intf.resourceservice.DocumentResourceService;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.utils.PinbalTitularUtils;
import es.caib.ripea.service.intf.utils.RegistreJustificantUtils;
import es.caib.ripea.service.intf.utils.TempsTraca;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.resourcehelper.ContingutResourceHelper;
import es.caib.ripea.service.resourcehelper.PerspectivesLotHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentResourceServiceImpl extends BaseMutableResourceService<DocumentResource, Long, DocumentResourceEntity> implements DocumentResourceService {

    // Nombre màxim d'elements d'una clàusula IN (límit d'Oracle) a les consultes per lots.
    private static final int MAX_IDS_CONSULTA = 1000;

    private final ContingutResourceHelper contingutResourceHelper;
    private final PerspectivesLotHelper perspectivesLotHelper;
    private final PluginHelper pluginHelper;
    private final ConfigHelper configHelper;
    private final PinbalHelper pinbalHelper;
    private final EmailHelper emailHelper;
    private final ExpedientHelper expedientHelper;
    private final CacheHelper cacheHelper;
    private final DocumentHelper documentHelper;
    private final ContingutHelper contingutHelper;
    private final CarpetaHelper carpetaHelper;
    private final ExcepcioLogHelper excepcioLogHelper;
    private final DocumentNotificacioHelper documentNotificacioHelper;
    private final EntityComprovarHelper entityComprovarHelper;
	private final DocumentFirmaPortafirmesHelper firmaPortafirmesHelper;
	private final DocumentFirmaViaFirmaHelper firmaViaFirmaHelper;
	private final UsuariHelper usuariHelper;
	private final MessageHelper messageHelper;
	private final MetaExpedientHelper metaExpedientHelper;
	private final ExecucioMassivaHelper execucioMassivaHelper;
	private final ValidacioPostCommitHelper validacioPostCommitHelper;
	private final ProcesSegonPlaHelper procesSegonPlaHelper;
    private final AplicacioService aplicacioService;

    private final UsuariResourceRepository usuariResourceRepository;
    private final DocumentResourceRepository documentResourceRepository;
    private final MetaDocumentResourceRepository metaDocumentResourceRepository;
    private final InteressatResourceRepository interessatResourceRepository;
    private final RegistreAnnexResourceRepository registreAnnexResourceRepository;
    private final ContingutMovimentRepository contingutMovimentRepository;
    private final DocumentNotificacioRepository documentNotificacioRepository;
    private final DocumentPortafirmesRepository documentPortafirmesRepository;
    private final ContingutRepository contingutRepository;
    private final DocumentRepository documentRepository;
    private final EntitatRepository entitatRepository;
    private final InteressatGrupResourceRepository interessatGrupResourceRepository;
    private final MetaDocumentFluxPortafibRepository metaDocumentFluxPortafibRepository;

    @PostConstruct
    public void init() {
        register(DocumentResource.PERSPECTIVE_COUNT_CODE, new CountPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_VERSIONS_CODE, new ArxiuVersionsPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_ARXIU_DOCUMENT_CODE, new ArxiuDocumentPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_PATH_CODE, new PathPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_FIRMES_CODE, new FirmesPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_PROCEDIMENT_CODE, new ProcedimentPerspectiveApplicator());
        register(DocumentResource.PERSPECTIVE_EN_PROCES_PORTAFIB_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.DOCUMENT, ExecucioMassivaTipusDto.PORTASIGNATURES, DocumentResource::setExecucioMassivaPortafibId));
        register(DocumentResource.PERSPECTIVE_EN_PROCES_FIRMA_WEB_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.DOCUMENT, ExecucioMassivaTipusDto.FIRMASIMPLEWEB, DocumentResource::setExecucioMassivaFirmaWebId));
        register(DocumentResource.PERSPECTIVE_EN_PROCES_CUSTODIAR_CODE, perspectivesLotHelper.execucioMassivaEnCurs(
                ElementTipusEnumDto.DOCUMENT, ExecucioMassivaTipusDto.CUSTODIAR_ELEMENTS_PENDENTS, DocumentResource::setExecucioMassivaCustodiarId));
        register(DocumentResource.PERSPECTIVE_RESUM_CODE, new ResumPerspectiveApplicator());
        register(DocumentResource.Fields.adjunt, new AdjuntFieldDownloader());
        register(DocumentResource.Fields.firmaAdjunt, new FirmaFieldDownloader());
        register(DocumentResource.Fields.imprimible, new ImprimibleFieldDownloader());
        register(DocumentResource.Fields.original, new OriginalFieldDownloader());
        register(DocumentResource.Fields.metaDocument, new MetaDocumentOnchangeLogicProcessor());
        register(DocumentResource.Fields.adjunt, new AdjuntOnchangeLogicProcessor());
        register(DocumentResource.Fields.firmaAdjunt, new FirmaAdjuntOnchangeLogicProcessor());
        register(DocumentResource.Fields.hasFirma, new HasFirmaOnchangeLogicProcessor());
        register(DocumentResource.ACTION_ENVIAR_VIA_EMAIL_CODE, new EnviarViaEmailActionExecutor());
        register(DocumentResource.ACTION_MOURE_CODE, new MoureCopiarVincularActionExecutor());
        register(DocumentResource.ACTION_PUBLICAR_CODE, new PublicarActionExecutor());
        register(DocumentResource.ACTION_NOTIFICAR_CODE, new NotificarActionExecutor());
        register(DocumentResource.ACTION_ENVIAR_PORTAFIRMES_CODE, new EnviarPortafirmesActionExecutor());
        register(DocumentResource.ACTION_RESUM_IA, new ResumIaActionExecutor());
        //Accions massives desde la pipella de contingut
        register(DocumentResource.REPORT_DESCARREGAR_MASSIU, new DescarregarDocumentsMassiuZipGenerator());
        register(DocumentResource.ACTION_MASSIVE_NOTIFICAR_CODE, new NotificarDocumentsActionExecutor());
        register(DocumentResource.ACTION_MASSIVE_CANVI_TIPUS_CODE, new CanviTipusDocumentsActionExecutor());
        register(DocumentResource.ACTION_GET_CSV_LINK, new CsvLinkActionExecutor());
        register(DocumentResource.ACTION_CONVERTIR_DEFINITIU, new ConvertirDefinitiuActionExecutor());
        register(DocumentResource.ACTION_GUARDAR_ARXIU, new GuardarArxiuActionExecutor());
        //Flux de firma, firma en navegador, document PINBAL, viaFirma (formularis modals)
        register(DocumentResource.ACTION_FIRMA_WEB_INI, new IniciarFirmaWebActionExecutor());
        register(DocumentResource.ACTION_NEW_DOC_PINBAL, new NouDocumentPinbalActionExecutor());
        register(DocumentResource.ACTION_VIA_FIRMA, new ViaFirmaActionExecutor());
        register(DocumentResource.REPORT_DESCARREGAR_VERSIO_CODE, new DescarregarVersionReportGenerator());
        register(DocumentResource.REPORT_PINBAL_FORMULARI, new PinbalFormulariReportGenerator());
        //Dades externes
        register(DocumentResource.Fields.digitalitzacioPerfil, new PerfilsDigitalitzacioOptionsProvider());
        register(DocumentResource.Fields.digitalitzacioPerfil, new DigitalitzacioPerfilOnchangeLogicProcessor());
        register(DocumentResource.ViaFirmaForm.Fields.viaFirmaDispositiuCodi, new ViaFirmaDispositiuOptionsProvider());
        register(null, new InitialOnChangeDocumentResourceLogicProcessor());
    }

    @Override
    protected String additionalSpringFilter(String currentSpringFilter, String[] namedQueries) {
        String entitatActualCodi = configHelper.getEntitatActualCodi();
        String rolActual = configHelper.getRolActual();

        EntitatEntity entitat = TempsTraca.mesura("entityComprovarHelper.comprovarEntitat",
            () -> entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true, false));

        // 1. Lista centralizada de filtros activos
        List<Filter> activeFilters = new ArrayList<>();

        // 2. Filtro base (siempre se añade)
        Filter filtreBase = FilterBuilder.equal(
            ContingutResource.Fields.entitat + "." + EntitatResource.Fields.codi,
            entitatActualCodi != null ? entitatActualCodi : "................................................................................"
        );
        activeFilters.add(filtreBase);

        Map<String, String> mapaNamedQueries = Utils.namedQueriesToMap(namedQueries);
        if (mapaNamedQueries.isEmpty()) {
            return activeFilters.get(0).generate();
        }

        // 3. Comprobación de permisos
        List<MetaExpedientEntity> metaExpedientsPermesos = TempsTraca.mesura("metaExpedientHelper.findPermesosAccioMassiva",
            () -> metaExpedientHelper.findPermesosAccioMassiva(entitat.getId(), rolActual));

        if (metaExpedientsPermesos == null || metaExpedientsPermesos.isEmpty()) {
            return FilterBuilder.equal("id", 0).generate(); // Sense permisos
        }

        boolean nomesAgafats = RolHelper.isNotAdminNiAdminOrgan(rolActual);
        String codiUsuariActual = SecurityContextHolder.getContext().getAuthentication().getName();

        // 4. Lógica específica para consultas MASSIU
        if (mapaNamedQueries.containsKey("MASSIU_PORTAFIRMES") ||
            mapaNamedQueries.containsKey("MASSIU_DEFINITIU") ||
            mapaNamedQueries.containsKey("MASSIU_PASARELA") ||
            mapaNamedQueries.containsKey("MASSIU_PENDENT_ARXIU") ||
            mapaNamedQueries.containsKey("MASSIU_ENLLAC_CSV")) {

            // 4.1. Filtro de MetaExpedients Permesos (Común a todos los MASSIU)
            List<Long> metaExpedientsPermesosIds = metaExpedientsPermesos.stream()
                .map(MetaExpedientEntity::getId)
                .collect(Collectors.toList());

            String procedimentId = DocumentResource.Fields.expedient + "." + ExpedientResource.Fields.metaExpedient + ".id";
            Filter filtreMeta = buildInFilter(procedimentId, Utils.getIdsEnGruposMil(metaExpedientsPermesosIds));
            if (filtreMeta != null) {
                activeFilters.add(filtreMeta);
            }

            // 4.2. Ramificación según el tipo de MASSIU
            if (mapaNamedQueries.containsKey("MASSIU_PENDENT_ARXIU")) {

                activeFilters.add(FilterBuilder.equal(ContingutResource.Fields.esborrat, 0));
                activeFilters.add(FilterBuilder.and(
                    FilterBuilder.equal(DocumentResource.Fields.expedient + "." + ContingutResource.Fields.esborrat, 0),
                    FilterBuilder.equal(DocumentResource.Fields.expedient + "." + ExpedientResource.Fields.estat, ExpedientEstatEnumDto.OBERT)
                ));

                if (nomesAgafats) {
                    activeFilters.add(FilterBuilder.equal(
                        DocumentResource.Fields.expedient + "." + ExpedientResource.Fields.agafatPer + "." + UsuariResource.Fields.codi,
                        codiUsuariActual));
                }

            } else {
                // Filtros comunes a ENLLAC_CSV, PORTAFIRMES y PASARELA
                activeFilters.add(FilterBuilder.equal(ContingutResource.Fields.esborrat, 0)); // NO BORRAT
                activeFilters.add(FilterBuilder.equal(DocumentResource.Fields.documentTipus, DocumentTipusEnumDto.DIGITAL.toString())); // DIGITAL
                activeFilters.add(FilterBuilder.isNull(DocumentResource.Fields.gesDocAdjuntId));

                if (mapaNamedQueries.containsKey("MASSIU_ENLLAC_CSV")) {
                    activeFilters.add(FilterBuilder.or(
                        FilterBuilder.equal(DocumentResource.Fields.estat, DocumentEstatEnumDto.FIRMAT.toString()),
                        FilterBuilder.equal(DocumentResource.Fields.estat, DocumentEstatEnumDto.CUSTODIAT.toString()),
                        FilterBuilder.equal(DocumentResource.Fields.estat, DocumentEstatEnumDto.DEFINITIU.toString())
                    ));
                } else {
                    // PORTAFIRMES, PASARELA o DEFINITIU
                    activeFilters.add(FilterBuilder.equal(DocumentResource.Fields.estat, DocumentEstatEnumDto.REDACCIO.toString())); // ESBORRANY
                    if (!mapaNamedQueries.containsKey("MASSIU_DEFINITIU")) {
                        // Enviar a Portafirmes i firma al navegador converteixen el document a PDF: només els formats que el
                        // plugin de conversió configurat pot convertir (la resta fallaria). Marcar com a definitiu no converteix.
                        // El LIKE de spring-filter no distingeix majúscules (upper als dos costats).
                        activeFilters.add(FilterBuilder.or(
                            pluginHelper.conversioExtensionsConvertiblesPdf().stream()
                                .sorted()
                                .map(extensio -> FilterBuilder.like(DocumentResource.Fields.fitxerNom, "%." + extensio))
                                .collect(Collectors.toList())
                        ));
                    }

                    // Marcar com a definitiu: mateixos documents que l'enviament a Portafirmes (com el JSP, que fa servir
                    // DocumentRepository.findDocumentsPerFirmaMassiu per a totes dues pantalles), sense el filtre de format
                    if (mapaNamedQueries.containsKey("MASSIU_PORTAFIRMES") || mapaNamedQueries.containsKey("MASSIU_DEFINITIU")) {
                        String portafirmesField = DocumentResource.Fields.metaDocument + "." + MetaDocumentResource.Fields.firmaPortafirmesActiva;
                        activeFilters.add(FilterBuilder.equal(portafirmesField, true));
                    } else if (mapaNamedQueries.containsKey("MASSIU_PASARELA")) {
                        String pasarelaField = DocumentResource.Fields.metaDocument + "." + MetaDocumentResource.Fields.firmaPassarelaActiva;
                        activeFilters.add(FilterBuilder.equal(pasarelaField, true));
                    }
                }
            }
        }

        if (activeFilters.size() == 1) {
            return TempsTraca.mesura("Filter.generate", () -> activeFilters.get(0).generate());
        }
        Filter resultat = FilterBuilder.and(activeFilters.toArray(new Filter[0]));
        return TempsTraca.mesura("Filter.generate", () -> resultat.generate());
    }

    /**
     * Construye un filtro IN agrupado, manejando los nulls y vacíos de forma segura.
     * Evita la duplicación del bucle 'for' que hacía el FilterBuilder.or.
     */
    private Filter buildInFilter(String fieldName, List<String> gruposIds) {
        if (gruposIds == null) return null;

        Filter orFilter = null;
        for (String aux : gruposIds) {
            if (aux != null && !aux.isEmpty()) {
                orFilter = FilterBuilder.or(orFilter, Filter.parse(fieldName + " IN (" + aux + ")"));
            }
        }
        return orFilter;
    }

    @Override
    protected Specification<DocumentResourceEntity> additionalSpecification(String[] namedQueries) {
    	if (Utils.namedQueriesToMap(namedQueries).containsKey("MASSIU_PENDENT_ARXIU")) {
    		return documentsPendentsArxiuSpecification();
    	}
    	return null;
    }

    /**
     * Documents pendents de guardar a l'Arxiu: la mateixa condició que DocumentRepository.findIdsArxiuPendents (JSP),
     * aplicada dins la mateixa select del llistat. Abans s'obtenien els ids amb aquella consulta i s'afegien al filtre
     * com a "id IN (...)": a PRO (11/12/2026), amb 9.404 documents, cada pàgina tardava entre 49 i 85 s. El "left join"
     * amb els annexos de la consulta del JSP aquí és un EXISTS (mateix resultat, sense files repetides). Entitat,
     * document i expedient no esborrats, expedient obert, procediments permesos i "només agafats" ja els aplica
     * additionalSpringFilter. Si es canvia alguna condició, cal canviar-la també a la consulta del JSP.
     */
    private Specification<DocumentResourceEntity> documentsPendentsArxiuSpecification() {
    	return (root, query, cb) -> {
    		//Annex d'una anotació que no s'ha pogut moure a l'expedient de l'Arxiu
    		Subquery<Long> annexosAmbError = query.subquery(Long.class);
    		Root<RegistreAnnexResourceEntity> annex = annexosAmbError.from(RegistreAnnexResourceEntity.class);
    		annexosAmbError.select(annex.<Long>get("id")).where(
    				cb.equal(annex.get("document").get("id"), root.get("id")),
    				cb.isNotNull(annex.get("error")));
    		return cb.or(
    				//Document pujat a RIPEA que no s'ha guardat a l'Arxiu
    				cb.isNull(root.get("arxiuUuid")),
    				cb.exists(annexosAmbError),
    				//Document firmat al Portafirmes, rebut pel callback, que no s'ha guardat a l'Arxiu
    				cb.isNotNull(root.get("gesDocFirmatId")));
    	};
    }

    public class InitialOnChangeDocumentResourceLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {
		@Override
		public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {
			//Camps transient per inicialitzar al carregar el formulari
	        target.setPluginSummarizeActiu(Utils.hasValue(configHelper.getConfig(PropertyConfig.SUMMARIZE_PLUGIN_CLASS)));
	        target.setFuncionariHabilitatDigitalib(RolHelper.doesCurrentUserHasRol("DIB_USER"));
	        target.setDeteccioFirmaAutomaticaActiva(configHelper.getAsBoolean(PropertyConfig.DETECCIO_FIRMA_AUTOMATICA));
	        target.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.SENSE_FIRMA);

	        if(previous.getAdjunt()!=null) {
                new AdjuntOnchangeLogicProcessor().onChange(id, previous, DocumentResource.Fields.adjunt, previous.getAdjunt(), answers, previousFieldNames, target);
            }
		}
    }

    public class PerfilsDigitalitzacioOptionsProvider implements FieldOptionsProvider {
		public List<FieldOption> getOptions(String fieldName, Map<String,String[]> requestParameterMap) {
			List<DigitalitzacioPerfilDto> fluxosDto = pluginHelper.digitalitzacioPerfilsDisponibles();
			List<FieldOption> resultat = new ArrayList<FieldOption>();
			if (fluxosDto!=null) {
				for (DigitalitzacioPerfilDto flx: fluxosDto) {
					resultat.add(new FieldOption(flx.getCodi(), flx.getNom()));
				}
			}
			return resultat;
		}
	}

    public class ViaFirmaDispositiuOptionsProvider implements FieldOptionsProvider {
		@Override
		public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
			String[] requestParam = requestParameterMap.get(DocumentResource.ViaFirmaForm.Fields.codiUsuariViaFirma);
			String vfUserCodi = requestParam!=null?requestParam[0]:"";
			List<ViaFirmaDispositiuDto> dispos = pluginHelper.getDeviceUser(
					vfUserCodi,
					firmaViaFirmaHelper.getViaFirmaUsuariPassword(vfUserCodi));
			List<FieldOption> resultat = new ArrayList<FieldOption>();
			if (dispos!=null) {
				for (ViaFirmaDispositiuDto dsp: dispos) {
					resultat.add(new FieldOption(dsp.getCodi(), dsp.getDescripcio()));
				}
			}
			return resultat;
		}
    }

    @Override
    public DocumentResource create(DocumentResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) {
    	try {
    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
			ContingutEntity pare = null;
    		if (resource.getCarpeta()!=null) {
    			pare = contingutRepository.findById(resource.getCarpeta().getId()).get();
    		} else {
    			pare = contingutRepository.findById(resource.getExpedient().getId()).get();
    		}
    		procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, pare.getExpedientPare().getId());
    		DocumentDto documentCreat = documentHelper.crearDocument(
    				entitatEntity.getId(),
                    resource.toDocumentDto(),
    				pare,
    				true,
    				false,
    				true);
    		resource.setId(documentCreat.getId());
    		afterDbChange(documentCreat.getExpedientId());
    	} catch (ValidationException ex) {
    		throw ex;
    	} catch (Exception ex) {
    		excepcioLogHelper.addExcepcio("/document/"+resource.getId()+"/create", ex);
    		throw new ValidationException(messageHelper.getMissatgeError(ex));
    	}
    	return resource;
    }

    @Override
    public void delete(Long id, Map<String, AnswerRequiredException.AnswerValue> answers) throws ResourceNotFoundException {
    	try {
    		Long expedientId = documentRepository.findById(id).get().getExpedient().getId();
    		procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, expedientId);
    		EntitatEntity entitatEntity = entitatRepository.findByCodi(configHelper.getEntitatActualCodi());
    		contingutHelper.deleteReversible(entitatEntity.getId(), id, null, configHelper.getRolActual());
    		afterDbChange(expedientId);
    	} catch (Exception ex) {
    		if (!(ex instanceof ValidationException)) excepcioLogHelper.addExcepcio("/document/"+id+"/delete", ex);
    		throw new ResourceNotDeletedException(getResourceClass(), String.valueOf(id), messageHelper.getMissatgeError(ex), ex);
    	}
    }

    @Override
	public DocumentResource update(Long id, DocumentResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) throws ResourceNotFoundException {
    	// Fora del try: el catch d'aquest mètode només registra l'excepció, i el bloqueig ha d'arribar a l'usuari.
    	procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, getExpedientId(resource.getId()));
    	try {
    		DocumentEntity documentActual = documentRepository.findById(resource.getId()).get();
            EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
            DocumentDto documentActualitzat = documentHelper.updateDocument(
                    entitatEntity.getId(),
                    documentActual,
                    resource.toDocumentDto(),
                    true);
            resource.setId(documentActualitzat.getId());
            afterDbChange(documentActual.getExpedient().getId());
    	} catch (Exception ex) {
    		excepcioLogHelper.addExcepcio("/document/"+resource.getId()+"/update", ex);
    	}
    	return resource;
    }

    /**
     * Accions que es poden executar sobre un document encara que el seu expedient tingui un procés en segon pla en
     * curs (veure artifactActionExec): les que no modifiquen l'expedient.
     */
    private static final Set<String> ACCIONS_PERMESES_AMB_PROCES_EN_CURS = new HashSet<>(Arrays.asList(
    		DocumentResource.ACTION_ENVIAR_VIA_EMAIL_CODE,
    		DocumentResource.ACTION_RESUM_IA,
    		DocumentResource.ACTION_GET_CSV_LINK));

    /**
     * Cap acció pot modificar els documents d'un expedient mentre s'hi executa un procés en segon pla (p.ex. el
     * tancament llançat per un altre usuari). Mateix criteri que ExpedientResourceServiceImpl.artifactActionExec:
     * es comprova l'element de l'acció (id) o els del formulari si és una acció individual, però no les massives.
     */
    @Override
    @Transactional
    public <P extends Serializable> Serializable artifactActionExec(Long id, String code, P params) throws ArtifactNotFoundException, ActionExecutionException {
    	if (!ACCIONS_PERMESES_AMB_PROCES_EN_CURS.contains(code)) {
    		List<Long> contingutIds = new ArrayList<>();
    		if (id != null) {
    			contingutIds.add(id);
    		} else if (params instanceof MassiveAction && !((MassiveAction)params).isMassivo() && ((MassiveAction)params).getIds() != null) {
    			contingutIds.addAll(((MassiveAction)params).getIds());
    		}
    		for (Long contingutId: contingutIds) {
    			try {
    				procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, getExpedientId(contingutId));
    			} catch (ValidationException ex) {
    				throw new ActionExecutionException(getResourceClass(), contingutId, code, ex.getMessage());
    			}
    		}
    	}
    	return super.artifactActionExec(id, code, params);
    }

    /** Expedient d'un contingut (document, carpeta o el mateix expedient), o null si no existeix. */
    private Long getExpedientId(Long contingutId) {
    	if (contingutId == null) {
    		return null;
    	}
    	return contingutRepository.findById(contingutId)
    			.map(ContingutEntity::getExpedientPare)
    			.map(ExpedientEntity::getId)
    			.orElse(null);
    }

    /**
     * Refresca les validacions de l'expedient després d'un canvi (creació, modificació o esborrat d'un document).
     *
     * El evict, el recàlcul, l'avís a COMANDA i la notificació SSE es difereixen fins després del commit de la
     * transacció de l'operació i s'executen en un fil de segon pla, de manera que no allarguen la petició.
     * Veure {@link ValidacioPostCommitHelper}.
     */
    private void afterDbChange(Long expedientId) {
    	validacioPostCommitHelper.programarRecalculINotificacio(expedientId);
    }

    @Override
    protected void afterConversion(DocumentResourceEntity entity, DocumentResource resource) {
        TempsTraca.executa("entity.getMetaNode (lazy)", () -> {
        if (entity.getMetaNode() != null) {
            resource.setMetaDocument(ResourceReference.toResourceReference(entity.getMetaNode().getId(), entity.getMetaNode().getNom()));
        }
        });
        resource.setAdjunt(TempsTraca.mesura("adjunt (getFitxerContingut, LOB)", () -> new FileReference(
                entity.getFitxerNom(),
                entity.getFitxerContingut(),
                entity.getFitxerContentType(),
                entity.getFitxerTamany()
        )));
        resource.setFirmaAdjunt(new FileReference(
                entity.getNomFitxerFirmat(),
                null,
                null,
                null
        ));
        resource.setHasFirma(resource.getDocumentFirmaTipus() != DocumentFirmaTipusEnumDto.SENSE_FIRMA);
        resource.setFirmaParcial(DocumentEstatEnumDto.FIRMA_PARCIAL.equals(entity.getEstat()));
    }

    /**
     * Les dades de notificacions, portafirmes, annexos i usuaris es consulten per lots (una consulta de cada
     * tipus per cada {@link #MAX_IDS_CONSULTA} documents) en lloc de fer-ne diverses per document: la graella
     * de contingut de l'expedient demana aquesta perspectiva per a tots els documents alhora.
     */
    private class ResumPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public boolean applyMultiple(String code, List<DocumentResourceEntity> entities, List<DocumentResource> resources) throws PerspectiveApplicationException {
            List<Long> documentIds = entities.stream().map(DocumentResourceEntity::getId).collect(Collectors.toList());
            // [documentId, notificacioEstat, error] de la darrera notificació de cada document amb notificacions
            Map<Long, Object[]> darreresNotificacions = new HashMap<>();
            // error del darrer enviament a portafirmes de cada document amb enviaments
            Map<Long, Boolean> errorsDarrerEnviament = new HashMap<>();
            Set<Long> documentsAmbAnnexosAmbError = new HashSet<>();
            Set<Long> documentsDeAnotacio = new HashSet<>();
            for (List<Long> lot: ListUtils.partition(documentIds, MAX_IDS_CONSULTA)) {
                for (Object[] fila: TempsTraca.mesura("documentNotificacioRepository.findDarreraNotificacioByDocumentIds (lot)", () -> documentNotificacioRepository.findDarreraNotificacioByDocumentIds(lot))) {
                    darreresNotificacions.put((Long)fila[0], fila);
                }
                for (Object[] fila: TempsTraca.mesura("documentPortafirmesRepository.findErrorDarrerEnviamentByDocumentIds (lot)", () -> documentPortafirmesRepository.findErrorDarrerEnviamentByDocumentIds(lot))) {
                    errorsDarrerEnviament.put((Long)fila[0], (Boolean)fila[1]);
                }
                documentsAmbAnnexosAmbError.addAll(TempsTraca.mesura("registreAnnexResourceRepository.findDocumentIdsAmbAnnexosAmbError (lot)", () -> registreAnnexResourceRepository.findDocumentIdsAmbAnnexosAmbError(lot)));
                documentsDeAnotacio.addAll(TempsTraca.mesura("registreAnnexResourceRepository.findDocumentIdsAmbAnnexos (lot)", () -> registreAnnexResourceRepository.findDocumentIdsAmbAnnexos(lot)));
            }
            Map<String, UsuariResourceEntity> usuaris = TempsTraca.mesura("findUsuarisAuditoria (lots)", () -> findUsuarisAuditoria(entities));

            for (int i = 0; i < entities.size(); i++) {
                DocumentResourceEntity entity = entities.get(i);
                DocumentResource resource = resources.get(i);

                resource.setErrors(TempsTraca.mesura("cacheHelper.findErrorsValidacioPerNode", () -> cacheHelper.findErrorsValidacioPerNode(entity.getId())));
                resource.setValid(resource.getErrors().isEmpty());

                Object[] darreraNotificacio = darreresNotificacions.get(entity.getId());
                resource.setAmbNotificacions(darreraNotificacio != null);
                DocumentNotificacioEstatEnumDto estatDarreraNotificacio = darreraNotificacio != null ? (DocumentNotificacioEstatEnumDto)darreraNotificacio[1] : null;
                resource.setEstatDarreraNotificacio(estatDarreraNotificacio != null ? estatDarreraNotificacio.name() : "");
                Boolean isErrorLastNotificacio = darreraNotificacio != null ? (Boolean)darreraNotificacio[2] : null;
                resource.setErrorDarreraNotificacio(isErrorLastNotificacio != null ? isErrorLastNotificacio : false);

                Boolean isErrorLastEnviament = errorsDarrerEnviament.get(entity.getId());
                resource.setErrorEnviamentPortafirmes(isErrorLastEnviament != null ? isErrorLastEnviament : false);

                //Document provinent d'un annex d'anotació que ha quedat amb error: pendent de moure
                //a la sèrie documental del procediment. Equival a DocumentEntity.isPendentMoverArxiu(),
                //que és el que fa servir la interfície JSP.
                resource.setPendentMoverArxiu(documentsAmbAnnexosAmbError.contains(entity.getId()));
                //Document provinent d'un annex d'anotació: no es pot esborrar. Equival a DocumentDto.documentDeAnotacio del JSP.
                resource.setDocumentDeAnotacio(documentsDeAnotacio.contains(entity.getId()));
                //Justificant de registre: de moment no es pot esborrar. Equival a DocumentDto.justificantRegistre del JSP.
                resource.setJustificantRegistre(RegistreJustificantUtils.isJustificantRegistre(
                        entity.isJustificantMoureError(),
                        entity.getMetaDocument() != null ? entity.getMetaDocument().getCodi() : null,
                        entity.getNumeroRegistre(),
                        resource.isDocumentDeAnotacio()));

                TempsTraca.executa("mapeig metaDocument (lazy + newInstanceMap)", () -> {
                if (entity.getMetaDocument() != null) {
                    resource.setMetaDocumentInfo(objectMappingHelper.newInstanceMap(
                            entity.getMetaDocument(),
                            MetaDocumentResource.class,
                            "portafirmesResponsables", "serialVersionUID"));
                }
                });

                UsuariResourceEntity createdBy = entity.getCreatedBy() != null ? usuaris.get(entity.getCreatedBy()) : null;
                if (createdBy != null) {
                    resource.setCreatedByFullName(createdBy.getNom() + " (" + createdBy.getCodi() + ")");
                }
                UsuariResourceEntity lastModifiedBy = entity.getLastModifiedBy() != null ? usuaris.get(entity.getLastModifiedBy()) : null;
                if (lastModifiedBy != null) {
                    resource.setLastModifiedByFullName(lastModifiedBy.getNom() + " (" + lastModifiedBy.getCodi() + ")");
                }
            }
            return true;
        }

        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
            applyMultiple(code, Collections.singletonList(entity), Collections.singletonList(resource));
        }

        private Map<String, UsuariResourceEntity> findUsuarisAuditoria(List<DocumentResourceEntity> entities) {
            Set<String> codis = new HashSet<>();
            for (DocumentResourceEntity entity: entities) {
                if (entity.getCreatedBy() != null) codis.add(entity.getCreatedBy());
                if (entity.getLastModifiedBy() != null) codis.add(entity.getLastModifiedBy());
            }
            Map<String, UsuariResourceEntity> usuaris = new HashMap<>();
            for (List<String> lot: ListUtils.partition(new ArrayList<>(codis), MAX_IDS_CONSULTA)) {
                for (UsuariResourceEntity usuari: usuariResourceRepository.findAllById(lot)) {
                    usuaris.put(usuari.getId(), usuari);
                }
            }
            return usuaris;
        }
    }

    private class PathPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
            resource.setTreePath(TempsTraca.mesura("contingutResourceHelper.getTreePath", () -> contingutResourceHelper.getTreePath(entity)));
        }
    }

    private class ArxiuDocumentPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
            Document arxiuDocument = TempsTraca.mesura("pluginHelper.arxiuDocumentConsultar (Arxiu)", () -> pluginHelper.arxiuDocumentConsultar(
                    entity.getId(), entity.getNom(), entity.getArxiuUuid(), entity.getEntitat().getCodi(),
                    null, null, true, false));
            ArxiuDetallDto arxiu = TempsTraca.mesura("contingutResourceHelper.getArxiuDocumentDetall", () -> contingutResourceHelper.getArxiuDocumentDetall(arxiuDocument,entity.getEntitat().getId()));
            resource.setArxiu(arxiu);
        }
    }

    private class ProcedimentPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
		@Override
		public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
			resource.setMetaExpedient(TempsTraca.mesura("entity.getExpedient().getMetaExpedient (lazy)", () -> ResourceReference.toResourceReference(
					entity.getExpedient().getMetaExpedient().getId(),
					entity.getExpedient().getMetaExpedient().getNom())));
		}
    }

    private class FirmesPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
        	try {
	        	if (!DocumentFirmaTipusEnumDto.SENSE_FIRMA.equals(entity.getDocumentFirmaTipus())) {
	        		if (Utils.hasValue(entity.getArxiuUuid())) {
	        			resource.setFirmes(TempsTraca.mesura("pluginHelper.validaSignaturaObtenirFirmes (Arxiu)", () -> pluginHelper.validaSignaturaObtenirFirmes(entity.getArxiuUuid(), false)));
	        		} else if (entity.getGesDocAdjuntId()!=null) {
	        			try (TempsTraca.Tram tramGesDoc = TempsTraca.inicia("gestio documental + validaSignaturaObtenirFirmes")) {
	        			ByteArrayOutputStream streamDoc = new ByteArrayOutputStream();
	        			pluginHelper.gestioDocumentalGet(entity.getGesDocAdjuntId(), PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS, streamDoc);

	        			ByteArrayOutputStream streamFirma = null;
	        			if (entity.getGesDocAdjuntFirmaId()!=null) {
	        				streamFirma = new ByteArrayOutputStream();
	            			pluginHelper.gestioDocumentalGet(entity.getGesDocAdjuntFirmaId(), PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS, streamFirma);
	        			}
	        			resource.setFirmes(pluginHelper.validaSignaturaObtenirFirmes(
	        					entity.getFitxerNom(),
	        					streamDoc.toByteArray(),
	        					streamFirma!=null?streamFirma.toByteArray():null,
	        					entity.getFitxerContentType(),
	        					false));
	        			}
	        		}
	        	}
        	} catch (Exception ex) {
        		excepcioLogHelper.addExcepcio("/expedient/FirmesPerspectiveApplicator", ex);
                ArxiuFirmaDto arxiuFirmaDto = new ArxiuFirmaDto();
                arxiuFirmaDto.setErrorFirma(true);
                arxiuFirmaDto.setErrorDesc(ex.getMessage());
                resource.setFirmes(List.of(arxiuFirmaDto));
        	}
        }
    }

    private class ArxiuVersionsPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
            List<DocumentVersioDto> versions = TempsTraca.mesura("contingutResourceHelper.getVersions", () -> contingutResourceHelper.getVersions(entity));
            resource.setVersions(versions);
            resource.setCsvLinkUrl(configHelper.getConfig(PropertyConfig.CONCSV_BASE_URL));
        }
    }

    private class CountPerspectiveApplicator implements PerspectiveApplicator<DocumentResourceEntity, DocumentResource> {
        @Override
        public void applySingle(String code, DocumentResourceEntity entity, DocumentResource resource) throws PerspectiveApplicationException {
        	if (entity.getMetaNode() != null)
        		resource.setNumMetaDades(TempsTraca.mesura("entity.getMetaNode().getMetaDades (lazy)", () -> entity.getMetaNode().getMetaDades().size()));
            resource.setNumMoviments(TempsTraca.mesura("contingutMovimentRepository.countByContingutId", () -> contingutMovimentRepository.countByContingutId(entity.getId())));
        }
    }

    // FieldDownloader
    private class AdjuntFieldDownloader implements FieldDownloader<DocumentResourceEntity> {
        @Override
        public DownloadableFile download(DocumentResourceEntity entity, String fieldName, OutputStream out) {

        	DocumentEntity document = documentHelper.comprovarDocumentDinsExpedientAccessible(
        			entity.getEntitat().getId(),
        			entity.getId(),
					true,
					false);

        	FitxerDto fitxerDto = documentHelper.getFitxerAssociat(document, null);

            return new DownloadableFile(
            		fitxerDto.getNom(),
            		fitxerDto.getContentType(),
            		fitxerDto.getContingut()
            );
        }
    }
    private class FirmaFieldDownloader implements FieldDownloader<DocumentResourceEntity> {
        @Override
        public DownloadableFile download(DocumentResourceEntity entity, String fieldName, OutputStream out) {

        	DocumentEntity document = documentHelper.comprovarDocumentDinsExpedientAccessible(
        			entity.getEntitat().getId(),
        			entity.getId(),
					true,
					false);

        	FitxerDto fitxerDto = documentHelper.getFitxerFirmaSeparada(document);

            return new DownloadableFile(
            		fitxerDto.getNom(),
            		fitxerDto.getContentType(),
            		fitxerDto.getContingut()
            );
        }
    }
    private class ImprimibleFieldDownloader implements FieldDownloader<DocumentResourceEntity> {
        @Override
        public DownloadableFile download(DocumentResourceEntity entity, String fieldName, OutputStream out) {

        	DocumentEntity document = documentHelper.comprovarDocumentDinsExpedientAccessible(
        			entity.getEntitat().getId(),
        			entity.getId(),
					true,
					false);

        	FitxerDto fitxerDto = pluginHelper.arxiuDocumentVersioImprimible(document);

            return new DownloadableFile(
            		fitxerDto.getNom(),
            		fitxerDto.getContentType(),
            		fitxerDto.getContingut()
            );
        }
    }
    private class OriginalFieldDownloader implements FieldDownloader<DocumentResourceEntity> {
        @Override
        public DownloadableFile download(DocumentResourceEntity entity, String fieldName, OutputStream out) {

        	DocumentEntity document = documentHelper.comprovarDocumentDinsExpedientAccessible(
        			entity.getEntitat().getId(),
        			entity.getId(),
					true,
					false);

        	FitxerDto fitxerDto = documentHelper.getContingutOriginal(document);

            return new DownloadableFile(
            		fitxerDto.getNom(),
            		fitxerDto.getContentType(),
            		fitxerDto.getContingut()
            );
        }
    }

    private class DigitalitzacioPerfilOnchangeLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {
        @Override
        public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {
            if (fieldValue != null) {
            	UsuariResourceEntity usuari = usuariResourceRepository.findById(SecurityContextHolder.getContext().getAuthentication().getName()).get();
    			String dadesURL = previous.getExpedient().getId()+"#"+previous.getId()+"#"+SecurityContextHolder.getContext().getAuthentication().getName();
				String paramSecure = Utils.encripta(dadesURL, configHelper.getConfig(PropertyConfig.CLAU_ENCRIPTACIO));
            	String urlReturn = configHelper.getConfig(PropertyConfig.BASE_URL) + "/modal/digitalitzacio/event/resultatScan/"+paramSecure+"/";
        		DigitalitzacioTransaccioRespostaDto respostaDto = pluginHelper.digitalitzacioIniciarProces(
        				usuari.getIdioma()!=null?usuari.getIdioma().toString():"ca",
        				fieldValue.toString(),
        				usuari.toUsuariDto(),
        				urlReturn);
        		target.setDigitalitzacioProcesUrl(respostaDto.getUrlRedireccio());
        	}
        }
    }

    private class MetaDocumentOnchangeLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {
        @Override
        public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {
            if (fieldValue != null) {
                ResourceReference<MetaDocumentResource, Long> resourceReference = (ResourceReference<MetaDocumentResource, Long>) fieldValue;
                Optional<MetaDocumentResourceEntity> optionalDocumentResource = metaDocumentResourceRepository.findById(resourceReference.getId());
                optionalDocumentResource.ifPresent(metaDocumentResourceEntity -> {
                    target.setNtiOrigen(metaDocumentResourceEntity.getNtiOrigen());
                    target.setNtiEstadoElaboracion(metaDocumentResourceEntity.getNtiEstadoElaboracion());
                });
            } else {
                target.setNtiOrigen(null);
                target.setNtiEstadoElaboracion(null);
            }
        }
    }

    private class AdjuntOnchangeLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {

        @Override
        public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {
            if (fieldValue != null) {
                FileReference adjunt = (FileReference) fieldValue;

                target.setFitxerNom(adjunt.getName());
                target.setFitxerContingut(adjunt.getContent());
                target.setFitxerTamany(adjunt.getContentLength());
              //La majoria de les vegades no arriba el contentType, al detectaFirmaDocument l'emplenam si es buid
                target.setFitxerContentType(adjunt.getContentType());

                if (Boolean.parseBoolean(configHelper.getConfig(PropertyConfig.DETECCIO_FIRMA_AUTOMATICA))) {

                	SignatureInfoDto signatureInfoDto = pluginHelper.detectaFirmaDocument(
                			adjunt.getContent(),
                			Utils.getFitxerContentType(adjunt.getName(), adjunt.getContentType()));

                    target.setAmbFirma(signatureInfoDto.isSigned());
                    target.setHasFirma(signatureInfoDto.isSigned());
                    target.setValidacioFirmaCorrecte(!signatureInfoDto.isError());
                    target.setValidacioFirmaErrorMsg(signatureInfoDto.getErrorMsg());

                    if (signatureInfoDto.isSigned()) {
                        target.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA);
                    } else {
                    	target.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.SENSE_FIRMA);
                    }
                }
            } else {
            	target.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.SENSE_FIRMA);
                target.setFitxerNom(null);
                target.setFitxerContingut(null);
                target.setFitxerTamany(null);
                target.setFitxerContentType(null);
                target.setAmbFirma(false);
                target.setHasFirma(false);
                target.setValidacioFirmaCorrecte(false);
                target.setValidacioFirmaErrorMsg("");
            }
        }
    }
    private class FirmaAdjuntOnchangeLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {
        @Override
        public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {

            if (fieldValue != null) {
                FileReference adjunt = (FileReference) fieldValue;
                target.setAmbFirma(true);
                target.setHasFirma(true);
                target.setNomFitxerFirmat(adjunt.getName());
                target.setFirmaNom(adjunt.getName());
                target.setFirmaContingut(adjunt.getContent());
//                target.(adjunt.getContentLength());
                target.setFirmaContentType(adjunt.getContentType());

            } else {
                target.setAmbFirma(false);
                target.setHasFirma(false);
                target.setNomFitxerFirmat(null);
                target.setFirmaNom(null);
                target.setFirmaContingut(null);
//                target.(null);
                target.setFirmaContentType(null);
            }
        }
    }
    private class HasFirmaOnchangeLogicProcessor implements OnChangeLogicProcessor<DocumentResource> {
        @Override
        public void onChange(Serializable id, DocumentResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource target) {
            boolean isDeteccioFirmaAutomaticaActiva = configHelper.getAsBoolean(PropertyConfig.DETECCIO_FIRMA_AUTOMATICA);
            boolean ambFirma = fieldValue != null && (Boolean) fieldValue;

            if (isDeteccioFirmaAutomaticaActiva) {
                if (!DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA.equals(previous.getDocumentFirmaTipus())) {
                    target.setDocumentFirmaTipus(ambFirma
                            ? DocumentFirmaTipusEnumDto.FIRMA_SEPARADA
                            : DocumentFirmaTipusEnumDto.SENSE_FIRMA);
                }
            } else if (ambFirma && DocumentFirmaTipusEnumDto.SENSE_FIRMA.equals(previous.getDocumentFirmaTipus())) {
            	//Quant no hi ha detecció de firma, i s'ha marcat document amb firma, preseleccionar firma adjunta (el cas mes probable)
            	target.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA);
            }
        }
    }

    private class EnviarViaEmailActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.EnviarViaEmailFormAction, DocumentResource> {

        @Override
        public DocumentResource exec(String code, DocumentResourceEntity entity, DocumentResource.EnviarViaEmailFormAction params) throws ActionExecutionException {

        	try {

        		List<String> emails = new ArrayList<String>();
        		List<String> destinataris = new ArrayList<String>();

	            if (params.getEmail()!=null && !params.getEmail().isEmpty()) {
	            	emails = Arrays.asList(params.getEmail().split(","));
	            }

	            if (params.getResponsables()!=null && !params.getResponsables().isEmpty()) {
	                destinataris = params.getResponsables().stream()
	                        .map(ResourceReference::getId)
	                        .collect(Collectors.toList());
	            }

	            if (emails!=null || destinataris!=null) {
	            	emailHelper.enviarDocument(entity.getId(), emails, destinataris, params.getVersioDocument());
	            }

	            return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/EnviarViaEmailActionExecutor", e);
				throw new ActionExecutionException(DocumentResource.class, null, code, e.getMessage());
			}
        }

        @Override
        public void onChange(Serializable id, DocumentResource.EnviarViaEmailFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource.EnviarViaEmailFormAction target) {
            if (fieldName == null) {
                DocumentResourceEntity entity = documentResourceRepository.findById((Long) id).orElse(null);
                if (entity != null) {
                    if (
                        !(entity.getDocumentTipus() == DocumentTipusEnumDto.DIGITAL || entity.getDocumentTipus() == DocumentTipusEnumDto.IMPORTAT)
                            || !(
                                    (entity.getArxiuEstat() == ArxiuEstatEnumDto.DEFINITIU || entity.getEstat() == DocumentEstatEnumDto.FIRMA_PARCIAL)
                                            || Boolean.parseBoolean(aplicacioService.propertyFindByNom(PropertyConfig.IMPRIMIBLE_NO_FIRMAT_ACTIU))
                            )
                    ) {
                        target.setVersioDocument(VersioDocumentEnum.ORIGINAL);
                        target.setDisableVersioDocument(true);
                    }
                }
            }
        }
    }

    private class CanviTipusDocumentsActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.UpdateTipusDocumentFormAction, DocumentResource> {

		@Override
		public void onChange(Serializable id, UpdateTipusDocumentFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, UpdateTipusDocumentFormAction target) {}

		@Override
		public DocumentResource exec(String code, DocumentResourceEntity entity, UpdateTipusDocumentFormAction params) throws ActionExecutionException {
    		try {

    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

                if (params!=null) {
                	Long expedientId = null; //Tots els documents son del mateix expedient.
                	for (Long id: params.getIds()) {
                		DocumentEntity  document = documentHelper.comprovarDocument(entitatEntity.getId(), id, false, true, false, false, false, configHelper.getRolActual());
                		expedientId = document.getExpedient().getId();
            			documentHelper.updateTipusDocumentDocument(
            					entitatEntity.getId(),
            					document,
            					params.getMetaDocument().getId(),
            					false);
                	}
                	if (expedientId!=null) {
                		afterDbChange(expedientId);
                	}
                }

                return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/CanviTipusDocumentsActionExecutor", e);
				String msg = messageHelper.getMessage("document.canviTipus.reject")+": "+e.getMessage();
				throw new ActionExecutionException(DocumentResource.class, null, code, msg);
			}
		}
    }
    private class DescarregarDocumentsMassiuZipGenerator implements ReportGenerator<DocumentResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public List<Serializable> generateData(String code, DocumentResourceEntity entity, MassiveAction params) throws ReportGenerationException {
			List<Serializable> parametres = new ArrayList<Serializable>();
			parametres.add(entity!=null?entity.getId():0l);
			parametres.add(params);
			return parametres;
		}

		@Override
		public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {

    		try {

	    		ExpedientResource.MassiveAction params = (ExpedientResource.MassiveAction)data.get(1);
	    		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
        		FitxerDto fitxerDto = documentHelper.getZipFromDocumentsIds(entitatEntity.getId(), params.getIds());
                return new DownloadableFile(
            			fitxerDto.getNom(),
            			fitxerDto.getContentType(),
	            		fitxerDto.getContingut());

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/expedient/descarregarDocumentsMassiuZip", e);
				String msg = messageHelper.getMessage("document.descarregar.reject")+": "+e.getMessage();
				throw new ActionExecutionException(ExpedientResource.class, null, code, msg);
			}
		}
    }
    private class DescarregarVersionReportGenerator implements ReportGenerator<DocumentResourceEntity, DocumentResource.DescarregarVersionFormAction, FitxerDto> {

        @Override
        public List<FitxerDto> generateData(String code, DocumentResourceEntity entity, DocumentResource.DescarregarVersionFormAction params) throws ReportGenerationException {
            try {
                List<FitxerDto> parametres = new ArrayList<FitxerDto>();
                parametres.add(documentHelper.getFitxerAssociat(entity.getId(), params.getVersion()));
                return parametres;
            } catch (Exception e) {
                excepcioLogHelper.addExcepcio("/expedient/"+entity.getId()+"/descarregarDocumentsMassiuZip", e);
                String msg = messageHelper.getMessage("document.descarregar.reject")+": "+e.getMessage();
                throw new ActionExecutionException(ExpedientResource.class, entity.getId(), code, msg);
            }
        }

        @Override
        public DownloadableFile generateFile(String code, List<?> data, ReportFileType fileType, OutputStream out) {
            for(FitxerDto fitxerDto : (List<FitxerDto>) data){
                return new DownloadableFile(
                        fitxerDto.getNom(),
                        fitxerDto.getContentType(),
                        fitxerDto.getContingut()
                );
            }
            return null;
        }

        @Override
        public void onChange(Serializable id, DocumentResource.DescarregarVersionFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, DocumentResource.DescarregarVersionFormAction target) {}
    }

    /**
     * Prepara el document a notificar a partir dels documents seleccionats a la graella de
     * contingut de l'expedient.
     *
     * Amb un unic document no es genera res: es retorna el document seleccionat. Amb mes d'un,
     * es genera el document que els agrupa (un unic PDF si es pot concatenar, si no un zip). Els
     * documents es combinen en l'ordre en que arriben, que es el que ha triat l'usuari al dialeg
     * d'ordenacio.
     *
     * El tipus de document generat es el que ha triat l'usuari quan la propietat
     * es.caib.ripea.notificacio.multiple.tipusdoc esta activada; si no, el tipus
     * NOTIFICACIO_MULTIPLE del procediment. Si el procediment no el te i esta desactivat
     * (es.caib.ripea.metadocument.defecte.notificacio.multiple.actiu), el frontal també demana el
     * tipus a l'usuari i, si no n'arriba cap, l'accio es rebutja.
     */
    private class NotificarDocumentsActionExecutor implements ActionExecutor<DocumentResourceEntity, NotificarDocumentsFormAction, DocumentResource> {

        @Override
        public void onChange(Serializable id, NotificarDocumentsFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, NotificarDocumentsFormAction target) {
            if (NotificarDocumentsFormAction.Fields.metaDocument.equals(fieldName)) {
                if (fieldValue != null) {
                    @SuppressWarnings("unchecked")
                    ResourceReference<MetaDocumentResource, Long> resourceReference = (ResourceReference<MetaDocumentResource, Long>) fieldValue;
                    Optional<MetaDocumentResourceEntity> optionalDocumentResource = metaDocumentResourceRepository.findById(resourceReference.getId());
                    optionalDocumentResource.ifPresent(metaDocumentResourceEntity -> {
                        target.setNtiOrigen(metaDocumentResourceEntity.getNtiOrigen());
                        target.setNtiEstadoElaboracion(metaDocumentResourceEntity.getNtiEstadoElaboracion());
                    });
                } else {
                    target.setNtiOrigen(null);
                    target.setNtiEstadoElaboracion(null);
                }
            }
        }

        @Override
        public DocumentResource exec(String code, DocumentResourceEntity entity, NotificarDocumentsFormAction params) throws ActionExecutionException {
            try {
                EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
                List<Long> documentIds = params.getIds();
                DocumentEntity primerDocument = documentRepository.findById(documentIds.get(0)).get();
                ExpedientEntity expedient = primerDocument.getExpedientPare();

                if (documentIds.size() == 1) {
                    return documentPerNotificar(primerDocument.getId(), primerDocument.getNom(), expedient.getId());
                }

                if (documentHelper.isTipusDocumentNotificacioMultipleDemanat() && params.getMetaDocument() == null) {
                    throw new ValidationException(messageHelper.getMessage("document.notificarDocuments.tipusDocument.requerit"));
                }

                DocumentDto documentDto = documentHelper.crearDocumentNotificacioMultiple(
                        entitatEntity.getId(),
                        expedient,
                        documentIds,
                        !Boolean.FALSE.equals(params.getConcatenar()),
                        params.getMetaDocument() != null ? params.getMetaDocument().getId() : null,
                        params.getNtiOrigen(),
                        params.getNtiEstadoElaboracion());
                return documentPerNotificar(documentDto.getId(), documentDto.getNom(), expedient.getId());

            } catch (Exception e) {
                excepcioLogHelper.addExcepcio("/expedient/NotificarDocumentsActionExecutor", e);
                String msg = messageHelper.getMessage("document.notificarDocuments.reject")+": "+e.getMessage();
                throw new ActionExecutionException(DocumentResource.class, null, code, msg);
            }
        }

        /** Nomes cal el minim que el client necessita per obrir el dialeg de notificacio. */
        private DocumentResource documentPerNotificar(Long documentId, String nom, Long expedientId) {
            DocumentResourceEntity document = new DocumentResourceEntity();
            document.setId(documentId);
            document.setNom(nom);
            ExpedientResourceEntity expedient = new ExpedientResourceEntity();
            expedient.setId(expedientId);
            document.setExpedient(expedient);
            return objectMappingHelper.newInstanceMap(document, DocumentResource.class);
        }
    }
    private class MoureCopiarVincularActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.MoureFormAction, DocumentResource> {

        @Override
        public DocumentResource exec(String code, DocumentResourceEntity entity, DocumentResource.MoureFormAction params) throws ActionExecutionException {

            try {
                EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
                Long contingutDestiId = params.getCarpeta()!=null?params.getCarpeta().getId():params.getExpedient().getId();
                // La carpeta nova es crea una sola vegada i s'hi mouen tots els documents
                boolean crearCarpetaNova = params.getAction() == DocumentResource.MoureFormAction.Action.MOURE && Utils.hasValue(params.getCarpetaNova());
                if (crearCarpetaNova) {
                    contingutDestiId = carpetaHelper.create(
                            entitatEntity.getId(),
                            contingutDestiId,
                            params.getCarpetaNova(),
                            false,
                            null,
                            false,
                            null,
                            false,
                            null,
                            false).getId();
                }
                for (Long contingutOrigenId: params.getIds()) {
                    switch (params.getAction()) {
                    case MOURE:
                        contingutHelper.move(
                        		entitatEntity.getId(),
                        		contingutOrigenId,
                        		contingutDestiId,
                        		null,
                        		configHelper.getRolActual());
                        break;
                    case COPIAR:
                        contingutHelper.copy(entitatEntity.getId(), contingutOrigenId, contingutDestiId, false); //No recursiu
                        break;
                    case VINCULAR:
                        //Recursiu igual que a ContingutController.vincular (POST)
                        contingutHelper.link(entitatEntity.getId(), contingutOrigenId, contingutDestiId, true);
                        break;
                    default:
                        break;
                    }
                }
            } catch (Exception e) {
                excepcioLogHelper.addExcepcio("/expedient/MoureCopiarVincularActionExecutor", e);
                throw new ActionExecutionException(getResourceClass(), null, code, e.getMessage());
            }

            if (!params.isMassivo() && params.getIds().size() == 1){
                DocumentResourceEntity documentResourceEntity = documentResourceRepository.findById(params.getIds().get(0)).get();
                if (documentResourceEntity != null) {
                    return objectMappingHelper.newInstanceMap(documentResourceEntity, DocumentResource.class);
                }
            }

            return null;
        }

        @Override
        public void onChange(Serializable id, DocumentResource.MoureFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource.MoureFormAction target) {}
    }

    private class GuardarArxiuActionExecutor implements ActionExecutor<DocumentResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {

				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

				if (params.isMassivo()) {

					List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());
					ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(
							ExecucioMassivaTipusDto.CUSTODIAR_ELEMENTS_PENDENTS,
							new Date(),
							null,
							configHelper.getRolActual());
					execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.DOCUMENT);

				} else {

					Exception errorGuardant = null;
					entity = documentResourceRepository.findById(params.getIds().get(0)).get();
					if (entity.getArxiuUuid() == null) {
						errorGuardant = documentHelper.guardarDocumentArxiu(entity.getId());
					} else {
						Long registreAnnexId = annexPendentMourerArxiu(entity.getId());
						if (registreAnnexId!=null) {
							errorGuardant = expedientHelper.moveDocumentArxiuNewTransaction(registreAnnexId);
						} else if (entity.isJustificantMoureError()) {
							// El justificant de registre es queda a la sèrie de Regweb: no es mou a l'expedient de l'Arxiu
							throw new ActionExecutionException(
									getResourceClass(),
									entity.getId(),
									code,
									messageHelper.getMessage("document.justificant.registre.no.es.mou"));
						} else if (!StringUtils.isEmpty(entity.getGesDocFirmatId())) {
							errorGuardant = firmaPortafirmesHelper.portafirmesReintentar(entitatEntity.getId(), entity.getId());
						}
					}

					if (errorGuardant!=null) {
						throw new ActionExecutionException(getResourceClass(), entity.getId(), code, errorGuardant.getMessage());
					}
	        	}

				return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio(
						"/document/GuardarArxiuActionExecutor",
						e,
						Utils.getIdsSeparatsComa(params.getIds()),
						"massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, message);
			}
		}

		private Long annexPendentMourerArxiu(Long documentId) {
			List<RegistreAnnexResourceEntity> annexosDoc = registreAnnexResourceRepository.findByDocumentId(documentId);
			if (annexosDoc!=null) {
				for (RegistreAnnexResourceEntity rare: annexosDoc) {
					if (rare.getError() != null && !rare.getError().isEmpty()) {
						return rare.getId();
					}
				}
			}
			return null;
		}
    }

    private class ConvertirDefinitiuActionExecutor implements ActionExecutor<DocumentResourceEntity, MassiveAction, Serializable> {

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			try {
				if (params.getIds()!=null) {
					EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
					for (Long docId: params.getIds()) {
						DocumentEntity document = documentHelper.comprovarDocumentDinsExpedientAccessible(
								entitatEntity.getId(),
								docId,
								false,
								true);
						documentHelper.actualitzarEstat(document, DocumentEstatEnumDto.DEFINITIU);
					}
				}
				int numElem = params!=null && params.getIds()!=null?params.getIds().size():0;
				return "{\"num\": \""+numElem+"\"}";
			} catch (Exception e) {
				String docIdStr = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/document/ConvertirDefinitiuActionExecutor", e, docIdStr, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), docIdStr, code, message);
			}
		}

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}
    }

    private class CsvLinkActionExecutor implements ActionExecutor<DocumentResourceEntity, MassiveAction, Serializable> {

		@Override
		public void onChange(Serializable id, MassiveAction previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, MassiveAction target) {}

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, MassiveAction params) throws ActionExecutionException {
			String docIdsStr = Utils.getIdsSeparatsComa(params.getIds());
			try {
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
                Map<String, String> result = new HashMap<>();
                String urls = "";
                for (Long idDoc: params.getIds()) {
                	urls+=documentHelper.getEnllacCsv(entitatEntity.getId(), idDoc) + "\n";
                }
                result.put("url", urls);
                return (Serializable)result;
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/CsvLinkActionExecutor", e, docIdsStr, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), docIdsStr, code, message);
			}
		}
    }

    private class ViaFirmaActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.ViaFirmaForm, Serializable> {

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
        	List<FieldOption> resultat = new ArrayList<>();
        	if (DocumentResource.ViaFirmaForm.Fields.codiUsuariViaFirma.equals(fieldName)) {
        		Set<ViaFirmaUsuariEntity> vfUsuaris = usuariHelper.viaFirmaUsuarisUsuariActual();
        		if (vfUsuaris!=null) {
        			for (ViaFirmaUsuariEntity vfue: vfUsuaris) {
        				resultat.add(new FieldOption(vfue.getCodi(), vfue.getDescripcio()));
        			}
        		}
        	}
        	return resultat;
        }

		@Override
		public void onChange(Serializable id, ViaFirmaForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, ViaFirmaForm target) {
			if (fieldName==null) {
				DocumentResourceEntity docRes = documentResourceRepository.findById((Long)id).get();
				target.setTitol(docRes.getNom());
				target.setDescripcio("Firm de document "+docRes.getNom()+"["+docRes.getMetaDocument().getNom()+"]");
				target.setDispositiusEnabled(configHelper.getAsBoolean(PropertyConfig.VIAFIRMA_PLUGIN_DISPOSITIUS_ENABLED));
			} else if (DocumentResource.ViaFirmaForm.Fields.interessat.equals(fieldName)) {
				if (fieldValue!=null) {
					Long interessatId = ((ResourceReference<InteressatResource, Long>)fieldValue).getId();
					InteressatResourceEntity intRes = interessatResourceRepository.findById(interessatId).get();
					target.setSignantNom(intRes.getNomComplet());
					target.setSignantNif(intRes.getDocumentNum());
					target.setSignantEmail(intRes.getEmail());
				}
			}
		}

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, ViaFirmaForm params) throws ActionExecutionException {
			try {
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
				ViaFirmaEnviarDto viaFirmaEnviarDto = new ViaFirmaEnviarDto();
				viaFirmaEnviarDto.setTitol(params.getTitol());
				viaFirmaEnviarDto.setDescripcio(params.getDescripcio());
				viaFirmaEnviarDto.setTipusDestinatari(params.getTipusDestinatari());
				viaFirmaEnviarDto.setSignantEmail(params.getSignantEmail());
				viaFirmaEnviarDto.setCodiUsuariViaFirma(params.getCodiUsuariViaFirma());
				viaFirmaEnviarDto.setViaFirmaDispositiuCodi(params.getViaFirmaDispositiuCodi());
				viaFirmaEnviarDto.setSignantNif(params.getSignantNif());
				viaFirmaEnviarDto.setSignantNom(params.getSignantNom());
				viaFirmaEnviarDto.setObservacions(params.getObservacions());
				viaFirmaEnviarDto.setFirmaParcial(params.getFirmaParcial());
				viaFirmaEnviarDto.setValidateCodeEnabled(params.getValidateCodeEnabled());
				viaFirmaEnviarDto.setValidateCode(params.getValidateCode());
				viaFirmaEnviarDto.setRebreCorreu(params.getRebreCorreu());
				viaFirmaEnviarDto.setEmplenable(params.getEmplenable());

				firmaViaFirmaHelper.viaFirmaEnviar(entitatEntity.getId(), entity.getId(), viaFirmaEnviarDto);
				return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/"+entity.getId()+"/ViaFirmaActionExecutor", e);
				throw new ActionExecutionException(
						getResourceClass(),
						entity.getId(),
						code,
						messageHelper.getMessage("document.viaFirma.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class NouDocumentPinbalActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.NewDocPinbalForm, Serializable> {

        /**
         * Opcions dels camps de llista de les dades específiques (camp opcioDadaEspecifica): els valors del camp a
         * PINBAL. Paràmetres: serveiCodi, campCodi, enumTipus i, per als municipis, filtre (codi de la província).
         * Per a països i províncies el filtre és l'idioma de l'usuari.
         */
        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<FieldOption>();
            if (!NewDocPinbalForm.Fields.opcioDadaEspecifica.equals(fieldName)) {
                return resultat;
            }
            String serveiCodi = parametre(requestParameterMap, "serveiCodi");
            String campCodi = parametre(requestParameterMap, "campCodi");
            String enumTipus = parametre(requestParameterMap, "enumTipus");
            if (serveiCodi == null || campCodi == null || enumTipus == null) {
                return resultat;
            }
            String filtre;
            switch (enumTipus) {
                case "PAIS":
                case "PROVINCIA":
                    filtre = "es".equals(LocaleContextHolder.getLocale().getLanguage()) ? "ES" : "CA";
                    break;
                case "MUNICIPI_3":
                case "MUNICIPI_5":
                    filtre = parametre(requestParameterMap, "filtre");
                    if (filtre == null) {
                        // Sense província no hi ha municipis
                        return resultat;
                    }
                    break;
                default:
                    filtre = null;
            }
            try {
                List<ValorEnum> valors = pinbalHelper.getValorsEnum(serveiCodi, campCodi, enumTipus, filtre);
                if (valors != null) {
                    for (ValorEnum valor: valors) {
                        resultat.add(new FieldOption(valor.getCodi(), valor.getValor()));
                    }
                }
            } catch (Exception ex) {
                log.error("No s'han pogut obtenir els valors del camp " + campCodi + " del servei PINBAL " + serveiCodi, ex);
            }
            return resultat;
        }

        private String parametre(Map<String, String[]> requestParameterMap, String nom) {
            String[] valors = requestParameterMap != null ? requestParameterMap.get(nom) : null;
            return valors != null && valors.length > 0 && Utils.isNotEmpty(valors[0]) ? valors[0].trim() : null;
        }

		@Override
		public void onChange(Serializable id, NewDocPinbalForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, NewDocPinbalForm target) {
			if (NewDocPinbalForm.Fields.tipusDocument.equals(fieldName)) {
                if (fieldValue!=null) {
                    ResourceReference<MetaDocumentResource, Long> tipusDocument = (ResourceReference<MetaDocumentResource, Long>) fieldValue;

                    metaDocumentResourceRepository.findById(tipusDocument.getId())
                            .ifPresent(metaDocumentResourceEntity -> {
                                if (metaDocumentResourceEntity.getPinbalServei() != null && metaDocumentResourceEntity.getPinbalServei().getCodi() != null) {
                                    target.setCodiServeiPinbal(metaDocumentResourceEntity.getPinbalServei().getCodi());
                                    target.setFinalitat(metaDocumentResourceEntity.getPinbalFinalitat());
                                    if (previous == null || previous.getTitular() == null) {
                                        seleccionarTitularUnic(
                                                previous != null ? previous.getExpedient() : null,
                                                metaDocumentResourceEntity.getPinbalServei().getPinbalServeiDocsPermesos(),
                                                target);
                                    }
                                } else {
                                    target.setTipusDocument(null);
                                }
                            });
                } else {
                    target.setCodiServeiPinbal(null);
                    target.setFinalitat(null);
                }
			}
		}

		/**
		 * Si l'expedient només té un interessat (sense comptar els representants) que pugui ser el titular de la
		 * consulta al servei, es selecciona per defecte, igual que fa el formulari de notificar. Es fa en triar el
		 * tipus de document perquè els titulars possibles depenen dels tipus de document que admet el servei (el
		 * mateix criteri que el filtre del desplegable, InteressatResource.NAMED_QUERY_PINBAL_TITULAR).
		 * S'ha d'emprar el setter perquè la lògica onChange només detecta com a canvis les cridades als setters.
		 */
		private void seleccionarTitularUnic(
				ResourceReference<ExpedientResource, Long> expedient,
				List<PinbalServeiDocPermesEnumDto> docsPermesos,
				NewDocPinbalForm target) {
			if (expedient == null || expedient.getId() == null) {
				return;
			}
			List<InteressatResourceEntity> titulars = interessatResourceRepository.findByExpedientId(expedient.getId()).stream()
					.filter(interessat -> !interessat.isEsRepresentant())
					.filter(interessat -> PinbalTitularUtils.isTitularPermes(
							toInteressatTipusDto(interessat.getTipus()),
							interessat.getDocumentTipus(),
							docsPermesos))
					.collect(Collectors.toList());
			if (titulars.size() == 1) {
				InteressatResourceEntity titular = titulars.get(0);
				target.setTitular(ResourceReference.<InteressatResource, Long>toResourceReference(
						titular.getId(),
						titular.getCodiNom()));
			}
		}

		private InteressatTipusEnumDto toInteressatTipusDto(InteressatTipusEnum tipus) {
			if (tipus == null) {
				return null;
			}
			switch (tipus) {
				case InteressatPersonaFisicaEntity: return InteressatTipusEnumDto.PERSONA_FISICA;
				case InteressatPersonaJuridicaEntity: return InteressatTipusEnumDto.PERSONA_JURIDICA;
				default: return InteressatTipusEnumDto.ADMINISTRACIO;
			}
		}

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, NewDocPinbalForm params) throws ActionExecutionException {
			try {
				//La entitat ja es comprova a pinbalHelper
				EntitatEntity entitatEntity = entitatRepository.findByCodi(configHelper.getEntitatActualCodi());

	            Exception resultatConsulta = pinbalHelper.pinbalNovaConsultaDinamica(
						entitatEntity.getId(),
                        getPareIdDocumentPinbal(params),
                        params.getTipusDocument().getId(),
						params.getTitular().getId(),
						params.getFinalitat(),
						params.getConsentiment(),
						params.getDadesEspecifiques(),
						configHelper.getRolActual());

	            if (resultatConsulta==null) {
	            	return params;
	            } else {
	            	excepcioLogHelper.addExcepcio("/document/NouDocumentPinbalActionExecutor", resultatConsulta);
	            	throw rebuig(code, resultatConsulta);
	            }
			} catch (ActionExecutionException e) {
				// Ja és el rebuig: no s'ha de tornar a embolcallar (el missatge duria el prefix dues vegades)
				throw e;
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/NouDocumentPinbalActionExecutor", e);
				throw rebuig(code, e);
			}
		}

		/**
		 * Rebuig de la consulta amb el missatge de l'error. base-boot retalla el missatge a 250 caràcters: si l'error és
		 * de l'esquema de la petició (cvc-...), es mostra només el detall de l'esquema, que és el que diu què falla. El
		 * missatge sencer queda al monitor d'integracions.
		 */
		private ActionExecutionException rebuig(String code, Exception error) {
			if (error instanceof PinbalValidacioException) {
				// Errors de camps del formulari: es retornen com a errors de validació (422) perquè es marquin els camps
				PinbalValidacioException errorValidacio = (PinbalValidacioException)error;
				return new AccioValidacioException(
						getResourceClass(),
						null,
						code,
						messageHelper.getMessage("document.nouDocumentPinbal.reject", new Object[]{errorValidacio.getMissatgeGeneral()}),
						errorValidacio.getErrorsCamps());
			}
			String detallEsquema = PinbalFormulariUtils.detallErrorEsquema(error.getMessage());
			String missatge = detallEsquema != null
					? messageHelper.getMessage("document.nouDocumentPinbal.error.esquema", new Object[]{detallEsquema})
					: error.getMessage();
			return new ActionExecutionException(getResourceClass(), null, code, messageHelper.getMessage("document.nouDocumentPinbal.reject", new Object[]{missatge}));
		}

		/**
		 * Contingut pare on es desarà el document generat: la carpeta indicada o, si no n'hi ha, l'expedient.
		 * La carpeta ha de ser una carpeta no esborrada del mateix expedient de la petició.
		 * La resta de comprovacions (expedient modificable, permisos...) les fa PinbalHelper.
		 */
		private Long getPareIdDocumentPinbal(NewDocPinbalForm params) {
			Long expedientId = params.getExpedient().getId();
			if (params.getCarpeta() == null || params.getCarpeta().getId() == null) {
				return expedientId;
			}
			ContingutEntity carpeta = contingutRepository.findById(params.getCarpeta().getId()).orElse(null);
			if (carpeta == null
					|| carpeta.getTipus() != ContingutTipusEnumDto.CARPETA
					|| carpeta.getEsborrat() != 0
					|| carpeta.getExpedient() == null
					|| !expedientId.equals(carpeta.getExpedient().getId())) {
				throw new ValidationException(messageHelper.getMessage("document.nouDocumentPinbal.carpeta.invalida"));
			}
			return carpeta.getId();
		}
    }

    /**
     * Formulari de dades específiques del servei PINBAL d'un tipus de document, per al modal de nova consulta
     * PINBAL. Torna una llista amb un sol element.
     */
    private class PinbalFormulariReportGenerator implements ReportGenerator<DocumentResourceEntity, DocumentResource.PinbalFormulariForm, PinbalFormulariDto> {

        @Override
        public List<PinbalFormulariDto> generateData(
                String code,
                DocumentResourceEntity entity,
                DocumentResource.PinbalFormulariForm params) throws ReportGenerationException {
            MetaDocumentResourceEntity metaDocument = params != null && params.getTipusDocument() != null
                    ? metaDocumentResourceRepository.findById(params.getTipusDocument().getId()).orElse(null)
                    : null;
            if (metaDocument == null || !metaDocument.isPinbalActiu() || metaDocument.getPinbalServei() == null) {
                throw new ActionExecutionException(
                        getResourceClass(),
                        null,
                        code,
                        messageHelper.getMessage("document.nouDocumentPinbal.formulari.senseServei"));
            }
            String serveiCodi = metaDocument.getPinbalServei().getCodi();
            try {
                PinbalFormulariDto formulari = pinbalHelper.getFormulari(serveiCodi);
                String serveiNom = metaDocument.getPinbalServei().getNom();
                formulari.setServeiNom(serveiNom != null && !serveiNom.isBlank() ? serveiNom : serveiCodi);
                return List.of(formulari);
            } catch (Exception ex) {
                excepcioLogHelper.addExcepcio("/document/PinbalFormulariReportGenerator", ex);
                throw new ActionExecutionException(
                        getResourceClass(),
                        null,
                        code,
                        messageHelper.getMessage("document.nouDocumentPinbal.formulari.error", new Object[]{serveiCodi, ex.getMessage()}));
            }
        }

        @Override
        public void onChange(Serializable id, DocumentResource.PinbalFormulariForm previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, DocumentResource.PinbalFormulariForm target) {}
    }

    private class IniciarFirmaWebActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.IniciarFirmaNavegador, Serializable> {

		@Override
		public void onChange(Serializable id, IniciarFirmaNavegador previous, String fieldName, Object fieldValue, Map<String, AnswerValue> answers, String[] previousFieldNames, IniciarFirmaNavegador target) {}

		@Override
		public Serializable exec(String code, DocumentResourceEntity entity, IniciarFirmaNavegador params) throws ActionExecutionException {

			String docIdStr = Utils.getIdsSeparatsComa(params.getIds());

			try {

    			String dadesURL = params.isMassivo()+"#"+docIdStr+"#"+SecurityContextHolder.getContext().getAuthentication().getName();
				String paramSecure = Utils.encripta(dadesURL, configHelper.getConfig(PropertyConfig.CLAU_ENCRIPTACIO));
				String urlReturnToRipea = configHelper.getConfig(PropertyConfig.BASE_URL) + "/modal/document/event/" + paramSecure + "/firmaSimpleWebEnd";
				EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);

				List<FitxerDto> fitxersFirma = new ArrayList<FitxerDto>();
				for (Long idDoc: params.getIds()) {
					FitxerDto fitxerAfirmar = documentHelper.convertirPdfPerFirmaClient(entitatEntity.getId(), idDoc);
					fitxerAfirmar.setId(idDoc);
					fitxersFirma.add(fitxerAfirmar);
				}

				Map<String, String> result = new HashMap<>();
                result.put("url", pluginHelper.firmaSimpleWebStart(fitxersFirma, params.getMotiu(), urlReturnToRipea, FirmaSimpleStartTransactionRequest.VIEW_FULLSCREEN));
                return (Serializable)result;

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/IniciarFirmaWebActionExecutor", e, docIdStr, "massiu="+params.isMassivo());
				throw new ActionExecutionException(getResourceClass(), docIdStr, code, messageHelper.getMessage("document.iniciarFirmaWeb.reject", new Object[]{e.getMessage()}));
			}
		}
    }

    private class ResumIaActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.ResumIaFormAction, Resum> {

        @Override
        public Resum exec(String code, DocumentResourceEntity entity, DocumentResource.ResumIaFormAction params) throws ActionExecutionException {
        	try {
        		return pluginHelper.getSummarize(params.getAdjunt().getContent(), params.getAdjunt().getContentType());
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/ResumIaActionExecutor", e);
				return new Resum();
			}
        }

        @Override
        public void onChange(Serializable id, DocumentResource.ResumIaFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource.ResumIaFormAction target) {}
    }

    private class PublicarActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.PublicarFormAction, DocumentResource> {

        @Override
        public DocumentResource exec(String code, DocumentResourceEntity entity, DocumentResource.PublicarFormAction params) throws ActionExecutionException {
        	try {
        		documentHelper.publicarDocument(
        				entity.getEntitat().getId(),
        				entity.getId(),
        				objectMappingHelper.newInstanceMap(params, DocumentPublicacioDto.class));
        		return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);
			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/"+entity.getId()+"/publicar", e);
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, message);
			}
        }

        @Override
        public void onChange(Serializable id, DocumentResource.PublicarFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource.PublicarFormAction target) {}
    }

    private class NotificarActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.NotificarFormAction, DocumentResource> {
		public static final String COMPATIBILITAT_EXTENSIO_AVIS = "COMPATIBILITAT_EXTENSIO_AVIS";

		@Override
		public void onChange(Serializable id, NotificarFormAction previous, String fieldName, Object fieldValue,
				Map<String, AnswerValue> answers, String[] previousFieldNames, NotificarFormAction target) {

			target.setAdministracioSirFormat(answers.containsKey(COMPATIBILITAT_EXTENSIO_AVIS));

            if (fieldName==null){
                boolean permetreEnviamentPostal = ConfigHelper.getEntitat().get().isPermetreEnviamentPostal();
                target.setPermetreEnviamentPostal(permetreEnviamentPostal);
                if (permetreEnviamentPostal) {
                	// Si no es pot verificar el CIE (null) el check queda habilitat i és NOTIB qui decideix
                	documentRepository.findById((Long)id)
                			.map(DocumentEntity::getExpedient)
                			.ifPresent(expedient -> target.setEntregaPostalCie(pluginHelper.notificacioIsEntregaCieActiva(expedient)));
                }
               	target.setDuracio(configHelper.getAsInt(PropertyConfig.NOTIB_PLUGIN_CADUCA, 10));
               	// Si l'expedient només té un interessat (sense comptar els representants) es
               	// selecciona per defecte, igual que fa el formulari JSP. S'ha d'emprar el setter
               	// perquè la lògica onChange només detecta com a canvis les cridades als setters.
               	List<InteressatResourceEntity> interessatsExp = documentResourceRepository.findById((Long)id).get().getExpedient().getInteressats();
               	if (interessatsExp!=null) {
               		List<InteressatResourceEntity> titulars = interessatsExp.stream()
               				.filter(interessat -> !interessat.isEsRepresentant())
               				.collect(Collectors.toList());
               		if (titulars.size()==1) {
               			InteressatResourceEntity interessatUnic = titulars.get(0);
               			List<ResourceReference<InteressatResource, Long>> interessatsPerDefecte = new ArrayList<>();
               			interessatsPerDefecte.add(ResourceReference.<InteressatResource, Long>toResourceReference(
               					interessatUnic.getId(),
               					interessatUnic.getCodiNom()));
               			target.setInteressats(interessatsPerDefecte);
               		}
               	}
			   return;
            }
			switch (fieldName) {
				case NotificarFormAction.Fields.tipus:
					List<InteressatResourceEntity> interessatsPrevious = interessatResourceRepository.findAllById(previous.getInteressats().stream()
							.map(ResourceReference::getId).collect(Collectors.toList()));
					if (!answers.containsKey(COMPATIBILITAT_EXTENSIO_AVIS) && isFormatIncompatible((DocumentNotificacioTipusEnumDto)fieldValue, interessatsPrevious, id)){
						throw new AnswerRequiredException(
								DocumentResource.class,
								COMPATIBILITAT_EXTENSIO_AVIS,
								messageHelper.getMessage("notificacio.controller.warning.incompatible")
						);
					}
					break;

				case DocumentResource.NotificarFormAction.Fields.duracio:
					if (fieldValue != null) {
						Date dataLimit = DateUtils.addDays(new Date(), (Integer) fieldValue);
						if (previous.getDataCaducitat() == null || !DateUtils.isSameDay(previous.getDataCaducitat(), dataLimit)) {
							target.setDataCaducitat(dataLimit);
						}
					} else {
						if (previous.getDataCaducitat() != null) {
							target.setDataCaducitat(null);
						}
					}
					break;

				case DocumentResource.NotificarFormAction.Fields.dataCaducitat:
					if (fieldValue != null) {
						LocalDate start = LocalDate.now();
						LocalDate end = ((Date) fieldValue).toInstant()
								.atZone(ZoneId.systemDefault())
								.toLocalDate();
						int dias = (int) start.until(end, ChronoUnit.DAYS);

						if (!Objects.equals(previous.getDuracio(), dias)) {
							target.setDuracio(dias);
						}
					} else {
						if (previous.getDuracio() != null) {
							target.setDuracio(null);
						}
					}
					break;

				case DocumentResource.NotificarFormAction.Fields.grups:
					Set<InteressatResourceEntity> interessatSet = new LinkedHashSet<>();
					List<Long> ids = ((List<ResourceReference<InteressatGrupResource, Long>>) fieldValue).stream()
							.map(ResourceReference::getId).collect(Collectors.toList());
					List<InteressatGrupResourceEntity> grups = interessatGrupResourceRepository.findAllById(ids);
					for (InteressatGrupResourceEntity grup : grups) {
						interessatSet.addAll(grup.getInteressats());
					}
					List<InteressatResourceEntity> interessats = new ArrayList<>(interessatSet);
					List<ResourceReference<InteressatResource, Long>> interessatsResourceList = interessats.stream()
							.map(i->ResourceReference.<InteressatResource, Long>toResourceReference(i.getId(), i.getCodiNom()))
							.collect(Collectors.toList());
					target.setInteressats(interessatsResourceList);
					break;

				case NotificarFormAction.Fields.interessats:
					List<InteressatResourceEntity> interesatsFieldValue = interessatResourceRepository.findAllById(((List<ResourceReference<InteressatResource, Long>>) fieldValue).stream()
							.map(ResourceReference::getId).collect(Collectors.toList()));
					List<ResourceReference<InteressatResource, Long>> interessatsAmbAvis = new ArrayList<>();
					boolean administracioSir = false;
					for (InteressatResourceEntity titular : interesatsFieldValue) {
						InteressatResourceEntity destinatari = titular.getRepresentant()!=null?titular.getRepresentant():null;
						if (InteressatTipusEnum.InteressatPersonaFisicaEntity.equals(titular.getTipus())) {
							if ((destinatari == null && titular.getDocumentTipus()!=InteressatDocumentTipusEnumDto.NIF && titular.getDocumentTipus()!=InteressatDocumentTipusEnumDto.DOCUMENT_IDENTIFICATIU_ESTRANGERS)
							||  (destinatari != null && destinatari.getDocumentTipus()!=InteressatDocumentTipusEnumDto.NIF && destinatari.getDocumentTipus()!=InteressatDocumentTipusEnumDto.DOCUMENT_IDENTIFICATIU_ESTRANGERS)
							) {
								if(destinatari == null){
									interessatsAmbAvis.add(ResourceReference.toResourceReference(titular.getId(), titular.getNomComplet()
									));
								}else {
									interessatsAmbAvis.add(ResourceReference.toResourceReference(destinatari.getId(), destinatari.getNomComplet()
									));
								}
							}
						}
						if (InteressatTipusEnum.InteressatAdministracioEntity.equals(titular.getTipus()) && titular.getAmbOficinaSir()!=null && titular.getAmbOficinaSir().booleanValue()) {
							administracioSir = true;
						}
					}
					target.setInteressatsAmbAvis(interessatsAmbAvis);
					target.setAdministracioSir(administracioSir);
                    if (administracioSir)
                        target.setTipus(DocumentNotificacioTipusEnumDto.COMUNICACIO);
					if (!answers.containsKey(COMPATIBILITAT_EXTENSIO_AVIS) && isFormatIncompatible(previous.getTipus(), interesatsFieldValue, id)) {
						throw new AnswerRequiredException(
								DocumentResource.class,
								COMPATIBILITAT_EXTENSIO_AVIS,
								messageHelper.getMessage("notificacio.controller.warning.incompatible"));
					}
					break;
			}
		}

		private boolean isFormatIncompatible(DocumentNotificacioTipusEnumDto tipusEnviament, List<InteressatResourceEntity> llistaInteressats, Serializable id){
			// Només validam si tenim el document a mà per comprovar la seva extensió
			DocumentResourceEntity documentEntity = documentResourceRepository.findById((Long) id).orElse(null);
			if (documentEntity != null && documentEntity.getFitxerNom() != null) {
				String nomFitxer = documentEntity.getFitxerNom().toLowerCase().trim();
				String extensio = "";
				int lastDot = nomFitxer.lastIndexOf('.');
				if (lastDot > 0 && lastDot < nomFitxer.length() - 1) {
					extensio = nomFitxer.substring(lastDot + 1);
				}

				if (llistaInteressats != null && !llistaInteressats.isEmpty()) {
					boolean teAdministracio = false;

					// Analitzam el tipus de cada interessat actual al formulari
					for (InteressatResourceEntity intEnt : llistaInteressats) {
						if (InteressatTipusEnum.InteressatAdministracioEntity.equals(intEnt.getTipus())) {
							teAdministracio = true;
						}
					}

					boolean esComunicacio = DocumentNotificacioTipusEnumDto.COMUNICACIO.equals(tipusEnviament);

					// Determinació dels canals implicats
					boolean canalSirActiu = esComunicacio && teAdministracio;

					// Formats permesos per a cada canal
					Set<String> formatsSir = Set.of("jpg", "jpeg", "odt", "odp", "ods", "odg", "docx", "xlsx", "pptx", "pdf", "png", "rtf", "svg", "tiff", "txt", "xml", "xsig");
//					Set<String> formatsNoSir = Set.of("pdf", "zip");

					boolean formatValidPerSir = formatsSir.contains(extensio);

					// Validam si hi ha incompatibilitat en qualque canal actiu
					if (canalSirActiu && !formatValidPerSir) {
						return true;
					}
				}
			}
			return false;
		}

		@Override
		public DocumentResource exec(String code, DocumentResourceEntity entity, NotificarFormAction params) throws ActionExecutionException {
        	try {
	        	List<Long> interessatsIds = params.getInteressats().stream()
                        .map(ResourceReference::getId)
                        .collect(Collectors.toList());
	        	boolean anyInteressatIsAdministracio = false;
                List<InteressatResourceEntity> interessatResourceEntityList = interessatResourceRepository.findAllById(interessatsIds);

                for (InteressatResourceEntity interessatResourceEntity: interessatResourceEntityList) {
                    if (InteressatTipusEnum.InteressatAdministracioEntity.equals(interessatResourceEntity.getTipus())) {
                        anyInteressatIsAdministracio = true;
                    }
                    if (params.getEntregaPostal()!=null && params.getEntregaPostal()) {
                    	InteressatResourceEntity destinatari = interessatResourceEntity.destinatariPostal();
                    	List<String> campsPendents = destinatari.campsAdressaPostalPendents();
                    	if (!campsPendents.isEmpty()) {
	                        String camps = campsPendents.stream()
	                        		.map(camp -> messageHelper.getMessage("notificacio.controller.reject.postal.camp." + camp))
	                        		.collect(Collectors.joining(", "));
	                        throw new ActionExecutionException(
	                        		InteressatResourceEntity.class,
	                        		destinatari.getId(),
	                        		code,
	                        		messageHelper.getMessage(
	                        				"notificacio.controller.reject.postal.interessat",
	                        				new Object[] { destinatari.getNomComplet(), camps }));
                    	}
                    }
                }


				if (isFormatIncompatible(params.getTipus(), interessatResourceEntityList, entity.getId())) {
					throw new ActionExecutionException(
							entity.getClass(),
							entity.getId(),
							code,
							messageHelper.getMessage("notificacio.controller.warning.incompatible")
					);
				}

	        	if (DocumentNotificacioTipusEnumDto.COMUNICACIO.equals(params.getTipus()) &&
	        		"application/zip".equals(entity.getFitxerContentType()) &&
	        		anyInteressatIsAdministracio) {
	        			throw new ActionExecutionException(
	        					entity.getClass(),
	        					entity.getId(),
	        					code,
	        					messageHelper.getMessage("notificacio.controller.reject.comunicacio.zip.administracio"));
	        	}

	            String entitatActualCodi = configHelper.getEntitatActualCodi();
	            EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatActualCodi, false, false, false, true, false);

	        	DocumentNotificacioDto notificacioDto = new DocumentNotificacioDto();
	        	notificacioDto.setTipus(params.getTipus());
	        	notificacioDto.setInteressatsIds(interessatsIds); //El helper notifica al representant si és necessari
	        	notificacioDto.setServeiTipusEnum(params.getServeiTipus());
	        	notificacioDto.setEntregaPostal(params.getEntregaPostal() != null && params.getEntregaPostal());
	        	notificacioDto.setObservacions(params.getDescripcio());
	        	notificacioDto.setAssumpte(params.getConcepte());
				notificacioDto.setDataProgramada(params.getDataProgramada());
				notificacioDto.setRetard(params.getRetard());
				notificacioDto.setDataCaducitat(params.getDataCaducitat());

	        	documentNotificacioHelper.notificacioCreate(entitatEntity.getId(), entity.getId(), notificacioDto);

			} catch (Exception e) {
				excepcioLogHelper.addExcepcio("/document/"+entity.getId()+"/notificar", e);
				throw new ActionExecutionException(getResourceClass(), entity.getId(), code, e.getMessage());
			}

        	return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);
		}
    }
    private class EnviarPortafirmesActionExecutor implements ActionExecutor<DocumentResourceEntity, DocumentResource.EnviarPortafirmesFormAction, DocumentResource> {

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

        private List<String> getNifsResponsables(DocumentResource.EnviarPortafirmesFormAction params) {
	    	List<String> pfResponsables = new ArrayList<String>();
	    	if (params.getResponsables()!=null) {
	    		for (ResourceReference <UsuariResource, String> usuari: params.getResponsables()) {
	                usuariResourceRepository.findById(usuari.getId())
	                                .ifPresent(user -> pfResponsables.add(user.getNif()));
	    		}
	    	}
	    	if (params.getNifsManuals()!=null) {
	    		if(params.getNifsManuals().indexOf(",")>0) {
	    			pfResponsables.addAll(Arrays.asList(params.getNifsManuals().split(",")));
	    		} else {
	    			pfResponsables.add(params.getNifsManuals());
	    		}
	    	}
	    	if (params.getCarrecs()!=null) {
	    		pfResponsables.addAll(params.getCarrecs());
	    	}
	    	return pfResponsables;
        }

        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<FieldOption> resultat = new ArrayList<>();

            if (DocumentResource.EnviarPortafirmesFormAction.Fields.portafirmesEnviarFluxId.equals(fieldName)) {
                EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), true, false, false, false, false);
                List<PortafirmesFluxRespostaDto> fluxosDto = pluginHelper.portafirmesRecuperarPlantillesDisponibles(
                		entitatEntity.getId(),
                		requestParameterMap.get("metaDocumentId")!=null && requestParameterMap.get("metaDocumentId").length>0 ? Long.parseLong(requestParameterMap.get("metaDocumentId")[0]) : null,
                		true,
                		false);

                if (requestParameterMap.containsKey("additionalOption")){
                    Map<String, String> additionalOption = parseToMap(requestParameterMap.get("additionalOption")[0]);
                    if (additionalOption.containsKey("value")) {
                        resultat.add(new FieldOption(additionalOption.get("value"), additionalOption.get("description")));
                    }
                }

                if (fluxosDto != null) {
                    for (PortafirmesFluxRespostaDto flx : fluxosDto) {
                        resultat.add(new FieldOption(flx.getFluxId(), "[" + flx.getDescripcio() + "] > " + flx.getNom()));
                    }
                }
            }
            if (DocumentResource.EnviarPortafirmesFormAction.Fields.carrecs.equals(fieldName)) {
                try {
                    resultat = pluginHelper.portafirmesRecuperarCarrecs().stream()
                            .map(carrec -> new FieldOption(carrec.getUsuariPersonaNif(), carrec.getCarrecName()))
                            .collect(Collectors.toList());
                } catch (Exception e) {}
            }
            resultat.sort(Comparator.comparing(FieldOption::getDescription).reversed());
            return resultat;
        }

        @Override
        public DocumentResource exec(String code, DocumentResourceEntity entity, DocumentResource.EnviarPortafirmesFormAction params) throws ActionExecutionException {

        	try {

        		if (!params.isMassivo()) {

        			entity = documentResourceRepository.findById(params.getIds().get(0)).get();

		        	Long entitatId  = entity.getEntitat().getId();
		        	Long documentId = entity.getId();
		        	String rolActual = configHelper.getRolActual();

		        	DocumentEntity document = documentHelper.comprovarDocument(
		        			entitatId,
							documentId,
							false,
							true,
							false,
							false,
							false,
							rolActual);

		        	//Unificar els portafirmes responsables en un array de NIFS
		        	List<String> pfResponsables = getNifsResponsables(params);

		        	List<Long> annexosIds = new ArrayList<Long>();
		        	if (params.getAnnexos()!=null) {
		        		for (ResourceReference <DocumentResource, Long> annex: params.getAnnexos()) {
		        			annexosIds.add(annex.getId());
		        		}
		        	}

		        	//Enviam com a parametre transactionID si s'ha creat un flux temporal, sino enviam el fluxId
					firmaPortafirmesHelper.portafirmesEnviar(
							entitatId,
							document,
							params.getMotiu(),
							params.getPrioritat(),
							null,
							params.getPortafirmesEnviarFluxId(),
							pfResponsables.toArray(new String[0]),
							params.getPortafirmesSequenciaTipus(),
							params.getPortafirmesFluxTipus(),
							annexosIds.toArray(new Long[0]),
							params.getFluxCreat()!=null?params.getFluxCreat().getFluxId():null,
							params.isAvisFirmaParcial(),
							params.isFirmaParcial());

		        	return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);

        		} else {

	            	List<ExecucioMassivaContingutDto> elementsMassiva = execucioMassivaHelper.getMassivaContingutFromIds(params.getIds());

		        	//Unificar els portafirmes responsables en un array de NIFS
		        	List<String> pfResponsables = getNifsResponsables(params);

	    			ExecucioMassivaDto execMassDto = new ExecucioMassivaDto(
	    					ExecucioMassivaTipusDto.PORTASIGNATURES,
	    					params.getDataInici()!=null?params.getDataInici():new Date(),
	    					null,
	    					configHelper.getRolActual());

	    			execMassDto.setEnviarCorreu(params.isEnviarCorreu());
	    			execMassDto.setMotiu(params.getMotiu());
	    			execMassDto.setPrioritat(params.getPrioritat());
	    			execMassDto.setPortafirmesResponsables(pfResponsables.toArray(new String[0]));
	    			execMassDto.setPortafirmesSequenciaTipus(params.getPortafirmesSequenciaTipus());
	    			execMassDto.setPortafirmesFluxId(params.getPortafirmesEnviarFluxId());
	    			execMassDto.setPortafirmesTransaccioId(params.getFluxCreat()!=null?params.getFluxCreat().getFluxId():null);
	    			execMassDto.setContingutIds(params.getIds());
	    			execMassDto.setRolActual(configHelper.getRolActual());
	    			execMassDto.setPortafirmesAvisFirmaParcial(params.isAvisFirmaParcial());
	    			execMassDto.setPortafirmesFirmaParcial(params.isFirmaParcial());

	    			EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(configHelper.getEntitatActualCodi(), false, false, false, true, false);
	    			execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, elementsMassiva, ElementTipusEnumDto.DOCUMENT);

	    			return objectMappingHelper.newInstanceMap(entity, DocumentResource.class);
        		}

			} catch (Exception e) {
				String docIdStr = Utils.getIdsSeparatsComa(params.getIds());
				excepcioLogHelper.addExcepcio("/document/EnviarPortafirmesActionExecutor", e, docIdStr, "massiu="+params.isMassivo());
				String message = messageHelper.getMessage("message.common.action.error")+": "+e.getMessage();
				if (e.getCause()!=null && e.getCause().getMessage()!=null) {
					message = e.getCause().getMessage();
				}
				throw new ActionExecutionException(getResourceClass(), docIdStr, code, message);
			}
        }

        @Override
        public void onChange(Serializable id, DocumentResource.EnviarPortafirmesFormAction previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, DocumentResource.EnviarPortafirmesFormAction target) {

        	//S'està inicialitzant el formulari, posam els camps que corresponguin als seus valor per defecte
        	if (fieldName==null) {
        		target.setMostrarFirmaParcial(configHelper.getAsBoolean(PropertyConfig.FIRMA_PARCIAL));
        		target.setMostrarAvisFirmaParcial(configHelper.getAsBoolean(PropertyConfig.AVIS_FIRMA_PARCIAL));

        		//Pot venir com a execució massiva o individual
        		Long documentId = previous.getIds().get(0);

        		DocumentResourceEntity documentResourceEntity = documentResourceRepository.findById(documentId).get();
        		MetaDocumentResourceEntity metaDocumentResourceEntity = documentResourceEntity.getMetaDocument();
        		target.setPortafirmesFluxTipus(metaDocumentResourceEntity.getPortafirmesFluxTipus());
        		target.setMetaDocumentId(metaDocumentResourceEntity.getId());

        		if (MetaDocumentFirmaFluxTipusEnumDto.SIMPLE.equals(metaDocumentResourceEntity.getPortafirmesFluxTipus())) {
        			List<ResourceReference<UsuariResource, String>> responsables = new ArrayList<>();
        			List<String> nifs = new ArrayList<>();
        			if (metaDocumentResourceEntity.getPortafirmesResponsables()!=null) {
        				String[] pfResponsables = metaDocumentResourceEntity.getPortafirmesResponsables().split(",");
                        for (String codi : pfResponsables) {
                        	UsuariDto usuariResponsable = usuariHelper.findUsuariCarrecAmbCodiDades(codi);
                            if (usuariResponsable != null) {
                            	String txtDisplay = usuariResponsable.getNom() + " (" + Utils.nifMask(usuariResponsable.getNif()) +")";
                                responsables.add(ResourceReference.toResourceReference(usuariResponsable.getCodi(), txtDisplay));
                            }
                        }
                    }
        			target.setResponsables(responsables);
        			//Al carregar la modal de enviament a PF, no hi ha NIFs, ja que no es configuren NIFs al procediment
        			//Aquets els afegeix opcionalment l'usuari en el moment de enviar a firmar
        			target.setNifsManuals(null);
        		} else if (!previous.isMassivo()){
        			//Carregar la URL de flux de FIRMA
        			String dadesURL = documentResourceEntity.getExpedient().getId()+"#"+documentResourceEntity.getId()+"#"+SecurityContextHolder.getContext().getAuthentication().getName();
    				String paramSecure = Utils.encripta(dadesURL, configHelper.getConfig(PropertyConfig.CLAU_ENCRIPTACIO));
    				String urlReturnToRipea = configHelper.getConfig(PropertyConfig.BASE_URL) + "/modal/document/event/portafirmes/flux/"+paramSecure+"/";
    				PortafirmesIniciFluxRespostaDto transaccioResponse = pluginHelper.portafirmesIniciarFluxDeFirma(false, urlReturnToRipea);
    				target.setUrlInicioFlujoFirma(transaccioResponse.getUrlRedireccio());
    				target.setIdTransaccio(transaccioResponse.getIdTransaccio());
    			}

        		//Si el tipus de document només té definit un únic flux de firma, aquest queda seleccionat per defecte
        		if (MetaDocumentFirmaFluxTipusEnumDto.PORTAFIB.equals(metaDocumentResourceEntity.getPortafirmesFluxTipus())) {
        			List<MetaDocumentFluxPortafibEntity> fluxosMetaDocument = metaDocumentFluxPortafibRepository.findByMetaDocumentId(metaDocumentResourceEntity.getId());
        			if (fluxosMetaDocument.size() == 1) {
        				target.setPortafirmesEnviarFluxId(fluxosMetaDocument.get(0).getPortafirmesFluxId());
        			}
        		}

        	} else { //És un camp concret el que s'ha canviat
        		if (DocumentResource.EnviarPortafirmesFormAction.Fields.portafirmesEnviarFluxId.equals(fieldName)) {
        			if (fieldValue!=null) {
        			UsuariResourceEntity usuari = usuariResourceRepository.findById(SecurityContextHolder.getContext().getAuthentication().getName()).get();
	        			target.setPortafirmesFluxUrl(pluginHelper.portafirmesRecuperarUrlPlantilla(
	        					fieldValue.toString(),
	        					usuari.getIdioma()!=null?usuari.getIdioma().toString():"ca",
	        					null,
	        					false));
        			}
        		}
        	}
        }
    }
}
