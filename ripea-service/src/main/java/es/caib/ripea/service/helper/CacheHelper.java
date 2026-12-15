package es.caib.ripea.service.helper;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.acls.model.Acl;
import org.springframework.security.acls.model.MutableAclService;
import org.springframework.security.acls.model.NotFoundException;
import org.springframework.security.acls.model.ObjectIdentity;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DadaEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.DocumentNotificacioEntity;
import es.caib.ripea.persistence.entity.DocumentPortafirmesEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.MetaDadaEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.NodeEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.AclSidRepository;
import es.caib.ripea.persistence.repository.DadaRepository;
import es.caib.ripea.persistence.repository.DocumentNotificacioRepository;
import es.caib.ripea.persistence.repository.DocumentPortafirmesRepository;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.ExpedientTascaRepository;
import es.caib.ripea.persistence.repository.MetaDadaRepository;
import es.caib.ripea.persistence.repository.MetaDocumentRepository;
import es.caib.ripea.persistence.repository.NodeRepository;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.plugin.usuari.DadesUsuari;
import es.caib.ripea.service.helper.PermisosHelper.ObjectIdentifierExtractor;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArbreDto;
import es.caib.ripea.service.intf.dto.ComunitatDto;
import es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioEstatEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ErrorsValidacioTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDadaDto;
import es.caib.ripea.service.intf.dto.MetaDocumentDto;
import es.caib.ripea.service.intf.dto.MultiplicitatEnumDto;
import es.caib.ripea.service.intf.dto.MunicipiDto;
import es.caib.ripea.service.intf.dto.NivellAdministracioDto;
import es.caib.ripea.service.intf.dto.OrganEstatEnumDto;
import es.caib.ripea.service.intf.dto.OrganGestorDto;
import es.caib.ripea.service.intf.dto.OrganismeDto;
import es.caib.ripea.service.intf.dto.PaisDto;
import es.caib.ripea.service.intf.dto.ProvinciaDto;
import es.caib.ripea.service.intf.dto.ResultatConsultaDto;
import es.caib.ripea.service.intf.dto.ResultatDominiDto;
import es.caib.ripea.service.intf.dto.TipusViaDto;
import es.caib.ripea.service.intf.dto.UnitatOrganitzativaDto;
import es.caib.ripea.service.intf.dto.ValidacioErrorDto;
import es.caib.ripea.service.intf.exception.DominiException;
import es.caib.ripea.service.intf.model.sse.ErrorsValidacioChangedEvent;
import es.caib.ripea.service.intf.utils.Utils;
import es.caib.ripea.service.permission.ExtendedPermission;

@Component
public class CacheHelper {

	@Autowired private EntitatRepository entitatRepository;
	@Autowired private DadaRepository dadaRepository;
	@Autowired private NodeRepository nodeRepository;
	@Autowired private ExpedientRepository expedientRepository;
	@Autowired private DocumentRepository documentRepository;
	@Autowired private MetaDadaRepository metaDadaRepository;
	@Autowired private MetaDocumentRepository metaDocumentRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private PermisosHelper permisosHelper;
	@Autowired private PermisosEntitatHelper permisosEntitatHelper;
	@Autowired private UsuariRepository usuariRepository;
	@Autowired private ExpedientTascaRepository expedientTascaRepository;
	@Autowired private DocumentPortafirmesRepository documentPortafirmesRepository;
	@Autowired private DocumentNotificacioRepository documentNotificacioRepository;
	@Autowired private AclSidRepository aclSidRepository;
	@Autowired private ExpedientPeticioRepository expedientPeticioRepository;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private OrganGestorHelper organGestorHelper;
	@Autowired private OrganGestorRepository organGestorRepository;
	@Autowired private ExpedientPeticioHelper expedientPeticioHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private MutableAclService aclService;
	@Autowired private EventHelper eventHelper;
	@Autowired private CacheManager cacheManager;
	// Per cridar els mètodes @CacheEvict d'aquesta mateixa classe a través del proxy
	@Lazy @Autowired private CacheHelper self;
	
	private PluginHelper pluginHelper;
	@Autowired
	public void setPluginHelper(PluginHelper pluginHelper) {
		this.pluginHelper = pluginHelper;
	}
	
	@Cacheable(value = "tasquesUsuari", key="#usuariCodi")
	public long countTasquesPendents(String usuariCodi) {
		logger.debug("Consulta tasques pendents (usuariCodi=" + usuariCodi + ")");
		UsuariEntity usuariEntity = usuariRepository.findByCodi(usuariCodi);
		return expedientTascaRepository.countTasquesPendents(usuariEntity);
	}
	@CacheEvict(value = "tasquesUsuari", key="#usuariCodi")
	public void evictCountTasquesPendents(String usuariCodi) {}

	@Cacheable(value = "entitatsUsuariIds", key="#usuariCodi")
	public List<Long> findEntitatsIdsAccessiblesUsuari(String usuariCodi) {
		List<EntitatEntity> entitats = findEntitatsPermisosUsuari(usuariCodi);
		List<Long> resultat = new ArrayList<Long>();
		if (entitats!=null) {
			for (EntitatEntity entitat: entitats) {
				resultat.add(entitat.getId());
			}
		}
		return resultat;
	}
	
