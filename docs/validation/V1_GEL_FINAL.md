# Gel des derniers développements identifiés — V1 en cours

## État de source et mini-plan

b8d4126 renforce la confirmation durable de l'apprentissage/sélection des formes ; 1b2ebe7 complète les proportions et détails des sièges, point visuel explicitement laissé ouvert par les observations natives. Les producteurs de gameplay, recettes, six dimensions/douze boss, contrôles et ressources V1 sont implémentés. La revue n'identifie plus de nouveau manque de code concret à ajouter avant collecte. Ce constat de développement ne valide pas les phases P5–P7 et ne garantit pas l'absence de défauts.

Les décisions ordinaires sont prises, pas de question d'architecture ni d'autorisation en attente. La projection de speeder95 reste future selon FORCE-08 ; contradiction avec la formulation SPEED-09 déjà relevée dans P2_CLOTURE, aucune extension décidée silencieusement. Ni vaisseaux, ni guerre de factions, ni moteur physique général ajouté.

## Périmètres déjà prouvés à conserver

| Périmètre | Sources/preuves | Travail restant |
|---|---|---|
| P0–P4 | Bilans P1_PHASE/P2_PHASE/P3_PHASE/P4_PHASE, matrice11 ; fg08p1 et fg09v1. | Pas de répétition des opérations vertes inchangées. |
| Force groupes/charge/bouclier | fg07b1-g/r/l, fg04n5 ; journaux, vrais sockets et fichiers natifs. | Rapprocher ces portées dans P5/P7 ;16autres pouvoirs dans le lot avancé préparé. |
| Sabres avancés | Pièces/types/galerie/ateliers/combats et nouveaux producteurs SaberDisciplineSave. | Formes, styles, rituels et transfert du même cristal à observer dans la campagne groupée ; historique du cristal de fixture déclaré. |
| Speeders | P3_PHASE, archive fg04n5/r2, sièges/cargo/recyclage et reprises historiques. | Nouvelle géométrie des deux sièges à observer ; les anciennes preuves de paiement/conduite ne sont pas annulées. |
| Six planètes/douze boss | Six dimensions/ressources/structures,12trajets payés fg04v1 ; agrégat fg07a1 relisant fv1pn*. | Formaliser le bilan P6 et les correspondances de source. Contrôleurs planétaires et worldgen inchangés depuis les combats ; config de boss par défaut rapprochée dans P4_PHASE, nouvelles ressources visuelles déjà vues fg04a1. Aucun nouveau duel déduit de ces vues. |
| Finition P7 | Profils/accessibilité/FR-EN/sons originaux/diagnostics et charge déjà documentés ; guides/installateur/crédits/changelog présents. | Consolider invariants et bornes d'équilibrage ; distinguer mesures actuelles, defaults et appréciation humaine. Finaliser version/JAR/rapport après résultats. |

Les configurations sont des chiffres initiaux réglables ; un niveau100 préparé ou une réserve10000 de charge ne constituent pas une aventure équilibrée100niveaux. Les courbes et clamps ont leurs tests, une appréciation de rythme en campagne longue reste à documenter honnêtement. Même distinction pour confort physique des gestes, écoute/mixage et jugement esthétique : impossibles à certifier par simple journal/PNG ; leurs procédures existent dans les guides/rapports. Un chargement/render/effet simplement non exécuté reste une tâche réalisable, pas une impossibilité prétendue.

## Collecte unique après ce gel

`./scripts/test-p5-closure.ps1 -Run fg10s1` : compilation/suites/audits du delta de production, seize pouvoirs et trois refus, huit holocrons physiques, sept sélections, styles/contre/deuxième lame/esquives, corruption/purification/Focus, deux transferts Q/pickup, autre JVM sans attribution et oracle indépendant ; serveur installé/deux boots en cas indépendant. Le script exige une source propre, archive le JAR, conserve vrais codes OS et anciens mondes. Aucun lancement lors de la rédaction de ce gel.

Après collecte : corriger ensemble les défauts constatés, puis reprendre les seuls contrôles affectés avec de nouvelles identités. Examiner les nouvelles vues et observer les sièges sans rejouer les anciennes aventures. Formaliser P5/P6/P7 avec leurs limites, produire le JAR officiel identifié et la documentation finale. Ne pas lancer un nouveau parcours vert pour un simple changement de statut documentaire.

Statut : EN COURS, aucun blocage humain établi, aucune release1.0 déclarée.
