package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.caib.ripea.plugin.usuari.DadesUsuari;
import es.caib.ripea.service.intf.dto.PermisDto;
import es.caib.ripea.service.intf.dto.PrincipalTipusEnumDto;

/**
 * Tests unitaris de EmailHelper.codisUsuarisAmbPermis: els permisos atorgats a un rol s'han d'expandir amb els
 * usuaris del rol per avisar-los de les noves anotacions (abans el nom del rol es tractava com un codi d'usuari i
 * aquests usuaris no rebien cap avís).
 */
@ExtendWith(MockitoExtension.class)
class EmailHelperPermisRolTest {

	@Mock private PluginHelper pluginHelper;
	@Mock private CacheHelper cacheHelper;
	@InjectMocks private EmailHelper helper;

	@Test
	void elsPermisosDUsuariEsMantenenTalCom() {
		assertThat(helper.codisUsuarisAmbPermis(Arrays.asList(
				permis(1L, "usu1", PrincipalTipusEnumDto.USUARI),
				permis(2L, "usu2", PrincipalTipusEnumDto.USUARI))))
				.containsExactlyInAnyOrder("usu1", "usu2");
		verify(pluginHelper, never()).dadesUsuariFindAmbGrup(anyString());
	}

	@Test
	void unPermisDeRolSExpandeixAmbElsUsuarisDelRol() {
		when(pluginHelper.dadesUsuariFindAmbGrup("IPA_3255941")).thenReturn(usuaris("usu2", "usu3"));

		assertThat(helper.codisUsuarisAmbPermis(Arrays.asList(
				permis(1L, "usu1", PrincipalTipusEnumDto.USUARI),
				permis(2L, "IPA_3255941", PrincipalTipusEnumDto.ROL))))
				.containsExactlyInAnyOrder("usu1", "usu2", "usu3");
	}

	@Test
	void elRolTothomNoSExpandeix() {
		assertThat(helper.codisUsuarisAmbPermis(Arrays.asList(
				permis(1L, "usu1", PrincipalTipusEnumDto.USUARI),
				permis(2L, "tothom", PrincipalTipusEnumDto.ROL))))
				.containsExactly("usu1");
		verify(pluginHelper, never()).dadesUsuariFindAmbGrup(anyString());
	}

	@Test
	void unErrorEnConsultarUnRolNoImpedeixAvisarLaResta() {
		when(pluginHelper.dadesUsuariFindAmbGrup("IPA_ERROR")).thenThrow(new RuntimeException("plugin no disponible"));
		when(pluginHelper.dadesUsuariFindAmbGrup("IPA_OK")).thenReturn(usuaris("usu2"));

		assertThat(helper.codisUsuarisAmbPermis(Arrays.asList(
				permis(1L, "usu1", PrincipalTipusEnumDto.USUARI),
				permis(2L, "IPA_ERROR", PrincipalTipusEnumDto.ROL),
				permis(3L, "IPA_OK", PrincipalTipusEnumDto.ROL))))
				.containsExactlyInAnyOrder("usu1", "usu2");
	}

	private static PermisDto permis(Long id, String principalNom, PrincipalTipusEnumDto tipus) {
		PermisDto permis = new PermisDto();
		permis.setId(id);
		permis.setPrincipalNom(principalNom);
		permis.setPrincipalTipus(tipus);
		return permis;
	}

	private static List<DadesUsuari> usuaris(String... codis) {
		DadesUsuari[] usuaris = new DadesUsuari[codis.length];
		for (int i = 0; i < codis.length; i++) {
			usuaris[i] = DadesUsuari.builder().codi(codis[i]).build();
		}
		return Arrays.asList(usuaris);
	}

}
