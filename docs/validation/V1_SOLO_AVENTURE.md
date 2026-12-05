# Parcours intégré sur l'aventure payée — préparation groupée

## Mini-plan et fichiers

Matrice solo de05 : nouveau lanceur `test-adventure-solo.ps1`, observateur serveur `SoloAdventureValidation`, pilote `SoloAdventureClientDriver` et oracle indépendant à préparer. Réutiliser le mécanisme QuickPlay des lanceurs solo existants et la sauvegarde arrêtée fg04o1 complète, sans réexécuter leurs anciennes fixtures de diamants/niveau. Le propriétaire conserve son nom AdventureOne et son UUID ; aucun tag joueur embarqué n'est fabriqué ou modifié avant le premier chargement.

Le lanceur copie le monde sous verrou exclusif et en conserve les hashes. Il lance deux vraies JVM successives sur le même profil/monde solo, en conservant le premier log avant la seconde ouverture. Un fichier externe de référence est une copie brute du playerdata existant, pas une source de restauration appliquée par le harnais. Les classes de test ne sont pas distribuées dans le JAR.

## Parcours prévu

Premier propriétaire réel de serveur intégré, connexion mémoire native, survie. Source niveau11/10points : apprentissage réel de Perception0 puis Saut1 dans l'arbre natif, solde9 ; niveau/XP/alignement inchangés. Extinction/rallumage de son sabre possédé, restauration des slots/composants. Saut commandé au serveur, consommation/cooldown et élévation observés ; regard vertical pour éviter une impulsion horizontale au bord du camp.

Saisie d'une pierre existante, déplacement par le regard, annulation et restauration sans bloc nouveau. Déplacement à pied par les entrées clavier natives autour des trois machines, embarquement du speeder possédé, courte poussée/freinage via les contrôles normaux, charge dépensée et déplacement horizontal mesurés côté serveur. Pas de setter de position/vitesse ni de montage forcé par le harnais.

Deux cellules fabriquées sur la table avec les ressources existantes (deux cuivre/huit redstone), aller Ilum et retour prépayé via les terminaux déjà placés ; l'item terminal portable possédé reste nécessaire pour partir. Aucun nouvel objet ou terminal offert. Atlas6→8, deux destinations connues conservées ; scènes antérieures/minage/loot non réinitialisés.

Après sauvegarde/arrêt normal, deuxième JVM : propriétaire chargé par le vrai chargeur solo, compétence acquise/point dépensé, objets, atlas8, véhicule et pierre restaurée conservés. Le joueur hors ligne AdventureTwo n'est pas chargé ou réécrit. Les écritures natives/champs embarqués level.dat sont relus indépendamment. Les tests historiques du correctif de propriétaire solo (SOLO_OWNER_SAVE.md) gardent leur portée ; ce parcours n'est pas un nouveau kill/IO artificiel.

## Limites et prochaine action

Préparation codée : lanceur, observateur, pilote et oracle indépendant présents. Compilation ciblée compileGameTestJava réussie dans .tools/solo-adventure-prepare-03.log (2s, code principal et ressources inchangés) ; syntaxe PowerShell/Python contrôlée avant la consigne renouvelée. Aucune JVM solo lancée, aucun résultat de gameplay annoncé. Les deux JVM prévues utilisent écran3,1280×720, FR et mêmes UUID, sans don/XP/soin/téléportation du coordinateur. Le kit initial de l'ancienne préparation était déclaré ; le parcours doit observer les actions sur ses états réellement acquis sans prétendre une acquisition naturelle de tous ces matériaux.

Consigne renouvelée du concepteur : finir les développements avant de lancer les tests, puis collecter les défauts et les corriger ensemble. Ce parcours est donc réservé à la campagne finale groupée, sans lancement intermédiaire. Commande préparée pour cette campagne : `scripts/test-adventure-solo.ps1 -Run fg04s1 -SourceRun fg04o1`. Les premières suites153JUnit/153GameTests,42pages de galerie et voyages dédiés verts ne sont pas à rejouer pour cette seule intégration. Combat/boss solo non rejoué par ce parcours ; charge/IO/claims et critères non couverts de la mission restent ouverts. V1/P0–P7 non validés globalement.
