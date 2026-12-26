package com.ali.school.paiement;

import com.ali.school.commun.RegleMetierException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

/**
 * Annule un paiement sans le modifier (ADR 0004). Un paiement est « annulé » s'il existe une annulation
 * qui le désigne. Elle-même n'est jamais modifiée, supprimée ni annulée (R15).
 */
@Entity
@Immutable
public class AnnulationPaiement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private Long paiementId;

	private String motif;

	private Instant annuleLe;

	private Long annulePar;

	protected AnnulationPaiement() {
		// pour JPA
	}

	AnnulationPaiement(Long etablissementId, Long paiementId, String motif, Instant annuleLe, Long annulePar) {
		// R15 / D8 : motif obligatoire
		if (motif == null || motif.isBlank()) {
			throw new RegleMetierException("Le motif de l'annulation est obligatoire.");
		}
		if (motif.trim().length() > 500) {
			throw new RegleMetierException("Le motif ne doit pas dépasser 500 caractères.");
		}
		this.etablissementId = etablissementId;
		this.paiementId = paiementId;
		this.motif = motif.trim();
		this.annuleLe = annuleLe;
		this.annulePar = annulePar;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public Long getPaiementId() {
		return paiementId;
	}

	public String getMotif() {
		return motif;
	}

	public Instant getAnnuleLe() {
		return annuleLe;
	}

	public Long getAnnulePar() {
		return annulePar;
	}

}
