-- Crée un établissement et son premier compte administrateur (décision D1).
-- Le mot de passe est haché en BCrypt par PostgreSQL (extension pgcrypto) : il n'est jamais stocké en clair.
--
-- Utilisation (voir README) :
--   docker-compose exec -T postgres psql -U school -d school \
--     -v nom="Lycée ABC" -v ville="N'Djamena" \
--     -v identifiant="secretariat.lycee-abc" -v nom_complet="Fatimé Abakar" \
--     -v mot_de_passe="un-mot-de-passe-solide" \
--     < scripts/creer-etablissement.sql

CREATE EXTENSION IF NOT EXISTS pgcrypto;

WITH nouvel_etablissement AS (
    INSERT INTO etablissement (nom, ville)
    VALUES (:'nom', :'ville')
    RETURNING id
)
INSERT INTO utilisateur (etablissement_id, identifiant, mot_de_passe_hache, nom_complet)
SELECT id, :'identifiant', '{bcrypt}' || crypt(:'mot_de_passe', gen_salt('bf', 10)), :'nom_complet'
FROM nouvel_etablissement;
