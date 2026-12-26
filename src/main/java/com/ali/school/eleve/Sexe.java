package com.ali.school.eleve;

public enum Sexe {

	F("Fille"), M("Garçon");

	private final String libelle;

	Sexe(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
