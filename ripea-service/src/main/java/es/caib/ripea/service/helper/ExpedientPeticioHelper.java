package es.caib.ripea.service.helper;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.distribucio.rest.client.integracio.domini.Annex;
import es.caib.distribucio.rest.client.integracio.domini.AnnexEstat;
import es.caib.distribucio.rest.client.integracio.domini.AnotacioRegistreEntrada;
import es.caib.distribucio.rest.client.integracio.domini.AnotacioRegistreId;
import es.caib.distribucio.rest.client.integracio.domini.Estat;
import es.caib.distribucio.rest.client.integracio.domini.Interessat;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientPeticioEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.RegistreAnnexEntity;
import es.caib.ripea.persistence.entity.RegistreEntity;
import es.caib.ripea.persistence.entity.RegistreInteressatEntity;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.GrupRepository;
import es.caib.ripea.persistence.repository.MetaExpedientRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.RegistreAnnexRepository;
import es.caib.ripea.persistence.repository.RegistreInteressatRepository;
import es.caib.ripea.persistence.repository.RegistreRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioAccioEnumDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioEstatEnumDto;
import es.caib.ripea.service.intf.dto.ExpedientPeticioInfoDto;
import es.caib.ripea.service.intf.utils.TempsTraca;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.permission.ExtendedPermission;

@Component
public class ExpedientPeticioHelper {

