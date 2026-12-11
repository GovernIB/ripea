package es.caib.ripea.back.controller;

import es.caib.ripea.service.intf.config.BaseConfig;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import es.caib.ripea.back.command.MetaDadaCommand;
import es.caib.ripea.back.helper.DatatablesHelper;
import es.caib.ripea.back.helper.DatatablesHelper.DatatablesResponse;
import es.caib.ripea.back.helper.EntitatHelper;
import es.caib.ripea.back.helper.EnumHelper;
import es.caib.ripea.back.helper.EnumHelper.HtmlOption;
import es.caib.ripea.back.helper.ExceptionHelper;
import es.caib.ripea.back.helper.MissatgesHelper;
import es.caib.ripea.back.helper.RolHelper;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.MetaDadaDto;
import es.caib.ripea.service.intf.dto.MetaDadaTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDocumentDto;
import es.caib.ripea.service.intf.dto.MetaExpedientDto;
import es.caib.ripea.service.intf.dto.MetaExpedientRevisioEstatEnumDto;
import es.caib.ripea.service.intf.dto.OrganGestorDto;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.service.DocumentService;
import es.caib.ripea.service.intf.service.MetaDadaService;
import es.caib.ripea.service.intf.service.MetaDocumentService;

/**
 * Controlador per al manteniment de les meta-dades dels meta-expedients.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
/*
 *  TODO: 	Aquesta classe i la classe MetaExpedientMetaDadaController tenen practicament el mateix codi.
 *  		S'haurien d'unificar en un mateix codi.
 */
@Controller
@RequestMapping("/metaDocument")
public class MetaDocumentMetaDadaController extends BaseAdminController {

	@Autowired private MetaDadaService metaDadaService;
	@Autowired private MetaDocumentService metaDocumentService;
	@Autowired private DocumentService documentService;
	@Autowired private AplicacioService aplicacioService;

	@RequestMapping(value = "/{metaDocumentId}/metaDada", method = RequestMethod.GET)
	public String get(HttpServletRequest request, @PathVariable Long metaDocumentId, Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		model.addAttribute("metaDocument", metaDocumentService.findById(entitatActual.getId(), null, metaDocumentId));
		String rolActual = RolHelper.getRolActual(request);
		model.addAttribute("esRevisor", BaseConfig.ROLE_REVISIO.equals(rolActual));
		MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);
		if (metaDocument.getMetaExpedientId() != null) {
			MetaExpedientDto metaExpedient = comprovarAccesMetaExpedient(request, metaDocument.getMetaExpedientId());
			if (metaExpedient != null && metaExpedientService.isRevisioActiva()) { // es tracta d'una modificació
				if (RolHelper.isRolActualAdministradorOrgan(request)  && metaExpedient.getRevisioEstat() == MetaExpedientRevisioEstatEnumDto.REVISAT){
					MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.adminOrgan.bloquejada.alerta"));
					model.addAttribute("bloquejarCamps", true);
				} else if (RolHelper.isRolActualRevisor(request)){
					model.addAttribute("bloquejarCamps", true);
					model.addAttribute("consultar", true);
					model.addAttribute("isRolActualRevisor", true);
				}
			}
		}
		bloquejarSiModificacioRestringida(request, metaDocument, model);

