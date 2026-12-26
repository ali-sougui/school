package com.ali.school.etablissement;

import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.securite.EtablissementCourant;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Page d'accueil après connexion : l'établissement de l'administrateur connecté. */
@Controller
class AccueilController {

	private final AnneeScolaireService annees;

	private final EtablissementCourant etablissement;

	AccueilController(AnneeScolaireService annees, EtablissementCourant etablissement) {
		this.annees = annees;
		this.etablissement = etablissement;
	}

	@GetMapping("/")
	String accueil(Model model) {
		model.addAttribute("anneeEnCours", annees.anneeEnCours(etablissement.id()).orElse(null));
		return "etablissement/accueil";
	}

}
