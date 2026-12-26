package com.ali.school;

import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base des tests d'intégration : vrai PostgreSQL (Testcontainers), application complète,
 * et deux établissements A et B tout neufs avant chaque test (pour vérifier l'isolation).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
public abstract class TestIntegration {

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected JdbcTemplate jdbc;

	@Autowired
	protected DataSource dataSource;

	@Autowired
	protected UserDetailsService userDetailsService;

	protected Long etablissementA;

	protected Long etablissementB;

	@BeforeEach
	void deuxEtablissementsNeufs() {
		// CASCADE vide aussi toutes les tables qui dépendent d'etablissement.
		jdbc.execute("TRUNCATE etablissement RESTART IDENTITY CASCADE");
		ScriptsSql.executer(dataSource, "creer-etablissement.sql", Map.of(
				"nom", "Lycée A", "ville", "N'Djamena",
				"identifiant", "admin.a", "nom_complet", "Admin A", "mot_de_passe", "mot-de-passe-A"));
		ScriptsSql.executer(dataSource, "creer-etablissement.sql", Map.of(
				"nom", "Collège B", "ville", "Moundou",
				"identifiant", "admin.b", "nom_complet", "Admin B", "mot_de_passe", "mot-de-passe-B"));
		etablissementA = jdbc.queryForObject("SELECT id FROM etablissement WHERE nom = 'Lycée A'", Long.class);
		etablissementB = jdbc.queryForObject("SELECT id FROM etablissement WHERE nom = 'Collège B'", Long.class);
	}

	protected UserDetails adminA() {
		return userDetailsService.loadUserByUsername("admin.a");
	}

	protected UserDetails adminB() {
		return userDetailsService.loadUserByUsername("admin.b");
	}

	protected Long idAnnee(Long etablissementId, String libelle) {
		return jdbc.queryForObject("SELECT id FROM annee_scolaire WHERE etablissement_id = ? AND libelle = ?",
				Long.class, etablissementId, libelle);
	}

}
