package com.ali.school.paiement;

import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.eleve.IdentiteEleve;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.eleve.Sexe;
import com.ali.school.frais.FraisClasseService;
import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;

/** Prépare une année, une classe à 100 000 FCFA (10 000 + 90 000) et des élèves inscrits, pour les tests. */
record ScenarioPaiement(AnneeScolaireService annees, ClasseService classes, FraisClasseService frais,
		InscriptionService inscriptions, JdbcTemplate jdbc) {

	static final long TOTAL_DU = 100_000;

	AnneeScolaire annee(Long etablissementId) {
		return annees.creer(etablissementId, "2026-2027", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
	}

	Classe classeA100000(Long etablissementId, AnneeScolaire annee, String nom) {
		Classe classe = classes.creer(etablissementId, annee.getId(), nom);
		frais.fixer(etablissementId, classe.getId(), 10_000, 90_000);
		return classe;
	}

	Inscription eleve(Long etablissementId, Classe classe, String nom) {
		return inscriptions.inscrireNouvelEleve(etablissementId,
				new IdentiteEleve(nom, "Prénom", Sexe.F, null, null, null), classe.getId());
	}

	Long utilisateur(String identifiant) {
		return jdbc.queryForObject("SELECT id FROM utilisateur WHERE identifiant = ?", Long.class, identifiant);
	}

	static SaisiePaiement especes(long montant) {
		return new SaisiePaiement(montant, ModePaiement.ESPECES, null, null, LocalDate.now(java.time.ZoneId.of("Africa/Ndjamena")));
	}

}
