# P7 — finition fonctionnelle vérifiée, livraison officielle à clôturer

## Clôture de livraison

**P7 validée dans les périmètres fonctionnels documentés.** Version1.0.0/protocole6, JAR777D277F… fourni sous dist/ avec hash complet dans le rapport12. fg12r1 : build25s/156JUnit sans échec, audits0,1375fichiers identiques depuisC9628FAD… hors TOML ; deux serveurs installés19000/15268, sorties0/non forcées. Oracle initial1 à cause du libellé0.1.0-dev codé en dur ; version désormais lue dans le JAR, même preuve relue par18588/code0.170GameTests fg11c2 et scènes natives fg11s4 non rejoués pour ce delta de métadonnées. [Résultats réels](release-1.0.0/manifest.json), [rapport et limites humaines](../12_RAPPORT_LIVRAISON_V1.md).

Le bilan de préparation ci-dessous conserve ses statuts à sa date ; la livraison qu'il attendait est réalisée.

## Preuves réunies

| Exigence P7 | Preuves et conclusion | Limite conservée |
|---|---|---|
| Multijoueur/charge/profiling | fg07b1-l :32blocs partagés,1200ticks/~20ticks/s, p95pré-post1,7525ms,29–30FPS limités30 ; régions/journaux/sources recoupés. fg10s4 et fg11s4 ajoutent les parcours avancés et sièges à deux sockets. | Matériel/scène/réserve10000 de fixture documentés ; pas de100joueurs ou gain relatif de cache inventé. |
| Protections/crash/sauvegardes | P1_PHASE/P2_PHASE/P3_PHASE/P4_PHASE, groupes/rares/atelier/boss/voyages : refus serveur, formats opaques, coûts uniques, vrais kills à leurs frontières et reprises dans d'autres JVM. fg10s4 conserve objets/RPG/discipline sans attribution. | Une erreur IO injectée reste distincte d'un kill OS ; aucune garantie de tous les setters/mods tiers. |
| Réglages/contrôles/accessibilité | Profils natifs VANILLA/CINEMATIC et reload fg09v1 ; menus FR/EN/petite fenêtre, archive/compétences et diagnostics fg04n5/r2 ; montage K/F5 réel et rendu passager fg11s4. | Geste physique molette+mode Force, confort clavier et matériel particulier ne sont pas certifiés par des commandes. Alternatives et remappages décrits dans le guide. |
| Équilibrage1–100/anti-exploit | Courbes/clamps/anti-fermes dans les suites et P1 ; rôles/attribution/consommations côté serveur, P2–P6 ; seize pouvoirs/coûts/alignements/refus et canaux bornés fg10s4. Cristaux/génération/loot et reçus natifs séparés. | Chiffres initiaux configurables, pas une certification subjective d'une longue aventure sans préparation. Niveau100/historiques fournis par les harnais explicitement déclarés. |
| Modèles/animations/sons originaux | Galeries fg04a1, objets réels des aventures et rituels,29sons/huit meshes/cinq types/six familles de cristaux ; nouveaux sièges et poses0/90/180/−90 réellement vus, deux occupants/permission/descente de cadrage. Provenance CREDITS. | Jugement artistique final, écoute/mixage subjectifs à réaliser par humain ; aucun asset de film/jeu extrait. Une impulsion Shift non tenue via Computer Use ne prouve pas une descente physique ; maintien natif déjà vérifié en solo. |
| Traduction/guides/distribution | FR/EN en natif,12guides, INSTALLATION/GUIDE_JOUEUR/CREDITS/CHANGELOG présents, outils versionnés ; C9628FAD… installé/deux boots/oracle0,25communs/3client et zéroharnais. | Version officielle encore0.1.0-dev ; livraison1.0 et son hash attendus ci-dessous. |

Les incidents d'observation et de harnais ne sont pas effacés : premier refus garage non reproduit, erreurs d'assertion/prix/budget d'export corrigées, fixture cockpit latéral refusée conformément au produit, crash natif glfw.dll d'un ancien profil et expulsion spam de son témoin. Les collectes corrigées ont leurs propres statuts et binaires ; la stabilité de tous les drivers n'est pas déduite d'un essai réussi.

## Dernier travail de livraison

Les gates fonctionnelles P0–P7 sont réunies dans leurs portées. La clôture officielle P7 reste conditionnée à la version1.0/JAR identifié : figer le rapport, passer mod_version à1.0.0, construire avec build, auditer le JAR, comparer ses classes/ressources au candidat C9628FAD… (delta de métadonnées attendu uniquement), vérifier deux boots du serveur installé et l'oracle, archiver le hash et actualiser les documents. Aucune raison de refaire les campagnes de gameplay vertes si les seuls octets changés sont ces métadonnées.

Les vérifications subjectives ou dépendantes d'un matériel tiers seront explicitement listées dans le rapport final, avec procédure reproductible ; elles ne deviennent ni des succès automatisés ni des blocages inventés. Le client NativeDisplay continue de cibler l'écran3 pour les lancements de développement. Une release GitHub publique n'est pas créée par ce bilan ; le JAR installable sera identifié et disponible dans build/libs.
