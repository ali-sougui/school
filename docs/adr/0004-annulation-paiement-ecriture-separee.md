# ADR 0004 — Annuler un paiement par une écriture séparée

- Statut : accepté (choix validé par Ali le 2026-12-26)
- Date : 2026-12-26

## Contexte
- Règle non négociable n°3 : un paiement n'est jamais modifié ni supprimé.
- Il faut pourtant pouvoir corriger une erreur de saisie (ex. 50 000 FCFA saisis au lieu de 5 000).
- La première version de `CLAUDE.md` parlait d'un état « VALIDE → ANNULE », ce qui suggérait
  une colonne `statut` modifiée — donc un UPDATE, contradictoire avec la règle.

## Décision
- Une table `annulation_paiement` séparée : `paiement_id` (unique), `motif`, `annule_le`, `annule_par`.
- Annuler = **insérer** une ligne dans cette table. La table `paiement` n'est jamais touchée.
- L'état « annulé » se déduit : il existe une annulation pour ce paiement.
- Les deux tables sont protégées en base : un trigger PostgreSQL refuse tout `UPDATE` et `DELETE`
  (filet de sécurité si un jour du code ou une requête manuelle essaie quand même).

## Alternatives écartées
- **Colonne `statut` dans `paiement`** : simple, mais c'est un UPDATE, et on perd qui a annulé, quand et pourquoi.
- **Paiement « négatif » qui compense** : courant en comptabilité, mais les reçus, les totaux et les listes
  deviennent plus difficiles à lire pour une secrétaire, et rien n'empêche d'annuler deux fois.

## Conséquences
- (+) Historique complet et vérifiable : rien ne disparaît.
- (+) La règle est garantie par la base, pas seulement par le code.
- (−) Pour savoir si un paiement est valide, il faut regarder une deuxième table (simple jointure).
- Limite : le trigger porte sur UPDATE et DELETE ligne à ligne ; `TRUNCATE` reste possible pour le
  propriétaire de la base (utilisé par les tests pour repartir de zéro). En production, l'application doit
  se connecter avec un utilisateur PostgreSQL qui n'est pas propriétaire des tables.
- (−) Le trigger empêche aussi les corrections manuelles en base : une vraie erreur technique
  se corrigera par une migration documentée.
