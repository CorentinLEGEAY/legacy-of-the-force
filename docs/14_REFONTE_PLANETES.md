# Mondes planétaires — refonte de l'exploration

Demande du concepteur du9décembre2026 : découvrir un univers réellement différent du vanilla. Les six identités de PLAN-02 et la construction libre sont conservées. Ticket PLAN-ART-01 ; développement regroupé avant campagne de vérification.

## Mini-plan et fichiers

1. `PlanetTerrainBlocks.java`, générateur `scripts/generate_alien_worlds.py`, assets et tags : palettes originales de roche, sol, bois, feuillage et formations lumineuses, utilisables comme vrais blocs de construction. Les formations décoratives n'accordent aucun cristal rare.
2. `AlienLandscapeFeature.java` et données worldgen : silhouettes naturelles distinctes et végétation, placement borné au chunk en cours de génération, exclusions des plateformes d'arrivée et des structures. Pas de décoration sur connexion/chargement, pas de réécriture des chunks existants.
3. Six noise_settings propres, biomes et atmosphères : Ilum cesse d'utiliser le relief Overworld ; glaciers/escarpements, dunes et mesas, vallées forestières, rifts volcaniques, bassins noyés et hauts plateaux sacrés. Les transitions restent naturelles, paramètres en datapack.
4. Campagne groupée : build, tests de bornes/ressources, démarrage dédié, génération de nouveaux terrains dans les six dimensions, sauvegarde/reprise et inspection native sur écran3. Mesurer la génération ; distinguer génération réelle et appréciation visuelle. Corriger ensuite les défauts constatés.

Limite de migration : le nouveau décor concerne les terrains nouvellement générés. Les constructions et chunks explorés ne sont jamais effacés pour imposer la nouvelle direction artistique ; une copie/un nouveau monde est recommandé pour découvrir la refonte entière. Aucune réussite de test ou qualité graphique n'est anticipée dans ce mini-plan.

Première collecte pa01 : build44s réussi et terrains natifs générés pour les six dimensions. Deux premières images Ilum invalides (acteurs non-OP, transfert photo refusé par TravelLifecycle) conservées ; les dix suivantes utilisent des acteurs OP explicitement déclarés et les bonnes dimensions. Le collecteur corrigé utilise le permis scoped interne et vérifie la dimension réelle ; aucune protection de production désactivée. Défauts visuels regroupés : piliers trop rectangulaires, canopées trop régulières, Mustafar trop noir, horizons trop vanilla. Corrections : érosion/taper des piliers et canyons, couronnes arrondies/jitter, crépuscule volcanique et six textures célestes originales rendues côté client (dont géante gazeuse et deux astres chauds). Corps célestes décoratifs sans physique ni lumière de gameplay ; respecte atmosphère désactivée/fluides/cécité/obscurité. Nouvelle campagne pa02 nécessaire sur ces corrections, rien d'anticipé.
