package com.ali.school.paiement;

import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.HorlogeConfig;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.MontantEnLettres;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.etablissement.EtablissementRepository;
import com.ali.school.securite.EtablissementCourant;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** US6 : reçu imprimable d'un paiement. */
@Controller
class RecuController {

	private final PaiementService paiements;

	private final InscriptionService inscriptions;

	private final ClasseService classes;

	private final AnneeScolaireService annees;

	private final CalculSolde calculSolde;

	private final EtablissementRepository etablissements;

	private final EtablissementCourant etablissement;

	RecuController(PaiementService paiements, InscriptionService inscriptions, ClasseService classes,
			AnneeScolaireService annees, CalculSolde calculSolde, EtablissementRepository etablissements,
			EtablissementCourant etablissement) {
		this.paiements = paiements;
		this.inscriptions = inscriptions;
		this.classes = classes;
		this.annees = annees;
		this.calculSolde = calculSolde;
		this.etablissements = etablissements;
		this.etablissement = etablissement;
	}

	/**
	 * Le reçu. {@code ?nouveau} = impression juste après l'encaissement (original) ;
	 * sinon c'est une réimpression, marquée « DUPLICATA » (CA6.4).
	 */
	@GetMapping("/paiements/{id}/recu")
	String recu(@PathVariable Long id, @RequestParam(required = false) String nouveau, Model model) {
		Long etablissementId = etablissement.id();
		Paiement paiement = paiements.trouver(etablissementId, id); // 404 si autre école
		Inscription inscription = inscriptions.trouverInscription(etablissementId, paiement.getInscriptionId());
		Classe classe = classes.trouver(etablissementId, inscription.getClasseId());
		model.addAttribute("etablissement", etablissements.findById(etablissementId)
			.orElseThrow(() -> new IntrouvableException("Établissement")));
		LignePaiement ligne = paiements.ligne(etablissementId, id);
		model.addAttribute("paiement", ligne);
		model.addAttribute("annuleLe",
				ligne.annule() ? ligne.annuleLe().atZone(HorlogeConfig.FUSEAU).toLocalDate() : null);
		model.addAttribute("saisiLe", paiement.getSaisiLe().atZone(HorlogeConfig.FUSEAU).toLocalDateTime());
		model.addAttribute("eleve", inscriptions.trouverEleve(etablissementId, inscription.getEleveId()));
		model.addAttribute("classe", classe);
		model.addAttribute("annee", annees.trouver(etablissementId, inscription.getAnneeId()));
		model.addAttribute("solde", calculSolde.soldeDeLInscription(etablissementId, inscription.getId()));
		model.addAttribute("montantEnLettres", MontantEnLettres.pourRecu(paiement.getMontant()));
		model.addAttribute("duplicata", nouveau == null);
		model.addAttribute("titre", "Reçu n° " + Recus.numero(paiement.getNumeroRecu()));
		return "paiement/recu";
	}

}
