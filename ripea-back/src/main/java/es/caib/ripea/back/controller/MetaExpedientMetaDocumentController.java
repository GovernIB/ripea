package es.caib.ripea.back.controller;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.back.command.MetaDocumentCommand;
import es.caib.ripea.back.helper.*;
import es.caib.ripea.back.helper.DatatablesHelper.DatatablesResponse;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.*;
import es.caib.ripea.service.intf.exception.ExisteixenDocumentsException;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.service.*;
import es.caib.ripea.service.intf.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * Controlador per al manteniment de meta-documents asociats a un
 * meta-expedient.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Controller
@RequestMapping("/metaExpedient")
public class MetaExpedientMetaDocumentController extends BaseAdminController {

	@Autowired private MetaDocumentService metaDocumentService;
	@Autowired private MetaExpedientService metaExpedientService;
	@Autowired private AplicacioService aplicacioService;
	@Autowired private PortafirmesFluxService portafirmesFluxService;
	@Autowired private TipusDocumentalService tipusDocumentalService;
	@Autowired private OrganGestorService organGestorService;

	@RequestMapping(value = "/{metaExpedientId}/metaDocument", method = RequestMethod.GET)
	public String get(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		String rolActual = RolHelper.getRolActual(request);
		model.addAttribute("esRevisor", BaseConfig.ROLE_REVISIO.equals(rolActual));
		//Necessari a la llista per a decidir, fila a fila, si els tipus de document creats
		//per defecte es mostren com a modificables o només com a consultables.
		model.addAttribute("esAdminEntitat", RolHelper.isRolActualAdministrador(request));
		if (!BaseConfig.ROLE_REVISIO.equals(rolActual)) {
			comprovarAccesMetaExpedient(request, metaExpedientId);
		}
		MetaExpedientDto metaExpedient = metaExpedientService.findByIdAmbElements(
				entitatActual.getId(),
				metaExpedientId,
				RolHelper.isRolActualAdministradorOrgan(request) ? EntitatHelper.getOrganGestorActualId(request) : null);
		model.addAttribute(
				"metaExpedient",
				metaExpedient);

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

		return "metaExpedientMetaDocument";
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/datatable", method = RequestMethod.GET)
	@ResponseBody
	public DatatablesResponse datatable(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		if (!BaseConfig.ROLE_REVISIO.equals(RolHelper.getRolActual(request))) {
			comprovarAccesMetaExpedient(request, metaExpedientId);
		}
		DatatablesResponse dtr = DatatablesHelper.getDatatableResponse(
				request,
				metaDocumentService.findByMetaExpedient(
						entitatActual.getId(),
						metaExpedientId,
						DatatablesHelper.getPaginacioDtoFromRequest(request)),
				"id");
		return dtr;
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/new", method = RequestMethod.GET)
	public String getNew(HttpServletRequest request, @PathVariable Long metaExpedientId, Model model) {
		return get(request, metaExpedientId, null, model);
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}", method = RequestMethod.GET)
	public String get(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@PathVariable Long metaDocumentId,
			Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		SessioHelper.setOrganActual(request, organGestorService.getOrganCodiFromMetaExpedientId(metaExpedientId));

		MetaExpedientDto metaExpedient = comprovarAccesMetaExpedient(request, metaExpedientId);
		MetaDocumentDto metaDocument = null;
		if (metaDocumentId != null) {
			metaDocument = metaDocumentService.findById(entitatActual.getId(), metaExpedientId, metaDocumentId);
		}
		MetaDocumentCommand command = null;
		if (metaDocument != null) {
			command = MetaDocumentCommand.asCommand(metaDocument);
		} else {
			command = new MetaDocumentCommand();
		}
		command.setEntitatId(entitatActual.getId());
		command.setMetaExpedientId(metaExpedientId);
		command.setComu(metaExpedientService.findById(entitatActual.getId(), metaExpedientId).isComu());
		model.addAttribute(command);
		emplenarModelForm(request, model, command.getNtiTipoDocumental());

		//Els tipus de document creats per defecte a l'alta del procediment només els pot
		//modificar un administrador d'entitat; per a la resta de rols són de només consulta.
		if (metaDocument != null && metaDocument.isModificacioRestringida() && !RolHelper.isRolActualAdministrador(request)) {
			model.addAttribute("bloquejarCamps", true);
			model.addAttribute("consultar", true);
			model.addAttribute("metaDocumentReservat", true);
		}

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

		addBotoCarrecsProperty(model);
		return "metaExpedientMetaDocumentForm";
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument", method = RequestMethod.POST)
	public String save(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@Valid MetaDocumentCommand command,
			BindingResult bindingResult,
			Model model) throws IOException {

		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		String rolActual = RolHelper.getRolActual(request);

		comprovarAccesMetaExpedient(request, metaExpedientId);
		boolean tipusDocumentPortafirmes = aplicacioService.propertyBooleanFindByKey(PropertyConfig.TIPUS_DOC_PORTAFIRMES_ACTIU);
		if (command.isFirmaPortafirmesActiva() && tipusDocumentPortafirmes && Utils.isEmpty(command.getPortafirmesDocumentTipus())) {
			bindingResult.rejectValue("portafirmesDocumentTipus", "NotNull");
		}

		if (command.isPinbalActiu()) {
			if (command.getPinbalFinalitat() == null || command.getPinbalFinalitat().isEmpty()) {
				bindingResult.rejectValue("pinbalFinalitat", "NotNull");
			}
			if (command.getPinbalServei() == null) {
				bindingResult.rejectValue("pinbalServei", "NotNull");
			}
		}

		if (bindingResult.hasErrors()) {

			if (bindingResult.getAllErrors().size() == 1 && bindingResult.getAllErrors().get(0).getDefaultMessage() != null && bindingResult.getAllErrors().get(0).getDefaultMessage().contains("Failed to convert property value of type 'java.lang.String' to required type 'org.springframework.web.multipart.MultipartFile'")) {

//				When file is cleared in the form [Netejar] (in this case it is made using Jasny bootstrap implementation with attribute data-dismiss="fileinput") then on form submit this cleared file is passed as an empty string.
//				Spring MVC doesn't allow file to be passed as an empty string for which it gives error in bindingResult:
//					Failed to convert property value of type 'java.lang.String' to required type 'org.springframework.web.multipart.MultipartFile' for property 'plantilla'; nested exception is java.lang.IllegalStateException:
//					Cannot convert value of type [java.lang.String] to required type [org.springframework.web.multipart.MultipartFile] for property 'plantilla': no matching editors or conversion strategy found
//		        Because it is not possible to remove error from bindingResult we ignore it.

			} else {
				emplenarModelForm(request, model, command.getNtiTipoDocumental());
				request.getSession().setAttribute(MissatgesHelper.SESSION_ATTRIBUTE_BINDING_ERRORS, bindingResult.getGlobalErrors());
				return "metaExpedientMetaDocumentForm";
			}
		} else {
			//Si no hi ha errors de validacio, preparam els possibles missatges a mostrar despres de guardar (sigui create o update)
			boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaExpedientId);
			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
			if (command.getPinbalServei()!=null && !command.getPinbalServei().isActiu()) {
				MissatgesHelper.warning(request, getMessage(request, "metaexpedient.serveiPinbal.inactiu"));
			}
		}

		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);

		if (command.getId() != null) {

			metaDocumentService.update(
					entitatActual.getId(),
					MetaDocumentCommand.asDto(command),
					command.getPlantilla() != null ? command.getPlantilla().getOriginalFilename() : null,
					command.getPlantilla() != null ? command.getPlantilla().getContentType() : null,
					command.getPlantilla() != null ? command.getPlantilla().getBytes() : null);

			return getModalControllerReturnValueSuccess(
					request,
					"redirect:metaDocument",
					"metadocument.controller.modificat.ok",
					new Object[] { command.getNom() });
		} else {
			metaDocumentService.create(
					entitatActual.getId(),
					metaExpedientId,
					MetaDocumentCommand.asDto(command),
					command.getPlantilla().getOriginalFilename(),
					command.getPlantilla().getContentType(),
					command.getPlantilla().getBytes(),
					rolActual,
					organActual != null ? organActual.getId() : null);

			return getModalControllerReturnValueSuccess(
					request,
					"redirect:metaDocument",
					"metadocument.controller.creat.ok",
					new Object[] { command.getNom() });
		}
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/delete", method = RequestMethod.GET)
	public String delete(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@PathVariable Long metaDocumentId) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		String rolActual = RolHelper.getRolActual(request);
		boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaExpedientId);
		OrganGestorDto organActual = EntitatHelper.getOrganGestorActual(request);
		comprovarAccesMetaExpedient(request, metaExpedientId);
		try {

			MetaDocumentDto metaDocumentDto = metaDocumentService.delete(entitatActual.getId(), metaExpedientId, metaDocumentId, rolActual, organActual != null ? organActual.getId() : null);

			if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
				MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
			}
			return getAjaxControllerReturnValueSuccess(
					request,
					"redirect:../../metaDocument",
					"metadocument.controller.esborrat.ok",
					new Object[] { metaDocumentDto.getNom() });
		} catch (Exception ex) {

			Throwable root = ExceptionHelper.getRootCauseOrItself(ex);

			if (ExceptionHelper.isExceptionOrCauseInstanceOf(ex, ExisteixenDocumentsException.class)) {
				return getAjaxControllerReturnValueError(
						request,
						"redirect:../../esborrat",
						"metadocument.controller.esborrar.error.fk.documents",
						ex);
			} else if (ExceptionHelper.isExceptionOrCauseInstanceOf(ex, DataIntegrityViolationException.class) || ExceptionHelper.isExceptionOrCauseInstanceOf(ex, ConstraintViolationException.class)) {

				return getAjaxControllerReturnValueError(
						request,
						"redirect:../../esborrat",
						"metadocument.controller.esborrar.error.fk",
						new Object[] { root.getMessage()},
						root);
			} else {
				return getAjaxControllerReturnValueError(
						request,
						"redirect:../../esborrat",
						root.getMessage(),
						root);
			}
		}
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/move/{posicio}", method = RequestMethod.GET)
	public String move(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@PathVariable Long metaDocumentId,
			@PathVariable int posicio) {

		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);

