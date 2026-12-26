package com.ali.school.anneescolaire;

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
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

/** Tests d'acceptation de US2 — Années scolaires et classes. */
class US2AnneesEtClassesTest extends TestIntegration {

	private static final LocalDate DEBUT = LocalDate.of(2026, 10, 1);

	private static final LocalDate FIN = LocalDate.of(2027, 6, 30);

	@Autowired
	AnneeScolaireService annees;

	@Autowired
	ClasseService classes;

	@Test
	void US2_lAdministrateurCreeUneAnneeDepuisLEcran() throws Exception {
		mockMvc.perform(post("/annees").with(user(adminA())).with(csrf())
				.param("libelle", "2026-2027").param("dateDebut", "2026-10-01").param("dateFin", "2027-06-30"))
			.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/annees").with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("2026-2027")))
			.andExpect(content().string(Matchers.containsString("En cours")));
	}

	@Test
	void US2_uneAnneeAvecDatesIncoherentesAfficheUneErreur() throws Exception {
		mockMvc.perform(post("/annees").with(user(adminA())).with(csrf())
				.param("libelle", "2026-2027").param("dateDebut", "2027-06-30").param("dateFin", "2026-10-01"))
			.andExpect(flash().attribute("erreur", Matchers.containsString("après la date de début")));
	}

	@Test
	void US2_deuxAnneesNePeuventPasAvoirLeMemeLibelle() {
		annees.creer(etablissementA, "2026-2027", DEBUT, FIN);

		assertThatThrownBy(() -> annees.creer(etablissementA, "2026-2027", DEBUT, FIN))
			.isInstanceOf(RegleMetierException.class);
		// La même année peut exister dans un autre établissement.
		annees.creer(etablissementB, "2026-2027", DEBUT, FIN);
	}

	@Test
	void US2_uneSeuleAnneeEnCoursParEtablissement() {
		AnneeScolaire premiere = annees.creer(etablissementA, "2025-2026", DEBUT.minusYears(1), FIN.minusYears(1));
		AnneeScolaire seconde = annees.creer(etablissementA, "2026-2027", DEBUT, FIN);
		annees.creer(etablissementB, "2026-2027", DEBUT, FIN);

		// La première année créée devient automatiquement « en cours ».
		assertThat(annees.exigerAnneeEnCours(etablissementA).getId()).isEqualTo(premiere.getId());

		annees.definirEnCours(etablissementA, seconde.getId());

		assertThat(annees.exigerAnneeEnCours(etablissementA).getId()).isEqualTo(seconde.getId());
		assertThat(annees.trouver(etablissementA, premiere.getId()).isEnCours()).isFalse();
		// L'autre établissement garde sa propre année en cours.
		assertThat(annees.anneeEnCours(etablissementB)).isPresent();

		// La base refuse aussi deux années en cours (filet de sécurité si le code se trompait).
		assertThatThrownBy(() -> jdbc.update("UPDATE annee_scolaire SET en_cours = TRUE WHERE etablissement_id = ?",
				etablissementA))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void US2_redefinirLAnneeDejaEnCoursLaLaisseEnCours() {
		AnneeScolaire annee = annees.creer(etablissementA, "2026-2027", DEBUT, FIN);

		annees.definirEnCours(etablissementA, annee.getId());

		assertThat(annees.exigerAnneeEnCours(etablissementA).getId()).isEqualTo(annee.getId());
	}

	@Test
	void US2_deuxClassesDeLaMemeAnneeNePeuventPasAvoirLeMemeNom() {
		AnneeScolaire annee = annees.creer(etablissementA, "2026-2027", DEBUT, FIN);
		AnneeScolaire suivante = annees.creer(etablissementA, "2027-2028", DEBUT.plusYears(1), FIN.plusYears(1));
		classes.creer(etablissementA, annee.getId(), "CM2 A");

		assertThatThrownBy(() -> classes.creer(etablissementA, annee.getId(), "cm2 a"))
			.isInstanceOf(RegleMetierException.class);
		// Le même nom est permis une autre année.
		classes.creer(etablissementA, suivante.getId(), "CM2 A");
	}

	@Test
	void US2_lAdministrateurCreeUneClasseDepuisLEcran() throws Exception {
		AnneeScolaire annee = annees.creer(etablissementA, "2026-2027", DEBUT, FIN);

		mockMvc.perform(post("/annees/{id}/classes", annee.getId()).with(user(adminA())).with(csrf())
				.param("nom", "CM2 A"))
			.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/annees/{id}", annee.getId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("CM2 A")));
	}

	@Test
	void US1_unAdminDeANeVoitJamaisLesAnneesEtClassesDeB() throws Exception {
		AnneeScolaire anneeB = annees.creer(etablissementB, "2030-2031", DEBUT, FIN);
		classes.creer(etablissementB, anneeB.getId(), "Terminale D");

		mockMvc.perform(get("/annees").with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.not(Matchers.containsString("2030-2031"))));
		mockMvc.perform(get("/annees/{id}", anneeB.getId()).with(user(adminA())))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/annees/{id}/classes", anneeB.getId()).with(user(adminA())).with(csrf())
				.param("nom", "Intrus"))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/annees/{id}/en-cours", anneeB.getId()).with(user(adminA())).with(csrf()))
			.andExpect(status().isNotFound());

		assertThatThrownBy(() -> classes.creer(etablissementA, anneeB.getId(), "Intrus"))
			.isInstanceOf(IntrouvableException.class);
		assertThat(jdbc.queryForObject("SELECT count(*) FROM classe WHERE nom = 'Intrus'", Integer.class)).isZero();
	}

}
