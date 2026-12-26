package com.ali.school.securite;

import com.ali.school.etablissement.Etablissement;
import com.ali.school.etablissement.EtablissementRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Charge l'administrateur qui se connecte, avec le nom de son établissement. */
@Service
class UtilisateurDetailsService implements UserDetailsService {

	private final UtilisateurRepository utilisateurs;

	private final EtablissementRepository etablissements;

	UtilisateurDetailsService(UtilisateurRepository utilisateurs, EtablissementRepository etablissements) {
		this.utilisateurs = utilisateurs;
		this.etablissements = etablissements;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String identifiant) {
		Utilisateur utilisateur = utilisateurs.findByIdentifiant(identifiant)
			// Spring Security transforme cette erreur en « mauvais identifiants » génériques (CA1.2).
			.orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu"));
		// Lecture par id de l'établissement de l'utilisateur lui-même : pas de risque de fuite.
		String nomEtablissement = etablissements.findById(utilisateur.getEtablissementId())
			.map(Etablissement::getNom)
			.orElseThrow(() -> new IllegalStateException("Établissement introuvable pour un utilisateur existant"));
		return new UtilisateurConnecte(utilisateur, nomEtablissement);
	}

}
