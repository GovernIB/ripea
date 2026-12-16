/**
 *
 */
package es.caib.ripea.persistence.entity;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.dto.*;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Classe de model de dades que conté la informació d'un usuari.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Getter
@Entity
@Table(name = BaseConfig.DB_PREFIX + "usuari")
public class UsuariEntity implements Serializable {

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
	@Column(name="idioma", length = 2)
	private String idioma;
	@Column(name = "inicialitzat")
	private boolean inicialitzat = false;
	@ManyToMany(
			cascade = { CascadeType.MERGE, CascadeType.PERSIST },
			fetch = FetchType.EAGER)
	@JoinTable(
			name = BaseConfig.DB_PREFIX + "usuari_viafirma_ripea",
			joinColumns = {@JoinColumn(name = "ripea_user_codi", referencedColumnName = "codi")},
			inverseJoinColumns = {@JoinColumn(name = "viafirma_user_codi", referencedColumnName = "codi")})
	private Set<ViaFirmaUsuariEntity> viaFirmaUsuaris = new HashSet<ViaFirmaUsuariEntity>();

	@Column(name="rol_actual", length = 64)
	private String rolActual;

	@Column(name = "informacio_expedient_expandit")
	private boolean informacioExpedientExpandit = false;

	@Column(name="vista_actual", length = 64)
	@Enumerated(EnumType.STRING)
	private ContingutVistaEnumDto vistaActual = ContingutVistaEnumDto.TREETABLE_PER_CARPETA;

	@Column(name="num_elements_pagina")
	private Long numElementsPagina;