		metaDocumentService.moveTo(
				entitatActual.getId(),
				metaDocumentId,
				posicio);

		return getAjaxControllerReturnValueSuccess(
				request,
				"redirect:metaExpedientMetaDocument",
				null);
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/enable", method = RequestMethod.GET)
	public String enable(HttpServletRequest request, @PathVariable Long metaExpedientId, @PathVariable Long metaDocumentId) {

		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		String rolActual = RolHelper.getRolActual(request);
		boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaExpedientId);

		MetaDocumentDto metaDocumentDto = metaDocumentService.updateActiu(entitatActual.getId(), metaExpedientId, metaDocumentId, true, rolActual);

		if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
			MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
		}
		return getAjaxControllerReturnValueSuccess(
				request,
				"redirect:../../metaDocument",
				"metadocument.controller.activat.ok",
				new Object[] { metaDocumentDto.getNom() });
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/disable", method = RequestMethod.GET)
	public String disable(HttpServletRequest request, @PathVariable Long metaExpedientId, @PathVariable Long metaDocumentId) {

		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		String rolActual = RolHelper.getRolActual(request);
		boolean metaExpedientPendentRevisio = metaExpedientService.isMetaExpedientPendentRevisio(entitatActual.getId(), metaExpedientId);

		MetaDocumentDto metaDocumentDto = metaDocumentService.updateActiu(entitatActual.getId(), metaExpedientId, metaDocumentId, false, rolActual);

		if (BaseConfig.ROLE_ORGAN_ADMIN.equals(rolActual) && !metaExpedientPendentRevisio && metaExpedientService.isRevisioActiva()) {
			MissatgesHelper.info(request, getMessage(request, "metaexpedient.revisio.modificar.alerta"));
		}
		return getAjaxControllerReturnValueSuccess(
				request,
				"redirect:../../metaDocument",
				"metadocument.controller.desactivat.ok",
				new Object[] { metaDocumentDto.getNom() });
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/default", method = RequestMethod.GET)
	public String defecte(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@PathVariable Long metaDocumentId) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		try {
			metaDocumentService.marcarPerDefecte(
					entitatActual.getId(),
					metaExpedientId,
					metaDocumentId,
					false);
			return getAjaxControllerReturnValueSuccess(
					request,
					"redirect:../../metaDocument",
					"metadocument.controller.default.ok");
		} catch (NotFoundException e) {
			return getAjaxControllerReturnValueErrorMessage(
					request,
					"redirect:../../metaDocument",
					e.getMessage(),
					e);
		}
	}

	@RequestMapping(value = "/{metaExpedientId}/metaDocument/{metaDocumentId}/default/remove", method = RequestMethod.GET)
	public String defecteRemove(
			HttpServletRequest request,
			@PathVariable Long metaExpedientId,
			@PathVariable Long metaDocumentId) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		try {
			metaDocumentService.marcarPerDefecte(
					entitatActual.getId(),
					metaExpedientId,
					metaDocumentId,
					true);
			return getAjaxControllerReturnValueSuccess(
					request,
					"redirect:../../metaDocument",
					"metadocument.controller.default.remove.ok");
		} catch (NotFoundException e) {
			return getAjaxControllerReturnValueErrorMessage(
					request,
					"redirect:../../metaDocument",
					e.getMessage(),
					e);
		}
	}

	@RequestMapping(value = "/metaDocument/tancarTransaccio/{idTransaccio}", method = RequestMethod.GET)
	@ResponseBody
	public void tancarTransaccio(HttpServletRequest request, @PathVariable String idTransaccio, Model model) {
		portafirmesFluxService.tancarTransaccio(idTransaccio);
	}

	@RequestMapping(value = "/metaDocument/flux/plantilles", method = RequestMethod.GET)
	@ResponseBody
	public List<PortafirmesFluxRespostaDto> getPlantillesDisponibles(HttpServletRequest request, Model model) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		organGestorService.actualitzarOrganCodi(SessioHelper.getOrganActual(request));
		List<PortafirmesFluxRespostaDto> resposta = portafirmesFluxService.recuperarPlantillesDisponibles(
				entitatActual.getId(),
				null,
				false,
				false);
		return resposta;
	}

	@RequestMapping(value = "/metaDocument/flux/esborrar/{plantillaId}", method = RequestMethod.GET)
	@ResponseBody
	public boolean esborrarPlantilla(HttpServletRequest request, @PathVariable String plantillaId, Model model) {
		organGestorService.actualitzarOrganCodi(SessioHelper.getOrganActual(request));
		return portafirmesFluxService.esborrarPlantilla(plantillaId);
	}

	@RequestMapping(value = "/metaDocument/carrecs", method = RequestMethod.GET)
	@ResponseBody
	public List<PortafirmesCarrecDto> recuperarCarrecs(
			HttpServletRequest request,
			Model model) {
		organGestorService.actualitzarOrganCodi(SessioHelper.getOrganActual(request));
		return portafirmesFluxService.recuperarCarrecs();
	}

	public void emplenarModelForm(
			HttpServletRequest request,
			Model model,
			String ntiTipoDocumentalActual) {
		EntitatDto entitatActual = getEntitatActualComprovantPermisAdminEntitatOAdminOrganOrRevisor(request);
		organGestorService.actualitzarOrganCodi(SessioHelper.getOrganActual(request));

		boolean tipusDocumentPortafirmes = aplicacioService.propertyBooleanFindByKey(PropertyConfig.TIPUS_DOC_PORTAFIRMES_ACTIU);
		if (tipusDocumentPortafirmes) {
			List<PortafirmesDocumentTipusDto> tipus = metaDocumentService.portafirmesFindDocumentTipus();
			model.addAttribute("portafirmesDocumentTipus", tipus);
		}
		model.addAttribute("isPortafirmesDocumentTipusSuportat", tipusDocumentPortafirmes);
		// Dades nti
		model.addAttribute(
				"ntiOrigenOptions",
				EnumHelper.getOptionsForEnum(NtiOrigenEnumDto.class, "document.nti.origen.enum."));
		// Els tipus documentals desactivats no es poden assignar, excepte el que ja té assignat el tipus de document.
		List<TipusDocumentalDto> tipusDocumental = tipusDocumentalService.findSeleccionablesByEntitat(entitatActual.getId(), ntiTipoDocumentalActual);
		model.addAttribute("ntiTipusDocumentalOptions", tipusDocumental);
		model.addAttribute(
				"ntiEstatElaboracioOptions",
				EnumHelper.getOptionsForEnum(DocumentNtiEstadoElaboracionEnumDto.class, "document.nti.estela.enum."));
		model.addAttribute(
				"isFirmaBiometrica",
				Boolean.parseBoolean(
						aplicacioService.propertyFindByNom(PropertyConfig.FIRMA_BIOMETRICA_ACTIVA)));

		loadServeisPinbal(model, false);
	}

	private static final Logger logger = LoggerFactory.getLogger(MetaExpedientMetaDocumentController.class);
}