	@Autowired private ExpedientPeticioRepository expedientPeticioRepository;
	@Autowired private RegistreRepository registreRepository;
	@Autowired private RegistreInteressatRepository registreInteressatRepository;
	@Autowired private RegistreAnnexRepository registreAnnexRepository;
	@Autowired private EntitatRepository entitatRepository;
	@Autowired private ExpedientRepository expedientRepository;
	@Autowired private MetaExpedientRepository metaExpedientRepository;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private MetaExpedientHelper metaExpedientHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private UsuariRepository usuariRepository;
	@Autowired private PermisosHelper permisosHelper;
	@Autowired private OrganGestorHelper organGestorHelper;
	@Autowired private OrganGestorRepository organGestorRepository;
	@Autowired private PluginHelper pluginHelper;
    @Autowired private OrganGestorCacheHelper organGestorCacheHelper;
    @Autowired private GrupRepository grupRepository;

	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void crearExpedientPeticion(String clauAcces, String itentificador) {
		logger.info("Creant comunicació de l'anotació: " + itentificador);
		ExpedientPeticioEntity expedientPeticioEntity = ExpedientPeticioEntity.getBuilder(
				itentificador,
				clauAcces,
				new Date(),
				ExpedientPeticioEstatEnumDto.CREAT).build();
		expedientPeticioRepository.save(expedientPeticioEntity);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void resetExpedientPeticion(Long peticioId) {

		ExpedientPeticioEntity peticio = expedientPeticioRepository.getReferenceById(peticioId);

		if (peticio.getEstat() == ExpedientPeticioEstatEnumDto.PENDENT || peticio.getEstat() == ExpedientPeticioEstatEnumDto.PROCESSAT_PENDENT || peticio.getEstat() == ExpedientPeticioEstatEnumDto.PROCESSAT_NOTIFICAT) {
			logger.info("No es pot netejar anotació en estat: " + peticio.getEstat() + ", " + peticio.getId() + ", " + peticio.getIdentificador());

		} else {
			logger.info("Netejant l'anotació: " + peticio.getId() + ", " + peticio.getIdentificador());
			RegistreEntity registre = peticio.getRegistre();
			if (registre != null) {
				peticio.updateRegistre(null);
				registreRepository.delete(registre);
			}
			peticio.updateConsultaWsError(false);
			peticio.updateConsultaWsErrorDate(null);
			peticio.updateConsultaWsErrorDesc(null);
			peticio.updateEstat(ExpedientPeticioEstatEnumDto.CREAT);
		}
	}

	public void canviEstatExpedientPeticio(ExpedientPeticioEntity expedientPeticioEntity, ExpedientPeticioEstatEnumDto expedientPeticioEstatEnumDto) {

		expedientPeticioEntity.updateEstat(expedientPeticioEstatEnumDto);
		if (expedientPeticioEstatEnumDto == ExpedientPeticioEstatEnumDto.PROCESSAT_PENDENT) {
			expedientPeticioEntity.setDataActualitzacio(new Date());
			expedientPeticioEntity.setUsuariActualitzacio(usuariRepository.findByCodi(SecurityContextHolder.getContext().getAuthentication().getName()));
		}
		EntitatEntity entitatAnotacio = expedientPeticioEntity.getRegistre().getEntitat();
		if (entitatAnotacio != null) {
			cacheHelper.evictAllCountAnotacionsPendents();
		}
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void canviEstatExpedientPeticioNewTransaction(
			Long expedientPeticioId,
			ExpedientPeticioEstatEnumDto expedientPeticioEstatEnumDto) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		canviEstatExpedientPeticio(expedientPeticioEntity, expedientPeticioEstatEnumDto);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void addExpedientPeticioConsultaError(
			Long expedientPeticioId,
			String errorDescription) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		expedientPeticioEntity.updateConsultaWsError(true);
		expedientPeticioEntity.updateConsultaWsErrorDesc(errorDescription);
		expedientPeticioEntity.updateConsultaWsErrorDate(new Date());
	}

	@Transactional
	public void removeExpedientPeticioConsultaError(
			Long expedientPeticioId,
			String errorDescription) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		expedientPeticioEntity.updateConsultaWsError(false);
		expedientPeticioEntity.updateConsultaWsErrorDesc(null);
		expedientPeticioEntity.updateConsultaWsErrorDate(null);
	}


	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public ExpedientPeticioInfoDto getExpedeintPeticiInfo(Long expedientPeticioId) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		return new ExpedientPeticioInfoDto(expedientPeticioEntity.getIdentificador(), expedientPeticioEntity.getClauAcces(), expedientPeticioEntity.getEstat());
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void setEstatCanviatDistribucioNewTransaction(Long expedientPeticioId, boolean canviat) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		expedientPeticioEntity.setEstatCanviatDistribucio(canviat);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void rebutjaPeticioEnArribada(Long expedientPeticioId, AnotacioRegistreId anotacioRegistreId, String motiu) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		pluginHelper.canviEstatAnotacio(anotacioRegistreId, Estat.REBUTJADA, motiu);
		expedientPeticioEntity.updateEstat(ExpedientPeticioEstatEnumDto.REBUTJAT);
		expedientPeticioEntity.setDataActualitzacio(new Date());
		expedientPeticioEntity.setEstatCanviatDistribucio(true);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void acceptaPeticioEnArribada(Long expedientPeticioId, AnotacioRegistreId anotacioRegistreId, boolean canviat) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		pluginHelper.canviEstatAnotacio(anotacioRegistreId, Estat.REBUDA, "");
		expedientPeticioEntity.updateEstat(ExpedientPeticioEstatEnumDto.PENDENT);
		expedientPeticioEntity.setDataActualitzacio(new Date());
		expedientPeticioEntity.setEstatCanviatDistribucio(canviat);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void crearRegistrePerPeticio(
			AnotacioRegistreEntrada registreEntrada,
			ExpedientPeticioEntity expedientPeticioEntity,
			MetaExpedientEntity metaExpedientEntity,
			EntitatEntity entitat) {

		RegistreEntity registreEntity = RegistreEntity.getBuilder(
				registreEntrada.getAssumpteTipusCodi(),
				registreEntrada.getData(),
				registreEntrada.getEntitatCodi(),
				registreEntrada.getIdentificador(),
				registreEntrada.getIdiomaCodi(),
				registreEntrada.getLlibreCodi(),
				registreEntrada.getOficinaCodi(),
				registreEntrada.getDestiCodi(),
				entitat).
				aplicacioCodi(registreEntrada.getAplicacioCodi()).
				aplicacioVersio(registreEntrada.getAplicacioVersio()).
				assumpteCodiCodi(registreEntrada.getAssumpteCodiCodi()).
				assumpteCodiDescripcio(registreEntrada.getAssumpteCodiDescripcio()).
				assumpteTipusDescripcio(registreEntrada.getAssumpteTipusDescripcio()).
				docFisicaCodi(registreEntrada.getDocFisicaCodi()).
				docFisicaDescripcio(registreEntrada.getDocFisicaDescripcio()).
				entitatDescripcio(registreEntrada.getEntitatDescripcio()).
				expedientNumero(registreEntrada.getExpedientNumero()).
				exposa(registreEntrada.getExposa()).
	 			extracte(registreEntrada.getExtracte()).
	 			procedimentCodi(registreEntrada.getProcedimentCodi()).
				idiomaDescripcio(registreEntrada.getIdomaDescripcio()).
				llibreDescripcio(registreEntrada.getLlibreDescripcio()).
				observacions(registreEntrada.getObservacions()).
				oficinaDescripcio(registreEntrada.getOficinaDescripcio()).
				origenData(registreEntrada.getOrigenData() != null ? registreEntrada.getOrigenData() : null).
				origenRegistreNumero(registreEntrada.getOrigenRegistreNumero()).
				refExterna(registreEntrada.getRefExterna()).
				solicita(registreEntrada.getSolicita()).
				transportNumero(registreEntrada.getTransportNumero()).
				transportTipusCodi(registreEntrada.getTransportTipusCodi()).
				transportTipusDescripcio(registreEntrada.getTransportTipusDescripcio()).
				usuariCodi(registreEntrada.getUsuariCodi()).
				usuariNom(registreEntrada.getUsuariNom()).
				destiDescripcio(registreEntrada.getDestiDescripcio()).
				justificantArxiuUuid(registreEntrada.getJustificantFitxerArxiuUuid()).
				build();
		registreRepository.save(registreEntity);

		expedientPeticioEntity.updateRegistre(registreEntity);
		expedientPeticioEntity.updateMetaExpedient(metaExpedientEntity);

		calcularGrup(entitat, expedientPeticioEntity);

		ExpedientEntity expedientEntity = null;
		if (metaExpedientEntity != null) {
			expedientEntity = expedientRepository.findByEntitatAndMetaNodeAndNumero(
					entitat,
					metaExpedientEntity,
					expedientPeticioEntity.getRegistre().getExpedientNumero());
		}
		// set accion to be performed if peticion is accepted
		if (expedientEntity != null) {
			expedientPeticioEntity.updateExpedientPeticioAccioEnumDto(
					ExpedientPeticioAccioEnumDto.INCORPORAR);
		} else {
			expedientPeticioEntity.updateExpedientPeticioAccioEnumDto(
					ExpedientPeticioAccioEnumDto.CREAR);
		}
		expedientPeticioRepository.save(expedientPeticioEntity);

		for (Interessat interessat: registreEntrada.getInteressats()) {
			registreEntity.getInteressats().add(
					crearInteressatEntity(
							interessat,
							registreEntity));
		}

		for (Annex annex: registreEntrada.getAnnexos()) {

			// Guardar annexos de les anotacions en FileSystem (instal·lació de Ripea i Distribució en servidors separats)
			if (getPropertyGuardarContingutAnnexosDistribucio()) {

				EntitatDto entitatDto = conversioTipusHelper.convertir(entitat, EntitatDto.class);
				ConfigHelper.setEntitat(entitatDto);

				// Crear contenidor annexos Distribució en FileSystem
				String uuidExpedient = pluginHelper.arxiuExpedientDistribucioCrear(
						registreEntity.getIdentificador(),
						registreEntity.getExpedientNumero(),
						registreEntity.getDestiCodi());

				// Crear annex Distribució en FileSystem dins contenidor anterior
				String uuidDocument = pluginHelper.arxiuAnnexDistribucioCrear(
						annex,
						registreEntity.getDestiCodi(),
						uuidExpedient);

				annex.setUuid(uuidDocument);
			}

			registreEntity.getAnnexos().add(
					crearAnnexEntity(
							annex,
							registreEntity));

		}

		canviEstatExpedientPeticio(
				expedientPeticioEntity,
				ExpedientPeticioEstatEnumDto.PENDENT);
	}

