package es.caib.ripea.service.helper;

import es.caib.ripea.persistence.repository.DocumentEnviamentInteressatRepository;
import es.caib.ripea.persistence.repository.DocumentNotificacioRepository;
import es.caib.ripea.persistence.repository.InteressatRepository;
import es.caib.ripea.persistence.entity.*;
import es.caib.ripea.service.firma.DocumentFirmaServidorFirma;
import es.caib.ripea.service.intf.dto.*;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.service.DadesExternesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DocumentNotificacioHelper {
	
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private DocumentNotificacioRepository documentNotificacioRepository;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private ContingutLogHelper contingutLogHelper;
	@Autowired private DocumentEnviamentInteressatRepository documentEnviamentInteressatRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private DadesExternesService dadesExternesService;
	@Autowired private DocumentHelper documentHelper;
	@Autowired private DocumentNotificacioInteressatHelper documentNotificacioInteressatHelper;
	@Autowired private InteressatRepository interessatRepository;
	@Autowired private DocumentFirmaServidorFirma documentFirmaServidorFirma;

	public boolean checkIfAnyInteressatIsAdministracio(List<Long> interessatsIds) {
		boolean isAnyAdministracio = false;
		if (interessatsIds != null) {
			for (Long id : interessatsIds) {
				InteressatEntity inter = interessatRepository.getReferenceById(id);
				if (inter instanceof InteressatAdministracioEntity) {
					isAnyAdministracio = true;
					break;
				}
			}
		}
		return isAnyAdministracio;
	}
	
	public Map<String, String> notificacioCreate(
			Long entitatId,
			Long documentId,
			DocumentNotificacioDto notificacioDto) {
		
		DocumentEntity documentEntity = documentHelper.comprovarDocumentDinsExpedientAccessible(
				entitatId,
				documentId,
				false,
				true);

		ExpedientEntity expedientEntity = validateExpedientPerNotificacio(documentEntity,
				  notificacioDto.getTipus());
		documentHelper.comprovarMidaMaximaNotificacio(
				documentEntity.getNom(),
				documentHelper.getMidaFitxer(documentEntity));

		if (!documentEntity.isArxiuEstatDefinitiu() && documentEntity.getDocumentTipus() != DocumentTipusEnumDto.VIRTUAL && !documentEntity.getFitxerContentType().equals("application/zip")) {
			documentHelper.actualitzarEstatADefinititu(documentEntity.getId());
		}

		Map<String, String> notificacionsWithError = new HashMap<>();
		for (Long interessatId : notificacioDto.getInteressatsIds()) {
			documentNotificacioInteressatHelper.crearEnviarNotificacioInteressat(
					notificacionsWithError,
					notificacioDto, 
					expedientEntity, 
					documentEntity, 
					interessatId);
		}		
		
		if (documentEntity.getFitxerContentType().equals("application/zip")) {
			documentFirmaServidorFirma.removeFirmesInvalidesAndFirmaServidor(documentEntity.getId(), "Firma de document zip generat per notificar múltiples documents", null);
		}

		return notificacionsWithError;
	}
	
	public DocumentNotificacioDto update (DocumentNotificacioDto notificacio, DocumentEntity document) {
		ExpedientEntity expedient = document.getExpedient();
		if (expedient == null) {
			throw new ValidationException(
					document.getId(),
					DocumentEntity.class,
					"El document no te cap expedient associat (documentId=" + document.getId() + ")");
		}
		DocumentNotificacioEntity documentNotificacioEntity = entityComprovarHelper.comprovarNotificacio(
				expedient,
				null,
				notificacio.getId());
		if (!DocumentNotificacioTipusEnumDto.MANUAL.equals(documentNotificacioEntity.getTipus())) {
			throw new ValidationException(
					notificacio.getId(),
					DocumentNotificacioEntity.class,
					"No es pot modificar una notificació amb el tipus " + documentNotificacioEntity.getTipus());
		}
		DocumentNotificacioDto documentNotificacioDto = conversioTipusHelper.convertir(documentNotificacioEntity, DocumentNotificacioDto.class);
		
		List<InteressatEntity> interessats = validateInteressatsPerNotificacio(
				documentNotificacioDto,
				expedient);
		
		DocumentNotificacioEstatEnumDto estat = documentNotificacioEntity.getNotificacioEstat();
		documentNotificacioEntity.update(
				estat,
				notificacio.getAssumpte(),
				notificacio.getObservacions());
		
		for (InteressatEntity interessatEntity : interessats) {
			DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity = DocumentEnviamentInteressatEntity.getBuilder(interessatEntity, documentNotificacioEntity).build();
			documentEnviamentInteressatRepository.save(documentEnviamentInteressatEntity);
		}
		
		
		DocumentNotificacioDto dto = conversioTipusHelper.convertir(
				documentNotificacioEntity,
				DocumentNotificacioDto.class);
		logAll(documentNotificacioEntity, LogTipusEnumDto.MODIFICACIO, dto.getDestinatariAmbDocument());
		return dto;
	}
	
	public DocumentNotificacioDto delete(Long notificacioId, DocumentEntity document) {
		ExpedientEntity expedient = document.getExpedient();
		if (expedient == null) {
			throw new ValidationException(
					document.getId(),
					DocumentEntity.class,
					"El document no te cap expedient associat (documentId=" + document.getId() + ")");
		}
		DocumentNotificacioEntity notificacio = entityComprovarHelper.comprovarNotificacio(
				expedient,
				null,
				notificacioId);
		if (!DocumentNotificacioTipusEnumDto.MANUAL.equals(notificacio.getTipus())) {
			throw new ValidationException(
					notificacioId,
					DocumentNotificacioEntity.class,
					"No es pot esborrar una notificació que no te el tipus " + DocumentNotificacioTipusEnumDto.MANUAL);
		}
		documentNotificacioRepository.delete(notificacio);
		DocumentNotificacioDto dto = conversioTipusHelper.convertir(
				notificacio,
				DocumentNotificacioDto.class);
		logAll(notificacio, LogTipusEnumDto.MODIFICACIO, dto.getDestinatariAmbDocument());
		return dto;
	}
		
	public DocumentEnviamentInteressatEntity findDocumentEnviamentInteressatById(Long id) {
		return documentEnviamentInteressatRepository.getReferenceById(id);
	}
	
	public DocumentNotificacioDto findAmbId(
			Long entitatId,
			ExpedientEntity expedient,
			Long notificacioId) {
		
		DocumentNotificacioEntity documentNotificacioEntity = entityComprovarHelper.comprovarNotificacio(
				expedient,
				null,
				notificacioId);
		
		DocumentNotificacioDto documentNotificacioDto = conversioTipusHelper.convertir(
				documentNotificacioEntity,
				DocumentNotificacioDto.class);
		
		for (DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity : documentNotificacioEntity.getDocumentEnviamentInteressats()) {
			documentNotificacioDto.getInteressats().add(
					conversioTipusHelper.convertir(
							documentEnviamentInteressatEntity.getInteressat(), 
							InteressatDto.class));
		}

		for (DocumentEnviamentInteressatDto documentEnviamentInteressat: documentNotificacioDto.getDocumentEnviamentInteressats()) {
			String provinciaCodi = documentEnviamentInteressat.getInteressat().getProvincia();
			
			for (PaisDto paisDto : dadesExternesService.findPaisos()) {
				if (paisDto.getCodi().equals(documentEnviamentInteressat.getInteressat().getPais())) {
					documentEnviamentInteressat.getInteressat().setPaisNom(paisDto.getNom());
				}
			}
			if (provinciaCodi != null) {
				for (ProvinciaDto provinciaDto : dadesExternesService.findProvincies()) {
					if (provinciaDto.getCodi().equals(provinciaCodi)) {
						documentEnviamentInteressat.getInteressat().setProvinciaNom(provinciaDto.getNom());
					}
				}
				String municipiCodi = documentEnviamentInteressat.getInteressat().getMunicipi();
				if (municipiCodi != null) {
					for (MunicipiDto municipiDto : dadesExternesService.findMunicipisPerProvincia(provinciaCodi)) {
						if (municipiDto.getCodi().equals(municipiCodi)) {
							documentEnviamentInteressat.getInteressat().setMunicipiNom(municipiDto.getNom());
						}
					}
				}
			}
		}
		
		return documentNotificacioDto;
		
	}
	
	public void actualitzarEstat(Long documentEnviamentId) {
		DocumentNotificacioEntity documentNotificacio = documentNotificacioRepository.findById(documentEnviamentId).get();
		for (DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity : documentNotificacio.getDocumentEnviamentInteressats()) {
			actualitzarEstat(documentEnviamentInteressatEntity);
		}
	}
	
	public void actualitzarEstat(DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity) {
		pluginHelper.notificacioConsultarIActualitzarEstat(documentEnviamentInteressatEntity);
	}
		
	public byte[] getCertificacio(Long documentEnviamentInteressatId) {
		return pluginHelper.notificacioConsultarIDescarregarCertificacio(documentEnviamentInteressatId);
	}
	
	private void logAll(DocumentNotificacioEntity notificacioEntity, LogTipusEnumDto tipusLog, String param1) {
		logAll(notificacioEntity, tipusLog, param1, notificacioEntity.getAssumpte());
	}
	
	private void logAll(DocumentNotificacioEntity notificacioEntity, LogTipusEnumDto tipusLog, String param1, String param2) {
		contingutLogHelper.log(
				notificacioEntity.getDocument(),
				LogTipusEnumDto.MODIFICACIO,
				notificacioEntity,
				LogObjecteTipusEnumDto.NOTIFICACIO,
				tipusLog,
				param1,
				param2,
				false,
				false);	
		contingutLogHelper.log(
				notificacioEntity.getDocument().getExpedient(),
				LogTipusEnumDto.MODIFICACIO,
				notificacioEntity,
				LogObjecteTipusEnumDto.NOTIFICACIO,
				tipusLog,
				param1,
				param2,
				false,
				false);

	}
	
	private ExpedientEntity validateExpedientPerNotificacio(DocumentEntity document, DocumentNotificacioTipusEnumDto notificacioTipus) {
		//Document a partir de concatenació (docs firmats/custodiats) i document custodiat
		if (!document.getDocumentTipus().equals(DocumentTipusEnumDto.VIRTUAL) && !document.isArxiuEstatDefinitiu() && !document.getFitxerContentType().equals("application/zip")) {
			throw new ValidationException(
					document.getId(),
					DocumentEntity.class,
					"El document no està custodiat");
		}
		ExpedientEntity expedient = HibernateHelper.deproxy(document.getExpedient());
		if (expedient == null) {
			throw new ValidationException(
					document.getId(),
					DocumentEntity.class,
					"El document no te cap expedient associat (documentId=" + document.getId() + ")");
		}

		return expedient;
	}
	
	private List<InteressatEntity> validateInteressatsPerNotificacio(DocumentNotificacioDto notificacio, ExpedientEntity expedient) {
		
		List<InteressatEntity> interessats = new ArrayList<>();
		for (Long interessatId : notificacio.getInteressatsIds()) {
			
			InteressatEntity interessat = entityComprovarHelper.comprovarInteressat(
					expedient,
					interessatId);
			if (interessat == null) {
				throw new ValidationException(
						interessatId,
						InteressatEntity.class,
						"L'interessat no existeix o no pertany a l'expedient(" +
						"expedientId=" + expedient.getId() + ", " +
						"interessatId=" + interessatId + ")");
			}
			if (	!DocumentNotificacioTipusEnumDto.MANUAL.equals(notificacio.getTipus()) &&
					!interessat.isNotificacioAutoritzat()) {
				throw new ValidationException(
						interessatId,
						InteressatEntity.class,
						"L'interessat no ha donat el consentiment per a les notificacions electròniques (" +
						"expedientId=" + expedient.getId() + ", " +
						"interessatId=" + interessatId + ")");
			}	
			interessats.add(interessat);		
		}
		return interessats;
	}
	
}
