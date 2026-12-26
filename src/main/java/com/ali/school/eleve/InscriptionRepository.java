package com.ali.school.eleve;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Toutes les méthodes filtrent sur l'établissement (règle n°1). Ne pas utiliser findById/findAll. */
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

	Optional<Inscription> findByEtablissementIdAndId(Long etablissementId, Long id);

	/** Verrouille la ligne jusqu'à la fin de la transaction (SELECT … FOR UPDATE). */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select i from Inscription i where i.etablissementId = :etablissementId and i.id = :id")
	Optional<Inscription> verrouiller(Long etablissementId, Long id);

	Optional<Inscription> findByEtablissementIdAndEleveIdAndAnneeId(Long etablissementId, Long eleveId, Long anneeId);

	@Query("""
			select new com.ali.school.eleve.LigneEleve(e.id, e.matricule, e.nom, e.prenom, e.sexe, e.telephoneTuteur, i.id)
			from Inscription i join Eleve e on e.id = i.eleveId and e.etablissementId = i.etablissementId
			where i.etablissementId = :etablissementId and i.classeId = :classeId
			order by e.nom, e.prenom
			""")
	List<LigneEleve> elevesDeLaClasse(Long etablissementId, Long classeId);

	@Query("""
			select new com.ali.school.eleve.InscriptionDetail(i.id, a.id, a.libelle, a.enCours, c.id, c.nom, i.dateInscription)
			from Inscription i
			join AnneeScolaire a on a.id = i.anneeId and a.etablissementId = i.etablissementId
			join Classe c on c.id = i.classeId and c.etablissementId = i.etablissementId
			where i.etablissementId = :etablissementId and i.eleveId = :eleveId
			order by a.dateDebut desc
			""")
	List<InscriptionDetail> inscriptionsDeLEleve(Long etablissementId, Long eleveId);

	@Query("""
			select new com.ali.school.eleve.ClasseActuelle(i.eleveId, c.id, c.nom)
			from Inscription i join Classe c on c.id = i.classeId and c.etablissementId = i.etablissementId
			where i.etablissementId = :etablissementId and i.anneeId = :anneeId and i.eleveId in :eleveIds
			""")
	List<ClasseActuelle> classesActuelles(Long etablissementId, Long anneeId, Collection<Long> eleveIds);

	@Query("""
			select new com.ali.school.eleve.EffectifClasse(i.classeId, count(i))
			from Inscription i
			where i.etablissementId = :etablissementId and i.anneeId = :anneeId
			group by i.classeId
			""")
	List<EffectifClasse> effectifs(Long etablissementId, Long anneeId);

}
