package es.caib.ripea.service.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.persistence.entity.DocumentEnviamentInteressatEntity;
import es.caib.ripea.persistence.entity.DocumentPortafirmesEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientPeticioEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.entity.config.ConfigEntity;
import es.caib.ripea.persistence.entity.resourcerepository.ExcepcioLogResourceRepository;
import es.caib.ripea.persistence.entity.resourcerepository.IntegracioResourceRepository;
import es.caib.ripea.persistence.repository.AclSidRepository;
import es.caib.ripea.persistence.repository.AlertaRepository;
import es.caib.ripea.persistence.repository.AvisRepository;
import es.caib.ripea.persistence.repository.CarpetaRepository;
import es.caib.ripea.persistence.repository.ConsultaPinbalRepository;
import es.caib.ripea.persistence.repository.ContingutLogRepository;
import es.caib.ripea.persistence.repository.ContingutMovimentRepository;
import es.caib.ripea.persistence.repository.ContingutRepository;
import es.caib.ripea.persistence.repository.DadaRepository;
import es.caib.ripea.persistence.repository.DispositiuEnviamentRepository;
import es.caib.ripea.persistence.repository.DocumentEnviamentInteressatRepository;
import es.caib.ripea.persistence.repository.DocumentNotificacioRepository;
import es.caib.ripea.persistence.repository.DocumentPortafirmesRepository;
import es.caib.ripea.persistence.repository.DominiRepository;
import es.caib.ripea.persistence.repository.EmailPendentEnviarRepository;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaRepository;
import es.caib.ripea.persistence.repository.ExpedientComentariRepository;
import es.caib.ripea.persistence.repository.ExpedientEstatRepository;
import es.caib.ripea.persistence.repository.ExpedientOrganPareRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.ExpedientTascaComentariRepository;
import es.caib.ripea.persistence.repository.ExpedientTascaRepository;
import es.caib.ripea.persistence.repository.ExplotacioDimensioRepository;
import es.caib.ripea.persistence.repository.FluxFirmaUsuariRepository;
import es.caib.ripea.persistence.repository.GrupRepository;
import es.caib.ripea.persistence.repository.InteressatGrupRepository;
import es.caib.ripea.persistence.repository.InteressatRepository;
import es.caib.ripea.persistence.repository.MetaDadaRepository;
import es.caib.ripea.persistence.repository.MetaDocumentFluxPortafibRepository;
import es.caib.ripea.persistence.repository.MetaExpedientCarpetaRepository;
import es.caib.ripea.persistence.repository.MetaExpedientComentariRepository;
import es.caib.ripea.persistence.repository.MetaExpedientOrganGestorRepository;
import es.caib.ripea.persistence.repository.MetaExpedientRepository;
import es.caib.ripea.persistence.repository.MetaExpedientSequenciaRepository;
import es.caib.ripea.persistence.repository.MetaExpedientTascaRepository;
import es.caib.ripea.persistence.repository.MetaExpedientTascaValidacioRepository;
import es.caib.ripea.persistence.repository.MetaNodeRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.PinbalServeiRepository;
import es.caib.ripea.persistence.repository.PortafirmesBlockInfoRepository;
import es.caib.ripea.persistence.repository.PortafirmesBlockRepository;
import es.caib.ripea.persistence.repository.RegistreAnnexRepository;
import es.caib.ripea.persistence.repository.RegistreInteressatRepository;
import es.caib.ripea.persistence.repository.RegistreRepository;
import es.caib.ripea.persistence.repository.TipusDocumentalRepository;
import es.caib.ripea.persistence.repository.URLInstruccioRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.persistence.repository.ViaFirmaUsuariRepository;
import es.caib.ripea.persistence.repository.config.ConfigRepository;
import es.caib.ripea.persistence.repository.historic.HistoricUsuariRepository;
import es.caib.ripea.plugin.usuari.DadesUsuari;
import es.caib.ripea.service.firma.DocumentFirmaPortafirmesHelper;
import es.caib.ripea.service.helper.ApplicationHelper;
import es.caib.ripea.service.helper.CacheHelper;
import es.caib.ripea.service.helper.CertificatRemesaHelper;
import es.caib.ripea.service.helper.ConfigHelper;
import es.caib.ripea.service.helper.ConversioTipusHelper;
import es.caib.ripea.service.helper.ExcepcioLogHelper;
import es.caib.ripea.service.helper.IntegracioHelper;
import es.caib.ripea.service.helper.MetaExpedientHelper;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.PaginacioHelper;
import es.caib.ripea.service.helper.PluginHelper;
import es.caib.ripea.service.helper.RegistreJustificantHelper;
import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.service.helper.TipusDocumentalHelper;
import es.caib.ripea.service.helper.UsuariCanviCodiHelper;
import es.caib.ripea.service.helper.UsuariHelper;
import es.caib.ripea.service.helper.UsuarisRefreshHelper;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.DiagnosticFiltreDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ExcepcioLogDto;
import es.caib.ripea.service.intf.dto.GenericDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioDto;
import es.caib.ripea.service.intf.dto.IntegracioCodiEnum;
import es.caib.ripea.service.intf.dto.IntegracioDto;
import es.caib.ripea.service.intf.dto.IntegracioFiltreDto;
import es.caib.ripea.service.intf.dto.MetaDocumentPerDefecteEnumDto;
import es.caib.ripea.service.intf.dto.PaginaDto;
import es.caib.ripea.service.intf.dto.PaginacioParamsDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.dto.ValidacioErrorDto;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.SistemaExternException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.permission.ExtendedPermission;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer.Sample;

@Service
public class AplicacioServiceImpl implements AplicacioService {

	@Autowired private UsuariRepository usuariRepository;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private UsuariCanviCodiHelper usuariCanviCodiHelper;
	// Per obrir la transacció pròpia del canvi de codi d'usuari (executarCanviCodi) a través del proxy
	@Lazy @Autowired private AplicacioServiceImpl self;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private ApplicationHelper applicationHelper;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private IntegracioHelper integracioHelper;
	@Autowired private ExcepcioLogHelper excepcioLogHelper;
	@Autowired private UsuariHelper usuariHelper;
	@Autowired private MessageHelper messageHelper;
	@Autowired private GrupRepository grupRepository;
	@Autowired private ConfigHelper configHelper;
	@Autowired private PaginacioHelper paginacioHelper;
	@Autowired private MetaExpedientRepository metaExpedientRepository;
	@Autowired private MetaExpedientHelper metaExpedientHelper;
    @Autowired private EntitatRepository entitatRepository;
    @Autowired private OrganGestorRepository organGestorRepository;
    @Autowired private TipusDocumentalHelper tipusDocumentalHelper;

    //UpdateUsuaris
    @Autowired private ExpedientRepository expedientRepository;
    @Autowired private HistoricUsuariRepository historicUsuariRepository;
    @Autowired private ConfigRepository configRepository;

