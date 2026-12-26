package com.ali.school.etablissement;

import com.ali.school.securite.UtilisateurConnecte;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Page d'accueil après connexion : l'établissement de l'administrateur connecté. */
@Controller
class AccueilController {

	@GetMapping("/")
	String accueil(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model model) {
		model.addAttribute("utilisateur", utilisateur);
		return "etablissement/accueil";
	}

}
