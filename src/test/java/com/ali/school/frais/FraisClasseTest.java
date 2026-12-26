package com.ali.school.frais;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ali.school.commun.RegleMetierException;
import org.junit.jupiter.api.Test;

class FraisClasseTest {

	@Test
	void US3_unFraisNePeutPasEtreNegatif() {
		assertThatThrownBy(() -> new FraisClasse(1L, 1L, -1, 90_000)).isInstanceOf(RegleMetierException.class);
		assertThatThrownBy(() -> new FraisClasse(1L, 1L, 10_000, -1)).isInstanceOf(RegleMetierException.class);
	}

	@Test
	void US3_leTotalDuEstInscriptionPlusScolarite() {
		assertThat(new FraisClasse(1L, 1L, 10_000, 90_000).total()).isEqualTo(100_000);
		assertThat(new FraisClasse(1L, 1L, 0, 0).total()).isZero();
	}

}
