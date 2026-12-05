# Matrice de clôture P0–P7

## Règles de lecture

Objectif inchangé : l'intégralité de CODEX_MISSION_AUTONOME.md, décisions00, architecture01 et SPEC. Une fonctionnalité implémentée n'est pas une phase validée. Les rapports historiques gardent leurs versions/fixtures ; un test unitaire, une image ou une compilation ne remplace pas un parcours réseau. Les statuts «à réconcilier» demandent d'abord la lecture des preuves existantes, pas une nouvelle campagne automatique.

Candidat jouable actuel : source Java/ressources9b7bcf7, JAR D3615104C0EFA39525EABF8669FB4B444F881334DF5748C36611D558157F8581, version0.1.0-dev/protocole6.156JUnit/168GameTests et parcours natifs de campagne06 disponibles. L'audit statique initial avait été omis et faussement enregistré vert ; il a été réellement exécuté ensuite dans fg07t1, avec son chemin explicite/code OS0. Le manifeste fg07b1 original n'est pas corrigé rétroactivement. Outillage versionné c4d384e : aucun changement de src/main ou gradle.properties.

## P0 — socle technique consolidé

| Ticket | Exigence / preuve inspectée | État |
|---|---|---|
| P0-01 | Minecraft1.21.1/NeoForge21.1.265/Java21, build53s/JAR ; fg07b1-p deux serveurs installés normaux et oracles ; sources versions dans gradle.properties/build.gradle/INSTALLATION. | Socle vérifié ; version finale1.0 relève de P7. |
| P0-02 | Packages internes/contrats core, protocole6 utilisé par les sockets fg07b1-g/r/l ; historique de rejets P0_NETWORK/P1_PHASE ;25mixins communs/2client et zéro harnais dans le JAR installé. | Socle vérifié ; les endpoints avancés gardent leurs propres preuves. |
| P0-03 |156JUnit/41suites sans échec,168GameTests requis, deux boots installés ; correctif du lanceur vérifié par vrais codes0/7/9/argparse2 et audit715JSON. | Vérifié dans ces portées ; ne pas réutiliser l'ancien faux exit0 d'audit. |

## P1 — validation de socle déjà établie

La phase est formellement réconciliée dans [P1_PHASE.md](validation/P1_PHASE.md). Les nouveaux réglages de distance sont un ajout postérieur, distingué dans la campagne06.

| Ticket | Preuves à conserver |
|---|---|
| P1-01 | P1-01_NATIVE, P1_RPG_REPRISE, SOLO_OWNER_SAVE : progression/HUD/config, vraie mort/respawn, nouvelle JVM/solo, formats opaques. |
| P1-02 | P1-02-03_NATIVE, mr3→mrr2/ms4 : attribution réelle, anti-ferme, absence de double gain et limites1–100. |
| P1-03 | mêmes rapports et P4-03_NETWORK/P4-05 : dixièmes,±0,1mobs/±25boss, bornes et éligibilité. |
| P1-04 | fb2/bk1→br1 et P1-04_* : vrai bloc, refus/permissions, deux sockets, restitution, coupure/reprise/inter-chunks/solo. |
| P1-05 | mi2/mic1→mir1/miu1 et P1-05_* : impulsions/résistance/coûts/contention, deux sockets et interruptions/rechargement. |

## P2–P4 — clôtures de phase à réconcilier

Lot P2 en source : confirmation native/mémoire de l'inventaire des rituels, régression de checkpoint valide avec inventaire altéré, trois parcours de coupure/reprise atelier préparés. Voir [P2_CLOTURE.md](validation/P2_CLOTURE.md). Non compilé/non exécuté ; D361… ne contient pas ce correctif. Sur instruction renouvelée du concepteur, finir les développements avant de lancer les vérifications regroupées. Aucun nouveau test pour cette reprise.

