package com.ali.school.commun;

/** Une règle métier n'est pas respectée. Le message est affiché tel quel à l'administrateur. */
public class RegleMetierException extends RuntimeException {

	public RegleMetierException(String message) {
		super(message);
	}

}
