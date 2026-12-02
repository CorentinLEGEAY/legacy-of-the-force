# Confirmation native des apprentissages, maîtrises et pratiques kyber

## Actualisation — preuves obtenues et limites

Collecte04/JAR9EC0DA89… : compilé ; les trois cas natifs de sauvegarde RPG passent (relecture, suppression des tags malgré génération valide, dérive mémoire sans rollback). fg04n5 vérifie apprentissage/coûts/maîtrise et conservation des objets à deux sockets ; cinq connaissances coûtent quatre points par défaut, Perception étant gratuite. Le nouveau contrôle KyberBondService ne reçoit pas pour autant une certification complète du lien sur deux clients, ni des IO/crash/death/restart ; ces gates restent ouvertes. Les mentions non compilé/non exécuté plus bas sont historiques. Voir V1_CAMPAGNE_FINALE_04.md et sa preuve associée.

## Écart de contrat confirmé dans les sources

CORE-06/07, RPG-04 et LIGHT-06/08 imposent conservation et confirmation serveur. VerifiedPlayerSaveBarrier écrit par le chemin vanilla, force le fichier et vérifie une génération monotone ; son contrat indique explicitement que les appelants doivent comparer leurs champs. ProgressService.learnPower/creditPowerUse et KyberBondService.record confirmaient auparavant directement après cette barrière, sans cette comparaison. Aucun échec réel de sauvegarde de ces parcours n'est prétendu reproduit par cette seule revue.

## Développement groupé, vérifications différées

Mini-plan/réalisation : RpgPlayerSave, ProgressService, KyberBondService ; cas natifs préparés dans RpgPlayerSaveGameTests ; journal et suivi. RpgPlayerSave capture les trois attachments RPG avant l'écriture : player_progress (dont les points), learned_powers, power_mastery (dont compteurs et garde anti-répétition). Après une seule écriture par la barrière existante, chacun doit être présent et exact sur disque et en mémoire. Inventaire personnel/Ender/état de menu sauvegardé sont également comparés via NativeOwnedItems, sans restauration d'une ancienne image.

KyberBondService vérifie de même tous les objets possédés sérialisés après la modification du lien, sur disque et en mémoire. Le composant du même cristal et du sabre fait partie de cette image. Les messages de pratique, retour de succès et projections d'apprentissage arrivent seulement après correspondance ; si elle échoue, les chemins existants signalent pending, conservent l'état vivant et déconnectent. Aucun remboursement de points, réinjection d'inventaire ou nouveau writer/journal/reçu.

Ce contrôle porte sur ces champs, pas sur tous les champs vanilla du joueur. Les inconnus des formats RPG sont conservés par leurs sérialiseurs existants. Aucun schéma/protocole, seuil, condition d'apprentissage ou formule de lien changé ; protocole6 maintenu. Nombre d'écritures natives inchangé ; les captures et comparaisons supplémentaires doivent entrer dans le futur profilage de charge.

Trois GameTests **préparés, non compilés/non exécutés** :

1. Une fixture déclarée débite un point, apprend le bouclier et crédite une pratique, puis recharge indépendamment les trois tags du vrai fichier joueur. Ce n'est pas un parcours d'apprentissage acquis ni une socket.
2. À SaveToFile, suppression ciblée de chacun des trois tags sur le fichier propre à la fixture, sans toucher la génération native. La confirmation doit échouer malgré la vraie génération écrite ; les connaissances/points vivants doivent rester conservés. Une erreur de l'injecteur doit faire échouer le cas explicitement. Les fichiers d'essai ne sont pas effacés.
3. Mutation d'un point vivant dans SaveToFile, après écriture du fichier : refus de confirmation, images disque/mémoire divergentes préservées, aucun rollback automatique.

Les API de SaveToFile, PlayerDataStorage.save, snapshots et checkpoints ont été lues dans les sources épinglées21.1.265 ou le dépôt. Aucun test, build, serveur ou client lancé pour ce développement.153JUnit/147GameTests acquis sur a4c455f et JAR6A1B89E6… restent antérieurs, comme aux corrections garage/bouclier.

## Cas à intégrer à la campagne finale

Solo et deux clients écran3 : apprentissage réel avec prérequis, un seul débit, maîtrise après effet payé, lien sur même UUID ; reconnexion et nouvelle JVM, pas de réapprentissage gratuit ni répétition de contexte. Vérifier messages uniquement après succès. Refus réels d'écriture Windows, données modifiées mais génération conservée, changement d'inventaire et mémoire pendant le save : pas de succès, pas de rollback, reprise native sans duplication/perte. Exercices main principale/secondaire pour le lien et inventaire/Ender/menu non vides. Les GameTests ci-dessus ne couvrent pas encore ces sockets/lifecycle/IO ni le chemin réel KyberBondService.

V1 et phases P0–P7 restent non validées globalement. Suite : préparer les scénarios regroupés encore manquants du delta avant leur lancement, sans rouvrir des fonctionnalités facultatives ou répéter les campagnes inchangées.
