package com.ali.school.eleve;

import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.Compteurs;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.commun.TexteRecherche;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscriptionService {

	/** Nombre maximum de résultats affichés par une recherche. */
	static final int MAX_RESULTATS = 50;

	private final EleveRepository eleves;

	private final InscriptionRepository inscriptions;

	private final AnneeScolaireService annees;

	private final ClasseService classes;

	private final Compteurs compteurs;

	private final Clock horloge;

	InscriptionService(EleveRepository eleves, InscriptionRepository inscriptions, AnneeScolaireService annees,
			ClasseService classes, Compteurs compteurs, Clock horloge) {
		this.eleves = eleves;
		this.inscriptions = inscriptions;
		this.annees = annees;
		this.classes = classes;
		this.compteurs = compteurs;
		this.horloge = horloge;
	}

	/**
	 * Inscrit un nouvel élève dans une classe de l'année en cours (CA4.1).
	 * Le matricule (R9) est pris dans le compteur de l'établissement : « 2026-0001 », « 2026-0002 »…
	 * (année de début de l'année scolaire + numéro qui ne repart jamais à zéro).
	 */
	@Transactional
	public Inscription inscrireNouvelEleve(Long etablissementId, IdentiteEleve identite, Long classeId) {
		AnneeScolaire annee = annees.exigerAnneeEnCours(etablissementId);
		Classe classe = classeDeLAnneeEnCours(etablissementId, classeId, annee);
		LocalDate aujourdhui = LocalDate.now(horloge);
		long numero = compteurs.suivant(etablissementId, Compteurs.MATRICULE);
		String matricule = "%d-%04d".formatted(annee.getDateDebut().getYear(), numero);
		Eleve eleve = eleves.save(new Eleve(etablissementId, matricule, identite, aujourdhui));
		return inscriptions.save(new Inscription(etablissementId, eleve.getId(), classe.getId(), annee.getId(), aujourdhui));
	}

	/** Réinscrit un élève déjà connu dans une classe de l'année en cours, sans ressaisie (CA4.3). */
	@Transactional
	public Inscription reinscrire(Long etablissementId, Long eleveId, Long classeId) {
		Eleve eleve = trouverEleve(etablissementId, eleveId);
		AnneeScolaire annee = annees.exigerAnneeEnCours(etablissementId);
		Classe classe = classeDeLAnneeEnCours(etablissementId, classeId, annee);
		// R10 (aussi garanti en base par UNIQUE (eleve_id, annee_id))
		if (inscriptions.findByEtablissementIdAndEleveIdAndAnneeId(etablissementId, eleveId, annee.getId()).isPresent()) {
			throw new RegleMetierException(eleve.nomComplet() + " est déjà inscrit(e) pour l'année " + annee.getLibelle() + ".");
		}
		return inscriptions.save(
				new Inscription(etablissementId, eleve.getId(), classe.getId(), annee.getId(), LocalDate.now(horloge)));
	}

	/** Corrige la classe d'une inscription (ex. inscrit en CM1 au lieu de CM2), dans la même année. */
	@Transactional
	public void changerDeClasse(Long etablissementId, Long inscriptionId, Long classeId) {
		Inscription inscription = trouverInscription(etablissementId, inscriptionId);
		Classe classe = classes.trouver(etablissementId, classeId);
		if (!classe.getAnneeId().equals(inscription.getAnneeId())) {
			throw new RegleMetierException("La nouvelle classe doit être de la même année scolaire.");
		}
		inscription.changerDeClasse(classe.getId());
	}

	@Transactional
	public void modifierIdentite(Long etablissementId, Long eleveId, IdentiteEleve identite) {
		trouverEleve(etablissementId, eleveId).modifierIdentite(identite, LocalDate.now(horloge));
	}

	@Transactional(readOnly = true)
	public Eleve trouverEleve(Long etablissementId, Long eleveId) {
		return eleves.findByEtablissementIdAndId(etablissementId, eleveId)
			.orElseThrow(() -> new IntrouvableException("Élève"));
	}

	@Transactional(readOnly = true)
	public Inscription trouverInscription(Long etablissementId, Long inscriptionId) {
		return inscriptions.findByEtablissementIdAndId(etablissementId, inscriptionId)
			.orElseThrow(() -> new IntrouvableException("Inscription"));
	}

	/**
	 * Verrouille l'inscription jusqu'à la fin de la transaction appelante (encaissement : R16, R17).
	 * Doit être appelée dans une transaction existante, sinon le verrou ne servirait à rien.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public Inscription verrouillerInscription(Long etablissementId, Long inscriptionId) {
		return inscriptions.verrouiller(etablissementId, inscriptionId)
			.orElseThrow(() -> new IntrouvableException("Inscription"));
	}

	@Transactional(readOnly = true)
	public List<InscriptionDetail> inscriptionsDeLEleve(Long etablissementId, Long eleveId) {
		return inscriptions.inscriptionsDeLEleve(etablissementId, eleveId);
	}

	/** CA4.5 : les élèves d'une classe par ordre alphabétique. */
	@Transactional(readOnly = true)
	public List<LigneEleve> elevesDeLaClasse(Long etablissementId, Long classeId) {
		classes.trouver(etablissementId, classeId);
		return inscriptions.elevesDeLaClasse(etablissementId, classeId);
	}

	/** Nombre d'élèves par classe pour une année, indexé par id de classe. */
	@Transactional(readOnly = true)
	public Map<Long, Long> effectifs(Long etablissementId, Long anneeId) {
		return inscriptions.effectifs(etablissementId, anneeId).stream()
			.collect(Collectors.toMap(EffectifClasse::classeId, EffectifClasse::effectif));
	}

	/**
	 * CA4.6 : recherche par nom, prénom ou matricule, partielle, sans majuscules ni accents.
	 * Chaque mot saisi doit apparaître (« fatime aba » trouve « ABAKAR Fatimé »).
	 * Toujours limitée à l'établissement connecté.
	 */
	@Transactional(readOnly = true)
	public List<Eleve> rechercher(Long etablissementId, String texte) {
		List<String> mots = TexteRecherche.mots(texte);
		if (mots.isEmpty()) {
			return List.of();
		}
		Specification<Eleve> filtre = (eleve, requete, criteres) -> criteres.equal(eleve.get("etablissementId"),
				etablissementId);
		for (String mot : mots) {
			String motif = "%" + mot.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
			filtre = filtre.and((eleve, requete, criteres) -> criteres.like(eleve.get("recherche"), motif, '\\'));
		}
		return eleves.findAll(filtre, PageRequest.of(0, MAX_RESULTATS, Sort.by("nom", "prenom"))).getContent();
	}

	/** Classe de l'année en cours de chaque élève (pour afficher les résultats de recherche). */
	@Transactional(readOnly = true)
	public Map<Long, String> classesActuelles(Long etablissementId, List<Eleve> liste) {
		var annee = annees.anneeEnCours(etablissementId);
		if (annee.isEmpty() || liste.isEmpty()) {
			return Map.of();
		}
		return inscriptions
			.classesActuelles(etablissementId, annee.get().getId(), liste.stream().map(Eleve::getId).toList())
			.stream()
			.collect(Collectors.toMap(ClasseActuelle::eleveId, ClasseActuelle::classe));
	}

	private Classe classeDeLAnneeEnCours(Long etablissementId, Long classeId, AnneeScolaire annee) {
		if (classeId == null) {
			throw new RegleMetierException("Choisissez une classe.");
		}
		Classe classe = classes.trouver(etablissementId, classeId);
		if (!classe.getAnneeId().equals(annee.getId())) {
			throw new RegleMetierException("On ne peut inscrire que dans une classe de l'année en cours ("
					+ annee.getLibelle() + ").");
		}
		return classe;
	}

}
