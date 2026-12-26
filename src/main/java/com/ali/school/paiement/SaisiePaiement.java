package com.ali.school.paiement;

import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;

/** Ce que l'administrateur saisit pour un paiement, avant contrôle. */
public record SaisiePaiement(long montant, ModePaiement mode, OperateurMobileMoney operateur, String reference,
		LocalDate datePaiement) {

	/**
	 * Vérifie R11, R12 et R13 et renvoie la saisie nettoyée :
	 * espèces → ni opérateur ni référence ; virement → pas d'opérateur.
	 */
	public SaisiePaiement verifier(LocalDate aujourdhui) {
		if (montant <= 0) {
			throw new RegleMetierException("Le montant doit être supérieur à 0.");
		}
		if (mode == null) {
			throw new RegleMetierException("Choisissez le mode de paiement.");
		}
		if (datePaiement == null) {
			throw new RegleMetierException("La date du paiement est obligatoire.");
		}
		if (datePaiement.isAfter(aujourdhui)) {
			throw new RegleMetierException("La date du paiement ne peut pas être dans le futur.");
		}
		String ref = reference == null || reference.isBlank() ? null : reference.trim();
		if (ref != null && ref.length() > 100) {
			throw new RegleMetierException("La référence ne doit pas dépasser 100 caractères.");
		}
		return switch (mode) {
			case ESPECES -> new SaisiePaiement(montant, mode, null, null, datePaiement);
			case MOBILE_MONEY -> {
				if (operateur == null) {
					throw new RegleMetierException("Pour un paiement Mobile Money, choisissez l'opérateur.");
				}
				if (ref == null) {
					throw new RegleMetierException("Pour un paiement Mobile Money, la référence de la transaction est obligatoire.");
				}
				yield new SaisiePaiement(montant, mode, operateur, ref, datePaiement);
			}
			case VIREMENT -> {
				if (ref == null) {
					throw new RegleMetierException("Pour un virement, la référence est obligatoire.");
				}
				yield new SaisiePaiement(montant, mode, null, ref, datePaiement);
			}
		};
	}

}
