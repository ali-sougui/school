package com.ali.school.commun;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Numéros qui se suivent sans trou, par établissement (matricules, reçus).
 * Une seule requête atomique : PostgreSQL verrouille la ligne du compteur jusqu'à la fin de la
 * transaction appelante. Deux saisies simultanées attendent l'une l'autre : jamais le même numéro.
 * Si la transaction échoue, l'incrément est annulé avec elle : pas de trou.
 */
@Component
public class Compteurs {

	public static final String MATRICULE = "MATRICULE";

	public static final String RECU = "RECU";

	private final JdbcTemplate jdbc;

	Compteurs(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public long suivant(Long etablissementId, String compteur) {
		return jdbc.queryForObject("""
				INSERT INTO compteur (etablissement_id, nom, dernier_numero) VALUES (?, ?, 1)
				ON CONFLICT (etablissement_id, nom) DO UPDATE SET dernier_numero = compteur.dernier_numero + 1
				RETURNING dernier_numero
				""", Long.class, etablissementId, compteur);
	}

}
