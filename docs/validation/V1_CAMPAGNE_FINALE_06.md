# Campagne finale06 — collecte regroupée réussie dans sa portée

## Rectification du compte rendu du lanceur

Complément effectivement vérifié : fg07t1/sourcec4d384e a exécuté l'audit réel du même candidat D361… avec chemin explicite et code OS0.715JSON/six dimensions/25mixins communs/2client/zéro harnais/29sons/huit meshes ; remontée des codes0/7/9/2 vérifiée séparément. V1_PACKAGING_VERSIONNE.md/_EVIDENCE.txt contient les preuves. Aucun Minecraft relancé. Cela complète le contrôle omis sans modifier le statut historique erroné du premier lanceur.

La revue de clôture a trouvé une erreur : l'audit statique était appelé sans son argument jar, mais le lanceur a faussement enregistré exit0. Le log brut artifact-audit.log prouve l'erreur argparse ; les anciens «10contrôles verts» sont incorrects pour ce contrôle et ne doivent pas être lus comme preuve de son exécution. Le manifeste originel est conservé. Les preuves natives/build et les JSON complets des autres oracles restent distincts ; aucune campagne Minecraft à rejouer pour cette correction. Correctif et vérification ciblée de l'outillage : V1_PACKAGING_VERSIONNE.md. L'audit réel avec chemin explicite reste à exécuter au moment de cette rectification.

## Résultats effectivement collectés — fg07b1

Source9b7bcf70e1718f9541d32d108c39ff9f01b9da33, JAR D3615104C0EFA39525EABF8669FB4B444F881334DF5748C36611D558157F8581, protocole6. Une exécution des parcours regroupés sans correctif intermédiaire ; le manifeste affichait10contrôles exit0, mais son audit statique omis était faussement vert. Cet audit a été réellement complété dans fg07t1, comme expliqué ci-dessus. Preuves portables : V1_CAMPAGNE_FINALE_06_EVIDENCE.txt ; logs/manifestes bruts .tools/final-batch-fg07b1/. Les mentions de préparation ci-dessous décrivent l'état avant collecte.

- Build53s/exit0 ;156JUnit dans41suites, zéro échec/erreur/ignoré ;168GameTests requis verts11,67s, dont les14cas de groupes embarqués journalisés PASS. Ceux-ci restent des acteurs natifs embarqués avec progression de fixture, pas des sockets/kills. Compilation des nouveaux pilotes réussie.
- Équivalence0 dans fg07b1 et audit statique effectivement complété dans fg07t1 :1373fichiers principaux comparés,218classes de harnais exclues du JAR. Delta DB2E…→D361… limité à neuf fichiers de classes (dont HoldDistance nouveau) et deux langues ; détails exacts dans la preuve. Modèles/textures/sons et autres classes byte identiques au précédent candidat.
- Installé fg07b1-p : deux JVM5076/11636, sorties0, oracle0/Ilum/flux natif/conteneurs/12guides,25mixins communs+2client, zéro harnais distribué.
- fg07b1-g : deux sockets non-OP18116/2980, rotation native axeX→Z, mêmes trois UUID vus par chaque client, distance réelle2,999889→3,499871→2,999889blocs, dépôt disjoint puis projection. Chaque client conserve141échantillons du vol et ses images ; un événement de dégâts attribué au joueur,4,305588PV sous le cap12, golem100→95,694412. Exactement un log axeZ et deux terres conservés. Ensuite32sources réservées/durables ; JVM11276 réellement tuée14:01:31,7867397UTC, code−1/wrapper1 attendu, deux déconnexions observées et clients sorties0 sans forçage.
- fg07b1-r : nouvelle JVM4744 et nouvelles sockets5816/14748, trois sorties0 normales ;32sources restituées, trois blocs/santé/progression/maîtrise/inventaires acquis conservés. Source complète hashée inchangée, pas de réattribution. Oracle indépendant0 : six PID distincts, régions/propriétés/ancres/journal/playerdata et20PNG recoupés. Le checkpoint pré-kill reste passed=false par construction ; seule cette réconciliation prouve l'interruption/reprise.
- Charge actuelle fg07b1-l : serveur9976/clients19352,17572, trois sorties0/oracle0.1200ticks,59,9488892s/~20,000371ticks/s ; p95Minecraft1,512ms, pré/post1,7525ms/max2,5469ms ;65échantillons/client29–30FPS limités30,60centroïdes recoupés/client, écart maximal0,002526bloc. Énergie10000→8110,1715 sans refill,32terres natives restituées/zéroprojection. Ryzen5 5600X/12threads/17062952960octetsRAM, deux heaps1536MiB/ENHANCED/rendu3, serveur3/3 ; pas un équilibre par défaut100, une garantieGPU/100joueurs ou un gain relatif speeder.

Les onze PID natifs sont absents au contrôle final14:07:11UTC et le port25589 est libre ; aucun client laissé ouvert. Vues FR rotation et restitution réellement inspectées, deux PNG bruts exportés :

![Rotation native et HUD](images/V1_GROUPES_ROTATION_FR.png)
![Sources restituées après la coupure](images/V1_GROUPES_REPRISE32_FR.png)

