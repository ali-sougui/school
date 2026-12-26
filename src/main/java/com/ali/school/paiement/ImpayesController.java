package com.ali.school.paiement;

import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.securite.EtablissementCourant;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class ImpayesController {

	private final ImpayesService service;

	private final AnneeScolaireService annees;

	private final ClasseService classes;

	private final EtablissementCourant etablissement;

	ImpayesController(ImpayesService service, AnneeScolaireService annees, ClasseService classes,
			EtablissementCourant etablissement) {
		this.service = service;
		this.annees = annees;
		this.classes = classes;
		this.etablissement = etablissement;
	}

	/** Synthèse par classe : l'année en cours par défaut, ou une autre année choisie. */
	@GetMapping("/impayes")
	String synthese(@RequestParam(required = false) Long anneeId, Model model) {
		Long etablissementId = etablissement.id();
		AnneeScolaire annee = anneeId != null ? annees.trouver(etablissementId, anneeId)
				: annees.anneeEnCours(etablissementId).orElse(null);
		model.addAttribute("annee", annee);
		model.addAttribute("annees", annees.lister(etablissementId));
		if (annee != null) {
			List<SyntheseClasse> lignes = service.syntheseAnnee(etablissementId, annee.getId());
			model.addAttribute("lignes", lignes);
			model.addAttribute("total", ImpayesService.total(lignes));
		}
		return "paiement/impayes";
	}

	@GetMapping("/classes/{classeId}/impayes")
	String impayesDeLaClasse(@PathVariable Long classeId, Model model) {
		Long etablissementId = etablissement.id();
		Classe classe = classes.trouver(etablissementId, classeId);
		List<LigneImpaye> lignes = service.impayesDeLaClasse(etablissementId, classeId);
		model.addAttribute("classe", classe);
		model.addAttribute("annee", annees.trouver(etablissementId, classe.getAnneeId()));
		model.addAttribute("lignes", lignes);
		model.addAttribute("totalReste", lignes.stream().mapToLong(l -> l.solde().reste()).sum());
		return "paiement/impayes-classe";
	}

}
