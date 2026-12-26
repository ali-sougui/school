-- US2 : années scolaires et classes.
-- Les clés étrangères composites (id, etablissement_id) garantissent EN BASE qu'une classe
-- appartient au même établissement que son année : une erreur de code ne peut pas mélanger deux écoles.

CREATE TABLE annee_scolaire (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT      NOT NULL REFERENCES etablissement (id),
    libelle          VARCHAR(20) NOT NULL,
    date_debut       DATE        NOT NULL,
    date_fin         DATE        NOT NULL,
    en_cours         BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT annee_fin_apres_debut CHECK (date_fin > date_debut),                -- R3
    CONSTRAINT annee_libelle_unique UNIQUE (etablissement_id, libelle),           -- R4
    CONSTRAINT annee_id_etablissement UNIQUE (id, etablissement_id)
);

-- R5 : au plus une année en cours par établissement.
CREATE UNIQUE INDEX annee_une_seule_en_cours ON annee_scolaire (etablissement_id) WHERE en_cours;

CREATE TABLE classe (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT      NOT NULL REFERENCES etablissement (id),
    annee_id         BIGINT      NOT NULL,
    nom              VARCHAR(50) NOT NULL,
    CONSTRAINT classe_annee_meme_etablissement
        FOREIGN KEY (annee_id, etablissement_id) REFERENCES annee_scolaire (id, etablissement_id),
    CONSTRAINT classe_id_etablissement UNIQUE (id, etablissement_id),
    CONSTRAINT classe_id_annee UNIQUE (id, annee_id)
);

-- R6 : nom unique dans l'année, sans tenir compte des majuscules (« CM2 A » = « cm2 a »).
CREATE UNIQUE INDEX classe_nom_unique ON classe (annee_id, lower(nom));
CREATE INDEX idx_classe_etablissement ON classe (etablissement_id);
