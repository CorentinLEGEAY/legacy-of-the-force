# Campagne des douze boss à deux sockets — preuves historiques réconciliées

## Agrégation réellement effectuée — fg07a1

Le5décembre2026, check-boss-six-planets.py --campaign fv1pn1 --campaign fv1pn2 --campaign fv1pn3 a relu les six cas natifs existants : processus Python18088/code OS0,12combats/deux sockets par cas/72PNG, deux contributeurs par boss, loot exact et zéro victoire en attente. Rapport portable V1_BOSS_SIX_PLANETES_AGGREGATE.json, log .tools/boss-six-closure-fg07a1.json et métadonnées .process.json. Aucun nouveau client, duel ou monde créé.

Les complete=false/erreurs initiaux restent dans attempts et leurs manifestes, sans réécriture rétroactive. Cette relecture confirme les combats historiques72523… sous les attributions initiales décrites ; elle ne certifie pas les changements de production ultérieurs, de nouveaux voyages/solo, ni l'appréciation des nouveaux modèles/audio. La matrice11 doit tracer les correspondances de version avant validation globale P6/V1. Les indications «agrégateur non exécuté» et sessions actives ci-dessous décrivent l'état historique.

## État courant — collecte terminée, aucun nouveau lancement

Session5542 TERMINÉE avec exit1, manifeste final conservé : Endor/Mustafar/Dagobah/Jedha scénario0+oracle0 ; Tatooine scénario0 mais ancien oracle1, corrigé puis relu vert sans rejouer le duel. Ilumfv1pn101 est déjà vérifié dans la première campagne. Les six paires possèdent donc leurs preuves individuelles, avec les préparations et limites ci-dessous. L'agrégateur final n'a pas encore été exécuté : ne pas transformer complete=false en certification ni réécrire les anciennes erreurs. Aucun nouveau test engagé à cette collecte, conformément à la reprise des développements groupés.

Dagobah/fv1pn305 : serveur8164, clients24124/18680, sorties0 sans forçage, oracle0. Ermite : perception_trial et MIRE_WAVE dommageable ; Maître des Illusions : mental_spike_damage et SHADOW_CHORUS dommageable. Deux contributeurs chacun, XP+2800 personnelle, −25 puis+25, loot exact, cinq identités rares, deux circuits normalement usés, douze PNG, aucun boss/victoire/objet temporaire restant. Preuve V1_BOSS_SIX_PLANETES_DAGOBAH_EVIDENCE.txt.

Jedha/fv1pn306 : serveur23408, clients15496/24268, sorties0 sans forçage, oracle0. Gardien : temple_ward et TEMPLE_WAVE dommageable ; Seigneur des Reliques : relic_drain_damage et RELIC_STORM dommageable. Deux contributeurs chacun, XP+3400 personnelle, −25 puis+25, loot exact, quatre identités rares, deux circuits normalement usés, douze PNG, aucun boss/victoire/objet temporaire restant. Preuve V1_BOSS_SIX_PLANETES_JEDHA_EVIDENCE.txt. Six PID Dagobah/Jedha absents au contrôle après terminaison.

Les nouveaux développements877358d et la finition Ilum sont postérieurs au code/binaire72523... de ces combats. Aucun résultat de cette campagne ne les certifie. Voyages payés/survie continue/solo, charge, protections et qualité graphique/audio demeurent des gates distinctes. Les anciennes indications de sessions actives plus bas sont conservées comme historique, pas des instructions de relance.

## Écart de couverture traité

Les anciennes preuves réseau et solo du banc BossNetwork couvraient seulement Ilum. La matrice native des douze boss utilisait des acteurs internes, des soins et des dégâts contrôlés. Elle ne pouvait donc pas valider les douze combats avec deux vrais clients.

Le banc réseau existant est étendu par une sélection de planète explicite, sans modification de production. BossNetworkRoute partage uniquement l’itinéraire et les attaques signatures. Le serveur recherche les deux structures générées natives de la planète, conserve leurs débuts/limites, puis observe l’arène réelle. Deux clients locaux non-OP déclenchent le duel, se déplacent, attaquent, parent, utilisent la Force et mangent via les APIs natives. Ils ramassent le butin par le menu réel.

## Préparations et limites explicites

Chaque planète est un monde indépendant avec deux profils neufs : même couple de noms/UUID, mais pas une aventure continue entre six mondes. Le niveau15, le sabre bleu éveillé, l’armure et16pommes dorées sont fournis **une seule fois à l’initialisation**. Les joueurs sont placés au départ de chaque arène générée. Le spawn des mobs ordinaires est désactivé pour isoler les combats. Ces préparations sont enregistrées dans les preuves initiales.

