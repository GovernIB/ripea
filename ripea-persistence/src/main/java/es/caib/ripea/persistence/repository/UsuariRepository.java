package es.caib.ripea.persistence.repository;

import es.caib.ripea.persistence.entity.MetaExpedientEntity;
import es.caib.ripea.persistence.entity.UsuariEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Component;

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
}