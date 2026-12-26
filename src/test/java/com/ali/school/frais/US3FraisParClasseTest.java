package com.ali.school.frais;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import java.time.LocalDate;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

/** Tests d'acceptation de US3 — Frais par classe. */
class US3FraisParClasseTest extends TestIntegration {

	@Autowired
	AnneeScolaireService annees;

	@Autowired
	ClasseService classes;

	@Autowired
	FraisClasseService frais;

	AnneeScolaire annee;

	Classe cm2;

	@BeforeEach
	void uneClasse() {
		annee = annees.creer(etablissementA, "2026-2027", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
		cm2 = classes.creer(etablissementA, annee.getId(), "CM2 A");
	}

	@Test
	void US3_lAdministrateurFixeLesFraisDUneClasse() throws Exception {
		mockMvc.perform(post("/classes/{id}/frais", cm2.getId()).with(user(adminA())).with(csrf())
				.param("montantInscription", "10 000").param("montantScolarite", "90000"))
			.andExpect(status().is3xxRedirection());

		FraisClasse enregistres = frais.fraisDe(etablissementA, cm2.getId()).orElseThrow();
		assertThat(enregistres.getMontantInscription()).isEqualTo(10_000);
		assertThat(enregistres.getMontantScolarite()).isEqualTo(90_000);

		mockMvc.perform(get("/annees/{id}", annee.getId()).with(user(adminA())))
			.andExpect(content().string(Matchers.containsString("100\u00a0000\u00a0FCFA")));
	}

	@Test
	void US3_uneClasseSansFraisEstSignalee() throws Exception {
		mockMvc.perform(get("/annees/{id}", annee.getId()).with(user(adminA())))
			.andExpect(content().string(Matchers.containsString("Frais non fixés")));
	}

	@Test
	void US3_lesFraisPeuventEtreModifies() {
		frais.fixer(etablissementA, cm2.getId(), 10_000, 90_000);
		frais.fixer(etablissementA, cm2.getId(), 10_000, 95_000);

		assertThat(frais.fraisDe(etablissementA, cm2.getId()).orElseThrow().total()).isEqualTo(105_000);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM frais_classe", Integer.class)).isEqualTo(1);
	}

	@Test
	void US3_unMontantInvalideAfficheUneErreur() throws Exception {
		mockMvc.perform(post("/classes/{id}/frais", cm2.getId()).with(user(adminA())).with(csrf())
				.param("montantInscription", "10000,50").param("montantScolarite", "90000"))
			.andExpect(flash().attribute("erreur", Matchers.containsString("Montant invalide")));

		assertThat(frais.fraisDe(etablissementA, cm2.getId())).isEmpty();
	}

	@Test
	void US3_laBaseRefuseUnMontantNegatif() {
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO frais_classe (etablissement_id, classe_id, montant_inscription, montant_scolarite) VALUES (?, ?, -1, 0)",
				etablissementA, cm2.getId()))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void US1_unAdminDeBNePeutPasToucherAuxFraisDeA() throws Exception {
		frais.fixer(etablissementA, cm2.getId(), 10_000, 90_000);

		mockMvc.perform(post("/classes/{id}/frais", cm2.getId()).with(user(adminB())).with(csrf())
				.param("montantInscription", "0").param("montantScolarite", "0"))
			.andExpect(status().isNotFound());

		assertThat(frais.fraisDe(etablissementA, cm2.getId()).orElseThrow().total()).isEqualTo(100_000);
		assertThat(frais.fraisDe(etablissementB, cm2.getId())).isEmpty();
		// En base, impossible de rattacher des frais de B à une classe de A.
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO frais_classe (etablissement_id, classe_id, montant_inscription, montant_scolarite) VALUES (?, ?, 0, 0)",
				etablissementB, cm2.getId()))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

}
