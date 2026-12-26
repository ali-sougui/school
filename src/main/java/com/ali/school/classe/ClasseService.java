package com.ali.school.classe;

import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClasseService {

	private final ClasseRepository classes;

	private final AnneeScolaireService annees;

	ClasseService(ClasseRepository classes, AnneeScolaireService annees) {
		this.classes = classes;
		this.annees = annees;
	}

	@Transactional(readOnly = true)
	public List<Classe> lister(Long etablissementId, Long anneeId) {
		return classes.findByEtablissementIdAndAnneeIdOrderByNom(etablissementId, anneeId);
	}

	@Transactional(readOnly = true)
	public Classe trouver(Long etablissementId, Long id) {
		return classes.findByEtablissementIdAndId(etablissementId, id)
			.orElseThrow(() -> new IntrouvableException("Classe"));
	}

	@Transactional
	public Classe creer(Long etablissementId, Long anneeId, String nom) {
		// L'année doit appartenir à l'établissement : sinon 404, comme si elle n'existait pas.
		annees.trouver(etablissementId, anneeId);
		Classe classe = new Classe(etablissementId, anneeId, nom);
		// R6 (aussi garanti par un index unique en base, sans tenir compte des majuscules)
		if (classes.existsByEtablissementIdAndAnneeIdAndNomIgnoreCase(etablissementId, anneeId, classe.getNom())) {
			throw new RegleMetierException("La classe « " + classe.getNom() + " » existe déjà pour cette année.");
		}
		return classes.save(classe);
	}

}
