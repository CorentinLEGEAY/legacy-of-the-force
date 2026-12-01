# Campagne finale V1 — ouverte, non validée

## Base de développement figée

Sources de production : commit2721d81091ed41aa530fa7578936dee2c4f3d0fb. Tous les écarts d’implémentation confirmés dans l’audit ont leur lot de code. Ce gel ouvre une campagne regroupée ; il ne certifie ni complétude, ni jouabilité, ni phase P0–P7. Les erreurs ou manques révélés par la campagne seront corrigés sans réduire le périmètre initial. Les preuves anciennes portant sur4D0F... ne valent pas preuves du nouveau binaire.

## Inventaire de périmètre à vérifier

| Phase | Chemins de production identifiés | Gate de cette campagne |
|---|---|---|
| P0 | LegacyOfTheForce, ModNetwork4, core.operation, configs, Gradle/NeoForge21.1.265/Java21. | Build et suites complets, audit JAR, démarrage du JAR installé puis nouvelle JVM, pas de harnais distribué ni classe client chargée sur dédié. |
| P1 | PlayerProgress/ProgressionRules/CombatRewards/RewardLifecycle, BlockMoveCoordinator, MobForceController. | Niveaux1–100, attribution/anti-fermes,−0,1/+0,1, bornes, déplacement réel sans duplication, permissions et lifecycle. |
| P2 | SaberWorkshopActions/transactions, SaberData/KyberData, SaberCombat, KyberBondService, transferts rares et stockage. | Fabrication/échanges/combat/lien, identité et sauvegarde ; stocks natifs, pas de dupe/perte ni validation client. |
| P3 | BlueprintValidator, SpeederClass/VehicleState/SpeederEntity, garage/assemblage/entretien, adaptateur Force. | Plans valides/refus sans paiement, conduite/collisions, HP/énergie/sièges, propriétés, recharge/réparation/recyclage et reprises. |
| P4 | Ilum, TravelService/SafeArrival, BossArenaService, QuestLifecycle. | Boucle Overworld→Ilum→cristal→deux boss→retour→personnalisation avec deux vraies connexions et solo. |
| P5 | BlockGroupCoordinator/AdvancedPowers/MobSuspensionController,17définitions de pouvoirs,5types de sabres, rituels/formes, modules et peintures. | Groupes3/8/16/32, masses/portées/coûts, éclairs55/chaînes80 et alignement, contrôles bornés, types/duel/finitions et plans/stockage/plusieurs sièges. |
| P6 | Six dimensions/structures/ressources, PlanetId/BossKind et cinq contrôleurs planétaires, quêtes/PNJ. | Six voyages/générations, six cristaux et composants, douze combats distincts à trois phases avec signatures, progression optionnelle et retours/sauvegardes. |
| P7 | Options graphiques, modèles/textures/sons originaux, HUD/menus FR/EN, analyseur/chargeur/récepteur/vitrine, guides et packaging. | Charge/profiling/protections, accès/clavier/petites fenêtres, visuel/audio observés, campagne native/graphique et documentation de livraison précise. |

## Ordre regroupé

1. Compilation de toutes les sources, JUnit et compilation de tous les harnais natifs via build. Collecter les erreurs ; débloquer la compilation si nécessaire avant le runtime.
2. Compléter les tests ciblés manquants dans la même campagne (nouvelles projections, diagnostics et vitrine), puis suite GameTest complète. Collecter les échecs avant de corriger les cas indépendants ensemble ; relancer uniquement les contrôles justifiés par ces corrections.
3. Auditer le JAR, son hash et son absence de classes de tests ; l’installer et vérifier démarrage/sauvegarde/arrêt/redémarrage dans des JVM dédiées.
4. Parcours intégrés solo et dédié à deux clients, tous les lancements graphiques sur écran3. Inclure les nouvelles pages/projections, les cinq familles de Force, ateliers/commerce/stockages rares/vitrine, véhicule, six expéditions/douze boss et RPG ; lire les fichiers natifs et les images, sans transformer un message ou un harnais en preuve de gameplay naturel.
5. Sécurité/reprises/charge : limites de requêtes/valeurs et permissions, mauvaise identité, joueurs exclus, morts avec/sans conservation, logout/dimension/chunks/restart, coupures/IO aux frontières critiques affectées, aucun paiement/stock/loot réinjecté. Réutiliser les harnais existants dans un lot cohérent ; ne pas repartir automatiquement dans des matrices isolées infinies.
6. Corrections groupées, vérifications appropriées des changements, bilan par phase avec preuves réelles, limites humaines explicites, nouveau JAR identifié. Aucune annonce1.0 tant qu’une gate requise n’est pas démontrée.

## Nouveaux systèmes explicitement inclus

Les lots35a5ab6/eaf6645/305c7b3/97b3566/2721d81 n’ont pas encore été compilés ni testés à l’ouverture : lames arrondies/transitions, diagnostics et précontrôle d’ateliers, carte et profil, HUD Force/combat/boss et vitrine. Leurs procédures détaillées sont conservées dans03. La vitrine ajoute un vrai endpoint natif et un nouveau format conservateur : stockage, identité, privacité des26slots non exposés, panne/reload et protection globale sont des gates, pas une simple vérification du modèle.

