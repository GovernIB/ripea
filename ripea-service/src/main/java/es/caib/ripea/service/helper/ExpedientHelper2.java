package es.caib.ripea.service.helper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.caib.plugins.arxiu.api.ContingutArxiu;
import es.caib.plugins.arxiu.api.ContingutTipus;
import es.caib.plugins.arxiu.api.Document;
import es.caib.plugins.arxiu.api.DocumentEstat;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.DocumentEnviamentInteressatEntity;
import es.caib.ripea.persistence.entity.DocumentNotificacioEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientTascaEntity;
import es.caib.ripea.persistence.entity.InteressatEntity;
import es.caib.ripea.persistence.entity.RegistreAnnexEntity;
import es.caib.ripea.persistence.repository.DocumentNotificacioRepository;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.ExecucioMassivaContingutRepository;
import es.caib.ripea.persistence.repository.ExpedientRepository;
import es.caib.ripea.persistence.repository.ExpedientTascaRepository;
import es.caib.ripea.persistence.repository.InteressatRepository;
import es.caib.ripea.persistence.repository.RegistreAnnexRepository;
import es.caib.ripea.service.firma.DocumentFirmaServidorFirma;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.ElementTipusEnumDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaEstatDto;
import es.caib.ripea.service.intf.dto.ExecucioMassivaTipusDto;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.LogTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaExpedientTascaValidacioDto;
import es.caib.ripea.service.intf.dto.TascaEstatEnumDto;
import es.caib.ripea.service.intf.dto.ValidacioErrorDto;
import es.caib.ripea.service.intf.exception.FirmaServidorException;
import es.caib.ripea.service.intf.exception.SistemaExternException;
import es.caib.ripea.service.intf.exception.ValidationException;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.utils.Utils;

@Component
public class ExpedientHelper2 {

	@Autowired private DocumentRepository documentRepository;
	@Autowired private InteressatRepository interessatRepository;
	@Autowired private ExpedientRepository expedientRepository;
	@Autowired private RegistreAnnexRepository registreAnnexRepository;
	@Autowired private DocumentHelper documentHelper;
	@Autowired private PluginHelper pluginHelper;
	@Autowired private ContingutHelper contingutHelper;
	@Autowired private ContingutLogHelper contingutLogHelper;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private TascaHelper tascaHelper;
	@Autowired private ExpedientHelper expedientHelper;
	@Autowired private DocumentFirmaServidorFirma documentFirmaServidorFirma;
	@Autowired private AplicacioService aplicacioService;
	@Autowired private ExecucioMassivaContingutRepository execucioMassivaContingutRepository;
	@Autowired private DocumentNotificacioRepository documentNotificacioRepository;
	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private ExpedientTascaRepository expedientTascaRepository;
	@Autowired private EntityComprovarHelper entityComprovarHelper;
	@Autowired private ProcesSegonPlaHelper procesSegonPlaHelper;

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void checkIfExpedientCanBeClosed(Long entitatId, Long expedientId, Long[] documentsPerFirmar) {

		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		expedientHelper.concurrencyCheckExpedientJaTancat(expedient);
		// Un altre tancament (o un altre procés en segon pla) en curs sobre el mateix expedient. El propi procés de
		// tancament també passa per aquí, i n'està exempt.
		procesSegonPlaHelper.comprovarNoBloquejat(ElementTipusEnumDto.EXPEDIENT, expedientId);

		if (anyExecucioMassiva(expedient)) {
			throw new ValidationException("No es pot tancar un expedient amb execucions massives pendents de finalitzar");
		}
		List<ValidacioErrorDto> errorsExp = cacheHelper.findErrorsValidacioPerNode(expedient.getId());
		if (!errorsExp.isEmpty() && !entityComprovarHelper.comprovarSiEsPotTancarAmbDocumentsFaltants(expedient, errorsExp)) {
			throw new ValidationException("No es pot tancar un expedient amb errors de validació");
		}
		if (CollectionUtils.isEmpty(documentRepository.findByExpedientAndEsborrat(expedient, 0))) {
			throw new ValidationException("No es pot tancar un expedient sense cap document");
		}
		if (CollectionUtils.isNotEmpty(documentRepository.findEnProccessDeFirma(expedient))) {
			throw new ValidationException("No es pot tancar un expedient amb documents en procés de firma");
		}
		if (CollectionUtils.isNotEmpty(documentRepository.findDocumentsDePortafirmesNoCustodiats(expedient))) {
			throw new ValidationException("No es pot tancar un expedient amb documents firmats de portafirmes pendents de custodiar");
		}
		if (CollectionUtils.isNotEmpty(documentRepository.findDocumentsPendentsReintentsArxiu(expedient, contingutHelper.getArxiuMaxReintentsDocuments()))) {
			throw new ValidationException("No es pot tancar un expedient amb documents amb reintents pendents de guardar a l'arxiu");
		}

		//Validar els documents: tots els obligatoris, han de estar firmats o seleccionats per firmar
		List<DocumentEntity> documentsExpedient = documentHelper.findDocumentsNoFirmatsOAmbFirmaInvalidaONoGuardatsEnArxiu(entitatId, expedientId);
		if (documentsExpedient!=null) {
			for (DocumentEntity docmnt: documentsExpedient) {
				//Hi ha un document no firmat, que hauria de estar entre la llista de "documentsPerFirmar"
				if (docmnt.getMetaDocument().getMultiplicitat().esObligatoria() || docmnt.getAnnexAnotacioId()!=null) {
					//Comprovam si es troba a la llista
					if (documentsPerFirmar==null || documentsPerFirmar.length==0 || !Arrays.asList(documentsPerFirmar).contains(docmnt.getId())) {
						throw new ValidationException("El document "+docmnt.getNom()+" s'ha de enviar a firmar en servidor: és obligatori o pertany a una anotació.");
					}
				}
			}
		}
		
		//Validar les tasques del expedient
		List<ExpedientTascaEntity> tasquesExpedient = expedientTascaRepository.findByExpedient(expedient, null);
		if (tasquesExpedient!=null) {
			for (ExpedientTascaEntity tasca: tasquesExpedient) {
				if (!TascaEstatEnumDto.CANCELLADA.equals(tasca.getEstat())) {
					List<MetaExpedientTascaValidacioDto> validacions = tascaHelper.getValidacionsPendentsTasca(tasca.getId());
					if (validacions!=null && validacions.size()>0) {
						throw new ValidationException("No es pot tancar un expedient amb tasques que no superen les validacions definides al procediment");
					}
				}
			}
		}
	}

