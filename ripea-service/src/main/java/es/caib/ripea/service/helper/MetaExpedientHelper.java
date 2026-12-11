package es.caib.ripea.service.helper;

import static es.caib.ripea.service.service.MetaExpedientServiceImpl.progresActualitzacio;

import java.io.PrintWriter;
import java.io.Serializable;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.Builder;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.caib.ripea.persistence.entity.AvisEntity;
import es.caib.ripea.persistence.entity.DominiEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientEstatEntity;
import es.caib.ripea.persistence.entity.GrupEntity;
import es.caib.ripea.persistence.entity.HistoricExpedientEntity;
import es.caib.ripea.persistence.entity.HistoricInteressatEntity;
import es.caib.ripea.persistence.entity.HistoricUsuariEntity;
import es.caib.ripea.persistence.entity.MetaDadaEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.MetaExpedientCarpetaEntity;
import es.caib.ripea.persistence.entity.MetaExpedientComentariEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.MetaExpedientOrganGestorEntity;
import es.caib.ripea.persistence.entity.MetaExpedientSequenciaEntity;
import es.caib.ripea.persistence.entity.MetaExpedientTascaEntity;
import es.caib.ripea.persistence.entity.MetaExpedientTascaValidacioEntity;
import es.caib.ripea.persistence.entity.MetaNodeEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.AvisRepository;
import es.caib.ripea.persistence.repository.DominiRepository;
import es.caib.ripea.persistence.repository.ExpedientEstatRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.GrupRepository;
import es.caib.ripea.persistence.repository.MetaDocumentRepository;
import es.caib.ripea.persistence.repository.MetaExpedientComentariRepository;
import es.caib.ripea.persistence.repository.MetaExpedientOrganGestorRepository;
import es.caib.ripea.persistence.repository.MetaExpedientRepository;
import es.caib.ripea.persistence.repository.MetaExpedientSequenciaRepository;
import es.caib.ripea.persistence.repository.MetaExpedientTascaRepository;
import es.caib.ripea.persistence.repository.MetaExpedientTascaValidacioRepository;
import es.caib.ripea.persistence.repository.MetaNodeRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.persistence.repository.historic.HistoricExpedientRepository;
import es.caib.ripea.persistence.repository.historic.HistoricInteressatRepository;
import es.caib.ripea.persistence.repository.historic.HistoricUsuariRepository;
import es.caib.ripea.service.helper.PermisosHelper.ObjectIdentifierExtractor;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ActualitzacioInfo;
import es.caib.ripea.service.intf.dto.ArbreDto;
import es.caib.ripea.service.intf.dto.ArbreJsonDto;
import es.caib.ripea.service.intf.dto.ArbreNodeDto;
import es.caib.ripea.service.intf.dto.AvisNivellEnumDto;
import es.caib.ripea.service.intf.dto.CrearReglaDistribucioEstatEnumDto;
import es.caib.ripea.service.intf.dto.CrearReglaResponseDto;
import es.caib.ripea.service.intf.dto.DominiDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatDto;
import es.caib.ripea.service.intf.dto.GrupDto;
import es.caib.ripea.service.intf.dto.LogTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDadaDto;
import es.caib.ripea.service.intf.dto.MetaDadaTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDocumentDto;
import es.caib.ripea.service.intf.dto.MetaExpedientAmbitEnumDto;
import es.caib.ripea.service.intf.dto.MetaExpedientCarpetaDto;
import es.caib.ripea.service.intf.dto.MetaExpedientCarpetaMinDto;
import es.caib.ripea.service.intf.dto.MetaExpedientDto;
import es.caib.ripea.service.intf.dto.MetaExpedientExportDto;
import es.caib.ripea.service.intf.dto.MetaExpedientFiltreDto;
import es.caib.ripea.service.intf.dto.MetaExpedientRevisioEstatEnumDto;
import es.caib.ripea.service.intf.dto.MetaExpedientTascaDto;
import es.caib.ripea.service.intf.dto.MetaExpedientTascaValidacioDto;
import es.caib.ripea.service.intf.dto.PaginacioParamsDto;
import es.caib.ripea.service.intf.dto.PermisDto;
import es.caib.ripea.service.intf.dto.ProcedimentDto;
import es.caib.ripea.service.intf.dto.ProgresActualitzacioDto;
import es.caib.ripea.service.intf.dto.StatusEnumDto;
import es.caib.ripea.service.intf.dto.TipusClassificacioEnumDto;
import es.caib.ripea.service.intf.dto.TipusProcedimentServeiEnum;
import es.caib.ripea.service.intf.exception.ExisteixenExpedientsEsborratsException;
import es.caib.ripea.service.intf.exception.ExisteixenExpedientsException;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.SistemaExternException;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.permission.ExtendedPermission;
import io.micrometer.core.instrument.Timer;

@Component
public class MetaExpedientHelper {

	@Autowired private MetaExpedientSequenciaRepository metaExpedientSequenciaRepository;
	@Autowired private MetaExpedientRepository metaExpedientRepository;
	@Autowired private MetaNodeRepository metaNodeRepository;
	@Autowired private OrganGestorRepository organGestorRepository;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private PermisosHelper permisosHelper;
    @Autowired private OrganGestorHelper organGestorHelper;
    @Autowired private MetaExpedientCarpetaHelper metaExpedientCarpetaHelper;
    @Autowired private MetaExpedientOrganGestorRepository metaExpedientOrganGestorRepository;
	@Autowired private ExpedientEstatRepository expedientEstatRepository;
	@Autowired private MetaExpedientTascaRepository metaExpedientTascaRepository;
	@Autowired private MetaExpedientTascaValidacioRepository metaExpedientTascaValidacioRepository;
	@Autowired private AvisRepository avisRepository;
    @Autowired private EmailHelper emailHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private DominiHelper dominiHelper;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private DistribucioReglaHelper distribucioReglaHelper;
	@Autowired private MessageHelper messageHelper;
	@Autowired private MetaExpedientComentariRepository metaExpedientComentariRepository;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private ValidacioCacheEvictHelper validacioCacheEvictHelper;
	@Autowired private MetaNodeHelper metaNodeHelper;
	@Autowired private MetaDocumentRepository metaDocumentRepository;
	@Autowired private ApplicationHelper applicationHelper;
	@Autowired private PaginacioHelper paginacioHelper;
	@Autowired private ExpedientRepository expedientRepository;
	@Autowired private DominiRepository dominiRepository;
    @Autowired private OrganGestorCacheHelper organGestorCacheHelper;
    @Autowired private MetaDocumentHelper metaDocumentHelper;
    @Autowired private MetaDadaHelper metaDadaHelper;
    @Autowired private ExpedientEstatHelper expedientEstatHelper;
    @Autowired private ContingutLogHelper contingutLogHelper;
	@Autowired private GrupHelper grupHelper;
	@Autowired private GrupRepository grupRepository;
	@Autowired private HistoricExpedientRepository historicExpedientRepository;
	@Autowired private HistoricInteressatRepository historicInteressatRepository;
	@Autowired private HistoricUsuariRepository historicUsuariRepository;
	@Autowired private UsuariRepository usuariRepository;

    public static final String PROCEDIMENT_ORGAN_NO_SYNC = "Hi ha procediments que pertanyen a òrgans no existents en l'organigrama actual";

    public CrearReglaResponseDto canviarEstatReglaDistribucio(Long metaExpedientId, boolean activa) {

		MetaExpedientEntity metaExpedient = metaExpedientRepository.findById(metaExpedientId).get();

		try {

			metaExpedient.updateCrearReglaDistribucio(CrearReglaDistribucioEstatEnumDto.PENDENT);

			CrearReglaResponseDto rearReglaResponseDto = distribucioReglaHelper.canviEstat(metaExpedient, activa);

			if (rearReglaResponseDto.getStatus() == StatusEnumDto.OK) {
				metaExpedient.updateCrearReglaDistribucio(CrearReglaDistribucioEstatEnumDto.PROCESSAT);
			} else {
				metaExpedient.updateCrearReglaDistribucioError(StringUtils.abbreviate(rearReglaResponseDto.getMsg(), 1024));
			}

			return rearReglaResponseDto;

		} catch (Exception e) {
			logger.error("Error al crear regla en distribucio ", e);
			metaExpedient.updateCrearReglaDistribucioError(StringUtils.abbreviate(e.getMessage() + ": " + ExceptionUtils.getStackTrace(e), 1024));

			return new CrearReglaResponseDto(StatusEnumDto.ERROR,
					ExceptionHelper.getRootCauseOrItself(e).getMessage());
		}
    }

    public String export(Long entitatId, Long metaExpedientId, Long organId) {

    	try {
	    	EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
	    	MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedientId, organId, true);

	    	MetaExpedientExportDto metaExpedientDto = exportToDto(entitat, metaExpedientEntity);

			ObjectMapper objectMapper = new ObjectMapper();
			String procedimentAsString = objectMapper.writeValueAsString(metaExpedientDto);
			logger.info(procedimentAsString);

			contingutLogHelper.logProcediment(
					metaExpedientEntity,
					LogTipusEnumDto.EXPORT_PROCED_JSON,
					metaExpedientEntity.getClassificacio(),
					metaExpedientEntity.getNom());

			return procedimentAsString;

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
    }

    private MetaExpedientExportDto exportToDto(EntitatEntity entitat, MetaExpedientEntity metaExpedientEntity) {
    	MetaExpedientExportDto metaExpedientDto = conversioTipusHelper.convertir(metaExpedientEntity, MetaExpedientExportDto.class);

    	//En el conversor tipus helper no inclou les validacions de les tasques
    	if (metaExpedientEntity.getTasques() != null) {
    		for (MetaExpedientTascaEntity tascaEntity : metaExpedientEntity.getTasques()) {
    			if (tascaEntity.getValidacions()!=null && tascaEntity.getValidacions().size()>0) {
    				for (MetaExpedientTascaDto tascaDto : metaExpedientDto.getTasques()) {
    					if (tascaEntity.getId().equals(tascaDto.getId())) {
    						tascaDto.setValidacions(conversioTipusHelper.convertirList(
    								tascaEntity.getValidacions(),
    								MetaExpedientTascaValidacioDto.class));
    					}
    				}
    			}
    		}
    	}

    	//Carpetes per defecte (segons property)
    	List<MetaExpedientCarpetaDto> carpetesProcediment = metaExpedientCarpetaHelper.findCarpetesMetaExpedient(metaExpedientEntity);
    	metaExpedientDto.setCarpetes(conversioTipusHelper.convertirList(carpetesProcediment, MetaExpedientCarpetaMinDto.class));

    	//Meta-dades amb dominis
    	if (metaExpedientDto.getMetaDades() != null) {
    		for (MetaDadaDto metaDadaDto : metaExpedientDto.getMetaDades()) {
    			if (metaDadaDto.getTipus().equals(MetaDadaTipusEnumDto.DOMINI) && Utils.hasValue(metaDadaDto.getValorString())) {
    				List<DominiEntity> dominis = dominiRepository.findByEntitatAndCodi(entitat, metaDadaDto.getValorString());
    				if (dominis != null && !dominis.isEmpty()) {
    					DominiEntity domini = dominis.get(0);
    					metaDadaDto.setDomini(conversioTipusHelper.convertir(domini, DominiDto.class));
    				}
    			}
    		}
    	}

    	//Meta-documents amb meta-dades amb dominis
    	if (metaExpedientDto.getMetaDocuments() != null) {
    		for (MetaDocumentDto metaDocumentDto : metaExpedientDto.getMetaDocuments()) {
    			if (metaDocumentDto.getMetaDades() != null) {
    				for (MetaDadaDto metaDadaDto : metaDocumentDto.getMetaDades()) {
    					if (metaDadaDto.getTipus().equals(MetaDadaTipusEnumDto.DOMINI)) {
    						List<DominiEntity> dominis = dominiRepository.findByEntitatAndCodi(entitat, metaDadaDto.getValorString());
    						if (dominis != null && !dominis.isEmpty()) {
    							DominiEntity domini = dominis.get(0);
    							metaDadaDto.setDomini(conversioTipusHelper.convertir(domini, DominiDto.class));
    						}
    					}
    				}
    			}
    		}
    	}

    	return metaExpedientDto;
    }

