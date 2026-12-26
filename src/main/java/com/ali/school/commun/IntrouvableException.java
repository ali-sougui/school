package com.ali.school.commun;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Objet introuvable DANS L'ÉTABLISSEMENT de l'administrateur connecté.
 * Même réponse (404) si l'objet n'existe pas ou s'il appartient à un autre établissement :
 * on ne révèle jamais l'existence des données d'une autre école.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IntrouvableException extends RuntimeException {

	public IntrouvableException(String quoi) {
		super(quoi + " introuvable");
	}

}
