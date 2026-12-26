# Séquence — Enregistrement d'un paiement et reçu (US5, US6)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant C as PaiementController
    participant E as EtablissementCourant
    participant P as PaiementService
    participant So as CalculSolde (Ali)
    participant DB as PostgreSQL

    A->>C: POST /inscriptions/{id}/paiements (montant, mode, opérateur, référence, date)
    C->>E: id de l'établissement connecté
    C->>P: enregistrer(etablissementId, inscriptionId, saisie)
    P->>P: vérifier R11, R12, R13 (montant > 0, champs du mode, date pas future)
    Note over P,DB: début de transaction
    P->>DB: inscription de CET établissement ? (verrou sur l'inscription)
    P->>So: solde(inscription)
    So-->>P: solde restant
    alt montant > solde restant (R16)
        P-->>C: erreur « le montant dépasse le reste à payer »
    else OK
        P->>DB: INSERT compteur RECU ... ON CONFLICT DO UPDATE +1 RETURNING (ligne verrouillée)
        P->>DB: INSERT paiement (numero_recu = nouveau numéro)
        Note over P,DB: fin de transaction (commit)
        P-->>C: paiement enregistré
        C-->>A: redirection vers /paiements/{id}/recu?nouveau (original à imprimer)
    end
```

**Pourquoi le verrou** : deux secrétaires qui encaissent en même temps ne doivent ni obtenir le même
numéro de reçu (R17), ni dépasser à deux le reste à payer (R16). Le verrou sur l'inscription et
celui sur la ligne du compteur les font passer l'une après l'autre. Si la transaction échoue, le compteur revient en arrière : pas de trou.
