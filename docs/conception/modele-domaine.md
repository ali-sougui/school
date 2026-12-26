# Modèle du domaine — v1

> Statut : **appliqué**. Les choix `D1` à `D12` sont les propositions appliquées à la demande d'Ali
> (« faites tout maintenant », 26/12/2026). Ils restent modifiables : voir la liste en bas de page.

## Diagramme de classes

Toutes les classes sauf `Etablissement` portent un `etablissementId` (non affiché pour alléger le
diagramme) : règle non négociable n°1.

```mermaid
classDiagram
    direction LR

    class Etablissement {
        Long id
        String nom
        String ville
    }

    class Utilisateur {
        Long id
        String identifiant
        String motDePasseHache
        String nomComplet
        boolean actif
        changerMotDePasse(nouveauHache)
    }

    class AnneeScolaire {
        Long id
        String libelle
        LocalDate dateDebut
        LocalDate dateFin
        boolean enCours
    }

    class Classe {
        Long id
        String nom
    }

    class FraisClasse {
        Long id
        long montantInscription
        long montantScolarite
        total() long
    }

    class Eleve {
        Long id
        String matricule
        String nom
        String prenom
        Sexe sexe
        LocalDate dateNaissance
        String nomTuteur
        String telephoneTuteur
    }

    class Inscription {
        Long id
        Long anneeId
        LocalDate dateInscription
        changerDeClasse(classeId)
    }

    class Paiement {
        Long id
        long numeroRecu
        long montant
        ModePaiement mode
        OperateurMobileMoney operateur
        String reference
        LocalDate datePaiement
        Instant saisiLe
    }

    class AnnulationPaiement {
        Long id
        String motif
        Instant annuleLe
    }

    class Compteur {
        String nom
        long dernierNumero
    }

    class ModePaiement {
        <<enumeration>>
        ESPECES
        MOBILE_MONEY
        VIREMENT
    }

    class OperateurMobileMoney {
        <<enumeration>>
        AIRTEL_MONEY
        MOOV_MONEY
    }

    class Sexe {
        <<enumeration>>
        F
        M
    }

    Etablissement "1" --> "*" Utilisateur
    Etablissement "1" --> "*" AnneeScolaire
    Etablissement "1" --> "*" Eleve
    Etablissement "1" --> "*" Compteur : MATRICULE, RECU
    AnneeScolaire "1" --> "*" Classe
    Classe "1" --> "0..1" FraisClasse
    Eleve "1" --> "*" Inscription
    Classe "1" --> "*" Inscription
    Inscription "1" --> "*" Paiement
    Paiement "1" --> "0..1" AnnulationPaiement
    Utilisateur "1" --> "*" Paiement : saisitPar
    Utilisateur "1" --> "*" AnnulationPaiement : annulePar
```

### Pourquoi ces classes

- **`Eleve` et `Inscription` sont séparés** : l'élève est la personne (identité, tuteur), l'inscription
  est « cet élève dans cette classe pour cette année ». Un élève revient l'année suivante sans ressaisie,
  et ses paiements restent rattachés à la bonne année.
- **`FraisClasse` est séparé de `Classe`** : il correspond au package `frais` (US3) et permet de créer
  une classe avant d'en connaître les tarifs. Une classe sans frais a un total dû de 0.
- **`AnnulationPaiement` est une classe à part** (ADR 0004) : annuler n'écrit jamais dans `Paiement`.
  Un paiement est « annulé » s'il existe une annulation qui le désigne.
- **`Compteur`** : des compteurs par établissement (`MATRICULE`, `RECU`) pour numéroter sans trou.
  Une seule requête atomique (`INSERT … ON CONFLICT DO UPDATE … RETURNING`) verrouille la ligne jusqu'à la
  fin de la transaction : jamais deux fois le même numéro, et si la transaction échoue le numéro n'est pas
  consommé. C'est la seule table où une ligne est mise à jour pendant un paiement — et ce n'est pas la table
  des paiements.
- **Matricule** : `AAAA-NNNN` = année de début de l'année scolaire d'inscription + numéro du compteur de
  l'établissement, qui ne repart jamais à zéro (ex. `2026-0001`, puis `2027-0153`). Il ne change jamais.
