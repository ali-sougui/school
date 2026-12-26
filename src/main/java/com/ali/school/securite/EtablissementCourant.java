package com.ali.school.securite;

/**
 * Donne l'établissement de l'administrateur connecté.
 * Tous les contrôleurs passent par ici : l'établissement ne vient JAMAIS de l'URL ni d'un formulaire (ADR 0005).
 */
public interface EtablissementCourant {

	Long id();

}
