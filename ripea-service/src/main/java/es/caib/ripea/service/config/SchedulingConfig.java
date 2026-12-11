package es.caib.ripea.service.config;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.IncorporacioDocumentsSegonPlaHelper;
import es.caib.ripea.service.helper.IncorporacioDocumentsSegonPlaHelper.ProcessadorElement;
import es.caib.ripea.service.helper.InformeJustificantsRegistreHelper;
import es.caib.ripea.service.helper.SenseMonitorsUtils;
import es.caib.ripea.service.helper.UsuariHelper;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.service.ExecucioMassivaService;
import es.caib.ripea.service.intf.service.MonitorTasquesService;
import es.caib.ripea.service.intf.service.SegonPlaService;
import io.micrometer.core.instrument.Timer;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.TriggerContext;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
@Configuration
@EnableAsync
@EnableScheduling
public class SchedulingConfig implements SchedulingConfigurer {

    @Autowired private ExecucioMassivaService execucioMassivaService;
    @Autowired private SegonPlaService segonPlaService;
    @Autowired private AplicacioService aplicacioService;
    @Autowired private MonitorTasquesService monitorTasquesService;
    @Autowired private ConfigHelper configHelper;
    @Autowired private es.caib.ripea.service.helper.ExcepcioLogHelper excepcioLogHelper;
    @Autowired private es.caib.ripea.service.helper.IntegracioHelper integracioHelper;
    @Autowired private IncorporacioDocumentsSegonPlaHelper incorporacioDocumentsSegonPlaHelper;
    @Autowired private InformeJustificantsRegistreHelper informeJustificantsRegistreHelper;
    @Autowired private UsuariHelper usuariHelper;

    /** Si ja s'ha comprovat en aquesta arrencada que l'usuari de sistema existeix a la BD. */
    private volatile boolean usuariSistemaComprovat = false;

    private Boolean[] primeraVez = {
            Boolean.TRUE, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE, Boolean.TRUE
    };

    private static final long DEFAULT_INITIAL_DELAY_MS = 30000L;
    /** Cada quant es comprova si el cron dels processos d'incorporació de documents té una execució pendent. */
    private static final long INTERVAL_COMPROVACIO_INICI_MS = 60000L;
    /** Dies que es conserven les dades dels monitors d'integracions i d'excepcions si la propietat no té un valor vàlid. */
    static final int DIES_CONSERVACIO_MONITOR_DEFECTE = 30;
    private ScheduledTaskRegistrar taskRegistrar;
    //Mantenir un registre de les tasques que s'han enregistrat
    private final Map<String, Runnable> tasks = new HashMap<>();
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new HashMap<>();

    private final String codiTancarExpedientsEnArxiu = "tancarExpedientsEnArxiu";
    private final String codiExecucioAccionsMassives = "execucioAccionsMassives";
    private final String codiConsultarIGuardarAnotacionsPendents = "consultarIGuardarAnotacionsPendents";
    private final String codiCanviarEstatEnDistribucio = "canviarEstatEnDistribucio";
    private final String codiEnviarEmailsInformantDeNouComentariPerProcediment = "enviarEmailsInformantDeNouComentariPerProcediment";
    private final String codiEnviarEmailsAgrupats = "enviarEmailsAgrupats";
    private final String codiGuardarEnArxiuContingutsPendents = "guardarEnArxiuContingutsPendents";
    private final String codiGuardarEnArxiuInteressats = "guardarEnArxiuInteressats";
    private final String codiActualitzacioDeProcediments = "actualitzacioDeProcediments";
    private final String codiConsultaDeCanvisAlOrganigrama = "consultaDeCanvisAlOrganigrama";
    private final String codiBuidarCachesDominis = "buidarCachesDominis";
    private final String codiGenerarJsonMetriques = "generarJsonMetriques";
    private final String codiGenerarEstadistiquesDiaries = "generarEstadistiquesDiaries";
    private final String codiActualitzarDocumentsPermesosPinbal = "actualitzarDocumentsPermesosPinbal";
    private final String codiEsborrarExcepcionsMesAntigues = "esborrarExcepcionsMesAntigues";
    private final String codiEsborrarIntegracionsAntigues = "esborrarIntegracionsAntigues";
    private final String codiIncorporarCertificatsRemeses = "incorporarCertificatsRemeses";
    private final String codiIncorporarJustificantsRegistre = "incorporarJustificantsRegistre";
    /** Tasques que, en reprogramar-les, no s'interrompen si s'estan executant (veure {@link #rescheduleTask}). */
    private final Set<String> tasquesNoInterrompibles = Set.of(
            codiExecucioAccionsMassives,
            codiIncorporarCertificatsRemeses,
            codiIncorporarJustificantsRegistre);

