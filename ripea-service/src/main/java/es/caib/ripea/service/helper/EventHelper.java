package es.caib.ripea.service.helper;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import es.caib.ripea.persistence.entity.*;
import es.caib.ripea.persistence.repository.*;
import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.joda.time.DateTime;

import es.caib.ripea.service.intf.model.sse.AnotacionsPendentsEvent;
import es.caib.ripea.service.intf.model.sse.AvisosActiusEvent;
import es.caib.ripea.service.intf.model.sse.CreacioFluxFinalitzatEvent;
import es.caib.ripea.service.intf.model.sse.ErrorsValidacioChangedEvent;
import es.caib.ripea.service.intf.model.sse.FirmaEstatCanviatEvent;
import es.caib.ripea.service.intf.model.sse.FirmaFinalitzadaEvent;
import es.caib.ripea.service.intf.model.sse.NotificacioEstatCanviatEvent;
import es.caib.ripea.service.intf.model.sse.ProcesSegonPlaEvent;
import es.caib.ripea.service.intf.model.sse.ScanFinalitzatEvent;
import es.caib.ripea.service.intf.model.sse.TasquesPendentsEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class EventHelper {

    private static final int CONFIG_DIES_AVIS_EXPEDIENT_ANTIC_DEFAULT = 90;
    /** Màxim d'expedients enllaçats al detall de l'avís d'expedients antics. */
    private static final int MAX_EXPEDIENTS_AVIS_ANTICS = 10;

	@Autowired private JmsTemplate jmsTemplate;
	@Autowired private AvisRepository avisRepository;
	@Autowired private UsuariRepository usuariRepository;
	@Autowired private EntitatRepository entitatRepository;
	@Autowired private OrganGestorRepository organGestorRepository;
	@Autowired private MetaExpedientRepository metaExpedientRepository;
    @Autowired private ExpedientRepository expedientRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private EmailHelper emailHelper;
	@Autowired private ExcepcioLogHelper excepcioLogHelper;
    @Autowired private ConfigHelper configHelper;
    @Autowired private MessageHelper messageHelper;
    @Autowired private ExpedientTascaRepository expedientTascaRepository;
    @Autowired private PermisosHelper permisosHelper;

    public void notifyAvisosActius() {
    	// El missatge d'avisos viatja buit (és només un trigger): la data la re-consulta el consumidor
    	// (handleEventAvisos -> getAvisosActiusPerUsuariCodi) en una transacció nova. Si publiquéssim el
    	// missatge dins la transacció encara oberta del canvi d'avís, el consumidor podria llegir l'estat
    	// antic (race condition). Per això diferim l'enviament a després del commit (TransactionAfterCommitUtils), quan el canvi ja és visible.
    	TransactionAfterCommitUtils.run(() -> {
        	try {
    	        log.debug("notifyAvisosActius a clients");
    	        jmsTemplate.convertAndSend("avisos", new AvisosActiusEvent(null, null));
        	} catch (Exception ex) {
        		log.error("Error al notifyAvisosActius a clients", ex);
        	}
    	});
    }

    public void notifyAnotacionsPendents(Long anotacioId) {
    	notifyAnotacionsPendents(emailHelper.dadesUsuarisAfectatsAnotacio(anotacioId));
    }

    public void notifyAnotacionsPendents(List<UsuariAnotacioDto> usuarisAfectats) {
    	//Aquesta funció es crida desde EmailHelper. Notificam als mateixos que rebràn el mail. TODO: ¿eliminar enviament de mail?
    	//Grup, organ gestor i tenint en compte rols.
    	try {
    		log.debug("notifyAnotacionsPendents a clients");
    		Map<String, Long> anotacioUsuaris = new HashMap<String, Long>();
    		if (usuarisAfectats!=null) {
    			for (UsuariAnotacioDto usuari: usuarisAfectats) {
    				anotacioUsuaris.put(usuari.getCodi(), getAnotacionsPendents(usuari));
    			}
    		}
    		AnotacionsPendentsEvent resultat = new AnotacionsPendentsEvent(anotacioUsuaris);
    		jmsTemplate.convertAndSend("anotacions", resultat);
    	} catch (Exception ex) {
    		log.error("Error al notifyAnotacionsPendents a clients", ex);
    	}
    }

    public void notifyErrorsValidacio(ErrorsValidacioChangedEvent errors) {
    	try {
    		log.debug("notifyErrorsValidacio a expedient");
    		jmsTemplate.convertAndSend("errorsValidacioExp", errors);
    	} catch (Exception ex) {
    		log.error("Error al notifyErrorsValidacio a expedient", ex);
    	}
    }

    /**
     * Notifica als clients subscrits a l'expedient que ha canviat l'estat de firma d'un document.
     *
     * A diferència de notifyErrorsValidacio (que viatja amb les dades ja calculades dins la mateixa
     * transacció), aquest event és només un senyal: el client hi reacciona refrescant la graella, és a dir,
     * tornant a llegir de BBDD. Per això l'enviament es difereix a després del commit, com a notifyAvisosActius;
     * si el publicàssim amb la transacció encara oberta, el refresc podria llegir l'estat anterior.
     */
    public void notifyFirmaEstatCanviat(FirmaEstatCanviatEvent firmaEvent) {
    	TransactionAfterCommitUtils.run(() -> {
        	try {
        		log.debug("notifyFirmaEstatCanviat a expedients suscrits");
        		jmsTemplate.convertAndSend("firmaEstat", firmaEvent);
        	} catch (Exception ex) {
        		log.error("Error al notifyFirmaEstatCanviat a expedients suscrits", ex);
        	}
    	});
    }

    /**
     * Notifica als clients subscrits a l'expedient que ha canviat l'estat d'una notificació.
     * Es difereix a després del commit pel mateix motiu que notifyFirmaEstatCanviat.
     */
    public void notifyNotificacioEstatCanviat(NotificacioEstatCanviatEvent notificacioEvent) {
    	TransactionAfterCommitUtils.run(() -> {
        	try {
        		log.debug("notifyNotificacioEstatCanviat a expedients suscrits");
        		jmsTemplate.convertAndSend("notificacioEstat", notificacioEvent);
        	} catch (Exception ex) {
        		log.error("Error al notifyNotificacioEstatCanviat a expedients suscrits", ex);
        	}
    	});
    }

    /**
     * Notifica als clients que veuen l'element que hi ha començat o acabat un procés en segon pla (veure
     * ProcesSegonPlaHelper). Es publica directament, sense esperar cap commit: el bloqueig és en memòria i ja és
     * visible, i en acabar el procés no hi ha cap transacció oberta.
     */
    public void notifyProcesSegonPla(ProcesSegonPlaEvent procesEvent) {
    	try {
    		log.debug("notifyProcesSegonPla a clients suscrits");
    		jmsTemplate.convertAndSend("procesSegonPla", procesEvent);
    	} catch (Exception ex) {
    		log.error("Error al notifyProcesSegonPla a clients suscrits", ex);
    	}
    }

    public List<ValidacioErrorDto> getValidacionsInicialsExpedient(Long expedientId) {
    	return cacheHelper.findErrorsValidacioPerNode(expedientId);
    }

    public void notifyTasquesPendents(List<String> usuarisAfectats) {
    	try {
    		log.debug("notifyTasquesPendents a clients");
    		Map<String, Long> tasquesUsuaris = new HashMap<String, Long>();
    		if (usuarisAfectats!=null) {
    			for (String usuari: usuarisAfectats) {
    				tasquesUsuaris.put(usuari, getTasquesPendents(usuari));
    			}
    		}
    		TasquesPendentsEvent resultat = new TasquesPendentsEvent(tasquesUsuaris);
    		jmsTemplate.convertAndSend("tasques", resultat);
    	} catch (Exception ex) {
    		log.error("Error al notifyTasquesPendents a clients", ex);
    	}
    }

    public void notifyFluxFirmaFinalitzat(CreacioFluxFinalitzatEvent fluxEvent) {
    	try {
    		jmsTemplate.convertAndSend("flux", fluxEvent);
    	} catch (Exception ex) {
    		log.error("Error al notifyFluxFirmaFinalitzat a expedients suscrits", ex);
    	}
    }

    public void notifyFluxFirmaCreat(CreacioFluxFinalitzatEvent fluxEvent) {
    	try {
    		jmsTemplate.convertAndSend("fluxCreatEditat", fluxEvent);
    	} catch (Exception ex) {
    		log.error("Error al notifyFluxFirmaFinalitzat a expedients suscrits", ex);
    	}
    }

    public void notifyFirmaNavegadorFinalitzada(FirmaFinalitzadaEvent firmaEvent) {
    	try {
    		jmsTemplate.convertAndSend("firmaNavegadorFinalitzada", firmaEvent);
    	} catch (Exception ex) {
    		log.error("Error al notifyFirmaNavegadorFinalitzada a usuaris suscrits", ex);
    	}
    }

    public void notifyScanFinalitzat(ScanFinalitzatEvent scanEvent) {
    	try {
    		jmsTemplate.convertAndSend("scan", scanEvent);
    	} catch (Exception ex) {
    		log.error("Error al notifyScanFinalitzat a expedients suscrits", ex);
    	}
    }

	public long getAnotacionsPendents(UsuariAnotacioDto usuariCodi) {
		try {
			EntitatEntity entitatEntity = null;
			if (usuariCodi.getEntitatId()!=null) {
				entitatEntity = entitatRepository.findById(usuariCodi.getEntitatId()).get();
			} else {
				entitatEntity = metaExpedientRepository.findById(usuariCodi.getMetaExpedientId()).get().getEntitat();
			}
			if (entitatEntity!=null) {

				OrganGestorEntity organGestorEntity = null;
				if (usuariCodi.getOrganId()!=null)
					organGestorEntity = organGestorRepository.findById(usuariCodi.getOrganId()).orElse(null);

				UsuariEntity usuari = usuariRepository.getReferenceById(usuariCodi.getCodi());
				// ROL_ACTUAL (BD) és el rol seleccionat per l'usuari (es persisteix a cada canvi i en iniciar
				// sessió). Només és null si l'usuari no ha iniciat sessió des que SessioHelper el sincronitza;
				// en aquest cas s'usa el del DTO per no petar a findPermisosPerAnotacions (rolActual.equals).
				String rolActual = usuari.getRolActual()!=null ? usuari.getRolActual() : usuariCodi.getRolActual();

				// El comptador depèn dels permisos ACL de l'usuari AFECTAT, que es resolen des de la
				// SecurityContext del fil. Aquest mètode es crida sovint des d'un context aliè
				// (WS de Distribució, un altre usuari acceptant/rebutjant...), de manera que cal
				// suplantar la identitat de l'usuari afectat perquè getObjectsIdsWithPermission
				// resolgui els SEUS permisos i no els del fil que dispara l'esdeveniment.
				// Les authorities han de ser les mateixes que tindria a la sessió: TOTS els seus rols
				// (els ACL d'entitat i procediments poden estar donats a rols com IPA_USER_GOIB, no al
				// rol seleccionat) més 'tothom', que l'aplicació afegeix a tot usuari autenticat.
				Authentication authPrevia = SecurityContextHolder.getContext().getAuthentication();
				try {
					Set<String> rols = new LinkedHashSet<String>(permisosHelper.findRolsAclUsuari(usuari.getCodi()));
					rols.add(BaseConfig.ROLE_USER);
					rols.add(rolActual);
					List<GrantedAuthority> authorities = rols.stream()
							.map(SimpleGrantedAuthority::new)
							.collect(Collectors.toList());
					User principal = new User(usuari.getCodi(), "", authorities);
					SecurityContextHolder.getContext().setAuthentication(
							new UsernamePasswordAuthenticationToken(principal, null, authorities));

					return cacheHelper.countAnotacionsPendents(
							entitatEntity,
							rolActual,
							usuariCodi.getCodi(),
							organGestorEntity!=null?organGestorEntity.getId():null);
				} finally {
					SecurityContextHolder.getContext().setAuthentication(authPrevia);
				}
			}
		} catch (Exception ex) {
			if (usuariCodi!=null) {
				excepcioLogHelper.addExcepcio("EventHelper/getAnotacionsPendents", ex, usuariCodi.getCodi(), usuariCodi.getRolActual());
			} else {
				excepcioLogHelper.addExcepcio("EventHelper/getAnotacionsPendents", ex);
			}
		}

		return 0l;
	}

	public long getTasquesPendents(String usuariCodi) {
		try {
			return cacheHelper.countTasquesPendents(usuariCodi);
		} catch (Exception ex) {
			return 0l;
		}
	}

    public AvisosActiusEvent getAvisosActiusEvent() {
        var avisosUsuari = conversioTipusHelper.convertirList(
                avisRepository.findActive(),
                AvisDto.class);

        Map<String, List<AvisDto>> avisosAdmin = new HashMap<>();
        entitatRepository.findByActiva(true).forEach(entitat -> {
            var avisos = conversioTipusHelper.convertirList(
                    avisRepository.findActiveAdmin(entitat.getId()),
                    AvisDto.class);
            if (avisos != null && !avisos.isEmpty())
                avisosAdmin.put(entitat.getCodi(), avisos);
        });

        var event = AvisosActiusEvent.builder()
                .avisosUsuari(avisosUsuari)
                .avisosAdmin(avisosAdmin)
                .build();
        return event;
    }

	private Map<String, List<AvisDto>> obtenirAvisosAdmin() {
		Map<String, List<AvisDto>> avisosAdmin = new HashMap<>();
		entitatRepository.findByActiva(true).forEach(entitat -> {
			var avisos = conversioTipusHelper.convertirList(
					avisRepository.findActiveAdmin(entitat.getId()),
					AvisDto.class);
			if (avisos != null && !avisos.isEmpty())
				avisosAdmin.put(entitat.getCodi(), avisos);
		});
		return avisosAdmin;
	}

    /**
     * Calcula (sense persistir) un avís de tipus Warning si l'usuari actual té expedients agafats
     * de fa més de X dies (propietat es.caib.ripea.dies.avis.expedient.antic) amb tots els documents
     * obligatoris del procediment (multiplicitat M_1 / M_1_N) ja afegits.
     */
    private AvisDto getAvisExpedientsAntics(String usuariCodi, Long entitatId, String entitatCodi) {
        if (usuariCodi == null || entitatId == null) {
            return null;
        }
        try {
            UsuariEntity usuari = usuariRepository.findById(usuariCodi).orElse(null);
            if (usuari == null) {
                return null;
            }

            int dies = getConfigAsIntPerEntitat(PropertyConfig.CONFIG_DIES_AVIS_EXPEDIENT_ANTIC, entitatCodi, CONFIG_DIES_AVIS_EXPEDIENT_ANTIC_DEFAULT);
            LocalDateTime dataLimit = LocalDateTime.now().minusDays(dies);

            // El títol només necessita el nombre d'expedients: es compta a BD sense carregar-los. Al detall només
            // s'enllacen els MAX_EXPEDIENTS_AVIS_ANTICS més antics (un usuari en pot tenir desenes de milers).
            long totalAntics = expedientRepository.countExpedientsAntics(usuari, entitatId, dataLimit);
            if (totalAntics == 0) {
                return null;
            }
            List<ExpedientEntity> expedientsAntics = expedientRepository.findExpedientsAntics(
                    usuari,
                    entitatId,
                    dataLimit,
                    PageRequest.of(0, MAX_EXPEDIENTS_AVIS_ANTICS));

            List<GenericDto> expedientsDto = expedientsAntics.stream()
                .map(expedient -> {
                    GenericDto dto = new GenericDto();
                    dto.setId(expedient.getId());
                    dto.setTexte(expedient.getNom());
                    dto.setCodi("(" + expedient.getNumero() + ")");
                    return dto;
                }).collect(Collectors.toList());

            AvisDto avis = new AvisDto();
            avis.setAssumpte(messageHelper.getMessage("avis.expedients.antics.assumpte", new Object[]{totalAntics, dies}, idiomaUsuari(usuari)));
            avis.setExpedients(expedientsDto);
            avis.setExpedientsRestants(Math.max(0L, totalAntics - expedientsDto.size()));
            avis.setAvisNivell(AvisNivellEnumDto.WARNING);
            avis.setActiu(true);
            avis.setDataInici(new Date());
            avis.setId(-1L);
            return avis;
        } catch (Exception ex) {
            log.error("Error calculant l'avis d'expedients antics per l'usuari " + usuariCodi, ex);
            return null;
        }
    }

    @Transactional(readOnly = true)
	public AvisosActiusEvent getAvisosActiusPerUsuari(String rol, Long entitatId, String usuariCodi) {
		List<AvisDto> avisos;

		if (RolHelper.isSuper(rol)) {
			// Només avisos globals
			avisos = conversioTipusHelper.convertirList(
					avisRepository.findActiveGlobal(),AvisDto.class);
		} else {
			// Avisos globals + de l'entitat
			avisos = conversioTipusHelper.convertirList(
					avisRepository.findActivePerEntitat(entitatId), AvisDto.class);
		}

        // Avisos calculats (expedients pendents de tancar i tasques amb data límit propera).
        // - El superusuari no tramita expedients ni tasques: no li són aplicables. Al canviar de rol,
        //   UsuariResourceController.postActualInfo torna a cridar aquest mètode amb el rol nou.
        // - Es calculen amb l'entitat rebuda per paràmetre (la de l'usuari destinatari) i no amb la del fil
        //   (ConfigHelper.getEntitat()): quan es crida des del push d'avisos (fil de @JmsListener, via
        //   getAvisosActiusPerUsuariCodi) no hi ha petició web i el fil no té entitat, de manera que aquests
        //   avisos desapareixien del bàner de tots els usuaris cada vegada que es creava o modificava un avís.
        if (!RolHelper.isSuper(rol) && entitatId != null) {
            String entitatCodi = entitatRepository.findById(entitatId).map(EntitatEntity::getCodi).orElse(null);
            if (entitatCodi != null) {
                AvisDto avisExpedientsAntics = getAvisExpedientsAntics(usuariCodi, entitatId, entitatCodi);
                if (avisExpedientsAntics != null) {
                    avisos.add(avisExpedientsAntics);
                }
                AvisDto avisTasquesDataLimit = getAvisTasquesDataLimitPropera(usuariCodi, entitatId, entitatCodi);
                if (avisTasquesDataLimit != null) {
                    avisos.add(avisTasquesDataLimit);
                }
            }
        }

		return AvisosActiusEvent.builder()
				.avisosUsuari(avisos)
				.avisosAdmin(obtenirAvisosAdmin())
				.build();
	}

	/**
	 * Resol el rol i l'entitat actuals de l'usuari a partir del seu codi i retorna els avisos filtrats.
	 * Pensat per ser cridat des d'un fil de @JmsListener (sense petició web ni caller autenticat),
	 * de manera que el controller no hagi de fer una crida EJB addicional a findUsuariAmbCodi.
	 */
    @Transactional(readOnly = true)
    public AvisosActiusEvent getAvisosActiusPerUsuariCodi(String usuariCodi) {
		UsuariEntity usuari = usuariRepository.findById(usuariCodi).orElse(null);
		if (usuari == null) {
			return null;
		}
		Long entitatId = usuari.getEntitatActual() != null ? usuari.getEntitatActual().getId() : null;
		return getAvisosActiusPerUsuari(usuari.getRolActual(), entitatId, usuariCodi);
	}

	/**
	 * Idioma dels títols dels avisos calculats: el de l'usuari destinatari (el mateix amb què el front mostra la
	 * interfície). Des del push d'avisos (fil de @JmsListener) no hi ha petició web i el locale del fil és el de la
	 * JVM: els títols sortien en castellà a usuaris amb la interfície en català (RIPEA_PERF, 16/12/2026).
	 * Sense idioma, null: MessageHelper fa servir el locale del context.
	 */
	private static Locale idiomaUsuari(UsuariEntity usuari) {
		return usuari.getIdioma() != null && !usuari.getIdioma().trim().isEmpty() ? new Locale(usuari.getIdioma()) : null;
	}

    private static final TascaEstatEnumDto[] ESTATS_TASCA_PENDENT = {
        TascaEstatEnumDto.PENDENT, TascaEstatEnumDto.INICIADA, TascaEstatEnumDto.AGAFADA
    };

    /**
     * Calcula (sense persistir) un avís de tipus Warning si l'usuari actual té tasques assignades
     * (com a responsable, observador o delegat) on la data límit de les quals s'acosta, segons el
     * mateix criteri que TascaHelper.shouldNotifyAboutDeadline (propietat TASCA_PREAVIS_DATA_LIMIT).
     */
    private AvisDto getAvisTasquesDataLimitPropera(String usuariCodi, Long entitatId, String entitatCodi) {
        if (usuariCodi == null || entitatId == null) {
            return null;
        }
        try {
            UsuariEntity usuari = usuariRepository.findById(usuariCodi).orElse(null);
            if (usuari == null) {
                return null;
            }

            List<ExpedientTascaEntity> tasquesAmbDataLimit = expedientTascaRepository.findTasquesAmbDataLimitProperaPerUsuari(
                usuari, ESTATS_TASCA_PENDENT, entitatId, new Date());

            if (tasquesAmbDataLimit == null || tasquesAmbDataLimit.isEmpty()) {
                return null;
            }

            int preavisDataLimitEnDies = getConfigAsIntPerEntitat(PropertyConfig.TASCA_PREAVIS_DATA_LIMIT, entitatCodi, 3);
            List<ExpedientTascaEntity> tasquesProperes = tasquesAmbDataLimit.stream()
                .filter(tasca -> shouldNotifyAboutDeadline(tasca.getDataLimit(), preavisDataLimitEnDies))
                .collect(Collectors.toList());

            if (tasquesProperes.isEmpty()) {
                return null;
            }

            List<GenericDto> expedientsDto = tasquesProperes.stream()
                .map(tasca -> {
                    GenericDto dto = new GenericDto();
                    dto.setId(tasca.getExpedient().getId());
                    String titol = tasca.getTitol() != null ? tasca.getTitol() : tasca.getMetaTasca().getNom();
                    dto.setTexte(titol + ": ");
                    dto.setCodi(tasca.getExpedient().getNomINumero());
                    return dto;
                }).collect(Collectors.toList());

            AvisDto avis = new AvisDto();
            avis.setAssumpte(messageHelper.getMessage("avis.tasques.datalimit.propera.assumpte", new Object[]{tasquesProperes.size()}, idiomaUsuari(usuari)));
            avis.setExpedients(expedientsDto);
            avis.setAvisNivell(AvisNivellEnumDto.WARNING);
            avis.setActiu(true);
            avis.setDataInici(new Date());
            avis.setId(-2L);
            return avis;
        } catch (Exception ex) {
            log.error("Error calculant l'avis de tasques amb data limit propera per l'usuari " + usuariCodi, ex);
            return null;
        }
    }

    private boolean shouldNotifyAboutDeadline(Date expedientTascaDataLimit, int preavisDataLimitEnDies) {
        try {
            if (expedientTascaDataLimit == null) {
                return false;
            }
            return new Date().after(new DateTime(expedientTascaDataLimit).minusDays(preavisDataLimitEnDies).toDate());
        } catch (Exception ex) {
            log.error("Error comprovant si cal notificar la data limit de la tasca", ex);
            return false;
        }
    }

    /**
     * Llegeix una propietat entera per a l'entitat indicada (òrgan → entitat → general), sense dependre de
     * l'entitat del fil (ConfigHelper.getEntitat()), que és buida quan es crida des del push d'avisos.
     * L'òrgan sí que es pren del fil: en una petició web és el de l'usuari actual i al fil del push és null,
     * de manera que s'aplica el valor de l'entitat o el general.
     */
    private int getConfigAsIntPerEntitat(String key, String entitatCodi, int defecte) {
        try {
            return Integer.parseInt(configHelper.getConfig(key, entitatCodi, configHelper.getOrganActualCodi()));
        } catch (Exception ex) {
            return defecte;
        }
    }
}
