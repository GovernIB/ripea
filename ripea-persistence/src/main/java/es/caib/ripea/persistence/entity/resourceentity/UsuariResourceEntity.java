package es.caib.ripea.persistence.entity.resourceentity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import es.caib.ripea.persistence.base.entity.ResourceEntity;
import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.dto.*;
import es.caib.ripea.service.intf.model.UsuariResource;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = BaseConfig.DB_PREFIX + "usuari")
@Getter
@Setter
@NoArgsConstructor
public class UsuariResourceEntity implements ResourceEntity<UsuariResource, String> {

	@Id
	@Column(name = "codi", length = 64, nullable = false)
	private String codi;
	@Column(name = "nom", length = 200)
	private String nom;
	@Column(name = "nif", length = 9)
	private String nif;
	@Column(name = "email", length = 200)
	private String email;
	@Column(name = "email_alternatiu", length = 200)
	private String emailAlternatiu;
	@Column(name="idioma")
	@Enumerated(EnumType.STRING)
	private IdiomaEnumDto idioma;
	@Column(name = "inicialitzat")
	private boolean inicialitzat = false;
	@Column(name="rol_actual", length = 64)
	private String rolActual;
	@Column(name = "informacio_expedient_expandit")
	private boolean informacioExpedientExpandit = false;
	@Column(name="vista_actual")
	@Enumerated(EnumType.STRING)
	private ContingutVistaEnumDto vistaActual = ContingutVistaEnumDto.TREETABLE_PER_CARPETA;

	@Column(name="num_elements_pagina")
	private Long numElementsPagina;

    @Column(name = "emails_global")
    private boolean rebreEmailsGlobal = true;
	@Column(name = "emails_agrupats")
	private boolean rebreEmailsAgrupats = true;
	@Column(name = "avisos_noves_anotacions")
	private boolean rebreAvisosNovesAnotacions = true;
	@Column(name = "emails_canvi_estat_revisio")
	private boolean rebreEmailsCanviEstatRevisio = true;
	@Column(name = "emails_accio_massiva")
	private boolean rebreEmailsAccioMassiva = true;
	@Column(name = "emails_mencio_comentari")
	private boolean rebreEmailsMencioComentari = true;
	@Column(name = "exp_list_data_darrer_env")
	private boolean expedientListDataDarrerEnviament = false;
	@Column(name = "exp_list_agafat_per")
	private boolean expedientListAgafatPer = true;
	@Column(name = "exp_list_interessats")
	private boolean expedientListInteressats = true;
	@Column(name = "exp_list_comentaris")
	private boolean expedientListComentaris = true;
	@Column(name = "exp_list_grup")
	private boolean expedientListGrup = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "tema_aplicacio", length = 16)
    private TemaAplicacioEnum temaAplicacio;
    @Enumerated(EnumType.STRING)
    @Column(name = "estil_menu", length = 16, nullable = false, columnDefinition = "VARCHAR(16) DEFAULT 'TEMA'")
    private MenuEstilEnum estilMenu = MenuEstilEnum.TEMA;
    @Enumerated(EnumType.STRING)
    @Column(name = "pagina_entrada", length = 16, nullable = false, columnDefinition = "VARCHAR(16) DEFAULT 'ROL'")
    private PaginaEntradaEnum paginaEntrada = PaginaEntradaEnum.ROL;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
			name = "metaexpedient_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "metaexp_usuari_fk"))
	private MetaExpedientResourceEntity procediment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
			name = "entitat_defecte_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "entitat_usuari_fk"))
	private EntitatResourceEntity entitatPerDefecte;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
			name = "entitat_actual",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "usuari_entitat_actual_fk"))
	private EntitatResourceEntity entitatActual;

	@Column(name = "expedient_expandit")
	private boolean expedientExpandit = true;

	@Column(name="vista_moure_actual", length = 16)
	@Enumerated(EnumType.STRING)
	private MoureDestiVistaEnumDto vistaMoureActual = MoureDestiVistaEnumDto.LLISTA;

	@Column(name="interficie_usuari", length = 5)
	@Enumerated(EnumType.STRING)
	private InterficieUsuariEnumDto interficieUsuari = InterficieUsuariEnumDto.REACT;

	// Baixa lògica. Només lectura des del recurs: l'edició del perfil (PUT /usuari) no les ha de poder
	// modificar. Les escriuen les accions de baixa/alta a través de UsuariEntity.
	@Column(name = "actiu", insertable = false, updatable = false)
	private boolean actiu = true;

	@Column(name = "baixa_data", insertable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date baixaData;

	@Column(name = "baixa_usuari", length = 64, insertable = false, updatable = false)
	private String baixaUsuari;

	@Column(name = "baixa_motiu", length = 1024, insertable = false, updatable = false)
	private String baixaMotiu;

	// Canvi de codi d'usuari: només lectura (vegeu UsuariEntity). Les escriu UsuariRepository.
	@Column(name = "codi_nou", length = 64, insertable = false, updatable = false)
	private String codiNou;

	@Column(name = "data_canvi_codi", insertable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataCanviCodi;

	@Column(name = "codi_antic", length = 64, insertable = false, updatable = false)
	private String codiAntic;

    @Column(name = "codi", insertable = false, updatable = false)
    private String id;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = BaseConfig.DB_PREFIX + "carpeta_usuari_rel",
            joinColumns = @JoinColumn(name = "usuari_codi", referencedColumnName = "codi"),
            inverseJoinColumns = @JoinColumn(name = "carpeta_id", referencedColumnName = "id"),
            foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "carpeta_rel_crp_fk"),
            inverseForeignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "carpeta_rel_usu_fk")
    )
    protected List<CarpetaResourceEntity> carpetes = new ArrayList<>();

    @Column(name = "darrer_periode")
    private LocalDateTime darrerPeriode;
    @Column(name = "darrera_activitat")
    private LocalDateTime darreraActivitat;

	@Override
	public String getId() {
		return this.codi;
	}

	@Override
	public boolean isNew() {
		return this.codi == null;
	}

	@Transient
	private String codiAndNom;
	public String getCodiAndNom() {
		return nom + " (" + codi +")";
	}

	public UsuariDto toUsuariDto() {
		UsuariDto resultat = new UsuariDto();
		resultat.setIdioma(this.getIdioma().toString());
		resultat.setCodi(this.getCodi());
		resultat.setNom(this.getNom());
		resultat.setNif(this.getNif());
		resultat.setEmail(this.getEmail());
		return resultat;
	}
}
