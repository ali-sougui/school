package com.ali.school.paiement;

import static com.ali.school.paiement.ScenarioPaiement.especes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.frais.FraisClasseService;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Tests d'acceptation de US7 — Solde par élève et impayés par classe. */
class US7ImpayesTest extends TestIntegration {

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
	ImpayesService impayes;

	ScenarioPaiement scenario;

	AnneeScolaire annee;

	Classe cm2;

	Inscription abakar;

	Inscription mahamat;

	Inscription oumar;

	Long adminAId;

	/** CM2 A à 100 000 : ABAKAR a payé 60 000, MAHAMAT rien, OUMAR tout. */
	@BeforeEach
	void uneClasseAvecTroisSituations() {
		scenario = new ScenarioPaiement(annees, classes, frais, inscriptions, jdbc);
		annee = scenario.annee(etablissementA);
		cm2 = scenario.classeA100000(etablissementA, annee, "CM2 A");
		adminAId = scenario.utilisateur("admin.a");
		abakar = scenario.eleve(etablissementA, cm2, "ABAKAR");
		mahamat = scenario.eleve(etablissementA, cm2, "MAHAMAT");
		oumar = scenario.eleve(etablissementA, cm2, "OUMAR");
		paiements.enregistrer(etablissementA, abakar.getId(), especes(60_000), adminAId);
		paiements.enregistrer(etablissementA, oumar.getId(), especes(100_000), adminAId);
	}

	@Test
	void US7_lesImpayesListentLesSoldesPositifsDuPlusGrandAuPlusPetit() {
		List<LigneImpaye> lignes = impayes.impayesDeLaClasse(etablissementA, cm2.getId());

		assertThat(lignes).extracting(LigneImpaye::nom).containsExactly("MAHAMAT", "ABAKAR");
		assertThat(lignes).extracting(l -> l.solde().reste()).containsExactly(100_000L, 40_000L);
	}

	@Test
	void US7_unPaiementAnnuleRevientDansLesImpayes() {
		Long paiementOumar = jdbc.queryForObject("SELECT id FROM paiement WHERE inscription_id = ?", Long.class,
				oumar.getId());
		paiements.annuler(etablissementA, paiementOumar, "Chèque refusé", adminAId);

		assertThat(impayes.impayesDeLaClasse(etablissementA, cm2.getId())).extracting(LigneImpaye::nom)
			.containsExactly("MAHAMAT", "OUMAR", "ABAKAR");
	}

	@Test
	void US7_laPageDesImpayesDUneClasseAfficheLesMontantsEtLeTotal() throws Exception {
		mockMvc.perform(get("/classes/{id}/impayes", cm2.getId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.stringContainsInOrder("MAHAMAT", "ABAKAR")))
			.andExpect(content().string(Matchers.not(Matchers.containsString("OUMAR"))))
			.andExpect(content().string(Matchers.containsString("140\u00a0000\u00a0FCFA")));
	}

	@Test
	void US7_laSyntheseDonneLesTotauxParClasse() throws Exception {
		Classe cm2b = scenario.classeA100000(etablissementA, annee, "CM2 B");
		scenario.eleve(etablissementA, cm2b, "DJIMET");

		List<SyntheseClasse> lignes = impayes.syntheseAnnee(etablissementA, annee.getId());
		SyntheseClasse total = ImpayesService.total(lignes);

		assertThat(lignes).hasSize(2);
		assertThat(lignes.get(0).totalDu()).isEqualTo(300_000);
		assertThat(lignes.get(0).totalPaye()).isEqualTo(160_000);
		assertThat(lignes.get(0).resteARecouvrer()).isEqualTo(140_000);
		assertThat(lignes.get(0).elevesAvecImpaye()).isEqualTo(2);
		assertThat(total.effectif()).isEqualTo(4);
		assertThat(total.resteARecouvrer()).isEqualTo(240_000);

		mockMvc.perform(get("/impayes").with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("240\u00a0000\u00a0FCFA")));
		mockMvc.perform(get("/").with(user(adminA())))
			.andExpect(content().string(Matchers.containsString("240\u00a0000\u00a0FCFA")))
			.andExpect(content().string(Matchers.containsString("160\u00a0000\u00a0FCFA")));
	}

	@Test
	void US7_unTropPercuNeCompensePasLaDetteDUnAutre() {
		frais.fixer(etablissementA, cm2.getId(), 0, 50_000); // OUMAR a payé 100 000 : trop-perçu de 50 000

		SyntheseClasse synthese = impayes.syntheseAnnee(etablissementA, annee.getId()).get(0);

		// MAHAMAT doit 50 000, ABAKAR a payé 60 000 (trop-perçu 10 000), OUMAR trop-perçu 50 000.
		assertThat(synthese.resteARecouvrer()).isEqualTo(50_000);
		assertThat(synthese.elevesAvecImpaye()).isEqualTo(1);
	}

	@Test
	void US7_laFicheEleveMontreTotalDuPayeResteEtHistorique() throws Exception {
		mockMvc.perform(get("/eleves/{id}", abakar.getEleveId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.stringContainsInOrder(
					"Total dû", "100\u00a0000\u00a0FCFA", "Payé", "60\u00a0000\u00a0FCFA", "Reste à payer",
					"40\u00a0000\u00a0FCFA")))
			.andExpect(content().string(Matchers.containsString("000001")));
	}

	@Test
	void US1_unAdminDeBNeVoitPasLesImpayesDeA() throws Exception {
		mockMvc.perform(get("/classes/{id}/impayes", cm2.getId()).with(user(adminB())))
			.andExpect(status().isNotFound());
		mockMvc.perform(get("/impayes").param("anneeId", annee.getId().toString()).with(user(adminB())))
			.andExpect(status().isNotFound());
		mockMvc.perform(get("/impayes").with(user(adminB())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.not(Matchers.containsString("CM2 A"))));
	}

}
