package com.ali.school.etablissement;

import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.paiement.ImpayesService;
import com.ali.school.securite.EtablissementCourant;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Page d'accueil après connexion : l'établissement de l'administrateur connecté et ses chiffres de l'année. */
@Controller
class AccueilController {

	private final AnneeScolaireService annees;

	private final ImpayesService impayes;

	private final EtablissementCourant etablissement;

	AccueilController(AnneeScolaireService annees, ImpayesService impayes, EtablissementCourant etablissement) {
		this.annees = annees;
		this.impayes = impayes;
		this.etablissement = etablissement;
	}

	@GetMapping("/")
	String accueil(Model model) {
		Long etablissementId = etablissement.id();
		annees.anneeEnCours(etablissementId).ifPresent(annee -> {
			model.addAttribute("anneeEnCours", annee);
			model.addAttribute("total", ImpayesService.total(impayes.syntheseAnnee(etablissementId, annee.getId())));
		});
		return "etablissement/accueil";
	}

}
