package com.ali.school.classe;

import com.ali.school.commun.RegleMetierException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Une classe d'une année scolaire (ex. « CM2 A » en 2026-2027). */
@Entity
public class Classe {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private Long anneeId;

	private String nom;

	protected Classe() {
		// pour JPA
	}

	public Classe(Long etablissementId, Long anneeId, String nom) {
		if (nom == null || nom.isBlank()) {
			throw new RegleMetierException("Le nom de la classe est obligatoire.");
		}
		if (nom.trim().length() > 50) {
			throw new RegleMetierException("Le nom de la classe ne doit pas dépasser 50 caractères.");
		}
		this.etablissementId = etablissementId;
		this.anneeId = anneeId;
		this.nom = nom.trim();
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public Long getAnneeId() {
		return anneeId;
	}

	public String getNom() {
		return nom;
	}

}
