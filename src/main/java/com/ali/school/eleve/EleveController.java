package com.ali.school.eleve;

import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.paiement.CalculSolde;
import com.ali.school.paiement.LignePaiement;
import com.ali.school.paiement.ModePaiement;
import com.ali.school.paiement.OperateurMobileMoney;
import com.ali.school.paiement.PaiementService;
import com.ali.school.securite.EtablissementCourant;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class EleveController {

	private final InscriptionService service;

	private final AnneeScolaireService annees;

	private final ClasseService classes;

	private final PaiementService paiements;

	private final CalculSolde calculSolde;

	private final EtablissementCourant etablissement;

	private final Clock horloge;

	EleveController(InscriptionService service, AnneeScolaireService annees, ClasseService classes,
			PaiementService paiements, CalculSolde calculSolde, EtablissementCourant etablissement, Clock horloge) {
		this.service = service;
		this.annees = annees;
		this.classes = classes;
		this.paiements = paiements;
		this.calculSolde = calculSolde;
		this.etablissement = etablissement;
		this.horloge = horloge;
	}

	/** Liste : classes de l'année en cours avec leurs effectifs, élèves d'une classe, recherche. */
	@GetMapping("/eleves")
	String liste(@RequestParam(required = false) Long classeId, @RequestParam(required = false) String q,
			Model model) {
		Long etablissementId = etablissement.id();
		AnneeScolaire annee = annees.anneeEnCours(etablissementId).orElse(null);
		model.addAttribute("annee", annee);
		if (annee != null) {
			model.addAttribute("classes", classes.lister(etablissementId, annee.getId()));
			model.addAttribute("effectifs", service.effectifs(etablissementId, annee.getId()));
		}
		if (classeId != null) {
			model.addAttribute("classe", classes.trouver(etablissementId, classeId));
			model.addAttribute("eleves", service.elevesDeLaClasse(etablissementId, classeId));
		}
		ajouterResultats(etablissementId, q, model);
		return "eleve/liste";
	}

	/** Recherche instantanée (htmx) : renvoie seulement le tableau des résultats. */
	@GetMapping("/eleves/recherche")
	String recherche(@RequestParam(required = false) String q, Model model) {
		ajouterResultats(etablissement.id(), q, model);
		return "eleve/liste :: resultats";
	}

	private void ajouterResultats(Long etablissementId, String q, Model model) {
		List<Eleve> resultats = service.rechercher(etablissementId, q);
		model.addAttribute("q", q);
		model.addAttribute("resultats", resultats);
		model.addAttribute("classesActuelles", service.classesActuelles(etablissementId, resultats));
	}

	@GetMapping("/eleves/nouveau")
	String nouveau(@RequestParam(required = false) Long classeId, Model model) {
		EleveForm form = new EleveForm();
		form.setClasseId(classeId);
		return formulaireInscription(form, model);
	}

	@PostMapping("/eleves")
	String inscrire(@ModelAttribute("eleve") EleveForm form, BindingResult saisie, Model model,
			RedirectAttributes redirection) {
		if (saisie.hasErrors()) {
			model.addAttribute("erreur", "Un champ est mal rempli (vérifiez la date de naissance).");
			return formulaireInscription(form, model);
		}
		try {
			Inscription inscription = service.inscrireNouvelEleve(etablissement.id(), form.identite(), form.getClasseId());
			redirection.addFlashAttribute("succes", "Élève inscrit(e).");
			return "redirect:/eleves/" + inscription.getEleveId();
		}
		catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return formulaireInscription(form, model);
		}
	}

	private String formulaireInscription(EleveForm form, Model model) {
		Long etablissementId = etablissement.id();
		AnneeScolaire annee = annees.anneeEnCours(etablissementId).orElse(null);
		model.addAttribute("eleve", form);
		model.addAttribute("annee", annee);
		model.addAttribute("classes", annee == null ? List.of() : classes.lister(etablissementId, annee.getId()));
		model.addAttribute("modification", false);
		return "eleve/formulaire";
	}

	@GetMapping("/eleves/{id}")
	String fiche(@PathVariable Long id, Model model) {
		Long etablissementId = etablissement.id();
		Eleve eleve = service.trouverEleve(etablissementId, id);
		List<InscriptionDetail> inscriptions = service.inscriptionsDeLEleve(etablissementId, id);
		AnneeScolaire annee = annees.anneeEnCours(etablissementId).orElse(null);
		model.addAttribute("eleve", eleve);
		model.addAttribute("inscriptions", inscriptions);
		model.addAttribute("annee", annee);
		model.addAttribute("inscritCetteAnnee", inscriptions.stream().anyMatch(InscriptionDetail::anneeEnCours));
		model.addAttribute("classesAnneeEnCours",
				annee == null ? List.<Classe>of() : classes.lister(etablissementId, annee.getId()));
		// US5 / US7 : soldes de chaque année et historique des paiements
		model.addAttribute("soldes", calculSolde.soldesDeLEleve(etablissementId, id));
		model.addAttribute("paiementsParInscription", paiements.paiementsDeLEleve(etablissementId, id).stream()
			.collect(Collectors.groupingBy(LignePaiement::inscriptionId)));
		model.addAttribute("modes", ModePaiement.values());
		model.addAttribute("operateurs", OperateurMobileMoney.values());
		model.addAttribute("aujourdhui", LocalDate.now(horloge));
		return "eleve/fiche";
	}

	@GetMapping("/eleves/{id}/modifier")
	String modifier(@PathVariable Long id, Model model) {
		Eleve eleve = service.trouverEleve(etablissement.id(), id);
		return formulaireModification(eleve, EleveForm.depuis(eleve), model);
	}

	@PostMapping("/eleves/{id}/modifier")
	String enregistrerModification(@PathVariable Long id, @ModelAttribute("eleve") EleveForm form,
			BindingResult saisie, Model model, RedirectAttributes redirection) {
		Long etablissementId = etablissement.id();
		Eleve eleve = service.trouverEleve(etablissementId, id);
		if (saisie.hasErrors()) {
			model.addAttribute("erreur", "Un champ est mal rempli (vérifiez la date de naissance).");
			return formulaireModification(eleve, form, model);
		}
		try {
			service.modifierIdentite(etablissementId, id, form.identite());
			redirection.addFlashAttribute("succes", "Fiche de l'élève modifiée.");
			return "redirect:/eleves/" + id;
		}
		catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return formulaireModification(eleve, form, model);
		}
	}

	private String formulaireModification(Eleve eleve, EleveForm form, Model model) {
		model.addAttribute("eleve", form);
		model.addAttribute("eleveId", eleve.getId());
		model.addAttribute("matricule", eleve.getMatricule());
		model.addAttribute("modification", true);
		return "eleve/formulaire";
	}

	@PostMapping("/eleves/{id}/inscriptions")
	String reinscrire(@PathVariable Long id, @RequestParam(required = false) Long classeId,
			RedirectAttributes redirection) {
		try {
			service.reinscrire(etablissement.id(), id, classeId);
			redirection.addFlashAttribute("succes", "Élève réinscrit(e) pour l'année en cours.");
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/eleves/" + id;
	}

	@PostMapping("/inscriptions/{id}/classe")
	String changerDeClasse(@PathVariable Long id, @RequestParam(required = false) Long classeId,
			RedirectAttributes redirection) {
		Long etablissementId = etablissement.id();
		Inscription inscription = service.trouverInscription(etablissementId, id);
		try {
			if (classeId == null) {
				throw new RegleMetierException("Choisissez une classe.");
			}
			service.changerDeClasse(etablissementId, id, classeId);
			redirection.addFlashAttribute("succes", "Classe modifiée.");
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/eleves/" + inscription.getEleveId();
	}

}