- **`Inscription.anneeId`** : copie de l'année de la classe, vérifiée en base par une clé étrangère
  `(classe_id, annee_id)`. Elle permet la contrainte R10 `UNIQUE (eleve_id, annee_id)`.
- **Changer de classe** dans la même année est permis (correction d'erreur) ; le total dû devient celui
  de la nouvelle classe. Changer d'année demande une réinscription.
- **Recherche** : `Eleve` garde une colonne technique `recherche` (« nom prénom matricule » en minuscules,
  sans accents), recalculée à chaque modification de l'identité.
- **Packages** : `Etablissement` est dans `etablissement`, `Utilisateur` dans `securite`.
  `Utilisateur` garde l'`etablissementId` (un nombre) plutôt qu'une relation JPA : le filtre par
  établissement reste visible dans chaque requête (ADR 0005).
- **Isolation aussi en base** : chaque table a une contrainte `UNIQUE (id, etablissement_id)` et les
  liens entre tables sont des clés étrangères composites `(x_id, etablissement_id)`. La base refuse
  donc de relier une classe de l'école A à une année de l'école B, même si le code se trompait.
- **Une classe sans frais** est signalée « Frais non fixés » sur l'écran de l'année ; son total dû vaut 0.
- **Saisie des montants** : « 100 000 » ou « 100000 » acceptés ; virgule, point, signe moins et lettres refusés.
- **La première année créée devient automatiquement l'année en cours** (évite un écran vide au démarrage).
- **Seule exception à R1** : la recherche d'un utilisateur par identifiant au moment de la connexion
  n'est pas filtrée, puisque c'est elle qui donne l'établissement (D11 : identifiant unique global).
- **Le solde n'est pas stocké** : il est toujours recalculé (R19, `CalculSolde`, partie réservée relue par Ali).
  Pas de risque d'un solde stocké qui ne correspond plus aux paiements.
- **Trop-perçu** : si les frais baissent après des paiements (D4), le reste devient négatif ; la fiche affiche
  « Trop-perçu ». Le remboursement n'est pas géré en v1 (hors périmètre : à décider si le cas arrive).
- **Paiement d'une année passée** : permis (rattrapage d'arriérés) ; le paiement est rattaché à l'inscription
  de l'année concernée.
- **Reçu** (US6) : pas de table « reçu » ; le reçu est une vue du paiement. Numéro sur 6 chiffres (D5),
  montant en chiffres et en lettres (« Soixante mille francs CFA »), reste à payer **à la date d'impression**.
  L'original s'affiche juste après l'encaissement ; toute autre ouverture est marquée « DUPLICATA »
  (pas besoin d'enregistrer les impressions, donc pas d'écriture sur le paiement).
- **Reste à recouvrer** (synthèse US7) = somme des restes **positifs** : le trop-perçu d'un élève ne
  compense jamais la dette d'un autre.
- **Encaissement concurrent** : l'inscription est verrouillée (`SELECT … FOR UPDATE`) pendant
  l'encaissement : deux secrétaires ne peuvent pas dépasser à deux le reste à payer (R16).

## Règles métier (invariants)

