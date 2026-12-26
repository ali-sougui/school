# Logiciel de gestion scolaire — v1

## But du produit
Application web pour l'administration d'un établissement scolaire (école, université, institut de langue),
d'abord pour le Tchad. La v1 couvre uniquement : inscription des élèves et suivi des frais de scolarité.
Utilisateur unique en v1 : l'administrateur de l'établissement (direction / secrétariat).

## Périmètre v1 (ne pas élargir)
- US1 Connexion d'un administrateur à SON établissement
- US2 Années scolaires et classes
- US3 Frais par classe (inscription + scolarité)
- US4 Inscription, liste et recherche d'élèves
- US5 Enregistrement des paiements (espèces, Mobile Money saisi à la main, virement)
- US6 Reçu imprimable numéroté
- US7 Solde par élève et impayés par classe

Hors périmètre v1 : notes, absences, bulletins, communication, cours, portail parents/élèves,
paiement en ligne, SMS, application mobile. Si une tâche semble l'exiger, s'arrêter et demander.

## Stack
- Java 21, Spring Boot 4, Maven (wrapper `./mvnw`)
- Thymeleaf + htmx (rendu serveur, pas de front séparé)
- PostgreSQL, schéma géré uniquement par Flyway (`src/main/resources/db/migration`)
- Spring Security (connexion par mot de passe) — ajouté en semaine 2
- Tests : JUnit 5 + Testcontainers (vrai PostgreSQL, jamais H2)
- Docker / docker-compose, CI GitHub Actions
Les raisons de ces choix sont dans `docs/adr/`.

## Commandes
- Lancer la base en local : `cp .env.example .env` (une seule fois), puis `docker compose up -d`
- Lancer l'application : `./mvnw spring-boot:run`
- Tests + vérifications (à lancer avant de dire qu'une tâche est finie) : `./mvnw verify`

## Organisation du code
Packages par fonctionnalité, pas par couche technique :
`etablissement`, `anneescolaire`, `classe`, `eleve`, `frais`, `paiement`, `securite`.
Dans chaque package : `*Controller`, `*Service`, `*Repository`, entités ; templates dans
`templates/<fonctionnalite>/`. Noms du domaine en français (Eleve, Paiement, Classe).

## Cycle d'ingénierie : conception → code → vérification → validation → documentation
La conception est la source de vérité. Le code la suit, jamais l'inverse.

### Conception (`docs/conception/`, diagrammes en Mermaid pour être versionnés et lisibles sur GitHub)
- `cas-utilisation.md` : acteurs et cas d'utilisation (US1 à US7)
- `modele-domaine.md` : diagramme de classes du domaine + invariants métier écrits en clair
  (ex. « un paiement n'est jamais modifié », « solde = frais − paiements valides »)
- `sequences/` : un diagramme de séquence par flux important (inscription, paiement, annulation)
- `etats.md` : diagrammes d'états des objets qui ont un cycle de vie (ex. paiement : VALIDE → ANNULE)
- `tracabilite.md` : tableau US → règles métier → classes → tests qui les vérifient

### Règle de synchronisation (obligatoire)
- Avant de coder une US : vérifier que sa conception existe ; sinon l'écrire d'abord (dans sa propre PR).
  Les règles non encore validées par Ali sont marquées « à valider » dans la conception.
- Toute modification du code qui change le domaine (entité, attribut, relation, règle), un flux ou un état
  met à jour la conception correspondante DANS LA MÊME pull request.
- En fin de tâche : vérifier explicitement que les entités et migrations correspondent au diagramme
  de classes, et le signaler dans le résumé de la PR (« conception à jour » ou ce qui a changé).

### Vérification (« construit-on le produit correctement ? »)
- Tests unitaires pour chaque règle métier ; tests d'intégration Testcontainers pour la persistance et les écrans.
- Les tests d'acceptation portent le numéro de l'US : ex. `US5_unPaiementNeSePeutPasEtreModifie()`.
- `./mvnw verify` vert en local et en CI avant toute fusion.

### Validation (« construit-on le bon produit ? »)
- Chaque US a des critères d'acceptation dans son issue GitHub ; chacun est couvert par au moins un test.
- La validation finale se fait par démonstration à un établissement pilote (hors agent).

### Documentation
- `README.md` : à quoi sert le projet, comment le lancer, état actuel.
- `docs/adr/` : une page par décision d'architecture (contexte, décision, alternatives, conséquences).
- `CHANGELOG.md` : mis à jour à chaque fonctionnalité visible.

## Règles non négociables
1. **Multi-établissement** : toute table métier a une colonne `etablissement_id` NOT NULL.
   Toute requête filtre sur l'établissement de l'utilisateur connecté. Aucune exception.
   Un test vérifie qu'un admin de l'établissement A ne voit jamais les données de B.
2. **Argent** : montants en `long`, en FCFA (entiers). Jamais `double` ni `float`.
3. **Paiements immuables** : jamais d'UPDATE ni de DELETE sur un paiement.
   Une erreur se corrige par une écriture d'annulation liée au paiement d'origine.
4. **Schéma** : uniquement par migration Flyway. Jamais `ddl-auto=update`. Ne jamais modifier
   une migration déjà fusionnée sur `main` : en créer une nouvelle.
5. **Tests** : pas de tâche terminée sans tests et sans `./mvnw verify` vert.
6. **Secrets** : aucun mot de passe ni clé dans le dépôt. Variables d'environnement uniquement.
7. **Dépendances** : ne pas ajouter de nouvelle dépendance Maven sans le demander d'abord.

## Parties sensibles (relecture obligatoire par Ali)
À la demande d'Ali (26/12/2026, « faites tout maintenant »), ces parties sont écrites par Claude,
marquées `PARTIE RÉSERVÉE À ALI` dans le code, et ne sont fusionnées qu'après relecture ligne à ligne par Ali :
- Le filtre d'isolation entre établissements (`EtablissementCourant`, ADR 0005)
- Le calcul du solde d'un élève

## Façon de travailler
- **Mode autonome** : Claude enchaîne les tâches sans attendre de validation et explique ses choix dans chaque PR.
  Il s'arrête et ouvre une issue avec l'étiquette `décision` uniquement pour :
  une règle métier incertaine qui touche l'argent ou les données des élèves, une nouvelle dépendance,
  les parties réservées à Ali, ou un changement des règles non négociables.
  En attendant la réponse, il avance sur ce qui n'en dépend pas.
- **Suivi** : l'issue épinglée « 📋 Suivi de la v1 » est mise à jour à chaque étape (tableau + commentaire).
- **Fusion** : Claude ne fusionne jamais une PR ; Ali relit et fusionne. Les branches sont empilées
  (chaque PR part de la précédente) tant que les précédentes ne sont pas fusionnées.
- Une tâche = une issue = une branche (`feat/...`, `fix/...`, `docs/...`) = une pull request.
  Jamais de commit direct sur `main`.
- Messages de commit au format Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`).
- Aucune mention d'outil de génération (« généré avec… », `Co-Authored-By`) dans les commits, PR, issues ou documents.
- Expliquer brièvement chaque choix non évident : Ali relit tout et doit pouvoir l'expliquer.
- En cas de doute sur une règle métier : poser la question, ne jamais inventer.
- Remplir le modèle de pull request (`.github/pull_request_template.md`) en entier.
