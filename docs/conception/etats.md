# Diagrammes d'états — v1

## Paiement

```mermaid
stateDiagram-v2
    [*] --> Valide : enregistrer (US5)
    Valide --> Annule : annuler, avec motif (US5)
    Annule --> [*]
    note right of Annule
        État final : une annulation
        ne s'annule pas (R15).
    end note
```

**Important** : l'état n'est **pas une colonne** de la table `paiement` (ce serait un UPDATE, interdit par R14).
Il se déduit : un paiement est `Annule` s'il existe une ligne `annulation_paiement` qui le désigne,
sinon il est `Valide` (ADR 0004).

## Année scolaire

```mermaid
stateDiagram-v2
    [*] --> Preparation : créer
    Preparation --> EnCours : choisir comme année en cours
    EnCours --> Terminee : une autre année devient en cours
    Terminee --> EnCours : redevenir l'année en cours
```

La toute première année créée passe directement `EnCours`. Au plus une année `EnCours` par établissement (R5). `Preparation` et `Terminee` ne se distinguent
pas en base (`en_cours = false`) : la différence n'a pas d'effet sur les règles en v1.
On inscrit des élèves uniquement dans l'année en cours.

## Compte utilisateur

```mermaid
stateDiagram-v2
    [*] --> Actif : créé par script (D1)
    Actif --> Desactive : désactiver (par script en v1)
    Desactive --> Actif : réactiver (par script en v1)
```

Un compte désactivé ne peut pas se connecter (CA1.3).

**Blocage temporaire** (CA1.8) : ce n'est pas un état enregistré en base. Après 5 essais ratés, l'identifiant
est bloqué 15 minutes en mémoire (`TentativesConnexion`) ; un redémarrage de l'application le débloque. On ne supprime pas un compte : ses paiements
et annulations doivent toujours indiquer qui les a saisis.
