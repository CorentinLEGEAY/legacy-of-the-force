# Campagne finale 04 — collecte en cours

Source initiale4e3406f, dossier `.tools/campaign-final-v1-4e3406f-04/`. Dépôt propre au départ, aucun processus final/port25589 à reprendre. Le tour précédent a préparé un vrai parcours groupé ; la campagne commence maintenant, sans ajouter de fonctionnalités facultatives.

## Compilation et premiers résultats réels

Premier build : sortie1/28s dans createMinecraftArtifacts. L'AT rend findHitEntity public sur AbstractArrow, mais ThrownTrident le redéfinit protected ; la recompilation des sources Minecraft refuse cette visibilité plus faible. Sources21.1.265 relues : ce sont les deux seules définitions sous projectile. Correction bloquante : même visibilité d'AT sur ThrownTrident, sans changer l'exclusion des tridents du bouclier. Premier log et diff conservés.

Second build : `build compileGameTestJava`, sortie0/1m16s.153JUnit/40rapports, zéro échec/erreur/ignoré et rapports frais. Java de production et tous les harnais compilés. Huit avertissements de dépréciation connus, pas de mise à jour de dépendance. Syntaxe de deux scripts PowerShell/un Python également contrôlée sans lancer leur scénario.

JAR courant SHA256 `9EC0DA891BD4692627107343570807DA5017D07732C9AF2A4174F0C7C5BF59A3`, protocole6. Audit :715JSON/six dimensions/29sons/huit maillages/25mixins communs+deux clients, zéro classe de harnais.1363classes/ressources principales comparées octet pour octet ;192classes gameTest compilées exclues du JAR. Le JAR6A1B89E6… est désormais historique.

Suite GameTest globale :153cas terminés en9,930s natives, **152réussites/1échec**, sortie globale1/24s, sauvegarde/arrêt normaux. Le seul échec est nativeOwnerExclusionIsNotReimplementedAsAnAllEntityRay, à la seconde assertion. La fixture fait setOwner(null) puis attend une flèche sans propriétaire ; or la méthode native ne change rien lorsque l'argument est null. La première assertion d'exclusion passe. Correction du banc prévue après collecte : utiliser une nouvelle flèche réellement sans propriétaire ; conserver les deux assertions, ne pas modifier la logique de collision. Les deux autres régressions collisions et les trois sauvegardes RPG passent dans cette suite ; cela ne prouve pas tous les nouveaux parcours réseau/IO.

## Suite de cette même collecte

Enregistrer le correctif AT pour identifier exactement le candidat puis exécuter le parcours natif groupé préparé, avec un run neuf et ses preuves indépendantes. Ne pas répéter les152cas inchangés pour une fixture ; après correction du banc, une reprise ciblée doit conserver le résultat rouge initial. Vérifier également l'installation/save/restart du nouveau JAR. Collecter les défauts des cas indépendants avant corrections.

Les lignes de logs ERROR des tests d'injection ne sont pas globalement effacées ou ignorées ; le seul échec de GameTest identifié doit rester explicite. Les validations de sockets, solo, voyages payés/aventure, IO/claims/charge, kyber natif et qualité graphique/audio demeurent des gates distinctes. **Aucune validation globale V1/P0–P7.**

## Essai natif fg04n1 refusé — défauts du banc collectés ensemble

Source fd52bd9, même JAR9EC0DA89… . Serveur8656, clients19716/19516, fenêtres effectivement sur écran3 d'après les deux logs. Le second client tente la connexion avant l'ouverture du port : refus réseau réel, malgré l'attente de lancement trop faible. Reconnexion par l'interface native du même client (Computer Use, sans modifier la sauvegarde ni recréer le processus). Mais le premier acteur a entre-temps été tué par un slime au spawn plat. Après connexion du second, le coordinateur refuse le joueur mort. **Zéro cas archive/diagnostics/bouclier validé.**

Autre cause lue dans le code et les arguments natifs : --gameDir vaut `.` ; le pilote comparait son nom relatif au préfixe run-final-client et restait donc inactif. Les autres pilotes existants normalisent bien ce chemin. Deux clients finalement forcés par le nettoyage du wrapper, manifeste observed=false conservé sans réécriture. La distance de simulation3 du profil était aussi rejetée par le client, dont le minimum est5.

Le serveur a reçu stop et est resté actif pendant l'arrêt, dans ChunkMap.processUnloads/CompletableFuture, avec CPU actif. Deux dumps de threads sauvegardés. Après vérification du PID/source dans la preuve et du processus Java natif, seul8656 a été arrêté de force ; opération consignée séparément dans native-01-forced-server-cleanup.json. **Aucun arrêt propre ni sauvegarde complète prétendu pour cet essai.** Le manifeste original serverStillLive=true et tous les fichiers restent conservés ; l'arrêt lent doit encore être distingué du comportement du serveur installé.

Corrections groupées du banc : lecture explicite du log et présence du port loopback avant lancement des clients ; règles anti-spawn/régénération établies au démarrage avant toute attente ; contrôle des deux acteurs vivants avant la moindre attribution de fixture ; normalisation absolue du gameDir et log d'activation du pilote ; simulationDistance5. Cas GameTest corrigé par une autre flèche réellement sans propriétaire, pas par setOwner(null). Compilation des seuls harnais : sortie0/2s, production/resources UP-TO-DATE et JAR inchangé. Aucune assertion retirée.

