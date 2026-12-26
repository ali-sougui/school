package com.ali.school.paiement;

/**
 * Situation financière d'une inscription (une année d'un élève), en FCFA.
 * {@code reste()} peut être négatif si les frais ont baissé après des paiements (décision D4) : c'est un trop-perçu.
 */
public record Solde(Long inscriptionId, long totalDu, long totalPaye) {

	public long reste() {
		return totalDu - totalPaye;
	}

	public boolean estSolde() {
		return reste() <= 0;
	}

}
