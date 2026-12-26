package com.ali.school.paiement;

import static com.ali.school.paiement.ScenarioPaiement.especes;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ali.school.TestIntegration;
import com.ali.school.anneescolaire.AnneeScolaire;
import com.ali.school.anneescolaire.AnneeScolaireService;
import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import com.ali.school.commun.RegleMetierException;
import com.ali.school.eleve.Inscription;
import com.ali.school.eleve.InscriptionService;
import com.ali.school.frais.FraisClasseService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

/** Tests d'acceptation de US5 — Paiements et annulations. */
class US5PaiementsTest extends TestIntegration {

	@Autowired
	AnneeScolaireService annees;

	@Autowired
	ClasseService classes;

	@Autowired
	FraisClasseService frais;

	@Autowired
	InscriptionService inscriptions;

	@Autowired
	PaiementService service;

	@Autowired
	PaiementRepository paiements;

	@Autowired
	CalculSolde calculSolde;

	ScenarioPaiement scenario;

	Classe cm2;

	Inscription fatime;

	Long adminAId;

	@BeforeEach
	void uneEleveQuiDoit100000() {
		scenario = new ScenarioPaiement(annees, classes, frais, inscriptions, jdbc);
		AnneeScolaire annee = scenario.annee(etablissementA);
		cm2 = scenario.classeA100000(etablissementA, annee, "CM2 A");
		fatime = scenario.eleve(etablissementA, cm2, "ABAKAR");
		adminAId = scenario.utilisateur("admin.a");
	}

	private long reste() {
		return calculSolde.soldeDeLInscription(etablissementA, fatime.getId()).reste();
	}

	@Test
	void US5_lAdministrateurEnregistreUnPaiementDepuisLEcran() throws Exception {
		mockMvc.perform(post("/inscriptions/{id}/paiements", fatime.getId()).with(user(adminA())).with(csrf())
				.param("montant", "60 000").param("mode", "MOBILE_MONEY").param("operateur", "AIRTEL_MONEY")
				.param("reference", "AM-778899").param("datePaiement", LocalDate.now().minusDays(1).toString()))
			.andExpect(status().is3xxRedirection())
			.andExpect(flash().attribute("succes", Matchers.containsString("reçu n° 000001")));

		assertThat(reste()).isEqualTo(40_000);
		mockMvc.perform(get("/eleves/{id}", fatime.getEleveId()).with(user(adminA())))
			.andExpect(content().string(Matchers.containsString("AM-778899")))
			.andExpect(content().string(Matchers.containsString("Airtel Money")))
			.andExpect(content().string(Matchers.containsString("40\u00a0000\u00a0FCFA")));
	}

	@Test
	void US5_uneSaisieInvalideAfficheUneErreurSansRienEnregistrer() throws Exception {
		mockMvc.perform(post("/inscriptions/{id}/paiements", fatime.getId()).with(user(adminA())).with(csrf())
				.param("montant", "5000").param("mode", "MOBILE_MONEY").param("operateur", "")
				.param("reference", "").param("datePaiement", LocalDate.now().toString()))
			.andExpect(flash().attribute("erreur", Matchers.containsString("opérateur")));

		assertThat(paiements.count()).isZero();
	}

	@Test
	void US5_laBaseRefuseUnPaiementMobileMoneySansReference() {
		assertThatThrownBy(() -> jdbc.update("""
				INSERT INTO paiement (etablissement_id, inscription_id, numero_recu, montant, mode, operateur, reference,
				                      date_paiement, saisi_le, saisi_par)
				VALUES (?, ?, 999, 1000, 'MOBILE_MONEY', 'AIRTEL_MONEY', NULL, CURRENT_DATE, now(), ?)
				""", etablissementA, fatime.getId(), adminAId))
			.isInstanceOf(DataAccessException.class);
	}

	@Test
	void US5_unPaiementNeSePeutPasEtreModifie() {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(50_000), adminAId);

