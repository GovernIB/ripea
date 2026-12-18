package es.caib.ripea.service.helper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.sun.jersey.core.util.Base64;

import es.caib.plugins.arxiu.api.ConsultaResultat;
import es.caib.plugins.arxiu.api.ContingutArxiu;
import es.caib.plugins.arxiu.api.Document;
import es.caib.plugins.arxiu.api.DocumentContingut;
import es.caib.plugins.arxiu.api.DocumentEstat;
import es.caib.plugins.arxiu.api.Firma;
import es.caib.plugins.arxiu.api.FirmaTipus;
import es.caib.plugins.arxiu.caib.ArxiuPluginCaib;
import es.caib.ripea.persistence.entity.CarpetaEntity;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.DocumentPublicacioEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientEstatEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.NodeEntity;
import es.caib.ripea.persistence.repository.DocumentPublicacioRepository;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.MetaDocumentRepository;
import es.caib.ripea.service.firma.DocumentFirmaAppletHelper;
import es.caib.ripea.service.firma.DocumentFirmaAppletHelper.ObjecteFirmaApplet;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArbreJsonDto;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaPerfilEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaTipusEnumDto;
import es.caib.ripea.service.intf.dto.ContingutTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.DocumentEnviamentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentFirmaTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNtiEstadoElaboracionEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNtiTipoFirmaEnumDto;
import es.caib.ripea.service.intf.dto.DocumentOrigenEnumDto;
import es.caib.ripea.service.intf.dto.DocumentPublicacioDto;
import es.caib.ripea.service.intf.dto.DocumentTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentTipusFirmaEnumDto;
import es.caib.ripea.service.intf.dto.ExpedientDto;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.MetaNodeDto;
import es.caib.ripea.service.intf.dto.PaginaDto;
import es.caib.ripea.service.intf.dto.ImportacioRegistreParamsDto;
import es.caib.ripea.service.intf.dto.LogObjecteTipusEnumDto;
import es.caib.ripea.service.intf.dto.LogTipusEnumDto;
import es.caib.ripea.service.intf.dto.MultiplicitatEnumDto;
import es.caib.ripea.service.intf.dto.NtiOrigenEnumDto;
import es.caib.ripea.service.intf.dto.PermissionEnumDto;
import es.caib.ripea.service.intf.dto.ProgresImportacioSgdDto;
import es.caib.ripea.service.intf.dto.ProgresProcessamentZipDto;
import es.caib.ripea.service.intf.dto.SignatureInfoDto;
import es.caib.ripea.service.intf.dto.TipusImportEnumDto;
import es.caib.ripea.service.intf.exception.ArxiuJaGuardatException;
import es.caib.ripea.service.intf.exception.ContingutNotUniqueException;
import es.caib.ripea.service.intf.exception.DocumentAlreadyImportedException;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.ValidacioFirmaException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.utils.Utils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Component
public class DocumentHelper {

	@Autowired private DocumentRepository documentRepository;
	@Autowired private ContingutHelper contingutHelper;
	@Autowired private ContingutLogHelper contingutLogHelper;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private ExpedientHelper expedientHelper;
	@Autowired private OrganGestorHelper organGestorHelper;
	@Autowired private DocumentFirmaAppletHelper firmaAppletHelper;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private CarpetaHelper carpetaHelper;
	@Autowired private DocumentPublicacioRepository documentPublicacioRepository;
	@Autowired private MessageHelper messageHelper;
	@Autowired private MetaDocumentRepository metaDocumentRepository;
	@Autowired private MetaDocumentHelper metaDocumentHelper;
	
	public DocumentDto crearDocument(
			Long entitatId,
			DocumentDto document,
			ContingutEntity pare,
			boolean comprovarMetaExpedient,
			boolean returnDetail,
			boolean comprovarMetaDocument) {
		return crearDocument(
				entitatId,
				document,
				pare,
				comprovarMetaExpedient,
				returnDetail,
				comprovarMetaDocument,
				null);
	}

	/**
	 * @param documentSubstituitId document actiu que el nou substitueix i que el cridador enviarà a la paperera
	 *                             just després de crear-lo: no compta per a la validació de multiplicitat.
	 *                             Si és null, es valida la multiplicitat amb tots els documents actius.
	 */
	public DocumentDto crearDocument(
			Long entitatId,
			DocumentDto document,
			ContingutEntity pare,
			boolean comprovarMetaExpedient,
			boolean returnDetail,
			boolean comprovarMetaDocument,
			Long documentSubstituitId) {

		ExpedientEntity expedient = pare.getExpedientPare();
		
		EntitatEntity entitat = entitatId != null ? entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false) : null;
		if (entitat!=null && contingutHelper.checkUniqueContraint(document.getNom(), pare, entitat, ContingutTipusEnumDto.DOCUMENT)>0) {
			throw new ContingutNotUniqueException();
		}
		
		if (cacheHelper.mostrarLogsCreacioContingut())
			logger.info("[DOC] Creant nou document (" +
					"expedient=" + expedient.getNom() + "(" + expedient.getId() + "), " +
					"metaExpedient=" + expedient.getMetaExpedient().getNom() + "(" + expedient.getMetaExpedient().getId() + "))");
		
		MetaDocumentEntity metaDocument = null;
		
		if (comprovarMetaDocument) {
		    if (document.getMetaNode() == null) {
		        throw new ValidationException(
		                "<creacio>",
		                ExpedientEntity.class,
		                "No es pot crear un document sense un meta-document associat");
		    }

		    metaDocument = entityComprovarHelper.comprovarMetaDocument(
		            pare.getEntitat(),
		            expedient.getMetaExpedient(),
		            document.getMetaNode().getId(),
		            true,
		            comprovarMetaExpedient);
		}
		
		//Casos en que han adjuntat document original i document firmat, pero el firmat ja conté el original (firmes attached)
		if (document.getFitxerContingut()!=null && 
			document.getFirmaContingut()!=null && 
			document.getFirmaContingut().length>document.getFitxerContingut().length) {
			//Han adjuntat un XML, i el Xsig del arxiu firmat ja conté tot el contingut del XML original mes la firma
			boolean isXsig = document.getFirmaNom().endsWith(".xsig");
			boolean isCsig = document.getFirmaNom().endsWith(".csig");
			if (isXsig || isCsig) {
				throw new ValidacioFirmaException("validacio.firma.contingut.exception");
				/*document.copiaDadesFirmaAFitxer();
				if (isXsig) {
					//Los archivos con extensión .XSIG son archivos de firma digital en formato XAdES (XML Advanced Electronic Signatures). 
					//El content-type correspondiente para estos archivos es generalmente application/xml
					//https://fileinfobase.com/es/extension/xsighttps://amazingalgorithms.com/file-extensions/xsig/.
					document.setFitxerContentType("application/xml");
				}*/
			}
		} else if (document.getFitxerNom()!=null && document.getFitxerNom().endsWith(".xsig")) {
			//Corregim el content type assignat per el MultipartFormData, de application/octet-stream --> application/xml
			//Igualant així com ens arriben els arxius XSIG de distribució
			document.setFitxerContentType("application/xml");
		}
		
		DocumentDto dto =  new DocumentDto();

		contingutHelper.comprovarNomValid(
				pare,
				document.getNom(),
				null,
				DocumentEntity.class);
		List<DocumentEntity> documents = documentRepository.findByExpedientAndMetaNodeAndEsborrat(
				expedient,
				metaDocument,
				0);
		long documentsExistents = documents.stream()
				.filter(d -> documentSubstituitId == null || !documentSubstituitId.equals(d.getId()))
				.count();
		if (metaDocument != null && documentsExistents > 0 && (metaDocument.getMultiplicitat().equals(MultiplicitatEnumDto.M_1) || metaDocument.getMultiplicitat().equals(MultiplicitatEnumDto.M_0_1))) {
			throw new ValidationException(
					"<creacio>",
					ExpedientEntity.class,
					"La multiplicitat del meta-document no permet crear nous documents a dins l'expedient (" +
					"metaExpedientId=" + expedient.getMetaExpedient().getId() + ", " +
					"metaDocumentId=" + metaDocument.getId() + ", " +
					"metaDocumentMultiplicitat=" + metaDocument.getMultiplicitat() + ", " +
					"expedientId=" + expedient.getId() + ")");
		}
		
		DocumentFirmaTipusEnumDto documentFirmaTipus = Utils.getDocumentFirmaTipus(document.isAmbFirma(), document.isFirmaSeparada());
		
		DocumentEntity entity = crearDocumentDB(
				document.getDocumentTipus(),
				document.getNom(),
				document.getDescripcio(),
				new Date(),
				document.getData(), //data captura
				expedient.getNtiOrgano(),
				document.getNtiOrigen(),
				document.getNtiEstadoElaboracion(),
				metaDocument != null ? metaDocument.getNtiTipoDocumental() : document.getNtiTipoDocumental(),
				metaDocument,
				pare,
				pare.getEntitat(),
				expedient,
				document.getUbicacio(),
				document.getNtiIdDocumentoOrigen(),
				document.getPinbalIdpeticion(), 
				documentFirmaTipus, 
				expedient.getEstatAdditional());
		
		entity.setIdioma(document.getIdioma());
		entity.setResolucion(document.getResolucion());
		
		if (entity.isFirmat() && document.isFirmaParcial()) {
			entity.setEstat(DocumentEstatEnumDto.FIRMA_PARCIAL);
		}
		
		FitxerDto fitxer = new FitxerDto(
				document.getFitxerNom(),
				document.getFitxerContentType(),
				document.getFitxerContingut());

		actualitzarFitxerDB(entity, fitxer);
		
		if (document.isScanned()) {
			contingutLogHelper.log(
					entity,
					LogTipusEnumDto.ESCANEIG,
					entity.getNom(),
					null,
					true,
					true);
		}
		
		contingutLogHelper.logCreacio(
				entity,
				true,
				true);
		
		String gestioDocumentalAdjuntId = document.getGesDocAdjuntId();
		if (document.getFitxerContingut() != null) {
			gestioDocumentalAdjuntId = pluginHelper.gestioDocumentalCreate(
					PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS,
					new ByteArrayInputStream(document.getFitxerContingut()));
			entity.setGesDocAdjuntId(gestioDocumentalAdjuntId);
		} else {
			throw new ValidationException("No es pot crear el document sense especificar el contingut");
		}
		
