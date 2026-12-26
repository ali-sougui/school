-- US3 : frais d'une classe pour son année (inscription + scolarité), en FCFA entiers (règle n°2).
CREATE TABLE frais_classe (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id    BIGINT NOT NULL REFERENCES etablissement (id),
    classe_id           BIGINT NOT NULL UNIQUE,                       -- un seul jeu de frais par classe
    montant_inscription BIGINT NOT NULL CHECK (montant_inscription >= 0), -- R7
    montant_scolarite   BIGINT NOT NULL CHECK (montant_scolarite >= 0),   -- R7
    CONSTRAINT frais_classe_meme_etablissement
        FOREIGN KEY (classe_id, etablissement_id) REFERENCES classe (id, etablissement_id)
);

CREATE INDEX idx_frais_classe_etablissement ON frais_classe (etablissement_id);
