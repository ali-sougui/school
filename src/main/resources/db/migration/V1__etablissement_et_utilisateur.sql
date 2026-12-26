-- US1 : établissements et comptes administrateur.
-- La table etablissement est la seule table sans etablissement_id (c'est elle que les autres désignent).

CREATE TABLE etablissement (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom   VARCHAR(200) NOT NULL,
    ville VARCHAR(100)
);

CREATE TABLE utilisateur (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id   BIGINT       NOT NULL REFERENCES etablissement (id),
    -- Unique dans toute l'application (décision D11) : c'est lui qui indique l'établissement à la connexion.
    identifiant        VARCHAR(100) NOT NULL UNIQUE,
    -- Format Spring Security : '{bcrypt}' suivi du hachage BCrypt. Jamais le mot de passe en clair (R2).
    mot_de_passe_hache VARCHAR(100) NOT NULL,
    nom_complet        VARCHAR(200) NOT NULL,
    actif              BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_utilisateur_etablissement ON utilisateur (etablissement_id);