     @Bean
     public TaskScheduler taskScheduler() {
         ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
         taskScheduler.setPoolSize(10);
         taskScheduler.setThreadNamePrefix("ripea-scheduled-task-pool");
         return taskScheduler;
     }

    public void restartSchedulledTasks(String taskCodi) {

        if (taskRegistrar != null) {
            //taskRegistrar.destroy();
            //taskRegistrar.afterPropertiesSet();
            if (codiTancarExpedientsEnArxiu.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("tancarExpedientsEnArxiu", getTrigger(codiTancarExpedientsEnArxiu));
            }
            if (codiExecucioAccionsMassives.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask(codiExecucioAccionsMassives, getTrigger(codiExecucioAccionsMassives));
            }
            if (codiConsultarIGuardarAnotacionsPendents.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("consultarIGuardarAnotacionsPendents", getTrigger(codiConsultarIGuardarAnotacionsPendents));
            }
            if (codiCanviarEstatEnDistribucio.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("canviarEstatEnDistribucio", getTrigger(codiCanviarEstatEnDistribucio));
            }
            if (codiEnviarEmailsInformantDeNouComentariPerProcediment.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("enviarEmailsInformantDeNouComentariPerProcediment", getTrigger(codiEnviarEmailsInformantDeNouComentariPerProcediment));
            }
            if (codiEnviarEmailsAgrupats.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("enviarEmailsAgrupats", getTrigger(codiEnviarEmailsAgrupats));
            }
            if (codiGuardarEnArxiuContingutsPendents.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("guardarEnArxiuContingutsPendents", getTrigger(codiGuardarEnArxiuContingutsPendents));
            }
            if (codiGuardarEnArxiuInteressats.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("guardarEnArxiuInteressats", getTrigger(codiGuardarEnArxiuInteressats));
            }
            if (codiActualitzacioDeProcediments.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("actualitzacioDeProcediments", getTrigger(codiActualitzacioDeProcediments));
            }
            if (codiConsultaDeCanvisAlOrganigrama.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("consultaDeCanvisAlOrganigrama", getTrigger(codiConsultaDeCanvisAlOrganigrama));
            }
            if (codiBuidarCachesDominis.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("buidarCachesDominis", getTrigger(codiBuidarCachesDominis));
            }
            if (codiGenerarJsonMetriques.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("generarJsonMetriques", getTrigger(codiGenerarJsonMetriques));
            }
            if (codiGenerarEstadistiquesDiaries.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask("generarEstadistiquesDiaries", getTrigger(codiGenerarEstadistiquesDiaries));
            }
            if (codiActualitzarDocumentsPermesosPinbal.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask(codiActualitzarDocumentsPermesosPinbal, getTrigger(codiActualitzarDocumentsPermesosPinbal));
            }
            if (codiEsborrarExcepcionsMesAntigues.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask(codiEsborrarExcepcionsMesAntigues, getTrigger(codiEsborrarExcepcionsMesAntigues));
            }
            if (codiEsborrarIntegracionsAntigues.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleTask(codiEsborrarIntegracionsAntigues, getTrigger(codiEsborrarIntegracionsAntigues));
            }
            if (codiIncorporarCertificatsRemeses.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleIncorporacioDocuments(codiIncorporarCertificatsRemeses, PropertyConfig.INCORPORAR_CERTIFICATS_REMESES_INICI);
            }
            if (codiIncorporarJustificantsRegistre.equals(taskCodi) || "totes".equals(taskCodi)) {
                rescheduleIncorporacioDocuments(codiIncorporarJustificantsRegistre, PropertyConfig.INCORPORAR_JUSTIFICANTS_REGISTRE_INICI);
            }
        }
    }

    /**
     * Reprograma un procés d'incorporació de documents. Com en arrencar el servidor, no recupera les execucions del cron
     * anteriors al reinici: si la tasca s'havia aturat, la propera execució serà la següent del cron. Per executar-la
     * abans, cal canviar temporalment el cron de la propietat.
     */
    private void rescheduleIncorporacioDocuments(String codiTasca, String propietatCron) {
        incorporacioDocumentsSegonPlaHelper.reiniciarComprovacio(codiTasca);
        rescheduleTask(codiTasca, getTriggerIncorporacioDocuments(codiTasca, propietatCron));
    }

    public void addTask(String taskId, Runnable task, Trigger trigger) {
        monitorTasquesService.addTasca(taskId);
        tasks.put(taskId, task);
        ScheduledFuture<?> scheduledTask = taskRegistrar.getScheduler().schedule(task, trigger);
        scheduledTasks.put(taskId, scheduledTask);
    }

