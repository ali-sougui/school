-- Ajoute un compte administrateur à un établissement existant (décision D1 : plusieurs comptes possibles).
--
-- Utilisation (voir README) :
--   docker-compose exec -T postgres psql -U school -d school \
--     -v etablissement_id=1 \
--     -v identifiant="direction.lycee-abc" -v nom_complet="Moussa Mahamat" \
--     -v mot_de_passe="un-mot-de-passe-solide" \
--     < scripts/creer-administrateur.sql

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO utilisateur (etablissement_id, identifiant, mot_de_passe_hache, nom_complet)
VALUES (:etablissement_id, :'identifiant', '{bcrypt}' || crypt(:'mot_de_passe', gen_salt('bf', 10)), :'nom_complet');
