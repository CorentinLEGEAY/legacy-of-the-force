# Garage 3D et noms — 30 novembre 2026

**Campagne native à deux sockets réussie dans sa portée ; V1 non validée globalement.**

## Correctifs réels

Le retour de l’aperçu reconstruit les widgets du garage. `SpeederGarageScreen.init` choisissait la largeur de la colonne peinture depuis `width`, déjà transformée en coordonnées logiques par son parent. Une reconstruction pouvait donc modifier la largeur puis l’échelle. Le choix utilise maintenant la largeur GUI physique de la fenêtre. La même assertion de conservation de l’échelle échoue sur v1gg1 puis réussit après correction.

Les quatre producteurs du compteur de couches transmettent maintenant la hauteur réelle du plan. Les traductions FR/EN et leur générateur utilisent deux paramètres : `Couche1/3`, `Couche1/5` ou `Couche1/7`, au lieu d’un `/3` constant. Défaut constaté en regardant la capture de la grande grille, puis testé par cycles complets3/5/7.

Aucune modification des paiements, performances de véhicules ou règles de sauvegarde. Les nouveaux pilotes/observateurs appartiennent au sourceSet gameTest.

## Campagnes et commandes

```powershell
./scripts/test-adventure-preparation.ps1 -Run v1gg3 -Mode SaberRecover -PreparationRun v1sw2 -SmallViewport -GarageGallery
python scripts/check-garage-presentation.py v1gg3 --source v1sw2
./scripts/gradle.ps1 build --console=plain
python scripts/audit-v1-artifact.py build/libs/legacyoftheforce-0.1.0-dev.jar
./scripts/test-packaged-server.ps1 -Run v1c6
python scripts/check-packaged-server.py v1c6
```

Choisir de nouveaux noms de runs pour répéter : les mondes précédents sont conservés. Python nécessite Pillow, déjà disponible dans l’environnement de validation. Les pilotes utilisent les vraies classes Minecraft et leurs boutons/paquets, sans commandes matérielles de souris/clavier.

- Compilation initiale du nouvel observateur refusée pour IOException non encapsulée dans une commande Brigadier ; corrigée puis compilation réussie.
- v1gg1 : les deux clients détectent la dérive au retour du premier aperçu. Monde/logs/captures conservés, arrêt normal du serveur et des clients, lanceur sortie1 attendue.
- v1gg2 : lanceur et ancien oracle réussis après correction d’échelle. La revue des captures trouve le compteur figé ; la version finale de l’oracle exige désormais les cycles de couches supplémentaires absents de cette preuve intermédiaire.
- **v1gg3 : lanceur et oracle final sortie0**, JVM21896serveur/4196/21644clients, deux joueurs survie non-OP, vrais sockets, écran3 confirmé dans chaque journal, fenêtre640×480/GUI320×240.

Chaque acteur reprend son plan payé de v1sw2, ouvre le garage, parcourt les trois grilles5×3×3/9×5×4/12×7×5 et toutes leurs couches. Pour chaque grille : ouverture native d’aperçu, clic capturé, clavier/flèches, glisser, molette, image après mouvement puis retour par le handler Échap de l’écran. Même instance d’écran/menu, échelle constante et tous contrôles visibles dans les limites logiques. Aucun événement matériel Échap n’est envoyé.

Les13frames par acteur recoupent les quatre modules, orientations, propulsion et centre de masse numérique avec le catalogue chargé. Les images du modèle contiennent plus de200pixels différents du fond dans la zone centrale et plus de100pixels changés après mouvement. Revue visuelle réelle : assemblage métallique, grille au sol, flèche jaune et croix blanche CM présents ; compteur grande grille désormais `/7`. Une grande infobulle de maniabilité recouvre une partie de la vue éditeur lorsque le curseur natif reste dessus ; la capture ne certifie pas une interface entièrement dégagée.

