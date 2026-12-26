package com.ali.school.etablissement;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Un établissement scolaire client. Seule entité sans {@code etablissementId} :
 * c'est elle que toutes les autres désignent.
 * Créé par script (décision D1), jamais par un écran en v1.
 */
@Entity
public class Etablissement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nom;

	private String ville;

	protected Etablissement() {
		// pour JPA
	}

	public Long getId() {
		return id;
	}

	public String getNom() {
		return nom;
	}

	public String getVille() {
		return ville;
	}

}
