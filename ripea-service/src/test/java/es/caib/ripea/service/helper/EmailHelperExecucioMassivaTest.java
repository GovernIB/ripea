package es.caib.ripea.service.helper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;

import es.caib.ripea.persistence.entity.EmailPendentEnviarEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaContingutEntity;
import es.caib.ripea.persistence.entity.ExecucioMassivaEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.EmailPendentEnviarRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;

/** Contingut del correu que avisa que una execució massiva ha acabat. */
@ExtendWith(MockitoExtension.class)
class EmailHelperExecucioMassivaTest {

	@Mock private CacheHelper cacheHelper;
	@Mock private ConfigHelper configHelper;
	@Mock private UsuariRepository usuariRepository;
	@Mock private EmailPendentEnviarRepository emailPendentEnviarRepository;
	@Spy private MessageHelper messageHelper = new MessageHelper();
	@InjectMocks private EmailHelper helper;

	@BeforeEach
	void setUp() {
		ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
		messageSource.setBasename("ripea-messages");
		messageSource.setDefaultEncoding("UTF-8");
		messageHelper.setMessageSource(messageSource);

		UsuariEntity usuari = mock(UsuariEntity.class);
		when(usuari.isActiu()).thenReturn(true);
		when(usuari.isRebreEmailsGlobal()).thenReturn(true);
		when(usuari.isRebreEmailsAccioMassiva()).thenReturn(true);
		when(usuari.isRebreEmailsAgrupats()).thenReturn(true);
		when(usuari.getEmail()).thenReturn("usu1@exemple.test");
		when(usuariRepository.findById("usu1")).thenReturn(Optional.of(usuari));
	}

	@Test
	void mostraTipusLlegibleElementsAfectatsIDatesFormatades() {
		ExecucioMassivaEntity execucio = mock(ExecucioMassivaEntity.class);
		when(execucio.getTipus()).thenReturn(ExecucioMassivaTipusDto.CUSTODIAR_ELEMENTS_PENDENTS);
		when(execucio.getDataInici()).thenReturn(data(7, 38, 35));
		when(execucio.getDataFi()).thenReturn(data(7, 41, 2));
		ExecucioMassivaContingutEntity primer = contingut(ElementTipusEnumDto.DOCUMENT);
		ExecucioMassivaContingutEntity segon = contingut(ElementTipusEnumDto.DOCUMENT);
		when(execucio.getContinguts()).thenReturn(Arrays.asList(primer, segon));
		when(execucio.getCreatedBy()).thenReturn(Optional.of("usu1"));

		helper.execucioMassivaFinalitzada(execucio);

		ArgumentCaptor<EmailPendentEnviarEntity> correu = ArgumentCaptor.forClass(EmailPendentEnviarEntity.class);
		verify(emailPendentEnviarRepository).save(correu.capture());
		assertThat(correu.getValue().getSubject()).endsWith("Execucio massiva finalitzada: Custodiar elements pendents");
		assertThat(correu.getValue().getText()).isEqualTo(
				"Execució massiva finalitzada:\n"
				+ "\tTipus: Custodiar elements pendents (Document)\n"
				+ "\tData Inici: 25/11/2026 07:38:35\n"
				+ "\tData Fi: 25/11/2026 07:41:02\n"
				+ "\tContinguts: 2\n");
	}

	private static ExecucioMassivaContingutEntity contingut(ElementTipusEnumDto tipus) {
		ExecucioMassivaContingutEntity contingut = mock(ExecucioMassivaContingutEntity.class);
		when(contingut.getElementTipus()).thenReturn(tipus);
		return contingut;
	}

	private static Date data(int hora, int minut, int segon) {
		return new GregorianCalendar(2026, 10, 25, hora, minut, segon).getTime();
	}
}
