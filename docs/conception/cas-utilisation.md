# Cas d'utilisation — v1

> Statut : **appliqué** (propositions D1–D12 appliquées le 26/12/2026, voir `modele-domaine.md`).

## Acteurs

| Acteur | Description |
|--------|-------------|
| **Administrateur** | Direction ou secrétariat d'un établissement. Seul utilisateur de l'application en v1. Il n'agit que sur les données de **son** établissement. |
| **Exploitant** (hors application) | La personne qui installe le logiciel (Ali). Crée les établissements et les premiers comptes administrateur par un script, pas par un écran (voir décision D1). |

## Diagramme

```mermaid
flowchart LR
    admin([Administrateur])

    subgraph app[Logiciel de gestion scolaire — v1]
        US1((US1 Se connecter))
        US1b((US1 Changer son mot de passe))
        US2a((US2 Gérer les années scolaires))
        US2b((US2 Gérer les classes))
        US3((US3 Fixer les frais d'une classe))
        US4a((US4 Inscrire un élève))
        US4b((US4 Lister / rechercher les élèves))
        US5a((US5 Enregistrer un paiement))
        US5b((US5 Annuler un paiement))
        US6((US6 Imprimer un reçu))
        US7a((US7 Voir le solde d'un élève))
        US7b((US7 Voir les impayés d'une classe))
    end

    admin --- US1
    admin --- US1b
    admin --- US2a
    admin --- US2b
    admin --- US3
    admin --- US4a
    admin --- US4b
    admin --- US5a
    admin --- US5b
    admin --- US6
    admin --- US7a
    admin --- US7b

    US5a -. inclut .-> US6
```

Tous les cas d'utilisation sauf US1 exigent d'être connecté, et ne montrent que les données de l'établissement de l'administrateur connecté.

## Description et critères d'acceptation

Les numéros `Rx` renvoient aux règles métier de [`modele-domaine.md`](modele-domaine.md).
Les numéros `Dx` renvoient aux décisions à valider.

### US1 — Se connecter
L'administrateur saisit son identifiant et son mot de passe et arrive sur l'accueil de son établissement.
- CA1.1 Avec un identifiant et un mot de passe corrects, l'administrateur est connecté.
- CA1.2 Avec un mot de passe faux ou un identifiant inconnu, un message unique « Identifiant ou mot de passe incorrect » s'affiche (on ne dit pas lequel est faux).
- CA1.3 Un compte désactivé ne peut pas se connecter.
- CA1.4 Toute page autre que la connexion redirige vers la connexion si l'on n'est pas connecté.
- CA1.5 Un administrateur de l'établissement A ne voit jamais une donnée de l'établissement B, même en modifiant l'URL (R1).
- CA1.6 Le mot de passe n'est jamais stocké en clair (R2).
- CA1.7 L'administrateur connecté change son mot de passe : ancien exigé, nouveau d'au moins 8 caractères, confirmé, différent de l'ancien ; il est ensuite déconnecté.
- CA1.8 Après 5 mots de passe faux pour un même identifiant, la connexion est bloquée 15 minutes (message « Trop d'essais ratés »).
- CA1.9 Une connexion réussie remet le compteur d'essais à zéro.

### US2 — Années scolaires et classes
- CA2.1 L'administrateur crée une année scolaire (libellé, date de début, date de fin) ; la fin est après le début (R3).
- CA2.2 Deux années de l'établissement ne peuvent pas avoir le même libellé (R4).
- CA2.3 L'administrateur choisit l'année **en cours** ; il y en a au plus une par établissement (R5).
- CA2.4 L'administrateur crée une classe dans une année (ex. « CM2 A ») ; deux classes d'une même année ne peuvent pas avoir le même nom (R6).

### US3 — Frais par classe
- CA3.1 L'administrateur saisit pour une classe un montant d'inscription et un montant de scolarité annuel, en FCFA entiers, ≥ 0 (R7).
- CA3.2 Les frais peuvent être modifiés ; le solde des élèves de la classe suit (R8, D4).

### US4 — Inscription, liste et recherche d'élèves
- CA4.1 L'administrateur inscrit un nouvel élève dans une classe de l'année en cours ; un matricule unique est attribué automatiquement (R9).
- CA4.2 Champs obligatoires : nom, prénom, sexe ; facultatifs : date de naissance, nom et téléphone du tuteur (D6).
- CA4.3 Un élève déjà connu peut être réinscrit l'année suivante, sans ressaisir son identité.
- CA4.4 Un élève a au plus une inscription par année scolaire (R10).
- CA4.5 La liste des élèves d'une classe s'affiche par ordre alphabétique.
- CA4.6 La recherche par nom, prénom ou matricule (partielle, sans tenir compte des majuscules ni des accents) ne renvoie que des élèves de l'établissement.

### US5 — Paiements
- CA5.1 L'administrateur enregistre un paiement sur une inscription : montant > 0, mode (espèces, Mobile Money, virement), date (R11).
- CA5.2 Pour Mobile Money, l'opérateur et la référence de transaction sont obligatoires ; pour un virement, la référence est obligatoire (R12, D7).
- CA5.3 La date du paiement ne peut pas être dans le futur (R13).
- CA5.4 Un paiement n'est jamais modifié ni supprimé (R14).
- CA5.5 Une erreur se corrige en **annulant** le paiement : motif obligatoire, date et auteur enregistrés ; un paiement est annulé au plus une fois ; une annulation n'est pas annulable (R15, D8).
- CA5.6 Un paiement qui ferait dépasser le total dû est refusé (R16, D3).

### US6 — Reçu
- CA6.1 Chaque paiement reçoit, à l'enregistrement, un numéro de reçu unique dans l'établissement, qui se suit sans trou et n'est jamais réutilisé (R17, D5).
- CA6.2 Le reçu imprimable montre : établissement, numéro, date, élève (nom, matricule, classe), montant en chiffres **et en lettres**, mode et référence, reste à payer à la date d'impression, nom de l'agent.
- CA6.3 Le reçu d'un paiement annulé reste consultable et porte la mention « ANNULÉ » (R18).
- CA6.4 Une réimpression porte la mention « DUPLICATA ».

### US7 — Solde et impayés
- CA7.1 Le solde d'un élève pour une année = frais de sa classe (inscription + scolarité) − somme de ses paiements non annulés (R19, calcul réservé à Ali).
- CA7.2 La fiche de l'élève montre le total dû, le total payé, le solde et l'historique des paiements (avec les annulations).
- CA7.3 La page « impayés » d'une classe liste les élèves dont le solde est > 0, avec le montant restant et le téléphone du parent, triés du plus grand au plus petit, et le total de la classe (D9). Elle s'imprime.
- CA7.4 Une synthèse de l'année donne, par classe : effectif, total attendu, encaissé, reste à recouvrer, nombre d'élèves avec impayé. L'accueil en affiche les totaux.