	private void calcularGrup(EntitatEntity entitat, ExpedientPeticioEntity expedientPeticioEntity) {

		if (cacheHelper.mostrarLogsGrups())
			logger.info("calcularGrupAlRecibirAnotacio start (expedientPeticio=" + expedientPeticioEntity.getId() + " - " + expedientPeticioEntity.getIdentificador());

		GrupEntity grup = null;
		MetaExpedientEntity metaExpedient = expedientPeticioEntity.getMetaExpedient();

		if (metaExpedient != null && metaExpedient.isGestioAmbGrupsActiva()) {

			if (cacheHelper.mostrarLogsGrups())
				logger.info("metaExpedient= " + metaExpedient.getId() + " - " + metaExpedient.getCodi());

			if (cacheHelper.mostrarLogsGrups())
				logger.info("gestioAmbGrupsActiva");

			List<GrupEntity> grups = metaExpedient.getGrups();
			if (Utils.isNotEmpty(grups)) {

				if (cacheHelper.mostrarLogsGrups())
					logger.info("grupsNotEmpty");

				OrganGestorEntity org = organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), expedientPeticioEntity.getRegistre().getDestiCodi());

				while (grup == null && org != null) {

					if (cacheHelper.mostrarLogsGrups())
						logger.info("organ=" + org.getId() + " - " + org.getCodi());

					for (GrupEntity grupEntity : grups) {
						if (cacheHelper.mostrarLogsGrups())
							logger.info("grup=" + grupEntity.getId() + " - " + grupEntity.getCodi() + " - " + grupEntity.getOrganGestor());

						if (grupEntity.getOrganGestor() != null && grupEntity.getOrganGestor().getId().equals(org.getId())) {
							grup = grupEntity;
							if (cacheHelper.mostrarLogsGrups())
								logger.info("grup trobat per organ=" + grup.getId());
							break;
						}
					}
					org = org.getPare();
				}

				if (grup == null ) {
					grup = metaExpedient.getGrupPerDefecte();
				}
			}

