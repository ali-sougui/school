package com.ali.school.frais;

import com.ali.school.commun.RegleMetierException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Frais d'une classe pour son année, en FCFA entiers (règle n°2 : jamais de double).
 * Pas d'échéancier ni de réduction en v1 (décision D2). Modifiables (D4) : le solde suit.
 */
@Entity
public class FraisClasse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private Long classeId;

	private long montantInscription;

	private long montantScolarite;

	protected FraisClasse() {
		// pour JPA
	}

	public FraisClasse(Long etablissementId, Long classeId, long montantInscription, long montantScolarite) {
		this.etablissementId = etablissementId;
		this.classeId = classeId;
		modifier(montantInscription, montantScolarite);
	}

	/** R7 : montants entiers, jamais négatifs. */
	public final void modifier(long montantInscription, long montantScolarite) {
		if (montantInscription < 0 || montantScolarite < 0) {
			throw new RegleMetierException("Les frais ne peuvent pas être négatifs.");
		}
		this.montantInscription = montantInscription;
		this.montantScolarite = montantScolarite;
	}

	/** Total dû pour l'année par un élève de cette classe. */
	public long total() {
		return montantInscription + montantScolarite;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public Long getClasseId() {
		return classeId;
	}

	public long getMontantInscription() {
		return montantInscription;
	}

	public long getMontantScolarite() {
		return montantScolarite;
	}

}
