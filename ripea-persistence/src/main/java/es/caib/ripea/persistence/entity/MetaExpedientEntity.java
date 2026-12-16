package es.caib.ripea.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.apache.commons.lang3.StringUtils;
import javax.persistence.ForeignKey;
import org.hibernate.annotations.BatchSize;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.dto.CrearReglaDistribucioEstatEnumDto;
import es.caib.ripea.service.intf.dto.CrearReglaResponseDto;
import es.caib.ripea.service.intf.dto.MetaExpedientRevisioEstatEnumDto;
import es.caib.ripea.service.intf.dto.MetaNodeTipusEnum;
import es.caib.ripea.service.intf.dto.TipusClassificacioEnumDto;
import es.caib.ripea.service.intf.dto.TipusProcedimentServeiEnum;
import lombok.Getter;

/**
 * Classe del model de dades que representa un meta-expedient.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
@Entity
@Table(name = BaseConfig.DB_PREFIX + "metaexpedient", uniqueConstraints = {
        @UniqueConstraint(name = BaseConfig.DB_PREFIX + "metaexp_entitat_codi_uk", columnNames = { "entitat_id", "codi" }) })
@EntityListeners(AuditingEntityListener.class)
@Getter
public class MetaExpedientEntity extends MetaNodeEntity {

    @Column(name = "TIPUS_PROC_SERVEI")
    @Enumerated(EnumType.STRING)
    private TipusProcedimentServeiEnum tipusProcedimentServei;
	@Column(name = "tipus_classificacio", length = 3, nullable = false)
	@Enumerated(EnumType.STRING)
    private TipusClassificacioEnumDto tipusClassificacio;
    @Column(name = "clasif_sia", length = 46, nullable = false)
    private String classificacio;
    @Column(name = "serie_doc", length = 30, nullable = false)
    private String serieDocumental;
    @Column(name = "expressio_numero", length = 100)
    private String expressioNumero;
    @Column(name = "not_activa", nullable = false)
    private boolean notificacioActiva;
    @Column(name = "PERMIS_DIRECTE")
    private boolean permisDirecte = false;
    
    @ManyToOne(optional = true, fetch = FetchType.EAGER)
    @JoinColumn(
            name = "pare_id",
            foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "pare_metaexp_fk"))
    private MetaExpedientEntity pare;

    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<MetaExpedientSequenciaEntity> sequencies;

    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<MetaDocumentEntity> metaDocuments;

    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<ExpedientEstatEntity> estats;
    
    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<MetaExpedientTascaEntity> tasques;
    
    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<HistoricEntity> historics;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "entitat_id",
            foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "entitat_metaexp_fk"))
    private EntitatEntity entitatPropia;
    @Column(name = "codi", length = 64, nullable = false)
    private String codiPropi;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "organ_gestor_id",
            foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "organ_gestor_metaexp_fk"))
    private OrganGestorEntity organGestor;

    @OneToMany(mappedBy = "metaExpedient", cascade = { CascadeType.ALL })
    private Set<MetaExpedientOrganGestorEntity> metaExpedientOrganGestors;
    
    @Column(name = "gestio_amb_grups_activa", nullable = false)
    private boolean gestioAmbGrupsActiva;
    
	//Es carrega en lots: un llistat de procediments (p. ex. els permesos de les accions massives, 543 a RIPEA_PERF)
	//feia una consulta de grups per procediment (N+1). Amb el lot, una consulta per cada 100 procediments.
	@BatchSize(size = 100)
	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(
			name = BaseConfig.DB_PREFIX + "metaexpedient_grup",
			joinColumns = {@JoinColumn(name = "metaexpedient_id", referencedColumnName="id")},
			inverseJoinColumns = {@JoinColumn(name = "grup_id")},
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "metaexp_metaexpgrup_fk"),
			inverseForeignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "mexp_grup_grup_fk"))
	private List<GrupEntity> grups = new ArrayList<GrupEntity>();
	
    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "grup_per_defecte",
            foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "grup_metaexp_fk"))
    private GrupEntity grupPerDefecte;
	
	@Column(name = "revisio_estat", length = 8)
	@Enumerated(EnumType.STRING)
	private MetaExpedientRevisioEstatEnumDto revisioEstat;
	@Column(name = "revisio_comentari", length = 1024)
	private String revisioComentari; // TODO to delete in next version
	
	@OneToMany(
			mappedBy = "metaExpedient",
			cascade = CascadeType.ALL,
			orphanRemoval = true)
	private List<MetaExpedientComentariEntity> comentaris = new ArrayList<MetaExpedientComentariEntity>();
	
	@Column(name = "crear_regla_dist_estat", length = 10)
	@Enumerated(EnumType.STRING)
	private CrearReglaDistribucioEstatEnumDto crearReglaDistribucioEstat;
	@Column(name = "crear_regla_dist_error", length = 1024)
	private String crearReglaDistribucioError;

	@Column(name = "organ_no_sinc", nullable = false)
	private boolean organNoSincronitzat;

	@Column(name = "interessat_obligatori", nullable = false)
    private boolean interessatObligatori;
	
	@Transient private CrearReglaResponseDto crearReglaResponse;
	
	public void setCrearReglaResponse(CrearReglaResponseDto crearReglaResponse) {
		this.crearReglaResponse = crearReglaResponse;
	}
	
	public void updateCrearReglaDistribucio(CrearReglaDistribucioEstatEnumDto crearReglaDistribucioEstat) {
		this.crearReglaDistribucioEstat = crearReglaDistribucioEstat;
	}
	public void updateCrearReglaDistribucioError(String crearReglaDistribucioError) {
		this.crearReglaDistribucioEstat = CrearReglaDistribucioEstatEnumDto.ERROR;
		this.crearReglaDistribucioError = crearReglaDistribucioError;
	}
	
	public boolean isCrearReglaDistribucio() {
		return crearReglaDistribucioEstat != null;
	}
	public void addGrup(GrupEntity grup) {
		grups.add(grup);
	}
	
	public void removeGrup(GrupEntity grup) {
		grups.remove(grup);
	}

	public boolean hasGrup(Long grupId) {
		if (this.grups!=null && grups.size()>0) {
			for (GrupEntity grp: this.grups) {
				if (grp.getId().equals(grupId)) {
					return true;
				}
			}
		}
		return false;
	}
	
	public void update(
			String codi,
			String nom,
			String descripcio,
			String classificacio,
			String serieDocumental,
			String expressioNumero,
			boolean notificacioActiva,
			MetaExpedientEntity pare,
			OrganGestorEntity organGestor,
			boolean gestioAmbGrupsActiva, 
			TipusClassificacioEnumDto tipusClassificacio,
			boolean interessatObligatori,
			boolean permisDirecte) {
        super.update(codi, nom, descripcio);
        this.classificacio = classificacio;
        this.serieDocumental = serieDocumental;
        this.expressioNumero = expressioNumero;
        this.notificacioActiva = notificacioActiva;
        this.pare = pare;
        this.codiPropi = codi;
        this.organGestor = organGestor;
        this.gestioAmbGrupsActiva = gestioAmbGrupsActiva;
        this.tipusClassificacio = tipusClassificacio;
        this.interessatObligatori = interessatObligatori;
        this.permisDirecte = permisDirecte;
    }
	
	
	public void updateRevisioEstat(
			MetaExpedientRevisioEstatEnumDto revisioEstat) {
        this.revisioEstat = revisioEstat;
    }

	public void updateSync(
			String nom,
			String descripcio,
			OrganGestorEntity organGestor,
			boolean organNoSincronitzat) {
		this.nom = nom;
		this.descripcio = StringUtils.abbreviate(descripcio, DESCRIPCIO_MAX_LENGTH);
		this.organGestor = organGestor;
		this.organNoSincronitzat = organNoSincronitzat;
	}

	public static Builder getBuilder(
			String codi,
			String nom,
			String descripcio,
			String serieDocumental,
			String classificacio,
			boolean notificacioActiva,
			EntitatEntity entitat,
			MetaExpedientEntity pare,
			OrganGestorEntity organGestor,
			boolean gestioAmbGrupsActiva,
			boolean interessatObligatori,
			boolean permisDirecte) {
		return new Builder(
				codi,
				nom,
				descripcio,
				serieDocumental,
				classificacio,
				entitat,
				pare,
				notificacioActiva,
				organGestor,
				gestioAmbGrupsActiva,
				interessatObligatori,
				permisDirecte);
	}

    public static class Builder {
        MetaExpedientEntity built;

		Builder(
				String codi,
				String nom,
				String descripcio,
				String serieDocumental,
				String classificacio,
				EntitatEntity entitat,
				MetaExpedientEntity pare,
				boolean notificacioActiva,
				OrganGestorEntity organGestor,
				boolean gestioAmbGrupsActiva,
				boolean interessatObligatori,
				boolean permisDirecte) {
            built = new MetaExpedientEntity();
            built.codi = codi;
            built.nom = nom!=null?nom.trim():null;
            built.descripcio = StringUtils.abbreviate(descripcio, DESCRIPCIO_MAX_LENGTH);
            built.serieDocumental = serieDocumental;
            built.classificacio = classificacio;
            built.entitat = entitat;
            built.tipus = MetaNodeTipusEnum.EXPEDIENT;
            built.pare = pare;
            built.notificacioActiva = notificacioActiva;
            built.codiPropi = codi;
            built.entitatPropia = entitat;
            built.organGestor = organGestor;
            built.gestioAmbGrupsActiva = gestioAmbGrupsActiva;
            built.interessatObligatori = interessatObligatori;
            built.permisDirecte = permisDirecte;
        }

        public Builder expressioNumero(String expressioNumero) {
            built.expressioNumero = expressioNumero;
            return this;
        }
        
        public Builder tipusClassificacio(TipusClassificacioEnumDto tipusClassificacio) {
            built.tipusClassificacio = tipusClassificacio;
            return this;
        }
        
        public Builder tipusProcedimentServei(TipusProcedimentServeiEnum tipusProcedimentServei) {
            built.tipusProcedimentServei = tipusProcedimentServei;
            return this;
        }

        public MetaExpedientEntity build() {
            return built;
        }
    }
    
	public boolean isComu() {
		if (organGestor == null) {
			return true;
		} else {
			return false;
		}
	}
	
    public String getCodiSiaINom() {
    	return classificacio + " - " + nom;
    }
    
	@Override
	public final boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof MetaExpedientEntity)) return false;
		if (!super.equals(o)) return false;

		MetaExpedientEntity that = (MetaExpedientEntity) o;
		if (this.getId() == null) {
			if (that.getId() != null) return false;
			else
				return Objects.equals(this.getClassificacio(), that.getClassificacio()) &&
						this.getEntitatPropia().equals(that.getEntitatPropia()) &&
						this.getCodiPropi().equals(that.getCodiPropi());
		} else
			return this.getId().equals(that.getId());
	}

	@Override
	public int hashCode() {
		int result = super.hashCode();
		result = 31 * result + Objects.hashCode(classificacio);
		result = 31 * result + entitatPropia.hashCode();
		result = 31 * result + codiPropi.hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "MetaExpedientEntity: [" +
				"id: " + this.getId() + ", " +
				"codi: " + this.codi + ", " +
				"nom: " + this.nom + ", " +
				"descripcio: " + this.descripcio + ", " +
				"codiSia: " + this.classificacio + ", " +
				"organGestor: " + (this.organGestor != null ? organGestor.getCodi() : "null") + ", " +
				"actiu: " + this.actiu + ", " +
				"entitat: " + (this.entitat != null ? this.entitat.getCodi() : "NULL") + "]";
	}
	

    public void setGrupPerDefecte(
			GrupEntity grupPerDefecte) {
		this.grupPerDefecte = grupPerDefecte;
	}
    
	public void setPermisDirecte(
			boolean permisDirecte) {
		this.permisDirecte = permisDirecte;
	}

	public void setTipusProcedimentServei(TipusProcedimentServeiEnum tipusProcedimentServei) {
		this.tipusProcedimentServei = tipusProcedimentServei;
	}

	@SuppressWarnings("unused")
	private static final long serialVersionUID = -2299453443943600172L;
}