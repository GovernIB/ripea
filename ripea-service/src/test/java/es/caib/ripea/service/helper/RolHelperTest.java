package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import es.caib.ripea.service.intf.config.BaseConfig;

/**
 * Taula de veritat de les funcions de rol de {@link RolHelper} i dels mètodes equivalents de {@link ConfigHelper}.
 */
class RolHelperTest {

	private static final List<String> TOTS_ELS_ROLS = List.of(
			BaseConfig.ROLE_SUPER,
			BaseConfig.ROLE_ADMIN,
			BaseConfig.ROLE_ADMIN_LECTURA,
			BaseConfig.ROLE_ORGAN_ADMIN,
			BaseConfig.ROLE_DISSENY,
			BaseConfig.ROLE_REVISIO,
			BaseConfig.ROLE_USER);

	@AfterEach
	void netejaRolThreadLocal() {
		ConfigHelper.setRol(null);
	}

	/** Comprova la funció per a cada rol: true només pels rols esperats; false per la resta i pel rol null. */
	private static void comprova(Predicate<String> funcio, Set<String> rolsEsperats) {
		for (String rol : TOTS_ELS_ROLS) {
			assertThat(funcio.test(rol))
					.as("rol %s", rol)
					.isEqualTo(rolsEsperats.contains(rol));
		}
		assertThat(funcio.test("ALTRE_ROL")).as("rol desconegut").isFalse();
	}

	/** Igual que comprova, però per a les negacions (el rol null o desconegut no coincideix amb cap rol: true). */
	private static void comprovaNegacio(Predicate<String> funcio, Set<String> rolsExclosos) {
		for (String rol : TOTS_ELS_ROLS) {
			assertThat(funcio.test(rol))
					.as("rol %s", rol)
					.isEqualTo(!rolsExclosos.contains(rol));
		}
		assertThat(funcio.test("ALTRE_ROL")).as("rol desconegut").isTrue();
	}

	@Test
	void rolsIndividuals() {
		comprova(RolHelper::isSuper, Set.of(BaseConfig.ROLE_SUPER));
		comprova(RolHelper::isAdminEntitat, Set.of(BaseConfig.ROLE_ADMIN));
		comprova(RolHelper::isAdminLecturaEntitat, Set.of(BaseConfig.ROLE_ADMIN_LECTURA));
		comprova(RolHelper::isAdminOrgan, Set.of(BaseConfig.ROLE_ORGAN_ADMIN));
		comprova(RolHelper::isDisseny, Set.of(BaseConfig.ROLE_DISSENY));
		comprova(RolHelper::isRevisio, Set.of(BaseConfig.ROLE_REVISIO));
		comprova(RolHelper::isUsuari, Set.of(BaseConfig.ROLE_USER));
	}

