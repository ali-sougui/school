# Changelog

Toutes les évolutions notables du projet sont notées ici.
Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [Non publié]

### Ajouté
- Socle technique : Spring Boot 4, PostgreSQL 17 en local via Docker Compose, Flyway, tests Testcontainers.
- Configuration de la base par variables d'environnement (fichier `.env` local, jamais commité).
- CI GitHub Actions qui lance `./mvnw verify` sur chaque pull request.
- Documentation : README, ADR 0003 (Spring Boot 4).
