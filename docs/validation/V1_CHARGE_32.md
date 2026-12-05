# P7 — Mesure de charge à deux sockets et32blocs mobiles

## Résultat courant : fg07b1-l / D361…

Source9b7bcf7, après la garde de portée de l'enveloppe complète : une mesure intégrée à la campagne06, wrapper0/oracle existant0. Serveur9976/clients19352,17572, trois sorties0 non forcées,32UUID/dirt partagés et mobiles puis32sources restituées.1200ticks sur59,9488892s/~20,000371ticks/s, p95natif1,512ms/pré-post1,7525ms/max2,5469ms ;65échantillons/client29–30FPS limités30 et60centroïdes recoupés/client, écartmax0,002526bloc. Énergie10000→8110,1715 sans refill ; réserve/niveau de fixture, pas un équilibre par défaut ni une garantieGPU/100joueurs/gain relatif speeder. Données/profil/PID/preuve portable et limites dans V1_CAMPAGNE_FINALE_06.md. Les anciennes collectes sont conservées ; aucune répétition supplémentaire sans changement pertinent.

## Résultat précédent : fg05l2

Source4877b8a/JARDB2E66838EA15CA2D725E377A0A80200122FB90ADDF6126A89E422E10B5213F2 : wrapper0, oracle indépendant initial inchangé0. Serveur7536 et clients14384/8264 FR/EN sur écran3,1280×720 ; trois sorties0 non forcées, sauvegardes normales.32UUID/dirt partagés et réellement déplacés pendant1200ticks serveur,60échantillons serveur et65par client ; restitution des32terres relue dans les régions, zéro projection/bail et inventaires/XP/alignement conservés. Réserve10000→8110,081007736475, sans refill. Les deux clients voient maintenant le groupe près du joueur, au lieu du centroïde figé vers l'origine du premier essai.

| Mesure dans ce scénario | Résultat |
|---|---:|
| Intervalle mural entre premier et dernier des1200ticks |59,9496192s|
| Débit correspondant,1199intervalles |20,000127ticks/s|
| p95 natif Minecraft |1,3776ms|
| p95 du tick observé entre événements pré/post |1,6326ms|
| Maximum de ce tick observé |2,3353ms|
| FPS natifs, chaque client, limite30 |29–30 ; moyenne29,9231|

Relecture supplémentaire du même corpus, sans nouveau lancement :60positions de centroïde rapprochées par gameTime pour chaque client, différence temporelle0–1tick et écart maximal0,002526bloc. L'oracle est renforcé pour exiger cette correspondance (au moins58points, écart≤0,15bloc) ; seconde relecture0, aucune assertion existante affaiblie. Cela mesure les centroïdes du groupe, pas une erreur individuelle calculée pour chacun des32membres. Leurs32UUID et états de terre restent contrôlés séparément.

Machine : Ryzen5 5600X/12processeurs logiques,17062952960octets de mémoire physique, Java21.0.13+9/NeoForge21.1.265/Minecraft1.21.1. Deux clients heap1536MiB/profilENHANCED/limite30FPS ; rendu3chunks/simulation demandée5, serveur vue/simulation3. Les paramètres sont relus dans les fichiers natifs, pas déduits d'un profil théorique. Serveur de développement natif avec harnais : les mesures ne certifient ni un GPU/serveur arbitraire, ni des dizaines de joueurs, ni de nombreux véhicules, ni un gain relatif du cache speeder. Les durées natives Minecraft et pré/post sont rapportées séparément ; le débit mural inclut leur exécution réelle. L'équilibre100énergie par défaut n'est pas mesuré par cette réserve de fixture.

JAR installé fg05p2 : deux nouvelles JVM19268/7376 sorties0 sans forçage, oracle0, Ilum/flux/conteneurs/12guides et absence de harnais distribués vérifiés avec le même DB2E…. Différence zip avec26A75… : uniquement BlockGroupCoordinator.class et son$Session.class ; ressources et tous les autres fichiers identiques, anciens binaires archivés. Ce delta borne les reprises de preuves précédentes, sans certification globale implicite.

Vues natives en maintien et après annulation réellement inspectées ; huit PNG vérifiés, deux exportés sans retouche sous images/V1_CHARGE32_EN_HELD.png et V1_CHARGE32_FR_RESTORED.png. Preuve portable V1_CHARGE_32_EVIDENCE.txt et fichiers locaux .tools/load-profile-fg05l2-* ; fg05l1 rouge préservé. PID7536/14384/8264/19268/7376 absents et port25589 libre au contrôle. L'avertissement de mouvement trop rapide à la téléportation initiale de fixture est conservé, hors mesure. Les sections suivantes gardent la préparation et l'échec historiques. Ne pas répéter cette mesure verte sans changement pertinent ; audit P0–P7/livraison et exigences encore non prouvées restent à clôturer.

