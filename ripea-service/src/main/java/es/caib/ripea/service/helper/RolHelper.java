package es.caib.ripea.service.helper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import es.caib.ripea.service.intf.config.BaseConfig;

/**
 * Funcions per consultar el rol (String) sense literals hardcoded.
 * Tots els mètodes sobre el rol són estàtics i null-safe (un rol null no coincideix amb cap rol).
 * Per consultar el rol actual del thread (ThreadLocal) vegeu els mètodes isRolActual... de {@link ConfigHelper}.
 */
@Component
public class RolHelper {

	// Rols individuals
	// ===============================================================================================================================================

	private static boolean is(String rol, String rolEsperat) {
		return rol != null && rol.equals(rolEsperat);
	}

	public static boolean isSuper(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_SUPER);
	}

	public static boolean isAdminEntitat(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_ADMIN);
	}

	public static boolean isAdminLecturaEntitat(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_ADMIN_LECTURA);
	}

	public static boolean isAdminOrgan(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_ORGAN_ADMIN);
	}

	public static boolean isDisseny(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_DISSENY);
	}

	public static boolean isRevisio(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_REVISIO);
	}

	/** Rol base "tothom". */
	public static boolean isUsuari(String rolActual) {
		return is(rolActual, BaseConfig.ROLE_USER);
	}

	// Combinacions de rols
	// ===============================================================================================================================================

	/** ADMIN o ADMIN_LECTURA */
	public static boolean isAdminOrAdminLectura(String rolActual) {
		return isAdminEntitat(rolActual) || isAdminLecturaEntitat(rolActual);
	}

	/** ADMIN o ORGAN_ADMIN */
	public static boolean isAdminOrAdminOrgan(String rolActual) {
		return isAdminEntitat(rolActual) || isAdminOrgan(rolActual);
	}

	/** ADMIN, ADMIN_LECTURA o SUPER */
	public static boolean isAdminOrAdminLecturaOrSuper(String rolActual) {
		return isAdminOrAdminLectura(rolActual) || isSuper(rolActual);
	}

	/** ADMIN, ADMIN_LECTURA o ORGAN_ADMIN */
	public static boolean isAdminOrAdminLecturaOrAdminOrgan(String rolActual) {
		return isAdminOrAdminLectura(rolActual) || isAdminOrgan(rolActual);
	}

	/** Rols que treballen amb òrgans: ORGAN_ADMIN o DISSENY */
	public static boolean isTreballaAmbOrgan(String rolActual) {
		return isAdminOrgan(rolActual) || isDisseny(rolActual);
	}

	/** REVISIO o DISSENY */
	public static boolean isRevisioOrDisseny(String rolActual) {
		return isRevisio(rolActual) || isDisseny(rolActual);
	}

	/** ORGAN_ADMIN, DISSENY o USER (tothom) */
	public static boolean isTreballaAmbOrganOrUsuari(String rolActual) {
		return isTreballaAmbOrgan(rolActual) || isUsuari(rolActual);
	}

	// Negacions
	// ===============================================================================================================================================

	/** No és ADMIN */
	public static boolean isNotAdmin(String rolActual) {
		return !isAdminEntitat(rolActual);
	}

	/** No és ADMIN ni ADMIN_LECTURA */
	public static boolean isNotAdminNiAdminLectura(String rolActual) {
		return !isAdminOrAdminLectura(rolActual);
	}

	/** No és ADMIN, ADMIN_LECTURA ni SUPER */
	public static boolean isNotAdminNiAdminLecturaNiSuper(String rolActual) {
		return !isAdminOrAdminLecturaOrSuper(rolActual);
	}

	/** No és ADMIN ni ORGAN_ADMIN */
	public static boolean isNotAdminNiAdminOrgan(String rolActual) {
		return !isAdminOrAdminOrgan(rolActual);
	}

	/** No és ADMIN, ADMIN_LECTURA ni ORGAN_ADMIN */
	public static boolean isNotAdminNiAdminLecturaNiAdminOrgan(String rolActual) {
		return !isAdminOrAdminLecturaOrAdminOrgan(rolActual);
	}

	// Rols de l'usuari autenticat (Spring Security)
	// ===============================================================================================================================================

	public static List<String> getRolsCurrentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		List<String> rolsCurrentUser = new ArrayList<String>();
		for (GrantedAuthority ga : auth.getAuthorities())
			rolsCurrentUser.add(ga.getAuthority());
		if (rolsCurrentUser.isEmpty()) {
			rolsCurrentUser = null;
		}

		return rolsCurrentUser;
	}

	public static boolean doesCurrentUserHasRol(String rolToCheck) {
		boolean hasRol = false;
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth.getAuthorities() != null) {
			for (GrantedAuthority rol : auth.getAuthorities()) {
				if (rol.getAuthority().equals(rolToCheck)) {
					hasRol = true;
				}
			}
		}
		return hasRol;
	}

	/** L'usuari autenticat té el rol ADMIN (independentment del rol actual seleccionat). */
	public static boolean doesCurrentUserHasAdmin() {
		return doesCurrentUserHasRol(BaseConfig.ROLE_ADMIN);
	}

	/** L'usuari autenticat té el rol ADMIN_LECTURA (independentment del rol actual seleccionat). */
	public static boolean doesCurrentUserHasAdminLectura() {
		return doesCurrentUserHasRol(BaseConfig.ROLE_ADMIN_LECTURA);
	}
}
