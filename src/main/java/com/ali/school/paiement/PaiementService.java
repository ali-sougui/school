package com.ali.school.paiement;

import com.ali.school.commun.Compteurs;
import com.ali.school.commun.Fcfa;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaiementService {

	private final PaiementRepository paiements;

	private final AnnulationPaiementRepository annulations;

	private final InscriptionService inscriptions;

	private final CalculSolde calculSolde;

	private final Compteurs compteurs;

	private final Clock horloge;

	PaiementService(PaiementRepository paiements, AnnulationPaiementRepository annulations,
			InscriptionService inscriptions, CalculSolde calculSolde, Compteurs compteurs, Clock horloge) {
		this.paiements = paiements;
		this.annulations = annulations;
		this.inscriptions = inscriptions;
		this.calculSolde = calculSolde;
		this.compteurs = compteurs;
		this.horloge = horloge;
	}

	/**
	 * Enregistre un paiement (US5) et lui donne son numéro de reçu (US6), dans UNE transaction :
	 * 1. contrôle de la saisie (R11, R12, R13) ;
	 * 2. verrou sur l'inscription : deux encaissements simultanés pour le même élève passent l'un après l'autre ;
	 * 3. refus si le montant dépasse le reste à payer (R16, décision D3) ;
	 * 4. numéro de reçu suivant de l'établissement (R17), puis INSERT.
	 */
	@Transactional
	public Paiement enregistrer(Long etablissementId, Long inscriptionId, SaisiePaiement saisie, Long utilisateurId) {
		SaisiePaiement verifiee = saisie.verifier(LocalDate.now(horloge));
		Inscription inscription = inscriptions.verrouillerInscription(etablissementId, inscriptionId);
		long reste = calculSolde.soldeDeLInscription(etablissementId, inscription.getId()).reste();
		if (reste <= 0) {
			throw new RegleMetierException("Rien à payer : les frais de cette année sont déjà réglés.");
		}
		if (verifiee.montant() > reste) {
			throw new RegleMetierException("Le montant (" + Fcfa.formatNombre(verifiee.montant())
					+ " FCFA) dépasse le reste à payer (" + Fcfa.formatNombre(reste) + " FCFA).");
		}
		long numeroRecu = compteurs.suivant(etablissementId, Compteurs.RECU);
		return paiements.save(new Paiement(etablissementId, inscription.getId(), numeroRecu, verifiee,
				Instant.now(horloge), utilisateurId));
	}

	/** Annule un paiement par une écriture séparée (R15, ADR 0004). Le paiement lui-même n'est pas touché. */
	@Transactional
	public AnnulationPaiement annuler(Long etablissementId, Long paiementId, String motif, Long utilisateurId) {
		Paiement paiement = trouver(etablissementId, paiementId);
		if (annulations.existsByEtablissementIdAndPaiementId(etablissementId, paiement.getId())) {
			throw new RegleMetierException("Le reçu n° " + paiement.getNumeroRecu() + " est déjà annulé.");
		}
		return annulations.save(
				new AnnulationPaiement(etablissementId, paiement.getId(), motif, Instant.now(horloge), utilisateurId));
	}

	@Transactional(readOnly = true)
	public Paiement trouver(Long etablissementId, Long paiementId) {
		return paiements.findByEtablissementIdAndId(etablissementId, paiementId)
			.orElseThrow(() -> new IntrouvableException("Paiement"));
	}

	@Transactional(readOnly = true)
	public LignePaiement ligne(Long etablissementId, Long paiementId) {
		return paiements.lignePaiement(etablissementId, paiementId)
			.orElseThrow(() -> new IntrouvableException("Paiement"));
	}

	@Transactional(readOnly = true)
	public List<LignePaiement> paiementsDeLEleve(Long etablissementId, Long eleveId) {
		return paiements.paiementsDeLEleve(etablissementId, eleveId);
	}

}
