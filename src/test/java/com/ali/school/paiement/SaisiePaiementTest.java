package com.ali.school.paiement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SaisiePaiementTest {

	private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 26);

	@Test
	void US5_unPaiementDoitAvoirUnMontantPositif() {
		assertThatThrownBy(() -> new SaisiePaiement(0, ModePaiement.ESPECES, null, null, AUJOURDHUI).verifier(AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class);
		assertThatThrownBy(() -> new SaisiePaiement(-5, ModePaiement.ESPECES, null, null, AUJOURDHUI).verifier(AUJOURDHUI))
			.isInstanceOf(RegleMetierException.class);
	}

	@Test
	void US5_unPaiementMobileMoneyExigeOperateurEtReference() {
		assertThatThrownBy(() -> new SaisiePaiement(1000, ModePaiement.MOBILE_MONEY, null, "TX1", AUJOURDHUI)
			.verifier(AUJOURDHUI)).isInstanceOf(RegleMetierException.class).hasMessageContaining("opérateur");
		assertThatThrownBy(() -> new SaisiePaiement(1000, ModePaiement.MOBILE_MONEY, OperateurMobileMoney.AIRTEL_MONEY,
				"  ", AUJOURDHUI).verifier(AUJOURDHUI)).isInstanceOf(RegleMetierException.class).hasMessageContaining("référence");
		assertThatThrownBy(() -> new SaisiePaiement(1000, ModePaiement.VIREMENT, null, null, AUJOURDHUI)
			.verifier(AUJOURDHUI)).isInstanceOf(RegleMetierException.class);
	}

	@Test
	void US5_lesChampsInutilesDuModeSontIgnores() {
		SaisiePaiement especes = new SaisiePaiement(1000, ModePaiement.ESPECES, OperateurMobileMoney.MOOV_MONEY, "X",
				AUJOURDHUI).verifier(AUJOURDHUI);
		assertThat(especes.operateur()).isNull();
		assertThat(especes.reference()).isNull();

		SaisiePaiement virement = new SaisiePaiement(1000, ModePaiement.VIREMENT, OperateurMobileMoney.MOOV_MONEY,
				" VIR-42 ", AUJOURDHUI).verifier(AUJOURDHUI);
		assertThat(virement.operateur()).isNull();
		assertThat(virement.reference()).isEqualTo("VIR-42");
	}

	@Test
	void US5_unPaiementNePeutPasEtreDateDansLeFutur() {
		assertThatThrownBy(() -> new SaisiePaiement(1000, ModePaiement.ESPECES, null, null, AUJOURDHUI.plusDays(1))
			.verifier(AUJOURDHUI)).isInstanceOf(RegleMetierException.class).hasMessageContaining("futur");
		// Antidater est permis (paiement reçu hier, saisi aujourd'hui).
		new SaisiePaiement(1000, ModePaiement.ESPECES, null, null, AUJOURDHUI.minusDays(3)).verifier(AUJOURDHUI);
	}

}
