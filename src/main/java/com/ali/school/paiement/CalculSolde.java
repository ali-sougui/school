package com.ali.school.paiement;

import com.ali.school.commun.IntrouvableException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PARTIE RÉSERVÉE À ALI (R19) — relecture obligatoire avant fusion.
 *
 * Solde d'une inscription = (frais d'inscription + frais de scolarité de SA classe)
 *                           − somme des paiements NON annulés de cette inscription.
 *
 * - Une classe sans frais fixés a un total dû de 0.
 * - Le solde n'est jamais stocké : il est recalculé à chaque fois depuis les paiements (source de vérité).
 * - Toutes les requêtes filtrent sur l'établissement, y compris dans les jointures et la sous-requête.
 */
@Service
public class CalculSolde {

	/** Une seule requête, réutilisée avec trois filtres : une inscription, un élève, une classe. */
	private static final String REQUETE = """
			select new com.ali.school.paiement.Solde(
				i.id,
				coalesce(f.montantInscription + f.montantScolarite, 0),
				coalesce((select sum(p.montant) from Paiement p
				          where p.inscriptionId = i.id and p.etablissementId = i.etablissementId
				            and not exists (select 1 from AnnulationPaiement a
				                            where a.paiementId = p.id and a.etablissementId = p.etablissementId)), 0))
			from Inscription i
			left join FraisClasse f on f.classeId = i.classeId and f.etablissementId = i.etablissementId
			where i.etablissementId = :etablissementId
			""";

	private final EntityManager entityManager;

	CalculSolde(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Transactional(readOnly = true)
	public Solde soldeDeLInscription(Long etablissementId, Long inscriptionId) {
		List<Solde> resultat = requete(" and i.id = :id", etablissementId).setParameter("id", inscriptionId)
			.getResultList();
		if (resultat.isEmpty()) {
			throw new IntrouvableException("Inscription");
		}
		return resultat.get(0);
	}

	/** Les soldes de toutes les années d'un élève, indexés par id d'inscription. */
	@Transactional(readOnly = true)
	public Map<Long, Solde> soldesDeLEleve(Long etablissementId, Long eleveId) {
		return indexer(requete(" and i.eleveId = :id", etablissementId).setParameter("id", eleveId).getResultList());
	}

	/** Les soldes de tous les élèves d'une classe, indexés par id d'inscription. */
	@Transactional(readOnly = true)
	public Map<Long, Solde> soldesDeLaClasse(Long etablissementId, Long classeId) {
		return indexer(requete(" and i.classeId = :id", etablissementId).setParameter("id", classeId).getResultList());
	}

	private TypedQuery<Solde> requete(String filtre, Long etablissementId) {
		return entityManager.createQuery(REQUETE + filtre, Solde.class).setParameter("etablissementId", etablissementId);
	}

	private static Map<Long, Solde> indexer(List<Solde> soldes) {
		return soldes.stream().collect(Collectors.toMap(Solde::inscriptionId, Function.identity()));
	}

}
