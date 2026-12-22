package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import es.caib.ripea.persistence.entity.InteressatEntity;
import es.caib.ripea.plugin.notificacio.EntregaPostalTipus;
import es.caib.ripea.plugin.notificacio.EntregaPostalViaTipus;
import es.caib.ripea.plugin.notificacio.Enviament;
import es.caib.ripea.service.intf.dto.EntregaPostalTipusEnum;
import es.caib.ripea.service.intf.dto.EntregaPostalViaTipusEnum;
import es.caib.ripea.service.intf.dto.MunicipiDto;
import es.caib.ripea.service.intf.dto.PaisDto;
import es.caib.ripea.service.intf.dto.ProvinciaDto;

/** Tests unitaris de les dades d'entrega postal que s'envien a NOTIB. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PluginHelperEntregaPostalTest {

	@Mock private DadesExternesHelper dadesExternesHelper;
	@InjectMocks private PluginHelper pluginHelper;

	@BeforeEach
	void dadesExternes() {
		PaisDto pais = mock(PaisDto.class);
		when(pais.getAlfa2()).thenReturn("ES");
		when(pais.getNom()).thenReturn("Espanya");
		ProvinciaDto provincia = mock(ProvinciaDto.class);
		when(provincia.getCodi()).thenReturn("07");
		when(provincia.getNom()).thenReturn("Illes Balears");
		MunicipiDto municipi = mock(MunicipiDto.class);
		when(municipi.getCodi()).thenReturn("407");
		when(municipi.getNom()).thenReturn("Palma");
		when(dadesExternesHelper.getPaisAmbCodi("724")).thenReturn(pais);
		when(dadesExternesHelper.getProvinciaAmbCodi("07")).thenReturn(provincia);
		when(dadesExternesHelper.getMunicipiAmbCodi("07", "407")).thenReturn(municipi);
	}

	private static InteressatEntity interessat(String adresa, String codiPostal) {
		InteressatEntity interessat = mock(InteressatEntity.class);
		when(interessat.getPais()).thenReturn("724");
		when(interessat.getProvincia()).thenReturn("07");
		when(interessat.getMunicipi()).thenReturn("407");
		when(interessat.getAdresa()).thenReturn(adresa);
		when(interessat.getCodiPostal()).thenReturn(codiPostal);
		return interessat;
	}

	@Test
	void ambRepresentantTotaLAdresaNormalitzadaEsLaSeva() {
		InteressatEntity titular = interessat("Carrer del titular", "07001");
		when(titular.getAdressaTipus()).thenReturn(EntregaPostalTipusEnum.APARTAT_CORREUS);
		when(titular.getAdressaTipusVia()).thenReturn(EntregaPostalViaTipusEnum.CALLE);
		when(titular.getAdressaNumCasa()).thenReturn("1");
		InteressatEntity representant = interessat("Carrer del representant", "07002");
		when(representant.getAdressaTipus()).thenReturn(EntregaPostalTipusEnum.NACIONAL);
		when(representant.getAdressaTipusVia()).thenReturn(EntregaPostalViaTipusEnum.CALLE);
		when(representant.getAdressaNumCasa()).thenReturn("2");
		when(representant.getAdresaPoblacio()).thenReturn("Palma");
		when(titular.getRepresentant()).thenReturn(representant);

		Enviament enviament = new Enviament();
		pluginHelper.informarEntregaPostal(enviament, titular);

		assertThat(enviament.getEntregaPostalTipus()).isEqualTo(EntregaPostalTipus.NACIONAL);
		assertThat(enviament.getEntregaPostalViaTipus()).isEqualTo(EntregaPostalViaTipus.CALLE);
		assertThat(enviament.getEntregaPostalViaNom()).isEqualTo("Carrer del representant");
		assertThat(enviament.getEntregaPostalNumeroCasa()).isEqualTo("2");
		assertThat(enviament.getEntregaPostalCodiPostal()).isEqualTo("07002");
		assertThat(enviament.getEntregaPostalPoblacio()).isEqualTo("Palma");
		assertThat(enviament.getEntregaPostalMunicipiCodi()).isEqualTo("070407");
	}

	@Test
	void senseTipusDeViaNoFalla() {
		InteressatEntity titular = interessat("Major", "07001");
		when(titular.getAdressaTipus()).thenReturn(EntregaPostalTipusEnum.NACIONAL);

		Enviament enviament = new Enviament();
		pluginHelper.informarEntregaPostal(enviament, titular);

		assertThat(enviament.getEntregaPostalViaTipus()).isNull();
		assertThat(enviament.getEntregaPostalViaNom()).isEqualTo("Major");
	}
}
