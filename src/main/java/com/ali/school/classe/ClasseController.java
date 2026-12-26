package com.ali.school.classe;

import com.ali.school.commun.RegleMetierException;
import com.ali.school.securite.EtablissementCourant;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class ClasseController {

	private final ClasseService service;

	private final EtablissementCourant etablissement;

	ClasseController(ClasseService service, EtablissementCourant etablissement) {
		this.service = service;
		this.etablissement = etablissement;
	}

	@PostMapping("/annees/{anneeId}/classes")
	String creer(@PathVariable Long anneeId, @RequestParam String nom, RedirectAttributes redirection) {
		try {
			Classe classe = service.creer(etablissement.id(), anneeId, nom);
			redirection.addFlashAttribute("succes", "Classe « " + classe.getNom() + " » créée.");
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/annees/" + anneeId;
	}

}
