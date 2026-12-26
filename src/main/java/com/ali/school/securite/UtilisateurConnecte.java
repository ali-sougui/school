package com.ali.school.securite;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * L'administrateur connecté, gardé en session par Spring Security.
 * Il porte l'identifiant de SON établissement, lu en base à la connexion :
 * l'établissement ne vient jamais du navigateur (ADR 0005).
 */
public final class UtilisateurConnecte implements UserDetails {

	private final Long id;

	private final Long etablissementId;

	private final String nomEtablissement;

	private final String identifiant;

	private final String motDePasseHache;

	private final String nomComplet;

	private final boolean actif;

	private final boolean bloque;

	UtilisateurConnecte(Utilisateur utilisateur, String nomEtablissement) {
		this(utilisateur, nomEtablissement, false);
	}

	UtilisateurConnecte(Utilisateur utilisateur, String nomEtablissement, boolean bloque) {
		this.id = utilisateur.getId();
		this.etablissementId = utilisateur.getEtablissementId();
		this.nomEtablissement = nomEtablissement;
		this.identifiant = utilisateur.getIdentifiant();
		this.motDePasseHache = utilisateur.getMotDePasseHache();
		this.nomComplet = utilisateur.getNomComplet();
		this.actif = utilisateur.isActif();
		this.bloque = bloque;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public String getNomEtablissement() {
		return nomEtablissement;
	}

	public String getNomComplet() {
		return nomComplet;
	}

	@Override
	public String getUsername() {
		return identifiant;
	}

	@Override
	public String getPassword() {
		return motDePasseHache;
	}

	/** Un seul rôle en v1 : administrateur de son établissement. */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
	}

	/** Trop d'essais ratés : connexion refusée pendant 15 minutes (CA1.8). */
	@Override
	public boolean isAccountNonLocked() {
		return !bloque;
	}

	/** Un compte désactivé ne peut pas se connecter (CA1.3). */
	@Override
	public boolean isEnabled() {
		return actif;
	}

}
