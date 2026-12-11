package es.caib.ripea.service.helper;

import org.mockito.Mockito;

/**
 * Utilitat de tests: quan es mocka {@link ConfigHelper} només amb <code>getRolActual()</code>, les funcions
 * <code>isRolActual...</code> (que deleguen a RolHelper sobre el rol actual) retornarien false. Amb aquest
 * mètode s'executen els mètodes reals, que consulten <code>getRolActual()</code> del mateix mock.
 */
public final class ConfigHelperRolsMock {

	private ConfigHelperRolsMock() {}

	public static void delegaFuncionsRol(ConfigHelper configHelper) {
		Mockito.lenient().when(configHelper.isRolActualSuper()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdmin()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminLectura()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminOrgan()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualDisseny()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualRevisio()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualUsuari()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminOrAdminLectura()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminOrAdminOrgan()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminOrAdminLecturaOrSuper()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualAdminOrAdminLecturaOrAdminOrgan()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualRevisioOrDisseny()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolActualTreballaAmbOrgan()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolNotAdmin()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolNotAdminNiAdminLectura()).thenCallRealMethod();
		Mockito.lenient().when(configHelper.isRolNotAdminNiAdminOrgan()).thenCallRealMethod();
	}
}
