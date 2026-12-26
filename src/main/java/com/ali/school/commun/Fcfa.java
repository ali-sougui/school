package com.ali.school.commun;

import org.springframework.stereotype.Component;

/**
 * Montants en FCFA : toujours des entiers ({@code long}), jamais de {@code double} (règle n°2).
 * Utilisable dans les templates : {@code ${@fcfa.format(montant)}}.
 */
@Component("fcfa")
public class Fcfa {

	/** 1250000 → « 1 250 000 FCFA » (espaces insécables pour ne pas couper le nombre). */
	public String format(long montant) {
		return formatNombre(montant) + "\u00a0FCFA";
	}

	public static String formatNombre(long montant) {
		String chiffres = Long.toString(Math.abs(montant));
		StringBuilder resultat = new StringBuilder();
		for (int i = 0; i < chiffres.length(); i++) {
			if (i > 0 && (chiffres.length() - i) % 3 == 0) {
				resultat.append('\u00a0');
			}
			resultat.append(chiffres.charAt(i));
		}
		return (montant < 0 ? "-" : "") + resultat;
	}

	/**
	 * Lit un montant saisi par l'administrateur : accepte les espaces (« 100 000 »).
	 * Refuse les virgules, points et lettres : un montant FCFA est un entier.
	 */
	public static long parser(String saisie) {
		if (saisie == null || saisie.isBlank()) {
			throw new RegleMetierException("Le montant est obligatoire.");
		}
		String chiffres = saisie.replaceAll("[\\s\\u00a0\\u202f]", "");
		if (!chiffres.matches("\\d{1,12}")) {
			throw new RegleMetierException("Montant invalide : « " + saisie.trim() + " ». Saisir un nombre entier de FCFA.");
		}
		return Long.parseLong(chiffres);
	}

}
