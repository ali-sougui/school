package com.ali.school.commun;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class FcfaTest {

	@Test
	void unMontantSAfficheAvecDesEspacesEtFcfa() {
		assertThat(new Fcfa().format(1_250_000)).isEqualTo("1\u00a0250\u00a0000\u00a0FCFA");
		assertThat(new Fcfa().format(500)).isEqualTo("500\u00a0FCFA");
		assertThat(new Fcfa().format(0)).isEqualTo("0\u00a0FCFA");
	}

	@Test
	void unMontantSaisiAvecDesEspacesEstAccepte() {
		assertThat(Fcfa.parser(" 100 000 ")).isEqualTo(100_000);
		assertThat(Fcfa.parser("25000")).isEqualTo(25_000);
	}

	@Test
	void unMontantAvecVirguleOuLettresEstRefuse() {
		assertThatThrownBy(() -> Fcfa.parser("100,5")).isInstanceOf(RegleMetierException.class);
		assertThatThrownBy(() -> Fcfa.parser("-500")).isInstanceOf(RegleMetierException.class);
		assertThatThrownBy(() -> Fcfa.parser("abc")).isInstanceOf(RegleMetierException.class);
		assertThatThrownBy(() -> Fcfa.parser("")).isInstanceOf(RegleMetierException.class);
	}

}