		return "metaDadaList";
	}

	/**
	 * Les metadades dels tipus de document creats per defecte a l'alta del procediment
	 * només les pot mantenir un administrador d'entitat; per a la resta de rols la llista
	 * i el formulari són de només consulta.
	 */
	private void bloquejarSiModificacioRestringida(HttpServletRequest request, MetaDocumentDto metaDocument, Model model) {
		if (metaDocument != null && metaDocument.isModificacioRestringida() && !RolHelper.isRolActualAdministrador(request)) {
			model.addAttribute("bloquejarCamps", true);
			model.addAttribute("consultar", true);
			model.addAttribute("metaDocumentReservat", true);
		}
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/datatable", method = RequestMethod.GET)
	@ResponseBody
	public DatatablesResponse datatable(HttpServletRequest request, @PathVariable Long metaDocumentId, Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		DatatablesResponse dtr = DatatablesHelper.getDatatableResponse(
				request,
				metaDadaService.findByMetaNodePaginat(
						entitatActual.getId(),
						metaDocumentId,
						DatatablesHelper.getPaginacioDtoFromRequest(request)),
				"id");
		return dtr;
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/new", method = RequestMethod.GET)
	public String getNew(HttpServletRequest request, @PathVariable Long metaDocumentId, Model model) {
		return get(request, metaDocumentId, null, model);
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/{metaDadaId}", method = RequestMethod.GET)
	public String get(
			HttpServletRequest request,
			@PathVariable Long metaDocumentId,
			@PathVariable Long metaDadaId,
			Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		MetaDadaDto metaDada = null;
		if (metaDadaId != null)
			metaDada = metaDadaService.findById(entitatActual.getId(), metaDocumentId, metaDadaId);
		MetaDadaCommand command = null;
		if (metaDada != null) {
			command = MetaDadaCommand.asCommand(metaDada);
		} else {
			command = new MetaDadaCommand();
		}
		command.setEntitatId(entitatActual.getId());
		command.setMetaNodeId(metaDocumentId);
		model.addAttribute(command);

		model.addAttribute("existContingut",  documentService.countByMetaDocument(entitatActual.getId(), metaDocumentId) != 0);
		MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);
		if (metaDocument.getMetaExpedientId() != null) {
			MetaExpedientDto metaExpedient = comprovarAccesMetaExpedient(request, metaDocument.getMetaExpedientId());
			if (metaExpedient != null && metaExpedientService.isRevisioActiva()) { // es tracta d'una modificació
				if (RolHelper.isRolActualAdministradorOrgan(request)  && metaExpedient.getRevisioEstat() == MetaExpedientRevisioEstatEnumDto.REVISAT){
					MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.adminOrgan.bloquejada.alerta"));
					model.addAttribute("bloquejarCamps", true);
				} else if (RolHelper.isRolActualRevisor(request)){
					model.addAttribute("bloquejarCamps", true);
					model.addAttribute("consultar", true);
					model.addAttribute("isRolActualRevisor", true);
				}
			}
		}
		bloquejarSiModificacioRestringida(request, metaDocument, model);
		List<HtmlOption> tipus = EnumHelper.getOptionsForEnum(MetaDadaTipusEnumDto.class, "meta.dada.tipus.enum.");
		if (!aplicacioService.propertyBooleanFindByKey(PropertyConfig.DOMINIS_HABILITATS)) {
			tipus.remove(new HtmlOption("DOMINI", null));
		}
		model.addAttribute("tipus", tipus);

		return "metaDadaForm";
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada", method = RequestMethod.POST)
	public String save(
			HttpServletRequest request,
			@PathVariable Long metaDocumentId,
			@Valid MetaDadaCommand command,
			BindingResult bindingResult,
			Model model) {
		String rolActual = RolHelper.getRolActual(request);
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		if (bindingResult.hasErrors()) {
			model.addAttribute("existContingut",  documentService.countByMetaDocument(entitatActual.getId(), metaDocumentId) != 0);
			request.getSession().setAttribute(MissatgesHelper.SESSION_ATTRIBUTE_BINDING_ERRORS, bindingResult.getGlobalErrors());
			return "metaDadaForm";
		}
		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);
		MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);
		boolean metaExpedientPendentRevisio = metaDocument.getMetaExpedientId() != null ? metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaDocument.getMetaExpedientId()) : false;

		if (command.getId() != null) {
			metaDadaService.update(entitatActual.getId(), metaDocumentId, MetaDadaCommand.asDto(command), rolActual, organActual != null ? organActual.getId() : null);

			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
			return getModalControllerReturnValueSuccess(
					request,
					"redirect:metaDada",
					"metadada.controller.modificat.ok",
					new Object[] { command.getNom() });
		} else {
			metaDadaService.create(entitatActual.getId(), metaDocumentId, MetaDadaCommand.asDto(command), rolActual, organActual != null ? organActual.getId() : null);

			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
			return getModalControllerReturnValueSuccess(request,
					"redirect:metaDada",
					"metadada.controller.creat.ok",
					new Object[] { command.getNom() });
		}
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/{metaDadaId}/enable", method = RequestMethod.GET)
	public String enable(HttpServletRequest request, @PathVariable Long metaDocumentId, @PathVariable Long metaDadaId) {
		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);
		String rolActual = RolHelper.getRolActual(request);
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		MetaDadaDto metaDadaDto = metaDadaService.updateActiva(entitatActual.getId(), metaDocumentId, metaDadaId, true, rolActual, organActual != null ? organActual.getId() : null);
		MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);

		if (metaDocument.getMetaExpedientId() != null) {
			boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaDocument.getMetaExpedientId());
			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
		}

		return getAjaxControllerReturnValueSuccess(
				request,
				"redirect:../../metaDada",
				"metadada.controller.activada.ok",
				new Object[] { metaDadaDto.getNom() });
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/{metaDadaId}/disable", method = RequestMethod.GET)
	public String disable(
			HttpServletRequest request,
			@PathVariable Long metaDocumentId,
			@PathVariable Long metaDadaId) {
		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);
		String rolActual = RolHelper.getRolActual(request);
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		MetaDadaDto metaDadaDto = metaDadaService.updateActiva(entitatActual.getId(), metaDocumentId, metaDadaId, false, rolActual, organActual != null ? organActual.getId() : null);
		MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);

		if (metaDocument.getMetaExpedientId() != null) {
			boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaDocument.getMetaExpedientId());
			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
		}

		return getAjaxControllerReturnValueSuccess(
				request,
				"redirect:../../metaDada",
				"metadada.controller.desactivada.ok",
				new Object[] { metaDadaDto.getNom() });
	}

	@RequestMapping(value = "/{metaDocumentId}/metaDada/{metaDadaId}/delete", method = RequestMethod.GET)
	public String delete(HttpServletRequest request, @PathVariable Long metaDocumentId, @PathVariable Long metaDadaId) {
		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);
		try {
			String rolActual = RolHelper.getRolActual(request);
			EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
			MetaDadaDto metaDadaDto = metaDadaService.delete(entitatActual.getId(), metaDocumentId, metaDadaId, rolActual, organActual != null ? organActual.getId() : null);

			MetaDocumentDto metaDocument = metaDocumentService.findById(metaDocumentId);
			boolean metaExpedientPendentRevisio = metaDocument.getMetaExpedientId() != null ? metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaDocument.getMetaExpedientId()) : false;

			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
			return getAjaxControllerReturnValueSuccess(
					request,
					"redirect:../../metaDada",
					"metadada.controller.esborrat.ok",
					new Object[] { metaDadaDto.getNom() });
		} catch (Exception e) {
			logger.error("Error al esborrar metadada", e);

			return getAjaxControllerReturnValueErrorMessage(
					request,
					"redirect:../../metaDada",
					ExceptionHelper.getRootCauseOrItself(e).getMessage(),
					e);

		}
	}

	private static final Logger logger = LoggerFactory.getLogger(MetaDocumentMetaDadaController.class);
}
