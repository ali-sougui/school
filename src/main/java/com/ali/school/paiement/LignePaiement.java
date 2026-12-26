package com.ali.school.paiement;

import java.time.Instant;
import java.time.LocalDate;

/** Un paiement avec son éventuelle annulation (historique de la fiche élève). */
public record LignePaiement(Long paiementId, Long inscriptionId, long numeroRecu, LocalDate datePaiement, long montant,
		ModePaiement mode, OperateurMobileMoney operateur, String reference, String saisiPar, String motifAnnulation,
		Instant annuleLe, String annulePar) {

	public boolean annule() {
		return annuleLe != null;
	}

}
