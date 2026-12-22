package es.caib.ripea.service.helper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.fundaciobit.plugins.validatesignature.api.IValidateSignaturePlugin;
import org.fundaciobit.plugins.validatesignature.api.SignatureDetailInfo;
import org.fundaciobit.plugins.validatesignature.api.SignatureRequestedInformation;
import org.fundaciobit.plugins.validatesignature.api.TimeStampInfo;
import org.fundaciobit.plugins.validatesignature.api.ValidateSignatureRequest;
import org.fundaciobit.plugins.validatesignature.api.ValidateSignatureResponse;
import org.fundaciobit.plugins.validatesignature.api.ValidationStatus;
import org.fundaciobit.pluginsib.validatecertificate.InformacioCertificat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.base.Strings;
import com.itextpdf.text.pdf.AcroFields;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.tool.xml.Experimental;

import es.caib.comanda.model.management.Avis;
import es.caib.comanda.model.management.AvisTipus;
import es.caib.comanda.model.management.Tasca;
import es.caib.comanda.model.management.TascaEstat;
import es.caib.comanda.model.server.monitoring.EstatSalutEnum;
import es.caib.comanda.service.management.ApiException;
import es.caib.distribucio.rest.client.integracio.domini.Annex;
import es.caib.distribucio.rest.client.integracio.domini.AnotacioRegistreEntrada;
import es.caib.distribucio.rest.client.integracio.domini.AnotacioRegistreId;
import es.caib.distribucio.rest.client.integracio.domini.Estat;
import es.caib.distribucio.rest.client.integracio.domini.NtiEstadoElaboracion;
import es.caib.distribucio.rest.client.integracio.domini.NtiOrigen;
import es.caib.distribucio.rest.client.integracio.domini.NtiTipoDocumento;
import es.caib.plugins.arxiu.api.Carpeta;
import es.caib.plugins.arxiu.api.ConsultaFiltre;
import es.caib.plugins.arxiu.api.ConsultaOperacio;
import es.caib.plugins.arxiu.api.ConsultaResultat;
import es.caib.plugins.arxiu.api.ContingutArxiu;
import es.caib.plugins.arxiu.api.Document;
import es.caib.plugins.arxiu.api.DocumentContingut;
import es.caib.plugins.arxiu.api.DocumentEstat;
import es.caib.plugins.arxiu.api.DocumentExtensio;
import es.caib.plugins.arxiu.api.DocumentFormat;
import es.caib.plugins.arxiu.api.DocumentMetadades;
import es.caib.plugins.arxiu.api.DocumentRepositori;
import es.caib.plugins.arxiu.api.DocumentTipusAddicional;
import es.caib.plugins.arxiu.api.Expedient;
import es.caib.plugins.arxiu.api.ExpedientEstat;
import es.caib.plugins.arxiu.api.ExpedientMetadades;
import es.caib.plugins.arxiu.api.Firma;
import es.caib.plugins.arxiu.api.FirmaTipus;
import es.caib.plugins.arxiu.api.IArxiuPlugin;
import es.caib.plugins.arxiu.caib.ArxiuConversioHelper;
import es.caib.plugins.arxiu.caib.ArxiuPluginCaib;
import es.caib.ripea.persistence.entity.CarpetaEntity;
import es.caib.ripea.persistence.entity.ContingutEntity;
import es.caib.ripea.persistence.entity.DispositiuEnviamentEntity;
import es.caib.ripea.persistence.entity.DocumentEntity;
import es.caib.ripea.persistence.entity.DocumentEnviamentInteressatEntity;
import es.caib.ripea.persistence.entity.DocumentNotificacioEntity;
import es.caib.ripea.persistence.entity.DocumentPortafirmesEntity;
import es.caib.ripea.persistence.entity.DocumentViaFirmaEntity;
import es.caib.ripea.persistence.entity.EntitatEntity;
import es.caib.ripea.persistence.entity.ExpedientEntity;
import es.caib.ripea.persistence.entity.ExpedientPeticioEntity;
import es.caib.ripea.persistence.entity.ExpedientTascaEntity;
import es.caib.ripea.persistence.entity.FluxFirmaUsuariEntity;
import es.caib.ripea.persistence.entity.InteressatAdministracioEntity;
import es.caib.ripea.persistence.entity.InteressatEntity;
import es.caib.ripea.persistence.entity.InteressatPersonaFisicaEntity;
import es.caib.ripea.persistence.entity.InteressatPersonaJuridicaEntity;
import es.caib.ripea.persistence.entity.MetaDadaEntity;
import es.caib.ripea.persistence.entity.MetaDocumentEntity;
import es.caib.ripea.persistence.entity.MetaDocumentFluxPortafibEntity;
import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.OrganGestorEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import es.caib.ripea.persistence.repository.DocumentEnviamentInteressatRepository;
import es.caib.ripea.persistence.repository.DocumentPortafirmesRepository;
import es.caib.ripea.persistence.repository.DocumentRepository;
import es.caib.ripea.persistence.repository.EntitatRepository;
import es.caib.ripea.persistence.repository.ExpedientPeticioRepository;
import es.caib.ripea.persistence.repository.FluxFirmaUsuariRepository;
import es.caib.ripea.persistence.repository.MetaDocumentFluxPortafibRepository;
import es.caib.ripea.persistence.repository.UsuariRepository;
import es.caib.ripea.plugin.PropertiesHelper;
import es.caib.ripea.plugin.RipeaAbstractPluginProperties;
import es.caib.ripea.plugin.SistemaExternNoTrobatException;
import es.caib.ripea.plugin.comanda.ComandaCaibPlugin;
import es.caib.ripea.plugin.comanda.ComandaResultatListener;
import es.caib.ripea.plugin.conversio.ConversioArxiu;
import es.caib.ripea.plugin.conversio.ConversioPlugin;
import es.caib.ripea.plugin.dadesext.ComunitatAutonoma;
import es.caib.ripea.plugin.dadesext.DadesExternesPlugin;
import es.caib.ripea.plugin.dadesext.Municipi;
import es.caib.ripea.plugin.dadesext.Pais;
import es.caib.ripea.plugin.dadesext.Provincia;
import es.caib.ripea.plugin.digitalitzacio.DigitalitzacioPerfil;
import es.caib.ripea.plugin.digitalitzacio.DigitalitzacioPlugin;
import es.caib.ripea.plugin.digitalitzacio.DigitalitzacioResultat;
import es.caib.ripea.plugin.digitalitzacio.DigitalitzacioTransaccioResposta;
import es.caib.ripea.plugin.distribucio.DistribucioPlugin;
import es.caib.ripea.plugin.firmaservidor.FirmaServidorPlugin;
import es.caib.ripea.plugin.firmaservidor.SignaturaResposta;
import es.caib.ripea.plugin.firmaweb.FirmaWebPlugin;
import es.caib.ripea.plugin.gesdoc.GestioDocumentalPlugin;
import es.caib.ripea.plugin.notificacio.EntregaPostalTipus;
import es.caib.ripea.plugin.notificacio.EntregaPostalViaTipus;
import es.caib.ripea.plugin.notificacio.Enviament;
import es.caib.ripea.plugin.notificacio.EnviamentTipus;
import es.caib.ripea.plugin.notificacio.Notificacio;
import es.caib.ripea.plugin.notificacio.NotificacioPlugin;
import es.caib.ripea.plugin.notificacio.Persona;
import es.caib.ripea.plugin.notificacio.RespostaConsultaEstatEnviament;
import es.caib.ripea.plugin.notificacio.RespostaConsultaEstatNotificacio;
import es.caib.ripea.plugin.notificacio.RespostaEnviar;
import es.caib.ripea.plugin.notificacio.RespostaJustificantEnviamentNotib;
import es.caib.ripea.plugin.portafirmes.PortafirmesCarrec;
import es.caib.ripea.plugin.portafirmes.PortafirmesDocument;
import es.caib.ripea.plugin.portafirmes.PortafirmesDocumentTipus;
import es.caib.ripea.plugin.portafirmes.PortafirmesFluxBloc;
import es.caib.ripea.plugin.portafirmes.PortafirmesFluxInfo;
import es.caib.ripea.plugin.portafirmes.PortafirmesFluxResposta;
import es.caib.ripea.plugin.portafirmes.PortafirmesFluxReviser;
import es.caib.ripea.plugin.portafirmes.PortafirmesFluxSigner;
import es.caib.ripea.plugin.portafirmes.PortafirmesIniciFluxResposta;
import es.caib.ripea.plugin.portafirmes.PortafirmesPlugin;
import es.caib.ripea.plugin.portafirmes.PortafirmesPrioritatEnum;
import es.caib.ripea.plugin.procediment.ProcedimentPlugin;
import es.caib.ripea.plugin.registre.RegistrePlugin;
import es.caib.ripea.plugin.registre.RespostaConsultaRegistre;
import es.caib.ripea.plugin.summarize.SummarizePlugin;
import es.caib.ripea.plugin.unitat.NodeDir3;
import es.caib.ripea.plugin.unitat.UnitatOrganitzativa;
import es.caib.ripea.plugin.unitat.UnitatsOrganitzativesPlugin;
import es.caib.ripea.plugin.usuari.DadesUsuari;
import es.caib.ripea.plugin.usuari.DadesUsuariPlugin;
import es.caib.ripea.plugin.validacio.ValidaSignaturaResposta;
import es.caib.ripea.plugin.validacio.ValidacioSignaturaPlugin;
import es.caib.ripea.plugin.viafirma.ViaFirmaDispositiu;
import es.caib.ripea.plugin.viafirma.ViaFirmaDocument;
import es.caib.ripea.plugin.viafirma.ViaFirmaParams;
import es.caib.ripea.plugin.viafirma.ViaFirmaPlugin;
import es.caib.ripea.plugin.viafirma.ViaFirmaResponse;
import es.caib.ripea.plugin.viafirma.ViaFirmaTipusDestinatari;
import es.caib.ripea.service.intf.config.PropertyConfig;
import es.caib.ripea.service.intf.dto.AmpliarPlazoForm;
import es.caib.ripea.service.intf.dto.ArbreDto;
import es.caib.ripea.service.intf.dto.ArbreNodeDto;
import es.caib.ripea.service.intf.dto.ArxiuEstatEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaDetallDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaPerfilEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuFirmaTipusEnumDto;
import es.caib.ripea.service.intf.dto.ArxiuOperacioEnumDto;
import es.caib.ripea.service.intf.dto.ContingutTipusEnumDto;
import es.caib.ripea.service.intf.dto.DiagnosticFiltreDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioEstatDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioPerfilDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioResultatDto;
import es.caib.ripea.service.intf.dto.DigitalitzacioTransaccioRespostaDto;
import es.caib.ripea.service.intf.dto.DocumentDto;
import es.caib.ripea.service.intf.dto.DocumentEnviamentInteressatDto;
import es.caib.ripea.service.intf.dto.DocumentEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentFirmaTipusEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioDto;
import es.caib.ripea.service.intf.dto.DocumentNotificacioEstatEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNtiEstadoElaboracionEnumDto;
import es.caib.ripea.service.intf.dto.DocumentNtiTipoFirmaEnumDto;
import es.caib.ripea.service.intf.dto.DocumentTipusEnumDto;
import es.caib.ripea.service.intf.dto.EntitatDto;
import es.caib.ripea.service.intf.dto.EntregaPostalTipusEnum;
import es.caib.ripea.service.intf.dto.ExpedientEstatEnumDto;
import es.caib.ripea.service.intf.dto.FirmaResultatDto;
import es.caib.ripea.service.intf.dto.FitxerDto;
import es.caib.ripea.service.intf.dto.GenericDto;
import es.caib.ripea.service.intf.dto.ImportacioRegistreParamsDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioDto;
import es.caib.ripea.service.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.ripea.service.intf.dto.InteressatTipusEnumDto;
import es.caib.ripea.service.intf.dto.LogObjecteTipusEnumDto;
import es.caib.ripea.service.intf.dto.LogTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDocumentFirmaSequenciaTipusEnumDto;
import es.caib.ripea.service.intf.dto.MetaDocumentPerDefecteEnumDto;
import es.caib.ripea.service.intf.dto.MunicipiDto;
import es.caib.ripea.service.intf.dto.NivellAdministracioDto;
import es.caib.ripea.service.intf.dto.NtiOrigenEnumDto;
import es.caib.ripea.service.intf.dto.PaisDto;
import es.caib.ripea.service.intf.dto.PortafirmesCarrecDto;
import es.caib.ripea.service.intf.dto.PortafirmesDocumentTipusDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxEstatDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxInfoDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxRespostaDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxReviserDto;
import es.caib.ripea.service.intf.dto.PortafirmesFluxSignerDto;
import es.caib.ripea.service.intf.dto.PortafirmesIniciFluxRespostaDto;
import es.caib.ripea.service.intf.dto.ProcedimentDto;
import es.caib.ripea.service.intf.dto.ProvinciaDto;
import es.caib.ripea.service.intf.dto.RespostaAmpliarPlazo;
import es.caib.ripea.service.intf.dto.Resum;
import es.caib.ripea.service.intf.dto.SignatureInfoDto;
import es.caib.ripea.service.intf.dto.TascaEstatEnumDto;
import es.caib.ripea.service.intf.dto.TipusClassificacioEnumDto;
import es.caib.ripea.service.intf.dto.TipusDocumentalDto;
import es.caib.ripea.service.intf.dto.TipusImportEnumDto;
import es.caib.ripea.service.intf.dto.TipusViaDto;
import es.caib.ripea.service.intf.dto.UnitatOrganitzativaDto;
import es.caib.ripea.service.intf.dto.UsuariAnotacioDto;
import es.caib.ripea.service.intf.dto.UsuariDto;
import es.caib.ripea.service.intf.dto.ValidacioErrorDto;
import es.caib.ripea.service.intf.dto.ViaFirmaDispositiuDto;
import es.caib.ripea.service.intf.dto.config.ConfigDto;
import es.caib.ripea.service.intf.exception.NotFoundException;
import es.caib.ripea.service.intf.exception.SistemaExternException;
import es.caib.ripea.service.intf.model.sse.NotificacioEstatCanviatEvent;
import es.caib.ripea.service.intf.service.AplicacioService;
import es.caib.ripea.service.intf.utils.DateUtil;
import es.caib.ripea.service.intf.utils.Utils;
import io.micrometer.core.instrument.Timer;

@Component
public class PluginHelper {

	public static final String GESDOC_AGRUPACIO_ANOTACIONS_REGISTRE_DOC_TMP = "anotacions_registre_doc_tmp";
	public static final String GESDOC_AGRUPACIO_ANOTACIONS_REGISTRE_FIR_TMP = "anotacions_registre_fir_tmp";
	public static final String GESDOC_AGRUPACIO_CERTIFICACIONS = "certificacions";
	public static final String GESDOC_AGRUPACIO_NOTIFICACIONS = "notificacions";
	public static final String GESDOC_AGRUPACIO_DOCS_FIRMATS_PORTAFIB = "docsFirmats"; //documents signed by portafib that haven't been saved in arxiu
	public static final String GESDOC_AGRUPACIO_DOCS_ADJUNTS = "docsAdjunts"; // documents adjunts when creating document that haven't been saved in arxiu
	public static final String GESDOC_AGRUPACIO_DOCS_ORIGINALS = "docsOriginals"; // documents amb firma inválida
	public static final String GESDOC_AGRUPACIO_DOCS_ESBORRANYS = "docsEsborranys"; // firma separada of documents which are saved in arxiu as esborannys

	private DadesUsuariPlugin dadesUsuariPlugin;
	private Map<String, UnitatsOrganitzativesPlugin> unitatsOrganitzativesPlugins = new HashMap<>();
	private Map<String, PortafirmesPlugin> portafirmesPlugins = new HashMap<>();
	private Map<String, DigitalitzacioPlugin> digitalitzacioPlugins = new HashMap<>();
	private Map<String, ConversioPlugin> conversioPlugins = new HashMap<>();
	private Map<String, DadesExternesPlugin> dadesExternesPlugins = new HashMap<>();
	private Map<String, DadesExternesPlugin> dadesExternesPinbalPlugins = new HashMap<>();
	private Map<String, IArxiuPluginWrapper> arxiuPlugins = new HashMap<>();
	private Map<String, IArxiuPluginWrapper> conCSVPlugins = new HashMap<>();
	private Map<String, IValidateSignaturePluginWrapper> validaSignaturaPlugins = new HashMap<>();
	private Map<String, ValidacioSignaturaPlugin> validaSignaturaAgilPlugins = new HashMap<>();
	private Map<String, NotificacioPlugin> notificacioPlugins = new HashMap<>();
	private Map<String, GestioDocumentalPlugin> gestioDocumentalPlugins = new HashMap<>();
	private Map<String, FirmaServidorPlugin> firmaServidorPlugins = new HashMap<>();
	private Map<String, ViaFirmaPlugin> viaFirmaPlugins = new HashMap<>();
	private Map<String, ProcedimentPlugin> procedimentPlugins = new HashMap<>();
	private Map<String, FirmaWebPlugin> firmaSimpleWebPlugins = new HashMap<>();
	private Map<String, SummarizePlugin> summarizePlugins = new HashMap<>();
	private Map<String, DistribucioPlugin> distribucioPlugins = new HashMap<>();
	private Map<String, ComandaCaibPlugin> comandaPlugins = new HashMap<>();
	private Map<String, RegistrePlugin> registrePlugins = new HashMap<>();

	@Autowired private ConversioTipusHelper conversioTipusHelper;
	@Autowired private IntegracioHelper integracioHelper;
	@Autowired private DocumentHelper documentHelper;
	@Autowired private DadesExternesHelper dadesExternesHelper;
	@Autowired private AplicacioService aplicacioService;
	@Autowired private UnitatOrganitzativaHelper unitatOrganitzativaHelper;
	@Autowired private ConfigHelper configHelper;
	@Autowired private PinbalHelper pinbalHelper;
	@Autowired private OrganGestorHelper organGestorHelper;
	@Autowired private CacheHelper cacheHelper;
	@Autowired private EventHelper eventHelper;
	@Autowired private ContingutLogHelper contingutLogHelper;
	@Autowired private MetaDocumentHelper metaDocumentHelper;
	@Autowired private EmailHelper emailHelper;
	@Autowired private ContingutHelper contingutHelper;
	@Autowired private DocumentNotificacioHelper documentNotificacioHelper;
	@Autowired private ApplicationHelper applicationHelper;
	@Autowired private MessageHelper messageHelper;
	@Autowired private DocumentEnviamentInteressatRepository documentEnviamentInteressatRepository;
	@Autowired private ExpedientPeticioRepository expedientPeticioRepository;
	@Autowired private FluxFirmaUsuariRepository fluxFirmaUsuariRepository;
	@Autowired private MetaDocumentFluxPortafibRepository metaDocumentFluxPortafibRepository;
	@Autowired private UsuariRepository usuariRepository;
	@Autowired private DocumentPortafirmesRepository documentPortafirmesRepository;
	@Autowired private DocumentRepository documentRepository;
	@Autowired private EntitatRepository entitatRepository;

	public List<String> rolsUsuariFindAmbCodi(String usuariCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta rols a partir del codi d'usuari";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi", usuariCodi);
		DadesUsuariPlugin dadesUsuariPlugin = getDadesUsuariPlugin();
		String endpoint = dadesUsuariPlugin.getEndpointURL();

		try {
			List<String> rolsDisponibles = dadesUsuariPlugin.findRolsAmbCodi(usuariCodi.toLowerCase());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return rolsDisponibles;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades d'usuari";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, errorDescripcio, ex);
		}
	}

