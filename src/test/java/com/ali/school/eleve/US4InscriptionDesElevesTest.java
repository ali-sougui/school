package com.ali.school.eleve;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.IntrouvableException;
import com.ali.school.commun.RegleMetierException;
import java.time.LocalDate;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

/** Tests d'acceptation de US4 — Inscription, liste et recherche d'élèves. */
class US4InscriptionDesElevesTest extends TestIntegration {

	@Autowired
	AnneeScolaireService annees;

	@Autowired
	ClasseService classes;

	@Autowired
	InscriptionService service;

	AnneeScolaire annee;

	Classe cm2a;

	Classe cm2b;

	@BeforeEach
	void uneAnneeEtDeuxClasses() {
		annee = annees.creer(etablissementA, "2026-2027", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
		cm2a = classes.creer(etablissementA, annee.getId(), "CM2 A");
		cm2b = classes.creer(etablissementA, annee.getId(), "CM2 B");
	}

	private static IdentiteEleve identite(String nom, String prenom) {
		return new IdentiteEleve(nom, prenom, Sexe.F, LocalDate.of(2015, 3, 2), "Abakar Mahamat", "66 12 34 56");
	}

	@Test
	void US4_lAdministrateurInscritUnNouvelEleveDepuisLEcran() throws Exception {
		mockMvc.perform(post("/eleves").with(user(adminA())).with(csrf())
				.param("nom", "ABAKAR").param("prenom", "Fatimé").param("sexe", "F")
				.param("dateNaissance", "2015-03-02").param("classeId", cm2a.getId().toString()))
			.andExpect(status().is3xxRedirection());

		List<LigneEleve> eleves = service.elevesDeLaClasse(etablissementA, cm2a.getId());
		assertThat(eleves).hasSize(1);
		assertThat(eleves.get(0).matricule()).isEqualTo("2026-0001");

		mockMvc.perform(get("/eleves/{id}", eleves.get(0).eleveId()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("ABAKAR")))
			.andExpect(content().string(Matchers.containsString("2026-0001")))
			.andExpect(content().string(Matchers.containsString("CM2 A")));
	}

	@Test
	void US4_uneSaisieIncompleteReafficheLeFormulaireAvecLesValeurs() throws Exception {
		mockMvc.perform(post("/eleves").with(user(adminA())).with(csrf())
				.param("nom", "ABAKAR").param("prenom", "").param("sexe", "F")
				.param("classeId", cm2a.getId().toString()))
			.andExpect(status().isOk())
			.andExpect(model().attribute("erreur", Matchers.containsString("prénom")))
			.andExpect(content().string(Matchers.containsString("value=\"ABAKAR\"")));

		assertThat(service.elevesDeLaClasse(etablissementA, cm2a.getId())).isEmpty();
	}

	@Test
	void US4_chaqueNouvelEleveRecoitUnMatriculeUnique() {
		Inscription premier = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());
		Inscription second = service.inscrireNouvelEleve(etablissementA, identite("MAHAMAT", "Ali"), cm2b.getId());
		// Une erreur de saisie ne consomme pas de numéro (pas de trou).
		assertThatThrownBy(() -> service.inscrireNouvelEleve(etablissementA, identite("", "X"), cm2a.getId()))
			.isInstanceOf(RegleMetierException.class);
		Inscription troisieme = service.inscrireNouvelEleve(etablissementA, identite("OUMAR", "Zara"), cm2a.getId());

		assertThat(service.trouverEleve(etablissementA, premier.getEleveId()).getMatricule()).isEqualTo("2026-0001");
		assertThat(service.trouverEleve(etablissementA, second.getEleveId()).getMatricule()).isEqualTo("2026-0002");
		assertThat(service.trouverEleve(etablissementA, troisieme.getEleveId()).getMatricule()).isEqualTo("2026-0003");

		// Chaque établissement a sa propre numérotation.
		AnneeScolaire anneeB = annees.creer(etablissementB, "2026-2027", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
		Classe classeB = classes.creer(etablissementB, anneeB.getId(), "6e");
		Inscription chezB = service.inscrireNouvelEleve(etablissementB, identite("DJIMET", "Paul"), classeB.getId());
		assertThat(service.trouverEleve(etablissementB, chezB.getEleveId()).getMatricule()).isEqualTo("2026-0001");
	}

	@Test
	void US4_unEleveNePeutPasEtreInscritDeuxFoisLaMemeAnnee() {
		Inscription inscription = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());

		assertThatThrownBy(() -> service.reinscrire(etablissementA, inscription.getEleveId(), cm2b.getId()))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("déjà inscrit");
		// La base refuse aussi.
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO inscription (etablissement_id, eleve_id, classe_id, annee_id, date_inscription) VALUES (?, ?, ?, ?, CURRENT_DATE)",
				etablissementA, inscription.getEleveId(), cm2b.getId(), annee.getId()))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void US4_unEleveConnuSeReinscritSansRessaisie() throws Exception {
		Inscription ancienne = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());
		AnneeScolaire suivante = annees.creer(etablissementA, "2027-2028", LocalDate.of(2027, 10, 1), LocalDate.of(2028, 6, 30));
		Classe sixieme = classes.creer(etablissementA, suivante.getId(), "6e A");
		annees.definirEnCours(etablissementA, suivante.getId());

		mockMvc.perform(post("/eleves/{id}/inscriptions", ancienne.getEleveId()).with(user(adminA())).with(csrf())
				.param("classeId", sixieme.getId().toString()))
			.andExpect(flash().attribute("succes", Matchers.containsString("réinscrit")));

		assertThat(service.inscriptionsDeLEleve(etablissementA, ancienne.getEleveId()))
			.extracting(InscriptionDetail::annee, InscriptionDetail::classe)
			.containsExactly(org.assertj.core.groups.Tuple.tuple("2027-2028", "6e A"),
					org.assertj.core.groups.Tuple.tuple("2026-2027", "CM2 A"));
		// Le matricule ne change pas.
		assertThat(service.trouverEleve(etablissementA, ancienne.getEleveId()).getMatricule()).isEqualTo("2026-0001");
	}

	@Test
	void US4_onNInscritQueDansUneClasseDeLAnneeEnCours() {
		AnneeScolaire autre = annees.creer(etablissementA, "2027-2028", LocalDate.of(2027, 10, 1), LocalDate.of(2028, 6, 30));
		Classe classeAutreAnnee = classes.creer(etablissementA, autre.getId(), "6e A");

		assertThatThrownBy(() -> service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"),
				classeAutreAnnee.getId()))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("année en cours");
	}

	@Test
	void US4_onPeutCorrigerLaClasseDansLaMemeAnnee() {
		Inscription inscription = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());

		service.changerDeClasse(etablissementA, inscription.getId(), cm2b.getId());

		assertThat(service.elevesDeLaClasse(etablissementA, cm2a.getId())).isEmpty();
		assertThat(service.elevesDeLaClasse(etablissementA, cm2b.getId())).hasSize(1);
	}

	@Test
	void US4_laListeDUneClasseEstAlphabetique() throws Exception {
		service.inscrireNouvelEleve(etablissementA, identite("OUMAR", "Zara"), cm2a.getId());
		service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());
		service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Ali"), cm2a.getId());

		assertThat(service.elevesDeLaClasse(etablissementA, cm2a.getId()))
			.extracting(LigneEleve::prenom)
			.containsExactly("Ali", "Fatimé", "Zara");

		mockMvc.perform(get("/eleves").param("classeId", cm2a.getId().toString()).with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.stringContainsInOrder("Ali", "Fatimé", "Zara")));
	}

	@Test
	void US4_laRechercheTrouveParNomPrenomOuMatriculeSansAccents() throws Exception {
		service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());
		service.inscrireNouvelEleve(etablissementA, identite("MAHAMAT", "Ali"), cm2a.getId());

		assertThat(service.rechercher(etablissementA, "fatime")).extracting(Eleve::getNom).containsExactly("ABAKAR");
		assertThat(service.rechercher(etablissementA, "FATIMÉ aba")).hasSize(1);
		assertThat(service.rechercher(etablissementA, "2026-0002")).extracting(Eleve::getNom).containsExactly("MAHAMAT");
		assertThat(service.rechercher(etablissementA, "a%")).isEmpty(); // % n'est pas un joker
		assertThat(service.rechercher(etablissementA, "   ")).isEmpty();

		// Recherche instantanée (htmx) : renvoie le tableau avec la classe actuelle.
		mockMvc.perform(get("/eleves/recherche").param("q", "fatime").with(user(adminA())))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("ABAKAR")))
			.andExpect(content().string(Matchers.containsString("CM2 A")))
			.andExpect(content().string(Matchers.not(Matchers.containsString("<html"))));
	}

	@Test
	void US4_lIdentiteDUnElevePeutEtreCorrigee() throws Exception {
		Inscription inscription = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatime"), cm2a.getId());

		mockMvc.perform(post("/eleves/{id}/modifier", inscription.getEleveId()).with(user(adminA())).with(csrf())
				.param("nom", "ABAKAR").param("prenom", "Fatimé").param("sexe", "F"))
			.andExpect(status().is3xxRedirection());

		Eleve eleve = service.trouverEleve(etablissementA, inscription.getEleveId());
		assertThat(eleve.getPrenom()).isEqualTo("Fatimé");
		assertThat(eleve.getMatricule()).isEqualTo("2026-0001");
		assertThat(service.rechercher(etablissementA, "fatime")).hasSize(1);
	}

	@Test
	void US1_unAdminDeBNeVoitNiNeModifieLesElevesDeA() throws Exception {
		Inscription inscription = service.inscrireNouvelEleve(etablissementA, identite("ABAKAR", "Fatimé"), cm2a.getId());
		Long eleveId = inscription.getEleveId();

		assertThat(service.rechercher(etablissementB, "abakar")).isEmpty();
		mockMvc.perform(get("/eleves/recherche").param("q", "abakar").with(user(adminB())))
			.andExpect(content().string(Matchers.not(Matchers.containsString("ABAKAR"))));
		mockMvc.perform(get("/eleves/{id}", eleveId).with(user(adminB()))).andExpect(status().isNotFound());
		mockMvc.perform(get("/eleves").param("classeId", cm2a.getId().toString()).with(user(adminB())))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/eleves/{id}/modifier", eleveId).with(user(adminB())).with(csrf())
				.param("nom", "PIRATE").param("prenom", "X").param("sexe", "M"))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/inscriptions/{id}/classe", inscription.getId()).with(user(adminB())).with(csrf())
				.param("classeId", cm2b.getId().toString()))
			.andExpect(status().isNotFound());
		// B ne peut pas inscrire dans une classe de A.
		AnneeScolaire anneeB = annees.creer(etablissementB, "2026-2027", LocalDate.of(2026, 10, 1), LocalDate.of(2027, 6, 30));
		assertThat(anneeB).isNotNull();
		assertThatThrownBy(() -> service.inscrireNouvelEleve(etablissementB, identite("INTRUS", "X"), cm2a.getId()))
			.isInstanceOf(IntrouvableException.class);

		assertThat(service.trouverEleve(etablissementA, eleveId).getNom()).isEqualTo("ABAKAR");
	}

}