Le nom `Aurore 1 — Éclaireur` ou `Aurore 2 — Éclaireur` est saisi par le vrai EditBox puis soumis par le bouton. Requête réelle avec mauvais nonce ensuite ignorée. Sauvegarde par le bouton, fermeture/réouverture et même nom projeté. L’observateur lit le fichier natif **avant une nouvelle persistance de sa part**, vérifiant que le menu de production a déjà rendu l’inventaire durable.

L’oracle compare le stock initial à la sauvegarde source payée en autorisant uniquement la sélection initiale du plan en hotbar. Après cette sélection : slots/ordre/quantités/composants exacts dans les snapshots client, serveur et playerdata ; seul `name` du même plan, UUID/auteur/modules/couleurs inchangés. RPG complet inchangé et joueurs vivants. Le scénario SaberRecover fournit le préfixe de reprise ; son ancien oracle autonome ne doit pas servir pour ce lot qui change volontairement le nom après ce préfixe.

## Reprise après arrêt normal dans trois nouvelles JVM

Commande `./scripts/test-adventure-preparation.ps1 -Run v1gg4 -Mode SaberRecover -PreparationRun v1gg3 -SmallViewport -GarageGallery`, puis `python scripts/check-garage-presentation.py v1gg4 --source v1gg3` : sorties0. Serveur17688, clients16524/18384, distincts des trois précédents ; écran3 confirmé, sorties0 sans forçage. Les noms précédemment sauvés sont déjà présents dans les inventaires natifs chargés avant toute nouvelle saisie, recoupés avec les playerdata de v1gg3. Les mêmes13frames/cycles3/5/7 et contrôles sont verts. L’oracle final rattache aussi chaque snapshot natif au PID du nouveau préfixe serveur, pour refuser une preuve héritée d’une copie.

Preuves supplémentaires `.tools/campaign-v1-garage4.log`, `.tools/campaign-v1-garage-restart-oracle.log`, monde/profils v1gg4. Ce redémarrage normal ne certifie pas un crash.

## Build et JAR installé

Build final47s : **138JUnit**,0échec/erreur/skip. Les144GameTests standards précédents ne sont pas annoncés rejoués pour ce correctif d’interface. Audit statique final :708JSON, six dimensions,25mixins communs/2client,29événements sonores originaux et aucune classe de harnais distribuée.

JAR `build/libs/legacyoftheforce-0.1.0-dev.jar`, SHA256 **4D0F97603D6C153B991C63C99280EFC92704FB636F91A64C5709CB40258D0B75**. v1c6 installe ce JAR puis deux JVM8908/19720 s’arrêtent normalement sans forçage. Oracle final sortie0, régions eau/pierre/coffre/hopper persistées au redémarrage, dimension Ilum/RPG chargés, aucun harnais distribué. C’est un smoke dédié, pas un parcours complet de gameplay avec le JAR installé.

v1c5 intermédiaire utilisait le JAR C309A5… et s’est arrêté normalement ; son oracle exécuté après le rebuild final refuse le hash courant différent. Ce refus est conservé et ne vaut pas validation indépendante de v1c5. Premier appel d’audit sans argument refusé ; l’appel final avec chemin du JAR réussit.

Preuves : `.tools/campaign-v1-garage{1,2,3}.log`, `run-adventure-v1gg3/world/validation/garage-*.nbt`, les deux profils `run-adventure-client-{one,two}-v1gg3` et leurs captures ; `.tools/campaign-v1-garage-final-{oracle,build,audit,packaged,packaged-oracle}.log`, `.tools/packaged-v1c6-result.json`, monde `jar-smoke-v1c6` de l’installation NeoForge isolée.

## Limites

Quatre modules de base seulement : pas de certification de toutes les formes excentrées/max128, des châssis/finissions, performances/FPS, dégâts/conduite ni d’accessibilité globale. Le nonce incorrect ne couvre pas à lui seul tous les refus de nommage : autre propriétaire, spam, longueurs/mauvais paquets et IO restent à exercer en natif. Aucun arrêt brutal dans cette campagne. Les dernières preuves boss sont celles du JAR12BD… précédent, conservées avec leur portée propre.
