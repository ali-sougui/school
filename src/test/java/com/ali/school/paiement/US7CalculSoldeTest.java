package com.ali.school.paiement;

import static com.ali.school.paiement.ScenarioPaiement.especes;
import static org.assertj.core.api.Assertions.assertThat;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.frais.FraisClasseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Tests du calcul du solde (R19, partie réservée à Ali). */
class US7CalculSoldeTest extends TestIntegration {

	@Autowired
	AnneeScolaireService annees;

	@Autowired
	ClasseService classes;

	@Autowired
	FraisClasseService frais;

	@Autowired
	InscriptionService inscriptions;

	@Autowired
	PaiementService paiements;

	@Autowired
	CalculSolde calculSolde;

	ScenarioPaiement scenario;

	AnneeScolaire annee;

	Classe cm2;

	Inscription fatime;

	Long adminAId;

	@BeforeEach
	void preparer() {
		scenario = new ScenarioPaiement(annees, classes, frais, inscriptions, jdbc);
		annee = scenario.annee(etablissementA);
		cm2 = scenario.classeA100000(etablissementA, annee, "CM2 A");
		fatime = scenario.eleve(etablissementA, cm2, "ABAKAR");
		adminAId = scenario.utilisateur("admin.a");
	}

	private Solde solde() {
		return calculSolde.soldeDeLInscription(etablissementA, fatime.getId());
	}

	@Test
	void US7_soldeEgalFraisMoinsPaiementsNonAnnules() {
		paiements.enregistrer(etablissementA, fatime.getId(), especes(30_000), adminAId);
		Paiement annule = paiements.enregistrer(etablissementA, fatime.getId(), especes(50_000), adminAId);
		paiements.annuler(etablissementA, annule.getId(), "Erreur", adminAId);
		paiements.enregistrer(etablissementA, fatime.getId(), especes(20_000), adminAId);

		assertThat(solde().totalDu()).isEqualTo(100_000);
		assertThat(solde().totalPaye()).isEqualTo(50_000);
		assertThat(solde().reste()).isEqualTo(50_000);
	}

	@Test
	void US7_sansPaiementLeResteEstLeTotalDu() {
		assertThat(solde().reste()).isEqualTo(100_000);
		assertThat(solde().estSolde()).isFalse();
	}

	@Test
	void US7_uneClasseSansFraisDoitZero() {
		Classe sansFrais = classes.creer(etablissementA, annee.getId(), "CM2 B");
		Inscription ali = scenario.eleve(etablissementA, sansFrais, "MAHAMAT");

		Solde solde = calculSolde.soldeDeLInscription(etablissementA, ali.getId());
		assertThat(solde.totalDu()).isZero();
		assertThat(solde.estSolde()).isTrue();
	}

	@Test
	void US7_modifierLesFraisChangeLeSolde() {
		paiements.enregistrer(etablissementA, fatime.getId(), especes(40_000), adminAId);

		frais.fixer(etablissementA, cm2.getId(), 10_000, 95_000);
		assertThat(solde().reste()).isEqualTo(65_000);

		// Si les frais baissent sous ce qui a été payé, le reste devient négatif : trop-perçu affiché.
		frais.fixer(etablissementA, cm2.getId(), 0, 30_000);
		assertThat(solde().reste()).isEqualTo(-10_000);
	}

	@Test
	void US7_leSoldeNeMelangePasLesElevesNiLesEtablissements() {
		Inscription ali = scenario.eleve(etablissementA, cm2, "MAHAMAT");
		paiements.enregistrer(etablissementA, ali.getId(), especes(70_000), adminAId);

		assertThat(solde().totalPaye()).isZero();
		assertThat(calculSolde.soldesDeLaClasse(etablissementA, cm2.getId())).hasSize(2);
		// Vu depuis l'établissement B, ces inscriptions n'existent pas.
		assertThat(calculSolde.soldesDeLaClasse(etablissementB, cm2.getId())).isEmpty();
		assertThat(calculSolde.soldesDeLEleve(etablissementB, fatime.getEleveId())).isEmpty();
	}

	@Test
	void US7_changerDeClasseAppliqueLesFraisDeLaNouvelleClasse() {
		Classe cm2b = classes.creer(etablissementA, annee.getId(), "CM2 B");
		frais.fixer(etablissementA, cm2b.getId(), 5_000, 75_000);

		inscriptions.changerDeClasse(etablissementA, fatime.getId(), cm2b.getId());

		assertThat(solde().totalDu()).isEqualTo(80_000);
	}

}