Aucun soin, dégât, énergie, objet ou progression n’est injecté pendant le combat ; les pommes sont réellement consommées et leur compte est borné. Aucun chiffre d’équilibrage ou comportement de boss n’est changé pour faire passer le banc. Les placements de départ sont des téléportations de fixture ; ce parcours ne prouve aucun voyage payé au terminal, découverte libre ou survie depuis zéro. Ces gates restent dans l’objectif V1.

## Preuves exigées

- Deux sockets distincts, mêmes propriétaires vivants jusqu’à la fin, mode survie ; trois JVM distinctes.
- Deux boss de chaque planète, trois phases réellement observées et contribution minimale des deux joueurs.
- Observation native des effets propres de phase2 : déplacement/sable/racines/illusions/chaleur/épreuve/ward/drain selon le boss.
- Signature spécifique réellement commencée et ayant infligé un dégât positif à un des clients. Les marqueurs du banc avertissent les clients après observation ; ils ne déclenchent aucun pouvoir ou dommage serveur.
- Deux récompenses personnelles, XP/alignement exacts selon les reçus natifs ; conservation du même sabre/cristal et évolution de lien sans changement des identités/qualités.
- Butin publié dans l’autel copié à la frontière de victoire, puis exactement présent dans la somme des deux inventaires ; autel vide, reçu natif et cooldown d’arène, aucune victoire en attente ni boss dupliqué en région.
- Captures de vrais framebuffers des trois phases sur les deux clients. Elles doivent être observées séparément avant toute appréciation graphique.

L’oracle planétaire recoupe snapshots, fichiers playerdata/régions, reçus personnels, état d’arène et manifestes de processus. Les contrôles Ilum historiques restent disponibles ; aucune réussite historique n’est remplacée par une assertion plus faible pour couvrir artificiellement les autres planètes.

## Exécution en cours

Compilation `compileGameTestJava` : succès2s. Production non modifiée, JAR72523... conservé, suites de production récentes non inutilement rejouées pour cet ajout de banc.

Commande lancée : `scripts/test-boss-six-planets.ps1 -Run fv1pn1`. Session exec69109. Premier cas fv1pn101 (Ilum), clients14772/4740 observés connectés et premier boss en phase1. Pas de réussite annoncée. Le lanceur enchaîne les cas02..06 sans chevaucher les ports, conserve erreurs et oracles séparés, puis produit `.tools/boss-six-fv1pn1/result.json`. Il continue les mondes indépendants après un échec pour collecter les défauts avant corrections groupées ; un serveur encore à l’écoute interrompt l’enchaînement sans le relancer.

Lors d’une reprise, sonder la même session69109 ou vérifier les processus/port25588 et le journal global `.tools/boss-six-fv1pn1-session.log` avant tout nouveau lancement. Un fichier de statut seul ne prouve pas qu’un processus soit vivant ou arrêté. Ne jamais effacer les mondes pour réutiliser un identifiant. Les résultats seront ajoutés seulement après terminaison et vérification indépendantes.


## Premier résultat observé — Ilum terminé

fv1pn101 : scénario exit0, oracle planétaire exit0. Serveur4252, clients14772/4740, deux sockets ; sorties0 sans forçage, sauvegarde native. Deux boss, phases1/2/3, objets d’arène, signatures HEAVY/NOVA ayant infligé de vrais dégâts, deux contributeurs chacun. Gardien :4parades/3contres ; Givre :4parades/3contres. XP personnelle+1600, alignement net0 avec −25 puis+25 observés séparément ; même sabre/cristal et qualités, butin partagé exact, reçus/cooldowns natifs,12PNG présents, zéro victoire en attente. Oracle compact archivé dans V1_BOSS_SIX_PLANETES_ILUM_EVIDENCE.txt.

La capture phase2 du second client sur le Gardien a été lue : boss, lame et HUD présents. Un toast de tutoriel reste visible dans ce profil neuf ; ne pas en déduire une validation globale de lisibilité ou une absence de notifications gênantes. Les autres captures restent à examiner, PNG valide ne valant pas appréciation.

La même session69109 poursuit automatiquement fv1pn102/Tatooine. Clients18832/2344 observés connectés, Chevalier Errant préparé dans son temple généré. Les cinq paires suivantes ne sont pas déclarées réussies. Reprendre en sondant69109 et le statut natif avant toute relance, conserver le global et tous les mondes.


## Rectification du pilote — première tentative Tatooine abandonnée

Le site Tatooine était généré et les deux joueurs connectés, mais aucun duel ne commençait : findAltar du client comparait encore uniquement les deux blocs d’autel Ilum. Défaut du banc, pas un échec démontré du gameplay Tatooine. Il est inutile de laisser expirer cinq fois le même défaut de pilote.

