/**
 * 
 */
package es.caib.ripea.back.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import org.springframework.beans.factory.annotation.Autowired;

import es.caib.ripea.back.command.ViaFirmaEnviarCommand;
import es.caib.ripea.back.helper.MessageHelper;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ViaFirmaTipusDestinatariEnum;
import es.caib.ripea.service.intf.service.AplicacioService;

/**
 * Constraint de validació que controla alguns camps del formulari de viaFirma
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
public class ViaFirmaValidator implements ConstraintValidator<ViaFirma, ViaFirmaEnviarCommand> {

	@Autowired
	private AplicacioService aplicacioService;
	
	@Override
	public void initialize(final ViaFirma constraintAnnotation) {
	}

	@Override
	public boolean isValid(final ViaFirmaEnviarCommand value, final ConstraintValidatorContext context) {
		ViaFirmaEnviarCommand command = (ViaFirmaEnviarCommand)value;
		boolean valid = true;
			
		if (isViaFirmaDispositiusEnabled() && (command.getDispositiuViaFirma() == null || command.getDispositiuViaFirma().isEmpty())) {
			context.buildConstraintViolationWithTemplate(MessageHelper.getInstance().getMessage("NotEmpty"))
			.addPropertyNode("dispositiuViaFirma")
			.addConstraintViolation();
			valid = false;
		}
		if (command.isValidateCodeEnabled() && (command.getValidateCode() == null || command.getValidateCode().isEmpty())) {
			context.buildConstraintViolationWithTemplate(MessageHelper.getInstance().getMessage("NotEmpty"))
			.addPropertyNode("validateCode")
			.addConstraintViolation();
			valid = false;
		}
		if (ViaFirmaTipusDestinatariEnum.EMAIL.equals(command.getTipusDestinatari()) && (command.getSignantEmail() == null || command.getSignantEmail().isEmpty())) {
			context.buildConstraintViolationWithTemplate(MessageHelper.getInstance().getMessage("NotEmpty"))
			.addPropertyNode("signantEmail")
			.addConstraintViolation();
			valid = false;
		}
		if (ViaFirmaTipusDestinatariEnum.TABLET.equals(command.getTipusDestinatari()) && (command.getCodiUsuariViaFirma() == null || command.getCodiUsuariViaFirma().isEmpty())) {
			context.buildConstraintViolationWithTemplate(MessageHelper.getInstance().getMessage("NotEmpty"))
			.addPropertyNode("codisUsuariViaFirma")
			.addConstraintViolation();
			valid = false;
		}
		if (!valid)
			context.disableDefaultConstraintViolation();
		return valid;
	}
	
	private boolean isViaFirmaDispositiusEnabled() {
		return Boolean.parseBoolean(aplicacioService.propertyFindByNom(PropertyConfig.VIAFIRMA_PLUGIN_DISPOSITIUS_ENABLED));
	}
}
