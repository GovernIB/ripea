package es.caib.ripea.service.resourceservice;

import es.caib.pinbal.client.serveis.ServeiBasic;
import es.caib.ripea.persistence.entity.resourceentity.PinbalServeiResourceEntity;
import es.caib.ripea.persistence.repository.PinbalServeiRepository;
import es.caib.ripea.service.base.service.BaseMutableResourceService;
import es.caib.ripea.service.helper.MessageHelper;
import es.caib.ripea.service.helper.PinbalHelper;
import es.caib.ripea.service.helper.PinbalServeiUtils;
import es.caib.ripea.service.intf.base.exception.AnswerRequiredException;
import es.caib.ripea.service.intf.base.exception.ResourceNotCreatedException;
import es.caib.ripea.service.intf.base.model.FieldOption;
import es.caib.ripea.service.intf.dto.PinbalServeiDocPermesEnumDto;
import es.caib.ripea.service.intf.model.PinbalServeiResource;
import es.caib.ripea.service.intf.resourceservice.PinbalServeiResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manteniment dels serveis de PINBAL (superadmin).
 *
 * L'alta d'un servei es fa triant-lo entre els serveis actius de PINBAL que encara no estan donats d'alta a RIPEA
 * (API v2 de recobriment, getServeis). En triar-lo s'emplenen el codi, el nom, els documents permesos i l'actiu amb
 * les dades de PINBAL.
 *
 * Els serveis no estan lligats a cap entitat ni òrgan: es poden fer servir en els tipus de document de qualsevol
 * procediment. L'entitat (el CIF) amb què es consulta PINBAL la decideixen el tipus de document i l'òrgan de
 * l'expedient en fer la petició.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PinbalServeiResourceServiceImpl extends BaseMutableResourceService<PinbalServeiResource, Long, PinbalServeiResourceEntity> implements PinbalServeiResourceService {

    private final PinbalHelper pinbalHelper;
    private final MessageHelper messageHelper;
    private final PinbalServeiRepository pinbalServeiRepository;

    /** Valor de l'opció que el desplegable de serveis mostra quan la consulta a PINBAL falla. */
    private static final String VALOR_ERROR = "";

    @PostConstruct
    public void init() {
        register(PinbalServeiResource.Fields.serveiPinbal, new ServeiPinbalOptionsProvider());
        register(PinbalServeiResource.Fields.serveiPinbal, new ServeiPinbalOnChangeLogicProcessor());
    }

    private void updatePinbalServeiDocPermes(PinbalServeiResourceEntity entity, List<PinbalServeiDocPermesEnumDto> permes) {
        if (permes != null) {
            entity.setPinbalServeiDocPermesDni(permes.contains(PinbalServeiDocPermesEnumDto.DNI));
            entity.setPinbalServeiDocPermesNif(permes.contains(PinbalServeiDocPermesEnumDto.NIF));
            entity.setPinbalServeiDocPermesCif(permes.contains(PinbalServeiDocPermesEnumDto.CIF));
            entity.setPinbalServeiDocPermesNie(permes.contains(PinbalServeiDocPermesEnumDto.NIE));
            entity.setPinbalServeiDocPermesPas(permes.contains(PinbalServeiDocPermesEnumDto.PASSAPORT));
        }
    }

    @Override
    protected void beforeCreateSave(PinbalServeiResourceEntity entity, PinbalServeiResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) {
        // La columna CODI no té restricció d'unicitat i hi ha consultes que esperen un sol servei per codi.
        if (resource.getCodi() != null && pinbalServeiRepository.existsByCodiIgnoreCase(resource.getCodi())) {
            throw new ResourceNotCreatedException(
                    getResourceClass(),
                    messageHelper.getMessage("pinbal.servei.alta.duplicat", new Object[] { resource.getCodi() }));
        }
        this.updatePinbalServeiDocPermes(entity, resource.getPinbalServeiDocPermesEnum());
    }

    @Override
    protected void beforeUpdateSave(PinbalServeiResourceEntity entity, PinbalServeiResource resource, Map<String, AnswerRequiredException.AnswerValue> answers) {
        this.updatePinbalServeiDocPermes(entity, resource.getPinbalServeiDocPermesEnum());
    }

    @Override
    protected void afterConversion(PinbalServeiResourceEntity entity, PinbalServeiResource resource) {
        if (resource.isPinbalServeiDocPermesDni())
            resource.getPinbalServeiDocPermesEnum().add(PinbalServeiDocPermesEnumDto.DNI);
        if (resource.isPinbalServeiDocPermesNif())
            resource.getPinbalServeiDocPermesEnum().add(PinbalServeiDocPermesEnumDto.NIF);
        if (resource.isPinbalServeiDocPermesCif())
            resource.getPinbalServeiDocPermesEnum().add(PinbalServeiDocPermesEnumDto.CIF);
        if (resource.isPinbalServeiDocPermesNie())
            resource.getPinbalServeiDocPermesEnum().add(PinbalServeiDocPermesEnumDto.NIE);
        if (resource.isPinbalServeiDocPermesPas())
            resource.getPinbalServeiDocPermesEnum().add(PinbalServeiDocPermesEnumDto.PASSAPORT);
    }

    /**
     * Serveis actius de PINBAL que encara no estan donats d'alta a RIPEA. Els serveis no depenen de cap entitat: es
     * consulten tots (getServeis) i el permís de l'usuari de RIPEA només s'indica a l'opció del desplegable.
     */
    private List<ServeiBasic> getServeisNous() {
        return PinbalServeiUtils.filtrarServeisNous(
                pinbalHelper.getServeis(),
                pinbalServeiRepository.findAllCodis());
    }

    /** Missatge per a l'usuari quan falla la consulta dels serveis de PINBAL. */
    private String getMissatgeError(Exception ex) {
        return messageHelper.getMessage("pinbal.servei.alta.error.serveis", new Object[] { ex.getMessage() });
    }

    private static void buidarDadesServei(PinbalServeiResource target) {
        target.setCodi(null);
        target.setNom(null);
        target.setPinbalServeiDocPermesEnum(new ArrayList<>());
        target.setActiu(false);
    }

    /**
     * Serveis de PINBAL que es poden donar d'alta. Si la consulta a PINBAL falla, es torna una sola opció amb el
     * missatge d'error i el valor buit (el front la mostra deshabilitada): el desplegable de base-react no mostra els
     * errors de càrrega de les opcions i una llista buida es confondria amb "cap servei nou". El valor és "" i no
     * null perquè el controlador genera un enllaç per a cada opció amb el seu valor.
     */
    private class ServeiPinbalOptionsProvider implements FieldOptionsProvider {
        @Override
        public List<FieldOption> getOptions(String fieldName, Map<String, String[]> requestParameterMap) {
            List<ServeiBasic> serveisNous;
            try {
            	boolean error = false;
            	if (!error) {
            		serveisNous = getServeisNous();
            	} else {
            		throw new Exception("Hola");
            	}
            } catch (Exception ex) {
                log.error("No s'han pogut consultar els serveis de PINBAL per al desplegable de l'alta", ex);
                return List.of(new FieldOption(VALOR_ERROR, getMissatgeError(ex)));
            }
            String sufixAmbPermis = " " + messageHelper.getMessage("pinbal.servei.alta.opcio.amb.permis");
            return serveisNous.stream()
                    .map(s -> new FieldOption(
                            s.getCodi(),
                            s.getCodi() + " - " + s.getDescripcio() + (Boolean.TRUE.equals(s.getPermis()) ? sufixAmbPermis : "")))
                    .collect(Collectors.toList());
        }
    }

    /** En triar el servei s'emplenen el codi, el nom, els documents permesos i l'actiu amb les dades de PINBAL. */
    private class ServeiPinbalOnChangeLogicProcessor implements OnChangeLogicProcessor<PinbalServeiResource> {
        @Override
        public void onChange(Serializable id, PinbalServeiResource previous, String fieldName, Object fieldValue, Map<String, AnswerRequiredException.AnswerValue> answers, String[] previousFieldNames, PinbalServeiResource target) {
            buidarDadesServei(target);
            target.setAvisPinbal(null);
            // El valor buit és el de l'opció d'error del desplegable: no és cap servei.
            if (fieldValue == null || VALOR_ERROR.equals(fieldValue.toString())) {
                return;
            }
            String serveiCodi = fieldValue.toString();
            try {
                ServeiBasic servei = getServeisNous().stream()
                        .filter(s -> serveiCodi.equals(s.getCodi()))
                        .findFirst()
                        .orElse(null);
                if (servei == null) {
                    // S'ha desactivat a PINBAL o algú l'ha donat d'alta a RIPEA des que s'ha carregat el desplegable.
                    target.setAvisPinbal(messageHelper.getMessage("pinbal.servei.alta.servei.no.disponible", new Object[] { serveiCodi }));
                    return;
                }
                target.setCodi(servei.getCodi());
                target.setNom(PinbalServeiUtils.retallarNom(servei.getDescripcio()));
                target.setPinbalServeiDocPermesEnum(PinbalServeiUtils.toDocsPermesos(servei.getDocumentsTipusPermesos()));
                target.setActiu(Boolean.TRUE.equals(servei.getActiu()));
            } catch (Exception ex) {
                log.error("No s'han pogut consultar els serveis de PINBAL en triar el servei " + serveiCodi, ex);
                target.setAvisPinbal(getMissatgeError(ex));
            }
        }
    }

}
