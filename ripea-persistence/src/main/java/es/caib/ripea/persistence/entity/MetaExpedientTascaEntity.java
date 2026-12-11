/**
 *
 */
package es.caib.ripea.persistence.entity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.UniqueConstraint;

import javax.persistence.ForeignKey;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import es.caib.ripea.service.intf.config.BaseConfig;
import es.caib.ripea.service.intf.dto.MetaExpedientTascaValidacioDto;
import es.caib.ripea.service.intf.dto.PrioritatEnumDto;
import lombok.Getter;
import lombok.Setter;

/**
 * Classe del model de dades que representa una tasca d'un meta-expedient.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Entity
@Table(
		name = BaseConfig.DB_PREFIX + "metaexp_tasca",
		uniqueConstraints = {
				@UniqueConstraint(columnNames = {"codi", "meta_expedient_id"})
		})
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter
public class MetaExpedientTascaEntity extends RipeaAuditable<Long> {

	@Column(name = "codi", length = 64, nullable = false)
	private String codi;
	@Column(name = "nom", length = 256, nullable = false)
	private String nom;
    @Column(name = "ordre", nullable = false)
    private int ordre;
	@Column(name = "descripcio", length = 1024, nullable = false)
	private String descripcio;
	@Column(name = "responsable", length = 64)
	private String responsable;
	@Column(name = "activa", nullable = false)
	private boolean activa;
    @Column(name = "inicialitzar_automaticament", nullable = false)
    private boolean inicialitzarAutomaticament;
	@Temporal(TemporalType.DATE)
	@Column(name = "data_limit")
	private Date dataLimit;
	@Column(name = "DURACIO")
	private Integer duracio;
	@Column(name = "PRIORITAT", length = 16)
	@Enumerated(EnumType.STRING)
	private PrioritatEnumDto prioritat;

	@ManyToOne
	@JoinColumn(name = "estat_crear_tasca_id")
	private ExpedientEstatEntity estatCrearTasca;

	@ManyToOne
	@JoinColumn(name = "estat_finalitzar_tasca_id")
	private ExpedientEstatEntity estatFinalitzarTasca;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(
			name = "meta_expedient_id",
			foreignKey = @ForeignKey(name = BaseConfig.DB_PREFIX + "metaexp_metaexptas_fk"))
	private MetaExpedientEntity metaExpedient;

	@OneToMany(
			mappedBy = "metaExpedientTasca",
			cascade = CascadeType.ALL,
			fetch = FetchType.LAZY,
			orphanRemoval = true)
	private List<MetaExpedientTascaValidacioEntity> validacions = new ArrayList<MetaExpedientTascaValidacioEntity>();

	public void update(
			String codi,
			String nom,
            int ordre,
			String descripcio,
			String responsable,
			Date dataLimit,
			Integer duracio,
			PrioritatEnumDto prioritat,
            boolean inicialitzarAutomaticament,
			ExpedientEstatEntity estatCrearTasca,
			ExpedientEstatEntity estatFinalitzarTasca) {
		this.codi = codi;
		this.nom = nom;
        this.ordre = ordre;
		this.descripcio = descripcio;
		this.responsable = responsable;
		this.dataLimit = dataLimit;
		this.duracio = duracio;
		if (duracio!=null) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DAY_OF_YEAR, duracio);
			this.dataLimit = cal.getTime();
		}
        this.prioritat = prioritat != null ? prioritat : PrioritatEnumDto.B_NORMAL;
        this.inicialitzarAutomaticament = inicialitzarAutomaticament;
		this.estatCrearTasca = estatCrearTasca;
		this.estatFinalitzarTasca = estatFinalitzarTasca;
	}
	public void updateActiva(
			boolean activa) {
		this.activa = activa;
	}

	public static Builder getBuilder(
			String codi,
			String nom,
            int ordre,
			String descripcio,
			String responsable,
			MetaExpedientEntity metaExpedient,
			Date dataLimit,
			Integer duracio,
			PrioritatEnumDto prioritat,
            boolean inicialitzarAutomaticament,
			ExpedientEstatEntity estatCrearTasca,
			ExpedientEstatEntity estatFinalitzarTasca) {
		return new Builder(
				codi,
				nom,
                ordre,
				descripcio,
				responsable,
				metaExpedient,
				dataLimit,
				duracio,
				prioritat,
                inicialitzarAutomaticament,
				estatCrearTasca,
				estatFinalitzarTasca);
	}
	public static class Builder {
		MetaExpedientTascaEntity built;
		Builder(
				String codi,
				String nom,
                Integer ordre,
				String descripcio,
				String responsable,
				MetaExpedientEntity metaExpedient,
				Date dataLimit,
				Integer duracio,
				PrioritatEnumDto prioritat,
                boolean inicialitzarAutomaticament,
				ExpedientEstatEntity estatCrearTasca,
				ExpedientEstatEntity estatFinalitzarTasca) {
			built = new MetaExpedientTascaEntity();
			built.codi = codi;
			built.nom = nom;
            built.ordre = ordre;
			built.descripcio = descripcio;
			built.responsable = responsable;
			built.metaExpedient = metaExpedient;
			built.activa = true;
			built.duracio = duracio;
			if (duracio!=null) {
				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.DAY_OF_YEAR, duracio);
				built.dataLimit = cal.getTime();
			}
			built.prioritat = prioritat != null ? prioritat : PrioritatEnumDto.B_NORMAL;
            built.inicialitzarAutomaticament = inicialitzarAutomaticament;
			built.estatCrearTasca = estatCrearTasca;
			built.estatFinalitzarTasca = estatFinalitzarTasca;
		}
		public MetaExpedientTascaEntity build() {
			return built;
		}
	}

	public boolean hasValidacio(MetaExpedientTascaValidacioDto validacioTascaDto) {
		if (this.validacions!=null) {
			for (MetaExpedientTascaValidacioEntity val: this.validacions) {
				if (val.getTipusValidacio().equals(validacioTascaDto.getTipusValidacio()) &&
					val.getItemValidacio().equals(validacioTascaDto.getItemValidacio()) &&
					val.getItemId().equals(validacioTascaDto.getItemId())) {
						return true;
				}
			}
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((codi == null) ? 0 : codi.hashCode());
		result = prime * result + ((metaExpedient == null) ? 0 : metaExpedient.hashCode());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		MetaExpedientTascaEntity other = (MetaExpedientTascaEntity) obj;
		if (codi == null) {
			if (other.codi != null)
				return false;
		} else if (!codi.equals(other.codi))
			return false;
		if (metaExpedient == null) {
			if (other.metaExpedient != null)
				return false;
		} else if (!metaExpedient.equals(other.metaExpedient))
			return false;
		return true;
	}

	private static final long serialVersionUID = -2299453443943600172L;

}