    @Autowired private AlertaRepository alertaRepository;
    @Autowired private AvisRepository avisRepository;
    @Autowired private ConsultaPinbalRepository consultaPinbalRepository;
    @Autowired private ContingutRepository contingutRepository; //IPA_CONTINGUT i IPA_CONT_COMMENT
    @Autowired private ContingutLogRepository contingutLogRepository;
    @Autowired private ContingutMovimentRepository contingutMovimentRepository;
    @Autowired private DadaRepository dadaRepository;
    @Autowired private DocumentEnviamentInteressatRepository documentEnviamentInteressatRepository; //IPA_DOCUMENT_ENVIAMENT i IPA_DOCUMENT_ENVIAMENT_INTER
    @Autowired private DispositiuEnviamentRepository dispositiuEnviamentRepository;
    @Autowired private DominiRepository dominiRepository;
    @Autowired private EmailPendentEnviarRepository emailPendentEnviarRepository;
    @Autowired private ExecucioMassivaRepository execucioMassivaRepository;
    @Autowired private ExpedientComentariRepository expedientComentariRepository;
    @Autowired private ExpedientEstatRepository expedientEstatRepository; //IPA_EXPEDIENT_ESTAT i IPA_EXPEDIENT_FILTRE
    @Autowired private ExpedientOrganPareRepository expedientOrganPareRepository;
    @Autowired private ExpedientPeticioRepository expedientPeticioRepository;
    @Autowired private ExpedientTascaRepository expedientTascaRepository;
    @Autowired private ExpedientTascaComentariRepository expedientTascaComentariRepository;
    @Autowired private FluxFirmaUsuariRepository fluxFirmaUsuariRepository;
    @Autowired private InteressatRepository interessatRepository;
    @Autowired private ExecucioMassivaContingutRepository execucioMassivaContingutRepository;
    @Autowired private MetaDadaRepository metaDadaRepository;
    @Autowired private MetaExpedientComentariRepository metaExpedientComentariRepository; //IPA_METAEXP_COMMENT i IPA_METAEXP_DOMINI
    @Autowired private MetaExpedientCarpetaRepository metaExpedientCarpetaRepository; //IPA_METAEXPEDIENT_CARPETA i IPA_METAEXPEDIENT_METADOCUMENT
    @Autowired private MetaExpedientOrganGestorRepository metaExpedientOrganGestorRepository;
    @Autowired private MetaExpedientSequenciaRepository metaExpedientSequenciaRepository;
    @Autowired private MetaExpedientTascaRepository metaExpedientTascaRepository;
    @Autowired private MetaExpedientTascaValidacioRepository metaExpedientTascaValidacioRepository;
    @Autowired private MetaNodeRepository metaNodeRepository; //IPA_METANODE i IPA_METANODE_METADADA
    @Autowired private PinbalServeiRepository pinbalServeiRepository;
    @Autowired private PortafirmesBlockRepository portafirmesBlockRepository;
    @Autowired private PortafirmesBlockInfoRepository portafirmesBlockInfoRepository;
    @Autowired private RegistreRepository registreRepository;
    @Autowired private RegistreAnnexRepository registreAnnexRepository;
    @Autowired private RegistreInteressatRepository registreInteressatRepository;
    @Autowired private TipusDocumentalRepository tipusDocumentalRepository;
    @Autowired private ViaFirmaUsuariRepository viaFirmaUsuariRepository;
    @Autowired private CarpetaRepository carpetaRepository; //IPA_CARPETA i IPA_CARPETA_USUARI_REL
    @Autowired private URLInstruccioRepository urlInstruccioRepository;
    @Autowired private InteressatGrupRepository interessatGrupRepository;
    @Autowired private MetaDocumentFluxPortafibRepository metaDocumentFluxPortafibRepository;
    @Autowired private ExplotacioDimensioRepository explotacioDimensioRepository;
    @Autowired private ExcepcioLogResourceRepository excepcioLogResourceRepository;
    @Autowired private IntegracioResourceRepository integracioResourceRepository;
    @Autowired private DocumentPortafirmesRepository documentPortafirmesRepository;
    @Autowired private DocumentFirmaPortafirmesHelper firmaPortafirmesHelper;
    @Autowired private AclSidRepository aclSidRepository;
    @Autowired private CertificatRemesaHelper certificatRemesaHelper;
    @Autowired private DocumentNotificacioRepository documentNotificacioRepository;
    @Autowired private RegistreJustificantHelper registreJustificantHelper;
    @Autowired private UsuarisRefreshHelper usuarisRefreshHelper;

	@Override
	public void actualitzarEntitatThreadLocal(EntitatDto entitat) {
		ConfigHelper.setEntitat(entitat);
	}

	@Override
	public void actualitzarRolThreadLocal(String rol) {
		ConfigHelper.setRol(rol);
	}

	@Override
	public void actualitzarOrganCodi(String organCodi) {
		ConfigHelper.setOrganCodi(organCodi);
	}

	@Override
    @Transactional(readOnly = true)
    public String getEntitatActualCodi() {
        return configHelper.getEntitatActualCodi();
    }

	@Override
    @Transactional(readOnly = true)
    public String getOrganActualCodi() {
        return configHelper.getOrganActualCodi();
    }

	@Override
	public Long getEntitatActualId() {
		if (configHelper.getEntitatActualCodi()!=null) {
			EntitatEntity ee = entitatRepository.findByCodi(getEntitatActualCodi());
			return ee==null?null:ee.getId();
		} else {
			return null;
		}
	}

	@Override
	public String getRolActualCodi() {
		return configHelper.getRolActual();
	}

	@Override
	public Long getOrganActualId() {
		Long entitatActualId = getEntitatActualId();
		if (configHelper.getOrganActualCodi()!=null && entitatActualId!=null) {
			OrganGestorEntity oge = organGestorRepository.findByEntitatIdAndCodi(entitatActualId, configHelper.getOrganActualCodi());
			return oge==null?null:oge.getId();
		} else {
			return null;
		}
	}

