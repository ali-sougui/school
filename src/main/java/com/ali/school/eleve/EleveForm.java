package com.ali.school.eleve;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Les champs du formulaire élève, tels que saisis (réaffichés si une règle n'est pas respectée). */
public class EleveForm {

	private String nom;

	private String prenom;

	private Sexe sexe;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dateNaissance;

	private String nomTuteur;

	private String telephoneTuteur;

	private Long classeId;

	static EleveForm depuis(Eleve eleve) {
		EleveForm form = new EleveForm();
		form.nom = eleve.getNom();
		form.prenom = eleve.getPrenom();
		form.sexe = eleve.getSexe();
		form.dateNaissance = eleve.getDateNaissance();
		form.nomTuteur = eleve.getNomTuteur();
		form.telephoneTuteur = eleve.getTelephoneTuteur();
		return form;
	}

	IdentiteEleve identite() {
		return new IdentiteEleve(nom, prenom, sexe, dateNaissance, nomTuteur, telephoneTuteur);
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public Sexe getSexe() {
		return sexe;
	}

	public void setSexe(Sexe sexe) {
		this.sexe = sexe;
	}

	public LocalDate getDateNaissance() {
		return dateNaissance;
	}

	public void setDateNaissance(LocalDate dateNaissance) {
		this.dateNaissance = dateNaissance;
	}

	public String getNomTuteur() {
		return nomTuteur;
	}

	public void setNomTuteur(String nomTuteur) {
		this.nomTuteur = nomTuteur;
	}

	public String getTelephoneTuteur() {
		return telephoneTuteur;
	}

	public void setTelephoneTuteur(String telephoneTuteur) {
		this.telephoneTuteur = telephoneTuteur;
	}

	public Long getClasseId() {
		return classeId;
	}

	public void setClasseId(Long classeId) {
		this.classeId = classeId;
	}

}
