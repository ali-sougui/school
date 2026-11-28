# ADR 0002 — Hébergement et stockage des données des établissements

- Statut : accepté (hébergeur précis choisi en semaine 5)
- Date : 2026-11-24

## Contexte
- Plusieurs établissements utiliseront le logiciel, chacun avec ses propres données (élèves, paiements).
- Un seul développeur pour installer, mettre à jour et dépanner.
- Expérience vécue sur GAP : un exécutable installé chez chaque utilisateur = une copie des fichiers
  par poste, des mises à jour à redistribuer, et le besoin de données partagées arrive très vite.
- Rappel : le dépôt GitHub contient le code, jamais les données. Les données vivent dans une base
  de données sur un serveur. Les secrets vivent dans des variables d'environnement.

## Options étudiées
1. Installation locale dans chaque établissement : fonctionne sans internet, données sur place ;
   mais une installation à maintenir par établissement, des sauvegardes dépendantes de l'établissement
   (panne, vol, coupure de courant), des mises à jour très coûteuses.
2. SaaS centralisé (une application et une base hébergées, tous les établissements s'y connectent) :
   une seule mise en production met tout le monde à jour, sauvegardes gérées ;
   mais nécessite internet, et les données sont hébergées hors de l'établissement.
3. Hybride (en ligne + mode hors-ligne avec synchronisation) : le plus robuste pour le terrain,
   mais beaucoup plus complexe (conflits de synchronisation).

## Décision
- Option 2, SaaS multi-établissement, pour la v1.
- Stratégie multi-tenant : une base partagée, un schéma partagé, une colonne `etablissement_id`
  sur chaque table métier, filtrée sur chaque requête et couverte par un test d'isolation.
  Alternatives gardées pour plus tard : un schéma par établissement, ou une base dédiée
  pour un grand client qui l'exigerait.
- Sauvegardes : base PostgreSQL managée avec sauvegardes automatiques quotidiennes
  + un export régulier (`pg_dump`) chez un second fournisseur (règle 3-2-1 : 3 copies, 2 supports, 1 hors site).
  Une restauration est testée au moins une fois par trimestre.
- Sécurité : HTTPS partout, chiffrement au repos fourni par l'hébergeur, aucun secret dans le dépôt.
- Réversibilité : chaque établissement peut exporter ses données (CSV/Excel) à tout moment.

## Conséquences
- (+) Une seule instance à maintenir ; même logiciel vendable à plusieurs établissements.
- (−) Un oubli de filtre `etablissement_id` exposerait des données d'un autre établissement → tests obligatoires,
  et Row-Level Security PostgreSQL envisagée.
- (−) Dépendance à la connexion internet des établissements → à valider avec l'école pilote ;
  un mode hors-ligne (option 3) sera étudié si le terrain l'exige.
- Question ouverte : vérifier la législation tchadienne sur les données personnelles
  (hébergement hors du pays, consentement des parents) avant le premier client payant.
