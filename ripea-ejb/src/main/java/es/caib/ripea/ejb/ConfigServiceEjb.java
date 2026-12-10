package es.caib.ripea.ejb;

import es.caib.ripea.service.intf.config.BaseConfig;
import java.util.List;

import javax.annotation.security.RolesAllowed;
import javax.ejb.Stateless;

import es.caib.ripea.ejb.base.AbstractServiceEjb;
import es.caib.ripea.service.intf.dto.PaginaDto;
import es.caib.ripea.service.intf.dto.PaginacioParamsDto;
import es.caib.ripea.service.intf.dto.config.ConfigDto;
import es.caib.ripea.service.intf.dto.config.ConfigGroupDto;
import es.caib.ripea.service.intf.dto.config.OrganConfigDto;
import es.caib.ripea.service.intf.exception.NotDefinedConfigException;
import es.caib.ripea.service.intf.service.ConfigService;
import lombok.experimental.Delegate;

@Stateless
@RolesAllowed("**")
public class ConfigServiceEjb extends AbstractServiceEjb<ConfigService> implements ConfigService {

	@Delegate private ConfigService delegateService;

	protected void setDelegateService(ConfigService delegateService) {
		this.delegateService = delegateService;
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public ConfigDto updateProperty(ConfigDto property) throws Exception{
		return delegateService.updateProperty(property);
	}
	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<ConfigGroupDto> findAll(){
		return delegateService.findAll();
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public void resetPlugin(String pluginCode) {
		delegateService.resetPlugin(pluginCode);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<String> syncFromJBossProperties(){
		return delegateService.syncFromJBossProperties();
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<ConfigDto> findEntitatsConfigByKey(String key) {
		return delegateService.findEntitatsConfigByKey(key);
	}

	@Override
	@RolesAllowed("**")
	public String getConfigValue(String configKey) throws NotDefinedConfigException {
		return delegateService.getConfigValue(configKey);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public void crearPropietatsConfigPerEntitats() {
		delegateService.crearPropietatsConfigPerEntitats();
	}

	@Override
	@RolesAllowed("**")
	public void actualitzarPropietatsJBossBdd() {
		delegateService.actualitzarPropietatsJBossBdd();
	}

	@Override
	@RolesAllowed("**")
	public void configurableEntitat(
			String key,
			boolean value) {
		delegateService.configurableEntitat(
				key,
				value);
	}

	@Override
	@RolesAllowed("**")
	public void configurableOrgan(
			String key,
			boolean value) {
		delegateService.configurableOrgan(
				key,
				value);

	}


	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public void createPropertyOrgan(
			OrganConfigDto property) {
		delegateService.createPropertyOrgan(property);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public PaginaDto<OrganConfigDto> findConfigsOrgans(
			String key,
			PaginacioParamsDto paginacioParams) {
		return delegateService.findConfigsOrgans(
				key,
				paginacioParams);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public OrganConfigDto findConfigOrgan(
			String key) {
		return delegateService.findConfigOrgan(key);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public void modificarPropertyOrgan(
			OrganConfigDto property) {
		delegateService.modificarPropertyOrgan(property);

	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public void deletePropertyOrgan(
			String key) {
		delegateService.deletePropertyOrgan(key);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public ConfigDto findConfig(
			String key) {
		return delegateService.findConfig(key);
	}
}
