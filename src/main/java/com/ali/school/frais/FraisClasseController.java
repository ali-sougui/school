package com.ali.school.frais;

import com.ali.school.classe.ClasseService;
import com.ali.school.commun.Fcfa;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.securite.EtablissementCourant;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class FraisClasseController {

	private final FraisClasseService service;

	private final ClasseService classes;

	private final EtablissementCourant etablissement;

	FraisClasseController(FraisClasseService service, ClasseService classes, EtablissementCourant etablissement) {
		this.service = service;
		this.classes = classes;
		this.etablissement = etablissement;
	}

	@PostMapping("/classes/{classeId}/frais")
	String fixer(@PathVariable Long classeId, @RequestParam String montantInscription,
			@RequestParam String montantScolarite, RedirectAttributes redirection) {
		Long etablissementId = etablissement.id();
		var classe = classes.trouver(etablissementId, classeId);
		try {
			service.fixer(etablissementId, classeId, Fcfa.parser(montantInscription), Fcfa.parser(montantScolarite));
			redirection.addFlashAttribute("succes", "Frais de « " + classe.getNom() + " » enregistrés.");
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", classe.getNom() + " : " + e.getMessage());
		}
		return "redirect:/annees/" + classe.getAnneeId();
	}

}