	@Override
	public boolean isUsuariActualBloquejatPerCanviCodi() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && usuariCanviCodiHelper.isCodiBloquejat(auth.getName());
	}

	@Transactional
	@Override
	public void processarAutenticacioUsuari(boolean comprovaAmbUsuariPlugin) {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String codiUsuariLowerCase = auth.getName().toLowerCase();

		if (usuariCanviCodiHelper.isCodiBloquejat(codiUsuariLowerCase)) {
			// Canvi de codi en curs: no es pot crear ni modificar cap dels dos usuaris mentre dura
			throw new ValidationException(messageHelper.getMessage("usuari.canvi.codi.bloquejat"));
		}

		logger.debug("Processant autenticació (usuariCodi=" + codiUsuariLowerCase + ")");
		UsuariEntity usuari = usuariRepository.findById(codiUsuariLowerCase).orElse(null);

		logger.debug("Consultant plugin de dades d'usuari (usuariCodi=" + codiUsuariLowerCase + ")");
		DadesUsuari dadesUsuari = cacheHelper.findUsuariAmbCodi(codiUsuariLowerCase);

		//Per si de cas s'ha quedat cacheat el null https://github.com/GovernIB/ripea/issues/1700
		if (dadesUsuari==null) {
			cacheHelper.evictUsuariAmbCodi(codiUsuariLowerCase);
			dadesUsuari = cacheHelper.findUsuariAmbCodi(codiUsuariLowerCase);
		}

		if (dadesUsuari != null) {
			logger.debug("Dades usuari:");
			logger.debug("Dades usuari getCodi: "+dadesUsuari.getCodi());
			logger.debug("Dades usuari getNom: "+dadesUsuari.getNom());
			logger.debug("Dades usuari getLlinatges: "+dadesUsuari.getLlinatges());
			logger.debug("Dades usuari getNomSencer: "+dadesUsuari.getNomSencer());
			logger.debug("Dades usuari getNif: "+dadesUsuari.getNif());
			logger.debug("Dades usuari getEmail: "+dadesUsuari.getEmail());
		} else {
			logger.debug("Dades usuari es null.");
		}

		if (usuari == null) {
			if (dadesUsuari != null) {
				logger.debug("GUARDAM NOU usuari a BBDD amb les dades de dadesUsuari.");
				logger.debug("Dades usuari getCodi: "+dadesUsuari.getCodi());
				logger.debug("Dades usuari getNomSencer: "+dadesUsuari.getNomSencer());
				logger.debug("Dades usuari getNif: "+dadesUsuari.getNif());
				logger.debug("Dades usuari getEmail: "+dadesUsuari.getEmail());
				usuari = usuariRepository.save(
						UsuariEntity.getBuilder(
								codiUsuariLowerCase,
								dadesUsuari.getNomSencer(),
								dadesUsuari.getNif(),
								dadesUsuari.getEmail(),
								getIdiomaPerDefecte()).build());
			} else {
				if (comprovaAmbUsuariPlugin) {
					throw new NotFoundException(auth.getName(), DadesUsuari.class);
				} else {
					logger.debug("GUARDAM NOU usuari a BBDD amb les dades de auth.");
					logger.debug("auth.getName(): "+auth.getName());
					usuari = usuariRepository.save(
							UsuariEntity.getBuilder(
									codiUsuariLowerCase,
									auth.getName(),
									null,
									null,
									getIdiomaPerDefecte()).build());
				}
			}
		} else {
			if (dadesUsuari != null) {
				logger.debug("ACTUALITZAM USUARI "+usuari.getCodi()+" a BBDD amb les dades de dadesUsuari.");
				logger.debug("Dades usuari getNomSencer: "+dadesUsuari.getNomSencer());
				logger.debug("Dades usuari getNif: "+dadesUsuari.getNif());
				logger.debug("Dades usuari getEmail: "+dadesUsuari.getEmail());
				usuari.update(
						dadesUsuari.getNomSencer(),
						dadesUsuari.getNif(),
						dadesUsuari.getEmail());
			} else {
				if (comprovaAmbUsuariPlugin) {
					throw new NotFoundException(auth.getName(), DadesUsuari.class);
				}
			}
		}
	}

	@Transactional(readOnly = true)
	@Override
	public UsuariDto getUsuariActual() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		logger.debug("Obtenint usuari actual");
		return toUsuariDtoAmbRols(
				usuariRepository.getReferenceById(auth.getName()));
	}

	// Sense @Transactional: es crida a cada petició i, mentre no passen els 5 minuts del llindar, el helper
	// retorna sense tocar la BD. Així no s'obre cap transacció (ni s'agafa connexió del pool) innecessàriament;
	// el save del repositori ja és transaccional.
	@Override
	public void actualitzarDarreraActivitatUsuariActual() {
		usuarisRefreshHelper.refreshCurrentUser();
	}

	@Transactional
	@Override
	public void setRolUsuariActual(String rolActual) {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			logger.debug("Actualitzant rol de usuari actual");
			UsuariEntity usuari = usuariRepository.getReferenceById(auth.getName());
			usuari.updateRolActual(rolActual);
			cacheHelper.evictCountAnotacionsPendents(usuari.getCodi());
		} catch (Exception ex) {
			ex.printStackTrace();
			System.out.println(ex.getMessage());
		}
	}

	@Transactional
	@Override
	public void setInformacioExpedientExpandit(boolean informacioExpedientExpandit) {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			logger.debug("Actualitzant informacio_expedient_expandit de usuari actual");
			UsuariEntity usuari = usuariRepository.getReferenceById(auth.getName());
			usuari.updateInformacioExpedientExpandit(informacioExpedientExpandit);
		} catch (Exception ex) {
			logger.error("Error actualitzant expedient expandit", ex);
			throw ex;
		}
	}

	@Transactional
	@Override
	public void setEntitatActual(Long entitatId) {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			logger.debug("Actualitzant entitat actual de l'usuari: " + auth.getName());

			UsuariEntity usuari = usuariRepository.getReferenceById(auth.getName());

			// Lògica d'actualització
			if (entitatId != null) {
				EntitatEntity entitat = entitatRepository.getReferenceById(entitatId);
				usuari.updateEntitatActual(entitat);
			} else {
				usuari.updateEntitatActual(null);
			}

		} catch (Exception ex) {
			// logger.error("Error en actualitzar l'entitat actual de l'usuari", ex);
			ex.printStackTrace();
			System.out.println(ex.getMessage());
		}
	}

	@Transactional
	@Override
	public UsuariDto updateUsuariActual(UsuariDto dto) {
		logger.debug("Actualitzant configuració de usuari actual");
		UsuariEntity usuari = usuariRepository.getReferenceById(dto.getCodi());

		// Només el perfil JSP fa servir aquest mètode i no gestiona l'interruptor global de correus (es gestiona
		// des del perfil REACT): es conserva el valor desat. Abans s'hi desava false i desar el perfil JSP
		// desactivava tots els correus de l'usuari sense que ho pogués veure.
		boolean rebreEmailsGlobal = usuari.isRebreEmailsGlobal();
		// Amb el global desactivat el formulari deshabilita la resta d'interruptors de correu i no els envia:
		// es conserven els valors desats.
		boolean rebreEmailsAgrupats = rebreEmailsGlobal ? dto.isRebreEmailsAgrupats() : usuari.isRebreEmailsAgrupats();
		boolean rebreAvisosNovesAnotacions = rebreEmailsGlobal ? dto.isRebreAvisosNovesAnotacions() : usuari.isRebreAvisosNovesAnotacions();
		boolean rebreEmailsCanviEstatRevisio = rebreEmailsGlobal ? dto.isRebreEmailsCanviEstatRevisio() : usuari.isRebreEmailsCanviEstatRevisio();

		usuari.update(
				dto.getEmailAlternatiu(),
				dto.getIdioma(),
				rebreEmailsGlobal,
				rebreEmailsAgrupats,
				rebreAvisosNovesAnotacions,
				rebreEmailsCanviEstatRevisio,
				dto.getNumElementsPagina(),
				dto.isExpedientListDataDarrerEnviament(),
				dto.isExpedientListAgafatPer(),
				dto.isExpedientListInteressats(),
				dto.isExpedientListComentaris(),
				dto.isExpedientListGrup(),
				dto.getProcedimentId() != null ? metaExpedientRepository.getReferenceById(dto.getProcedimentId()) : null,
				dto.getVistaActual(),
				dto.isExpedientExpandit(),
				dto.getEntitatPerDefecteId() != null ? entitatRepository.getReferenceById(dto.getEntitatPerDefecteId()) : null,
				dto.getVistaMoureActual(),
				dto.getInterficieUsuari());

		return toUsuariDtoAmbRols(usuari);
	}

	@Transactional(readOnly = true)
	@Override
	public UsuariDto findUsuariAmbCodi(String codi) {
		logger.debug("Obtenint usuari amb codi (codi=" + codi + ")");
		return conversioTipusHelper.convertir(usuariRepository.findById(codi).get(), UsuariDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<UsuariDto> findUsuariAmbText(String text) {
		logger.debug("Consultant usuaris amb text (text=" + text + ")");
		return usuariHelper.findUsuariAmbText(text);
	}

	@Transactional(readOnly = true)
	@Override
	public UsuariDto findUsuariCarrecAmbCodiDades(String nifOrCarrec) {
		return usuariHelper.findUsuariCarrecAmbCodiDades(nifOrCarrec);
	}

	@Transactional(readOnly = true)
	@Override
	public UsuariDto findUsuariAmbCodiDades(String codi) {
		logger.debug("Obtenint usuari amb codi (codi=" + codi + ")");
		//Cercar primer a BBDD, sino al plugin, sempre per NIF, y sense guardarlo a BBDD RIPEA.
		UsuariDto usuariDto = usuariHelper.getUsuariResponsableByNif(codi);
		return usuariDto;
	}

	@Transactional(readOnly = true)
	@Override
	public List<UsuariDto> findUsuariAmbTextDades(String text) {
		logger.debug("Consultant usuaris amb text (text=" + text + ")");
		return conversioTipusHelper.convertirList(
				pluginHelper.findAmbFiltre(text),
				UsuariDto.class);
	}

	@Override
	public List<IntegracioDto> integracioFindAll() {
		logger.debug("Consultant les integracions");
		return integracioHelper.findAll();
	}

	@Override
	public List<IntegracioAccioDto> integracioFindDarreresAccionsByCodi(String codi) {
		logger.debug("Consultant les darreres accions per a la integració (codi=" + codi + ")");
		return integracioHelper.findAccionsByIntegracioCodi(codi, null);
	}

	@Override
	public PaginaDto<IntegracioAccioDto> integracioFindDarreresAccionsByCodiPaginat(String codi, PaginacioParamsDto params, IntegracioFiltreDto filtre) {

		logger.debug("Consultant les darreres accions per a la integració (codi=" + codi + ")");
		List<IntegracioAccioDto> accions = integracioHelper.findAccionsByIntegracioCodi(codi, filtre);
		if (accions == null || accions.isEmpty()) {
			return new PaginaDto<>();
		}

		List<List<IntegracioAccioDto>> pagines = paginacioHelper.getPages(accions, params.getPaginaTamany());
		PaginaDto<IntegracioAccioDto> pagina = paginacioHelper.toPaginaDto(pagines.get(params.getPaginaNum()), null);
		pagina.setContingut(pagines.get(params.getPaginaNum()));
		return paginacioHelper.prepararPagina(pagina, pagines, accions);
	}

	@Override
	public List<IntegracioAccioDto> getLastIntegracions(IntegracioCodiEnum codiIntegracio, int numElements) {
		// Abans es carregaven totes les accions de la integració (amb els CLOB) per quedar-se'n numElements
		return integracioHelper.findDarreresAccionsByIntegracioCodi(codiIntegracio.name(), numElements);
	}

	@Override
	public IntegracioAccioDto integracioFindOne(Long id) {
		logger.debug("Consultant el detall d'una acció d'integració (id=" + id + ")");
		return integracioHelper.findOne(id);
	}

	@Override
	public void excepcioSave(String uri, Throwable exception) {
		try {
			logger.debug("Emmagatzemant excepció (exception=" + exception + ")");
			excepcioLogHelper.addExcepcio(uri, exception);
		} catch (Exception e) {
			logger.error("Error al guardar excepció al monitor d'excepcions.", e);
			logger.error("Excepció no guardada:", exception);
		}
	}

	@Override
	public ExcepcioLogDto excepcioFindOne(Long index) {
		logger.debug("Consulta d'una excepció (index=" + index + ")");
		return excepcioLogHelper.findAll().get(index.intValue());
	}

	@Override
	public List<ExcepcioLogDto> excepcioFindAll() {
		logger.debug("Consulta de les excepcions disponibles");
		return excepcioLogHelper.findAll();
	}

	@Override
	public PaginaDto<ExcepcioLogDto> excepcioFindPage(PaginacioParamsDto params) {
		logger.debug("Consulta paginada de les excepcions disponibles");
		List<ExcepcioLogDto> excepcions = excepcioLogHelper.findAll();
		if (excepcions == null || excepcions.isEmpty()) {
			return new PaginaDto<>();
		}
		List<List<ExcepcioLogDto>> pagines = paginacioHelper.getPages(excepcions, params.getPaginaTamany());
		int paginaNum = Math.min(params.getPaginaNum(), pagines.size() - 1);
		PaginaDto<ExcepcioLogDto> pagina = paginacioHelper.toPaginaDto(pagines.get(paginaNum), null);
		pagina.setContingut(pagines.get(paginaNum));
		return paginacioHelper.prepararPagina(pagina, pagines, excepcions);
	}

	@Override
	public List<String> permisosFindRolsDistinctAll() {
		logger.debug("Consulta dels rols definits a les ACLs");
		List<String> rolsAcls = cacheHelper.rolsDisponiblesEnAcls();


		List<GrupEntity> grups = grupRepository.findAll();
		List<String> grupRols = new ArrayList<>();
		if (grups != null) {
			for (GrupEntity grup : grups) {
				grupRols.add(grup.getCodi());
			}
		}
		rolsAcls.addAll(grupRols);
		return rolsAcls;
	}
	@Override
	public void evictRolsDisponiblesEnAcls() {
		logger.debug("Evict rols disponibles en ACLs");
		cacheHelper.evictRolsDisponiblesEnAcls();
	}

	@Override
	public void evictRolsPerUsuari(String usuariCodi) {
		logger.debug("Evict rols per usuari");
		cacheHelper.evictFindRolsAmbCodi(usuariCodi);
	}

	@Override
	public void evictCountAnotacionsPendents(String usuariCodi) {
		logger.debug("Evict count anotacions per usuari");
		cacheHelper.evictCountAnotacionsPendents( usuariCodi);
	}

	@Override
	public void evictCachesUsuariActual() {
		String usuariCodi = SecurityContextHolder.getContext().getAuthentication().getName();
		logger.debug("Evict de les caches dependents dels rols de l'usuari (usuariCodi=" + usuariCodi + ")");
		cacheHelper.evictCachesUsuari(usuariCodi);
	}

	@Override
	public String propertyBaseUrl() {
		logger.debug("Consulta de la propietat base URL");
		return configHelper.getConfig(PropertyConfig.BASE_URL);
	}

	@Override
	public Properties propertiesFindByGroup(String codiGrup) {
		logger.debug("Consulta del valor de les properties d'un grup (" +
				"codi grup=" + codiGrup + ")");
		return configHelper.getPropertiesByGroup(codiGrup);
	}

	@Override
	public String propertyFindByNom(String nom) {
		logger.debug("Consulta del valor del propertat amb nom");
		return configHelper.getConfig(nom);
	}

	@Override
	@Transactional(readOnly = true)
	public Properties getConfigs(List<String> keys) {
		logger.debug("Consulta en bloc del valor de " + (keys != null ? keys.size() : 0) + " propietats");
		return configHelper.getConfigs(keys);
	}

	@Override
	public Boolean propertyBooleanFindByKey(String key) {
		logger.debug("Consulta del valor del propietat boolea amb key");
		return configHelper.getAsBoolean(key);
	}

	@Override
	@Deprecated
	public boolean propertyBooleanFindByKey(String key, boolean defaultValueIfNull) {
		logger.debug("Consulta del valor del propietat boolea amb key");
		return configHelper.getAsBoolean(key);
	}


	@Override
	public boolean mostrarLogsRendiment() {
		return cacheHelper.mostrarLogsRendiment();
	}

	@Override
	public boolean mostrarLogsCercadorAnotacio() {
		return cacheHelper.mostrarLogsCercadorAnotacio();
	}

	@Override
	public boolean getBooleanJbossProperty(
			String key,
			boolean defaultValueIfNull) {
		String property = configHelper.getEnvironmentProperty(key, null);
		if (property != null) {
			return Boolean.parseBoolean(property);
		} else {
			return defaultValueIfNull;
		}
	}

	@Transactional(readOnly = true)
	@Override
	public Long getProcedimentPerDefecte(Long entitatId, String rolActual) {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		UsuariEntity usuari = usuariRepository.getReferenceById(auth.getName());

		Long procId = null;
		if (usuari.getProcediment() != null) {
			List<MetaExpedientEntity> metaExpedientsEnt = metaExpedientHelper.findAmbPermis(
					entitatId,
					ExtendedPermission.READ,
					true,
					null,
					RolHelper.isAdminEntitat(rolActual),
					RolHelper.isAdminOrgan(rolActual),
					null,
					false);

			for (MetaExpedientEntity metaExpedientEntity : metaExpedientsEnt) {
				if (metaExpedientEntity.getId().equals(usuari.getProcediment().getId())) {
					procId = metaExpedientEntity.getId();
				}
			}
		}

		return procId;
	}

	private UsuariDto toUsuariDtoAmbRols(
			UsuariEntity usuari) {
		UsuariDto dto = conversioTipusHelper.convertir(
				usuari,
				UsuariDto.class);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth.getAuthorities() != null) {
			String[] rols = new String[auth.getAuthorities().size()];
			int index = 0;
			for (GrantedAuthority grantedAuthority: auth.getAuthorities()) {
				rols[index++] = grantedAuthority.getAuthority();
			}
			dto.setRols(rols);
		}
		dto.setProcedimentId(usuari.getProcediment() != null ? usuari.getProcediment().getId() : null);
		dto.setEntitatPerDefecteId(usuari.getEntitatPerDefecte() != null ? usuari.getEntitatPerDefecte().getId() : null);
		dto.setActiu(usuari.isActiu());
		return dto;
	}

	@Override
	public boolean doesCurrentUserHasRol(String rolToCheck) {
		return RolHelper.doesCurrentUserHasRol(rolToCheck);
	}

	private String getIdiomaPerDefecte() {
		return configHelper.getConfig(PropertyConfig.IDIOMA_DEFECTE);
	}

	@Override
	public List<String> findUsuarisCodisAmbRol(String rol) {
		List<DadesUsuari> dadesUsuaris = pluginHelper.dadesUsuariFindAmbGrup(rol);
		List<String> codisUsuaris = new ArrayList<>();
		for (DadesUsuari dadesUsuari : dadesUsuaris) {
			codisUsuaris.add(dadesUsuari.getCodi());
		}
		return codisUsuaris;
	}


    @Override
    @Transactional
	public String getValueForOrgan(
			String entitatCodi,
			String organCodi,
			String keyGeneral) {
		return configHelper.getValueForOrgan(
				entitatCodi,
				organCodi,
				keyGeneral);
	}

    @Override
    @Transactional(readOnly = true)
    public Properties getAllPropertiesOrganOrEntitatOrGeneral(String entitatCodi, String organCodi) {
        return configHelper.getAllPropertiesOrganOrEntitatOrGeneral(entitatCodi, organCodi);
    }

    @Override
    @Transactional(readOnly = true)
    public Properties getAllPropertiesEntitatOrGeneral(String entitatCodi) {
        return configHelper.getAllPropertiesEntitatOrGeneral(entitatCodi);
    }

    @Override
    @Transactional(readOnly = true)
    public Properties getGroupPropertiesEntitatOrGeneral(String groupCode, String entitatCodi) {
        return configHelper.getGroupPropertiesEntitatOrGeneral(groupCode, entitatCodi);
    }

    @Override
    @Transactional(readOnly = true)
    public Properties getGroupPropertiesOrganOrEntitatOrGeneral(String groupCode, String entitatCodi, String organCodi) {
    	 return configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(groupCode, entitatCodi, organCodi);
    }

	@Override
	@Transactional(readOnly = true)
	public GenericDto integracioDiagnostic(String codi, DiagnosticFiltreDto filtre) {
		return pluginHelper.integracioDiagnostic(codi, filtre);
	}

	 /**
	  * Canvi de codi d'usuari. Sense transacció: cada fase té la seva (vegeu UsuariCanviCodiHelper).
	  * 1. Bloqueja els dos codis en una transacció pròpia i confirmada: ni l'un ni l'altre no poden fer cap
	  *    petició ni executar execucions massives mentre dura.
	  * 2. Espera el marge perquè acabin les peticions dels dos usuaris que ja estaven en curs.
	  * 3. Fa el canvi en una altra transacció, que en confirmar-se esborra l'usuari antic i, amb ell, el bloqueig.
	  * 4. Si no s'ha fet, desfà el bloqueig; si s'ha fet, esborra les caches dels dos codis, ja després del commit.
	  */
	 @Override
	 public Long updateUsuariCodi(String codiAnticEntrada, String codiNouEntrada) {
		 // Els codis es desen com els desa el login (en minúscules): un codi nou en majúscules crearia un usuari
		 // que no coincidiria mai amb el de l'inici de sessió.
		 String codiAntic = Utils.normalitzarCodiUsuari(codiAnticEntrada);
		 String codiNou = Utils.normalitzarCodiUsuari(codiNouEntrada);
		 if (codiAntic == null || codiNou == null) {
			 throw new ValidationException(messageHelper.getMessage("usuari.codi.format.error"));
		 }
		 if (codiAntic.equals(codiNou)) {
			 // Mateix codi: no hi ha res a canviar. Si es continués, s'acabaria esborrant l'usuari.
			 logger.info("Canvi de codi d'usuari sense efecte: el codi antic i el nou són el mateix (" + codiAntic + ")");
			 return 0l;
		 }
		 String codiUsuariActual = Utils.normalitzarCodiUsuari(SecurityContextHolder.getContext().getAuthentication().getName());
		 if (codiAntic.equals(codiUsuariActual)) {
			 throw new ValidationException(messageHelper.getMessage("usuari.antic.es.actual"));
		 }
		 if (codiNou.equals(codiUsuariActual)) {
			 // El bloqueig del codi nou deixaria fora de l'aplicació qui fa el canvi
			 throw new ValidationException(messageHelper.getMessage("usuari.nou.es.actual"));
		 }
		 UsuariCanviCodiHelper.Bloqueig bloqueig = usuariCanviCodiHelper.bloquejar(codiAntic, codiNou);
		 usuariCanviCodiHelper.activarBloqueig(bloqueig);
		 boolean fet = false;
		 try {
			 Thread.sleep(UsuariCanviCodiHelper.MARGE_MS);
			 Long registresModificats = self.executarCanviCodi(bloqueig);
			 fet = true;
			 usuariCanviCodiHelper.netejarCachesCanviFet(bloqueig);
			 return registresModificats;
		 } catch (InterruptedException ex) {
			 Thread.currentThread().interrupt();
			 throw new RuntimeException("S'ha interromput el canvi de codi d'usuari " + codiAntic + " -> " + codiNou, ex);
		 } finally {
			 if (!fet) {
				 try {
					 usuariCanviCodiHelper.desbloquejar(bloqueig);
				 } catch (Exception ex) {
					 logger.error("No s'ha pogut desfer el bloqueig del canvi de codi d'usuari " + codiAntic + " -> " + codiNou
							 + ": caducarà sol als " + (UsuariCanviCodiHelper.CADUCITAT_MS / 60000) + " minuts", ex);
				 }
			 }
			 usuariCanviCodiHelper.desactivarBloqueig(bloqueig);
		 }
	 }

	 /**
	  * Transacció del canvi de codi (només per a updateUsuariCodi, a través del proxy). Si queda alguna taula amb
	  * FK cap a l'usuari antic sense actualitzar, en esborrar-lo falla el commit i no s'aplica res.
	  */
	 @Transactional(propagation = Propagation.REQUIRES_NEW, timeout = UsuariCanviCodiHelper.TIMEOUT_CANVI_S)
	 public Long executarCanviCodi(UsuariCanviCodiHelper.Bloqueig bloqueig) {
		 String codiAntic = bloqueig.getCodiAntic();
		 String codiNou = bloqueig.getCodiNou();
		 usuariCanviCodiHelper.comprovarAbansDelCanvi(bloqueig);
		 Long registresModificats = 0l;
		 UsuariEntity usuariAntic = usuariRepository.findByCodi(codiAntic);
		 createOrUpdateUsuari(codiNou, usuariAntic);
		 //Actualitzam la informació de auditoria de les taules:
		 registresModificats += updateUsuariAuditoria(codiAntic, codiNou);
		 // Actualitazam els permisos assignats per ACL
		 registresModificats += updateUsuariPermisos(codiAntic, codiNou);
		 //Actualitzam les referencis a l'usuari a taules:
		 registresModificats += updateUsuariReferencies(codiAntic, codiNou);
		 //Eliminam l'usuari antic
		 usuariRepository.delete(usuariAntic);
		 // Historial a l'usuari nou. L'esborrat de l'antic, que es fa efectiu aquí, treu el bloqueig dels dos codis.
		 usuariCanviCodiHelper.registrarCanviFet(bloqueig);
		 return registresModificats;
	 }

	 private Long updateUsuariAuditoria(String codiAntic, String codiNou) {
		 Long registresModificats = 0l;
		 registresModificats += alertaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_ALERTA **
		 registresModificats += avisRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_AVIS **
		 registresModificats += configRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_CONFIG **
		 registresModificats += consultaPinbalRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_CONSULTA_PINBAL **
		 registresModificats += contingutRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_CONTINGUT **
		 registresModificats += contingutLogRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_CONT_LOG **
		 registresModificats += contingutMovimentRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_CONT_MOV **
		 registresModificats += dadaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_DADA **
		 registresModificats += documentEnviamentInteressatRepository.updateUsuariAuditoriaDocEnv(codiAntic, codiNou);//IPA_DOCUMENT_ENVIAMENT **
		 registresModificats += dispositiuEnviamentRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_DOCUMENT_ENVIAMENT_DIS **
		 registresModificats += documentEnviamentInteressatRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_DOCUMENT_ENVIAMENT_INTER **
		 registresModificats += dominiRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_DOMINI **
		 registresModificats += emailPendentEnviarRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EMAIL_PENDENT_ENVIAR **
		 registresModificats += entitatRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_ENTITAT **
		 registresModificats += excepcioLogResourceRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXCEPCIO_LOG
		 registresModificats += execucioMassivaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXECUCIO_MASSIVA **
		 registresModificats += expedientComentariRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXP_COMMENT **
		 registresModificats += expedientEstatRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXPEDIENT_ESTAT **
		 registresModificats += expedientOrganPareRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXPEDIENT_ORGANPARE **
		 registresModificats += expedientPeticioRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXPEDIENT_PETICIO **
		 registresModificats += expedientTascaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXPEDIENT_TASCA **
		 registresModificats += expedientTascaComentariRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_EXP_TASCA_COMMENT **
		 registresModificats += fluxFirmaUsuariRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_FLUX_FIRMA_USUARI **
		 registresModificats += grupRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_GRUP **
		 registresModificats += entitatRepository.updateUsuariAuditoriaHistoric(codiAntic, codiNou);//IPA_HISTORIC **
		 registresModificats += integracioResourceRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_INTEGRACIO_ACCIO
		 registresModificats += interessatRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_INTERESSAT **
		 registresModificats += interessatGrupRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_INTERESSAT_GRUP
		 registresModificats += execucioMassivaContingutRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_MASSIVA_CONTINGUT **
		 registresModificats += metaDadaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METADADA **
		 registresModificats += metaDocumentFluxPortafibRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METADOCUMENTFLUX
		 registresModificats += metaExpedientComentariRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXP_COMMENT **
		 registresModificats += metaExpedientCarpetaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXPEDIENT_CARPETA **
		 registresModificats += metaExpedientOrganGestorRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXP_ORGAN **
		 registresModificats += metaExpedientSequenciaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXP_SEQ **
		 registresModificats += metaExpedientTascaRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXP_TASCA **
		 registresModificats += metaExpedientTascaValidacioRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METAEXP_TASCA_VALIDACIO **
		 registresModificats += metaNodeRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_METANODE **
		 registresModificats += metaNodeRepository.updateUsuariAuditoriaMetaDada(codiAntic, codiNou);//IPA_METANODE_METADADA **
		 registresModificats += organGestorRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_ORGAN_GESTOR **
		 registresModificats += pinbalServeiRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_PINBAL_SERVEI
		 registresModificats += portafirmesBlockRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_PORTAFIRMES_BLOCK **
		 registresModificats += portafirmesBlockInfoRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_PORTAFIRMES_BLOCK_INFO **
		 registresModificats += registreRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_REGISTRE **
		 registresModificats += registreAnnexRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_REGISTRE_ANNEX **
		 registresModificats += registreInteressatRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_REGISTRE_INTERESSAT **
		 registresModificats += tipusDocumentalRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_TIPUS_DOCUMENTAL **
		 registresModificats += urlInstruccioRepository.updateUsuariAuditoria(codiAntic, codiNou);//IPA_URL_INSTRUCCIO **
		 return registresModificats;
	 }

	 private Long updateUsuariPermisos(String codiAntic, String codiNou) {
		 Long registresModificats = 0l;
		 // Fusió (el codi nou ja té SID): es mouen els permisos i els objectes de l'antic al SID del nou i
		 // s'esborra el SID antic. Si el nou no té SID, aquestes consultes no fan res i el SID es reanomena.
		 registresModificats += aclSidRepository.esborrarEntradesDuplicadesFusio(codiAntic, codiNou);
		 registresModificats += aclSidRepository.moureEntradesFusio(codiAntic, codiNou);
		 registresModificats += aclSidRepository.mourePropietariFusio(codiAntic, codiNou);
		 registresModificats += aclSidRepository.esborrarSidAnticFusio(codiAntic, codiNou);
		 registresModificats += aclSidRepository.updateUsuariPermis(codiAntic, codiNou);
	 	return registresModificats;
	 }

	 private Long updateUsuariReferencies(String codiAntic, String codiNou) {
		 Long registresModificats = 0l;
		 registresModificats += expedientRepository.updateAgaftPer(codiAntic, codiNou);
		 // Fusió: cada esborrat va just abans de l'UPDATE que, sense ell, crearia duplicats o un mateix usuari en
		 // dos papers d'una tasca. Si el codi nou no existia, no esborren res.
		 registresModificats += expedientRepository.updateExpTascaTreureDelegacioFusio(codiAntic, codiNou);
		 registresModificats += expedientRepository.updateExpTasca(codiAntic, codiNou);
		 registresModificats += expedientRepository.deleteExpTascaObservadorResponsableFusio(codiAntic, codiNou);
		 registresModificats += expedientRepository.deleteExpTascaResponsableDuplicatFusio(codiAntic, codiNou);
		 registresModificats += expedientRepository.updateExpTascaResponsable(codiAntic, codiNou);
		 registresModificats += expedientRepository.deleteExpTascaObservadorDuplicatFusio(codiAntic, codiNou);
		 registresModificats += expedientRepository.updateExpTascaObservador(codiAntic, codiNou);
		 registresModificats += expedientEstatRepository.updateExpEstatResponsable(codiAntic, codiNou);
		 registresModificats += contingutMovimentRepository.updateRemitentCodi(codiAntic, codiNou);
		 registresModificats += expedientRepository.deleteExpSeguidorDuplicatFusio(codiAntic, codiNou);
		 registresModificats += expedientRepository.updateExpSeguidorCodi(codiAntic, codiNou);
		 registresModificats += expedientRepository.updateExpPeticio(codiAntic, codiNou);
		 registresModificats += fluxFirmaUsuariRepository.updateUsuariCodi(codiAntic, codiNou);
		 registresModificats += historicUsuariRepository.updateUsuariCodi(codiAntic, codiNou);
		 registresModificats += viaFirmaUsuariRepository.updateUsuariViaFirma(codiAntic, codiNou);
		 registresModificats += metaExpedientTascaRepository.updateUsuariResponsable(codiAntic, codiNou);
		 registresModificats += carpetaRepository.updateResponsableRestriccio(codiAntic, codiNou);//IPA_CARPETA (FK)
		 registresModificats += carpetaRepository.deleteUsuariRestriccioDuplicatFusio(codiAntic, codiNou);
		 registresModificats += carpetaRepository.updateUsuariRestriccio(codiAntic, codiNou);//IPA_CARPETA_USUARI_REL (FK)
		 registresModificats += execucioMassivaRepository.updateCancelacioUsuari(codiAntic, codiNou);//IPA_EXECUCIO_MASSIVA
		 registresModificats += usuariRepository.updateBaixaUsuari(codiAntic, codiNou);//IPA_USUARI
		 registresModificats += explotacioDimensioRepository.updateUsuariCodi(codiAntic, codiNou);//IPA_EXPLOT_DIM
		 return registresModificats;
	 }

	 private String createOrUpdateUsuari(String codiNou, UsuariEntity usuariAntic) {
		 Long t0 = System.currentTimeMillis();
		 UsuariEntity usuariNou = usuariRepository.findByCodi(codiNou);
		 boolean creat = false;
		 if (usuariNou==null) {
			 usuariNou = UsuariEntity.getBuilder(
					 codiNou,
					 usuariAntic.getNom(),
					 usuariAntic.getNif(),
					 usuariAntic.getEmail(),
					 usuariAntic.getIdioma()).build();
			 // L'estat d'alta i l'activitat només es copien si l'usuari nou no existia: si ja existeix,
			 // és el que s'està fent servir i es conserva el seu.
			 usuariNou.copiarEstatAlta(usuariAntic);
			 // El codi és assignat i la versió és primitiva: Spring Data no el considera nou i fa merge(),
			 // que retorna una altra instància. Cal continuar amb la retornada (la gestionada), o els canvis
			 // següents no es desarien.
			 usuariNou = usuariRepository.saveAndFlush(usuariNou);
			 usuariRepository.copiarDarreraActivitat(usuariAntic.getCodi(), codiNou);
			 creat = true;
		 }
		 // Les preferències de l'antic prevalen sempre, també en una fusió (decisió funcional del 07/12/2026)
		 usuariNou.update(
				 usuariAntic.getEmailAlternatiu(),
				 usuariAntic.getIdioma(),
                 usuariAntic.isRebreEmailsGlobal(),
				 usuariAntic.isRebreEmailsAgrupats(),
				 usuariAntic.isRebreAvisosNovesAnotacions(),
				 usuariAntic.isRebreEmailsCanviEstatRevisio(),
				 usuariAntic.getNumElementsPagina(),
				 usuariAntic.isExpedientListDataDarrerEnviament(),
				 usuariAntic.isExpedientListAgafatPer(),
				 usuariAntic.isExpedientListInteressats(),
				 usuariAntic.isExpedientListComentaris(),
				 usuariAntic.isExpedientListGrup(),
				 usuariAntic.getProcediment(),
				 usuariAntic.getVistaActual(),
				 usuariAntic.isExpedientExpandit(),
				 usuariAntic.getEntitatPerDefecte(),
				 usuariAntic.getVistaMoureActual(),
				 usuariAntic.getInterficieUsuari());

		 usuariNou.copiarPreferencies(usuariAntic);

		 usuariNou.setInicialitzat(usuariAntic.isInicialitzat());
		 usuariNou.setRolActual(usuariAntic.getRolActual());
		 usuariNou.setVersion(usuariAntic.getVersion());

		 if (creat) {
			return "<li>Creat nou usuari '"+codiNou+"' en "+(System.currentTimeMillis()-t0)+" ms.</li>";
		 } else {
			return "<li>Actualitzat usuari existent '"+codiNou+"' en "+(System.currentTimeMillis()-t0)+" ms.</li>";
		 }
	}

	private static final Logger logger = LoggerFactory.getLogger(AplicacioServiceImpl.class);

	@Override
	public MeterRegistry getMeterRegistry() {
		return applicationHelper.getMeterRegistry();
	}

	@Override
    public String getMetriquesJSON() throws Exception {
		return applicationHelper.getMetriquesJSON();
	}

	@Override
	public void stopTimer(Sample sample, String metricCode, String... tags) {
		applicationHelper.stopTimer(sample, metricCode, tags);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> getPortafirmesEliminats() {
		return documentPortafirmesRepository.findFirmaPendentDocumentEliminat();
	}

	@Override
	@Transactional
	public String executePortafirmesEliminat(Long portafirmesDocIs) throws Exception {

		String resultat = "";

		try {
			DocumentPortafirmesEntity dpe = documentPortafirmesRepository.findById(portafirmesDocIs).get();
			String rolActual = configHelper.getRolActual();
			firmaPortafirmesHelper.portafirmesCancelar(
					dpe.getDocument().getEntitat().getId(),
					dpe.getDocument(),
					rolActual!=null?rolActual:BaseConfig.ROLE_ADMIN);
			resultat+="Cancelada la firma pendent del document "+dpe.getDocument().getNom()+"</br>";
		} catch (ValidationException vEx) {
			resultat+=vEx.getMessage()+"</br>";
		} catch (SistemaExternException seEx) {
			resultat+=seEx.getMessage()+"</br>";
		} catch (Exception ex) {
			throw new Exception("Error al cancelar la firma pendent del document esborrat="+portafirmesDocIs+": "+ex.getMessage());
		}

		return resultat;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> getTasquesComanda() {
		return expedientTascaRepository.findTasquesPendents();
	}

	@Override
	@Transactional
	public String executeTascaComanda(Long tascaId) throws Exception {

		String resultat = "";

		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {
			try {
				pluginHelper.comandaTascaSendNoLog(expedientTascaRepository.findById(tascaId).get());
				resultat+="Enviada a Comanda tasca amb id="+tascaId+"</br>";
			} catch (Exception ex) {
				throw new Exception("Error al enviar a Comanda tasca amb id="+tascaId+": "+ex.getMessage());
			}
		} else {
			throw new Exception("El plugin de comanda no esta actiu.");
		}

		return resultat;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> getAvisosComanda() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MONTH, -3);
		LocalDateTime ldt = LocalDateTime.ofInstant(cal.toInstant(), cal.getTimeZone().toZoneId());
		return expedientRepository.findNotEsborratDarrersMesos(ldt);
	}

	@Override
	@Transactional
	public String executeAvisComanda(Long expedientId) throws Exception {
		String resultat = "";
		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {
			try {
				List<ValidacioErrorDto> errors = cacheHelper.findErrorsValidacioPerNode(expedientId);
				if (errors!=null && errors.size()>0) {
					pluginHelper.comandaAvisSendNoLog(expedientRepository.findById(expedientId).get(), errors);
					resultat+=""+errors.size()+" avisos del expedient "+expedientId+" actualitzats a Comanda.";
				} else {
					resultat+="L'expedient "+expedientId+" no té avisos actius.";
				}
			} catch (Exception ex) {
				throw new Exception("Error al enviar a Comanda els avisos del expedient "+expedientId+": "+ex.getMessage());
			}
		} else {
			throw new Exception("El plugin de comanda no esta actiu.");
		}

		return resultat;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> getEntitatsSenseTipusDocumentals() {
		return entitatRepository.findAllIds();
	}

	@Override
	@Transactional
	public String executeCrearTipusDocumentalsEntitat(Long entitatId) throws Exception {
		try {
			EntitatEntity entitat = entitatRepository.findById(entitatId).get();
			tipusDocumentalHelper.crearTipusDocumentalsEntitat(entitat.getCodi());
			return "Tipus documentals creats per a l'entitat " + entitat.getCodi();
		} catch (Exception ex) {
			throw new Exception("Error al crear els tipus documentals per a l'entitat amb id=" + entitatId + ": " + ex.getMessage());
		}
	}

	@Override
	@Transactional(readOnly = true)
	public List<String> getConfigsAmbEntitat() {
		return configRepository.findKeysEntitatCodiNotNull();
	}

	@Override
	@Transactional
	public String executeEliminaConfigOrfe(String key) throws Exception {
		try {
			ConfigEntity config = configRepository.findByKey(key);
			if (config == null) {
				return "No existeix cap configuració amb la key=" + key;
			}
			String entitatCodi = config.getEntitatCodi();
			if (entitatCodi != null && entitatRepository.findByCodi(entitatCodi) == null) {
				configRepository.delete(config);
				return "Eliminada la configuració " + key + " de l'entitat inexistent " + entitatCodi;
			}
			return "";
		} catch (Exception ex) {
			throw new Exception("Error al eliminar la configuració orfe amb key=" + key + ": " + ex.getMessage());
		}
	}

    @Override
    @Transactional(readOnly = true)
    public List<Long> getExpedientsAmbCertificatRemesa() {
        return getExpedientsAmbCertificatRemesa(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getExpedientsAmbCertificatRemesa(Long darrerId) {
        return documentEnviamentInteressatRepository.findIdsAmbCertificatPendentIncorporar(
                MetaDocumentPerDefecteEnumDto.NOTIB_JUSTIFICANT_RECEPCIO.getCodi() + "_",
                darrerId != null ? darrerId : Long.MAX_VALUE);
    }

    /**
     * Executa la incorporació del certificat de remesa d'un enviament com a document del seu expedient.
     *
     * @param enviamentDestinatariId Identificador de l'enviament (destinatari de la notificació) a processar.
     * @return Missatge explicatiu de la feina feta, el mateix que es registra al log.
     * @throws Exception Si es produeix qualsevol error en el procés.
     */
    @Override
    @Transactional
    public String executeCertificatsRemesaExpedient(Long enviamentDestinatariId) throws Exception {
        try {
            DocumentEnviamentInteressatEntity enviamentIntEntity = documentEnviamentInteressatRepository.findById(enviamentDestinatariId)
                .orElseThrow(() -> new Exception("Notificació no trobada"));

            fixarEntitatElement(enviamentIntEntity.getNotificacio().getExpedient().getEntitat());
            return certificatRemesaHelper.crearDocumentsCertificatNotificacio(enviamentIntEntity);
        } catch (Exception ex) {
            // Es conserva la causa: el procés en segon pla distingeix per ella els errors de disponibilitat de NOTIB i l'Arxiu
            throw new Exception("Error al afegir els certificats de la enviament " + enviamentDestinatariId + ": " + ex.getMessage(), ex);
        }
    }

    /**
     * Obté els identificadors de les anotacions d'expedients oberts que tenen justificant de registre a l'Arxiu,
     * tant si ja s'ha incorporat com si no (si ja hi és, el procés el recol·loca a la carpeta del registre).
     */
    @Override
    @Transactional(readOnly = true)
    public List<Long> getExpedientsAmbJustificantRegistre() {
        return getExpedientsAmbJustificantRegistre(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getExpedientsAmbJustificantRegistre(Long darrerId) {
        return expedientPeticioRepository.findAnotacionsExpedientsObertsAmbJustificant(
                darrerId != null ? darrerId : Long.MAX_VALUE);
    }

    /**
     * Executa la incorporació del justificant de registre d'una anotació com a document del seu expedient.
     *
     * @param anotacioRegistreId Identificador de l'anotació de registre a processar.
     * @return Missatge explicatiu de la feina feta, el mateix que es registra al log.
     * @throws Exception Si es produeix qualsevol error en el procés.
     */
    @Override
    @Transactional
    public String executeJustificantsRegistreExpedient(Long anotacioRegistreId) throws Exception {
    	ExpedientPeticioEntity peticio = null;
        try {
        	peticio = expedientPeticioRepository.findById(anotacioRegistreId).orElse(null);
        	if (peticio != null && peticio.getExpedient() != null) {
        		fixarEntitatElement(peticio.getExpedient().getEntitat());
        	}
            return registreJustificantHelper.processarJustificantSegonPla(anotacioRegistreId, peticio);
        } catch (Exception ex) {
        	if (peticio!=null && peticio.getRegistre()!=null) {
        		throw new Exception("Error al afegir el justificant de registre de l'anotació " + peticio.getRegistre().getIdentificador() + ": " + ex.getMessage(), ex);
        	} else {
        		throw new Exception("Error al afegir el justificant de registre de l'anotació " + anotacioRegistreId + ": " + ex.getMessage(), ex);
        	}
        }
    }

    /**
     * Els plugins (NOTIB, Arxiu, gestor documental) llegeixen la configuració de l'entitat actual del fil. En els
     * processos en segon pla no hi ha cap petició web que la informi, i cada element pot ser d'una entitat diferent.
     */
    private void fixarEntitatElement(EntitatEntity entitat) {
        ConfigHelper.setEntitat(conversioTipusHelper.convertir(entitat, EntitatDto.class));
    }
}