## Observations humaines

Appréciation des matières/modèles, écoute/mixage, lisibilité/narration/clavier, sensation de conduite/contre-jeu et équilibre de progression ne sont pas prouvés par le build ou un oracle NBT. Captures/mesures et observation réelle restent nécessaires ; noter explicitement les parties impossibles à automatiser et ne pas les déclarer réussies sans observation.

## Résultats

Campagne ouverte ; aucun résultat nouveau à cette étape. Les logs, identifiants de runs, hashes, commandes/sorties et limites seront ajoutés à mesure de leur exécution réelle. Le goal complet demeure actif.


## Résultats regroupés obtenus — première passe

- Premier build : deux erreurs de compilation dans ForceKeys (état de sélection non statique lu par le HUD) et GalacticTerminalScreen (surcharge d’infobulle). Corrections regroupées : état client partagé de sélection et API exacte des lignes formatées lue dans les sources épinglées.
- Build suivant : succès en28secondes, compilation main/gameTest/test et147JUnit en38fichiers de suite, zéro échec/erreur/skip.9nouveaux tests couvrent codecs/projections bornées, fenêtres de parade/recharge et diagnostics spatiaux. Les8avertissements de compilation concernent des usages dépréciés du harnais existant, pas des erreurs de production.
- Suite GameTest complète :147requis réussis, arrêt/sauvegarde normaux ;3cas nouveaux pour la vitrine, avec menu réel/journal/reçus/playerdata/région/reload, slots publics/privés,4variantes de données opaques et protection. Acteurs de fixture avec connexion embarquée : cela ne certifie pas deux sockets, un rendu réel ou un parcours naturel de survie.
- Audit statique :714JSON, six ressources de dimension,29événements sonores originaux,25mixins communs et2client, zéro classe de harnais distribuée. L’audit exige désormais aussi les ressources de la vitrine. Aucun résultat de performance/rendu/audio n’en est déduit.
- JAR installé : test-packaged-server.ps1 -Run fv101, deux JVM natives15364/15440, deux sorties0 sans kill forcé, sauvegarde puis relecture du même monde. Oracle check-packaged-server.py fv101 réussi : métadonnées/mixins/JAR/reprise native de flux d’eau/containers et Ilum chargé. Ce smoke ne valide aucun combat ni GUI.

JAR SHA256 : `2ABB99F87EF424ECA6C432B0B0DCE174A8DC9CD83FFC46B2F636D47E0BB7D28F`.

Logs conservés sous `.tools/campaign-final-v1-2721d81-01/` : build.log (échec initial), build-after-compile-fixes.log, unit-summary.json, gametest.log, artifact-audit.json, packaged-server.log, packaged-oracle.json. Les logs des deux boots et le manifeste de processus sont `.tools/packaged-fv101-*`. Le monde installé `jar-smoke-fv101` et le monde GameTest sont préservés.

Les erreurs IO visibles du GameTest correspondent aux injections de panne prévues (notamment IOException « TEST: interruption after saving two different chunks » et vrais handles Windows empêchant les remplacements playerdata) ; les cas et reprises se terminent verts. Le premier message de propriétés absentes vient du répertoire GameTest neuf avec valeurs par défaut ; aucune erreur de chargement des nouvelles ressources n’est annoncée ici. Ces messages ne sont pas effacés des preuves.

Suite actuellement lancée : test-bosses.ps1 -Run fv1bm1 -AllKinds -BattlesOnly, log boss-matrix.log. Résultat complet et oracle non encore prononcés à cette écriture. Ensuite parcours intégrés à deux clients/solo, UI et graphisme des lots récents, pannes/protections/charge ; goal et gates complets restent actifs.


## Reprise après intégration du dernier lot9730e82

Les trois derniers lots de développement (matériaux/cristaux/lecture) sont intégrés et gelés. Campagne globale regroupée reprise sous .tools/campaign-final-v1-9730e82-01/, sans nouvelle validation anticipée ni réouverture de fonctionnalités optionnelles. Les anciennes affirmations de binaire2ABB ne couvrent pas ce lot. Les résultats sont à ajouter après observation réelle.


## Résultats du lot9730e82

Build22s,147JUnit et147GameTests verts ; JAR installé fv102 en deux JVM sorties0 et parcours fv1ui2 avec deux vrais clients/oracle indépendant vert. Rapport V1_CAMPAGNE_FINALE_02.md : stocks, lectures, PNG, scopes et limites. Correction du libellé de voyage après observation et faux refus CRLF de l’auditeur. JAR courant72523F52DF01DAB913556A830BCC244462C665C8938BF06B6E6B1D97D8E4541E ; seuls les deux fichiers de langue diffèrent du11BE... exercé en runtime, preuve zip conservée. Six expéditions/douze combats à deux sockets, solo, nouveaux assets observés et sécurité/charge restent à poursuivre dans cette campagne, pas de validation globale des phases.
