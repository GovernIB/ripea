package es.caib.ripea.persistence.repository;

import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Temporal;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import javax.persistence.LockModeType;
import javax.persistence.TemporalType;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Component
public interface UsuariRepository extends JpaRepository<UsuariEntity, String> {
	
	public UsuariEntity findByCodi(String codi);
	
	@Query("SELECT e.codi FROM UsuariEntity e ORDER BY e.codi")
	List<String> findCodisOrdenats();

	public List<UsuariEntity> findByNifOrderByVersionDesc(String nif);

	public List<UsuariEntity> findByProcediment(MetaExpedientEntity procediment);

	@Query("select u from UsuariEntity u "
			+ "where u.codi not like '$%' AND upper(u.codi) not like 'SYSTEM%' AND (lower(u.nom) like concat('%', lower(?1), '%') OR lower(u.codi) like concat('%', lower(?1), '%') )"
			+ "order by u.nom desc")
	public List<UsuariEntity> findByText(String text);

	/** Canvi de codi d'usuari: usuari que va donar de baixa altres usuaris (sense FK a IPA_USUARI). */
	@Modifying
	@Query(value = "UPDATE IPA_USUARI SET BAIXA_USUARI = :codiNou WHERE BAIXA_USUARI = :codiAntic", nativeQuery = true)
	public int updateBaixaUsuari(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/**
	 * Canvi de codi d'usuari: copia la darrera connexió i la darrera activitat de l'usuari antic al nou.
	 * Es fa amb SQL perquè UsuariEntity no mapeja aquestes columnes (només UsuariResourceEntity).
	 */
	@Modifying
	@Query(value = "UPDATE IPA_USUARI SET " +
			"    DARRER_PERIODE = (SELECT a.DARRER_PERIODE FROM IPA_USUARI a WHERE a.CODI = :codiAntic), " +
			"    DARRERA_ACTIVITAT = (SELECT a.DARRERA_ACTIVITAT FROM IPA_USUARI a WHERE a.CODI = :codiAntic) " +
			"WHERE CODI = :codiNou",
			nativeQuery = true)
	public int copiarDarreraActivitat(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	// Bloqueig del canvi de codi d'usuari. CODI_NOU, DATA_CANVI_CODI i CODI_ANTIC són només de lectura a
	// UsuariEntity i s'escriuen aquí. El bloqueig és a la fila de l'usuari antic: CODI_NOU informat i
	// DATA_CANVI_CODI posterior al límit de caducitat. Bloqueja tant el codi antic com el nou.

	/** Carrega l'usuari bloquejant-ne la fila fins al final de la transacció. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select u from UsuariEntity u where u.codi = :codi")
	public UsuariEntity findByCodiPerActualitzar(@Param("codi") String codi);

	/** Canvis de codi en curs i no caducats en què participa algun dels codis, com a antic o com a nou. */
	@Query("select count(u) from UsuariEntity u "
			+ "where u.codiNou is not null and u.dataCanviCodi > :limitCaducitat "
			+ "and (u.codi in (:codis) or u.codiNou in (:codis))")
	public long countCanvisCodiEnCurs(
			@Param("codis") Collection<String> codis,
			@Param("limitCaducitat") Date limitCaducitat);

	/** Com {@link #countCanvisCodiEnCurs}, sense comptar el canvi codiAntic → codiNou. */
	@Query("select count(u) from UsuariEntity u "
			+ "where u.codiNou is not null and u.dataCanviCodi > :limitCaducitat "
			+ "and (u.codi in (:codiAntic, :codiNou) or u.codiNou in (:codiAntic, :codiNou)) "
			+ "and not (u.codi = :codiAntic and u.codiNou = :codiNou)")
	public long countAltresCanvisCodiEnCurs(
			@Param("codiAntic") String codiAntic,
			@Param("codiNou") String codiNou,
			@Param("limitCaducitat") Date limitCaducitat);

	/** Bloqueja l'usuari antic i el nou: es marca a la fila de l'antic. */
	@Modifying(flushAutomatically = true)
	@Query(value = "UPDATE IPA_USUARI SET CODI_NOU = :codiNou, DATA_CANVI_CODI = :inici WHERE CODI = :codiAntic", nativeQuery = true)
	public int bloquejarCanviCodi(
			@Param("codiAntic") String codiAntic,
			@Param("codiNou") String codiNou,
			@Param("inici") @Temporal(TemporalType.TIMESTAMP) Date inici);

	/**
	 * Desfà el bloqueig d'un canvi que no s'ha fet i hi torna a posar la data que hi havia abans (la d'un canvi
	 * anterior que va donar aquest codi, si n'hi ha). Si no n'hi havia, {@link #desbloquejarCanviCodiSenseData}:
	 * així no es depèn de com enllaça Oracle una data nul·la en SQL nadiu.
	 */
	@Modifying(flushAutomatically = true)
	@Query(value = "UPDATE IPA_USUARI SET CODI_NOU = NULL, DATA_CANVI_CODI = :dataAnterior WHERE CODI = :codiAntic AND CODI_NOU = :codiNou", nativeQuery = true)
	public int desbloquejarCanviCodi(
			@Param("codiAntic") String codiAntic,
			@Param("codiNou") String codiNou,
			@Param("dataAnterior") @Temporal(TemporalType.TIMESTAMP) Date dataAnterior);

	@Modifying(flushAutomatically = true)
	@Query(value = "UPDATE IPA_USUARI SET CODI_NOU = NULL, DATA_CANVI_CODI = NULL WHERE CODI = :codiAntic AND CODI_NOU = :codiNou", nativeQuery = true)
	public int desbloquejarCanviCodiSenseData(
			@Param("codiAntic") String codiAntic,
			@Param("codiNou") String codiNou);

	/** Deixa constància a l'usuari nou del codi que tenia i de quan es va iniciar el canvi. */
	@Modifying(flushAutomatically = true)
	@Query(value = "UPDATE IPA_USUARI SET CODI_ANTIC = :codiAntic, DATA_CANVI_CODI = :inici, CODI_NOU = NULL WHERE CODI = :codiNou", nativeQuery = true)
	public int registrarCanviCodi(
			@Param("codiAntic") String codiAntic,
			@Param("codiNou") String codiNou,
			@Param("inici") @Temporal(TemporalType.TIMESTAMP) Date inici);
}