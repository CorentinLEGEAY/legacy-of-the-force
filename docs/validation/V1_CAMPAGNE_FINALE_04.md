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
