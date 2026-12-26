package com.ali.school.securite;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Met l'administrateur connecté à disposition de toutes les pages (en-tête : école, nom). */
@ControllerAdvice
class ModeleCommun {

	@ModelAttribute("utilisateur")
	UtilisateurConnecte utilisateur(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
		return utilisateur;
	}

}
