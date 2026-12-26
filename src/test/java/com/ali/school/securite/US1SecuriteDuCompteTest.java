package com.ali.school.securite;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import com.ali.school.TestIntegration;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Tests d'acceptation des compléments de sécurité d'US1 (CA1.7 à CA1.9). */
class US1SecuriteDuCompteTest extends TestIntegration {

	@Autowired
	TentativesConnexion tentatives;

	@AfterEach
	void debloquer() {
		tentatives.oublier("admin.a");
	}

	private org.springframework.test.web.servlet.ResultActions connexion(String motDePasse) throws Exception {
		return mockMvc.perform(formLogin("/connexion").user("identifiant", "admin.a").password("motDePasse", motDePasse));
	}

	@Test
	void US1_unAdministrateurChangeSonMotDePasse() throws Exception {
		mockMvc.perform(post("/mot-de-passe").with(user(adminA())).with(csrf())
				.param("ancien", "mot-de-passe-A").param("nouveau", "nouveau-secret-2027")
				.param("confirmation", "nouveau-secret-2027"))
			.andExpect(redirectedUrl("/connexion?motDePasseChange"));

		connexion("mot-de-passe-A").andExpect(unauthenticated());
		connexion("nouveau-secret-2027").andExpect(authenticated());
	}

	@Test
	void US1_leChangementDeMotDePasseExigeLAncienEtUnNouveauConfirmeDe8Caracteres() throws Exception {
		changer("faux", "nouveau-secret", "nouveau-secret", "actuel est incorrect");
		changer("mot-de-passe-A", "court", "court", "au moins 8");
		changer("mot-de-passe-A", "nouveau-secret", "autre-chose", "confirmation");
		changer("mot-de-passe-A", "mot-de-passe-A", "mot-de-passe-A", "différent");

		connexion("mot-de-passe-A").andExpect(authenticated());
	}

	private void changer(String ancien, String nouveau, String confirmation, String erreurAttendue) throws Exception {
		mockMvc.perform(post("/mot-de-passe").with(user(adminA())).with(csrf())
				.param("ancien", ancien).param("nouveau", nouveau).param("confirmation", confirmation))
			.andExpect(model().attribute("erreur", Matchers.containsString(erreurAttendue)));
	}

	@Test
	void US1_apresCinqEssaisRatesLaConnexionEstBloquee() throws Exception {
		for (int i = 0; i < 5; i++) {
			connexion("faux").andExpect(redirectedUrl("/connexion?erreur"));
		}
		// Même avec le bon mot de passe, c'est bloqué.
		connexion("mot-de-passe-A").andExpect(unauthenticated()).andExpect(redirectedUrl("/connexion?bloque"));

		mockMvc.perform(get("/connexion").param("bloque", ""))
			.andExpect(content().string(Matchers.containsString("Trop d'essais ratés")));

		// L'établissement B n'est pas touché.
		mockMvc.perform(formLogin("/connexion").user("identifiant", "admin.b").password("motDePasse", "mot-de-passe-B"))
			.andExpect(authenticated());
	}

	@Test
	void US1_uneConnexionReussieRemetLesEssaisAZero() throws Exception {
		for (int i = 0; i < 4; i++) {
			connexion("faux");
		}
		connexion("mot-de-passe-A").andExpect(authenticated());
		for (int i = 0; i < 4; i++) {
			connexion("faux");
		}
		connexion("mot-de-passe-A").andExpect(authenticated());
	}

}
