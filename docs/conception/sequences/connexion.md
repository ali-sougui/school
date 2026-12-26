# Séquence — Connexion (US1)

```mermaid
sequenceDiagram
    actor A as Administrateur
    participant N as Navigateur
    participant S as Spring Security
    participant U as UtilisateurRepository
    participant DB as PostgreSQL

    A->>N: saisit identifiant + mot de passe
    N->>S: POST /connexion
    S->>U: chercher par identifiant (unique global, D11)
    U->>DB: SELECT ... WHERE identifiant = ?
    DB-->>U: utilisateur (avec etablissement_id) ou rien
    alt inconnu, mot de passe faux ou compte désactivé
        S-->>N: retour à /connexion?erreur
        N-->>A: « Identifiant ou mot de passe incorrect »
    else correct
        S->>S: session créée, l'utilisateur connecté porte son etablissementId
        S-->>N: redirection vers /
        N-->>A: accueil de SON établissement
    end
```

**Point clé** : l'établissement vient **toujours** de l'utilisateur connecté (côté serveur),
jamais d'un paramètre envoyé par le navigateur (ADR 0005).
