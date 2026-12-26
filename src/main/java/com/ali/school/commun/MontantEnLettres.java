package com.ali.school.commun;

/**
 * Écrit un montant en toutes lettres, en français (orthographe traditionnelle), pour les reçus :
 * 125 750 → « cent vingt-cinq mille sept cent cinquante ».
 * Règles : « et » dans 21, 31… 71 (pas 81, 91) ; « quatre-vingts » et « deux cents » prennent un s
 * seulement en fin de nombre ou devant million/milliard ; « mille » est invariable et jamais précédé de « un ».
 */
public final class MontantEnLettres {

	private static final String[] UNITES = { "", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
			"dix", "onze", "douze", "treize", "quatorze", "quinze", "seize" };

	private static final String[] DIZAINES = { "", "", "vingt", "trente", "quarante", "cinquante", "soixante" };

	private MontantEnLettres() {
	}

	public static String ecrire(long montant) {
		if (montant < 0) {
			throw new IllegalArgumentException("Montant négatif : " + montant);
		}
		if (montant == 0) {
			return "zéro";
		}
		long milliards = montant / 1_000_000_000L;
		int millions = (int) (montant / 1_000_000 % 1000);
		int milliers = (int) (montant / 1000 % 1000);
		int reste = (int) (montant % 1000);

		StringBuilder texte = new StringBuilder();
		if (milliards > 0) {
			ajouter(texte, milliards < 1000 ? centaines((int) milliards, true) : ecrire(milliards));
			texte.append(milliards > 1 ? " milliards" : " milliard");
		}
		if (millions > 0) {
			ajouter(texte, centaines(millions, true));
			texte.append(millions > 1 ? " millions" : " million");
		}
		if (milliers > 0) {
			ajouter(texte, milliers == 1 ? "mille" : centaines(milliers, false) + " mille");
		}
		if (reste > 0) {
			ajouter(texte, centaines(reste, true));
		}
		return texte.toString();
	}

	/** Le montant en lettres avec une majuscule, suivi de « francs CFA ». */
	public static String pourRecu(long montant) {
		String lettres = ecrire(montant);
		return Character.toUpperCase(lettres.charAt(0)) + lettres.substring(1) + " francs CFA";
	}

	private static void ajouter(StringBuilder texte, String morceau) {
		if (!texte.isEmpty()) {
			texte.append(' ');
		}
		texte.append(morceau);
	}

	/** De 1 à 999. {@code finDeNombre} : vrai si « cents » / « quatre-vingts » peuvent prendre un s. */
	private static String centaines(int nombre, boolean finDeNombre) {
		int centaines = nombre / 100;
		int reste = nombre % 100;
		StringBuilder texte = new StringBuilder();
		if (centaines == 1) {
			texte.append("cent");
		}
		else if (centaines > 1) {
			texte.append(UNITES[centaines]).append(" cent");
			if (reste == 0 && finDeNombre) {
				texte.append('s');
			}
		}
		if (reste > 0) {
			ajouter(texte, dizaines(reste, finDeNombre));
		}
		return texte.toString();
	}

	/** De 1 à 99. */
	private static String dizaines(int nombre, boolean finDeNombre) {
		if (nombre <= 16) {
			return UNITES[nombre];
		}
		if (nombre < 20) {
			return "dix-" + UNITES[nombre - 10];
		}
		int dizaine = nombre / 10;
		int unite = nombre % 10;
		if (dizaine == 7) {
			return unite == 1 ? "soixante et onze" : "soixante-" + dizaines(10 + unite, finDeNombre);
		}
		if (dizaine == 8) {
			return unite == 0 ? "quatre-vingt" + (finDeNombre ? "s" : "") : "quatre-vingt-" + UNITES[unite];
		}
		if (dizaine == 9) {
			return "quatre-vingt-" + dizaines(10 + unite, finDeNombre);
		}
		if (unite == 0) {
			return DIZAINES[dizaine];
		}
		return DIZAINES[dizaine] + (unite == 1 ? " et un" : "-" + UNITES[unite]);
	}

}