    public void rescheduleTask(String taskId, Trigger newTrigger) {
        ScheduledFuture<?> scheduledTask = scheduledTasks.get(taskId);
        if (scheduledTask != null) {
            // Cancelar la tarea existente. L'execució massiva i els processos d'incorporació de documents en curs no
            // s'interrompen: una interrupció a mitges d'un element el pot deixar fet a l'extern però no a la BD, i el
            // procés d'incorporació el donaria per tractat. La nova programació no n'inicia cap altra mentre aquesta no
            // acabi (ExecucioMassivaServiceImpl.executeNextMassiveScheduledTask i executarIncorporacioDocuments).
            scheduledTask.cancel(!tasquesNoInterrompibles.contains(taskId));
            // Añadir la tarea con el nuevo trigger
            Runnable task = tasks.get(taskId);
            if (task != null) {
                ScheduledFuture<?> newScheduledTask = taskRegistrar.getScheduler().schedule(task, newTrigger);
                scheduledTasks.put(taskId, newScheduledTask);
            }
        }
    }

    private void createAuthenticationContext() {
    	comprovarUsuariSistema();
    	if(SecurityContextHolder.getContext().getAuthentication()==null) {
			// Crear un usuario autenticado simulado
	        User user = new User(UsuariHelper.CODI_USUARI_SISTEMA, "", Collections.singletonList(new SimpleGrantedAuthority(BaseConfig.ROLE_ADMIN)));
	        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
	        SecurityContextHolder.getContext().setAuthentication(authentication);
    	}
    }

    /**
     * Crea l'usuari de sistema a la BD si no hi és (les escriptures dels processos el necessiten per la FK d'auditoria).
     * Només es fa un cop per arrencada. Si falla, p.ex. perquè una altra tasca l'ha creat alhora, es torna a comprovar
     * a la tasca següent, que ja el trobarà.
     */
    private void comprovarUsuariSistema() {
        if (usuariSistemaComprovat) {
            return;
        }
        try {
            usuariHelper.crearUsuariSistemaSiNoExisteix();
            usuariSistemaComprovat = true;
        } catch (Exception ex) {
            log.warn("No s'ha pogut comprovar o crear l'usuari de sistema " + UsuariHelper.CODI_USUARI_SISTEMA
                    + ": es tornarà a intentar a la tasca següent. " + ex.getMessage());
        }
    }

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {

    	taskRegistrar.setScheduler(taskScheduler());
    	this.taskRegistrar = taskRegistrar;

        addTask(
                codiExecucioAccionsMassives,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                        monitorTasquesService.inici(codiExecucioAccionsMassives);
                        try {
                        	createAuthenticationContext();
                            execucioMassivaService.executeNextMassiveScheduledTask();
                            monitorTasquesService.fi(codiExecucioAccionsMassives);
                        } catch (Throwable th) {
                            tractarErrorTascaSegonPla(th, codiExecucioAccionsMassives);
                        } finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiExecucioAccionsMassives)
        );

