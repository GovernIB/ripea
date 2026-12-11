package es.caib.ripea.service.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.service.helper.RolHelper;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientEstatEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.ExpedientEstatRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.MetaExpedientTascaRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.persistence.repository.command.ExpedientRepositoryCommnand;
import es.caib.ripea.service.helper.ContingutHelper;
import es.caib.ripea.service.helper.ConversioTipusHelper;
import es.caib.ripea.service.helper.DateHelper;
import es.caib.ripea.service.helper.EntityComprovarHelper;
import es.caib.ripea.service.helper.ExpedientEstatHelper;
import es.caib.ripea.service.helper.MetaExpedientHelper;
import es.caib.ripea.service.helper.PaginacioHelper;
import es.caib.ripea.service.helper.PaginacioHelper.Converter;
import es.caib.ripea.service.intf.dto.ContingutMassiuFiltreDto;
import es.caib.ripea.service.intf.dto.ExpedientDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.PaginaDto;
import es.caib.ripea.service.intf.dto.PaginacioParamsDto;
import es.caib.ripea.service.intf.dto.ResultDto;
import es.caib.ripea.service.intf.dto.ResultEnumDto;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.service.ExpedientEstatService;
import es.caib.ripea.service.intf.utils.Utils;

@Service
public class ExpedientEstatServiceImpl implements ExpedientEstatService {

	@Autowired private ExpedientEstatRepository expedientEstatRepository;
	@Autowired private MetaExpedientTascaRepository metaExpedientTascaRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private ContingutHelper contingutHelper;
	@Autowired private PaginacioHelper paginacioHelper;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private MetaExpedientHelper metaExpedientHelper;
	@Autowired private ExpedientRepository expedientRepository;
	@Autowired private UsuariRepository usuariRepository;
	@Autowired private ExpedientEstatHelper expedientEstatHelper;
    @Autowired private ExpedientRepositoryCommnand expedientRepositoryCommnand;

