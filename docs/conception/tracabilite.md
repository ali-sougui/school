# Traçabilité — US → règles → classes → tests

> Mise à jour dans **chaque** PR qui ajoute ou change une règle, une classe ou un test.
> Colonne « État » : ⏳ prévu · ✅ test écrit et vert.
> Les noms de tests sont prévus et pourront être ajustés à l'écriture (le tableau sera corrigé dans la même PR).

| US | Règle / critère | Classes | Test(s) | État |
|----|-----------------|---------|---------|------|
| US1 | CA1.1 connexion réussie | `SecuriteConfig`, `UtilisateurDetailsService` | `US1_unAdministrateurSeConnecteAvecSonMotDePasse` | ✅ |
| US1 | CA1.2 message unique en cas d'erreur | `SecuriteConfig`, `connexion.html` | `US1_unMauvaisMotDePasseAfficheUnMessageGenerique` | ✅ |
| US1 | CA1.3 compte désactivé | `UtilisateurConnecte.isEnabled` | `US1_unCompteDesactiveNePeutPasSeConnecter` | ✅ |
| US1 | CA1.4 pages protégées | `SecuriteConfig` | `US1_unePageProtegeeRedirigeVersLaConnexion`, `US1_laPageDeConnexionEstAccessibleSansEtreConnecte` | ✅ |
| US1 | R1 / CA1.5 isolation A ≠ B | `UtilisateurConnecte` (établissement lu en base) ; **filtre d'Ali** + repositories pour les US suivantes | `US1_unAdminDeANeVoitJamaisLesDonneesDeB` (accueil) ; un test par écran à chaque US | ✅ accueil · ⏳ autres écrans |
| US1 | R2 mot de passe haché (BCrypt, préfixe `{bcrypt}`) | `SecuriteConfig.passwordEncoder`, `scripts/creer-*.sql` | `US1_leMotDePasseEstStockeHache` | ✅ |
| US1 | CA1.7 changer son mot de passe | `MotDePasseService`, `MotDePasseController` | `US1_unAdministrateurChangeSonMotDePasse`, `US1_leChangementDeMotDePasseExigeLAncienEtUnNouveauConfirmeDe8Caracteres` | ✅ |
| US1 | CA1.8 blocage après 5 essais | `TentativesConnexion`, `SecuriteConfig` | `US1_apresCinqEchecsLeCompteEstBloqueQuinzeMinutes`, `US1_apresCinqEssaisRatesLaConnexionEstBloquee` | ✅ |
| US1 | CA1.9 remise à zéro après succès | `TentativesConnexion` | `US1_uneConnexionReussieRemetLeCompteurAZero`, `US1_uneConnexionReussieRemetLesEssaisAZero` | ✅ |
| US2 | R3 fin après début | `AnneeScolaire`, `CHECK` | `US2_uneAnneeDoitFinirApresSonDebut`, `US2_uneAnneeAvecDatesIncoherentesAfficheUneErreur` | ✅ |
| US2 | R4 libellé unique | `AnneeScolaireService`, `UNIQUE` | `US2_deuxAnneesNePeuventPasAvoirLeMemeLibelle` | ✅ |
| US2 | R5 une seule année en cours | `AnneeScolaireService`, index partiel | `US2_uneSeuleAnneeEnCoursParEtablissement`, `US2_redefinirLAnneeDejaEnCoursLaLaisseEnCours` | ✅ |
| US2 | R6 nom de classe unique dans l'année | `ClasseService`, index `lower(nom)` | `US2_deuxClassesDeLaMemeAnneeNePeuventPasAvoirLeMemeNom` | ✅ |
| US2 | CA2.1 / CA2.4 écrans années et classes | `AnneeScolaireController`, `ClasseController` | `US2_lAdministrateurCreeUneAnneeDepuisLEcran`, `US2_lAdministrateurCreeUneClasseDepuisLEcran` | ✅ |
| US2 | R1 isolation années / classes | `EtablissementCourant`, repositories, FK composites | `US1_unAdminDeANeVoitJamaisLesAnneesEtClassesDeB` | ✅ |
| US3 | R7 montants entiers ≥ 0 | `FraisClasse`, `CHECK`, `Fcfa.parser` | `US3_unFraisNePeutPasEtreNegatif`, `US3_laBaseRefuseUnMontantNegatif`, `US3_unMontantInvalideAfficheUneErreur` | ✅ |
| US3 | R8 frais modifiables | `FraisClasseService.fixer` | `US3_lesFraisPeuventEtreModifies` | ✅ |
| US3 | R8 … et le solde suit | `CalculSolde` | `US7_modifierLesFraisChangeLeSolde` | ✅ |
| US3 | CA3.1 écran des frais, total dû | `FraisClasseController`, `detail.html` | `US3_lAdministrateurFixeLesFraisDUneClasse`, `US3_uneClasseSansFraisEstSignalee`, `US3_leTotalDuEstInscriptionPlusScolarite` | ✅ |
| US3 | R1 isolation des frais | FK composite, `ClasseService.trouver` | `US1_unAdminDeBNePeutPasToucherAuxFraisDeA` | ✅ |
| US4 | R9 matricule unique et automatique, sans trou | `Compteurs`, `InscriptionService` | `US4_chaqueNouvelEleveRecoitUnMatriculeUnique` | ✅ |
| US4 | R10 une inscription par année | `InscriptionService`, `UNIQUE (eleve_id, annee_id)` | `US4_unEleveNePeutPasEtreInscritDeuxFoisLaMemeAnnee` | ✅ |
| US4 | CA4.3 réinscription | `InscriptionService.reinscrire` | `US4_unEleveConnuSeReinscritSansRessaisie` | ✅ |
| US4 | CA4.6 recherche dans l'établissement | `InscriptionService.rechercher`, `TexteRecherche` | `US4_laRechercheIgnoreAccentsEtMajuscules`, `US4_laRechercheTrouveParNomPrenomOuMatriculeSansAccents` | ✅ |
| US4 | CA4.1 inscription depuis l'écran | `EleveController` | `US4_lAdministrateurInscritUnNouvelEleveDepuisLEcran`, `US4_uneSaisieIncompleteReafficheLeFormulaireAvecLesValeurs` | ✅ |
| US4 | CA4.2 / D6 champs obligatoires | `Eleve` | `US4_nomPrenomEtSexeSontObligatoires`, `US4_lesChampsFacultatifsVidesSontIgnores`, `US4_laDateDeNaissanceDoitEtreDansLePasse`, `US4_unTelephoneAvecDesLettresEstRefuse` | ✅ |
| US4 | inscription dans l'année en cours seulement | `InscriptionService` | `US4_onNInscritQueDansUneClasseDeLAnneeEnCours` | ✅ |
| US4 | changement de classe, correction d'identité | `InscriptionService` | `US4_onPeutCorrigerLaClasseDansLaMemeAnnee`, `US4_lIdentiteDUnElevePeutEtreCorrigee` | ✅ |
| US4 | CA4.5 liste alphabétique | `InscriptionRepository.elevesDeLaClasse` | `US4_laListeDUneClasseEstAlphabetique` | ✅ |
| US4 | R1 isolation élèves | repositories, FK composites | `US1_unAdminDeBNeVoitNiNeModifieLesElevesDeA` | ✅ |
| US5 | R11 montant > 0 | `SaisiePaiement`, `CHECK` | `US5_unPaiementDoitAvoirUnMontantPositif` | ✅ |
| US5 | R12 champs selon le mode | `SaisiePaiement`, `CHECK` | `US5_unPaiementMobileMoneyExigeOperateurEtReference`, `US5_lesChampsInutilesDuModeSontIgnores`, `US5_laBaseRefuseUnPaiementMobileMoneySansReference` | ✅ |
| US5 | R13 pas de date future | `SaisiePaiement` | `US5_unPaiementNePeutPasEtreDateDansLeFutur` | ✅ |
| US5 | R14 paiement immuable | `Paiement` (`@Immutable`), trigger V5 | `US5_unPaiementNeSePeutPasEtreModifie`, `US5_unPaiementNeSePeutPasEtreSupprime` | ✅ |
| US5 | R15 annulation unique, motif obligatoire | `AnnulationPaiement`, `UNIQUE(paiement_id)`, trigger | `US5_unPaiementNSAnnuleQuUneFois`, `US5_uneAnnulationExigeUnMotif`, `US5_annulerUnPaiementNeLeModifiePasEtRendLeMontantDu` | ✅ |
| US5 | R16 pas de trop-perçu | `PaiementService` (verrou inscription) | `US5_unPaiementNePeutPasDepasserLeResteAPayer`, `US5_deuxEncaissementsSimultanesNeDepassentPasLeResteAPayer` | ✅ |
| US5 | CA5.1 écran d'encaissement | `PaiementController`, `fiche.html` | `US5_lAdministrateurEnregistreUnPaiementDepuisLEcran`, `US5_uneSaisieInvalideAfficheUneErreurSansRienEnregistrer` | ✅ |
| US5 | R1 isolation paiements | FK composites, `trouverInscription` | `US1_unAdminDeBNePeutNiEncaisserNiAnnulerChezA` | ✅ |
| US6 | R17 numéros sans trou ni doublon | `Compteurs`, `PaiementService` | `US6_lesNumerosDeRecuSeSuiventSansTrou`, `US6_deuxPaiementsSimultanesOntDesNumerosDifferents` | ✅ |
| US6 | R18 reçu annulé marqué | `recu.html` | `US6_leRecuDUnPaiementAnnuleAfficheAnnule` | ✅ |
| US6 | CA6.2 contenu du reçu, montant en lettres | `RecuController`, `MontantEnLettres` | `US6_leRecuAfficheToutesLesInformationsDuPaiement`, `US6_leMontantEstEcritEnLettres` (30 cas), `US6_surLeRecuLeMontantCommenceParUneMajusculeEtFiniParFrancsCfa` | ✅ |
| US6 | CA6.4 duplicata | `RecuController` | `US6_uneReimpressionPorteLaMentionDuplicata` | ✅ |
| US6 | impression juste après l'encaissement | `PaiementController` | `US6_apresUnPaiementOnArriveSurLeRecuAImprimer` | ✅ |
| US6 | R1 isolation des reçus | `PaiementService.trouver` | `US1_unAdminDeBNeVoitPasLesRecusDeA` | ✅ |
| US7 | R19 calcul du solde | **`CalculSolde` (partie réservée, relue par Ali)** | `US7_soldeEgalFraisMoinsPaiementsNonAnnules`, `US7_sansPaiementLeResteEstLeTotalDu`, `US7_uneClasseSansFraisDoitZero`, `US7_leSoldeNeMelangePasLesElevesNiLesEtablissements`, `US7_changerDeClasseAppliqueLesFraisDeLaNouvelleClasse` | ✅ |
| US7 | CA7.2 fiche : dû, payé, reste, historique | `EleveController`, `fiche.html` | `US7_laFicheEleveMontreTotalDuPayeResteEtHistorique` | ✅ |
| US7 | CA7.3 impayés d'une classe | `ImpayesService`, `impayes-classe.html` | `US7_lesImpayesListentLesSoldesPositifsDuPlusGrandAuPlusPetit`, `US7_unPaiementAnnuleRevientDansLesImpayes`, `US7_laPageDesImpayesDUneClasseAfficheLesMontantsEtLeTotal` | ✅ |
| US7 | CA7.4 synthèse de l'année et accueil | `ImpayesService.syntheseAnnee`, `AccueilController` | `US7_laSyntheseDonneLesTotauxParClasse`, `US7_unTropPercuNeCompensePasLaDetteDUnAutre` | ✅ |
| US7 | R1 isolation des impayés | `ClasseService.trouver`, `CalculSolde` | `US1_unAdminDeBNeVoitPasLesImpayesDeA` | ✅ |

## Décisions liées
Les choix `D1` à `D12` de [`modele-domaine.md`](modele-domaine.md) sont appliqués (26/12/2026).
