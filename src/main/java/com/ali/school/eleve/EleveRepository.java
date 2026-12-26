package com.ali.school.eleve;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll sans
 * Specification qui filtre l'établissement (voir {@link InscriptionService#rechercher}).
 */
public interface EleveRepository extends JpaRepository<Eleve, Long>, JpaSpecificationExecutor<Eleve> {

	Optional<Eleve> findByEtablissementIdAndId(Long etablissementId, Long id);

}
