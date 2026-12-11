package es.caib.ripea.service.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.persistence.entity.ContingutMovimentEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaContingutEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.ContingutMovimentRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.service.helper.AlertaHelper;
import es.caib.ripea.service.helper.ApplicationHelper;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.ConversioTipusHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.ExceptionHelper;
import es.caib.ripea.service.helper.ExecucioMassivaCuaHelper;
import es.caib.ripea.service.helper.ExecucioMassivaHelper;
import es.caib.ripea.service.helper.ExpedientHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.UsuariHelper;
import es.caib.ripea.service.intf.base.model.DownloadableFile;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.DocumentAmbTipusDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaContingutDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaEstatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaProcesEstatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.model.ExpedientResource.ExportGenericForm;
import es.caib.ripea.service.intf.service.ExecucioMassivaService;
import es.caib.ripea.service.intf.utils.Utils;
import io.micrometer.core.instrument.Timer;

@Service
public class ExecucioMassivaServiceImpl implements ExecucioMassivaService {

	@Autowired private UsuariRepository usuariRepository;
	@Autowired private ExecucioMassivaRepository execucioMassivaRepository;
	@Autowired private ExecucioMassivaContingutRepository execucioMassivaContingutRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private ExecucioMassivaHelper execucioMassivaHelper;
	@Autowired private AlertaHelper alertaHelper;
	@Autowired private MessageHelper messageHelper;
	@Autowired private ExpedientHelper expedientHelper;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private ExecucioMassivaCuaHelper execucioMassivaCuaHelper;
	@Autowired private ConfigHelper configHelper;
    @Autowired private ExpedientRepository expedientRepository;
    @Autowired private ApplicationHelper applicationHelper;
	@Autowired private UsuariHelper usuariHelper;
	@Autowired private ContingutMovimentRepository contenidorMovimentRepository;
	@Autowired private ExcepcioLogHelper excepcioLogHelper;
	//Referència a un mateix a través del proxy: cridar executarExecucioMassiva() amb this ignoraria el REQUIRES_NEW
	@Lazy @Autowired private ExecucioMassivaServiceImpl self;

	private static final int ERROR_TAMANY = 2046;
	//Codi de la tasca a SchedulingConfig, usat com a uri al monitor d'excepcions
	private static final String TASCA_CODI = "execucioAccionsMassives";

	private final Map<Long, Object> locks = new ConcurrentHashMap<>();
	//Si aquest node ja està processant una execució massiva
	private final AtomicBoolean processant = new AtomicBoolean(false);
	private ScheduledExecutorService heartbeatExecutor;

	@Transactional
	@Override
	public void crearExecucioMassiva(Long entitatId, ExecucioMassivaDto dto, ElementTipusEnumDto elementTipus)
			throws NotFoundException, ValidationException {
		execucioMassivaHelper.crearExecucioMassiva(entitatId, dto, elementTipus);
	}

	@Transactional
	@Override
	public void crearExecucioMassiva(Long entitatId, ExecucioMassivaDto dto) throws NotFoundException, ValidationException {
		crearExecucioMassiva(entitatId, dto, ElementTipusEnumDto.DOCUMENT);
	}

	@Override
	@Transactional(readOnly = true)
	public FitxerDto descarregarDocumentExecMassiva(Long entitatId, Long execMassivaId) {
		return execucioMassivaHelper.descarregarDocumentExecMassiva(entitatId, execMassivaId);
	}

