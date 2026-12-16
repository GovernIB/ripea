package es.caib.ripea.ejb;

import es.caib.ripea.service.intf.config.BaseConfig;
import java.util.List;
import java.util.Properties;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import es.caib.ripea.ejb.base.AbstractServiceEjb;
import es.caib.ripea.service.intf.dto.DiagnosticFiltreDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.ExcepcioLogDto;
import es.caib.ripea.service.intf.dto.GenericDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioDto;
import es.caib.ripea.service.intf.dto.IntegracioCodiEnum;
import es.caib.ripea.service.intf.dto.IntegracioDto;
import es.caib.ripea.service.intf.dto.IntegracioFiltreDto;
import es.caib.ripea.service.intf.dto.PaginaDto;
import es.caib.ripea.service.intf.dto.PaginacioParamsDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.service.AplicacioService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.experimental.Delegate;

@Stateless
@RolesAllowed("**")
public class AplicacioServiceEjb extends AbstractServiceEjb<AplicacioService> implements AplicacioService {

	@Delegate private AplicacioService delegateService;

	protected void setDelegateService(AplicacioService delegateService) {
		this.delegateService = delegateService;
	}

	@Override
	@RolesAllowed("**")
	public void actualitzarEntitatThreadLocal(EntitatDto entitat) {
		delegateService.actualitzarEntitatThreadLocal(entitat);
	}

	@Override
	@RolesAllowed("**")
	public void actualitzarRolThreadLocal(String rol) {
		delegateService.actualitzarRolThreadLocal(rol);
	}

	@Override
	@PermitAll
	public void processarAutenticacioUsuari(boolean comprovaAmbUsuariPlugin) {
		delegateService.processarAutenticacioUsuari(comprovaAmbUsuariPlugin);
	}

	/** Es crida a cada petició i normalment no accedeix a la BD: no cal obrir cap transacció. */
	@Override
	@PermitAll
	@TransactionAttribute(TransactionAttributeType.SUPPORTS)
	public boolean isUsuariActualBloquejatPerCanviCodi() {
		return delegateService.isUsuariActualBloquejatPerCanviCodi();
	}

	@Override
	@RolesAllowed("**")
	public UsuariDto getUsuariActual() {
		return delegateService.getUsuariActual();
	}

	@Override
	@RolesAllowed("**")
	public UsuariDto updateUsuariActual(UsuariDto usuari) {
		return delegateService.updateUsuariActual(usuari);
	}

	@Override
	@RolesAllowed("**")
	public UsuariDto findUsuariAmbCodi(String codi) {
		return delegateService.findUsuariAmbCodi(codi);
	}

