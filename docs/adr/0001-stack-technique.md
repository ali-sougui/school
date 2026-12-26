# ADR 0001 — Stack technique de la v1

- Statut : accepté — version de Spring Boot modifiée par l'ADR 0003 (Spring Boot 4)
- Date : 2026-11-24

## Contexte
- Produit : application web de gestion (inscriptions, frais, paiements) — données relationnelles,
  argent, plusieurs établissements sur la même instance. Pas de calcul intensif, pas de temps réel.
- Équipe : un seul développeur, environ 5 à 7 h par semaine, v1 attendue avant Noël 2026 (~30 h).
- Utilisateurs au Tchad : connexions parfois lentes, ordinateurs modestes.
- Compétences existantes : Java (projet GAP en production, cours M1/M2).

## Critères de choix (par ordre d'importance)
1. Vitesse pour livrer une v1 correcte avec la compétence existante
2. Fiabilité sur l'argent (transactions, contraintes en base)
3. Sécurité standard sans code maison (authentification, isolation des données)
4. Pages légères pour des connexions lentes
5. Coût d'hébergement et valeur sur le marché de l'emploi

## Décision
- Java 21 + Spring Boot 3 : maîtrisé, écosystème mature (transactions, Spring Security, Flyway), très demandé.
- Rendu serveur Thymeleaf + htmx plutôt qu'une SPA (React) : un seul projet à maintenir, pas d'API
  séparée à construire, pages légères. Une API REST pourra être ajoutée le jour où une application mobile
  ou un portail parents en aura besoin.
- PostgreSQL : données relationnelles, transactions ACID et contraintes pour l'argent, gratuit,
  Row-Level Security disponible pour renforcer l'isolation entre établissements plus tard.
- Flyway : le schéma est versionné comme le code.
- Testcontainers : les tests tournent sur un vrai PostgreSQL, pas sur une base imitée.

## Alternatives écartées
- Python / Django : très bon choix pour ce type d'application (admin, ORM, auth, migrations intégrés).
  Écarté uniquement parce qu'il faudrait apprendre le langage et le framework pendant les 30 h de la v1.
- PHP / Laravel : très adapté aussi, hébergement bon marché. Même raison : non maîtrisé.
- Node.js / TypeScript : un seul langage front et back, mais à apprendre, et écosystème qui change vite.
- Go : excellent pour des services réseau performants (pressenti pour un futur module de paiement),
  moins « clé en main » pour une application de formulaires et de tableaux.
- Rust : sûreté mémoire et performance, mais développement plus lent ; la performance n'est pas
  le problème ici (un établissement = quelques centaines d'élèves).
- MongoDB : données fortement relationnelles et montants d'argent → une base relationnelle est plus sûre.

## Conséquences
- (+) v1 réaliste dans le temps disponible ; compétence Java renforcée et visible sur GitHub.
- (−) La JVM consomme plus de mémoire qu'une application Go ou PHP → hébergement un peu plus cher.
- (−) Interface moins riche qu'une SPA ; acceptable pour des écrans de formulaires et de listes.
- À revoir si : une équipe rejoint le projet avec une autre compétence, ou une application mobile devient prioritaire.
