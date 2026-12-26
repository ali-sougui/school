package com.ali.school.classe;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll. */
public interface ClasseRepository extends JpaRepository<Classe, Long> {

	List<Classe> findByEtablissementIdAndAnneeIdOrderByNom(Long etablissementId, Long anneeId);

	Optional<Classe> findByEtablissementIdAndId(Long etablissementId, Long id);

	boolean existsByEtablissementIdAndAnneeIdAndNomIgnoreCase(Long etablissementId, Long anneeId, String nom);

}
