package com.ali.school.securite;

import com.ali.school.commun.RegleMetierException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class MotDePasseController {

	private final MotDePasseService service;

	MotDePasseController(MotDePasseService service) {
		this.service = service;
	}

	@GetMapping("/mot-de-passe")
	String formulaire() {
		return "securite/mot-de-passe";
	}

	/** Après le changement, on déconnecte : l'administrateur se reconnecte avec le nouveau mot de passe. */
	@PostMapping("/mot-de-passe")
	String changer(@RequestParam(required = false) String ancien, @RequestParam(required = false) String nouveau,
			@RequestParam(required = false) String confirmation, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
			Model model, HttpServletRequest requete, HttpServletResponse reponse) {
		try {
			service.changer(utilisateur.getEtablissementId(), utilisateur.getId(), ancien, nouveau, confirmation);
		}
		catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return "securite/mot-de-passe";
		}
		new SecurityContextLogoutHandler().logout(requete, reponse, SecurityContextHolder.getContext().getAuthentication());
		return "redirect:/connexion?motDePasseChange";
	}

}
