package com.ali.school.paiement;

/** Un élève qui doit encore de l'argent (liste des impayés d'une classe). */
public record LigneImpaye(Long eleveId, String matricule, String nom, String prenom, String telephoneTuteur,
		Solde solde) {

}