	@Override
	@RolesAllowed("**")
	public List<UsuariDto> findUsuariAmbText(String text) {
		return delegateService.findUsuariAmbText(text);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<IntegracioDto> integracioFindAll() {
		return delegateService.integracioFindAll();
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<IntegracioAccioDto> integracioFindDarreresAccionsByCodi(String codi) {
		return delegateService.integracioFindDarreresAccionsByCodi(codi);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public PaginaDto<IntegracioAccioDto> integracioFindDarreresAccionsByCodiPaginat(String codi, PaginacioParamsDto params, IntegracioFiltreDto filtre) {
		return delegateService.integracioFindDarreresAccionsByCodiPaginat(codi, params, filtre);
	}

	@Override
	@RolesAllowed("**")
	public List<IntegracioAccioDto> getLastIntegracions(IntegracioCodiEnum codiIntegracio, int numElements) {
		return delegateService.getLastIntegracions(codiIntegracio, numElements);
	}

	@Override
	@RolesAllowed("**")
	public void excepcioSave(String uri, Throwable exception) {
		delegateService.excepcioSave(uri, exception);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public ExcepcioLogDto excepcioFindOne(Long index) {
		return delegateService.excepcioFindOne(index);
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public List<ExcepcioLogDto> excepcioFindAll() {
		return delegateService.excepcioFindAll();
	}

	@Override
	@RolesAllowed({BaseConfig.ROLE_SUPER})
	public PaginaDto<ExcepcioLogDto> excepcioFindPage(PaginacioParamsDto params) {
		return delegateService.excepcioFindPage(params);
	}

	@Override
	@RolesAllowed("**")
	public List<String> permisosFindRolsDistinctAll() {
		return delegateService.permisosFindRolsDistinctAll();
	}


	@Override
	@RolesAllowed("**")
	public String propertyBaseUrl() {
		return delegateService.propertyBaseUrl();
	}

	@Override
	@RolesAllowed("**")
	public Properties propertiesFindByGroup(String codiGrup) {
		return delegateService.propertiesFindByGroup(codiGrup);
	}

	@Override
	@PermitAll
	public String propertyFindByNom(String nom) {
		return delegateService.propertyFindByNom(nom);
	}

	@Override
	@RolesAllowed("**")
	public List<UsuariDto> findUsuariAmbTextDades(String text) {
		return delegateService.findUsuariAmbTextDades(text);
	}

	@Override
	@RolesAllowed("**")
	public UsuariDto findUsuariCarrecAmbCodiDades(String codi) {
		return delegateService.findUsuariCarrecAmbCodiDades(codi);
	}

	@Override
	@RolesAllowed("**")
	public Boolean propertyBooleanFindByKey(String key) {
		return delegateService.propertyBooleanFindByKey(key);
	}

	@Override
	@RolesAllowed("**")
	public boolean propertyBooleanFindByKey(
			String key,
			boolean defaultValueIfNull) {
		return delegateService.propertyBooleanFindByKey(
				key,
				defaultValueIfNull);
	}

	@Override
	@RolesAllowed("**")
	public void setRolUsuariActual(String rolActual) {
		delegateService.setRolUsuariActual(rolActual);
	}

	@Override
	@RolesAllowed(BaseConfig.ROLE_ADMIN)
	public List<String> findUsuarisCodisAmbRol(String rol) {
		return delegateService.findUsuarisCodisAmbRol(rol);
	}

	@Override
	@RolesAllowed("**")
	public UsuariDto findUsuariAmbCodiDades(String codi) {
		return delegateService.findUsuariAmbCodiDades(codi);
	}

	@Override
	@RolesAllowed("**")
	public void evictRolsDisponiblesEnAcls() {
		delegateService.evictRolsDisponiblesEnAcls();
	}

	@Override
	@RolesAllowed("**")
	public boolean getBooleanJbossProperty(
			String key,
			boolean defaultValueIfNull) {
		return delegateService.getBooleanJbossProperty(
				key,
				defaultValueIfNull);
	}

	@Override
	@RolesAllowed("**")
	public void evictRolsPerUsuari(String usuariCodi) {
		delegateService.evictRolsPerUsuari(usuariCodi);
	}

    @Override
	@RolesAllowed("**")
    public void evictCountAnotacionsPendents(String usuariCodi) {
        delegateService.evictCountAnotacionsPendents(usuariCodi);
    }

    @Override
    @RolesAllowed("**")
	public boolean mostrarLogsRendiment() {
		return delegateService.mostrarLogsRendiment();
	}

	@Override
	@RolesAllowed("**")
	public void actualitzarOrganCodi(
			String organCodi) {
		delegateService.actualitzarOrganCodi(organCodi);
	}

	@Override
	@RolesAllowed("**")
	public String getEntitatActualCodi() {
		return delegateService.getEntitatActualCodi();
	}

	@Override
	@RolesAllowed("**")
	public Long getEntitatActualId() {
		return delegateService.getEntitatActualId();
	}

	@Override
	@RolesAllowed("**")
	public String getOrganActualCodi() {
		return delegateService.getOrganActualCodi();
	}

	@Override
	@RolesAllowed("**")
	public Long getOrganActualId() {
		return delegateService.getOrganActualId();
	}

	@Override
	@RolesAllowed("**")
	public String getRolActualCodi() {
		return delegateService.getRolActualCodi();
	}

	@Override
	@RolesAllowed("**")
	public String getValueForOrgan(
			String entitatCodi,
			String organCodi,
			String keyGeneral) {
		return delegateService.getValueForOrgan(
				entitatCodi,
				organCodi,
				keyGeneral);
	}

	@Override
	@RolesAllowed("**")
	public Properties getAllPropertiesOrganOrEntitatOrGeneral(String entitatCodi,
			String organCodi) {
		return delegateService.getAllPropertiesOrganOrEntitatOrGeneral(entitatCodi, organCodi);
	}

	@Override
	@RolesAllowed("**")
	public Properties getAllPropertiesEntitatOrGeneral(String entitatCodi) {
		return delegateService.getAllPropertiesEntitatOrGeneral(entitatCodi);
	}

	@Override
	@RolesAllowed("**")
	public Properties getGroupPropertiesEntitatOrGeneral(
			String groupCode,
			String entitatCodi) {
		return delegateService.getGroupPropertiesEntitatOrGeneral(
				groupCode,
				entitatCodi);
	}

	@Override
	@RolesAllowed("**")
	public Properties getGroupPropertiesOrganOrEntitatOrGeneral(
			String groupCode,
			String entitatCodi,
			String organCodi) {
		return delegateService.getGroupPropertiesOrganOrEntitatOrGeneral(
				groupCode,
				entitatCodi,
				organCodi);
	}

	@Override
	@RolesAllowed("**")
	public boolean doesCurrentUserHasRol(String rol) {
		return delegateService.doesCurrentUserHasRol(rol);
	}

	@Override
	@RolesAllowed("**")
	public Long getProcedimentPerDefecte(Long entitatId, String rolActual) {
		return delegateService.getProcedimentPerDefecte(entitatId, rolActual);
	}

	@Override
	@RolesAllowed("**")
	public boolean mostrarLogsCercadorAnotacio() {
		return delegateService.mostrarLogsCercadorAnotacio();
	}

	@Override
	@RolesAllowed({ BaseConfig.ROLE_SUPER })
	public GenericDto integracioDiagnostic(String codi, DiagnosticFiltreDto filtre) {
		return delegateService.integracioDiagnostic(codi, filtre);
	}

	/**
	 * Sense transacció: el servei n'obre una per fase (bloqueig confirmat abans del canvi, i el canvi amb el seu
	 * timeout). Si s'unissin a una transacció de l'EJB, el bloqueig no el veuria ningú fins al final, i la de l'EJB
	 * caducaria mentre espera el canvi.
	 */
	@Override
    @RolesAllowed({ BaseConfig.ROLE_SUPER })
    @TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
	public Long updateUsuariCodi(String codiAntic, String codiNou) {
		return delegateService.updateUsuariCodi(codiAntic, codiNou);
	}

	@Override
	@PermitAll
	public MeterRegistry getMeterRegistry() {
		return delegateService.getMeterRegistry();
	}

	@Override
	@PermitAll
	public String getMetriquesJSON() throws Exception {
		return delegateService.getMetriquesJSON();
	}

	@Override
	@PermitAll
	public void stopTimer(Timer.Sample sample, String metricCode, String... tags) {
		delegateService.stopTimer(sample, metricCode, tags);
	}
}
