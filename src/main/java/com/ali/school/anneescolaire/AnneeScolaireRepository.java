package com.ali.school.anneescolaire;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/** Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll. */
public interface AnneeScolaireRepository extends JpaRepository<AnneeScolaire, Long> {

	List<AnneeScolaire> findByEtablissementIdOrderByDateDebutDesc(Long etablissementId);

	Optional<AnneeScolaire> findByEtablissementIdAndId(Long etablissementId, Long id);

	Optional<AnneeScolaire> findByEtablissementIdAndEnCoursTrue(Long etablissementId);

	boolean existsByEtablissementIdAndLibelle(Long etablissementId, String libelle);

	/** Retire la marque « en cours » de l'année actuelle de l'établissement (avant d'en choisir une autre). */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update AnneeScolaire a set a.enCours = false where a.etablissementId = :etablissementId and a.enCours = true")
	int retirerEnCours(Long etablissementId);

}
