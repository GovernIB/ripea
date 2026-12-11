/**
 * 
 */
package es.caib.ripea.persistence.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
import javax.persistence.Version;

import javax.persistence.ForeignKey;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.dto.EntregaPostalTipusEnum;
import es.caib.ripea.service.intf.dto.EntregaPostalViaTipusEnum;
import es.caib.ripea.service.intf.dto.InteressatAdministracioDto;
import es.caib.ripea.service.intf.dto.InteressatDocumentTipusEnumDto;
import es.caib.ripea.service.intf.dto.InteressatDto;
import es.caib.ripea.service.intf.dto.InteressatIdiomaEnumDto;
import es.caib.ripea.service.intf.dto.InteressatPersonaFisicaDto;
import es.caib.ripea.service.intf.dto.InteressatPersonaJuridicaDto;
import es.caib.ripea.service.intf.dto.InteressatTipusEnumDto;
import lombok.Getter;

/**
 * Classe del model de dades que representa un interessat.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
@Getter
@Entity
@Table(name = BaseConfig.DB_PREFIX + "interessat",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = {
						"expedient_id",
						"document_num"})})
@Inheritance(strategy=InheritanceType.SINGLE_TABLE)
@EntityListeners(AuditingEntityListener.class)
public abstract class InteressatEntity extends RipeaAuditable<Long> {

//	CAMP					TIPUS INTERESSAT	DESCRIPCIÓ
//	------------------------------------------------------------------------------------------------------------------------------------
//	tipus: 					COMÚ				tipus d’interessat (persona física, persona jurídica o administració pública)
//	documentTipus: 			COMÚ				tipus de document d’identitat.
//	documentNum: 			COMÚ				número del document d’identitat.
//	nom: 					FÍSICA				nom de l’interessat.
//	llinatge1: 				FÍSICA				primer llinatge de l’interessat.
//	llinatge2: 				FÍSICA				segon llinatge de l’interessat.
//	raoSocial: 				JURÍDICA			nom de l’empresa en cas de persona jurídica.
//	organCodi: 				ADMINISTRACIÓ		codi DIR3 de l’òrgan en cas de que l’interessat sigui del tipus administració pública.
//	país: 					COMÚ				país de l’interessat.
//	provincia: 				COMÚ				província de l’interessat.
//	municipi: 				COMÚ				municipi de l’interessat.
//	adresa: 				COMÚ				adreça de l’interessat.
//	codiPostal: 			COMÚ				codi postal de l’interessat.
//	email: 					COMÚ				adreça electonica de contacte.
//	telefon: 				COMÚ				telèfon de l’interessat
//	observacions: 			COMÚ				observacions de l’interessat.
//	notificacioIdioma: 		COMÚ				per emmagatzemar l’idioma desitjat per a les notificacions.
//	NotificacioAutoritzat: 	COMÚ				per indicar si l’interessat ha autoritzat la recepció de notificacions en format electrònic.

	@Column(name = "document_tipus", length = 40)
	@Enumerated(EnumType.STRING)
	protected InteressatDocumentTipusEnumDto documentTipus;
	@Column(name = "document_num", length = 36)
	protected String documentNum;
	@Column(name = "pais", length = 4)
	protected String pais;
	@Column(name = "provincia", length = 2)
	protected String provincia;
	@Column(name = "municipi", length = 5)
	protected String municipi;
	@Column(name = "codi_postal", length = 5)
	protected String codiPostal;
	// ADRESSA NORMALITZADA //
	@Column(name = "ADRESSA_TIPUS", length = 50)
	@Enumerated(EnumType.STRING)
	protected EntregaPostalTipusEnum adressaTipus;
	@Column(name = "ADRESSA_TIPUS_VIA", length = 15)
	@Enumerated(EnumType.STRING)
	protected EntregaPostalViaTipusEnum adressaTipusVia;	
	@Column(name = "ADRESA", length = 250)
	protected String adresa;
	@Column(name = "ADRESSA_NUM_CASA", length = 5)
	protected String adressaNumCasa;
	@Column(name = "ADRESSA_QUAL", length = 3)
	protected String adresaQualificador;
	@Column(name = "ADRESSA_PUNT_KM", length = 10)
	protected String adresaPuntKm;
	@Column(name = "ADRESSA_AP_CORREUS", length = 10)
	protected String adresaApartatCorreus;
	@Column(name = "ADRESSA_PORTAL", length = 50)
	protected String adresaPortal;
	@Column(name = "ADRESSA_ESCALA", length = 50)
	protected String adresaEscala;
	@Column(name = "ADRESSA_PLANTA", length = 50)
	protected String adresaPlanta;
	@Column(name = "ADRESSA_PORTA", length = 50)
	protected String adresaPorta;
	@Column(name = "ADRESSA_BLOC", length = 50)
	protected String adresaBloc;
	@Column(name = "ADRESSA_COMPLEMENT", length = 250)
	protected String adresaComplement;
	@Column(name = "ADRESSA_POBLACIO", length = 255)
	protected String adresaPoblacio;
	// FI ADRESSA NORMALITZADA //
	@Column(name = "email", length = 160)
	protected String email;
	@Column(name = "telefon", length = 20)
	protected String telefon;
	@Column(name = "observacions", length = 160)
	protected String observacions;
	@Column(name = "not_idioma", length = 2)
	@Enumerated(EnumType.STRING)
	protected InteressatIdiomaEnumDto preferenciaIdioma;
	@Column(name = "not_autoritzat")
	protected boolean notificacioAutoritzat;
	@Column(name = "es_representant")
	protected boolean esRepresentant;
	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(
			name = "expedient_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "expedient_interessat_fk"))
	protected ExpedientEntity expedient;
	@ManyToOne(optional = true, fetch = FetchType.LAZY)
	@JoinColumn(
			name = "representant_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "represent_interessat_fk"))
	protected InteressatEntity representant;
	@Transient
	private Long representantId;
	@Transient
	private Long representantIdentificador;
	
//	@OneToMany(
//			mappedBy = "representant_id",
//			fetch = FetchType.LAZY)
//	private List<InteressatEntity> representats = new ArrayList<InteressatEntity>();
	
	@Version
	private long version = 0;
	
	@Column(name = "entrega_deh")
	protected Boolean entregaDeh;

	@Column(name = "entrega_deh_obligat")
	protected Boolean entregaDehObligat;
	
	@Column(name = "incapacitat")
	protected Boolean incapacitat;
	
	@Column(name = "arxiu_propagat")
	protected boolean arxiuPropagat;
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "arxiu_intent_data")
	protected Date arxiuIntentData;
	@Column(name = "arxiu_reintents")
	protected int arxiuReintents;

	@OneToMany(mappedBy = "interessat", fetch = FetchType.LAZY, orphanRemoval = true)
	private Set<DocumentEnviamentInteressatEntity> documentEnviamentInteressats = new HashSet<DocumentEnviamentInteressatEntity>();

	@Transient private String paisNom;
	@Transient private String provinciaNom;
	@Transient private String municipiNom;
	
    @ManyToMany(mappedBy = "interessats", fetch = FetchType.LAZY)
    protected List<InteressatGrupEntity> grups = new ArrayList<>();

	public Long getRepresentantId() {
		Long representantId = null;
		if (representant != null) {
			representantId = representant.getId();
		}
		return representantId;
	}
	public String getRepresentantIdentificador() {
		String representantIdentificador = "";
		if (representant != null) {
			representantIdentificador = representant.getIdentificador();
		}
		return representantIdentificador;
	}

	public void updateEntregaDeh(Boolean entregaDeh) {
		this.entregaDeh = entregaDeh;
	}

	public void updateEntregaDehObligat(Boolean entregaDehObligat) {
		this.entregaDehObligat = entregaDehObligat;
	}

	public void updateEsRepresentant(boolean esRepresentant) {
		this.esRepresentant = esRepresentant;
	}
	public void updateRepresentant(InteressatEntity representant) {
		this.representant = representant;
	}
	public void setPaisNom(String paisNom) {
		this.paisNom = paisNom;
	}
	public void setProvinciaNom(String provinciaNom) {
		this.provinciaNom = provinciaNom;
	}
	public void setMunicipiNom(String municipiNom) {
		this.municipiNom = municipiNom;
	}
	
	public Boolean getIncapacitat() {
		return incapacitat != null ? incapacitat : false;
	}
	
	public void addGrup(InteressatGrupEntity grup) {
	    this.grups.add(grup);
	    grup.getInteressats().add(this);
	}

	public void removeGrup(InteressatGrupEntity grup) {
	    this.grups.remove(grup);
	    grup.getInteressats().remove(this);
	}
	
	public abstract String getIdentificador();
	public abstract String getNomComplet();

	public String getNom() {
		if (this instanceof InteressatAdministracioEntity) {
			return ((InteressatAdministracioEntity) this).getOrganNom();
		} else if (this instanceof InteressatPersonaFisicaEntity) {
			InteressatPersonaFisicaEntity fis = (InteressatPersonaFisicaEntity) this;
			return fis.getNom() + " " + fis.getLlinatge1() + " " + fis.getLlinatge2();
		} else if (this instanceof InteressatPersonaJuridicaEntity) {
			return ((InteressatPersonaJuridicaEntity) this).getRaoSocial();
		}
		return null;
	}

	/**
	 * Registra un intent de guardar l'interessat a l'Arxiu.
	 *
	 * arxiuReintents compta els intents fallits des del darrer èxit (és el que limita el procés en segon pla amb
	 * el màxim de reintents). Si es guarda bé, es reinicia a 0: abans es sumaven també els èxits i un interessat
	 * modificat diverses vegades arribava al màxim sense haver fallat mai, i un error posterior ja no es reintentava.
	 *
	 * Només s'ha de cridar amb arxiuPropagat = true quan l'Arxiu ha respost correctament.
	 */
	public void updateArxiuIntent(boolean arxiuPropagat) {
		this.arxiuPropagat = arxiuPropagat;
		this.arxiuReintents = arxiuPropagat ? 0 : this.arxiuReintents + 1;
		this.arxiuIntentData = new Date();
	}

	public void update(InteressatDto dto) {
		this.documentTipus = dto.getDocumentTipus();
		this.documentNum = dto.getDocumentNum();
		this.pais = dto.getPais();
		this.provincia =  dto.getProvincia();
		this.municipi =  dto.getMunicipi();
		this.adresa =  dto.getAdresa();
		this.codiPostal =  dto.getCodiPostal();
		this.email =  dto.getEmail();
		this.telefon =  dto.getTelefon();
		this.observacions =  dto.getObservacions();
		this.preferenciaIdioma =  dto.getPreferenciaIdioma();
		this.entregaDeh = dto.getEntregaDeh();
		this.entregaDehObligat = dto.getEntregaDehObligat();
		this.incapacitat = dto.getIncapacitat();
	}
	
	public void merge(InteressatDto dto) {
		if (dto.getDocumentTipus()!=null) { this.documentTipus = dto.getDocumentTipus(); }
		if (dto.getDocumentNum()!=null) { this.documentNum = dto.getDocumentNum(); }
		if (dto.getPais()!=null) { this.pais = dto.getPais(); }
		if (dto.getProvincia()!=null) { this.provincia =  dto.getProvincia(); }
		if (dto.getMunicipi()!=null) { this.municipi =  dto.getMunicipi(); }
		if (dto.getAdresa()!=null) { this.adresa =  dto.getAdresa(); }
		if (dto.getAdressaTipus()!=null) { this.updateAdressaNormalitzada(dto); }
		if (dto.getCodiPostal()!=null) { this.codiPostal =  dto.getCodiPostal(); }
		if (dto.getEmail()!=null) { this.email =  dto.getEmail(); }
		if (dto.getTelefon()!=null) { this.telefon =  dto.getTelefon(); }
		if (dto.getObservacions()!=null) { this.observacions =  dto.getObservacions(); }
		if (dto.getPreferenciaIdioma()!=null) { this.preferenciaIdioma =  dto.getPreferenciaIdioma(); }
		if (dto.getEntregaDeh()!=null) { this.entregaDeh = dto.getEntregaDeh(); }
		if (dto.getEntregaDehObligat()!=null) { this.entregaDehObligat = dto.getEntregaDehObligat(); }
		if (dto.getIncapacitat()!=null) { this.incapacitat = dto.getIncapacitat(); }
	}
	
	public boolean isNotificableTelematicament() {
		if (this.getRepresentant()==null) {
			if (this.getDocumentTipus()!=null && InteressatDocumentTipusEnumDto.isNotificableTelematic(this.getDocumentTipus())) {
				return true;
			}
		} else {
			if (this.getRepresentant().getDocumentTipus()!=null && InteressatDocumentTipusEnumDto.isNotificableTelematic(this.getRepresentant().getDocumentTipus())) {
				return true;
			}
		}
		return false;
	}

	public static Builder getBuilder(
			InteressatDto dto,
			ExpedientEntity expedient,
			InteressatEntity representant) {
		if (dto.isPersonaFisica()) {
			return InteressatPersonaFisicaEntity.getBuilder((InteressatPersonaFisicaDto)dto, expedient, representant);
		} else if (dto.isPersonaJuridica()) {
			return InteressatPersonaJuridicaEntity.getBuilder((InteressatPersonaJuridicaDto)dto, expedient, representant);
		} else if (dto.isAdministracio()) {
			return InteressatAdministracioEntity.getBuilder((InteressatAdministracioDto)dto, expedient, representant);
		}
		return null;
	}

	public void updateAdressaNormalitzada(InteressatDto interessat) {
        if  (interessat.getAdressaTipus()==null || EntregaPostalTipusEnum.SENSE_NORMALITZAR.equals(interessat.getAdressaTipus())) {
        	this.adressaTipus		= EntregaPostalTipusEnum.SENSE_NORMALITZAR;
        	this.adressaTipusVia 	= null;
        	this.adressaNumCasa 	= null;
        	this.adresaQualificador = null;
        	this.adresaPuntKm 		= null;
        	this.adresaApartatCorreus = null;
        	this.adresaPortal 		= null;
        	this.adresaEscala 		= null;
        	this.adresaPlanta 		= null;
        	this.adresaPorta 		= null;
        	this.adresaBloc 		= null;
        	this.adresaComplement 	= null;
        	this.adresaPoblacio 	= null;
        } else {
        	this.adressaTipus		= interessat.getAdressaTipus();
        	this.adressaTipusVia 	= interessat.getAdressaTipusVia();
        	this.adressaNumCasa 	= interessat.getAdressaNumCasa();
        	this.adresaQualificador = interessat.getAdresaQualificador();
        	this.adresaPuntKm 		= interessat.getAdresaPuntKm();
        	this.adresaApartatCorreus = interessat.getAdresaApartatCorreus();
        	this.adresaPortal 		= interessat.getAdresaPortal();
        	this.adresaEscala 		= interessat.getAdresaEscala();
        	this.adresaPlanta 		= interessat.getAdresaPlanta();
        	this.adresaPorta 		= interessat.getAdresaPorta();
        	this.adresaBloc 		= interessat.getAdresaBloc();
        	this.adresaComplement 	= interessat.getAdresaComplement();
        	this.adresaPoblacio 	= interessat.getAdresaPoblacio();
        }
	}
	
	public void updateExpedient(ExpedientEntity expedient) {
		this.expedient = expedient;
	}
	
	public abstract InteressatTipusEnumDto getTipus();

	public void setRepresentant(InteressatEntity representant) {
		this.representant = representant;
	}

	public abstract static class Builder {
		public abstract InteressatEntity build();
	}

	private static final long serialVersionUID = -2299453443943600172L;

}