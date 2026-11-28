# Logiciel de gestion scolaire — v1

## But du produit
Application web pour l'administration d'un établissement scolaire (école, université, institut de langue),
d'abord pour le Tchad. La v1 couvre uniquement : inscription des élèves et suivi des frais de scolarité.
Utilisateur unique en v1 : l'administrateur de l'établissement (direction / secrétariat).

## Périmètre v1 (ne pas élargir)
1. Connexion d'un administrateur à SON établissement
2. Années scolaires et classes
3. Frais par classe (inscription + scolarité)
4. Inscription, liste et recherche d'élèves
5. Enregistrement des paiements (espèces, Mobile Money saisi à la main, virement)
6. Reçu imprimable numéroté
7. Solde par élève et impayés par classe

Hors périmètre v1 : notes, absences, bulletins, communication, cours, portail parents/élèves,
paiement en ligne, SMS, application mobile. Si une tâche semble l'exiger, s'arrêter et demander.

## Stack
- Java 21, Spring Boot 3, Maven (wrapper `./mvnw`)
- Thymeleaf + htmx (rendu serveur, pas de front séparé)
- PostgreSQL, schéma géré uniquement par Flyway (`src/main/resources/db/migration`)
- Spring Security (connexion par mot de passe) — ajouté en semaine 2
- Tests : JUnit 5 + Testcontainers (vrai PostgreSQL, jamais H2)
- Docker / docker-compose, CI GitHub Actions

## Commandes
- Lancer la base en local : `docker compose up -d`
- Lancer l'application : `./mvnw spring-boot:run`
- Tests + vérifications (à lancer avant de dire qu'une tâche est finie) : `./mvnw verify`

## Organisation du code
Packages par fonctionnalité, pas par couche technique :
`etablissement`, `anneescolaire`, `classe`, `eleve`, `frais`, `paiement`, `securite`.
Dans chaque package : `*Controller`, `*Service`, `*Repository`, entités, et les templates dans
`templates/<fonctionnalite>/`. Noms du domaine en français (Eleve, Paiement, Classe), code technique standard Spring.

## Règles non négociables
1. **Multi-établissement** : toute table métier a une colonne `etablissement_id` NOT NULL.
   Toute requête filtre sur l'établissement de l'utilisateur connecté. Aucune exception.
   Un test vérifie qu'un admin de l'établissement A ne voit jamais les données de B.
2. **Argent** : montants en `long`, en FCFA (entiers). Jamais `double` ni `float`.
3. **Paiements immuables** : jamais d'UPDATE ni de DELETE sur un paiement.
   Une erreur se corrige par une écriture d'annulation liée au paiement d'origine.
4. **Schéma** : uniquement par migration Flyway. Jamais `ddl-auto=update`. Ne jamais modifier
   une migration déjà fusionnée sur `main` : en créer une nouvelle.
5. **Tests** : chaque règle métier a au moins un test. Pas de tâche terminée sans `./mvnw verify` vert.
6. **Secrets** : aucun mot de passe ni clé dans le dépôt. Variables d'environnement uniquement.
7. **Dépendances** : ne pas ajouter de nouvelle dépendance Maven sans le demander d'abord.

## Parties réservées à Ali (ne pas les implémenter, seulement relire ou proposer des tests)
- Le filtre d'isolation entre établissements
- Le calcul du solde d'un élève

## Façon de travailler
- Toujours proposer un plan avant de coder ; attendre la validation.
- Une tâche = une branche (`feat/...`, `fix/...`) = une pull request. Jamais de commit direct sur `main`.
- Messages de commit au format Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `chore:`).
- Expliquer brièvement chaque choix non évident : Ali relit tout le code et doit pouvoir l'expliquer.
- Toute décision d'architecture notable → une page dans `docs/adr/` (contexte, décision, conséquences).
- Mettre à jour `README.md` et `CHANGELOG.md` quand une fonctionnalité visible change.
