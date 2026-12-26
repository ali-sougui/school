package com.ali.school.anneescolaire;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests unitaires des règles portées par l'entité (sans base ni Spring). */
class AnneeScolaireTest {

	@Test
	void US2_uneAnneeDoitFinirApresSonDebut() {
		LocalDate debut = LocalDate.of(2026, 10, 1);
		assertThatThrownBy(() -> new AnneeScolaire(1L, "2026-2027", debut, debut))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("après la date de début");
		assertThatThrownBy(() -> new AnneeScolaire(1L, "2026-2027", debut, debut.minusDays(1)))
			.isInstanceOf(RegleMetierException.class);
	}

	@Test
	void US2_leLibelleEstObligatoire() {
		assertThatThrownBy(() -> new AnneeScolaire(1L, "  ", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30)))
			.isInstanceOf(RegleMetierException.class);
	}

}
