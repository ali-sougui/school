package com.ali.school.paiement;

/** Opérateurs Mobile Money au Tchad (décision D7). */
public enum OperateurMobileMoney {

	AIRTEL_MONEY("Airtel Money"), MOOV_MONEY("Moov Money");

	private final String libelle;

	OperateurMobileMoney(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
