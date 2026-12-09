package es.caib.ripea.persistence.repository;

import es.caib.ripea.persistence.entity.AclSidEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public interface AclSidRepository extends JpaRepository<AclSidEntity, Long> {

	@Query(	"select " +
			"    sid " +
			"from " +
			"    AclSidEntity " +
			"where " +
			"    principal = false")
	public List<String> findSidByPrincipalFalse();

	@Query(	"from " +
			"    AclSidEntity " +
			"where " +
			"    sid = :name " +
			"    and principal = true")
	public AclSidEntity getUserSid(@Param("name") String name);

	@Query(	"from " +
			"    AclSidEntity " +
			"where " +
			"     sid in (:name) " +
			" and principal = false")
	public List<AclSidEntity> findRolesSid(@Param("name") List<String> name);
	
	/*
	 * Canvi de codi d'usuari quan el codi nou ja té SID (fusió). Ordre: esborrarEntradesDuplicadesFusio,
	 * moureEntradesFusio, mourePropietariFusio i esborrarSidAnticFusio. Si el codi nou no té SID, cap d'aquestes
	 * consultes fa res (el subselect del SID nou és nul) i el SID es reanomena amb updateUsuariPermis.
	 */

	/** Fusió: esborra els permisos de l'usuari antic que el nou ja té (mateix objecte, permís i tipus). */
	@Modifying
	@Query(value = "DELETE FROM IPA_ACL_ENTRY e"
			+ " WHERE e.SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiAntic AND PRINCIPAL = 1)"
			+ " AND EXISTS (SELECT 1 FROM IPA_ACL_ENTRY n"
			+ "  WHERE n.ACL_OBJECT_IDENTITY = e.ACL_OBJECT_IDENTITY AND n.MASK = e.MASK AND n.GRANTING = e.GRANTING"
			+ "  AND n.SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1))", nativeQuery = true)
	public int esborrarEntradesDuplicadesFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/**
	 * Fusió: passa la resta de permisos de l'usuari antic al SID del nou. La clau única d'IPA_ACL_ENTRY
	 * (objecte, ACE_ORDER) no inclou el SID, i per tant no hi pot haver col·lisions.
	 */
	@Modifying
	@Query(value = "UPDATE IPA_ACL_ENTRY SET SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)"
			+ " WHERE SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiAntic AND PRINCIPAL = 1)"
			+ " AND EXISTS (SELECT 1 FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)", nativeQuery = true)
	public int moureEntradesFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/** Fusió: els objectes ACL dels quals l'usuari antic era propietari passen al SID del nou. */
	@Modifying
	@Query(value = "UPDATE IPA_ACL_OBJECT_IDENTITY SET OWNER_SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)"
			+ " WHERE OWNER_SID = (SELECT ID FROM IPA_ACL_SID WHERE SID = :codiAntic AND PRINCIPAL = 1)"
			+ " AND EXISTS (SELECT 1 FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)", nativeQuery = true)
	public int mourePropietariFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/** Fusió: esborra el SID de l'usuari antic, que ja no té permisos ni objectes. */
	@Modifying
	@Query(value = "DELETE FROM IPA_ACL_SID WHERE SID = :codiAntic AND PRINCIPAL = 1"
			+ " AND EXISTS (SELECT 1 FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)", nativeQuery = true)
	public int esborrarSidAnticFusio(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/**
	 * Canvi de codi d'usuari: passa el SID de l'usuari antic al codi nou.
	 * Si el codi nou ja té SID no fa res, per no trencar IPA_ACL_SID_UK (correcció de la 0.9, ebe8b1490):
	 * en aquest cas els permisos ja s'han mogut amb les consultes de fusió anteriors.
	 */
	@Modifying
 	@Query(value = "UPDATE IPA_ACL_SID SET SID = :codiNou WHERE SID = :codiAntic AND PRINCIPAL = 1"
 			+ " AND NOT EXISTS (SELECT 1 FROM IPA_ACL_SID WHERE SID = :codiNou AND PRINCIPAL = 1)", nativeQuery = true)
	public int updateUsuariPermis(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

    Optional<AclSidEntity> findByPrincipalAndSid(boolean principal, String sid);
}