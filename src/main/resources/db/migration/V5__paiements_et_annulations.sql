-- US5 : paiements et annulations. Règle non négociable n°3 : JAMAIS d'UPDATE ni de DELETE (ADR 0004).

ALTER TABLE utilisateur ADD CONSTRAINT utilisateur_id_etablissement UNIQUE (id, etablissement_id);

CREATE TABLE paiement (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT       NOT NULL REFERENCES etablissement (id),
    inscription_id   BIGINT       NOT NULL,
    numero_recu      BIGINT       NOT NULL,
    montant          BIGINT       NOT NULL CHECK (montant > 0),                                   -- R11
    mode             VARCHAR(20)  NOT NULL CHECK (mode IN ('ESPECES', 'MOBILE_MONEY', 'VIREMENT')),
    operateur        VARCHAR(20)  CHECK (operateur IN ('AIRTEL_MONEY', 'MOOV_MONEY')),
    reference        VARCHAR(100),
    date_paiement    DATE         NOT NULL,
    saisi_le         TIMESTAMPTZ  NOT NULL,
    saisi_par        BIGINT       NOT NULL,
    CONSTRAINT paiement_inscription_meme_etablissement
        FOREIGN KEY (inscription_id, etablissement_id) REFERENCES inscription (id, etablissement_id),
    CONSTRAINT paiement_saisi_par_meme_etablissement
        FOREIGN KEY (saisi_par, etablissement_id) REFERENCES utilisateur (id, etablissement_id),
    CONSTRAINT paiement_numero_recu_unique UNIQUE (etablissement_id, numero_recu),               -- R17
    CONSTRAINT paiement_id_etablissement UNIQUE (id, etablissement_id),
    -- R12 : champs exigés selon le mode de paiement.
    CONSTRAINT paiement_champs_du_mode CHECK (
        (mode = 'ESPECES'      AND operateur IS NULL     AND reference IS NULL) OR
        (mode = 'MOBILE_MONEY' AND operateur IS NOT NULL AND reference IS NOT NULL) OR
        (mode = 'VIREMENT'     AND operateur IS NULL     AND reference IS NOT NULL)
    )
);

CREATE INDEX idx_paiement_inscription ON paiement (etablissement_id, inscription_id);

CREATE TABLE annulation_paiement (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    etablissement_id BIGINT       NOT NULL REFERENCES etablissement (id),
    paiement_id      BIGINT       NOT NULL UNIQUE,                       -- R15 : annulé au plus une fois
    motif            VARCHAR(500) NOT NULL CHECK (length(btrim(motif)) > 0),                       -- R15
    annule_le        TIMESTAMPTZ  NOT NULL,
    annule_par       BIGINT       NOT NULL,
    CONSTRAINT annulation_paiement_meme_etablissement
        FOREIGN KEY (paiement_id, etablissement_id) REFERENCES paiement (id, etablissement_id),
    CONSTRAINT annulation_annule_par_meme_etablissement
        FOREIGN KEY (annule_par, etablissement_id) REFERENCES utilisateur (id, etablissement_id)
);

-- R14 / R15 garantis par la base : toute modification ou suppression est refusée,
-- même depuis un outil SQL ou un code qui se tromperait.
CREATE FUNCTION refuser_modification_ecriture_seule() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    RAISE EXCEPTION 'Table % en écriture seule : % interdit (règle n°3, ADR 0004)', TG_TABLE_NAME, TG_OP
        USING ERRCODE = 'restrict_violation';
END;
$$;

CREATE TRIGGER paiement_immuable
    BEFORE UPDATE OR DELETE ON paiement
    FOR EACH ROW EXECUTE FUNCTION refuser_modification_ecriture_seule();

CREATE TRIGGER annulation_paiement_immuable
    BEFORE UPDATE OR DELETE ON annulation_paiement
    FOR EACH ROW EXECUTE FUNCTION refuser_modification_ecriture_seule();
