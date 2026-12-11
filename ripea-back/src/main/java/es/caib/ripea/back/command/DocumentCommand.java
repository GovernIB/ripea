package es.caib.ripea.back.command;

import es.caib.ripea.back.command.DocumentCommand.*;
import es.caib.ripea.back.helper.ConversioTipusHelper;
import es.caib.ripea.back.validation.ArxiuNoBuit;
import es.caib.ripea.back.validation.ExpedientODocumentNom;
import es.caib.ripea.back.validation.NomDocumentNoRepetit;
import es.caib.ripea.back.validation.ValidIfSeparada;
import es.caib.ripea.service.intf.dto.*;
import javax.validation.constraints.NotEmpty;
import org.joda.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

/**
 * Command per al manteniment de documents.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */

@ArxiuNoBuit(groups = {CreateDigital.class, CreateFirmaSeparada.class})
@NomDocumentNoRepetit(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, CreateDigitalZip.class})
//@DocumentDigitalExistent(groups = {CreateDigital.class, UpdateDigital.class})
@ValidIfSeparada(groups = {CreateFirmaSeparada.class, UpdateFirmaSeparada.class})
@ExpedientODocumentNom(groups = {CreateDigital.class, UpdateDigital.class})
public class DocumentCommand extends ContenidorCommand {

