package com.ali.school.eleve;

import java.time.LocalDate;

/** Une année de scolarité d'un élève, pour sa fiche. */
public record InscriptionDetail(Long inscriptionId, Long anneeId, String annee, boolean anneeEnCours, Long classeId,
		String classe, LocalDate dateInscription) {

}
