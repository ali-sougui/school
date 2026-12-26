package com.ali.school.securite;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Affiche le formulaire de connexion ; le traitement du POST est fait par Spring Security. */
@Controller
class ConnexionController {

	@GetMapping("/connexion")
	String connexion() {
		return "securite/connexion";
	}

}
