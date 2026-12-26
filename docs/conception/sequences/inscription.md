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
        S->>DB: compteur MATRICULE +1 (ligne verrouillée), matricule AAAA-NNNN (R9)
        S->>DB: INSERT eleve + INSERT inscription
        Note over S,DB: une seule transaction : en cas d'erreur, le numéro n'est pas consommé
        S-->>C: inscription créée
        C-->>A: fiche de l'élève (solde = total dû)
    end
```

## Réinscription d'un élève connu (CA4.3)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant C as EleveController
    participant S as InscriptionService
    participant DB as PostgreSQL

    A->>C: POST /eleves/{id}/inscriptions (classe de l'année en cours)
    C->>S: reinscrire(etablissementId, eleveId, classeId)
    S->>DB: élève de CET établissement ? classe de l'année en cours ?
    alt déjà inscrit cette année (R10)
        S-->>C: erreur « déjà inscrit(e) pour l'année … »
    else OK
        S->>DB: INSERT inscription (même élève, même matricule)
        C-->>A: fiche de l'élève, nouvelle ligne de scolarité
    end
```