Les en-têtes de plusieurs rapports P2 restent PARTIEL/EN COURS et précèdent de nombreux correctifs/transferts natifs. Ne pas les remplacer silencieusement par une validation, ni prendre une ancienne ligne d'échec pour un défaut encore actuel. La prochaine tâche de clôture est P2-01, en recoupant ses rapports ultérieurs et l'implémentation actuelle, puis P2-02 à04. Pas de nouveau test sans manque confirmé.

| Ticket | Preuves déjà localisées | État de clôture |
|---|---|---|
| P2-01 | P2-01_NATIVE, TRANSFERS, CHECKPOINTS, WINDOWS_IO, PERSONAL_MENU, STORAGE*, campagnes Ender/mort ; atelier payé d'ap4 et conservation fg04r2/fg05s6. | À réconcilier : fabrication/transferts et anciennes limitations. |
| P2-02 | P2-02, KYBER/stockage rares, extraction/insertion ad4, conservation/arènes et solo acquis. | À réconcilier : échange/identités/activation selon acceptation du ticket. |
| P2-03 | P2-03, P4-03_NETWORK/SOLO et douze combats réconciliés fg07a1. | À réconcilier : combat/parade/XP ; garder les préparations des duels explicites. |
| P2-04 | P2-04 et ses compléments ultérieurs, tests des bornes/lien et rituel réel. | À réconcilier : premier bonus observé distinct du modèle0–4. |
| P3-01 | P3-01, garage v1gg3/4, archive fg04n5→r2. | À réconcilier : grilles/plans et refus sans consommation. |
| P3-02 | P3-02_ASSEMBLY/CRASH/ENTITY/GARAGE/RECHARGE*, pilotage solo fg05s6. | À réconcilier : construction, conduite, énergie et reprise. |
| P3-03 | P3-03_NATIVE/PAINT/SEAT/RECYCLE, deux véhicules payés/peints conservés et fg05s6. | À réconcilier : stats/peintures/dégâts/réparation/persistance. |
| P3-04 | P3-04 et adaptateur Force/VehicleForceController ; cas natifs associés. | À réconcilier : preuves de stabilisation/freinage réseau et permissions. |
| P4-01 | P4-01 et dimensions/structures/ressources chargées, Ilum des aventures et du serveur installé. | Preuves localisées, clôture de phase à formaliser. |
| P4-02 | P4-02_NETWORK/CRASH/DISCONNECT, fg04v1 douze trajets payés, atlas fg04r2/o1 et solo fg05s6. | Preuves localisées, coûts/arrivées/reprise à réunir. |
| P4-03 | P4-03_NETWORK/SOLO/ARENA_CRASH/FLUIDS/HEALTH/LOOT/LIFECYCLE ; paire Ilum et agrégat fg07a1. | Preuves localisées, arènes/protections/récompenses à réunir. |
| P4-04 | P4-04 et qn4/qs*/ql1/qc2 : holocrons personnels, solo/réseau, cycle de vie, reload catalogue. | Preuves localisées, clôture à formaliser. |
| P4-05 | Rapport P4-05 explicitement VALIDÉ : ap4→ad4→ar1, crafts payés, extraction/sertissage, duel/retour/personnalisation/reprise. | Boucle guidée validée dans ce périmètre ; pas une aventure sans préparation. |

## P5 — approfondissements à clôturer par système

| Exigence | Preuves disponibles | Limite de clôture |
|---|---|---|
| Force : masses/paliers/groupes/pouvoirs |14cas moteur dans168GT ; fg07b1-g→r : rotation/distance/dépôt/vol/impact/deux sockets/vraie coupure32 ; bouclier fg04n5 et apprentissage/maîtrise. | Ne pas certifier chaque pouvoir ou interruption par la seule preuve des groupes. |
| Sabres : pièces/types/combat/rituels | Catalogues/GameTests, ateliers natifs/galeries des cinq types, P2-04/rituels et combats réels. | Réconcilier les acceptations avancées et les variantes effectivement observées. |
| Speeders : classes/sièges/3D/palettes/dégâts/plans | P3_* dédiés, v1gg3/4, archive privée/plafond fg04n5/r2, solo et corps de rendu. | Consolider leurs portées ; un aperçu ne prouve ni conduite ni inventaire. |
| Boss : résistances/décor/télégraphes/loot | Réseau Ilum/solo et douze combats à deux sockets relus par fg07a1, tests serveur. | Combats historiques liés à72523… ; paramètres/ressources ultérieurs à tracer explicitement. |