	@Version
	private long version = 0;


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
	private MetaExpedientEntity procediment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
			name = "entitat_defecte_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "entitat_usuari_fk"))
	private EntitatEntity entitatPerDefecte;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(
			name = "entitat_actual",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "usuari_entitat_actual_fk"))
	private EntitatEntity entitatActual;

	@Column(name = "expedient_expandit")
	private boolean expedientExpandit = true;

	@Column(name="vista_moure_actual", length = 16)
	@Enumerated(EnumType.STRING)
	private MoureDestiVistaEnumDto vistaMoureActual = MoureDestiVistaEnumDto.LLISTA;

	@Column(name="interficie_usuari", length = 5)
	@Enumerated(EnumType.STRING)
	private InterficieUsuariEnumDto interficieUsuari;

	/** Baixa lògica: un usuari inactiu no pot iniciar sessió ni rep correus de l'aplicació. */
	@Column(name = "actiu", nullable = false)
	private boolean actiu = true;

	@Column(name = "baixa_data")
	@Temporal(TemporalType.TIMESTAMP)
	private Date baixaData;

	@Column(name = "baixa_usuari", length = 64)
	private String baixaUsuari;

	@Column(name = "baixa_motiu", length = 1024)
	private String baixaMotiu;

	// Canvi de codi d'usuari (AplicacioServiceImpl.updateUsuariCodi). Són només de lectura per a l'entitat i les
	// escriu UsuariRepository amb consultes pròpies: una instància carregada abans de bloquejar l'usuari i desada
	// després esborraria el bloqueig.
	/** Només a l'usuari antic i mentre dura el canvi: codi al qual es canvia. Bloqueja els dos codis. */
	@Column(name = "codi_nou", length = 64, insertable = false, updatable = false)
	private String codiNou;

	/** A l'usuari antic, inici del canvi en curs (el bloqueig caduca sol); a l'usuari nou, data del canvi fet. */
	@Column(name = "data_canvi_codi", insertable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date dataCanviCodi;

	/** A l'usuari nou, codi que tenia abans del canvi. */
	@Column(name = "codi_antic", length = 64, insertable = false, updatable = false)
	private String codiAntic;

	public ContingutVistaEnumDto getVistaActual() {
		return vistaActual;
	}

	public String getCodiAndNom() {
		return nom + " (" + codi + ")";
	}

	public void updateVistaActual(ContingutVistaEnumDto vistaActual) {
		this.vistaActual = vistaActual;
	}


	public void update(
			String emailAlternatiu,
			String idioma,
            boolean rebreEmailsGlobal,
			boolean rebreEmailsAgrupats,
			boolean rebreAvisosNovesAnotacions,
			boolean rebreEmailsCanviEstatRevisio,
			Long numElementsPagina,
			boolean expedientListDataDarrerEnviament,
			boolean expedientListAgafatPer,
			boolean expedientListInteressats,
			boolean expedientListComentaris,
			boolean expedientListGrup,
			MetaExpedientEntity procediment,
			ContingutVistaEnumDto vistaActual,
			boolean expedientExpandit,
			EntitatEntity entitatPerDefecte,
			MoureDestiVistaEnumDto vistaMoureActual,
			InterficieUsuariEnumDto interficieUsuari) {
		this.emailAlternatiu = emailAlternatiu;
		this.idioma = idioma;
        this.rebreEmailsGlobal = rebreEmailsGlobal;
		this.rebreEmailsAgrupats = rebreEmailsAgrupats;
		this.rebreAvisosNovesAnotacions = rebreAvisosNovesAnotacions;
		this.rebreEmailsCanviEstatRevisio = rebreEmailsCanviEstatRevisio;
		this.numElementsPagina = numElementsPagina;
		this.expedientListDataDarrerEnviament = expedientListDataDarrerEnviament;
		this.expedientListAgafatPer = expedientListAgafatPer;
		this.expedientListInteressats = expedientListInteressats;
		this.expedientListComentaris = expedientListComentaris;
		this.expedientListGrup = expedientListGrup;
		this.procediment = procediment;
		this.vistaActual = vistaActual;
		this.expedientExpandit = expedientExpandit;
		this.entitatPerDefecte = entitatPerDefecte;
		this.vistaMoureActual = vistaMoureActual;
		this.interficieUsuari = interficieUsuari != null ? interficieUsuari : InterficieUsuariEnumDto.REACT;
	}

	public void update(
			String nom,
			String nif,
			String email) {

		this.nom = trimAndShorten(nom, 200);
		this.email = trimAndShorten(email, 200);
		this.nif = trimAndShortenNif(nif);
		this.inicialitzat = true;
	}

	public void updateProcediment(MetaExpedientEntity procediment) {
		this.procediment = procediment;
	}

	public void removeEntitatPerDefecte() {
		this.entitatPerDefecte = null;
	}

	private static String trimAndShortenNif(String value) {
		String valueProcessed = null;
		if (value != null) {
			valueProcessed = value.replaceAll("[-_ ]", "");
			valueProcessed = trimAndShorten(valueProcessed, 9);
		}

		return valueProcessed;
	}

	private static String trimAndShorten (String value, int endIndex){
		String valueProcessed = null;
		if (value != null) {
			valueProcessed = value.trim();
			valueProcessed = valueProcessed.substring(0, Math.min(endIndex, valueProcessed.length()));
		}

		return valueProcessed;
	}


	public void updateRolActual(String rolActual) {
		this.rolActual = rolActual;
	}

	/**
	 * Dona de baixa l'usuari desant qui, quan i per què.
	 */
	public void updateBaixa(String baixaUsuari, String baixaMotiu) {
		this.actiu = false;
		this.baixaData = new Date();
		this.baixaUsuari = baixaUsuari;
		this.baixaMotiu = trimAndShorten(baixaMotiu, 1024);
	}

	/**
	 * Torna a donar d'alta l'usuari. Les dades de la darrera baixa es conserven com a
	 * historial i només es mostren mentre l'usuari està inactiu.
	 */
	public void updateAlta() {
		this.actiu = true;
	}

	public void updateInformacioExpedientExpandit(boolean informacioExpedientExpandit) {
		this.informacioExpedientExpandit = informacioExpedientExpandit;
	}
	/**
	 * Obté el Builder per a crear objectes de tipus Usuari.
	 *
	 * @param codi
	 *            El codi de l'usuari.
	 * @param nom
	 *            El nom de l'usuari.
	 * @param nif
	 *            El nif de l'usuari.
	 * @param email
	 *            L'areça de correu electrònic de l'usuari.
	 * @return Una nova instància del Builder.
	 */
	public static Builder getBuilder(
			String codi,
			String nom,
			String nif,
			String email,
			String idioma) {
		return new Builder(
				codi,
				nom,
				nif,
				email,
				idioma);
	}

	public void updateEntitatActual(EntitatEntity entitatActual) {
		this.entitatActual = entitatActual;
	}

	/**
	 * Eina de canvi de codi d'usuari: copia d'un altre usuari les preferències que no recull el mètode
	 * update(emailAlternatiu, idioma, ...) o que aquest no deixa tal com són (la interfície). S'ha de cridar després
	 * d'update(). En afegir una preferència nova a aquesta entitat, cal copiar-la aquí.
	 */
	public void copiarPreferencies(UsuariEntity origen) {
		this.informacioExpedientExpandit = origen.informacioExpedientExpandit;
		this.rebreEmailsAccioMassiva = origen.rebreEmailsAccioMassiva;
		this.rebreEmailsMencioComentari = origen.rebreEmailsMencioComentari;
		this.temaAplicacio = origen.temaAplicacio;
		this.estilMenu = origen.estilMenu;
		this.entitatActual = origen.entitatActual;
		// update() converteix un valor nul en REACT (és el que vol el formulari de perfil), però per a la còpia el nul
		// vol dir «la interfície per defecte de l'aplicació» (es.caib.ripea.interface.default) i s'ha de conservar
		this.interficieUsuari = origen.interficieUsuari;
	}

	/**
	 * Eina de canvi de codi d'usuari: copia d'un altre usuari si està actiu i les dades de la darrera baixa.
	 */
	public void copiarEstatAlta(UsuariEntity origen) {
		this.actiu = origen.actiu;
		this.baixaData = origen.baixaData;
		this.baixaUsuari = origen.baixaUsuari;
		this.baixaMotiu = origen.baixaMotiu;
	}

	/**
	 * Builder per a crear noves instàncies d'aquesta entitat.
	 *
	 * @author Limit Tecnologies <limit@limit.es>
	 */
	public static class Builder {
		UsuariEntity built;
		Builder(String codi,
				String nom,
				String nif,
				String email,
				String idioma) {
			built = new UsuariEntity();
			built.codi = codi;
			built.nom = trimAndShorten(nom, 200);
			built.nif = trimAndShortenNif(nif);
			built.email = trimAndShorten(email, 200);
			built.idioma = idioma;
			built.inicialitzat = true;
		}
		public UsuariEntity build() {
			return built;
		}
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((codi == null) ? 0 : codi.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		UsuariEntity other = (UsuariEntity) obj;
		if (codi == null) {
			if (other.codi != null)
				return false;
		} else if (!codi.equals(other.codi))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this);
	}

	public void setInicialitzat(
			boolean inicialitzat) {
		this.inicialitzat = inicialitzat;
	}

	public void setRolActual(
			String rolActual) {
		this.rolActual = rolActual;
	}

	public void setVersion(
			long version) {
		this.version = version;
	}

	private static final long serialVersionUID = -6657066865382086237L;
}
