# Mort rare à deux clients — 30 novembre2026

**Validé dans cette portée : décès et réapparitions natifs, règles vanilla false/true et reprise normale.** Aucun arrêt brutal validé dans ce rapport. Code de production inchangé ; nouveaux pilotes dans sourceSet gameTest.

## Reproduction

```powershell
./scripts/test-adventure-preparation.ps1 -Run v1de4 -Mode RareDeath -PreparationRun v1en2
python scripts/check-rare-death-network.py v1de4 --source v1en2
./scripts/test-adventure-preparation.ps1 -Run v1en4 -Mode SaberEnderRecover -PreparationRun v1de3
python scripts/check-saber-ender-network.py v1en4 --source v1de3 --recovery
./scripts/gradle.ps1 build --console=plain
```

Utiliser de nouveaux noms de runs à chaque répétition. Le banc copie des mondes arrêtés ; les quatre sabres ont été payés dans v1sw2 puis deux ont été placés dans les Ender personnels par vrais clics. Il fixe le spawnpoint du primaire au camp existant et alterne keepInventory=false/true avant de restaurer la règle initiale. Ces contrôles ne constituent pas une aventure naturelle ni un réglage de difficulté.

Deux sockets non-OP sur écran3. Le primaire sélectionne son sabre au curseur personnel, reçoit de vrais dégâts létaux genericKill, clique le bouton de la vraie DeathScreen et devient une nouvelle instance ServerPlayer. Sous keepfalse, il ramasse les objets avec déplacements/sauts natifs ; aucun setPos, addItem ou retour d’ancien stock par le pilote. Sous keeptrue, le curseur retenu est libéré après réapparition et rangé par un vrai clic. Le pair reste vivant/connecté et relève deux passages du même joueur à Health0.

## Échecs conservés et corrections du banc

- v1de1 : décès/respawn puis ramassage bloqué par table de fabrication. Observation Computer Use du client, fermeture normale Alt+F4 de cette tentative, sortie1. Ajouter saut natif lors de collision horizontale au sol et diagnostics bornés ; aucune mutation artificielle d’inventaire.
- v1de2 : les deux cas réussissent sur serveur/primaire, le pair refuse une assertion demandant deux entityId morts distincts. Source officielle épinglée PlayerList.respawn réutilise l’id précédent. Corriger le témoin pour deux transitions vivant→mort, chacune avec UUID/id/Health/tick, sans réduire l’exigence de deux décès.
- v1de3 : lanceur et oracle fonctionnel intermédiaire verts, serveur22344/clients14148et21328,27entités natives durables sous keepfalse et zéro sous keeptrue. La revue de capture trouve le framebuffer de l’inventaire précédent : screenshot au premier tick de DeathScreen, avant rendu. Corriger la prise après30ticks et avant clic, attendre12ticks pour la capture après respawn, tracer le type de Screen ; v1de3 ne certifie pas ces captures finales.
- Premier oracle fonctionnel : attente erronée d’une persistance immédiate lors du PICKUP personnel rangeant le curseur. Ce clic reste à l’intérieur d’un seul propriétaire fichier. Au frame returned, le fichier contient exactement le curseur libéré du frame respawned tandis que le vivant le range ; stock complet identique. L’oracle exige désormais cette avant-image précise, puis l’après-image finale réellement persistée au frame collected. Aucun champ arbitraire ignoré ni sauvegarde de production ajoutée pour faire passer.

## Campagne finale v1de4

Lanceur et oracle final sortie0, serveur22212/clients22468et6808, arrêts normaux sans forçage, deux sockets non-OP/écran3. Les deux cas passent avec27entités natives durables sous keepfalse et zéro sous keeptrue. Le pair relève deux Health0 aux ticks115et373, entityId20 réutilisé : deux épisodes distincts du même joueur, vérification conforme au protocole vanilla.

Revue réelle de rare-death-1-death-screen.png : « Vous êtes mort(e)! », boutons Ressusciter/Menu principal et rendu rouge visibles après attente. rare-death-2-respawned.png : jeu revenu avec cœurs pleins ; même progression Force. Les frames portent DeathScreen ou none au moment attendu, après délais de rendu. Les écrans réussis ne remplacent pas la relecture des transactions ci-dessous.

## Vérifications indépendantes

Relecture playerdata, journaux capturés aux frontières PREPARED/DROPS_SEALED/PLAYER_DURABLE/ENTITY_DURABLE/COMMITTED/CLOSED, puis MENU_RELEASED pour keeptrue. Lots de drops recoupés item par item avec les sources d’inventaire/curseur et leurs UUID d’entités réellement durables dans les régions. Sous keeptrue : zéro entité publiée, reçu contenant le curseur puis libération unique. Deux révisions supplémentaires de reçu, stocks exacts/composants/identités, Ender et RPG inchangés, pair sans perte, aucun journal de mort restant ni sabre de ces identités au sol.

La reprise v1en4 depuis v1de3 est validée : serveur17112/clients6656et22560, trois nouvelles JVM, mêmes fichiers d’items et reçus de mort, deux menus Ender natifs et retrait/dépôt des mêmes sabres. Lanceur et oracle sortie0, arrêts normaux sans forçage, écran3 confirmé. Cette reprise porte sur la campagne fonctionnelle v1de3 du même code de production ; les changements suivants ne concernent que les captures du pilote.

Build45s/138JUnit0échec/erreur/skip. JAR toujours4D0F97603D6C153B991C63C99280EFC92704FB636F91A64C5709CB40258D0B75 ; pas de nouvelle compilation annoncée des144GameTests standards précédents ni de nouvelle certification de gameplay du JAR installé.

Preuves : `.tools/campaign-v1-death{1,2,3,4}.log`, `-oracle.log`, `-final-oracle.log` (v1de3 intermédiaire), `-final-capture-oracle.log` (v1de4 final), `-build.log`, `.tools/campaign-v1-afterdeath-restart{,-oracle}.log`, mondes/profils v1de1/2/3/4 et v1en4. Les essais rouges restent conservés.

Restent : coupure de JVM aux frontières de mort/Ender, IO, inventaire plein, annulation et adaptation par mod tiers, cristaux liés dans cette même campagne, récupération hors ligne/respawn en autre dimension. La V1 et P2/P7 globaux restent non validés.