## P6 — trois preuves distinctes réunies

Agrégation fg07a1 exit0 : six cas complets/deux boss chacun,72PNG, deux contributeurs/boss, butin exact et zéro victoire en attente. L'agrégateur relit les régions/fichiers clients/joueurs et garde les essais rouges initiaux ; les anciens complete=false ne sont pas réécrits. Données et limites : [V1_BOSS_SIX_PLANETES.md](validation/V1_BOSS_SIX_PLANETES.md).

| Planète | Combat natif relu | Voyage payé et contenu |
|---|---|---|
| Ilum | fv1pn101, gardien/seigneur du givre | P4 et fg04v1 ; cristal bleu/composant/structures. |
| Tatooine | fv1pn302, chevalier/exilé | fg04v1 et continuation fg04c1 ; cristal jaune/composant/structures. |
| Endor | fv1pn303, gardienne/assassin | fg04v1 ; cristal vert/composant/structures. |
| Mustafar | fv1pn304, protecteur/seigneur des flammes | fg04v1 ; cristal orange/composant/structures. |
| Dagobah | fv1pn305, ermite/maître des illusions | fg04v1 ; cristal cyan/composant/structures. |
| Jedha | fv1pn306, gardien/seigneur des reliques | fg04v1 ; cristal violet/composant/structures. |

Les voyages ont leurs propres attributions de cartes/fournitures déclarées ; les combats fournissent initialement niveau15/équipement et positions d'arènes. Les quêtes/holocrons locaux ont leurs catalogues/tests/journaux. La relecture de douze combats ne valide pas un nouveau voyage, une aventure survie continue ou les nouveaux habits/sons. La correspondance des versions avec le candidat final reste à formaliser avant validation globale P6.

## P7 et livrables restants

| Exigence / livrable | État réel |
|---|---|
| Charge/profiling32 | fg07b1-l vérifié :1200ticks/~20ticks/s, p95pré-post1,7525ms,29–30FPS limités30, restitution32. Réserve10000 de fixture ; pas un équilibre par défaut. |
| Protections/crash/anti-exploit | Rapports core/transactions/rare/boss/voyage/groupes disponibles. Consolider par invariant ; ne pas inventer une compatibilité avec tous les mods de claims. |
| Réglages/accessibilité/FR-EN/modèles/sons | Galeries natives/ateliers/petites fenêtres et ressources originales disponibles ;715JSON/29sons/8meshes vérifiés statiquement. Gestes physiques des nouveaux contrôles, écoute et appréciation finale à distinguer des logs/images. |
| Équilibrage1–100 | Formules/configs/tests disponibles ; charge avec10000 ne le prouve pas. Rassembler les hypothèses/defaults et limites d'équilibrage documentées. |
| Guide/installateur/crédits/changelog | Présents, à synchroniser avec la version finale après clôture. |
| JAR final | Candidat0.1.0-dev installable vérifié ; résolution versionnée et staging testés sur fixtures0.1.0-dev/1.0.0. La version officielle n'a pas encore été augmentée. |
| Release notes/rapport final/matrice complète | Matrice en cours ; aucun statut V1.0 VALIDÉE ni release publique autorisé par ce seul inventaire. |

Les vérifications impossibles à automatiser doivent être nommées dans le rapport final. Les points simplement non exécutés restent des tâches, pas des impossibilités prétendues. Aucun nouveau blocage humain établi.
