package com.ali.school.securite;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * CA1.8 / CA1.9 : après {@value #ESSAIS_MAX} mots de passe faux pour un même identifiant,
 * la connexion est bloquée {@link #DUREE_BLOCAGE}. Une connexion réussie remet le compteur à zéro.
 * Gardé en mémoire : suffisant pour une seule instance de l'application (un redémarrage débloque tout).
 */
@Component
public class TentativesConnexion {

	static final int ESSAIS_MAX = 5;

	static final Duration DUREE_BLOCAGE = Duration.ofMinutes(15);

	private record Etat(int echecs, Instant bloqueJusqua) {
	}

	private final Map<String, Etat> etats = new ConcurrentHashMap<>();

	private final Clock horloge;

	TentativesConnexion(Clock horloge) {
		this.horloge = horloge;
	}

	public boolean estBloque(String identifiant) {
		Etat etat = etats.get(cle(identifiant));
		return etat != null && etat.bloqueJusqua() != null && horloge.instant().isBefore(etat.bloqueJusqua());
	}

	public void echec(String identifiant) {
		etats.compute(cle(identifiant), (cle, etat) -> {
			// Un blocage terminé repart de zéro.
			int echecs = (etat == null || blocageTermine(etat) ? 0 : etat.echecs()) + 1;
			Instant bloqueJusqua = echecs >= ESSAIS_MAX ? horloge.instant().plus(DUREE_BLOCAGE) : null;
			return new Etat(echecs, bloqueJusqua);
		});
	}

	public void oublier(String identifiant) {
		etats.remove(cle(identifiant));
	}

	@EventListener
	void surEchec(AuthenticationFailureBadCredentialsEvent evenement) {
		echec(evenement.getAuthentication().getName());
	}

	@EventListener
	void surSucces(AuthenticationSuccessEvent evenement) {
		oublier(evenement.getAuthentication().getName());
	}

	private boolean blocageTermine(Etat etat) {
		return etat.bloqueJusqua() != null && !horloge.instant().isBefore(etat.bloqueJusqua());
	}

	private static String cle(String identifiant) {
		return identifiant == null ? "" : identifiant.trim().toLowerCase(Locale.ROOT);
	}

}
