package es.caib.ripea.back.helper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.util.StringUtils;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.support.RequestContextUtils;

import es.caib.ripea.back.config.BaseWebSecurityConfig;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ContingutVistaEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.MoureDestiVistaEnumDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.service.EntitatService;

public class SessioHelper {

	public static final String SESSION_ATTRIBUTE_AUTH_PROCESSADA = "SessioHelper.autenticacioProcessada";
	public static final String SESSION_ATTRIBUTE_USUARI_ACTUAL = "SessioHelper.usuariActual";
	public static final String SESSION_ATTRIBUTE_CONTINGUT_VISTA = "SessioHelper.contingutVista";
	private static final String SESSION_ATTRIBUTE_PIPELLA_ANOT_REG = "SessioHelper.pipellaAnotacioRegistre";
	private static final String SESSION_ATTRIBUTE_IDIOMA_USUARI = "SessionHelper.idiomaUsuari";
	public static final String SESSION_ATTRIBUTE_ORGAN_ACTUAL_CODI_USUARI = "SessionHelper.organActualCodiUsuari"; // organ derived from current contingut or procediment on which user is working
	public static final String SESSION_ATTRIBUTE_MOURE_VISTA = "SessioHelper.moureVista";
	/** Pàgina pública que informa l'usuari donat de baixa (exclosa de l'interceptor de sessió). */
	public static final String URL_USUARI_INACTIU = "/public/usuariInactiu";
	/** Pàgina pública que informa l'usuari que se li està canviant el codi (exclosa de l'interceptor de sessió). */
	public static final String URL_USUARI_CANVI_CODI = "/public/usuariCanviCodi";
	
	private static boolean propietatsInicialitzades = false;
	private static String capLogo = null;
	private static String capColorFons = null;
	private static String capColorLletra = null;
	private static boolean habilitarTipusDocument = false;
	private static boolean habilitarDominis = false;
	private static boolean isReactActiu = false;

	public static void resetPropietats() {
        SessioHelper.propietatsInicialitzades = false;
    }

