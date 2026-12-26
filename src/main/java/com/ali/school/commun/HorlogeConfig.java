package com.ali.school.commun;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** L'heure officielle de l'application est celle de N'Djamena, quel que soit le serveur. */
@Configuration
public class HorlogeConfig {

	public static final ZoneId FUSEAU = ZoneId.of("Africa/Ndjamena");

	@Bean
	Clock horloge() {
		return Clock.system(FUSEAU);
	}

}
