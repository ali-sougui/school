package com.ali.school.paiement;

import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.eleve.LigneEleve;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** US7 : impayés par classe et synthèse de l'année, à partir de {@link CalculSolde}. */
@Service
public class ImpayesService {

	private final CalculSolde calculSolde;

	private final InscriptionService inscriptions;

	private final ClasseService classes;

	ImpayesService(CalculSolde calculSolde, InscriptionService inscriptions, ClasseService classes) {
		this.calculSolde = calculSolde;
		this.inscriptions = inscriptions;
		this.classes = classes;
	}

	/**
	 * CA7.3 / D9 : élèves de la classe dont le reste à payer est > 0,
	 * du plus grand reste au plus petit (puis par nom).
	 */
	@Transactional(readOnly = true)
	public List<LigneImpaye> impayesDeLaClasse(Long etablissementId, Long classeId) {
		List<LigneEleve> eleves = inscriptions.elevesDeLaClasse(etablissementId, classeId); // 404 si autre école
		Map<Long, Solde> soldes = calculSolde.soldesDeLaClasse(etablissementId, classeId);
		return eleves.stream()
			.map(e -> new LigneImpaye(e.eleveId(), e.matricule(), e.nom(), e.prenom(), e.telephoneTuteur(),
					soldes.get(e.inscriptionId())))
			.filter(ligne -> ligne.solde().reste() > 0)
			.sorted(Comparator.comparingLong((LigneImpaye ligne) -> ligne.solde().reste()).reversed()
				.thenComparing(LigneImpaye::nom)
				.thenComparing(LigneImpaye::prenom))
			.toList();
	}

	/** Chiffres de chaque classe d'une année. */
	@Transactional(readOnly = true)
	public List<SyntheseClasse> syntheseAnnee(Long etablissementId, Long anneeId) {
		return classes.lister(etablissementId, anneeId).stream()
			.map(classe -> synthese(etablissementId, classe))
			.toList();
	}

	/** Totaux de l'année (somme des classes) : une ligne « synthèse » sans classe. */
	public static SyntheseClasse total(List<SyntheseClasse> lignes) {
		return new SyntheseClasse(null,
				lignes.stream().mapToLong(SyntheseClasse::effectif).sum(),
				lignes.stream().mapToLong(SyntheseClasse::totalDu).sum(),
				lignes.stream().mapToLong(SyntheseClasse::totalPaye).sum(),
				lignes.stream().mapToLong(SyntheseClasse::resteARecouvrer).sum(),
				lignes.stream().mapToLong(SyntheseClasse::elevesAvecImpaye).sum());
	}

	private SyntheseClasse synthese(Long etablissementId, Classe classe) {
		var soldes = calculSolde.soldesDeLaClasse(etablissementId, classe.getId()).values();
		return new SyntheseClasse(classe, soldes.size(),
				soldes.stream().mapToLong(Solde::totalDu).sum(),
				soldes.stream().mapToLong(Solde::totalPaye).sum(),
				soldes.stream().mapToLong(s -> Math.max(s.reste(), 0)).sum(),
				soldes.stream().filter(s -> s.reste() > 0).count());
	}

}