L’ancienne session69109 est désormais TERMINÉE. Parents et propriétaire du client ont été contrôlés par PID/ligne de commande/parenté avant arrêt : orchestrateur14864 puis client18832 de fv1pn102. Le wrapper a alors envoyé stop à son serveur : sortie0 et « All dimensions are saved » ; second client2344 sorti0, tous ces processus ensuite absents et port25588 libre. Le client18832 a été arrêté extérieurement (exit−1), même si forced=false du manifeste ne comptabilise que les kills faits par le wrapper. L’annotation stopped-for-driver-fix.json conserve cette distinction. fv1pn102 est INCOMPLET/NON VALIDÉ ; aucune donnée Ilum ni sauvegarde existante effacée.

Correction : le détecteur utilise les deux blocs BossContent.altar des types de la planète sélectionnée. Compilation du harnais exit0/2s. Un fichier stop.requested propre à la campagne est maintenant transmis au wrapper ; il permet à une prochaine annulation de déclencher directement son finally (stop natif et nettoyage) sans tuer le parent. Aucun changement de production.

Reprise lancée : `test-boss-six-planets.ps1 -Run fv1pn2 -Planets tatooine,endor,mustafar,dagobah,jedha` (tableau PowerShell explicite dans l’exécution). Session exec55498, global .tools/boss-six-fv1pn2-session.log, premier casfv1pn202. Ilum n’est pas rejoué ; sa preuve indépendante reste acquise. Pour un bilan des six planètes, combiner le cas Ilum fv1pn101 avec les cinq cas de cette reprise seulement après leurs sorties et oracles réels. Le result.json d’une sélection de cinq conserve volontairement complete=false pour la couverture totale de six. Aucun succès nouveau anticipé.


## Deuxième tentative Tatooine — zone sûre, arrêt propre et reprise

fv1pn202 a réellement vaincu le Chevalier Errant (trois phases et saut constaté), puis amené l’Exilé en phase3. Le pilote attendait un dégât de SAND_RING en restant à1,45–2,15blocs du boss, alors que le code épargne le rayon intérieur6×0,42=2,52blocs. Aucun échec de l’attaque n’est déduit de cette absence de dommage ; la zone sûre faisait son travail. Le critère de signature réellement dommageable est conservé.

Arrêt par `.tools/boss-six-fv1pn2/stop.requested` : session55498 TERMINÉE/exit1, manifeste stopped=true et cas non validé, serveur et deux clients sortis0 sans forçage, sauvegarde native conservée. Le mécanisme de cancellation évite désormais de tuer le parent. Aucun autre monde touché.

Correction de banc : l’Exilé en phase3 et signature encore attendue amène le client par marche/recul normaux à3,2–3,8blocs ; les garde-fous d’arène et nourriture restent actifs. Aucun setter de position/santé, aucune portée/dégât/config de production changé. Attente d’un effet bornée à90secondes par phase pour collecter une vraie erreur au lieu de laisser un cas attendre22minutes. Logs d’observation enrichis en attaque/windup/effet/signature. Harnais compilé exit0/2s.

Reprise effective des cinq planètes sous fv1pn3, session exec5542, global .tools/boss-six-fv1pn3-session.log. Premier cas fv1pn302 : serveur1772, clients18236/12652, Chevalier Errant en phase2 avec déplacement observé. **Anciennes sessions69109/55498 terminées** ; ne pas les attendre ni rejouer Ilum. Pour une annulation propre du lot courant, créer seulement .tools/boss-six-fv1pn3/stop.requested et attendre son nettoyage.

Le nouvel agrégateur check-boss-six-planets.py recoupe à nouveau les fichiers natifs de six cas planétaires réussis, rejette doublons/manques et n’accorde aucune gate voyage/solo/qualité visuelle. À exécuter seulement quand les résultats sont disponibles : --campaign fv1pn1 --campaign fv1pn2 --campaign fv1pn3 (la tentative échouée reste dans l’historique, jamais comptée comme réussite). L’oracle individuel exige désormais aussi ops.json vide, identités rares uniques et absence de rares en plus au sol ; Ilumfv1pn101 a été relu avec ces exigences, exit0, sans relancer Minecraft.

Un profil JVM de120s a été extrait pendant l’attente de fv1pn202 ; contexte et limites explicites dans V1_PROFIL_JVM_01.md. Il ne valide ni ce combat interrompu ni P7/forte charge. Aucun résultat des cinq paires actuelles anticipé.


## Tatooine complet — relecture après prise en compte de l’usure normale

fv1pn302 est TERMINÉ : serveur1772, clients18236/12652, sorties0 sans forçage, deux combats/3phases. Chevalier : déplacement VAULT et CROSSCUT dommageable ; Exilé : tempête active et SAND_RING dommageable grâce au placement natif adapté. XP personnelle+2200, alignement−25 puis+25, loot exact, reçus/cooldowns et identités/qualités intacts,12PNG présents, aucune victoire en attente.