        addTask(
                codiConsultarIGuardarAnotacionsPendents,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                    	Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
						monitorTasquesService.inici(codiConsultarIGuardarAnotacionsPendents);
						try {
							createAuthenticationContext();
							int numPeticions = segonPlaService.consultarIGuardarAnotacionsPeticionsPendents();
							monitorTasquesService.fi(codiConsultarIGuardarAnotacionsPendents);
							if (numPeticions>0) {
								aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.consultarIGuardarAnotacions", "resultado", "exito");
							}
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiConsultarIGuardarAnotacionsPendents);
							aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.consultarIGuardarAnotacions", "resultado", "error");
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiConsultarIGuardarAnotacionsPendents)
        );

        addTask(
                codiCanviarEstatEnDistribucio,
				new Runnable() {
					@SneakyThrows
					@Override
					public void run() {
						monitorTasquesService.inici(codiCanviarEstatEnDistribucio);
						try {
							createAuthenticationContext();
							segonPlaService.reintentarCanviEstatDistribucio();
							monitorTasquesService.fi(codiCanviarEstatEnDistribucio);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiCanviarEstatEnDistribucio);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
					}
		        },
                getTrigger(codiCanviarEstatEnDistribucio)
        );

        taskRegistrar.addTriggerTask(
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                    	createAuthenticationContext();
                        segonPlaService.buidarCacheDominis();
                       	SecurityContextHolder.clearContext();
                    }
                },
                getTrigger(codiBuidarCachesDominis)
        );

        addTask(
                codiEnviarEmailsInformantDeNouComentariPerProcediment,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiEnviarEmailsInformantDeNouComentariPerProcediment);
						try {
							createAuthenticationContext();
							//Envia un correu al revisor i administradors del procediment
							//Pero NO al usuari mencionat si es que s'ha mencionat a algú, això es fa en el moment que es crea el comentari.
	                        segonPlaService.enviarEmailPerComentariMetaExpedient();
							monitorTasquesService.fi(codiEnviarEmailsInformantDeNouComentariPerProcediment);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiEnviarEmailsInformantDeNouComentariPerProcediment);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiEnviarEmailsInformantDeNouComentariPerProcediment)
        );

        addTask(
                codiEnviarEmailsAgrupats,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                    	Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
                    	monitorTasquesService.inici(codiEnviarEmailsAgrupats);
                        try {
                        	createAuthenticationContext();
                        	int emails = segonPlaService.enviarEmailsPendentsAgrupats();
                        	monitorTasquesService.fi(codiEnviarEmailsAgrupats);
                        	if (emails>0) {
                        		aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.enviarEmailsAgrupats", "resultado", "exito");
                        	}
                        } catch(Throwable th) {
                        	tractarErrorTascaSegonPla(th, codiEnviarEmailsAgrupats);
                        	aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.enviarEmailsAgrupats", "resultado", "error");
                        } finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiEnviarEmailsAgrupats)
        );

        addTask(
                codiGuardarEnArxiuContingutsPendents,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                    	Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
						monitorTasquesService.inici(codiGuardarEnArxiuContingutsPendents);
						try {
							createAuthenticationContext();
	                        int numDocs = segonPlaService.guardarExpedientsDocumentsArxiu();
							monitorTasquesService.fi(codiGuardarEnArxiuContingutsPendents);
							if (numDocs>0) {
								aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.guardarEnArxiuContingutsPendents", "resultado", "exito");
							}
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiGuardarEnArxiuContingutsPendents);
							aplicacioService.stopTimer(sample, "METRICS@Subsystem_Background.guardarEnArxiuContingutsPendents", "resultado", "error");
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiGuardarEnArxiuContingutsPendents)
        );

        addTask(
                codiGuardarEnArxiuInteressats,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiGuardarEnArxiuInteressats);
						try {
							createAuthenticationContext();
	                        segonPlaService.guardarInteressatsArxiu();
							monitorTasquesService.fi(codiGuardarEnArxiuInteressats);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiGuardarEnArxiuInteressats);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiGuardarEnArxiuInteressats)
        );

        addTask(
                codiActualitzacioDeProcediments,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiActualitzacioDeProcediments);
						try {
							createAuthenticationContext();
	                        segonPlaService.actualitzarProcediments();
							monitorTasquesService.fi(codiActualitzacioDeProcediments);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiActualitzacioDeProcediments);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiActualitzacioDeProcediments)
        );

        addTask(
                codiConsultaDeCanvisAlOrganigrama,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiConsultaDeCanvisAlOrganigrama);
						try {
							createAuthenticationContext();
	                        segonPlaService.consultaCanvisOrganigrama();
							monitorTasquesService.fi(codiConsultaDeCanvisAlOrganigrama);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiConsultaDeCanvisAlOrganigrama);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiConsultaDeCanvisAlOrganigrama)
        );

        addTask(
                codiTancarExpedientsEnArxiu,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiTancarExpedientsEnArxiu);
						try {
							createAuthenticationContext();
	                        segonPlaService.tancarExpedientsArxiu();
							monitorTasquesService.fi(codiTancarExpedientsEnArxiu);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiTancarExpedientsEnArxiu);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiTancarExpedientsEnArxiu)
        );

        addTask(
        		codiGenerarJsonMetriques,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiGenerarJsonMetriques);
						try {
							createAuthenticationContext();
	                        segonPlaService.generarJsonMetriques();
							monitorTasquesService.fi(codiGenerarJsonMetriques);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiGenerarJsonMetriques);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiGenerarJsonMetriques)
        );

        addTask(
        		codiGenerarEstadistiquesDiaries,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
						monitorTasquesService.inici(codiGenerarEstadistiquesDiaries);
						try {
							createAuthenticationContext();
	                        segonPlaService.generarEstadistiquesDiaries(null);
							monitorTasquesService.fi(codiGenerarEstadistiquesDiaries);
						} catch (Throwable th) {
							tractarErrorTascaSegonPla(th, codiGenerarEstadistiquesDiaries);
						} finally {
                        	SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiGenerarEstadistiquesDiaries)
        );
        addTask(
                codiActualitzarDocumentsPermesosPinbal,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                        monitorTasquesService.inici(codiActualitzarDocumentsPermesosPinbal);
                        try {
                            createAuthenticationContext();
                            segonPlaService.actualitzarDocumentsPermesosPinbal();
                            monitorTasquesService.fi(codiActualitzarDocumentsPermesosPinbal);
                        } catch (Throwable th) {
                            tractarErrorTascaSegonPla(th, codiActualitzarDocumentsPermesosPinbal);
                        } finally {
                            SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiActualitzarDocumentsPermesosPinbal)
        );
        addTask(
                codiEsborrarExcepcionsMesAntigues,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                        monitorTasquesService.inici(codiEsborrarExcepcionsMesAntigues);
                        try {
                            createAuthenticationContext();
                            int dies = getDiesConservacioMonitor(PropertyConfig.MONITOR_EXCEPCIONS_DIES);
                            int esborrats = excepcioLogHelper.esborrarExcepcionsAntigues(dies);
                            log.info("Esborrades {} excepcions de log amb més de {} dies d'antiguitat", esborrats, dies);
                            monitorTasquesService.fi(codiEsborrarExcepcionsMesAntigues);
                        } catch (Throwable th) {
                            tractarErrorTascaSegonPla(th, codiEsborrarExcepcionsMesAntigues);
                        } finally {
                            SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiEsborrarExcepcionsMesAntigues)
        );
        addTask(
                codiEsborrarIntegracionsAntigues,
                new Runnable() {
                    @SneakyThrows
                    @Override
                    public void run() {
                        monitorTasquesService.inici(codiEsborrarIntegracionsAntigues);
                        try {
                            createAuthenticationContext();
                            int dies = getDiesConservacioMonitor(PropertyConfig.MONITOR_INTEGRACIONS_DIES);
                            int esborrats = integracioHelper.esborrarAccionsAntigues(dies);
                            log.info("Esborrades {} accions d'integració amb més de {} dies d'antiguitat", esborrats, dies);
                            monitorTasquesService.fi(codiEsborrarIntegracionsAntigues);
                        } catch (Throwable th) {
                            tractarErrorTascaSegonPla(th, codiEsborrarIntegracionsAntigues);
                        } finally {
                            SecurityContextHolder.clearContext();
                        }
                    }
                },
                getTrigger(codiEsborrarIntegracionsAntigues)
        );
        addTask(
                codiIncorporarCertificatsRemeses,
                () -> executarIncorporacioDocuments(
                        codiIncorporarCertificatsRemeses,
                        PropertyConfig.INCORPORAR_CERTIFICATS_REMESES_INICI,
                        PropertyConfig.INCORPORAR_CERTIFICATS_REMESES_DARRER_ID,
                        "enviament",
                        aplicacioService::getExpedientsAmbCertificatRemesa,
                        aplicacioService::executeCertificatsRemesaExpedient,
                        false,
                        null,
                        null),
                getTriggerIncorporacioDocuments(codiIncorporarCertificatsRemeses, PropertyConfig.INCORPORAR_CERTIFICATS_REMESES_INICI)
        );
        addTask(
                codiIncorporarJustificantsRegistre,
                () -> executarIncorporacioDocuments(
                        codiIncorporarJustificantsRegistre,
                        PropertyConfig.INCORPORAR_JUSTIFICANTS_REGISTRE_INICI,
                        PropertyConfig.INCORPORAR_JUSTIFICANTS_REGISTRE_DARRER_ID,
                        "anotacio",
                        aplicacioService::getExpedientsAmbJustificantRegistre,
                        // Sense monitors: cada element fa diverses accions amb l'Arxiu, i els errors (p.ex. en moure
                        // el justificant) omplien RIPEA_LOB i falsejaven l'estat de l'Arxiu a COMANDA. Cada element
                        // ja queda al log i el resum, al monitor de tasques.
                        // Cada anotació queda a l'informe que s'envia als administradors de l'entitat en acabar
                        id -> SenseMonitorsUtils.executar(() -> informeJustificantsRegistreHelper.processarElement(
                                id,
                                () -> aplicacioService.executeJustificantsRegistreExpedient(id))),
                        // Molts elements només recol·loquen el justificant a la base de dades: no cal esperar després d'aquests
                        true,
                        informeJustificantsRegistreHelper::iniciarExecucio,
                        informeJustificantsRegistreHelper::finalitzarExecucio),
                getTriggerIncorporacioDocuments(codiIncorporarJustificantsRegistre, PropertyConfig.INCORPORAR_JUSTIFICANTS_REGISTRE_INICI)
        );
    } //Fi de configureTasks

    /**
     * Processos d'incorporació de documents (certificats de remeses i justificants de registre): la tasca es
     * comprova cada minut, però només s'executa quan arriba una execució del cron de la seva propietat. Cada element es
     * processa amb la seva pròpia transacció (crida a través del proxy d'AplicacioService) amb l'usuari SYSTEM_RIPEA.
     */
    private void executarIncorporacioDocuments(
            String codiTasca,
            String propietatCron,
            String propietatDarrerId,
            String tipusElement,
            Function<Long, List<Long>> obtenirElements,
            ProcessadorElement processador,
            boolean esperaNomesAmbServeisExterns,
            Runnable abansExecucio,
            Consumer<String> despresExecucio) {
        if (!incorporacioDocumentsSegonPlaHelper.isMomentInici(codiTasca, propietatCron)) {
            return;
        }
        // Si la tasca s'ha reprogramat des del monitor de tasques, l'execució anterior pot seguir en curs
        if (!incorporacioDocumentsSegonPlaHelper.marcarEnExecucio(codiTasca)) {
            log.warn("[{}] No s'inicia una nova execució perquè l'anterior encara no ha acabat", codiTasca);
            return;
        }
        // El darrer progrés del bucle és el resum de l'execució
        AtomicReference<String> resum = new AtomicReference<>();
        try {
            monitorTasquesService.inici(codiTasca);
            createAuthenticationContext();
            if (abansExecucio != null) {
                abansExecucio.run();
            }
            incorporacioDocumentsSegonPlaHelper.executar(
                    codiTasca,
                    propietatCron,
                    propietatDarrerId,
                    tipusElement,
                    obtenirElements,
                    processador,
                    progres -> {
                        resum.set(progres);
                        monitorTasquesService.findByCodi(codiTasca).setObservacions(progres);
                    },
                    esperaNomesAmbServeisExterns);
            monitorTasquesService.fi(codiTasca);
        } catch (Throwable th) {
            tractarErrorTascaSegonPla(th, codiTasca);
        } finally {
            try {
                if (despresExecucio != null) {
                    despresExecucio.accept(resum.get());
                }
            } finally {
                IncorporacioDocumentsSegonPlaHelper.netejarContextFil();
                // Sempre: si no, la tasca no es tornaria a executar fins a reiniciar el servidor
                incorporacioDocumentsSegonPlaHelper.desmarcarEnExecucio(codiTasca);
            }
        }
    }

    /**
     * Comprova cada minut el cron de la propietat i mostra al monitor de tasques la propera execució, si n'hi ha. Així
     * un canvi del cron s'aplica sense reiniciar la tasca, i buidar-lo la desactiva.
     */
    private Trigger getTriggerIncorporacioDocuments(String codiTasca, String propietatCron) {
        return triggerContext -> {
            long ara = System.currentTimeMillis();
            Date properaExecucio = incorporacioDocumentsSegonPlaHelper.getProperaExecucio(propietatCron);
            monitorTasquesService.updateProperaExecucio(
                    codiTasca,
                    properaExecucio != null ? properaExecucio.getTime() - ara : null);
            return new Date(ara + INTERVAL_COMPROVACIO_INICI_MS);
        };
    }

    private Trigger getTrigger(String taskCodi) {
        if (taskCodi.equals(codiTancarExpedientsEnArxiu)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    CronTrigger trigger = null;
                    try {
                        String cron = configHelper.getConfig(PropertyConfig.TANCAMENT_LOGIC_CRON);
                        if (cron == null)
                            cron = "0 0 20 * * *";
                        trigger = new CronTrigger(cron);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for tancarExpedientsArxiu()", e);
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiTancarExpedientsEnArxiu, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiConsultaDeCanvisAlOrganigrama)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    String cron = configHelper.getConfig(PropertyConfig.CONSULTA_CANVIS_ORGANIGRAMA);
                    if (cron == null)
                        cron = "0 45 2 * * *";
                    CronTrigger trigger = new CronTrigger(cron);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiConsultaDeCanvisAlOrganigrama, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiActualitzacioDeProcediments)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    String cron = configHelper.getConfig(PropertyConfig.ACTUALITZAR_PROCEDIMENTS);
                    if (cron == null)
                        cron = "0 15 * * * *";
                    CronTrigger trigger = new CronTrigger(cron);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiActualitzacioDeProcediments, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiGuardarEnArxiuInteressats)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.GUARDAR_ARXIU_INTERESSATS), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for guardarInteressatsArxiu()", e);
                    }
                    // Només la primera vegada que s'executa
                    long enviamentRefrescarEstatPendentsInitialDelayLong = 0L;
                    if (primeraVez[4]) {
                        enviamentRefrescarEstatPendentsInitialDelayLong = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[4] = false;
                    }
                    trigger.setInitialDelay(enviamentRefrescarEstatPendentsInitialDelayLong);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiGuardarEnArxiuInteressats, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiGuardarEnArxiuContingutsPendents)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.GUARDAR_ARXIU_CONTINGUTS_PENDENTS), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for guardarExpedientsDocumentsArxiu()", e);
                    }
                    // Només la primera vegada que s'executa
                    long enviamentRefrescarEstatPendentsInitialDelayLong = 0L;
                    if (primeraVez[3]) {
                        enviamentRefrescarEstatPendentsInitialDelayLong = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[3] = false;
                    }
                    trigger.setInitialDelay(enviamentRefrescarEstatPendentsInitialDelayLong);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiGuardarEnArxiuContingutsPendents, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiEnviarEmailsAgrupats)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    CronTrigger trigger = null;
                    try {
                        trigger = new CronTrigger(configHelper.getConfig(PropertyConfig.ENVIAR_EMAILS_PENDENTS_AGRUPATS_CRON));
                    } catch (Exception e) {
                        log.error("Error getting next execution date for enviarEmailsPendentsAgrupats()", e);
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiEnviarEmailsAgrupats, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiEnviarEmailsInformantDeNouComentariPerProcediment)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    CronTrigger trigger = null;
                    try {
                        trigger = new CronTrigger(configHelper.getConfig(PropertyConfig.ENVIAR_EMAILS_PENDENTS_PROCEDIMENT_COMENTARI_CRON));
                    } catch (Exception e) {
                        log.error("Error getting next execution date for enviarEmailPerComentariMetaExpedient()", e);
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiEnviarEmailsInformantDeNouComentariPerProcediment, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiBuidarCachesDominis)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.BUIDAR_CACHES_DOMINIS_RATE), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for buidarCacheDominis()", e);
                    }
                    trigger.setFixedRate(true);
                    // Només la primera vegada que s'executa
                    long enviamentRefrescarEstatPendentsInitialDelayLong = 0L;
                    if (primeraVez[2]) {
                        enviamentRefrescarEstatPendentsInitialDelayLong = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[2] = false;
                    }
                    trigger.setInitialDelay(enviamentRefrescarEstatPendentsInitialDelayLong);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
