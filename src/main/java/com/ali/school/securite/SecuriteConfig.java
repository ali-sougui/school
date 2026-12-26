package com.ali.school.securite;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Map;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

@Configuration
class SecuriteConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.authorizeHttpRequests(acces -> acces
				// Seules la page de connexion, les fichiers statiques et l'état de santé sont publics.
				.requestMatchers("/connexion", "/css/**", "/js/**", "/actuator/health").permitAll()
				// Tout le reste exige d'être connecté (CA1.4).
				.anyRequest().authenticated())
			.formLogin(connexion -> connexion
				.loginPage("/connexion")
				.usernameParameter("identifiant")
				.passwordParameter("motDePasse")
				.defaultSuccessUrl("/", true)
				.failureHandler(echecDeConnexion()))
			.logout(deconnexion -> deconnexion
				.logoutUrl("/deconnexion")
				.logoutSuccessUrl("/connexion?deconnecte"));
		// La protection CSRF reste activée (réglage par défaut) : Thymeleaf ajoute le jeton aux formulaires.
		return http.build();
	}

	/**
	 * Même retour pour identifiant inconnu, mot de passe faux ou compte désactivé (CA1.2) ;
	 * message distinct seulement quand trop d'essais ont été faits (CA1.8).
	 */
	private static ExceptionMappingAuthenticationFailureHandler echecDeConnexion() {
		ExceptionMappingAuthenticationFailureHandler gestionnaire = new ExceptionMappingAuthenticationFailureHandler();
		gestionnaire.setDefaultFailureUrl("/connexion?erreur");
		gestionnaire.setExceptionMappings(Map.of(LockedException.class.getName(), "/connexion?bloque"));
		return gestionnaire;
	}

	/**
	 * Encodeur « délégant » : le hachage est préfixé par son algorithme ({bcrypt}...).
	 * On pourra changer d'algorithme plus tard sans casser les mots de passe existants.
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

}
