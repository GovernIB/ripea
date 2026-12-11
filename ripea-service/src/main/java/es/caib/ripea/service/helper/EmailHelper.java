package es.caib.ripea.service.helper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.SendFailedException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.acls.model.Permission;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.persistence.entity.CarpetaEntity;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.DocumentNotificacioEntity;
import es.caib.ripea.persistence.entity.DocumentPortafirmesEntity;
import es.caib.ripea.persistence.entity.DocumentViaFirmaEntity;
import es.caib.ripea.persistence.entity.EmailPendentEnviarEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaContingutEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientPeticioEntity;
import es.caib.ripea.persistence.entity.ExpedientTascaEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.MetaExpedientComentariEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.MetaExpedientOrganGestorEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.RegistreEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.EmailPendentEnviarRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.MetaExpedientOrganGestorRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.plugin.usuari.DadesUsuari;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioEstatEnumDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.EventTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaProcesEstatDto;
import es.caib.ripea.service.intf.dto.ExpedientErrorTancamentDto;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.GenericDto;
import es.caib.ripea.service.intf.dto.PermisDto;
import es.caib.ripea.service.intf.dto.PrincipalTipusEnumDto;
import es.caib.ripea.service.intf.dto.TascaEstatEnumDto;
import es.caib.ripea.service.intf.dto.UsuariAnotacioDto;
import es.caib.ripea.service.intf.dto.VersioDocumentEnum;
import es.caib.ripea.service.intf.service.EventService;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.permission.ExtendedPermission;

@Component
public class EmailHelper {

	private static final String ROL_TOTHOM = "tothom";
	/** Els correus es redacten en català, independentment de l'idioma de l'usuari o del fil que els envia. */
	private static final Locale LOCALE_CORREU = new Locale("ca");

	@Autowired private CacheHelper cacheHelper;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private JavaMailSender mailSender;
	@Autowired private UsuariHelper usuariHelper;
	@Autowired private EmailPendentEnviarRepository emailPendentEnviarRepository;
	@Autowired private PermisosHelper permisosHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private OrganGestorRepository organGestorRepository;
	@Autowired private ExpedientPeticioRepository expedientPeticioRepository;
    @Autowired private OrganGestorHelper organGestorHelper;
    @Autowired private MetaExpedientOrganGestorRepository metaExpedientOrganGestorRepository;
    @Autowired private DocumentRepository documentRepository;
    @Autowired private UsuariRepository usuariRepository;
    @Autowired private DocumentHelper documentHelper;

    @Autowired private EventService eventService;
    @Autowired private MessageHelper messageHelper;

	/**
	 * Executa una tasca d'enviament de correu de forma aïllada: qualsevol error
	 * (resolució de destinataris, muntatge o enviament del missatge) es registra
	 * però mai es propaga. D'aquesta manera un problema amb el correu no impedeix
	 * que la resta d'operacions de la transacció que l'ha originat es completin.
	 */
	private void executeEmailTask(Runnable emailTask, String contextLog) {
		try {
			emailTask.run();
		} catch (Exception ex) {
			logger.error("No s'ha pogut completar l'enviament de correu (" + contextLog + ")", ex);
		}
	}

	public void contingutAgafatPerAltreUsusari(
			ContingutEntity contingut,
			UsuariEntity usuariOriginal,
			UsuariEntity usuariNou) {
		executeEmailTask(() -> {
			String tipus = "desconegut";
			if (contingut instanceof ExpedientEntity) {
				tipus = "expedient";
			} else if (contingut instanceof DocumentEntity) {
				tipus = "document";
			} else if (contingut instanceof CarpetaEntity) {
				tipus = "carpeta";
			}
			String subject = getPrefixRipea() + " Element de l'escriptori agafat per un altre usuari: (" + tipus + ") " + contingut.getNom();
			String text =
					"Informació de l'element de l'escriptori:\n" +
					"\tTipus: " + tipus + "\n" +
					"\tNom: " + contingut.getNom() + "\n\n" +
					"\tPersona que ho ha agafat: " + usuariNou.getNom() + "(" + usuariNou.getCodi() + ").";
			sendOrSaveEmail(
					usuariOriginal.getCodi(),
					subject,
					text,
					EventTipusEnumDto.AGAFAT_ALTRE_USUARI);
		}, "contingutAgafatPerAltreUsusari contingutId=" + contingut.getId());
	}

	public void contingutAlliberat(ExpedientEntity expedient, UsuariEntity usuariCreador, UsuariEntity usuariActual) {
		executeEmailTask(() -> {
			String tipus = "expedient";
			String subject = getPrefixRipea() + " Element de l'escriptori s'ha retornat per un usuari: (" + tipus + ") " + expedient.getNom();
			String text =
					"Informació de l'element de l'escriptori:\n" +
					"\tTipus: " + tipus + "\n" +
					"\tNom: " + expedient.getNom() + "\n\n" +
					"\tPersona que vos ho ha retornat: " + usuariActual.getNom() + "(" + usuariActual.getCodi() + ").";
			sendOrSaveEmail(
					usuariCreador.getCodi(),
					subject,
					text,
					EventTipusEnumDto.ALLIBERAT);
		}, "contingutAlliberat expedientId=" + expedient.getId());
	}

	public void execucioMassivaFinalitzada(ExecucioMassivaEntity em) {

		executeEmailTask(() -> {

			logger.debug("Enviant correu electrònic per a execució massiva finalitzada (execucioMassivaId=" + em.getId() + ")");

			boolean cancelada = ExecucioMassivaProcesEstatDto.CANCELADA.equals(em.getEstat());
			String nomTipus = messageHelper.getMessage("accio.massiva.tipus." + em.getTipus(), null, LOCALE_CORREU);
			String subject = getPrefixRipea() + (cancelada ? " Execucio massiva cancel·lada: " : " Execucio massiva finalitzada: ") + nomTipus;

			// Tipus d'element afectats (expedient, document, interessat...)
			String tipusElements = em.getContinguts().stream()
					.map(ExecucioMassivaContingutEntity::getElementTipus)
					.filter(Objects::nonNull)
					.distinct()
					.map(tipus -> messageHelper.getMessage(ElementTipusEnumDto.class.getName() + "." + tipus, null, LOCALE_CORREU))
					.collect(Collectors.joining(", "));

			String text =
					(cancelada ? "Execució massiva cancel·lada:\n" : "Execució massiva finalitzada:\n") +
					"\tTipus: " + nomTipus + (tipusElements.isEmpty() ? "" : " (" + tipusElements + ")") + "\n" +
					"\tData Inici: " + formatDataHora(em.getDataInici()) + "\n" +
					"\tData Fi: " + formatDataHora(em.getDataFi()) + "\n" +
					"\tContinguts: " + em.getContinguts().size() + "\n" +
					(cancelada ? "\tCancel·lada per: " + em.getCancelacioUsuari() + " (" + formatDataHora(em.getCancelacioData()) + ")\n" : "");

			sendOrSaveEmail(em.getCreatedBy().get(), subject, text, EventTipusEnumDto.EXEC_MASSIVA_FINALITZADA);

		}, "execucioMassivaFinalitzada execucioMassivaId=" + em.getId());
	}

	private static String formatDataHora(Date data) {
		return data != null ? new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(data) : "-";
	}


	public void canviEstatRevisioMetaExpedient(
			MetaExpedientEntity metaExpedientEntity,
			Long entitatId) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a canvi d'estat de revisio");


