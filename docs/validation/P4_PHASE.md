# P4 — première boucle RPG Ilum validée

## Réconciliation des tickets de la roadmap

Le5décembre2026, les preuves historiques et leurs compléments sont rapprochés après clôture des socles P0–P3. Aucun nouveau voyage, duel, minage, solo ou quête n'est exécuté pour cette mise à jour documentaire. Les fixtures, versions et limites des rapports sources restent explicites.

| Ticket | Exigence / preuve inspectée | Décision |
|---|---|---|
| P4-01 | P4-01 : dimension/biome/cavernes/structures natives, cristal identifié extrait, quatre boîtes et empreintes de blocs sauvegardées puis rechargées. P4-05 et les voyages ultérieurs utilisent ces sites réellement générés. | Génération et extraction du socle Ilum validées ; pas de régénération au login ni de profiling déduit des générations forcées de fixture. |
| P4-02 | P4-02_NETWORK/CRASH/DISCONNECT : coûts/reçus et points sûrs, reprises durables, vraies sockets aux frontières PAID/TELEPORTED/ACTIVE_DURABLE ; retour prépayé et relocalisation bornée. P4-05, fg04v1 et fg05s6 ajoutent voyages payés/retour, nouvelles JVM et atlas conservés. | Terminal/coût/arrivée/retour/sauvegarde validés dans les scopes déclarés. Les acteurs internes du crash serveur ne deviennent pas des sockets ; les vraies déconnexions sont leur preuve séparée. |
| P4-03 | P4-03_NETWORK bn6 : deux vrais clients, deux boss/3phases/décor/signatures, contributions/parades/coûts/collecte natifs, ±25 et butin exact. P4-03_SOLO bs3 et reprise du propriétaire ; rapports ARENA_CRASH/FLUIDS/HEALTH/LOOT/LIFECYCLE et agrégat fg07a1 pour les scopes complémentaires. | Paire Ilum/arènes/récompenses validées. Équipement/niveau/placement de fixture déclarés ; ce n'est pas une mesure de difficulté du débutant. |
| P4-04 | q2 génération/minage, qn4 deux sockets/collections personnelles, qs4/qs5 solo/reload, ql1 mort/refus de sauvegarde et qc2 reload du catalogue. Journal facultatif, relecture sans nouveau reçu et découverte non bloquante. | Guide/holocron vers le premier cristal validé, sans gain XP/alignement implicite ni scénario obligatoire. |
| P4-05 | P4-05 explicitement validé : ap4→ad4→ar1, crafts payés, vraies marche/voyage/extraction/sertissage, duel/retour/personnalisation/reprise. ar3 ajoute deux véritables vues des véhicules payés/peints ; fg05s6 conserve le parcours solo acquis. | Première boucle dédiée à deux joueurs validée avec guidage de test explicite ; les matériaux initiaux n'ont pas été minés dans cette campagne. |

## Versions et critères transversaux

Ces preuves ont des binaires historiques, pas le JAR final1.0. Le candidat actuel B1D343… reste0.1.0-dev ; les corrections d'atelier ont été testées dans fg08p1 et le rendu/Force speeder dans fg09v1. Pas de nouveau combat prétendu sur ce binaire. Les systèmes avancés et ressources ont leurs propres collectes, notamment les douze combats et les six voyages, à réconcilier en P5/P6/P7.

La revue de source par rapport à ba3a414, après les combats planétaires historiques, localise quatre changements sous bosses : diagnostics en lecture seule, configuration, helper de phases et consommation des paramètres par l'entité. Les seuils de défaut70%/30%, réserve100, approches7/36carrés, retry20, recul0,7 et lenteur40 conservent le comportement historique par défaut ; les tests BossPhaseRules de la suite courante vérifient les bornes. Aucun contrôleur des cinq autres planètes ni donnée worldgen/dimension n'a changé dans ce diff. Ce rapprochement source n'est pas une identité binaire prouvée avec l'ancien72523… absent du dossier candidates, ni une validation native des nouvelles valeurs personnalisées.

Les statuts historiques «P4 en cours» dans les rapports restent lisibles avec ce renvoi. Ils ne rouvrent pas les fonctions désormais prouvées et ne deviennent pas une garantie de toute panne ou compatibilité tierce. Les sauvegardes doivent inclure le monde et ses journaux/reçus ; pas de restauration arbitraire d'anciens inventaires. Aucune duplication/perte observée dans les cas cités n'est étendue à tous les setters d'autres mods.

Le socle P4 est validé. Suite : clôture de l'approfondissement P5, du contenu P6 et de la finition/livraison P7 à partir de leurs preuves et manques précis. Aucune V1 globale certifiée par cette seule réconciliation.
