package com.ali.school.securite;

import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CA1.7 : l'administrateur connecté change son propre mot de passe. */
@Service
class MotDePasseService {

	static final int LONGUEUR_MIN = 8;

	/** Limite de BCrypt : au-delà de 72 octets, le reste du mot de passe serait ignoré. */
	static final int OCTETS_MAX = 72;

	private final UtilisateurRepository utilisateurs;

	private final PasswordEncoder encodeur;

	MotDePasseService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur) {
		this.utilisateurs = utilisateurs;
		this.encodeur = encodeur;
	}

	@Transactional
	public void changer(Long etablissementId, Long utilisateurId, String ancien, String nouveau, String confirmation) {
		Utilisateur utilisateur = utilisateurs.findByEtablissementIdAndId(etablissementId, utilisateurId)
			.orElseThrow(() -> new IntrouvableException("Utilisateur"));
		if (ancien == null || !encodeur.matches(ancien, utilisateur.getMotDePasseHache())) {
			throw new RegleMetierException("Le mot de passe actuel est incorrect.");
		}
		if (nouveau == null || nouveau.length() < LONGUEUR_MIN) {
			throw new RegleMetierException("Le nouveau mot de passe doit faire au moins " + LONGUEUR_MIN + " caractères.");
		}
		if (nouveau.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAX) {
			throw new RegleMetierException("Le nouveau mot de passe est trop long (" + OCTETS_MAX + " octets au plus).");
		}
		if (!nouveau.equals(confirmation)) {
			throw new RegleMetierException("La confirmation ne correspond pas au nouveau mot de passe.");
		}
		if (nouveau.equals(ancien)) {
			throw new RegleMetierException("Le nouveau mot de passe doit être différent de l'actuel.");
		}
		utilisateur.changerMotDePasse(encodeur.encode(nouveau));
	}

}
