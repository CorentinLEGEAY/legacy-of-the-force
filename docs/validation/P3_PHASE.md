# P3 — socle speeder minimal validé

## Clôture des quatre tickets MVP

Réconciliation du5décembre2026, après P0/P1/P2. Les preuves ci-dessous établissent plans, assemblage payé, mouvement autoritaire, entretien et interaction Force. Elles conservent leurs versions et préparations ; fg09v1 ajoute les seules acceptations réseau/rendu manquantes sur le JARB1D343… sans changer la production.

| Ticket | Exigence satisfaite | Preuves complémentaires et portée |
|---|---|---|
| P3-01 | Modules obligatoires, format/bornes/connecteurs, plan et grille utilisable. | P3-01 solo/dédié/save-reload ; v1gg3→v1gg4 deux sockets, grilles/couches3/5/7, aperçu orbital et noms durables, stock/UUID/auteur inchangés ; tests de plans invalides et graphes. Les grandes grilles et noms dépassent le minimum MVP. |
| P3-02 | Une instance assemblée, pilotage/hover/collision/énergie/garage et persistance. | P3-02_ASSEMBLY paiement natif et P3-02_CRASH trois vrais kills PAYMENT_DURABLE/ENTITY_DURABLE/ACTIVATED, une seule instance au redémarrage ; P3-02_ENTITY déconnexion en selle/absence de RootVehicle et stationnement ; P3-02_GARAGE/RECHARGE/RECHARGE_CRASH pour diagnostic et recharge. ap4 fournit deux vrais véhicules payés, conservés dans les aventures/reprises. Solo fg05s6 conduit réellement le véhicule possédé, dépense de batterie et descente native, même instance après nouvelle JVM. fg09v1 montre le même véhicule/mouvement dans deux vrais clients. |
| P3-03 | Performances des composants, couleurs, dégâts/réparation et sauvegarde. | P3-03_NATIVE/PAINT/RECYCLE et données configurables ; peintures des deux véhicules payés dans P4-05 et ar3. fg09v1 : cinq zones réellement payées, attaque native/HP, réparation payée et recharge payée, vues FR/EN/cache actuel, mêmes objets/reçu7/état natif après redémarrage. Pas de gain chiffré de performance graphique déduit du cache. |
| P3-04 | Freinage/stabilisation validés par le serveur avec coûts/cooldown/permissions. | P3-04 tests moteur, coût réel/RPG et champs natifs ; fg09v1 deux sockets et vraies commandes, −0,3→−0,075/0,2→0,05, trois refus sans débit, plan/HP/batterie conservés et nouvelle JVM. Le soulèvement70 fini/observé est un approfondissement supplémentaire ; aucune projection95 ajoutée. |

Les suites156JUnit/169GameTests de fg08p1 restent applicables aux mêmes octets de production ; compilation des harnais seulement pour fg09v1. Toutes les valeurs/intentions de gameplay restent validées côté serveur. Les refus unitaires/natifs incluent occupation, propriétaire étranger, hors limites, formats opaques, masse/protection et maintien sans dépenser la batterie du véhicule.

## Bornes conservées

Un prototype de fixture ne prouve pas sa propre fabrication : la preuve de paiement est ap4/P3-02_ASSEMBLY, distincte de fg09v1. Les déplacements et niveaux fournis pour les tests sont déclarés. La nouvelle reprise est un arrêt normal, les vraies coupures historiques gardent leurs propres frontières. Les erreurs injectées ne sont pas rebaptisées kills de Java. La politique de claims de test ne certifie pas tous les mods de protection ; l'adaptateur reste fail-closed.

L'esthétique du contact siège/pilote, le confort physique des commandes et l'écoute restent dans les observations de finition ; le pilotage, l'ancrage et la descente ont des preuves fonctionnelles séparées. Pas de promesse de transport interdimensionnel, de guerre de véhicules ni de moteur physique universel. Les véhicules restent dans leur dimension conformément au MVP.

Source/PID/commandes, oracle, images et limites : [P3_CLOTURE.md](P3_CLOTURE.md). Aucun test vert à refaire pour ce changement de statut. Prochaine phase de clôture : P4 puis P5–P7 ; la V1 n'est pas déclarée terminée.
