## Quoi et pourquoi
Issue liée : #
<!-- En 2-3 phrases : ce que cette PR change et pourquoi. -->

## Conception
- [ ] La conception de l'US existait avant le code (ou est ajoutée/validée dans cette PR)
- [ ] Diagrammes mis à jour si le domaine, un flux ou un état a changé (`docs/conception/`)
- [ ] `tracabilite.md` à jour (US → règles → classes → tests)
- [ ] Entités et migrations conformes au diagramme de classes

## Vérification
- [ ] Tests ajoutés pour chaque règle métier touchée (nommés `USx_...` pour l'acceptation)
- [ ] `./mvnw verify` vert en local
- [ ] Filtre `etablissement_id` présent sur toute nouvelle requête
- [ ] Aucun secret, aucune nouvelle dépendance non validée

## Validation
- [ ] Chaque critère d'acceptation de l'issue est couvert par un test

## Documentation
- [ ] `README.md` / `CHANGELOG.md` à jour si changement visible
- [ ] ADR ajouté si décision d'architecture

## Relecture par Ali
- [ ] J'ai lu tout le diff et je sais expliquer chaque fichier modifié