L’oracle initial hérité d’Ilum a échoué parce qu’il exigeait toujours active=1. Les deux armes ont réellement atteint condition0 et active0 après112/161attaques, conforme à SaberData.withCondition et LIGHT-04/08 ; les cristaux et pièces restent présents. Les joueurs finissent vivants (15,6375/18,68PV). Le contrôle planétaire utilise maintenant sa propre extraction stricte : un seul sabre, condition0..100, active exactement si condition>0 dans cet itinéraire sans toggle volontaire ; à0, nombre réel d’attaques suffisant au coût d’usure TOML. Les identités/qualités, états et stocks restent tous vérifiés. Ce n’est pas une promesse d’armes encore utilisables sans entretien à la fin.

Relecture `check-boss-planet-network.py fv1pn302 --planet tatooine` : exit0, sortie tatooine-after-wear-oracle.json et preuve compacte associée. Aucun combat relancé pour ce correctif d’oracle. Le premier error.log, oracleExit1 et passed=false demeurent dans le manifeste initial : **ne pas les réécrire**. Le superviseur pourra sortir1 à la fin à cause de cette ancienne hypothèse. L’agrégateur final examine chaque cas scénarioExit0 avec l’oracle courant, conserve les erreurs initiales dans attempts et ne compte rien sans ses fichiers natifs complets.

Suite de la même session5542 EN COURS : Endor/fv1pn303, serveur8724, clients5160/17896. Gardienne de la Nature vaincue et Assassin Nocturne démarré ; pas de validation de la paire avant sa fin/oracle. Puis Mustafar, Dagobah et Jedha restent à collecter. Aucun doublon de lancement. Correctifs/limites regroupés dans V1_CORRECTIONS_GROUPEES.md, dont feedback d’entretien ambigu constaté par lecture et toast du tutoriel des captures ; aucune modification de production pendant ces combats.


## Endor terminé — troisième paire réellement vérifiée

fv1pn303 : scénario exit0, oracle exit0, serveur8724/clients5160/17896 sortis0 sans forçage, deux sockets et12PNG. Nature Keeper : racines/phase2 et CANOPY_WAVE dommageable ; Night Assassin : double illusoire/phase2 et AMBUSH dommageable. Deux contributeurs réels chacun, XP personnelle+2400, −25 puis+25, loot exact, cinq identités rares uniques (dont un cristal libre obtenu), un sabre normalement usé à0, zéro victoire en attente. L’extraction stricte des armes conserve la règle d’extinction à0, pas une lame artificiellement toujours active.

L’oracle vérifie désormais également qu’aucun objet temporaire lotfArenaIce/lotfIllusion appartenant aux deux rencontres ne reste dans les régions natives, en plus de l’absence de boss/rares au sol. Relecture Endor avec ce contrôle exit0, sans nouvelle instance. Le champ rootRecovery d’Endor est un délai par acteur, pas une liste de blocs modifiés : ne pas inventer une restauration de terrain à partir de ce nom. Preuve compacte V1_BOSS_SIX_PLANETES_ENDOR_EVIDENCE.txt.

Bilan actuel : Ilum/Tatooine/Endor, six combats vérifiés sous leurs préparations documentées. Session5542 EN COURS sur Mustafar/fv1pn304 : serveur7368, clients15452/1656 ; Protecteur des Ruines phase3 avec TERRAIN_SEAL observé et RUIN_BREAKER réellement dommageable. La paire n’est pas encore validée. Dagobah/Jedha suivent automatiquement. Les scopes voyage payé, solo, aventure continue, forte charge et appréciation graphique/audio restent ouverts, aucune phase globale V1 déclarée validée.


## Mustafar terminé — huit combats réseau vérifiés

fv1pn304 : scénario/oracle exit0, serveur7368 et clients15452/1656 sortis0 sans forçage, douze PNG. Protecteur : TERRAIN_SEAL puis RUIN_BREAKER dommageable ; Seigneur des Flammes : HEAT_POOL puis ERUPTION dommageable. Deux contributeurs chacun, XP personnelle+3000, −25 puis+25, loot exact, cinq identités rares uniques, deux circuits normalement usés à0, entités temporaires nettoyées et zéro victoire en attente. Aucun soin ou dégât injecté pendant les combats, aucun changement de production pour les réussir.

La même session5542 continue sur Dagobah/fv1pn305 : serveur8164, clients24124/18680. Ermite en phase2, épreuve de perception et illusions constatées, pas de validation de la paire avant sa fin/oracle. Jedha/fv1pn306 suivra automatiquement. Bilan Ilum/Tatooine/Endor/Mustafar = huit combats vérifiés sous leurs préparations documentées. Ne pas répéter ces cas pour corriger un simple défaut de retour textuel ou de capture ; corrections de production après collecte du lot. Les deux autres planètes et les autres gates V1 restent ouvertes.
