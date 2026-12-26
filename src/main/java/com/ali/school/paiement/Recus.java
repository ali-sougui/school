package com.ali.school.paiement;

import org.springframework.stereotype.Component;

/** Format des numéros de reçu (décision D5) : 6 chiffres, ex. « 000123 ». Utilisable en template : {@code @recus}. */
@Component("recus")
public class Recus {

	public static String numero(long numeroRecu) {
		return "%06d".formatted(numeroRecu);
	}

	public String format(long numeroRecu) {
		return numero(numeroRecu);
	}

}
