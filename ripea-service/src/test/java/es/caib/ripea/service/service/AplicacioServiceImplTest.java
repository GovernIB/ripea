package es.caib.ripea.service.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import es.caib.ripea.service.helper.CacheHelper;

/**
 * Tests unitaris per a AplicacioServiceImpl.
 *
 * Cobreix evictCachesUsuariActual: invalidació, en iniciar la sessió, de les caches de l'usuari actual que
 * depenen dels seus rols. Quines caches s'esborren es prova a CacheHelperEvictCachesUsuariTest.
 * No arrenca cap context Spring: les dependències es proporcionen com a mocks.
 */
@ExtendWith(MockitoExtension.class)
class AplicacioServiceImplTest {

    @Mock private CacheHelper cacheHelper;

    @InjectMocks
    private AplicacioServiceImpl aplicacioService;

    @BeforeEach
    void autenticaUsuari() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("usuari1", null, Collections.emptyList()));
    }

    @AfterEach
    void netejaSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void evictCachesUsuariActual_esborraLesCachesNomesDeLUsuariActual() {
        aplicacioService.evictCachesUsuariActual();

        verify(cacheHelper).evictCachesUsuari("usuari1");
        verifyNoMoreInteractions(cacheHelper);
    }
}
