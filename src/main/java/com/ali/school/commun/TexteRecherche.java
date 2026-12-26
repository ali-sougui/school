package com.ali.school.commun;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Texte « normalisé » pour chercher sans tenir compte des majuscules ni des accents (Fatimé = fatime). */
public final class TexteRecherche {

	private TexteRecherche() {
	}

	public static String normaliser(String texte) {
		if (texte == null) {
			return "";
		}
		String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return sansAccents.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
	}

	/** « Fatimé  ABAKAR » → [fatime, abakar] */
	public static List<String> mots(String texte) {
		String normalise = normaliser(texte);
		return normalise.isEmpty() ? List.of() : Arrays.asList(normalise.split(" "));
	}

}
