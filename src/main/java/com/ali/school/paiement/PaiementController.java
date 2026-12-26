package com.ali.school.paiement;

import com.ali.school.commun.Fcfa;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.securite.EtablissementCourant;
import com.ali.school.securite.UtilisateurConnecte;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class PaiementController {

	private final PaiementService service;

	private final InscriptionService inscriptions;

	private final EtablissementCourant etablissement;

	PaiementController(PaiementService service, InscriptionService inscriptions, EtablissementCourant etablissement) {
		this.service = service;
		this.inscriptions = inscriptions;
		this.etablissement = etablissement;
	}

	@PostMapping("/inscriptions/{inscriptionId}/paiements")
	String enregistrer(@PathVariable Long inscriptionId, @RequestParam(required = false) String montant,
			@RequestParam(required = false) ModePaiement mode,
			@RequestParam(required = false) OperateurMobileMoney operateur,
			@RequestParam(required = false) String reference,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datePaiement,
			@AuthenticationPrincipal UtilisateurConnecte utilisateur, RedirectAttributes redirection) {
		Long etablissementId = etablissement.id();
		Inscription inscription = inscriptions.trouverInscription(etablissementId, inscriptionId); // 404 si autre école
		try {
			SaisiePaiement saisie = new SaisiePaiement(Fcfa.parser(montant), mode, operateur, reference, datePaiement);
			Paiement paiement = service.enregistrer(etablissementId, inscriptionId, saisie, utilisateur.getId());
			redirection.addFlashAttribute("succes", "Paiement de " + Fcfa.formatNombre(paiement.getMontant())
					+ " FCFA enregistré — reçu n° " + Recus.numero(paiement.getNumeroRecu()) + ".");
			// US6 : on arrive directement sur le reçu à imprimer (original).
			return "redirect:/paiements/" + paiement.getId() + "/recu?nouveau";
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/eleves/" + inscription.getEleveId();
	}

	@PostMapping("/paiements/{paiementId}/annulation")
	String annuler(@PathVariable Long paiementId, @RequestParam(required = false) String motif,
			@AuthenticationPrincipal UtilisateurConnecte utilisateur, RedirectAttributes redirection) {
		Long etablissementId = etablissement.id();
		Paiement paiement = service.trouver(etablissementId, paiementId); // 404 si autre école
		try {
			service.annuler(etablissementId, paiementId, motif, utilisateur.getId());
			redirection.addFlashAttribute("succes", "Reçu n° " + Recus.numero(paiement.getNumeroRecu()) + " annulé.");
		}
		catch (RegleMetierException e) {
			redirection.addFlashAttribute("erreur", e.getMessage());
		}
		Inscription inscription = inscriptions.trouverInscription(etablissementId, paiement.getInscriptionId());
		return "redirect:/eleves/" + inscription.getEleveId();
	}

}
