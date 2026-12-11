package es.caib.ripea.service.helper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Errors del validador de firmes (@firma) que s'han de tractar com a firma errònia
 * (i per tant eliminar-la abans de firmar en servidor) i errors que no.
 */
public class PluginHelperErrorValidacioFirmaTest {

	@Test
	public void errorSegellTempsDiccionariFirma_esFirmaErronia() {
		assertTrue(PluginHelper.isErrorValidacioFirmaConcreta(
				"es.gob.afirma.mfirma.exception.SignatureManagerException: Se ha producido un error procesando los atributos "
				+ "signature-time-stamp de la firma contenida en el diccionario de firma [Signature1].(urn:oasis:names:tc:dss:1.0:resultmajor:ResponderError)"));
	}

	@Test
	public void errorValidation_esFirmaErronia() {
		assertTrue(PluginHelper.isErrorValidacioFirmaConcreta(
				"es.gob.afirma.mfirma.exception.SignatureManagerException: (VALIDATION) Se ha producido un error accediendo a la revisión del diccionario [Signature2]."));
	}

	@Test
	public void errorInvalidNotSignerCertificate_esFirmaErronia() {
		assertTrue(PluginHelper.isErrorValidacioFirmaConcreta("InvalidNotSignerCertificate"));
	}

	@Test
	public void errorsDeComunicacioOAltres_noSonFirmaErronia() {
		assertFalse(PluginHelper.isErrorValidacioFirmaConcreta(null));
		assertFalse(PluginHelper.isErrorValidacioFirmaConcreta("javax.xml.ws.WebServiceException: Could not send Message."));
		assertFalse(PluginHelper.isErrorValidacioFirmaConcreta("MALFORMED(urn:oasis:names:tc:dss:1.0:resultmajor:ResponderError)"));
		assertFalse(PluginHelper.isErrorValidacioFirmaConcreta("El valor de la signatura és null."));
	}
}