			List<String> emailsNoAgrupats = new ArrayList<>();
			List<String> emailsAgrupats = new ArrayList<>();
			List<DadesUsuari> dadesUsuarisRevisio = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_REVISIO);
			for (DadesUsuari dadesUsuari : dadesUsuarisRevisio) {
	            addDestinatari(
	                dadesUsuari.getCodi(),
	                emailsNoAgrupats,
	                emailsAgrupats,
	                EventTipusEnumDto.CANVI_ESTAT_REVISIO,
	                "Email canviEstatRevisioMetaExpedient. Permission: Rol IPA_REVISIO: " + ", user: " + dadesUsuari.getCodi());
			}

			List<DadesUsuari> dadesUsuarisAdmin = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ADMIN);
			for (DadesUsuari dadesUsuari : dadesUsuarisAdmin) {
	            addDestinatari(
	                dadesUsuari.getCodi(),
	                emailsNoAgrupats,
	                emailsAgrupats,
	                EventTipusEnumDto.CANVI_ESTAT_REVISIO,
	                "Email canviEstatRevisioMetaExpedient. Permission: Administració de entitat: " + entitatId + ", user: " + dadesUsuari.getCodi());
			}

			String subject = getPrefixRipea() + " Canvi d'estat de revisió de procediment";
			String comentari = "";
			if (metaExpedientEntity.getRevisioComentari() != null && !metaExpedientEntity.getRevisioComentari().isEmpty()) {
				comentari = "\tComentari: " + metaExpedientEntity.getRevisioComentari() + "\n";
			}
			String text =
					"Informació del procediment:\n" +
							"\tNom: " + metaExpedientEntity.getCodiSiaINom() + "\n" +
							"Estat de revisio: " + metaExpedientEntity.getRevisioEstat() + "\n" +
							"Data de revisió: " + Utils.convertDateToString(new Date(), "dd-MM-yyyy HH:mm:ss") + "\n" +
							comentari ;

			sendOrSaveEmail(
					emailsNoAgrupats,
					emailsAgrupats,
					subject,
					text,
					EventTipusEnumDto.CANVI_ESTAT_REVISIO);
		}, "canviEstatRevisioMetaExpedient metaExpedientId=" + metaExpedientEntity.getId());
	}



	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void comentariMetaExpedient(MetaExpedientComentariEntity metaExpComnt) {

		executeEmailTask(() -> {

			String comentari = metaExpComnt.getText();
			MetaExpedientEntity metaExpedientEntity = metaExpComnt.getMetaExpedient();
			Long entitatId = metaExpedientEntity.getEntitat().getId();
			List<String> emailsNoAgrupats = new ArrayList<>();
			List<String> emailsAgrupats = new ArrayList<>();
			List<DadesUsuari> dadesUsuarisRevisio = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_REVISIO);
			for (DadesUsuari dadesUsuari : dadesUsuarisRevisio) {
				addDestinatari(
						dadesUsuari.getCodi(),
						emailsNoAgrupats,
						emailsAgrupats,
						EventTipusEnumDto.MENCIO_COMENTARI,
						"Email comentariMetaExpedient. Permission: IPA_REVISIO, user: " + dadesUsuari.getCodi());
			}

			List<DadesUsuari> dadesUsuarisAdminEntitat = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ADMIN);
			for (DadesUsuari dadesUsuari : dadesUsuarisAdminEntitat) {
				boolean granted = permisosHelper.isGrantedAll(
						entitatId,
						EntitatEntity.class,
						new Permission[] { ExtendedPermission.ADMINISTRATION },
						dadesUsuari.getCodi());
				if (granted) {
					addDestinatari(
							dadesUsuari.getCodi(),
							emailsNoAgrupats,
							emailsAgrupats,
							EventTipusEnumDto.MENCIO_COMENTARI,
							"Email comentariMetaExpedient. Permission: Administració de entitat: " + entitatId + ", user: " + dadesUsuari.getCodi());
				}
			}

			OrganGestorEntity organGestor = metaExpedientEntity.getOrganGestor();
			if (organGestor == null) {
				List<OrganGestorEntity> organs = organGestorRepository.findByEntitat(metaExpedientEntity.getEntitat());
				List<DadesUsuari> dadesUsuarisAdminOrgan = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ORGAN_ADMIN);
				for (DadesUsuari dadesUsuari : dadesUsuarisAdminOrgan) {
					for (OrganGestorEntity organ : organs) {
						boolean granted = permisosHelper.isGrantedAll(
								organ.getId(),
								OrganGestorEntity.class,
								new Permission[] { ExtendedPermission.ADMINISTRATION, ExtendedPermission.ADM_COMU},
								dadesUsuari.getCodi());
						if (granted) {
							addDestinatari(
									dadesUsuari.getCodi(),
									emailsNoAgrupats,
									emailsAgrupats,
									EventTipusEnumDto.MENCIO_COMENTARI,
									"Email comentariMetaExpedient. Permission: Administració órgan comuns: " + organ.getId() + ", user: " + dadesUsuari.getCodi());
						}
					}
				}
			} else {
				List<DadesUsuari> dadesUsuarisAdminOrgan = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ORGAN_ADMIN);
				for (DadesUsuari dadesUsuari : dadesUsuarisAdminOrgan) {
					boolean granted = permisosHelper.isGrantedAll(
							organGestor.getId(),
							OrganGestorEntity.class,
							new Permission[] { ExtendedPermission.ADMINISTRATION },
							dadesUsuari.getCodi());
					if (granted) {
						addDestinatari(
								dadesUsuari.getCodi(),
								emailsNoAgrupats,
								emailsAgrupats,
								EventTipusEnumDto.MENCIO_COMENTARI,
								"Email comentariMetaExpedient. Permission: Administració órgan : " + organGestor.getId() + ", user: " + dadesUsuari.getCodi());
					}
				}
			}

			String subject = getPrefixRipea() + " Nou comentari en el procediment";
			String text =
					"Informació del procediment:\n" +
							"\tNom: " + metaExpedientEntity.getCodiSiaINom() + "\n" +
							"Comentari: \n\t" + comentari.replace("\n", "\n\t") + "\n" +
							"Usuari: " + metaExpComnt.getCreatedBy().get() + "\n" +
							"Data: " + Utils.convertDateToString(metaExpComnt.getCreatedDate().get(), "dd-MM-yyyy HH:mm:ss");

			sendOrSaveEmail(
					emailsNoAgrupats,
					emailsAgrupats,
					subject,
					text,
					EventTipusEnumDto.PROCEDIMENT_COMENTARI);

			metaExpComnt.updateEmailEnviat(true);
		}, "comentariMetaExpedient metaExpComntId=" + metaExpComnt.getId());
	}

	public boolean usuariJaDinsLlista(List<UsuariAnotacioDto> llista, String usuariCodi) {
		if (llista!=null && usuariCodi!=null) {
			for (UsuariAnotacioDto usuList: llista) {
				if (usuariCodi.equals(usuList.getCodi())) return true;
			}
		}
		return false;
	}

	public List<UsuariAnotacioDto> dadesUsuarisAfectatsAnotacio(Long expedientPeticioId) {
		ExpedientPeticioEntity expedientPeticio = expedientPeticioRepository.findById(expedientPeticioId).orElse(null);
		return dadesUsuarisAfectatsAnotacio(expedientPeticio);
	}

	public List<UsuariAnotacioDto> dadesUsuarisAfectatsAnotacio(ExpedientPeticioEntity expedientPeticio) {

		long t2 = System.currentTimeMillis();
		List<UsuariAnotacioDto> resultat = new ArrayList<UsuariAnotacioDto>();

		RegistreEntity registre = expedientPeticio.getRegistre();
		MetaExpedientEntity metaExpedient = expedientPeticio.getMetaExpedient();
		EntitatEntity entitat = registre.getEntitat();
		OrganGestorEntity organ = organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), registre.getDestiCodi());

		if (metaExpedient != null) {

			List<DadesUsuari> dadesUsuarisAdminEntitat = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ADMIN);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(IPA_ADMIN) (size=" + Utils.getSize(dadesUsuarisAdminEntitat) + ")");

			for (DadesUsuari dadesUsuari : dadesUsuarisAdminEntitat) {
				boolean granted = permisosHelper.isGrantedAll(
						entitat.getId(),
						EntitatEntity.class,
						new Permission[] { ExtendedPermission.ADMINISTRATION },
						dadesUsuari.getCodi());
				if (granted) {
					UsuariAnotacioDto aux = new UsuariAnotacioDto(dadesUsuari.getCodi(), UsuariAnotacioDto.TipoUsuario.ADMIN, null, metaExpedient.getId());
					if (!usuariJaDinsLlista(resultat, dadesUsuari.getCodi())) {
						resultat.add(aux);
					}
				}
			}

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(IPA_ADMIN) time:  " + (System.currentTimeMillis() - t2) + " ms");

			boolean isProcedimentNoComu = metaExpedient.getOrganGestor() != null;

			long t3 = System.currentTimeMillis();

			List<DadesUsuari> dadesUsuarisAdminOrgan = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ORGAN_ADMIN);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(IPA_ORGAN_ADMIN) (size=" + Utils.getSize(dadesUsuarisAdminOrgan) + ") isProcedimentNoComu=" + isProcedimentNoComu + " " + organ);

			for (DadesUsuari dadesUsuari : dadesUsuarisAdminOrgan) {
				if (isProcedimentNoComu) {

					List<Long> organPathIds = organGestorHelper.findParesIds(metaExpedient.getOrganGestor().getId(), true);
					for (Long orgId : organPathIds) {
						boolean granted = permisosHelper.isGrantedAll(
								orgId,
								OrganGestorEntity.class,
								new Permission[] { ExtendedPermission.ADMINISTRATION },
								dadesUsuari.getCodi());
						if (granted) {
							UsuariAnotacioDto aux = new UsuariAnotacioDto(dadesUsuari.getCodi(), UsuariAnotacioDto.TipoUsuario.ADM_ORG, orgId, metaExpedient.getId());
							if (!usuariJaDinsLlista(resultat, dadesUsuari.getCodi())) {
								resultat.add(aux);
							}
						}
					}

				} else {
					if (organ != null) {
						List<Long> organPathIds = organGestorHelper.findParesIds(organ.getId(), true);
						for (Long orgId : organPathIds) {
							boolean granted = permisosHelper.isGrantedAll(
									orgId,
									OrganGestorEntity.class,
									new Permission[] { ExtendedPermission.ADMINISTRATION, ExtendedPermission.ADM_COMU },
									dadesUsuari.getCodi());
							if (granted) {
								UsuariAnotacioDto aux = new UsuariAnotacioDto(dadesUsuari.getCodi(), UsuariAnotacioDto.TipoUsuario.ADM_ORG_COMUN, orgId, metaExpedient.getId());
								if (!usuariJaDinsLlista(resultat, dadesUsuari.getCodi())) {
									resultat.add(aux);
								}
							}
						}
					}
				}
			}

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(IPA_ORGAN_ADMIN) time:  " + (System.currentTimeMillis() - t3) + " ms");

			long t4 = System.currentTimeMillis();

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(tothom) isProcedimentNoComu=" + isProcedimentNoComu + " " + organ);

			List<Long> objectesAclIds = new ArrayList<Long>();
			Set<PermisDto> usuarisUnaCondicio = new HashSet<PermisDto>();
			Set<PermisDto> usuarisDobleCondicio = new HashSet<PermisDto>();
			Set<PermisDto> usuarisAmbPermis = new HashSet<PermisDto>();

			// 1. Permission on procediment of anotacion (procediments no comuns)
			objectesAclIds.add(metaExpedient.getId());

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio()) {
				logger.info("1. Permission on procediment of anotacion (procediments no comuns): " + objectesAclIds);
			}

			if (isProcedimentNoComu) {
				// 2. Permission on organ of procediment of anotacio (procediments no comuns)
				List<Long> organPathIds = organGestorHelper.findParesIds(metaExpedient.getOrganGestor().getId(), true);

				objectesAclIds.addAll(organPathIds);

				if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio()) {
					logger.info("2. Permission on organ of procediment of anotacio (procediments no comuns): " + organPathIds);
				}
			} else {
				// 3. Permission on pair organ-procediment of anotacio (procediments comuns)
				List<Long> organPathIds = organGestorHelper.findParesIds(organ.getId(), true);

				for (Long orgId : organPathIds) {
					MetaExpedientOrganGestorEntity metaExpedientOrganGestor = metaExpedientOrganGestorRepository.findByMetaExpedientIdAndOrganGestorId(metaExpedient.getId(), orgId);
					if (metaExpedientOrganGestor != null)
						objectesAclIds.add(metaExpedientOrganGestor.getId());
				}

				if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio()) {
					logger.info("3. Permission on pair organ-procediment of anotacio (procediments comuns): " + organPathIds);
				}

				// 4. Permission on organ per procediments comuns (procediments comuns)
				usuarisDobleCondicio = permisosHelper.findPermisosObjectes(
						organPathIds,
						new Permission[] { ExtendedPermission.CREATE, ExtendedPermission.WRITE },
						new Permission[] { ExtendedPermission.COMU});

				if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio() && usuarisDobleCondicio != null && ! usuarisDobleCondicio.isEmpty()) {
					logger.info("4. Permission on organ per procediments comuns (procediments comuns): " + usuarisDobleCondicio.size());
				}

				usuarisAmbPermis.addAll(usuarisDobleCondicio);
			}

			// Usuaris amb permís sobre procediment o òrgan del procediment
			usuarisUnaCondicio = permisosHelper.findPermisosObjectes(
					objectesAclIds,
					new Permission[] { ExtendedPermission.CREATE, ExtendedPermission.WRITE },
					null);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("dadesUsuariFindAmbGrup(tothom) time:  " + (System.currentTimeMillis() - t4) + " ms");

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio() && usuarisUnaCondicio != null && ! usuarisUnaCondicio.isEmpty()) {
				logger.info("Usuaris amb permís sobre procediment o òrgan del procediment (objectesAclIds): " + objectesAclIds);
				logger.info("Usuaris amb permís sobre procediment o òrgan del procediment (usuarisUnaCondicio): " + usuarisUnaCondicio.size());
			}

			usuarisAmbPermis.addAll(usuarisUnaCondicio);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio() && usuarisAmbPermis != null && ! usuarisAmbPermis.isEmpty()) {
				logger.info("Usuaris amb permís sobre procediment o òrgan del procediment (usuarisAmbPermis): " + usuarisAmbPermis.size());
			}

			if(metaExpedient.isGestioAmbGrupsActiva() && expedientPeticio.getGrup()!=null) {
				//Amb permis de lectura sobre el grup es suficient.
				List<PermisDto> usuarisPermisGrup = permisosHelper.findPermisos(expedientPeticio.getGrup().getId(), GrupEntity.class);
				usuarisAmbPermis.addAll(usuarisPermisGrup);
			}

			for (String usuariCodi : codisUsuarisAmbPermis(usuarisAmbPermis)) {
				UsuariAnotacioDto aux = new UsuariAnotacioDto(usuariCodi, UsuariAnotacioDto.TipoUsuario.ADM_ORG_COMUN, null, metaExpedient.getId());
				if (!usuariJaDinsLlista(resultat, usuariCodi)) {
					resultat.add(aux);
				}
			}
		}

		return resultat;
	}

	/**
	 * Codis dels usuaris que tenen algun dels permisos indicats. Els permisos atorgats a un rol s'expandeixen
	 * amb els usuaris del rol (plugin de dades d'usuari): el SID d'un rol no és cap codi d'usuari i, sense
	 * expandir-lo, aquests usuaris no rebrien l'avís.
	 *
	 * El rol tothom no s'expandeix: un permís a tothom no identifica cap persona destinatària i suposaria
	 * avisar tots els usuaris de l'aplicació.
	 */
	Set<String> codisUsuarisAmbPermis(Collection<PermisDto> permisos) {
		Set<String> codis = new LinkedHashSet<>();
		Set<String> rols = new LinkedHashSet<>();
		for (PermisDto permis : permisos) {
			if (permis.getPrincipalNom() == null) {
				continue;
			}
			if (PrincipalTipusEnumDto.ROL.equals(permis.getPrincipalTipus())) {
				rols.add(permis.getPrincipalNom());
			} else {
				codis.add(permis.getPrincipalNom());
			}
		}
		for (String rol : rols) {
			if (ROL_TOTHOM.equalsIgnoreCase(rol)) {
				if (cacheHelper.mostrarLogsEmail()) {
					logger.info("Email nova anotació. No s'expandeix el permís atorgat al rol " + rol);
				}
				continue;
			}
			try {
				List<DadesUsuari> usuarisRol = pluginHelper.dadesUsuariFindAmbGrup(rol);
				if (usuarisRol != null) {
					for (DadesUsuari dadesUsuari : usuarisRol) {
						if (dadesUsuari != null && dadesUsuari.getCodi() != null) {
							codis.add(dadesUsuari.getCodi());
						}
					}
				}
				if (cacheHelper.mostrarLogsEmail()) {
					logger.info("Email nova anotació. Permís atorgat al rol " + rol + ": " + Utils.getSize(usuarisRol) + " usuaris");
				}
			} catch (Exception ex) {
				// Un error en consultar un rol no ha d'impedir avisar la resta de destinataris
				logger.error("No s'han pogut obtenir els usuaris del rol " + rol + " per avisar d'una nova anotació", ex);
			}
		}
		return codis;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void novaAnotacioPendent(Long expedientPeticioId) {
		executeEmailTask(() -> {
			long t1 = System.currentTimeMillis();
			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("novaAnotacioPendent start (id=" + expedientPeticioId + ")");

			//Usuaris per enviar mail
			List<String> emailsNoAgrupats = new ArrayList<>();
			List<String> emailsAgrupats = new ArrayList<>();

			ExpedientPeticioEntity expedientPeticio = expedientPeticioRepository.findById(expedientPeticioId).orElse(null);
			RegistreEntity registre = expedientPeticio.getRegistre();
			MetaExpedientEntity metaExpedient = expedientPeticio.getMetaExpedient();
			EntitatEntity entitat = registre.getEntitat();
			OrganGestorEntity organ = organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), registre.getDestiCodi());

			List<UsuariAnotacioDto> dadesUsuarisAfectatsAnotacio = dadesUsuarisAfectatsAnotacio(expedientPeticioId);

			for (UsuariAnotacioDto userAnotacio: dadesUsuarisAfectatsAnotacio) {
				String logMsg = "Email nova anotació. ";
				switch (userAnotacio.getTipusUsuari()) {
				case ADMIN:
					logMsg = logMsg + "Permission: Administració de entitat: " + entitat.getId() + ", user: " + userAnotacio.getCodi();
					break;
				case ADM_ORG:
					logMsg = logMsg + "Permission: Administració de òrgan (no comuns): " + userAnotacio.getOrganId() + ", user: " + userAnotacio.getCodi();
					break;
				case ADM_ORG_COMUN:
					logMsg = logMsg + "Permission: Administració de òrgan (comuns): " + userAnotacio.getOrganId() + ", user: " + userAnotacio.getCodi();
					break;
				default:
					logMsg = logMsg + "Permission on objects ACL metaExp: " + userAnotacio.getMetaExpedientId() + ", user: " + userAnotacio.getCodi();
					break;
				}
				addDestinatari(userAnotacio.getCodi(), emailsNoAgrupats, emailsAgrupats, EventTipusEnumDto.NOVA_ANOTACIO, logMsg);
			}

			String subject = getPrefixRipea() + " Nova anotació pendent";
			String text =
					"Informació d'anotació:\n" +
							"\tNúmero: " + registre.getIdentificador() + "\n" +
							"\tExtracte: " + registre.getExtracte() + "\n";

			if (organ != null) {
				text += "\tDestinació: " + organ.getCodiINom() + "\n";
			}
			if (metaExpedient != null) {
				text += "\tProcediment: " + metaExpedient.getCodiSiaINom() + "\n";
			}

			eventService.notifyAnotacionsPendents(dadesUsuarisAfectatsAnotacio);

			sendOrSaveEmail(
					emailsNoAgrupats,
					emailsAgrupats,
					subject,
					text,
					EventTipusEnumDto.NOVA_ANOTACIO);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("novaAnotacioPendent end (id=" + expedientPeticioId + "):  " + (System.currentTimeMillis() - t1) + " ms");
		}, "novaAnotacioPendent expedientPeticioId=" + expedientPeticioId);
	}

	public void canviEstatRevisioMetaExpedientEnviarAAdminOrganCreador(MetaExpedientEntity metaExpedientEntity, Long entitatId) {
		executeEmailTask(() -> {
			UsuariEntity organAdminCreador = usuariRepository.findById(metaExpedientEntity.getCreatedBy().get()).get();

	        List<String> emailsNoAgrupats = new ArrayList<>();
	        List<String> emailsAgrupats = new ArrayList<>();

	        addDestinatari(
	                organAdminCreador.getCodi(),
	                emailsNoAgrupats,
	                emailsAgrupats,
	                EventTipusEnumDto.CANVI_ESTAT_REVISIO,
	                "Email canviEstatRevisioMetaExpedientEnviarAAdminOrganCreador. Permission: creador del metaexpedient," + metaExpedientEntity.getCodi() + ", user: " + organAdminCreador.getCodi());

	        String subject = getPrefixRipea() + " Canvi d'estat de revisió de procediment";
	        String comentari = "";
	        if (metaExpedientEntity.getRevisioComentari() != null && !metaExpedientEntity.getRevisioComentari().isEmpty()) {
	            comentari = "\tComentari: " + metaExpedientEntity.getRevisioComentari() + "\n";
	        }
	        String text =
	                "Informació del procediment:\n" +
	                        "\tProcediment: " + metaExpedientEntity.getCodiSiaINom() + "\n" +
	                        "Estat de revisió: " + metaExpedientEntity.getRevisioEstat() + "\n" +
	                        "Data de revisió: " + Utils.convertDateToString(new Date(), "dd-MM-yyyy HH:mm:ss") + "\n" +
	                        comentari;

	        sendOrSaveEmail(
	                emailsNoAgrupats,
	                emailsAgrupats,
	                subject,
	                text,
	                EventTipusEnumDto.CANVI_ESTAT_REVISIO);
		}, "canviEstatRevisioMetaExpedientEnviarAAdminOrganCreador metaExpedientId=" + metaExpedientEntity.getId());
	}

	public void canviEstatDocumentPortafirmes(
			DocumentPortafirmesEntity documentPortafirmes) {
		executeEmailTask(() -> {
			DocumentEntity document = documentPortafirmes.getDocument();
			UsuariEntity organAdminCreador = usuariRepository.findById(documentPortafirmes.getCreatedBy().get()).get();
			String enviamentCreatedByCodi = organAdminCreador.getCodi();
			ExpedientEntity expedient = document.getExpedient();

			String subject = getPrefixRipea() + " Canvi d'estat de document enviat a portafirmes";
			String estat = (documentPortafirmes.getEstat() == DocumentEnviamentEstatEnumDto.PROCESSAT) ? "FIRMAT" : documentPortafirmes.getEstat().toString();
			String rebutjMotiu = "";
			String responsableRebuig = "";
			boolean isFirmaParcial = documentPortafirmes.getFirmaParcial() != null && documentPortafirmes.getFirmaParcial();
			if (documentPortafirmes.getEstat() == DocumentEnviamentEstatEnumDto.REBUTJAT) {
				rebutjMotiu = "\tMotiu: " + documentPortafirmes.getMotiuRebuig() + "\n";
				if (documentPortafirmes.getName() != null)
					responsableRebuig = "\tResponsable del rebuig: " + documentPortafirmes.getName() + " (" + documentPortafirmes.getAdministrationId() + ")" + "\n\n";
				else
					responsableRebuig = "\tResponsable del rebuig: " + documentPortafirmes.getAdministrationId() + "\n\n";
			}
			String text =
					"Informació del document:\n" +
							"\tExpedient nom: " + expedient.getNom() + "\n" +
							"\tExpedient núm.: " + expedient.getNumero() + "\n" +
							"\tDocument nom: " + document.getNom() + "\n" +
							"\tDocument tipus.: " + document.getMetaDocument().getNom() + "\n" +
							"\tDocument fitxer: " + document.getFitxerNom() + "\n\n" +
							(isFirmaParcial ? "\tFirma parcial: Sí" : "" ) + "\n" +
							"Estat del document:" + estat + "\n" +
							rebutjMotiu +
							responsableRebuig +
							getEnllacExpedient(expedient.getId());


			Set<DadesUsuari> responsables = getGestors(
					false,
					false,
					expedient,
					enviamentCreatedByCodi,
					null,
					null);

			sendOrSaveEmail(
					responsables,
					subject,
					text,
					EventTipusEnumDto.CANVI_ESTAT_PORTAFIRMES);

		}, "canviEstatDocumentPortafirmes documentPortafirmesId=" + documentPortafirmes.getId());
	}

	public void firmaParcialDocumentPortafirmes(DocumentPortafirmesEntity documentPortafirmes) {

		executeEmailTask(() -> {

			logger.debug("Enviant correu electrònic avís firma parcial de document al portafirmes (" +
				"documentPortafirmesId=" + documentPortafirmes.getId() + ")");

			DocumentEntity document = documentPortafirmes.getDocument();
			String enviamentCreatedByCodi = documentPortafirmes.getCreatedBy().get();
			ExpedientEntity expedient = document.getExpedient();

			String subject = getPrefixRipea() + " Firma parcial de document enviat a portafirmes";
			String estat = (documentPortafirmes.getEstat() == DocumentEnviamentEstatEnumDto.PROCESSAT) ? "FIRMAT" : documentPortafirmes.getEstat().toString();
			String text =
					"Informació del document:\n" +
							"\tExpedient nom: " + expedient.getNom() + "\n" +
							"\tExpedient núm.: " + expedient.getNumero() + "\n" +
							"\tDocument nom: " + document.getNom() + "\n" +
							"\tDocument tipus.: " + document.getMetaDocument().getNom() + "\n" +
							"\tDocument fitxer: " + document.getFitxerNom() + "\n\n" +
							"Estat del document:" + estat + "\n" +
							getEnllacExpedient(expedient.getId());

			Set<DadesUsuari> responsables = getGestors(
					false,
					false,
					expedient,
					enviamentCreatedByCodi,
					null,
					null);

			sendOrSaveEmail(responsables, subject, text, EventTipusEnumDto.FIRMA_PARCIAL_PORTAFIB);

//			for (DadesUsuari dadesUsuari : responsables) {
//				if (dadesUsuari != null) {
//					String to = dadesUsuari.getEmail();
//					if (Utils.isNotEmpty(to)) {
//						SimpleMailMessage missatge = new SimpleMailMessage();
//						missatge.setFrom(getRemitent());
//						missatge.setTo(to);
//						missatge.setSubject(subject);
//						missatge.setText(text);
//						mailSender.send(missatge);
//					}
//				}
//			}

		}, "firmaParcialDocumentPortafirmes documentPortafirmesId=" + documentPortafirmes.getId());
	}

	public void canviEstatDocumentViaFirma(DocumentViaFirmaEntity documentViaFirma) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a canvi d'estat de document a ViaFirma (documentViaFirma=" + documentViaFirma.getId() + ")");

			DocumentEntity document = documentViaFirma.getDocument();
			String enviamentCreatedByCodi = documentViaFirma.getCreatedBy().get();
			ExpedientEntity expedient = document.getExpedient();
			String subject = getPrefixRipea() + " Canvi d'estat de document enviat a ViaFirma";
			String estat = (documentViaFirma.getEstat() == DocumentEnviamentEstatEnumDto.PROCESSAT) ? "FIRMAT" : documentViaFirma.getEstat().toString();

			String text =
					"Informació del document:\n" +
							"\tExpedient nom: " + expedient.getNom() + "\n" +
							"\tExpedient núm.: " + expedient.getNumero() + "\n" +
							"\tDocument nom: " + document.getNom() + "\n" +
							"\tDocument tipus.: " + document.getMetaDocument().getNom() + "\n" +
							"\tDocument fitxer: " + document.getFitxerNom() + "\n\n" +
							"Estat del document:" + estat + "\n" +
							getEnllacExpedient(expedient.getId());


			Set<DadesUsuari> responsables = getGestors(
					false,
					false,
					expedient,
					enviamentCreatedByCodi,
					null,
					null);

			sendOrSaveEmail(responsables, subject, text, EventTipusEnumDto.CANVI_ESTAT_VIAFIRMA);
		}, "canviEstatDocumentViaFirma documentViaFirmaId=" + documentViaFirma.getId());
	}

	public void canviEstatNotificacio(DocumentNotificacioEntity documentNotificacio, DocumentNotificacioEstatEnumDto estatAnterior) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a canvi d'estat de notificació (documentNotificacioId=" + documentNotificacio.getId() + ")");

			DocumentEntity document = documentNotificacio.getDocument();
			String notificacioCreatedByCodi = documentNotificacio.getCreatedBy().get();
			ExpedientEntity expedient = document.getExpedient();

			String subject = getPrefixRipea() + " Canvi d'estat de notificació";
			String estat = documentNotificacio.getNotificacioEstat() != null ? documentNotificacio.getNotificacioEstat().toString() : "";
			String text =
					"Informació del document:\n" +
					"\tExpedient nom: " + expedient.getNom() + "\n" +
					"\tExpedient núm.: " + expedient.getNumero() + "\n" +
					"\tDocument nom: " + document.getNom() + "\n" +
					(document.getMetaDocument() != null ? "\tDocument tipus.: " + document.getMetaDocument().getNom() : "" ) + "\n" +
					"\tDocument fitxer: " + document.getFitxerNom() + "\n\n" +
					"Estat anterior:" + (estatAnterior !=null ? estatAnterior.toString() : "") + "\n" +
					"Estat actual:" + estat + "\n" +
					getEnllacExpedient(expedient.getId());

			Set<DadesUsuari> responsables = getGestors(
					false,
					false,
					expedient,
					notificacioCreatedByCodi,
					null,
					null);

			sendOrSaveEmail(responsables, subject, text, EventTipusEnumDto.CANVI_ESTAT_NOTIFICACIO);
		}, "canviEstatNotificacio documentNotificacioId=" + documentNotificacio.getId());
	}

	public void enviarEmailCanviarEstatTasca(
			ExpedientTascaEntity expedientTascaEntity,
			TascaEstatEnumDto estatAnterior) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a canvis de tasca (" +
				"tascaId=" + expedientTascaEntity.getId() + ")");

			enviarEmailCanviarEstatTasca(
					expedientTascaEntity,
					estatAnterior,
					getGestors(
							true,
							estatAnterior == null,
							expedientTascaEntity.getExpedient(),
							expedientTascaEntity.getCreatedBy().get(),
							expedientTascaEntity.getResponsables(),
							null));
		}, "enviarEmailCanviarEstatTasca tascaId=" + expedientTascaEntity.getId());
	}

	public void enviarEmailReasignarResponsableTasca(
			ExpedientTascaEntity expedientTascaEntity) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a reassignar responsable de tasca (" +
					"tascaId=" + expedientTascaEntity.getId() + ")");

			enviarEmailReasignarResponsableTasca(
					expedientTascaEntity,
					getGestors(
							true,
							false,
							expedientTascaEntity.getExpedient(),
							expedientTascaEntity.getCreatedBy().get(),
							expedientTascaEntity.getResponsables(),
							null));
		}, "enviarEmailReasignarResponsableTasca tascaId=" + expedientTascaEntity.getId());
	}

	public void enviarEmailDelegarTasca(
			ExpedientTascaEntity expedientTascaEntity) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic per a delegar de tasca (" +
					"tascaId=" + expedientTascaEntity.getId() + "," +
					"delegatCodi=" + expedientTascaEntity.getDelegat().getCodi() + ")");

			enviarEmailDelegarTasca(
					expedientTascaEntity,
					getGestors(
							true,
							false,
							expedientTascaEntity.getExpedient(),
							expedientTascaEntity.getCreatedBy().get(),
							expedientTascaEntity.getResponsables(),
							expedientTascaEntity.getDelegat()));
		}, "enviarEmailDelegarTasca tascaId=" + expedientTascaEntity.getId());
	}

	public void enviarEmailCancelarDelegacioTasca(
			ExpedientTascaEntity expedientTascaEntity,
			UsuariEntity delegat,
			String comentari) {
		executeEmailTask(() -> {
			logger.debug("Enviant correu electrònic cancel·lació delegació tasca (" +
					"tascaId=" + expedientTascaEntity.getId() + "," +
					(comentari != null ? "comentari=" + comentari + "," : "") +
					"delegatCodi=" + delegat.getCodi() + ")");

			enviarEmailCancelarDelegacioTasca(
					expedientTascaEntity,
					getGestors(
							true,
							false,
							expedientTascaEntity.getExpedient(),
							expedientTascaEntity.getCreatedBy().get(),
							expedientTascaEntity.getResponsables(),
							delegat),
					comentari);
		}, "enviarEmailCancelarDelegacioTasca tascaId=" + expedientTascaEntity.getId());
	}

	public void enviarEmailModificacioDataLimitTasca(ExpedientTascaEntity expedientTascaEntity) {

		executeEmailTask(() -> {

			logger.debug("Enviant correu electrònic per a reassignar responsable de tasca (" +
					"tascaId=" + expedientTascaEntity.getId() + ")");

			Set<DadesUsuari> responsables = getGestors(
					true,
					false,
					expedientTascaEntity.getExpedient(),
					expedientTascaEntity.getCreatedBy().get(),
					expedientTascaEntity.getResponsables(),
					null);

			enviarEmailModificacioDataLimitTasca(expedientTascaEntity, responsables);

		}, "enviarEmailModificacioDataLimitTasca tascaId=" + expedientTascaEntity.getId());
	}

	public void sendEmailAvisMencionatComentari(UsuariEntity usuariActual, GenericDto contingut, String comentari) {

		executeEmailTask(() -> {

			logger.debug("Enviament email comentari al usuari mencionat.");

			String[] textArr = comentari.split(" ");
			List<String> emailsNoAgrupats = new ArrayList<>();
			List<String> emailsAgrupats = new ArrayList<>();

			for (String paraula: textArr) {

				if (paraula.startsWith("@")) {
					String codiUsuari = paraula.substring(paraula.indexOf("@") + 1, paraula.length());
					addDestinatari(codiUsuari, emailsNoAgrupats, emailsAgrupats, EventTipusEnumDto.MENCIO_COMENTARI, null);
				}
			}

			String subject = getPrefixRipea() + " Mencionat al comentari "+contingut.getCodi()+" [" + contingut.getTexte() + "]";
			String cuerpo  = "L'usuari " + usuariActual.getNom() + "(" + usuariActual.getCodi() + ") t'ha mencionat al comentari "+contingut.getCodi()+" [" + contingut.getTexte() + "]: \n\n" +
					"Comentari: " + comentari + "\n";

			sendOrSaveEmail(emailsNoAgrupats, emailsAgrupats, subject, cuerpo, EventTipusEnumDto.MENCIO_COMENTARI);

		}, "sendEmailAvisMencionatComentari expedientId=" + (contingut != null ? contingut.getId() : null));
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void avisarAdministradorsErrorTancament(List<ExpedientErrorTancamentDto> errors) {
	    executeEmailTask(() -> {
	        String subject = getPrefixRipea() + " Errors tancant expedients a l'arxiu digital";

	        StringBuilder text = new StringBuilder();
	        text.append("S'han produït errors en el tancament dels següents expedients:\n\n");
	        for (ExpedientErrorTancamentDto e : errors) {
	            text.append(String.format("- Expedient %s (id=%d): %s\n",
	                    e.getNumero(), e.getId(), e.getMissatgeError()));
	        }
	        text.append("\nS'ha programat una nova data de tancament per aquests expedients.\n\n");
	        text.append("Data: ").append(Utils.convertDateToString(new Date(), "dd-MM-yyyy HH:mm:ss")).append("\n");
	        text.append("Revisau el log del sistema per més detalls.");

	        List<String> emailsNoAgrupats = new ArrayList<>();
	        List<String> emailsAgrupats = new ArrayList<>();
	        List<DadesUsuari> admins = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ADMIN);
	        for (DadesUsuari admin : admins) {
	            addDestinatari(
	                    admin.getCodi(),
	                    emailsNoAgrupats,
	                    emailsAgrupats,
	                    EventTipusEnumDto.AVIS_ERROR_TANCAMENT_ARXIU,
	                    "Email avisarAdministradorsErrorTancament. Permission: IPA_ADMIN, user: " + admin.getCodi());
	        }

	        if (emailsNoAgrupats.isEmpty() && emailsAgrupats.isEmpty()) {
	            logger.warn("No s'ha trobat cap administrador (IPA_ADMIN) amb correu per enviar l'avís d'errors de tancament.");
	        } else {
	            logger.info("S'ha programat l'enviament d'un avís d'error de tancament a administradors ({} expedients amb error).", errors.size());
	        }

	        sendOrSaveEmail(
	                emailsNoAgrupats,
	                emailsAgrupats,
	                subject,
	                text.toString(),
	                EventTipusEnumDto.AVIS_ERROR_TANCAMENT_ARXIU);
	    }, "avisarAdministradorsErrorTancament errors=" + (errors != null ? errors.size() : 0));
	}

	/**
	 * Envia l'informe del procés en segon pla de justificants de registre (InformeJustificantsRegistreHelper) als
	 * administradors de l'entitat: usuaris amb el rol IPA_ADMIN i permís d'administració sobre l'entitat.
	 *
	 * S'envia a l'instant i en còpia oculta, sense tenir en compte les preferències de correu dels usuaris ni la cua de
	 * correus agrupats, que no admet adjunts. A diferència de la resta d'avisos, un error en enviar-lo es propaga: qui
	 * el crida conserva l'informe per tornar-lo a enviar.
	 *
	 * @param adjunt contingut del fitxer adjunt, o null per no adjuntar-ne cap.
	 * @return el nombre de destinataris; 0 si l'entitat no té cap administrador amb correu i no s'ha enviat res.
	 * @throws MessagingException si no s'ha pogut muntar el missatge.
	 */
	public int enviarInformeJustificantsRegistre(
			Long entitatId,
			String assumpte,
			String text,
			String nomAdjunt,
			byte[] adjunt) throws MessagingException {
		List<String> emails = new ArrayList<>();
		List<String> emailsAgrupats = new ArrayList<>();
		List<DadesUsuari> admins = pluginHelper.dadesUsuariFindAmbGrup(BaseConfig.ROLE_ADMIN);
		if (admins != null) {
			for (DadesUsuari admin : admins) {
				boolean granted = permisosHelper.isGrantedAll(
						entitatId,
						EntitatEntity.class,
						new Permission[] { ExtendedPermission.ADMINISTRATION },
						admin.getCodi());
				if (granted) {
					addDestinatari(
							admin.getCodi(),
							emails,
							emailsAgrupats,
							EventTipusEnumDto.INFORME_JUSTIFICANTS_REGISTRE,
							"Email informe justificants de registre. Permission: Administració de entitat: " + entitatId + ", user: " + admin.getCodi());
				}
			}
		}
		// L'esdeveniment és immediat: addDestinatari no n'hauria de deixar cap als agrupats
		emails.addAll(emailsAgrupats);
		List<String> destinataris = normalitzarAdreces(emails, new ArrayList<>());
		if (destinataris.isEmpty()) {
			return 0;
		}
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
		helper.setFrom(getRemitent());
		helper.setBcc(destinataris.toArray(new String[0]));
		helper.setSubject(getPrefixRipea() + " " + assumpte);
		helper.setText(text);
		if (adjunt != null) {
			helper.addAttachment(nomAdjunt, new ByteArrayResource(adjunt));
		}
		return enviarBcc(message, "informe de justificants de registre de l'entitat " + entitatId).size();
	}

	/**
	 * Envia un correu amb els destinataris en BCC. Si el servidor de correu rebutja alguna adreça (p.ex. "550 5.1.1
	 * User unknown"), JavaMail no envia el missatge a ningú: es torna a enviar una sola vegada a les adreces que el
	 * servidor no ha rebutjat, perquè un destinatari amb una adreça inexistent no deixi sense correu la resta.
	 *
	 * Si el servidor accepta l'adreça i el correu rebota després, el rebot arriba al remitent i no es detecta aquí.
	 *
	 * @param message missatge amb els destinataris en BCC (sense TO ni CC).
	 * @param descripcio descripció del correu per al log.
	 * @return les adreces a les quals s'ha enviat el correu.
	 * @throws MailSendException si no s'ha pogut enviar a cap adreça, o si falla el segon enviament.
	 */
	List<String> enviarBcc(MimeMessage message, String descripcio) throws MessagingException {
		try {
			mailSender.send(message);
			List<String> enviades = adrecesText(message.getRecipients(Message.RecipientType.BCC));
			logger.info("Correu enviat (" + descripcio + ") a " + enviades.size() + " destinataris: " + enviades);
			return enviades;
		} catch (MailSendException ex) {
			SendFailedException sendFailed = getSendFailedException(ex);
			if (sendFailed == null) {
				throw ex;
			}
			List<String> rebutjades = adrecesText(sendFailed.getInvalidAddresses());
			List<String> enviades = adrecesText(sendFailed.getValidSentAddresses());
			Address[] pendents = sendFailed.getValidUnsentAddresses();
			if (pendents == null || pendents.length == 0) {
				if (enviades.isEmpty()) {
					throw ex;
				}
				// El servidor ja l'ha enviat a les adreces vàlides (enviament parcial activat a la sessió de correu)
				logger.warn("Correu enviat (" + descripcio + ") a " + enviades.size() + " destinataris: " + enviades
						+ ". Adreces rebutjades pel servidor de correu: " + rebutjades);
				return enviades;
			}
			logger.warn("El servidor de correu ha rebutjat les adreces " + rebutjades + " (" + descripcio
					+ "): no s'ha enviat a ningú i es torna a enviar a la resta de destinataris");
			message.setRecipients(Message.RecipientType.BCC, pendents);
			mailSender.send(message);
			enviades.addAll(adrecesText(pendents));
			logger.info("Correu enviat (" + descripcio + ") a " + enviades.size() + " destinataris: " + enviades
					+ ". Adreces rebutjades pel servidor de correu: " + rebutjades);
			return enviades;
		}
	}

	/** Excepció de JavaMail amb les adreces rebutjades, acceptades i no enviades, si n'hi ha. */
	private static SendFailedException getSendFailedException(MailSendException ex) {
		for (Exception failed : ex.getFailedMessages().values()) {
			if (failed instanceof SendFailedException) {
				return (SendFailedException) failed;
			}
		}
		return null;
	}

	private static List<String> adrecesText(Address[] adreces) {
		List<String> text = new ArrayList<>();
		if (adreces != null) {
			for (Address adreca : adreces) {
				text.add(adreca instanceof InternetAddress ? ((InternetAddress) adreca).getAddress() : adreca.toString());
			}
		}
		return text;
	}

	/** Separadors entre adreces quan un camp de correu en conté més d'una. */
	private static final Pattern SEPARADOR_ADRECES = Pattern.compile("[;,]");
	/**
	 * Format d'una adreça: nom@domini.xxx. La part local admet els caràcters de l'RFC 5322 (com la validació de l'email
	 * alternatiu de l'usuari); el domini ha de tenir almenys un punt i acabar amb un domini de primer nivell de 2 lletres
	 * o més.
	 */
	private static final Pattern FORMAT_ADRECA = Pattern.compile(
			"^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}$");

	/**
	 * Normalitza els destinataris d'un correu abans d'enviar-lo: separa els camps que contenen diverses adreces (per
	 * ";" o ","), treu els espais de cada adreça i descarta les buides, les repetides i les que no tenen el format
	 * nom@domini.xxx. Les incorrectes s'avisen al log i s'afegeixen a adrecesIncorrectes.
	 *
	 * P.ex. el correu d'un usuari a LDAP "nom@domini.es, altre@gmail.com" són dues adreces: sense separar-les, JavaMail
	 * no accepta el missatge i no s'envia a cap destinatari.
	 *
	 * @param adreces adreces tal com s'han obtingut (dels usuaris o introduïdes per l'usuari).
	 * @param adrecesIncorrectes hi afegeix les adreces descartades per format incorrecte.
	 * @return les adreces vàlides, sense repetir i en l'ordre rebut.
	 */
	static List<String> normalitzarAdreces(Collection<String> adreces, List<String> adrecesIncorrectes) {
		Set<String> valides = new LinkedHashSet<>();
		if (adreces == null) {
			return new ArrayList<>(valides);
		}
		for (String camp : adreces) {
			if (camp == null) {
				continue;
			}
			for (String adreca : SEPARADOR_ADRECES.split(camp)) {
				adreca = adreca.trim();
				if (adreca.isEmpty()) {
					continue;
				}
				if (FORMAT_ADRECA.matcher(adreca).matches()) {
					valides.add(adreca);
				} else {
					logger.warn("Adreça de correu electrònic incorrecta: no s'hi envia el correu (adreça=\"{}\", camp=\"{}\")", adreca, camp);
					adrecesIncorrectes.add(adreca);
				}
			}
		}
		return new ArrayList<>(valides);
	}

	private String getEnllacExpedient(Long expedientId) {
		String baseUrl = configHelper.getConfig(PropertyConfig.BASE_URL);
		String enllacExpedient = "Pot accedir a l'expedient utilizant el següent enllaç: " + baseUrl + "/contingut/" + expedientId + "\n";
		return baseUrl != null ? enllacExpedient : "";
	}

	private Set<DadesUsuari> getGestors(
			boolean isTasca,
			boolean isTascaNova,
			ExpedientEntity expedient,
			String createdByCodi,
			List<UsuariEntity> responsablesTasca,
			UsuariEntity delegat) {
		Set<DadesUsuari> responsables = new HashSet<DadesUsuari>();
		UsuariEntity agafatPer = expedient.getAgafatPer();

		if (createdByCodi != null) {
			//Persona que ha llançat l'enviament / tasca (createdBy)
			DadesUsuari createdBy = pluginHelper.dadesUsuariFindAmbCodi(createdByCodi);
			if (createdBy!=null) {
				if ((!isTasca || (isTasca && isTascaNova)) && createdBy.getEmail() != null && !createdBy.getEmail().isEmpty()) {
					responsables.add(createdBy);
				}
			}

			//Persones responsables tasca
			if (responsablesTasca != null && !responsablesTasca.isEmpty()) {
				for (UsuariEntity resp: responsablesTasca) {
					DadesUsuari responsable = pluginHelper.dadesUsuariFindAmbCodi(resp.getCodi());
					if (responsable!=null && responsable.getEmail() != null && !responsable.getEmail().isEmpty())
						responsables.add(responsable);
				}
			}

			//Persona que té agafat l'expedient sempre en cas de ser un canvi d'estat d'una tasca
			if (isTasca && ! isTascaNova && agafatPer != null) {
				DadesUsuari propietariExpedient = pluginHelper.dadesUsuariFindAmbCodi(expedient.getAgafatPer().getCodi());
				if (propietariExpedient!=null && propietariExpedient.getEmail() != null && !propietariExpedient.getEmail().isEmpty())
					responsables.add(propietariExpedient);
			}

			//Persona que té agafat l'expedient si no és la mateixa que ha creat l'enviament, notificació o tasca
			if (agafatPer != null && (!agafatPer.getCodi().equals(createdByCodi))) {
				DadesUsuari propietariExpedient = pluginHelper.dadesUsuariFindAmbCodi(expedient.getAgafatPer().getCodi());
				if (propietariExpedient!=null && propietariExpedient.getEmail() != null && !propietariExpedient.getEmail().isEmpty())
					responsables.add(propietariExpedient);
			}

			//Seguidors
			List<UsuariEntity> seguidors = expedient.getSeguidors();
			for (UsuariEntity seguidorEntity : seguidors) {
				DadesUsuari seguidor = pluginHelper.dadesUsuariFindAmbCodi(seguidorEntity.getCodi());
				if (seguidor!=null) {
					if ((agafatPer != null
							&& (!agafatPer.getCodi().equals(seguidor.getCodi()))) //En cas de no ser la mateixa persona que ha llançat l'enviament o la que te agafat l'expedient
							&& !createdByCodi.equals(seguidor.getCodi())
							&& (seguidor.getEmail() != null && !seguidor.getEmail().isEmpty())) {
						responsables.add(seguidor);
					}
				}
			}
		}
//			List<PermisDto> permisos = permisosHelper.findPermisos(
//					expedient.getMetaNode().getId(),
//					MetaNodeEntity.class);
//			for (PermisDto permis: permisos) {
//				if (permis.isWrite()) {
//					try {
//						if (PrincipalTipusEnumDto.USUARI == permis.getPrincipalTipus()) {
//							responsables.add(
//									pluginHelper.dadesUsuariFindAmbCodi(permis.getPrincipalNom()));
//						}
//						if (PrincipalTipusEnumDto.ROL == permis.getPrincipalTipus()) {
//							responsables.addAll(
//									pluginHelper.dadesUsuariFindAmbGrup(permis.getPrincipalNom()));
//						}
//					} catch (Exception ex) {
//						logger.error(
//								"No s'ha pogut obtenir el gestor de l'expedient(" +
//								"id=" + expedient.getId() + ", " +
//								"nom=" + expedient.getNom() + ", " +
//								"any=" + expedient.getAny() + ", " +
//								"sequencia=" + expedient.getSequencia() + ")",
//								ex);
//					}
//				}
//			}
		return responsables;
	}

	private void enviarEmailCanviarEstatTasca(
			ExpedientTascaEntity expedientTascaEntity,
			TascaEstatEnumDto estatAnterior,
			Set<DadesUsuari> responsables) {
		logger.debug("Enviant correu electrònic per a canvis de tasca (" +
			"tascaId=" + expedientTascaEntity.getId() + ")");

		String subject;
		String text;
		String comentari = expedientTascaEntity.getTextLastComentari();
		TascaEstatEnumDto estat = expedientTascaEntity.getEstat();
		String rebutjMotiu = "";
		if (estat == TascaEstatEnumDto.REBUTJADA) {
			rebutjMotiu = "\tMotiu: " + expedientTascaEntity.getMotiuRebuig() + "\n";
		}
		String enllacTramitar = "Pot accedir a la tasca utilizant el següent enllaç: " + configHelper.getConfig(PropertyConfig.BASE_URL) + "/contingut/" + expedientTascaEntity.getExpedient().getId() + "?tascaId=" + expedientTascaEntity.getId() + "\n";
		String titol = expedientTascaEntity.getTitol();
		String observacions = expedientTascaEntity.getObservacions();
		if (estatAnterior == null) {
			subject = getPrefixRipea() + " Nova tasca: " + expedientTascaEntity.getMetaTasca().getNom();
			text =
					"S'ha creat una nova tasca a RIPEA:\n" +
					"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
					"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
					((titol != null && ! titol.isEmpty()) ? "\tTítol: " + titol + "\n" : "") +
					((observacions != null && ! observacions.isEmpty()) ? "\tObservacions: " + observacions + "\n" : "") +
					"\tEstat: " + estat + "\n" +
					((comentari != null && !comentari.isEmpty()) ? "\tComentari: " + comentari + "\n" : "") +
					"\tExpedient: " + expedientTascaEntity.getExpedient().getNomINumero() + "\n" +
					enllacTramitar;
		} else {
			subject = getPrefixRipea() + " Canvi d'estat de la tasca: " + expedientTascaEntity.getMetaTasca().getNom();
			text =
					"S'ha modificat l'estat de la tasca a RIPEA:\n" +
							"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
							"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
							"\tEstat anterior:" + estatAnterior + "\n" +
							"\tEstat actual:" + estat + "\n" +
							((comentari != null && !comentari.isEmpty()) ? "\tComentari: " + comentari + "\n" : "") +
							rebutjMotiu +
							"\tExpedient: " + expedientTascaEntity.getExpedient().getNomINumero() + "\n" +
							enllacTramitar;
		}


		sendOrSaveEmail(
				responsables,
				subject,
				text,
				EventTipusEnumDto.CANVI_ESTAT_TASCA);

	}

	private void enviarEmailReasignarResponsableTasca(
			ExpedientTascaEntity expedientTascaEntity,
			Set<DadesUsuari> responsables) {
		logger.debug("Enviant correu electrònic per a reassignar responsable de tasca (" +
				"tascaId=" + expedientTascaEntity.getId() + ")");

		String subject = getPrefixRipea() + " Canvi de responsable de la tasca: " + expedientTascaEntity.getMetaTasca().getNom();
		String text =
					"S'ha modificat el responsable de la tasca a RIPEA:\n" +
							"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
							"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
							"\tResponsable:" + expedientTascaEntity.getResponsables().get(0).getNom() + " (" +
							expedientTascaEntity.getResponsables().get(0).getCodi() + ")";

		sendOrSaveEmail(
				responsables,
				subject,
				text,
				EventTipusEnumDto.CANVI_RESPONSABLES_TASCA);

	}

	private void enviarEmailDelegarTasca(
			ExpedientTascaEntity expedientTascaEntity,
			Set<DadesUsuari> responsables) {
		logger.debug("Enviant correu electrònic delegar tasca (" +
				"tascaId=" + expedientTascaEntity.getId() + "," +
				"delegatCodi" + expedientTascaEntity.getDelegat().getCodi() + ")");

		String subject = getPrefixRipea() + " Delegat tasca: " + expedientTascaEntity.getMetaTasca().getNom();
		String text =
					"S'ha delegat la tasca a RIPEA:\n" +
							"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
							"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
							"\tDelegat:" + expedientTascaEntity.getDelegat().getNom() + " (" +
							expedientTascaEntity.getDelegat().getCodi() + ")";

		sendOrSaveEmail(
				responsables,
				subject,
				text,
				EventTipusEnumDto.DELEGAT_TASCA);

	}

	private void enviarEmailCancelarDelegacioTasca(
			ExpedientTascaEntity expedientTascaEntity,
			Set<DadesUsuari> responsables,
			String comentari) {
		logger.debug("Enviant correu electrònic cancel·lació delegació tasca (" +
				"tascaId=" + expedientTascaEntity.getId() + ")");

		String subject = getPrefixRipea() + " Cancel·lació delegació tasca: " + expedientTascaEntity.getMetaTasca().getNom();
		String text =
					"S'ha cancel·lat la delegació de la tasca a RIPEA:\n" +
							"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
							"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
							((comentari != null && !comentari.isEmpty()) ? "\tComentari: " + comentari : "");

		sendOrSaveEmail(
				responsables,
				subject,
				text,
				EventTipusEnumDto.CANCELAR_DELEGACIO_TASCA);
	}

	private void enviarEmailModificacioDataLimitTasca(
			ExpedientTascaEntity expedientTascaEntity,
			Set<DadesUsuari> responsables) {
		logger.debug("Enviant correu electrònic modificació data límit tasca (" +
				"tascaId=" + expedientTascaEntity.getId() + ")");

		String subject = getPrefixRipea() + " Modificació data límit de la tasca: " + expedientTascaEntity.getMetaTasca().getNom();
		String text =
					"S'ha modificat la data límit de la tasca a RIPEA:\n" +
							"\tNom: " + expedientTascaEntity.getMetaTasca().getNom() + "\n" +
							"\tDescripció: " + expedientTascaEntity.getMetaTasca().getDescripcio() + "\n" +
							"\tResponsable:" + expedientTascaEntity.getResponsables().get(0).getNom() + " (" +
							expedientTascaEntity.getResponsables().get(0).getCodi() + ")" + "\n" +
							"\tData límit: " + expedientTascaEntity.getDataLimit();

		sendOrSaveEmail(
				responsables,
				subject,
				text,
				EventTipusEnumDto.MODIFICACIO_DATALIMIT_TASCA);
	}

	private void sendOrSaveEmail(
			String codi,
			String subject,
			String text,
			EventTipusEnumDto eventTipus) {

		List<String> destinatarisAgrupats = new ArrayList<String>();
		List<String> destinatarisNoAgrupats = new ArrayList<String>();

		addDestinatari(codi, destinatarisNoAgrupats, destinatarisAgrupats, eventTipus, null);

		sendOrSaveEmail(
				destinatarisNoAgrupats,
				destinatarisAgrupats,
				subject,
				text,
				eventTipus);
	}

	public String getPrefixRipea() {
		String entorn = configHelper.getConfig(PropertyConfig.ENTORN);
		String prefix;
		if (entorn == null || entorn.equals("PRO")) {
			prefix = "[RIPEA]";
		} else {
			prefix = "[RIPEA-" + entorn + "]";
		}
		return prefix;
	}

	private void sendOrSaveEmail(
			Set<DadesUsuari> responsables,
			String subject,
			String text,
			EventTipusEnumDto eventTipus) {

		List<String> destinatarisAgrupats = new ArrayList<String>();
		List<String> destinatarisNoAgrupats = new ArrayList<String>();

		if (responsables!=null) {
			for (DadesUsuari responsable : responsables) {
				addDestinatari(responsable.getCodi(), destinatarisNoAgrupats, destinatarisAgrupats, eventTipus, null);
			}
		}

		sendOrSaveEmail(
				destinatarisNoAgrupats,
				destinatarisAgrupats,
				subject,
				text,
				eventTipus);
	}

    public void enviarDocument(Long adjuntId, List<String> emails, List<String> desinataris, VersioDocumentEnum versioDocument) {
    	List<String> destinatarisNoAgrupats = new ArrayList<>(emails);
        List<String> destinatarisAgrupats = new ArrayList<>();

        for (String desinatariCodi:desinataris) {
            addDestinatari(
                    desinatariCodi,
                    destinatarisNoAgrupats,
                    destinatarisAgrupats,
                    EventTipusEnumDto.ENVIAR_FICHERO,
                    "Email enviarDocument");
        }

        UsuariEntity usuariEntity = usuariHelper.getUsuariAutenticat();
        FitxerDto fitxer = documentHelper.getFitxerAssociat(adjuntId, null);
        DocumentEntity document= documentRepository.findById(adjuntId).orElse(null);

        String subject = getPrefixRipea() + " Enviar document";
        String text ="Ha rebut el document adjunt '"+fitxer.getNom()+"' a partir de la funció 'Enviar document via email' de RIPEA. \n" +
                "Enviat per: " + usuariEntity.getNom() + "\n" +
                "Expedient: " + document.getExpedient().getNom();

        sendOrSaveEmail(
                destinatarisNoAgrupats,
                destinatarisAgrupats,
                subject,
                text,
                EventTipusEnumDto.ENVIAR_FICHERO,
                document,
                versioDocument,
                true);
    }

    private void sendOrSaveEmail(
            List<String> destinatarisNoAgrupats,
            List<String> destinatarisAgrupats,
            String subject,
            String text,
            EventTipusEnumDto eventTipus) {
        sendOrSaveEmail(
                destinatarisNoAgrupats,
                destinatarisAgrupats,
                subject,
                text,
                eventTipus,
                null,
                null);
    }

	private void sendOrSaveEmail(
			List<String> destinatarisNoAgrupats,
			List<String> destinatarisAgrupats,
			String subject,
			String text,
			EventTipusEnumDto eventTipus,
			DocumentEntity document,
			VersioDocumentEnum versioDocument) {
		sendOrSaveEmail(
				destinatarisNoAgrupats,
				destinatarisAgrupats,
				subject,
				text,
				eventTipus,
				document,
				versioDocument,
				false);
	}

	private void sendOrSaveEmail(
			List<String> destinatarisNoAgrupats,
			List<String> destinatarisAgrupats,
			String subject,
			String text,
			EventTipusEnumDto eventTipus,
			DocumentEntity document,
            VersioDocumentEnum versioDocument,
            boolean propagarError) {

		// Adreces separades, sense repetir i amb format correcte: una adreça incorrecta no impedeix enviar a la resta
		List<String> adrecesIncorrectes = new ArrayList<>();
		destinatarisNoAgrupats = normalitzarAdreces(destinatarisNoAgrupats, adrecesIncorrectes);
		destinatarisAgrupats = normalitzarAdreces(destinatarisAgrupats, adrecesIncorrectes);
		if (propagarError && !adrecesIncorrectes.isEmpty()) {
			// Enviament de primer pla (p.ex. "Enviar document via email"): l'usuari ha de saber quina adreça és incorrecta
			throw new RuntimeException("No s'ha enviat el correu electrònic perquè hi ha adreces incorrectes: "
					+ String.join(", ", adrecesIncorrectes) + " (subject=" + subject + ")");
		}

		String from = getRemitent();

		if (Utils.isNotEmpty(destinatarisNoAgrupats)) {
			String[] to = destinatarisNoAgrupats.toArray(new String[destinatarisNoAgrupats.size()]);
            MimeMessage message = mailSender.createMimeMessage();

            try {
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setFrom(from);

                boolean bcc;
                switch (eventTipus) {
                    case CANVI_ESTAT_REVISIO:
                    case PROCEDIMENT_COMENTARI:
                    case NOVA_ANOTACIO:
                    case MENCIO_COMENTARI:
                    case AVIS_ERROR_TANCAMENT_ARXIU:
                        helper.setBcc(to);
                        bcc = true;
                        break;
                    default:
                        helper.setTo(to);
                        bcc = false;
                        break;
                }

                helper.setSubject(subject);
                helper.setText(text);

                if (document != null) {
                	FitxerDto fitxer = null;
                	if (versioDocument==null || VersioDocumentEnum.IMPRIMIBLE.equals(versioDocument)) {
                		fitxer = pluginHelper.arxiuDocumentVersioImprimible(document);
                	} else {
                		fitxer = documentHelper.getFitxerAssociat(document, null);
                	}
                    if (fitxer != null) {
                        helper.addAttachment(fitxer.getNom(), new ByteArrayResource(fitxer.getContingut()));
                    }
                }
                if (bcc) {
                    enviarBcc(message, "esdeveniment " + eventTipus + ", subject=" + subject);
                } else {
                    mailSender.send(message);
                }
            } catch (Exception e) {
                logger.error("No s'ha pogut enviar el correu electrònic (subject=" + subject + ")", e);
                if (propagarError) {
                    throw new RuntimeException("No s'ha pogut enviar el correu electrònic (subject=" + subject + ")", e);
                }
            }
		}

		if (Utils.isNotEmpty(destinatarisAgrupats)) {
			for (String dest : destinatarisAgrupats) {
				EmailPendentEnviarEntity enitity = EmailPendentEnviarEntity.getBuilder(
						from,
						dest,
						subject,
						text,
						eventTipus,
                        document!=null?document.getId():null).build();
				emailPendentEnviarRepository.save(enitity);
			}
		}
	}

	private void addDestinatari(
			String codi,
			List<String> emailsNoAgrupats,
			List<String> emailsAgrupats,
			EventTipusEnumDto event,
			String logMsg) {

		boolean addDestinatari = false;
		String email = null;
		UsuariEntity usuari = usuariRepository.findById(codi).orElse(null);

		boolean emailInmediat = (event!=null && (EventTipusEnumDto.ENVIAR_FICHERO.equals(event)
				|| EventTipusEnumDto.AVIS_ERROR_TANCAMENT_ARXIU.equals(event)
				|| EventTipusEnumDto.INFORME_JUSTIFICANTS_REGISTRE.equals(event)));

		// Un usuari donat de baixa no rep cap correu, ni tan sols els immediats
		if (usuari != null && !usuari.isActiu()) {
			if (cacheHelper.mostrarLogsEmail()) {
				logger.info("No s'envia correu a l'usuari " + codi + " perquè està donat de baixa");
			}
			return;
		}

        if (usuari != null) {
            if (emailInmediat) {
                addDestinatari = true;
            } else {
                if (usuari.isRebreEmailsGlobal()) {
                    if (event == null) {
                        addDestinatari = true;
                    } else if (EventTipusEnumDto.NOVA_ANOTACIO.equals(event)) {
                        addDestinatari = usuari.isRebreAvisosNovesAnotacions();
                    } else if (EventTipusEnumDto.CANVI_ESTAT_REVISIO.equals(event)) {
                        addDestinatari = usuari.isRebreEmailsCanviEstatRevisio();
                    } else if (EventTipusEnumDto.EXEC_MASSIVA_FINALITZADA.equals(event)) {
                        addDestinatari = usuari.isRebreEmailsAccioMassiva();
                    } else if (EventTipusEnumDto.MENCIO_COMENTARI.equals(event)) {
                        addDestinatari = usuari.isRebreEmailsMencioComentari();
                    } else {
                    	addDestinatari = true;
                    }
                }
            }

            if (addDestinatari) {
                email = getEmail(usuari);
                if (Utils.isEmpty(email)) {
                    addDestinatari = false;
                }
            }
        }

		if (addDestinatari) {
			if (!usuari.isRebreEmailsAgrupats() || emailInmediat) {
				emailsNoAgrupats.add(email);
			} else {
				emailsAgrupats.add(email);
			}
			if (cacheHelper.mostrarLogsEmail() && Utils.isNotEmpty(logMsg)) {
				logger.info(logMsg);
			}
		}
	}

	private String getEmail(UsuariEntity usuari) {
		if (usuari!=null) {
			return Utils.isNotEmpty(usuari.getEmailAlternatiu()) ? usuari.getEmailAlternatiu() : usuari.getEmail();
		} else {
			return null;
		}
	}

	private String getRemitent() {
		return configHelper.getConfig(PropertyConfig.EMAIL_REMITENT);
	}

	private static final Logger logger = LoggerFactory.getLogger(EmailHelper.class);
}
