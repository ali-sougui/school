# Séquence — Inscription d'un élève (US4)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant C as EleveController
    participant E as EtablissementCourant
    participant S as InscriptionService
    participant R as Repositories
    participant DB as PostgreSQL

    A->>C: POST /eleves (identité + classe)
    C->>E: id de l'établissement connecté
    C->>S: inscrire(etablissementId, donnees, classeId)
    S->>R: classe de CET établissement, dans l'année en cours ?
    alt classe introuvable dans l'établissement
        S-->>C: erreur « classe inconnue »
    else élève déjà inscrit cette année (R10)
        S-->>C: erreur « déjà inscrit pour cette année »
    else OK
        S->>R: prochain matricule de l'établissement (R9)
        S->>DB: INSERT eleve (si nouvel élève) + INSERT inscription
        Note over S,DB: une seule transaction
        S-->>C: inscription créée
        C-->>A: fiche de l'élève (solde = total dû)
    end
```