| # | Règle | Où elle est garantie |
|---|-------|---------------------|
| R1 | Toute donnée métier appartient à un établissement ; un administrateur ne lit ni n'écrit jamais les données d'un autre établissement. | colonne `etablissement_id NOT NULL` + filtre sur chaque requête (ADR 0005) |
| R2 | Le mot de passe est stocké haché (BCrypt), jamais en clair ; 8 caractères au moins quand l'administrateur le change. | `securite`, `MotDePasseService` |
| R3 | Une année scolaire finit après son début. | entité + contrainte `CHECK` |
| R4 | Le libellé d'une année est unique dans l'établissement. | contrainte `UNIQUE(etablissement_id, libelle)` |
| R5 | Au plus une année « en cours » par établissement. | index unique partiel `WHERE en_cours` |
| R6 | Le nom d'une classe est unique dans son année, sans tenir compte des majuscules. | index unique `(annee_id, lower(nom))` |
| R7 | Les montants sont des entiers en FCFA (`long`), ≥ 0 pour les frais, > 0 pour un paiement. Jamais `double`/`float`. | type Java + `CHECK` |
| R8 | Les frais d'une classe sont modifiables ; le solde des élèves suit le nouveau montant (D4). | calcul du solde à la demande |
| R9 | Le matricule d'un élève est unique dans l'établissement, attribué automatiquement (`AAAA-NNNN`) et ne change jamais. | `Compteur` + `UNIQUE(etablissement_id, matricule)` |
| R10 | Un élève a au plus une inscription par année scolaire. | `UNIQUE(eleve_id, annee_id)` sur `inscription` |
| R11 | Un paiement porte sur une inscription, a un montant > 0, un mode et une date. | entité + `NOT NULL` + `CHECK` |
| R12 | Mobile Money : opérateur et référence obligatoires. Virement : référence obligatoire. Espèces : ni opérateur ni référence. | entité + `CHECK` |
| R13 | La date d'un paiement n'est jamais dans le futur (fuseau `Africa/Ndjamena`). | service |
| R14 | **Un paiement n'est jamais modifié ni supprimé.** | aucun setter, `@Immutable`, trigger PostgreSQL qui refuse UPDATE/DELETE (ADR 0004) |
| R15 | Une annulation désigne un seul paiement, a un motif non vide, n'est elle-même jamais modifiée, supprimée ni annulée. Un paiement est annulé au plus une fois. | `UNIQUE(paiement_id)` + mêmes protections que R14 |
| R16 | Un paiement ne peut pas dépasser le solde restant de l'inscription (D3). | service, dans la même transaction que l'enregistrement |
| R17 | Le numéro de reçu est unique dans l'établissement, se suit sans trou, n'est jamais réutilisé (D5). | `Compteur` `RECU` verrouillé dans la transaction + `UNIQUE(etablissement_id, numero_recu)` |
| R18 | Un paiement annulé garde son reçu ; le reçu affiche « ANNULÉ ». | affichage |
| R19 | **Solde d'une inscription = (frais d'inscription + frais de scolarité de la classe) − somme des paiements non annulés.** | calcul **réservé à Ali** |

## Décisions (propositions appliquées le 26/12/2026)

Toutes les propositions ci-dessous sont appliquées. Pour en changer une, il suffit de le dire : la conception, le code
et les tests seront modifiés ensemble.

| # | Question | Proposition |
|---|----------|-------------|
| D1 | Qui crée les établissements et les comptes administrateur ? | Toi, par un script (pas d'écran « super-admin » en v1). Plusieurs comptes possibles par établissement. |
| D2 | Frais : échéancier, réductions, bourses ? | Non en v1 : un montant d'inscription + un montant de scolarité pour l'année. |
| D3 | Un parent peut-il payer plus que ce qu'il doit ? | Non, refusé (pas d'avoir à gérer). |
| D4 | Peut-on changer les frais d'une classe en cours d'année ? | Oui ; le solde des élèves change en conséquence. |
| D5 | Numéro de reçu : par année ou continu ? | Continu par établissement, affiché sur 6 chiffres (`000123`). |
| D6 | Champs obligatoires d'un élève ? | Nom, prénom, sexe. Le reste facultatif. |
| D7 | Opérateurs Mobile Money ? | Airtel Money et Moov Money. |
| D8 | Annulation : motif obligatoire ? | Oui, texte libre obligatoire. |
| D9 | Qu'est-ce qu'un « impayé » ? | Un élève de l'année en cours dont le solde est > 0 (pas de notion de retard sans échéancier). |
| D10 | Un paiement est-il affecté à « inscription » ou à « scolarité » ? | Non : il réduit le total dû de l'inscription. |
| D11 | L'identifiant de connexion | Unique dans toute l'application (ex. `secretariat.lycee-abc`), pour savoir à quel établissement appartient l'utilisateur dès la connexion. |
| D12 | Qui écrit `EtablissementCourant` (partie réservée) ? | Écrit dans US2, marqué `PARTIE RÉSERVÉE À ALI`, relecture obligatoire avant fusion. |