	@Transactional
	@Override
	public void saveExecucioMassiva(
			Long entitatId,
			ExecucioMassivaDto execMassDto,
			List<ExecucioMassivaContingutDto> execElements,
			ElementTipusEnumDto elementTipus) throws NotFoundException, ValidationException {
		EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatId,false,false,false,true,false);
		execucioMassivaHelper.saveExecucioMassiva(entitatEntity, execMassDto, execElements, elementTipus);
	}

	@Override
	public List<ExecucioMassivaDto> findExecucionsMassivesPerUsuari(Long entitatId, UsuariDto usuari, int pagina) throws NotFoundException {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				true, false, false);

		Pageable paginacio = PageRequest.of(pagina, 8, Direction.DESC, "dataInici");

		List<ExecucioMassivaEntity> exmEntities = new ArrayList<ExecucioMassivaEntity>();
		if (usuari == null) {
			exmEntities = execucioMassivaRepository.findByEntitatIdOrderByCreatedDateDesc(entitat.getId(), paginacio);
		} else {
			UsuariEntity usuariEntity = usuariRepository.findByCodi(usuari.getCodi());
			exmEntities = execucioMassivaRepository.findByCreatedByAndEntitatIdOrderByCreatedDateDesc(usuariEntity.getCodi(), entitat.getId(), paginacio);
		}

		return recompteErrors(exmEntities);
	}

	@Override
	public List<ExecucioMassivaDto> findExecucionsMassivesGlobals() throws NotFoundException {
		List<ExecucioMassivaEntity> entities = execucioMassivaRepository.findAll();
		return recompteErrors(entities);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ExecucioMassivaContingutDto> findContingutPerExecucioMassiva(Long exm_id) throws NotFoundException {
		ExecucioMassivaEntity execucioMassiva = execucioMassivaRepository.findById(exm_id).orElse(null);
		if (execucioMassiva == null)
			throw new NotFoundException(exm_id, ExecucioMassivaEntity.class);

		List<ExecucioMassivaContingutEntity> continguts = execucioMassivaContingutRepository.findByExecucioMassivaOrderByOrdreAsc(execucioMassiva);
		List<ExecucioMassivaContingutDto> dtos = conversioTipusHelper.convertirList(continguts, ExecucioMassivaContingutDto.class);

		return dtos;
	}

	@PostConstruct
	public void init() {
		heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(runnable -> {
			Thread thread = new Thread(runnable, "ripea-massives-heartbeat");
			thread.setDaemon(true);
			return thread;
		});
	}

	@PreDestroy
	public void destroy() {
		heartbeatExecutor.shutdownNow();
	}

	@Override
	public void executeNextMassiveScheduledTask() {

		//Reiniciar la tasca des del monitor la torna a programar mentre l'anterior encara pot estar processant:
		//en aquest node no s'ha de processar mai més d'una execució alhora.
		if (!processant.compareAndSet(false, true)) {
			logger.warn("Execucions massives: encara se n'està processant una en aquest node; no se n'agafa cap altra");
			return;
		}
		try {
			executarSeguentExecucioMassiva();
		} finally {
			processant.set(false);
		}
	}

	private void executarSeguentExecucioMassiva() {

		Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());
		logger.trace("Execució tasca periòdica: Execucions massives");

		Long execucioMassivaId = execucioMassivaCuaHelper.reclamarExecucioMassivaPerProcessar(new Date());
		if (execucioMassivaId == null) {
			return;
		}

		//El batec demostra a la resta de nodes que aquesta execució no està abandonada, encara que un sol element
		//(o una exportació sencera) trigui molt.
		ScheduledFuture<?> heartbeat = heartbeatExecutor.scheduleWithFixedDelay(
				() -> {
					try {
						execucioMassivaCuaHelper.actualitzarHeartbeat(execucioMassivaId);
					} catch (Throwable th) {
						logger.warn("No s'ha pogut actualitzar el batec de l'execució massiva (id=" + execucioMassivaId + ")", th);
					}
				},
				ExecucioMassivaCuaHelper.HEARTBEAT_INTERVAL_MS,
				ExecucioMassivaCuaHelper.HEARTBEAT_INTERVAL_MS,
				TimeUnit.MILLISECONDS);

		String error = null;
		try {
			//La feina va en una transacció pròpia: si peta o expira, no s'emporta per davant el tancament de sota.
			self.executarExecucioMassiva(execucioMassivaId);
		} catch (Throwable th) {
			logger.error("Error al fer execucio massiva (id=" + execucioMassivaId + ")", th);
			error = ExecucioMassivaHelper.getExceptionString(ExceptionHelper.getRootCauseOrItself(th), ERROR_TAMANY);
			//L'excepció no arriba mai al catch de SchedulingConfig, així que s'ha de registrar aquí perquè
			//consti al monitor d'excepcions.
			try {
				excepcioLogHelper.addExcepcio(TASCA_CODI + "/" + execucioMassivaId, th);
			} catch (Throwable th2) {
				logger.error("No s'ha pogut registrar l'excepció de l'execució massiva (id=" + execucioMassivaId + ")", th2);
			}
		} finally {
			heartbeat.cancel(false);
			//Passi el que passi, l'execució s'ha de tancar en una transacció nova i aïllada. Si la data de fi no
			//queda escrita, aquesta mateixa execució torna a ser la primera de la cua a cada cicle i bloqueja
			//indefinidament totes les posteriors.
			boolean tancada = false;
			try {
				execucioMassivaHelper.finalitzarExecucioMassiva(execucioMassivaId, error);
				tancada = true;
			} catch (Throwable th) {
				logger.error("No s'ha pogut tancar l'execució massiva (id=" + execucioMassivaId + "): bloquejarà la cua "
						+ "fins que se li informi la data de fi", th);
			}
			if (tancada) {
				try {
					execucioMassivaHelper.enviarCorreuFinalitzacio(execucioMassivaId);
				} catch (Throwable th) {
					logger.error("No s'ha pogut enviar el correu de finalització de l'execució massiva (id=" + execucioMassivaId + ")", th);
				}
			}
			applicationHelper.stopTimer(
					sample,
					"METRICS@Subsystem_Background.userMassiveAction",
					"resultado",
					error == null ? "exito" : "error");
		}
	}

	/**
	 * Processa una execució massiva. No informa la data de fi: d'això se n'encarrega sempre
	 * {@link ExecucioMassivaHelper#finalitzarExecucioMassiva(Long, String)} des del mètode cridador.
	 */
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void executarExecucioMassiva(Long execucioMassivaId) throws Exception {

		ExecucioMassivaEntity execucioMassiva = execucioMassivaRepository.findById(execucioMassivaId).orElse(null);
		if (execucioMassiva == null)
			throw new NotFoundException(execucioMassivaId, ExecucioMassivaEntity.class);

		EntitatDto entitat = conversioTipusHelper.convertir(execucioMassiva.getEntitat(), EntitatDto.class);
		ConfigHelper.setEntitat(entitat);
		List<DocumentAmbTipusDto> documents = new ArrayList<DocumentAmbTipusDto>();

		if (execucioMassiva.getContinguts() != null) {

			//Cas especific de importació massiva de documents, els quals s'han guardat temporalment a disc.
			//Per nomes llegir-ho una vegada i no per cada expedient, els obtenim ara, y els passam a executarExecucioMassivaContingutNewTransaction
			if (ExecucioMassivaTipusDto.IMPORTAR_DOCS.equals(execucioMassiva.getTipus()) && Utils.hasValue(execucioMassiva.getDocumentNom())) {

				ByteArrayOutputStream streamZipDocs = new ByteArrayOutputStream();
				pluginHelper.gestioDocumentalGet(
						execucioMassiva.getDocumentNom(),
						PluginHelper.GESDOC_AGRUPACIO_DOCS_ESBORRANYS,
						streamZipDocs);

				//Extreurer els documents del ZIP
				ByteArrayInputStream bais = new ByteArrayInputStream(streamZipDocs.toByteArray());
	            ZipInputStream zipIn = new ZipInputStream(bais);
	            ObjectMapper objectMapper = new ObjectMapper();

	            ZipEntry entry;
	            while ((entry = zipIn.getNextEntry()) != null) {
	                if (!entry.isDirectory() && entry.getName().endsWith(".json")) {
	                    // Leer el contenido del archivo JSON
	                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
	                    byte[] buffer = new byte[1024];
	                    int len;
	                    while ((len = zipIn.read(buffer)) > 0) {
	                        baos.write(buffer, 0, len);
	                    }

	                    String json = baos.toString("UTF-8");

	                    // Convertir el JSON al objeto
	                    DocumentAmbTipusDto doc = objectMapper.readValue(json, DocumentAmbTipusDto.class);
	                    documents.add(doc);
	                }
	                zipIn.closeEntry();
	            }
			}

			if (ExecucioMassivaTipusDto.EXPORTAR_ZIP.equals(execucioMassiva.getTipus())) {
				//Cas de exportació a ZIP, no es individual per cada expedient, s'ha de executar per tots els expedients
				generaZipDocumentsExpedients(execucioMassiva);
			} else if (ExecucioMassivaTipusDto.EXPORTAR_INDEX_ZIP.equals(execucioMassiva.getTipus()) ||
					ExecucioMassivaTipusDto.EXPORTAR_INDEX_PDF.equals(execucioMassiva.getTipus())||
					ExecucioMassivaTipusDto.EXPORTAR_GENERIC.equals(execucioMassiva.getTipus())||
					ExecucioMassivaTipusDto.EXPORTAR_INDEX_EXCEL.equals(execucioMassiva.getTipus()) ||
					ExecucioMassivaTipusDto.EXPORTAR_ENI.equals(execucioMassiva.getTipus()) ||
					ExecucioMassivaTipusDto.EXPORTAR_INSIDE.equals(execucioMassiva.getTipus()) ||
					ExecucioMassivaTipusDto.EXPORTAR_EXCEL.equals(execucioMassiva.getTipus()) ||
					ExecucioMassivaTipusDto.EXPORTAR_CSV.equals(execucioMassiva.getTipus())) {
				exportarExpedients(execucioMassiva);
			} else if (ExecucioMassivaTipusDto.MOURE_EXPEDIENT.equals(execucioMassiva.getTipus())) {
				moureEntreExpedients(execucioMassiva);
			} else {

				for (ExecucioMassivaContingutEntity execucioMassivaItemEntity : execucioMassiva.getContinguts()) {

					//La cancel·lació no interromp l'element en curs: s'atura abans del següent i
					//finalitzarExecucioMassiva() marca com a cancel·lats els que queden
					if (execucioMassivaCuaHelper.isCancelacioSolicitada(execucioMassivaId)) {
						logger.info("Execució massiva cancel·lada abans de l'element " + execucioMassivaItemEntity.getId()
								+ " (id=" + execucioMassivaId + ")");
						break;
					}

					String throwable;
					try {
						throwable = execucioMassivaHelper.executarExecucioMassivaContingutNewTransaction(
								execucioMassivaItemEntity.getId(),
								documents);
					} catch (Throwable th) {
						//L'element gestiona els seus errors, però si la seva transacció no es pot confirmar (p.ex. ha
						//quedat marcada per fer rollback) l'excepció arriba aquí: no ha d'aturar la resta d'elements.
						logger.error("Error al confirmar l'element " + execucioMassivaItemEntity.getId()
								+ " de l'execució massiva (id=" + execucioMassivaId + ")", th);
						throwable = ExecucioMassivaHelper.getExceptionString(ExceptionHelper.getRootCauseOrItself(th), ERROR_TAMANY);
						execucioMassivaHelper.marcarContingutError(execucioMassivaItemEntity.getId(), throwable);
					}

					if (throwable != null) {
						alertaHelper.crearAlerta(
								messageHelper.getMessage(
										"alertes.segon.pla.executar.execucio.massiva.error",
										new Object[] {execucioMassivaItemEntity.getId()}),
								throwable,
								false,
								execucioMassivaItemEntity.getElementId());
					}
				}
			}
		}
		//El correu de finalització s'envia des de executeNextMassiveScheduledTask() un cop tancada, amb l'estat final.
	}

	@Transactional
	@Override
	public ExecucioMassivaProcesEstatDto cancelarExecucioMassiva(
			Long entitatId,
			Long execucioMassivaId,
			String rolActual) throws NotFoundException, ValidationException {
		return execucioMassivaCuaHelper.cancelar(entitatId, execucioMassivaId, rolActual);
	}

	private Set<Long> contingutsToLongList(List<ExecucioMassivaContingutEntity> continguts) {
		Set<Long> resultat = new HashSet<Long>();
		if (continguts!=null) {
			for (ExecucioMassivaContingutEntity execucioMassivaContingutEntity : continguts) {
				resultat.add(execucioMassivaContingutEntity.getElementId());
			}
		}
		return resultat;
	}

	//Sense @Transactional: és un mètode privat cridat des de dins de la mateixa classe, l'anotació no s'aplicaria mai.
	//S'executa dins la transacció de executarExecucioMassiva().
	private void exportarExpedients(ExecucioMassivaEntity execucioMassiva) {

		try {

			Set<Long> ids = contingutsToLongList(execucioMassiva.getContinguts());
			FitxerDto resultat = new FitxerDto();
			if (ExecucioMassivaTipusDto.EXPORTAR_INDEX_ZIP.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.generarIndexExpedients(execucioMassiva.getEntitat().getId(), ids, false, "ZIP");
			} else if (ExecucioMassivaTipusDto.EXPORTAR_INDEX_PDF.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.generarIndexExpedients(execucioMassiva.getEntitat().getId(), ids, false, "PDF");
			} else if (ExecucioMassivaTipusDto.EXPORTAR_INDEX_EXCEL.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.generarIndexExpedients(execucioMassiva.getEntitat().getId(), ids, false, "XLSX");
			} else if (ExecucioMassivaTipusDto.EXPORTAR_ENI.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.exportarExpedient(ids, false);
			} else if (ExecucioMassivaTipusDto.EXPORTAR_INSIDE.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.exportarExpedient(ids, true);
			} else if (ExecucioMassivaTipusDto.EXPORTAR_EXCEL.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.exportacio(execucioMassiva.getEntitat().getId(), ids, "ODS");
			} else if (ExecucioMassivaTipusDto.EXPORTAR_CSV.equals(execucioMassiva.getTipus())) {
				resultat = expedientHelper.exportacio(execucioMassiva.getEntitat().getId(), ids, "CSV");
			} else if (ExecucioMassivaTipusDto.EXPORTAR_GENERIC.equals(execucioMassiva.getTipus())) {
				ObjectMapper mapper = new ObjectMapper();
				ExportGenericForm params = mapper.readValue(execucioMassiva.getMotiu(), ExportGenericForm.class);
				DownloadableFile df = execucioMassivaHelper.getDownloadableFileFromExport(execucioMassiva.getEntitat().getId(), params);
				resultat.setContentType(df.getContentType());
				resultat.setContingut(df.getContent());
				resultat.setNom(df.getName());
				execucioMassiva.setMotiu(null);
			}

			String directoriDesti = configHelper.getConfig(PropertyConfig.APP_DATA_DIR);
			File fContent = new File(directoriDesti + resultat.getNom());
			fContent.getParentFile().mkdirs();
			FileOutputStream outContent = new FileOutputStream(fContent);
			outContent.write(resultat.getContingut());
			outContent.close();
			execucioMassiva.setDocumentNom(resultat.getNom());

			//Marcam tots els elements de la exec massiva com a finalitzats
			if(execucioMassiva.getContinguts()!=null) {
				for (ExecucioMassivaContingutEntity emc: execucioMassiva.getContinguts()) {
					emc.updateFinalitzat(new Date());
				}
			}

		} catch (Exception exc) {
			//En aquets cas, no es pot saber quin expedient ha fallat, els marcam a tots com a error
			for (ExecucioMassivaContingutEntity execucioMassivaContingutEntity : execucioMassiva.getContinguts()) {
				execucioMassivaContingutEntity.updateError(new Date(), "Error en l'exportació "+execucioMassiva.getTipus().toString()+" dels expedients: "+exc.getMessage());
			}
		}
	}

	//Sense @Transactional: és un mètode privat cridat des de dins de la mateixa classe, l'anotació no s'aplicaria mai.
	//S'executa dins la transacció de executarExecucioMassiva().
	private void generaZipDocumentsExpedients(ExecucioMassivaEntity execucioMassiva) {

		ExecucioMassivaContingutEntity execMassivaItem = null;

		try {

			long t1 = Calendar.getInstance().getTimeInMillis();
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ZipOutputStream out = new ZipOutputStream(baos);
			ZipEntry ze;
			int numFiles = 0;
			List<String> nomsArxius = new ArrayList<String>();
			List<DocumentDto> docsExp = new ArrayList<DocumentDto>();
			double maxMbFitxer	= Integer.parseInt(configHelper.getConfig(PropertyConfig.ARXIU_MAX_MB, "100"));
			double actualMbFitxer = 0;
			Integer maxMinExec = Integer.parseInt(configHelper.getConfig(PropertyConfig.SEGON_PLA_TIMEOUT, "10"));
			long maxTempsProces	= t1+(maxMinExec*60*1000);
			boolean error = false;

			for (ExecucioMassivaContingutEntity execucioMassivaContingutEntity : execucioMassiva.getContinguts()) {

				ExpedientEntity expedient = expedientRepository.getReferenceById(execucioMassivaContingutEntity.getElementId());
				execMassivaItem = execucioMassivaContingutEntity;
				docsExp.addAll(
						execucioMassivaHelper.getDocumentsForExportacioZip(
								expedient,
								execucioMassiva.getNomFitxer(),
								execucioMassiva.getVersioImprimible().booleanValue(),
								execucioMassiva.getCarpetes().booleanValue(),
								actualMbFitxer,
								null));

				if (Calendar.getInstance().getTimeInMillis()>maxTempsProces) {
					execucioMassivaContingutEntity.updateError(new Date(), "El procés ha superat el limit de temps definit per la seva execució: "+maxMinExec+" min. Intenteu seleccionar menys expedients.");
					error = true;
					break;
				} else if (actualMbFitxer>maxMbFitxer) {
					execucioMassivaContingutEntity.updateError(new Date(), "El fitxer a generar supera el maxim de Mb permesos: "+maxMbFitxer+" Mb. Intenteu seleccionar menys expedients.");
					error = true;
					break;
				} else {
					execucioMassivaContingutEntity.updateFinalitzat(new Date());
				}
			}

			if (!error) {

				if (docsExp != null && docsExp.size() > 0) {
					for (DocumentDto documentDto : docsExp) {
						String recursNom = this.getZipRecursNom(documentDto.getFitxerNom(), nomsArxius);
						ze = new ZipEntry(recursNom);
						out.putNextEntry(ze);
						if (documentDto.getFitxerContingut()!=null) {
							out.write(documentDto.getFitxerContingut());
						}
						out.closeEntry();
						numFiles++;
					}
				}

				out.close();

				if (numFiles > 0) {
					String directoriDesti = configHelper.getConfig(PropertyConfig.APP_DATA_DIR);
					String documentNom = "/exportZip/documentsExpedients_" + Calendar.getInstance().getTimeInMillis() + ".zip";
					File fContent = new File(directoriDesti + documentNom);
					fContent.getParentFile().mkdirs();
					FileOutputStream outContent = new FileOutputStream(fContent);
					outContent.write(baos.toByteArray());
					outContent.close();
					execucioMassiva.setDocumentNom(documentNom);
				}

			} else {
				out.close();
				baos.close();
			}

		} catch (Exception exc) {
			if (execMassivaItem!=null) {
				Throwable excepcioRetorn = ExceptionHelper.getRootCauseOrItself(exc);
				String errorTractat = ExecucioMassivaHelper.getExceptionString(excepcioRetorn, 2046);
				execMassivaItem.updateError(new Date(), errorTractat);
			}
			//Si ha donat un error algun dels elements, marcam els que no s'han processat com a cancelats.
			for (ExecucioMassivaContingutEntity execucioMassivaContingutEntity : execucioMassiva.getContinguts()) {
				if (execucioMassivaContingutEntity.getEstat()==null ||
					ExecucioMassivaEstatDto.ESTAT_PENDENT.equals(execucioMassivaContingutEntity.getEstat())) {
					execucioMassivaContingutEntity.updateCancelat(new Date());
				}
			}
		}
	}

	public void moureEntreExpedients(ExecucioMassivaEntity execucioMassiva) {
		autenticarUsuariEmc(execucioMassiva); // Necessari per executar algunes accions de moure entre expedients

		List<ExecucioMassivaContingutEntity> continguts = execucioMassiva.getContinguts();

		for (ExecucioMassivaContingutEntity execucioMassivaContingut : continguts) {
			Object lock = locks.computeIfAbsent(execucioMassivaContingut.getId(), k -> new Object());
			ExecucioMassivaContingutEntity execucioMassivaContingutActual;

			synchronized (lock) {
				execucioMassivaContingutActual = execucioMassivaContingutRepository.findById(execucioMassivaContingut.getId()).orElseThrow();

				if (execucioMassivaContingutActual.getEstat() != ExecucioMassivaEstatDto.ESTAT_PENDENT) {
					locks.remove(execucioMassivaContingut.getId());
					continue;
				}
			}

			try {
				switch (execucioMassivaContingutActual.getElementTipus()) {
				case MOURE_CONTINGUT:
					expedientHelper.moureFills(
							execucioMassiva.getEntitat().getId(),
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				case MOURE_INTERESSATS:
					expedientHelper.moureInteressats(
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				case MOURE_SEGUIDORS:
					expedientHelper.moureSeguidors(
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				case MOURE_RELACIONS:
					expedientHelper.moureExpedientsRelacionats(
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				case MOURE_ANOTACIONS:
					expedientHelper.moureAnotacionsRegistre(
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				case MOURE_COMENTARIS:
					expedientHelper.moureComentaris(
							execucioMassiva.getExpedientOrigenId(),
							execucioMassiva.getExpedientDestiId());
					break;
				default:
					break;
				}

				execucioMassivaContingutActual.updateFinalitzat(new Date());

				ContingutMovimentEntity contenidorMoviment = ContingutMovimentEntity
						.getBuilder(
								execucioMassiva.getExpedientOrigenId(),
								execucioMassiva.getExpedientOrigenId(),
								execucioMassiva.getExpedientDestiId(),
								usuariHelper.getUsuariAutenticat(),
								execucioMassivaContingutActual.getElementNom()).build();

				contenidorMovimentRepository.save(contenidorMoviment);
			} catch (Exception ex) {
				execucioMassivaContingutActual.updateError(new Date(), ex.getMessage());
			} finally {
				execucioMassivaContingutRepository.save(execucioMassivaContingutActual);
				locks.remove(execucioMassivaContingut.getId());
			}

		}
	}

	private void autenticarUsuariEmc(ExecucioMassivaEntity emc) {
		Optional<String> usuariEmc = emc.getCreatedBy();
		if (usuariEmc.isPresent()) {
			List<String> rolsUsuariActual = pluginHelper.rolsUsuariFindAmbCodi(usuariEmc.get());
			if (rolsUsuariActual.isEmpty())
				rolsUsuariActual.add("tothom");
			boolean afegirRolActual = emc.getRolActual() != null && !rolsUsuariActual.contains(emc.getRolActual());
			if (afegirRolActual)
				rolsUsuariActual.add(emc.getRolActual());

			List<SimpleGrantedAuthority> authorities = new ArrayList<SimpleGrantedAuthority>();
			for (String rol : rolsUsuariActual)
				authorities.add(new SimpleGrantedAuthority(rol));

			Authentication authentication =  new UsernamePasswordAuthenticationToken(
					usuariEmc.get(),
					"N/A",
					authorities);
	        SecurityContextHolder.getContext().setAuthentication(authentication);
		}
	}

	private String getZipRecursNom(String nomEntrada, List<String> nomsArxius) {
		int contador = 0;
		for (String nom : nomsArxius) {
			if (nom!=null && nom.equals(nomEntrada)) {
				contador++;
			}
		}
		//Guardam al llistat de noms de documents abans de modificar-lo amb un contador.
		nomsArxius.add(nomEntrada+""); //Ens asseguram que es guarda un nou string, no un apuntador.
		if (contador > 0) {
			nomEntrada = nomEntrada.substring(0, nomEntrada.lastIndexOf(".")) +
					" (" + contador + ")" +
					nomEntrada.substring(nomEntrada.lastIndexOf("."));
		}
		return nomEntrada;
	}

	private List<ExecucioMassivaDto> recompteErrors(List<ExecucioMassivaEntity> exmEntities) {
		List<ExecucioMassivaDto> dtos = new ArrayList<ExecucioMassivaDto>();
		for (ExecucioMassivaEntity exm: exmEntities) {
			ExecucioMassivaDto dto = conversioTipusHelper.convertir(exm, ExecucioMassivaDto.class);
			int errors = 0;
			Long pendents = 0L;
			int cancelats = 0;
			for (ExecucioMassivaContingutEntity emc: exm.getContinguts()) {
				if (emc.getEstat() == ExecucioMassivaEstatDto.ESTAT_ERROR)
					errors ++;
				if (emc.getEstat() == ExecucioMassivaEstatDto.ESTAT_CANCELAT)
					cancelats ++;
				if (emc.getDataFi() == null)
					pendents++;
				dto.getContingutIds().add(emc.getId());
			}
			dto.setErrors(errors);
			dto.setCancelats(cancelats);
			Long total = Long.valueOf(dto.getContingutIds().size());
			//Els cancel·lats tenen data de fi però no s'han executat: no compten com a fets
			dto.setExecutades(getPercent((total - pendents - cancelats), total));
			dto.setDocumentNom(exm.getDocumentNom());
			dtos.add(dto);
		}
		return dtos;
	}

	private double getPercent(Long value, Long total) {
		if (total == 0)
			return 100L;
		else if (value == 0L)
			return 0L;
	    return Math.round(value * 100 / total);
	}

	private static final Logger logger = LoggerFactory.getLogger(ExecucioMassivaServiceImpl.class);
}