	@Test
	void combinacions() {
		comprova(RolHelper::isAdminOrAdminLectura, Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA));
		comprova(RolHelper::isAdminOrAdminOrgan, Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ORGAN_ADMIN));
		comprova(RolHelper::isAdminOrAdminLecturaOrSuper,
				Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA, BaseConfig.ROLE_SUPER));
		comprova(RolHelper::isAdminOrAdminLecturaOrAdminOrgan,
				Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA, BaseConfig.ROLE_ORGAN_ADMIN));
		comprova(RolHelper::isTreballaAmbOrgan, Set.of(BaseConfig.ROLE_ORGAN_ADMIN, BaseConfig.ROLE_DISSENY));
		comprova(RolHelper::isRevisioOrDisseny, Set.of(BaseConfig.ROLE_REVISIO, BaseConfig.ROLE_DISSENY));
		comprova(RolHelper::isTreballaAmbOrganOrUsuari,
				Set.of(BaseConfig.ROLE_ORGAN_ADMIN, BaseConfig.ROLE_DISSENY, BaseConfig.ROLE_USER));
	}

	@Test
	void negacions() {
		comprovaNegacio(RolHelper::isNotAdmin, Set.of(BaseConfig.ROLE_ADMIN));
		comprovaNegacio(RolHelper::isNotAdminNiAdminLectura, Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA));
		comprovaNegacio(RolHelper::isNotAdminNiAdminLecturaNiSuper,
				Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA, BaseConfig.ROLE_SUPER));
		comprovaNegacio(RolHelper::isNotAdminNiAdminOrgan, Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ORGAN_ADMIN));
		comprovaNegacio(RolHelper::isNotAdminNiAdminLecturaNiAdminOrgan,
				Set.of(BaseConfig.ROLE_ADMIN, BaseConfig.ROLE_ADMIN_LECTURA, BaseConfig.ROLE_ORGAN_ADMIN));
	}

	@Test
	void rolNullNoCoincideAmbCapRol() {
		assertThat(RolHelper.isAdminEntitat(null)).isFalse();
		assertThat(RolHelper.isAdminOrAdminOrgan(null)).isFalse();
		assertThat(RolHelper.isTreballaAmbOrgan(null)).isFalse();
		assertThat(RolHelper.isNotAdmin(null)).isTrue();
		assertThat(RolHelper.isNotAdminNiAdminOrgan(null)).isTrue();
	}

	@Test
	void configHelperDelegaSobreElRolActual() {
		ConfigHelper configHelper = new ConfigHelper();

		ConfigHelper.setRol(BaseConfig.ROLE_ADMIN);
		assertThat(configHelper.isRolActualAdmin()).isTrue();
		assertThat(configHelper.isRolActualAdminOrAdminLectura()).isTrue();
		assertThat(configHelper.isRolActualAdminOrAdminOrgan()).isTrue();
		assertThat(configHelper.isRolActualAdminOrgan()).isFalse();
		assertThat(configHelper.isRolNotAdmin()).isFalse();
		assertThat(configHelper.isRolNotAdminNiAdminOrgan()).isFalse();
		assertThat(configHelper.isRolActualTreballaAmbOrgan()).isFalse();

		ConfigHelper.setRol(BaseConfig.ROLE_DISSENY);
		assertThat(configHelper.isRolActualDisseny()).isTrue();
		assertThat(configHelper.isRolActualTreballaAmbOrgan()).isTrue();
		assertThat(configHelper.isRolActualRevisioOrDisseny()).isTrue();
		assertThat(configHelper.isRolNotAdmin()).isTrue();

		ConfigHelper.setRol(BaseConfig.ROLE_ADMIN_LECTURA);
		assertThat(configHelper.isRolActualAdminLectura()).isTrue();
		assertThat(configHelper.isRolActualAdminOrAdminLectura()).isTrue();
		assertThat(configHelper.isRolNotAdminNiAdminLectura()).isFalse();
		assertThat(configHelper.isRolActualAdminOrAdminLecturaOrSuper()).isTrue();
		assertThat(configHelper.isRolActualAdminOrAdminLecturaOrAdminOrgan()).isTrue();

		ConfigHelper.setRol(BaseConfig.ROLE_SUPER);
		assertThat(configHelper.isRolActualSuper()).isTrue();
		assertThat(configHelper.isRolActualAdminOrAdminLecturaOrSuper()).isTrue();

		ConfigHelper.setRol(BaseConfig.ROLE_REVISIO);
		assertThat(configHelper.isRolActualRevisio()).isTrue();

		ConfigHelper.setRol(BaseConfig.ROLE_USER);
		assertThat(configHelper.isRolActualUsuari()).isTrue();
		assertThat(configHelper.isRolNotAdminNiAdminOrgan()).isTrue();

		ConfigHelper.setRol(null);
		assertThat(configHelper.getRolActual()).isNull();
		assertThat(configHelper.isRolActualAdmin()).isFalse();
		assertThat(configHelper.isRolActualTreballaAmbOrgan()).isFalse();
		assertThat(configHelper.isRolNotAdmin()).isTrue();
	}
}
