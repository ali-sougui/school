package com.ali.school.securite;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Compte d'un administrateur. Appartient à un seul établissement.
 * Créé et désactivé par script en v1 (décision D1) : pas de setter.
 */
@Entity
public class Utilisateur {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private String identifiant;

	private String motDePasseHache;

	private String nomComplet;

	private boolean actif;

	protected Utilisateur() {
		// pour JPA
	}

	void changerMotDePasse(String nouveauHache) {
		this.motDePasseHache = nouveauHache;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public String getIdentifiant() {
		return identifiant;
	}

	public String getMotDePasseHache() {
		return motDePasseHache;
	}

	public String getNomComplet() {
		return nomComplet;
	}

	public boolean isActif() {
		return actif;
	}

}
