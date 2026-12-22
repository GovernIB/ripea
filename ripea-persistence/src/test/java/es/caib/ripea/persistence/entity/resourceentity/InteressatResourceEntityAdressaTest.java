package es.caib.ripea.persistence.entity.resourceentity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import es.caib.ripea.service.intf.dto.EntregaPostalTipusEnum;
import es.caib.ripea.service.intf.model.InteressatResource;

/** Tests unitaris de les dades d'adreça necessàries per a l'entrega postal d'un interessat. */
class InteressatResourceEntityAdressaTest {

	private static InteressatResourceEntity interessatAmbAdresaCompleta() {
		InteressatResourceEntity interessat = new InteressatResourceEntity();
		interessat.setPais("724");
		interessat.setProvincia("07");
		interessat.setMunicipi("407");
		interessat.setCodiPostal("07001");
		interessat.setAdresa("Major");
		interessat.setAdresaPoblacio("Palma");
		return interessat;
	}

	@Test
	void ambTotesLesDadesNoHiHaCampsPendents() {
		assertThat(interessatAmbAdresaCompleta().campsAdressaPostalPendents()).isEmpty();
	}

	@Test
	void senseCodiPostalQuedaPendent() {
		InteressatResourceEntity interessat = interessatAmbAdresaCompleta();
		interessat.setCodiPostal(null);

		assertThat(interessat.campsAdressaPostalPendents()).containsExactly(InteressatResource.Fields.codiPostal);
	}

	@Test
	void laNormalitzadaDemanaPoblacioITipusDeVia() {
		InteressatResourceEntity interessat = interessatAmbAdresaCompleta();
		interessat.setAdresaPoblacio(null);
		interessat.setAdressaTipusVia(null);

		assertThat(interessat.campsAdressaPostalPendents()).containsExactly(
				InteressatResource.Fields.adresaPoblacio,
				InteressatResource.Fields.adressaTipusVia);
	}

	@Test
	void senseNormalitzarNoDemanaPoblacioNiTipusDeVia() {
		InteressatResourceEntity interessat = interessatAmbAdresaCompleta();
		interessat.setAdressaTipus(EntregaPostalTipusEnum.SENSE_NORMALITZAR);
		interessat.setAdresaPoblacio(null);
		interessat.setAdressaTipusVia(null);

		assertThat(interessat.campsAdressaPostalPendents()).isEmpty();
	}

	@Test
	void elDestinatariPostalEsElRepresentantSiNHiHa() {
		InteressatResourceEntity titular = new InteressatResourceEntity();
		assertThat(titular.destinatariPostal()).isSameAs(titular);

		InteressatResourceEntity representant = new InteressatResourceEntity();
		titular.setRepresentant(representant);
		assertThat(titular.destinatariPostal()).isSameAs(representant);
	}
}
