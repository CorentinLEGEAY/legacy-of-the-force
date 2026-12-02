# Diagnostics runtime — développement regroupé, non validé

## Actualisation — preuves obtenues et limites

Collecte04/JAR9EC0DA89… : compilé ; fg04n5/oracle0 vérifie refus réel aux deux clients non-OP sans en-tête réservé, console autorisée, répétition immédiate refusée et état joueur inchangé. Compteurs de deux joueurs et baux0/1/0 recoupés pendant le parcours. Ces snapshots ne sont pas un benchmark de charge ; erreurs de fournisseurs, budgets et lifecycle restent leurs contrôles distincts. Les mentions non compilé/non exécuté plus bas sont historiques. Voir V1_CAMPAGNE_FINALE_04.md et sa preuve associée.

## Exigence et changement

CORE-08 demande des traces de durée de tick, nombre de blocs mobiles, véhicules et boss en combat. L'ancienne sonde DiagnosticRequest/lotf_probe vérifie le protocole et n'est pas ce diagnostic. Nouveau chemin serveur `/lotf diagnostics`, option `log`, lecture seule et permission2 ; aucune modification de l'ancienne sonde ou de ses preuves.

RuntimeDiagnostics agrège les callbacks modulaires enregistrés dans LegacyOfTheForce, sans import des modules dans core. Seul le thread serveur peut collecter ; Map/Set du résultat copiés et immuables, valeurs non négatives,16sources×16compteurs maximum. Une source invalide/en erreur est signalée indisponible, ses valeurs ne sont pas remplacées par0. L'affichage est borné32lignes et indique les compteurs restants ; l'option log conserve l'agrégat complet. Aucune identité/inventaire/coordonnée de joueur exposée.

Temps de tick moyen et maximum de la fenêtre native (copie de getTickTimesNanos), joueurs connectés, temps de collecte ; blocs projetés vivants/prises simples et groupées, canaux et baux de bouclier ; speeders déjà chargés et occupés dans les dimensions serveur ; disponibilité du service d'arènes, fiches en mémoire et états ACTIVE. Ce dernier chiffre est un état suivi, pas le nombre de boss chargés ou de combattants. Aucune promesse de TPS/p95 ou de forte charge déduite d'un instantané. Le coût affiché couvre la collecte, pas l'affichage du chat.

Commandes ponctuelles seulement : aucune boucle de mesure/log, aucun chargement de chunk, sauvegarde, récompense ou nouveau paquet. Le parcours des speeders consulte les entités déjà chargées et son coût doit être mesuré sous charge. `diagnostics.minimumIntervalTicks=40` (20–1200), par émetteur ; rate gate nettoyée à la sortie et à l'arrêt. Requêtes de console groupées sous une identité technique sans joueur. Les callbacks de modules ne font qu'observer leur état.

API MinecraftServer/ServerLevel vérifiée dans les classes épinglées21.1.265/MC1.21.1. Générateur generate_diagnostic_labels.py exécuté,19clés FR/EN. **Aucune compilation, aucun lancement ou test de commande.** Le JAR72523... ne contient pas ce code ; les anciennes preuves ne le couvrent pas. Protocole5 des sources inchangé par cette commande.

## Procédure pour la campagne finale — non exécutée

1. Construire tout le lot, vérifier dédié sans classe client et présence des langues ; `/lotf diagnostics` depuis la console puis un client OP sur écran3. Joueur non-OP : commande refusée, aucune collecte ni état changé. Aucun inventaire/énergie/XP/alignement modifié par la commande.
2. À vide, avec une vraie prise simple, un groupe puis sa projection, un canal avancé et un bouclier préparé : comparer compteurs aux vues/états natifs et budgets. Annulation/déconnexion/dimension/fin : retour des compteurs correspondants, aucune manipulation déclenchée par le diagnostic. Les prises suivies et projections présentes sont deux mesures distinctes.
3. Charger deux speeders, occuper un puis décharger son chunk normalement : seuls les chargés/occupés sont comptés, sans recharger le véhicule absent. Arène dormante/ACTIVE/cooldown : seule la fiche ACTIVE augmente ce compteur ; redémarrage ne doit pas conserver un état de mesure étranger au service réel.
4. Répéter avant le délai : refus, aucun log de snapshot ; après le délai, une collecte. `log` écrit une seule entrée explicite, sans diffusion aux autres opérateurs ni spam par tick. Reconnexion et nouveau serveur solo : pas d'ancien délai ni compteurs de l'ancien monde.
5. Langues FR/EN, nombres nanosecondes convertis en ms dans le chat, clés/catégories lisibles ; snapshot incompatible/invalide d'une source de fixture : message indisponible, aucune pseudo-valeur0 ou succès global trompeur. Copies des collections non modifiables depuis un consommateur.
6. Charge finale : observer durée de collecte et latence réelle avec nombreux véhicules/entités et plusieurs dimensions, sans en déduire une certification depuis un seul instantané. Compléter JFR/mesure de tick de la campagne ; aucune validation de performance anticipée.

Développement à intégrer avec les autres lots, puis vérification finale regroupée/corrections. Aucun ticket ou phase P0–P7 clos par ces sources.
