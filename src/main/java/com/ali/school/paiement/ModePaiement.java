package com.ali.school.paiement;

public enum ModePaiement {

	ESPECES("Espèces"), MOBILE_MONEY("Mobile Money"), VIREMENT("Virement");

	private final String libelle;

	ModePaiement(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
