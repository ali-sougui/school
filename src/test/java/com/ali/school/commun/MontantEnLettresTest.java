package com.ali.school.commun;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MontantEnLettresTest {

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			0          | zéro
			1          | un
			16         | seize
			17         | dix-sept
			21         | vingt et un
			22         | vingt-deux
			70         | soixante-dix
			71         | soixante et onze
			77         | soixante-dix-sept
			80         | quatre-vingts
			81         | quatre-vingt-un
			90         | quatre-vingt-dix
			91         | quatre-vingt-onze
			99         | quatre-vingt-dix-neuf
			100        | cent
			101        | cent un
			200        | deux cents
			201        | deux cent un
			280        | deux cent quatre-vingts
			1000       | mille
			1001       | mille un
			2000       | deux mille
			21000      | vingt et un mille
			80000      | quatre-vingt mille
			200000     | deux cent mille
			125750     | cent vingt-cinq mille sept cent cinquante
			1000000    | un million
			2500000    | deux millions cinq cent mille
			200000000  | deux cents millions
			1000000000 | un milliard
			""")
	void US6_leMontantEstEcritEnLettres(long montant, String attendu) {
		assertThat(MontantEnLettres.ecrire(montant)).isEqualTo(attendu);
	}

	@Test
	void US6_surLeRecuLeMontantCommenceParUneMajusculeEtFiniParFrancsCfa() {
		assertThat(MontantEnLettres.pourRecu(60_000)).isEqualTo("Soixante mille francs CFA");
	}

}