	@Cacheable(value = "entitatsUsuari", key="#usuariCodi")
	public List<EntitatDto> findEntitatsAccessiblesUsuari(String usuariCodi) {
		List<EntitatEntity> entitats = findEntitatsPermisosUsuari(usuariCodi);
		List<EntitatDto> resposta = conversioTipusHelper.convertirList(entitats, EntitatDto.class);
		permisosEntitatHelper.omplirPermisosPerEntitats(resposta, false);
		return resposta;
	}
	
	private List<EntitatEntity> findEntitatsPermisosUsuari(String usuariCodi) {
		logger.debug("Consulta entitats accessibles (usuariCodi=" + usuariCodi + ")");
		List<EntitatEntity> entitats = entitatRepository.findByActiva(true);
		permisosHelper.filterGrantedAny(
				entitats,
				new ObjectIdentifierExtractor<EntitatEntity>() {
					public Long getObjectIdentifier(EntitatEntity entitat) {
						return entitat.getId();
					}
				},
				EntitatEntity.class,
				new Permission[] {
					ExtendedPermission.READ,
					ExtendedPermission.ADMINISTRATION},
				SecurityContextHolder.getContext().getAuthentication());
		List<Long> objectsIds = permisosHelper.getObjectsIdsWithPermission(
				OrganGestorEntity.class,
				ExtendedPermission.ADMINISTRATION);
		if (objectsIds != null && !objectsIds.isEmpty()) {
			List<EntitatEntity> entitatsOfOrgans = entitatRepository.findByOrgansIds(objectsIds);
			entitats.addAll(entitatsOfOrgans);
			// remove duplicates
			entitats = new ArrayList<EntitatEntity>(new HashSet<EntitatEntity>(entitats));
		}
		return entitats;
	}
	
	@CacheEvict(value = {"entitatsUsuari", "entitatsUsuariIds"}, key="#usuariCodi")
	public void evictEntitatsAccessiblesUsuari(String usuariCodi) {}

	@CacheEvict(value = {"entitatsUsuari", "entitatsUsuariIds"}, allEntries=true)
	public void evictEntitatsAccessiblesAllUsuaris() {}
	
