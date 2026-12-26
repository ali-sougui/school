-- US4 : élèves (la personne) et inscriptions (l'élève dans une classe, pour une année).

-- Compteurs par établissement (matricules, et plus tard numéros de reçu).
-- Incrémentés dans la transaction qui les utilise : si elle échoue, le numéro n'est pas consommé.
CREATE TABLE compteur (
    etablissement_id BIGINT      NOT NULL REFERENCES etablissement (id),
    nom              VARCHAR(30) NOT NULL,
    dernier_numero   BIGINT      NOT NULL CHECK (dernier_numero > 0),
    PRIMARY KEY (etablissement_id, nom)
);

CREATE TABLE eleve (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT       NOT NULL REFERENCES etablissement (id),
    matricule        VARCHAR(20)  NOT NULL,
    nom              VARCHAR(100) NOT NULL,
    prenom           VARCHAR(100) NOT NULL,
    sexe             VARCHAR(1)   NOT NULL CHECK (sexe IN ('F', 'M')),
    date_naissance   DATE,
    nom_tuteur       VARCHAR(200),
    telephone_tuteur VARCHAR(30),
    -- « nom prénom matricule » en minuscules et sans accents, pour la recherche (CA4.6).
    recherche        VARCHAR(400) NOT NULL,
    CONSTRAINT eleve_matricule_unique UNIQUE (etablissement_id, matricule),   -- R9
    CONSTRAINT eleve_id_etablissement UNIQUE (id, etablissement_id)
);

CREATE INDEX idx_eleve_etablissement_nom ON eleve (etablissement_id, nom, prenom);

CREATE TABLE inscription (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT NOT NULL REFERENCES etablissement (id),
    eleve_id         BIGINT NOT NULL,
    classe_id        BIGINT NOT NULL,
    annee_id         BIGINT NOT NULL,
    date_inscription DATE   NOT NULL,
    CONSTRAINT inscription_eleve_meme_etablissement
        FOREIGN KEY (eleve_id, etablissement_id) REFERENCES eleve (id, etablissement_id),
    CONSTRAINT inscription_classe_meme_etablissement
        FOREIGN KEY (classe_id, etablissement_id) REFERENCES classe (id, etablissement_id),
    -- annee_id est bien l'année de la classe (copie gardée pour la contrainte R10 ci-dessous).
    CONSTRAINT inscription_classe_de_l_annee
        FOREIGN KEY (classe_id, annee_id) REFERENCES classe (id, annee_id),
    CONSTRAINT inscription_une_par_annee UNIQUE (eleve_id, annee_id),           -- R10
    CONSTRAINT inscription_id_etablissement UNIQUE (id, etablissement_id)
);

CREATE INDEX idx_inscription_classe ON inscription (etablissement_id, classe_id);
CREATE INDEX idx_inscription_annee ON inscription (etablissement_id, annee_id);