//                        Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
//        				monitorTasquesService.updateProperaExecucio(codiBuidarCachesDominis, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiCanviarEstatEnDistribucio)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.REINTENTAR_CANVI_ESTAT_DISTRIBUCIO), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for buidarCacheDominis()", e);
                    }
                    trigger.setFixedRate(true);
                    // Només la primera vegada que s'executa
                    long delay = 0L;
                    if (primeraVez[2]) {
                        delay = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[2] = false;
                    }
                    trigger.setInitialDelay(delay);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiCanviarEstatEnDistribucio, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiConsultarIGuardarAnotacionsPendents)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.PROCESSAR_ANOTACIONS_PETICIONS_PENDENTS_RATE), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for consultarIGuardarAnotacionsPeticionsPendents()", e);
                    }
                    trigger.setFixedRate(true);
                    // Només la primera vegada que s'executa
                    long delay = 0L;
                    if (primeraVez[1]) {
                        delay = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[1] = false;
                    }
                    trigger.setInitialDelay(delay);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiConsultarIGuardarAnotacionsPendents, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiExecucioAccionsMassives)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    PeriodicTrigger trigger = null;
                    try {
                        trigger = new PeriodicTrigger(configHelper.getAsLong(PropertyConfig.EXECUTAR_EXECUCIONS_MASSIVES_RATE), TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for comprovarExecucionsMassives()", e);
                    }
                    //El intervalo se mide desde el tiempo de finalización de cada ejecución.
                    //Esto significa que el siguiente ciclo de ejecución no comenzará hasta que la tarea actual haya terminado.
                    //No volem que s'agafin noves execucions massives fins que les actuals hagin acabat, ja que sino es processen repetides.
                    trigger.setFixedRate(false);
                    // Només la primera vegada que s'executa
                    long registrarEnviamentsPendentsInitialDelayLong = 0L;
                    if (primeraVez[0]) {
                        registrarEnviamentsPendentsInitialDelayLong = DEFAULT_INITIAL_DELAY_MS;
                        primeraVez[0] = false;
                    }
                    trigger.setInitialDelay(registrarEnviamentsPendentsInitialDelayLong);
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiExecucioAccionsMassives, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiGenerarJsonMetriques)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                	CronTrigger trigger = null;
                    try {
                    	String cron = configHelper.getConfig(PropertyConfig.JSON_METRIQUES_CRON);
                    	if (cron == null) cron = "0 0 3 * * *";
                        trigger = new CronTrigger(cron);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for generarJsonMetriques()", e);
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiGenerarJsonMetriques, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiActualitzarDocumentsPermesosPinbal)) {
            // Si la propietat és buida la tasca no fa res (actualitzarDocumentsPermesosPinbal), però es programa igualment
            return cronTrigger(codiActualitzarDocumentsPermesosPinbal, PropertyConfig.PINBAL_DOCUMENTS_PERMESOS_CRON, "0 30 3 * * *");
        } else if (taskCodi.equals(codiGenerarEstadistiquesDiaries)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                	CronTrigger trigger = null;
                    try {
                    	String cron = configHelper.getConfig(PropertyConfig.ESTADISTIQUES_DIARIES_CRON);
                    	if (cron == null) cron = "0 0 1 * * *";
                        trigger = new CronTrigger(cron);
                    } catch (Exception e) {
                        log.error("Error getting next execution date for generarEstadistiquesDiaries()", e);
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiGenerarEstadistiquesDiaries, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiEsborrarExcepcionsMesAntigues)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    CronTrigger trigger;
                    try {
                        String cron = configHelper.getConfig(PropertyConfig.EXCEPCIONS_NETEJA_CRON);
                        trigger = new CronTrigger(cron != null ? cron : "0 0 3 * * SAT");
                    } catch (Exception e) {
                        log.error("Cron invàlid a {}, s'utilitza el per defecte", PropertyConfig.EXCEPCIONS_NETEJA_CRON, e);
                        trigger = new CronTrigger("0 0 3 * * SAT");
                    }
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiEsborrarExcepcionsMesAntigues, longNextExecution);
                    return nextExecution;
                }
            };
        } else if (taskCodi.equals(codiEsborrarIntegracionsAntigues)) {
            return new Trigger() {
                @Override
                public Date nextExecutionTime(TriggerContext triggerContext) {
                    CronTrigger trigger = new CronTrigger("0 0 3 * * SUN");
                	//CronTrigger trigger = new CronTrigger("0 */6 * * * *");
                    Date nextExecution = trigger.nextExecutionTime(triggerContext);
                    Long longNextExecution = nextExecution.getTime() - System.currentTimeMillis();
                    monitorTasquesService.updateProperaExecucio(codiEsborrarIntegracionsAntigues, longNextExecution);
                    return nextExecution;
                }
            };
        }
        return null;
    }

    /**
     * Dies que es conserven les dades d'un monitor (integracions o excepcions), segons la propietat indicada. Es llegeix a
     * cada execució: un canvi de la propietat s'aplica a la següent sense reiniciar. Si la propietat no té valor, no és un
     * enter o és inferior a 1, es conserven els dies per defecte: un valor erroni no ha d'aturar l'esborrat (el monitor
     * tornaria a omplir el tablespace RIPEA_LOB) ni esborrar tot el monitor.
     */
    int getDiesConservacioMonitor(String propietat) {
        String valor = configHelper.getConfig(propietat);
        if (valor != null) {
            try {
                int dies = Integer.parseInt(valor.trim());
                if (dies >= 1) {
                    return dies;
                }
            } catch (NumberFormatException ex) {
                // Es conserven els dies per defecte
            }
        }
        log.warn("La propietat {} no té un nombre de dies vàlid (\"{}\"): es conserven les dades dels darrers {} dies",
                propietat,
                valor,
                DIES_CONSERVACIO_MONITOR_DEFECTE);
        return DIES_CONSERVACIO_MONITOR_DEFECTE;
    }

    /** Enregistre l'error als logs i marca la tasca amb error. */
    /**
     * Trigger amb el cron d'una propietat de configuració. Si la propietat és buida o el cron no és vàlid, es fa servir
     * el cron per defecte. Actualitza la propera execució al monitor de tasques.
     */
    private Trigger cronTrigger(String codiTasca, String propietatCron, String cronPerDefecte) {
        return triggerContext -> {
            String cron = configHelper.getConfig(propietatCron);
            CronTrigger trigger;
            try {
                trigger = new CronTrigger(Utils.isEmpty(cron) ? cronPerDefecte : cron.trim());
            } catch (IllegalArgumentException ex) {
                log.error("Cron no vàlid a la propietat " + propietatCron + " (" + cron + "): es fa servir " + cronPerDefecte, ex);
                trigger = new CronTrigger(cronPerDefecte);
            }
            Date nextExecution = trigger.nextExecutionTime(triggerContext);
            monitorTasquesService.updateProperaExecucio(codiTasca, nextExecution.getTime() - System.currentTimeMillis());
            return nextExecution;
        };
    }

	private void tractarErrorTascaSegonPla(Throwable th, String codiTasca) {
		String errMsg = th.getClass() + ": " + th.getMessage() + " (" + new Date().getTime() + ")";
		logger.error("Error no controlat a l'execució de la tasca en segon pla amb codi \"" + codiTasca + "\": " + errMsg, th);
		monitorTasquesService.error(codiTasca, errMsg);
		aplicacioService.excepcioSave(codiTasca, th);
	}

	private static final Logger logger = LoggerFactory.getLogger(SchedulingConfig.class);
}