		String gestioDocumentalAdjuntFirmaId = document.getGesDocAdjuntFirmaId();
		if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
			if (document.getFirmaContingut() != null) {
				gestioDocumentalAdjuntFirmaId = pluginHelper.gestioDocumentalCreate(
						PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS,
						new ByteArrayInputStream(document.getFirmaContingut()));
				entity.setGesDocAdjuntFirmaId(gestioDocumentalAdjuntFirmaId);
			} else {
				throw new ValidationException("No es pot crear el document amb firma separada sense especificar el contingut d'aquesta firma");
			}
		}
		
		ArxiuEstatEnumDto arxiuEstat = getArxiuEstat(documentFirmaTipus, null, document.isFirmaParcial());
		
		try {
			if (entity.getExpedient().getArxiuUuid() != null && expedient.getTancatData()==null) {
				
				List<ArxiuFirmaDto> firmes = null;
				if (isDocumentFromPinbal(entity)) {
					
					ArxiuFirmaDto firma = getArxiuFirmaPades(fitxer.getNom(), fitxer.getContingut());
					firmes = Arrays.asList(firma);
					
				} else if (document.isAmbFirma()) {
					try {
						firmes = validaFirmaDocument(
								entity, 
								fitxer,
								document.getFirmaContingut(), 
								false, 
								true);
					} catch (Exception e) {
						throw new ValidacioFirmaException(e.getMessage());
					}
				}

				if (arxiuEstat == ArxiuEstatEnumDto.ESBORRANY && documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
					pluginHelper.arxiuPropagarFirmaSeparada(
							entity,
							firmes.get(0).getFitxer());
				}
				
				contingutHelper.arxiuPropagarModificacio(
						entity,
						fitxer,
						(arxiuEstat == ArxiuEstatEnumDto.ESBORRANY && !entity.isFirmaParcial()) ? DocumentFirmaTipusEnumDto.SENSE_FIRMA : documentFirmaTipus,
						firmes,
						arxiuEstat);
				
				if (gestioDocumentalAdjuntId != null ) {
					pluginHelper.gestioDocumentalDelete(
							gestioDocumentalAdjuntId,
							PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);
					entity.setGesDocAdjuntId(null);
				}
			
				if (gestioDocumentalAdjuntFirmaId != null) {
					pluginHelper.gestioDocumentalDelete(
							gestioDocumentalAdjuntFirmaId,
							PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);
					entity.setGesDocAdjuntFirmaId(null);
				}	
			}
			
		} catch (Exception ex) {
			logger.error("Error al custodiar document en arxiu  (" +
					"id=" + entity.getId() + ")",
					ex);
			
 			if (ex instanceof ValidacioFirmaException && !configHelper.getAsBoolean(PropertyConfig.DETECCIO_FIRMA_AUTOMATICA)) {
 				throw new ValidationException(
 						document.getId(),
 						DocumentEntity.class,
 						ex.getMessage());
 			}
		}

		entity.updateArxiuIntent(true);

		contingutHelper.reOrdenaContingut(entity, null);
		
		if (returnDetail) {
			dto = toDocumentDto(entity);
		} else {
			dto.setId(entity.getId());
			ExpedientDto expDto = new ExpedientDto();
			expDto.setId(expedient.getId());
			dto.setExpedientPare(expDto);
		}

		return dto;
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void processarDocumentNewTransaction(
			Map<String, List<String>> ubicacioDocuments,
			ProgresProcessamentZipDto progres,
			Long entitatId,
			DocumentDto documentDto,
			Long pareId,
			String rolActual) {

        var ubicacio = ubicacioDocuments.get(documentDto.getRutaZip());
        
        assignarCarpeta(
        		ubicacio,
        		progres,
        		documentDto, 
        		entitatId, 
        		pareId);
         
        validarFirmesAmbProgres(documentDto, progres);
        
		ContingutEntity pare = null;
		pare = contingutHelper.comprovarContingutDinsExpedientModificable(
				entitatId,
				documentDto.getPareId(),
				false,
				false,
				false,
				false, 
				false, 
				true, 
				rolActual);
		
		crearDocument(
				entitatId,
				documentDto,
				pare,
				false,
				true,
				documentDto.getMetaNode()!=null);
	}
	
    private void assignarCarpeta(List<String> ubicacio, ProgresProcessamentZipDto progres, DocumentDto documentDto, Long entitatId, Long pareId) {
        var nomFitxer = documentDto.getFitxerNom();

        if (ubicacio != null) {
            var pare = entityComprovarHelper.comprovarContingut(pareId);
            var carpetaId = carpetaHelper.crearCarpetaRecursiu(
            		entitatId, 
            		pare, 
            		pareId, 
            		nomFitxer, 
            		ubicacio.iterator());
            
            String rutaCarpeta = String.join("/", ubicacio);
            if (!progres.getCarpetesCreadesSet().contains(rutaCarpeta) && Utils.hasValue(rutaCarpeta)) {
                progres.getCarpetesCreadesSet().add(rutaCarpeta);
                progres.setCarpetesCreades(progres.getCarpetesCreades() + 1);
            }
            
            documentDto.setPareId(carpetaId);
        } else {
            documentDto.setPareId(pareId);
        }
    }
    
    private void validarFirmesAmbProgres(DocumentDto documentDto, ProgresProcessamentZipDto progres) {
        try {
            //progres.addInfo(messageHelper.getMessage("contingut.boto.crear.document.multiple.verificar.firma", new Object[] {documentDto.getFitxerNom()}));

            SignatureInfoDto signatureInfo =
                    pluginHelper.detectSignedAttachedUsingPdfReader(documentDto.getFitxerContingut(), documentDto.getFitxerContentType());

            if (signatureInfo.isSigned()) {
            	signatureInfo = pluginHelper.detectSignedAttachedUsingValidateSignaturePlugin(documentDto.getFitxerContingut(), documentDto.getFitxerContentType());
                documentDto.setAmbFirma(!signatureInfo.isError());
                documentDto.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA);
                documentDto.setTipusFirma(DocumentTipusFirmaEnumDto.ADJUNT);
                documentDto.setValidacioFirmaCorrecte(!signatureInfo.isError());
                documentDto.setValidacioFirmaErrorMsg(signatureInfo.getErrorMsg());
            } else {
                documentDto.setAmbFirma(false);
                documentDto.setDocumentFirmaTipus(DocumentFirmaTipusEnumDto.SENSE_FIRMA);
            }
        } catch (Exception e) {
            logger.error("Error verificant firma del document: " + documentDto.getFitxerNom(), e);
            progres.setError(true);
            progres.addErrorFirma(
            		messageHelper.getMessage("contingut.boto.crear.document.multiple.verificar.firma.error", 
            				new Object[] {documentDto.getRutaZip(), e.getMessage()}));
        }
    }

	public ArxiuEstatEnumDto getArxiuEstat(DocumentFirmaTipusEnumDto documentFirmaTipus, DocumentEstatEnumDto estatAnterior, boolean firmaParcial) {
		boolean isFirmatPujatArxiu = documentFirmaTipus != DocumentFirmaTipusEnumDto.SENSE_FIRMA && isFirmatPujatManualmentDefinitu();
		boolean isEsborranyConvertit = documentFirmaTipus == DocumentFirmaTipusEnumDto.SENSE_FIRMA && (estatAnterior != null && estatAnterior.equals(DocumentEstatEnumDto.DEFINITIU));
		return ((!firmaParcial && isFirmatPujatArxiu) || isEsborranyConvertit) ? ArxiuEstatEnumDto.DEFINITIU : ArxiuEstatEnumDto.ESBORRANY;
	}
	
	public ArxiuFirmaDto getArxiuFirmaPades(String nom, byte[] contingut){
		ArxiuFirmaDto firma = new ArxiuFirmaDto();
		firma.setTipus(ArxiuFirmaTipusEnumDto.PADES);
		firma.setPerfil(ArxiuFirmaPerfilEnumDto.EPES);
		firma.setTipusMime("application/pdf");
		firma.setFitxerNom(nom);
		firma.setContingut(contingut);
		return firma;
	}
	
	public static boolean isDocumentFromRipea(DocumentEntity document) {
		return getDocumentOrigen(document) == DocumentOrigenEnumDto.RIPEA;
	}
	
	public static boolean isDocumentFromDistribucio(DocumentEntity document) {
		return getDocumentOrigen(document) == DocumentOrigenEnumDto.DISTRIBUCIO;
	}
	
	public static boolean isDocumentFromPinbal(DocumentEntity document) {
		return getDocumentOrigen(document) == DocumentOrigenEnumDto.PINBAL;
	}
	
	
	public static DocumentOrigenEnumDto getDocumentOrigen(DocumentEntity document) {
		if (document.getPinbalIdpeticion() != null) {
			return DocumentOrigenEnumDto.PINBAL;
		} else if (document.getAnnexos() != null && !document.getAnnexos().isEmpty()) {
			return DocumentOrigenEnumDto.DISTRIBUCIO;
		} else if (document.getDocumentTipus() == DocumentTipusEnumDto.IMPORTAT){
			return DocumentOrigenEnumDto.ANOTHER;
		} else {
			return DocumentOrigenEnumDto.RIPEA;
		}
	}
	
	public DocumentDto updateDocument(
			Long entitatId,
			DocumentEntity documentEntity,
			DocumentDto document,
			boolean comprovarMetaExpedient) {
		
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentEntity.getId()));

		EntitatEntity entitat = entitatId != null ? entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false) : null;
		if (contingutHelper.checkUniqueContraint(document.getNom(), null, entitat, ContingutTipusEnumDto.DOCUMENT)>0) {
			throw new ContingutNotUniqueException();
		}
		
		MetaDocumentEntity metaDocument = null;
		List<ArxiuFirmaDto> firmes = null;
		if (document.getMetaDocument() != null) {
			metaDocument = entityComprovarHelper.comprovarMetaDocument(
					documentEntity.getEntitat(),
					documentEntity.getMetaDocument() != null ? documentEntity.getMetaDocument().getMetaExpedient() : null,
					document.getMetaDocument().getId(),
					false,
					comprovarMetaExpedient);
		} else {
			throw new ValidationException(
					documentEntity.getId(),
					DocumentEntity.class,
					"No es pot actualitzar un document sense un meta-document associat");
		}
		if (!isModificacioCustodiatsActiva() && documentEntity.isArxiuEstatDefinitiu()) {
			throw new ValidationException(
					documentEntity.getId(),
					DocumentEntity.class,
					"No es pot actualitzar un document definitiu");
		}
		if (documentEntity.getEstat().equals(DocumentEstatEnumDto.FIRMA_PENDENT)) {
			throw new ValidationException(
					documentEntity.getId(),
					DocumentEntity.class,
					"No es pot modificar un document enviat a portafirmes");
		}

		contingutHelper.comprovarNomValid(
				documentEntity.getPare(),
				document.getNom(),
				documentEntity.getId(),
				DocumentEntity.class);

		cacheHelper.evictErrorsValidacioPerNode(documentEntity.getId());
		cacheHelper.evictErrorsValidacioAndNotify(documentEntity.getExpedient().getId());
		
		String nomOriginal = documentEntity.getNom();
		
		DocumentFirmaTipusEnumDto documentFirmaTipus;
		if (!document.isAmbFirma()) {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.SENSE_FIRMA;
		} else if (!document.isFirmaSeparada()) {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA;
		} else {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_SEPARADA;
		}
		
		documentEntity.update(
				metaDocument,
				document.getNom(),
				document.getDescripcio(),
				documentEntity.getDataCaptura(),
				document.getUbicacio(),
				document.getData(),
				documentEntity.getNtiOrgano(),
				document.getNtiOrigen(),
				document.getNtiEstadoElaboracion(),
				metaDocument.getNtiTipoDocumental(),
				document.getNtiIdDocumentoOrigen(),
				document.getNtiTipoFirma(),
				document.getNtiCsv(),
				document.getNtiCsvRegulacion(), 
				documentFirmaTipus);
		FitxerDto fitxer = null;

		Document arxiuDocument = null;
		if (documentEntity.getArxiuUuid() != null) {
			boolean ambContingut = isEnviarContingutExistentActiu();
			arxiuDocument = pluginHelper.arxiuDocumentConsultar(
					documentEntity,
					null,
					null,
					ambContingut,
					false);
		}

		boolean newFitxer = document.getFitxerContingut() != null;
		boolean newFirma = document.getFirmaContingut() != null;
		DocumentEstatEnumDto estatAnterior = documentEntity.getEstat();
		
		if (documentFirmaTipus == DocumentFirmaTipusEnumDto.SENSE_FIRMA) {
			
			fitxer = fitxer(
					newFitxer,
					documentEntity,
					document,
					arxiuDocument);

			documentEntity.updateEstat(DocumentEstatEnumDto.REDACCIO);
			
		} else  if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA) {
			
			fitxer = fitxer(
					newFitxer,
					documentEntity,
					document,
					arxiuDocument);
			
			// No tornar a validar firma si el document està definitiu a l'arxiu
			if (!isDocumentDefinitiuPujatArxiu(estatAnterior)) {
				firmes = validaFirmaDocument(
						documentEntity, 
						fitxer,
						null, 
						false, 
						true);
			}
			
			documentEntity.updateEstat(DocumentEstatEnumDto.FIRMAT);
			
		} else  if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
			
			fitxer = fitxer(
					newFitxer,
					documentEntity,
					document,
					arxiuDocument);
			
			byte[]  firmaContingut;
			if (newFirma) {
				firmaContingut = document.getFirmaContingut();
			} else {
				firmaContingut = getFirmaDetachedFromArxiuDocument(arxiuDocument);
			}
			
			// No tornar a validar firma si el document està definitiu a l'arxiu
			if (!isDocumentDefinitiuPujatArxiu(estatAnterior)) {
				firmes = validaFirmaDocument(
						documentEntity, 
						fitxer,
						firmaContingut, 
						false, 
						true);
			}
			documentEntity.updateEstat(DocumentEstatEnumDto.FIRMAT);
			
		}
		
		if ((estatAnterior.equals(DocumentEstatEnumDto.FIRMA_PENDENT) || estatAnterior.equals(DocumentEstatEnumDto.DEFINITIU) || estatAnterior.equals(DocumentEstatEnumDto.CUSTODIAT)) && isConversioDefinitiuActiu()) {
			documentEntity.updateEstat(estatAnterior);
		}
		
		// Al modificar el document, eliminam l'alerta de document invàlid,
		// i el passam de importat a digital, ja que no és el mateix document que haviem importat
		if (!documentEntity.isValidacioFirmaCorrecte()) {
			documentEntity.setValidacioFirmaCorrecte(true);
//			documentEntity.setDocumentTipus(DocumentTipusEnumDto.DIGITAL);
		}
		
		// Registra al log la modificació del document
		contingutLogHelper.log(
				documentEntity,
				LogTipusEnumDto.MODIFICACIO,
				(!nomOriginal.equals(document.getNom())) ? document.getNom() : null,
				(document.getFitxerContingut() != null) ? "VERSIO_NOVA" : null,
				true,
				true);
		DocumentDto dto = toDocumentDto(documentEntity);

		if (arxiuDocument == null || arxiuDocument.getEstat() == DocumentEstat.ESBORRANY || isPropagarModificacioDefinitiusActiva()) {

			ArxiuEstatEnumDto arxiuEstat = getArxiuEstat(documentFirmaTipus, estatAnterior, documentEntity.isFirmaParcial());

			if (arxiuEstat == ArxiuEstatEnumDto.ESBORRANY && documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
				pluginHelper.arxiuPropagarFirmaSeparada(
						documentEntity,
						firmes.get(0).getFitxer());
			}
			contingutHelper.arxiuPropagarModificacio(
					documentEntity,
					fitxer,
					arxiuEstat == ArxiuEstatEnumDto.ESBORRANY ? DocumentFirmaTipusEnumDto.SENSE_FIRMA : documentFirmaTipus,
					firmes,
					arxiuEstat);
			
			
		}

		return dto;
	}
	
	private boolean isDocumentDefinitiuPujatArxiu(DocumentEstatEnumDto estatDocument) {
		return isFirmatPujatManualmentDefinitu() && (estatDocument.equals(DocumentEstatEnumDto.DEFINITIU) || estatDocument.equals(DocumentEstatEnumDto.CUSTODIAT));		
	}
	
	private FitxerDto fitxer(
			boolean newFitxer,
			DocumentEntity documentEntity,
			DocumentDto document,
			Document arxiuDocument) {
		FitxerDto fitxer = null;
		if (newFitxer) {
			fitxer = getFitxerNew(
					documentEntity,
					document);
		} else {
			fitxer = getFitxerExisting(
					documentEntity,
					arxiuDocument);
			if (! isEnviarContingutExistentActiu())
				fitxer.setContingut(null);
		}
		return fitxer;
	}
	
	private FitxerDto getFitxerNew(
			DocumentEntity documentEntity,
			DocumentDto document) {
		FitxerDto fitxer = null;
		fitxer = new FitxerDto(
				document.getFitxerNom(),
				document.getFitxerContentType(),
				document.getFitxerContingut());

		actualitzarFitxerDB(
				documentEntity,
				fitxer);

		return fitxer;
	}
	
	private FitxerDto getFitxerExisting(
			DocumentEntity documentEntity,
			Document arxiuDocument) {
		FitxerDto fitxer = null;

		fitxer = new FitxerDto(
				documentEntity.getFitxerNom(),
				documentEntity.getFitxerContentType(),
				getContingutFromArxiuDocument(arxiuDocument));
		
		return fitxer;
	}
	
	public boolean updateTipusDocumentDocument(
			Long entitatId,
			DocumentEntity documentEntity,
			Long metaDocumentId,
			boolean comprovarMetaExpedient) {
		
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentEntity.getId()));

		EntitatEntity entitat = entitatId != null ? entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false) : null;
		if (contingutHelper.checkUniqueContraint(documentEntity.getNom(), null, entitat, ContingutTipusEnumDto.DOCUMENT)>0) {
			throw new ContingutNotUniqueException();
		}
		
		MetaDocumentEntity metaDocument = null;
		if (metaDocumentId != null) {
			metaDocument = entityComprovarHelper.comprovarMetaDocument(
					documentEntity.getEntitat(),
					documentEntity.getMetaDocument() != null ? documentEntity.getMetaDocument().getMetaExpedient() : null,
					metaDocumentId,
					false,
					comprovarMetaExpedient);
		} 