	public static String processarAutenticacio(HttpServletRequest request, HttpServletResponse response, AplicacioService aplicacioService, EntitatService entitatService) {

		String resultat = null;
		
		if (request.getUserPrincipal() != null && !request.getServletPath().startsWith("/error")) {

			if (aplicacioService.isUsuariActualBloquejatPerCanviCodi()) {
				// Canvi de codi d'usuari en curs, com a codi antic o com a nou: no pot fer res fins que acabi. Es comprova
				// a cada petició, també amb una sessió ja oberta. S'invalida la sessió de RIPEA (no la de Keycloak, que
				// és de totes les aplicacions) perquè, quan acabi, torni a entrar amb el codi i les dades que toquin.
				HttpSession sessio = request.getSession(false);
				if (sessio != null) {
					sessio.invalidate();
				}
				return request.getContextPath() + URL_USUARI_CANVI_CODI;
			}

			Boolean autenticacioProcessada = (Boolean)request.getSession().getAttribute(SESSION_ATTRIBUTE_AUTH_PROCESSADA);
			UsuariDto usuariActual = null;
			EntitatDto entitatActual = null;
			if (autenticacioProcessada == null) {
				// Els rols de l'usuari arriben amb el token i poden haver canviat a Keycloak des de la darrera
				// sessió (sense cap acció dins RIPEA que invalidi res). Abans de calcular l'entitat actual es buiden
				// les caches que en depenen perquè es recalculin amb els rols d'aquesta sessió.
				aplicacioService.evictCachesUsuariActual();
				aplicacioService.processarAutenticacioUsuari(true);
				usuariActual = aplicacioService.getUsuariActual();
				if (!usuariActual.isActiu() && !isPathPermesUsuariInactiu(request)) {
					// Usuari donat de baixa: no es marca l'autenticació com a processada, de manera que cada
					// petició ho torna a comprovar. Només es controla en iniciar la sessió: una sessió ja
					// oberta abans de la baixa continua fins que caduca.
					return request.getContextPath() + URL_USUARI_INACTIU;
				}
				request.getSession().setAttribute(SESSION_ATTRIBUTE_AUTH_PROCESSADA, new Boolean(true));
				request.getSession().setAttribute(SESSION_ATTRIBUTE_USUARI_ACTUAL, usuariActual);
				// Forçam el refresc de l'entitat actual i dels permisos d'administració d'òrgan
				entitatActual = EntitatHelper.getEntitatActual(request, entitatService);
				//Assignam el darrer rol utilitzat com a rol actual, sino en posam un per defecte.
				if (usuariActual.getRolActual()!=null && RolHelper.getRolsUsuariActual(request).contains(usuariActual.getRolActual())) {
					request.getSession().setAttribute(RolHelper.SESSION_ATTRIBUTE_ROL_ACTUAL, usuariActual.getRolActual());
				} else {
					//El rol persistit a BD (IPA_USUARI.ROL_ACTUAL) està obsolet (null o ja no és un rol
					//vigent de l'usuari a Keycloak). Com que un usuari amb un sol rol no fa mai canvi de
					//rol, aquest valor fòssil no s'actualitzaria mai i els consumidors sense sessió HTTP
					//(recompte d'anotacions pendents a EventHelper, EmailHelper...) el llegirien i
					//entrarien per una branca de permisos incorrecta retornant 0. Per això, a més de
					//fixar el rol vàlid a la sessió, el persistim a BD (setRolUsuariActual també buida la
					//caché del comptador perquè es recalculi). Es fa una sola vegada per sessió i val per
					//a totes dues UIs (JSP i React), ja que aquest interceptor no exclou /api/**.
					String rolFallback = RolHelper.getRolActual(request);
					request.getSession().setAttribute(RolHelper.SESSION_ATTRIBUTE_ROL_ACTUAL, rolFallback);
					aplicacioService.setRolUsuariActual(rolFallback);
				}
				if (RolHelper.isRolActualDissenyadorOrgan(request)) {
					resultat = "/ripeaback/metaExpedient";
				}
			}
			if (usuariActual == null) {
				// OPTIMITZACIÓ: a les peticions posteriors a la primera de la sessió (típicament les crides
				// /api de React) reutilitzam l'usuari ja cachejat a la sessió en lloc de tornar a consultar-lo
				// a BD en CADA petició. getUsuariActual() obria una transacció + connexió del pool per petició,
				// i per petició només se'n fa servir l'idioma (més avall). El cache de sessió s'actualitza a la
				// primera petició i quan l'usuari canvia el seu perfil (UsuariController -> setUsuariActual).
				usuariActual = getUsuariActual(request);
				if (usuariActual == null) {
					// Fallback defensiu: si per algun motiu no hi és a la sessió, el carregam una vegada i el cachejam.
					usuariActual = aplicacioService.getUsuariActual();
					setUsuariActual(request, usuariActual);
				}
			}
			if (entitatActual == null) {
				entitatActual = EntitatHelper.getEntitatActual(request, entitatService);
			}
			if (!propietatsInicialitzades) {
                capLogo = aplicacioService.propertyFindByNom(PropertyConfig.ENTITAT_LOGO);
                capColorFons = aplicacioService.propertyFindByNom(PropertyConfig.CAPSALERA_FONS);
                capColorLletra = aplicacioService.propertyFindByNom(PropertyConfig.CAPSALERA_LLETRA);
                habilitarTipusDocument = aplicacioService.propertyBooleanFindByKey(PropertyConfig.TIPUS_DOCUMENT_ACTIUS, false);
                habilitarDominis = aplicacioService.propertyBooleanFindByKey(PropertyConfig.DOMINIS_HABILITATS);
                isReactActiu = aplicacioService.propertyBooleanFindByKey(PropertyConfig.REACT_ACTIU);
				propietatsInicialitzades = true;
			}
			String idioma_usuari = usuariActual.getIdioma();
			LocaleResolver localeResolver = RequestContextUtils.getLocaleResolver(request);
			request.getSession().setAttribute("SessionHelper.capsaleraLogo", capLogo);
			request.getSession().setAttribute("SessionHelper.capsaleraColorFons", capColorFons);
			request.getSession().setAttribute("SessionHelper.capsaleraColorLletra", capColorLletra);
			request.getSession().setAttribute("SessionHelper.isTipusDocumentsEnabled", habilitarTipusDocument);
			request.getSession().setAttribute("SessionHelper.isDominisEnabled", habilitarDominis);
			request.getSession().setAttribute("SessionHelper.isReactActiu", isReactActiu);
			request.getSession().setAttribute(SESSION_ATTRIBUTE_IDIOMA_USUARI, idioma_usuari);
			aplicacioService.actualitzarEntitatThreadLocal(entitatActual);
			Object rolActualSessio = request.getSession().getAttribute(RolHelper.SESSION_ATTRIBUTE_ROL_ACTUAL);
			if (rolActualSessio!=null)
				aplicacioService.actualitzarRolThreadLocal(rolActualSessio.toString());
			localeResolver.setLocale(request, response, StringUtils.parseLocaleString(idioma_usuari));
		}
		
		return resultat;
	}

