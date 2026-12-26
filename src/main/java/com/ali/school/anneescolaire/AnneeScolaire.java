package com.ali.school.anneescolaire;

import com.ali.school.commun.RegleMetierException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** Une année scolaire d'un établissement (ex. « 2026-2027 »). */
@Entity
public class AnneeScolaire {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private String libelle;

	private LocalDate dateDebut;

	private LocalDate dateFin;

	private boolean enCours;

	protected AnneeScolaire() {
		// pour JPA
	}

	public AnneeScolaire(Long etablissementId, String libelle, LocalDate dateDebut, LocalDate dateFin) {
		if (libelle == null || libelle.isBlank()) {
			throw new RegleMetierException("Le libellé de l'année est obligatoire (ex. 2026-2027).");
		}
		if (libelle.trim().length() > 20) {
			throw new RegleMetierException("Le libellé de l'année ne doit pas dépasser 20 caractères.");
		}
		if (dateDebut == null || dateFin == null) {
			throw new RegleMetierException("Les dates de début et de fin sont obligatoires.");
		}
		// R3
		if (!dateFin.isAfter(dateDebut)) {
			throw new RegleMetierException("La date de fin doit être après la date de début.");
		}
		this.etablissementId = etablissementId;
		this.libelle = libelle.trim();
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
		this.enCours = false;
	}

	void marquerEnCours() {
		this.enCours = true;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public String getLibelle() {
		return libelle;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public boolean isEnCours() {
		return enCours;
	}

}
