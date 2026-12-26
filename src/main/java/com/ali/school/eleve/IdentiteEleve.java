package com.ali.school.eleve;

import java.time.LocalDate;

/** Ce que l'administrateur saisit sur un élève. Obligatoires (D6) : nom, prénom, sexe. */
public record IdentiteEleve(String nom, String prenom, Sexe sexe, LocalDate dateNaissance, String nomTuteur,
		String telephoneTuteur) {

}
