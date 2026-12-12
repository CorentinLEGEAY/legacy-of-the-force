# Revue native RG-11 / RG-12 — 12 décembre 2026

Images PNG originales, non retouchées, produites par `Screenshot.grab` dans de vrais clients sur écran 3. `manifest.json` conserve les chemins, tailles et SHA-256 des 133 fichiers originaux. `artifact-deltas.json` compare les entrées décompressées des trois JARs successifs et confirme que les classes client et assets sont identiques entre ces candidats.

- `bodies-rg11` : 36 portraits des douze boss corrigés et neuf vues des trois prototypes de véhicules validés par les contraintes natives. Sujets figés, aucun combat ou paiement de fabrication revendiqué.
- `bodies-rg11/screenshots/global_ui_profile_scale2.png` : diagnostic uniquement. Le harnais plaçait les pieds dans le sol et le client a été déconnecté après chute. Cette image ne certifie pas le placement ni la campagne de menus. Le client a ensuite été fermé normalement.
- `ui-rg12` : huit vues de quatre menus réels, échelles 2 et 3 ; vérification des pieds à Y121 et du support solide. Collecte complète, aucun clic de fabrication certifié par ces photos.
- `sites-rg12` : six vues de structures reconnues dans de nouveaux chunks générés naturellement. Le champ `scope` générique du collecteur parle de sujets figés : pour ces six cas, aucun bâtiment n'est collé ; le serveur lit les coordonnées issues de `generation/` et y téléporte uniquement l'observateur.
- `generation` : résultats exacts des six recherches et tentative antérieure sans résultat, conservée. La génération adjacente requise par Minecraft n'est pas comptée comme chunks explicitement demandés.
- `server-final.log` : dernière session serveur et arrêt/sauvegarde. Ce seul arrêt ne certifie pas une nouvelle relecture des structures après redémarrage.

Les champs FPS ponctuels ne constituent pas un benchmark. Les indicateurs `passed` contrôlent la collecte et son contexte ; ils ne constituent pas une approbation esthétique. Les trois sorties client valent 0. La tactique des boss, le parcours solo et la finition artistique globale demeurent à vérifier. Aucun de ces fichiers ne modifie les sauvegardes sources ni ne constitue une release.

## Relecture des régions arrêtées

`saved-region-check.json`, ajouté après le manifeste initial, compare les **1265 blocs** des six lieux aux fichiers Anvil sauvegardés, via le décodeur Python indépendant de `check-ilum-worlds.py`. Le verrou du monde a été sondé avant lecture. Résultat : six cas verts, tous les blocs attendus présents. L'exporteur CLI utilise volontairement la géométrie de production : ce n'est pas une seconde implémentation indépendante du design. Ce contrôle prouve l'enregistrement sur disque, pas une nouvelle ouverture serveur ni la traversée des entrées.

Reproduction depuis la racine, Java21 et Python disponibles : compiler `PlanetOutpostGeometry.java` et `GlobalOutpostLayoutDump.java` avec `javac -d <dossier-classes>`, puis exécuter `python scripts/check-global-outpost-saves.py run-global-rg12/world --java <java21.exe> --classes <dossier-classes>`. Monde obligatoirement arrêté. Les hashes des régions et des références figurent dans le résultat.
