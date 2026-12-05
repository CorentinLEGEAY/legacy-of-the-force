# Parcours intégré sur l'aventure payée — préparation groupée

## Mini-plan et fichiers

Matrice solo de05 : nouveau lanceur `test-adventure-solo.ps1`, observateur serveur `SoloAdventureValidation`, pilote `SoloAdventureClientDriver` et oracle indépendant à préparer. Réutiliser le mécanisme QuickPlay des lanceurs solo existants et la sauvegarde arrêtée fg04o1 complète, sans réexécuter leurs anciennes fixtures de diamants/niveau. Le propriétaire conserve son nom AdventureOne et son UUID ; aucun tag joueur embarqué n'est fabriqué ou modifié avant le premier chargement.

Le lanceur copie le monde sous verrou exclusif et en conserve les hashes. Il lance deux vraies JVM successives sur le même profil/monde solo, en conservant le premier log avant la seconde ouverture. Un fichier externe de référence est une copie brute du playerdata existant, pas une source de restauration appliquée par le harnais. Les classes de test ne sont pas distribuées dans le JAR.

## Parcours prévu

Premier propriétaire réel de serveur intégré, connexion mémoire native, survie. Source niveau11/10points : apprentissage réel de Perception0 puis Saut1 dans l'arbre natif, solde9 ; niveau/XP/alignement inchangés. Extinction/rallumage de son sabre possédé, restauration des slots/composants. Saut commandé au serveur, consommation/cooldown et élévation observés ; regard vertical pour éviter une impulsion horizontale au bord du camp.

Correction du scénario après revue des prérequis : le propriétaire source est niveau11, alors que la pierre requiert35 par défaut (premier bloc léger15). L'ancienne attente de saisie réussie était impossible sans modifier sa progression ou la configuration. Aucune de ces modifications n'est autorisée par ce parcours. Viser la pierre réelle et demander sa saisie doit donc produire le refus natif level_required reçu côté client, sans dépense, modification d'inventaire, lease ou disparition de pierre. Ce cas ne certifie pas une nouvelle saisie/dépose réussie ; les preuves positives solo P1 et les tests Force conservent leurs portées distinctes, sans succès réattribué à ce parcours.

Déplacement à pied par les entrées clavier natives autour des trois machines, embarquement du speeder possédé, courte poussée/freinage via les contrôles normaux, charge dépensée et déplacement horizontal mesurés côté serveur. Pas de setter de position/vitesse ni de montage forcé par le harnais.

Deux cellules fabriquées sur la table avec les ressources existantes (deux cuivre/huit redstone), aller Ilum et retour prépayé via les terminaux déjà placés ; l'item terminal portable possédé reste nécessaire pour partir. Aucun nouvel objet ou terminal offert. Atlas6→8, deux destinations connues conservées ; scènes antérieures/minage/loot non réinitialisés.

Après sauvegarde/arrêt normal, deuxième JVM : propriétaire chargé par le vrai chargeur solo, compétence acquise/point dépensé, objets, atlas8, véhicule et pierre restaurée conservés. Le joueur hors ligne AdventureTwo n'est pas chargé ou réécrit. Les écritures natives/champs embarqués level.dat sont relus indépendamment. Les tests historiques du correctif de propriétaire solo (SOLO_OWNER_SAVE.md) gardent leur portée ; ce parcours n'est pas un nouveau kill/IO artificiel.

## Limites et prochaine action

Préparation codée : lanceur, observateur, pilote et oracle indépendant présents. Compilation ciblée compileGameTestJava réussie dans .tools/solo-adventure-prepare-03.log (2s, code principal et ressources inchangés) ; syntaxe PowerShell/Python contrôlée avant la consigne renouvelée. Aucune JVM solo lancée, aucun résultat de gameplay annoncé. Les deux JVM prévues utilisent écran3,1280×720, FR et mêmes UUID, sans don/XP/soin/téléportation du coordinateur. Le kit initial de l'ancienne préparation était déclaré ; le parcours doit observer les actions sur ses états réellement acquis sans prétendre une acquisition naturelle de tous ces matériaux.

La campagne finale05 est ouverte après le dernier développement7051c03. Premier essai fg05s1 : propriétaire réellement chargé puis observateur arrêté avant gameplay, car il exigeait l'entité du speeder avant sa publication asynchrone. PID18236 sorti0 sans forçage, sauvegardes normales ; preuve rouge et monde conservés, aucune réussite annoncée. Attendre la publication native avant initialisation, avec les délais globaux toujours actifs ; ne pas créer/repositionner le véhicule. Revue du scénario groupée à cette correction : refus de pierre au niveau11, décrit ci-dessus. Code principal/JAR inchangés par ces deux corrections du seul harnais.

Prochaine tentative après compilation ciblée du harnais : `scripts/test-adventure-solo.ps1 -Run fg05s2 -SourceRun fg04o1`. Ne pas réutiliser/effacer fg05s1. Les153JUnit/153GameTests ont été rejoués pour le changement réel de rendu7051c03 et passent ; ils n'ont pas à être rejoués pour cette correction de pilote.42pages de galerie et voyages dédiés verts non rejoués. Combat/boss solo non rejoué par ce parcours ; charge/IO/claims et critères non couverts de la mission restent ouverts. V1/P0–P7 non validés globalement.
