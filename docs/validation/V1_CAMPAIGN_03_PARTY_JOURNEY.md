# Campagne3 — progression guidée à deux joueurs

V1 EN COURS ; ce rapport ne valide pas toutes les phases P0–P7.

## v1j1 : mine, rituel et retour

`./scripts/test-adventure-preparation.ps1 -Run v1j1 -Mode Journey -PreparationRun v1ap1` et `check-adventure-journey.py v1j1 --preparation v1ap1` : sorties0. Préparation v1ap1 arrêtée/copiée sans modification ; aucune ressource mod, niveau ou cristal accordé par ce scénario. Navigation guidée par propositions de chemins read-only ; déplacements, extraction, ramassage, pose, fabrication, boutons d’atelier, activation et voyage utilisent le gameplay natif.

L’ancien pilote allumait immédiatement le dormant après insertion. Adaptation LIGHT-06 : bouton Liaison réel pressé deux fois ; premier rituel payé, replay refusé COOLDOWN. Observations serveur avant/après, aucune invocation directe du service rituel. La sauvegarde joueur est relue immédiatement après rituel, avant la persistance finale du harnais, et doit déjà correspondre à l’inventaire réel.

-3JVM distinctes PID17412/23152/20888, deux sockets non-OP, écrans3 confirmés, sorties0 non forcées et dimensions sauvegardées.
- Vraie mine générée, source73/59/106 et entrée68/71/99 ; deux marcheurs suivis par positions natives espacées20ticks, sans téléportation de navigation.
- Une seule ItemEntity de cristal, UUID/composants drop/pickup identiques. Insertion du dormant inactif, rituel : exactement4améthystes et2lapis débités des matériaux vanilla de préparation.
- Même cristal : identité, origine, couleur et statistiques immuables exactes ; seul bondLevel0→1 et pratique initiale version1/timestamps/ensembles vides ajoutés. Même enveloppe de sabre hors ce cristal ; allumage ensuite accepté.
- Journaux/profils/recettes/retours/terminaux et toutes les régions entités recoupés par l’oracle ; deux véhicules initiaux identiques, inventaires conservés hors coûts réels ; aucun XP/niveau/alignement donné.

Preuves monde `run-adventure-v1j1/world/validation`, profils/captures `run-adventure-client-{one,two}-v1j1`, logs `.tools/campaign-v1-journey1.log` et `.tools/adventure-journey-v1j1-*`. Session47369 terminée. Les vérifications de schémas/rituel concernent le code courant ; les anciens rapports restent historiques.

Portée : préparation→voyage→mine→cristal→liaison→retour, pas de boss dans ce run, P4-05 incomplet. Prochaine campagne Journey avec -Duel, de nouveau depuis v1ap1, pour vrai boss/éligibilité/loot puis peinture de véhicule payée au retour. Vérifier également projection du sabre actif vers le pair ; aucun grant de combat autorisé.

## v1jd1 : boucle P4-05 guidée complète

`./scripts/test-adventure-preparation.ps1 -Run v1jd1 -Mode Journey -PreparationRun v1ap1 -Duel`, puis `check-adventure-complete.py v1jd1 --preparation v1ap1` : sorties0 après actualisation des deux attentes historiques ci-dessous. Trois JVM21660/14064/4284, deux sockets non-OP sur écran3, sorties0 non forcées et sauvegarde des dimensions. La partie reprend des matériaux/fabrications de préparation, aucun grant d’équipement mod, soin, dégâts ou téléportation de navigation dans le combat.

- Mine réelle, cristal unique, rituel payé/replay refusé et conservation native comme v1j1. Le second client lit l’équipement du premier joueur distant : UUID du sabre, pièces, cristal éveillé et lame active exactement recoupés au profil serveur. Le contrôle utilise la projection réseau, pas l’inventaire du propriétaire.
- Sanctuaire Sith généré à-665/66/602 atteint à pied. Phases1/2/3 observées sur le boss natif,297PV pour deux participants.53coups acceptés provenant des deux joueurs, dégâts positifs réels ; attaques DASH/PULL/SLASH/SHARDS/NOVA observées. Les cibles ne sont ni stationnaires imposées ni soignées par le harnais ;2consommations de nourriture vanilla enregistrées. Les trois captures de phase de chaque client sont relues et la capture phase2 du premier a été examinée (boss, sabre bleu et décor de glace visibles).
- Deux récompenses éligibles de800XP/+25, progression niveau11/85XP et reçus/checkpoints uniques relus dans fichiers natifs ; cooldowns conservés. Butin collecté par clic vanilla, autel vide/stamp de victoire après collecte, journal DONE du bon collecteur.
- Retours payés/prépayés cohérents, coordonnées/terminaux et sauvegardes conservés. Deux teintures rouges réellement fabriquées puis consommées pour deux peintures de véhicules ; même UUID/propriétaire/plan/modules/charge/pose/intégrité, seule couleur primaire et reçu lastMaintenance changé.