			expedientPeticioEntity.setGrup(grup);
		}

		if (cacheHelper.mostrarLogsGrups())
			logger.info("calcularGrupAlRecibirAnotacio end (expedientPeticio=" + expedientPeticioEntity.getId() + ", " + expedientPeticioEntity.getIdentificador());
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public Exception reintentarCanviEstatDistribucio(Long id) {

		ExpedientPeticioEntity pendent = expedientPeticioRepository.getReferenceById(id);

		long t2 = System.currentTimeMillis();
		if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
			logger.info("reintentarCanviEstatDistribucio start (" + pendent.getIdentificador() + ", " + id + ")");

		Exception exception = null;
		AnotacioRegistreId anotacio = new AnotacioRegistreId();
		anotacio.setIndetificador(pendent.getIdentificador());
		anotacio.setClauAcces(pendent.getClauAcces());
		try {

			Estat estat = null;
			String observacions = "";
			switch (pendent.getEstat()) {
			case CREAT:
				estat = Estat.ERROR;
				observacions = pendent.getConsultaWsErrorDesc();
				break;
			case PENDENT:
				estat = Estat.REBUDA;
				break;
			case PROCESSAT_PENDENT:
			case PROCESSAT_NOTIFICAT:
				estat = Estat.PROCESSADA;
				break;
			case REBUTJAT:
				estat = Estat.REBUTJADA;
				break;
			}

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("Canviant estat (" + pendent.getIdentificador() + "," + pendent.getClauAcces() + ", " + estat + "," + observacions + ")");

			pluginHelper.canviEstatAnotacio(anotacio, estat, observacions);

			if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
				logger.info("Estat canviat (" + pendent.getIdentificador() + "," + pendent.getClauAcces() + ", " + estat + "," + observacions + ")");

			pendent.setEstatCanviatDistribucio(true);
			pendent.setDataActualitzacio(new Date());

		} catch (Exception ex) {
			logger.error("Error al reintentar canvi estat a Distribució de anotacio amb id " + pendent.getId(), ex);
			exception = ex;
			pendent.setEstatCanviatDistribucio(false, true);
		}

		if (cacheHelper.mostrarLogsRendimentDescarregarAnotacio())
			logger.info("reintentarCanviEstatDistribucio end (" + pendent.getIdentificador() + ", " + id + "):  " + (System.currentTimeMillis() - t2) + " ms");
		return exception;
	}

	public PermisosPerAnotacions findPermisosPerAnotacions(Long entitatId, String usuariCodi, String rolActual, Long organActualId) {
		PermisosPerAnotacions permisosPerAnotacionsDto = new PermisosPerAnotacions();
		if (RolHelper.isAdminEntitat(rolActual)) {
			// in this case all annotations of entitat are permitted, it is not equal to annotations belonging to any procediment of entitat because some of the annotations might not have procediment assigned
			// so this is wrong -> permisosPerAnotacionsDto.setProcedimentsPermesos(metaExpedientRepository.findByEntitatId(entitatId));
		} else if (organActualId!=null && RolHelper.isTreballaAmbOrgan(rolActual)) {
			EntitatEntity entitat = entitatRepository.getReferenceById(entitatId);
			OrganGestorEntity organGestor = organGestorRepository.getReferenceById(organActualId);
			permisosPerAnotacionsDto.setAdminOrganHasPermisAdminComu(TempsTraca.mesura("organGestorHelper.hasPermisAdminComu", () -> organGestorHelper.hasPermisAdminComu(organActualId)));
			permisosPerAnotacionsDto.setAdminOrganCodisOrganAmbDescendents(TempsTraca.mesura("organGestorCacheHelper.getCodisOrgansFills", () -> organGestorCacheHelper.getCodisOrgansFills(entitat.getCodi(), organGestor.getCodi())));
			permisosPerAnotacionsDto.setProcedimentsPermesos(TempsTraca.mesura("metaExpedientHelper.findProcedimentsDeOrganIDeDescendentsDeOrgan", () -> metaExpedientHelper.findProcedimentsDeOrganIDeDescendentsDeOrgan(organActualId)));
		} else if (RolHelper.isUsuari(rolActual)) {
			permisosPerAnotacionsDto.setProcedimentsPermesos(TempsTraca.mesura("metaExpedientHelper.getCreateWritePermesos", () -> metaExpedientHelper.getCreateWritePermesos(entitatId)));
			List<Long> idsGrupsPermesos = TempsTraca.mesura("ACL getObjectsIdsWithPermission(GrupEntity READ)", () -> permisosHelper.getObjectsIdsWithPermission(GrupEntity.class, ExtendedPermission.READ, usuariCodi, rolActual));
			permisosPerAnotacionsDto.setIdsGrupsPermesos(idsGrupsPermesos);
		}
		return permisosPerAnotacionsDto;
	}

	public void rebutjar(Long expedientPeticioId, String observacions) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
		expedientPeticioEntity.updateEstat(ExpedientPeticioEstatEnumDto.REBUTJAT);
		expedientPeticioEntity.setDataActualitzacio(new Date());
		expedientPeticioEntity.setUsuariActualitzacio(usuariRepository.findByCodi(SecurityContextHolder.getContext().getAuthentication().getName()));
		expedientPeticioEntity.setObservacions(observacions);

		AnotacioRegistreId anotacioRegistreId = new AnotacioRegistreId();
		anotacioRegistreId.setClauAcces(expedientPeticioEntity.getClauAcces());
		anotacioRegistreId.setIndetificador(expedientPeticioEntity.getIdentificador());

		try {
			pluginHelper.canviEstatAnotacio(anotacioRegistreId,
					Estat.REBUTJADA,
					observacions);
			expedientPeticioEntity.setEstatCanviatDistribucio(true);
		} catch (Exception e) {
			expedientPeticioEntity.setEstatCanviatDistribucio(false);
		}
		EntitatEntity entitatAnotacio = expedientPeticioEntity.getRegistre().getEntitat();
		if (entitatAnotacio != null) {
			cacheHelper.evictAllCountAnotacionsPendents();
		}
		pluginHelper.comandaAvisDelete(expedientPeticioEntity);
	}

    public void revertirRebutjament(Long expedientPeticioId, String observacions) {
        ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);
        expedientPeticioEntity.updateEstat(ExpedientPeticioEstatEnumDto.PENDENT);
        expedientPeticioEntity.setDataActualitzacio(new Date());
        expedientPeticioEntity.setUsuariActualitzacio(usuariRepository.findByCodi(SecurityContextHolder.getContext().getAuthentication().getName()));
        expedientPeticioEntity.setObservacions(observacions);

        AnotacioRegistreId anotacioRegistreId = new AnotacioRegistreId();
        anotacioRegistreId.setClauAcces(expedientPeticioEntity.getClauAcces());
        anotacioRegistreId.setIndetificador(expedientPeticioEntity.getIdentificador());

        pluginHelper.canviEstatAnotacio(anotacioRegistreId,
            Estat.REBUDA,
            observacions);

        EntitatEntity entitatAnotacio = expedientPeticioEntity.getRegistre().getEntitat();
        if (entitatAnotacio != null) {
            cacheHelper.evictAllCountAnotacionsPendents();
        }
    }

    public void canviarProcediment(Long expedientPeticioId, Long procedimentId, Long grupId) {
		ExpedientPeticioEntity expedientPeticioEntity = expedientPeticioRepository.getReferenceById(expedientPeticioId);

		if (procedimentId != null) {
			MetaExpedientEntity metaExpedient = metaExpedientRepository.getReferenceById(procedimentId);
			expedientPeticioEntity.updateMetaExpedient(metaExpedient);
		} else {
			expedientPeticioEntity.updateMetaExpedient(null);
		}

		if (grupId != null) {
			GrupEntity grup = grupRepository.getReferenceById(grupId);
			expedientPeticioEntity.setGrup(grup);
		} else {
			expedientPeticioEntity.setGrup(null);
		}
	}

	public boolean getPropertyGuardarContingutAnnexosDistribucio() {
		return configHelper.getAsBoolean(PropertyConfig.GUARDAR_CONTINGUT_ANNEXOS_DISTRIBUCIO);
	}

	private RegistreInteressatEntity crearInteressatEntity(
			Interessat interessat,
			RegistreEntity registreEntity) {
		RegistreInteressatEntity representantEntity = null;
		if (interessat.getRepresentant() != null){
			representantEntity = RegistreInteressatEntity.getBuilder(
		 			interessat.getRepresentant().getTipus()).
		 			adresa (interessat.getRepresentant().getAdresa()).
		 			canal (interessat.getRepresentant().getCanal()).
		 			cp (interessat.getRepresentant().getCp()).
		 			documentNumero (interessat.getRepresentant().getDocumentNumero()).
		 			documentTipus (interessat.getRepresentant().getDocumentTipus()).
		 			email (interessat.getRepresentant().getEmail()).
		 			llinatge1 (interessat.getRepresentant().getLlinatge1()).
		 			llinatge2 (interessat.getRepresentant().getLlinatge2()).
		 			municipiCodi (interessat.getRepresentant().getMunicipiCodi()).
		 			nom (interessat.getRepresentant().getNom()).
		 			observacions (interessat.getRepresentant().getObservacions()).
		 			paisCodi (interessat.getRepresentant().getPaisCodi()).
		 			provinciaCodi (interessat.getRepresentant().getProvinciaCodi()).
		 			raoSocial (interessat.getRepresentant().getRaoSocial()).
		 			telefon (interessat.getRepresentant().getTelefon()).
		 			pais (interessat.getRepresentant().getPais()).
		 			provincia (interessat.getRepresentant().getProvincia()).
		 			municipi (interessat.getRepresentant().getMunicipi()).
		 			organCodi(interessat.getRepresentant().getOrganCodi()).
					build();
		}
		RegistreInteressatEntity interessatEntity = RegistreInteressatEntity.getBuilder(
		 			interessat.getTipus()).
		 			adresa (interessat.getAdresa()).
		 			canal (interessat.getCanal()).
		 			cp (interessat.getCp()).
		 			documentNumero (interessat.getDocumentNumero()).
		 			documentTipus (interessat.getDocumentTipus()).
		 			email (interessat.getEmail()).
		 			llinatge1 (interessat.getLlinatge1()).
		 			llinatge2 (interessat.getLlinatge2()).
		 			municipiCodi (interessat.getMunicipiCodi()).
		 			nom (interessat.getNom()).
		 			observacions (interessat.getObservacions()).
		 			paisCodi (interessat.getPaisCodi()).
		 			provinciaCodi (interessat.getProvinciaCodi()).
		 			pais (interessat.getPais()).
		 			provincia (interessat.getProvincia()).
		 			municipi (interessat.getMunicipi()).
		 			raoSocial (interessat.getRaoSocial()).
		 			telefon (interessat.getTelefon()).
		 			organCodi(interessat.getOrganCodi()).
		 			representant(representantEntity).
		 			registre(registreEntity).
					build();
		registreInteressatRepository.save(interessatEntity);
		return interessatEntity;
	}

	private RegistreAnnexEntity crearAnnexEntity(Annex annex, RegistreEntity registreEntity) {
		RegistreAnnexEntity annexEntity = RegistreAnnexEntity.getBuilder(
				annex.getNom(),
				annex.getNtiFechaCaptura(),
				annex.getNtiOrigen(),
				annex.getNtiTipoDocumental(),
				annex.getSicresTipoDocumento(),
				annex.getTitol(),
				registreEntity,
				annex.getNtiEstadoElaboracion(),
				annex.getTamany()).
				contingut(annex.getContingut()).
				firmaContingut(annex.getFirmaContingut()).
				ntiTipoDocumental(annex.getNtiTipoDocumental()).
				sicresTipoDocumento(annex.getSicresTipoDocumento()).
				observacions(annex.getObservacions()).
				sicresValidezDocumento(annex.getSicresValidezDocumento()).
				tipusMime(annex.getTipusMime()).
				uuid(annex.getUuid()).
				firmaNom(annex.getFirmaNom()).
				validacioFirmaCorrecte(annex.isDocumentValid()).
				validacioFirmaErrorMsg(annex.getDocumentError()).
				annexArxiuEstat(getAnnexEstat(annex.getEstat())).
				build();

		annexEntity.updateFirmaTipus(annex.getFirmaTipus());
		annexEntity.updateFirmaPerfil(annexEntity.getFirmaPerfil());
		registreAnnexRepository.save(annexEntity);
		return annexEntity;
	}

	private ArxiuEstatEnumDto getAnnexEstat(AnnexEstat estat) {
		if (AnnexEstat.ESBORRANY.equals(estat))
			return ArxiuEstatEnumDto.ESBORRANY;
		return ArxiuEstatEnumDto.DEFINITIU;
	}

