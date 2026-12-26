package com.ali.school.paiement;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.Immutable;

/**
 * Un encaissement. JAMAIS modifié ni supprimé (règle n°3, R14) :
 * aucun setter, {@code @Immutable} pour Hibernate, et un trigger PostgreSQL qui refuse UPDATE et DELETE.
 * Une erreur se corrige par une {@link AnnulationPaiement}.
 */
@Entity
@Immutable
public class Paiement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private Long inscriptionId;

	private long numeroRecu;

	private long montant;

	@Enumerated(EnumType.STRING)
	private ModePaiement mode;

	@Enumerated(EnumType.STRING)
	private OperateurMobileMoney operateur;

	private String reference;

	private LocalDate datePaiement;

	private Instant saisiLe;

	private Long saisiPar;

	protected Paiement() {
		// pour JPA
	}

	/** @param saisie déjà vérifiée par {@link SaisiePaiement#verifier} */
	Paiement(Long etablissementId, Long inscriptionId, long numeroRecu, SaisiePaiement saisie, Instant saisiLe,
			Long saisiPar) {
		this.etablissementId = etablissementId;
		this.inscriptionId = inscriptionId;
		this.numeroRecu = numeroRecu;
		this.montant = saisie.montant();
		this.mode = saisie.mode();
		this.operateur = saisie.operateur();
		this.reference = saisie.reference();
		this.datePaiement = saisie.datePaiement();
		this.saisiLe = saisiLe;
		this.saisiPar = saisiPar;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public Long getInscriptionId() {
		return inscriptionId;
	}

	public long getNumeroRecu() {
		return numeroRecu;
	}

	public long getMontant() {
		return montant;
	}

	public ModePaiement getMode() {
		return mode;
	}

	public OperateurMobileMoney getOperateur() {
		return operateur;
	}

	public String getReference() {
		return reference;
	}

	public LocalDate getDatePaiement() {
		return datePaiement;
	}

	public Instant getSaisiLe() {
		return saisiLe;
	}

	public Long getSaisiPar() {
		return saisiPar;
	}

}