	//Un document, si es obligatori
	private List<DocumentEntity> getDocumentsObligatoris(List<DocumentEntity> documentsExpedient) {
		List<DocumentEntity> resultat = new ArrayList<DocumentEntity>();
		
		return resultat;
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void deleteDocumentsEsborranysArxiu(Long expedientId) {
		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		// remove eborranys in arxiu
		List<ContingutArxiu> contingutsArxiu = pluginHelper.arxiuExpedientConsultarPerUuid(expedient.getArxiuUuid()).getContinguts();
		for (ContingutArxiu contingutArxiu : contingutsArxiu) {
			if (contingutArxiu.getTipus() == ContingutTipus.DOCUMENT) {
				Document document = pluginHelper.arxiuDocumentConsultar(contingutArxiu.getIdentificador());
				if (document.getEstat() == DocumentEstat.ESBORRANY) {
					pluginHelper.arxiuDocumentEsborrar(document.getIdentificador());
				}
			}
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void deleteDocumentsNotSelectedDB(Long entitatId, Long expedientId, List<Long> documentsPerFirmar) {

		List<DocumentEntity> docsToDelete = new ArrayList<>();
		docsToDelete.addAll(findNotSelected(entitatId, expedientId, documentsPerFirmar));
		docsToDelete.addAll(documentRepository.findDeleted(expedientId));
		
		for (DocumentEntity docToDelete : docsToDelete) {
			
			if (CollectionUtils.isNotEmpty(docToDelete.getAnnexos())) {
				throw new ValidationException("S'ha trobat un document eliminat procedent d'una anotació");
			}
			
			documentHelper.deleteDefinitiu(docToDelete);
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void closeExpedientDbAndArxiu(Long expedientId, String motiu) {
		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		
		if (! isTancamentLogicActiu()) {
			expedient.updateEstat(ExpedientEstatEnumDto.TANCAT, motiu);
			expedient.updateEstatAdditional(null);
			contingutLogHelper.log(expedient, LogTipusEnumDto.TANCAMENT, null, null, false, false);
			logger.debug("Tancant expedient a l'arxiu per acció iniciada per usuari...");
			ProcesSegonPlaContext.fase(TancamentExpedientPassos.FASE_TANCAR_ARXIU, null);
			pluginHelper.arxiuExpedientTancar(expedient);
		} else {
			expedient.updateEstat(ExpedientEstatEnumDto.TANCAT, motiu, getDiesPerTancament());
			expedient.updateEstatAdditional(null);
			contingutLogHelper.log(expedient, LogTipusEnumDto.TANCAMENT_LOGIC, null, null, false, false);
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = SistemaExternException.class)
	public void closeExpedientArxiu(Long expedientId) {
		logger.debug("Tancant expedient a l'arxiu desde acció en segon pla...");		
		Optional<ExpedientEntity> expedient = expedientRepository.findById(expedientId);
		
		if (expedient.isPresent()) {
			try {
				pluginHelper.arxiuExpedientTancar(expedient.get());
				contingutLogHelper.log(expedient.get(), LogTipusEnumDto.TANCAMENT, null, null, false, false);
			} catch (SistemaExternException ex) {
				expedient.get().updataTancatProgramat();
				logger.error("Error tancant expedient [{}] a l'arxiu digital. Es programa nova data de tancament.", expedient.get().getId());
				ex.printStackTrace();
				throw ex;
			}
	
		    try {
		    	expedient.get().updateTancatData();
		    } catch (Exception e) {
		    	 logger.error("Error actualitzant data de tancament per expedient [{}]", expedient.get().getId(), e);
		    }
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void actualitzaEstatNotificacionsCaducades(Long expedientId) {
		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		List<DocumentEntity> documents = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		// Per al registre de progrés: notificacions caducades tractades
		int numNotificacions = 0;
		for (DocumentEntity document : documents) {
	        List<DocumentNotificacioEntity> notificacionsPendents = documentNotificacioRepository.findByDocumentOrderByCreatedDateDesc(document);
	        if (notificacionsPendents!=null && notificacionsPendents.size()>0) {
	            if (notificacionsPendents.get(0).isCaducada() && !notificacionsPendents.get(0).isNotificacioFinalitzada()) {
	            	numNotificacions++;
	        		if (notificacionsPendents.get(0).getDocumentEnviamentInteressats()!=null) {
	        			for (DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity: notificacionsPendents.get(0).getDocumentEnviamentInteressats()) {
	        				try {
	        					pluginHelper.notificacioConsultarIActualitzarEstat(documentEnviamentInteressatEntity);
	        				} catch (Exception ex) {
	        					logger.warn("No s'ha pogut actualitzar l'estat de la notificació "+notificacionsPendents.get(0).getNotificacioIdentificador());
	        					ProcesSegonPlaContext.avis(
	        							TancamentExpedientPassos.AVIS_NOTIFICACIO_NO_ACTUALITZADA,
	        							ProcesSegonPlaContext.params(
	        									"notificacio", Objects.toString(notificacionsPendents.get(0).getNotificacioIdentificador(), ""),
	        									"document", document.getNom()),
	        							Utils.getRootMsg(ex));
	        				}
	        			}
	        		}
	            }
	        }
        }
		if (numNotificacions == 0) {
			ProcesSegonPlaContext.resultat(TancamentExpedientPassos.RESULTAT_CAP_NOTIFICACIO, null);
		} else {
			ProcesSegonPlaContext.resultat(
					TancamentExpedientPassos.RESULTAT_NOTIFICACIONS_ACTUALITZADES,
					ProcesSegonPlaContext.params("num", String.valueOf(numNotificacions)));
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void markAllDocumentsEsborranysAsDefinitiusArxiu(Long expedientId) {
		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		// Marquem esborannys firmats com a definitius
		List<DocumentEntity> esborranysArxiu = documentRepository.findByExpedientAndArxiuEstat(
				expedient,
				ArxiuEstatEnumDto.ESBORRANY);
		
		for (DocumentEntity pendent : esborranysArxiu) {
			// Si falla, la fase queda al registre i indica quin document ha fallat
			ProcesSegonPlaContext.fase(
					TancamentExpedientPassos.FASE_MARCAR_DEFINITIU,
					ProcesSegonPlaContext.params("document", pendent.getNom()));
			documentHelper.actualitzarEstatADefinititu(pendent.getId());
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public List<DocumentEntity> findNotSelected(Long entitatId, Long expedientId, List<Long> documentsSelected) {
		
		List<DocumentEntity> esborranys = documentHelper.findDocumentsNoFirmatsOAmbFirmaInvalidaONoGuardatsEnArxiu(
				entitatId,
				expedientId);
		
		List<DocumentEntity> notSelected = new ArrayList<>();
		
		for (DocumentEntity esborrany : esborranys) {
			if (!documentsSelected.contains(esborrany.getId())) {
				notSelected.add(esborrany);
			}
		}
		
		return notSelected;
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public List<Long> reprocessarAnnexesAnotacionsAmbError(Long expedientId) {
		
		List<Long> documentsClonar = new ArrayList<Long>();
		ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
		List<RegistreAnnexEntity> annexesReprocessar = registreAnnexRepository.findDocumentsDeAnotacionesNoMogutsASerieFinal(expedient);
		// Per al registre de progrés: annexos amb error tractats i moguts a l'arxiu
		int numAnnexos = 0;
		int numMoguts = 0;

		if(annexesReprocessar!=null) {
			for (RegistreAnnexEntity ra: annexesReprocessar) {
				//El registre té errors de processament
				if (Utils.isNotEmpty(ra.getError())) {
					//Si no esta creat el document, no podem crear-lo, ja que no sabriem quin tipus ha de tenir. Això es selecciona al acceptar la anotacio.
					//La segona condició es perque no volem comprovar documents que ja ham estat clonats. Ja que el error de la anotació el mantenim.
					//i si es reintenta el tancar expedient, pot ser aquest annex ja estigui tractat i clonat (tendrá GesDocOriginalId)
					if (ra.getDocument()!=null && ra.getDocument().getGesDocOriginalId()==null) {
						numAnnexos++;
						boolean clonarDocument = false;
						//Ja ens avisa distribució, que la firma no es correcte
						if (!ra.isValidacioFirmaCorrecte()) {
							clonarDocument = true;
						} else {

							//Reintentam mourer annex al Arxiu...
							ProcesSegonPlaContext.fase(
									TancamentExpedientPassos.FASE_MOURE_ANNEX,
									ProcesSegonPlaContext.params("document", ra.getDocument().getNom()));
							Exception excepcio = expedientHelper.moveAnnexArxiu(ra.getId());

							//Novament ha donat un error al mourer el annex al arxiu.
							if (excepcio!=null) {
								clonarDocument = true;
							} else {
								numMoguts++;
								ProcesSegonPlaContext.info(
										TancamentExpedientPassos.INFO_ANNEX_MOGUT,
										ProcesSegonPlaContext.params("document", ra.getDocument().getNom()));
							}
						}

						if (clonarDocument) {
							//Afegim al document per clonar en una llista, es farà en una funcio REQUIRES_NEW posterior
							documentsClonar.add(ra.getDocument().getId());
							ProcesSegonPlaContext.avis(
									TancamentExpedientPassos.AVIS_ANNEX_FIRMA_SERVIDOR,
									ProcesSegonPlaContext.params("document", ra.getDocument().getNom()),
									ra.getError());
						}
					}
				}
			}
		}
		if (numAnnexos == 0) {
			ProcesSegonPlaContext.resultat(TancamentExpedientPassos.RESULTAT_CAP_ANNEX, null);
		} else {
			ProcesSegonPlaContext.resultat(
					TancamentExpedientPassos.RESULTAT_ANNEXOS_REPROCESSATS,
					ProcesSegonPlaContext.params(
							"num", String.valueOf(numAnnexos),
							"moguts", String.valueOf(numMoguts),
							"perFirmar", String.valueOf(documentsClonar.size())));
		}
		return documentsClonar;
	}
	
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void clonarDocumentsAmbFirmaInvalida(Long expedientId, List<DocumentEntity> documentsClonar, Long[] documentsPerFirmar) {
		if (documentsClonar!=null) {
			ExpedientEntity expedient = expedientRepository.getReferenceById(expedientId);
			for (DocumentEntity document: documentsClonar) {
				
				//Cream un document igual al anterior, pero sense les firmes.
				DocumentDto docDto = conversioTipusHelper.convertir(document, DocumentDto.class);
				docDto.setId(null);
				docDto.eliminaDadesFirma();
				docDto.setArxiuUuid(null);
				
				docDto.setNom(Utils.addSuffixToFileName(docDto.getNom(), "_copiaFirmaServidor"));
				
				//Crea un nou document a la mateixa ubicació que l'anterior, pero sense tipus (metaDocument=null) per evitar error de multiplicitat
				DocumentDto nouDocument = documentHelper.crearDocument(
						null,
						docDto,
						document.getPare(),
						false,
						false,
						true);
				
				//Relacionam els dos documents, original i clon
//				document.setDocumentClonId(nouDocument.getId());
				
				//Eliminam les dades de arxiu del document original amb errors, a arxiu hi haurà el clon
				document.eliminaDadesArxiu();
				
				//Si el document original tenia annexes amb error de processament, esborram el error
				if (document.getAnnexos()!=null) {
					for (RegistreAnnexEntity ra: document.getAnnexos()) {
						ra.updateError(null);
					}
				}
				
				//El document creat, el voldrem firmam en servidor a una passa posterior, l'afegim a la llista
				documentsPerFirmar = Utils.addElementToArray(documentsPerFirmar, nouDocument.getId());
				//Mentre que el document original, el retiram de la llista, perque no volem eliminar les firmes ni firmarlo en servidor.
				documentsPerFirmar = Utils.removeElementFromArray(documentsPerFirmar, document.getId());
			}
		}
	}
	
	/**
	 * Firma en servidor els documents seleccionats.
	 *
	 * Es firmen tots encara que algun falli (cada firma va en la seva pròpia transacció), perquè l'usuari vegi d'una
	 * vegada tot el que ha quedat pendent en lloc d'anar-ho descobrint document a document (#1903). Si n'ha fallat
	 * cap, en acabar es llança l'error i l'expedient no es tanca: si n'ha fallat un, l'excepció original; si n'han
	 * fallat més, una amb tots els documents i els seus errors.
	 */
	public void signDocumentsSelected(String motiu, List<Long> documentsPerFirmar, List<Long> documentsClonar) {
		List<FirmaServidorException> errors = new ArrayList<FirmaServidorException>();
		for (Long documentPerFirmar : documentsPerFirmar) {
			if (documentPerFirmar!=null) {
				try {
					ProcesSegonPlaContext.pas(
							TancamentExpedientPassos.FIRMAR_DOCUMENT,
							ProcesSegonPlaContext.params("document", getNomDocument(documentPerFirmar)),
							() -> documentFirmaServidorFirma.firmar(documentPerFirmar, motiu, documentsClonar));
				} catch (FirmaServidorException ex) {
					errors.add(ex);
				}
			}
		}
		if (errors.size() == 1) {
			throw errors.get(0);
		} else if (errors.size() > 1) {
			List<String> noms = new ArrayList<String>();
			List<String> missatges = new ArrayList<String>();
			for (FirmaServidorException error: errors) {
				noms.add(error.getDocumentNom());
				missatges.add(error.getDocumentNom() + ": " + error.getErrorMsg());
			}
			throw new FirmaServidorException(String.join(", ", noms), String.join("; ", missatges));
		}
	}

	private String getNomDocument(Long documentId) {
		return documentRepository.findById(documentId).map(DocumentEntity::getNom).orElse(String.valueOf(documentId));
	}
	
	private boolean isTancamentLogicActiu() {
		return Boolean.parseBoolean(aplicacioService.propertyFindByNom(PropertyConfig.TANCAMENT_LOGIC));
	}
	
	private int getDiesPerTancament() {
		String dies = aplicacioService.propertyFindByNom(PropertyConfig.TANCAMENT_LOGIC_DIES);
		
		return dies != null ? Integer.parseInt(dies) : 60;
	}

	private boolean anyExecucioMassiva(ExpedientEntity expedient) {
		List<Long> elementIds = new ArrayList<Long>();
		elementIds.add(expedient.getId());
		List<DocumentEntity> documentsExpedient = documentRepository.findByExpedientAndEsborrat(expedient, 0);
		for (DocumentEntity document: documentsExpedient) {
			elementIds.add(document.getId());
		}
		List<InteressatEntity> interessatsExpedient = interessatRepository.findByExpedient(expedient);
		for (InteressatEntity interessat: interessatsExpedient) {
			elementIds.add(interessat.getId());
		}
		//Execucions massives pendents, excepte tancament
		long pendentsCount = execucioMassivaContingutRepository.countByElementIdInAndEstatAndExecucioMassivaTipusNot(
				elementIds,
				ExecucioMassivaEstatDto.ESTAT_PENDENT,
				ExecucioMassivaTipusDto.TANCAMENT);
		return pendentsCount > 0;
	}

	private static final Logger logger = LoggerFactory.getLogger(ExpedientHelper2.class);

}
