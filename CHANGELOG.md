# Changelog

Toutes les évolutions notables du projet sont notées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [Non publié]

### Ajouté
- **Sécurité du compte** : changement de mot de passe par l'administrateur, connexion bloquée 15 minutes
  après 5 essais ratés.
- **US7 Impayés** : liste imprimable des impayés par classe (du plus grand reste au plus petit, avec le
  téléphone du parent), synthèse de l'année par classe, chiffres clés sur l'accueil.
- **US6 Reçu** : reçu imprimable après chaque encaissement, montant en chiffres et en lettres,
  reste à payer, « DUPLICATA » à la réimpression, tampon « ANNULÉ » pour un paiement annulé.
- **US5 Paiements** : encaissement depuis la fiche élève (espèces, Airtel Money / Moov Money, virement),
  numéro de reçu automatique, annulation avec motif, total dû / payé / reste à payer par année.
  Paiements et annulations impossibles à modifier ou supprimer, même en base.
- **US4 Élèves** : inscription avec matricule automatique, fiche de l'élève, correction de l'identité,
  réinscription l'année suivante, changement de classe, liste par classe, recherche instantanée (htmx)
  sans tenir compte des accents ni des majuscules.
- **US3 Frais par classe** : frais d'inscription et de scolarité par classe, total dû, saisie « 100 000 » acceptée.
- **US2 Années scolaires et classes** : création des années, choix de l'année en cours, création des classes.
  Menu commun à toutes les pages.
- **US1 Connexion** : page de connexion, accueil de l'établissement, déconnexion. Un message unique
  en cas d'erreur, comptes désactivables, mots de passe hachés (BCrypt).
- Scripts `scripts/creer-etablissement.sql` et `scripts/creer-administrateur.sql`.
- Socle technique : Spring Boot 4, PostgreSQL 17 en local via Docker Compose, Flyway, tests Testcontainers.
- Configuration de la base par variables d'environnement (fichier `.env` local, jamais commité).
- CI GitHub Actions qui lance `./mvnw verify` sur chaque pull request.
- Documentation : README, ADR 0003 (Spring Boot 4).
- Conception initiale de la v1 (`docs/conception/`) : cas d'utilisation, modèle du domaine,
  séquences (connexion, inscription, paiement, annulation), états, traçabilité.
- ADR 0004 (annulation d'un paiement par une écriture séparée), ADR 0005 (isolation entre établissements).