Ancien oracle incomplet : le lot Ilum comprend aussi alliage3, coordonnées Tatooine1 et holocron_precision1, en plus de relic1/cells4. Le cristal éventuel25% est déterminé par UUID.hashCode/floorMod ; s’il est tiré, son UUID name-based, état dormant, origine et bornes sont vérifiés. Ce run n’a pas tiré ce cristal supplémentaire, cette branche n’est donc pas une preuve de tirage réel. Oracle1 a détecté l’holocron omis de mon audit initial ; attente corrigée par lecture du bloc final BossAltarEntity.publish. Oracle2 a détecté lastMaintenance du véhicule, ajouté au contrôle avec égalité exacte du reçu joueur/WAL. Aucun champ arbitraire ignoré, aucun changement de gameplay pour satisfaire ces attentes.

P4-05 est **validé dans la portée dedicated_two_clients_guided_route** de ce run. Cela ne ferme pas la phaseP4 entière ni les exigences solo, douze boss, crash/IO et équilibre global. La partie utilise les classes de développement/harness ; elle précède la correction d’éligibilité suivante (binaire de référence84E9...), dont le chemin reward=true reste inchangé.

## Régression publication d’une victoire non éligible

Lecture du dernier bloc publish : holocron et butin sacré pouvaient être créés hors if(reward). Si aucun participant n’est éligible, la collecte est refusée par le service et un autel non vide empêche une nouvelle rencontre. Ajouter BossAltarRewardGameTests : douze blocs d’autel réellement enregistrés, publication non éligible vide/stamp de victoire, réutilisation, relecture des régions et publication éligible toujours possible. C’est un test de publication, pas douze combats.

- Rouge avant correction :144 tests exécutés,1 échec requis sur GUARDIAN. Log `.tools/campaign-v1-altar-red.log`, monde répertoire6 conservé ; sortie Gradle1.
- Correction serveur : publish(false) initialise neuf slots vides, conserve le stamp, marque la sauvegarde et retourne avant tout producteur. Aucun effacement de journal, de sauvegarde ou d’ancien monde ; aucun changement au chemin éligible.
- Vert après correction : `./scripts/gradle.ps1 build runGameTestServer '-PlotfGameTestDirectory=.tools/campaign-v1-gametest-7' --console=plain` réussit. **144/144 requis**, y compris les douze autels, et **138JUnit sans échec/erreur/skip**. Log `.tools/campaign-v1-altar-green.log` ; répertoire7 neuf conservé.

## JAR actuel et reprise

SHA256 `12BD55D77D3ED5B25E052576E26F8955B0859553C5C613F2C6EE4C38F8B5C8FC`. Audit statique708JSON/6dimensions/25mixins communs+2client/29sons/0classe de harnais distribué réussi. Nouveau serveur installé `test-packaged-server.ps1 -Run v1c4` puis `check-packaged-server.py v1c4` réussis : deux JVM18868/16204, sorties0 sans forçage, Ilum/récupération RPG/sauvegarde, régions eau/pierre/coffre/hopper cohérentes après redémarrage. Cette preuve smoke ne remplace pas le parcours complet sur le binaire précédent.

Sessions47369/v1j1,10172/v1jd1,28083/rouge,12057/vert et51945/JAR sont terminales. Prochaine tâche : rendre le harnais de combats dédié réellement compatible avec chaque dimension/structure/signature/récompense des12bosses, puis lancer sa matrice. Le générateur dédié est absent des144standards sans sa propriété d’activation ; ne pas assimiler les12autels de publication à12combats validés. Solo, garage3D/nommage/finissions, pannes de mort/Ender/IO et charge restent leurs gates distinctes. V1 EN COURS.
