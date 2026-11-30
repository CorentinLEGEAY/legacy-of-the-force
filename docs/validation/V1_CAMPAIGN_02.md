# Campagne V1 — corrections et serveur installé

Statut : EN COURS. Aucun jalon P2–P7 ni V1 complète validé par cette campagne seule.

## Corrections groupées

Le premier lancement avait 26 échecs sur134 GameTests. Corrections : éveiller les cristaux des fixtures de combat ; garder les assertions de refus du dormant ; respecter les intervalles après une tentative refusée et entre dépôt/ramassage ; placer les pilotes réellement à portée et embarquer à l’arrêt ; isoler le coût de base hors supplément de distance ; attendre le niveau d’obsidienne ; rechercher les sorties d’atelier par identité plutôt que par un emplacement libéré supposé.

Un défaut réel de l’aperçu d’atelier est corrigé : un design tenu inchangé conserve désormais son enveloppe complète, son UUID et son cristal. Seules les différences de design/finition modifient une copie transitoire, jamais l’inventaire. Une enveloppe invalide ou un stack multiple ne sert pas de sabre tenu d’aperçu.

Deuxième lancement, répertoire `.tools/campaign-v1-gametest-2`, log `.tools/campaign-v1-gametest3.log` :132/134 passent. Deux derniers écarts de fixtures corrigés : les stats de combat d’un dormant doivent être absentes (estimation atelier séparée) ; une cargaison inconnue se teste par chargement natif, pas par l’API de maintenance qui la refuse. Le test recyclage contrôle aussi le refus d’injection de cette donnée invalide avant son chargement natif.

Troisième lancement : `./scripts/gradle.ps1 build runGameTestServer '-PlotfGameTestDirectory=.tools/campaign-v1-gametest-3' --console=plain`, log `.tools/campaign-v1-gametest4.log`. **135/135 GameTests requis passent, sortie0** ; ajout d’un dépôt Force réel sur récepteur cinétique : placement manuel inactif, source réellement retirée, destination unique, signal redstone15 après clôture, replay refusé, retrait de charge signal0. Le joueur du harnais est enregistré nativement ; cela ne prouve pas une connexion réseau réelle.

Build3 puis build4 réussis ;138 tests JUnit,0échec/erreur/skip. Build4 refait après mise en forme lisible de la correction d’aperçu, sans changement de comportement. Avertissements de dépréciation non masqués.

## JAR installé et deux JVM dédiées

Commande `./scripts/test-packaged-server.ps1 -Run v1c2`, puis `check-packaged-server.py v1c2` et `audit-v1-artifact.py build/libs/legacyoftheforce-0.1.0-dev.jar`.

- SHA256 `ECE5C77C63122304FB73D3AF61C0C1509DADF9FC2A2E525B04218920B5486FA0` ; même hash fichier source et JAR installé.
- Serveur NeoForge21.1.265 séparé du développement, Java21 ; deux JVM PID18184 puis18624, sorties0, aucun arrêt forcé, dimensions sauvegardées. Monde neuf conservé `.tools/neoforge-prod-21.1.265/jar-smoke-v1c2`.
- Marqueurs de vraie eau vanilla dans chaque JVM ; relecture indépendante de level.dat/régions confirme eau, pierre, coffre double et hopper après redémarrage. Ilum chargé, récupération RPG exécutée. Ne prouve pas encore morts, voyages, combats ni stockage interactif de ce JAR.
- Vérificateur actualisé avec ensembles explicites des25mixins communs et2client,12guides de quêtes ; métadonnées requises et classes présentes. Les occurrences des neuf anciens mixins dans la console restent contrôlées. La déclaration des25 ne constitue pas une preuve d’exécution de toutes leurs méthodes.
- Audit statique :708JSON lisibles,6dimensions,29événements sonores originaux,0classe du sourceSet gameTest distribuée. Pas de preuve d’écoute audio ou de qualité visuelle.
- Logs `.tools/packaged-v1c2-phase{1,2}.log`, consoles correspondantes et `.tools/packaged-v1c2-result.json` conservés.

## Mort et réapparition natives

