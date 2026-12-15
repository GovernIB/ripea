package es.caib.ripea.back.controller;

import es.caib.ripea.back.helper.AjaxHelper;
import es.caib.ripea.back.helper.EntitatHelper;
import es.caib.ripea.back.helper.ModalHelper;
import es.caib.ripea.back.helper.RolHelper;
import es.caib.ripea.back.helper.SessioHelper;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.InterficieUsuariEnumDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.service.AplicacioService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import javax.servlet.http.HttpServletRequest;

@Controller
public class RipeaController {

	@Autowired
	private AplicacioService aplicacioService;

	@RequestMapping(path = { "/", "/index" }, method = RequestMethod.GET)
	public String get(HttpServletRequest request) {
		
		UsuariDto usuariActual = SessioHelper.getUsuariActual(request);
		String interficieDefecteStr = aplicacioService.propertyFindByNom(PropertyConfig.INTERFACE_DEFECTE);

		// Si la petició indica explícitament una interfície (p.ex. en canviar de rol, entitat o
		// òrgan des de la UI actual), es manté aquesta interfície en lloc de la configurada al
		// perfil, per no fer saltar l'usuari a l'altra UI.
		InterficieUsuariEnumDto interficieEfectiva = null;
		String interficieParam = request.getParameter("interficie");
		if (interficieParam != null && !interficieParam.isEmpty()) {
			try {
				interficieEfectiva = InterficieUsuariEnumDto.valueOf(interficieParam.toUpperCase());
			} catch (IllegalArgumentException ignored) {
				// paràmetre no vàlid: s'ignora i s'aplica la lògica per defecte
			}
		}
		if (interficieEfectiva == null) {
			if (usuariActual != null && usuariActual.getInterficieUsuari() != null) {
				interficieEfectiva = usuariActual.getInterficieUsuari();
			} else {
				try {
					interficieEfectiva = InterficieUsuariEnumDto.valueOf(interficieDefecteStr.toUpperCase());
				} catch (IllegalArgumentException e) {
					interficieEfectiva = InterficieUsuariEnumDto.JSP;
				}
			}
		}

		if (InterficieUsuariEnumDto.REACT.equals(interficieEfectiva)) {
			return "redirect:/reactapp/";
		}

		if (RolHelper.isRolActualSuperusuari(request)) {
			return "redirect:integracio";
		} else if (RolHelper.isRolActualDissenyadorOrgan(request)) {
			return "redirect:metaExpedient";
		} else {
			EntitatDto entitat = EntitatHelper.getEntitatActual(request);
			if (entitat == null)
				throw new SecurityException("No te cap entitat assignada");
			if (RolHelper.isRolActualAdministrador(request) || RolHelper.isRolActualAdministradorOrgan(request) || RolHelper.isRolActualUsuari(request) || RolHelper.isRolActualAdministradorLectura(request)) {
				return "redirect:expedient";
			} else if (RolHelper.isRolActualRevisor(request)) {
				return "redirect:metaExpedientRevisio";
			} else {
				return "index";
			}
		}
	}

	/**
	 * Pàgina informativa per a l'usuari donat de baixa (vegeu SessioHelper.processarAutenticacio).
	 * Ruta pública: no passa per l'interceptor de sessió i no està decorada.
	 */
	@RequestMapping(value = SessioHelper.URL_USUARI_INACTIU, method = RequestMethod.GET)
	public String usuariInactiu() {
		return "usuariInactiu";
	}

	/**
	 * Pàgina informativa per a l'usuari a qui s'està canviant el codi (vegeu SessioHelper.processarAutenticacio).
	 * Ruta pública: no passa per l'interceptor de sessió i no està decorada.
	 */
	@RequestMapping(value = SessioHelper.URL_USUARI_CANVI_CODI, method = RequestMethod.GET)
	public String usuariCanviCodi() {
		return "usuariCanviCodi";
	}

	@RequestMapping(value = ModalHelper.ACCIO_MODAL_TANCAR, method = RequestMethod.GET)
	@ResponseStatus(value = HttpStatus.OK)
	public void modalTancar() {}
	
	@RequestMapping(value = AjaxHelper.ACCIO_AJAX_OK, method = RequestMethod.GET)
	@ResponseStatus(value = HttpStatus.OK)
	public void ajaxOk() {
	}
	@RequestMapping(value = "/missatges", method = RequestMethod.GET)
	public String getMissatges() {
		return "util/missatges";
	}

	@RequestMapping(value = "/desenv/usuariActual", method = RequestMethod.GET)
	@ResponseBody
	public UsuariDto desenvUsuariActual() {
		return aplicacioService.getUsuariActual();
	}

	// PER LLEVAR
	@RequestMapping(value = "/util/modalTancar", method = RequestMethod.GET)
	public String utilModalTancar() {
		return "util/modalTancar";
	}
	@RequestMapping(value = "/util/ajaxOk", method = RequestMethod.GET)
	public String utilAjaxOk() {
		return "util/ajaxOk";
	}
	@RequestMapping(value = "/util/alertes", method = RequestMethod.GET)
	public String utilAlertes() {
		return "util/missatges";
	}
	// /PER LLEVAR

	/*@RequestMapping(value = "/error")
	public String error(
			HttpServletRequest request,
			Model model) {
		model.addAttribute(
				"errorObject",
				new ErrorObject(request));
		return "util/error";
	}*/


	public static class ErrorObject {
		Integer statusCode;
		Throwable throwable;
		String exceptionMessage;
		String requestUri;
		String message;
		public ErrorObject(HttpServletRequest request) {
			statusCode = (Integer)request.getAttribute("javax.servlet.error.status_code");
			throwable = (Throwable)request.getAttribute("javax.servlet.error.exception");
			exceptionMessage = getExceptionMessage(throwable, statusCode);
			requestUri = (String)request.getAttribute("javax.servlet.error.request_uri");
			if (requestUri == null) 
				requestUri = "Desconeguda";
			message = 
					"Retornat codi d'error " + statusCode + " "
					+ "per al recurs " + requestUri + " "
					+ "amb el missatge: " + exceptionMessage;
		}
		public Integer getStatusCode() {
			return statusCode;
		}
		public Throwable getThrowable() {
			return throwable;
		}
		public String getThrowableClassName() {
			return throwable.getClass().getName();
		}
		public String getExceptionMessage() {
			return exceptionMessage;
		}
		public String getRequestUri() {
			return requestUri;
		}
		public String getMessage() {
			return message;
		}
		public String getStackTrace() {
			return ExceptionUtils.getStackTrace(throwable);
		}
		public String getRootCauseMessage() {
			return ExceptionUtils.getRootCauseMessage(throwable);
		}
		private String getExceptionMessage(Throwable throwable, Integer statusCode) {
			if (throwable != null) {
				Throwable rootCause = ExceptionUtils.getRootCause(throwable);
				if (rootCause != null)
					return rootCause.getMessage();
				else
					return throwable.getMessage();
			} else {
				HttpStatus httpStatus = HttpStatus.valueOf(statusCode);
				return httpStatus.getReasonPhrase();
			}
		}
	}

}
