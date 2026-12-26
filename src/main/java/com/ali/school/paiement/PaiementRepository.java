package com.ali.school.paiement;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll.
 * Aucune méthode de modification ou de suppression ne doit être appelée (règle n°3) : la base les refuse.
 */
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

	Optional<Paiement> findByEtablissementIdAndId(Long etablissementId, Long id);

	@Query("""
			select new com.ali.school.paiement.LignePaiement(p.id, p.inscriptionId, p.numeroRecu, p.datePaiement, p.montant,
				p.mode, p.operateur, p.reference, us.nomComplet, a.motif, a.annuleLe, ua.nomComplet)
			from Paiement p
			join Inscription i on i.id = p.inscriptionId and i.etablissementId = p.etablissementId
			join Utilisateur us on us.id = p.saisiPar and us.etablissementId = p.etablissementId
			left join AnnulationPaiement a on a.paiementId = p.id and a.etablissementId = p.etablissementId
			left join Utilisateur ua on ua.id = a.annulePar and ua.etablissementId = a.etablissementId
			where p.etablissementId = :etablissementId and i.eleveId = :eleveId
			order by p.numeroRecu desc
			""")
	List<LignePaiement> paiementsDeLEleve(Long etablissementId, Long eleveId);

	@Query("""
			select new com.ali.school.paiement.LignePaiement(p.id, p.inscriptionId, p.numeroRecu, p.datePaiement, p.montant,
				p.mode, p.operateur, p.reference, us.nomComplet, a.motif, a.annuleLe, ua.nomComplet)
			from Paiement p
			join Utilisateur us on us.id = p.saisiPar and us.etablissementId = p.etablissementId
			left join AnnulationPaiement a on a.paiementId = p.id and a.etablissementId = p.etablissementId
			left join Utilisateur ua on ua.id = a.annulePar and ua.etablissementId = a.etablissementId
			where p.etablissementId = :etablissementId and p.id = :paiementId
			""")
	Optional<LignePaiement> lignePaiement(Long etablissementId, Long paiementId);

}