La réservation bleue visible derrière le groupe est le bloc source réservé, pas une troisième terre projetée. La seconde image montre une face de l'assemblage ; le compte32 provient des régions natives, pas de cette seule face. Avertissement de serveur offline et notification sociale vanilla visibles ; aucun nettoyage graphique des captures. Les commandes de distance sont éprouvées, pas le geste physique de molette/clavier ; écoute/appréciation artistique et audit final P0–P7/livraison restent distincts. Aucune release1.0 ou certification globale anticipée. Ne pas relancer cette collecte verte pour une mise à jour documentaire.

## Préparation historique — gel et cadence avant collecte

Le lot de développement confirmé est intégré avant cette campagne, conformément à la consigne du5décembre : finir les développements puis collecter les erreurs et corriger ensemble. Cette préparation n'annonce aucune validation supplémentaire. Le dernier JAR vérifié DB2E… précède ces sources ; ne pas l'attribuer aux nouveaux comportements.

Production ajoutée au lot : distance de maintien par session, commandes nearer/farther, raccourcis/molette et FR/EN (dadabb9), puis portée vérifiée pour toutes les cellules balayées par un groupe. La portée et la position des yeux sont calculées une fois par balayage ; pas de relecture de progression à chaque cellule. Les autres validations de mouvement restent actives. Aucun nouveau protocole ni schéma persistant.

Fichiers préparés ensemble : FinalGroupValidation.java, FinalRuntimeClientDriver.java, test-final-runtime.ps1, run-final-runtime-server.ps1, check-final-groups.py et test-v1-final-batch.ps1. Aucun de ces parcours ni le nouveau build exécuté à cette écriture. Les14cas de moteur entrent dans la prochaine suite native complète ; ne pas rejouer maintenant les anciennes copies fg06g1–5.

## Une collecte groupée

Commande après commit/push et gel des sources :

```powershell
./scripts/test-v1-final-batch.ps1 -Run fg07b1
```

Le lanceur préserve les anciens mondes/logs, exige des sources commises et une nouvelle identité de lot. Les résultats restent dans .tools/final-batch-fg07b1/result.json et chaque contrôle a son propre log.

1. Build, JUnit, compilation des harnais et suite GameTest complète avec --continue, pour collecter les échecs indépendants avant correction. Un échec de ce prérequis bloque les JVM suivantes ; aucun ancien binaire lancé comme s'il couvrait les nouvelles sources.
2. Audit statique et comparaison des octets distribués aux classes/ressources principales ; absence de toutes les classes gameTest dans le JAR, y compris les nouveaux pilotes. Archive du candidat par SHA256.
3. Deux démarrages du serveur installé, sauvegarde/reprise et oracle natif, sur monde neuf fg07b1-p.
4. Deux sockets natives non-OP FR/EN1280×720 sur écran3, monde neuf fg07b1-g : trois vrais blocs enL, log axeX→Z, mêmes UUID observés pendant rotation/distance, dépôt disjoint réel et nouvelle saisie. Deux pilotes enregistrent141échantillons natifs du vol ; seul le premier envoie l'intention de projection à20ticks. Impacts natifs plafonnés/attribués au joueur, un log et deux terres conservés. Ensuite32terres sélectionnées et sauvegardées en HELD, deux vues/observations armées, véritable coupure de la seule JVM serveur possédée. PID, chemin du Java isolé, date de démarrage, commande, port loopback, monde et checkpoint contrôlés avant Stop-Process ; code de sortie anormal et déconnexions originales requis. Pause de15secondes uniquement dans gameTest, jamais dans le mod distribué ; une expiration est un échec.
5. Monde interrompu copié intégralement sous verrou et hashé, nouveau serveur/nouveaux clients fg07b1-r. Aucun nouvel objet/niveau/énergie/soin/placement de fixture. Les32sources sont restituées, les trois blocs précédents et la santé du golem conservés, progression/inventaires/maîtrise identiques à la frontière durable. Oracle indépendant recoupe régions/BlockStates complets/ancres/journal, données joueur, six PID natifs distincts, preuves de déconnexion et PNG ; le monde source doit rester inchangé.
6. Nouvelle mesure32 du seul candidat courant, fg07b1-l et oracle existant : le nouveau contrôle d'enveloppe change le travail par tick des groupes, ce qui justifie cette mesure dans la même campagne. Les voyages, galeries, combats et solo verts sans changement de production pertinent ne sont pas répétés.

Les contrôles indépendants continuent après un échec de scénario ; seules les reprises dépendantes sont sautées sans source valide. Aucun correctif entre les sous-campagnes de collecte. En fin de lot, corriger les causes constatées puis répéter uniquement les vérifications affectées/non abouties. Un changement purement de pilote ne justifie pas une nouvelle campagne solo/voyages/galerie.

## Portée et limites explicites

Fixtures initiales déclarées : plateforme de bedrock dégagée,3blocs+32terres, golem100PV immobile NoAI, deux joueurs survie niveau100/réserve10000/regénération0. Il s'agit d'intégration réseau/physique/persistance, pas d'acquisition naturelle ni de réglage par défaut au niveau100. Aucun grant après cette préparation. Les volontés de distance testées par commandes ne certifient pas un geste physique de molette ; le parcours clavier/molette/focus reste à observer séparément dans l'instance finale.

Les captures sont des framebuffers natifs ; leur existence ne prouve pas seule la lisibilité ou la qualité artistique. L'écoute réelle, le confort des contrôles et les contextes visuels non observés restent à documenter explicitement. Les contraintes P0–P7 et tous les livrables de CODEX_MISSION_AUTONOME restent requis : ce lanceur ne produit pas une certification V1 automatique et ne publie aucune release.
