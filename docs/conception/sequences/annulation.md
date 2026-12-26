# Séquence — Annulation d'un paiement (US5)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant C as PaiementController
    participant E as EtablissementCourant
    participant P as PaiementService
    participant DB as PostgreSQL

    A->>C: POST /paiements/{id}/annulation (motif)
    C->>E: id de l'établissement connecté
    C->>P: annuler(etablissementId, paiementId, motif, utilisateur)
    P->>DB: paiement de CET établissement ?
    alt introuvable
        P-->>C: erreur 404 (on ne dit pas qu'il existe ailleurs)
    else motif vide (R15)
        P-->>C: erreur « motif obligatoire »
    else déjà annulé (R15)
        P-->>C: erreur « paiement déjà annulé »
    else OK
        P->>DB: INSERT annulation_paiement (paiement_id, motif, annule_le, annule_par)
        Note over P,DB: aucune écriture dans la table paiement (R14)
        P-->>C: annulation enregistrée
        C-->>A: fiche élève : paiement barré « ANNULÉ », solde recalculé
    end
```