//		else {
//			throw new ValidationException(
//					documentEntity.getId(),
//					DocumentEntity.class,
//					"No es pot actualitzar un document sense un meta-document associat");
//		}
		if (!isModificacioCustodiatsActiva() && (
				documentEntity.getEstat().equals(DocumentEstatEnumDto.CUSTODIAT) || 
				documentEntity.getEstat().equals(DocumentEstatEnumDto.FIRMAT) ||
				documentEntity.getEstat().equals(DocumentEstatEnumDto.FIRMA_PARCIAL)) && !documentEntity.isDocFromAnnex()) {
			throw new ValidationException(
					documentEntity.getId(),
					DocumentEntity.class,
					"No es pot actualitzar un document custodiat");
		}
		if (metaDocument != null) {
			documentEntity.updateTipusDocument(
					metaDocument,
					metaDocument.getNtiOrigen(),
					metaDocument.getNtiEstadoElaboracion(),
					metaDocument.getNtiTipoDocumental());
		} 

		cacheHelper.evictErrorsValidacioPerNode(documentEntity.getId());
		cacheHelper.evictErrorsValidacioPerNode(documentEntity.getExpedient().getId());
		
		// Registra al log la modificació del document
		contingutLogHelper.log(
				documentEntity,
				LogTipusEnumDto.MODIFICACIO,
				documentEntity.getNom(),
				null,
				true,
				true);
		
		
		if (pluginHelper.getPropertyArxiuMetadadesAddicionalsActiu()) {
		
			FitxerDto fitxer = null;
			List<ArxiuFirmaDto> firmes = null;
			if (documentEntity.getArxiuUuid() != null) {
				fitxer = new FitxerDto();
				fitxer.setContentType(documentEntity.getFitxerContentType());
				fitxer.setNom(documentEntity.getFitxerNom());
				if (isArxiuCaib(documentEntity.getEntitat()!=null?documentEntity.getEntitat().getCodi():null)) {
					Document arxiuDocument = pluginHelper.arxiuDocumentConsultar(
							documentEntity,
							null,
							null,
							true,
							false);
					fitxer.setContingut(getContingutFromArxiuDocument(arxiuDocument));
			//		##no validar firma en actualitzar tipus document
			//		if (documentEntity.isFirmat()) {
			//			firmes = validaFirmaDocument(
			//					documentEntity, 
			//					fitxer,
			//					null);
			//		}
				}
			}
			boolean documentDefinitiu = documentEntity.getEstat().equals(DocumentEstatEnumDto.DEFINITIU) || documentEntity.getEstat().equals(DocumentEstatEnumDto.CUSTODIAT);
			ArxiuEstatEnumDto arxiuEstat = (isConversioDefinitiuActiu() && documentDefinitiu) ?  ArxiuEstatEnumDto.DEFINITIU : ArxiuEstatEnumDto.ESBORRANY;
			contingutHelper.arxiuPropagarModificacio(
					documentEntity,
					fitxer,
					DocumentFirmaTipusEnumDto.SENSE_FIRMA, //##no validar firma en actualitzar tipus document
					firmes,
					arxiuEstat);
			return true;
		} else {
			return true;
		}
		
	}

	// Mètode implementat únicament per solucionar error de documents que s'han creat sense el seu tipus, i ja estan com a definitius
	public void updateTipusDocumentDefinitiu(
			DocumentEntity documentEntity,
			Long metaDocumentId) {

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentEntity.getId()));

		MetaDocumentEntity metaDocument = null;
		if (metaDocumentId != null) {
			metaDocument = entityComprovarHelper.comprovarMetaDocument(
					documentEntity.getEntitat(),
					documentEntity.getMetaDocument() != null ? documentEntity.getMetaDocument().getMetaExpedient() : null,
					metaDocumentId,
					false,
					false);
		}
		if (metaDocument != null) {
			documentEntity.updateTipusDocument(
					metaDocument,
					metaDocument.getNtiOrigen(),
					metaDocument.getNtiEstadoElaboracion(),
					metaDocument.getNtiTipoDocumental());
		}

		cacheHelper.evictErrorsValidacioPerNode(documentEntity.getId());
		cacheHelper.evictErrorsValidacioPerNode(documentEntity.getExpedient().getId());
		
		// Registra al log la modificació del document
		contingutLogHelper.log(
				documentEntity,
				LogTipusEnumDto.MODIFICACIO,
				documentEntity.getNom(),
				null,
				true,
				true);
	}

	public DocumentEntity crearDocumentDB(
			DocumentTipusEnumDto documentTipus,
			String nom,
			String descripcio,
			Date data,
			Date dataCaptura,
			String ntiOrgano,
			NtiOrigenEnumDto ntiOrigen,
			DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion,
			String ntiTipoDocumental,
			MetaDocumentEntity metaDocument,
			ContingutEntity pare,
			EntitatEntity entitat,
			ExpedientEntity expedient,
			String ubicacio,
			String ntiIdDocumentoOrigen,
			String pinbalIdpeticion, 
			DocumentFirmaTipusEnumDto documentFirmaTipus, 
			ExpedientEstatEntity expedientEstatAdditional) {
		return crearDocumentDB(
				documentTipus,
				nom,
				descripcio,
				data,
				dataCaptura,
				ntiOrgano,
				ntiOrigen,
				ntiEstadoElaboracion,
				ntiTipoDocumental,
				metaDocument,
				pare,
				entitat,
				expedient,
				ubicacio,
				ntiIdDocumentoOrigen,
				pinbalIdpeticion,
				true,
				null,
				ArxiuEstatEnumDto.DEFINITIU, 
				documentFirmaTipus, 
				expedientEstatAdditional);
	}

	public DocumentEntity crearDocumentDB(
			DocumentTipusEnumDto documentTipus,
			String nom,
			String descripcio,
			Date data,
			Date dataCaptura,
			String ntiOrgano,
			NtiOrigenEnumDto ntiOrigen,
			DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion,
			String ntiTipoDocumental,
			MetaDocumentEntity metaDocument,
			ContingutEntity pare,
			EntitatEntity entitat,
			ExpedientEntity expedient,
			String ubicacio,
			String ntiIdDocumentoOrigen,
			String pinbalIdpeticion,
			boolean validacioFirmaCorrecte,
			String validacioFirmaErrorMsg,
			ArxiuEstatEnumDto annexArxiuEstat, 
			DocumentFirmaTipusEnumDto documentFirmaTipus, 
			ExpedientEstatEntity expedientEstatAdditional) {
		DocumentEntity documentCrear = DocumentEntity.getBuilder(
				documentTipus,
				documentFirmaTipus == DocumentFirmaTipusEnumDto.SENSE_FIRMA ? DocumentEstatEnumDto.REDACCIO : DocumentEstatEnumDto.FIRMAT,
				nom,
				descripcio,
				data,
				dataCaptura,
				ntiIdDocumentoOrigen,
				"1.0",
				ntiOrgano,
				ntiOrigen,
				ntiEstadoElaboracion,
				ntiTipoDocumental,
				metaDocument,
				pare,
				entitat,
				expedient, 
				documentFirmaTipus, 
				expedientEstatAdditional).
				ubicacio(ubicacio).
				pinbalIdpeticion(pinbalIdpeticion).
				validacioFirmaCorrecte(validacioFirmaCorrecte).
				validacioFirmaErrorMsg(validacioFirmaErrorMsg).
				annexArxiuEstat(annexArxiuEstat).
				build();
		DocumentEntity documentCreat = documentRepository.save(documentCrear);
		calcularIdentificadorDocument(
				documentCreat,
				entitat.getUnitatArrel());
		if (expedient != null) {
			cacheHelper.evictErrorsValidacioAndNotify(expedient.getId());
		}
		return documentCreat;
	}
	
	public void actualitzarEstat(DocumentEntity document, DocumentEstatEnumDto nouEstat) {
		
		if ((document.getEstat().equals(DocumentEstatEnumDto.FIRMA_PARCIAL) || document.getEstat().equals(DocumentEstatEnumDto.REDACCIO) || document.getEstat().equals(DocumentEstatEnumDto.ADJUNT_FIRMAT)) && !document.getDocumentTipus().equals(DocumentTipusEnumDto.IMPORTAT)) {
			document.updateEstat(nouEstat);
		}
		if (nouEstat.equals(DocumentEstatEnumDto.DEFINITIU)) {
			document.updateArxiuEstat(ArxiuEstatEnumDto.DEFINITIU);
		}
		
		if (isPropagarConversioDefinitiuActiu() && nouEstat.equals(DocumentEstatEnumDto.DEFINITIU)) {
			FitxerDto fitxer = null;
			if (document.getArxiuUuid() != null) {
				fitxer = new FitxerDto();
				fitxer.setContentType(document.getFitxerContentType());
				fitxer.setNom(document.getFitxerNom());
			}
			ArxiuEstatEnumDto arxiuEstat = ArxiuEstatEnumDto.DEFINITIU;
			contingutHelper.arxiuPropagarModificacio(
					document,
					fitxer,
					DocumentFirmaTipusEnumDto.SENSE_FIRMA,
					null,
					arxiuEstat);
		}
		contingutLogHelper.log(
				document,
				LogTipusEnumDto.CANVI_ESTAT,
				nouEstat.name(),
				null,
				false,
				false);
	}
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public void actualitzarEstatADefinititu(Long documentId) {

		try {
			organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentId));
			
			DocumentEntity documentEntity = documentRepository.findById(documentId).orElse(null);
			
			Document arxiuDocument = pluginHelper.arxiuDocumentConsultar(
					documentEntity,
					null,
					null,
					true,
					false);
			
			DocumentFirmaTipusEnumDto documentFirmaTipus = documentEntity.getDocumentFirmaTipus();
			
			FitxerDto fitxer = null;
			List<ArxiuFirmaDto> firmes = null;
			
			if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA) {
				
				fitxer = getFitxerExisting(
						documentEntity,
						arxiuDocument);
				
				firmes = validaFirmaDocument(
						documentEntity, 
						fitxer,
						null, 
						false, 
						true);
				
				
			} else  if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
				
				fitxer = getFitxerExisting(
						documentEntity,
						arxiuDocument);
				
				byte[] firmaSeparada = null;
				if (documentEntity.getArxiuUuidFirma() != null) {
					firmaSeparada = pluginHelper.arxiuFirmaSeparadaConsultar(documentEntity);
				} else {
					throw new RuntimeException("Firma separada no existeix en arxiu");
				}
				
				firmes = validaFirmaDocument(
						documentEntity, 
						fitxer,
						firmaSeparada, 
						false, 
						true);
				
				fitxer = null; // if we pass fitxer not null to arxiuPropagarModificacio() ArxiuPluginCaib throws ArxiuValidacioException: No és possible marcar el document com a definitiu si es vol modificar el seu contingut.
				
			}

			contingutHelper.arxiuPropagarModificacio(
					documentEntity,
					fitxer,
					documentFirmaTipus,
					firmes,
					ArxiuEstatEnumDto.DEFINITIU);
			
			documentEntity.setArxiuUuidFirma(null);
		} catch (Exception e) {
			logger.error("Error al actualitzar estat de document a definititu, document id=" + documentId, e);
			// L'excepció que es llança no porta la causa: el sistema extern (validació de firma, arxiu...) s'anota ara
			// al registre de progrés del tancament (fora d'un procés en segon pla no fa res)
			ProcesSegonPlaContext.errorSistemaExtern(e);
			throw new RuntimeException("Error al actualitzar estat de document a definititu (document id=" + documentId + "): " + e.getMessage());
		}
	}
	




	public void deleteDefinitiu(DocumentEntity document) {

		pluginHelper.gestioDocumentalDelete(
				document.getGesDocAdjuntId(),
				PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);
		
		pluginHelper.gestioDocumentalDelete(
				document.getGesDocAdjuntFirmaId(),
				PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);

		pluginHelper.gestioDocumentalDelete(
				document.getGesDocFirmatId(),
				PluginHelper.GESDOC_AGRUPACIO_DOCS_FIRMATS_PORTAFIB);

		contingutHelper.fitxerDocumentEsborratEsborrar(document);
		contingutHelper.firmaSeparadaEsborratEsborrar(document);
		
		documentRepository.delete(document);
	}
	
	public DocumentFirmaTipusEnumDto getDocumentFirmaTipus(DocumentNtiTipoFirmaEnumDto documentNtiTipoFirmaEnumDto) {
		
		DocumentFirmaTipusEnumDto documentFirmaTipus = null;
		if (documentNtiTipoFirmaEnumDto == null) {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.SENSE_FIRMA;
		} else if (documentNtiTipoFirmaEnumDto == DocumentNtiTipoFirmaEnumDto.TF04) {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_SEPARADA;
		} else {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA;
		}
		return documentFirmaTipus;
	}
	
	private DocumentDto toDocumentDto(
			DocumentEntity document) {
		return (DocumentDto) contingutHelper.toContingutDto(
				document, 
				false, 
				false);
	}

	public void actualitzarVersionsDocument(
			DocumentEntity document) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		if (pluginHelper.arxiuSuportaVersionsDocuments()) {
			try {
				List<ContingutArxiu> versions = pluginHelper.arxiuDocumentObtenirVersions(
						document);
				if (versions != null) {
					ContingutArxiu darreraVersio = null;
					Float versioNum = null;
					for (ContingutArxiu versio: versions) {
						if (versioNum == null || Float.valueOf(versio.getVersio()).floatValue() > versioNum.floatValue()) {
							versioNum = Float.valueOf(versio.getVersio());
							darreraVersio = versio;
						}
					}
					document.updateVersio(
							darreraVersio.getVersio(),
							versions.size());
				}
			} catch (Exception ex) {
				logger.error(
						"Error al actualitzar les versions del document (" + 
						"entitatId=" + document.getEntitat().getId() + ", " +
						"documentId=" + document.getId() + ", " +
						"documentTitol=" + document.getNom() + ")",
						ex);
			}
		}
	}
	
	public String getEnllacCsv(Long entitatId, Long documentId) {
		String ntiCsv = null;
		String urlValidacio = configHelper.getConfig(PropertyConfig.CONCSV_BASE_URL);
		DocumentEntity documentEntity = documentRepository.findById(documentId).orElse(null);
		
		// Propietat anterior
		if (!Utils.hasValue(urlValidacio)) {
			urlValidacio = configHelper.getConfig(PropertyConfig.VALIDACIO_URL_IMPRIMIBLES);
		}
		
		if (documentEntity != null) {
			ntiCsv = documentEntity.getNtiCsv();
		}
		
		if (Utils.hasValue(urlValidacio) && ntiCsv != null) {
			return urlValidacio + documentEntity.getNtiCsv();
		}
		
		if (Utils.hasValue(urlValidacio) && ntiCsv == null) {
			Document document = pluginHelper.arxiuDocumentConsultar(
					documentEntity, 
					documentEntity.getArxiuUuid(), 
					null, 
					false);
			
			if (document == null || document.getMetadades() == null || document.getMetadades().getMetadadesAddicionals() == null) {
				return null;
			}
			
			String csv = (String)document.getMetadades().getMetadadesAddicionals().get("csv");
			
			return urlValidacio + csv;
		}
		
		return null;
	}
	
	public FitxerDto descarregarAllDocumentsOfExpedientWithSelectedFolders(
			Long entitatId,
			Long expedientId,
			List<ArbreJsonDto> selectedElements,
			String rolActual,
			Long tascaId) throws IOException {
		entityComprovarHelper.comprovarEntitat(
				entitatId, 
				false, 
				false, 
				false, 
				true, 
				false);
		
		ExpedientEntity expedient = entityComprovarHelper.comprovarExpedient(
				expedientId, 
				false, 
				true, 
				false, 
				false, 
				false, 
				rolActual);
		
		FitxerDto resultat = new FitxerDto();
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zos = new ZipOutputStream(baos);
		
		cercarCrearEntradaSelectedDocument(selectedElements, zos, tascaId, rolActual);

		zos.close();
		
		resultat.setNom(expedient.getNom().replaceAll(" ", "_") + ".zip");
		resultat.setContentType("application/zip");
		resultat.setContingut(baos.toByteArray());
		
		return resultat;
	}
	
	private void cercarCrearEntradaSelectedDocument(List<ArbreJsonDto> childrens, ZipOutputStream zos, Long tascaId, String rolActual) throws IOException {
		for (ArbreJsonDto children: childrens) {
			Long contingutId = Long.valueOf(children.getId());
			ContingutEntity contingut = entityComprovarHelper.comprovarContingut(contingutId);
			if (contingut instanceof DocumentEntity) {
				// Si és document, crear document dins zip mantenint l'estructura
				crearEntradaDocument(
						zos, 
						contingutId, 
						tascaId, 
						rolActual);
			} else {
				// Fills
				cercarCrearEntradaSelectedDocument(children.getChildren(), zos, tascaId, rolActual);
			}
		}
	}
	
	public void actualitzarFitxerDB(DocumentEntity document, FitxerDto fitxer) {
		if (fitxer != null) {
			document.updateFitxer(
					fitxer.getNom(),
					fitxer.getContentType(),
					null, 
					fitxer.getTamany());
		}
	}
	
	public void actualitzarFitxerFormatDB(
			DocumentEntity document,
			FitxerDto fitxer) {
		if (fitxer != null) {
			if (Utils.isNotEmpty(fitxer.getContentType())) {
				document.updateFitxerContentType(fitxer.getContentType());
			}
			String newExtension = fitxer.getExtensio();
			if (Utils.isNotEmpty(newExtension)) {
				String oldNameWithoutExtension = FilenameUtils.removeExtension(document.getFitxerNom());
				if (Utils.isNotEmpty(oldNameWithoutExtension)) {
					document.updateFitxerNom(oldNameWithoutExtension + "." + newExtension);
				}
			}
		}
	}
	
	public void actualitzarFitxerFormatAPdf(DocumentEntity document) {
		
		document.updateFitxerContentType("application/pdf");
		String oldNameWithoutExtension = FilenameUtils.removeExtension(document.getFitxerNom());
		if (Utils.isNotEmpty(oldNameWithoutExtension)) {
			document.updateFitxerNom(oldNameWithoutExtension + ".pdf");
		}
	}
	
	public FitxerDto getContingutOriginal(DocumentEntity document) {
		FitxerDto fitxer = new FitxerDto();
        String fitxerNom = document.getFitxerNom();
        String fitxerFirmatNom = document.getNomFitxerFirmat();
		fitxer = new FitxerDto();
        fitxer.setContentType(fitxerFirmatNom != null ? "application/pdf" : document.getFitxerContentType());
        fitxer.setNom(fitxerFirmatNom != null ? fitxerFirmatNom : fitxerNom);
        //El contingut pot estar a distribució o a file system
        try {
			ByteArrayOutputStream streamAnnex = new ByteArrayOutputStream();
			pluginHelper.gestioDocumentalGet(
					document.getGesDocOriginalId(),
					PluginHelper.GESDOC_AGRUPACIO_DOCS_ORIGINALS,
					streamAnnex);
			fitxer.setContingut(streamAnnex.toByteArray());
        } catch (Exception ex) {
			Document arxiuDocument = pluginHelper.arxiuDocumentConsultar(
					null,
					document.getGesDocOriginalId(),
					null,
					true,
					false);
			fitxer.setContingut(getContingutFromArxiuDocument(arxiuDocument));
        }
		return fitxer;
	}

    public FitxerDto getFitxerAssociat(Long documentId, String versio) {
        DocumentEntity document = documentRepository.getReferenceById(documentId);
        return getFitxerAssociat(document, versio);
    }

    public FitxerDto getFitxerFirmaSeparada(DocumentEntity documentEntity) {
		FitxerDto arxiu = new FitxerDto();
		Document documentArxiu = pluginHelper.arxiuDocumentConsultar(documentEntity, null, null, true);

		if (documentArxiu != null) {
			List<Firma> firmes = documentArxiu.getFirmes();
			if (firmes != null && firmes.size() > 0) {
				Iterator<Firma> it = firmes.iterator();
				while (it.hasNext()) {
					Firma firma = it.next();
					if (!FirmaTipus.CADES_DET.equals(firma.getTipus())) {
						it.remove();
					}
				}

				Firma firma = firmes.get(0);

				if (firma != null) {
					arxiu.setNom(documentArxiu.getNom()+"_signature.csig");
					arxiu.setContentType("application/octet-stream");
					arxiu.setContingut(firma.getContingut());
					arxiu.setTamany(firma.getContingut() != null ? Long.valueOf(firma.getContingut().length) : null);
				}
			}
		}
		return arxiu;
    }
    
	public FitxerDto getFitxerAssociat(DocumentEntity document, String versio) {

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		FitxerDto fitxer = null;
		if (document.getArxiuUuid() != null) {
			
			if (document.getGesDocFirmatId() != null && !document.getGesDocFirmatId().isEmpty()) {
				
				ByteArrayOutputStream streamAnnex = new ByteArrayOutputStream();
				pluginHelper.gestioDocumentalGet(
						document.getGesDocFirmatId(),
						PluginHelper.GESDOC_AGRUPACIO_DOCS_FIRMATS_PORTAFIB,
						streamAnnex);
				fitxer = new FitxerDto();
				fitxer.setContingut(streamAnnex.toByteArray());
				fitxer.setNom(document.getNomFitxerFirmat());
				fitxer.setContentType(document.getFitxerContentType());
			} else {
				
                String fitxerNom = document.getFitxerNom();
                String fitxerFirmatNom = document.getNomFitxerFirmat();
				fitxer = new FitxerDto();
                fitxer.setContentType(fitxerFirmatNom != null ? "application/pdf" : document.getFitxerContentType());
                fitxer.setNom(fitxerFirmatNom != null ? fitxerFirmatNom : fitxerNom);
				Document arxiuDocument = pluginHelper.arxiuDocumentConsultar(
						document,
						null,
						versio,
						true,
						false);
                fitxer.setContingut(
                        getContingutFromArxiuDocument(
                                arxiuDocument,
                                configHelper.getEntitatActualCodi()==null?
                                        document.getEntitat()!=null?
                                                document.getEntitat().getCodi()
                                                :null
                                        :configHelper.getEntitatActualCodi()));
			}

		} else {
			
			fitxer = new FitxerDto();
			fitxer.setNom(document.getFitxerNom());
			fitxer.setContentType(document.getFitxerContentType());
			ByteArrayOutputStream streamAnnex = new ByteArrayOutputStream();
			pluginHelper.gestioDocumentalGet(
					document.getGesDocAdjuntId(),
					PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS,
					streamAnnex);
			fitxer.setContingut(streamAnnex.toByteArray());
		}

		return fitxer;
	}
	
	public FitxerDto getFitxerAssociatFirmat(
			DocumentEntity document,
			String versio) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		FitxerDto fitxer = null;
		if (document.getArxiuUuid() != null) {
			fitxer = new FitxerDto();
			fitxer.setContentType(document.getFitxerContentType());
			fitxer.setNom(document.getFitxerNom());
			Document arxiuDocument = pluginHelper.arxiuDocumentConsultar(
					document,
					null,
					versio,
					true,
					false);
			fitxer.setContingut(getContingutFromArxiuDocument(arxiuDocument));

		} else {
			fitxer = new FitxerDto();
			if (document.getGesDocFirmatId() != null && !document.getGesDocFirmatId().isEmpty()) {
				ByteArrayOutputStream streamAnnex = new ByteArrayOutputStream();
				pluginHelper.gestioDocumentalGet(
						document.getGesDocFirmatId(),
						PluginHelper.GESDOC_AGRUPACIO_DOCS_FIRMATS_PORTAFIB,
						streamAnnex);
				fitxer.setContingut(streamAnnex.toByteArray());
				fitxer.setNom(document.getNomFitxerFirmat());
				fitxer.setContentType(document.getFitxerContentType());
			} else {
				fitxer.setNom(document.getFitxerNom());
				fitxer.setContentType(document.getFitxerContentType());
				fitxer.setContingut(document.getFitxerContingut());
			}
			
		}
		return fitxer;
	}
	
	public List<DocumentEntity> findDocumentsNoFirmatsOAmbFirmaInvalidaONoGuardatsEnArxiu(
			Long entitatId,
			Long expedientId) {
		logger.debug("Obtenint els documents no firmats o amb firma invalida (" +
				"entitatId=" + entitatId + ", " +
				"expedientId=" + expedientId + ")");
		ExpedientEntity expedient = entityComprovarHelper.comprovarExpedient(
				expedientId,
				false,
				false,
				false,
				false,
				false,
				null);
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		List<DocumentEntity> documentsChosen = new ArrayList<DocumentEntity>();
		for (DocumentEntity document: documents) {
			if (document.getEstat() == DocumentEstatEnumDto.REDACCIO || document.getArxiuUuid() == null ) {
				documentsChosen.add(document);
			}
		}
		return documentsChosen;
	}

    public byte[] getContingutFromArxiuDocument(Document arxiuDocument) {
        return getContingutFromArxiuDocument(arxiuDocument, null);
    }

    @SuppressWarnings("incomplete-switch")
    public byte[] getContingutFromArxiuDocument(Document arxiuDocument, String codiEntitat) {
        byte[] contingut = null;
		DocumentContingut document = arxiuDocument.getContingut();
		List<Firma> firmes = arxiuDocument.getFirmes();
		
		if (firmes == null || firmes.isEmpty()) {
			contingut = document.getContingut();
		} else {
            boolean isArxiuCaib = isArxiuCaib(codiEntitat);
			for (Firma firma: firmes) {
				if (firma.getTipus() != FirmaTipus.CSV) {
					switch(firma.getTipus()) {
					case CADES_ATT:
					case XADES_ENV:
					case XADES_DET: //Tot i que el nom es detached, es troba en el mateix arxiu de firma. Només que en un node separat del XML original.
					case PADES:
					case ODT:
					case OOXML:
					case SMIME:
						contingut = isArxiuCaib ? firma.getContingut() : document.getContingut();
						break;
					case CADES_DET:
						contingut = document.getContingut();
						break;
					}
				}
			}
		}
		return contingut;
	}
	
	@SuppressWarnings("incomplete-switch")
	public byte[] getFirmaDetachedFromArxiuDocument(Document arxiuDocument) {
		byte[] firmaDetached = null;
		if (arxiuDocument.getFirmes() != null) {
			for (Firma firma: arxiuDocument.getFirmes()) {
				if (firma.getTipus() != FirmaTipus.CSV) {
					switch(firma.getTipus()) {
					case CADES_DET: //És la unica firma realment detached (2 fitxers separats)
						firmaDetached = firma.getContingut();
						break;
					}
				}
			}
		}
		return firmaDetached;
	}

	public void calcularIdentificadorDocument(
			DocumentEntity document,
			String organCodi) {
		int any = Calendar.getInstance().get(Calendar.YEAR);
		UUID uuid = UUID.randomUUID();
		ByteBuffer bb = ByteBuffer.wrap(new byte[20]);
		bb.putLong(uuid.getMostSignificantBits());
		bb.putLong(uuid.getLeastSignificantBits());
		Random rand = new Random(System.currentTimeMillis());
		bb.putInt(rand.nextInt());
		String identificador = "ES_" + organCodi + "_" + any + "_" +  new String(Base64.encode(bb.array()));
		document.updateNtiIdentificador(identificador);
	}

	public String getExtensioArxiu(String arxiuNom) {
		int indexPunt = arxiuNom.lastIndexOf(".");
		if (indexPunt != -1 && indexPunt < arxiuNom.length() - 1) {
			return arxiuNom.substring(indexPunt + 1);
		} else {
			return null;
		}
	}

	public Long processarFirmaClient(
			Long entitatId,
			Long documentId,
			String arxiuNom, 
			byte[] arxiuContingut, 
			String rolActual, 
			Long tascaId) {
		
		String identificador = generarIdentificadorFirmaClient(entitatId, documentId);
		
		logger.debug("Custodiar identificador firma applet ("
				+ "identificador=" + identificador + ")");
		ObjecteFirmaApplet objecte = null;
		try {
			objecte = firmaAppletHelper.firmaAppletDesxifrar(
					identificador,
					DocumentFirmaAppletHelper.CLAU_SECRETA);
		} catch (Exception ex) {
			throw new RuntimeException(
					"Error al desxifrar l'identificador per la firma via applet (" +
					"identificador=" + identificador + ")",
					ex);
		}
		if (objecte != null) {
			
			DocumentEntity document = documentRepository.findById(documentId).get();
			
//			if (tascaId == null) {
//				document = comprovarDocument(
//						objecte.getEntitatId(),
//						objecte.getDocumentId(),
//						false,
//						true,
//						false,
//						false, 
//						false, 
//						rolActual);
//
//			} else {
//				document = contingutHelper.comprovarDocumentPerTasca(
//						tascaId,
//						documentId);
//			}

			firmaAppletHelper.processarFirmaClient(
					identificador,
					changeExtensioToPdf(arxiuNom),
					arxiuContingut,
					document);
			
			return document.getExpedient().getId();
			
		} else {
			logger.error(
					"No s'han trobat les dades del document amb identificador applet (" +
					"identificador=" + identificador + ")");
			throw new RuntimeException(
					"No s'han trobat les dades del document amb identificador applet (" +
					"identificador=" + identificador + ")");
		}
	}

	private String changeExtensioToPdf(String nom) {
		int indexPunt = nom.lastIndexOf(".");
		if (indexPunt != -1 && indexPunt < nom.length() - 1) {
			return nom.substring(0,indexPunt)+ ".pdf";
		} else {
			return nom;
		}
	}
	
	public DocumentEntity comprovarDocument(
			Long entitatId,
			Long id,
			boolean comprovarPermisRead,
			boolean comprovarPermisWrite,
			boolean comprovarPermisCreate,
			boolean comprovarPermisDelete, 
			boolean checkPerMassiuAdmin, 
			String rolActual) {
		NodeEntity node = contingutHelper.comprovarNodeDinsExpedientModificable(
				entitatId,
				id,
				comprovarPermisRead,
				comprovarPermisWrite,
				comprovarPermisCreate,
				comprovarPermisDelete, 
				checkPerMassiuAdmin, 
				rolActual);
		if (!ContingutTipusEnumDto.DOCUMENT.equals(node.getTipus())) {
			throw new ValidationException(
					id,
					DocumentEntity.class,
					"El contingut especificat no és un document");
		}
		return (DocumentEntity)node;
	}

	public DocumentPublicacioDto publicarDocument(Long entitatId,
			Long documentId,
			DocumentPublicacioDto publicacio) {
		DocumentEntity document = comprovarDocumentDinsExpedientAccessible(
				entitatId,
				documentId,
				false,
				true);
		ExpedientEntity expedient = document.getExpedient();
		if (expedient == null) {
			throw new ValidationException(
					documentId,
					DocumentEntity.class,
					"El document no te cap expedient associat (documentId=" + documentId + ")");
		}
		DocumentPublicacioEntity publicacioEntity = DocumentPublicacioEntity.getBuilder(
				DocumentEnviamentEstatEnumDto.ENVIAT,
				publicacio.getAssumpte(),
				publicacio.getTipus(),
				expedient,
				document).
				observacions(publicacio.getObservacions()).
				enviatData(publicacio.getEnviatData()).
				processatData(publicacio.getProcessatData()).
				build();
		DocumentPublicacioDto dto = conversioTipusHelper.convertir(
				documentPublicacioRepository.save(publicacioEntity),
				DocumentPublicacioDto.class);
		contingutLogHelper.log(
				expedient,
				LogTipusEnumDto.MODIFICACIO,
				publicacioEntity,
				LogObjecteTipusEnumDto.PUBLICACIO,
				LogTipusEnumDto.CREACIO,
				document.getNom(),
				publicacio.getTipus().name(),
				false,
				false);
		
		contingutLogHelper.log(
				document,
				LogTipusEnumDto.MODIFICACIO,
				publicacioEntity,
				LogObjecteTipusEnumDto.PUBLICACIO,
				LogTipusEnumDto.CREACIO,
				publicacio.getAssumpte(),
				publicacio.getTipus().name(),
				false,
				false);
		return dto;
	}
	
	public DocumentEntity comprovarDocumentDinsExpedientAccessible(
			Long entitatId,
			Long id,
			boolean comprovarPermisRead,
			boolean comprovarPermisWrite) {
		NodeEntity node = contingutHelper.comprovarNodeDinsExpedientAccessible(
				entitatId,
				id,
				comprovarPermisRead,
				comprovarPermisWrite);
		if (!ContingutTipusEnumDto.DOCUMENT.equals(node.getTipus())) {
			throw new ValidationException(
					id,
					DocumentEntity.class,
					"El contingut especificat no és un document");
		}
		return (DocumentEntity)node;
	}
	
	
	public String generarIdentificadorFirmaClient(
			Long entitatId,
			Long id) {
		logger.debug("Generar identificador firma al navegador ("
				+ "entitatId=" + entitatId + ", "
				+ "id=" + id + ")");
		comprovarDocumentDinsExpedientAccessible(
				entitatId,
				id,
				true,
				false);
		try {
			return firmaAppletHelper.firmaClientXifrar(
					firmaAppletHelper.obtainInstanceObjecteFirmaApplet( 
							Long.valueOf(System.currentTimeMillis()),
							entitatId,
							id));
		} catch (Exception ex) {
			logger.error(
					"Error al generar l'identificador per la firma al navegador (" +
					"entitatId=" + entitatId + ", " +
					"documentId=" + id + ")",
					ex);
			throw new RuntimeException(
					"Error al generar l'identificador per la firma al navegador (" +
					"entitatId=" + entitatId + ", " +
					"documentId=" + id + ")",
					ex);
		}
	}
	
	
	@Transactional(propagation=Propagation.REQUIRES_NEW)
	public Exception guardarDocumentArxiu(
			Long docId) {
		if (cacheHelper.mostrarLogsCreacioContingut())
			logger.info("Guardar document arxiu (id=" + docId + ", entitatCodi=" + configHelper.getEntitatActualCodi() + ")");
		Exception exception = null;

 		DocumentEntity documentEntity = documentRepository.getReferenceById(docId);
		if (documentEntity.getExpedient().getArxiuUuid() != null) {
			
			if (documentEntity.getArxiuUuid() != null) { // concurrency check
				throw new ArxiuJaGuardatException("El document ja s'ha guardat en arxiu per otra persona o el process en segon pla");
			}
			
			try {
				
				expedientHelper.concurrencyCheckExpedientJaTancat(documentEntity.getExpedient());

				// Crea a l'Arxiu les carpetes pare que hi manquin abans de res: la firma separada d'un
				// esborrany (arxiuPropagarFirmaSeparada) es desa a la carpeta pare abans que el document.
				contingutHelper.assegurarArbreParesSincronitzat(documentEntity);

				FitxerDto fitxer = new FitxerDto();
				fitxer.setNom(documentEntity.getFitxerNom());
				fitxer.setContentType(documentEntity.getFitxerContentType());

				ByteArrayOutputStream streamAnnex = new ByteArrayOutputStream();
				pluginHelper.gestioDocumentalGet(
						documentEntity.getGesDocAdjuntId(),
						PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS,
						streamAnnex);
				fitxer.setContingut(streamAnnex.toByteArray());
				
				DocumentFirmaTipusEnumDto documentFirmaTipus = documentEntity.getDocumentFirmaTipus();
				
				List<ArxiuFirmaDto> firmes = null;
				if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA) {
					
					firmes = validaFirmaDocument(
							documentEntity, 
							fitxer,
							null, 
							false, 
							true);
					
				} else  if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
					
					byte[] firmaSeparada = null;
					if (documentEntity.getGesDocAdjuntFirmaId() != null) {
						ByteArrayOutputStream streamAnnex1 = new ByteArrayOutputStream();
						pluginHelper.gestioDocumentalGet(
								documentEntity.getGesDocAdjuntFirmaId(),
								PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS,
								streamAnnex1);
						firmaSeparada = streamAnnex1.toByteArray();
					} else {
						throw new RuntimeException("Firma separada no existeix en gestió documental");
					}
					firmes = validaFirmaDocument(
							documentEntity,
							fitxer,
							firmaSeparada, 
							false, 
							true);
				}
		
				ArxiuEstatEnumDto arxiuEstat = getArxiuEstat(documentFirmaTipus, null, documentEntity.isFirmaParcial());
				
				if (arxiuEstat == ArxiuEstatEnumDto.ESBORRANY && documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {
					pluginHelper.arxiuPropagarFirmaSeparada(
							documentEntity,
							firmes.get(0).getFitxer());
				}
				contingutHelper.arxiuPropagarModificacio(
						documentEntity,
						fitxer,
						arxiuEstat == ArxiuEstatEnumDto.ESBORRANY ? DocumentFirmaTipusEnumDto.SENSE_FIRMA : documentFirmaTipus,
						firmes,
						arxiuEstat);
			
				if (documentEntity.getGesDocAdjuntId() != null ) {
					pluginHelper.gestioDocumentalDelete(
							documentEntity.getGesDocAdjuntId(),
							PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);
					documentEntity.setGesDocAdjuntId(null);
				}
				
				if (documentEntity.getGesDocAdjuntFirmaId() != null ) {
					pluginHelper.gestioDocumentalDelete(
							documentEntity.getGesDocAdjuntFirmaId(),
							PluginHelper.GESDOC_AGRUPACIO_DOCS_ADJUNTS);
					documentEntity.setGesDocAdjuntFirmaId(null);
				}

			} catch (Exception ex) {
				
				logger.error("Error al custodiar en arxiu document adjunt  (" +
						"id=" + documentEntity.getId() + ")",
						ex);
				exception = ExceptionHelper.getRootCauseException(ex);
			}
		} else {
			exception = new RuntimeException("Expedient de aquest document no es guardat en arxiu");
		}

		documentEntity.updateArxiuIntent(true);
		return exception;
	}

	public List<ArxiuFirmaDto> validaFirmaDocument(
			DocumentEntity document,
			FitxerDto fitxer,
			byte[] contingutFirma, 
			boolean updateEstat, 
			boolean throwExceptionIfNotValid) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		logger.debug("Recuperar la informació de les firmes amb el plugin ValidateSignature ("
				+ "documentID=" + document.getId() + ")");
		List<ArxiuFirmaDto> firmes = pluginHelper.validaSignaturaObtenirFirmes(
				document.getFitxerNom(),
				fitxer.getContingut(), 
				(contingutFirma != null && contingutFirma.length > 0) ? contingutFirma : null,
				fitxer.getContentType(), 
				throwExceptionIfNotValid);
		if (updateEstat) {
			document.updateEstat(DocumentEstatEnumDto.FIRMAT);
			contingutLogHelper.log(
					document,
					LogTipusEnumDto.DOC_FIRMAT,
					null,
					null,
					false,
					false);
		}
		
		return firmes;
	}

	public boolean hasFillsEsborranys(
			ExpedientEntity expedient) {
		logger.debug("Consulta els documents esborranys d'un expedient");
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		for (DocumentEntity document : documents) {
			if (document.getEsborrat() == 0 
					&& document.getDocumentTipus().equals(DocumentTipusEnumDto.DIGITAL)
					&& document.getEstat().equals(DocumentEstatEnumDto.REDACCIO)) {
				return true;
			}
		}
		return false;
	}
	
	public boolean hasAllDocumentsDefinitiu(
			ExpedientEntity expedient) {
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		for (DocumentEntity document : documents) {
			if (document.getDocumentTipus().equals(DocumentTipusEnumDto.DIGITAL) && 
					!(document.getEstat().equals(DocumentEstatEnumDto.CUSTODIAT) || document.getEstat().equals(DocumentEstatEnumDto.DEFINITIU))) {
				return false;
			}
		}
		return true;
	}

	public boolean hasAnyDocumentDefinitiu(
			ExpedientEntity expedient) {
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		for (DocumentEntity document : documents) {
			if (document.getEsborrat() == 0 
					&& (document.getDocumentTipus().equals(DocumentTipusEnumDto.DIGITAL) || document.getDocumentTipus().equals(DocumentTipusEnumDto.IMPORTAT))
					&& (document.getEstat().equals(DocumentEstatEnumDto.CUSTODIAT) || document.getEstat().equals(DocumentEstatEnumDto.DEFINITIU))) {
				return true;
			}
		}
		return false;
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public List<DocumentDto> findByArxiuUuid(String arxiuUuid) {
		List<DocumentDto> documentsDto = new ArrayList<DocumentDto>();
		List<DocumentEntity> documents = documentRepository.findByArxiuUuidAndEsborrat(arxiuUuid, 0);
		for (DocumentEntity document : documents) {
			documentsDto.add(
					(DocumentDto) contingutHelper.toContingutDto(
							document, 
							false, 
							false));
			
		}
		return documentsDto;
	}

	public PaginaDto<DocumentDto> cercaDocumentsExpedient(
			ExpedientEntity expedient,
			String text,
			Integer pagina,
			Integer itemsPerPagina) {
		ConsultaResultat resultat = pluginHelper.arxiuDocumentCercaExpedient(
				expedient.getEntitat().getCodi(),
				expedient.getArxiuUuid(),
				text,
				pagina,
				itemsPerPagina);

		List<DocumentDto> documents = new ArrayList<DocumentDto>();
		Set<Long> documentsIds = new HashSet<Long>();
		if (resultat.getResultats() != null) {
			for (ContingutArxiu contingutArxiu : resultat.getResultats()) {
				for (DocumentEntity document : documentRepository.findByArxiuUuidAndEsborrat(contingutArxiu.getIdentificador(), 0)) {
					if (document.getExpedient() == null || !document.getExpedient().getId().equals(expedient.getId())) {
						continue;
					}
					if (documentsIds.add(document.getId())) {
						documents.add(toDocumentDtoAmbCarpetesPare(document, expedient));
					}
					break;
				}
			}
		}

		int trobatsNomDescripcio = 0;
		if (pagina == null || pagina == 0) {
			String textLike = "%" + text.trim().toLowerCase().replace('*', '%') + "%";
			for (DocumentEntity document : documentRepository.findByExpedientAndNomOrDescripcioLike(expedient, textLike)) {
				if (documentsIds.add(document.getId())) {
					documents.add(toDocumentDtoAmbCarpetesPare(document, expedient));
					trobatsNomDescripcio++;
				}
			}
		}

		int numPagines = resultat.getNumPagines() != null ? resultat.getNumPagines().intValue() : 0;
		int paginaActual = resultat.getPaginaActual() != null ? resultat.getPaginaActual().intValue() : 0;

		PaginaDto<DocumentDto> paginaDto = new PaginaDto<DocumentDto>();
		paginaDto.setNumero(paginaActual);
		paginaDto.setTamany(documents.size());
		paginaDto.setTotal(numPagines);
		paginaDto.setElementsTotal((resultat.getNumRegistres() != null ? resultat.getNumRegistres().longValue() : 0L) + trobatsNomDescripcio);
		paginaDto.setPrimera(paginaActual == 0);
		paginaDto.setDarrera(numPagines == 0 || paginaActual >= numPagines - 1);
		paginaDto.setAnteriors(!paginaDto.isPrimera());
		paginaDto.setPosteriors(!paginaDto.isDarrera());
		paginaDto.setContingut(documents);
		return paginaDto;
	}

	private DocumentDto toDocumentDtoAmbCarpetesPare(DocumentEntity document, ExpedientEntity expedient) {
		DocumentDto documentDto = (DocumentDto) contingutHelper.toContingutDto(document, false, false);
		List<Long> carpetesPareIds = new ArrayList<Long>();
		ContingutEntity pare = document.getPare();
		while (pare != null && !pare.getId().equals(expedient.getId())) {
			carpetesPareIds.add(0, pare.getId());
			pare = pare.getPare();
		}
		documentDto.setCarpetesPareIds(carpetesPareIds);
		return documentDto;
	}

	public DocumentEntity findLastDocumentPujatArxiuByExtensio(List<String> contentTypes) {
		return findLastDocumentPujatArxiuByExtensio(contentTypes, null);
	}
	
	public DocumentEntity findLastDocumentPujatArxiuByExtensio(List<String> contentTypes, ArxiuEstatEnumDto arxiuEstat) {
		Pageable pageable = PageRequest.of(0, 1);
		List<DocumentEntity> l = null;
		
		if (contentTypes!=null && contentTypes.size()>0) {
			l = documentRepository.findLastByUuid(contentTypes, arxiuEstat, pageable).getContent();
		} else {
			l = documentRepository.findLastByUuid(arxiuEstat, pageable).getContent();
		}
		
		if (l!=null && l.size()>0) {
			return l.get(0);
		} else {
			return null;
		}
	}
	
	public FitxerDto convertirPdfPerFirmaClient(
			Long entitatId,
			Long id) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(id));
		logger.debug("Converteix un document en PDF per a la firma client ("
				+ "entitatId=" + entitatId + ", "
				+ "id=" + id + ")");
		DocumentEntity document = comprovarDocumentDinsExpedientAccessible(
				entitatId,
				id,
				true,
				false);
        if (!document.isFirmat()) {
            return pluginHelper.conversioConvertirPdf(
                    getFitxerAssociat(document, null),
                    null);
        } else {
            return getFitxerAssociat(document, null);
        }
	}
	
	public FitxerDto getFitxerPDF(
			Long entitatId,
			Long id) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(id));
		logger.debug("Converteix un document en PDF per a la firma client ("
				+ "entitatId=" + entitatId + ", "
				+ "id=" + id + ")");
		DocumentEntity document = comprovarDocumentDinsExpedientAccessible(
				entitatId,
				id,
				true,
				false);

        if (!document.getFitxerNom().endsWith(".pdf")) {
        	FitxerDto fitxerNoPdf = getFitxerAssociat(document, null);
            return pluginHelper.conversioConvertirPdf(fitxerNoPdf, null);
        } else {
            return getFitxerAssociat(document, null);
        }
	}
	
	public FitxerDto getImprimibleOrOriginal(Long entitatId, Long id) {
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(id));
		logger.debug("Converteix un document en PDF per a la firma client (entitatId=" + entitatId + ", id=" + id + ")");
		DocumentEntity document = comprovarDocumentDinsExpedientAccessible(entitatId, id, true, false);
		boolean digitalOrImportat = DocumentTipusEnumDto.DIGITAL.equals(document.getDocumentTipus()) || DocumentTipusEnumDto.IMPORTAT.equals(document.getDocumentTipus());
		boolean definitiuOrFirmaParcial = ArxiuEstatEnumDto.DEFINITIU.equals(document.getArxiuEstat()) || DocumentEstatEnumDto.FIRMA_PARCIAL.equals(document.getEstat());
		boolean imprimiblesNoFirmats = Boolean.parseBoolean(configHelper.getConfig(PropertyConfig.IMPRIMIBLE_NO_FIRMAT_ACTIU));
		boolean esPDF = document.getFitxerNom().endsWith(".pdf");		
		if (digitalOrImportat && (definitiuOrFirmaParcial || (imprimiblesNoFirmats && esPDF))) {
			try {
				return pluginHelper.arxiuDocumentVersioImprimible(document);
			} catch (Exception ex) {}
		}
		return getFitxerPDF(entitatId, id);		
	}
	
	public void crearEntradaDocument(
			ZipOutputStream zos,
			Long documentId, 
			Long tascaId, 
			String rolActual) throws IOException {
		DocumentEntity document = documentRepository.getReferenceById(documentId);
		
		if (tascaId == null) {
			contingutHelper.checkIfPermitted(
					documentId,
					rolActual,
					PermissionEnumDto.READ);

		} else {
			contingutHelper.comprovarDocumentPerTasca(
					tascaId,
					documentId);
		}
		
		ContingutEntity pare = document.getPare();
		List<String> estructuraCarpetes = new ArrayList<String>();
		while (pare instanceof CarpetaEntity) {
			estructuraCarpetes.add(pare.getNom());
			if (pare.getPare() instanceof CarpetaEntity)
				pare = (CarpetaEntity) pare.getPare();
			else
				pare = (ExpedientEntity) pare.getPare();
		}
		
		String ruta = "";
		Collections.reverse(estructuraCarpetes);
		for (String folder: estructuraCarpetes) {
			ruta += revisarContingutNom(folder).replace(":", "") + "/";
		}
		
		FitxerDto fitxer = getFitxerAssociat(document, null);
		String rutaDoc = ruta + revisarContingutNom(document.getNom()) + "." + FilenameUtils.getExtension(fitxer.getNom());

		contingutHelper.crearNovaEntrada(
				rutaDoc, 
				fitxer, 
				zos);
	}
	
	public FitxerDto getZipFromDocumentsIds(Long entitatId, List<Long> docsIdx) throws Exception {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ZipOutputStream zos = new ZipOutputStream(baos);
		FitxerDto resultat = new FitxerDto();
		if (docsIdx != null) {
			for (Long docId: docsIdx) {
				FitxerDto fitxer = getFitxerAssociat(docId, null);
				ZipEntry entry = new ZipEntry(revisarContingutNom(docId.toString()+"_"+fitxer.getNom()));// + "." + FilenameUtils.getExtension(fitxer.getNom()));
				entry.setSize(fitxer.getContingut().length);
				zos.putNextEntry(entry);
				zos.write(fitxer.getContingut());
				zos.closeEntry();
			}
			zos.close();

			resultat.setContingut(baos.toByteArray());
			resultat.setNom("Fitxers_"+System.currentTimeMillis()+".zip");
			resultat.setContentType("application/zip");
		}
		return resultat;
	}
	
	/** Content type dels documents que es poden combinar en un unic PDF. */
	private static final String CONTENT_TYPE_PDF = "application/pdf";
	
	/**
	 * Genera el document que agrupa els documents seleccionats per notificar-los conjuntament i
	 * l'afegeix a l'expedient.
	 *
	 * Si l'usuari no ho ha descartat i es pot concatenar ({@link #isConcatenacioPdfsPermesa(List)})
	 * es genera un unic PDF amb els documents en l'ordre rebut; en cas contrari es genera un zip amb
	 * tots els documents.
	 *
	 * El tipus de document generat es el que ha triat l'usuari, si n'hi ha; si no, el tipus
	 * NOTIFICACIO_MULTIPLE del procediment (veure
	 * {@link PropertyConfig#NOTIFICAR_MULTIPLE_TIPUS_DOC}), sempre que sigui aplicable
	 * ({@link MetaDocumentHelper#findMetaDocumentNotificacioMultipleAplicable}); si no ho es (no
	 * existeix i esta desactivat, esta inactiu o la multiplicitat ja no el permet), cal que l'usuari
	 * n'hagi triat un.
	 *
	 * @param entitatId entitat actual.
	 * @param pare contingut on penjara el document generat (l'expedient dels documents).
	 * @param documentIds documents a agrupar, en l'ordre en que s'han de combinar.
	 * @param concatenar false si l'usuari ha triat generar un zip encara que es puguin combinar.
	 * @param metaDocumentId tipus de document triat per l'usuari; null per aplicar NOTIFICACIO_MULTIPLE.
	 * @param ntiOrigen origen NTI triat per l'usuari; null per agafar el del tipus de document.
	 * @param ntiEstadoElaboracion estat d'elaboracio NTI triat per l'usuari; null per agafar el del
	 *        tipus de document.
	 * @return el document creat.
	 * @throws ValidationException si l'usuari no ha triat cap tipus de document i no hi ha cap tipus
	 *         NOTIFICACIO_MULTIPLE aplicable.
	 */
	public DocumentDto crearDocumentNotificacioMultiple(
			Long entitatId,
			ContingutEntity pare,
			List<Long> documentIds,
			boolean concatenar,
			Long metaDocumentId,
			NtiOrigenEnumDto ntiOrigen,
			DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion) throws Exception {

		ExpedientEntity expedient = pare.getExpedientPare();
		MetaDocumentEntity metaDocument = metaDocumentId != null
				? metaDocumentRepository.findById(metaDocumentId).orElseThrow(
						() -> new NotFoundException(metaDocumentId, MetaDocumentEntity.class))
				: metaDocumentHelper.findMetaDocumentNotificacioMultipleAplicable(expedient);
		if (metaDocument == null) {
			throw new ValidationException(messageHelper.getMessage("document.notificarDocuments.tipusDocument.requerit"));
		}

		FitxerDto fitxer = concatenar && isConcatenacioPdfsPermesa(documentIds)
				? concatenarDocumentsPdf(entitatId, documentIds)
				: getZipFromDocumentsIds(entitatId, documentIds);
		// Es comprova abans de crear-lo: si no, quedaria a l'expedient un document que no es pot notificar
		comprovarMidaMaximaNotificacio(fitxer.getNom(), fitxer.getContingut().length);

		MetaNodeDto metaNode = new MetaNodeDto();
		metaNode.setId(metaDocument.getId());
		DocumentDto documentDto = new DocumentDto();
		documentDto.setMetaNode(metaNode);
		documentDto.setPareId(null);
		documentDto.setDocumentTipus(getDocumentTipusNotificacioMultiple());
		documentDto.setNom(fitxer.getNom());
		documentDto.setData(new Date());
		documentDto.setNtiOrigen(ntiOrigen != null ? ntiOrigen : metaDocument.getNtiOrigen());
		documentDto.setNtiEstadoElaboracion(ntiEstadoElaboracion != null ? ntiEstadoElaboracion : metaDocument.getNtiEstadoElaboracion());
		documentDto.setFitxerNom(fitxer.getNom());
		documentDto.setFitxerContentType(fitxer.getContentType());
		documentDto.setFitxerContingut(fitxer.getContingut());
		documentDto.setFitxerTamany((long) fitxer.getContingut().length);
		documentDto.setAmbFirma(false);

		return crearDocument(entitatId, documentDto, pare, true, false, true);
	}
	
	/** Mida maxima per defecte (MB) si la propietat no esta configurada; es la mateixa que aplica NOTIB. */
	private static final int NOTIFICACIO_MIDA_MAXIMA_MB_PER_DEFECTE = 10;

	/**
	 * Comprova que un document no superi la mida maxima que accepta NOTIB
	 * ({@link PropertyConfig#NOTIB_DOCUMENT_MIDA_MAXIMA}, en MB).
	 *
	 * Els PDF que s'envien per UUID NOTIB els valida amb la mida de la versio imprimible, que es una
	 * mica mes gran que l'original; per tant, en aquests casos la comprovacio es aproximada.
	 *
	 * @param nom nom del document, per al missatge d'error.
	 * @param midaBytes mida del fitxer en bytes.
	 * @throws ValidationException si el document supera la mida maxima.
	 */
	public void comprovarMidaMaximaNotificacio(String nom, long midaBytes) {
		int midaMaximaMb = configHelper.getAsInt(PropertyConfig.NOTIB_DOCUMENT_MIDA_MAXIMA, NOTIFICACIO_MIDA_MAXIMA_MB_PER_DEFECTE);
		if (midaBytes > midaMaximaMb * 1024L * 1024L) {
			throw new ValidationException(messageHelper.getMessage(
					"document.notificacio.mida.maxima.superada",
					new Object[] {nom, String.format("%.2f", midaBytes / (1024f * 1024f)), midaMaximaMb}));
		}
	}

	/**
	 * Mida del fitxer del document en bytes. Si no s'ha guardat a la base de dades es calcula a
	 * partir del contingut.
	 */
	public long getMidaFitxer(DocumentEntity document) {
		if (document.getFitxerTamany() != null) {
			return document.getFitxerTamany();
		}
		FitxerDto fitxer = getFitxerAssociat(document, null);
		return fitxer != null && fitxer.getContingut() != null ? fitxer.getContingut().length : 0;
	}

	/**
	 * Indica si s'ha de demanar a l'usuari el tipus de document del document generat en notificar
	 * mes d'un document; si no, s'aplica el tipus NOTIFICACIO_MULTIPLE del procediment.
	 */
	public boolean isTipusDocumentNotificacioMultipleDemanat() {
		return configHelper.getAsBoolean(PropertyConfig.NOTIFICAR_MULTIPLE_TIPUS_DOC);
	}
	
	/**
	 * Tipus del document generat en notificar mes d'un document: DIGITAL si s'ha de guardar com un
	 * document mes de l'expedient, VIRTUAL si nomes ha de servir per fer la notificacio
	 * ({@link PropertyConfig#NOTIFICAR_MULTIPLE_GENERAR_DOC_VISIBLE}).
	 */
	public DocumentTipusEnumDto getDocumentTipusNotificacioMultiple() {
		return configHelper.getAsBoolean(PropertyConfig.NOTIFICAR_MULTIPLE_GENERAR_DOC_VISIBLE)
				? DocumentTipusEnumDto.DIGITAL
				: DocumentTipusEnumDto.VIRTUAL;
	}
	
	/**
	 * Indica si els documents indicats es poden combinar en un unic PDF: nomes si la concatenacio
	 * esta activada ({@link PropertyConfig#CONCATENAR_MULTIPLES_PDFS}) i tots els documents son PDF.
	 */
	public boolean isConcatenacioPdfsPermesa(List<Long> documentIds) {
		if (!configHelper.getAsBoolean(PropertyConfig.CONCATENAR_MULTIPLES_PDFS)) {
			return false;
		}
		for (Long documentId : documentIds) {
			DocumentEntity document = documentRepository.findById(documentId).orElse(null);
			if (document == null || !CONTENT_TYPE_PDF.equals(document.getFitxerContentType())) {
				return false;
			}
		}
		return true;
	}
	
	/**
	 * Combina en un unic PDF les versions imprimibles dels documents indicats, respectant l'ordre
	 * de la llista.
	 *
	 * Els documents origen no es poden tancar fins despres de guardar el resultat: PDFBox llegeix
	 * el seu contingut de forma diferida mentre escriu el document combinat.
	 */
	public FitxerDto concatenarDocumentsPdf(Long entitatId, List<Long> documentIds) throws IOException {
		PDFMergerUtility merger = new PDFMergerUtility();
		List<PDDocument> origens = new ArrayList<PDDocument>();
		try (PDDocument resultat = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			for (Long documentId : documentIds) {
				FitxerDto fitxer = getImprimibleOrOriginal(entitatId, documentId);
				PDDocument origen = PDDocument.load(fitxer.getContingut());
				origens.add(origen);
				merger.appendDocument(resultat, origen);
			}
			resultat.save(baos);
			FitxerDto concatenat = new FitxerDto();
			concatenat.setNom("notificacio_" + System.currentTimeMillis() + ".pdf");
			concatenat.setContentType(CONTENT_TYPE_PDF);
			concatenat.setContingut(baos.toByteArray());
			return concatenat;
		} finally {
			for (PDDocument origen : origens) {
				try {
					origen.close();
				} catch (IOException ex) {
					logger.warn("No s'ha pogut tancar un dels documents PDF concatenats", ex);
				}
			}
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void procesarDocumentImportacioNewTransaction(
			Long entitatId,
    		Long expedientId,
            Document documentArxiu,
            FitxerDto fitxer,
            ProgresImportacioSgdDto progress,
            ImportacioRegistreParamsDto params) {
		
        ContingutEntity pareActual = contingutHelper.comprovarContingutDinsExpedientModificable(
        		entitatId,
                expedientId,
                false,
                false, 
                false, 
                false, 
                false, 
                true, 
                null);
        
		boolean usingNumeroRegistre = TipusImportEnumDto.NUMERO_REGISTRE.equals(params.getTipusImportacio());
		String numeroRegistre = params.getNumeroRegistre();
		
		DestinacioImportacio desti = resoldreDestinacio(
        		entitatId, 
        		params, 
        		pareActual, 
        		progress);
		
		ContingutEntity contenidor = desti.getContenidor();
		ExpedientEntity expedient = desti.getExpedient();
		String tituloDoc = (String) documentArxiu.getMetadades().getMetadadaAddicional("tituloDoc");
        String nomDocument = (tituloDoc != null && TipusImportEnumDto.NUMERO_REGISTRE.equals(params.getTipusImportacio()))
                ? formatTitulo(tituloDoc, params.getNumeroRegistre())
                : documentArxiu.getNom();
        nomDocument = nomDocument.trim();
        
        contingutHelper.comprovarNomValid(desti.getContenidor(), nomDocument, null, DocumentEntity.class);

        if (checkDocumentUniqueContraint(nomDocument, desti.getContenidor(), entitatId) > 0) {
            throw new DocumentAlreadyImportedException();
        }
		
        organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedient.getId()));
        MetaDocumentEntity metaDocument = metaDocumentRepository.findByMetaExpedientAndPerDefecteTrue(expedient.getMetaExpedient());
        DocumentNtiTipoFirmaEnumDto documentNtiTipoFirmaEnum = ArxiuConversions.getNtiTipoFirma(documentArxiu);
        
        DocumentEntity entity = crearDocumentDB(
                DocumentTipusEnumDto.IMPORTAT,
                documentArxiu.getNom(),
                null,
                documentArxiu.getMetadades().getDataCaptura(),
                documentArxiu.getMetadades().getDataCaptura(),
                getOrgans(documentArxiu),
                ArxiuConversions.getOrigen(documentArxiu),
                ArxiuConversions.getEstatElaboracio(documentArxiu),
                ArxiuConversions.getTipusDocumental(documentArxiu),
                metaDocument,
                contenidor,
                pareActual.getEntitat(),
                expedient,
                null,
                expedient.getArxiuUuid(),
                null,
                getDocumentFirmaTipus(documentNtiTipoFirmaEnum),
                expedient.getEstatAdditional());

        actualitzarFitxerDB(entity, fitxer);
        entity.updateNumeroRegistre(numeroRegistre);

        if (documentArxiu.getFirmes() != null && !documentArxiu.getFirmes().isEmpty()) {
            entity.updateEstat(DocumentEstatEnumDto.CUSTODIAT);
        } else {
            entity.updateEstat(DocumentEstatEnumDto.DEFINITIU);
        }
        entity.updateArxiuEstat(ArxiuEstatEnumDto.DEFINITIU);

        Document documentImportat = pluginHelper.importarDocument(expedient.getArxiuUuid(),
                documentArxiu.getIdentificador(), usingNumeroRegistre);

        entity.updateArxiu(documentImportat.getIdentificador());
        entity.updateNtiIdentificador(documentImportat.getMetadades().getIdentificador());
        entity.updateNti(
                obtenirNumeroVersioEniDocument(documentImportat.getMetadades().getVersioNti()),
                documentImportat.getMetadades().getIdentificador(),
                getOrgans(documentImportat),
                ArxiuConversions.getOrigen(documentImportat),
                ArxiuConversions.getEstatElaboracio(documentImportat),
                ArxiuConversions.getTipusDocumental(documentImportat),
                documentImportat.getMetadades().getIdentificadorOrigen(),
                documentNtiTipoFirmaEnum,
                ArxiuConversions.getNtiCsv(documentImportat)[0],
                ArxiuConversions.getNtiCsv(documentImportat)[1]);

        contingutLogHelper.logCreacio(entity, true, true);
    }
	
    private DestinacioImportacio resoldreDestinacio(
            Long entitatId,
            ImportacioRegistreParamsDto params,
            ContingutEntity pareActual,
            ProgresImportacioSgdDto progress) {

        ExpedientEntity expedientSuperior = ContingutTipusEnumDto.EXPEDIENT.equals(pareActual.getTipus())
                ? (ExpedientEntity) pareActual
                : pareActual.getExpedient();

        Map<String, Long> destiMap = new HashMap<>();
        if (params.getEstructuraCarpetes() != null) {
            destiMap = carpetaHelper.crearEstructuraCarpetes(entitatId,
                    params.getEstructuraCarpetes(),
                    expedientSuperior.getId(),
                    params.getDestiId());
        }

        Long destiId;
        try {
            destiId = Long.valueOf(params.getDestiId());
        } catch (NumberFormatException nfe) {
            if (!destiMap.isEmpty()) {
                destiId = Long.valueOf(destiMap.get(params.getDestiId()));
                if (progress != null) progress.addCarpetaCreada();
            } else destiId = null;
        }

        ContingutEntity destiEntity = entityComprovarHelper.comprovarContingut(destiId);

        if (destiEntity instanceof CarpetaEntity) {
            CarpetaEntity carpeta = (CarpetaEntity) destiEntity;
            carpeta.updateNumeroRegistre(params.getNumeroRegistre());
            return new DestinacioImportacio(carpeta, expedientSuperior, true);
        }

        ExpedientEntity expedient = (ExpedientEntity) destiEntity;
        expedient.updateNumeroRegistre(params.getNumeroRegistre());
        return new DestinacioImportacio(expedient, expedient, false);
    }
	
	private static final String ENI_DOCUMENT_PREFIX = "http://administracionelectronica.gob.es/ENI/XSD/v";
    private String obtenirNumeroVersioEniDocument(String versio) {
        if (versio != null && versio.startsWith(ENI_DOCUMENT_PREFIX)) {
            int indexBarra = versio.indexOf("/", ENI_DOCUMENT_PREFIX.length());
            return versio.substring(ENI_DOCUMENT_PREFIX.length(), indexBarra);
        }
        return null;
    }

    private String getOrgans(Document documentArxiu) {
        if (documentArxiu.getMetadades().getOrgans() == null) return null;
        return String.join(",", documentArxiu.getMetadades().getOrgans());
    }
    
	private static String revisarContingutNom(String nom) {
		if (nom == null) {
			return null;
		}
		return nom.replace("&", "&amp;").replaceAll("[\\\\/:*?\"<>|]", "_");
	}
	
    private String formatTitulo(String tituloDoc, String numeroRegistre) {
        String extension = FilenameUtils.getExtension(tituloDoc);
        if (extension != null && !extension.isEmpty()) {
            return FilenameUtils.removeExtension(tituloDoc) + " - " + numeroRegistre.replace('/', '_') + "." + extension;
        } else {
            return tituloDoc + " - " + numeroRegistre.replace('/', '_');
        }
    }
    
	private int checkDocumentUniqueContraint (String nom, ContingutEntity pare, Long entitatId) {
		EntitatEntity entitat = entitatId != null ? entityComprovarHelper.comprovarEntitat(entitatId, false, false, false, false, false) : null;
		return  contingutHelper.checkUniqueContraint(nom, pare, entitat, ContingutTipusEnumDto.DOCUMENT);
	}

    @Getter
    @Setter
    @AllArgsConstructor
    private class DestinacioImportacio {
        private ContingutEntity contenidor;
        private ExpedientEntity expedient;
        private boolean carpeta;
    }
	
	public boolean isModificacioCustodiatsActiva() {
		return configHelper.getAsBoolean(PropertyConfig.MODIFICAR_DOCUMENTS_CUSTODIATS);
	}
	public boolean isPropagarConversioDefinitiuActiu() {
		return configHelper.getAsBoolean(PropertyConfig.CONVERSIO_DEFINITIU_PROPAGAR_ARXIU);
	}
	public boolean isConversioDefinitiuActiu() {
		return configHelper.getAsBoolean(PropertyConfig.CONVERSIO_DEFINITIU);
	}
	public boolean isPropagarModificacioDefinitiusActiva() {
		return configHelper.getAsBoolean(PropertyConfig.PROPAGAR_MODIFICACIO_ARXIU);
	}
	public boolean isFirmatPujatManualmentDefinitu(){
		return configHelper.getAsBoolean(PropertyConfig.CREAR_FIRMAT_DEFINITIU);
	}
	public boolean isEnviarContingutExistentActiu(){
		return configHelper.getAsBoolean(PropertyConfig.ENVIAR_CONTINGUT_EXISTENT);
	}
    public boolean isArxiuCaib(String codiEntitat) {
        if (configHelper.getEntitatActualCodi()==null) {
            return pluginHelper.getArxiuPlugin(codiEntitat).getPlugin() instanceof ArxiuPluginCaib;
        } else {
            return pluginHelper.getArxiuPlugin().getPlugin() instanceof ArxiuPluginCaib;
        }
    }
	
	private static final Logger logger = LoggerFactory.getLogger(DocumentHelper.class);
}