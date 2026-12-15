package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.acls.model.AclCache;
import org.springframework.test.util.ReflectionTestUtils;

import es.caib.ripea.persistence.repository.ExecucioMassivaRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;

/**
 * Codis bloquejats en memòria per un canvi de codi d'usuari i neteja de caches del canvi fet.
 * Sense context de Spring ni BD.
 */
class UsuariCanviCodiHelperTest {

	private UsuariRepository usuariRepository;
	private CacheHelper cacheHelper;
	private AclCache aclCache;
	private UsuariCanviCodiHelper helper;

	@BeforeEach
	void setUp() {
		usuariRepository = mock(UsuariRepository.class);
		cacheHelper = mock(CacheHelper.class);
		aclCache = mock(AclCache.class);
		helper = new UsuariCanviCodiHelper();
		ReflectionTestUtils.setField(helper, "usuariRepository", usuariRepository);
		ReflectionTestUtils.setField(helper, "execucioMassivaRepository", mock(ExecucioMassivaRepository.class));
		ReflectionTestUtils.setField(helper, "messageHelper", mock(MessageHelper.class));
		ReflectionTestUtils.setField(helper, "cacheHelper", cacheHelper);
		ReflectionTestUtils.setField(helper, "aclCache", aclCache);
	}

	@Test
	void ambElBloqueigActiu_esBloquegenElCodiAnticIElNou_ambElCodiNormalitzat() {
		helper.activarBloqueig(bloqueig("e1234", "u5678"));

		assertThat(helper.isCodiBloquejat("e1234")).isTrue();
		assertThat(helper.isCodiBloquejat(" U5678 ")).isTrue();
		assertThat(helper.isCodiBloquejat("altre")).isFalse();
		assertThat(helper.isCodiBloquejat(null)).isFalse();
	}

	@Test
	void comprovarSiUnCodiEstaBloquejat_noConsultaLaBd() {
		helper.activarBloqueig(bloqueig("e1234", "u5678"));

		helper.isCodiBloquejat("e1234");
		helper.isCodiBloquejat("altre");

		verifyNoInteractions(usuariRepository);
	}

	@Test
	void desactivarElBloqueig_desbloquejaNomesElsCodisDaquellCanvi() {
		UsuariCanviCodiHelper.Bloqueig primer = bloqueig("e1234", "u5678");
		helper.activarBloqueig(primer);
		helper.activarBloqueig(bloqueig("e9999", "u0000"));

		helper.desactivarBloqueig(primer);

		assertThat(helper.isCodiBloquejat("e1234")).isFalse();
		assertThat(helper.isCodiBloquejat("u5678")).isFalse();
		assertThat(helper.isCodiBloquejat("e9999")).isTrue();
		assertThat(helper.isCodiBloquejat("u0000")).isTrue();
	}

	@Test
	void netejarCachesCanviFet_esborraLesCachesDelsDosCodisILesDAcl() {
		helper.netejarCachesCanviFet(bloqueig("e1234", "u5678"));

		verify(cacheHelper).evictCachesUsuari("e1234");
		verify(cacheHelper).evictCachesUsuari("u5678");
		verify(cacheHelper).evictAllReadAclById();
		verify(aclCache).clearCache();
	}

	private static UsuariCanviCodiHelper.Bloqueig bloqueig(String codiAntic, String codiNou) {
		return new UsuariCanviCodiHelper.Bloqueig(codiAntic, codiNou, new Date(), null);
	}

}