`./scripts/gradle.ps1 runGameTestServer '-PlotfGameTestDirectory=.tools/campaign-v1-gametest-4' --console=plain`, log `.tools/campaign-v1-gametest5.log` : **137/137 tests requis passent, sortie0**. Deux nouveaux tests dans des batches isolés pour la règle mondiale keepInventory :

- Vrais ServerPlayer enregistrés, santé0 et appel du chemin vanilla die (pas une preuve d’attribution de dégâts) ; lot inventaire sabre+sept lingots et cristal sur curseur. Source joueur/curseur vidée, reçu1 clôturé sans verrou, trois entités et neuf objets, composants/UUID de chaque entité relus dans la région native ; fichier joueur vide. Pas de publication vanilla supplémentaire observée.
- Mort avec keepInventory=true : inventaire conservé, curseur rare retenu hors menu et reçu clôturé ; règle changée ensuite à false. Vrai PlayerList.respawn crée le joueur vivant de remplacement, sabre et cristal exacts récupérés, reçu toujours1, escrow libéré ; fichier du joueur de remplacement relu et comparé à inventaire+menu courants.

Les règles mondiales sont restaurées et joueurs retirés après chaque assertion finale. Ces tests ne remplacent ni interruptions de JVM aux frontières, annulation par un autre mod, reprise offline, ni deux sockets et les observations graphiques.

Prochains gates : campagne JAR/solo/deux clients sur écran3, reprise native après interruptions, intégration complète six planètes/douze boss/progression, rendu/audio/performance et audit d’acceptation P0–P7.

## Stockages natifs ajoutés

`./scripts/gradle.ps1 runGameTestServer '-PlotfGameTestDirectory=.tools/campaign-v1-gametest-5' --console=plain`, log `.tools/campaign-v1-gametest6.log` : **143/143 tests requis passent, sortie0**.

Quatre nouveaux tests effectuent des clics vanilla retrait/dépôt sur les vrais menus shulker/dispenser/dropper/hopper et leurs vrais BlockEntity. Source/cible, composants/UUID, sept lingots inchangés, deux reçus successifs et curseur sont comparés aux régions/profils natifs ; replay immédiat refusé. Le hopper est désactivé pour isoler les clics des transferts automatiques.

Deux tests Ender supplémentaires : coffre natif actif, retrait vers curseur puis dépôt ; le même fichier joueur est relu pour EnderItems et menu, instance exacte conservée. Doublon préalable refusé sans effacement, autre conteneur Ender non reconnu comme propriété de l’acteur, bloc actif retiré ne permet plus de transfert. Les connexions sont embarquées et ne constituent pas deux clients réseau ; aucun kill/IO n’est revendiqué ici.

## Six cas réseau natifs de diagnostic

`scripts/test-core-protocol.ps1 -Run v1cp1`, puis `scripts/check-core-protocol.py v1cp1` : tous deux sortie0. Serveur dédié de développement et six JVM clientes séparées, sockets loopback réels ; les connexions embarquées des GameTests ne sont pas utilisées ici. Admin/Guest simultanés puis reconnexion du même admin, mauvaise direction, VarLong malformé et faute de version999. Le harnais vérifie la version effective3 avant de produire cette dernière faute.

L’oracle relit preuves clients/serveur et profils natifs, recoupe les vrais événements décodés et erreurs réseau : seules séquences1,66,Long.MAX_VALUE puis0 après reconnexion autorisées ; duplications, ordre négatif/ancien, bursts et permission révoquée refusés. Mauvaise direction ignorée avant décodage du payload, VarLong trop long déconnecté avant handler, version999 refusée avant PLAY. Deux profils natifs inventaire/RPG/mode de jeu inchangés. Sept PID distincts, toutes sorties0 sans forçage, sauvegarde dimensions normale.

Le vérificateur exige désormais `Development window display=3 monitor=` dans les six journaux clients ; confirmé. Capture Admin examinée : monde vanilla, HUD niveau1/XP0/énergie100/alignement0 et retour « protocole3 prêt » visibles ; ce contrôle n’apprécie pas le design des items/ateliers ni l’ensemble des réglages. Six PNG existent et sont lisibles, chaque capture au moins800×450.

Résultats et logs `.tools/core-protocol-v1cp1-*`, mondes/profils `run-core-protocol-*-v1cp1` conservés. **Portée : protocole de diagnostic/version et sécurité réseau de ce scénario, pas certification gameplay/charge ni JAR installé avec clients.** La campagne utilise les classes de développement et harnais exclus de la distribution.

