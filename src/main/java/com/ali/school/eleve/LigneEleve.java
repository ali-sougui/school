package com.ali.school.eleve;

/** Une ligne de la liste des élèves d'une classe. */
public record LigneEleve(Long eleveId, String matricule, String nom, String prenom, Sexe sexe, String telephoneTuteur,
		Long inscriptionId) {

}