	/** Indica si la redirecció retornada per processarAutenticacio és la de l'usuari donat de baixa. */
	public static boolean isRedireccioUsuariInactiu(HttpServletRequest request, String redireccio) {
		return redireccio != null && redireccio.equals(request.getContextPath() + URL_USUARI_INACTIU);
	}

	/** Indica si la redirecció retornada per processarAutenticacio és la de l'usuari amb un canvi de codi en curs. */
	public static boolean isRedireccioUsuariCanviCodi(HttpServletRequest request, String redireccio) {
		return redireccio != null && redireccio.equals(request.getContextPath() + URL_USUARI_CANVI_CODI);
	}

	/** L'usuari donat de baixa ha de poder tancar la sessió per entrar amb un altre usuari. */
	private static boolean isPathPermesUsuariInactiu(HttpServletRequest request) {
		return BaseWebSecurityConfig.LOGOUT_URL.equals(request.getServletPath());
	}

	public static boolean isAutenticacioProcessada(HttpServletRequest request) {
		return request.getSession().getAttribute(SESSION_ATTRIBUTE_AUTH_PROCESSADA) != null;
	}

	public static UsuariDto getUsuariActual(HttpServletRequest request) {
		return (UsuariDto)request.getSession().getAttribute(SESSION_ATTRIBUTE_USUARI_ACTUAL);
	}

	public static void setUsuariActual(HttpServletRequest request, UsuariDto usuari) {
		request.getSession().setAttribute(SESSION_ATTRIBUTE_USUARI_ACTUAL, usuari);
	}

	public static void updateContenidorVista(HttpServletRequest request, ContingutVistaEnumDto vista) {
		request.getSession().setAttribute(SESSION_ATTRIBUTE_CONTINGUT_VISTA, vista);
	}

	public static ContingutVistaEnumDto getContenidorVista(HttpServletRequest request) {
		return (ContingutVistaEnumDto)request.getSession().getAttribute(SESSION_ATTRIBUTE_CONTINGUT_VISTA);
	}

	public static void marcatLlegit(HttpServletRequest request) {
		request.getSession().setAttribute(SESSION_ATTRIBUTE_PIPELLA_ANOT_REG, new Boolean(true));
	}

	public static boolean desmarcarLlegit(HttpServletRequest request) {
		Boolean llegit = (Boolean)request.getSession().getAttribute(SESSION_ATTRIBUTE_PIPELLA_ANOT_REG);
		request.getSession().removeAttribute(SESSION_ATTRIBUTE_PIPELLA_ANOT_REG);
		return llegit != null && llegit;
	}

	public static String getOrganActual(HttpServletRequest request) {
		return (String) request.getSession().getAttribute(SessioHelper.SESSION_ATTRIBUTE_ORGAN_ACTUAL_CODI_USUARI);
	}

	public static void setOrganActual(HttpServletRequest request, String organActual) {
		request.getSession().setAttribute(SESSION_ATTRIBUTE_ORGAN_ACTUAL_CODI_USUARI, organActual);
	}

	public static void removeOrganActual(HttpServletRequest request) {
		request.getSession().removeAttribute(SESSION_ATTRIBUTE_ORGAN_ACTUAL_CODI_USUARI);
	}
	
	public static void updateMoureVista(HttpServletRequest request, MoureDestiVistaEnumDto vista) {
		request.getSession().setAttribute(SESSION_ATTRIBUTE_MOURE_VISTA, vista);
	}
	
	public static MoureDestiVistaEnumDto getMoureVista(HttpServletRequest request) {
		return (MoureDestiVistaEnumDto)request.getSession().getAttribute(SESSION_ATTRIBUTE_MOURE_VISTA);
	}

}
