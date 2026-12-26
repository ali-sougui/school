package com.ali.school.eleve;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ali.school.commun.RegleMetierException;
import com.ali.school.commun.TexteRecherche;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EleveTest {

	private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 26);

	private static IdentiteEleve identite(String nom, String prenom, Sexe sexe) {
		return new IdentiteEleve(nom, prenom, sexe, null, null, null);
	}

	@Test
	void US4_nomPrenomEtSexeSontObligatoires() {
		assertThatThrownBy(() -> new Eleve(1L, "2026-0001", identite(" ", "Fatimé", Sexe.F), AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class).hasMessageContaining("nom");
		assertThatThrownBy(() -> new Eleve(1L, "2026-0001", identite("ABAKAR", null, Sexe.F), AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class).hasMessageContaining("prénom");
		assertThatThrownBy(() -> new Eleve(1L, "2026-0001", identite("ABAKAR", "Fatimé", null), AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class).hasMessageContaining("sexe");
	}

	@Test
	void US4_lesChampsFacultatifsVidesSontIgnores() {
		Eleve eleve = new Eleve(1L, "2026-0001",
				new IdentiteEleve("  ABAKAR ", "Fatimé", Sexe.F, null, "  ", ""), AUJOURDHUI);

		assertThat(eleve.getNom()).isEqualTo("ABAKAR");
		assertThat(eleve.getNomTuteur()).isNull();
		assertThat(eleve.getTelephoneTuteur()).isNull();
	}

	@Test
	void US4_laDateDeNaissanceDoitEtreDansLePasse() {
		assertThatThrownBy(() -> new Eleve(1L, "2026-0001",
				new IdentiteEleve("ABAKAR", "Fatimé", Sexe.F, AUJOURDHUI, null, null), AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class);
	}

	@Test
	void US4_unTelephoneAvecDesLettresEstRefuse() {
		assertThatThrownBy(() -> new Eleve(1L, "2026-0001",
				new IdentiteEleve("ABAKAR", "Fatimé", Sexe.F, null, null, "appeler le papa"), AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class);
		new Eleve(1L, "2026-0001", new IdentiteEleve("ABAKAR", "Fatimé", Sexe.F, null, null, "+235 66 12 34 56"),
				AUJOURDHUI);
	}

	@Test
	void US4_laRechercheIgnoreAccentsEtMajuscules() {
		assertThat(TexteRecherche.normaliser("  Fatimé   ABAKAR ")).isEqualTo("fatime abakar");
		assertThat(TexteRecherche.mots("Éric  N'Diaye")).containsExactly("eric", "n'diaye");
	}

}