		assertThatThrownBy(() -> jdbc.update("UPDATE paiement SET montant = 5000 WHERE id = ?", paiement.getId()))
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("écriture seule");
		assertThat(service.trouver(etablissementA, paiement.getId()).getMontant()).isEqualTo(50_000);
	}

	@Test
	void US5_unPaiementNeSePeutPasEtreSupprime() {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(50_000), adminAId);

		assertThatThrownBy(() -> jdbc.update("DELETE FROM paiement WHERE id = ?", paiement.getId()))
			.isInstanceOf(DataAccessException.class)
			.hasMessageContaining("écriture seule");
		assertThatThrownBy(() -> paiements.delete(paiement)).isInstanceOf(DataAccessException.class);
		assertThat(paiements.count()).isEqualTo(1);
	}

	@Test
	void US5_unPaiementNePeutPasDepasserLeResteAPayer() {
		assertThatThrownBy(() -> service.enregistrer(etablissementA, fatime.getId(), especes(100_001), adminAId))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("dépasse le reste à payer");

		service.enregistrer(etablissementA, fatime.getId(), especes(100_000), adminAId);
		assertThat(reste()).isZero();
		assertThatThrownBy(() -> service.enregistrer(etablissementA, fatime.getId(), especes(1), adminAId))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("Rien à payer");
	}

	@Test
	void US5_annulerUnPaiementNeLeModifiePasEtRendLeMontantDu() throws Exception {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(60_000), adminAId);
		Map<String, Object> avant = jdbc.queryForMap("SELECT * FROM paiement WHERE id = ?", paiement.getId());

		mockMvc.perform(post("/paiements/{id}/annulation", paiement.getId()).with(user(adminA())).with(csrf())
				.param("motif", "Erreur : 60 000 au lieu de 6 000"))
			.andExpect(flash().attribute("succes", Matchers.containsString("annulé")));

		assertThat(jdbc.queryForMap("SELECT * FROM paiement WHERE id = ?", paiement.getId())).isEqualTo(avant);
		assertThat(reste()).isEqualTo(100_000);
		mockMvc.perform(get("/eleves/{id}", fatime.getEleveId()).with(user(adminA())))
			.andExpect(content().string(Matchers.containsString("Annulé")))
			.andExpect(content().string(Matchers.containsString("Erreur : 60 000 au lieu de 6 000")));
	}

	@Test
	void US5_unPaiementNSAnnuleQuUneFois() {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(60_000), adminAId);
		AnnulationPaiement annulation = service.annuler(etablissementA, paiement.getId(), "Erreur", adminAId);

		assertThatThrownBy(() -> service.annuler(etablissementA, paiement.getId(), "Encore", adminAId))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("déjà annulé");
		// Une annulation ne se modifie ni ne se supprime (donc ne s'« annule » pas).
		assertThatThrownBy(() -> jdbc.update("DELETE FROM annulation_paiement WHERE id = ?", annulation.getId()))
			.isInstanceOf(DataAccessException.class);
		assertThatThrownBy(() -> jdbc.update("UPDATE annulation_paiement SET motif = 'x' WHERE id = ?", annulation.getId()))
			.isInstanceOf(DataAccessException.class);
	}

	@Test
	void US5_uneAnnulationExigeUnMotif() {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(60_000), adminAId);

		assertThatThrownBy(() -> service.annuler(etablissementA, paiement.getId(), "   ", adminAId))
			.isInstanceOf(RegleMetierException.class)
			.hasMessageContaining("motif");
		assertThat(reste()).isEqualTo(40_000);
	}

	@Test
	void US5_deuxEncaissementsSimultanesNeDepassentPasLeResteAPayer() throws Exception {
		CountDownLatch depart = new CountDownLatch(1);
		ExecutorService executeur = Executors.newFixedThreadPool(2);
		Callable<Boolean> encaisser60000 = () -> {
			depart.await();
			try {
				service.enregistrer(etablissementA, fatime.getId(), especes(60_000), adminAId);
				return true;
			}
			catch (RegleMetierException e) {
				return false;
			}
		};
		Future<Boolean> premier = executeur.submit(encaisser60000);
		Future<Boolean> second = executeur.submit(encaisser60000);
		depart.countDown();

		assertThat(List.of(premier.get(), second.get())).containsExactlyInAnyOrder(true, false);
		assertThat(reste()).isEqualTo(40_000);
		executeur.shutdown();
	}

	@Test
	void US1_unAdminDeBNePeutNiEncaisserNiAnnulerChezA() throws Exception {
		Paiement paiement = service.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId);

		mockMvc.perform(post("/inscriptions/{id}/paiements", fatime.getId()).with(user(adminB())).with(csrf())
				.param("montant", "1000").param("mode", "ESPECES").param("datePaiement", LocalDate.now().toString()))
			.andExpect(status().isNotFound());
		mockMvc.perform(post("/paiements/{id}/annulation", paiement.getId()).with(user(adminB())).with(csrf())
				.param("motif", "pirate"))
			.andExpect(status().isNotFound());
		assertThatThrownBy(() -> service.enregistrer(etablissementB, fatime.getId(), especes(1000),
				scenario.utilisateur("admin.b")))
			.isInstanceOf(RuntimeException.class);

		assertThat(paiements.count()).isEqualTo(1);
		assertThat(reste()).isEqualTo(90_000);
	}

	@Test
	void US6_lesNumerosDeRecuSeSuiventSansTrou() {
		List<Long> numeros = new ArrayList<>();
		numeros.add(service.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId).getNumeroRecu());
		// Un paiement refusé ne consomme pas de numéro.
		assertThatThrownBy(() -> service.enregistrer(etablissementA, fatime.getId(), especes(999_999), adminAId))
			.isInstanceOf(RegleMetierException.class);
		numeros.add(service.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId).getNumeroRecu());
		Paiement annule = service.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId);
		service.annuler(etablissementA, annule.getId(), "Erreur", adminAId);
		numeros.add(annule.getNumeroRecu());
		// Un numéro annulé n'est jamais réutilisé.
		numeros.add(service.enregistrer(etablissementA, fatime.getId(), especes(10_000), adminAId).getNumeroRecu());

		assertThat(numeros).containsExactly(1L, 2L, 3L, 4L);
	}

	@Test
	void US6_deuxPaiementsSimultanesOntDesNumerosDifferents() throws Exception {
		int nombre = 8;
		List<Inscription> eleves = new ArrayList<>();
		for (int i = 0; i < nombre; i++) {
			eleves.add(scenario.eleve(etablissementA, cm2, "ELEVE" + i));
		}
		CountDownLatch depart = new CountDownLatch(1);
		ExecutorService executeur = Executors.newFixedThreadPool(nombre);
		List<Future<Long>> resultats = new ArrayList<>();
		for (Inscription eleve : eleves) {
			resultats.add(executeur.submit(() -> {
				depart.await();
				return service.enregistrer(etablissementA, eleve.getId(), especes(1_000), adminAId).getNumeroRecu();
			}));
		}
		depart.countDown();
		List<Long> numeros = new ArrayList<>();
		for (Future<Long> resultat : resultats) {
			numeros.add(resultat.get());
		}
		executeur.shutdown();

		assertThat(numeros).doesNotHaveDuplicates().containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
	}

}
