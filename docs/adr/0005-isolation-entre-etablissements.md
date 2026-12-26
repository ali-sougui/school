# ADR 0005 — Isolation entre établissements : partage du travail

- Statut : proposé — **le point « mécanisme » attend la décision d'Ali**
- Date : 2026-12-26
- Complète : ADR 0002 (une base partagée, une colonne `etablissement_id`)

## Contexte
- Règle n°1 : toute requête filtre sur l'établissement de l'utilisateur connecté.
- Le filtre d'isolation est réservé à Ali ; le reste du code est écrit dans les PR de chaque US. Il faut une frontière claire.

## Décision
**Dans le code de chaque US :**
- Chaque méthode de repository reçoit l'`etablissementId` explicitement
  (ex. `findByEtablissementIdAndId(etablissementId, id)`). Aucune méthode non filtrée n'est utilisée
  pour les données métier (`findById`, `findAll` interdits sur ces tables).
- Les contrôleurs obtiennent l'établissement par une interface `EtablissementCourant`
  (package `securite`) : `Long id()`. Ils ne le lisent **jamais** dans l'URL ou un formulaire.
- Un test « A ne voit pas B » pour chaque écran.

**Ce qu'Ali écrit (partie réservée) :**
- L'implémentation de `EtablissementCourant` (à partir de l'utilisateur connecté).
- Le mécanisme de filtre transverse s'il en veut un en plus (filtre Hibernate ou Row-Level Security
  PostgreSQL) : ce serait une deuxième barrière, en plus du filtre explicite.

## Alternatives écartées
- **Uniquement un filtre automatique** (Hibernate `@Filter` ou RLS) : un seul oubli de configuration
  et tout est exposé ; plus difficile à lire et à tester pour un débutant.
- **Uniquement le filtre explicite** : facile à lire, mais repose sur la discipline → d'où les tests
  « A ne voit pas B » obligatoires, et la RLS gardée comme renfort possible.

## Conséquences
- (+) Le filtre se voit dans chaque requête : facile à relire et à expliquer.
- (+) Ali garde la main sur la pièce la plus sensible (qui est connecté, à quel établissement).
- (−) Plus de paramètres dans les méthodes.
- **Dépendance** : tant que l'implémentation d'Ali n'existe pas, l'application ne fonctionne pas de bout
  en bout ; les tests utilisent une implémentation de test.
