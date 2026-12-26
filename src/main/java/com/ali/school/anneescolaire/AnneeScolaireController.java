package com.ali.school.anneescolaire;

import com.ali.school.classe.ClasseService;
import com.ali.school.classe.Classe;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.frais.FraisClasseService;
import com.ali.school.securite.EtablissementCourant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class AnneeScolaireController {

	private final AnneeScolaireService service;

	private final ClasseService classes;

	private final FraisClasseService frais;

	private final EtablissementCourant etablissement;

	AnneeScolaireController(AnneeScolaireService service, ClasseService classes, FraisClasseService frais,
			EtablissementCourant etablissement) {
		this.service = service;
		this.classes = classes;
		this.frais = frais;
		this.etablissement = etablissement;
	}

	@GetMapping("/annees")
	String liste(Model model) {
		model.addAttribute("annees", service.lister(etablissement.id()));
		return "anneescolaire/liste";
	}

	@PostMapping("/annees")
	String creer(@RequestParam String libelle,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
			RedirectAttributes redirection) {
		try {
			AnneeScolaire annee = service.creer(etablissement.id(), libelle, dateDebut, dateFin);
			redirection.addFlashAttribute("succes", "Année « " + annee.getLibelle() + " » créée.");
			return "redirect:/annees/" + annee.getId();
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
			return "redirect:/annees";
		}
	}

	@GetMapping("/annees/{id}")
	String detail(@PathVariable Long id, Model model) {
		Long etablissementId = etablissement.id();
		model.addAttribute("annee", service.trouver(etablissementId, id));
		List<Classe> classesDeLAnnee = classes.lister(etablissementId, id);
		model.addAttribute("classes", classesDeLAnnee);
		model.addAttribute("frais",
				frais.fraisDesClasses(etablissementId, classesDeLAnnee.stream().map(Classe::getId).toList()));
		return "anneescolaire/detail";
	}

	@PostMapping("/annees/{id}/en-cours")
	String definirEnCours(@PathVariable Long id, RedirectAttributes redirection) {
		service.definirEnCours(etablissement.id(), id);
		redirection.addFlashAttribute("succes", "Année en cours modifiée.");
		return "redirect:/annees";
	}

}
