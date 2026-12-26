package com.ali.school.securite;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class TentativesConnexionTest {

	/** Horloge qu'on peut avancer à la main. */
	static final class HorlogeReglable extends Clock {

		Instant maintenant = Instant.parse("2026-12-26T08:00:00Z");

		@Override
		public ZoneId getZone() {
			return ZoneId.of("Africa/Ndjamena");
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return maintenant;
		}

	}

	@Test
	void US1_apresCinqEchecsLeCompteEstBloqueQuinzeMinutes() {
		HorlogeReglable horloge = new HorlogeReglable();
		TentativesConnexion tentatives = new TentativesConnexion(horloge);

		for (int i = 0; i < 4; i++) {
			tentatives.echec("admin.a");
		}
		assertThat(tentatives.estBloque("admin.a")).isFalse();
		tentatives.echec("ADMIN.A "); // même identifiant, majuscules et espaces ignorés
		assertThat(tentatives.estBloque("admin.a")).isTrue();

		horloge.maintenant = horloge.maintenant.plus(Duration.ofMinutes(14));
		assertThat(tentatives.estBloque("admin.a")).isTrue();
		horloge.maintenant = horloge.maintenant.plus(Duration.ofMinutes(1));
		assertThat(tentatives.estBloque("admin.a")).isFalse();

		// Après le blocage, le compteur repart de zéro.
		tentatives.echec("admin.a");
		assertThat(tentatives.estBloque("admin.a")).isFalse();
	}

	@Test
	void US1_uneConnexionReussieRemetLeCompteurAZero() {
		TentativesConnexion tentatives = new TentativesConnexion(new HorlogeReglable());
		for (int i = 0; i < 4; i++) {
			tentatives.echec("admin.a");
		}
		tentatives.oublier("admin.a");
		tentatives.echec("admin.a");

		assertThat(tentatives.estBloque("admin.a")).isFalse();
	}

}