/*	private FirmaTipus firmaTipusRipeaToDistribucio(ArxiuFirmaTipusEnumDto tipusRipea) {
		if (tipusRipea!=null) {
			switch (tipusRipea) {
				case CADES_ATT: return FirmaTipus.CADES_ATT;
				case CADES_DET: return FirmaTipus.CADES_DET;
				case CSV: return FirmaTipus.CSV;
				case ODT: return FirmaTipus.ODT;
				case OOXML: return FirmaTipus.OOXML;
				case PADES: return FirmaTipus.PADES;
				case SMIME: return FirmaTipus.SMIME;
				case XADES_DET: return FirmaTipus.XADES_DET;
				case XADES_ENV: return FirmaTipus.XADES_ENV;
			}
		}
		return null;
	}

	private FirmaPerfil firmaPerfilRipeaToDistribucio(ArxiuFirmaPerfilEnumDto tipusRipea) {
		if (tipusRipea!=null) {
			switch (tipusRipea) {
				case A: return FirmaPerfil.A;
				case BASELINE_B_LEVEL: return FirmaPerfil.BASELINE_B_LEVEL;
				case BASELINE_LT_LEVEL: return FirmaPerfil.BASELINE_LT_LEVEL;
				case BASELINE_LTA_LEVEL: return FirmaPerfil.BASELINE_LTA_LEVEL;
				case BASELINE_T: return FirmaPerfil.BASELINE_T;
				case BASELINE_T_LEVEL: return FirmaPerfil.BASELINE_T_LEVEL;
				case BASIC: return FirmaPerfil.BASIC;
				case Basic: return FirmaPerfil.BASIC;
				case BES: return FirmaPerfil.BES;
				case C: return FirmaPerfil.C;
				case EPES: return FirmaPerfil.EPES;
				case LTA: return FirmaPerfil.LTA;
				case LTV: return FirmaPerfil.LTV;
				case T: return FirmaPerfil.T;
				case X: return FirmaPerfil.X;
				case XL: return FirmaPerfil.XL;
			}
		}
		return null;
	}
	*/
	private static final Logger logger = LoggerFactory.getLogger(ExpedientPeticioHelper.class);
}