## Préparation jouable à deux clients — v1ap1

`scripts/test-adventure-preparation.ps1 -Run v1ap1 -Mode Prep`, puis `check-adventure-preparation.py v1ap1` : sorties0 après correction de l’oracle décrite ci-dessous. Trois JVM natives PID18588/20988/23172, deux sockets distinctes, clients sur écran3 confirmés par journaux, tous arrêtés normalement et dimensions sauvegardées.

Depuis le matériel vanilla initial explicitement fourni par la fixture (pas de grant de niveau, cristal, sabre ni véhicule),64crafts natifs recoupés entre serveur/clients et recettes réelles. Deux stations de chaque type posées, deux poignées de sabre sans cristal payées, deux plans et deux véhicules distincts sauvegardés ; inventaires/armures/matériaux réconciliés aux profils, journaux de fabrication et toutes les régions entités. Aucun objet mod perdu au sol ni véhicule supplémentaire dans les régions. Ce préfixe ne certifie pas P4-05 complet, les six voyages/douze boss ou progression1–100.

Oracle historique attendait schema1 des sabres. Ma première adaptation à3 a échoué : withAppearance(original) retourne intentionnellement l’enveloppe sans migration ; create(type) produit2 et les finitions sont implicites. Relecture du code et des deux fichiers natifs, puis attente explicite2/single/sans appearance ni secondaryEmitter/sans cristal/inactif/non usé. Oracle2 complet réussit ; aucun changement runtime pour satisfaire l’oracle.

Captures natives atelier et garage examinées,854×480 : panneaux, inventaire et boutons visibles ; grandes info-bulles masquent une partie des objets. Ce n’est pas une validation des contrôles d’aperçu orbital/finissions ni des petites résolutions. Les screenshots restent dans `run-adventure-client-{one,two}-v1ap1/screenshots`, preuves monde `run-adventure-v1ap1/world/validation`, résultats/logs `.tools/adventure-preparation-v1ap1-*`.

Prochaine campagne : atelier sabre réseau et cycle de vie à partir d’une copie arrêtée de cette préparation neuve, puis reprise après redémarrage. Conserver v1ap1 intact.

## Atelier réseau et cycle de vie — v1sw2

Première copie v1sw1 : échec du pilote client sur l’ancien bouton traduit Émetteur, désormais remplacé par six vrais sélecteurs dont les noms sont dessinés par renderLabels. NoSuchElement avant l’action, serveur+clients arrêtés normalement ; ce run n’est pas validé et reste conservé. Le pilote choisit maintenant les six widgets natifs actifs/visibles de pièces et presse celui de l’émetteur ; vérifie le vrai partName reçu du serveur, enregistré dans les frames, puis composants de l’assemblage. Il n’utilise plus l’index du vieux bouton1 comme représentation de toutes les variantes. Aucune mutation gameplay contournant le vrai widget ajoutée.

`scripts/test-adventure-preparation.ps1 -Run v1sw2 -Mode SaberWorkshop -PreparationRun v1ap1` et `check-saber-workshop-network.py v1sw2 --source v1ap1` : sorties0. Trois PID19092/22336/23020 distincts, deux sockets non-OP, deux ateliers rendus et écran3 confirmé,14recettes natives et deux nouveaux assemblages payés (standard/griffe), quatre UUID distincts au total avec les deux originaux inchangés. Doubles requêtes refusées par cooldown, manques refusés sans consommation ; inventaires/recettes/frames/profils/régions relus.

Un acteur subit réellement les dégâts fatals natifs, client affiche DeathScreen et presse le bouton de réapparition, serveur prouve joueur de remplacement vivant ; keepInventory=true de la fixture préserve les quatre identités et composants, aucune copie de sabre au sol. Déconnexion réelle ensuite avec pair connecté, fichier offline cohérent et RPG inchangé. Pas de crash de JVM dans ce run. Oracle actualisé explicitement au schema2/finition d’origine implicite, et contrôle du partName réel ; aucune acceptation générale de versions inconnues.

