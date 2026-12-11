package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import es.caib.ripea.persistence.entity.resourceentity.ExcepcioLogResourceEntity;
import es.caib.ripea.persistence.entity.resourcerepository.ExcepcioLogResourceRepository;
import es.caib.ripea.service.intf.config.PropertyConfig;

/**
 * Tests unitaris d'ExcepcioLogHelper: deduplicació d'excepcions, que les excepcions de les accions executades sense
 * monitors no es desen al monitor d'excepcions, i que l'esborrat de les antigues respecta els dies de conservació.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExcepcioLogHelperTest {

	@Mock private ExcepcioLogResourceRepository repository;
	@Mock private ConfigHelper configHelper;
	@InjectMocks private ExcepcioLogHelper helper;

	@AfterEach
	void netejar() {
		SenseMonitorsUtils.netejar();
	}

	@Test
	void repetidaDinsFinestra_incrementaComptadorISenseInserir() {
		when(configHelper.getAsInt(eq(PropertyConfig.EXCEPCIONS_DEDUP_MINUTS), org.mockito.ArgumentMatchers.anyInt())).thenReturn(10);
		when(repository.findIdRecentBySignatura(anyString(), any())).thenReturn(5L);
		when(repository.incrementarOcurrencies(eq(5L), any())).thenReturn(1);

		helper.addExcepcio("/x", new IllegalStateException("error 1"));

		verify(repository).incrementarOcurrencies(eq(5L), any());
		verify(repository, never()).save(any());
	}

	@Test
	void noRepetida_insereixAmbSignaturaIComptadorA1() {
		when(configHelper.getAsInt(eq(PropertyConfig.EXCEPCIONS_DEDUP_MINUTS), org.mockito.ArgumentMatchers.anyInt())).thenReturn(10);
		when(repository.findIdRecentBySignatura(anyString(), any())).thenReturn(null);

		helper.addExcepcio("/x", new IllegalStateException("error"));

		ArgumentCaptor<ExcepcioLogResourceEntity> captor = ArgumentCaptor.forClass(ExcepcioLogResourceEntity.class);
		verify(repository).save(captor.capture());
		assertThat(captor.getValue().getSignatura()).hasSize(64);
		assertThat(captor.getValue().getNumOcurrencies()).isEqualTo(1);
		assertThat(captor.getValue().getDataDarrera()).isEqualTo(captor.getValue().getData());
	}

	@Test
	void dedupDesactivada_insereixSempre() {
		when(configHelper.getAsInt(eq(PropertyConfig.EXCEPCIONS_DEDUP_MINUTS), org.mockito.ArgumentMatchers.anyInt())).thenReturn(0);

		helper.addExcepcio("/x", new IllegalStateException("error"));

		verify(repository, never()).findIdRecentBySignatura(anyString(), any());
		verify(repository).save(any());
	}

	@Test
	void errorEnLaComprovacio_insereixIgualment() {
		when(configHelper.getAsInt(eq(PropertyConfig.EXCEPCIONS_DEDUP_MINUTS), org.mockito.ArgumentMatchers.anyInt())).thenReturn(10);
		when(repository.findIdRecentBySignatura(anyString(), any())).thenThrow(new RuntimeException("BD"));

		helper.addExcepcio("/x", new IllegalStateException("error"));

		verify(repository).save(any());
	}

	@Test
	void signatura_ignoraDigitsIDistingeixClasses() {
		String a = ExcepcioLogHelper.calcularSignatura(new IllegalStateException("Expedient 123 no trobat"));
		String b = ExcepcioLogHelper.calcularSignatura(new IllegalStateException("Expedient 456 no trobat"));
		String c = ExcepcioLogHelper.calcularSignatura(new IllegalArgumentException("Expedient 123 no trobat"));
		assertThat(a).isEqualTo(b).isNotEqualTo(c);
	}

	@Test
	void excepcioEsRegistra() {
		helper.addExcepcio("/expedient/1", new IllegalStateException("error"));
		verify(repository).save(any(ExcepcioLogResourceEntity.class));
	}

	@Test
	void excepcioSenseMonitorsNoEsRegistra() throws Exception {
		SenseMonitorsUtils.executar(() -> {
			helper.addExcepcio("/expedient/1", new IllegalStateException("error"));
			helper.addExcepcio("/expedient/1", new IllegalStateException("error"), "param1", "param2");
			return null;
		});
		// Ni la consulta de deduplicació ni l'insert: no s'ha de tocar la BD
		verifyNoInteractions(repository);
	}

	// ---------------------------------------------------------------- esborrat de les excepcions antigues

	@Test
	void esborrarExcepcionsAntiguesEsborraLesAnteriorsALaDataLimit() {
		when(repository.deleteByDataBefore(any(Date.class))).thenReturn(5);

		Date abans = DateHelper.dataLimitConservacio(30);
		int esborrades = helper.esborrarExcepcionsAntigues(30);
		Date despres = DateHelper.dataLimitConservacio(30);

		assertThat(esborrades).isEqualTo(5);
		ArgumentCaptor<Date> dataLimit = ArgumentCaptor.forClass(Date.class);
		verify(repository).deleteByDataBefore(dataLimit.capture());
		assertThat(dataLimit.getValue()).isBetween(abans, despres, true, true);
	}

	@Test
	void esborrarExcepcionsAntiguesSenseDiesNoEsborraRes() {
		assertThatThrownBy(() -> helper.esborrarExcepcionsAntigues(0)).isInstanceOf(IllegalArgumentException.class);
		verifyNoInteractions(repository);
	}

}
