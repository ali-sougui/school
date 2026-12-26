package com.ali.school.securite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.ScriptsSql;
import com.ali.school.TestcontainersConfiguration;
import java.util.Map;
import javax.sql.DataSource;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/** Tests d'acceptation de US1 — Connexion d'un administrateur à son établissement. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class US1ConnexionTest {

	private static final String MOT_DE_PASSE_A = "mot-de-passe-A";

	@Autowired
	MockMvc mockMvc;

	@Autowired
	DataSource dataSource;

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	UserDetailsService userDetailsService;

	@BeforeEach
	void deuxEtablissements() {
		jdbc.execute("TRUNCATE utilisateur, etablissement RESTART IDENTITY CASCADE");
		// Les comptes sont créés avec le vrai script d'exploitation (décision D1).
		ScriptsSql.executer(dataSource, "creer-etablissement.sql", Map.of(
				"nom", "Lycée A", "ville", "N'Djamena",
				"identifiant", "admin.a", "nom_complet", "Admin A", "mot_de_passe", MOT_DE_PASSE_A));
		ScriptsSql.executer(dataSource, "creer-etablissement.sql", Map.of(
				"nom", "Collège B", "ville", "Moundou",
				"identifiant", "admin.b", "nom_complet", "Admin B", "mot_de_passe", "mot-de-passe-B"));
	}

	@Test
	void US1_unAdministrateurSeConnecteAvecSonMotDePasse() throws Exception {
		mockMvc.perform(formLogin("/connexion")
				.user("identifiant", "admin.a")
				.password("motDePasse", MOT_DE_PASSE_A))
			.andExpect(authenticated().withUsername("admin.a"))
			.andExpect(redirectedUrl("/"));
	}

	@Test
	void US1_unMauvaisMotDePasseAfficheUnMessageGenerique() throws Exception {
		mockMvc.perform(formLogin("/connexion")
				.user("identifiant", "admin.a")
				.password("motDePasse", "faux"))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/connexion?erreur"));

		// Identifiant inconnu : exactement le même retour (on ne révèle pas qu'un compte existe).
		mockMvc.perform(formLogin("/connexion")
				.user("identifiant", "inconnu")
				.password("motDePasse", MOT_DE_PASSE_A))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/connexion?erreur"));

		mockMvc.perform(get("/connexion").param("erreur", ""))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Identifiant ou mot de passe incorrect.")));
	}

	@Test
	void US1_unCompteDesactiveNePeutPasSeConnecter() throws Exception {
		jdbc.update("UPDATE utilisateur SET actif = FALSE WHERE identifiant = 'admin.a'");

		mockMvc.perform(formLogin("/connexion")
				.user("identifiant", "admin.a")
				.password("motDePasse", MOT_DE_PASSE_A))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/connexion?erreur"));
	}

	@Test
	void US1_unePageProtegeeRedirigeVersLaConnexion() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/connexion"));
	}

	@Test
	void US1_laPageDeConnexionEstAccessibleSansEtreConnecte() throws Exception {
		mockMvc.perform(get("/connexion"))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Se connecter")));
	}

	@Test
	void US1_leMotDePasseEstStockeHache() {
		String stocke = jdbc.queryForObject(
				"SELECT mot_de_passe_hache FROM utilisateur WHERE identifiant = 'admin.a'", String.class);

		assertThat(stocke).startsWith("{bcrypt}$2").doesNotContain(MOT_DE_PASSE_A);
		// Le hachage produit par PostgreSQL (pgcrypto) est bien reconnu par Spring Security.
		assertThat(passwordEncoder.matches(MOT_DE_PASSE_A, stocke)).isTrue();
	}

	@Test
	void US1_unAdminDeANeVoitJamaisLesDonneesDeB() throws Exception {
		var adminA = userDetailsService.loadUserByUsername("admin.a");

		mockMvc.perform(get("/").with(user(adminA)))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Lycée A")))
			.andExpect(content().string(Matchers.not(Matchers.containsString("Collège B"))));
	}

}
