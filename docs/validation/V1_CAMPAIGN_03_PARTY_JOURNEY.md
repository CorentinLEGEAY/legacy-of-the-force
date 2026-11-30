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