	@Transactional(readOnly = true)
	@Override
	public ExpedientEstatDto findExpedientEstatById(
			Long entitatId,
			Long id) {
		logger.debug("Obtenint l'estat del expedient ("
				+ "entitatId=" + entitatId + ", "
				+ "id=" + id + ")");
		entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				false, false, false);
		ExpedientEstatEntity estat =  expedientEstatRepository.getReferenceById(id);
		ExpedientEstatDto dto = conversioTipusHelper.convertir(
				estat,
				ExpedientEstatDto.class);
		dto.setMetaExpedientId(estat.getMetaExpedient().getId());
		return dto;
	}

	@Transactional(readOnly = true)
	@Override
	public PaginaDto<ExpedientEstatDto> findExpedientEstatByMetaExpedientPaginat(
			Long entitatId,
			Long metaExpedientId,
			PaginacioParamsDto paginacioParams) {
		logger.debug("Consultant els estats del expedient ("
				+ "entitatId=" + entitatId + ", "
				+ "metaExpedientId=" + metaExpedientId + ", "
				+ "paginacioParams=" + paginacioParams + ")");
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedient = null;
		if (metaExpedientId != null) {
			metaExpedient = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedientId);
		}
		Page<ExpedientEstatEntity> paginaExpedientEstats = expedientEstatRepository.findByMetaExpedientOrderByOrdreAsc(
					metaExpedient,
					paginacioHelper.toSpringDataPageable(paginacioParams));
		PaginaDto<ExpedientEstatDto> result = paginacioHelper.toPaginaDto(
				paginaExpedientEstats,
				ExpedientEstatDto.class);
		return result;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ExpedientEstatDto> findExpedientEstatsByMetaExpedient(
			Long entitatId,
			Long metaExpedientId) {
		logger.debug("Consultant els estats del expedient ("
				+ "entitatId=" + entitatId + ", "
				+ "metaExpedientId=" + metaExpedientId + ")");
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				false,
				true, false);
		MetaExpedientEntity metaExpedient = null;
		if (metaExpedientId != null) {
			metaExpedient = entityComprovarHelper.comprovarMetaExpedient(entitat, metaExpedientId);
		}
		List<ExpedientEstatEntity> expedientEstats = expedientEstatRepository.findByMetaExpedientOrderByOrdreAsc(metaExpedient);
		return conversioTipusHelper.convertirList(
				expedientEstats,
				ExpedientEstatDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ExpedientEstatDto> findExpedientEstats(
			Long entitatId,
			Long expedientId,
			String rolActual) {
		logger.debug("Consultant els estas dels expedients ("
				+ "entitatId=" + entitatId + ", "
				+ "expedientId=" + expedientId + ")");
		entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				false,
				true, false);
		ExpedientEntity expedient = entityComprovarHelper.comprovarExpedient(
				expedientId,
				false,
				false,
				true,
				false,
				false,
				rolActual);
		List<ExpedientEstatEntity> expedientEstats = expedientEstatRepository.findByMetaExpedientOrderByOrdreAsc(expedient.getMetaExpedient());
		return conversioTipusHelper.convertirList(
				expedientEstats,
				ExpedientEstatDto.class);
	}

	@Transactional
	@Override
	public ExpedientEstatDto createExpedientEstat(
			Long entitatId,
			ExpedientEstatDto estat, String rolActual, Long organId) {

		return expedientEstatHelper.createExpedientEstat(
				entitatId,
				estat,
				rolActual,
				organId);
	}

	@Transactional
	@Override
	public ExpedientEstatDto updateExpedientEstat(
			Long entitatId,
			ExpedientEstatDto estat, String rolActual, Long organId) {
		logger.debug("Actualitzant estat d'expedient (" +
				"entitatId=" + entitatId + ", " +
				"estat=" + estat + ")");
		EntitatEntity entitat = entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		MetaExpedientEntity metaExpedient = entityComprovarHelper.comprovarMetaExpedient(entitat, estat.getMetaExpedientId());
		ExpedientEstatEntity expedientEstat = expedientEstatRepository.getReferenceById(estat.getId());
		expedientEstat.update(
				estat.getCodi(),
				estat.getNom(),
				estat.getColor(),
				metaExpedient,
				estat.getResponsableCodi());
		//if inicial of the modified state is true set inicial of other states to false
		if (estat.isInicial()){
			List<ExpedientEstatEntity> expedientEstats =  expedientEstatRepository.findByMetaExpedientOrderByOrdreAsc(metaExpedient);
			for (ExpedientEstatEntity expEst: expedientEstats){
				if(!expEst.equals(expedientEstat)){
					expEst.updateInicial(false);
				}
			}
			expedientEstat.updateInicial(true);
		} else {
			expedientEstat.updateInicial(false);
		}

		if (RolHelper.isAdminOrgan(rolActual)) {
			metaExpedientHelper.canviarRevisioADisseny(entitatId, metaExpedient.getId(), organId);
		}
		return conversioTipusHelper.convertir(
				expedientEstat,
				ExpedientEstatDto.class);
	}

	@Transactional
	@Override
	public ExpedientDto changeExpedientEstat(
			Long entitatId,
			Long expedientId,
			Long estatId) {

		boolean throwException = false; // throwException = true;
		if (throwException) {
			throw new RuntimeException("Mock exception change estat ");
		}

		logger.debug("Canviant estat del expedient (" +
				"entitatId=" + entitatId + ", " +
				"expedientId=" + expedientId + ", " +
				"estatId=" + estatId + ")");

		entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);

		ExpedientEntity expedient = expedientEstatHelper.updateEstatAdditional(entitatId, expedientId, estatId);

		return toExpedientDto(expedient,false);
	}

	@Override
	@Transactional
	public ExpedientEstatDto deleteExpedientEstat(
			Long entitatId,
			Long expedientEstatId,
			String rolActual, Long organId) throws NotFoundException {
		logger.debug("Esborrant esta del expedient ("
				+ "entitatId=" + entitatId + ", "
				+ "expedientEstatId=" + expedientEstatId + ")");
		entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		ExpedientEstatEntity entity = expedientEstatRepository.getReferenceById(expedientEstatId);
		if (!entity.getExpedients().isEmpty()) {
			throw new ValidationException("expedient.estat.controller.esborrat.error.restriccio1");
		}
		if (metaExpedientTascaRepository.countByEstatCrearTascaOrEstatFinalitzarTasca(entity, entity)>0) {
			throw new ValidationException("expedient.estat.controller.esborrat.error.restriccio2");
		}

		expedientEstatRepository.delete(entity);

		if (RolHelper.isAdminOrgan(rolActual)) {
			metaExpedientHelper.canviarRevisioADisseny(entitatId, entity.getMetaExpedient().getId(), organId);
		}
		return conversioTipusHelper.convertir(
				entity,
				ExpedientEstatDto.class);
	}

	@Override
	@Transactional
	public ExpedientEstatDto moveTo(
			Long entitatId,
			Long metaExpedientId,
			Long expedientEstatId,
			int posicio, String rolActual) throws NotFoundException {
		logger.debug("Movent estat del expedient a la posició especificada ("
				+ "entitatId=" + entitatId + ", "
				+ "expedientEstatId=" + expedientEstatId + ", "
				+ "posicio=" + posicio + ")");
		entityComprovarHelper.comprovarEntitatPerMetaExpedients(entitatId);
		return conversioTipusHelper.convertir(
				expedientEstatHelper.moveTo(entitatId, metaExpedientId, expedientEstatId, posicio, rolActual),
				ExpedientEstatDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public ResultDto<ExpedientDto> findExpedientsPerCanviEstatMassiu(
			Long entitatId,
			ContingutMassiuFiltreDto filtre,
			PaginacioParamsDto paginacioParams,
			String rolActual,
			ResultEnumDto resultEnum) throws NotFoundException {

		ResultDto<ExpedientDto> result = new ResultDto<ExpedientDto>();

		EntitatEntity entitat = entityComprovarHelper.comprovarEntitat(
				entitatId,
				false,
				false,
				false,
				true, false);
		MetaExpedientEntity metaExpedient = null;
		if (filtre.getMetaExpedientId() != null) {
			metaExpedient = entityComprovarHelper.comprovarMetaExpedient(entitat, filtre.getMetaExpedientId());
		}
		ExpedientEntity expedient = null;
		if (filtre.getExpedientId() != null) {
			expedient = expedientRepository.getReferenceById(filtre.getExpedientId());
		}
		boolean nomesAgafats = true;
		if (RolHelper.isAdminOrAdminOrgan(rolActual)) {
			nomesAgafats = false;
		}

		List<MetaExpedientEntity> metaExpedientsPermesos = metaExpedientHelper.findPermesosAccioMassiva(entitatId, rolActual);

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		UsuariEntity usuariActual = usuariRepository.getReferenceById(auth.getName());
		Date dataInici = DateHelper.toDateInicialDia(filtre.getDataInici());
		Date dataFi = DateHelper.toDateFinalDia(filtre.getDataFi());

		// estats
		ExpedientEstatEnumDto chosenEstatEnum = null;
		ExpedientEstatEntity chosenEstat = null;
		Long estatId = filtre.getExpedientEstatId();
		if (estatId != null) {
			if (estatId.intValue() <= 0) { // if estat is 0 or less the given estat is enum
				int estatIdInt = -estatId.intValue();
				chosenEstatEnum = ExpedientEstatEnumDto.values()[estatIdInt];
			} else { // given estat is estat from database
				chosenEstat = expedientEstatRepository.getReferenceById(estatId);
			}
		}

		if (resultEnum == ResultEnumDto.PAGE) {
			// ================================  RETURNS PAGE (DATATABLE) ==========================================
			Map<String, String[]> ordenacioMap = new HashMap<String, String[]>();
			ordenacioMap.put("createdBy.codiAndNom", new String[] {"createdBy.nom"});
            ordenacioMap.put("estat", new String[] {"estatAdditional", "estat", "id"});
            ordenacioMap.put("numeroINom", new String[] {"numero", "nom", "id"});
            ordenacioMap.put("metaExpedient.codiSiaINom", new String[] {"metaExpedient.classificacio", "metaExpedient.nom"});

			Page<ExpedientEntity> paginaDocuments = expedientRepositoryCommnand.findExpedientsPerCanviEstatMassiu(
					entitat,
					nomesAgafats,
					usuariActual,
					metaExpedient,
					expedient,
					dataInici,
					dataFi,
					filtre.getNom(),
					chosenEstatEnum,
					chosenEstat,
					filtre.getPrioritat(),
					Utils.getNullIfEmpty(metaExpedientsPermesos),
					paginacioHelper.toSpringDataPageable(paginacioParams,ordenacioMap));
			PaginaDto<ExpedientDto> paginaDto = paginacioHelper.toPaginaDto(
					paginaDocuments,
					ExpedientDto.class,
					new Converter<ExpedientEntity, ExpedientDto>() {
						@Override
						public ExpedientDto convert(ExpedientEntity source) {
							ExpedientDto dto = (ExpedientDto)contingutHelper.toContingutDto(
									source,
									false,
									false);
							return dto;
						}
					});

			result.setPagina(paginaDto);

		} else {
			// ==================================  RETURNS IDS (SELECCIONAR TOTS) ============================================
			List<Long> idsDocuments = expedientRepositoryCommnand.findIdsExpedientsPerCanviEstatMassiu(
					entitat,
					nomesAgafats,
					usuariActual,
					metaExpedient,
					expedient,
					dataInici,
					dataFi,
					chosenEstatEnum,
					chosenEstat,
					Utils.getNullIfEmpty(metaExpedientsPermesos));
			result.setIds(idsDocuments);
		}
		return result;
	}

	private ExpedientDto toExpedientDto(ExpedientEntity expedient, boolean ambPathIPermisos) {
		ExpedientDto expedientDto = (ExpedientDto) contingutHelper.toContingutDto(expedient, false, false);
		return expedientDto;
	}

	private static final Logger logger = LoggerFactory.getLogger(ExpedientEstatServiceImpl.class);
}
