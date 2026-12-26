package com.ali.school.paiement;

import static com.ali.school.paiement.ScenarioPaiement.especes;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.frais.FraisClasseService;
import java.time.LocalDate;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Tests d'acceptation de US6 — Reçu imprimable numéroté. */
class US6RecuTest extends TestIntegration {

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

	Inscription fatime;

	Long adminAId;

	@BeforeEach
	void preparer() {
		ScenarioPaiement scenario = new ScenarioPaiement(annees, classes, frais, inscriptions, jdbc);
		AnneeScolaire annee = scenario.annee(etablissementA);
		Classe cm2 = scenario.classeA100000(etablissementA, annee, "CM2 A");
		fatime = scenario.eleve(etablissementA, cm2, "ABAKAR");
		adminAId = scenario.utilisateur("admin.a");
	}

	@Test
	void US6_apresUnPaiementOnArriveSurLeRecuAImprimer() throws Exception {
		mockMvc.perform(post("/inscriptions/{id}/paiements", fatime.getId()).with(user(adminA())).with(csrf())
				.param("montant", "60000").param("mode", "ESPECES").param("datePaiement", LocalDate.now().toString()))
			.andExpect(redirectedUrlPattern("/paiements/*/recu?nouveau"));
	}

	@Test
	void US6_leRecuAfficheToutesLesInformationsDuPaiement() throws Exception {
		Paiement paiement = paiements.enregistrer(etablissementA, fatime.getId(),
				new SaisiePaiement(60_000, ModePaiement.MOBILE_MONEY, OperateurMobileMoney.MOOV_MONEY, "MM-123",
						LocalDate.now(java.time.ZoneId.of("Africa/Ndjamena"))),
				adminAId);

		mockMvc.perform(get("/paiements/{id}/recu", paiement.getId()).param("nouveau", "").with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.allOf(
					Matchers.containsString("Lycée A"),
					Matchers.containsString("000001"),
					Matchers.containsString("ABAKAR"),
					Matchers.containsString("2026-0001"),
					Matchers.containsString("CM2 A"),
					Matchers.containsString("60\u00a0000\u00a0FCFA"),
					Matchers.containsString("Soixante mille francs CFA"),
					Matchers.containsString("Moov Money"),
					Matchers.containsString("MM-123"),
					Matchers.containsString("40\u00a0000\u00a0FCFA"),
					Matchers.containsString("Admin A"))))
			.andExpect(content().string(Matchers.not(Matchers.containsString("DUPLICATA"))))
			.andExpect(content().string(Matchers.not(Matchers.containsString("ANNULÉ"))));
	}

	@Test
	void US6_uneReimpressionPorteLaMentionDuplicata() throws Exception {
		Paiement paiement = paiements.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId);

		mockMvc.perform(get("/paiements/{id}/recu", paiement.getId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("DUPLICATA")));
	}

	@Test
	void US6_leRecuDUnPaiementAnnuleAfficheAnnule() throws Exception {
		Paiement paiement = paiements.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId);
		paiements.annuler(etablissementA, paiement.getId(), "Saisi deux fois", adminAId);

		mockMvc.perform(get("/paiements/{id}/recu", paiement.getId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("ANNULÉ")))
			.andExpect(content().string(Matchers.containsString("Saisi deux fois")));
	}

	@Test
	void US1_unAdminDeBNeVoitPasLesRecusDeA() throws Exception {
		Paiement paiement = paiements.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId);

		mockMvc.perform(get("/paiements/{id}/recu", paiement.getId()).with(user(adminB())))
			.andExpect(status().isNotFound());
	}

}