Captures et preuves `run-adventure-*-v1sw2`, logs/résultat `.tools/adventure-saberworkshop-v1sw2-*`. Prochaine vérification : réouvrir après une nouvelle JVM depuis copie arrêtée de v1sw2, refuser de fabriquer sans nouvelles pièces et confirmer conservation native.

## Reprise et présentation native — v1sr1 / v1sg1 / v1sg2

- Reprise v1sr1 : nouvelle copie arrêtée de v1sw2,3nouvelles JVM PID856/20012/23252, deux ateliers rouverts et MISSING sans nouvelle pièce ; zéro craft, mêmes inventaires/composants/RPG/fichiers. Launcher et oracle `check-saber-workshop-network.py v1sw2 --source v1ap1 --recovery v1sr1` sortie0. Pas de crash de JVM.
- Présentation v1sg1 : `test-adventure-preparation.ps1 -Run v1sg1 -Mode SaberRecover -PreparationRun v1sw2 -SmallViewport -DesignGallery`, puis oracle --recovery v1sg1, sorties0.3nouvelles JVM PID332/22688/21272 ; fenêtre640×480, GUI320×240, écran3 confirmé. Vrai bouton aperçu du menu courant, rotation par Screen.keyPressed, zoom par mouseScrolled, glisser/clic/release et retour par handler Échap programmatique (aucune touche matérielle). Même Screen/menu/containerId et échelle après retour, widgets visibles dans limites logiques, inventaire strictement inchangé. Captures orbital-open/motion/back et galerie de vrais modèles examinées : standard/griffe et sept pièces ont des volumes visibles ; le mouvement change le rendu. Oracle compare une région centrale excluant toasts/barre, >200pixels hors fond pour chaque vue et >100pixels modifiés. Acteur1 :2601/3700pixels hors fond,3620modifiés. Ce test ne certifie pas cinq types,200finissions ni garage3D. Des toasts vanilla recouvrent le haut de l’aperçu, légendes de la galerie de test serrées à cette résolution.
- Écart réel d’accessibilité corrigé : les six sélecteurs avaient des noms dessinés séparément mais un message de Button vide. SaberWorkshopScreen utilise désormais Builder.createNarration de l’API épinglée, avec rôle bouton, famille, nom courant et stock/requis serveur. Rendu et messages visuels restent ceux testés ; aucun paquet ni calcul gameplay ajouté.
- Build après correctif narration réussi (`.tools/campaign-v1-accessibility-build1.log`),138JUnit,0échec/erreur/skip ; main/tests/pilotes compilés. Les143GameTests précédents précèdent ce changement uniquement client ; ne pas leur attribuer une preuve d’écoute de narration.
- v1sg2 : même scénario petite fenêtre,3nouvelles JVM PID22880/3580/22364, sorties0 sans forçage, oracle --recovery v1sg2 réussit.18annonces collectées par ScreenNarrationCollector sur chaque client (six vrais boutons aux trois étapes), nom et stock/requis vérifiés ; contrôles/captures orbitales et invariants de sauvegarde toujours verts. La voix système n’a pas été activée/écoutée ; navigation physique Tab/narrateur complet reste à vérifier. Les preuves plus anciennes sans ces mesures affichent explicitement nativePartNarrationCollected=false.

## Nouveau JAR après correction client

SHA256 `84E9F804DEC6A152AC5D35DFB3338E79D593CFEFD74E81D3AD9DAF3968C451A8`. Audit statique réussi :708JSON,6dimensions,25mixins communs+2client,29sons,0classe harnais distribuée. `test-packaged-server.ps1 -Run v1c3` puis `check-packaged-server.py v1c3` réussis ; deux JVM dédiées installées PID23160/2944, sorties0 non forcées, régions/profils cohérents pour le smoke eau/pierre/coffre/hopper, Ilum chargé et dimensions sauvegardées. Les preuves ECE... et leurs campagnes demeurent rattachées à ce binaire précédent.

Tous les processus lancés dans cette campagne sont terminés ; mondes/profils/logs conservés. P2–P7 et V1 restent non validés globalement. Suite : parcours Journey vers Ilum sur copie v1ap1, audit de ses anciens oracles avant interprétation des résultats ; garage3D/nommage/finissions, pannes de mort/Ender et native IO, six planètes/douze boss/progression/charge. Aucun des succès ci-dessus ne suffit à clôturer ces gates.
