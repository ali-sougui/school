package com.ali.school.securite;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

	/**
	 * Seule recherche NON filtrée par établissement, et c'est voulu : à la connexion,
	 * on ne connaît pas encore l'établissement ; c'est l'utilisateur trouvé qui le donne.
	 * L'identifiant est unique dans toute l'application (décision D11).
	 */
	Optional<Utilisateur> findByIdentifiant(String identifiant);

	Optional<Utilisateur> findByEtablissementIdAndId(Long etablissementId, Long id);

}