## Mini-plan et fichiers

Références : FORCE-03/04/09, CLIENT-09, CORE-08 et objectif indicatif de performance05 : profiler deux joueurs et32blocs mobiles. Réutiliser les lanceurs natifs finaux et leur pilote de commandes/captures, sans rejouer leurs anciennes campagnes. Fichiers prévus : force/FinalLoadValidation.java, client/FinalRuntimeClientDriver.java, scripts/test-final-runtime.ps1 et run-final-runtime-server.ps1, oracle scripts/check-final-load.py, présent rapport et journal03.

Mode LoadProfile exclusif des voyages/galerie/reprise. Monde neuf, deux vraies sockets non-OP en survie, deux JVM clientes FR/EN1280×720 sur écran3. Fixture initiale déclarée : plateforme, groupe connecté de32terres hors du sol, niveau100 et réserve10000 autorisée par la configuration serveur, régénération0. Aucun autre grant, setter de position/vitesse/progression pendant la mesure. Cette réserve finance le maintien pendant une minute aux coûts normaux ; le scénario ne mesure pas l'équilibrage par défaut100.

Demande group normale du premier client, second observateur ;32UUID de displays serveur et client concordants, mouvements par le regard, une minute de durées natives Minecraft et durée pré/post du tick observée, FPS natifs des clients et débit mural. Restauration par cancel normal,32terres d'origine et zéro projection/bail restants, sauvegardes/arrêts natifs. Seuil indicatif déclaré avant mesure : p95 pré/post50ms et débit au moins18ticks/s ; maximum et pics toujours rapportés. Pas de certification GPU, cent joueurs, nombreux speeders ou gain relatif du cache de rendu.

À cette écriture : préparation seulement, aucun résultat anticipé. Conserver toute tentative rouge et son monde ; ne pas relancer les153JUnit/153GameTests, le solo, voyages ou galerie verts pour cet ajout de harnais.

## Première collecte fg05l1 — défaut réseau reproduit

Sourcecbf74369d33b84b3fd9f2a768788aca7f26a937e/JAR26A75E3B… : wrapper0, trois arrêts normaux,1200ticks serveur et65échantillons par client. Premier oracle exit1, conservé dans .tools/load-profile-fg05l1-oracle.log. Serveur :32blocs réels, sources réservées puis restituées, centroïde X199,9669→201,0328. Deux clients : mêmes32UUID/dirt mais centroïde figé X66,8333/Y~22,49/Z~68,48, malgré29–30FPS. Ne pas transformer le comptage d'entités ni le PASS interne serveur en validation partagée ou de charge globale. Avertissement moved too quickly du second joueur pendant la téléportation de fixture conservé, hors fenêtre mesurée.

Revue des sources épinglées21.1.265 : ServerEntity capture trackingPosition à sa construction ; ClientboundAddEntityPacket s'appuie sur cette base. BlockGroupCoordinator publiait chaque display à l'origine par défaut, puis appelait seulement update après la boucle. Le bloc simple positionne déjà sa projection avant publication. Initialiser chaque projection de groupe à la position de son vrai membre avant addFreshEntity ; conserver les mises à jour/interpolation ordinaires, transactions et autorité.

Régression préparée dans BlockMoveGameTests : observer32événements natifs EntityJoinLevelEvent et exiger32positions sources distinctes dès l'entrée, puis annulation/restitution des32blocs. Aucun résultat de ce correctif encore annoncé. Fichiers supplémentaires : BlockGroupCoordinator.java et BlockMoveGameTests.java. Après build/suites affectées et nouvel hash de JAR, reprendre seulement le scénario de charge sur une copie neuve fg05l2 ; ni solo, voyages, galeries ni autres parcours inchangés à rejouer. Un changement du seul message final du lanceur indique maintenant le bon oracle check-final-load.py.

## Correctif compilé et régression

Build/suites du lot de correction : exit0/44s,153JUnit/40suites sans échec/erreur/ignoré et154GameTests requis verts10,82s, dont la publication native des32positions et restitution. Sauvegardes/arrêt normaux. Nouveau JAR DB2E66838EA15CA2D725E377A0A80200122FB90ADDF6126A89E422E10B5213F2, audit statique0 et archive conservée. Logs/compteurs/delta de bytes sous .tools/campaign-final-v1-7051c03-05/group-position-*. Les nouvelles positions n'ont pas encore été observées dans deux vrais clients à cette écriture : prochaine exécution fg05l2 après commit, oracle inchangé.
