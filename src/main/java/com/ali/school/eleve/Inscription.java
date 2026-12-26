package com.ali.school.eleve;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/**
 * Un élève dans une classe, pour une année. Au plus une par élève et par année (R10).
 * Les paiements sont rattachés à l'inscription : chaque année a son propre solde.
 */
@Entity
public class Inscription {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private Long eleveId;

	private Long classeId;

	private Long anneeId;

	private LocalDate dateInscription;

	protected Inscription() {
		// pour JPA
	}

	Inscription(Long etablissementId, Long eleveId, Long classeId, Long anneeId, LocalDate dateInscription) {
		this.etablissementId = etablissementId;
		this.eleveId = eleveId;
		this.classeId = classeId;
		this.anneeId = anneeId;
		this.dateInscription = dateInscription;
	}

	void changerDeClasse(Long nouvelleClasseId) {
		this.classeId = nouvelleClasseId;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public Long getEleveId() {
		return eleveId;
	}

	public Long getClasseId() {
		return classeId;
	}

	public Long getAnneeId() {
		return anneeId;
	}

	public LocalDate getDateInscription() {
		return dateInscription;
	}

}
