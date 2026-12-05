# P5 — Validation regroupée des groupes avancés

## Écart de couverture confirmé

Les preuves fg05l2 couvrent32blocs partagés en maintien/mouvement/annulation, pas les rotations, dépôts orientés, projections ou reprises de journal. La recherche dans les scripts et tests du dépôt ne retrouve pas de campagne dédiée à ces parcours ; ne pas convertir le profil de charge en leur validation. Références : FORCE-03/04/05, roadmapP5,05 et contrats BlockGroupCoordinator/BlockGroupRecord/DurableOperationStore.

## Mini-plan et fichiers

Préparer tout le lot avant exécution : BlockGroupGameTests.java, lanceur ciblé scripts/test-block-groups.ps1 et oracle scripts/check-block-groups.py ; ensuite parcours à deux sockets et reprise après interruption dans les lanceurs natifs finaux et leur pilote. Le lot serveur embarqué couvre paliers/budget33/énergie/permissions, rotation orientée/dépôt, projection/dégât attribué et états durables PREPARED/HELD/DESTINATION_STAGED/COMMITTED/inconnu/conflit. Les acteurs embarqués et progressions de test ne constituent pas des sockets ni une aventure naturelle ; les images de panne sont des états de fixture, pas des kills de processus prétendus.

Les cas du nouveau lot seront sélectionnés sur un serveur dédié par les commandes GameTest natives, sans rejouer les154tests verts. Sources GameTestRegistry/NeoForge21.1.265 consultées : noms de méthodes en minuscules sans préfixe pour PrefixGameTestTemplate(false), commandes natives test run et serveur de dev avec neoforge.enableGameTest. Mondes/positions distincts et sauvegardes conservées pour relecture indépendante. Aucun résultat anticipé ; JARDB2E… inchangé tant qu'un défaut de production n'est pas reproduit.

## Préparation serveur achevée

Quatorze cas codés : paliers1/3/8/16/32 et dépassement, rotation de log axeX→Z/dépôt disjoint, cellule de balayage protégée, destination occupée, manque d'énergie, révocation, projection/dégât borné/attribution, PREPARED, HELD, destination partiellement réservée, COMMITTED partiellement appliqué, édition ultérieure conservée, schéma futur conservé et source étrangère bloquant la compensation avant toute restauration partielle. Chaque fixture possède son journal et ses positions distinctes ; le lanceur collecte les échecs indépendants au lieu de s'arrêter au premier, puis arrête/sauvegarde normalement. Oracle préparé pour comparer les états complets (propriétés incluses) des régions et les octets des journaux.

Compilation ciblée compileGameTestJava0/6s, Java principal/ressources UP-TO-DATE ; JARDB2E… inchangé. Aucun de ces14cas encore exécuté à cette écriture. Première collecte après commit : `scripts/test-block-groups.ps1 -Run fg06g1`, puis `check-block-groups.py fg06g1`. Ce lot n'annonce ni deux sockets, ni un kill OS, ni une validation globale P5/V1. Préparer ensuite ces parcours réseau complémentaires sans refaire charge/solo/voyages/galeries verts.
