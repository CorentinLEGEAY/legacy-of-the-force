# Matrice de clôture P0–P7

## Clôture finale — 1.0.0

**P0–P7 validées dans leurs périmètres fonctionnels documentés.** [Rapport final](12_RAPPORT_LIVRAISON_V1.md), [JAR](../dist/legacyoftheforce-1.0.0.jar) et [manifestes](validation/release-1.0.0/manifest.json). Build156JUnit verts ;170GameTests fg11c2 et observations fg11s4 du même code ;1375fichiers identiques/534classes inchangées depuisC9628FAD…, seul TOML de version/description différent. Deux boots1.0 réels0 puis oracle corrigé0 ; premier oracle rouge conservé. P1_PHASE à P7_PHASE fournissent les bilans, P0 les preuves du socle ci-dessous. Appréciation/écoute/confort humains et matériel/mods tiers restent explicitement bornés par le rapport.

| Phase | Validation finale et preuve |
|---|---|
| P0 | Socle validé : tableau P0 ci-dessous ; build/audits/deux boots1.0 dans release-1.0.0. |
| P1 | Progression et Force minimale validées : [P1_PHASE](validation/P1_PHASE.md). |
| P2 | Sabres/cristaux MVP validés : [P2_PHASE](validation/P2_PHASE.md). |
| P3 | Speeders MVP validés : [P3_PHASE](validation/P3_PHASE.md). |
| P4 | Boucle RPG Ilum validée : [P4_PHASE](validation/P4_PHASE.md). |
| P5 | Systèmes avancés validés : [P5_PHASE](validation/P5_PHASE.md). |
| P6 | Six contenus planétaires/douze boss validés : [P6_PHASE](validation/P6_PHASE.md). |
| P7 | Finition fonctionnelle/packaging validés : [P7_PHASE](validation/P7_PHASE.md), limites humaines du rapport12 conservées. |

Les sections de préparation suivantes sont historiques. Leurs demandes de réconciliation sont résolues par les bilans de phase et le rapport final, sans effacement de leurs anciens statuts.

Finition P7 désormais observée : [P7_PHASE](validation/P7_PHASE.md) et [V1_DESIGN_SIEGES](validation/V1_DESIGN_SIEGES.md), candidatC9628FAD…/d5f8ec0. Défaut d'orientation du pilote corrigé, pose native des deux sièges vérifiée,170GameTests/audits/dédié installé-deux boots verts.25mixins communs/3client, zéroharnais. Dernier jalon restant : construire/identifier le JAR officiel1.0 et son rapport, avec delta de métadonnées et contrôles installés ; aucun besoin de rejouer les campagnes de gameplay vertes. Les anciens états de préparation ci-dessous restent historiques.

État courant après collecte : candidat70E764…/source de harnais1bacdaf ; [P5_PHASE](validation/P5_PHASE.md) et [P6_PHASE](validation/P6_PHASE.md) réconcilient les approfondissements/contenus. fg10s4-s→r63étapes/79fragments/79PNG/oracle final0, huit PID contrôlés absents ; installé fg10s2-p/deux boots/oracle0. Détails et erreurs conservées dans P5_CLOTURE. P7 (sièges réellement rendus, synthèse et version/JAR officiel) reste à finaliser ; les anciens statuts de préparation ci-dessous sont historiques, aucun parcours vert à rejouer automatiquement.

Dernier gel de développement : [V1_GEL_FINAL.md](validation/V1_GEL_FINAL.md). Depuis le dernier candidat vérifié B1D343…, les sources ajoutent la confirmation durable des formes et les sièges détaillés ; aucun résultat antérieur ne les certifie. Le lot avancé et son collecteur sont préparés, non exécutés. P0–P4 conservent leurs validations, P5–P7 restent à clôturer. Les tableaux ci-dessous conservent les versions/fixtures des preuves ; ils ne demandent pas de rejouer automatiquement leurs cas verts.

## Règles de lecture

Objectif inchangé : l'intégralité de CODEX_MISSION_AUTONOME.md, décisions00, architecture01 et SPEC. Une fonctionnalité implémentée n'est pas une phase validée. Les rapports historiques gardent leurs versions/fixtures ; un test unitaire, une image ou une compilation ne remplace pas un parcours réseau. Les statuts «à réconcilier» demandent d'abord la lecture des preuves existantes, pas une nouvelle campagne automatique.

