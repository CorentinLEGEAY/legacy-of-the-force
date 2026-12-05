# Gel du lot atelier et reprise de clôture V1

Actualisation après exécution : fg08p1 a terminé sortie0/15contrôles0, sans correction intermédiaire ;156JUnit/169GameTests, trois coupures/reprises/deux sockets et deux boots installés. P2_CLOTURE.md décrit le candidat B1D343…, les preuves et limites, P2_PHASE.md réconcilie le socle. Le plan ci-dessous est historique : ne pas le relancer pour cette actualisation documentaire. Reprendre P3–P7 depuis les preuves acquises.

## Développement figé avant vérification

Sources c2970a6 : fabrication, échange et cérémonies comparent maintenant les objets possédés natifs et en mémoire, avec le lecteur core existant. Les derniers écarts de code identifiés sont intégrés. Pas de nouveau writer, format, protocole, recette ou extension. Ces sources ne sont pas encore compilées ni validées par D361….

La revue complémentaire a confronté les acceptations des modules aux chemins réels suivants ; elle distingue présence de code et validation de phase :

| Périmètre | Chemins d'implémentation inspectés / existants | Travail de clôture |
|---|---|---|
| RPG, apprentissage et maîtrise | PlayerProgress, ProgressService/RpgPlayerSave, LearnedPowers, PowerMastery, SkillMenu/Screen ; invariants P1_PHASE. | Réutiliser les preuves de P1 et fg04n5/r2 ; pas de nouvelle implémentation déduite d'un ancien statut partiel. |
| Sabres et cristaux | SaberCatalog/Stats/Combat/Forms, atelier, CrystalExchange, KyberRitual/BondService ; données des cinq types et cristaux. | Compiler le delta, confirmer le paiement et la conservation des mêmes UUID ; couverture détaillée P2_CLOTURE. |
| Plans et speeders | BlueprintValidator, AssemblyCoordinator, VehicleState/Performance/Handling, SpeederEntity, garage/archive et journaux recharge/cargo/recyclage. | Réconcilier P3 et les résultats postérieurs, sans confondre aperçu, conduite et reprise. Les masses incluent réellement cargaison et passagers. |
| Force avancée | BlockGroupCoordinator, AdvancedPowers, MobSuspensionController, VehicleForceController et adaptateurs core. | Garder les portées des cas moteur et des sockets fg07b1 ; pas de projection95 ajoutée, explicitement future dans FORCE-08. |
| Exploration | GalacticTerminalMenu/Screen, TravelService/State, SafeArrival, six structures/dimensions, PlanetEnvironment et ressources planétaires. | Rassembler génération, voyages payés, sauvegardes et accès survie existants. La carte masque les détails inconnus, confirme séparément coût/retour et reçoit les victoires serveur. |
| Douze boss | BossKind, IlumBossEntity, cinq contrôleurs planétaires, BossArenaService/LootService et reçus. | Tracer les changements entre les combats historiques72523… et le candidat ; l'agrégat fg07a1 ne certifie pas de nouveaux habits ou paramètres. |
| Quêtes/PNJ/contenu | QuestLifecycle/State/Journal, PeopleService/RelationsState, holocrons/catalogues, récepteur cinétique/vitrine/stations et recettes. | Conserver les preuves d'événements et de paiements ; bibliothèque et dialogues comparent déjà leurs images natives et mémoire. |
| Client, design et livraison | CompositeSaberRenderer, SpeederRenderer, modèles/meshes/atlas originaux, options/profils/LOD, contrôles, HUD, guides/installateur/crédits. | Pas de nouvel asset nécessaire identifié dans cette revue. Lisibilité et géométrie ont leurs galeries ; confort des gestes, écoute et appréciation artistique restent explicitement distincts. |

Ce gel porte sur les manques de développement identifiés ; il n'est pas une déclaration de validation exhaustive de P0–P7. Les anciennes phrases «à implémenter» restent historiques lorsqu'un producteur actuel existe. Toute erreur réelle de la campagne sera corrigée après collecte. Ne pas inventer une nouvelle fonctionnalité pour prolonger le développement.

## Une collecte regroupée pour le delta

Après commit du gel : `./scripts/test-p2-closure.ps1 -Run fg08p1`.

Un build avec suites et compilation de tous les harnais, puis audit/identification du candidat, trois cas indépendants atelier avec vraie coupure/reprise à deux sockets, oracles et deux démarrages du JAR installé. Les instances vont sur l'écran3. Les mondes, erreurs et processus réels sont enregistrés ; les dépendances bloquées restent non exécutées. Corriger les erreurs collectées ensemble, puis reprendre seulement les vérifications affectées. Aucun nouveau voyage, galerie, duel, solo ou charge32 inchangé à rejouer.

Le candidat conserve0.1.0-dev pendant cette collecte. La livraison1.0, les notes finales et les clôtures P3–P7 restent à établir sur leurs preuves ; aucun succès de la commande ci-dessus n'est anticipé ici.
