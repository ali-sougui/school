package com.ali.school.paiement;

import org.springframework.data.jpa.repository.JpaRepository;

/** Écriture seule (règle n°3). Toutes les méthodes filtrent sur l'établissement. */
public interface AnnulationPaiementRepository extends JpaRepository<AnnulationPaiement, Long> {

	boolean existsByEtablissementIdAndPaiementId(Long etablissementId, Long paiementId);

}
