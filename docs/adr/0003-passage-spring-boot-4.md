# ADR 0003 — Spring Boot 4 au lieu de Spring Boot 3

- Statut : accepté
- Date : 2026-12-26
- Modifie : ADR 0001 (version de Spring Boot uniquement ; le reste de la stack est inchangé)

## Contexte
- L'ADR 0001 et `CLAUDE.md` indiquaient Spring Boot 3, mais le projet a été généré en Spring Boot 4.2.0.
- Le logiciel gère de l'argent et des données personnelles : il doit recevoir les correctifs de sécurité.
- Le support gratuit (open source) de la dernière branche 3.x (3.5) s'est terminé mi-2026.

## Décision
- Garder Spring Boot 4 (actuellement 4.2.0), avec Java 21.
- Corriger `CLAUDE.md` en conséquence.

## Alternatives écartées
- Redescendre en Spring Boot 3.5 : plus de tutoriels disponibles, mais plus de correctifs de sécurité
  gratuits, et une migration vers la 4 serait de toute façon à faire plus tard.

## Conséquences
- (+) Correctifs de sécurité pour les années à venir ; pas de migration majeure à prévoir avant longtemps.
- (+) Le code reste écrit de la même façon (contrôleurs, services, JPA, Thymeleaf, Flyway).
- (−) Beaucoup de ressources en ligne parlent encore de Spring Boot 3 : certains noms ont changé
  (starters découpés comme `spring-boot-starter-webmvc`, Spring Security 7). Les différences
  rencontrées seront signalées dans les pull requests.