	public DadesUsuari dadesUsuariFindAmbCodi(String usuariCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta d'usuari amb codi";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi", usuariCodi);
		DadesUsuariPlugin dadesUsuariPlugin = getDadesUsuariPlugin();
		String endpoint = dadesUsuariPlugin.getEndpointURL();

		try {
			DadesUsuari dadesUsuari = dadesUsuariPlugin.findAmbCodi(usuariCodi.toLowerCase());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return dadesUsuari;
		} catch (SistemaExternNoTrobatException snte) {
			String errorDescripcio = "No s'ha trobat cap usuari al sistema extern";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					snte);
			return null;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades d'usuari";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, errorDescripcio, ex);
		}
	}

	public List<DadesUsuari> dadesUsuariFindAmbGrup(String grupCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta d'usuaris d'un grup";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("grup", grupCodi);
		DadesUsuariPlugin dadesUsuariPlugin = getDadesUsuariPlugin();
		String endpoint = dadesUsuariPlugin.getEndpointURL();

		try {
			List<DadesUsuari> dadesUsuari = dadesUsuariPlugin.findAmbGrup(
					grupCodi);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return dadesUsuari;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades d'usuari";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, errorDescripcio, ex);
		}
	}

	public List<DadesUsuari> findAmbFiltre(String filtre) throws SistemaExternException {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta d'usuaris d'un filtre";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("filtre", filtre);
		DadesUsuariPlugin dadesUsuariPlugin = getDadesUsuariPlugin();
		String endpoint = dadesUsuariPlugin.getEndpointURL();

		try {
			List<DadesUsuari> dadesUsuari = dadesUsuariPlugin.findAmbFiltre(filtre);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return dadesUsuari;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades d'usuari";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_USUARIS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dadesUsuari", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, errorDescripcio, ex);
		}
	}

	public Map<String, NodeDir3> getOrganigramaOrganGestor(String codiDir3) throws SistemaExternException {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Obtenir organigrama per entitat";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("Codi Dir3 de l'entitat", codiDir3);
		Map<String, NodeDir3> organigrama = null;
		UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin();
		String endpoint = unitatsOrganitzativesPlugin.getEndpointURL();

		try {
			organigrama = unitatsOrganitzativesPlugin.organigrama(codiDir3);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return organigrama;
		} catch (Exception ex) {
			String errorDescripcio = "Error al obtenir l'organigrama per entitat";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorDescripcio, ex);
		}
	}

	public List<UnitatOrganitzativa> unitatsOrganitzativesFindByPare(
			String pareCodi,
			Date dataActualitzacio,
			Date dataSincronitzacio) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta llista d'unitats donat un pare";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("unitatPare",pareCodi);
		accioParams.put("fechaActualizacion",dataActualitzacio == null ? null : dataActualitzacio.toString());
		accioParams.put("fechaSincronizacion",dataSincronitzacio == null ? null : dataSincronitzacio.toString());

		List<UnitatOrganitzativa> unitatsOrganitzatives = null;
		UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin();
		String endpoint = unitatsOrganitzativesPlugin.getEndpointURL();

		try {
			unitatsOrganitzatives = unitatsOrganitzativesPlugin.findAmbPare(
					pareCodi,
					dataActualitzacio,
					dataSincronitzacio);

			removeUnitatsSubstitutedByItself(unitatsOrganitzatives);

		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'unitats organitzatives";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorDescripcio, ex);
		}

		if (unitatsOrganitzatives == null || unitatsOrganitzatives.isEmpty()) {
			try {
				unitatsOrganitzativesPlugin.findAmbCodi(pareCodi);
			} catch (Exception e) {
				String errorMissatge = "No s'ha trobat la unitat organitzativa llistat (codi=" + pareCodi + ")";
				integracioHelper.addAccioError(
						IntegracioHelper.INTCODI_UNITATS,
						accioDescripcio,
						endpoint,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						errorMissatge,
						null);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
				throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorMissatge);
			}
		}

		integracioHelper.addAccioOk(
				IntegracioHelper.INTCODI_UNITATS,
				accioDescripcio,
				endpoint,
				accioParams,
				IntegracioAccioTipusEnumDto.ENVIAMENT,
				System.currentTimeMillis() - t0);
		applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		return unitatsOrganitzatives;
	}

	/**
	 * Remove from list unitats that are substituted by itself for example if
	 * webservice returns two elements:
	 *
	 * UnitatOrganitzativa(codi=A00000010, estat=E, historicosUO=[A00000010])
	 * UnitatOrganitzativa(codi=A00000010, estat=V, historicosUO=null)
	 *
	 * then remove the first one. That way this transition can be treated by
	 * application the same way as transition CANVI EN ATRIBUTS
	 */
	private void removeUnitatsSubstitutedByItself(
			List<UnitatOrganitzativa> unitatsOrganitzatives) {
		if (CollectionUtils.isNotEmpty(
				unitatsOrganitzatives)) {
			Iterator<UnitatOrganitzativa> i = unitatsOrganitzatives.iterator();
			while (i.hasNext()) {
				UnitatOrganitzativa unitatOrganitzativa = i.next();
				if (CollectionUtils.isNotEmpty(
						unitatOrganitzativa.getHistoricosUO())
						&& unitatOrganitzativa.getHistoricosUO().size() == 1
						&& unitatOrganitzativa.getHistoricosUO().get(
								0).equals(
										unitatOrganitzativa.getCodi())) {
					i.remove();
				}
			}
		}
	}

	public ArbreDto<UnitatOrganitzativaDto> unitatsOrganitzativesFindArbreByPare(String pareCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Consulta de l'arbre d'unitats donat un pare";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("unitatPare",pareCodi);
		long t0 = System.currentTimeMillis();
		UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin();
		String endpoint = unitatsOrganitzativesPlugin.getEndpointURL();

		try {

			List<UnitatOrganitzativa> unitatsOrganitzatives = unitatsOrganitzativesPlugin.findAmbPare(pareCodi);
			ArbreDto<UnitatOrganitzativaDto> resposta = new ArbreDto<UnitatOrganitzativaDto>(false);
			// Cerca l'unitat organitzativa arrel
			UnitatOrganitzativa unitatOrganitzativaArrel = null;
			for (UnitatOrganitzativa unitatOrganitzativa : unitatsOrganitzatives) {
				if (pareCodi.equalsIgnoreCase(unitatOrganitzativa.getCodi())) {
					unitatOrganitzativaArrel = unitatOrganitzativa;
					break;
				}
			}
			if (unitatOrganitzativaArrel != null) {
				// Omple l'arbre d'unitats organitzatives
				resposta.setArrel(
						getNodeArbreUnitatsOrganitzatives(
								unitatOrganitzativaArrel,
								unitatsOrganitzatives,
								null));
				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_UNITATS,
						accioDescripcio,
						endpoint,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
				return resposta;
			} else {
				String errorMissatge = "No s'ha trobat la unitat organitzativa arrel (codi=" + pareCodi + ")";
				integracioHelper.addAccioError(
						IntegracioHelper.INTCODI_UNITATS,
						accioDescripcio,
						endpoint,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						errorMissatge,
						null);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
				throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorMissatge);
			}
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'unitats organitzatives";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorDescripcio, ex);
		}
	}

	public UnitatOrganitzativaDto unitatsOrganitzativesFindByCodi(String codi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Consulta d'unitat organitzativa donat el seu codi";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi",	codi);
		long t0 = System.currentTimeMillis();
		UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin();
		String endpoint = unitatsOrganitzativesPlugin.getEndpointURL();

		try {

			UnitatOrganitzativaDto unitatOrganitzativa = conversioTipusHelper.convertir(
					unitatsOrganitzativesPlugin.findAmbCodi(
							codi),
					UnitatOrganitzativaDto.class);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return unitatOrganitzativa;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'unitats organitzatives";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorDescripcio, ex);
		}
	}

	public List<UnitatOrganitzativaDto> unitatsOrganitzativesFindByFiltre(
			String codiUnitat,
			String denominacioUnitat,
			String codiNivellAdministracio,
			String codiComunitat,
			String codiProvincia,
			String codiLocalitat,
			Boolean esUnitatArrel) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();

		String accioDescripcio = "Consulta d'unitats organitzatives donat un filtre";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codiUnitat", codiUnitat);
		accioParams.put("denominacioUnitat", denominacioUnitat);
		accioParams.put("codiNivellAdministracio", codiNivellAdministracio);
		accioParams.put("codiComunitat", codiComunitat);
		accioParams.put("codiProvincia", codiProvincia);
		accioParams.put("codiLocalitat", codiLocalitat);
		accioParams.put("esUnitatArrel", esUnitatArrel == null ? "null" : esUnitatArrel.toString());

		UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin();
		String endpoint = unitatsOrganitzativesPlugin.getEndpointURL();

		try {
			List<UnitatOrganitzativa> units = unitatsOrganitzativesPlugin.cercaUnitats(
					codiUnitat,
					denominacioUnitat,
					toLongValue(codiNivellAdministracio),
					toLongValue(codiComunitat),
					false,
					esUnitatArrel,
					toLongValue(codiProvincia),
					codiLocalitat);
			List<UnitatOrganitzativaDto> unitatsOrganitzatives = conversioTipusHelper.convertirList(
					units,
					UnitatOrganitzativaDto.class);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return unitatsOrganitzatives;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al realitzar la cerca de unitats organitzatives";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_UNITATS,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS, errorDescripcio, ex);
		}
	}

	public boolean isArxiuPluginActiu() {
		return getArxiuPlugin() != null;
	}

	public boolean arxiuSuportaVersionsExpedients() {
		return getArxiuPlugin().getPlugin().suportaVersionatExpedient();
	}

	public boolean arxiuSuportaVersionsDocuments() {
		return getArxiuPlugin().getPlugin().suportaVersionatDocument();
	}

	public void arxiuExpedientActualitzar(ExpedientEntity expedient) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();

		//Si venim de un procés en segon pla, no tenim sessió hibernate. Aquest metode fa un deproxy.
		String organCodiDir3 = organGestorHelper.getOrganCodiFromContingutId(expedient.getId());
		organGestorHelper.actualitzarOrganCodi(organCodiDir3);

		boolean throwExceptionExpedientArxiu = false;
		if (throwExceptionExpedientArxiu) { // throwExceptionExpedientArxiu = true;
			throw new RuntimeException("Mock excepcion al actualitzar expedient al arxiu");
		}

		String accioDescripcio = "Actualització de les dades d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", expedient.getId().toString());
		accioParams.put("títol", expedient.getNom());

		MetaExpedientEntity metaExpedient = expedient.getMetaExpedient();
		accioParams.put("tipus", metaExpedient.getNom());
		accioParams.put("classificacio", metaExpedient.getClassificacio());
		accioParams.put("serieDocumental", metaExpedient.getSerieDocumental());
		accioParams.put("organ", organCodiDir3);
		accioParams.put("estat", expedient.getEstat().name());

		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			String classificacio = metaExpedient.getClassificacio();
			List<String> interessats = new ArrayList<String>();
			for (InteressatEntity interessat : expedient.getInteressatsORepresentants()) {
				if (interessat.getDocumentNum() != null) {
					interessats.add(
							interessat.getDocumentNum());
				}
			}

			if (expedient.getArxiuUuid() == null) {

				ContingutArxiu expedientCreat = arxiuPluginWrapper.getPlugin().expedientCrear(
						toArxiuExpedient(
								null,
								expedient.getNom() + " (" + System.currentTimeMillis() + ")",
								null,
								Arrays.asList(
										organCodiDir3),
								Date.from(expedient.getCreatedDate().get().atZone(ZoneId.systemDefault()).toInstant()),
								classificacio,
								expedient.getEstat(),
								interessats,
								metaExpedient.getSerieDocumental(),
								expedient.getNumero()));
				Expedient expedientDetalls = arxiuPluginWrapper.getPlugin().expedientDetalls(
						expedientCreat.getIdentificador(),
						null);
				propagarMetadadesExpedient(
						expedientDetalls,
						expedient);
				expedient.updateArxiu(
						expedientCreat.getIdentificador());

			} else {
				if (interessats.isEmpty()) { interessats = null; }
				arxiuPluginWrapper.getPlugin().expedientModificar(
						toArxiuExpedient(
								expedient.getArxiuUuid(),
								expedient.getNom() + " (" + System.currentTimeMillis() + ")",
								expedient.getNtiIdentificador(),
								Arrays.asList(organCodiDir3),
								Date.from(expedient.getCreatedDate().get().atZone(ZoneId.systemDefault()).toInstant()),
								classificacio,
								expedient.getEstat(),
								interessats,
								metaExpedient.getSerieDocumental(),
								expedient.getNumero()));
				expedient.updateArxiu(null);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientMetadadesActualitzar(ExpedientEntity expedient, MetaDadaEntity metaDada, String valor) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();

		String accioDescripcio = "Actualització de les meta-dades d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id",expedient.getId().toString());
		accioParams.put("títol",expedient.getNom());
		accioParams.put("metaDada",metaDada.getNom());
		accioParams.put("dadaValor",valor);
		MetaExpedientEntity metaExpedient = expedient.getMetaExpedient();
		accioParams.put("tipus",metaExpedient.getNom());
		accioParams.put("estat",expedient.getEstat().name());

		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			List<String> interessats = new ArrayList<String>();
			for (InteressatEntity interessat : expedient.getInteressatsORepresentants()) {
				if (interessat.getDocumentNum() != null) {
					interessats.add(
							interessat.getDocumentNum());
				}
			}
			arxiuPluginWrapper.getPlugin().expedientModificar(
					toArxiuExpedient(
							expedient.getArxiuUuid(),
							expedient.getNom(),
							metaDada,
							valor,
							interessats,
							expedient.getNumero()));
			expedient.updateArxiu(null);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public Expedient arxiuExpedientConsultarPerUuid(String uuid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();

		String accioDescripcio = "Consulta d'un expedient per uuid";
		Map<String, String> accioParams = new HashMap<String, String>();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			Expedient arxiuExpedient = arxiuPluginWrapper.getPlugin().expedientDetalls(
					uuid,
					null);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return arxiuExpedient;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public Expedient arxiuExpedientConsultar(ExpedientEntity expedient) {
        return arxiuExpedientConsultar(expedient.getId(), expedient.getNom(), expedient.getMetaExpedient().getNom(), expedient.getArxiuUuid());
	}

	public Expedient arxiuExpedientConsultar(Long id, String nom, String metaExpedientNom, String arxiuUuid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(id));
		String accioDescripcio = "Consulta d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id",id.toString());
		accioParams.put("títol",nom);
		accioParams.put("tipus",metaExpedientNom);

		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			Expedient arxiuExpedient = arxiuPluginWrapper.getPlugin().expedientDetalls(
                    arxiuUuid,
					null);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return arxiuExpedient;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientEsborrar(ExpedientEntity expedient) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						expedient.getId()));
		String accioDescripcio = "Eliminació d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				expedient.getId().toString());
		accioParams.put(
				"títol",
				expedient.getNom());
		accioParams.put(
				"tipus",
				expedient.getMetaExpedient().getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().expedientEsborrar(
					expedient.getArxiuUuid());
			expedient.updateArxiuEsborrat();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientEsborrarPerUuid(String uuid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Eliminació d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"uuid",
				uuid);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			arxiuPluginWrapper.getPlugin().expedientEsborrar(
					uuid);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientTancar(ExpedientEntity expedient) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedient.getId()));

		String accioDescripcio = "Tancament d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", expedient.getId().toString());
		accioParams.put("títol", expedient.getNom());
		accioParams.put("tipus", expedient.getMetaExpedient().getNom());

		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			String arxiuUuid = arxiuPluginWrapper.getPlugin().expedientTancar(expedient.getArxiuUuid());
			if (arxiuUuid != null) {
				expedient.updateArxiu(arxiuUuid);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientReobrir(ExpedientEntity expedient) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						expedient.getId()));
		String accioDescripcio = "Reobertura d'un expedient";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				expedient.getId().toString());
		accioParams.put(
				"títol",
				expedient.getNom());
		accioParams.put(
				"tipus",
				expedient.getMetaExpedient().getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().expedientReobrir(
					expedient.getArxiuUuid());
			expedient.updateArxiuEsborrat();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String arxiuExpedientExportar(ExpedientEntity expedient) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						expedient.getId()));
		String accioDescripcio = "Exportar expedient en format ENI";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				expedient.getId().toString());
		accioParams.put(
				"títol",
				expedient.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			String exportacio = arxiuPluginWrapper.getPlugin().expedientExportarEni(
					expedient.getArxiuUuid());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return exportacio;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientEnllacar(
			ExpedientEntity expedientFill,
			ExpedientEntity expedientPare) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						expedientPare.getId()));
		String accioDescripcio = "Enllaçant dos expedients (expedientUuidPare=" + expedientPare.getId()
				+ ", expedientUuidFill=" + expedientFill.getId() + ")";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"idExpedientPare",
				expedientPare.getId().toString());
		accioParams.put(
				"titolExpedientPare",
				expedientPare.getNom());
		accioParams.put(
				"idExpedientFill",
				expedientFill.getId().toString());
		accioParams.put(
				"titolExpedientFill",
				expedientFill.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().expedientLligar(
					expedientPare.getArxiuUuid(),
					expedientFill.getArxiuUuid());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuExpedientDesenllacar(ExpedientEntity expedientFill, ExpedientEntity expedientPare) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedientPare.getId()));
		String accioDescripcio = "Desenllaçant dos expedients (expedientUuidPare=" + expedientPare.getId() + ", expedientUuidFill=" + expedientFill.getId() + ")";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("idExpedientPare", expedientPare.getId().toString());
		accioParams.put("titolExpedientPare", expedientPare.getNom());
		accioParams.put("idExpedientFill", expedientFill.getId().toString());
		accioParams.put("titolExpedientFill", expedientFill.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().expedientDeslligar(expedientPare.getArxiuUuid(), expedientFill.getArxiuUuid());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuDocumentActualitzar(
			DocumentEntity document,
			FitxerDto fitxer,
			DocumentFirmaTipusEnumDto documentFirmaTipus,
			List<ArxiuFirmaDto> firmes,
			ArxiuEstatEnumDto arxiuEstat) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		ContingutArxiu documentArxiuCreatOModificat = null;

		boolean throwExceptionDocumentArxiu = false;
		if (throwExceptionDocumentArxiu) { // throwExceptionDocumentArxiu = true;
			throw new RuntimeException("Excepcio provocada expressament al actualitzar document al arxiu");
		}

		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				document,
				arxiuPluginWrapper.getEndpoint(),
				document.getArxiuUuid() == null?"Creació d'un document":"Actualització d'un document");

		ContingutEntity contingutPare = getContingutPare(document);

		try {
			if (document.getArxiuUuid() == null) {
				// =============== CREAR DOCUMENT EN ARXIU ===================
				Document documentArxiu = toArxiuDocument(
						document,
						contingutPare,
						fitxer,
						documentFirmaTipus,
						firmes,
						ArxiuOperacioEnumDto.CREACIO,
						arxiuEstat);

				try {
					documentArxiuCreatOModificat = arxiuPluginWrapper.getPlugin().documentCrear(
							documentArxiu,
							contingutPare.getArxiuUuid());
				} catch (Exception ex) {
					if (ex.getMessage().contains("Duplicate child name not allowed")) {
						try {
							//#1631 Reintentam amb un altre nom, tot i que en principi, ha passat per el mètode documentNomInArxiu
							documentArxiu.setNom(documentArxiu.getNom()+"_"+System.currentTimeMillis());
							documentArxiuCreatOModificat = arxiuPluginWrapper.getPlugin().documentCrear(
									documentArxiu,
									contingutPare.getArxiuUuid());
						} catch (Exception ex2) {
							throw ex2;
						}
					} else if (ex.getMessage().contains("Petición mal formada")) {
						logger.error(
								"Error al crear o modificar el documento en el arxiu. Document a desar a l'arxiu ja existeix.");
						logger.error(
								"\t>>> Id pare=" + contingutPare.getArxiuUuid());
						logger.error(
								"\t>>> Nom pare=" + contingutPare.getNom());
						logger.error(
								"\t>>> Nom=" + documentArxiu.getNom());
						throw ex;
					} else {
						throw ex;
					}
				}

				document.updateArxiu(documentArxiuCreatOModificat.getIdentificador());
				document.updateArxiuEstat(arxiuEstat);

			} else {
				// =============== MODIFICAR DOCUMENT EN ARXIU ===================
				Document documentArxiu = toArxiuDocument(
						document,
						contingutPare,
						fitxer,
						documentFirmaTipus,
						firmes,
						ArxiuOperacioEnumDto.MODIFICACIO,
						arxiuEstat);
				try {
					documentArxiuCreatOModificat = arxiuPluginWrapper.getPlugin().documentModificar(documentArxiu);
				} catch (Exception ex) {
					if (ex.getMessage().contains("Duplicate child name not allowed")) {
						try {
							//#1631 Reintentam amb un altre nom, tot i que en principi, ha passat per el mètode documentNomInArxiu...
							documentArxiu.setNom(documentArxiu.getNom()+"_"+System.currentTimeMillis());
							documentArxiuCreatOModificat = arxiuPluginWrapper.getPlugin().documentModificar(documentArxiu);
						} catch (Exception ex2) {
							throw ex2;
						}
					} else {
						throw ex;
					}
				}

				document.updateArxiu(null);
				document.updateArxiuEstat(arxiuEstat);
			}

			Document documentDetalls = arxiuPluginWrapper.getPlugin().documentDetalls(
					documentArxiuCreatOModificat.getIdentificador(),
					null,
					false);

			propagarMetadadesDocument(documentDetalls, document);
			arxiuEnviamentOk(integracioAccio, sample);

		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio, sample, ex);
		}
	}

	// Plugin arxiu filesystem
	public String arxiuExpedientDistribucioCrear(
			String registreNumero,
			String expedientNumero,
			String unitatOrganitzativaCodi) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Creant contenidor per als documents annexos de Distribució";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"registreNumero",
				registreNumero);
		accioParams.put(
				"unitatOrganitzativaCodi",
				unitatOrganitzativaCodi);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			String nomExpedient = "EXP_REG_" + expedientNumero + "_" + System.currentTimeMillis();

			logger.debug(
					"Creant contenidor annexos Distribució:" + nomExpedient);

			ContingutArxiu expedient = arxiuPluginWrapper.getPlugin().expedientCrear(
					toArxiuExpedient(
							null,
							nomExpedient,
							null,
							Arrays.asList(
									unitatOrganitzativaCodi),
							new Date(),
							null,
							ExpedientEstatEnumDto.OBERT,
							null,
							getPropertyPluginRegistreExpedientSerieDocumental(),
							null));

			logger.debug(
					"Contenidor annexos Distribució creat: " + expedient.getIdentificador());

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return expedient.getIdentificador();
		} catch (Exception ex) {
			String errorDescripcio = "Error al crear contenidor per als documents annexos de Distribució";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String arxiuAnnexDistribucioCrear(
			Annex annex,
			String unitatArrelCodi,
			String uuidExpedient) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Creant annex de Distribució";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"unitatArrelCodi",
				unitatArrelCodi);
		accioParams.put(
				"uuidExpedient",
				uuidExpedient);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		String uuidDocument = null;

		try {

			logger.debug(
					"Creant annex Distribució:" + annex.getNom());

			FitxerDto fitxerContingut = new FitxerDto();
			fitxerContingut.setNom(
					annex.getNom());
			fitxerContingut.setContentType(
					annex.getTipusMime());
			fitxerContingut.setContingut(
					annex.getContingut());
			fitxerContingut.setTamany(
					annex.getTamany());

			List<ArxiuFirmaDto> firmes = new ArrayList<ArxiuFirmaDto>();
			if (annex.getFirmaTipus() != null && !"CSV".equals(
					annex.getFirmaTipusMime())) {
				logger.debug(
						"Validant firmes annex Distribució...");
				firmes = validaSignaturaObtenirFirmes(
						annex.getNom(),
						annex.getContingut(),
						annex.getFirmaContingut(),
						annex.getTipusMime(),
						false);
				logger.debug(
						"Total firmes annex Distribució preparades: " + firmes.size());
			}

			ContingutArxiu document = arxiuPluginWrapper.getPlugin().documentCrear(
					toArxiuDocument(
							null,
							annex.getNom(),
							annex.getTitol(),
							fitxerContingut,
							firmes,
							null,
							annex.getNtiOrigen(),
							Arrays.asList(
									unitatArrelCodi),
							annex.getNtiFechaCaptura(),
							annex.getNtiEstadoElaboracion(),
							annex.getNtiTipoDocumental(),
							DocumentEstat.valueOf(
									annex.getEstat().name()),
							annex.getFirmaTipus(),
							null),
					uuidExpedient);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);

			uuidDocument = document.getIdentificador();
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			logger.debug("Annex Distribució creat:" + uuidDocument);
			return uuidDocument;

		} catch (Exception ex) {
			String errorDescripcio = "Error al crear annex de Distribució";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuPropagarFirmaSeparada(
			DocumentEntity document,
			FitxerDto fitxerFirma) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));

		boolean throwExceptionDocumentArxiu = false;
		if (throwExceptionDocumentArxiu) { // throwExceptionDocumentArxiu = true;
			throw new RuntimeException("Mock excepcion al actualitzar firma al arxiu");
		}

		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				document,
				arxiuPluginWrapper.getEndpoint(),
				"Actualització de les dades d'una firma separada del document esboranny");

		ContingutEntity contingutPare = getContingutPare(document);

		Document documentArxiu = new Document();
		DocumentMetadades metadades = new DocumentMetadades();
		// Igual que el document principal (getMetadades): sense sèrie, el plugin la cerca consultant el pare amb
		// GET_FILE, que només funciona si el pare és l'expedient; dins una carpeta fallava amb "No s'ha pogut trobar
		// la sèrie documental del contingut pare".
		metadades.setSerieDocumental(document.getExpedient().getMetaExpedient().getSerieDocumental());
		documentArxiu.setMetadades(metadades);
		documentArxiu.setEstat(DocumentEstat.ESBORRANY);

		String documentNomInArxiu = documentNomInArxiu(
				document.getNom() + "_firma_separada",
				document.getPare());
		documentArxiu.setNom(documentNomInArxiu);

		documentArxiu.setContingut(
				getDocumentContingut(
						fitxerFirma.getNom(),
						fitxerFirma.getContentType(),
						fitxerFirma.getContingut()));

		try {

			if (StringUtils.isEmpty(document.getArxiuUuidFirma())) {

				ContingutArxiu contingutArxiu = arxiuPluginWrapper.getPlugin().documentCrear(
						documentArxiu,
						contingutPare.getArxiuUuid());

				document.setArxiuUuidFirma(contingutArxiu.getIdentificador());
			} else {
				documentArxiu.setIdentificador(document.getArxiuUuidFirma());
				arxiuPluginWrapper.getPlugin().documentModificar(documentArxiu);
			}

			arxiuEnviamentOk(integracioAccio, sample);

		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio,sample,ex);
		}
	}

	private void arxiuEnviamentOk(IntegracioAccioDto integracioAccio, Timer.Sample sample) {
		String endpoint = integracioAccio.getEndpoint();
		integracioHelper.addAccioOk(
				IntegracioHelper.INTCODI_ARXIU,
				integracioAccio.getDescripcio(),
				endpoint,
				integracioAccio.getParametres(),
				IntegracioAccioTipusEnumDto.ENVIAMENT,
				System.currentTimeMillis() - integracioAccio.getTempsInici());
		applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
	}

	private SistemaExternException arxiuEnviamentError(
			IntegracioAccioDto integracioAccio,
			Timer.Sample sample,
			Exception ex) {
		String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
		String endpoint = integracioAccio.getEndpoint();
		integracioHelper.addAccioError(
				IntegracioHelper.INTCODI_ARXIU,
				integracioAccio.getDescripcio(),
				endpoint,
				integracioAccio.getParametres(),
				IntegracioAccioTipusEnumDto.ENVIAMENT,
				System.currentTimeMillis() - integracioAccio.getTempsInici(),
				errorDescripcio,
				ex);
		applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		return new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
	}

	private ContingutEntity getContingutPare(
			DocumentEntity document) {
		boolean utilitzarCarpetesEnArxiu = !isCarpetaLogica();
		ContingutEntity contingutPare = utilitzarCarpetesEnArxiu ? document.getPare() : document.getExpedient();
		return contingutPare;
	}

	/**
	 *
	 * doesn't work correctly with ArxiuPluginCaib, changes firma type in arxiu to
	 * CSV
	 */
	@Experimental
	public void arxiuDocumentSetDefinitiu(
			DocumentEntity document) {
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		try {
			Document documentArxiu = new Document();
			documentArxiu.setIdentificador(
					document.getArxiuUuid());
			documentArxiu.setEstat(
					DocumentEstat.DEFINITIU);
			getArxiuPlugin().getPlugin().documentModificar(
					documentArxiu);
			document.updateArxiu(
					null);
			document.updateArxiuEstat(
					ArxiuEstatEnumDto.DEFINITIU);
		} catch (Exception ex) {
		}
	}

	private DocumentContingut getDocumentContingut(
			String nom,
			String contentType,
			byte[] contingut) {
		DocumentContingut documentContingut = new DocumentContingut();
		documentContingut.setArxiuNom(
				nom);
		documentContingut.setTipusMime(
				contentType);
		documentContingut.setContingut(
				contingut);

		return documentContingut;
	}

	private Firma getFirma(
			String nom,
			String contentType,
			byte[] contingut,
			ArxiuFirmaTipusEnumDto tipus,
			ArxiuFirmaPerfilEnumDto perfil,
			String csvRegulacio) {
		Firma firma = new Firma();
		firma.setFitxerNom(nom);
		firma.setTipusMime(contentType);
		firma.setContingut(contingut);
		firma.setTipus(ArxiuConversions.getFirmaTipus(tipus));
		firma.setPerfil(ArxiuConversions.getFirmaPerfil(perfil));
		firma.setCsvRegulacio(csvRegulacio);
		return firma;
	}

	/**
	 * Denominación normalizada del tipo de firma. Los posibles valores asignables son los siguientes:
	 * TF01 - CSV.
	 * TF02 - XAdES internally detached signature.
	 * TF03 - XAdES enveloped signature.
	 * TF04 - CAdES detached/explicit signature.
	 * TF05 - CAdES attached/implicit signature.
	 * TF06 - PAdES.
	 * El tipo TF04 será establecido por defecto para documentos firmados, exceptuando los documentos en formato PDF o PDF/A, cuyo tipo será TF06.
	 */
	private void setContingutAndFirmes(
			Document documentArxiu,
			FitxerDto fitxer,
			DocumentFirmaTipusEnumDto documentFirmaTipus,
			List<ArxiuFirmaDto> firmes,
			ArxiuOperacioEnumDto arxiuAccio,
			ArxiuEstatEnumDto arxiuEstat) {

		boolean esRequereixContingut = true;

		if (documentFirmaTipus == DocumentFirmaTipusEnumDto.SENSE_FIRMA) {

			documentArxiu.setContingut(
					getDocumentContingut(
							fitxer.getNom(),
							fitxer.getContentType(),
							fitxer.getContingut()));

		} else if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA) {

			if (firmes != null) {
				ArxiuFirmaDto primeraFirma = firmes.get(
						0);
				Firma firma = getFirma(
						primeraFirma.getFitxerNom(),
						primeraFirma.getTipusMime(),
						primeraFirma.getContingut(),
						primeraFirma.getTipus(),
						primeraFirma.getPerfil(),
						primeraFirma.getCsvRegulacio());
				documentArxiu.setFirmes(
						Arrays.asList(
								firma));
				esRequereixContingut = false;
			}

		} else if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_SEPARADA) {

			boolean inclourerContingutFitxer = true;

			if (firmes != null) {
				ArrayList<Firma> arxiuFirmes = new ArrayList<Firma>();
				for (ArxiuFirmaDto firmaDto : firmes) {
					Firma firma = getFirma(
							firmaDto.getFitxerNom(),
							firmaDto.getTipusMime(),
							firmaDto.getContingut(),
							firmaDto.getTipus(),
							firmaDto.getPerfil(),
							firmaDto.getCsvRegulacio());
					arxiuFirmes.add(firma);
					//Tipus de firma "separada" que ja inclouen dins la firma el contingut del document original
					if (FirmaTipus.CADES_ATT.equals(firma.getTipus()) ||
						FirmaTipus.XADES_DET.equals(firma.getTipus()) ||
						FirmaTipus.XADES_ENV.equals(firma.getTipus())) {
							inclourerContingutFitxer = false;
							esRequereixContingut = false;
					}
				}

				documentArxiu.setFirmes(arxiuFirmes);
			}

			if (fitxer!=null && inclourerContingutFitxer) {
				documentArxiu.setContingut(
						getDocumentContingut(
								fitxer.getNom(),
								fitxer.getContentType(),
								fitxer.getContingut()));
			}
		}

		// És una modificació de metadades d'un document definitiu
		if (documentArxiu.getContingut() == null && fitxer != null && isModificacioCustodiatsActiva() && esRequereixContingut) {
			documentArxiu.setContingut(
					getDocumentContingut(
							fitxer.getNom(),
							fitxer.getContentType(),
							fitxer.getContingut()));
		}

	}

	private IntegracioAccioDto getIntegracioAccioArxiu(
			DocumentEntity document,
			String endpoint,
			String accioDescripcio) {

		Map<String, String> accioParams = new HashMap<String, String>();

		accioParams.put(
				"id",
				document.getId().toString());
		accioParams.put(
				"títol",
				document.getNom());
		ContingutEntity contingutPare = getContingutPare(
				document);
		if (contingutPare != null) {
			accioParams.put(
					"contingutPareId",
					contingutPare.getId().toString());
			accioParams.put(
					"contingutPareNom",
					contingutPare.getNom());
			accioParams.put(
					"contingutPareTipus",
					contingutPare.getTipus().toString());

		}
		ExpedientEntity expedient = document.getExpedient();
		accioParams.put(
				"expedientId",
				expedient.getId().toString());
		accioParams.put(
				"expedientNom",
				expedient.getNom());

		String serieDocumental = expedient.getMetaExpedient().getSerieDocumental();
		if (serieDocumental != null) {
			accioParams.put(
					"serieDocumental",
					serieDocumental);
		}

		IntegracioAccioDto integracioAccioDto = new IntegracioAccioDto(accioDescripcio, accioParams, System.currentTimeMillis());
		integracioAccioDto.setEndpoint(endpoint);
		return integracioAccioDto;
	}

	private IntegracioAccioDto getIntegracioAccioArxiu(
			String uuid,
			String endpoint,
			String accioDescripcio) {
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"uuid",
				uuid);
		IntegracioAccioDto integracioAccioDto = new IntegracioAccioDto(accioDescripcio, accioParams,
				System.currentTimeMillis());
		integracioAccioDto.setEndpoint(
				endpoint);
		return integracioAccioDto;
	}

	private String documentNomInArxiu(String nomPerComprovar, ContingutEntity pare) {

		List<ContingutArxiu> continguts = null;
		boolean esExpedient = ContingutTipusEnumDto.EXPEDIENT.equals(pare.getTipus());
		boolean esCarpetaLogica = ContingutTipusEnumDto.CARPETA.equals(pare.getTipus()) && isCarpetaLogica();
		if (esExpedient || esCarpetaLogica) {
			//Cerca dins tot l'expedient a Arxiu, si el pare es expedient, o estan activades les carpetes lògiques (carpetes nomes a RIPEA)
			continguts = arxiuExpedientConsultarPerUuid(pare.getExpedientPare().getArxiuUuid()).getContinguts();
		} else {
			continguts = arxiuCarpetaConsultarPerUuid(pare.getArxiuUuid()).getContinguts();
		}

		nomPerComprovar = nomPerArxiu(nomPerComprovar);
		int ocurrences = 0;
		if (continguts != null) {
			List<String> noms = new ArrayList<String>();
			for (ContingutArxiu contingut : continguts) {
				noms.add(contingut.getNom());
			}
			String newName = new String(nomPerComprovar);
			while (noms.indexOf(newName) >= 0) {
				ocurrences++;
				newName = nomPerComprovar + " (" + ocurrences + ")";
			}
			return newName;
		}
		return nomPerComprovar;
	}

	/**
	 * Nom amb el qual es guarda un document o una carpeta a l'Arxiu.
	 * El plugin (ArxiuConversioHelper.revisarContingutNom) només elimina UN punt final i l'Arxiu
	 * rebutja els noms que acaben en punt (COD_021 "integrity violations: Invalid property value").
	 * Per això s'eliminen tots els punts i espais finals. La funció és idempotent i el plugin la
	 * pot tornar a aplicar sense canviar el resultat.
	 */
	public static String nomPerArxiu(String nom) {
		if (nom == null) {
			return null;
		}
		String revisat = ArxiuConversioHelper.revisarContingutNom(nom);
		String senseFinals = revisat.replaceAll("[.\\s]+$", "");
		// Un nom format només per punts quedaria buit: es deixa com el retorna el plugin
		return senseFinals.isEmpty() ? revisat : senseFinals;
	}

	public Document arxiuDocumentConsultar(String arxiuUuid) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		boolean throwException = false; // throwException = true;
		if (throwException) {
			throw new RuntimeException("Mock exception al consultar document arxiu");
		}
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				arxiuUuid,
				arxiuPluginWrapper.getEndpoint(),
				"Consulta d'un document");

		try {
			Document documentDetalls = arxiuPluginWrapper.getPlugin().documentDetalls(
					arxiuUuid,
					null,
					true);
			arxiuEnviamentOk(integracioAccio, sample);
			return documentDetalls;
		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio, sample, ex);
		}
	}

	public void arxiuDocumentEsborrar(String arxiuUuid) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				arxiuUuid,
				arxiuPluginWrapper.getEndpoint(),
				"Eliminació d'un document");
		try {
			getArxiuPlugin().getPlugin().documentEsborrar(arxiuUuid);
			arxiuEnviamentOk(integracioAccio, sample);
		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio, sample, ex);
		}
	}
	public Document arxiuDocumentConsultar(
			DocumentEntity contingut,
			String arxiuUuid,
			String versio,
			boolean ambContingut) {
		return arxiuDocumentConsultar(
				contingut,
				arxiuUuid,
				versio,
				ambContingut,
				false);
	}
	public Document arxiuDocumentConsultar(
			DocumentEntity document,
			String arxiuUuid,
			String versio,
			boolean ambContingut,
			boolean ambVersioImprimible) {
        return arxiuDocumentConsultar(
        		document!=null?document.getId():null,
        		document!=null?document.getNom():null,
        		document!=null?document.getArxiuUuid():null,
        		document!=null?document.getEntitat().getCodi():null,
                arxiuUuid, versio, ambContingut, ambVersioImprimible);
	}

	public Document arxiuDocumentConsultar(
			Long documentId, String documentNom, String documentArxiuUuid, String documentEntitatCodi,
			String arxiuUuid,
			String versio,
			boolean ambContingut,
			boolean ambVersioImprimible) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		boolean throwException = false; // throwException = true;
		if (throwException) {
			throw new RuntimeException("Mock exception al consultar document arxiu");
		}

		String accioDescripcio = "Consulta d'un document";
        long t0 = System.currentTimeMillis();
        Map<String, String> accioParams = new HashMap<String, String>();
        IArxiuPluginWrapper arxiuPluginWrapper = null;
        String arxiuUuidConsulta = null;

        if (documentId != null) {
            accioParams.put("contingutId", documentId.toString());
            accioParams.put("contingutNom", documentNom);
            arxiuUuidConsulta  = documentArxiuUuid;
            String entitatCodi = configHelper.getEntitatActualCodi();
            if (entitatCodi!=null) {
                arxiuPluginWrapper = getArxiuPlugin(entitatCodi);
            } else {
                //Cas de enviament de email en segon pla, no disposam de entitat en sessió
                arxiuPluginWrapper = getArxiuPlugin(documentEntitatCodi);
            }
        } else {
            arxiuPluginWrapper = getArxiuPlugin();
            arxiuUuidConsulta  = arxiuUuid;
        }
        if (arxiuUuid != null) { accioParams.put("arxiuUuid", arxiuUuid); }
        accioParams.put("versio", versio);
        accioParams.put("ambContingut", Boolean.valueOf(ambContingut).toString());
        accioParams.put("ambVersioImprimible", Boolean.valueOf(ambVersioImprimible).toString());
        accioParams.put("arxiuUuidConsulta", arxiuUuidConsulta);
        String endpoint = arxiuPluginWrapper.getEndpoint();

        try {
            Document documentDetalls = arxiuPluginWrapper.getPlugin().documentDetalls(arxiuUuidConsulta, versio, ambContingut);
            if (ambContingut && documentDetalls.getContingut() == null) {
				logger.error(
						"El plugin no ha retornat el contingut del document ({})",
						accioParams.toString());
			}
			boolean generarVersioImprimible = false;
			if (ambVersioImprimible && ambContingut && documentDetalls.getFirmes() != null
					&& !documentDetalls.getFirmes().isEmpty()) {
				for (Firma firma : documentDetalls.getFirmes()) {
					if (documentDetalls.getContingut().getTipusMime().equals(
							"application/pdf")
							&& (firma.getTipus() == FirmaTipus.PADES || firma.getTipus() == FirmaTipus.CADES_ATT
									|| firma.getTipus() == FirmaTipus.CADES_DET)) {
						generarVersioImprimible = true;
					}
				}
			}
			if (generarVersioImprimible) {
				documentDetalls.setContingut(arxiuDocumentVersioImprimible(arxiuUuid));
//				documentDetalls.setContingut(
//						arxiuPluginWrapper.getPlugin().documentImprimible(
//								documentDetalls.getIdentificador()));
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return documentDetalls;
		} catch (Exception ex) {
			String msg = "";
			if (ex.getCause() != null && !ex.getCause().equals(
					ex)) {
				msg = ex.getMessage() + ": " + ex.getCause().getMessage();
			} else {
				msg = ex.getMessage();
			}
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + msg;
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public byte[] arxiuFirmaSeparadaConsultar(DocumentEntity document) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				document,
				arxiuPluginWrapper.getEndpoint(),
				"Consulta d'una firma separada del document esboranny");
		try {
			Document documentDetalls = arxiuPluginWrapper.getPlugin().documentDetalls(
					document.getArxiuUuidFirma(),
					null,
					true);

			arxiuEnviamentOk(integracioAccio, sample);
			return documentDetalls.getContingut().getContingut();
		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio, sample, ex);
		}
	}

	public void arxiuDocumentEsborrar(DocumentEntity document) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		String accioDescripcio = "Eliminació d'un document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				document.getId().toString());
		accioParams.put(
				"títol",
				document.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			arxiuPluginWrapper.getPlugin().documentEsborrar(
					document.getArxiuUuid());
			document.updateArxiuEsborrat();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public boolean arxiuDocumentExtensioPermesa(
			String extensio) {
		return getArxiuFormatExtensio(
				extensio) != null;
	}

	public ConsultaResultat arxiuDocumentCercaExpedient(
			String entitatCodi,
			String expedientArxiuUuid,
			String text,
			Integer pagina,
			Integer itemsPerPagina) {
		if (!getPropertyArxiuCercaExpedientActiu()) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU,
					"La cerca de documents dins d'un expedient no està activa");
		}
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin(entitatCodi);
		if (arxiuPluginWrapper.getPlugin() instanceof ArxiuPluginCaib) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU,
					"El plugin d'arxiu configurat no permet la cerca de documents dins d'un expedient");
		}

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		IntegracioAccioDto integracioAccio = getIntegracioAccioArxiu(
				expedientArxiuUuid,
				arxiuPluginWrapper.getEndpoint(),
				"Cerca de text a documents d'un expedient");
		try {
			ConsultaFiltre filtreParent = new ConsultaFiltre();
			filtreParent.setMetadada("parent");
			filtreParent.setOperacio(ConsultaOperacio.IGUAL);
			filtreParent.setValorOperacio1(expedientArxiuUuid);

			ConsultaFiltre filtreText = new ConsultaFiltre();
			filtreText.setMetadada("all");
			filtreText.setOperacio(ConsultaOperacio.CONTE);
			filtreText.setValorOperacio1(text);

			ConsultaResultat resultat = arxiuPluginWrapper.getPlugin().documentConsulta(
					Arrays.asList(filtreParent, filtreText),
					pagina,
					itemsPerPagina,
					DocumentRepositori.ENI_DOCUMENTO);
			arxiuEnviamentOk(integracioAccio, sample);
			return resultat;
		} catch (Exception ex) {
			throw arxiuEnviamentError(integracioAccio, sample, ex);
		}
	}

	public List<ContingutArxiu> arxiuDocumentObtenirVersions(
			DocumentEntity document) {
		return arxiuDocumentObtenirVersions(
                document.getId(),
                document.getNom(),
                document.getArxiuUuid(),
                document.getExpedient().getArxiuUuid()
        );
	}

	public List<ContingutArxiu> arxiuDocumentObtenirVersions(
			Long documentId,
            String documentNom,
            String documentArxiuUuid,
            String expedientArxiuUuid) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
                        documentId));
		String accioDescripcio = "Obtenir versions del document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
                documentId.toString());
		accioParams.put(
				"títol",
                documentNom);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			Expedient arxiuExpedient = arxiuPluginWrapper.getPlugin().expedientDetalls(
                    expedientArxiuUuid,
					null);
			boolean isOpen = false;
			ExpedientMetadades metadades = arxiuExpedient.getMetadades();
			if (metadades != null && metadades.getEstat() != null && metadades.getEstat() == ExpedientEstat.OBERT) {
				isOpen = true;
			}
			List<ContingutArxiu> versions = new ArrayList<>();
			if (isOpen) { // currently it is not possible to get versions of documents from arxiu caib if
							// the expedient is closed
				versions = arxiuPluginWrapper.getPlugin().documentVersions(
                        documentArxiuUuid);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return versions;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public List<TipusDocumentalDto> documentTipusAddicionals() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Consulta de tipus de documents addicionals";
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			List<DocumentTipusAddicional> documentTipusAddicionals = arxiuPluginWrapper.getPlugin()
					.documentTipusAddicionals();
			List<TipusDocumentalDto> tipusDocumentalsDto = new ArrayList<>();
			if (documentTipusAddicionals != null && !documentTipusAddicionals.isEmpty()) {
				for (DocumentTipusAddicional documentTipusAddicional : documentTipusAddicionals) {
					TipusDocumentalDto tipusDocumentalDto = new TipusDocumentalDto();
					tipusDocumentalDto.setCodi(
							documentTipusAddicional.getCodi());
					tipusDocumentalDto.setNom(
							documentTipusAddicional.getDescripcio());
					tipusDocumentalsDto.add(
							tipusDocumentalDto);
				}
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return tipusDocumentalsDto;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public ContingutArxiu arxiuDocumentCopiar(DocumentEntity document, String arxiuUuidDesti) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		String accioDescripcio = "Copiar document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", document.getId().toString());
		accioParams.put("títol", document.getNom());
		accioParams.put("arxiuUuidDesti", arxiuUuidDesti);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			ContingutArxiu docCopiat = arxiuPluginWrapper.getPlugin().documentCopiar(
					document.getArxiuUuid(),
					arxiuUuidDesti);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return docCopiat;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public ContingutArxiu arxiuDocumentLink(DocumentEntity document, String arxiuUuidDesti) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		String accioDescripcio = "Enllaçar document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", document.getId().toString());
		accioParams.put("títol", document.getNom());
		accioParams.put("arxiuUuidDesti", arxiuUuidDesti);

		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {

			// Empram el mètode carpetaCopiar per no disposar d'un mètode específic per
			// vincular.
			ContingutArxiu nouContingut = arxiuPluginWrapper.getPlugin().carpetaCopiar(
					document.getArxiuUuid(),
					arxiuUuidDesti);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return nouContingut;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String arxiuDocumentMoure(String uuid, String uuidDesti) {

		String accioDescripcio = "Moure document";
		Map<String, String> accioParams = new HashMap<String, String>();

		accioParams.put("arxiuUuidOrigen", uuid);
		accioParams.put("uuidDesti", uuidDesti);

		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();

		try {

			boolean throwException = false;// throwException = true
			if (throwException) {
				throw new RuntimeException("Mock excepcion moving document ");
			}
			ContingutArxiu nouDocumentArxiu = null;
			try {
				nouDocumentArxiu = arxiuPluginWrapper.getPlugin().documentMoure(uuid, uuidDesti);
			} catch (Exception e) {

				if (e.getMessage().contains(
						"Duplicate child name not allowed")
						|| e.getMessage().contains(
								"Petición mal formada")) {
					logger.info(
							"Document already moved in arxiu:" + e.getMessage());

					Document document = arxiuPluginWrapper.getPlugin().documentDetalls(
							uuid,
							null,
							false);
					logger.info(
							"Document to move name=" + document.getNom() + ", uuid=" + document.getIdentificador());
					Carpeta carpeta = arxiuPluginWrapper.getPlugin().carpetaDetalls(
							uuidDesti);

					String uuidDocumentMovido = null;
					for (ContingutArxiu contingutArxiu : carpeta.getContinguts()) {
						logger.info(
								"Searching document moved: name=" + contingutArxiu.getNom() + ", uuid="
										+ contingutArxiu.getIdentificador());
						if (document.getNom().equals(
								contingutArxiu.getNom())) {
							logger.info(
									"Document moved found: name=" + contingutArxiu.getNom() + ", uuid="
											+ contingutArxiu.getIdentificador());
							uuidDocumentMovido = contingutArxiu.getIdentificador();
							break;
						}
					}
					if (uuidDocumentMovido != null) {
						return uuidDocumentMovido;
					} else {
						throw e;
					}
				} else {
					throw e;
				}
			}

			boolean throwException1 = false;// throwException1 = true
			if (throwException1) {
				throw new RuntimeException("Mock excepcion after moving document ");
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			if (nouDocumentArxiu != null) {
				return nouDocumentArxiu.getIdentificador();
			} else {
				return null;
			}
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String arxiuDocumentMoure(String uuid, String uuidDesti, String uuidExpedientDesti) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Moure document";
		Map<String, String> accioParams = new HashMap<String, String>();

		accioParams.put("arxiuUuidOrigen",uuid);
		accioParams.put("uuidDesti",uuidDesti);
		accioParams.put("uuidExpedientDesti",uuidExpedientDesti);

		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {

			boolean throwException = false;// throwException = true
			if (throwException) {
				throw new RuntimeException("Mock excepcion moving document ");
			}
			ContingutArxiu nouDocumentArxiu = null;
			try {
				nouDocumentArxiu = arxiuPluginWrapper.getPlugin().documentMoure(
						uuid,
						uuidDesti,
						uuidExpedientDesti);
			} catch (Exception e) {

				if (e.getMessage().contains(
						"Duplicate child name not allowed")
						|| e.getMessage().contains(
								"Petición mal formada")) {
					logger.info(
							"Document already moved in arxiu:" + e.getMessage());

					Document document = arxiuPluginWrapper.getPlugin().documentDetalls(
							uuid,
							null,
							false);
					logger.info(
							"Document to move name=" + document.getNom() + ", uuid=" + document.getIdentificador());
					Carpeta carpeta = arxiuPluginWrapper.getPlugin().carpetaDetalls(
							uuidDesti);

					String uuidDocumentMovido = null;
					for (ContingutArxiu contingutArxiu : carpeta.getContinguts()) {
						logger.info(
								"Searching document moved: name=" + contingutArxiu.getNom() + ", uuid="
										+ contingutArxiu.getIdentificador());
						if (document.getNom().equals(
								contingutArxiu.getNom())) {
							logger.info(
									"Document moved found: name=" + contingutArxiu.getNom() + ", uuid="
											+ contingutArxiu.getIdentificador());
							uuidDocumentMovido = contingutArxiu.getIdentificador();
							break;
						}
					}
					if (uuidDocumentMovido != null) {
						return uuidDocumentMovido;
					} else {
						throw e;
					}
				} else {
					throw e;
				}
			}

			boolean throwException1 = false;// throwException1 = true
			if (throwException1) {
				throw new RuntimeException("Mock excepcion after moving document ");
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			if (nouDocumentArxiu != null) {
				return nouDocumentArxiu.getIdentificador();
			} else {
				return null;
			}
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String arxiuDocumentExportar(DocumentEntity document) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));

		String accioDescripcio = "Exportar document en format ENI";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				document.getId().toString());
		accioParams.put(
				"títol",
				document.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();
		try {
			String exportacio = arxiuPluginWrapper.getPlugin().documentExportarEni(
					document.getArxiuUuid());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return exportacio;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public DocumentContingut arxiuDocumentVersioImprimible(String getArxiuUuid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Obtenir versió imprimible del document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("uuid", getArxiuUuid);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getConcsvPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			DocumentContingut documentContingut = arxiuPluginWrapper.getPlugin().documentImprimible(getArxiuUuid);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_CONCSV,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.concsv", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return documentContingut;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_CONCSV,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.concsv", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONCSV, errorDescripcio, ex);
		}
	}

	public FitxerDto arxiuDocumentVersioImprimible(DocumentEntity document) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Obtenir versió imprimible del document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", document.getId().toString());
		accioParams.put("títol", document.getNom());
		accioParams.put("uuid", document.getArxiuUuid());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getConcsvPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			DocumentContingut documentContingut = arxiuPluginWrapper.getPlugin().documentImprimible(document.getArxiuUuid());
			FitxerDto fitxer = new FitxerDto();
			String titol = document.getFitxerNom().replace(".pdf", "_imprimible.pdf");
			fitxer.setNom(titol);
			fitxer.setContentType(documentContingut.getTipusMime());
			fitxer.setTamany(documentContingut.getTamany());
			fitxer.setContingut(documentContingut.getContingut());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_CONCSV,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.concsv", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return fitxer;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_CONCSV,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.concsv", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONCSV, errorDescripcio, ex);
		}
	}

	public void arxiuCarpetaActualitzar(
			CarpetaEntity carpeta,
			ContingutEntity contingutPare) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						carpeta.getId()));

		boolean throwExceptionCarpetaArxiu = false;
		if (throwExceptionCarpetaArxiu) { // throwExceptionCarpetaArxiu = true;
			throw new RuntimeException("Mock excepcion al actualitzar carpeta al arxiu");
		}

		String accioDescripcio = "Actualització de les dades d'una carpeta";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				carpeta.getId().toString());
		accioParams.put(
				"nom",
				carpeta.getNom());
		accioParams.put(
				"contingutPareId",
				contingutPare.getId().toString());
		accioParams.put(
				"contingutPareNom",
				contingutPare.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			if (carpeta.getArxiuUuid() == null) {
				ContingutArxiu carpetaCreada = arxiuPluginWrapper.getPlugin().carpetaCrear(
						toArxiuCarpeta(
								null,
								carpeta.getNom()),
						contingutPare.getArxiuUuid());
				carpeta.updateArxiu(
						carpetaCreada.getIdentificador());
			} else {
				arxiuPluginWrapper.getPlugin().carpetaModificar(
						toArxiuCarpeta(
								carpeta.getArxiuUuid(),
								carpeta.getNom()));
				carpeta.updateArxiu(
						null);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public Carpeta arxiuCarpetaConsultar(CarpetaEntity carpeta) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						carpeta.getId()));
		String accioDescripcio = "Consulta d'una carpeta";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				carpeta.getId().toString());
		accioParams.put(
				"nom",
				carpeta.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			Carpeta carpetaDetalls = arxiuPluginWrapper.getPlugin().carpetaDetalls(
					carpeta.getArxiuUuid());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return carpetaDetalls;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public Carpeta arxiuCarpetaConsultarPerUuid(String uuid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Consulta d'una carpeta per uuid";
		Map<String, String> accioParams = new HashMap<String, String>();
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			Carpeta arxiuCarpeta = arxiuPluginWrapper.getPlugin().carpetaDetalls(
					uuid);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return arxiuCarpeta;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuCarpetaEsborrar(CarpetaEntity carpeta) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						carpeta.getId()));
		String accioDescripcio = "Eliminació d'una carpeta";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				carpeta.getId().toString());
		accioParams.put(
				"nom",
				carpeta.getNom());
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().carpetaEsborrar(
					carpeta.getArxiuUuid());
			carpeta.updateArxiuEsborrat();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public ContingutArxiu arxiuCarpetaCopiar(CarpetaEntity carpeta, String arxiuUuidDesti) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(carpeta.getId()));
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(carpeta.getId()));
		String accioDescripcio = "Copiar carpeta";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", carpeta.getId().toString());
		accioParams.put("nom", carpeta.getNom());
		accioParams.put("arxiuUuidDesti", arxiuUuidDesti);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			ContingutArxiu carpetaCopiada = arxiuPluginWrapper.getPlugin().carpetaCopiar(
					carpeta.getArxiuUuid(),
					arxiuUuidDesti);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return carpetaCopiada;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public void arxiuCarpetaMoure(
			CarpetaEntity carpeta,
			String arxiuUuidDesti) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Moure carpeta";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"id",
				carpeta.getId().toString());
		accioParams.put(
				"nom",
				carpeta.getNom());
		accioParams.put(
				"arxiuUuidDesti",
				arxiuUuidDesti);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			arxiuPluginWrapper.getPlugin().carpetaMoure(
					carpeta.getArxiuUuid(),
					arxiuUuidDesti);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public List<ContingutArxiu> importarDocumentsArxiu(ImportacioRegistreParamsDto params) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Importar documents";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("numeroRegistre", params.getNumeroRegistre());

		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
			String tipusRegistreLabel = null;
			String dataPresentacioStr = null;
			String numeroRegistreStr = null;
			String codiEniStr = null;

			if (params.getTipusImportacio().equals(TipusImportEnumDto.NUMERO_REGISTRE)) {
				DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
				dataPresentacioStr = "'" + dateFormat.format(params.getDataPresentacioFormatted()) + "'";
				tipusRegistreLabel = "'" + params.getTipusRegistre().getLabel() + "'";
				numeroRegistreStr = "'" + params.getNumeroRegistre() + "'";
			} else {
				codiEniStr = "'" + params.getCodiEni() + "'";
			}
			// Aprofitam el mètode documentVersions per fer la importació
			String paramsJson = "{" +
									"'tipusImportacio' : '" + params.getTipusImportacio().name() + "'," +
									"'numeroRegistre' : " + numeroRegistreStr + "," +
									"'tipusRegistre' : " + tipusRegistreLabel + "," +
									"'dataPresentacio' : " + dataPresentacioStr + "," +
									"'codiEni' : " + codiEniStr + "" +
								"}";

			List<ContingutArxiu> contingutArxiu = arxiuPluginWrapper.getPlugin().documentVersions(paramsJson);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return contingutArxiu;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public Document importarDocument(
			String arxiuUuidPare,
			String arxiuUuid,
			boolean moureDocument) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Importar documents";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"arxiuUuid",
				arxiuUuid);
		long t0 = System.currentTimeMillis();
		IArxiuPluginWrapper arxiuPluginWrapper = getArxiuPlugin();
		String endpoint = arxiuPluginWrapper.getEndpoint();

		try {
//			Document document = arxiuPluginWrapper.getPlugin().documentDetalls(
//					arxiuUuid,
//					null,
//					false);
//			document.setIdentificador(
//					arxiuUuid);
			Document document = null;
			if (moureDocument) {
				// Si és de registre moure el document
				ContingutArxiu nouContingut = arxiuPluginWrapper.getPlugin().documentCopiar(
						arxiuUuid,
						arxiuUuidPare);
				document = arxiuPluginWrapper.getPlugin().documentDetalls(
						nouContingut.getIdentificador(),
						null,
						false);
			} else {
				// Si és una importació amb ENI fer un linkdocument
				// Empram el mètode carpetaCopiar per no disposar d'un mètode específic per
				// vincular.
				ContingutArxiu nouContingut = arxiuPluginWrapper.getPlugin().carpetaCopiar(
						arxiuUuid,
						arxiuUuidPare);
				document = arxiuPluginWrapper.getPlugin().documentDetalls(
						nouContingut.getIdentificador(),
						null,
						false);
				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_ARXIU,
						accioDescripcio,
						arxiuPluginWrapper.getEndpoint(),
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
				return document;
			}
			return document;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin d'arxiu digital: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_ARXIU,
					accioDescripcio,
					arxiuPluginWrapper.getEndpoint(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.arxiu", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU, errorDescripcio, ex);
		}
	}

	public String portafirmesUpload(
			DocumentEntity document,
			String motiu,
			PortafirmesPrioritatEnum prioritat,
			Date dataCaducitat,
			String documentTipus,
			String[] responsables,
			MetaDocumentFirmaSequenciaTipusEnumDto fluxTipus,
			String fluxId,
			List<DocumentEntity> annexos,
			String transaccioId) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(document.getId()));
		long t0 = System.currentTimeMillis();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();

		Map<String, String> accioParams = getAccioParamsPerPortaFirmesUpload(
				document,
				motiu,
				prioritat,
				dataCaducitat,
				documentTipus,
				responsables,
				fluxTipus,
				fluxId,
				annexos);
		List<PortafirmesDocument> portafirmesAnnexos = null;
		PortafirmesDocument portafirmesDocument = new PortafirmesDocument();
		portafirmesDocument.setExpedientUuid(document.getExpedient().getArxiuUuid());
		portafirmesDocument.setTitol(document.getNom());
		portafirmesDocument.setDescripcio(document.getDescripcio());
		portafirmesDocument.setFirmat(false);

		FitxerDto fitxerOriginal = documentHelper.getFitxerAssociat(document, null);
		FitxerDto fitxerConvertit = this.conversioConvertirPdf(fitxerOriginal, null);
		portafirmesDocument.setArxiuNom(fitxerConvertit.getNom());
		portafirmesDocument.setArxiuContingut(fitxerConvertit.getContingut());
		portafirmesDocument.setArxiuUuid(document.getArxiuUuid());
		if (annexos != null && !annexos.isEmpty()) {
			portafirmesAnnexos = new ArrayList<PortafirmesDocument>();
			for (DocumentEntity annex : annexos) {
				PortafirmesDocument portafirmesAnnex = new PortafirmesDocument();
				portafirmesAnnex.setTitol(annex.getNom());
				portafirmesAnnex.setFirmat(false);
				FitxerDto annexFitxerOriginal = documentHelper.getFitxerAssociat(annex,null);
				FitxerDto annexFitxerConvertit = this.conversioConvertirPdf(annexFitxerOriginal,null);
				portafirmesAnnex.setArxiuNom(annexFitxerConvertit.getNom());
				portafirmesAnnex.setArxiuContingut(annexFitxerConvertit.getContingut());
				portafirmesAnnexos.add(portafirmesAnnex);
			}
		}

		List<PortafirmesFluxBloc> flux = new ArrayList<PortafirmesFluxBloc>();
		if (fluxId == null) {
			if (MetaDocumentFirmaSequenciaTipusEnumDto.SERIE.equals(fluxTipus)) {
				for (String responsable : responsables) {
					PortafirmesFluxBloc bloc = new PortafirmesFluxBloc();
					bloc.setMinSignataris(1);
					bloc.setDestinataris(new String[] { responsable });
					bloc.setObligatorietats(new boolean[] { true });
					flux.add(bloc);
				}
			} else if (MetaDocumentFirmaSequenciaTipusEnumDto.PARALEL.equals(fluxTipus)) {
				PortafirmesFluxBloc bloc = new PortafirmesFluxBloc();
				bloc.setMinSignataris(responsables.length);
				bloc.setDestinataris(responsables);
				boolean[] obligatorietats = new boolean[responsables.length];
				Arrays.fill(obligatorietats,true);
				bloc.setObligatorietats(obligatorietats);
				flux.add(bloc);
			}
		}
		try {

			String remitent = "Aplicació RIPEA";
			UsuariDto usuari = aplicacioService.getUsuariActual();
			if (usuari != null) {
				remitent += " - Gestor: " + usuari.getNom();
			}

			if (cacheHelper.mostrarLogsIntegracio()) {
				String entitatCodi = configHelper.getEntitatActualCodi();
				String organCodi = configHelper.getOrganActualCodi();
				logger.info("[PFI] Enviament de document a firmar: " + portafirmesDocument.getTitol());
				logger.info("[PFI] Entitat codi: " + entitatCodi);
				logger.info("[PFI] Organ codi: " + organCodi);
				logger.info("[PFI] DocumentTipus: " + documentTipus);
				logger.info("[PFI] Motiu: " + motiu);
				logger.info("[PFI] Class: " + portafirmesPlugin.getClass().getCanonicalName());
				if (portafirmesPlugin instanceof RipeaAbstractPluginProperties) {
					logger.info("[PFI] Url: " + ((RipeaAbstractPluginProperties) portafirmesPlugin).getProperty("plugin.portafirmes.firmasimpleasync.url"));
					logger.info("[PFI] User: " + ((RipeaAbstractPluginProperties) portafirmesPlugin).getProperty("plugin.portafirmes.firmasimpleasync.username"));
				}
			}

			String portafirmesEnviamentId = portafirmesPlugin.upload(
					portafirmesDocument,
					documentTipus,
					motiu,
					remitent,
					prioritat,
					null,
					flux,
					fluxId,
					portafirmesAnnexos,
					false,
					transaccioId);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					"Enviament de document a firmar",
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return portafirmesEnviamentId;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					"Enviament de document a firmar",
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public PortafirmesDocument portafirmesDownload(DocumentPortafirmesEntity documentPortafirmes) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentPortafirmes.getDocument().getId()));

		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Descarregar document firmat";
		Map<String, String> accioParams = new HashMap<String, String>();
		DocumentEntity document = documentPortafirmes.getDocument();
		accioParams.put("documentId", document.getId().toString());
		accioParams.put("documentPortafirmesId", documentPortafirmes.getId().toString());
		accioParams.put("portafirmesId", Long.valueOf(documentPortafirmes.getPortafirmesId()).toString());
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		PortafirmesDocument portafirmesDocument = null;

		try {
			portafirmesDocument = portafirmesPlugin.download(documentPortafirmes.getPortafirmesId());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return portafirmesDocument;
		} catch (Exception ex) {
			String errorDescripcio = "Error al descarregar el document firmat";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public void portafirmesDelete(DocumentPortafirmesEntity documentPortafirmes) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(documentPortafirmes.getDocument().getId()));

		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Esborrar document enviat a firmar";
		Map<String, String> accioParams = new HashMap<String, String>();
		DocumentEntity document = documentPortafirmes.getDocument();
		accioParams.put("documentId", document.getId().toString());
		accioParams.put("documentPortafirmesId", documentPortafirmes.getId().toString());
		accioParams.put("portafirmesId", Long.valueOf(documentPortafirmes.getPortafirmesId()).toString());
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();

		try {
			portafirmesPlugin.delete(documentPortafirmes.getPortafirmesId());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public List<PortafirmesDocumentTipusDto> portafirmesFindDocumentTipus() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());

		String accioDescripcio = "Consulta de tipus de document";
		long t0 = System.currentTimeMillis();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		try {
			List<PortafirmesDocumentTipus> tipus = portafirmesPlugin.findDocumentTipus();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			if (tipus != null) {
				List<PortafirmesDocumentTipusDto> resposta = new ArrayList<PortafirmesDocumentTipusDto>();
				for (PortafirmesDocumentTipus t : tipus) {
					PortafirmesDocumentTipusDto dto = new PortafirmesDocumentTipusDto();
					dto.setId(t.getId());
					dto.setCodi(t.getCodi());
					dto.setNom(t.getNom());
					resposta.add(dto);
				}
				return resposta;
			} else {
				return null;
			}
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public boolean portafirmesEnviarDocumentEstampat() {
		return !getPortafirmesPlugin().isCustodiaAutomatica();
	}

	public PortafirmesIniciFluxRespostaDto portafirmesIniciarFluxDeFirma(boolean isPlantilla, String urlReturn) throws SistemaExternException {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Iniciant flux de firma";
		long t0 = System.currentTimeMillis();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		PortafirmesIniciFluxRespostaDto transaccioResponseDto = new PortafirmesIniciFluxRespostaDto();
		try {

			UsuariDto usuariDto = aplicacioService.getUsuariActual();
			String idioma = usuariDto.getIdioma();
			String usuariCodi = usuariDto.getCodi();

			Boolean filtrarPerUsuariActual = aplicacioService.propertyBooleanFindByKey(PropertyConfig.FILTRAR_USUARI_DESCRIPCIO);
			boolean saveUserActual = false;
			if (filtrarPerUsuariActual == null || filtrarPerUsuariActual.equals(true)) {
				saveUserActual = true;
			}
			PortafirmesIniciFluxResposta transaccioResponse = portafirmesPlugin.iniciarFluxDeFirma(
					idioma,
					isPlantilla,
					null,
					saveUserActual ? "user=" + usuariCodi : null,
					!saveUserActual,
					urlReturn);
			if (transaccioResponse != null) {
				transaccioResponseDto.setIdTransaccio(transaccioResponse.getIdTransaccio());
				transaccioResponseDto.setUrlRedireccio(transaccioResponse.getUrlRedireccio());
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return transaccioResponseDto;
		} catch (Exception ex) {
			String errorDescripcio = ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public PortafirmesFluxRespostaDto portafirmesRecuperarFluxDeFirma(String idTransaccio) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant flux de firma";
		long t0 = System.currentTimeMillis();
		PortafirmesFluxRespostaDto respostaDto;
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();

		try {
			respostaDto = new PortafirmesFluxRespostaDto();
			PortafirmesFluxResposta resposta = portafirmesPlugin.recuperarFluxDeFirmaByIdTransaccio(idTransaccio);

			if (resposta != null) {
				respostaDto.setError(resposta.isError());
				respostaDto.setFluxId(resposta.getFluxId());
				respostaDto.setNom(resposta.getNom());
				respostaDto.setDescripcio(resposta.getDescripcio());
				respostaDto.setEstat(resposta.getEstat() != null ? PortafirmesFluxEstatDto.valueOf(resposta.getEstat().toString()) : null);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return respostaDto;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public List<PortafirmesCarrecDto> portafirmesRecuperarCarrecs() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant els càrrecs disponibles";
		long t0 = System.currentTimeMillis();
		List<PortafirmesCarrecDto> carrecsDto = new ArrayList<PortafirmesCarrecDto>();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();

		try {
			List<PortafirmesCarrec> portafirmesCarrecs = portafirmesPlugin.recuperarCarrecs();
			for (PortafirmesCarrec portafirmesCarrec : portafirmesCarrecs) {
				PortafirmesCarrecDto carrecDto = new PortafirmesCarrecDto();
				carrecDto.setCarrecId(portafirmesCarrec.getCarrecId());
				carrecDto.setCarrecName(portafirmesCarrec.getCarrecName());
				carrecDto.setEntitatId(portafirmesCarrec.getEntitatId());
				carrecDto.setUsuariPersonaId(portafirmesCarrec.getUsuariPersonaId());
				carrecDto.setUsuariPersonaNif(portafirmesCarrec.getUsuariPersonaNif());
				carrecDto.setUsuariPersonaEmail(portafirmesCarrec.getUsuariPersonaEmail());
				carrecDto.setUsuariPersonaNom(portafirmesCarrec.getUsuariPersonaNom());
				carrecsDto.add(carrecDto);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return carrecsDto;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public PortafirmesCarrecDto portafirmesRecuperarCarrec(String carrecId) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperan un càrrec a partir del seu ID";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("carrecId", carrecId);
		long t0 = System.currentTimeMillis();
		PortafirmesCarrecDto carrecDto = new PortafirmesCarrecDto();

		logger.info("portafirmesRecuperarCarrec("+carrecId+")");
		String entitatCodi = configHelper.getEntitatActualCodi();
		String organCodi = configHelper.getOrganActualCodi();
		logger.info("portafirmesRecuperarCarrec > Cridam a getPortafirmesPlugin("+entitatCodi+", "+organCodi+")");
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		Properties pps = ((RipeaAbstractPluginProperties) portafirmesPlugin).getPluginProperties();
		logger.info("portafirmesRecuperarCarrec > properties:"+pps.toString());

		try {
			PortafirmesCarrec portafirmesCarrec = portafirmesPlugin.recuperarCarrec(carrecId);
			carrecDto.setCarrecId(
					portafirmesCarrec.getCarrecId());
			carrecDto.setCarrecName(
					portafirmesCarrec.getCarrecName());
			carrecDto.setEntitatId(
					portafirmesCarrec.getEntitatId());
			carrecDto.setUsuariPersonaId(
					portafirmesCarrec.getUsuariPersonaId());
			carrecDto.setUsuariPersonaNif(
					portafirmesCarrec.getUsuariPersonaNif());
			carrecDto.setUsuariPersonaEmail(
					portafirmesCarrec.getUsuariPersonaEmail());
			carrecDto.setUsuariPersonaNom(
					portafirmesCarrec.getUsuariPersonaNom());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return carrecDto;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmes", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public void portafirmesTancarFluxDeFirma(String idTransaccio) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Tancant flux de firma";
		long t0 = System.currentTimeMillis();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();

		try {
			portafirmesPlugin.tancarTransaccioFlux(idTransaccio);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
	}

	public List<DigitalitzacioPerfilDto> digitalitzacioPerfilsDisponibles() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		String idioma = aplicacioService.getUsuariActual().getIdioma();

		if (idioma != null)
			idioma = idioma.toLowerCase();

		accioParams.put("idioma",idioma);
		List<DigitalitzacioPerfilDto> perfilsDto = new ArrayList<DigitalitzacioPerfilDto>();
		DigitalitzacioPlugin digitalitzacioPlugin = getDigitalitzacioPlugin();
		String endpoint = digitalitzacioPlugin.getEndpointURL();
		try {
			List<DigitalitzacioPerfil> perfils = digitalitzacioPlugin.recuperarPerfilsDisponibles(
					idioma);
			if (perfils != null) {
				for (DigitalitzacioPerfil perfil : perfils) {
					DigitalitzacioPerfilDto perfilDto = new DigitalitzacioPerfilDto();
					perfilDto.setCodi(
							perfil.getCodi());
					perfilDto.setNom(
							perfil.getNom());
					perfilDto.setDescripcio(
							perfil.getDescripcio());
					perfilDto.setTipus(
							perfil.getTipus());
					perfilsDto.add(
							perfilDto);
				}
			}

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Recuperant perfils disponibles",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return perfilsDto;
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Recuperant perfils disponibles",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de digitalitzacio",
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Error al accedir al plugin de digitalitzacio", ex);
		}
	}

	public DigitalitzacioTransaccioRespostaDto digitalitzacioIniciarProces(
			String idioma,
			String codiPerfil,
			UsuariDto funcionari,
			String urlReturn) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"idioma",
				idioma);
		accioParams.put(
				"codiPerfil",
				codiPerfil);
		accioParams.put(
				"funcionari",
				funcionari.getCodi());
		accioParams.put(
				"urlReturn",
				urlReturn);

		DigitalitzacioTransaccioRespostaDto respostaDto = new DigitalitzacioTransaccioRespostaDto();
		DigitalitzacioPlugin digitalitzacioPlugin = getDigitalitzacioPlugin();
		String endpoint = digitalitzacioPlugin.getEndpointURL();
		try {
			DigitalitzacioTransaccioResposta resposta = digitalitzacioPlugin.iniciarProces(
					codiPerfil,
					idioma,
					funcionari,
					urlReturn);
			if (resposta != null) {
				respostaDto.setIdTransaccio(
						resposta.getIdTransaccio());
				respostaDto.setUrlRedireccio(
						resposta.getUrlRedireccio());
				respostaDto.setReturnScannedFile(
						resposta.isReturnScannedFile());
				respostaDto.setReturnSignedFile(
						resposta.isReturnSignedFile());
			}

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Iniciant procés digitalització",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Recuperant perfils disponibles",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de digitalitzacio",
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Error al accedir al plugin de digitalitzacio", ex);
		}
		return respostaDto;
	}

	public DigitalitzacioResultatDto digitalitzacioRecuperarResultat(
			String idTransaccio,
			boolean returnScannedFile,
			boolean returnSignedFile) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"idTransaccio",
				idTransaccio);
		accioParams.put(
				"returnScannedFile",
				String.valueOf(
						returnScannedFile));
		accioParams.put(
				"returnSignedFile",
				String.valueOf(
						returnSignedFile));

		DigitalitzacioResultatDto resultatDto = new DigitalitzacioResultatDto();
		DigitalitzacioPlugin digitalitzacioPlugin = getDigitalitzacioPlugin();
		String endpoint = digitalitzacioPlugin.getEndpointURL();
		try {
			DigitalitzacioResultat resultat = digitalitzacioPlugin.recuperarResultat(
					idTransaccio,
					returnScannedFile,
					returnSignedFile);
			if (resultat != null) {
				resultatDto.setError(
						resultat.isError());
				resultatDto.setErrorDescripcio(
						resultat.getErrorDescripcio());
				resultatDto.setEstat(
						resultat.getEstat() != null ? DigitalitzacioEstatDto.valueOf(
								resultat.getEstat().toString()) : null);
				resultatDto.setContingut(
						resultat.getContingut());
				resultatDto.setNomDocument(
						resultat.getNomDocument());
				resultatDto.setMimeType(
						resultat.getMimeType());
				resultatDto.setEniTipoFirma(
						resultat.getEniTipoFirma());
				resultatDto.setIdioma(
						resultat.getIdioma());
				resultatDto.setResolucion(
						resultat.getResolucion());

				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_DIGITALITZACIO,
						"Recuperant resultat digitalització",
						digitalitzacioPlugin.getEndpointURL(),
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			}
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Recuperant perfils disponibles",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de digitalitzacio",
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Error al accedir al plugin de digitalitzacio", ex);

		}
		return resultatDto;
	}

	public void digitalitzacioTancarTransaccio(String idTransaccio) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("idTransaccio",	idTransaccio);
		DigitalitzacioPlugin digitalitzacioPlugin = getDigitalitzacioPlugin();
		String endpoint = digitalitzacioPlugin.getEndpointURL();
		try {
			digitalitzacioPlugin.tancarTransaccio(idTransaccio);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Tancant transacció digitalització",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Recuperant perfils disponibles",
					digitalitzacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de digitalitzacio",
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.digitalitzacio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Error al accedir al plugin de digitalitzacio", ex);
		}
	}

	public PortafirmesFluxInfoDto portafirmesRecuperarInfoFluxDeFirma(
			String plantillaFluxId,
			String idioma,
			boolean signerInfo) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant detall flux de firma";
		long t0 = System.currentTimeMillis();
		PortafirmesFluxInfoDto respostaDto;
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		try {
			respostaDto = new PortafirmesFluxInfoDto();
			PortafirmesFluxInfo resposta = portafirmesPlugin.recuperarFluxDeFirmaByIdPlantilla(
					plantillaFluxId,
					idioma,
					signerInfo);
			if (resposta != null) {
				respostaDto.setNom(
						resposta.getNom());
				respostaDto.setDescripcio(
						resposta.getDescripcio());
			}

			if (signerInfo) {
				List<PortafirmesFluxSignerDto> destinataris = new ArrayList<PortafirmesFluxSignerDto>();
				for (PortafirmesFluxSigner signer : resposta.getSigners()) {
					PortafirmesFluxSignerDto signerDto = new PortafirmesFluxSignerDto();
					signerDto.setNom(
							signer.getNom());
					signerDto.setLlinatges(
							signer.getLlinatges());
					signerDto.setNif(
							signer.getNif());
					signerDto.setObligat(
							signer.isObligat());

					for (PortafirmesFluxReviser revisor : signer.getRevisors()) {
						PortafirmesFluxReviserDto revisorDto = new PortafirmesFluxReviserDto();
						revisorDto.setNom(
								revisor.getNom());
						revisorDto.setLlinatges(
								revisor.getLlinatges());
						revisorDto.setNif(
								revisor.getNif());
						revisorDto.setObligat(
								revisor.isObligat());

						signerDto.getRevisors().add(
								revisorDto);
					}
					destinataris.add(
							signerDto);
				}

				respostaDto.setDestinataris(destinataris);
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					portafirmesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
		return respostaDto;
	}

	public String portafirmesRecuperarUrlPlantilla(
			String plantillaFluxId,
			String idioma,
			String returnUrl,
			boolean edicio) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant url flux de firma";
		long t0 = System.currentTimeMillis();
		String resposta = null;
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		try {
			resposta = portafirmesPlugin.recuperarUrlViewEditPlantilla(
					plantillaFluxId,
					idioma,
					returnUrl,
					edicio);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					portafirmesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
		return resposta;
	}

	/**
	 * Recupera les plantilles de firma disponibles:
	 *
	 * Issue 658: Quan es creava un flux de firma, a la descripció per defecte s’hi informava el codi de l’usuari actual per poder després "filtrar"
	 * els fluxos d’aquell usuari. Això es controla amb la propietat "es.caib.ripea.plugin.portafirmes.flux.filtrar.usuari.descripcio"
	 *
	 * - Plantilles del firmant = usuariActual si filtrar=true
	 * - Totes les plantilles si filtrar=false
	 *
	 * - EXTRA: Si li passes metaDocumentId, afegeix les plantilles definides al procediment. (isProcedimentDefault=true)
	 * - EXTRA: Si li passes addUserFluxes, afegeix les plantilles creades per el usuari actual. (isUsuariActual=true)
	 *
	 * La resta de plantilles que no pertanyen ni al prodeciment si al usuari, son les "comunes" del desplegable
	 */
	public List<PortafirmesFluxRespostaDto> portafirmesRecuperarPlantillesDisponibles(
			Long entitatId,
			Long metaDocumentId,
			boolean addUserFluxes,
			boolean filtrar) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant flux de firma";
		long t0 = System.currentTimeMillis();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		UsuariEntity usuari = usuariRepository.findByCodi(auth.getName());
		List<PortafirmesFluxRespostaDto> respostesDto = new ArrayList<PortafirmesFluxRespostaDto>();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		try {
			List<PortafirmesFluxResposta> plantilles = null;
			if (filtrar) {
				//Plantilles del usuari actual (A on el usuari es firmant), per selectors de enviament a PF desde tramitació (USER)
				plantilles = portafirmesPlugin.recuperarPlantillesPerFiltre(usuari.getIdioma(), usuari.getCodi());
			} else {
				//Totes les plantilles: per gestio del procediment (tipus de documents) (ADMIN)
				plantilles = portafirmesPlugin.recuperarPlantillesDisponibles(usuari.getIdioma());
			}

			if (plantilles != null) {
				//FLUXOS DE FIRMA COMUNS
				for (PortafirmesFluxResposta plantilla : plantilles) {
					PortafirmesFluxRespostaDto resposta = new PortafirmesFluxRespostaDto();
					resposta.setFluxId(plantilla.getFluxId());
					resposta.setNom(plantilla.getNom());
					resposta.setDescripcio(messageHelper.getMessage("portafirmesRecuperarPlantillesDisponibles.origen.comu"));
					respostesDto.add(resposta);
				}
			}

			if (addUserFluxes) {
				List<FluxFirmaUsuariEntity> plantillesUsuari = fluxFirmaUsuariRepository.findByEntitatIdAndUsuariCodi(entitatId, auth.getName());
				//FLUXOS DE FIRMA CREAT EXPRESSAMENT PER L'USUARI ACTUAL
				for (FluxFirmaUsuariEntity fluxFirmaUsuari : plantillesUsuari) {
					PortafirmesFluxRespostaDto fluxUsuari = new PortafirmesFluxRespostaDto();
					fluxUsuari.setFluxId(fluxFirmaUsuari.getPortafirmesFluxId());
					fluxUsuari.setNom(fluxFirmaUsuari.getNom());
					fluxUsuari.setDescripcio(messageHelper.getMessage("portafirmesRecuperarPlantillesDisponibles.origen.usuari"));
					fluxUsuari.setUsuariActual(true);
					respostesDto.add(fluxUsuari);
				}
			}

			if (metaDocumentId!=null) {
				List<MetaDocumentFluxPortafibEntity> fluxosProcediment = metaDocumentFluxPortafibRepository.findByMetaDocumentId(metaDocumentId);
//				List<PortafirmesFluxInfo> fluxosPerDefecteAfegir = new ArrayList<PortafirmesFluxInfo>();
				//FLUXOS DE FIRMA DEL PROCEDIMENT
				if (fluxosProcediment!=null) {
					for (MetaDocumentFluxPortafibEntity fluxProcediment: fluxosProcediment) {
						PortafirmesFluxRespostaDto fluxDefault = new PortafirmesFluxRespostaDto();
						fluxDefault.setFluxId(fluxProcediment.getPortafirmesFluxId());
						fluxDefault.setNom(fluxProcediment.getPortafirmesFluxDesc());
						fluxDefault.setDescripcio(messageHelper.getMessage("portafirmesRecuperarPlantillesDisponibles.origen.proced"));
						fluxDefault.setProcedimentDefault(true);
						respostesDto.add(fluxDefault);
					}
				}
			}
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					portafirmesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
		return respostesDto;
	}

	public boolean portafirmesEsborrarPlantillaFirma(
			String idioma,
			String plantillaFluxId) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Esborrant flux de firma";
		long t0 = System.currentTimeMillis();
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		boolean esborrat;
		try {
			esborrat = portafirmesPlugin.esborrarPlantillaFirma(idioma, plantillaFluxId);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					portafirmesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
		return esborrat;
	}

	public String portafirmesRecuperarUrlEstatFluxFirmes(
			long portafirmesId,
			String idioma) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Recuperant url estat flux de firmes";
		long t0 = System.currentTimeMillis();
		String resposta = null;
		PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin();
		String endpoint = portafirmesPlugin.getEndpointURL();
		try {
			resposta = portafirmesPlugin.recuperarUrlViewEstatFluxDeFirmes(portafirmesId, idioma);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de portafirmes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PFIRMA,
					accioDescripcio,
					portafirmesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.portafirmesFlux", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA, errorDescripcio, ex);
		}
		return resposta;
	}

	public String conversioConvertirPdfArxiuNom(String nomOriginal) {
		return getConversioPlugin().getNomArxiuConvertitPdf(nomOriginal);
	}

	/**
	 * Extensions (en minúscules) que el plugin de conversió de l'entitat actual pot convertir a PDF, "pdf" inclòs.
	 * Es fa servir el plugin de l'entitat (o general), no el dels òrgans. Si no es pot obtenir el plugin, només "pdf".
	 */
	public Set<String> conversioExtensionsConvertiblesPdf() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		try {
			if (entitatCodi != null) {
				return getConversioPlugin(entitatCodi, null).getExtensionsConvertiblesPdf();
			}
		} catch (Exception ex) {
			logger.warn("No s'ha pogut obtenir el plugin de conversió per saber les extensions convertibles a PDF (entitat=" + entitatCodi + "): " + ex.getMessage());
		}
		return Collections.singleton("pdf");
	}

	public FitxerDto conversioConvertirPdf(FitxerDto original, String urlPerEstampar) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Conversió de document a PDF";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("arxiuOriginalNom", original.getNom());
		accioParams.put("arxiuOriginalTamany", Integer.valueOf(original.getContingut().length).toString());
		ConversioPlugin conversioPlugin = getConversioPlugin();
		String endpoint = conversioPlugin.getEndpointURL();
		long t0 = System.currentTimeMillis();
		try {
			ConversioArxiu convertit = conversioPlugin.convertirPdfIEstamparUrl(
					new ConversioArxiu(original.getNom(), original.getContingut()),
					urlPerEstampar);
			accioParams.put(
					"arxiuConvertitNom",
					convertit.getArxiuNom());
			accioParams.put(
					"arxiuConvertitTamany",
					Integer.valueOf(convertit.getArxiuContingut().length).toString());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_CONVERT,
					accioDescripcio,
					conversioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			FitxerDto resposta = new FitxerDto();
			resposta.setNom(convertit.getArxiuNom());
			resposta.setContingut(convertit.getArxiuContingut());
			resposta.setContentType("application/pdf");
			applicationHelper.stopTimer(sample, "METRICS@Integracions.conversio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resposta;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de conversió de documents: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_CONVERT,
					accioDescripcio,
					conversioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.conversio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONVERT, errorDescripcio, ex);
		}
	}

	public ProcedimentDto procedimentFindByCodiSia(
			String codiDir3,
			String codiSia) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Consulta del procediment per codi SIA";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codiDir3",	codiDir3);
		accioParams.put("codiSia", codiSia);
		ProcedimentPlugin procedimentPlugin = getProcedimentPlugin();
		long t0 = System.currentTimeMillis();
		String endpoint = procedimentPlugin.getEndpointURL();
		try {
			ProcedimentDto procediment = procedimentPlugin.findAmbCodiSia(codiDir3, codiSia);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_PROCEDIMENT,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.rolsac", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return procediment;
		} catch (Exception ex) {
			String errorDescripcio = "Error al consultar el procediment per codi SIA: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_PROCEDIMENT,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.rolsac", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_PROCEDIMENT, errorDescripcio, ex);
		}
	}

	public List<Pais> dadesExternesPaisosFindAll() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de tots els paisos";
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Pais> paisos = dadesExternesPlugin.paisFindAll();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return paisos;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public Pais dadesExternesPaisFindByCodi(String codiPais) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta del pais "+codiPais;
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codiPais", codiPais);
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Pais> paisos = dadesExternesPlugin.paisFindAll();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			if (paisos!=null) {
				for (Pais pais: paisos) {
					if (pais.getCodi().equals(codiPais)) {
						return pais;
					}
				}
			}
			return null;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<ComunitatAutonoma> dadesExternesComunitatsFindAll() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de totes les comunitats";
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<ComunitatAutonoma> comunitats = dadesExternesPlugin.comunitatFindAll();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return comunitats;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<Provincia> dadesExternesProvinciesFindAll() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de totes les províncies";
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Provincia> provincies = dadesExternesPlugin.provinciaFindAll();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return provincies;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public Provincia dadesExternesProvinciesFindByCodi(String provinciaCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de província per codi "+provinciaCodi;
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("provinciaCodi", provinciaCodi);
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Provincia> provincies = dadesExternesPlugin.provinciaFindAll();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			if (provincies!=null) {
				for (Provincia prov: provincies) {
					if (prov.getCodi().equals(provinciaCodi)) {
						return prov;
					}
				}
			}
			return null;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<Provincia> dadesExternesProvinciesFindAmbComunitat(
			String comunitatCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de les províncies d'una comunitat";
		Map<String, String> accioParams = new HashMap<String, String>();
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		accioParams.put("comunitatCodi", comunitatCodi);
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Provincia> provincies = dadesExternesPlugin.provinciaFindByComunitat(comunitatCodi);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return provincies;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<Municipi> dadesExternesMunicipisFindAmbProvincia(String provinciaCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta dels municipis d'una província";
		Map<String, String> accioParams = new HashMap<String, String>();
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		accioParams.put("provinciaCodi", provinciaCodi);
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Municipi> municipis = dadesExternesPlugin.municipiFindByProvincia(provinciaCodi);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return municipis;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public Municipi dadesExternesMunicipisFindByCodi(String provinciaCodi, String municipiCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta del municipi amb codi "+municipiCodi;
		Map<String, String> accioParams = new HashMap<String, String>();
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		accioParams.put("provinciaCodi", provinciaCodi);
		accioParams.put("municipiCodi", municipiCodi);
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Municipi> municipis = dadesExternesPlugin.municipiFindByProvincia(provinciaCodi);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			if (municipis!=null) {
				for (Municipi muni: municipis) {
					if (muni.getCodi().equals(municipiCodi)) {
						return muni;
					}
				}
			}
			return null;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<Municipi> dadesExternesMunicipisFindAmbProvinciaPinbal(String provinciaCodi) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta dels municipis d'una província per consultes a PINBAL";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("provinciaCodi", provinciaCodi);
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPinbalPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<Municipi> municipis = dadesExternesPlugin.municipiFindByProvincia(provinciaCodi);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return municipis;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes PINBAL";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<NivellAdministracioDto> dadesExternesNivellsAdministracioAll() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de nivells d'administració";
		Map<String, String> accioParams = new HashMap<String, String>();
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<NivellAdministracioDto> nivellAdministracio = conversioTipusHelper.convertirList(
					dadesExternesPlugin.nivellAdministracioFindAll(),
					NivellAdministracioDto.class);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return nivellAdministracio;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public List<TipusViaDto> dadesExternesTipusViaAll() {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta de tipus de via";
		Map<String, String> accioParams = new HashMap<String, String>();
		DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin();
		String endpoint = dadesExternesPlugin.getEndpointURL();
		try {
			List<TipusViaDto> tipusVies = conversioTipusHelper.convertirList(
					dadesExternesPlugin.tipusViaFindAll(),
					TipusViaDto.class);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return tipusVies;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de dades externes";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DADESEXT,
					accioDescripcio,
					dadesExternesPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.dir3", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT, errorDescripcio, ex);
		}
	}

	public RespostaConsultaRegistre obtenerAsientoRegistral(
			String codiDir3Entitat,
			String numeroRegistreFormatat,
			Long tipusRegistre,
			boolean ambAnnexos) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta del l'assentament registral";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codiDir3Entitat", codiDir3Entitat);
		accioParams.put("numeroRegistreFormatat", numeroRegistreFormatat);
		accioParams.put("tipusRegistre", String.valueOf(tipusRegistre));
		accioParams.put("ambAnnexos", String.valueOf(ambAnnexos));

		RegistrePlugin registrePlugin = getRegistrePlugin();
		String endpoint = registrePlugin.getEndpointURL();
		try {
			RespostaConsultaRegistre resposta = registrePlugin.obtenerAsientoRegistral(
					codiDir3Entitat,
					numeroRegistreFormatat,
					tipusRegistre,
					ambAnnexos);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_REGISTRE,
					accioDescripcio,
					endpoint,
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.regweb", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resposta;
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de REGWEB";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_REGISTRE,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.regweb", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_REGISTRE, errorDescripcio, ex);
		}
	}

	public SignatureInfoDto detectSignedAttachedUsingPdfReader(
			byte[] documentContingut,
			String contentType) {

		boolean isSigned = isFitxerSigned(
				documentContingut,
				contentType);
		boolean validationError = false; // !isSigned;
		String validationErrorMsg = ""; // "error error error error error error ";

		return new SignatureInfoDto(isSigned, validationError, validationErrorMsg);
	}

	private boolean isFitxerSigned(
			byte[] contingut,
			String contentType) {

		if (contentType.equals(
				"application/pdf")) {
			PdfReader reader;
			try {
				reader = new PdfReader(contingut);
				AcroFields acroFields = reader.getAcroFields();
				List<String> signatureNames = acroFields.getSignatureNames();
				if (signatureNames != null && !signatureNames.isEmpty()) {
					return true;
				} else {
					return false;
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		} else {
			return false;
		}
	}

	/**
	 * Indica si l'error retornat pel validador de firmes fa referència a una firma concreta del document
	 * (i per tant la firma s'ha de considerar errònia), i no a un error de comunicació o del servei.
	 * Casos coneguts de @firma:
	 * - "(VALIDATION) Se ha producido un error accediendo a la revisión del diccionario [SignatureN]"
	 * - "InvalidNotSignerCertificate"
	 * - "SignatureManagerException: Se ha producido un error procesando los atributos signature-time-stamp
	 *    de la firma contenida en el diccionario de firma [SignatureN]" (segell de temps que @firma no pot processar)
	 * Els errors de connexió (p.ex. "Could not send Message") no hi entren: no s'han d'eliminar firmes vàlides
	 * perquè el validador no estigui disponible.
	 */
	static boolean isErrorValidacioFirmaConcreta(String missatge) {
		if (missatge == null) {
			return false;
		}
		return missatge.contains("(VALIDATION)")
				|| missatge.contains("InvalidNotSignerCertificate")
				|| missatge.contains("diccionario de firma [");
	}

	private boolean isFitxerSignedSenseExcepcio(
			byte[] contingut,
			String contentType) {
		try {
			return contentType != null && isFitxerSigned(contingut, contentType);
		} catch (Exception e) {
			logger.warn("No s'ha pogut comprovar si el fitxer conté firmes", e);
			return false;
		}
	}

	public SignatureInfoDto detectaFirmaDocument(byte[] contingut, String contentType) {
		if (aplicacioService.getBooleanJbossProperty(PropertyConfig.VALIDATE_SIGNATURE_ATTACHED, true)) {
			return detectSignedAttachedUsingValidateSignaturePlugin(contingut, contentType);
		} else {
			return detectSignedAttachedUsingPdfReader(contingut, contentType);
		}
	}

	/**
	 * Aquesta funció es crida només en el OnChange de la modal de document, al seleccionar un fitxer,
	 * per saber si donar la opció de adjuntar firma separada o no.
	 *
	 * Per tant el documentContingut es el del fitxer adjunt, nomes es comprova si ja té firma o no.
	 * En cas de no tenir-ne, el usuari podrà adjuntar el fitxer de firma, contingut el qual ja no passarà per aquesta funció.
	 *
	 * Quant s'adjunta un segon fitxer que es el de la firma, no es valida per aqui, sino al guardar.
	 */
	public SignatureInfoDto detectSignedAttachedUsingValidateSignaturePlugin(
			byte[] documentContingut,
			String firmaContentType) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		IValidateSignaturePluginWrapper validaSignaturaPlugin = getValidaSignaturaPlugin();
		String accioDescripcio = "Validació de firma";

		try {

			ValidateSignatureRequest validationRequest = new ValidateSignatureRequest();
			validationRequest.setSignatureData(documentContingut);
			SignatureRequestedInformation sri = new SignatureRequestedInformation();
			sri.setReturnSignatureTypeFormatProfile(true);
			sri.setReturnCertificateInfo(true);
			sri.setReturnValidationChecks(false);
			sri.setValidateCertificateRevocation(false);
			sri.setReturnCertificates(false);
			sri.setReturnTimeStampInfo(true);
			validationRequest.setSignatureRequestedInformation(sri);

			ValidateSignatureResponse validateSignatureResponse = validaSignaturaPlugin.getPlugin().validateSignature(validationRequest);

			ValidationStatus validationStatus = validateSignatureResponse.getValidationStatus();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_VALIDASIG,
					accioDescripcio,
					validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"Llibreria itextpdf",
					null,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "exito", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");
			if (validationStatus.getStatus() == 1) {
				return new SignatureInfoDto(true, false, null);
			} else {
				String missatge = validationStatus.getErrorMsg();
				if (missatge==null) {
					missatge = "Error no especificado al validar la firma del fichero.";
				} else if (missatge.indexOf("SignedDataNotProvided")>0) {
					missatge = "SignedDataNotProvided: Se debe aportar el fichero original.";
				} else if (!RolHelper.doesCurrentUserHasAdmin()) {
                    missatge = "Error al detectar firma de document. És possible que el document no es pugui guardar al Arxiu.";
                }
                return new SignatureInfoDto(true, true, missatge);
			}
		} catch (Exception e) {
			Throwable throwable = ExceptionHelper.getRootCauseOrItself(e);
			if (throwable.getMessage().contains("El formato de la firma no es valido(urn:oasis:names:tc:dss:1.0:resultmajor:RequesterError)")
					|| throwable.getMessage().contains("El formato de la firma no es válido(urn:oasis:names:tc:dss:1.0:resultmajor:RequesterError)")
					|| throwable.getMessage().contains("El documento OOXML no está firmado(urn:oasis:names:tc:dss:1.0:resultmajor:ResponderError)")
					|| throwable.getMessage().contains("El documento OOXML no está firmado.(urn:oasis:names:tc:dss:1.0:resultmajor:ResponderError)")
					|| throwable.getMessage().contains("La firma proporcionada no contiene un nodo <ds:Signature>")) {
				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_VALIDASIG,
						accioDescripcio,
						validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"Llibreria itextpdf",
						null,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "exito", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");
				return new SignatureInfoDto(false, false, null);
			} else if (isErrorValidacioFirmaConcreta(throwable.getMessage())
					&& isFitxerSignedSenseExcepcio(documentContingut, firmaContentType)) {
				//Hi ha validadors que retornen la firma invàlida com a excepció en lloc de com a status SIGNATURE_INVALID (-2).
				//@firma ho fa quan no pot validar o processar una firma concreta del document (veure isErrorValidacioFirmaConcreta);
				//PortaFIB fallaria igual en firmar en servidor sense eliminar-les.
				//Només es tracta com a firma invàlida si el fitxer realment conté firmes, igual que el cas del status.
				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_VALIDASIG,
						accioDescripcio,
						validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"Llibreria itextpdf",
						null,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "exito", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");
				String missatge = throwable.getMessage();
				if (!RolHelper.doesCurrentUserHasAdmin()) {
					missatge = "Error al detectar firma de document. És possible que el document no es pugui guardar al Arxiu.";
				}
				return new SignatureInfoDto(true, true, missatge);
			} else {
				logger.error("Error al detectar firma de document", e);
				integracioHelper.addAccioError(
						IntegracioHelper.INTCODI_VALIDASIG,
						accioDescripcio,
						validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"Llibreria itextpdf",
						null,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						throwable.getMessage(),
						e);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "error", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");
				return new SignatureInfoDto(false, true, e.getMessage());
			}
		}
	}


	public List<ArxiuFirmaDto> validaSignaturaObtenirFirmes(String uuid, boolean throwExceptionIfNotValid) {
		Document arxiuDocument = arxiuDocumentConsultar(null, uuid, null, true, false);
		//La firma sempre esta en el contingut, excepte per CADES_DET (TF04)
		return validaSignaturaObtenirFirmes(
				arxiuDocument.getNom(),
				documentHelper.getContingutFromArxiuDocument(arxiuDocument),
				documentHelper.getFirmaDetachedFromArxiuDocument(arxiuDocument),
				null,
				throwExceptionIfNotValid);
	}

	public List<ArxiuFirmaDto> validaSignaturaObtenirFirmes(
			String nomFitxer,
			byte[] documentContingut,
			byte[] firmaContingut,
			String firmaContentType,
			boolean throwExceptionIfNotValid) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Obtenir informació de document firmat";
		Map<String, String> accioParams = new HashMap<String, String>();
		if (documentContingut != null) {
			accioParams.put("documentContingut", documentContingut.length + " bytes");
		} else {
			accioParams.put("documentContingut", "<null>");
		}
		if (firmaContingut != null) {
			accioParams.put("firmaContingut", firmaContingut.length + " bytes");
		} else {
			accioParams.put("firmaContingut", "<null>");
		}
		accioParams.put("firmaContentType", firmaContentType);

		long t0 = System.currentTimeMillis();
		List<ArxiuFirmaDto> firmes = new ArrayList<ArxiuFirmaDto>();
		IValidateSignaturePluginWrapper validaSignaturaPlugin = null;

		try {

			if (getPropertyArxiuFirmaDetallsActiu()) {

				validaSignaturaPlugin = getValidaSignaturaPlugin();

				if (nomFitxer==null) {nomFitxer="ContingutFirma";}

				ValidateSignatureRequest validationRequest = new ValidateSignatureRequest();
				if (firmaContingut != null) {
					validationRequest.setSignedDocumentData(documentContingut);
					validationRequest.setSignatureData(firmaContingut);
				} else {
					validationRequest.setSignatureData(documentContingut);
				}

				SignatureRequestedInformation sri = new SignatureRequestedInformation();
				sri.setReturnSignatureTypeFormatProfile(true);
				sri.setReturnCertificateInfo(true);
				sri.setReturnValidationChecks(false);
				sri.setValidateCertificateRevocation(false);
				sri.setReturnCertificates(true);
				sri.setReturnTimeStampInfo(true);
				validationRequest.setSignatureRequestedInformation(sri);

				ValidateSignatureResponse validateSignatureResponse = validaSignaturaPlugin.getPlugin().validateSignature(validationRequest);

				ValidationStatus validationStatus = validateSignatureResponse.getValidationStatus();
				if (validationStatus.getStatus() != 1 && throwExceptionIfNotValid) {
					throw new RuntimeException(validationStatus.getErrorMsg());
				}

				List<ArxiuFirmaDetallDto> detalls = new ArrayList<ArxiuFirmaDetallDto>();
				ArxiuFirmaDto firma = new ArxiuFirmaDto();
				if (validateSignatureResponse.getSignatureDetailInfo() != null) {
					for (SignatureDetailInfo signatureInfo : validateSignatureResponse.getSignatureDetailInfo()) {
						ArxiuFirmaDetallDto detall = new ArxiuFirmaDetallDto();
						signatureInfo.getSignDate();
						TimeStampInfo timeStampInfo = signatureInfo.getTimeStampInfo();
						if (timeStampInfo != null) {
							detall.setData(timeStampInfo.getCreationTime());
						} else {
							detall.setData(signatureInfo.getSignDate());
						}
						InformacioCertificat certificateInfo = signatureInfo.getCertificateInfo();
						if (certificateInfo != null) {

							if (certificateInfo.getNifResponsable() != null)
								detall.setResponsableNif(certificateInfo.getNifResponsable());
							else
								detall.setResponsableNif(certificateInfo.getEntitatSubscriptoraNif());

							if (certificateInfo.getNomCompletResponsable() != null)
								detall.setResponsableNom(certificateInfo.getNomCompletResponsable());
							else
								detall.setResponsableNom(certificateInfo.getEntitatSubscriptoraNom());

							detall.setEmissorCertificat(certificateInfo.getEmissorOrganitzacio());
						}

						if (isObtenirDataFirmaFromAtributDocument() && detall.getResponsableNif() != null) {
							try {
								PDDocument document = PDDocument.load(new ByteArrayInputStream(documentContingut));
								for (PDSignature signature : document.getSignatureDictionaries()) {
									if (signature.getName() != null && signature.getName().contains(detall.getResponsableNif())) {
										detall.setData(signature.getSignDate().getTime());
									}
								}
								document.close();
							} catch (IOException ex) {
								logger.error("Hi ha hagut un problema recuperant l'hora de firma: " + ex.getMessage());
							}
						}
						detalls.add(detall);
					}
					firma.setAutofirma(false);
					if (firmaContingut != null) {
						firma.setContingut(firmaContingut);
					} else {
						firma.setContingut(documentContingut);
					}
					firma.setDetalls(detalls);
					firma.setPerfil(ArxiuConversions.toArxiuFirmaPerfilEnum(validateSignatureResponse.getSignProfile()));
					firma.setTipus(
							ArxiuConversions.toArxiuFirmaTipusEnum(
									validateSignatureResponse.getSignType(),
									validateSignatureResponse.getSignFormat()));
					firma.setTipusMime(firmaContentType);
					if (ArxiuFirmaTipusEnumDto.CADES_DET.equals(firma.getTipus())) {
						firma.setFitxerNom(nomFitxer+"_signature.csig");
					} else {
						firma.setFitxerNom(nomFitxer);
					}
					firmes.add(firma);
				}

				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_VALIDASIG,
						accioDescripcio,
						validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"N/D",
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "exito", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");

			} else {
				ArxiuFirmaDto firma = documentHelper.getArxiuFirmaPades(nomFitxer, documentContingut);
				firmes = Arrays.asList(firma);
			}

			if (isValidacioFirmaAgilActiva()) {
				validaSignaturaAgilObtenirFirmes(firmes, documentContingut);
			}

			return firmes;

		} catch (Exception ex) {
			String errorDescripcio = "Error validant la firma del document: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_VALIDASIG,
					accioDescripcio,
					validaSignaturaPlugin!=null?validaSignaturaPlugin.getEndpoint():"N/D",
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);

			if (validaSignaturaPlugin!=null)
				applicationHelper.stopTimer(sample, "METRICS@Integracions.validaFirma", "resultado", "error", "endpoint", Utils.hasValue(validaSignaturaPlugin.getEndpoint())?validaSignaturaPlugin.getEndpoint():"N/A");

			throw new SistemaExternException(IntegracioHelper.INTCODI_VALIDASIG, errorDescripcio, ex);
		}
	}

	public List<RespostaAmpliarPlazo> ampliarPlazoEnviament(AmpliarPlazoForm documentNotificacioDto) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		List<RespostaAmpliarPlazo> resultat = new ArrayList<RespostaAmpliarPlazo>();
		NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
		String accioDescripcio = "Ampliar plaç de enviament notib";
		String endpoint = notificacioPlugin.getEndpointURL();

		if (documentNotificacioDto!=null && documentNotificacioDto.getDocumentEnviamentInteressats()!=null) {
			for (DocumentEnviamentInteressatDto dei: documentNotificacioDto.getDocumentEnviamentInteressats()) {
				if (dei.getDiesAmpliacio()!=null && dei.getDiesAmpliacio()>0) {

					Map<String, String> accioParams = new HashMap<String, String>();
					accioParams.put("referencia", dei.getEnviamentReferencia());
					accioParams.put("motiu", dei.getMotiu());
					accioParams.put("dies", dei.getDiesAmpliacio().toString());

					List<String> refs = new ArrayList<String>();
					refs.add(dei.getEnviamentReferencia());

					try {

						RespostaAmpliarPlazo aux = notificacioPlugin.ampliarPlazo(refs, dei.getMotiu(), dei.getDiesAmpliacio());
						DocumentEnviamentInteressatEntity deiE = documentNotificacioHelper.findDocumentEnviamentInteressatById(dei.getId());
						aux.setDocumentNum(deiE.getInteressat().getDocumentNum());
						aux.setNomInteressat(deiE.getInteressat().getNomComplet());
						resultat.add(aux);
						integracioHelper.addAccioOk(
								IntegracioHelper.INTCODI_NOTIFICACIO,
								accioDescripcio,
								notificacioPlugin.getEndpointURL(),
								accioParams,
								IntegracioAccioTipusEnumDto.ENVIAMENT,
								System.currentTimeMillis() - t0);
						applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
					} catch (Exception ex) {
						String errorDescripcio = "Error en el plugin de notificacions: "+ex.getMessage();
						integracioHelper.addAccioError(
								IntegracioHelper.INTCODI_NOTIFICACIO,
								accioDescripcio,
								notificacioPlugin.getEndpointURL(),
								accioParams,
								IntegracioAccioTipusEnumDto.ENVIAMENT,
								System.currentTimeMillis() - t0,
								errorDescripcio,
								ex);
						applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
						throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO, errorDescripcio, ex);
					}
				}
			}
		}

		return resultat;
	}

	/**
	 * Consulta a NOTIB si el procediment (codi SIA) i l'òrgan gestor de l'expedient tenen
	 * l'entrega postal per CIE activa. S'empren els mateixos codis que en fer l'enviament.
	 *
	 * @return true o false segons respongui NOTIB, o null si no s'ha pogut verificar
	 *         (procediment sense codi SIA o error en la consulta).
	 *         Si la comprovació està desactivada ({@link PropertyConfig#NOTIB_ENTREGA_POSTAL_COMPROVAR_CIE})
	 *         no es consulta NOTIB i es retorna true, de manera que l'entrega postal només depèn
	 *         del permís de l'entitat.
	 */
	public Boolean notificacioIsEntregaCieActiva(ExpedientEntity expedientEntity) {
		if (!getPropertyNotificacioComprovarCie()) {
			return true;
		}
		MetaExpedientEntity metaExpedient = expedientEntity.getMetaExpedient();
		if (metaExpedient.getTipusClassificacio() != TipusClassificacioEnumDto.SIA || !Utils.hasValue(metaExpedient.getClassificacio())) {
			return null;
		}
		String codiProcediment = metaExpedient.getClassificacio();
		String codiEntitat = getNotificacioEntitatCodi(expedientEntity);
		String codiOrgan = getNotificacioOrganCodi(expedientEntity, codiEntitat);

		String accioDescripcio = "Consulta de l'entrega postal per CIE activa";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("expedientId", expedientEntity.getId().toString());
		accioParams.put("codiProcediment", codiProcediment);
		accioParams.put("codiEntitat", codiEntitat);
		accioParams.put("codiOrgan", codiOrgan);

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String endpoint = null;
		try {
			organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedientEntity.getId()));
			NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
			endpoint = notificacioPlugin.getEndpointURL();
			Boolean entregaCieActiva = notificacioPlugin.isProcedimentEntregaCieActiva(
					codiProcediment,
					codiEntitat,
					codiOrgan);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return entregaCieActiva;
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"Error en el plugin de notificacions: " + ex.getMessage(),
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return null;
		}
	}

	/** Codi DIR3 de l'entitat que s'informa a NOTIB. */
	private String getNotificacioEntitatCodi(ExpedientEntity expedientEntity) {
		String forsarEntitat = getPropertyNotificacioForsarEntitat();
		return forsarEntitat != null ? forsarEntitat : expedientEntity.getEntitat().getUnitatArrel();
	}

	/** Codi DIR3 de l'òrgan gestor que s'informa a NOTIB: el de l'expedient o, si no en té, el de l'entitat. */
	private String getNotificacioOrganCodi(ExpedientEntity expedientEntity, String entitatCodi) {
		OrganGestorEntity organGestor = expedientEntity.getOrganGestor();
		return organGestor != null ? organGestor.getCodi() : entitatCodi;
	}

	public RespostaEnviar notificacioEnviar(
			DocumentNotificacioDto notificacioDto,
			ExpedientEntity expedientEntity,
			DocumentEntity documentEntity,
			InteressatEntity interessat) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedientEntity.getId()));
		MetaExpedientEntity metaExpedient = expedientEntity.getMetaExpedient();

		String accioDescripcio = "Enviament d'una notificació electrònica";
		Map<String, String> accioParams = getNotificacioAccioParams(
				notificacioDto,
				expedientEntity,
				documentEntity,
				interessat);

		long t0 = System.currentTimeMillis();
		NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
		String endpoint = notificacioPlugin.getEndpointURL();

		try {
			Notificacio notificacio = new Notificacio();
			notificacio.setEmisorDir3Codi(getNotificacioEntitatCodi(expedientEntity));
			notificacio.setOrganGestor(getNotificacioOrganCodi(expedientEntity, notificacio.getEmisorDir3Codi()));
			notificacio.setEnviamentTipus(notificacioDto.getTipus() != null ? EnviamentTipus.valueOf(notificacioDto.getTipus().toString()) : null);
			notificacio.setConcepte(notificacioDto.getAssumpte());
			notificacio.setDescripcio(notificacioDto.getObservacions());
			notificacio.setEnviamentDataProgramada(notificacioDto.getDataProgramada());
			notificacio.setRetard((notificacioDto.getRetard() != null) ? notificacioDto.getRetard()	: getPropertyNotificacioRetardNumDies());
			if (notificacioDto.getDataCaducitat() != null) {
				notificacio.setCaducitat(notificacioDto.getDataCaducitat());
			} else {
				Integer numDies = getPropertyNotificacioCaducitatNumDies();
				if (numDies != null) {
					Date dataInicial = (notificacioDto.getDataProgramada() != null) ? notificacioDto.getDataProgramada() : new Date();
					Calendar cal = Calendar.getInstance();
					cal.setTime(dataInicial);
					cal.add(Calendar.DAY_OF_MONTH, numDies);
					notificacio.setCaducitat(cal.getTime());
				}
			}

            if (!InteressatTipusEnumDto.ADMINISTRACIO.equals(interessat.getTipus())
                && Utils.notEquals(documentEntity.getFitxerContentType(),"application/zip")
                && Utils.notEquals(documentEntity.getFitxerContentType(),"application/pdf")) {
                FitxerDto zip = documentHelper.getZipFromDocumentsIds(documentEntity.getEntitat().getId(), List.of(documentEntity.getId()));

                String fitxerNom = documentEntity.getFitxerNom().substring(0, documentEntity.getFitxerNom().lastIndexOf('.')) + ".zip";
                notificacio.setDocumentArxiuNom(fitxerNom);
                notificacio.setDocumentArxiuContingut(zip.getContingut());
            } else if (documentEntity.getDocumentTipus().equals(DocumentTipusEnumDto.VIRTUAL) ||
				Utils.notEquals(documentEntity.getFitxerContentType(),"application/pdf")) {
				FitxerDto fitxer = documentHelper.getFitxerAssociat(documentEntity,null);
				notificacio.setDocumentArxiuNom(fitxer.getNom());
				notificacio.setDocumentArxiuContingut(fitxer.getContingut());
			} else {
				// fitxer = arxiuDocumentVersioImprimible(documentEntity);
				notificacio.setDocumentArxiuNom(documentEntity.getFitxerNom());
				notificacio.setDocumentArxiuUuid(documentEntity.getArxiuUuid());
			}

			if (metaExpedient.getTipusClassificacio() == TipusClassificacioEnumDto.SIA) {
				notificacio.setProcedimentCodi(metaExpedient.getClassificacio());
			}

			notificacio.setNumExpedient(expedientEntity.getNumero());
			UsuariDto usuari = aplicacioService.getUsuariActual();
			List<Enviament> enviaments = new ArrayList<>();
			Enviament enviament = new Enviament();
			enviament.setTitular(convertirAmbPersona(interessat));

			if (interessat.getRepresentant() != null) {
				enviament.setDestinataris(Arrays.asList(convertirAmbPersona(interessat.getRepresentant())));
			}

			// ########## ENTREGA POSTAL ###############
			if (notificacioDto.isEntregaPostal()) {
				informarEntregaPostal(enviament, interessat);
			}

			// ########## ENVIAMENT DEH ###############
			if (interessat.getEntregaDeh() != null && interessat.getEntregaDeh() && Boolean.parseBoolean(
					configHelper.getConfig(PropertyConfig.NOTIB_PLUGIN_DEH_ACTIVA))) {
				enviament.setEntregaDehActiva(true);
				enviament.setEntregaDehObligat(interessat.getEntregaDehObligat());
				enviament.setEntregaDehProcedimentCodi(metaExpedient.getClassificacio());
				enviament.setEntregaNif(interessat.getDocumentNum());
			}

			enviaments.add(enviament);

			notificacio.setEnviaments(enviaments);
			notificacio.setUsuariCodi(usuari.getCodi());
			notificacio.setServeiTipusEnum(notificacioDto.getServeiTipusEnum());

			// ############## ALTA NOTIFICACIO #######################
			RespostaEnviar respostaEnviar = notificacioPlugin.enviar(notificacio);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					accioDescripcio,
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return respostaEnviar;

		} catch (Exception ex) {
			String errorDescripcio = "Error en el plugin de notificacions: "+ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					accioDescripcio,
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO, errorDescripcio, ex);
		}
	}

	/**
	 * Informa les dades d'entrega postal d'un enviament. Totes surten de la mateixa persona: el representant
	 * si n'hi ha, i si no l'interessat.
	 */
	void informarEntregaPostal(Enviament enviament, InteressatEntity interessat) {

		enviament.setEntregaPostalActiva(true);

		InteressatEntity interessatPerAdresa = interessat;
		if (interessat.getRepresentant() != null) {
			interessatPerAdresa = interessat.getRepresentant();
		}

		PaisDto pais = null;
		if (interessatPerAdresa.getPais()!=null) {
			pais = dadesExternesHelper.getPaisAmbCodi(interessatPerAdresa.getPais());
			if (pais == null) {
				throw new NotFoundException(interessatPerAdresa.getPais(), PaisDto.class);
			}
		} else {
			throw new NotFoundException(interessatPerAdresa.getPais(), PaisDto.class);
		}

		ProvinciaDto provincia = null;
		if (interessatPerAdresa.getProvincia()!=null) {
			provincia = dadesExternesHelper.getProvinciaAmbCodi(interessatPerAdresa.getProvincia());
			if (provincia == null) {
				throw new NotFoundException(interessatPerAdresa.getProvincia(), ProvinciaDto.class);
			}
		} else {
			throw new NotFoundException(interessatPerAdresa.getProvincia(), ProvinciaDto.class);
		}

		MunicipiDto municipi = null;
		if (interessatPerAdresa.getMunicipi() != null) {
			municipi = dadesExternesHelper.getMunicipiAmbCodi(interessatPerAdresa.getProvincia(), interessatPerAdresa.getMunicipi());
			if (municipi == null) {
				throw new NotFoundException(interessatPerAdresa.getMunicipi(), MunicipiDto.class);
			}
		} else {
			throw new NotFoundException(interessatPerAdresa.getMunicipi(), MunicipiDto.class);
		}

		enviament.setEntregaPostalCodiPostal(interessatPerAdresa.getCodiPostal());
		enviament.setEntregaPostalPaisCodi(pais.getAlfa2());
		enviament.setEntregaPostalProvinciaCodi(provincia.getCodi());
		enviament.setEntregaPostalMunicipiCodi(provincia.getCodi() + String.format("%04d",Integer.parseInt(municipi.getCodi())));

		//Enviament postal sense normalitzar (versio classica de RIPEA abans de issue #1669
		if (interessatPerAdresa.getAdressaTipus()==null || EntregaPostalTipusEnum.SENSE_NORMALITZAR.equals(interessatPerAdresa.getAdressaTipus())) {
			enviament.setEntregaPostalTipus(EntregaPostalTipus.SENSE_NORMALITZAR);
			String enviamentPostalLinia1 = interessatPerAdresa.getAdresa() + ", " + interessatPerAdresa.getCodiPostal() + ", "+ municipi.getNom();
			String enviamentPostalLinia2 = provincia.getNom() + ", " + pais.getNom();
			enviament.setEntregaPostalLinea1(Utils.abbreviate(enviamentPostalLinia1, 50));
			enviament.setEntregaPostalLinea2(Utils.abbreviate(enviamentPostalLinia2, 50));
		} else {
			enviament.setEntregaPostalTipus(EntregaPostalTipus.valueOf(interessatPerAdresa.getAdressaTipus().name()));
			if (interessatPerAdresa.getAdressaTipusVia() != null) {
				enviament.setEntregaPostalViaTipus(EntregaPostalViaTipus.valueOf(interessatPerAdresa.getAdressaTipusVia().name()));
			}
			enviament.setEntregaPostalViaNom(Utils.abbreviate(interessatPerAdresa.getAdresa(), 50));
			enviament.setEntregaPostalNumeroCasa(interessatPerAdresa.getAdressaNumCasa());
			enviament.setEntregaPostalNumeroQualificador(interessatPerAdresa.getAdresaQualificador());
			enviament.setEntregaPostalPuntKm(interessatPerAdresa.getAdresaPuntKm());
			enviament.setEntregaPostalApartatCorreus(interessatPerAdresa.getAdresaApartatCorreus());
			enviament.setEntregaPostalPortal(interessatPerAdresa.getAdresaPortal());
			enviament.setEntregaPostalEscala(interessatPerAdresa.getAdresaEscala());
			enviament.setEntregaPostalPlanta(interessatPerAdresa.getAdresaPlanta());
			enviament.setEntregaPostalPorta(interessatPerAdresa.getAdresaPorta());
			enviament.setEntregaPostalBloc(interessatPerAdresa.getAdresaBloc());
			enviament.setEntregaPostalPoblacio(interessatPerAdresa.getAdresaPoblacio());
			enviament.setEntregaPostalComplement(interessatPerAdresa.getAdresaComplement());
		}
	}

	public byte[] notificacioConsultarIDescarregarCertificacio(Long documentEnviamentInteressatId) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("documentEnviamentInteressatId", documentEnviamentInteressatId.toString());

		DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity = documentEnviamentInteressatRepository.findById(documentEnviamentInteressatId).get();
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						documentEnviamentInteressatEntity.getNotificacio().getExpedient().getId()));
		NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
		String endpoint = notificacioPlugin.getEndpointURL();
		try {
			RespostaConsultaEstatEnviament resposta = notificacioPlugin.consultarEnviament(documentEnviamentInteressatEntity.getEnviamentReferencia());
			byte[] certificacio = resposta.getCertificacioContingut();
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Descarregar certificació enviament NOTIB",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return certificacio;
		} catch (Exception e) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Descarregar certificació enviament NOTIB",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de notificacions",
					e);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new RuntimeException(e);
		}

	}

	public RespostaJustificantEnviamentNotib notificacioDescarregarJustificantEnviamentNotib(String identificador) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("identificador", identificador);
		NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
		String endpoint = notificacioPlugin.getEndpointURL();
		try {
			RespostaJustificantEnviamentNotib resultat = notificacioPlugin.consultaJustificantEnviament(identificador);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Descarregar justificant enviament NOTIB",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resultat;
		} catch (Exception e) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Descarregar justificant enviament NOTIB",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de notificacions",
					e);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new RuntimeException(e);
		}
	}

	public RespostaConsultaEstatEnviament notificacioConsultarIActualitzarEstat(DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		DocumentNotificacioEntity notificacio = documentEnviamentInteressatEntity.getNotificacio();
		ExpedientEntity expedient = notificacio.getExpedient();
		DocumentEntity document = notificacio.getDocument();
		DocumentNotificacioEstatEnumDto estatAnterior = notificacio.getNotificacioEstat();
		// Es guarda també el flag d'error perquè una notificació pot passar a error (o deixar-ne de tenir)
		// mantenint el mateix estat, i això també canvia el que es pinta a la graella de remeses.
		boolean errorAnterior = notificacio.isError();
		ConfigHelper.setEntitat(conversioTipusHelper.convertir(expedient.getEntitat(), EntitatDto.class));
		organGestorHelper.actualitzarOrganCodi(organGestorHelper.getOrganCodiFromContingutId(expedient.getId()));

		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("setEmisorDir3Codi", expedient.getEntitat().getUnitatArrel());
		accioParams.put("expedientId", expedient.getId().toString());
		accioParams.put("expedientTitol", expedient.getNom());
		accioParams.put("expedientTipusId", expedient.getMetaNode().getId().toString());
		accioParams.put("expedientTipusNom", expedient.getMetaNode().getNom());
		accioParams.put("documentNom", document.getNom());
		if (notificacio.getTipus() != null) {
			accioParams.put("enviamentTipus", notificacio.getTipus().name());
		}
		accioParams.put("concepte", notificacio.getAssumpte());
		accioParams.put("referencia", documentEnviamentInteressatEntity.getEnviamentReferencia());

		NotificacioPlugin notificacioPlugin = getNotificacioPlugin();
		String endpoint = notificacioPlugin.getEndpointURL();

		try {

			RespostaConsultaEstatEnviament resposta = null;

			if (documentEnviamentInteressatEntity.getEnviamentReferencia()!=null) {

				resposta = notificacioPlugin.consultarEnviament(documentEnviamentInteressatEntity.getEnviamentReferencia());

				accioParams.put("isError", String.valueOf(resposta.isError()));
				accioParams.put("estatResposta", resposta.getEstat()!=null?resposta.getEstat().toString():"null");

				if (!resposta.isError()) {

					documentEnviamentInteressatEntity.updateEnviamentEstat(
							resposta.getEstat(),
							resposta.getEstatData(),
							resposta.getEstatOrigen(),
							documentEnviamentInteressatEntity.getEnviamentCertificacioData(),
							resposta.getCertificacioOrigen());

					documentEnviamentInteressatEntity.updateEnviamentInfoRegistre(
							resposta.getRegistreData(),
							resposta.getRegistreNumero(),
							resposta.getRegistreNumeroFormatat(),
							resposta.getRegistreEstat());

					guardarCertificacio(documentEnviamentInteressatEntity, resposta);
				} else {
					documentEnviamentInteressatEntity.updateEnviamentError(
							resposta.getEstat(),
							resposta.getEstatData(),
							resposta.getEstatOrigen(),
							resposta.getErrorDescripcio());
				}
			}

			RespostaConsultaEstatNotificacio respostaNotificioEstat = notificacioPlugin.consultarNotificacio(
					notificacio.getNotificacioIdentificador());

			if (!respostaNotificioEstat.isError()) {

				notificacio.updateNotificacioEstat(
						respostaNotificioEstat.getEstat(),
						resposta!=null?resposta.getEstatData():Calendar.getInstance().getTime(),
						respostaNotificioEstat.getDataEnviada(),
						respostaNotificioEstat.getDataFinalitzada());

				DocumentNotificacioEstatEnumDto estatDespres = notificacio.getNotificacioEstat();

				if (estatAnterior != estatDespres &&
					estatAnterior != DocumentNotificacioEstatEnumDto.FINALITZADA &&
					estatAnterior != DocumentNotificacioEstatEnumDto.PROCESSADA) {
						emailHelper.canviEstatNotificacio(notificacio, estatAnterior);
				}

			} else {
				notificacio.updateNotificacioError(
						respostaNotificioEstat.getEstat(),
						resposta!=null?resposta.getEstatData():Calendar.getInstance().getTime(),
						respostaNotificioEstat.getErrorDescripcio(),
						respostaNotificioEstat.getDataEnviada(),
						respostaNotificioEstat.getDataFinalitzada());
			}

			cacheHelper.evictErrorsValidacioAndNotify(expedient.getId());
			cacheHelper.evictNotificacionsPendentsPerExpedient(expedient);

			// Només notificam si realment ha canviat alguna cosa: aquest mètode també es crida en bucle
			// des de processos en segon pla (p.ex. actualitzaEstatNotificacionsCaducades) i, si no,
			// generaríem un refresc a les graelles per cada consulta encara que l'estat fos el mateix.
			if (estatAnterior != notificacio.getNotificacioEstat() || errorAnterior != notificacio.isError()) {
				notificarCanviEstatNotificacio(expedient, document, notificacio);
			}

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Consulta d'estat d'una notificació electrònica",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");

			return resposta;

		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_NOTIFICACIO,
					"Consulta d'estat d'una notificació electrònica",
					notificacioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					"Error al accedir al plugin de notificacions",
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.notib", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO,"Error al accedir al plugin de notificacions", ex);
		}
	}

	/**
	 * Notifica per SSE als usuaris que tenen obert l'expedient que l'estat d'una notificació ha canviat,
	 * perquè es refresquin la columna d'estat de la graella de remeses i les icones de notificació de la
	 * graella de contingut. L'enviament real el difereix EventHelper fins després del commit, ja que el
	 * client hi reacciona rellegint de BBDD.
	 *
	 * Mai no ha de fer fallar la consulta d'estat: qualsevol error només es registra.
	 */
	private void notificarCanviEstatNotificacio(
			ExpedientEntity expedient,
			DocumentEntity document,
			DocumentNotificacioEntity notificacio) {
		try {
			eventHelper.notifyNotificacioEstatCanviat(new NotificacioEstatCanviatEvent(
					expedient.getId(),
					document != null ? document.getId() : null,
					notificacio.getId(),
					notificacio.getNotificacioEstat()));
		} catch (Exception ex) {
			logger.error("Error notificant per SSE el canvi d'estat de la notificació " + notificacio.getId(), ex);
		}
	}

	public void guardarCertificacio(DocumentEnviamentInteressatEntity documentEnviamentInteressatEntity, RespostaConsultaEstatEnviament resposta) {

		DocumentNotificacioEntity notificacio = documentEnviamentInteressatEntity.getNotificacio();

		boolean certificacioRetornat = resposta.getCertificacioData() != null;

		if (certificacioRetornat) {

			if (getPropertyGuardarCertificacioExpedient()) {

				boolean certificacioJaGuardat = documentEnviamentInteressatEntity.getEnviamentCertificacioData() != null;

				if (!certificacioJaGuardat) {

					MetaDocumentEntity metaDocument = metaDocumentHelper.getOrCreateMetaDocumentPerDefecte(
							notificacio.getExpedient().getMetaExpedient(),
							MetaDocumentPerDefecteEnumDto.NOTIB_JUSTIFICANT_RECEPCIO);

					DocumentDto document = contingutHelper.generarDocumentDto(
							documentEnviamentInteressatEntity,
							metaDocument,
							resposta,
							"Justificant recepció notib");

					document = documentHelper.crearDocument(
							null,
							document,
							notificacio.getDocument().getPare(),
							true,
							false,
							true);

					if (! document.isAmbFirma()) {
						try {
							// Es crida el helper i no DocumentService: la consulta d'estat també arriba pel callback de NOTIB
							// (api-interna, usuari $notib_ripea) sense permisos sobre l'expedient, i l'excepció del servei
							// marcaria la transacció per rollback encara que aquí es capturi.
							Long documentCertificacioId = document.getId();
							DocumentEntity documentCertificacio = documentRepository.findById(documentCertificacioId).orElseThrow(
									() -> new NotFoundException(documentCertificacioId, DocumentEntity.class));
							documentHelper.actualitzarEstat(documentCertificacio, DocumentEstatEnumDto.DEFINITIU);
						} catch (Exception e) {
							logger.error("Hi ha hagut un error actualitzant l'estat de la certificació {} a definitiu. Error: {}", document.getFitxerNom(), e.getMessage());
							e.printStackTrace();
						}
					}

					esborrarCopiaCertificacioGestioDocumental(notificacio);
				}
			}
		}

		if (es.caib.ripea.plugin.notificacio.EnviamentEstat.NOTIFICADA.equals(resposta.getEstat())) {
			logAll(notificacio, LogTipusEnumDto.NOTIFICACIO_CERTIFICADA, null);
		} else if (es.caib.ripea.plugin.notificacio.EnviamentEstat.REBUTJADA.equals(resposta.getEstat())) {
			logAll(notificacio, LogTipusEnumDto.NOTIFICACIO_REBUTJADA, null);
		}

		//Pot pareixer que guarda una data la primera vegada i ja no es podrá tornar a intentar gurdar per el if,
		//pero si no hi ha certificació, la data es null.
		documentEnviamentInteressatEntity.updateEnviamentCertificacioData(resposta.getCertificacioData());
	}

	/**
	 * Esborra la còpia de la certificació que les versions anteriors desaven al gestor documental
	 * (NOT_ENV_CERT_ARXIUID), un cop el certificat ja s'ha incorporat com a document de l'expedient.
	 * La còpia és de la notificació, no de l'enviament, i no es llegeix enlloc. La referència es buida dins
	 * la transacció i el fitxer s'esborra després del commit: si la creació del document es desfà, la còpia
	 * es conserva. Un error esborrant el fitxer només es registra, no desfà la incorporació del certificat.
	 */
	public void esborrarCopiaCertificacioGestioDocumental(DocumentNotificacioEntity notificacio) {
		final String gestioDocumentalId = notificacio.getEnviamentCertificacioArxiuId();
		if (gestioDocumentalId == null) {
			return;
		}
		final Long notificacioId = notificacio.getId();
		notificacio.setEnviamentCertificacioArxiuId(null);
		TransactionAfterCommitUtils.run(() -> {
			try {
				gestioDocumentalDelete(gestioDocumentalId, GESDOC_AGRUPACIO_CERTIFICACIONS);
			} catch (Exception ex) {
				logger.error("No s'ha pogut esborrar la còpia de la certificació " + gestioDocumentalId
						+ " de la notificació " + notificacioId + " del gestor documental", ex);
			}
		});
	}

	private void validaSignaturaAgilObtenirFirmes(List<ArxiuFirmaDto> firmes, byte[] documentContingut) {
		long t0 = System.currentTimeMillis();
		Map<String, String> accioParams = new HashMap<String, String>();
		if (documentContingut != null) {
			accioParams.put("documentContingut", documentContingut.length + " bytes");
		}
		String accioDescripcio = "Obtenir informació de document firmat (firma àgil)";
		ValidacioSignaturaPlugin validaSignaturaAgilPlugin = null;
		try {
			validaSignaturaAgilPlugin = getValidaSignaturaAgilPlugin();
			ValidaSignaturaResposta resposta = validaSignaturaAgilPlugin.validaSignatura(documentContingut);

			if (resposta != null && resposta.isValida()) {
			    if (!firmes.isEmpty()) {
			        List<ArxiuFirmaDetallDto> detalls = firmes.get(0).getDetalls();

			        if (detalls == null) {
			            detalls = new ArrayList<>();
			            firmes.get(0).setDetalls(detalls);
			        }

			        detalls.addAll(resposta.getFirmaDetalls());
			    }

			    integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_FIRMAAGIL,
						accioDescripcio,
						validaSignaturaAgilPlugin!=null?validaSignaturaAgilPlugin.getEndpointURL():"N/D",
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
			} else if (resposta != null && !resposta.isValida()) {
				String errorDescripcio = "Error validant la firma àgil del document: " + resposta.getErrMsg();
				integracioHelper.addAccioError(
						IntegracioHelper.INTCODI_FIRMAAGIL,
						accioDescripcio,
						validaSignaturaAgilPlugin!=null?validaSignaturaAgilPlugin.getEndpointURL():"N/D",
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						errorDescripcio,
						null);
			}
		} catch (Exception ex) {
			String errorDescripcio = "Error validant la firma àgil del document: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_FIRMAAGIL,
					accioDescripcio,
					validaSignaturaAgilPlugin!=null?validaSignaturaAgilPlugin.getEndpointURL():"N/D",
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
		}
	}

	private void logAll(
			DocumentNotificacioEntity notificacioEntity,
			LogTipusEnumDto tipusLog,
			String param1) {
		logAll(notificacioEntity, tipusLog, param1, notificacioEntity.getAssumpte());
	}

	private void logAll(
			DocumentNotificacioEntity notificacioEntity,
			LogTipusEnumDto tipusLog,
			String param1,
			String param2) {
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

	public String gestioDocumentalCreate(String agrupacio, InputStream contingut) {

		Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());

		String accioDescripcio = "Crear document al gestor documental";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("agrupacio", agrupacio);

		long t0 = System.currentTimeMillis();
		GestioDocumentalPlugin gestioDocumentalPlugin = getGestioDocumentalPlugin();

		try {
			String resultat = gestioDocumentalPlugin.create(agrupacio, contingut);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Subsystem_FileSystem.create", "resultado", "exito");
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, true);
			return resultat;
		} catch (Exception ex) {
			String errorDescripcio = "Error al crear document al gestor documental";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Subsystem_FileSystem.create", "resultado", "error");
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, false);
			throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC, errorDescripcio, ex);
		}
	}

	public void gestioDocumentalUpdate(
			String id,
			String agrupacio,
			InputStream contingut) {

		Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());

		String accioDescripcio = "Update document al gestor documental";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", id);
		accioParams.put("agrupacio", agrupacio);

		long t0 = System.currentTimeMillis();
		GestioDocumentalPlugin gestioDocumentalPlugin = getGestioDocumentalPlugin();

		try {
			gestioDocumentalPlugin.update(id, agrupacio, contingut);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, true);
		} catch (Exception ex) {
			String errorDescripcio = "Error al update document al gestor documental";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, false);
			throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC, errorDescripcio, ex);
		}
	}

	public void gestioDocumentalDelete(
			String id,
			String agrupacio) {
		if (id != null) {
			Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());
			String accioDescripcio = "Delete document al gestor documental";
			Map<String, String> accioParams = new HashMap<String, String>();
			accioParams.put("id", id);
			accioParams.put("agrupacio", agrupacio);

			long t0 = System.currentTimeMillis();
			GestioDocumentalPlugin gestioDocumentalPlugin = getGestioDocumentalPlugin();

			try {
				gestioDocumentalPlugin.delete(id, agrupacio);
				integracioHelper.addAccioOk(
						IntegracioHelper.INTCODI_GESDOC,
						accioDescripcio,
						gestioDocumentalPlugin.getEndpointURL(),
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0);
				stopTimerGestioDocumental(sample, gestioDocumentalPlugin, true);
			} catch (Exception ex) {
				String errorDescripcio = "Error al eliminar document al gestor documental";
				integracioHelper.addAccioError(
						IntegracioHelper.INTCODI_GESDOC,
						accioDescripcio,
						gestioDocumentalPlugin.getEndpointURL(),
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						errorDescripcio,
						ex);
				stopTimerGestioDocumental(sample, gestioDocumentalPlugin, false);
				throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC, errorDescripcio, ex);
			}
		}
	}

	public void gestioDocumentalGet(String id, String agrupacio, OutputStream contingutOut) {

		Timer.Sample sample = Timer.start(applicationHelper.getMeterRegistry());
		String accioDescripcio = "GET document al gestor documental";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", id);
		accioParams.put("agrupacio", agrupacio);

		long t0 = System.currentTimeMillis();
		GestioDocumentalPlugin gestioDocumentalPlugin = getGestioDocumentalPlugin();

		try {
			gestioDocumentalPlugin.get(id, agrupacio, contingutOut);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Subsystem_FileSystem.get", "resultado", "exito");
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, true);
		} catch (Exception ex) {
			String errorDescripcio = "Error al consultar document al gestor documental";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_GESDOC,
					accioDescripcio,
					gestioDocumentalPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Subsystem_FileSystem.get", "resultado", "error");
			stopTimerGestioDocumental(sample, gestioDocumentalPlugin, false);
			throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC, errorDescripcio, ex);
		}
	}

	/** Mètrica de la integració GDC per a COMANDA (create, update, delete i get del plugin de gestió documental). */
	private void stopTimerGestioDocumental(Timer.Sample sample, GestioDocumentalPlugin gestioDocumentalPlugin, boolean ok) {
		String endpoint = gestioDocumentalPlugin.getEndpointURL();
		applicationHelper.stopTimer(sample, "METRICS@Integracions.gesdoc", "resultado", ok ? "exito" : "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
	}

	public SignaturaResposta firmaServidorFirmar(
			DocumentEntity document,
			FitxerDto fitxer,
			String motiu,
			String idioma) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		String accioDescripcio = "Firma en servidor d'un document";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("id", document.getId().toString());
		accioParams.put("títol", document.getNom());
		long t0 = System.currentTimeMillis();
		FirmaServidorPlugin firmaServidorPlugin = getFirmaServidorPlugin();
		String endpoint = firmaServidorPlugin.getEndpointURL();
		try {

			SignaturaResposta firma = firmaServidorPlugin.firmar(fitxer.getNom(), motiu, fitxer.getContingut(), idioma, fitxer.getContentType());

			if (StringUtils.isEmpty(firma.getTipusFirmaEni()) || StringUtils.isEmpty(firma.getPerfilFirmaEni())) {
				logger.warn("El tipus o perfil de firma s'ha retornat buit i això pot provocar error guardant a l'Arxiu [tipus: " +
						firma.getTipusFirmaEni() + ", perfil: " + firma.getPerfilFirmaEni() + "]");
				if ("cades".equals(StringUtils.lowerCase(firma.getTipusFirma()))) {
					logger.warn("Fixant el tipus de firma a TF04 i perfil BES");
					if (StringUtils.isEmpty(firma.getTipusFirmaEni()))
						firma.setTipusFirmaEni("TF04");
					if (StringUtils.isEmpty(firma.getPerfilFirmaEni()))
						firma.setPerfilFirmaEni("AdES-BES");
				} else if ("pades".equals(StringUtils.lowerCase(firma.getTipusFirma()))) {
					logger.warn("Fixant el tipus de firma a TF06 i perfil BES");
					if (StringUtils.isEmpty(firma.getTipusFirmaEni()))
						firma.setTipusFirmaEni("TF06");
					if (StringUtils.isEmpty(firma.getPerfilFirmaEni()))
						firma.setPerfilFirmaEni("AdES-BES");
				}
			}

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_FIRMASERV,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaServidor", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return firma;

		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de firma en servidor: " + ex.getMessage();
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_FIRMASERV,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaServidor", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASERV, errorDescripcio, ex);
		}
	}

	public String viaFirmaUpload(DocumentEntity document, DocumentViaFirmaEntity documentViaFirmaEntity) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		organGestorHelper.actualitzarOrganCodi(
				organGestorHelper.getOrganCodiFromContingutId(
						document.getId()));
		ViaFirmaParams parametresViaFirma = new ViaFirmaParams();
		ViaFirmaDispositiu viaFirmaDispositiu = new ViaFirmaDispositiu();
		ViaFirmaResponse viaFirmaResponse;
		String accioDescripcio = "Enviament de document a firmar";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"documentId",
				document.getId().toString());
		accioParams.put(
				"documentTitol",
				document.getNom());
		long t0 = System.currentTimeMillis();
		FitxerDto fitxerOriginal = documentHelper.getFitxerAssociat(document, null);
		FitxerDto fitxerConvertit = this.conversioConvertirPdf(fitxerOriginal, null);
		ViaFirmaPlugin viaFirmaPlugin = getViaFirmaPlugin();
		String endpoint = viaFirmaPlugin.getEndpointURL();
		try {
			DispositiuEnviamentEntity dispositiu = documentViaFirmaEntity.getDispositiuEnviament();
			if (dispositiu != null) {
				viaFirmaDispositiu.setCodi(
						dispositiu.getCodi());
				viaFirmaDispositiu.setCodiAplicacio(
						dispositiu.getCodiAplicacio());
				viaFirmaDispositiu.setCodiUsuari(
						dispositiu.getCodiUsuari());
				viaFirmaDispositiu.setDescripcio(
						dispositiu.getDescripcio());
				viaFirmaDispositiu.setEmailUsuari(
						dispositiu.getEmailUsuari());
				viaFirmaDispositiu.setEstat(
						dispositiu.getEstat());
				viaFirmaDispositiu.setIdentificador(
						dispositiu.getIdentificador());
				viaFirmaDispositiu.setIdentificadorNacional(
						dispositiu.getIdentificadorNacional());
				viaFirmaDispositiu.setLocal(
						dispositiu.getLocal());
				viaFirmaDispositiu.setTipus(
						dispositiu.getTipus());
				viaFirmaDispositiu.setToken(
						dispositiu.getToken());
			}
			String encodedBase64 = new String(Base64.encodeBase64(
					fitxerConvertit.getContingut()));
			parametresViaFirma.setContingut(
					encodedBase64);
			parametresViaFirma.setCodiUsuari(
					documentViaFirmaEntity.getCodiUsuari());
			parametresViaFirma.setContrasenya(
					documentViaFirmaEntity.getContrasenyaUsuariViaFirma());
			parametresViaFirma.setDescripcio(
					documentViaFirmaEntity.getDescripcio());
			parametresViaFirma.setLecturaObligatoria(
					documentViaFirmaEntity.isLecturaObligatoria());
			parametresViaFirma.setTitol(
					documentViaFirmaEntity.getTitol());
			parametresViaFirma.setViaFirmaDispositiu(
					viaFirmaDispositiu);
			parametresViaFirma.setExpedientCodi(
					document.getExpedient().getNumero());
			parametresViaFirma.setSignantNif(
					documentViaFirmaEntity.getSignantNif());
			parametresViaFirma.setSignantNom(
					documentViaFirmaEntity.getSignantNom());
			parametresViaFirma.setSignantEmail(
					documentViaFirmaEntity.getSignantEmail());
			parametresViaFirma.setObservaciones(
					documentViaFirmaEntity.getObservacions());
			parametresViaFirma.setValidateCodeEnabled(
					documentViaFirmaEntity.isValidateCodeEnabled());
			parametresViaFirma.setValidateCode(
					documentViaFirmaEntity.getValidateCode());
			parametresViaFirma.setDeviceEnabled(
					getPropertyViaFirmaDispositius());
			parametresViaFirma.setTipusDestinatari(
					ViaFirmaTipusDestinatari.valueOf(documentViaFirmaEntity.getTipusDestinatari().name()));
			parametresViaFirma.setEmplenable(documentViaFirmaEntity.isEmplenable());

			viaFirmaResponse = viaFirmaPlugin.uploadDocument(parametresViaFirma);

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");

		} catch (Exception ex) {

			String errorDescripcio = "Error al accedir al plugin de viaFirma";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_VIAFIRMA, errorDescripcio, ex);
		}
		return viaFirmaResponse.getCodiMissatge();
	}

	public ViaFirmaDocument viaFirmaDownload(DocumentViaFirmaEntity documentViaFirma) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Descarregar document firmat";
		Map<String, String> accioParams = new HashMap<String, String>();
		DocumentEntity document = documentViaFirma.getDocument();
		accioParams.put(
				"documentId",
				document.getId().toString());
		accioParams.put(
				"documentPortafirmesId",
				documentViaFirma.getId().toString());
		accioParams.put(
				"messageCode",
				documentViaFirma.getMessageCode());
		long t0 = System.currentTimeMillis();
		ViaFirmaDocument viaFirmaDocument = null;
		ViaFirmaPlugin viaFirmaPlugin = getViaFirmaPlugin();
		String endpoint = viaFirmaPlugin.getEndpointURL();

		try {
			viaFirmaDocument = viaFirmaPlugin.downloadDocument(
					documentViaFirma.getCodiUsuari(),
					documentViaFirma.getContrasenyaUsuariViaFirma(),
					documentViaFirma.getMessageCode());
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return viaFirmaDocument;
		} catch (Exception ex) {
			String errorDescripcio = "Error al descarregar el document firmat";
			document.updateEstat(
					DocumentEstatEnumDto.FIRMA_PENDENT_VIAFIRMA);
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_VIAFIRMA, errorDescripcio, ex);
		}
	}

	public List<ViaFirmaDispositiuDto> getDeviceUser(String codiUsuari, String contasenya) {
		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Llista dispositius usuari";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codiUsuari", codiUsuari);
		List<ViaFirmaDispositiuDto> viaFirmaDispositiusDto = new ArrayList<>();
		ViaFirmaPlugin viaFirmaPlugin = getViaFirmaPlugin();
		String endpoint = viaFirmaPlugin.getEndpointURL();
		try {
			List<ViaFirmaDispositiu> viaFirmaDispositius = viaFirmaPlugin.getDeviceUser(
					codiUsuari,
					contasenya);
			viaFirmaDispositiusDto = conversioTipusHelper.convertirList(
					viaFirmaDispositius,
					ViaFirmaDispositiuDto.class);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al accedir al plugin de viaFirma";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_VIAFIRMA,
					accioDescripcio,
					endpoint,
					accioParams,
					IntegracioAccioTipusEnumDto.RECEPCIO,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.viafirma", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_VIAFIRMA, errorDescripcio, ex);
		}
		return viaFirmaDispositiusDto;
	}

	public String firmaSimpleWebStart(
			List<FitxerDto> fitxersPerFirmar,
			String motiu,
			String urlReturnToRipea,
			String iframeVista) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		UsuariDto usuariActual = aplicacioService.getUsuariActual();

		String accioDescripcio = "Iniciant firma simple";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("motiu", motiu);
		if (usuariActual!=null)
			accioParams.put("usuariActual", usuariActual.getCodiAndNom());
		accioParams.put("urlReturnToRipea", urlReturnToRipea);
		accioParams.put("fitxersPerFirmar", Utils.getFileNames(fitxersPerFirmar));

		long t0 = System.currentTimeMillis();
		FirmaWebPlugin firmaWebPlugin = getFirmaSimpleWebPlugin();
		String endpoint = firmaWebPlugin.getEndpointURL();
		try {
			String resultat = firmaWebPlugin.firmaSimpleWebStart(
					fitxersPerFirmar,
					motiu,
					usuariActual,
					urlReturnToRipea,
					iframeVista);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_FIRMASIMPLE,
					accioDescripcio,
					firmaWebPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaSimpleWeb", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resultat;
		} catch (Exception ex) {
			String errorDescripcio = "Error al iniciar la firma simple.";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_FIRMASIMPLE,
					accioDescripcio,
					firmaWebPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaSimpleWeb", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASIMPLE, errorDescripcio, ex);
		}
	}

	public FirmaResultatDto firmaSimpleWebEnd(String transactionID) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		String accioDescripcio = "Finalitzant firma simple";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("transactionID", transactionID);
		long t0 = System.currentTimeMillis();
		FirmaWebPlugin firmaWebPlugin = getFirmaSimpleWebPlugin();
		String endpoint = firmaWebPlugin.getEndpointURL();

		try {
			FirmaResultatDto resultat = firmaWebPlugin.firmaSimpleWebEnd(transactionID);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_FIRMASIMPLE,
					accioDescripcio,
					firmaWebPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaSimpleWeb", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resultat;
		} catch (Exception ex) {
			String errorDescripcio = "Error al finalitzar la firma simple.";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_FIRMASIMPLE,
					accioDescripcio,
					firmaWebPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.firmaSimpleWeb", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASIMPLE, errorDescripcio, ex);
		}
	}

	public AnotacioRegistreEntrada consultaAnotacio(AnotacioRegistreId anotacioRegistreId) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Consulta les dades d'una anotació";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("clauAcces", anotacioRegistreId.getClauAcces());
		accioParams.put("identificador", anotacioRegistreId.getIndetificador());
		DistribucioPlugin distribucioPlugin = getDistribucioPlugin();
		String endpoint = distribucioPlugin.getEndpointURL();

		try {

			AnotacioRegistreEntrada resultat = distribucioPlugin.consulta(anotacioRegistreId);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DISTRIBUCIO,
					accioDescripcio,
					distribucioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.distribucio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			return resultat;
		} catch (Exception ex) {
			String errorDescripcio = "Error al consulta les dades d'una anotació.";
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DISTRIBUCIO,
					accioDescripcio,
					distribucioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.distribucio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DISTRIBUCIO, errorDescripcio, ex);
		}
	}

	public void canviEstatAnotacio(AnotacioRegistreId anotacioRegistreId, Estat estat, String obs) {

		Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
		long t0 = System.currentTimeMillis();
		String accioDescripcio = "Canvi estat d'una anotació";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("clauAcces", anotacioRegistreId.getClauAcces());
		accioParams.put("identificador", anotacioRegistreId.getIndetificador());
		accioParams.put("estat", estat.toString());
		accioParams.put("observacions", obs);
		DistribucioPlugin distribucioPlugin = getDistribucioPlugin();
		String endpoint = distribucioPlugin.getEndpointURL();

		try {
			distribucioPlugin.canviEstat(anotacioRegistreId, estat, obs);
			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_DISTRIBUCIO,
					accioDescripcio,
					distribucioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.distribucio", "resultado", "exito", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
		} catch (Exception ex) {
			String errorDescripcio = "Error al canviar estat d'una anotació.";
			if (ex.getCause()!=null) {
	            if (ex.getCause().getMessage().contains("status of 409")) {
	                errorDescripcio = "No se puede realizar el cambio de estado en este momento, contacte con el administrador del sistema.";
	            } else {
	            	errorDescripcio = ex.getCause().getMessage();
	            }
			}
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_DISTRIBUCIO,
					accioDescripcio,
					distribucioPlugin.getEndpointURL(),
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex);
			applicationHelper.stopTimer(sample, "METRICS@Integracions.distribucio", "resultado", "error", "endpoint", Utils.hasValue(endpoint)?endpoint:"N/D");
			throw new SistemaExternException(IntegracioHelper.INTCODI_DISTRIBUCIO, errorDescripcio, ex);
		}
	}

	public void comandaTascaSendNoLog(ExpedientTascaEntity tascaEntity) throws Exception {
		getComandaPlugin().sendTasca(tascaRipeaToComanda(tascaEntity));
	}

	/**
	 * Registre al monitor d'integracions del resultat d'una crida a comanda.
	 *
	 * Les crides es fan en segon pla, de manera que aquests mètodes s'executen a un fil que no té ni l'entitat
	 * actual ni el context de seguretat de la petició que les ha demanades. Totes dues coses s'agafen aquí, al fil
	 * que demana la crida: l'entitat perquè IntegracioHelper l'empra per omplir ENTITAT_CODI, i l'usuari perquè
	 * s'afegeix als paràmetres de l'acció. Sense això les files quedarien sense entitat i sense usuari.
	 *
	 * @param ignorarNoTrobat si un 404 de comanda (l'element que es volia eliminar ja no hi és) s'ha de comptar
	 *                        com a resultat nul en lloc de com a error.
	 */
	private ComandaResultatListener comandaResultatListener(
			String accioDescripcio,
			String errorDescripcio,
			String endpoint,
			Map<String, String> accioParams,
			Timer.Sample sample,
			boolean ignorarNoTrobat) {

		EntitatDto entitat = ConfigHelper.getEntitat() != null ? ConfigHelper.getEntitat().get() : null;
		Map<String, String> params = afegirUsuariActual(accioParams);
		String endpointMetrica = Utils.hasValue(endpoint) ? endpoint : "N/D";

		return new ComandaResultatListener() {
			@Override
			public void onOk(long tempsResposta) {
				registrarAmbEntitat(entitat, () -> {
					integracioHelper.addAccioOk(
							IntegracioHelper.INTCODI_COMANDA,
							accioDescripcio,
							endpoint,
							params,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							tempsResposta);
					applicationHelper.stopTimer(sample, "METRICS@Integracions.comanda", "resultado", "exito", "endpoint", endpointMetrica);
				});
			}
			@Override
			public void onError(long tempsResposta, Exception excepcio) {
				if (ignorarNoTrobat && excepcio instanceof ApiException && ((ApiException)excepcio).getCode()==404) {
					//No s'ha trobat l'element que es volia eliminar
					applicationHelper.stopTimer(sample, "METRICS@Integracions.comanda", "resultado", "nulo", "endpoint", endpointMetrica);
					return;
				}
				registrarAmbEntitat(entitat, () -> {
					integracioHelper.addAccioError(
							IntegracioHelper.INTCODI_COMANDA,
							accioDescripcio,
							endpoint,
							params,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							tempsResposta,
							errorDescripcio,
							excepcio);
					applicationHelper.stopTimer(sample, "METRICS@Integracions.comanda", "resultado", "error", "endpoint", endpointMetrica);
				});
			}
		};
	}

	/**
	 * Deixa l'entitat de la petició original al fil mentre dura el registre i hi torna a posar la que hi havia.
	 * Es restaura en lloc d'esborrar-la perquè el registre també es pot fer des del fil de la petició, quan la
	 * crida ha fallat abans d'arribar-se a fer.
	 */
	private void registrarAmbEntitat(EntitatDto entitat, Runnable registre) {
		EntitatDto anterior = ConfigHelper.getEntitat() != null ? ConfigHelper.getEntitat().get() : null;
		ConfigHelper.setEntitat(entitat);
		try {
			registre.run();
		} finally {
			ConfigHelper.setEntitat(anterior);
		}
	}

	/**
	 * Còpia dels paràmetres de l'acció amb l'usuari actual, que al fil de segon pla ja no es podria obtenir del
	 * context de seguretat.
	 */
	private Map<String, String> afegirUsuariActual(Map<String, String> accioParams) {
		Map<String, String> params = accioParams != null ? new HashMap<>(accioParams) : new HashMap<>();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getName() != null) {
			params.put("usuari", auth.getName());
		}
		return params;
	}

	public void comandaTascaSend(ExpedientTascaEntity tascaEntity) {

		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {

			Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
			long t0 = System.currentTimeMillis();
			String accioDescripcio = "Enviament de una tasca";
			String errorDescripcio = "Error al enviar una tasca a comanda.";
			Map<String, String> accioParams = new HashMap<String, String>();
			accioParams.put("prodeciment", tascaEntity.getMetaTasca().getMetaExpedient().getNom());
			accioParams.put("titol", tascaEntity.getTitol());
			String endpoint = "desconegut";

			try {

				ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin();
				endpoint = comandaCaibPlugin.getEndpointURL();

				// La crida va en segon pla: no se n'aprofita la resposta i així ni la petició de l'usuari ni la
				// seva transacció han d'esperar comanda. El resultat es registra al monitor d'integracions des del
				// listener, ja al fil de segon pla.
				ComandaResultatListener listener = comandaResultatListener(
						accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true);

				if (TascaEstatEnumDto.FINALITZADA.equals(tascaEntity.getEstat()) ||
					TascaEstatEnumDto.CANCELLADA.equals(tascaEntity.getEstat())) {
					comandaCaibPlugin.deleteTascaAsync(tascaEntity.getId() + "", listener);
				} else {
					comandaCaibPlugin.sendTascaAsync(tascaRipeaToComanda(tascaEntity), listener);
				}

			} catch (Exception ex) {
				// La crida no s'ha arribat a fer (configuració del plugin, conversió de la tasca...): es registra
				// aquí mateix, pel mateix camí que si hagués fallat la crida.
				comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true)
						.onError(System.currentTimeMillis() - t0, ex);
			}
		}
	}

	private Tasca tascaRipeaToComanda(ExpedientTascaEntity tascaEntity) throws Exception {

		TascaEstat estatTascaComanda = TascaEstat.PENDENT;
		if (tascaEntity.getEstat()!=null) {
			switch (tascaEntity.getEstat()) {
			case AGAFADA:
				estatTascaComanda = TascaEstat.INICIADA;
				break;
			case CANCELLADA:
				estatTascaComanda = TascaEstat.CANCELADA;
				break;
			case FINALITZADA:
				estatTascaComanda = TascaEstat.FINALITZADA;
				break;
			case INICIADA:
				estatTascaComanda = TascaEstat.INICIADA;
				break;
			case REBUTJADA:
				estatTascaComanda = TascaEstat.FINALITZADA;
				break;
			default:
				estatTascaComanda = TascaEstat.PENDENT;
				break;
			}
		}

		String responsableActual = null;
		List<String> usuarisAmbPermis = new ArrayList<String>();
		if (tascaEntity.getResponsables()!=null) {
			for (UsuariEntity responsable: tascaEntity.getResponsables()) {
				usuarisAmbPermis.add(responsable.getCodi());
				if (responsableActual==null) {
					responsableActual = responsable.getCodi();
				}
			}
		}

		if (tascaEntity.getObservadors()!=null) {
			for (UsuariEntity observador: tascaEntity.getObservadors()) {
				usuarisAmbPermis.add(observador.getCodi());
			}
		}

		if (tascaEntity.getResponsableActual()!=null && tascaEntity.getResponsableActual().getCodi()!=null) {
			responsableActual = tascaEntity.getResponsableActual().getCodi();
		}

		String redireccio = configHelper.getConfig(PropertyConfig.BASE_URL) + "/contingut/"+tascaEntity.getExpedient().getId()+"?tascaId="+tascaEntity.getId()+"&origenTasques=true";

		Tasca resultat = new Tasca()
                .appCodi(configHelper.getConfig(PropertyConfig.COMANDA_APP_CODI))
                .entornCodi(configHelper.getConfig(PropertyConfig.COMANDA_PLUGIN_ENTORN))
                .identificador(tascaEntity.getId() + "")
                .tipus(tascaEntity.getMetaTasca().getNom())
                .nom(tascaEntity.getTitol()!=null?tascaEntity.getTitol():tascaEntity.getMetaTasca().getNom())
                .descripcio(tascaEntity.getObservacions())
                .dataInici(DateUtil.toOffsetDateTime(tascaEntity.getDataInici()))
                .dataFi(DateUtil.toOffsetDateTime(tascaEntity.getDataFi()))
                .dataCaducitat(DateUtil.toOffsetDateTime(tascaEntity.getDataLimit()))
                .estat(estatTascaComanda)
                .estatDescripcio(tascaEntity.getMotiuRebuig())
                .numeroExpedient(tascaEntity.getExpedient().getNumero())
                .responsable(responsableActual)
                .usuarisAmbPermis(usuarisAmbPermis)
                .redireccio(new URL(redireccio));

		return resultat;
	}

	private Avis anotacioRipeaToAvisComanda(ExpedientPeticioEntity expedientPeticioEntity) throws Exception {
		String redireccio = configHelper.getConfig(PropertyConfig.BASE_URL) + "/expedientPeticio/"+expedientPeticioEntity.getId();

		List<UsuariAnotacioDto> usuarisAfectatsAnotacio = emailHelper.dadesUsuarisAfectatsAnotacio(expedientPeticioEntity);

		List<String> usuarisAmbPermis = new ArrayList<String>();
		if (usuarisAfectatsAnotacio!=null) {
			for (UsuariAnotacioDto usuariAnotacio: usuarisAfectatsAnotacio) {
				usuarisAmbPermis.add(usuariAnotacio.getCodi());
			}
		}

		Avis avisComanda = new Avis()
                .appCodi(configHelper.getConfig(PropertyConfig.COMANDA_APP_CODI))
                .dataFi(DateUtil.toOffsetDateTime(DateUtil.addToDate(expedientPeticioEntity.getDataAlta(), Calendar.MONTH, 3)))
                .dataInici(DateUtil.toOffsetDateTime(expedientPeticioEntity.getDataAlta()))
                .entornCodi(configHelper.getConfig(PropertyConfig.COMANDA_PLUGIN_ENTORN))
                .identificador("ANOTACIO#"+expedientPeticioEntity.getId())
                .nom(expedientPeticioEntity.getRegistre().getExtracte())
                .descripcio(expedientPeticioEntity.getObservacions())
                .tipus(AvisTipus.INFO)
                .redireccio(new URL(redireccio))
                .usuarisAmbPermis(usuarisAmbPermis);

		return avisComanda;
	}

	private Avis validacionsRipeaToAvisComanda(ExpedientEntity expedient, List<ValidacioErrorDto> errors) throws Exception {
		//Els avisos tendran una duració de 10 dies a comanda
		Date dataFi = DateUtil.addToDate(Calendar.getInstance().getTime(), Calendar.DATE, 10);
		String descripcio = "";
		//Si ja no hi ha avisos per aquest node, es deixa de mostrar a comanda posant una data inferior a avui
		if (errors==null || errors.size()==0) {
			dataFi = DateUtil.addToDate(Calendar.getInstance().getTime(), Calendar.DATE, -1);
			descripcio+= "L'expedient no té avisos en aquests moments";
		} else {
			for (ValidacioErrorDto err: errors) {
				if (err.getMetaDada()!=null) {
					descripcio+= "No s'ha informat la dada: "+err.getMetaDada().getNom();
				} else if (err.getTipusValidacio()!=null) {

					switch (err.getTipusValidacio()) {
						case INTERESSATS:
							descripcio+= "No s'ha informat cap interessat";
							break;
						case METADOCUMENT:
							if (err.getMetaDocument()==null) {
								descripcio+= "Hi ha documents sense tipus assignat";
							} else {
								descripcio+= "Falta aportar el document: "+err.getMetaDocument().getNom();
							}
							break;
						case MULTIPLICITAT:
							if (err.getMetaDocument()!=null) {
								descripcio+= "Falta aportar el document: "+err.getMetaDocument().getNom();
							} else if (err.getMetaDada()!=null) {
								descripcio+= "No s'ha informat la dada: "+err.getMetaDada().getNom();
							}
							break;
						case NOTIFICACIONS:
							descripcio+= "Notificacions pendents";
							break;
						default:
							break;
					}
				} else {
					descripcio+="Tipus de validacio desconegut";
					if (err.getMetaDada()!=null) {
						descripcio+=", per la metadada "+err.getMetaDada().getNom();
					}
					if (err.getMetaDocument()!=null) {
						descripcio+=", per el metadocument "+err.getMetaDocument().getNom();
					}
					if (err.getMultiplicitat()!=null) {
						descripcio+=" que té una multiplicitat "+err.getMultiplicitat().toString();
					}
				}
				descripcio+=". ";
			}
		}

		List<String> usuarisAmbPermis = new ArrayList<String>();
		String usuariResponsable = null;
		if (expedient.getAgafatPer()!=null) {
			usuarisAmbPermis.add(expedient.getAgafatPer().getCodi());
			usuariResponsable = expedient.getAgafatPer().getCodi();
		}

		if (expedient.getSeguidors()!=null) {
			for (UsuariEntity seguidor: expedient.getSeguidors()) {
				usuarisAmbPermis.add(seguidor.getCodi());
			}
		}

		String redireccio = configHelper.getConfig(PropertyConfig.BASE_URL) + "/contingut/"+expedient.getId();
		Avis avisComanda = new Avis()
                .appCodi(configHelper.getConfig(PropertyConfig.COMANDA_APP_CODI))
                .dataFi(DateUtil.toOffsetDateTime(dataFi))
                .dataInici(DateUtil.toOffsetDateTime(Calendar.getInstance().getTime()))
                .entornCodi(configHelper.getConfig(PropertyConfig.COMANDA_PLUGIN_ENTORN))
                .identificador(expedient.getId()+"")
                .nom(expedient.getNumero())
                .descripcio(descripcio)
                .usuarisAmbPermis(usuarisAmbPermis)
                .responsable(usuariResponsable)
                .tipus(AvisTipus.ALERTA)
                .redireccio(new URL(redireccio));

		return avisComanda;
	}

	public void comandaAvisDelete(ExpedientPeticioEntity expedientPeticioEntity) {

		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {

			Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
			long t0 = System.currentTimeMillis();
			String accioDescripcio = "Eliminar un avís";
			String errorDescripcio = "Error al enviar un avís a comanda.";
			Map<String, String> accioParams = new HashMap<String, String>();
			String endpoint = "desconegut";

			try {

				ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin();
				endpoint = comandaCaibPlugin.getEndpointURL();

				comandaCaibPlugin.deleteAvisAsync(
						"ANOTACIO#" + expedientPeticioEntity.getId(),
						comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true));

			} catch (Exception ex) {
				comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true)
						.onError(System.currentTimeMillis() - t0, ex);
			}
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void comandaAvisSend(ExpedientPeticioEntity expedientPeticioEntity) {

		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {

			Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
			long t0 = System.currentTimeMillis();
			String accioDescripcio = "Enviament de un avís";
			String errorDescripcio = "Error al enviar un avís a comanda.";
			Map<String, String> accioParams = new HashMap<String, String>();
			String endpoint = "desconegut";

			try {

				ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin();
				endpoint = comandaCaibPlugin.getEndpointURL();

				Avis avisComanda = anotacioRipeaToAvisComanda(expedientPeticioEntity);
				accioParams.put("nom", avisComanda.getNom());

				comandaCaibPlugin.sendAvisAsync(
						avisComanda,
						comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, false));

			} catch (Exception ex) {
				comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, false)
						.onError(System.currentTimeMillis() - t0, ex);
			}
		}
	}

	public void comandaAvisSendNoLog(ExpedientEntity expedient, List<ValidacioErrorDto> errors) throws Exception {
		ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin();
		Avis avisComanda = validacionsRipeaToAvisComanda(expedient, errors);
		comandaCaibPlugin.sendAvis(avisComanda);
	}

	public void comandaAvisSend(ExpedientEntity expedient, List<ValidacioErrorDto> errors) {

		if (configHelper.getAsBoolean(PropertyConfig.COMANDA_PLUGIN_ACTIU)) {

			Timer.Sample sample = Timer.start(aplicacioService.getMeterRegistry());
			long t0 = System.currentTimeMillis();
			String accioDescripcio = "Enviament de un avís";
			String errorDescripcio = "Error al enviar un avís a comanda.";
			Map<String, String> accioParams = new HashMap<String, String>();
			accioParams.put("expedient", expedient.getCodi());
			String endpoint = "desconegut";

			try {

				ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin();
				endpoint = comandaCaibPlugin.getEndpointURL();

				ComandaResultatListener listener = comandaResultatListener(
						accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true);

				if (errors==null || errors.size()==0) {
					comandaCaibPlugin.deleteAvisAsync(expedient.getId()+"", listener);
				} else {
					comandaCaibPlugin.sendAvisAsync(validacionsRipeaToAvisComanda(expedient, errors), listener);
				}

			} catch (Exception ex) {
				comandaResultatListener(accioDescripcio, errorDescripcio, endpoint, accioParams, sample, true)
						.onError(System.currentTimeMillis() - t0, ex);
			}
		}
	}

	private ArbreNodeDto<UnitatOrganitzativaDto> getNodeArbreUnitatsOrganitzatives(
			UnitatOrganitzativa unitatOrganitzativa,
			List<UnitatOrganitzativa> unitatsOrganitzatives,
			ArbreNodeDto<UnitatOrganitzativaDto> pare) {

		ArbreNodeDto<UnitatOrganitzativaDto> resposta = new ArbreNodeDto<UnitatOrganitzativaDto>(pare,
				conversioTipusHelper.convertir(
						unitatOrganitzativa,
						UnitatOrganitzativaDto.class));
		String codiUnitat = (unitatOrganitzativa != null) ? unitatOrganitzativa.getCodi() : null;
		for (UnitatOrganitzativa uo : unitatsOrganitzatives) {
			if ((codiUnitat == null && uo.getCodiUnitatSuperior() == null)
					|| (uo.getCodiUnitatSuperior() != null && uo.getCodiUnitatSuperior().equals(
							codiUnitat))) {
				resposta.addFill(
						getNodeArbreUnitatsOrganitzatives(
								uo,
								unitatsOrganitzatives,
								resposta));
			}
		}
		return resposta;
	}

	private Long toLongValue(String text) {
		return text == null || text.isEmpty() ? null : Long.parseLong(text);
	}

	private Expedient toArxiuExpedient(
			String identificador,
			String nom,
			MetaDadaEntity metaDada,
			Object valor,
			List<String> ntiInteressats,
			String numeroExpedient) {
		Expedient expedient = new Expedient();
		expedient.setIdentificador(identificador);
		expedient.setNom(nom);
		ExpedientMetadades metadades = new ExpedientMetadades();
		metadades.setInteressats(ntiInteressats);
		Map<String, Object> metadadesValors = new HashMap<String, Object>();
		metadadesValors.put(metaDada.getMetadadaArxiu(), valor);
		metadades.addMetadadaAddicional("metadades_expedient", metadadesValors);

		if (isPropagarNumeroExpedientActiu())
			metadades.addMetadadaAddicional(
					"numeroExpedient",
					numeroExpedient);

		expedient.setMetadades(metadades);

		return expedient;
	}

	private Expedient toArxiuExpedient(
			String identificador,
			String nom,
			String ntiIdentificador,
			List<String> ntiOrgans,
			Date ntiDataObertura,
			String ntiClassificacio,
			ExpedientEstatEnumDto ntiEstat,
			List<String> ntiInteressats,
			String serieDocumental,
			String numeroExpedient) {

		Expedient expedient = new Expedient();
		expedient.setNom(nom);
		expedient.setIdentificador(identificador);
		ExpedientMetadades metadades = new ExpedientMetadades();
		metadades.setIdentificador(ntiIdentificador);
		metadades.setDataObertura(ntiDataObertura);
		metadades.setClassificacio(ntiClassificacio);
		if (ntiEstat != null) {
			switch (ntiEstat) {
			case OBERT:
				metadades.setEstat(
						ExpedientEstat.OBERT);
				break;
			case TANCAT:
				metadades.setEstat(
						ExpedientEstat.TANCAT);
				break;
			}
		}
		metadades.setOrgans(ntiOrgans);
		metadades.setInteressats(ntiInteressats);
		metadades.setSerieDocumental(serieDocumental);

		if (isPropagarNumeroExpedientActiu())
			metadades.addMetadadaAddicional(
					"numeroExpedient",
					numeroExpedient);

		expedient.setMetadades(metadades);
		return expedient;
	}

	private Carpeta toArxiuCarpeta(String identificador, String nom) {
		Carpeta carpeta = new Carpeta();
		carpeta.setIdentificador(identificador);
		carpeta.setNom(nomPerArxiu(nom));
		return carpeta;
	}

	private Document toArxiuDocument(
			DocumentEntity documentEntity,
			ContingutEntity contingutPare,
			FitxerDto fitxer,
			DocumentFirmaTipusEnumDto documentFirmaTipus,
			List<ArxiuFirmaDto> firmes,
			ArxiuOperacioEnumDto arxiuOperacio,
			ArxiuEstatEnumDto arxiuEstat) {

		Document documentArxiu = new Document();
		String documentNomInArxiu = nomPerArxiu(documentEntity.getNom());
		if (!DocumentTipusEnumDto.IMPORTAT.equals(documentEntity.getDocumentTipus()) && !isComprovacioNomsDesactivada()) {
			documentNomInArxiu = documentNomInArxiu(documentEntity.getNom(), documentEntity.getPare());
		}
		documentArxiu.setNom(documentNomInArxiu);
		documentArxiu.setDescripcio(documentEntity.getDescripcio());
		documentArxiu.setIdentificador(arxiuOperacio == ArxiuOperacioEnumDto.MODIFICACIO ? documentEntity.getArxiuUuid() : null);
		documentArxiu.setEstat(DocumentEstat.valueOf(arxiuEstat.toString()));

		if (!DocumentTipusEnumDto.FISIC.equals(documentEntity.getDocumentTipus())) {
			setContingutAndFirmes(
					documentArxiu,
					fitxer,
					documentFirmaTipus,
					firmes,
					arxiuOperacio,
					arxiuEstat);
		}

		documentArxiu.setMetadades(
				getMetadades(
						documentEntity,
						fitxer,
						documentFirmaTipus,
						firmes,
						arxiuEstat));

		return documentArxiu;
	}

	/** Llistat de firmes attached */
	private static List<FirmaTipus> TIPUS_FIRMES_ATTACHED = Arrays.asList(
			FirmaTipus.CADES_ATT,
			FirmaTipus.PADES,
			FirmaTipus.XADES_ENV);

	private Document toArxiuDocument(
			String identificador,
			String nom,
			String descripcio,
			FitxerDto fitxer,
			List<ArxiuFirmaDto> firmes,
			String ntiIdentificador,
			NtiOrigen ntiOrigen,
			List<String> ntiOrgans,
			Date ntiDataCaptura,
			NtiEstadoElaboracion ntiEstadoElaboracion,
			NtiTipoDocumento ntiTipoDocumento,
			DocumentEstat estat,
			es.caib.distribucio.rest.client.integracio.domini.FirmaTipus firmaTipus,
			String metaDades) throws SistemaExternException {

		Document documentArxiu = new Document();

		documentArxiu.setNom(nomPerArxiu(nom));
		documentArxiu.setDescripcio(descripcio);
		documentArxiu.setIdentificador(identificador);
		documentArxiu.setEstat(DocumentEstat.DEFINITIU);

		DocumentFirmaTipusEnumDto documentFirmaTipus = null;
		ArxiuFirmaDto primeraFirma = new ArxiuFirmaDto();

		if (firmes != null && !firmes.isEmpty()) {
			primeraFirma = firmes.get(0);
			if (primeraFirma.getTipus() != null && TIPUS_FIRMES_ATTACHED.contains(FirmaTipus.valueOf(primeraFirma.getTipus().name()))) {
				if (ArxiuFirmaTipusEnumDto.PADES.equals(primeraFirma.getTipus())) {
					documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA;
					// PluginArxiuFileSystem - linia 513
					firmes.get(0).setFitxerNom(fitxer.getNom());
				} else {
					documentFirmaTipus = DocumentFirmaTipusEnumDto.FIRMA_SEPARADA;
				}
			}
		} else {
			documentFirmaTipus = DocumentFirmaTipusEnumDto.SENSE_FIRMA;
		}

		setContingutAndFirmes(
				documentArxiu,
				fitxer,
				documentFirmaTipus,
				firmes,
				null,
				null);

		DocumentContingut contingut = new DocumentContingut();
		if (fitxer != null) {
			contingut.setArxiuNom(fitxer.getNom());
			contingut.setContingut(fitxer.getContingut());
			contingut.setTipusMime(fitxer.getContentType());
		}
		DocumentExtensio extensio = getDocumentExtensio(
				fitxer,
				documentFirmaTipus,
				firmes);
		DocumentFormat format = getDocumentFormat(extensio);
		String serieDocumental = getPropertyPluginRegistreExpedientSerieDocumental();
		DocumentMetadades metadades = ArxiuConversions.getMetadadesArxiuDocumentAnotacio(
				ntiIdentificador,
				ntiDataCaptura,
				ntiOrigen,
				ntiEstadoElaboracion,
				ntiTipoDocumento,
				extensio,
				format,
				serieDocumental,
				ntiOrgans);

		documentArxiu.setMetadades(metadades);
		documentArxiu.setEstat(estat);
		documentArxiu.setContingut(contingut);

		return documentArxiu;
	}

	private DocumentMetadades getMetadades(
			DocumentEntity documentEntity,
			FitxerDto fitxer,
			DocumentFirmaTipusEnumDto documentFirmaTipus,
			List<ArxiuFirmaDto> firmes,
			ArxiuEstatEnumDto arxiuEstat) {

		DocumentMetadades metadades = new DocumentMetadades();

		// ============= METADADES ===============
		metadades.setOrigen(ArxiuConversions.getOrigen(documentEntity.getNtiOrigen()));
		metadades.setDataCaptura(documentEntity.getDataCaptura());
		metadades.setEstatElaboracio(ArxiuConversions.getDocumentEstatElaboracio(documentEntity.getNtiEstadoElaboracion()));
		metadades.setIdentificadorOrigen(documentEntity.getNtiIdDocumentoOrigen());
		ArxiuConversions.setTipusDocumental(
				metadades,
				documentEntity.getNtiTipoDocumental());
		DocumentExtensio extensio = getDocumentExtensio(
				fitxer,
				documentFirmaTipus,
				firmes);
		metadades.setExtensio(extensio);
		metadades.setFormat(getDocumentFormat(extensio));
		metadades.setOrgans(Arrays.asList(documentEntity.getNtiOrgano()));
		metadades.setSerieDocumental(documentEntity.getExpedient().getMetaExpedient().getSerieDocumental());

		// ========== METADADES ADDICIONALS ============
		Map<String, Object> metadadesAddicionals = new HashMap<String, Object>();
		if (getPropertyArxiuMetadadesAddicionalsActiu()) {
			if (documentEntity.getMetaDocument() != null)
				metadadesAddicionals.put(
						"tipusDocumentNom",
						documentEntity.getMetaDocument().getNom());
			metadadesAddicionals.put(
					"isImportacio",
					DocumentTipusEnumDto.IMPORTAT.equals(
							documentEntity.getDocumentTipus()));

			if (firmes != null && !firmes.isEmpty() && arxiuEstat == ArxiuEstatEnumDto.DEFINITIU) {
				metadadesAddicionals.put(
						"detallsFirma",
						firmes.get(
								0).getDetalls());
			}
		}
		metadadesAddicionals.put(
				"eni:descripcion",
				documentEntity.getDescripcio());
		if (documentEntity.getIdioma() != null) {
			metadadesAddicionals.put(
					"eni:idioma",
					documentEntity.getIdioma());
		}
		if (documentEntity.getResolucion() != null) {
			metadadesAddicionals.put(
					"eni:resolucion",
					documentEntity.getResolucion());
		}

		if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA) {
			if (firmes != null) {
				ArxiuFirmaDto primeraFirma = firmes.get(
						0);
				if (primeraFirma.getContingut() != null) {
					metadadesAddicionals.put(
							"eni:tamano_logico",
							primeraFirma.getContingut().length);
				}
			}
		} else {
			if (fitxer != null && fitxer.getContingut() != null) {
				metadadesAddicionals.put(
						"eni:tamano_logico",
						fitxer.getContingut().length);
			}
		}

		metadades.setMetadadesAddicionals(metadadesAddicionals);

		return metadades;
	}

	private DocumentExtensio getDocumentExtensio(
			FitxerDto fitxer,
			DocumentFirmaTipusEnumDto documentFirmaTipus,
			List<ArxiuFirmaDto> firmes) {
		DocumentExtensio extensio = null;

		String fitxerNom = null;
		if (documentFirmaTipus == DocumentFirmaTipusEnumDto.FIRMA_ADJUNTA && !isModificacioCustodiatsActiva()) {
			ArxiuFirmaDto primeraFirma = firmes.get(
					0);
			fitxerNom = primeraFirma.getFitxerNom();
		}
		if (fitxerNom == null && fitxer != null) {
			fitxerNom = fitxer.getNom();
		}

		extensio = DocumentExtensio.toEnum(
				getExtensio(
						fitxerNom));

		return extensio;
	}

	private String getExtensio(String nom) {
		String extensio = null;
		if (nom != null) {
			int indexPunt = nom.lastIndexOf(
					".");
			if (indexPunt != -1 && indexPunt < nom.length() - 1) {
				extensio = nom.substring(
						indexPunt).toLowerCase();
			}
		}
		return extensio;
	}

	private DocumentFormat getDocumentFormat(DocumentExtensio extensio) {
		DocumentFormat format = null;
		if (extensio != null) {
			switch (extensio) {
			case AVI:
				format = DocumentFormat.AVI;
				break;
			case CSS:
				format = DocumentFormat.CSS;
				break;
			case CSV:
				format = DocumentFormat.CSV;
				break;
			case DOCX:
				format = DocumentFormat.SOXML;
				break;
			case GML:
				format = DocumentFormat.GML;
				break;
			case GZ:
				format = DocumentFormat.GZIP;
				break;
			case HTM:
				format = DocumentFormat.XHTML; // HTML o XHTML!!!
				break;
			case HTML:
				format = DocumentFormat.XHTML; // HTML o XHTML!!!
				break;
			case JPEG:
				format = DocumentFormat.JPEG;
				break;
			case JPG:
				format = DocumentFormat.JPEG;
				break;
			case MHT:
				format = DocumentFormat.MHTML;
				break;
			case MHTML:
				format = DocumentFormat.MHTML;
				break;
			case MP3:
				format = DocumentFormat.MP3;
				break;
			case MP4:
				format = DocumentFormat.MP4V; // MP4A o MP4V!!!
				break;
			case MPEG:
				format = DocumentFormat.MP4V; // MP4A o MP4V!!!
				break;
			case ODG:
				format = DocumentFormat.OASIS12;
				break;
			case ODP:
				format = DocumentFormat.OASIS12;
				break;
			case ODS:
				format = DocumentFormat.OASIS12;
				break;
			case ODT:
				format = DocumentFormat.OASIS12;
				break;
			case OGA:
				format = DocumentFormat.OGG;
				break;
			case OGG:
				format = DocumentFormat.OGG;
				break;
			case PDF:
				format = DocumentFormat.PDF; // PDF o PDFA!!!
				break;
			case PNG:
				format = DocumentFormat.PNG;
				break;
			case PPTX:
				format = DocumentFormat.SOXML;
				break;
			case RTF:
				format = DocumentFormat.RTF;
				break;
			case SVG:
				format = DocumentFormat.SVG;
				break;
			case TIFF:
				format = DocumentFormat.TIFF;
				break;
			case TXT:
				format = DocumentFormat.TXT;
				break;
			case WEBM:
				format = DocumentFormat.WEBM;
				break;
			case XLSX:
				format = DocumentFormat.SOXML;
				break;
			case ZIP:
				format = DocumentFormat.ZIP;
				break;
			case CSIG:
				format = DocumentFormat.CSIG;
				break;
			case XSIG:
				format = DocumentFormat.XSIG;
				break;
			case XML:
				format = DocumentFormat.XML;
				break;
			}
		}
		return format;
	}

	private DocumentExtensio getArxiuFormatExtensio(
			String extensio) {
		String extensioAmbPunt = (extensio.startsWith(
				".")) ? extensio.toLowerCase() : "." + extensio.toLowerCase();
		return DocumentExtensio.toEnum(
				extensioAmbPunt);
	}

	private Persona convertirAmbPersona(InteressatEntity interessat) {
		interessat = HibernateHelper.deproxy(interessat);
		Persona persona = new Persona();
		persona.setNif(interessat.getDocumentNum());
		persona.setDocumentTipus(interessat.getDocumentTipus());
		if (interessat instanceof InteressatPersonaFisicaEntity) {
			InteressatPersonaFisicaEntity interessatPf = (InteressatPersonaFisicaEntity) interessat;
			persona.setNom(interessatPf.getNom());
			persona.setLlinatge1(interessatPf.getLlinatge1());
			persona.setLlinatge2(interessatPf.getLlinatge2());
			persona.setInteressatTipus(InteressatTipusEnumDto.PERSONA_FISICA);
		} else if (interessat instanceof InteressatPersonaJuridicaEntity) {
			InteressatPersonaJuridicaEntity interessatPj = (InteressatPersonaJuridicaEntity) interessat;
			persona.setRaoSocial(interessatPj.getRaoSocial());
			persona.setInteressatTipus(InteressatTipusEnumDto.PERSONA_JURIDICA);
		} else if (interessat instanceof InteressatAdministracioEntity) {
			InteressatAdministracioEntity interessatA = (InteressatAdministracioEntity) interessat;
			persona.setInteressatTipus(InteressatTipusEnumDto.ADMINISTRACIO);
			UnitatOrganitzativaDto unitatOrganitzativaDto = unitatOrganitzativaHelper.findAmbCodi(interessatA.getOrganCodi());
			persona.setNif(unitatOrganitzativaDto.getNifCif());
			persona.setNom(unitatOrganitzativaDto.getDenominacioCooficial());
			persona.setCodiDir3(unitatOrganitzativaDto.getCodi());
		}
		persona.setTelefon(Utils.extractNumbers(interessat.getTelefon()));
		persona.setEmail(interessat.getEmail());
		persona.setIncapacitat(interessat.getIncapacitat());
		return persona;
	}

	/*
	 * private ArxiuCapsalera generarCapsaleraArxiu( ContingutEntity contingut) {
	 * ArxiuCapsalera capsaleraTest = new ArxiuCapsalera(); Authentication auth =
	 * SecurityContextHolder.getContext().getAuthentication();
	 * capsaleraTest.setFuncionariNom(auth.getName());
	 * capsaleraTest.setFuncionariOrgan( contingut.getEntitat().getUnitatArrel());
	 * return capsaleraTest; }
	 */

	private void propagarMetadadesExpedient(Expedient expedientArxiu, ExpedientEntity expedientDb) {
		List<String> metadadaOrgans = expedientArxiu.getMetadades().getOrgans();
		String organs = null;
		if (expedientArxiu.getMetadades().getOrgans() != null) {
			StringBuilder organsSb = new StringBuilder();
			boolean primer = true;
			for (String organ : metadadaOrgans) {
				organsSb.append(
						organ);
				if (primer || metadadaOrgans.size() == 1) {
					primer = false;
				} else {
					organsSb.append(
							",");
				}
			}
			organs = organsSb.toString();
		}
		expedientDb.updateNti(
				obtenirNumeroVersioEniExpedient(expedientArxiu.getMetadades().getVersioNti()),
				expedientArxiu.getMetadades().getIdentificador(),
				organs,
				expedientArxiu.getMetadades().getDataObertura(),
				expedientArxiu.getMetadades().getClassificacio());
	}

	private static final String ENI_EXPEDIENT_PREFIX = "http://administracionelectronica.gob.es/ENI/XSD/v";

	private String obtenirNumeroVersioEniExpedient(
			String versio) {
		if (versio != null) {
			if (versio.startsWith(
					ENI_EXPEDIENT_PREFIX)) {
				int indexBarra = versio.indexOf(
						"/",
						ENI_EXPEDIENT_PREFIX.length());
				return versio.substring(
						ENI_EXPEDIENT_PREFIX.length(),
						indexBarra);
			}
		}
		return null;
	}

	public void propagarMetadadesDocument(
			Document documentArxiu,
			DocumentEntity documentDb) {
		String organs = StringUtils.join(documentArxiu.getMetadades().getOrgans(),',');
		NtiOrigenEnumDto origen = ArxiuConversions.getOrigen(documentArxiu);
		DocumentNtiEstadoElaboracionEnumDto ntiEstadoElaboracion = ArxiuConversions.getEstatElaboracio(documentArxiu);
		String ntiTipoDocumental = ArxiuConversions.getTipusDocumental(documentArxiu);
		DocumentNtiTipoFirmaEnumDto ntiTipoFirma = ArxiuConversions.getNtiTipoFirma(documentArxiu);
		String ntiCsvFirma = ArxiuConversions.getNtiCsv(documentArxiu)[0];
		String ntiCsvRegulacion = ArxiuConversions.getNtiCsv(documentArxiu)[1];
		documentDb.updateNti(
				obtenirNumeroVersioEniDocument(documentArxiu.getMetadades().getVersioNti()),
				documentArxiu.getMetadades().getIdentificador(),
				organs,
				origen,
				ntiEstadoElaboracion,
				ntiTipoDocumental,
				documentArxiu.getMetadades().getIdentificadorOrigen(),
				ntiTipoFirma,
				ntiCsvFirma != null ? ntiCsvFirma : documentArxiu.getMetadades().getCsv(),
				ntiCsvRegulacion);
	}

	private static final String ENI_DOCUMENT_PREFIX = "http://administracionelectronica.gob.es/ENI/XSD/v";

	private String obtenirNumeroVersioEniDocument(
			String versio) {
		if (versio != null) {
			if (versio.startsWith(
					ENI_DOCUMENT_PREFIX)) {
				int indexBarra = versio.indexOf(
						"/",
						ENI_DOCUMENT_PREFIX.length());
				return versio.substring(
						ENI_DOCUMENT_PREFIX.length(),
						indexBarra);
			}
		}
		return null;
	}

	private Map<String, String> getAccioParamsPerPortaFirmesUpload(
			DocumentEntity document,
			String motiu,
			PortafirmesPrioritatEnum prioritat,
			Date dataCaducitat,
			String documentTipus,
			String[] responsables,
			MetaDocumentFirmaSequenciaTipusEnumDto fluxTipus,
			String fluxId,
			List<DocumentEntity> annexos) {

		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"documentId",
				document.getId().toString());
		accioParams.put(
				"documentTitol",
				document.getNom());
		accioParams.put(
				"motiu",
				motiu);
		accioParams.put(
				"prioritat",
				prioritat.toString());
		// accioParams.put(
		// "dataCaducitat",
		// new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(dataCaducitat));
		accioParams.put(
				"documentTipus",
				documentTipus);
		if (responsables != null) {
			accioParams.put(
					"responsables",
					Arrays.toString(
							responsables));
		}
		if (fluxTipus != null) {
			accioParams.put(
					"fluxTipus",
					fluxTipus.toString());
		}
		if (fluxId != null) {
			accioParams.put(
					"fluxId",
					fluxId);
		}

		if (annexos != null) {
			StringBuilder annexosIds = new StringBuilder();
			StringBuilder annexosTitols = new StringBuilder();
			boolean primer = true;
			for (DocumentEntity annex : annexos) {
				if (!primer) {
					annexosIds.append(
							", ");
					annexosTitols.append(
							", ");
				}
				annexosIds.append(
						annex.getId());
				annexosTitols.append(
						annex.getNom());
				primer = false;
			}
			accioParams.put(
					"annexosIds",
					annexosIds.toString());
			accioParams.put(
					"annexosTitols",
					annexosTitols.toString());
		}
		return accioParams;
	}

	public Resum getSummarize(
			byte[] bytes,
			String contentType) {

		Resum resum = new Resum();

		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"tipus de document",
				contentType);

		// TODO: Afegir informació de monitor
		SummarizePlugin summarizePlugin = getSummarizePlugin();
		if (summarizePlugin != null && summarizePlugin.isActive()) {
			return resum;
		}

		String documentText = null;
		try {
			documentText = extractTextFromDocument(
					bytes,
					contentType);
		} catch (Exception e) {
			logger.error(
					"No s'ha pogut extreure el text del document.",
					e);
		}

		if (documentText != null) {
			// accioParams.put("text", documentText);
			try {
				// Segons tamanys de camps de BBDD ipa_document.DESCRIPCIO(512) i
				// ipa_contingut.nom(256)
				resum = summarizePlugin.getSummarize(
						documentText,
						500,
						50);
			} catch (es.caib.ripea.plugin.SistemaExternException e) {
				logger.error(
						"No s'ha pogut obtenir el resum del text.",
						e);
				resum.setError(
						e.getMessage());
			}
		}
		return resum;
	}

	public static String extractTextFromDocument(byte[] bytes, String contentType) {
		String documentText = null;
		if ("application/pdf".equalsIgnoreCase(contentType)) {
			documentText = extractTextFromPDF(bytes);
		} else if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equalsIgnoreCase(contentType)) {
			documentText = extractTextFromDocx(bytes);
		} else if ("application/vnd.oasis.opendocument.text".equalsIgnoreCase(contentType)) {
//			documentText = extractTextFromOdt(bytes);
		}
		return documentText;
	}

	private static String extractTextFromPDF(
			byte[] bytes) throws SistemaExternException {
		String text = "";

		try (PDDocument document = PDDocument.load(
				bytes)) {
			if (!document.isEncrypted()) {
				/*
				 * PDFTextStripper pdfStripper = new PDFTextStripper() {
				 *
				 * @Override protected void writeString(String text, List<TextPosition>
				 * textPositions) throws IOException { // Aquí puedes añadir lógica para ignorar
				 * cabeceras y pies de página if (!isHeaderOrFooter(text)) {
				 * super.writeString(text, textPositions); } }
				 *
				 * private boolean isHeaderOrFooter(String text) { // Implementa tu lógica para
				 * identificar cabeceras y pies de página return text.contains("Header") ||
				 * text.contains("Footer"); } };
				 */
				PDFTextStripper pdfStripper = new PDFTextStripper();
				text = pdfStripper.getText(
						document);
			} else {
				throw new SistemaExternException("SUMMARIZE", "El document PDF està xifrat i no es pot llegir.");
			}
		} catch (IOException e) {
			logger.error(
					"No s'ha pogut obtenir el text del document PDF",
					e);
			throw new SistemaExternException("SUMMARIZE", "No s'ha pogut obtenir el text del document PDF", e);
		}

		return text;
	}

	private static String extractTextFromDocx(
			byte[] bytes) throws SistemaExternException {
		String text = "";

		try (ByteArrayInputStream fis = new ByteArrayInputStream(bytes);
				XWPFDocument document = new XWPFDocument(fis);
				XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
			text = extractor.getText();
		} catch (IOException e) {
			throw new SistemaExternException("SUMMARIZE", "No s'ha pogut obtenir el text del document DOCX", e);
		}
		return text;
	}

	private DadesUsuariPlugin getDadesUsuariPlugin() {

		loadPluginProperties("USUARIS");
		if (dadesUsuariPlugin != null) {
			return dadesUsuariPlugin;
		}

		String pluginClass = getPropertyPluginDadesUsuari();
		if (Strings.isNullOrEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, "No està configurada la classe per al plugin de dades d'usuari");
		}

		try {
			Class<?> clazz = Class.forName( pluginClass);
			Properties props = configHelper.getGroupPropertiesGeneral(IntegracioHelper.INTCODI_USUARIS);
			logger.debug("getDadesUsuariPlugin propietats: " + props.toString());
			dadesUsuariPlugin = (DadesUsuariPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance("es.caib.ripea.plugin.dades.usuari.", props);
			return dadesUsuariPlugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_USUARIS, "Error al crear la instància del plugin de dades d'usuari", ex);
		}
	}

	private UnitatsOrganitzativesPlugin getUnitatsOrganitzativesPlugin() {
		return getUnitatsOrganitzativesPlugin(configHelper.getEntitatActualCodi());
	}

	private UnitatsOrganitzativesPlugin getUnitatsOrganitzativesPlugin(String entitatCodi) {

		if (StringUtils.isEmpty(entitatCodi)) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		UnitatsOrganitzativesPlugin plugin = unitatsOrganitzativesPlugins.get(
				entitatCodi);
		// loadPluginProperties("ORGANISMES");
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginUnitatsOrganitzatives();
		if (StringUtils.isEmpty(
				pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS,
					"No està configurada la classe per al plugin d'unitats organitzatives");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (UnitatsOrganitzativesPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_UNITATS,
									entitatCodi));
			unitatsOrganitzativesPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_UNITATS,
					"Error al crear la instància del plugin d'unitats organitzatives", ex);
		}
	}

	public IArxiuPluginWrapper getArxiuPlugin() {
        return getArxiuPlugin(configHelper.getEntitatActualCodi());
    }

	public IArxiuPluginWrapper getArxiuPlugin(String entitatCodi) {
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
        String organCodi = configHelper.getOrganActualCodi();
        return getArxiuPlugin(entitatCodi, organCodi);
	}

    public IArxiuPluginWrapper getArxiuPlugin(String entitatCodi, String organCodi) {

		IArxiuPluginWrapper plugin = null;
		if (organCodi != null) {

			plugin = arxiuPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.ARXIU_PLUGIN_CLASS);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					Properties propiedades = configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
							IntegracioHelper.INTCODI_ARXIU,
							entitatCodi,
							organCodi);
					IArxiuPlugin pluginInstance = (IArxiuPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									propiedades);
					plugin = new IArxiuPluginWrapper(
							pluginInstance,
							Utils.getEndpointNameFromProperties(propiedades));
					arxiuPlugins.put(entitatCodi + "." + organCodi, plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU,
							"Error al crear la instància del plugin d'arxiu digital (" + organCodi + ")", ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = arxiuPlugins.get(
				entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginArxiu();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU,
					"No està configurada la classe per al plugin d'arxiu digital");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			Properties propiedades = configHelper.getGroupPropertiesEntitatOrGeneral(
					IntegracioHelper.INTCODI_ARXIU,
					entitatCodi);
			IArxiuPlugin pluginInstance = (IArxiuPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							propiedades);
			plugin = new IArxiuPluginWrapper(
					pluginInstance,
					Utils.getEndpointNameFromProperties(propiedades));
			arxiuPlugins.put(entitatCodi + "." + organCodi, plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_ARXIU,
					"Error al crear la instància del plugin d'arxiu digital", ex);
		}
	}

	public IArxiuPluginWrapper getConcsvPlugin() {
        return getConcsvPlugin(configHelper.getEntitatActualCodi());
    }

	public IArxiuPluginWrapper getConcsvPlugin(String entitatCodi) {
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
        String organCodi = configHelper.getOrganActualCodi();
        return getConcsvPlugin(entitatCodi, organCodi);
	}

    public IArxiuPluginWrapper getConcsvPlugin(String entitatCodi, String organCodi) {

		IArxiuPluginWrapper plugin = null;
		if (organCodi != null) {

			plugin = conCSVPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.ARXIU_CSV_PLUGIN_CLASS);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					Properties propiedades = configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
							IntegracioHelper.INTCODI_CONCSV,
							entitatCodi,
							organCodi);
					IArxiuPlugin pluginInstance = (IArxiuPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									propiedades);
					plugin = new IArxiuPluginWrapper(
							pluginInstance,
							Utils.getEndpointNameFromProperties(propiedades));
					conCSVPlugins.put(entitatCodi + "." + organCodi, plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_CONCSV,
							"Error al crear la instància del plugin d'arxiu digital CONCSV (" + organCodi + ")", ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = conCSVPlugins.get(entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginArxiu();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONCSV,
					"No està configurada la classe per al plugin d'arxiu digital CONCSV");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			Properties propiedades = configHelper.getGroupPropertiesEntitatOrGeneral(
					IntegracioHelper.INTCODI_CONCSV,
					entitatCodi);
			IArxiuPlugin pluginInstance = (IArxiuPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							propiedades);
			plugin = new IArxiuPluginWrapper(
					pluginInstance,
					Utils.getEndpointNameFromProperties(propiedades));
			conCSVPlugins.put(entitatCodi + "." + organCodi, plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONCSV,
					"Error al crear la instància del plugin d'arxiu digital (conCSV)", ex);
		}
	}

    private PortafirmesPlugin getPortafirmesPlugin(String entitatCodi, String organCodi) {

		PortafirmesPlugin plugin = null;
		if (cacheHelper.mostrarLogsIntegracio()) {
			logger.info(
					"[PFI] Obtenint plugin de portafirmes amb Entitat: '" + entitatCodi + "' i Organ: '"
							+ (organCodi != null ? organCodi : "null") + "'");
		}

		if (organCodi != null) {

			plugin = portafirmesPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.PORTAFIB_PLUGIN_CLASS);
			if (StringUtils.isNotEmpty(
					pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					plugin = (PortafirmesPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
											IntegracioHelper.INTCODI_PFIRMA,
											entitatCodi,
											organCodi));
					portafirmesPlugins.put(
							entitatCodi + "." + organCodi,
							plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA,
							"Error al crear la instància del plugin de portafirmes (" + organCodi + ")", ex);
				}
			}
		}

		plugin = portafirmesPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginPortafirmes();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA,
					"No està configurada la classe per al plugin de portafirmes");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (PortafirmesPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_PFIRMA,
									entitatCodi));
			portafirmesPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_PFIRMA,
					"Error al crear la instància del plugin de portafirmes", ex);
		}
	}

	private PortafirmesPlugin getPortafirmesPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();

		return getPortafirmesPlugin(entitatCodi, organCodi);
	}

	private ConversioPlugin getConversioPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getConversioPlugin(entitatCodi, organCodi);
	}

	private ConversioPlugin getConversioPlugin(String entitatCodi, String organCodi) {

		ConversioPlugin plugin = null;

		if (organCodi != null) {
			plugin = conversioPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.CONVERSIO_PLUGIN_CLASS);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {

				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					plugin = (ConversioPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
											IntegracioHelper.INTCODI_CONVERT,
											entitatCodi,
											organCodi));
					conversioPlugins.put(
							entitatCodi + "." + organCodi,
							plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_CONVERT,
							"Error al crear la instància del plugin de conversió de documents (" + organCodi + ")", ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = conversioPlugins.get(
				entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginConversio();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONVERT,
					"No està configurada la classe per al plugin de conversió de documents");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (ConversioPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_CONVERT,
									entitatCodi));
			conversioPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_CONVERT,
					"Error al crear la instància del plugin de conversió de documents", ex);
		}
	}

	private DigitalitzacioPlugin getDigitalitzacioPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getDigitalitzacioPlugin(entitatCodi, organCodi);
	}

	private DigitalitzacioPlugin getDigitalitzacioPlugin(String entitatCodi, String organCodi) {

		DigitalitzacioPlugin plugin = digitalitzacioPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginDigitalitzacio();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"No està configurada la classe per al plugin de digitalització");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (DigitalitzacioPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_DIGITALITZACIO,
									entitatCodi));
			digitalitzacioPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DIGITALITZACIO,
					"Error al crear la instància del plugin de digitalització", ex);
		}
	}

	private Map<String, String> getNotificacioAccioParams(
			DocumentNotificacioDto notificacio,
			ExpedientEntity expedientEntity,
			DocumentEntity documentEntity,
			InteressatEntity interessat) {

		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put(
				"setEmisorDir3Codi",
				expedientEntity.getEntitat().getUnitatArrel());
		accioParams.put(
				"expedientId",
				expedientEntity.getId().toString());
		accioParams.put(
				"expedientTitol",
				expedientEntity.getNom());
		accioParams.put(
				"expedientTipusId",
				expedientEntity.getMetaNode().getId().toString());
		accioParams.put(
				"expedientTipusNom",
				expedientEntity.getMetaNode().getNom());
		accioParams.put(
				"documentNom",
				documentEntity.getNom());
		String intressatsString = "";
		intressatsString += interessat.getIdentificador();
		accioParams.put(
				"interessats",
				intressatsString);
		if (notificacio.getTipus() != null) {
			accioParams.put(
					"enviamentTipus",
					notificacio.getTipus().name());
		}
		accioParams.put(
				"concepte",
				notificacio.getAssumpte());
		accioParams.put(
				"descripcio",
				notificacio.getObservacions());
		if (notificacio.getDataProgramada() != null) {
			accioParams.put(
					"dataProgramada",
					notificacio.getDataProgramada().toString());
		}
		if (notificacio.getRetard() != null) {
			accioParams.put(
					"retard",
					notificacio.getRetard().toString());
		}
		if (notificacio.getDataCaducitat() != null) {
			accioParams.put(
					"dataCaducitat",
					notificacio.getDataCaducitat().toString());
		}
		return accioParams;
	}

	private DadesExternesPlugin getDadesExternesPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getDadesExternesPlugin(entitatCodi, organCodi);
	}

	private DistribucioPlugin getDistribucioPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			entitatCodi = "_BACKGROUND_";
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getDistribucioPlugin(entitatCodi, organCodi);
	}

	private DistribucioPlugin getDistribucioPlugin(String entitatCodi, String organCodi) {

		DistribucioPlugin plugin = distribucioPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginDistribucioClass();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DISTRIBUCIO, "No està configurada la classe per al plugin de distribucio");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);

			Properties props = null;
			if (entitatCodi==null || entitatCodi.equals("_BACKGROUND_")) {
				props = configHelper.getGroupPropertiesGeneral(IntegracioHelper.INTCODI_DISTRIBUCIO);
			} else {
				props = configHelper.getGroupPropertiesEntitatOrGeneral(IntegracioHelper.INTCODI_DISTRIBUCIO, entitatCodi);
			}

			plugin = (DistribucioPlugin) clazz.getDeclaredConstructor(String.class, Properties.class).newInstance(ConfigDto.prefix + ".", props);
			distribucioPlugins.put(entitatCodi,plugin);
			return plugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DISTRIBUCIO, "Error al crear la instància del plugin de consulta de distribucio", ex);
		}
	}

	private ComandaCaibPlugin getComandaPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			entitatCodi = "_BACKGROUND_";
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getComandaPlugin(entitatCodi, organCodi);
	}

	private ComandaCaibPlugin getComandaPlugin(String entitatCodi, String organCodi) {

		ComandaCaibPlugin plugin = comandaPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginComanda();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_COMANDA, "No està configurada la classe per al plugin de comanda");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (ComandaCaibPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(Arrays.asList(IntegracioHelper.INTCODI_COMANDA), entitatCodi));
			comandaPlugins.put(entitatCodi,plugin);
			return plugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_COMANDA,
					"Error al crear la instància del plugin de comanda", ex);
		}
	}

	private DadesExternesPlugin getDadesExternesPlugin(String entitatCodi, String organCodi) {

		DadesExternesPlugin plugin = dadesExternesPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginDadesExternes();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT,
					"No està configurada la classe per al plugin de dades externes");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (DadesExternesPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									Arrays.asList(
											"DADES_EXT",
											"ORGANISMES"),
									entitatCodi));
			dadesExternesPlugins.put(entitatCodi,plugin);
			return plugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT,
					"Error al crear la instància del plugin de consulta de dades externes", ex);
		}
	}

	private DadesExternesPlugin getDadesExternesPinbalPlugin() {

		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		DadesExternesPlugin plugin = dadesExternesPinbalPlugins.get(entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginDadesExternesPinbal();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT,
					"No està configurada la classe per al plugin de dades externes per a consultes a PINBAL");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (DadesExternesPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									"DADES_EXT_PINBAL",
									entitatCodi));
			dadesExternesPinbalPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_DADESEXT,
					"Error al crear la instància del plugin de consulta de dades externes per a consultes a PINBAL",
					ex);
		}
	}

	private RegistrePlugin getRegistrePlugin() {

		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}

		RegistrePlugin plugin = registrePlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginRegistre();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_REGISTRE, "No està configurada la classe per al plugin de registre");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (RegistrePlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(Arrays.asList(IntegracioHelper.INTCODI_REGISTRE), entitatCodi));
			registrePlugins.put(entitatCodi,plugin);
			return plugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_REGISTRE,
					"Error al crear la instància del plugin de registre", ex);
		}
	}

	private IValidateSignaturePluginWrapper getValidaSignaturaPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getValidaSignaturaPlugin(entitatCodi, organCodi);
	}

	private IValidateSignaturePluginWrapper getValidaSignaturaPlugin(String entitatCodi, String organCodi) {

		IValidateSignaturePluginWrapper plugin = null;

		if (organCodi != null) {
			plugin = validaSignaturaPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.VALIDA_FIRMA_PLUGIN_CLASS);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {

				try {
					Class<?> clazz = Class.forName(pluginClassOrgan);
					Properties propiedades = configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
							IntegracioHelper.INTCODI_VALIDASIG,
							entitatCodi,
							organCodi);
					IValidateSignaturePlugin pluginInstance = (IValidateSignaturePlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(ConfigDto.prefix + ".", propiedades);
					plugin = new IValidateSignaturePluginWrapper(pluginInstance, Utils.getEndpointNameFromProperties(propiedades));
					validaSignaturaPlugins.put(entitatCodi + "." + organCodi, plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_VALIDASIG,
							"Error al crear la instància del plugin de validació de signatures (" + organCodi + ")",
							ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = validaSignaturaPlugins.get(
				entitatCodi);
		// loadPluginProperties("VALIDATE_SIGNATURE");
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginValidaSignatura();
		if (Strings.isNullOrEmpty(
				pluginClass)) {
			return null;
		}
		try {
			Class<?> clazz = Class.forName(pluginClass);
			Properties propiedades = configHelper.getGroupPropertiesEntitatOrGeneral(
					IntegracioHelper.INTCODI_VALIDASIG,
					entitatCodi);
			IValidateSignaturePlugin pluginInstance = (IValidateSignaturePlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(ConfigDto.prefix + ".", propiedades);
			plugin = new IValidateSignaturePluginWrapper(pluginInstance, Utils.getEndpointNameFromProperties(propiedades));
			validaSignaturaPlugins.put(entitatCodi + "." + organCodi, plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_VALIDASIG,
					"Error al crear la instància del plugin de validació de signatures", ex);
		}
	}

	private ValidacioSignaturaPlugin getValidaSignaturaAgilPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getValidaSignaturaAgilPlugin(entitatCodi, organCodi);
	}

	private ValidacioSignaturaPlugin getValidaSignaturaAgilPlugin(String entitatCodi, String organCodi) {

		ValidacioSignaturaPlugin plugin = null;

		if (organCodi != null) {
			plugin = validaSignaturaAgilPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getConfig(PropertyConfig.VALIDA_FIRMA_AGIL_PLUGIN_CLASS, entitatCodi, organCodi);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {

				try {
					Class<?> clazz = Class.forName(pluginClassOrgan);
					Properties propiedades = configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
							IntegracioHelper.INTCODI_FIRMAAGIL,
							entitatCodi,
							organCodi);
					ValidacioSignaturaPlugin pluginInstance = (ValidacioSignaturaPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(ConfigDto.prefix + ".", propiedades);
					validaSignaturaAgilPlugins.put(entitatCodi + "." + organCodi, pluginInstance);
					return pluginInstance;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMAAGIL,
							"Error al crear la instància del plugin de validació de signatures àgils (" + organCodi + ")",
							ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = validaSignaturaAgilPlugins.get(
				entitatCodi);
		// loadPluginProperties("VALIDATE_SIGNATURE");
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginValidaSignaturaAgil();
		if (Strings.isNullOrEmpty(
				pluginClass)) {
			return null;
		}
		try {
			Class<?> clazz = Class.forName(pluginClass);
			Properties propiedades = configHelper.getGroupPropertiesEntitatOrGeneral(
					IntegracioHelper.INTCODI_FIRMAAGIL,
					entitatCodi);
			ValidacioSignaturaPlugin pluginInstance = (ValidacioSignaturaPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(ConfigDto.prefix + ".", propiedades);
			validaSignaturaAgilPlugins.put(entitatCodi, pluginInstance);
			return pluginInstance;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMAAGIL,
					"Error al crear la instància del plugin de validació de signatures àgils", ex);
		}
	}

	private NotificacioPlugin getNotificacioPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getNotificacioPlugin(entitatCodi, organCodi);
	}

	private NotificacioPlugin getNotificacioPlugin(String entitatCodi, String organCodi) {

		NotificacioPlugin plugin = null;

		if (organCodi != null) {

			plugin = notificacioPlugins.get(entitatCodi + "." + organCodi);
			if (plugin != null) { return plugin; }

			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.NOTIB_PLUGIN_CLASS);

			if (StringUtils.isNotEmpty(pluginClassOrgan)) {

				try {
					Class<?> clazz = Class.forName(pluginClassOrgan);
					Properties propsPluingNotib = configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
							IntegracioHelper.INTCODI_NOTIFICACIO,
							entitatCodi,
							organCodi);
					propsPluingNotib.setProperty(PropertyConfig.ENTORN, configHelper.getConfig(PropertyConfig.ENTORN));
					plugin = (NotificacioPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(ConfigDto.prefix + ".", propsPluingNotib);
					notificacioPlugins.put(entitatCodi + "." + organCodi, plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO,
							"Error al crear la instància del plugin de notificació (" + organCodi + ")", ex);
				}
			}
		}

		plugin = notificacioPlugins.get(entitatCodi);
		if (plugin != null) {
			return plugin;
		}

		String pluginClass = getPropertyPluginNotificacio();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO,
					"No està configurada la classe per al plugin de notificació");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			Properties propsPluingNotib = configHelper.getGroupPropertiesEntitatOrGeneral(IntegracioHelper.INTCODI_NOTIFICACIO, entitatCodi);
			propsPluingNotib.setProperty(PropertyConfig.ENTORN, configHelper.getConfig(PropertyConfig.ENTORN));
			plugin = (NotificacioPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(ConfigDto.prefix + ".", propsPluingNotib);
			notificacioPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_NOTIFICACIO,
					"Error al crear la instància del plugin de notificació", ex);
		}
	}

	private FirmaServidorPlugin getFirmaServidorPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getFirmaServidorPlugin(entitatCodi, organCodi);
	}

	private FirmaServidorPlugin getFirmaServidorPlugin(String entitatCodi, String organCodi) {

		FirmaServidorPlugin plugin = null;

		if (organCodi != null) {
			plugin = firmaServidorPlugins.get(
					entitatCodi + "." + organCodi);
			if (plugin != null) {
				return plugin;
			}
			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.FIRMA_SERV_PLUGIN_CLASS);
			if (StringUtils.isNotEmpty(
					pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					plugin = (FirmaServidorPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
											IntegracioHelper.INTCODI_FIRMASERV,
											entitatCodi,
											organCodi));
					firmaServidorPlugins.put(
							entitatCodi + "." + organCodi,
							plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASERV,
							"Error al crear la instància del plugin de firma en servidor (" + organCodi + ")", ex);
				}
			}
		}

		plugin = firmaServidorPlugins.get(entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginFirmaServidor();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASERV,
					"No està configurada la classe per al plugin de firma en servidor");
		}
		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (FirmaServidorPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_FIRMASERV,
									entitatCodi));
			firmaServidorPlugins.put(entitatCodi,plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_FIRMASERV,
					"Error al crear la instància del plugin de firma en servidor", ex);
		}
	}

	private ViaFirmaPlugin getViaFirmaPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getViaFirmaPlugin(entitatCodi, organCodi);
	}

	private ViaFirmaPlugin getViaFirmaPlugin(String entitatCodi, String organCodi) {

		ViaFirmaPlugin plugin = viaFirmaPlugins.get(entitatCodi);

		boolean viaFirmaPluginConfiguracioProvada = false;
		if (plugin != null || viaFirmaPluginConfiguracioProvada) {
			return plugin;
		}
		viaFirmaPluginConfiguracioProvada = true;

		String pluginClass = getPropertyPluginViaFirma();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_VIAFIRMA,
					"La classe del plugin de via firma no està configurada");
		}
		try {
			Class<?> clazz = Class.forName(pluginClass);
			plugin = (ViaFirmaPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_VIAFIRMA,
									entitatCodi));
			viaFirmaPlugins.put(entitatCodi,plugin);
			return plugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_VIAFIRMA,
					"Error al crear la instància del plugin de via firma", ex);
		}
	}

	private ProcedimentPlugin getProcedimentPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();
		return getProcedimentPlugin(entitatCodi, organCodi);
	}

	private ProcedimentPlugin getProcedimentPlugin(String entitatCodi, String organCodi) {

		ProcedimentPlugin procedimentPlugin = procedimentPlugins.get(entitatCodi);
		if (procedimentPlugin != null) { return procedimentPlugin; }

		String pluginClass = getPropertyPluginProcediment();

		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_PROCEDIMENT,
					"No està configurada la classe per al plugin de procediments");
		}

		try {
			Class<?> clazz = Class.forName(pluginClass);
			procedimentPlugin = (ProcedimentPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_PROCEDIMENT,
									entitatCodi));
			procedimentPlugins.put(entitatCodi,procedimentPlugin);
			return procedimentPlugin;

		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_PROCEDIMENT,
					"Error al crear la instància del plugin de procediments", ex);
		}
	}

	private GestioDocumentalPlugin getGestioDocumentalPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();

		return getGestioDocumentalPlugin(entitatCodi, organCodi);
	}

	private GestioDocumentalPlugin getGestioDocumentalPlugin(String entitatCodi, String organCodi) {

		GestioDocumentalPlugin plugin = gestioDocumentalPlugins.get(entitatCodi);
		if (plugin != null) { return plugin; }

		String pluginClass = getPropertyPluginGestioDocumental();
		if (StringUtils.isEmpty(pluginClass)) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC, "La classe del plugin de gestió documental no està configurada");
		}

		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (GestioDocumentalPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_GESDOC,
									entitatCodi));
			gestioDocumentalPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_GESDOC,
					"Error al crear la instància del plugin de gestió documental", ex);
		}
	}

	private FirmaWebPlugin getFirmaSimpleWebPlugin() {
		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}
		String organCodi = configHelper.getOrganActualCodi();

		return getFirmaSimpleWebPlugin(entitatCodi, organCodi);
	}

	private FirmaWebPlugin getFirmaSimpleWebPlugin(String entitatCodi, String organCodi) {

		FirmaWebPlugin plugin = null;

		if (organCodi != null) {
			plugin = firmaSimpleWebPlugins.get(
					entitatCodi + "." + organCodi);
			if (plugin != null) {
				return plugin;
			}
			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.PORTAFIB_PLUGIN_FIRMAWEB_CLASS);
			if (Utils.isNotEmpty(
					pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					plugin = (FirmaWebPlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									ConfigDto.prefix + ".",
									configHelper.getGroupPropertiesOrganOrEntitatOrGeneral(
											IntegracioHelper.INTCODI_FIRMASIMPLE,
											entitatCodi,
											organCodi));
					firmaSimpleWebPlugins.put(
							entitatCodi + "." + organCodi,
							plugin);
					return plugin;
				} catch (Exception ex) {
					throw new RuntimeException(ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = firmaSimpleWebPlugins.get(
				entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginFirmaWeb();
		if (Utils.isEmpty(
				pluginClass)) {
			throw new RuntimeException("No està configurada la classe per al plugin de firma simple web");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (FirmaWebPlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							ConfigDto.prefix + ".",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_FIRMASIMPLE,
									entitatCodi));
			firmaSimpleWebPlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new RuntimeException("Error al crear la instància del plugin de firma simple web", ex);
		}

	}

	private SummarizePlugin getSummarizePlugin() {

		String entitatCodi = configHelper.getEntitatActualCodi();
		if (entitatCodi == null) {
			throw new RuntimeException("El codi d'entitat actual no pot ser nul");
		}

		SummarizePlugin plugin = null;
		// ORGAN PLUGIN
		String organCodi = configHelper.getOrganActualCodi();
		if (organCodi != null) {
			plugin = summarizePlugins.get(
					entitatCodi + "." + organCodi);
			if (plugin != null) {
				return plugin;
			}
			String pluginClassOrgan = configHelper.getValueForOrgan(entitatCodi, organCodi, PropertyConfig.SUMMARIZE_PLUGIN_CLASS);
			if (Utils.isNotEmpty(
					pluginClassOrgan)) {
				try {
					Class<?> clazz = Class.forName(
							pluginClassOrgan);
					plugin = (SummarizePlugin) clazz.getDeclaredConstructor(
							String.class,
							Properties.class).newInstance(
									"es.caib.ripea.",
									configHelper.getGroupPropertiesEntitatOrGeneral(
											IntegracioHelper.INTCODI_SUMMARIZE,
											entitatCodi));
					summarizePlugins.put(
							entitatCodi + "." + organCodi,
							plugin);
					return plugin;
				} catch (Exception ex) {
					throw new SistemaExternException(IntegracioHelper.INTCODI_SUMMARIZE,
							"Error al crear la instància del plugin de servidor de IA.", ex);
				}
			}
		}

		// ENTITAT/GENERAL PLUGIN
		plugin = summarizePlugins.get(
				entitatCodi);
		if (plugin != null) {
			return plugin;
		}
		String pluginClass = getPropertyPluginSummarize();
		if (Utils.isEmpty(
				pluginClass)) {
			throw new RuntimeException("No està configurada la classe per al plugin de Summarize");
		}
		try {
			Class<?> clazz = Class.forName(
					pluginClass);
			plugin = (SummarizePlugin) clazz.getDeclaredConstructor(
					String.class,
					Properties.class).newInstance(
							"es.caib.ripea.",
							configHelper.getGroupPropertiesEntitatOrGeneral(
									IntegracioHelper.INTCODI_SUMMARIZE,
									entitatCodi));
			summarizePlugins.put(
					entitatCodi,
					plugin);
			return plugin;
		} catch (Exception ex) {
			throw new SistemaExternException(IntegracioHelper.INTCODI_SUMMARIZE,
					"Error al crear la instància del plugin de servidor de IA.", ex);
		}
	}

	private final static Map<String, Boolean> propertiesLoaded = new HashMap<>();

	private synchronized void loadPluginProperties(String codeProperties) {
		if (!propertiesLoaded.containsKey(codeProperties) || !propertiesLoaded.get(codeProperties)) {
			propertiesLoaded.put(codeProperties, true);
			Properties pluginProps = configHelper.getPropertiesByGroup(codeProperties);
			for (Map.Entry<Object, Object> entry : pluginProps.entrySet()) {
				String value = entry.getValue() == null ? "" : (String) entry.getValue();
				PropertiesHelper.getProperties().setProperty(
						(String) entry.getKey(),
						value);
			}
		}
	}

	/**
	 * Esborra les properties del grup indicat per paràmetre de la memòria.
	 *
	 * @param codeProperties
	 *            Codi del grup de propietats que vols esborrar de memòria.
	 */
	public void reloadProperties(String codeProperties) {
		if (propertiesLoaded.containsKey(codeProperties))
			propertiesLoaded.put(codeProperties, false);
	}

	public void resetPlugins() {
		resetPlugins("xx");
	}

	public void resetPlugins(String pluginCode) {
		if ("ax".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			arxiuPlugins = new HashMap<>();
		}
		if ("di".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			unitatsOrganitzativesPlugins = new HashMap<>();
		}
		if ("no".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			notificacioPlugins = new HashMap<>();
		}
		if ("cd".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			conversioPlugins = new HashMap<>();
		}
		if ("us".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			dadesUsuariPlugin = null;
		}
		if ("pi".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			dadesExternesPinbalPlugins = new HashMap<>();
		}
		if ("de".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			dadesExternesPlugins = new HashMap<>();
		}
		if ("ro".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			procedimentPlugins = new HashMap<>();
		}
		if ("dg".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			digitalitzacioPlugins = new HashMap<>();
		}
		if ("pf".equals(pluginCode) || "pfCall".equals(pluginCode) || "xx".equals(pluginCode)) {
			portafirmesPlugins = new HashMap<>();
		}
		if ("vf".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			validaSignaturaPlugins = new HashMap<>();
		}
		if ("gd".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			gestioDocumentalPlugins = new HashMap<>();
		}
		if ("fs".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			firmaServidorPlugins = new HashMap<>();
		}
		if ("si".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			firmaSimpleWebPlugins = new HashMap<>();
		}
		if ("vi".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			viaFirmaPlugins = new HashMap<>();
		}
		if ("csv".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			conCSVPlugins = new HashMap<>();
		}
		if ("dis".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			distribucioPlugins = new HashMap<>();
		}
		if ("su".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			summarizePlugins = new HashMap<>();
		}
		if ("su".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			comandaPlugins = new HashMap<>();
		}
		if ("fag".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			validaSignaturaAgilPlugins = new HashMap<>();
		}
		if ("reg".equals(
				pluginCode)
				|| "xx".equals(
						pluginCode)) {
			registrePlugins = new HashMap<>();
		}
	}

	private String getPropertyPluginDadesUsuari() {
		return configHelper.getConfig(PropertyConfig.USUARIS_PLUGIN_CLASS);
	}

	private String getPropertyPluginUnitatsOrganitzatives() {
		return configHelper.getConfig(PropertyConfig.DIR3_PLUGIN_CLASS);
	}

	private String getPropertyPluginArxiu() {
		return configHelper.getConfig(PropertyConfig.ARXIU_PLUGIN_CLASS);
	}

	private String getPropertyPluginPortafirmes() {
		return configHelper.getConfig(PropertyConfig.PORTAFIB_PLUGIN_CLASS);
	}

	private String getPropertyPluginDigitalitzacio() {
		return configHelper.getConfig(PropertyConfig.DIGITALITZACIO_PLUGIN_CLASS);
	}

	private String getPropertyPluginConversio() {
		return configHelper.getConfig(PropertyConfig.CONVERSIO_PLUGIN_CLASS);
	}

	private String getPropertyPluginDadesExternes() {
		return configHelper.getConfig(PropertyConfig.DADESEXT_PLUGIN_DIR3_CLASS);
	}

	private String getPropertyPluginComanda() {
		return configHelper.getConfig(PropertyConfig.COMANDA_PLUGIN_CLASS);
	}

	private String getPropertyPluginDadesExternesPinbal() {
		return configHelper.getConfig(PropertyConfig.DADESEXT_PLUGIN_PINBAL_CLASS);
	}

	private String getPropertyPluginProcediment() {
		return configHelper.getConfig(PropertyConfig.ROLSAC_PLUGIN_CLASS);
	}

	private String getPropertyPluginRegistre() {
		return configHelper.getConfig(PropertyConfig.REGISTRE_PLUGIN_CLASS);
	}

	private String getPropertyPluginValidaSignatura() {
		return configHelper.getConfig(PropertyConfig.VALIDA_FIRMA_PLUGIN_CLASS);
	}

	private String getPropertyPluginNotificacio() {
		return configHelper.getConfig(PropertyConfig.NOTIB_PLUGIN_CLASS);
	}

	private String getPropertyPluginGestioDocumental() {
		return configHelper.getConfig(PropertyConfig.GESDOC_PLUGIN_FILESYSTEM_CLASS);
	}

	private String getPropertyPluginFirmaServidor() {
		return configHelper.getConfig(PropertyConfig.FIRMA_SERV_PLUGIN_CLASS);
	}

	private String getPropertyPluginFirmaWeb() {
		return configHelper.getConfig(PropertyConfig.PORTAFIB_PLUGIN_FIRMAWEB_CLASS);
	}

	private String getPropertyPluginSummarize() {
		return configHelper.getConfig(PropertyConfig.SUMMARIZE_PLUGIN_CLASS);
	}

	private String getPropertyPluginViaFirma() {
		return configHelper.getConfig(PropertyConfig.VIAFIRMA_PLUGIN_CLASS);
	}

	private String getPropertyPluginDistribucioClass() {
		return configHelper.getConfig(PropertyConfig.DISTRIBUCIO_PLUGIN_CLASS);
	}

	public boolean getPropertyArxiuMetadadesAddicionalsActiu() {
		return configHelper.getAsBoolean(PropertyConfig.ARXIU_PLUGIN_METADADES_ADICIONALS);
	}

	public boolean getPropertyArxiuFirmaDetallsActiu() {
		return configHelper.getAsBoolean(PropertyConfig.ARXIU_PLUGIN_FIRMA_DETALLS);
	}

	public boolean getPropertyArxiuCercaExpedientActiu() {
		return configHelper.getAsBoolean(PropertyConfig.ARXIU_CERCA_EXPEDIENT_ACTIU);
	}

	private Integer getPropertyNotificacioRetardNumDies() {
		return configHelper.getAsInt(PropertyConfig.NOTIB_PLUGIN_RETARD);
	}

	private Integer getPropertyNotificacioCaducitatNumDies() {
		return configHelper.getAsInt(PropertyConfig.NOTIB_PLUGIN_CADUCA);
	}

	private String getPropertyNotificacioForsarEntitat() {
		return configHelper.getConfig(PropertyConfig.NOTIB_PLUGIN_ENTITAT);
	}

	private boolean getPropertyNotificacioComprovarCie() {
		return configHelper.getAsBoolean(PropertyConfig.NOTIB_ENTREGA_POSTAL_COMPROVAR_CIE);
	}

	private boolean getPropertyGuardarCertificacioExpedient() {
		return configHelper.getAsBoolean(PropertyConfig.GUARDAR_CERTIFICACIO_EXPEDIENT);
	}

	private boolean getPropertyViaFirmaDispositius() {
		return configHelper.getAsBoolean(PropertyConfig.VIAFIRMA_PLUGIN_DISPOSITIUS_ENABLED);
	}

	public boolean getPropertyPropagarConversioDefinitiuActiu() {
		return configHelper.getAsBoolean(PropertyConfig.CONVERSIO_DEFINITIU_PROPAGAR_ARXIU);
	}

	private boolean isComprovacioNomsDesactivada() {
		return configHelper.getAsBoolean(PropertyConfig.DESACTIVAR_COMPROVACIO_NOMS_DUPLICATS);
	}

	private String getPropertyPluginRegistreExpedientSerieDocumental() {
		return configHelper.getConfig(PropertyConfig.REGISTRE_EXPEDIENT_SERIE_DOCUMENTAL);
	}

	public boolean isCarpetaLogica() {
		return configHelper.getAsBoolean(PropertyConfig.CARPETES_LOGIQUES_ACTIVES);
	}

	public boolean isPropagarNumeroExpedientActiu() {
		return configHelper.getAsBoolean(PropertyConfig.PROPAGAR_NUMERO_EXPEDIENT);
	}

	public boolean isModificacioCustodiatsActiva() {
		return configHelper.getAsBoolean(PropertyConfig.MODIFICAR_DOCUMENTS_CUSTODIATS);
	}

	private boolean isObtenirDataFirmaFromAtributDocument() {
		return configHelper.getAsBoolean(PropertyConfig.OBTENIR_DATA_FIRMA_FROM_ATRIBUT_DOC);
	}

	private boolean isValidacioFirmaAgilActiva() {
		return configHelper.getAsBoolean(PropertyConfig.VALIDA_FIRMA_AGIL_ACTIVA);
	}

	private String getPropertyPluginValidaSignaturaAgil() {
		return configHelper.getConfig(PropertyConfig.VALIDA_FIRMA_AGIL_PLUGIN_CLASS);
	}

	public void setArxiuPlugin(
			String entitatCodi,
			IArxiuPluginWrapper arxiuPlugin) {
		arxiuPlugins.put(
				entitatCodi,
				arxiuPlugin);
	}

	public void setUnitatsOrganitzativesPlugin(
			String entitatCodi,
			UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin) {
		unitatsOrganitzativesPlugins.put(
				entitatCodi,
				unitatsOrganitzativesPlugin);
	}

	public void setPortafirmesPlugin(
			String entitatCodi,
			PortafirmesPlugin portafirmesPlugin) {
		portafirmesPlugins.put(
				entitatCodi,
				portafirmesPlugin);
	}

	public void setDadesUsuariPlugin(
			DadesUsuariPlugin dadesUsuariPlugin) {
		this.dadesUsuariPlugin = dadesUsuariPlugin;
	}

	/**
	 * F U N C I O N S   D E   D I A G N O S T I C
	 * Cridades a les funcions mes lleugeres de cada integració.
	 */

	public GenericDto integracioDiagnostic(String codi, DiagnosticFiltreDto filtre) {
		if (codi!=null) {
			if (codi.equals(IntegracioHelper.INTCODI_PFIRMA)) {
				Exception resultatDiagnostic = portafirmesDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.pf.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.pf.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_FIRMASIMPLE)) {
				Exception resultatDiagnostic = firmaSimpleDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.fs.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.fs.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_FIRMASERV)) {
				Exception resultatDiagnostic = firmaServidorDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.fserv.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.fserv.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_CALLBACK)) {
				Exception resultatDiagnostic = portafirmesCallBackDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.cb.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.cb.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_ARXIU)) {
				Exception resultatDiagnostic = arxiuDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.ax.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.ax.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_GESDOC)) {
				Exception resultatDiagnostic = gestorDocumentalDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.gd.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.gd.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_PINBAL)) {
				Exception resultatDiagnostic = pinbalHelper.pinbalDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.pin.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.pin.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_USUARIS)) {
				Exception resultatDiagnostic = dadesUsuariDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.us.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.us.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_CONVERT)) {
				Exception resultatDiagnostic = conversioDocumentsDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.conv.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.conv.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_UNITATS)) {
				Exception resultatDiagnostic = unitatsOrganitzativesDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.uo.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.uo.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_DADESEXT)) {
				Exception resultatDiagnostic = dadesExternesDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.de.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.de.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_DISTRIBUCIO)) {
				Exception resultatDiagnostic = distribucioDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.dist.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.dist.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_NOTIFICACIO)) {
				Exception resultatDiagnostic = notibDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.notib.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.notib.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_VIAFIRMA)) {
				Exception resultatDiagnostic = viaFirmaDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.via.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.via.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_DIGITALITZACIO)) {
				Exception resultatDiagnostic = digitalitzacioDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.digi.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.digi.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_VALIDASIG)) {
				Exception resultatDiagnostic = validaFirmaDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.vf.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.vf.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else if (codi.equals(IntegracioHelper.INTCODI_PROCEDIMENT)) {
				Exception resultatDiagnostic = gesConDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.gc.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.gc.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			}  else if (codi.equals(IntegracioHelper.INTCODI_FIRMAAGIL)) {
				Exception resultatDiagnostic = validaFirmaAgilDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.fa.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.fa.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			}  else if (codi.equals(IntegracioHelper.INTCODI_CONCSV)) {
				Exception resultatDiagnostic = concsvIntegracioDiagnostic(filtre);
				if (resultatDiagnostic==null) {
					return new GenericDto("integracio.diag.cv.ok", "fa fa-check verd", new Object[] {codi});
				} else {
					return new GenericDto("integracio.diag.cv.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			}  else if (codi.equals(IntegracioHelper.INTCODI_COMANDA)) {
				try {
					EstatSalutEnum resultatDiagnostic = comandaIntegracioDiagnostic(filtre);
					if (EstatSalutEnum.UP.equals(resultatDiagnostic)) {
						return new GenericDto("integracio.diag.cm.response", "fa fa-check verd", new Object[] {resultatDiagnostic.toString()});
					} else {
						return new GenericDto("integracio.diag.cm.response", "fa fa-question-circle taronja", new Object[] {resultatDiagnostic.toString()});
					}
				} catch (Exception resultatDiagnostic) {
					return new GenericDto("integracio.diag.cm.ko", "fa fa-times vermell", new Object[] {resultatDiagnostic.getMessage()}, resultatDiagnostic);
				}
			} else {
				return new GenericDto("integracio.diag.no", "fa fa-question-circle taronja", new Object[] {codi});
			}
		} else {
			return new GenericDto("integracio.diag.nf", "fa fa-question-circle taronja", new Object[] {codi});
		}
	}

	public Exception portafirmesDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			//portafirmesPlugin.findDocumentTipus();
			portafirmesPlugin.recuperarCarrecs();
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception portafirmesCallBackDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			PortafirmesPlugin portafirmesPlugin = getPortafirmesPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			String documentPortafirmesId = documentPortafirmesRepository.findLastEnviamentPortafirmes();
			portafirmesPlugin.download(documentPortafirmesId);
			return null;
		} catch (Exception ex) {
			if (ex.getCause().getMessage()!=null && ex.getCause().getMessage().contains("no és el propietari de la petició de firma")) {
				return null;
			} else return ex;
		}
	}

	public Exception firmaSimpleDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			FirmaWebPlugin firmaWebPlugin = getFirmaSimpleWebPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			firmaWebPlugin.firmaSimpleWebEnd("prova");
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception firmaServidorDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			FirmaServidorPlugin firmaServidorPlugin = getFirmaServidorPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			List<String> extensions = new ArrayList<String>();
			extensions.add("application/pdf");
			DocumentEntity doc = documentHelper.findLastDocumentPujatArxiuByExtensio(extensions);
			if (doc!=null) {
				FitxerDto fitxerAmbContingut = documentHelper.getFitxerAssociat(doc, null);
				firmaServidorPlugin.firmar("prova.pdf", "test salut integracio RIPEA", fitxerAmbContingut.getContingut(), "ca", "application/pdf");
				return null;
			} else {
				return new Exception("No hi ha cap fitxer PDF al sistema per provar.");
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception arxiuDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DocumentEntity doc = documentHelper.findLastDocumentPujatArxiuByExtensio(null);
			if (doc!=null) {
				String uuid = doc.getArxiuUuid();
				getArxiuPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi()).getPlugin().documentDetalls(uuid, null, false);
				return null;
			} else {
				return new Exception("No hi ha cap fitxer pujat a l'arxiu per poder consultar.");
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception gestorDocumentalDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			GestioDocumentalPlugin gestioDocumentalPlugin = getGestioDocumentalPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			String id = gestioDocumentalPlugin.create("DIAGNOSTIC", llegirResourceCore("/samples/blank.pdf"));
			gestioDocumentalPlugin.delete(id, "DIAGNOSTIC");
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception dadesUsuariDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DadesUsuariPlugin dadesUsuariPlugin = getDadesUsuariPlugin();
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			dadesUsuariPlugin.findAmbCodi(auth.getName().toLowerCase());
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception notibDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			NotificacioPlugin notificacioPlugin = getNotificacioPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			notificacioPlugin.consultarNotificacio("1234");
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception viaFirmaDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			ViaFirmaPlugin viaFirmaPlugin = getViaFirmaPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			viaFirmaPlugin.getDeviceUser(
					configHelper.getConfig(PropertyConfig.VIAFIRMA_PLUGIN_CALLBACK_USR),
					configHelper.getConfig(PropertyConfig.VIAFIRMA_PLUGIN_CALLBACK_PAS));
//			ViaFirmaDocument resultat = viaFirmaPlugin.downloadDocument("user", "pass", "prova");
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception digitalitzacioDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DigitalitzacioPlugin digitalitzacioPlugin = getDigitalitzacioPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			String idioma = aplicacioService.getUsuariActual().getIdioma();
			List<DigitalitzacioPerfil> resultat = digitalitzacioPlugin.recuperarPerfilsDisponibles(idioma);
			if (resultat==null || resultat.size()==0) {
				return new Exception("No s'ha pogut recuperar cap perfil de firma disponible per el idioma "+idioma);
			} else {
				return null;
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception validaFirmaDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			IValidateSignaturePluginWrapper validaSignaturaPlugin = getValidaSignaturaPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			validaSignaturaPlugin.getPlugin().getSupportedSignatureRequestedInformation();
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception gesConDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			ProcedimentPlugin procedimentPlugin = getProcedimentPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			procedimentPlugin.getUnitatAdministrativa("0000");
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception conversioDocumentsDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DocumentEntity doc = documentRepository.findLastConvertible();
			if (doc!=null) {
	        	FitxerDto fitxerNoPdf = documentHelper.getFitxerAssociat(doc, null);
	    			ConversioArxiu convertit = getConversioPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi()).convertirPdfIEstamparUrl(
	    					new ConversioArxiu(fitxerNoPdf.getNom(), fitxerNoPdf.getContingut()), null);
				if (convertit!=null && convertit.getArxiuContingut()!=null && convertit.getArxiuContingut().length>0) {
					return null;
				} else {
					return new Exception("El document convertit no té contingut o no es PDF com s'esperava.");
				}
			} else {
				return new Exception("No hi ha cap fitxer ODT o DOC pujat a l'arxiu per poder convertir.");
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception unitatsOrganitzativesDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			EntitatEntity entitat = entitatRepository.findByCodi(filtre.getEntitatCodi());
			String codiDir3 = entitat != null && Utils.hasValue(entitat.getUnitatArrel()) ? entitat.getUnitatArrel() : filtre.getOrganCodi();
			if (!Utils.hasValue(codiDir3)) {
				return new Exception("L'entitat no té definida la unitat arrel DIR3.");
			}
			UnitatsOrganitzativesPlugin unitatsOrganitzativesPlugin = getUnitatsOrganitzativesPlugin(filtre.getEntitatCodi());
			// Consulta d'una única unitat (la més lleugera del plugin). S'utilitza la sobrecàrrega amb dates
			// a null perquè no comprova la vigència de la unitat i retorna null en lloc de llançar excepció.
			if (unitatsOrganitzativesPlugin.findAmbCodi(codiDir3, null, null) == null) {
				return new Exception("La consulta no ha retornat cap unitat organitzativa (codi=" + codiDir3 + ").");
			}
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception dadesExternesDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DadesExternesPlugin dadesExternesPlugin = getDadesExternesPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			List<Provincia> provincies = dadesExternesPlugin.provinciaFindAll();
			if (provincies!=null && provincies.size()>0) {
				return null;
			} else {
				return new Exception("La consulta no ha retornat cap provincia.");
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception distribucioDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			DistribucioPlugin dP = getDistribucioPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());

			Pageable pageable = PageRequest.of(0, 1);
			List<ExpedientPeticioEntity> epe = expedientPeticioRepository.findLastAnotacioRebuda(pageable).getContent();

			if (epe!=null && epe.size()>0) {
				AnotacioRegistreId ar = new AnotacioRegistreId();
				ar.setClauAcces(epe.get(0).getClauAcces());
				ar.setIndetificador(epe.get(0).getIdentificador());

				AnotacioRegistreEntrada resultat = dP.consulta(ar);

				if (resultat!=null && resultat.getIdentificador()!=null) {
					return null;
				} else {
					return new Exception("La consulta no ha retornat cap anotació.");
				}
			} else {
				return new Exception("No hi ha dades de cap anotació per consultar.");
			}
		} catch (Exception ex) {
			return ex;
		}
	}

	public Exception validaFirmaAgilDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			ValidacioSignaturaPlugin validaSignaturaPlugin = getValidaSignaturaAgilPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			validaSignaturaPlugin.validaSignatura(llegirBytesResourceCore("/samples/blank.pdf"));
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	public EstatSalutEnum comandaIntegracioDiagnostic(DiagnosticFiltreDto filtre) throws Exception {
			ComandaCaibPlugin comandaCaibPlugin = getComandaPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			return comandaCaibPlugin.getSalutComanda();
	}

	public Exception concsvIntegracioDiagnostic(DiagnosticFiltreDto filtre) {
		try {
			IArxiuPluginWrapper iArxiuPluginWrapper = getConcsvPlugin(filtre.getEntitatCodi(), filtre.getOrganCodi());
			DocumentEntity doc = documentRepository.findLastWithCsv();
			iArxiuPluginWrapper.getPlugin().documentImprimible(doc.getArxiuUuid());
			return null;
		} catch (Exception ex) {
			return ex;
		}
	}

	//Els fitxers han de estar a la ruta src/main/resources/es/caib/ripea/core
	private InputStream llegirResourceCore(String finalPath) {
		ClassLoader classLoader = PluginHelper.class.getClassLoader();
		return classLoader.getResourceAsStream("es/caib/ripea/core"+finalPath);
	}

	private byte[] llegirBytesResourceCore(String finalPath) {
		InputStream inputStream = null;
		ByteArrayOutputStream bos = null;
		try {
			ClassLoader classLoader = PluginHelper.class.getClassLoader();
			inputStream = classLoader.getResourceAsStream("es/caib/ripea/core"+finalPath);
			bos = new ByteArrayOutputStream();
			byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            return buffer;
		} catch (Exception ex) {
			return null;
		} finally {
			if (bos!=null) { try {bos.close();} catch (Exception ex) {} }
			if (inputStream!=null) { try {inputStream.close();} catch (Exception ex) {} }
		}
	}

	private static final Logger logger = LoggerFactory.getLogger(PluginHelper.class);
}
