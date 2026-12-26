# Logiciel de gestion scolaire

Application web pour l'administration d'un établissement scolaire (école, université, institut de langue),
d'abord pour le Tchad. La v1 couvre l'inscription des élèves et le suivi des frais de scolarité
(paiements, reçus, soldes, impayés). Plusieurs établissements utilisent la même instance,
chacun ne voit que ses propres données.

## État actuel
- ✅ US1 : connexion d'un administrateur à son établissement.
- ✅ US2 : années scolaires et classes.
- ✅ US3 : frais par classe.
- ✅ US4 : inscription, réinscription, liste par classe et recherche instantanée des élèves.
- ✅ US5 : paiements (espèces, Mobile Money, virement) et annulations, solde par année.
- ✅ US6 : reçu imprimable numéroté (montant en lettres, duplicata, mention ANNULÉ).
- ✅ US7 : solde par élève, impayés par classe (imprimables), synthèse de l'année et tableau de bord.
- ✅ Sécurité : changement de mot de passe, blocage 15 minutes après 5 essais ratés.

**La v1 est complète** ; elle attend la relecture des pull requests et la démonstration à l'école pilote. Avancement détaillé : [Suivi de la v1](https://github.com/ali-sougui/school/issues/11).

## Prérequis
- Java 21
- Docker (avec Docker Compose)

## Lancer le projet en local
```bash
cp .env.example .env          # une seule fois, puis choisir un mot de passe dans .env
docker compose up -d          # démarre PostgreSQL
./mvnw spring-boot:run        # démarre l'application sur http://localhost:8080
```

## Créer un établissement et ses comptes
Il n'y a pas d'écran pour cela en v1 (décision D1) : on utilise les scripts de `scripts/`,
avec la base lancée (`docker-compose up -d`).

```bash
# Nouvel établissement + son premier administrateur
docker-compose exec -T postgres psql -U school -d school \
  -v nom="Lycée ABC" -v ville="N'Djamena" \
  -v identifiant="secretariat.lycee-abc" -v nom_complet="Fatimé Abakar" \
  -v mot_de_passe="un-mot-de-passe-solide" \
  < scripts/creer-etablissement.sql

# Administrateur supplémentaire dans un établissement existant (son id)
docker-compose exec -T postgres psql -U school -d school \
  -v etablissement_id=1 -v identifiant="direction.lycee-abc" \
  -v nom_complet="Moussa Mahamat" -v mot_de_passe="un-mot-de-passe-solide" \
  < scripts/creer-administrateur.sql

# Désactiver / réactiver un compte
docker-compose exec -T postgres psql -U school -d school \
  -c "UPDATE utilisateur SET actif = FALSE WHERE identifiant = 'secretariat.lycee-abc'"
```
Le mot de passe est haché par PostgreSQL (BCrypt) avant d'être enregistré : il n'est jamais stocké en clair.
Attention : il reste dans l'historique du terminal. Donnez un mot de passe provisoire : l'administrateur
le change lui-même en cliquant sur son nom en haut à droite (« Changer mon mot de passe »).

Ensuite : http://localhost:8080 → page de connexion.

## Tests
```bash
./mvnw verify
```
Les tests démarrent leur propre PostgreSQL avec Testcontainers (Docker doit tourner).
La même commande est lancée par la CI GitHub Actions sur chaque pull request.

## Configuration
Aucun secret dans le dépôt. L'application lit ces variables d'environnement
(en local, depuis le fichier `.env`) :

| Variable      | Rôle                         | Défaut      |
|---------------|------------------------------|-------------|
| `DB_HOST`     | hôte PostgreSQL              | `localhost` |
| `DB_PORT`     | port PostgreSQL              | `5432`      |
| `DB_NAME`     | nom de la base               | —           |
| `DB_USER`     | utilisateur                  | —           |
| `DB_PASSWORD` | mot de passe                 | —           |

## Stack
Java 21, Spring Boot 4, Thymeleaf + htmx, PostgreSQL 17, Flyway, Testcontainers.
Les raisons de ces choix sont dans [`docs/adr/`](docs/adr/).

## Documentation
- [`docs/adr/`](docs/adr/) : décisions d'architecture
- [`docs/conception/`](docs/conception/) : cas d'utilisation, modèle du domaine, séquences, états, traçabilité
- [Suivi de l'avancement](https://github.com/ali-sougui/school/issues/11) : tableau de bord de la v1
- [`CHANGELOG.md`](CHANGELOG.md) : évolutions visibles
