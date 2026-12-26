# Logiciel de gestion scolaire

Application web pour l'administration d'un établissement scolaire (école, université, institut de langue),
d'abord pour le Tchad. La v1 couvre l'inscription des élèves et le suivi des frais de scolarité
(paiements, reçus, soldes, impayés). Plusieurs établissements utilisent la même instance,
chacun ne voit que ses propres données.

## État actuel
Socle technique uniquement : l'application démarre et se connecte à PostgreSQL.
Aucune fonctionnalité métier n'est encore disponible. Voir `CHANGELOG.md`.

## Prérequis
- Java 21
- Docker (avec Docker Compose)

## Lancer le projet en local
```bash
cp .env.example .env          # une seule fois, puis choisir un mot de passe dans .env
docker compose up -d          # démarre PostgreSQL
./mvnw spring-boot:run        # démarre l'application sur http://localhost:8080
```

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