	@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class})
	private DocumentTipusEnumDto documentTipus = DocumentTipusEnumDto.DIGITAL;
	@NotEmpty(groups = {CreateFisic.class, UpdateFisic.class})
	@Size(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class}, max=255)
	private String ubicacio;
	@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class, CreateDigitalZip.class})
	private Long metaNodeId;
	@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class, CreateDigitalZip.class})
	@DateTimeFormat(pattern = "dd/MM/yyyy HH:mm:ss")
	private LocalDateTime dataTime;
	private MultipartFile arxiu;
	private FitxerTemporalDto arxiuTemporal;
	private DocumentFisicOrigenEnum origen;
	private boolean ambFirma;
	private MultipartFile firma;
	private FitxerTemporalDto firmaTemporal;
	@NotNull(groups = {CreateFirmaSeparada.class, UpdateFirmaSeparada.class})
	private DocumentTipusFirmaEnumDto tipusFirma = DocumentTipusFirmaEnumDto.ADJUNT;
	private String escanejatTempId;
	private Integer resolucion;
	private String idioma;
	/*@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class})
	private Date dataCaptura;
	@NotEmpty(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class})
	@Size(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class}, max=9)
	private String ntiOrgano;*/
	@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class, CreateDigitalZip.class})
	private NtiOrigenEnumDto ntiOrigen;
	@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class, CreateDigitalZip.class})
	private DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion;
	/*@NotNull(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class})
	private DocumentNtiTipoDocumentalEnumDto ntiTipoDocumental;*/
	@Size(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class}, max=48)
	private String ntiIdDocumentoOrigen;
	private String fitxerContentType;
	private String fitxerNom;
	private byte[] fitxerContingut;
	// IPA_DOCUMENT.DESCRIPCIO és VARCHAR2(512 CHAR). El maxlength del textarea no basta: el resum per IA s'hi
	// escriu amb JS. Els salts de línia es normalitzen a \n al setter perquè la longitud validada coincideixi amb
	// la del comptador del formulari (el navegador compta cada salt com 1 caràcter però n'envia 2, \r\n).
	@Size(groups = {CreateDigital.class, CreateFisic.class, UpdateDigital.class, UpdateFisic.class, CreateDigitalZip.class}, max=512)
	private String descripcio;
	
	private boolean onlyFileSubmit = false;
	private boolean unselect = false;
	
	private DocumentEstatEnumDto estat;
	
	private boolean validacioFirmaCorrecte;
	private String validacioFirmaErrorMsg;

	private ArxiuEstatEnumDto arxiuEstat;
	
	private String estructuraCarpetesJson;
	private String destiId;
	
	public boolean isArxiuEstatDefinitu() {
		return arxiuEstat != null && arxiuEstat == ArxiuEstatEnumDto.DEFINITIU;
	}
	
	public DocumentTipusEnumDto getDocumentTipus() {
		return documentTipus;
	}
	public void setDocumentTipus(DocumentTipusEnumDto documentTipus) {
		this.documentTipus = documentTipus;
	}
	public String getUbicacio() {
		return ubicacio;
	}
	public void setUbicacio(String ubicacio) {
		this.ubicacio = ubicacio != null ? ubicacio.trim() : null;
	}
	public Long getMetaNodeId() {
		return metaNodeId;
	}
	public void setMetaNodeId(Long metaNodeId) {
		this.metaNodeId = metaNodeId;
	}
	public LocalDateTime getDataTime() {
		return dataTime;
	}
	public void setDataTime(LocalDateTime dataTime) {
		this.dataTime = dataTime;
	}
	public MultipartFile getArxiu() {
		return arxiu;
	}
	public void setArxiu(MultipartFile arxiu) {
		this.arxiu = arxiu;
	}
	public DocumentFisicOrigenEnum getOrigen() {
		return origen;
	}
	public void setOrigen(DocumentFisicOrigenEnum origen) {
		this.origen = origen;
	}
	public boolean isAmbFirma() {
		return ambFirma;
	}
	public void setAmbFirma(boolean ambFirma) {
		this.ambFirma = ambFirma;
	}
	public MultipartFile getFirma() {
		return firma;
	}
	public void setFirma(MultipartFile firma) {
		this.firma = firma;
	}
	public String getEscanejatTempId() {
		return escanejatTempId;
	}
	public void setEscanejatTempId(String escanejatTempId) {
		this.escanejatTempId = escanejatTempId != null ? escanejatTempId.trim() : null;
	}
	public String getFitxerContentType() {
		return fitxerContentType;
	}
	public void setFitxerContentType(String fitxerContentType) {
		this.fitxerContentType = fitxerContentType != null ? fitxerContentType.trim() : null;
	}
	public String getFitxerNom() {
		return fitxerNom;
	}
	public void setFitxerNom(String fitxerNom) {
		this.fitxerNom = fitxerNom != null ? fitxerNom.trim() : null;
	}
	public byte[] getFitxerContingut() {
		return fitxerContingut;
	}
	public void setFitxerContingut(byte[] fitxerContingut) {
		this.fitxerContingut = fitxerContingut;
	}
	public String getDescripcio() {
		return descripcio;
	}
	public void setDescripcio(String descripcio) {
		this.descripcio = descripcio != null ? descripcio.replaceAll("\r\n?", "\n").trim() : null;
	}
	/*public Date getDataCaptura() {
		return dataCaptura;
	}
	public void setDataCaptura(Date dataCaptura) {
		this.dataCaptura = dataCaptura != null ? dataCaptura.trim() : null;
	}
	public String getNtiOrgano() {
		return ntiOrgano;
	}
	public void setNtiOrgano(String ntiOrgano) {
		this.ntiOrgano = ntiOrgano != null ? ntiOrgano.trim() : null;
	}
	public NtiOrigenEnumDto getNtiOrigen() {
		return ntiOrigen;
	}
	public void setNtiOrigen(NtiOrigenEnumDto ntiOrigen) {
		this.ntiOrigen = ntiOrigen != null ? ntiOrigen.trim() : null;
	}*/
	public DocumentNtiEstadoElaboracionEnumDto getNtiEstadoElaboracion() {
		return ntiEstadoElaboracion;
	}
	public void setNtiEstadoElaboracion(DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion) {
		this.ntiEstadoElaboracion = ntiEstadoElaboracion;
	}
	/*public DocumentNtiTipoDocumentalEnumDto getNtiTipoDocumental() {
		return ntiTipoDocumental;
	}
	public void setNtiTipoDocumental(DocumentNtiTipoDocumentalEnumDto ntiTipoDocumental) {
		this.ntiTipoDocumental = ntiTipoDocumental != null ? ntiTipoDocumental.trim() : null;
	}*/
	public String getNtiIdDocumentoOrigen() {
		return ntiIdDocumentoOrigen;
	}
	public void setNtiIdDocumentoOrigen(String ntiIdDocumentoOrigen) {
		this.ntiIdDocumentoOrigen = ntiIdDocumentoOrigen != null ? ntiIdDocumentoOrigen.trim() : null;
	}

	public DocumentTipusFirmaEnumDto getTipusFirma() {
		return tipusFirma;
	}
	public void setTipusFirma(DocumentTipusFirmaEnumDto tipusFirma) {
		this.tipusFirma = tipusFirma;
	}
	public FitxerTemporalDto getArxiuTemporal() {
		return arxiuTemporal;
	}
	public void setArxiuTemporal(FitxerTemporalDto arxiuTemporal) {
		this.arxiuTemporal = arxiuTemporal;
	}
	
	public static DocumentCommand asCommand(DocumentDto dto) {
		DocumentCommand command = ConversioTipusHelper.convertir(
				dto,
				DocumentCommand.class);
		command.setDataTime(new LocalDateTime(dto.getDataCaptura()));
		if (dto.getPare() != null)
			command.setPareId(dto.getPare().getId());
		if (dto.getMetaNode() != null)
			command.setMetaNodeId(dto.getMetaNode().getId());
		return command;
	}
	public static DocumentDto asDto(DocumentCommand command) throws IOException, ParseException{
		DocumentDto dto = ConversioTipusHelper.convertir(
				command,
				DocumentDto.class);
		dto.setData(convertToDate(command.getDataTime()));
//		importacioDto.setDataPresentacioFormatted(convertToDateViaSqlTimestamp(command.getDataPresentacio()));	
		if (command.getArxiuTemporal() != null) {
			dto.setFitxerNom(command.getArxiuTemporal().getNom());
			dto.setFitxerContentType(command.getArxiuTemporal().getContentType());
			dto.setFitxerContingut(command.getArxiuTemporal().getBytes());
			dto.setFitxerTamany(Long.valueOf(command.getArxiuTemporal().getBytes().length));
		} else if (command.getArxiu() != null && !command.getArxiu().isEmpty()) {
			dto.setFitxerNom(command.getArxiu().getOriginalFilename());
			dto.setFitxerContentType(command.getArxiu().getContentType());
			dto.setFitxerContingut(command.getArxiu().getBytes());
			dto.setFitxerTamany(Long.valueOf(command.getArxiu().getBytes().length));
		} else {
			dto.setFitxerNom(command.getFitxerNom());
			dto.setFitxerContentType(command.getFitxerContentType());
			dto.setFitxerContingut(command.getFitxerContingut());
			dto.setFitxerTamany(command.getFitxerContingut() != null ? Long.valueOf(command.getFitxerContingut().length) : null);
		}
		
		if (command.isAmbFirma()) {
			if (command.getFirmaTemporal() != null) {
				dto.setFirmaNom(command.getFirmaTemporal().getNom());
				dto.setFirmaContentType(command.getFirmaTemporal().getContentType());
				dto.setFirmaContingut(command.getFirmaTemporal().getBytes());
			} else if (command.getArxiu() != null && !command.getArxiu().isEmpty()) {
				dto.setFirmaNom(command.getFirma().getOriginalFilename());
				dto.setFirmaContentType(command.getFirma().getContentType());
				dto.setFirmaContingut(command.getFirma().getBytes());
			} else if ((command.getArxiu() == null || command.getArxiu().isEmpty())){
				dto.setFirmaNom(command.getFitxerNom());
				dto.setFirmaContentType(command.getFitxerContentType());
				dto.setFirmaContingut(command.getFitxerContingut());
			}
		}

//		else {
//			dto.setFitxerNom(command.getFitxerNom());
//			dto.setFitxerContentType(command.getFitxerContentType());
//			dto.setFitxerContingut(command.getFitxerContingut());
//		}
		
		dto.setFirmaSeparada(command.getTipusFirma() == DocumentTipusFirmaEnumDto.SEPARAT ? true : false);

		if (command.getMetaNodeId() != null) {
			MetaDocumentDto metaDocument = new MetaDocumentDto();
			metaDocument.setId(command.getMetaNodeId());
			dto.setMetaNode(metaDocument);
		}
		dto.setIdioma(command.getIdioma());
		dto.setResolucion(command.getResolucion());
		
		dto.setScanned(command.getOrigen() == DocumentFisicOrigenEnum.ESCANER);
		
		try {
			if (command.getEstructuraCarpetesJson() != null) {
				ObjectMapper objectMapper = new ObjectMapper();
				List<ArbreJsonDto> listCarpetes = objectMapper.readValue(command.getEstructuraCarpetesJson(), new TypeReference<List<ArbreJsonDto>>(){});
				dto.setEstructuraCarpetes(new HashSet<ArbreJsonDto>(listCarpetes));
			}
		} catch (IOException ex) {
			throw new JsonMappingException("Hi ha hagut un error en la conversió del json de jstree a List<ArbreJsonDto>", ex);
		}
		
		return dto;
	}

	public boolean isOnlyFileSubmit() {
		return onlyFileSubmit;
	}
	public void setOnlyFileSubmit(boolean onlyFileSubmit) {
		this.onlyFileSubmit = onlyFileSubmit;
	}
	public FitxerTemporalDto getFirmaTemporal() {
		return firmaTemporal;
	}
	public void setFirmaTemporal(FitxerTemporalDto firmaTemporal) {
		this.firmaTemporal = firmaTemporal;
	}
	public boolean isUnselect() {
		return unselect;
	}
	public void setUnselect(boolean unselect) {
		this.unselect = unselect;
	}

	public NtiOrigenEnumDto getNtiOrigen() {
		return ntiOrigen;
	}
	public void setNtiOrigen(NtiOrigenEnumDto ntiOrigen) {
		this.ntiOrigen = ntiOrigen;
	}


	public interface CreateDigital {}
	public interface UpdateDigital {}
	public interface CreateFisic {}
	public interface UpdateFisic {}
	public interface CreateDigitalZip {}
	
	public interface CreateFirmaSeparada {}
	public interface UpdateFirmaSeparada {}
	
	public enum DocumentFisicOrigenEnum {
		DISC,
		ESCANER
	}
	
	public DocumentEstatEnumDto getEstat() {
		return estat;
	}
	public void setEstat(DocumentEstatEnumDto estat) {
		this.estat = estat;
	}
	private static Date convertToDate(LocalDateTime dateToConvert) throws ParseException {
		return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").parse(dateToConvert.toString("dd/MM/yyyy HH:mm:ss"));
	}
	public boolean isValidacioFirmaCorrecte() {
		return validacioFirmaCorrecte;
	}
	public void setValidacioFirmaCorrecte(boolean validacioFirmaCorrecte) {
		this.validacioFirmaCorrecte = validacioFirmaCorrecte;
	}
	public String getValidacioFirmaErrorMsg() {
		return validacioFirmaErrorMsg;
	}
	public void setValidacioFirmaErrorMsg(String validacioFirmaErrorMsg) {
		this.validacioFirmaErrorMsg = validacioFirmaErrorMsg;
	}
	public ArxiuEstatEnumDto getArxiuEstat() {
		return arxiuEstat;
	}
	public void setArxiuEstat(ArxiuEstatEnumDto arxiuEstat) {
		this.arxiuEstat = arxiuEstat;
	}

	public Integer getResolucion() {
		return resolucion;
	}

	public void setResolucion(Integer resolucion) {
		this.resolucion = resolucion;
	}

	public String getIdioma() {
		return idioma;
	}

	public void setIdioma(String idioma) {
		this.idioma = idioma;
	}

	public String getEstructuraCarpetesJson() {
		return estructuraCarpetesJson;
	}

	public void setEstructuraCarpetesJson(String estructuraCarpetesJson) {
		this.estructuraCarpetesJson = estructuraCarpetesJson != null ? estructuraCarpetesJson.trim() : null;
	}

	public String getDestiId() {
		return destiId;
	}

	public void setDestiId(String destiId) {
		this.destiId = destiId;
	}

	
}
