package com.ali.school.frais;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll. */
public interface FraisClasseRepository extends JpaRepository<FraisClasse, Long> {

	Optional<FraisClasse> findByEtablissementIdAndClasseId(Long etablissementId, Long classeId);

	List<FraisClasse> findByEtablissementIdAndClasseIdIn(Long etablissementId, Collection<Long> classeIds);

}