	@Cacheable(value = "findOrganismesEntitatAmbPermis", key="{#entitatId, #usuariCodi}")
	public List<OrganGestorDto> findOrganismesEntitatAmbPermis(Long entitatId, String usuariCodi) {
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false);
		return conversioTipusHelper.convertirList(
				organGestorHelper.findAmbEntitatPermis(
						entitat,
						ExtendedPermission.ADMINISTRATION),
				OrganGestorDto.class);
	}
	
	@Cacheable(value = "findOrganismesEntitatAmbPermisDisseny", key="{#entitatId, #usuariCodi}")
	public List<OrganGestorDto> findOrganismesEntitatAmbPermisDisseny(Long entitatId, String usuariCodi) {
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false);
		return conversioTipusHelper.convertirList(
				organGestorHelper.findAmbEntitatPermis(entitat, ExtendedPermission.DISSENY),
				OrganGestorDto.class);
	}
	
	@CacheEvict(value = "findOrganismesEntitatAmbPermis", key="{#entitatId, #usuariCodi}")
	public void evictOrganismesEntitatAmbPermis(Long entitatId, String usuariCodi) {}
	@CacheEvict(value = "findOrganismesEntitatAmbPermis", allEntries = true)
	public void evictAllOrganismesEntitatAmbPermis() {}
	@CacheEvict(value = "findOrganismesEntitatAmbPermisDisseny", key="{#entitatId, #usuariCodi}")
	public void evictOrganismesEntitatAmbPermisDisseny(Long entitatId, String usuariCodi) {}

	/**
	 * Esborra en aquest node les caches que depenen dels rols i dels permisos de l'usuari. Les fa servir l'inici
	 * de sessió (els rols poden haver canviat a Keycloak) i el canvi de codi d'usuari, per als dos codis.
	 */
	public void evictCachesUsuari(String usuariCodi) {
		self.evictEntitatsAccessiblesUsuari(usuariCodi);
		self.evictFindRolsAmbCodi(usuariCodi);
		self.evictCountAnotacionsPendents(usuariCodi);
		// La clau d'aquestes caches és {entitatId, usuariCodi}: s'evicta l'entrada de l'usuari per a cada entitat
		for (Long entitatId : entitatRepository.findAllIds()) {
			self.evictOrganismesEntitatAmbPermis(entitatId, usuariCodi);
			self.evictOrganismesEntitatAmbPermisDisseny(entitatId, usuariCodi);
		}
	}
	
	//Metode de encapsulament, ja que el metode send comanda podria donar errors de connexio
	//i en tal cas el metode no quedaria cacheat si incloem la crida a comanda dins el metode anotat amb "Cacheable"
	// @Transactional perquè es pot cridar des d'un fil de segon pla (ValidacioRecalculAsyncExecutor), que no té
	// cap sessió de Hibernate oberta; tant el càlcul de validacions com l'avís a COMANDA naveguen per relacions
	// lazy i necessiten la sessió durant tota la crida. Si ja hi ha transacció (crida des d'una petició) s'hi
	// participa i el readOnly no hi té cap efecte.
	@Transactional(readOnly = true)
	public List<ValidacioErrorDto> findErrorsValidacioPerNodeAndSendComanda(Long nodeId) {
		List<ValidacioErrorDto> errors = findErrorsValidacioPerNode(nodeId);
		NodeEntity node = nodeRepository.findById(nodeId).get();
		if (node instanceof ExpedientEntity) {
			pluginHelper.comandaAvisSend((ExpedientEntity)node, errors);
		}
		return errors;
	}
	
	// Mateixa feina que findErrorsValidacioPerNode però amb transacció pròpia, per poder-lo cridar des d'un fil de
	// segon pla (ValidacioRecalculAsyncExecutor) que no té cap sessió de Hibernate oberta. No s'anota
	// findErrorsValidacioPerNode directament perquè és un mètode molt cridat (una vegada per fila de graella) i
	// en els encerts de cache no ha de prendre cap connexió del pool. Com que la crida és interna, no passa pel
	// proxy: recalcula sempre i no reescriu la cache, que es tornarà a omplir a la següent lectura.
	@Transactional(readOnly = true)
	public List<ValidacioErrorDto> findErrorsValidacioPerNodeEnTransaccio(Long nodeId) {
		return findErrorsValidacioPerNode(nodeId);
	}

	@Cacheable(value = "errorsValidacioNode", key = "#nodeId")
	public List<ValidacioErrorDto> findErrorsValidacioPerNode(Long nodeId) {

		logger.debug("Consulta dels errors de validació pel node (nodeId=" + nodeId + ")");
		
		NodeEntity node = nodeRepository.findById(nodeId).get();
		List<ValidacioErrorDto> errors = new ArrayList<ValidacioErrorDto>();
		List<DadaEntity> dades = dadaRepository.findByNode(node);
		
		// Valida dades específiques del meta-node
		List<MetaDadaEntity> metaDades = metaDadaRepository.findByMetaNodeAndActivaTrueAndMultiplicitatIn(node.getMetaNode(),
					new MultiplicitatEnumDto [] {
						MultiplicitatEnumDto.M_1,
						MultiplicitatEnumDto.M_1_N
					});
		
		for (MetaDadaEntity metaDada: metaDades) {
			boolean trobada = false;
			for (DadaEntity dada: dades) {
				if (dada.getMetaDada() != null && dada.getMetaDada().equals(metaDada)) {
					trobada = true;
					break;
				}
			}
			if (!trobada) {
				errors.add(
						crearValidacioError(
								metaDada,
								metaDada.getMultiplicitat()));
			}
		}
		
		if (node instanceof ExpedientEntity) {
			
			ExpedientEntity expedient = (ExpedientEntity)node;
			List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
			
			// Valida documents específics del meta-node
			List<MetaDocumentEntity> metaDocumentsDelMetaExpedient = metaDocumentRepository.findByMetaExpedientAndMultiplicitatInAndActiuTrue(
					expedient.getMetaExpedient(),
					new MultiplicitatEnumDto [] {
						MultiplicitatEnumDto.M_1,
						MultiplicitatEnumDto.M_1_N
					});
			
			for (MetaDocumentEntity metaDocument: metaDocumentsDelMetaExpedient) {
				boolean trobat = false;
				// #1667 - ELs tipus de documents inactius no haurien de validar-se als expedients
				if (metaDocument.isActiu()) {
					for (DocumentEntity document: documents) {
						if (document.getMetaDocument() != null && document.getMetaDocument().equals(metaDocument)) {
							trobat = true;
							break;
						}
					}
				}
				if (!trobat)
					errors.add(
							crearValidacioError(
									metaDocument,
									metaDocument.getMultiplicitat(),
									ErrorsValidacioTipusEnumDto.MULTIPLICITAT));
			}
			
			for (DocumentEntity document : documents) {
				if (document.getMetaNode() == null) {
					errors.add(
							crearValidacioError(
									null,
									null,
									ErrorsValidacioTipusEnumDto.METADOCUMENT));
					break;
				}
			}
			
			for (DocumentEntity document : documents) {
				if (hasNotificacionsSenseErrorNoCaducadesPendents(document)) {
					errors.add(
							crearValidacioError(
									null,
									null,
									ErrorsValidacioTipusEnumDto.NOTIFICACIONS));
					break;
				}
			}
			
			boolean isObligarInteressatActiu = configHelper.getAsBoolean(PropertyConfig.PERMETRE_OBLIGAR_INTERESSAT);
			MetaExpedientEntity procediment = expedient.getMetaExpedient();
			if (isObligarInteressatActiu && procediment.isInteressatObligatori()
					&& (expedient.getInteressatsORepresentants() == null
							|| expedient.getInteressatsORepresentants().isEmpty())) {
				errors.add(crearValidacioError(null, null, ErrorsValidacioTipusEnumDto.INTERESSATS));
			}
			
			//Validar les tasques del expedient
			/*List<ExpedientTascaEntity> tasquesExpedient = expedientTascaRepository.findByExpedient(expedient, null);
			if (tasquesExpedient!=null) {
				for (ExpedientTascaEntity tasca: tasquesExpedient) {
					if (!TascaEstatEnumDto.FINALITZADA.equals(tasca.getEstat()) &&
						!TascaEstatEnumDto.CANCELLADA.equals(tasca.getEstat())) {
						errors.add(crearValidacioError(null, null, ErrorsValidacioTipusEnumDto.TASQUES));
					} else {
						List<MetaExpedientTascaValidacioDto> validacions = tascaHelper.getValidacionsPendentsTasca(tasca.getId());
						if (validacions!=null && validacions.size()>0) {
							errors.add(crearValidacioError(null, null, ErrorsValidacioTipusEnumDto.TASQUES));
						}
					}
				}
			}*/
		}
		
		if (!errors.isEmpty()) {
			// TODO: registrar a la base de dades
			// Aquesta operació és necessària per a generar els historics de forma eficient
		}
		
		return errors;
	}
	
	@CacheEvict(value = "errorsValidacioNode", key = "#nodeId")
	public void evictErrorsValidacioPerNode(Long nodeId) {
		logger.debug("### EVICT errorsValidacioNode per nodeId=" + nodeId);
	}
	
	public void evictErrorsValidacioAndNotify(Long nodeId) {
		//cridar al mètode evictErrorsValidacioPerNode de la mateixa classe, crea el problema: Self-invocation y el proxy de Spring:
		//estas llamadas son llamadas internas (this.metodo()), que van directamente al objeto real, saltándose completamente el proxy AOP
	    Cache cache = cacheManager.getCache("errorsValidacioNode");
	    if (cache != null) {
	        cache.evict(nodeId); // evict manual, no depende del proxy
	    }
		//evictErrorsValidacioPerNode(nodeId);
		ErrorsValidacioChangedEvent evce = new ErrorsValidacioChangedEvent(nodeId, findErrorsValidacioPerNode(nodeId));
		eventHelper.notifyErrorsValidacio(evce); //Notifica con datos frescos
	}
	
	@Cacheable(value = "usuariAmbCodi", key="#usuariCodi", unless = "#result == null")
	public DadesUsuari findUsuariAmbCodi(String usuariCodi) {
		return pluginHelper.dadesUsuariFindAmbCodi(usuariCodi);
	}

	@CacheEvict(value = "usuariAmbCodi", key="#usuariCodi")
	public void evictUsuariAmbCodi(String usuariCodi) {}
	
	@CacheEvict(allEntries = true, value = "usuariAmbCodi")
	@Scheduled(fixedDelay = 86400000)
	public void evictUsuariAmbCodi() {}

	@Cacheable(value = "unitatsOrganitzatives", key="#entitatCodi")
	public ArbreDto<UnitatOrganitzativaDto> findUnitatsOrganitzativesPerEntitat(
			String entitatCodi) {
		EntitatEntity entitat = entitatRepository.findByCodi(entitatCodi);
		return pluginHelper.unitatsOrganitzativesFindArbreByPare(
				entitat.getUnitatArrel());
	}
	@CacheEvict(value = "unitatsOrganitzatives", key="#entitatCodi")
	public void evictUnitatsOrganitzativesPerEntitat(
			String entitatCodi) {
	}

	@Cacheable(value = "organigrama", key="#entitatCodi")
	public Map<String, OrganismeDto> findOrganigramaByEntitat(String entitatCodi) {
		Map<String, OrganismeDto> organigrama = new HashMap<>();

		EntitatEntity entitat = entitatRepository.findByCodi(entitatCodi);
		List<OrganGestorEntity> organs = organGestorRepository.findByEntitatIdAndEstat(entitat.getId(), OrganEstatEnumDto.V);
		if (organs == null || organs.isEmpty()) {
			return organigrama;
		}
		OrganGestorEntity arrel = organGestorRepository.findByEntitatIdAndCodi(entitat.getId(), entitat.getUnitatArrel());
		if (arrel == null) {
			return organigrama;
		}
		Map<String, List<OrganGestorEntity>> organsMap = organsToMap(organs);
		organToOrganigrama(arrel, organsMap, organigrama);
		return organigrama;

	}

	@CacheEvict(value = "organigrama", key="#entitatcodi")
	public void evictFindOrganigramaByEntitat(String entitatcodi) {
	}

	private HashMap<String, List<OrganGestorEntity>> organsToMap(final List<OrganGestorEntity> organs) {

		HashMap<String, List<OrganGestorEntity>> organsMap = new HashMap<>();
		for (OrganGestorEntity organ: organs) {
			organsMap.put(organ.getCodi(), organ.getFills());
		}
		return organsMap;
	}

	private void organToOrganigrama(final OrganGestorEntity organ, final Map<String, List<OrganGestorEntity>> organsMap, Map<String, OrganismeDto> organigrama) {

		List<OrganGestorEntity> fills = organsMap.get(organ.getCodi());
		List<String> codisFills = null;
		if (fills != null && !fills.isEmpty()) {
			codisFills = new ArrayList<>();
			for (OrganGestorEntity fill: fills) {
				codisFills.add(fill.getCodi());
			}
		}
		OrganismeDto organisme = OrganismeDto.builder()
				.id(organ.getId())
				.codi(organ.getCodi())
				.nom(organ.getNom())
				.pare(organ.getPare() != null ? organ.getPare().getCodi() : null)
				.fills(codisFills)
				.estat(organ.getEstat()).build();
		organigrama.put(organ.getCodi(), organisme);
		if (fills == null) {
			return;
		}
		for (OrganGestorEntity fill : fills) {
			organToOrganigrama(fill, organsMap, organigrama);
		}
	}

	@Cacheable(value = "paisos")
	public List<PaisDto> findPaisos() {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesPaisosFindAll(),
				PaisDto.class);
	}

	@Cacheable(value = "comunitats")
	public List<ComunitatDto> findComunitats() {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesComunitatsFindAll(),
				ComunitatDto.class);
	}

	@Cacheable(value = "provincies")
	public List<ProvinciaDto> findProvincies() {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesProvinciesFindAll(),
				ProvinciaDto.class);
	}

	@Cacheable(value = "provinciesPerComunitat", key="#comunitatCodi")
	public List<ProvinciaDto> findProvinciesPerComunitat(String comunitatCodi) {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesProvinciesFindAmbComunitat(comunitatCodi),
				ProvinciaDto.class);
	}

	@Cacheable(value = "municipisPerProvincia", key="#provinciaCodi")
	public List<MunicipiDto> findMunicipisPerProvincia(String provinciaCodi) {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesMunicipisFindAmbProvincia(provinciaCodi),
				MunicipiDto.class);
	}
	@Cacheable(value = "municipisPerProvinciaPinbal", key="#provinciaCodi")
	public List<MunicipiDto> findMunicipisPerProvinciaPinbal(String provinciaCodi) {
		return conversioTipusHelper.convertirList(
				pluginHelper.dadesExternesMunicipisFindAmbProvinciaPinbal(provinciaCodi),
				MunicipiDto.class);
	}

	@Cacheable(value = "nivellAdministracio")
	public List<NivellAdministracioDto> findNivellAdministracio() {
		return pluginHelper.dadesExternesNivellsAdministracioAll();
	}

	@Cacheable(value = "tipusVia")
	public List<TipusViaDto	> findTipusVia() {
		return pluginHelper.dadesExternesTipusViaAll();
	}

	@Cacheable(value = "resultatConsultaDominis", key="#consulta.concat(#filtre).concat(#iniciCerca).concat(#finalCerca)")
	public ResultatDominiDto findDominisByConsutla(
			JdbcTemplate jdbcTemplate,
			String consulta,
			String filtre,
			int iniciCerca,
			int finalCerca) throws SQLException {
		ResultatDominiDto resultat = new ResultatDominiDto();
		Connection connection = jdbcTemplate.getDataSource().getConnection();
		try {
			if (connection == null)
				throw new DominiException("La hi ha cap connexió establerta amb el domini configurat.");
			if (connection.isClosed())
				throw new DominiException("La connexió amb el domini està tancada.");

   			boolean isMySql = connection.getMetaData().getDatabaseProductName().toLowerCase().contains("mysql");
			jdbcTemplate.setMaxRows(finalCerca);
			boolean compatible = true;
			
//   		### SI ÉS UNA BBDD MYSQL I HI HA FILTRE
   			if (isMySql && !filtre.isEmpty()) {
   				jdbcTemplate.setMaxRows(0);
   				consulta = "SELECT * FROM (" + consulta + ") RESULT WHERE LOWER(RESULT.VALOR) LIKE LOWER('%"+ filtre + "%')";
   			}
   			
//			### NOMÉS PAGINACIÓ SENSE FILTRE
   			if (isMySql && filtre.isEmpty()) {
   				consulta += " LIMIT " + iniciCerca + "," + finalCerca;
   			}
   			
//   		### SI ÉS UNA BBDD ORACLE I HI HA FILTRE
   			if (!isMySql && !filtre.isEmpty()) {
   				jdbcTemplate.setMaxRows(0);
   				consulta = "SELECT * FROM (" + consulta + ") WHERE LOWER(VALOR) LIKE LOWER('%"+ filtre + "%')";
   			}
   			
   			if (!isMySql && filtre.isEmpty()) {
//   			### ORACLE > 12C OR ORACLE < 12C
   				if (isOracleVersionGtOrEq12c(jdbcTemplate, connection)) {
					consulta += " OFFSET " + iniciCerca + " ROWS FETCH NEXT " + finalCerca + " ROWS ONLY";
				} else if (!isOracleVersionGtOrEq12c(jdbcTemplate, connection)) {
					StringBuilder consultaBuilder = new StringBuilder(consulta);
					consultaBuilder.insert(consulta.toLowerCase().indexOf("valor") + 5, ", ROWNUM AS RW ");
					consulta = "SELECT * FROM (" + consultaBuilder + ") WHERE RW  >= " + iniciCerca + " AND RW <= " + finalCerca;
				}
   			}
   			
   			if (!compatible)
   				throw new DominiException("La versió actual de la BBDD no és compatible amb la cerca de dominis. Consulti el seu administrador.");
   			
			if (jdbcTemplate != null) {
				List<ResultatConsultaDto> resultatConsulta = jdbcTemplate.query(consulta, new DominiRowMapperHelper());
				
				resultat.setTotalElements(resultatConsulta.size());
				resultat.setResultat(resultatConsulta);
			}
		} catch (Exception e) {
			throw new DominiException(
					"No s'ha pogut recuperar el resultat de consulta: " + e.getMessage(),
					e.getCause());
		} finally {
			try {
				connection.close();
			} catch (SQLException ex) {
				logger.error("Hi ha hagut un error tancant la connexió JDBC", ex);
			}
		}
		return resultat;
	}
	
	@Cacheable(value = "resultatConsultaDominis", key="#consulta.concat(#dadaValor)")
	public ResultatConsultaDto getValueSelectedDomini(
			JdbcTemplate jdbcTemplate,
			String consulta,
			String dadaValor) throws SQLException {
		List<ResultatConsultaDto> resultat = new ArrayList<ResultatConsultaDto>();
		Connection connection = jdbcTemplate.getDataSource().getConnection();
		try {
			if (connection == null)
				throw new DominiException("La hi ha cap connexió establerta amb el domini configurat.");
			if (connection.isClosed())
				throw new DominiException("La connexió amb el domini està tancada.");

   			boolean isMySql = connection.getMetaData().getDatabaseProductName().toLowerCase().contains("mysql");
			boolean compatible = true;
			
//   		### SI ÉS UNA BBDD MYSQL I HI HA FILTRE
   			if (isMySql && !dadaValor.isEmpty()) {
   				jdbcTemplate.setMaxRows(0);
   				consulta = "SELECT * FROM (" + consulta + ") RESULT WHERE RESULT.ID = '"+ dadaValor + "'";
   			}
   			
//   		### SI ÉS UNA BBDD ORACLE I HI HA FILTRE
   			if (!isMySql && !dadaValor.isEmpty()) {
   				jdbcTemplate.setMaxRows(0);
   				consulta = "SELECT * FROM (" + consulta + ") WHERE ID = '"+ dadaValor + "'";
   			}
   			
   			if (!compatible)
   				throw new DominiException("La versió actual de la BBDD no és compatible amb la cerca de dominis. Consulti el seu administrador.");
   			
			if (jdbcTemplate != null) {
				resultat = jdbcTemplate.query(consulta, new DominiRowMapperHelper());
			}
		} catch (Exception e) {
			throw new DominiException(
					"No s'ha pogut recuperar el resultat de consulta: " + e.getMessage(),
					e.getCause());
		} finally {
			try {
				connection.close();
			} catch (SQLException ex) {
				logger.error("Hi ha hagut un error tancant la connexió JDBC", ex);
			}
		}
		return !resultat.isEmpty() ? resultat.get(0) : new ResultatConsultaDto();
	}
	
	@CacheEvict(value = "resultatConsultaDominis", allEntries=true)
	public void evictFindDominisByConsulta() {}

	@Cacheable(value = "enviamentsPortafirmesAmbErrorPerExpedient", key="#expedient")
	public boolean hasEnviamentsPortafirmesAmbErrorPerExpedient(ExpedientEntity expedient) {
		boolean errorLastEnviament = false;
		//Agafant els fills del expedient, no es contemplen documents dins carpetes
		List<DocumentEntity> documentsExpedient = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		for (ContingutEntity contingut : documentsExpedient) {
			if (contingut instanceof DocumentEntity) {
				List<DocumentPortafirmesEntity> enviamentsPortafirmes = documentPortafirmesRepository.findByDocumentOrderByCreatedDateDesc(
						(DocumentEntity) contingut);
				//Si només hi ha un enviament amb error sortim del bucle
				if (enviamentsPortafirmes != null && enviamentsPortafirmes.size() > 0 && enviamentsPortafirmes.get(0).isError()) {
					errorLastEnviament = true;
					break;
				}
			}
		}
		return errorLastEnviament;
	}

	@CacheEvict(value = "enviamentsPortafirmesAmbErrorPerExpedient", key="#expedient")
	public void evictEnviamentsPortafirmesAmbErrorPerExpedient(ExpedientEntity expedient) {
	}

	@Cacheable(value = "notificacionsAmbErrorPerExpedient", key="#expedient")
	public boolean hasNotificacionsAmbErrorPerExpedient(ExpedientEntity expedient) {
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		boolean errorLastNotificacio = false; //enviaments Portafirmes amb error
		for (ContingutEntity contingut : documents) {
			if (contingut instanceof DocumentEntity) {
				List<DocumentNotificacioEntity> notificacions = documentNotificacioRepository.findByDocumentOrderByCreatedDateDesc(
						(DocumentEntity) contingut);
				//Si només hi ha una notificació amb error sortim del bucle
				if (notificacions != null && notificacions.size() > 0 && notificacions.get(0).isError()) {
					errorLastNotificacio = true;
					break;
				}
			}
		}
		return errorLastNotificacio;
	}
		
	@CacheEvict(value = "notificacionsAmbErrorPerExpedient", key="#expedient")
	public void evictNotificacionsAmbErrorPerExpedient(ExpedientEntity expedient) {}
	
	@Cacheable(value = "enviamentsPortafirmesPendentsPerExpedient", key="#expedientId")
	public boolean hasEnviamentsPortafirmesPendentsPerExpedient(Long expedientId) {
		ExpedientEntity expedient = expedientRepository.findById(expedientId).get();
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		boolean hasEnviamentsPortafirmesPendents = false; //enviaments Portafirmes amb error
		for (ContingutEntity contingut : documents) {
			if (contingut instanceof DocumentEntity) {
				List<DocumentPortafirmesEntity> enviamentsPortafirmesPendents = documentPortafirmesRepository.findByDocumentAndEstatInAndErrorOrderByCreatedDateAsc(
						(DocumentEntity) contingut,
						new DocumentEnviamentEstatEnumDto[] {
								DocumentEnviamentEstatEnumDto.PENDENT,
								DocumentEnviamentEstatEnumDto.ENVIAT
						},
						false);
				//Si hi ha només un enviament pendent sortim del bucle
				if (enviamentsPortafirmesPendents != null && enviamentsPortafirmesPendents.size() > 0) {
					hasEnviamentsPortafirmesPendents = true;
					break;
				}
			}
		}
		return hasEnviamentsPortafirmesPendents;
	}

	@CacheEvict(value = "enviamentsPortafirmesPendentsPerExpedient", key="#expedientId")
	public void evictEnviamentsPortafirmesPendentsPerExpedient(Long expedientId) {}

	@Cacheable(value = "notificacionsPendentsPerExpedient", key="#expedient")
	public boolean hasNotificacionsPendentsPerExpedient(ExpedientEntity expedient) {
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		boolean hasNotificacionsPendents = false;
		for (ContingutEntity contingut : documents) {
			if (contingut instanceof DocumentEntity) {
				DocumentEntity document = (DocumentEntity) contingut;
				if (hasNotificacionsNoFinalitzades(document)) {
					hasNotificacionsPendents = true;
					break;
				}
			}
		}
		return hasNotificacionsPendents;
	}
	
	@Cacheable(value = "dataDarrerEnviament", key="#expedient")
	public Date getDataDarrerEnviament(
			ExpedientEntity expedient) {
		List<DocumentPortafirmesEntity> lastEnviamentPortafirmesPendent = documentPortafirmesRepository.findByExpedientAndEstatInAndErrorOrderByEnviatDataDesc(
				(ExpedientEntity) expedient,
				new DocumentEnviamentEstatEnumDto[] {
						DocumentEnviamentEstatEnumDto.PENDENT,
						DocumentEnviamentEstatEnumDto.ENVIAT
				},
				false);
		return (lastEnviamentPortafirmesPendent != null && !lastEnviamentPortafirmesPendent.isEmpty()) ? lastEnviamentPortafirmesPendent.get(0).getEnviatData() : null;
	}

	@CacheEvict(value = "dataDarrerEnviament", key="#expedient")
	public void evictDataDarrerEnviament(ExpedientEntity expedient) {
	}
	
	private boolean hasNotificacionsNoFinalitzades(DocumentEntity document) {
		List<DocumentNotificacioEstatEnumDto> estatsFinals = new ArrayList<DocumentNotificacioEstatEnumDto>(Arrays.asList(
				DocumentNotificacioEstatEnumDto.FINALITZADA,
				DocumentNotificacioEstatEnumDto.FINALITZADA_AMB_ERRORS,
				DocumentNotificacioEstatEnumDto.PROCESSADA));
		List<DocumentNotificacioEntity> notificacionsPendents = documentNotificacioRepository.findByDocumentOrderByCreatedDateDesc(document);
		//Si la darrera notificació del document no està finalitzada
		if (notificacionsPendents != null && 
				notificacionsPendents.size() > 0 &&
				!estatsFinals.contains(notificacionsPendents.get(0).getNotificacioEstat())) {
			return true;
		}
		return false;
	}
	
	private boolean hasNotificacionsSenseErrorNoCaducadesPendents(DocumentEntity document) {
		List<DocumentNotificacioEntity> notificacionsPendents = documentNotificacioRepository.findByDocumentOrderByCreatedDateDesc(document);
		//No permetrem tancar l'expedient si té alguna notificacio:
		// - Que esta pendent
		// - Que no té error
		// - Que no esta caducada
		if (Utils.isNotEmpty(notificacionsPendents) &&
			!notificacionsPendents.get(0).isNotificacioFinalitzada() &&
			!notificacionsPendents.get(0).isError() &&
			!notificacionsPendents.get(0).isCaducada()) {
				return true;
		}
		return false;
	}
	
	@CacheEvict(value = "notificacionsPendentsPerExpedient", key="#expedient")
	public void evictNotificacionsPendentsPerExpedient(ExpedientEntity expedient) {
	}

	@Cacheable(value = "rolsDisponiblesEnAcls")
	public List<String> rolsDisponiblesEnAcls() {
		return aclSidRepository.findSidByPrincipalFalse();
	}
	@CacheEvict(value = "rolsDisponiblesEnAcls", allEntries = true)
	public void evictRolsDisponiblesEnAcls() {
	}
	
	
	@Cacheable(value = "findRolsAmbCodi", key="#usuariCodi")
	public List<String> findRolsAmbCodi(String usuariCodi) {
		return pluginHelper.rolsUsuariFindAmbCodi(usuariCodi);
	}

	@CacheEvict(value = "findRolsAmbCodi", key="#usuariCodi")
	public void evictFindRolsAmbCodi(String usuariCodi) {
	}
	
	@Cacheable(value = "readAclById", key="#oid")
	public Acl readAclById(ObjectIdentity oid) {
		Acl acl = null;
		try {
			acl = aclService.readAclById(oid);
		} catch (NotFoundException e) {
		}
		return acl;
	}

	@CacheEvict(value = "readAclById", key="#oid")
	public void evictReadAclById(ObjectIdentity oid) {}

	@CacheEvict(value = "readAclById", allEntries = true)
	public void evictAllReadAclById() {}

	@Cacheable(value = "anotacionsUsuari", key="{#usuariCodi}")
	public long countAnotacionsPendents(EntitatEntity entitat, String rolActual, String usuariCodi, Long organActualId) {
		logger.debug("Consulta anotacions pendents de processar per l'usuari " + usuariCodi);
		
		PermisosPerAnotacions permisosPerAnotacions = expedientPeticioHelper.findPermisosPerAnotacions(
				entitat.getId(),
				null,
				rolActual,
				organActualId);

		long numAnotacionsPendents = expedientPeticioRepository.countAnotacionsPendentsPerMetaExpedients(
				entitat,
				rolActual,
				permisosPerAnotacions.getProcedimentsPermesos(0),
				permisosPerAnotacions.getProcedimentsPermesos(1),
				permisosPerAnotacions.getProcedimentsPermesos(2),
				permisosPerAnotacions.getProcedimentsPermesos(3),
				permisosPerAnotacions.getAdminOrganCodisOrganAmbDescendents(0),
				permisosPerAnotacions.getAdminOrganCodisOrganAmbDescendents(1),
				permisosPerAnotacions.getAdminOrganCodisOrganAmbDescendents(2),
				permisosPerAnotacions.getAdminOrganCodisOrganAmbDescendents(3),
				permisosPerAnotacions.getIdsGrupsPermesos() == null,
				permisosPerAnotacions.getIdsGrupsPermesos());
		return numAnotacionsPendents;
	}
	
	@CacheEvict(value = "anotacionsUsuari", key="{#usuariCodi}")
	public void evictCountAnotacionsPendents(String usuariCodi) {
		logger.debug("Buidant cache de número d'anotacions pendents per l'usuari " + usuariCodi);
	}

	@CacheEvict(value = "anotacionsUsuari", allEntries=true)
	public void evictAllCountAnotacionsPendents() {
		logger.debug("Buidant cache de número d'anotacions pendents per tots els usuaris ");
	}

	
	@Cacheable(value = "mostrarLogsIntegracio")
	public boolean mostrarLogsIntegracio() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_INTEGRACIO);
        return prop != null && prop.equals("true");
	}
	@CacheEvict(value = "mostrarLogsIntegracio")
	public void evictMostrarLogsIntegracio() {
	}
	
	@CacheEvict(value = "mostrarLogsEmail")
	public void evictMostrarLogsEmail() {
	}
	
	@Cacheable(value = "mostrarLogsEmail")
	public boolean mostrarLogsEmail() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_EMAIL);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsPermisos")
	public void evictMostrarLogsPermisos() {
	}
	
	@Cacheable(value = "mostrarLogsPermisos")
	public boolean mostrarLogsPermisos() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_PERMISOS);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsGrups")
	public void evictMostrarLogsGrups() {
	}
	@Cacheable(value = "mostrarLogsGrups")
	public boolean mostrarLogsGrups() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_GRUPS);
        return prop != null && prop.equals("true");
	}
	
	@Cacheable(value = "mostrarLogsSegonPla")
	public boolean mostrarLogsSegonPla() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_SEGONPLA);
        return prop != null && prop.equals("true");
	}
	@CacheEvict(value = "mostrarLogsSegonPla")
	public void evictMostrarLogsSegonPla() {
	}
	
	@Cacheable(value = "mostrarLogsRendiment")
	public boolean mostrarLogsRendiment() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_RENDIMENT);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsRendiment")
	public void evictMostrarLogsRendiment() {
	}
	
	@Cacheable(value = "mostrarLogsRendimentDescarregarAnotacio")
	public boolean mostrarLogsRendimentDescarregarAnotacio() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_RENDIMENT_ANOTACIONS);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsRendimentDescarregarAnotacio")
	public void evictMostrarLogsRendimentDescarregarAnotacio() {
	}
	
	@Cacheable(value = "mostrarLogsCercadorAnotacio")
	public boolean mostrarLogsCercadorAnotacio() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_CERCADOR_ANOTACIO);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsCercadorAnotacio")
	public void evictMostrarLogsCercadorAnotacio() {
	}
	
	
	@Cacheable(value = "mostrarLogsCreacioContingut")
	public boolean mostrarLogsCreacioContingut() {
		String prop = configHelper.getConfig(PropertyConfig.MOSTRAR_LOGS_CREACIO_CONTINGUT);
        return prop != null && prop.equals("true");
	}
	
	@CacheEvict(value = "mostrarLogsCreacioContingut")
	public void evictMostrarLogsCreacioContingut() {
	}
	
	
	private ValidacioErrorDto crearValidacioError(
			MetaDadaEntity metaDada,
			MultiplicitatEnumDto multiplicitat) {
		return new ValidacioErrorDto(
				conversioTipusHelper.convertir(
						metaDada,
						MetaDadaDto.class),
				MultiplicitatEnumDto.valueOf(multiplicitat.toString()));
	}
	private ValidacioErrorDto crearValidacioError(
			MetaDocumentEntity metaDocument,
			MultiplicitatEnumDto multiplicitat,
			ErrorsValidacioTipusEnumDto tipus) {
		return new ValidacioErrorDto(
				multiplicitat != null ? conversioTipusHelper.convertir(
						metaDocument,
						MetaDocumentDto.class) : null,
				multiplicitat != null ? MultiplicitatEnumDto.valueOf(multiplicitat.toString()) : null,
				tipus);
		
	}
	
	private boolean isOracleVersionGtOrEq12c(JdbcTemplate jdbcTemplate, Connection connection) throws SQLException {
		DatabaseMetaData databaseMetaData = connection.getMetaData();
		int versionMajor = databaseMetaData.getDatabaseMajorVersion();
		int versionMinnor = databaseMetaData.getDatabaseMinorVersion();
		
		if (versionMajor < 12) {
			return false;
		} else if (versionMajor == 12) {
			if (versionMinnor >= 1) {
				return true;
			} else {
				return false;
			}
		} else {
			return true;
		}
	}

	private static final Logger logger = LoggerFactory.getLogger(CacheHelper.class);

}