    public String calcularCodiClon(Long entitatId, Long metaExpedientId) {
    	EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
    	MetaExpedientEntity metaExpedientEntity = metaExpedientRepository.findById(metaExpedientId).get();
    	String baseCodi = metaExpedientEntity.getCodi();
    	String nouCodi = baseCodi + "_1";
    	int comptador = 1;
    	while (metaExpedientRepository.findByEntitatAndCodi(entitat, nouCodi) != null) {
    		comptador++;
    		nouCodi = baseCodi + "_" + comptador;
    	}
    	return nouCodi;
    }

    public void clonar(Long entitatId, Long metaExpedientId, Long organId, String rolActual, String nouCodi, String novaClassificacio) {
    	EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
    	MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedientId, organId, true);

    	if (metaExpedientRepository.findByEntitatAndCodi(entitat, nouCodi) != null) {
    		throw new RuntimeException("Ja existeix un procediment amb el codi '" + nouCodi + "'");
    	}

    	MetaExpedientExportDto exportDto = exportToDto(entitat, metaExpedientEntity);
    	exportDto.setId(null);
    	exportDto.setCodi(nouCodi);
    	exportDto.setClassificacio(novaClassificacio);

    	createFromImport(entitatId, exportDto, rolActual, organId);

    	// El clon sempre es crea en estat DISSENY
    	MetaExpedientEntity clonat = metaExpedientRepository.findByEntitatAndCodi(entitat, nouCodi);
    	canviarRevisioADisseny(entitatId, clonat.getId(), organId);
    }


	public long obtenirProximaSequenciaExpedient(
			MetaExpedientEntity metaExpedient,
			Integer any,
			boolean incrementar) {

		if (cacheHelper.mostrarLogsCreacioContingut())
			logger.info(
					"Obtenir proxima sequencia expedient (" +
							"metaExpedient=" + metaExpedient.getId() + " - " +metaExpedient.getCodi() + ", " +
							"any=" + any + ", " +
							"incrementar=" + incrementar + ")");

		int anyExpedient;
		if (any != null)
			anyExpedient = any.intValue();
		else
			anyExpedient = Calendar.getInstance().get(Calendar.YEAR);
		MetaExpedientSequenciaEntity sequencia = metaExpedientSequenciaRepository.findByMetaExpedientAndAny(
				metaExpedient,
				anyExpedient);

		if (sequencia == null) {
			sequencia = MetaExpedientSequenciaEntity.getBuilder(anyExpedient, metaExpedient).build();
			metaExpedientSequenciaRepository.save(sequencia);
			if (cacheHelper.mostrarLogsCreacioContingut())
				logger.info("Nou sequencia creada: "+ sequencia.getAny() + ", " + sequencia.getValor() + ", "  + sequencia.getMetaExpedient().getId()+ " - " +sequencia.getMetaExpedient().getCodi());
			return sequencia.getValor();
		} else if (incrementar) {
			sequencia.incrementar();
			if (cacheHelper.mostrarLogsCreacioContingut())
				logger.info("Sequencia incrementada: " + sequencia.getAny() + ", " + sequencia.getValor() + ", " + sequencia.getMetaExpedient().getId() + " - " + sequencia.getMetaExpedient().getCodi());
			Long max = expedientRepository.findMaxSequencia(metaExpedient, any);
			long valor = sequencia.getValor();
			if (max != null && max + 1 > valor) {
				logger.error("Sequenia no correcta: valorSequenciaIncrementada=" + valor + ", maxSequenciaExp=" + max + ". Actualitzant valor de sequncia manualment...");
				sequencia.updateValor(max + 1);
			}
			return sequencia.getValor();
		} else {
			return sequencia.getValor() + 1;
		}
	}

	public List<Long> findMetaExpedientIdsFiltratsAmbPermisosOrganGestor(Long entitatId, Long organGestorId, boolean hasPermisAdmComu) {
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false);
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		/**
		 * Estam filtrant per organ gestor:
		 * - Si cambio de perfil y no tengo ningún órgano asignado no debe aparecer nada, independientemente que sea adm de entidad.
		 */
		if (organGestorId == null) {
			return new ArrayList<Long>();
		} else {
			List<Long> procedimentIds = new ArrayList<>();
			if (hasPermisAdmComu) {
				procedimentIds = metaExpedientRepository.findProcedimentsComunsActiveIds(entitat);
			}
			if (!permisosHelper.isGrantedAny(
							organGestorId,
							OrganGestorEntity.class,
							new Permission[] { ExtendedPermission.ADMINISTRATION, ExtendedPermission.DISSENY },
							auth)) {
				return procedimentIds;
			}
			OrganGestorEntity organGestor = organGestorRepository.getReferenceById(organGestorId);

			List<OrganGestorEntity> all = organGestor.getAllChildren();
			// if there are 1000+ values in IN clause, exception is thrown ORA-01795: el número máximo de expresiones en una lista es 1000
			List<List<OrganGestorEntity>> sublists = ListUtils.partition(all, 1000);
			List<Long> procedimentsByOrganGestor = new ArrayList<>();
			for (List<OrganGestorEntity> sublist : sublists) {
				procedimentsByOrganGestor.addAll(metaExpedientRepository.findByOrgansGestors(sublist));
			}

			procedimentIds.addAll(procedimentsByOrganGestor);
			return procedimentIds;
		}
	}

	public List<MetaExpedientEntity> findActiusAmbOrganGestorPermisLectura(
			Long entitatId,
			Long organGestorId,
			String filtre) {
		return findAmbOrganFiltrePermis(
				entitatId,
				organGestorId,
				ExtendedPermission.READ,
				true,
				filtre);
	}

	public List<MetaExpedientEntity> findAmbOrganFiltrePermis(
			Long entitatId,
			Long organGestorId,
			Permission permis,
			boolean nomesActius,
			String filtre) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		OrganGestorEntity organGestorEntity = organGestorRepository.getReferenceById(organGestorId);
		List<MetaExpedientEntity> metaExpedients = metaExpedientRepository.findByOrganGestorAndActiuAndFiltreTrueOrderByNomAsc(
				organGestorEntity,
				!nomesActius,
				nomesActius ? true : null,
				filtre == null || "".equals(filtre.trim()),
				filtre == null ? "" : filtre);
		boolean esAdministradorEntitat = permisosHelper.isGrantedAny(
				entitatId,
				EntitatEntity.class,
				new Permission[] { ExtendedPermission.ADMINISTRATION },
				auth);
		if (!esAdministradorEntitat) {
			boolean organPermitted = false;
			List<OrganGestorEntity> organsPermitted = organGestorHelper.findAmbEntitatPermis(
					entitat,
					ExtendedPermission.ADMINISTRATION);
			if (organsPermitted != null && !organsPermitted.isEmpty()) {
				for (OrganGestorEntity organGestor: organsPermitted) {
					if (organGestor.getId().equals(organGestorEntity.getId())) {
						organPermitted = true;
					}
				}
			}
			if (!organPermitted) {
				permisosHelper.filterGrantedAll(
						metaExpedients,
						new ObjectIdentifierExtractor<MetaNodeEntity>() {
							public Long getObjectIdentifier(MetaNodeEntity metaNode) {
								return metaNode.getId();
							}
						},
						MetaNodeEntity.class,
						new Permission[] {permis},
						auth);
			}
		}
		return metaExpedients;
	}

	/**
	 * Procediments actius (i revisats, si la revisió està activa) amb permís de lectura, pels selectors de procediment.
	 * Font única del selector del cercador d'expedients de JSP (MetaExpedientService.findActius) i de REACT
	 * (named query EXPEDIENT_FILTRE de MetaExpedientResourceServiceImpl).
	 * L'administrador de lectura veu els mateixos procediments que l'administrador d'entitat.
	 * Amb comu=true i organId, només retorna els procediments comuns i els de l'òrgan indicat.
	 */
	public List<MetaExpedientEntity> findActiusPerLectura(
			Long entitatId,
			String filtreNomOrCodiSia,
			String rolActual,
			boolean comu,
			Long organId) {
		return findAmbPermis(
				entitatId,
				ExtendedPermission.READ,
				true,
				filtreNomOrCodiSia,
				RolHelper.isAdminOrAdminLectura(rolActual),
				RolHelper.isAdminOrgan(rolActual),
				organId,
				comu);
	}

	public List<MetaExpedientEntity> findPermesosAccioMassiva(Long entitatId, String rolActual) {
		return findAmbPermis(
				entitatId,
				ExtendedPermission.WRITE,
				true,
				null,
				RolHelper.isAdminEntitat(rolActual),
				RolHelper.isAdminOrgan(rolActual),
				null,
				false);
	}



	public List<PermisDto> permisFind(Long id) {

		MetaExpedientEntity metaExpedient = null;
		List<PermisDto> permisos = new ArrayList<PermisDto>();
		MetaNodeEntity metaNode = (MetaNodeEntity)Hibernate.unproxy(metaNodeRepository.getReferenceById(id));
		if (metaNode instanceof MetaExpedientEntity) {
			metaExpedient = (MetaExpedientEntity) metaNode;
		} else if (metaNode instanceof MetaDocumentEntity){
			metaExpedient = ((MetaDocumentEntity) metaNode).getMetaExpedient();
		}
		List<MetaExpedientOrganGestorEntity> metaExpedientOrgans = metaExpedientOrganGestorRepository.findByMetaExpedient(metaExpedient);
		List<Serializable> serializedIds = new ArrayList<Serializable>();
		for (MetaExpedientOrganGestorEntity metaExpedientOrgan: metaExpedientOrgans) {
			serializedIds.add(metaExpedientOrgan.getId());
		}
		Map<Serializable, List<PermisDto>> permisosOrganGestor = permisosHelper.findPermisos(serializedIds, MetaExpedientOrganGestorEntity.class);
		for (MetaExpedientOrganGestorEntity metaExpedientOrgan: metaExpedientOrgans) {
			if (permisosOrganGestor.get(metaExpedientOrgan.getId()) != null) {
				for (PermisDto permis: permisosOrganGestor.get(metaExpedientOrgan.getId())) {
					permis.setOrganGestorId(metaExpedientOrgan.getOrganGestor().getId());
					permis.setOrganGestorNom(metaExpedientOrgan.getOrganGestor().getNom());
					permis.setOrganGestorCodi(metaExpedientOrgan.getOrganGestor().getCodi());
					permisos.add(permis);
				}
			}
		}
		permisos.addAll(permisosHelper.findPermisos(id, MetaNodeEntity.class));
		return permisos;

	}

	public Page<MetaExpedientEntity> findByEntitat(
			EntitatEntity entitat,
			MetaExpedientFiltreDto filtre,
			PaginacioParamsDto paginacioParams,
			Map<String, String[]> ordenacioMap) {
		return metaExpedientRepository.findByEntitat(
				entitat,
				filtre.getTipusProcedimentServei()==null,
				filtre.getTipusProcedimentServei(),
				filtre.getCodi() == null || filtre.getCodi().isEmpty(),
				filtre.getCodi() != null ? filtre.getCodi().trim() : "",
				filtre.getNom() == null || filtre.getNom().isEmpty(),
				filtre.getNom() != null ? filtre.getNom().trim() : "",
				filtre.getClassificacio() == null || filtre.getClassificacio().isEmpty(),
				filtre.getClassificacio() != null ? filtre.getClassificacio().trim() : "",
				filtre.getActiu() == null,
				filtre.getActiu() != null ? filtre.getActiu().getValue() : null,
				filtre.getOrganGestorId() == null,
				filtre.getOrganGestorId() != null ? organGestorRepository.getReferenceById(filtre.getOrganGestorId()) : null,
				filtre.getAmbit() == null ,
				filtre.getAmbit() == MetaExpedientAmbitEnumDto.COMUNS ? true : false,
				filtre.getRevisioEstats()==null || filtre.getRevisioEstats()[0] == null,
				filtre.getRevisioEstats()==null || filtre.getRevisioEstats()[0] == null ? null : filtre.getRevisioEstats(),
				filtre.isPermisDirecteActive(),
				paginacioHelper.toSpringDataPageable(paginacioParams, ordenacioMap));
	}

	public List<MetaExpedientEntity> findAmbPermis(
			Long entitatId,
			Permission permis,
			boolean nomesActius,
			String filtreNomOrCodiSia,
			boolean isAdminEntitat,
			boolean isAdminOrgan,
			Long organId,
			boolean comu) {

		long t0 = System.currentTimeMillis();
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis start ( entitatId=" + entitatId +
					", nomesActius=" + nomesActius + ", filtreNomOrCodiSia=" + filtreNomOrCodiSia + ", isAdminEntitat=" + isAdminEntitat +
					", isAdminOrgan=" + isAdminOrgan + ", organId=" + organId + ", comu=" + comu +") ");

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				false,
				true,
				false);

		PermisosProcediments permisosProcediments = findPermisosProcediments(entitat, permis, isAdminOrgan);
		List<MetaExpedientEntity> metaExpedients = findAmbPermisosProcediments(
				entitat,
				permisosProcediments,
				nomesActius,
				filtreNomOrCodiSia,
				isAdminEntitat,
				isAdminOrgan,
				organId,
				comu);

		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis end:  " + (System.currentTimeMillis() - t0) + " ms");

		return metaExpedients;
	}

	/**
	 * Llistes de cada via de permís sobre procediments de findAmbPermis, calculades amb els permisos de
	 * l'usuari autenticat. Separades de la consulta perquè el simulador de permisos del superusuari pugui
	 * avaluar cada via per separat amb la mateixa consulta (findAmbPermisosProcediments).
	 */
	@Getter
	@Builder(toBuilder = true)
	public static class PermisosProcediments {
		/** VIA procediment: permís directe sobre el procediment. */
		private final List<Long> metaExpedientIds;
		/** VIA òrgan: òrgans vigents amb permís i els seus descendents. */
		private final List<String> organCodis;
		/** VIA parella procediment-òrgan. */
		private final List<Long> metaExpedientOrganIds;
		/** VIA comuns: COMU + permís, o ADM_COMU, sobre algun òrgan dona accés a tots els procediments comuns. */
		private final boolean allComuns;
		/** VIA grup: READ sobre un grup vinculat al procediment (només procediments sense permís directe). */
		private final List<Long> grupsIds;
	}

	public PermisosProcediments findPermisosProcediments(
			EntitatEntity entitat,
			Permission permis,
			boolean isAdminOrgan) {

		long t1 = System.currentTimeMillis();
		// Cercam els metaExpedients amb permisos assignats directament
		List<Long> metaExpedientIds = permisosHelper.getObjectsIdsWithPermission(MetaNodeEntity.class, permis);
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis metaExpedientIds (" + (Utils.isNotEmpty(metaExpedientIds) ? metaExpedientIds.size() : 0) + ") time:  " + (System.currentTimeMillis() - t1) + " ms");

		long t2 = System.currentTimeMillis();
		// Cercam els òrgans amb permisos assignats directament
		List<Long> organIds = permisosHelper.getObjectsIdsWithPermission(OrganGestorEntity.class, isAdminOrgan ? ExtendedPermission.ADMINISTRATION : permis);
		List<String> organCodis = organGestorRepository.findCodisByEntitatAndVigentIds(entitat, Utils.getNullIfEmpty(organIds));
		organCodis = organGestorCacheHelper.getCodisOrgansFills(entitat.getCodi(), organCodis);
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis organIds (" + (Utils.isNotEmpty(organCodis) ? organCodis.size() : 0) + ") time:  " + (System.currentTimeMillis() - t2) + " ms");


		long t3 = System.currentTimeMillis();
		// Cercam las parelles metaExpedient-organ amb permisos assignats directament
		List<Long> metaExpedientOrganIds = permisosHelper.getObjectsIdsWithPermission(MetaExpedientOrganGestorEntity.class,	permis);
		// there is no need to find descendants because for the query to find procediments it doesn't matter
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis metaExpedientOrganIds (" + (Utils.isNotEmpty(metaExpedientOrganIds) ? metaExpedientOrganIds.size() : 0) + ") time:  " + (System.currentTimeMillis() - t3) + " ms");

		long t4 = System.currentTimeMillis();
		// Cercam els òrgans amb permisos per procediemnts comuns
		List<Long> organProcedimentsComunsIds = permisosHelper.getObjectsIdsWithTwoPermissions(
				OrganGestorEntity.class,
				ExtendedPermission.COMU,
				permis);

		// Cercam els òrgans amb permisos de administracio comuns
		List<Long> organAdmIds = permisosHelper.getObjectsIdsWithPermission(OrganGestorEntity.class, ExtendedPermission.ADM_COMU);
		boolean accessAllComu = false;
		if (Utils.isNotEmpty(organProcedimentsComunsIds) || Utils.isNotEmpty(organAdmIds)) {
			accessAllComu = true;
		}
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis organProcedimentsComunsIds (" + (Utils.isNotEmpty(organProcedimentsComunsIds) ? organProcedimentsComunsIds.size() : 0) + ") time:  " + (System.currentTimeMillis() - t4) + " ms");

		// Cercam els grups amb permis de lectura: donen acces als procediments vinculats,
		// excepte als que exigeixen permis directe (aquests nomes son seleccionables per la via de permis directe real).
		List<Long> grupsIdsAmbPermis = Utils.getNullIfEmpty(permisosHelper.getObjectsIdsWithPermission(GrupEntity.class, ExtendedPermission.READ));

		return PermisosProcediments.builder()
				.metaExpedientIds(metaExpedientIds)
				.organCodis(organCodis)
				.metaExpedientOrganIds(metaExpedientOrganIds)
				.allComuns(accessAllComu)
				.grupsIds(grupsIdsAmbPermis)
				.build();
	}

	public List<MetaExpedientEntity> findAmbPermisosProcediments(
			EntitatEntity entitat,
			PermisosProcediments permisosProcediments,
			boolean nomesActius,
			String filtreNomOrCodiSia,
			boolean isAdminEntitat,
			boolean isAdminOrgan,
			Long organId,
			boolean comu) {

		List<Long> grupsIdsAmbPermis = permisosProcediments.getGrupsIds();

		long t5 = System.currentTimeMillis();
		MetaExpedientFiltre filtre = MetaExpedientFiltre.builder()
				.entitat(entitat)
				.actiu(nomesActius)
				.filtre(filtreNomOrCodiSia)
				.esAdminEntitat(isAdminEntitat)
				.esAdminOrgan(isAdminOrgan)
				.metaExpedientIdPermesos(permisosProcediments.getMetaExpedientIds())
				.organCodiPermesos(permisosProcediments.getOrganCodis())
				.metaExpedientOrganIdPermesos(permisosProcediments.getMetaExpedientOrganIds())
				.revisioActiva(isRevisioActiva())
				.organGestorIComu(comu && organId != null)
				.organ(organId != null ? organGestorRepository.getReferenceById(organId) : null)
				.allComuns(permisosProcediments.isAllComuns())
				.build();
//		List<MetaExpedientEntity> metaExpedients = metaExpedientRepository.findByEntitatAndActiuAndFiltreAndPermes(filtre); --> Ho deixam preparat per quan passem a jboss7
		List<MetaExpedientEntity> metaExpedients = metaExpedientRepository.findByEntitatAndActiuAndFiltreAndPermes(
				filtre.getEntitat(),
				filtre.isEsNullActiu(),
				filtre.getActiu(),
				filtre.isEsNullFiltre(),
				filtre.getFiltre(),
				filtre.isEsAdminEntitat(),
//				filtre.isEsAdminOrgan(),
				filtre.isEsNullMetaExpedientIdPermesos(),
				filtre.getMetaExpedientIdPermesos(0),
				filtre.getMetaExpedientIdPermesos(1),
				filtre.getMetaExpedientIdPermesos(2),
				filtre.getMetaExpedientIdPermesos(3),
				filtre.isEsNullOrganCodiPermesos(),
				filtre.getOrganCodiPermesos(0),
				filtre.getOrganCodiPermesos(1),
				filtre.getOrganCodiPermesos(2),
				filtre.getOrganCodiPermesos(3),
				filtre.isEsNullMetaExpedientOrganIdPermesos(),
				filtre.getMetaExpedientOrganIdPermesos(0),
				filtre.getMetaExpedientOrganIdPermesos(1),
				filtre.getMetaExpedientOrganIdPermesos(2),
				filtre.getMetaExpedientOrganIdPermesos(3),
				filtre.isRevisioActiva(),
				filtre.isOrganGestorIComu(),
				filtre.getOrgan(),
				filtre.isAllComuns(),
				grupsIdsAmbPermis == null,
				grupsIdsAmbPermis
				);
		if (cacheHelper.mostrarLogsRendiment())
			logger.info("MetaExpedientHelper.findAmbPermis findByEntitatAndActiuAndFiltreAndPermes (" + (Utils.isNotEmpty(metaExpedients) ? metaExpedients.size() : 0) + ") time:  " + (System.currentTimeMillis() - t5) + " ms");

		return metaExpedients;
	}

	public MetaExpedientTascaEntity tascaUpdate(
			MetaExpedientTascaEntity metaExpTascaEntity,
			MetaExpedientTascaDto metaExpedientTasca) throws NotFoundException {

		ExpedientEstatEntity estatCrearTasca = null;
		if (metaExpedientTasca.getEstatIdCrearTasca()!=null)
			estatCrearTasca = expedientEstatRepository.findById(metaExpedientTasca.getEstatIdCrearTasca()).orElse(null);
		ExpedientEstatEntity estatFinalitzarTasca = null;
		if (metaExpedientTasca.getEstatIdFinalitzarTasca()!=null)
			estatFinalitzarTasca = expedientEstatRepository.findById(metaExpedientTasca.getEstatIdFinalitzarTasca()).orElse(null);

		metaExpTascaEntity.update(
				metaExpedientTasca.getCodi(),
				metaExpedientTasca.getNom(),
                metaExpedientTasca.getOrdre(),
				metaExpedientTasca.getDescripcio(),
				metaExpedientTasca.getResponsable(),
				metaExpedientTasca.getDataLimit(),
				metaExpedientTasca.getDuracio(),
				metaExpedientTasca.getPrioritat(),
                metaExpedientTasca.isInicialitzarAutomaticament(),
				estatCrearTasca,
				estatFinalitzarTasca);

		if (metaExpedientTasca.getValidacions()!=null && metaExpedientTasca.getValidacions().size()>0) {
			for (MetaExpedientTascaValidacioDto validacioTascaDto: metaExpedientTasca.getValidacions()) {
				//Ni la tasca actual no té una validacio del tipus i ID com la del DTO, la cream
				if (!metaExpTascaEntity.hasValidacio(validacioTascaDto)) {
					MetaExpedientTascaValidacioEntity validacion = MetaExpedientTascaValidacioEntity.getBuilder(
							validacioTascaDto.getItemValidacio(),
							validacioTascaDto.getTipusValidacio(),
							validacioTascaDto.getItemId(),
							validacioTascaDto.isActiva()).build();
					validacion.setMetaExpedientTasca(metaExpTascaEntity);
					metaExpedientTascaValidacioRepository.save(validacion);
				}
			}
		}

		return metaExpTascaEntity;
	}

	public MetaExpedientTascaDto tascaCreate(
			Long entitatId,
			Long metaExpedientId,
			MetaExpedientTascaDto metaExpedientTasca,
			String rolActual,
			Long organId) throws NotFoundException {

		Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());

		try {

			logger.debug(
					"Creant una nova tasca del meta-expedient (" + "entitatId=" + entitatId + ", " + "metaExpedientId=" +
							metaExpedientId + ", " + "metaExpedientTasca=" + metaExpedientTasca + ")");

			EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
			MetaExpedientEntity metaExpedient = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedientId);
			ExpedientEstatEntity estatCrearTasca = null;
			if (metaExpedientTasca.getEstatIdCrearTasca()!=null)
				estatCrearTasca = expedientEstatRepository.findById(metaExpedientTasca.getEstatIdCrearTasca()).orElse(null);
			ExpedientEstatEntity estatFinalitzarTasca = null;
			if (metaExpedientTasca.getEstatIdFinalitzarTasca()!=null)
				estatFinalitzarTasca = expedientEstatRepository.findById(metaExpedientTasca.getEstatIdFinalitzarTasca()).orElse(null);

			MetaExpedientTascaEntity metaExpedientTascaEntity = MetaExpedientTascaEntity.getBuilder(
					metaExpedientTasca.getCodi(),
					metaExpedientTasca.getNom(),
                    metaExpedientTasca.getOrdre(),
					metaExpedientTasca.getDescripcio(),
					metaExpedientTasca.getResponsable(),
					metaExpedient,
					metaExpedientTasca.getDataLimit(),
					metaExpedientTasca.getDuracio(),
					metaExpedientTasca.getPrioritat(),
                    false,
					estatCrearTasca,
					estatFinalitzarTasca).build();
			if (RolHelper.isAdminOrgan(rolActual)) {
				canviarRevisioADisseny(entitatId, metaExpedient.getId(), organId);
			}

			metaExpedientTascaEntity = metaExpedientTascaRepository.save(metaExpedientTascaEntity);

			if (metaExpedientTasca.getValidacions()!=null && metaExpedientTasca.getValidacions().size()>0) {
				for (MetaExpedientTascaValidacioDto validacioTascaDto: metaExpedientTasca.getValidacions()) {
					MetaExpedientTascaValidacioEntity validacion = MetaExpedientTascaValidacioEntity.getBuilder(
							validacioTascaDto.getItemValidacio(),
							validacioTascaDto.getTipusValidacio(),
							validacioTascaDto.getItemId(),
							validacioTascaDto.isActiva()).build();
					validacion.setMetaExpedientTasca(metaExpedientTascaEntity);
					metaExpedientTascaValidacioRepository.save(validacion);
				}
			}

			applicationHelper.stopTimer(sample, "METRICS@Subsystem_Procediment.metaTasca", "resultado", "exito");

			return conversioTipusHelper.convertir(metaExpedientTascaEntity, MetaExpedientTascaDto.class);

		} catch (Exception e) {
			applicationHelper.stopTimer(sample, "METRICS@Subsystem_Procediment.metaTasca", "resultado", "error");
			throw e;
		}
	}

	public MetaExpedientTascaEntity findTascaByMetaExpedientAndCodi(MetaExpedientEntity metaExpedient, String codi) {
		return metaExpedientTascaRepository.findByMetaExpedientAndCodi(metaExpedient, codi);
	}

	public void canviarRevisioAPendentEnviarEmail(Long entitatId, Long metaExpedientId, Long organId) {

		boolean revisioActiva = configHelper.getAsBoolean(PropertyConfig.METAEXPEDIENT_REVISIO_ACTIVA);

		if (revisioActiva) {
			EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
			MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedientId, organId, false);

			if (metaExpedientEntity.getRevisioEstat() != MetaExpedientRevisioEstatEnumDto.PENDENT) {
				metaExpedientEntity.updateRevisioEstat(
						MetaExpedientRevisioEstatEnumDto.PENDENT);

				emailHelper.canviEstatRevisioMetaExpedient(metaExpedientEntity, entitatId);
			}
		}
	}

	public void canviarRevisioADisseny(Long entitatId, Long metaExpedientId, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedientId, organId, false);

		if (metaExpedientEntity.getRevisioEstat() != MetaExpedientRevisioEstatEnumDto.DISSENY) {
			metaExpedientEntity.updateRevisioEstat(MetaExpedientRevisioEstatEnumDto.DISSENY);
			// No s'envia email mentre el meta-expedient està en DISSENY;
			// s'enviarà quan el IPA_ORGAN_ADMIN canviï el seu estat a PENDENT
		}
	}

	public boolean isRevisioActiva() {
		return configHelper.getAsBoolean(PropertyConfig.METAEXPEDIENT_REVISIO_ACTIVA);
	}

	public List<ArbreDto<MetaExpedientCarpetaDto>> obtenirPareArbreCarpetesPerMetaExpedient(
			MetaExpedientEntity metaExpedient,
			List<ArbreDto<MetaExpedientCarpetaDto>> carpetes) {
		//crear nova carpeta arrel
		ArbreDto<MetaExpedientCarpetaDto> carpetaPrincipal = null;
		List<MetaExpedientCarpetaDto> carpetesMetaExpedient = metaExpedientCarpetaHelper.findCarpetesMetaExpedient(metaExpedient);
		if (carpetesMetaExpedient != null && ! carpetesMetaExpedient.isEmpty()) {
			for (MetaExpedientCarpetaDto metaExpedientCarpeta: carpetesMetaExpedient) {
				if (metaExpedientCarpeta.getPare() == null) {
					carpetaPrincipal = new ArbreDto<MetaExpedientCarpetaDto>(true);
					carpetaPrincipal.setArrel(
							obtenirArbreCarpetesPerMetaExpedient(
								metaExpedientCarpeta,
								null));
					carpetes.add(carpetaPrincipal);
				}
			}
		}
		return carpetes;
	}

	public ArbreNodeDto<MetaExpedientCarpetaDto> obtenirArbreCarpetesPerMetaExpedient(
			MetaExpedientCarpetaDto metaExpedientCarpetaDto,
			ArbreNodeDto<MetaExpedientCarpetaDto> pare) {
		ArbreNodeDto<MetaExpedientCarpetaDto> currentArbreNode =  new ArbreNodeDto<MetaExpedientCarpetaDto>(
				pare,
				metaExpedientCarpetaDto);
		// crear estructura carpetes a partir del pare actual
		for (MetaExpedientCarpetaDto fill: metaExpedientCarpetaDto.getFills()) {
			// recuperar estructura per cada fill recursivament
			currentArbreNode.addFill(
					obtenirArbreCarpetesPerMetaExpedient(
							fill,
							currentArbreNode));
		}
		return currentArbreNode;
	}

	public void crearEstructuraCarpetesDto(
			List<MetaExpedientCarpetaMinDto> carpetes,
			MetaExpedientEntity metaExpedient) {
		if (carpetes!=null && carpetes.size()>0) {
			for (MetaExpedientCarpetaMinDto aux: carpetes) {
				//Si la carpeta té pare, miram si existeix en el procediment una carpeta amb el mateix nom del pare
				MetaExpedientCarpetaEntity pare = null;
				if (aux.getPare()!=null) {
					List<MetaExpedientCarpetaEntity> carpetesPare = metaExpedientCarpetaHelper.existeixCarpetaMetaExpedient(
							metaExpedient,
							aux.getPare().getNom(),
							null);
					if (carpetesPare!=null && carpetesPare.size()>0) {
						pare = carpetesPare.get(0);
					} else {
						pare = metaExpedientCarpetaHelper.crearNovaCarpeta(
								aux.getPare().getNom(),
								null,
								metaExpedient);
					}

					List<MetaExpedientCarpetaEntity> carpetesExistents = metaExpedientCarpetaHelper.existeixCarpetaMetaExpedient(
							metaExpedient,
							aux.getNom(),
							pare);

					if (carpetesExistents==null || carpetesExistents.size()==0) {
						metaExpedientCarpetaHelper.crearNovaCarpeta(
								aux.getNom(),
								pare,
								metaExpedient);
					}
				} else {
					//La carpeta no té pare
					List<MetaExpedientCarpetaEntity> carpetesExistents = metaExpedientCarpetaHelper.existeixCarpetaMetaExpedient(
							metaExpedient,
							aux.getNom(),
							null);
					if (carpetesExistents==null || carpetesExistents.size()==0) {
						metaExpedientCarpetaHelper.crearNovaCarpeta(
								aux.getNom(),
								null,
								metaExpedient);
					}
				}
			}
		}
	}

	public void crearEstructuraCarpetes(
			List<ArbreJsonDto> estructuraCarpetes,
			MetaExpedientEntity metaExpedient) {

		for (ArbreJsonDto carpeta: estructuraCarpetes) {
			MetaExpedientCarpetaEntity pare = null;
			crearCarpeta(
					carpeta,
					pare,
					metaExpedient);
		}
	}

	public void crearCarpeta(
			ArbreJsonDto carpeta,
			MetaExpedientCarpetaEntity pare,
			MetaExpedientEntity metaExpedient) {

		// crear carpeta actual
		Long carpetaId = null;
		try {
			carpetaId = Long.valueOf(carpeta.getId());
		} catch (NumberFormatException nfe) {}

		if (carpetaId != null) {
			pare = metaExpedientCarpetaHelper.actualitzarCarpeta(
					carpetaId,
					carpeta.getText());
		} else {
			pare = metaExpedientCarpetaHelper.crearNovaCarpeta(
					carpeta.getText(),
					pare,
					metaExpedient);
		}

		// crear recursivament totes les carpetes
		if (!carpeta.getChildren().isEmpty()) {
			for (ArbreJsonDto subcarpeta : carpeta.getChildren()) {
				crearCarpeta(
						subcarpeta,
						pare,
						metaExpedient);
			}
		}
	}

	public MetaExpedientCarpetaDto deleteCarpetaMetaExpedient(Long carpetaIdJstree) {
		MetaExpedientCarpetaDto carpeta = metaExpedientCarpetaHelper.deleteCarpeta(carpetaIdJstree);
		return carpeta;
	}

	public List<MetaExpedientEntity> findProcedimentsDeOrganIDeDescendentsDeOrgan(Long organId) {

		List<MetaExpedientEntity> procedimentsDeOrganIDeDescendentsDeOrgan = new ArrayList<>();

		OrganGestorEntity organ = organGestorRepository.getReferenceById(organId);
		List<String> codisOrgansDescendents = organGestorHelper.findCodisDescendents(organ.getEntitat().getCodi(), organId);

		// if there are 1000+ values in IN clause, exception is thrown ORA-01795: el número máximo de expresiones en una lista es 1000
		List<List<String>> sublists = org.apache.commons.collections4.ListUtils.partition(codisOrgansDescendents, 1000);

		for (List<String> sublist : sublists) {
			procedimentsDeOrganIDeDescendentsDeOrgan.addAll(metaExpedientRepository.findByOrganGestorCodis(organ.getEntitat(), sublist));
		}
		return procedimentsDeOrganIDeDescendentsDeOrgan;
	}

	public MetaExpedientEntity create(Long entitatId, MetaExpedientDto metaExpedient, String rolActual, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		if (metaExpedient.getOrganGestor() != null) {
			entityComprovarHelper.comprovarPermisOrganGestor(
					entitatId,
					metaExpedient.getOrganGestor().getId(),
					true);
		}
		MetaExpedientEntity metaExpedientPare = null;
		if (metaExpedient.getPareId() != null) {
			metaExpedientPare = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedient.getPareId());
		}
		Long organGestorId = metaExpedient.getOrganGestor() != null ? metaExpedient.getOrganGestor().getId() : null;

		MetaExpedientEntity entity = MetaExpedientEntity.getBuilder(
				metaExpedient.getCodi(),
				metaExpedient.getNom(),
				metaExpedient.getDescripcio(),
				metaExpedient.getSerieDocumental(),
				metaExpedient.getClassificacio(),
				metaExpedient.isNotificacioActiva(),
				entitat,
				metaExpedientPare,
				organGestorId == null ? null : organGestorRepository.getReferenceById(organGestorId),
				metaExpedient.isGestioAmbGrupsActiva(),
				metaExpedient.isInteressatObligatori(),
				RolHelper.isAdminEntitat(rolActual)?metaExpedient.isPermisDirecte():false).
				expressioNumero(metaExpedient.getExpressioNumero()).
				tipusClassificacio(metaExpedient.getTipusClassificacio()).
				tipusProcedimentServei(metaExpedient.getTipusProcedimentServei()).build();

		MetaExpedientEntity metaExpedientEntity = metaExpedientRepository.save(entity);

		if (metaExpedient.getEstructuraCarpetes() != null) {
			//crear estructura carpetes per defecte
			crearEstructuraCarpetes(metaExpedient.getEstructuraCarpetes(), metaExpedientEntity);
		}

		//crear tipus de document per defecte
		metaDocumentHelper.crearMetaDocumentsPerDefecte(metaExpedientEntity);

		if (RolHelper.isAdminOrgan(rolActual)) {
			canviarRevisioADisseny(entitatId, metaExpedientEntity.getId(), organId);
		} else {
			metaExpedientEntity.updateRevisioEstat(MetaExpedientRevisioEstatEnumDto.REVISAT);
			if (metaExpedient.isCrearReglaDistribucio()) {
				metaExpedientEntity.setCrearReglaResponse(crearReglaDistribucio(metaExpedientEntity.getId()));
			}
		}

		contingutLogHelper.logProcediment(
				metaExpedientEntity,
				LogTipusEnumDto.CREACIO,
				metaExpedientEntity.getClassificacio(),
				metaExpedientEntity.getNom());

		return metaExpedientEntity;
	}

	public MetaExpedientEntity update(Long entitatId, MetaExpedientDto metaExpedient, String rolActual, MetaExpedientRevisioEstatEnumDto estatAnterior, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedientEntity;
		MetaExpedientEntity metaExpedientPare = null;
		metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedient.getId(), organId, true);

		if (metaExpedient.getPareId() != null) {
			metaExpedientPare = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, metaExpedient.getPareId(), null, true);
		}

		Long organGestorId = metaExpedient.getOrganGestor() != null ? metaExpedient.getOrganGestor().getId() : null;
		metaExpedientEntity.update(
				metaExpedient.getCodi(),
				metaExpedient.getNom(),
				metaExpedient.getDescripcio(),
				metaExpedient.getClassificacio(),
				metaExpedient.getSerieDocumental(),
				metaExpedient.getExpressioNumero(),
				metaExpedient.isNotificacioActiva(),
				metaExpedientPare,
				organGestorId == null ? null : organGestorRepository.getReferenceById(organGestorId),
				metaExpedient.isGestioAmbGrupsActiva(),
				metaExpedient.getTipusClassificacio(),
				metaExpedient.isInteressatObligatori(),
				RolHelper.isAdminEntitat(rolActual)?metaExpedient.isPermisDirecte():metaExpedientEntity.isPermisDirecte());

		metaExpedientEntity.setTipusProcedimentServei(metaExpedient.getTipusProcedimentServei());

		if (metaExpedient.getEstructuraCarpetes() != null) {
			//crear estructura carpetes per defecte
			crearEstructuraCarpetes(metaExpedient.getEstructuraCarpetes(), metaExpedientEntity);
		}

		//El evict de validacions dels expedients del procediment es fa en segon pla i després del commit (veure
		//TransactionAfterCommitUtils i ValidacioCacheEvictHelper). estat=null => tots els expedients no esborrats.
		final Long metaExpedientIdPerEvict = metaExpedientEntity.getId();
		TransactionAfterCommitUtils.run(() ->
				validacioCacheEvictHelper.evictValidacioExpedientsPerMetaExpedientEnBackground(
						metaExpedientIdPerEvict, null));

		if (RolHelper.isAdminOrgan(rolActual)) {
			if (estatAnterior == MetaExpedientRevisioEstatEnumDto.DISSENY && metaExpedient.getRevisioEstat() == MetaExpedientRevisioEstatEnumDto.PENDENT)
				canviarRevisioAPendentEnviarEmail(entitatId, metaExpedient.getId(), organId);
			else
				canviarRevisioADisseny(entitatId, metaExpedientEntity.getId(), organId);
		} else if (RolHelper.isAdminEntitat(rolActual)){
			canviarEstatRevisioASellecionat(
					entitatId,
					metaExpedient.getId(),
					metaExpedient.getRevisioEstat());
		}

		contingutLogHelper.logProcediment(
				metaExpedientEntity,
				LogTipusEnumDto.MODIFICACIO,
				metaExpedientEntity.getClassificacio(),
				metaExpedientEntity.getNom());

		return metaExpedientEntity;
	}

	public List<Long> getIdsCreateWritePermesos(Long entitatId) {

		List<Long> createPermIds = getIds(
				findAmbPermis(
					entitatId,
					ExtendedPermission.CREATE,
					true,
					null,
					false,
					false,
					null,
					false));

		List<Long> writePermIds = getIds(
				findAmbPermis(
					entitatId,
					ExtendedPermission.WRITE,
					true,
					null,
					false,
					false,
					null,
					false));

		List<Long> createWritePermIds = new ArrayList<>();
		createWritePermIds.addAll(createPermIds);
		createWritePermIds.addAll(writePermIds);
		createWritePermIds = new ArrayList<>(new HashSet<>(createWritePermIds));
		if (createWritePermIds.isEmpty()) {
			createWritePermIds = null;
		}

		return createWritePermIds;

	}


	public List<MetaExpedientEntity> getCreateWritePermesos(Long entitatId) {

		List<MetaExpedientEntity> createPermIds = findAmbPermis(
				entitatId,
				ExtendedPermission.CREATE,
				true,
				null,
				false,
				false,
				null,
				false);

		List<MetaExpedientEntity> writePermIds = findAmbPermis(
				entitatId,
				ExtendedPermission.WRITE,
				true,
				null,
				false,
				false,
				null,
				false);

		List<MetaExpedientEntity> createWritePermIds = new ArrayList<>();
		createWritePermIds.addAll(createPermIds);
		createWritePermIds.addAll(writePermIds);
		createWritePermIds = new ArrayList<>(new HashSet<>(createWritePermIds));
		if (createWritePermIds.isEmpty()) {
			createWritePermIds = null;
		}

		return createWritePermIds;

	}

	public List<Long> getIdsReadPermesos(Long entitatId) {
		List<Long> readPermIds = getIds(
				findAmbPermis(
					entitatId,
					ExtendedPermission.READ,
					true,
					null,
					false,
					false,
					null,
					false));
		return readPermIds;

	}

	public List<Long> getIds(List<MetaExpedientEntity> entities) {
		List<Long> ids = new ArrayList<>();
		for (MetaExpedientEntity entity : entities) {
			ids.add(entity.getId());
		}
		return ids;
	}

	public MetaExpedientDto canviarEstatRevisioASellecionat(
			Long entitatId,
			Long metaExpedientId,
			MetaExpedientRevisioEstatEnumDto revisio) {
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedientId);
		MetaExpedientRevisioEstatEnumDto estatAnterior = metaExpedientEntity.getRevisioEstat();
		metaExpedientEntity.updateRevisioEstat(revisio);

		if (estatAnterior == MetaExpedientRevisioEstatEnumDto.PENDENT && revisio != MetaExpedientRevisioEstatEnumDto.PENDENT
				&& revisio != MetaExpedientRevisioEstatEnumDto.DISSENY) {
			emailHelper.canviEstatRevisioMetaExpedient(metaExpedientEntity, entitatId);
		}

		if (estatAnterior == MetaExpedientRevisioEstatEnumDto.PENDENT && revisio == MetaExpedientRevisioEstatEnumDto.DISSENY) {
			emailHelper.canviEstatRevisioMetaExpedientEnviarAAdminOrganCreador(metaExpedientEntity, entitatId);
		}

		contingutLogHelper.logProcediment(
				metaExpedientEntity,
				LogTipusEnumDto.CANVI_ESTAT,
				metaExpedientEntity.getCodi(),
				revisio!=null?revisio.name():null);

		return conversioTipusHelper.convertir(metaExpedientEntity, MetaExpedientDto.class);
	}

	public CrearReglaResponseDto crearReglaDistribucio(Long metaExpedientId) {
		MetaExpedientEntity metaExpedient = metaExpedientRepository.getReferenceById(metaExpedientId);
		metaExpedient.updateCrearReglaDistribucio(CrearReglaDistribucioEstatEnumDto.PENDENT);

		try {

			CrearReglaResponseDto rearReglaResponseDto = distribucioReglaHelper.crearRegla(metaExpedient);

			if (rearReglaResponseDto.getStatus() == StatusEnumDto.OK) {
				metaExpedient.updateCrearReglaDistribucio(CrearReglaDistribucioEstatEnumDto.PROCESSAT);
			} else {
				metaExpedient.updateCrearReglaDistribucioError(StringUtils.abbreviate(rearReglaResponseDto.getMsg(), 1024));
			}

			return rearReglaResponseDto;

		} catch (Exception e) {
			logger.error("Error al crear regla en distribucio ", e);
			metaExpedient.updateCrearReglaDistribucioError(StringUtils.abbreviate(e.getMessage() + ": " + ExceptionUtils.getStackTrace(e), 1024));

			return new CrearReglaResponseDto(StatusEnumDto.ERROR,
					ExceptionHelper.getRootCauseOrItself(e).getMessage());
		}
	}

	@Transactional
	public void actualitzarProcediments(
			EntitatEntity entitat,
			List<MetaExpedientEntity> metaExpedients,
			Locale locale,
			ProgresActualitzacioDto progresActualitzacioDto) {
		actualitzarProcediments(entitat, metaExpedients, locale, progresActualitzacioDto, true);
	}

	/**
	 * @param registrarHistoric false per al procés en segon pla: només les actualitzacions demanades per un usuari
	 *                          deixen traça a l'històric d'accions del procediment.
	 */
	@Transactional
	public void actualitzarProcediments(
			EntitatEntity entitat,
			List<MetaExpedientEntity> metaExpedients,
			Locale locale,
			ProgresActualitzacioDto progresActualitzacioDto,
			boolean registrarHistoric) {

		ProgresActualitzacioDto progres = null;
		if (progresActualitzacioDto != null) {
			progres = progresActualitzacioDto;
		} else {
			progres = progresActualitzacio.get(entitat.getCodi());
			if (progres != null && (progres.getProgres() > 0 && progres.getProgres() < 100) && !progres.isError()) {
				logger.debug("[PROCEDIMENTS] Ja existeix un altre procés que està executant l'actualització");
				return;
			}
			// inicialitza el seguiment del prgrés d'actualització
			progres = new ProgresActualitzacioDto();
			progresActualitzacio.put(entitat.getCodi(), progres);
		}

		Map<String, String[]> avisosProcedimentsOrgans = new HashMap<>();
		try {
			// remove procediments without codi sia
			Iterator<MetaExpedientEntity> it = metaExpedients.iterator();
			while (it.hasNext()) {
				MetaExpedientEntity metaExpedient = it.next();
				if (metaExpedient.getTipusClassificacio() == TipusClassificacioEnumDto.ID) {
					it.remove();
				}
			}

			progres.setNumOperacions(metaExpedients.size());
			progres.addInfo(ActualitzacioInfo.builder().hasInfo(true).infoTitol(msg("procediment.synchronize.titol.inici")).infoText(msg("procediment.synchronize.info.inici", metaExpedients.size())).build());

			Integer organsNoSincronitzats = 0;
			Integer modificats = 0;
			Integer fallat = 0;

			for(MetaExpedientEntity metaExpedientEntity: metaExpedients) {

				if (TipusClassificacioEnumDto.SIA.equals(metaExpedientEntity.getTipusClassificacio())) {

					ActualitzacioInfo.ActualitzacioInfoBuilder infoBuilder = ActualitzacioInfo.builder()
							.codiSia(metaExpedientEntity.getClassificacio())
							.nomAntic(metaExpedientEntity.getNom())
							.descripcioAntiga(metaExpedientEntity.getDescripcio())
							.comuAntic(metaExpedientEntity.isComu());
					if (metaExpedientEntity.getOrganGestor() != null)
						infoBuilder.organAntic(metaExpedientEntity.getOrganGestor().getCodi());

					ProcedimentDto procedimentGga = null;
					try {
						logger.info("Procediment DB: " + metaExpedientEntity);
						procedimentGga = pluginHelper.procedimentFindByCodiSia(
								entitat.getUnitatArrel(),
								metaExpedientEntity.getClassificacio());
						infoBuilder.exist(procedimentGga != null);

						logger.info(" Procediment WS: " + procedimentGga);
					} catch (SistemaExternException se) {
						logger.error("Error Procediment WS id="+ metaExpedientEntity.getId(), se);
						infoBuilder.hasError(true);
						infoBuilder.errorText(msg("procediment.synchronize.error.rolsac", se.getMessage()));
						progres.addInfo(infoBuilder.build(), true);
						fallat++;
						continue;
					}

					if (procedimentGga == null) {
						infoBuilder.hasError(true);
						infoBuilder.errorText(msg("procediment.synchronize.error.exist", metaExpedientEntity.getClassificacio()));
						progres.addInfo(infoBuilder.build(), true);
						fallat++;
						continue;
					}

					// Es compara amb la descripció tal com es desaria: si ROLSAC en retorna una de més llarga, la desada
					// està retallada i sempre semblaria modificada. Oracle desa la cadena buida com a null.
					String descripcio = StringUtils.abbreviate(
							StringUtils.defaultIfEmpty(procedimentGga.getResum(), null),
							MetaNodeEntity.DESCRIPCIO_MAX_LENGTH);
					ActualitzacioInfo info = infoBuilder.build();
					info.setNomNou(procedimentGga.getNom());
					info.setDescripcioNova(descripcio);
					info.setComuNou(procedimentGga.isComu());
					if (!procedimentGga.isComu()) {
						info.setOrganNou(procedimentGga.getUnitatOrganitzativaCodi());
					} else {
						info.setOrganNou(null);
					}

					if (!info.hasChange()) {
						progres.addInfo(info, true);
						continue;
					}

					String nom = procedimentGga.getNom();
					OrganGestorEntity organGestor;
					boolean organNoSincronitzat = false;

					if (procedimentGga.isComu()) {
						organGestor = null;
					} else {
						organGestor = organGestorRepository.findByEntitatAndCodi(entitat, procedimentGga.getUnitatOrganitzativaCodi());
						if (organGestor == null) {
							organNoSincronitzat = true;
							organsNoSincronitzats++;
							organGestor = metaExpedientEntity.getOrganGestor();
							info.setHasError(true);
							info.setErrorText(msg("procediment.synchronize.error.organ", procedimentGga.getUnitatOrganitzativaCodi()));
							fallat++;

							avisosProcedimentsOrgans.put(nom, new String[] {organGestor.getCodi() + " - " + organGestor.getNom(), procedimentGga.getUnitatOrganitzativaCodi()});
						}
					}

					metaExpedientEntity.updateSync(nom, descripcio, organGestor, organNoSincronitzat);
					metaExpedientRepository.flush();
					progres.addInfo(info, true);

					if (registrarHistoric) {
						contingutLogHelper.logProcediment(
								metaExpedientEntity,
								LogTipusEnumDto.UPDATE_PROCED_ROLSAC,
								metaExpedientEntity.getClassificacio(),
								metaExpedientEntity.getNom());
					}
				}

				modificats++;
			}

			progres.addInfo(ActualitzacioInfo.builder().hasInfo(true).infoTitol(msg("procediment.synchronize.titol.fi")).infoText(msg("procediment.synchronize.info.fi", modificats, fallat)).build());
			progres.setProgres(100);
			if (progresActualitzacioDto == null) {
				progres.setFinished(true);
			}

			actualitzaAvisosSyncProcediments(avisosProcedimentsOrgans, entitat.getId());

		} catch (Exception e) {
			logger.error("Error al syncronitzar procediemnts", e);
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			progresActualitzacioDto.setError(true);
			progresActualitzacioDto.setErrorMsg(sw.toString());
			progresActualitzacioDto.setProgres(100);
			progresActualitzacioDto.setFinished(true);
			throw e;
		}
	}

	public MetaExpedientDto toMetaExpedientDto(
			MetaExpedientEntity metaExpedient,
			Long adminOrganId) {
		MetaExpedientDto metaExpedientDto = conversioTipusHelper.convertir(metaExpedient, MetaExpedientDto.class);

		metaNodeHelper.omplirMetaDadesPerMetaNode(metaExpedientDto);
		omplirMetaDocumentsPerMetaExpedient(metaExpedient, metaExpedientDto);
		metaNodeHelper.omplirPermisosPerMetaNodes(Arrays.asList(metaExpedientDto), true);

		metaExpedientDto.setExpedientEstatsCount(expedientEstatRepository.countByMetaExpedient(metaExpedient));
		metaExpedientDto.setExpedientTasquesCount(
				metaExpedientTascaRepository.countByMetaExpedient(metaExpedient));

		List<GrupEntity> grups = metaExpedient.getGrups();
//		if (adminOrganId != null) {
//			for (Iterator<GrupEntity> iter = grups.iterator(); iter.hasNext();) {
//				GrupEntity grup = iter.next();
//				if (grup.getOrganGestor() == null || !organGestorHelper.findParesIds(grup.getOrganGestor().getId(), true).contains(adminOrganId)) {
//					iter.remove();
//				}
//			}
//		}
		metaExpedientDto.setGrupsCount(grups.size());

		metaExpedientDto.setNumComentaris(metaExpedient.getComentaris().size());
		if (metaExpedient.getOrganGestor() != null) {
			metaExpedientDto.setOrganEstat(metaExpedient.getOrganGestor().getEstat());
			metaExpedientDto.setOrganTipusTransicio(metaExpedient.getOrganGestor().getTipusTransicio());
		}

		return metaExpedientDto;
	}

	public void omplirMetaDocumentsPerMetaExpedient(MetaExpedientEntity metaExpedient, MetaExpedientDto dto) {
		List<MetaDocumentEntity> metaDocumentsDelMetaExpedient = metaDocumentRepository.findByMetaExpedient(
				metaExpedient);
		List<MetaDocumentDto> metaDocuments = new ArrayList<MetaDocumentDto>();
		for (MetaDocumentEntity metaDocument : metaDocumentsDelMetaExpedient) {
			metaDocuments.add(conversioTipusHelper.convertir(metaDocument, MetaDocumentDto.class));
		}
		dto.setMetaDocuments(metaDocuments);
	}

	public boolean publicarComentariPerMetaExpedient(
			Long entitatId,
			Long metaExpedientId,
			String text,
			String rolActual) {

		EntitatEntity entitat = null;
		if (RolHelper.isRevisio(rolActual)) {
			entitat = entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false);
		} else {
			entitat = entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, true);
		}

		MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedientId);

		//truncam a 1024 caracters
		if (text.length() > 1024)
			text = text.substring(0, 1024);
		MetaExpedientComentariEntity comentari = MetaExpedientComentariEntity.getBuilder(
				metaExpedientEntity,
				text).build();
		metaExpedientComentariRepository.save(comentari);

		contingutLogHelper.logProcediment(
				metaExpedientEntity,
				LogTipusEnumDto.COMENTAR,
				metaExpedientEntity.getCodi(),
				text);

		return true;
	}

	public void createFromImport(Long entitatId, MetaExpedientExportDto procedimentImportat, String rolActual, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		if (procedimentImportat.getOrganGestor() != null) {
			entityComprovarHelper.comprovarPermisOrganGestor(entitatId, procedimentImportat.getOrganGestor().getId(), true);
		}

		MetaExpedientEntity metaExpedientPare = null;
		if (procedimentImportat.getPareId() != null) {
			metaExpedientPare = entityComprovarHelper.comprovarMetaExpedient(entitat, procedimentImportat.getPareId());
		}

		Long organGestorId = procedimentImportat.getOrganGestor() != null ? procedimentImportat.getOrganGestor().getId() : null;

		MetaExpedientEntity procedimentCreat = MetaExpedientEntity.getBuilder(
				procedimentImportat.getCodi(),
				procedimentImportat.getNom(),
				procedimentImportat.getDescripcio(),
				procedimentImportat.getSerieDocumental(),
				procedimentImportat.getClassificacio(),
				procedimentImportat.isNotificacioActiva(),
				entitat,
				metaExpedientPare,
				organGestorId == null ? null : organGestorRepository.getReferenceById(organGestorId),
				procedimentImportat.isGestioAmbGrupsActiva(),
				procedimentImportat.isInteressatObligatori(),
				procedimentImportat.isPermisDirecte()).
				expressioNumero(procedimentImportat.getExpressioNumero()).
				tipusClassificacio(procedimentImportat.getTipusClassificacio()).build();

		if (procedimentImportat.getTipusProcedimentServei()!=null) {
			procedimentCreat.setTipusProcedimentServei(procedimentImportat.getTipusProcedimentServei());
		} else {
			procedimentCreat.setTipusProcedimentServei(TipusProcedimentServeiEnum.PROCEDIMENT);
		}

		MetaExpedientEntity metaExpedientEntity = metaExpedientRepository.save(procedimentCreat);
		if (procedimentImportat.getCarpetes() != null && procedimentImportat.getCarpetes().size()>0) {
			//crear estructura carpetes per defecte
			crearEstructuraCarpetesDto(
					procedimentImportat.getCarpetes(),
					metaExpedientEntity);
		}

		if (RolHelper.isAdminOrgan(rolActual)) {
			canviarRevisioADisseny(entitatId, metaExpedientEntity.getId(), organId);
		} else {
			metaExpedientEntity.updateRevisioEstat(MetaExpedientRevisioEstatEnumDto.REVISAT);
		}

		if (procedimentImportat.getMetaDocuments() != null) {
			for (MetaDocumentDto metaDocumentDto : procedimentImportat.getMetaDocuments()) {
				//Els tipus de document per defecte desactivats no es creen encara que el fitxer els porti.
				if (!metaDocumentHelper.isCreacioAutomaticaPermesa(metaExpedientEntity, metaDocumentDto.getCodi())) {
					continue;
				}
				MetaDocumentEntity metaDocumentEntity = metaDocumentHelper.create(entitatId, procedimentCreat.getId(), metaDocumentDto, metaDocumentDto.getPlantillaNom(), metaDocumentDto.getPlantillaContentType(), metaDocumentDto.getPlantillaContingut(), rolActual, organId);
				MetaDocumentDto metaDocumentCreated = conversioTipusHelper.convertir(metaDocumentEntity, MetaDocumentDto.class);
				if (metaDocumentDto.getMetaDades() != null) {
					for (MetaDadaDto metaDadaDto : metaDocumentDto.getMetaDades()) {
						if (metaDadaDto.getTipus() == MetaDadaTipusEnumDto.DOMINI) {
							dominiCreateIfNotExists(entitat, metaDadaDto.getValorString(), metaDadaDto.getDomini());
						}
						metaDadaHelper.create(entitatId, metaDocumentCreated.getId(), metaDadaDto, rolActual, organId);
					}
				}
			}
		}

		if (procedimentImportat.getMetaDades() != null) {
			for (MetaDadaDto metaDadaDto : procedimentImportat.getMetaDades()) {
				if (metaDadaDto.getTipus() == MetaDadaTipusEnumDto.DOMINI) {
					dominiCreateIfNotExists(entitat, metaDadaDto.getValorString(), metaDadaDto.getDomini());
				}
				metaDadaHelper.create(entitatId, procedimentCreat.getId(), metaDadaDto, rolActual, organId);
			}
		}

		if (procedimentImportat.getEstats() != null) {
			for (ExpedientEstatDto expedientEstatDto : procedimentImportat.getEstats()) {
				expedientEstatDto.setMetaExpedientId(procedimentCreat.getId());
				ExpedientEstatDto expedientEstatCreated = expedientEstatHelper.createExpedientEstat(
						entitatId,
						expedientEstatDto,
						rolActual,
						organId);
				//Al haver creat el estat, recorrem les tasques per si aquest estat estava referenciat, actualizar el ID.
				if (procedimentImportat.getTasques() != null) {
					for (MetaExpedientTascaDto metaExpedientTascaDto : procedimentImportat.getTasques()) {
						if (metaExpedientTascaDto.getEstatIdCrearTasca() != null && metaExpedientTascaDto.getEstatIdCrearTasca().equals(expedientEstatDto.getId())) {
							metaExpedientTascaDto.setEstatIdCrearTasca(expedientEstatCreated.getId());
						}
						if (metaExpedientTascaDto.getEstatIdFinalitzarTasca() != null && metaExpedientTascaDto.getEstatIdFinalitzarTasca().equals(expedientEstatDto.getId())) {
							metaExpedientTascaDto.setEstatIdFinalitzarTasca(expedientEstatCreated.getId());
						}
					}
				}
			}
		}

		if (procedimentImportat.getTasques() != null) {
			for (MetaExpedientTascaDto metaExpedientTascaDto : procedimentImportat.getTasques()) {
				tascaCreate(
						entitatId,
						procedimentCreat.getId(),
						metaExpedientTascaDto,
						rolActual,
						organId);
			}
		}

		if (procedimentImportat.getGrups() != null) {
			for (GrupDto grupDto : procedimentImportat.getGrups()) {
				//Afegeix el grup al procediment, si el troba, sino el crea dins la entitat
				grupCreate(metaExpedientEntity, entitatId, grupDto);
			}
		}
	}

	private void grupCreate(MetaExpedientEntity entity, Long entitatId, GrupDto grupDto) {
		GrupEntity grup = grupRepository.findByEntitatIdAndCodi(entitatId, grupDto.getCodi());
		if (grup == null) {
			GrupDto grupCreated = grupHelper.create(entitatId, grupDto);
			grup = grupRepository.getReferenceById(grupCreated.getId());
		}
		entity.addGrup(grup);
	}

	private void dominiCreateIfNotExists(EntitatEntity entitat, String codiDomini, DominiDto dominiDto) {
		List<DominiEntity> dominis = dominiRepository.findByEntitatAndCodi(entitat, codiDomini);
		if (dominis == null || dominis.isEmpty() && dominiDto != null) {
			dominiHelper.create(entitat.getId(), dominiDto, false);
		}
	}

	public void updateFromImport(Long entitatId, MetaExpedientExportDto procedimentImportat, String rolActual, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);

		if (procedimentImportat.getOrganGestor() != null) {
			entityComprovarHelper.comprovarPermisOrganGestor(
					entitatId,
					procedimentImportat.getOrganGestor().getId(),
					true);
		}

		MetaExpedientEntity procedimentOriginal = entityComprovarHelper.comprovarMetaExpedient(entitat, procedimentImportat.getId());
		Long organGestorId = procedimentImportat.getOrganGestor() != null ? procedimentImportat.getOrganGestor().getId() : null;
		OrganGestorEntity organGestorEntity = organGestorId == null ? null : organGestorRepository.getReferenceById(organGestorId);

		procedimentOriginal.update(
				procedimentOriginal.getCodi(), //El codi no s'actualitza, s'agafa del entity no del metaExpedientDto
				procedimentImportat.getNom(),
				procedimentImportat.getDescripcio(),
				procedimentImportat.getClassificacio(),
				procedimentImportat.getSerieDocumental(),
				procedimentImportat.getExpressioNumero(),
				procedimentImportat.isNotificacioActiva(),
				procedimentOriginal.getPare(), //El pare no s'actualitza, s'agafa del entity no del metaExpedientDto
				organGestorEntity,
				procedimentImportat.isGestioAmbGrupsActiva(),
				procedimentImportat.getTipusClassificacio(),
				procedimentImportat.isInteressatObligatori(),
				false);

		if (procedimentImportat.getTipusProcedimentServei()!=null) {
			procedimentImportat.setTipusProcedimentServei(procedimentImportat.getTipusProcedimentServei());
		} else {
			procedimentImportat.setTipusProcedimentServei(TipusProcedimentServeiEnum.PROCEDIMENT);
		}

		Long metaExpedientEntityId = procedimentOriginal.getId();

		//Actualitzar estructura carpetes
		if (procedimentImportat.getCarpetes() != null && procedimentImportat.getCarpetes().size()>0) {
			crearEstructuraCarpetesDto(procedimentImportat.getCarpetes(), procedimentOriginal);
		}

		/**
		 * ACTUALITZACIO   de   D O C U M E N T S
		 */
		if (procedimentImportat.getMetaDocuments() != null) {

			for (MetaDocumentDto metaDocumentDto : procedimentImportat.getMetaDocuments()) {

				//Cercar el metaDocument per codi dins el procediment actual, si existeix s'actualitza, sino es crea
				MetaDocumentEntity mdE = metaDocumentHelper.findByCodiAndProcediment(procedimentOriginal, metaDocumentDto.getCodi());
				Long metaDocumentCreatedId = null;

				//Els tipus de document creats per defecte només els pot modificar un administrador
				//d'entitat: si la importació la fa un altre rol es deixen tal com estan en lloc
				//d'avortar tota la importació.
				if (mdE != null && !metaDocumentHelper.potModificar(mdE)) {
					continue;
				}

				//Els tipus de document per defecte desactivats no es creen encara que el fitxer els porti;
				//si el procediment ja el té, s'actualitza igual que la resta.
				if (mdE == null && !metaDocumentHelper.isCreacioAutomaticaPermesa(procedimentOriginal, metaDocumentDto.getCodi())) {
					continue;
				}

				if (mdE!=null) {
					metaDocumentCreatedId = metaDocumentHelper.update(
						metaExpedientEntityId,
						metaDocumentDto,
						metaDocumentDto.getPlantillaNom(),
						metaDocumentDto.getPlantillaContentType(),
						metaDocumentDto.getPlantillaContingut()).getId();
				} else {
					metaDocumentCreatedId = metaDocumentHelper.create(
							entitatId,
							metaExpedientEntityId,
							metaDocumentDto,
							metaDocumentDto.getPlantillaNom(),
							metaDocumentDto.getPlantillaContentType(),
							metaDocumentDto.getPlantillaContingut(),
							rolActual,
							organId).getId();
				}

				//Actualitzar les metadades del document
				if (metaDocumentDto.getMetaDades() != null) {
					for (MetaDadaDto metaDadaDto : metaDocumentDto.getMetaDades()) {
						//Si la metadada es de tipus domini, comprovam que el domini esta creat
						if (MetaDadaTipusEnumDto.DOMINI.equals(metaDadaDto.getTipus())) {
							dominiCreateIfNotExists(entitat, metaDadaDto.getValorString(), metaDadaDto.getDomini());
						}
						MetaDadaEntity metaDadaEntity = metaDadaHelper.findByMetaNodeAndCodi(mdE, metaDadaDto.getCodi());
						if (metaDadaEntity==null) {
							metaDadaHelper.create(entitatId, metaDocumentCreatedId, metaDadaDto, rolActual, organId);
						} else {
							metaDadaEntity.update(metaDadaDto);
						}
					}
				}
			}
		} // FI METADOCUMENTS

		/**
		 * ACTUALITZACIO   de   M E T A D A D E S
		 */
		if (procedimentImportat.getMetaDades() != null) {

			for (MetaDadaDto metaDadaDto : procedimentImportat.getMetaDades()) {
				if (MetaDadaTipusEnumDto.DOMINI.equals(metaDadaDto.getTipus())) {
					dominiCreateIfNotExists(entitat, metaDadaDto.getValorString(), metaDadaDto.getDomini());
				}
				MetaDadaEntity metaDadaEntity = metaDadaHelper.findByMetaNodeAndCodi(procedimentOriginal, metaDadaDto.getCodi());
				if (metaDadaEntity==null) {
					metaDadaHelper.create(entitatId, metaExpedientEntityId, metaDadaDto, rolActual, organId);
				} else {
					metaDadaEntity.update(metaDadaDto);
				}
			}
		}

		/**
		 * ACTUALITZACIO   de   E S T A T S
		 */
		if (procedimentImportat.getEstats() != null) {

			for (ExpedientEstatDto expedientEstatDto : procedimentImportat.getEstats()) {

				//Actualitzam o cream el estat per l'expedient segons el cas
				ExpedientEstatEntity expEstatEntity = expedientEstatHelper.findByMetaExpedientAndCodi(procedimentOriginal, expedientEstatDto.getCodi());
				Long expedientEstatCreatedId = null;
				if (expEstatEntity==null) {
					expedientEstatDto.setMetaExpedientId(metaExpedientEntityId);
					ExpedientEstatDto expedientEstatCreated = expedientEstatHelper.createExpedientEstat(
							entitatId,
							expedientEstatDto,
							rolActual,
							organId);
					expedientEstatCreatedId = expedientEstatCreated.getId();
				} else {
					ExpedientEstatEntity expedientEstatUpdated = expedientEstatHelper.updateExpedientEstat(procedimentOriginal, expEstatEntity, entitatId, expedientEstatDto, rolActual, organId);
					expedientEstatCreatedId = expedientEstatUpdated.getId();
				}

				//Actualitzam el estat inicial per defecte al crear una tasca amb el ID que acabam de crear/actualitzar
				//Ja que segurament ha canviat respecte al inicial
				if (procedimentImportat.getTasques() != null) {
					for (MetaExpedientTascaDto metaExpedientTascaDto : procedimentImportat.getTasques()) {
						if (metaExpedientTascaDto.getEstatIdCrearTasca() != null &&
							metaExpedientTascaDto.getEstatIdCrearTasca().equals(expedientEstatDto.getId())) {
								metaExpedientTascaDto.setEstatIdCrearTasca(expedientEstatCreatedId);
						}
						if (metaExpedientTascaDto.getEstatIdFinalitzarTasca() != null &&
							metaExpedientTascaDto.getEstatIdFinalitzarTasca().equals(expedientEstatDto.getId())) {
								metaExpedientTascaDto.setEstatIdFinalitzarTasca(expedientEstatCreatedId);
						}
					}
				}
			}
		}

		/**
		 * ACTUALITZACIO   de   T A S Q U E S
		 */
		if (procedimentImportat.getTasques() != null) {
			for (MetaExpedientTascaDto metaExpedientTascaDto : procedimentImportat.getTasques()) {

				MetaExpedientTascaEntity metaExpTascaEntity = findTascaByMetaExpedientAndCodi(
						procedimentOriginal,
						metaExpedientTascaDto.getCodi());

				if (metaExpTascaEntity==null) {
					tascaCreate(
							entitatId,
							metaExpedientEntityId,
							metaExpedientTascaDto,
							rolActual,
							organId);
				} else {
					tascaUpdate(metaExpTascaEntity, metaExpedientTascaDto);
				}
			}
		}

		/**
		 * CREACIO - ACTUALITZACIO   de   G R U P S
		 */
		if (procedimentImportat.getGrups() != null) {
			for (GrupDto grupDto : procedimentImportat.getGrups()) {
				if (!procedimentOriginal.hasGrup(grupDto.getId())) {
					//Afegeix el grup al procediment, si el troba, sino el crea dins la entitat
					grupCreate(procedimentOriginal, entitatId, grupDto);
				}
			}
		}
	}

	public MetaExpedientEntity updateActiu(Long entitatId, Long id, boolean actiu, String rolActual, Long organId) {
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedientEntity = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, id, organId, true);
		metaExpedientEntity.updateActiu(actiu);

		if (RolHelper.isAdminOrgan(rolActual)) {
			canviarRevisioADisseny(entitatId, metaExpedientEntity.getId(), organId);
		}

		contingutLogHelper.logProcediment(
				metaExpedientEntity,
				actiu?LogTipusEnumDto.ACTIVACIO:LogTipusEnumDto.DESACTIVACIO,
				metaExpedientEntity.getClassificacio(),
				metaExpedientEntity.getNom());

		return metaExpedientEntity;
	}

	public MetaExpedientEntity delete(Long entitatId, Long id, Long organId) {

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedient = entityComprovarHelper.comprovarAccesMetaExpedient(entitat, id, organId, true);

		metaExpedientTascaRepository.deleteMetaExpedientTascaByMetaExpedient(metaExpedient);

		List<ExpedientEntity> expedients = expedientRepository.findByMetaExpedient(metaExpedient);
		boolean allEsborats = true;
		for (ExpedientEntity expedientEntity : expedients) {
			if (expedientEntity.getEsborrat() == 0) {
				allEsborats = false;
			}
		}
		if (expedients.size() > 0) {
			if (allEsborats) {
				throw new ExisteixenExpedientsEsborratsException();
			} else {
				throw new ExisteixenExpedientsException();
			}

		}

		//esborrar les carpetes per defecte
		metaExpedientCarpetaHelper.removeAllCarpetes(metaExpedient);

		List<HistoricExpedientEntity> historicsExpedient = historicExpedientRepository.findByMetaExpedient(metaExpedient);
		for (HistoricExpedientEntity historicEntity : historicsExpedient) {
			historicExpedientRepository.delete(historicEntity);
		}
		List<HistoricInteressatEntity> historicsInteressats = historicInteressatRepository.findByMetaExpedient(metaExpedient);
		for (HistoricInteressatEntity historicEntity : historicsInteressats) {
			historicInteressatRepository.delete(historicEntity);
		}
		List<HistoricUsuariEntity> historicsUsuari = historicUsuariRepository.findByMetaExpedient(metaExpedient);
		for (HistoricUsuariEntity historicEntity : historicsUsuari) {
			historicUsuariRepository.delete(historicEntity);
		}

		// Esborra l'expedient de les preferències d'usuari per a evitar errors de FK
		List<UsuariEntity> usuarisAmbAquestProcedient = usuariRepository.findByProcediment(metaExpedient);
		for (UsuariEntity usuari: usuarisAmbAquestProcedient) {
			usuari.updateProcediment(null);
		}

		// Els permisos (ACL) no s'esborren en cascada: ni els del procediment ni els de les
		// seves relacions procediment-òrgan, que s'esborren en cascada amb el procediment.
		if (metaExpedient.getMetaExpedientOrganGestors() != null) {
			for (MetaExpedientOrganGestorEntity metaExpedientOrganGestor: metaExpedient.getMetaExpedientOrganGestors()) {
				permisosHelper.deleteAcl(metaExpedientOrganGestor.getId(), MetaExpedientOrganGestorEntity.class);
			}
		}
		permisosHelper.deleteAcl(metaExpedient.getId(), MetaNodeEntity.class);

		metaExpedientRepository.delete(metaExpedient);

		return metaExpedient;
	}

	private void actualitzaAvisosSyncProcediments(Map<String, String[]> avisosProcedimentsOrgans, Long entitatId) {

		List<AvisEntity> avisosSinc = avisRepository.findByEntitatIdAndAssumpte(entitatId, PROCEDIMENT_ORGAN_NO_SYNC);
		if (avisosSinc != null && !avisosSinc.isEmpty()) {
			avisRepository.deleteAll(avisosSinc);
		}
		if (!avisosProcedimentsOrgans.isEmpty()) {
			String missatgeAvis = "";
			for(Map.Entry<String, String[]> avisProc: avisosProcedimentsOrgans.entrySet()) {
				missatgeAvis += " - Procediment '" + avisProc.getKey() + "': actualment a l'òrgan " + avisProc.getValue()[0] + ", i hauria de pertànyer a l'òrgan " + avisProc.getValue()[1] + " </br>";
			}
			missatgeAvis += "Realitzi una actualizació d'òrgans per a resoldre aquesta situació, o revisi la configuració dels procediments al repositori de procediments";
			Date ara = new Date();
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(ara);
			calendar.add(Calendar.YEAR, 1);
			AvisEntity avis = AvisEntity.getBuilder(
					PROCEDIMENT_ORGAN_NO_SYNC,
					missatgeAvis,
					ara,
					calendar.getTime(),
					AvisNivellEnumDto.ERROR,
					true,
					entitatId).build();
			avisRepository.save(avis);
		}
	}

	private String msg(String codi) {
		return messageHelper.getMessage(codi);
	}
	private String msg(String codi, Object... params) {
		return messageHelper.getMessage(codi, params);
	}

	private static final Logger logger = LoggerFactory.getLogger(MetaExpedientHelper.class);

}