Candidat jouable actuel : gel2d0832a, JAR B1D343B161E99A40AD52D421DABA5B07865B36CCCFA5D82504DAD721366F3013, version0.1.0-dev/protocole6. fg08p1 :156JUnit/169GameTests,15contrôles0, trois opérations atelier/coupures/reprises à deux sockets et deux boots installés. Delta depuisD361… limité à cinq fichiers de classes des trois producteurs d'atelier ;1369autres fichiers identiques. Détails et bornes dans P2_CLOTURE/P2_PHASE. Les parcours natifs06 et autres historiques gardent leurs propres versions. L'audit statique initial fg07b1 avait été omis et faussement enregistré vert ; fg07t1 l'a exécuté réellement, sans réécriture rétroactive du manifeste.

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

## P2–P4 — socles MVP réconciliés

Le lot P2 a été figé puis exécuté dans une seule campagne, après les développements identifiés : [P2_CLOTURE.md](validation/P2_CLOTURE.md). Aucune correction intermédiaire et aucune répétition des campagnes vertes. Le socle MVP P2 est validé par réconciliation explicite dans [P2_PHASE.md](validation/P2_PHASE.md) ; cela ne valide pas les approfondissements P5 ou la V1 entière.

Les anciens en-têtes PARTIEL/EN COURS sont conservés comme historique, avec renvois vers les bilans de phase. Ils précèdent de nombreuses preuves ultérieures. [P3_PHASE.md](validation/P3_PHASE.md) ajoute la collecte fg09v1 à deux sockets pour Force/cache/entretien du même véhicule et sa reprise, cinq contrôles0 sans production changée. [P4_PHASE.md](validation/P4_PHASE.md) réconcilie les cinq tickets de la boucle Ilum, sans nouveau voyage/duel/quête rejoué. Prochaine clôture : P5–P7, depuis les preuves acquises et les seuls manques précis.

| Ticket | Preuves déjà localisées | État de clôture |
|---|---|---|
| P2-01 | P2-01_NATIVE, TRANSFERS, CHECKPOINTS, WINDOWS_IO, PERSONAL_MENU, STORAGE*, Ender/mort ; atelier payé d'ap4 ; fg08p1-a-c→r. | Socle validé, paiements et reprises réconciliés dans P2_PHASE. |
| P2-02 | P2-02, stockage rares, extraction/insertion ad4, solo ; fg08p1-x-c→r. | Socle validé ; identités/échange plein/reprise, pas de registre global universel. |
| P2-03 | P2-03, P4-03_NETWORK/SOLO et douze combats réconciliés fg07a1. | Socle validé ; fournitures et versions des duels explicites. |
| P2-04 | P2-04 complément17:48, bornes/lien/bonus et fg08p1-w-c→r. | Socle validé ; seuils accélérés déclarés, modèle0–4 distinct du parcours légendaire P5. |
| P3-01 | P3-01, garage v1gg3/4, archive fg04n5→r2. | Socle validé : P3_PHASE, grilles/plans/refus et reprise. |
| P3-02 | P3-02_ASSEMBLY/CRASH/ENTITY/GARAGE/RECHARGE*, pilotage solo fg05s6. | Socle validé : fabrication payée distincte du véhicule de fixture fg09v1. |
| P3-03 | P3-03_NATIVE/PAINT/SEAT/RECYCLE, deux véhicules payés/peints ; fg09v1 entretien/cache/reprise. | Socle validé ; confort/contact esthétique et performance chiffrée non déduits. |
| P3-04 | P3-04 et fg09v1 commandes réelles à deux sockets, coûts/refus/amortissement et soulèvement fini. | Socle validé ; adaptateur de test ne certifie pas tous les mods de claims. |
| P4-01 | P4-01 et dimensions/structures/ressources chargées, Ilum des aventures et du serveur installé. | Socle validé : P4_PHASE, génération/minage/sauvegarde. |
| P4-02 | P4-02_NETWORK/CRASH/DISCONNECT, fg04v1 douze trajets payés, atlas fg04r2/o1 et solo fg05s6. | Socle validé ; acteurs des crashes internes et vraies sockets distingués. |
| P4-03 | P4-03_NETWORK/SOLO/ARENA_CRASH/FLUIDS/HEALTH/LOOT/LIFECYCLE ; paire Ilum et agrégat fg07a1. | Socle validé ; versions/fixtures des duels et delta des configs explicités. |
| P4-04 | P4-04 et qn4/qs*/ql1/qc2 : holocrons personnels, solo/réseau, cycle de vie, reload catalogue. | Socle validé ; journal facultatif, pas de récompense économique implicite. |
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
