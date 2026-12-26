package com.ali.school.anneescolaire;

import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnneeScolaireService {

	private final AnneeScolaireRepository annees;

	AnneeScolaireService(AnneeScolaireRepository annees) {
		this.annees = annees;
	}

	@Transactional(readOnly = true)
	public List<AnneeScolaire> lister(Long etablissementId) {
		return annees.findByEtablissementIdOrderByDateDebutDesc(etablissementId);
	}

	@Transactional(readOnly = true)
	public AnneeScolaire trouver(Long etablissementId, Long id) {
		return annees.findByEtablissementIdAndId(etablissementId, id)
			.orElseThrow(() -> new IntrouvableException("Année scolaire"));
	}

	@Transactional(readOnly = true)
	public Optional<AnneeScolaire> anneeEnCours(Long etablissementId) {
		return annees.findByEtablissementIdAndEnCoursTrue(etablissementId);
	}

	/** L'année en cours, obligatoire pour inscrire ou encaisser. */
	@Transactional(readOnly = true)
	public AnneeScolaire exigerAnneeEnCours(Long etablissementId) {
		return anneeEnCours(etablissementId).orElseThrow(() -> new RegleMetierException(
				"Aucune année scolaire en cours. Choisissez-en une dans « Années et classes »."));
	}

	@Transactional
	public AnneeScolaire creer(Long etablissementId, String libelle, LocalDate debut, LocalDate fin) {
		AnneeScolaire annee = new AnneeScolaire(etablissementId, libelle, debut, fin);
		// R4 (aussi garanti par une contrainte UNIQUE en base)
		if (annees.existsByEtablissementIdAndLibelle(etablissementId, annee.getLibelle())) {
			throw new RegleMetierException("L'année « " + annee.getLibelle() + " » existe déjà.");
		}
		AnneeScolaire creee = annees.save(annee);
		// La toute première année devient automatiquement l'année en cours.
		if (annees.findByEtablissementIdAndEnCoursTrue(etablissementId).isEmpty()) {
			creee.marquerEnCours();
		}
		return creee;
	}

	/** R5 : l'ancienne année en cours ne l'est plus, la nouvelle le devient, dans la même transaction. */
	@Transactional
	public void definirEnCours(Long etablissementId, Long anneeId) {
		trouver(etablissementId, anneeId);
		annees.retirerEnCours(etablissementId);
		trouver(etablissementId, anneeId).marquerEnCours();
	}

}