Prochaine collecte : run neuf après commit de ces corrections, sans effacer fg04n1 ; reprendre le même parcours groupé. Les152cas standards déjà verts ne sont pas rejoués pour avancer ce parcours. La correction du cas propriétaire garde sa validation différée ; le lanceur GameTest standard21.1.265 transmet toute la collection sans filtre de ligne de commande, ce qui doit être pris en compte pour sa reprise. Serveur installé/save/restart9EC… encore à exercer.

## Essai fg04n2 — collecte partielle et correction d'acquittement

Source c99f9d6, même production/JAR9EC… . Deux clients7220/23432 liés au pilote normalisé, sur écran3. Archive (cap/refus/chargement/oubli/confidentialité et vrais clics garage) et diagnostics ont terminé leurs assertions serveur ; leurs snapshots natifs intermédiaires sont conservés. Le bouclier a été réellement appris par les deux boutons, avec quatre points au total (rectification ultérieure par relecture : Perception gratuite) et captures première page/page du pouvoir/après apprentissage. Aucune interception n'a encore été exercée.

Le pilote ferme ensuite le menu à step3, puis exige encore SkillScreen avant d'atteindre step4 : il n'acquitte jamais l'action. Timeout explicite côté serveur, manifeste observed=false ; serveur sauvegardé/arrêté normalement (exit0), clients finalement forcés. Pas de preuve finale client ou de validation complète de ces cas déduite des assertions intermédiaires. Le problème d'arrêt de fg04n1 n'est pas reproduit ici, sans être déclaré expliqué.

Correction ciblée : acquitter step4 avant de vérifier l'existence de l'écran ; garder les assertions sur apprentissage/points. Le pilote marque maintenant explicitement passed=true dans sa preuve finale, et, après connexion active, enregistre une preuve d'échec distincte et ferme son client si la connexion originale disparaît. L'oracle exige le marqueur passed. Compilation des seuls harnais0/2s, production/resources UP-TO-DATE, JAR inchangé. Nouvelle exécution groupée nécessaire pour disposer des trois cas intégrés et des preuves finales des clients ; aucun duel/ancien inventaire payé ou suite unitaire inchangée relancé pour cela.

## Essai fg04n3 — débit correct, attente du banc incorrecte

Source35f5513, même JAR9EC… . Serveur et clients19908/21928 sortis0 sans forçage, sauvegarde/arrêt normaux ; manifeste observed=false conservé car le cas bouclier est refusé. Archive et diagnostics ont de nouveau franchi les contrôles. Les deux preuves d'échec client préservent les actions/frames au lieu de perdre cette collecte.

Rectification explicite des mentions précédentes de cinq points : elles provenaient d'une attente erronée du banc, pas d'un débit prouvé. Les playerdata natifs et les lignes du pilote montrent34→31 après les prérequis, puis31→30 au bouclier ; cinq connaissances coûtent **quatre** points car sense.json fixe Perception à0. Le calcul du jeu est correct. Coordinateur/oracle utilisent désormais la somme des définitions et le débit projeté du menu, sans modifier l'économie ni retirer l'exigence de correspondance exacte.

Avant le premier tir, géométrie des sondes renforcée : vitesse initiale1,25 pour faire concourir victime et couverture dans le même segment natif ; l'observateur doit prouver cette intersection au tick du dommage. Chaque sonde doit couper une forme réelle, afin de ne pas faire passer un simple tir manqué pour une exclusion. Aucun de ces tirs n'avait encore été exécuté dans fg04n3.

La reprise du GameTest propriétaire corrigé est désormais exécutée : le main standard transmet toute la collection sans filtre, donc une seule reprise de la suite globale,153/153requis réussis,10,380s natifs/25s global, sortie0 et sauvegarde/arrêt normaux. Le rouge initial est conservé. Les153JUnit précédents ne sont pas relancés. Source de production/JAR inchangés.

Capture existante final-23-garage-controls.png du client FR GUI320×180 relue : Plans séparé dans le panneau droit, Aperçu3D en pied, statistiques sans superposition aux commandes. Les clics réels avaient fonctionné ; ce contrôle local ne vaut pas appréciation générale des items/audio. Suite : prochaine reprise intégrée des trois cas avec ces attentes corrigées puis oracle, JAR installé/save/restart et gates restantes.

## Essai fg04n4 — première interception réelle, géométrie de sonde refusée

Source557c3d6, serveur13216 et clients24224/18436 : trois sorties0 sans forçage, sauvegarde/arrêt normaux, observed=false. Archive/diagnostics et apprentissage/coûts exacts franchis. Un vrai bloc est pris puis déplacé par le client hors de l'ancre ; le bouclier est armé, et la première flèche est effectivement retirée avant impact. Énergie70,99913634525518→68,95913634525517, coût attendu2,04, une charge consommée et pratique au vrai contexte de tireur. Preuve native de cette interception conservée, sans en déduire tout le ticket.

La sonde suivante blesse bien la vache avant la couverture, mais pas dans le même segment de tick : le front de sa boîte élargie est rencontré dès le premier déplacement, trop court pour atteindre aussi la couverture. Le nouveau garde refuse donc l'essai, au lieu de laisser valider une géométrie ne couvrant pas la régression. Correction de fixture uniquement : segment initial3blocs depuis2,5devant à0,5derrière le volume, vitesse bornée, garde de concurrence conservé. Aucune modification du bouclier ou assertion affaiblie. Harnais recompilés0/2s, production/resources UP-TO-DATE et JAR9EC… inchangé ; unités et suite153requis déjà verts non relancés. Reprise intégrée nécessaire pour la concurrence et les trois charges ; aucun succès global de fg04n4 annoncé.
