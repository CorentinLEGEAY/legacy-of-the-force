# Cristaux facettés — lot de développement, validation différée

## Galerie native observée — fg04a1

Source4982791/JAR14097007… :42PNG, deux sockets FR/EN sur écran3, modèles/sprites natifs et reload vérifiés, wrapper0/oracle0, trois arrêts normaux. Vues de stations/cristaux/matériaux/sabres/boss effectivement inspectées ; cinq PNG et preuve portable dans V1_GALERIE_ASSETS_NATIVE.md. Les mentions non observé ci-dessous sont historiques. Galerie zoomée/fullbright uniquement : contextes réellement joués/solo, éclairages/performances, écoute et qualité artistique finale restent distincts. Ne pas répéter cette collecte verte ni les suites9EC… inchangées. Prochaine gate : continuation de l'aventure payée existante et objets réels, puis les autres validations P0–P7.


## Écart de rendu et solution

LIGHT-05/09, CLIENT-08 et direction06 demandent des formes de cristaux différenciées et soignées. Les huit rendus précédents combinaient cinq cuboïdes étagés par fragment ; les pointes conservaient des marches. `generate_faceted_kyber_models.py` produit désormais des prismes hexagonaux à vraies terminaisons pyramidales, avec normales par face, section elliptique et fragments secondaires inclinés.

Bleu : pointe principale et fragment court ; jaune : aiguille fine ; vert : agrégat à trois pousses ; orange : agrégat large ; cyan : deux longues pointes ; violet : amas ramassé ; rouge : pointes inclinées ; blanc : cristal unique. Les noms et les tooltips existants restent nécessaires pour une identification qui ne repose pas sur la seule couleur. La géométrie n’accorde aucun nouveau bonus.

Huit OBJ, une bibliothèque MTL partagée et huit modèles JSON remplacent les cuboïdes des variantes existantes. L’item `ilum_crystal` conserve ses prédicats de couleur, ses data components et ses UUID. Les mêmes modèles sont utilisés en inventaire, en main, au sol, en cadre et dans la vitrine. Transformations explicites pour les deux mains ; aucune classe de rendu commune ni écriture de sauvegarde nouvelle.

Les faces sont opaques, avec matière colorée et tons de facettes : ce lot ne promet ni transparence physique, ni réfraction, ni éclairage dynamique. Les variations restent modestes et l’éclairage du monde demeure actif. Les textures originales déjà présentes sont référencées, sans bitmap supplémentaire ni asset officiel.

## API effectivement consultée

Source locale épinglée : `build/moddev/artifacts/neoforge-21.1.265-sources.jar`.

- `client/ClientNeoForgeMod.java` enregistre `neoforge:obj` et son listener de rechargement.
- `client/model/obj/ObjLoader.java` définit `model`, `automatic_culling`, `shade_quads`, `flip_v`, `emissive_ambient` et la bibliothèque MTL.
- `ObjModel.java` traite les faces triangulaires/quadrilatères, normales, positions en unités de bloc et bibliothèque relative au fichier OBJ.
- `ObjMaterialLibrary.java` traite `newmtl`, `Kd`, `Ka`, `map_Kd` et `d`.
- `geometry/UnbakedGeometryHelper.java` résout `map_Kd #body` depuis la texture du modèle JSON.

Aucune bibliothèque OBJ ni inscription de loader additionnelle dans le mod. Le générateur kyber appelle ce générateur en dernier, après les matériaux, pour conserver cette finition lors d’une régénération complète.

## Acceptation dans la campagne finale

Génération des ressources uniquement ; aucun build, test ou lancement Minecraft pour ce lot. L’auditeur JAR a été complété pour exiger les huit références OBJ, la bibliothèque et les textures ; il n’a pas été exécuté sur ces nouvelles sources. L’ancien JAR2ABB ne contient pas ces meshes et ne doit pas servir de preuve.

La campagne globale devra vérifier : chargement natif sans texture manquante ou erreur OBJ/MTL ; huit couleurs et silhouettes ; pointes/faces dans toutes les orientations ; éclairage, scintillement aux intersections et lisibilité des petits icônes ; main gauche/droite, cadres, sol et vitrine ; rechargement des ressources ; inventaires/UUID/lien/qualités et couleur après corruption/purification inchangés. Les huit variantes sont des rendus de données existantes, pas huit nouveaux objets de loot. Deux clients, solo et profils graphiques restent requis. Appréciation visuelle et performances ne sont pas prouvées par la génération ni par l’audit statique.
