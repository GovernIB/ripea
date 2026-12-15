package es.caib.ripea.service.helper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import es.caib.ripea.persistence.repository.EntitatRepository;

/**
 * CacheHelper.evictCachesUsuari: caches que depenen dels rols i dels permisos d'un usuari, que s'esborren en
 * iniciar la sessió i, per als dos codis, en canviar el codi d'un usuari.
 *
 * Els evicts es fan a través de l'autoreferència (self) perquè passin pel proxy de Spring: aquí self és un mock,
 * i es verifica que s'hi criden els evicts de l'usuari, i no els de tots els usuaris.
 */
class CacheHelperEvictCachesUsuariTest {

	private CacheHelper self;
	private EntitatRepository entitatRepository;
	private CacheHelper cacheHelper;

	@BeforeEach
	void setUp() {
		self = mock(CacheHelper.class);
		entitatRepository = mock(EntitatRepository.class);
		cacheHelper = new CacheHelper();
		ReflectionTestUtils.setField(cacheHelper, "self", self);
		ReflectionTestUtils.setField(cacheHelper, "entitatRepository", entitatRepository);
	}

	@Test
	void evictaLesCachesDeLUsuari() {
		when(entitatRepository.findAllIds()).thenReturn(Collections.emptyList());

		cacheHelper.evictCachesUsuari("usuari1");

		verify(self).evictEntitatsAccessiblesUsuari("usuari1");
		verify(self).evictFindRolsAmbCodi("usuari1");
		verify(self).evictCountAnotacionsPendents("usuari1");
		verify(self, never()).evictEntitatsAccessiblesAllUsuaris();
	}

	@Test
	void evictaElsOrgansDeLUsuariPerCadaEntitat() {
		when(entitatRepository.findAllIds()).thenReturn(Arrays.asList(1L, 3721L));

		cacheHelper.evictCachesUsuari("usuari1");

		verify(self).evictOrganismesEntitatAmbPermis(1L, "usuari1");
		verify(self).evictOrganismesEntitatAmbPermis(3721L, "usuari1");
		verify(self).evictOrganismesEntitatAmbPermisDisseny(1L, "usuari1");
		verify(self).evictOrganismesEntitatAmbPermisDisseny(3721L, "usuari1");
		verify(self, never()).evictAllOrganismesEntitatAmbPermis();
	}

	@Test
	void senseEntitats_noEvictaCapOrgan() {
		when(entitatRepository.findAllIds()).thenReturn(Collections.emptyList());

		cacheHelper.evictCachesUsuari("usuari1");

		verify(self, never()).evictOrganismesEntitatAmbPermis(anyLong(), any());
		verify(self, never()).evictOrganismesEntitatAmbPermisDisseny(anyLong(), any());
	}
}
