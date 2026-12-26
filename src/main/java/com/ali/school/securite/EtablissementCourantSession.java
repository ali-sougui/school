package com.ali.school.securite;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * PARTIE RÉSERVÉE À ALI (ADR 0005, décision D12) — relecture obligatoire.
 * Lit l'établissement dans l'utilisateur connecté gardé en session par Spring Security.
 * Si personne n'est connecté, on refuse net plutôt que de renvoyer une valeur par défaut.
 */
@Component
class EtablissementCourantSession implements EtablissementCourant {

	@Override
	public Long id() {
		Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
		if (authentification != null && authentification.getPrincipal() instanceof UtilisateurConnecte utilisateur) {
			return utilisateur.getEtablissementId();
		}
		throw new IllegalStateException("Aucun administrateur connecté : accès aux données refusé");
	}

}
