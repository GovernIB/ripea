package es.caib.ripea.service.helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.config.ConfigEntity;
import es.caib.ripea.persistence.entity.config.ConfigGroupEntity;
import es.caib.ripea.persistence.repository.OrganGestorRepository;
import es.caib.ripea.persistence.repository.config.ConfigGroupRepository;
import es.caib.ripea.persistence.repository.config.ConfigRepository;
import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.config.ConfigDto;
import es.caib.ripea.service.intf.exception.NotDefinedConfigException;
import es.caib.ripea.service.intf.utils.Utils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ConfigHelper {

    @Autowired private ConfigRepository configRepository;
    @Autowired private ConfigGroupRepository configGroupRepository;
    @Autowired private OrganGestorRepository organGestorRepository;
    @Autowired private Environment springEnvironment;
    @Autowired private EntityComprovarHelper entityComprovarHelper;
    @Autowired private PluginHelper pluginHelper;

    private static ThreadLocal<EntitatDto> entitat = new ThreadLocal<>();
    private static ThreadLocal<String> organCodi = new ThreadLocal<>();
    private static ThreadLocal<String> rolActual = new ThreadLocal<>();

    public static ThreadLocal<EntitatDto> getEntitat() {
		return entitat;
	}
	public static void setEntitat(EntitatDto entitat) {
		ConfigHelper.entitat.set(entitat);
	}
	public static void setRol(String rol) {
		ConfigHelper.rolActual.set(rol);
	}
    public static ThreadLocal<String> getOrganCodi() {
		return organCodi;
	}
	public static void setOrganCodi(String organCodi) {
		ConfigHelper.organCodi.set(organCodi);
	}

    // Propietats per òrgan (#1437 Permetre que les propietats per òrgan afectin als òrgans descendents)
    // Es carregaran en memòria les propietats per òrgan, ja que s'han de calcultar aquestes pels descendents
    // ===============================================================================================================================================
    // MAP: Entitat - Key - Organ - Valor
    private static Map<String, Map<String, Map<String, String>>> propietatsPerEntitatOrgan = new HashMap<>();

    private static boolean hasOrganProperty(String entitatCodi, String organCodi, String key) {
        return propietatsPerEntitatOrgan.containsKey(entitatCodi) &&
                propietatsPerEntitatOrgan.get(entitatCodi).containsKey(key) &&
                propietatsPerEntitatOrgan.get(entitatCodi).get(key).containsKey(organCodi);
    }
    private static String getOrganProperty(String entitatCodi, String organCodi, String key) {
        return hasOrganProperty(entitatCodi, organCodi, key) ? propietatsPerEntitatOrgan.get(entitatCodi).get(key).get(organCodi) : null;
    }

    public void resetPropietatsPerOrgan(String entitatCodi) {
        if (entitatCodi != null) {
            propietatsPerEntitatOrgan.remove(entitatCodi);
        }
    }

    @Transactional(readOnly = true)
    public void inicialitzaPropietatsPerOrgan(String entitatCodi) {

        if (entitatCodi == null) {
            return;
        }

        ConfigEntity mostrarLogsConfig = configRepository.findByKey(PropertyConfig.MOSTRAR_LOGS_INTEGRACIO);
        boolean mostrarLogs = mostrarLogsConfig != null && Boolean.parseBoolean(mostrarLogsConfig.getValue());
        if (mostrarLogs) {
            log.info("[CFG] Inicialitzant propietats");
        }

        Map<String, Map<String, String>> propietatsPerOrgan = new HashMap<>();
        List<ConfigEntity> configuracionsPerOrgan = configRepository.findByEntitatCodiAndConfigurableOrganActiuTrueAndOrganCodiIsNotNull(entitatCodi);
        EntitatEntity entitatEntity = entityComprovarHelper.comprovarEntitat(entitatCodi);

        for (ConfigEntity config : configuracionsPerOrgan) {
            String subKey = getSubKey(config);
            if (subKey == null) {
                continue;
            }
            String globalKey = ConfigDto.prefix + subKey;

            // Si ja s'ha emplenat continuem amb el següent
            if (propietatsPerOrgan.containsKey(globalKey) && propietatsPerOrgan.get(globalKey).containsKey(config.getOrganCodi())) {
                continue;
            }

            if (mostrarLogs) {
                log.info("[CFG] Inicialitzant propietat " + globalKey);
            }

            boolean isPassword = config.getType() != null && "PASSWORD".equals(config.getType().getCode());

            Map<String, String> propertiesMap = new HashMap<>();
            String prefix = ConfigDto.prefix + "." + entitatCodi + ".";
            String valor = getValue(config);
            propertiesMap.put(config.getOrganCodi(), valor);
            propertiesMap.putAll(getValorsPerFills(
            		entitatEntity.getId(),
            		config.getOrganCodi(),
            		prefix,
            		subKey,
            		valor,
            		config.isConfigurableOrgansDescendents(), isPassword ? false : mostrarLogs));
            if (mostrarLogs) {
                if (isPassword) {
                    log.info("[CFG] Propietat de tipus password. No es mostren els valors.");
                } else {
                    for (Map.Entry<String, String> entry : propertiesMap.entrySet()) {
                        log.info("[CFG] Organ: " + entry.getKey() + ", Valor: " + entry.getValue());
                    }
                }
            }
            propietatsPerOrgan.put(globalKey, propertiesMap);
        }
        propietatsPerEntitatOrgan.put(entitatCodi, propietatsPerOrgan);

    }

    private Map<String, String> getValorsPerFills(Long entitatId, String organCodi, String prefix, String sufix, String valor, boolean aplicaDescencents, boolean mostrarLogs) {
        if (mostrarLogs) {
            log.info("[CFG-Fill] Inicialitzant propietat per organ [Organ: " + organCodi + ", Prop: " + sufix + ", Valor: " + valor + ", Descendents: " + aplicaDescencents + "].");
        }
        Map<String, String> propertiesMap = new HashMap<>();
        OrganGestorEntity organGestor = organGestorRepository.findByEntitatIdAndCodi(entitatId, organCodi);

        if (aplicaDescencents) {
            for (OrganGestorEntity fill : organGestor.getFills()) {
                ConfigEntity config = configRepository.findByKey(prefix + fill.getCodi() + sufix);
                if (mostrarLogs && config != null) {
                    log.info("[CFG-Fill] Configuracio [key: " + config.getKey() + ", ConfigurableOrganActiu: " + config.isConfigurableOrganActiu() + ", ConfigurableOrgansDescendents: " + config.isConfigurableOrgansDescendents() +  "].");
                }
                if (config != null && config.isConfigurableOrganActiu()) {
                    propertiesMap.put(fill.getCodi(), getValue(config));
                    if (config.isConfigurableOrgansDescendents()) {
                        valor = getValue(config);
                        if (mostrarLogs) {
                            log.info("[CFG-Fill] Valor: " + valor);
                        }
                    }
                    propertiesMap.putAll(getValorsPerFills(entitatId, fill.getCodi(), prefix, sufix, valor, aplicaDescencents, mostrarLogs));
                } else {
                    propertiesMap.put(fill.getCodi(), valor);
                    propertiesMap.putAll(getValorsPerFills(entitatId, fill.getCodi(), prefix, sufix, valor, aplicaDescencents, mostrarLogs));
                }
            }
        }
        return propertiesMap;
    }

    private String getSubKey(ConfigEntity config) {
        String prefix = ConfigDto.prefix;

        if (config.isConfigurableOrganActiu()) {
            prefix += "." + config.getEntitatCodi() + "." + config.getOrganCodi();
        } else if (config.isConfigurableEntitatActiu()) {
            prefix += "." + config.getEntitatCodi();
        }

        String[] split = config.getKey().split(prefix);
        return split.length > 1 ? split[1] : null;
    }
    // ===============================================================================================================================================


    @Transactional(readOnly = true)
    public String getConfig(String keyGeneral, String valorDefecte) {
        String valor = getConfig(keyGeneral);
        return !StringUtils.isEmpty(valor) ? valor : valorDefecte;
    }

    @Transactional(readOnly = true)
    public String getConfig(String keyGeneral)  {
    	return getConfig(keyGeneral, getEntitatActualCodi(), getOrganActualCodi());
    }

    @Transactional(readOnly = true)
    public String getConfig(String keyGeneral, String entitatCodi, String organCodi)  {
		String value = null;
		ConfigEntity config = configRepository.findById(keyGeneral).orElse(null);
		if (config == null) {
            return getEnvironmentProperty(keyGeneral, null);
        }
        Map<String, Map<String, String>> propietatsPerOrgan = propietatsPerEntitatOrgan.get(entitatCodi);
        if (propietatsPerOrgan == null) {
            inicialitzaPropietatsPerOrgan(entitatCodi);
            propietatsPerOrgan = propietatsPerEntitatOrgan.get(entitatCodi);
        }
        // Propietats per òrgan
        if (config.isConfigurableOrganActiu() && !StringUtils.isEmpty(organCodi) && propietatsPerOrgan.containsKey(keyGeneral)) {
            Map<String, String> propietatPerOrgans = propietatsPerOrgan.get(keyGeneral);
            if (propietatPerOrgans != null && propietatPerOrgans.containsKey(organCodi)) {
                return propietatPerOrgans.get(organCodi);
            }
        }
        if (config.isConfigurableEntitatActiu() && !StringUtils.isEmpty(entitatCodi)) {
            // Propietat a nivell d'entitat
            String keyEntitat = getKeyEntitat(entitatCodi, keyGeneral);
            ConfigEntity configEntitatEntity = configRepository.findById(keyEntitat).orElse(null);
            if (configEntitatEntity != null) {
                value = getValue(configEntitatEntity);
            }
        }
        if (value == null) {
            // Propietat global
            value = getValue(config);
        }
		return value;
	}

    /**
     * Resol en bloc un conjunt de claus de configuració amb la MATEIXA semàntica que
     * {@link #getConfig(String)} (òrgan → entitat → general), però amb només 2 consultes batch a BD
     * ({@code findAllById}) en lloc d'un {@code findById} per clau. Pensat per a punts que necessiten
     * moltes propietats d'una sola vegada (p.ex. el securityInfo de React), per no fer una crida a BD
     * (i una presa de connexió del pool) per propietat.
     */
    @Transactional(readOnly = true)
    public Properties getConfigs(List<String> keys) {
        return getConfigs(keys, getEntitatActualCodi(), getOrganActualCodi());
    }

    @Transactional(readOnly = true)
    public Properties getConfigs(List<String> keys, String entitatCodi, String organCodi) {
        Properties properties = new Properties();
        if (keys == null || keys.isEmpty()) {
            return properties;
        }
        // 1a consulta: totes les configuracions generals demanades.
        Map<String, ConfigEntity> generals = new HashMap<>();
        for (ConfigEntity config : configRepository.findAllById(keys)) {
            generals.put(config.getKey(), config);
        }
        // Propietats per òrgan: mapa en memòria, inicialitzat de forma mandrosa i cachejat per entitat.
        Map<String, Map<String, String>> propietatsPerOrgan = null;
        if (!StringUtils.isEmpty(entitatCodi)) {
            propietatsPerOrgan = propietatsPerEntitatOrgan.get(entitatCodi);
            if (propietatsPerOrgan == null) {
                inicialitzaPropietatsPerOrgan(entitatCodi);
                propietatsPerOrgan = propietatsPerEntitatOrgan.get(entitatCodi);
            }
        }
        // 2a consulta: overrides a nivell d'entitat, només per a les claus configurables per entitat.
        Map<String, ConfigEntity> entitats = new HashMap<>();
        if (!StringUtils.isEmpty(entitatCodi)) {
            List<String> entitatKeys = new ArrayList<>();
            for (ConfigEntity config : generals.values()) {
                if (config.isConfigurableEntitatActiu()) {
                    entitatKeys.add(getKeyEntitat(entitatCodi, config.getKey()));
                }
            }
            if (!entitatKeys.isEmpty()) {
                for (ConfigEntity config : configRepository.findAllById(entitatKeys)) {
                    entitats.put(config.getKey(), config);
                }
            }
        }
        // Resolució per clau, idèntica a getConfig: òrgan (retorna encara que sigui null) → entitat → general.
        for (String keyGeneral : keys) {
            ConfigEntity config = generals.get(keyGeneral);
            if (config == null) {
                String env = getEnvironmentProperty(keyGeneral, null);
                if (env != null) {
                    properties.put(keyGeneral, env);
                }
                continue;
            }
            String value = null;
            boolean resoltPerOrgan = false;
            // Nivell òrgan (com a getConfig, si la clau té valor per l'òrgan atura la resolució, encara que sigui null).
            if (config.isConfigurableOrganActiu() && !StringUtils.isEmpty(organCodi)
                    && propietatsPerOrgan != null && propietatsPerOrgan.containsKey(keyGeneral)) {
                Map<String, String> perOrgans = propietatsPerOrgan.get(keyGeneral);
                if (perOrgans != null && perOrgans.containsKey(organCodi)) {
                    value = perOrgans.get(organCodi);
                    resoltPerOrgan = true;
                }
            }
            if (!resoltPerOrgan) {
                // Nivell entitat
                if (config.isConfigurableEntitatActiu() && !StringUtils.isEmpty(entitatCodi)) {
                    value = getValue(entitats.get(getKeyEntitat(entitatCodi, keyGeneral)));
                }
                // Nivell general
                if (value == null) {
                    value = getValue(config);
                }
            }
            if (value != null) {
                properties.put(keyGeneral, value);
            }
        }
        return properties;
    }

	public String getValueForOrgan(String entitatCodi, String organCodi, String keyGeneral) {

        Map<String, Map<String, String>> propietatsPerOrgan = propietatsPerEntitatOrgan.get(entitatCodi);
        if (propietatsPerOrgan == null) {
            inicialitzaPropietatsPerOrgan(entitatCodi);
        }
        return getOrganProperty(entitatCodi, organCodi, keyGeneral);

//        String keyOrgan = getKeyOrgan(entitatCodi, getOrganActualCodi(), keyGeneral);
//        ConfigEntity configOrganEntity = configRepository.findOne(keyOrgan);
//        if (configOrganEntity != null) {
//            return getValue(configOrganEntity);
//        } else {
//        	return null;
//        }
	}


    // Obtenir propietats per grup, sense tenir en compte entitat --> Actualment només s'utilitza per el plugin d'usuaris
    @Transactional(readOnly = true)
    public Properties getPropertiesByGroup(String codeGroup) {
        Properties properties = new Properties();
        ConfigGroupEntity configGroup = configGroupRepository.findById(codeGroup).orElse(null);
        fillGroupProperties(configGroup, properties);
        return properties;
    }

    private void fillGroupProperties(ConfigGroupEntity configGroup, Properties outProperties) {
        if (configGroup == null) {
            return;
        }
        for (ConfigEntity config : configGroup.getConfigs()) {
			String conf = getConfigGeneralIfConfigEntitatNull(config);
			if (conf != null) {
				outProperties.put(config.getKey(), conf);
			} else {
				log.debug("Propietat: " + config.getKey() + " es null");
			}
        }

        if (configGroup.getInnerConfigs() != null) {
            for (ConfigGroupEntity child : configGroup.getInnerConfigs()) {
                fillGroupProperties(child, outProperties);
            }
        }
    }

    public boolean getAsBoolean(String key) {
        return Boolean.parseBoolean(getConfig(key));
    }
    public int getAsInt(String key) {
        return Integer.valueOf(getConfig(key));
    }
    public int getAsInt(String key, int defecte) {
    	try {
    		return Integer.valueOf(getConfig(key));
    	} catch (Exception ex) {
    		return defecte;
    	}
    }
    public long getAsLong(String key) {
        return Long.valueOf(getConfig(key));
    }
    public float getAsFloat(String key) {
        return Float.valueOf(getConfig(key));
    }

    @Transactional(readOnly = true)
    public Properties getAllPropertiesEntitatOrGeneral(String entitatCodi) {

        Properties properties = new Properties();
        List<ConfigEntity> configsGeneral = configRepository.findByEntitatCodiIsNull();
        for (ConfigEntity configGeneral: configsGeneral) {
            String value = getValueEntitatOrGeneral(entitatCodi, configGeneral.getKey());
            if (value != null) {
                properties.put(configGeneral.getKey(), value);
			}

        }
        return properties;
    }

    @Transactional(readOnly = true)
    public Properties getAllPropertiesOrganOrEntitatOrGeneral(String entitatCodi, String organCodi) {

        Properties properties = new Properties();
        List<ConfigEntity> configsGeneral = configRepository.findByEntitatCodiIsNull();
        for (ConfigEntity configGeneral: configsGeneral) {
            String value = getValueOrganOrEntitatOrGeneral(entitatCodi, organCodi, configGeneral.getKey());
            if (value != null) {
                properties.put(configGeneral.getKey(), value);
			}
        }
        return properties;
    }

    @Transactional(readOnly = true)
    public Properties getGroupPropertiesEntitatOrGeneral(List<String> groupCodes, String entitatCodi) {
    	Properties properties = new Properties();
    	for (String groupCode : groupCodes) {
    		properties.putAll(getGroupPropertiesEntitatOrGeneral(groupCode, entitatCodi));
		}
        return properties;
    }

    @Transactional(readOnly = true)
    public Properties getGroupPropertiesGeneral(String groupCode) {
        Properties properties = new Properties();
        List<ConfigEntity> configsGeneral = configRepository.findByEntitatCodiIsNullAndGroupCode(groupCode);
        for (ConfigEntity configGeneral: configsGeneral) {
        	String propVal = null;
        	if (configGeneral.isJbossProperty() || configGeneral.getValue()==null) {
        		propVal = getConfig(configGeneral.getKey());//PropertiesHelper.getProperties().getProperty(configGeneral.getKey());
        	} else {
        		propVal = configGeneral.getValue();
        	}
        	if (propVal!=null) {
        		properties.put(configGeneral.getKey(), propVal);
        	}
        }
        return properties;
    }

    @Transactional(readOnly = true)
    public Properties getGroupPropertiesEntitatOrGeneral(String groupCode, String entitatCodi) {

        Properties properties = new Properties();
        List<ConfigEntity> configsGeneral = configRepository.findByEntitatCodiIsNullAndGroupCode(groupCode);
        for (ConfigEntity configGeneral: configsGeneral) {
            String value = getValueEntitatOrGeneral(entitatCodi, configGeneral.getKey());
            if (value != null) {
                properties.put(configGeneral.getKey(), value);
			}
        }
        return properties;
    }

    @Transactional(readOnly = true)
    public Properties getGroupPropertiesOrganOrEntitatOrGeneral(String groupCode, String entitatCodi, String organCodi) {

        Properties properties = new Properties();
        List<ConfigEntity> configsGeneral = configRepository.findByEntitatCodiIsNullAndGroupCode(groupCode);
        for (ConfigEntity configGeneral: configsGeneral) {
            String value = getValueOrganOrEntitatOrGeneral(entitatCodi, organCodi, configGeneral.getKey());
            if (value != null) {
                properties.put(configGeneral.getKey(), value);
			}
        }
        return properties;
    }

    @Transactional(readOnly = true)
    public String getEntitatActualCodi() {
        return entitat != null && entitat.get() != null ? entitat.get().getCodi() : null;
    }

    @Transactional(readOnly = true)
    public String getOrganActualCodi() {
        return organCodi != null ? organCodi.get() : null;
    }

    @Transactional(readOnly = true)
    public String getRolActual() {
        return rolActual != null ? rolActual.get() : null;
    }

    // Funcions sobre el rol actual (ThreadLocal). Deleguen a RolHelper, que conté la lògica sobre un rol (String).
    // Si el rol és un paràmetre d'un mètode, cal usar directament RolHelper.isXxx(rol).
    // ===============================================================================================================================================
    @Transactional(readOnly = true)
    public boolean isRolActualSuper() {
        return RolHelper.isSuper(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdmin() {
        return RolHelper.isAdminEntitat(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminLectura() {
        return RolHelper.isAdminLecturaEntitat(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminOrgan() {
        return RolHelper.isAdminOrgan(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualDisseny() {
        return RolHelper.isDisseny(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualRevisio() {
        return RolHelper.isRevisio(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualUsuari() {
        return RolHelper.isUsuari(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminOrAdminLectura() {
        return RolHelper.isAdminOrAdminLectura(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminOrAdminOrgan() {
        return RolHelper.isAdminOrAdminOrgan(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminOrAdminLecturaOrSuper() {
        return RolHelper.isAdminOrAdminLecturaOrSuper(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualAdminOrAdminLecturaOrAdminOrgan() {
        return RolHelper.isAdminOrAdminLecturaOrAdminOrgan(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualRevisioOrDisseny() {
        return RolHelper.isRevisioOrDisseny(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolActualTreballaAmbOrgan() {
        return RolHelper.isTreballaAmbOrgan(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolNotAdmin() {
        return RolHelper.isNotAdmin(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolNotAdminNiAdminLectura() {
        return RolHelper.isNotAdminNiAdminLectura(getRolActual());
    }

    @Transactional(readOnly = true)
    public boolean isRolNotAdminNiAdminOrgan() {
        return RolHelper.isNotAdminNiAdminOrgan(getRolActual());
    }

    @Transactional(readOnly = true)
    public String getValueEntitatOrGeneral(String entitatCodi, String keyGeneral) {
        String keyEntitat = getKeyEntitat(entitatCodi, keyGeneral);
        ConfigEntity configEntitat = configRepository.findById(keyEntitat).orElse(null);
        String value = getValue(configEntitat);
        if (StringUtils.isEmpty(value)) {
        	ConfigEntity configGeneral = configRepository.findById(keyGeneral).orElse(null);
        	value = getValue(configGeneral);
        }
		return value;
    }

    @Transactional(readOnly = true)
    public String getValueOrganOrEntitatOrGeneral(String entitatCodi, String organCodi, String keyGeneral) {

//        String keyOrgan = getKeyOrgan(entitatCodi, organCodi, keyGeneral);
//        ConfigEntity configOrgan = configRepository.findOne(keyOrgan);
//        String value = getValue(configOrgan);

        String value = getValueForOrgan(entitatCodi, organCodi, keyGeneral);
	    if (StringUtils.isEmpty(value)) {
	        String keyEntitat = getKeyEntitat(entitatCodi, keyGeneral);
	        ConfigEntity configEntitat = configRepository.findById(keyEntitat).orElse(null);
	        value = getValue(configEntitat);
	        if (StringUtils.isEmpty(value)) {
	        	ConfigEntity configGeneral = configRepository.findById(keyGeneral).orElse(null);
	        	value = getValue(configGeneral);
	        }
        }
        return value;
    }

    public String getKeyEntitat(String entitatCodi, String key) {

        if (StringUtils.isEmpty(entitatCodi) || StringUtils.isEmpty(key)) {
            String msg = "Codi entitat " + entitatCodi + " i/o key " + key + " no contenen valor";
            log.error(msg);
            throw new RuntimeException(msg);
        }
        String [] split = key.split(ConfigDto.prefix);
        if (split == null) {
            String msg = "Format no reconegut per la key: " + key;
            log.error(msg);
            throw new RuntimeException(msg);
        }
        return split.length < 2 ? split.length == 0 ? null : split[0] : (ConfigDto.prefix + "." + entitatCodi + split[1]);
    }

    public String getKeyOrgan(String entitatCodi, String organCodi, String key) {
    	if (Utils.isEmpty(organCodi)) {
			return null;
		}
        if (Utils.isEmpty(entitatCodi) || Utils.isEmpty(key)) {
            String msg = "Codi entitat " + entitatCodi + " i/o key " + key + " no contenen valor";
            log.error(msg);
            throw new RuntimeException(msg);
        }
        String [] split = key.split(ConfigDto.prefix);
        if (split == null) {
            String msg = "Format no reconegut per la key: " + key;
            log.error(msg);
            throw new RuntimeException(msg);
        }
        return split.length < 2 ? split.length == 0 ? null : split[0] : (ConfigDto.prefix + "." + entitatCodi + "." + organCodi + split[1]);
    }

    public void crearConfigPerEntitats(ConfigEntity config, List<EntitatEntity> entitats) {
        for (EntitatEntity entitat : entitats) {
            String key = getKeyEntitat(entitat.getCodi(), config.getKey());
            if (configRepository.findByKey(key) == null ) {
                ConfigEntity nova = new ConfigEntity();
                nova.crearConfigNova(key, entitat.getCodi(), null, config);
                configRepository.save(nova);
            }
        }
    }


    public void removeConfigPerEntitats(ConfigEntity config, List<EntitatEntity> entitats) {
        for (EntitatEntity entitat : entitats) {
            String key = getKeyEntitat(entitat.getCodi(), config.getKey());
            ConfigEntity configEntitat = configRepository.findByKey(key);
            if (config != null ) {
                configRepository.delete(configEntitat);
            }
        }
    }

    public String getEnvironmentProperty(String key, String defaultValue) {
        String value = springEnvironment.getProperty(key);
        return (value != null) ? value : defaultValue;
    }

    public List<String> syncFromJBossProperties() {
        log.info("Sincronitzant les propietats amb JBoss");
        Properties properties = getEnvironmentPropertiesAll(null);
        List<String> editedProperties = new ArrayList<>();
        List<String> propertiesList = new ArrayList<>(properties.stringPropertyNames());
        Collections.sort(propertiesList);
        for (String key: propertiesList) {
            String value = properties.getProperty(key);
            log.info(key + " : " + value);
            ConfigEntity configEntity = configRepository.findById(key).orElse(null);
            if (configEntity != null) {
                configEntity.update(value);
//                pluginHelper.reloadProperties(configEntity.getGroupCode());
                if (configEntity.getKey().endsWith(".class")){
                    pluginHelper.resetPlugins();
                }
                editedProperties.add(configEntity.getKey());
            }
        }
        return editedProperties;
    }

    public Properties getEnvironmentPropertiesAll(String prefix) {
        Properties properties = new Properties();
        if (springEnvironment instanceof ConfigurableEnvironment) {
            for (PropertySource<?> propertySource: ((ConfigurableEnvironment)springEnvironment).getPropertySources()) {
                if (propertySource instanceof EnumerablePropertySource) {
                    for (String key: ((EnumerablePropertySource<?>)propertySource).getPropertyNames()) {
                        if (prefix != null) {
                            if (key.startsWith(prefix)) properties.put(key, propertySource.getProperty(key));
                        } else {
                            properties.put(key, propertySource.getProperty(key));
                        }
                    }
                }
            }
        }
        return properties;
    }

    private String getValue(ConfigEntity configEntity) throws NotDefinedConfigException {
		if (configEntity != null) {
	        if (configEntity.isJbossProperty()) {
	            // Les propietats de Jboss es llegeixen del fitxer de properties i si no estan definides prenen el valor especificat per defecte a la base de dades.
	            return getEnvironmentProperty(configEntity.getKey(), configEntity.getValue());
	        } else {
	            return configEntity.getValue();
	        }
		} else {
			return null;
		}
    }

    private String getConfigGeneralIfConfigEntitatNull(ConfigEntity configEntity) throws NotDefinedConfigException {
		if (configEntity.getEntitatCodi() == null) {
			return getValue(configEntity);
		}
        String value = getValue(configEntity);
        if (value != null) {
            return value;
        }
        ConfigEntity conf = findGeneralConfigForEntitatConfig(configEntity);
        return conf != null ? getValue(conf) : null;
    }

    private ConfigEntity findGeneralConfigForEntitatConfig(ConfigEntity configEntity) throws NotDefinedConfigException {
		String generalKey = configEntity.getKey().replace(configEntity.getEntitatCodi() + ".", "");
		return configRepository.findById(generalKey).orElse(null);
    }

    public void crearConfigsEntitat(String codiEntitat) {
        List<ConfigEntity> configs = configRepository.findByEntitatCodiIsNullAndConfigurableIsTrue();
        ConfigDto dto = new ConfigDto();
        dto.setEntitatCodi(codiEntitat);
        ConfigEntity nova;
        List<ConfigEntity> confs = new ArrayList<>();
        for (ConfigEntity config : configs) {
            if (config.isConfigurable()) {
                dto.setKey(config.getKey());
                String key = dto.crearEntitatKey();
                nova = new ConfigEntity();
                nova.crearConfigNova(key, codiEntitat, null, config);
                confs.add(nova);
            }
        }
        configRepository.saveAll(confs);
    }

    public void deleteConfigEntitat(String codiEntitat) {
        configRepository.deleteByEntitatCodi(codiEntitat);
    }

    /**
     * Desa el valor d'una propietat general en una transacció pròpia. Per als valors que actualitza l'aplicació (p.ex.
     * el darrer element tractat pels processos en segon pla), que s'han de conservar encara que la transacció del
     * cridant falli.
     *
     * @throws IllegalStateException si la propietat no existeix.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateConfigNewTransaction(String key, String value) {
        ConfigEntity config = configRepository.findById(key)
                .orElseThrow(() -> new IllegalStateException("No existeix la propietat " + key));
        config.update(value);
    }

    /*
    @Slf4j
    public static class JBossPropertiesHelper extends Properties {

        private static final String APPSERV_PROPS_PATH = "es.caib.ripea.properties.path"; //in jboss is null

        private static JBossPropertiesHelper instance = null;

        private boolean llegirSystem = true;

        public static JBossPropertiesHelper getProperties() {
            return getProperties(null);
        }
        public static JBossPropertiesHelper getProperties(String path) {
            String propertiesPath = path;
            if (propertiesPath == null) {
                propertiesPath = System.getProperty(APPSERV_PROPS_PATH);
            }
            if (instance == null) {
                instance = new JBossPropertiesHelper();
                if (propertiesPath != null) {
                    instance.llegirSystem = false; //in jboss we don't enter here
                    log.info("Llegint les propietats de l'aplicació del path: " + propertiesPath);
                    try {
                        if (propertiesPath.startsWith("classpath:")) {
                            instance.load(
                                    JBossPropertiesHelper.class.getClassLoader().getResourceAsStream(
                                            propertiesPath.substring("classpath:".length())));
                        } else if (propertiesPath.startsWith("file://")) {
                            FileInputStream fis = new FileInputStream(
                                    propertiesPath.substring("file://".length()));
                            instance.load(fis);
                        } else {
                            FileInputStream fis = new FileInputStream(propertiesPath);
                            instance.load(fis);
                        }
                    } catch (Exception ex) {
                        log.error("No s'han pogut llegir els properties", ex);
                    }
                }
            }
            return instance;
        }

        public String getProperty(String key) {
            if (llegirSystem)
                return System.getProperty(key); //jboss
            else
                return super.getProperty(key); //tomcat
        }
        public String getProperty(String key, String defaultValue) {
            String val = getProperty(key);
            return (val == null) ? defaultValue : val;
        }

        public boolean isLlegirSystem() {
            return llegirSystem;
        }
        public void setLlegirSystem(boolean llegirSystem) {
            this.llegirSystem = llegirSystem;
        }


        public Properties findAll() {
            return findByPrefixProperties(null);
        }

        public Map<String, String> findByPrefix(String prefix) {
            Map<String, String> properties = new HashMap<String, String>();
            if (llegirSystem) {
                for (Object key: System.getProperties().keySet()) {
                    if (key instanceof String) {
                        String keystr = (String)key;
                        if (keystr.startsWith(prefix)) {
                            properties.put(
                                    keystr,
                                    System.getProperty(keystr));
                        }
                    }
                }
            } else {
                for (Object key: this.keySet()) {
                    if (key instanceof String) {
                        String keystr = (String)key;
                        if (keystr.startsWith(prefix)) {
                            properties.put(
                                    keystr,
                                    getProperty(keystr));
                        }
                    }
                }
            }
            return properties;
        }

        public Properties findByPrefixProperties(String prefix) {
            Properties properties = new Properties();
            if (llegirSystem) {
                for (Object key: System.getProperties().keySet()) {
                    if (key instanceof String) {
                        String keystr = (String)key;
                        if (prefix == null || keystr.startsWith(prefix)) {
                            properties.put(keystr, System.getProperty(keystr));
                        }
                    }
                }
            } else {
                for (Object key: this.keySet()) {
                    if (key instanceof String) {
                        String keystr = (String)key;
                        if (prefix == null || keystr.startsWith(prefix)) {
                            properties.put(keystr, getProperty(keystr));
                        }
                    }
                }
            }
            return properties;
        }
    }

    private static final Logger logger = LoggerFactory.getLogger(ConfigHelper.class);
    */

}
