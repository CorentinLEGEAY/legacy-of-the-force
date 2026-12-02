# Bouclier de débris — développement regroupé, non validé

## Actualisation — preuves obtenues et limites

Collecte04/JAR9EC0DA89… : compilé ; trois nouveaux GameTests collisions verts après correction du témoin sans propriétaire. fg04n5/oracle0 : apprentissage réel à deux clients, coût du catalogue, refus sans couverture sans mutation, pierre réellement tenue/déplacée, cinq flèches natives dont trois interceptions payées (spectrale comprise), victime avant couverture dans le même segment et tir de joueur non interceptés mais dommageables ; trois charges, pratique au vrai tireur et restitution de la pierre. Fixtures déclarées. Solo, groupes tournés/claims/lifecycle/IO/reload et charge restent ouverts ; aucun succès global de Force/P0–P7 déduit. Les mentions non compilé/non exécuté plus bas sont historiques. Voir V1_CAMPAGNE_FINALE_04.md et sa preuve associée.

## Correction de l'ordre des impacts — après a411d64

Écart constaté dans les sources : le balayage avant tick limitait la trajectoire aux blocs vanilla, mais ignorait les entités rencontrées avant la couverture. Une flèche traversant d'abord une victime puis le volume tenu pouvait être retirée avant son tick, annulant à tort ce premier impact.

Mini-plan/réalisation : DebrisShieldController et META-INF/accesstransformer.cfg pour la requête native ; DebrisShieldCollisionGameTests pour la régression différée ; journal et suivi de corrections. Lecture directe des sources épinglées21.1.265 : AbstractArrow.tick/findHitEntity/canHitEntity et ProjectileUtil. Aucun portage depuis une ancienne API.

Le contrôleur cherche maintenant, une fois par flèche examinée et seulement après validation d'un segment chargé proche d'un porteur, la première collision native bloc/entité. L'AT expose findHitEntity uniquement pour cet appel, sans appliquer de choc ni modifier ses exclusions propriétaire/véhicule/entités déjà transpercées. Le résultat natif est centré sur l'entité : la distance d'entrée est reprise sur sa boîte avec l'expansion0,3F utilisée par ProjectileUtil dans cette version. Seule une forme tenue strictement avant l'obstacle peut absorber ; une égalité revient au tick natif. Aucun impact, dégât, coût ou retrait n'est appliqué par cette requête.

Pour une flèche perforante, une couverture après la première victime n'annule pas son tick pour anticiper un impact ultérieur : la séquence native conserve la priorité. Le bouclier ne prétend donc pas assurer une interception après un premier impact du même tick. Les vérifications de droits, énergie, formes, charges et budgets restent celles du pouvoir ; aucun nouveau writer ou schéma.

Trois GameTests préparés mais **NON COMPILÉS/NON EXÉCUTÉS** : couverture avant/après une vache et dommage réel du tick natif ; mur avant victime et flèche réellement fichée sans dommage derrière ; exclusion native du propriétaire puis disparition de cette exclusion sans propriétaire. Ces cas ciblent la requête de collision, pas l'intégralité du bail de bouclier ni deux sockets. Le pilote client préparé utilise désormais mouseClicked/mouseReleased de l'écran aux centres des widgets plutôt que onPress directement ; il reste non exécuté et sans coordinateur complet.

À intégrer à la campagne finale : bouclier réel et même flèche avec victime avant/après la couverture, égalité géométrique, mur, propriétaire/véhicule, flèches perforantes ; vérifier dégâts, charges, débit, progression et conservation des blocs. **Aucune compilation, suite, instance serveur ou client lancée pour ce lot**, conformément à la consigne de développement groupé. Les résultats153JUnit/147GameTests acquis sur a4c455f et JAR6A1B89E6… sont antérieurs à cette correction ; le protocole6 ne change pas.

## Écart confirmé et périmètre

FORCE-07 liste le bouclier de débris parmi les pouvoirs communs. La revue a trouvé17pouvoirs, dont Protection lumineuse qui applique Résistance, mais aucun pouvoir de débris ni interception par les projections BlockDisplay des vraies prises. Ce lot ajoute une défense physique liée aux blocs déjà maintenus ; aucune création de décor gratuit, aucun remplacement de Protection.

Mini-plan : DebrisShieldController ; vues de collision en lecture seule dans BlockMoveCoordinator/BlockGroupCoordinator ; intégration dans AdvancedPowers/ForceModule et ForceConfig ; donnée powers/debris_shield, catalogue/SkillMenu/ForceKeys et pagination de SkillScreen, langues/générateur ; protocole obligatoire5, documentation et campagne finale différée. Aucun test ou lancement intermédiaire.

## Comportement codé

Pouvoir commun niveau35, prérequis Réflexes,1point. Défauts data-driven : coût12, durée100ticks, cooldown160ticks, portée6,3interceptions. Le coût d'interception est2 par défaut dans ForceConfig, ajusté par distance/maîtrise/affinité ; l'entretien des blocs reste payé par leurs coordinateurs. Aucun paiement initial si la prise n'offre pas de volume à portée ou si le budget de boucliers est atteint.

Le propriétaire maintient normalement un bloc ou un groupe. Les volumes sont les formes de collision du BlockState original, déplacées selon les positions et rotations autoritaires, sans utiliser la bounding box vide des BlockDisplay. Source/réservation, dimension, niveau/masse/capacité, chunks chargés et permissions sont revérifiés. Les blocs projetés en vol ne servent pas de bouclier ; une forme sans collision n'arrête rien. Limites techniques :16formes par bloc,256formes par groupe, trajectoire de flèche32blocs/tick maximum.

Avant le tick natif d'une flèche volante, une intersection est cherchée sur son déplacement de ce tick. Un mur vanilla réduit le segment avant cette recherche ; une couverture derrière ce mur ne consomme pas la flèche. Le volume du bloc doit être réellement traversé, à portée de son porteur. Aucun bouclier sphérique, ni réduction générale des dégâts. Le premier volume admissible sur la trajectoire détermine le porteur payeur.

Seules les flèches ordinaires/spectrales non récupérables (`pickup=DISALLOWED`) d'un mob hostile ou visant le porteur sont absorbées. Tirs de joueurs, projectiles récupérables, tridents, potions, explosifs, flèches fichées/sans physique et tirs ne coupant aucun volume sont exclus. L'AT expose le champ natif inGround uniquement pour lecture ; aucune écriture de ce champ. L'événement Pre est écouté à LOWEST sans recevoir les événements déjà annulés ; seule la flèche réellement absorbée est retirée et son tick annulé. Source/attaque/construction de tiers ne sont pas modifiées.

Énergie insuffisante : la défense prend fin et le tir suit sa logique native. Chaque succès retire une charge, affiche le compte restant et peut créditer une pratique significative via le service existant et ses plafonds ; aucune XP de kill ou modification d'alignement. Le contrôle appartient au serveur, pas au client.

Le bail disparaît à expiration, absence de couverture, mort, déconnexion, dimension, arrêt ou perte d'éligibilité. Il n'est pas sauvegardé et ne recharge pas après reboot. Les blocs conservent leurs journaux/reçus et leur restitution existants, sans nouveau writer ni schéma. Ce fait ne dispense pas de vérifier leur conservation avec ce pouvoir actif.

Budgets configurés :32boucliers simultanés (1–128),128balayages de flèches éligibles par tick (1–1024), coût d'interception0,1–50. Au-delà du budget, la flèche suit sa logique native ; la défense n'est pas une garantie sous surcharge. Aucun scan d'entités/chunks autour de chaque bloc, aucun chargement forcé.

## Interface et compatibilité

18pouvoirs dans le catalogue et les contrôles. L'arbre affiche le prérequis traduit même si le parent se trouve sur une autre page. Les branches/pratiques sont paginées selon la hauteur disponible, avec boutons natifs et indicateur ; les identifiants envoyés restent ceux du menu serveur. Le nouveau tableau de slots impose le protocole5 obligatoire : un client4 ne doit pas interpréter les nouvelles positions comme d'autres compétences. Les connaissances sauvegardées par ID gardent leur format et leurs points ; aucune migration destructive.

Génération exécutée : `scripts/generate_debris_shield_assets.py`, un JSON et huit clés FR/EN. Sources API21.1.265 de EntityTickEvent/AbstractArrow relues. **Code non compilé, non exécuté, non validé** ; le JAR72523... et les anciennes147suites/duels ne couvrent pas ce lot.

## Procédure reproductible pour la campagne finale — non exécutée

1. Construire tout le lot courant (dont configuration, finition Ilum, bouclier et archive), vérifier les ressources et l'AT dans le JAR identifié ; dédié sans classes client. Protocole courant6 depuis l'archive, clients antérieurs refusés ;5 était celui introduit par ce premier lot de bouclier.
2. Solo puis dédié/deux clients sur écran3. Niveau35 acquis normalement ou fixture d'acceptation déclarée, apprentissage des prérequis et du bouclier par le menu/`lotf skill learn debris_shield`. Même progression enregistrée avant/après, aucune attribution cachée pendant le cas.
3. Sans bloc maintenu, lancer `lotf force power debris_shield` : refus, aucun débit/cooldown. Prendre un bloc autorisé, le placer sur la trajectoire réelle d'un squelette (ajuster le point de maintien), préparer le pouvoir et laisser le tir traverser le bloc. Constater une seule flèche retirée avant impact, coût initial+entretien+interception exacts, charge diminuée, aucun dégât de cette flèche, bloc/UUID d'opération conservé et mêmes vues client.
4. Tir passant à côté/par derrière, mur devant la couverture, joueur archer, flèche récupérable, trident/potion et flèche fichée : aucun retrait ni charge/dépense d'interception. Dégâts et autres protections restent natifs. Répéter avec groupe tourné et formes partielles : un trou réel laisse passer le tir.
5. Trois impacts puis expiration, énergie insuffisante, suppression du pouvoir au reload, prise annulée/déposée, mort, déconnexion et dimension : aucune défense persistante sans couverture, aucune recharge gratuite ; restitution totale des vrais blocs. Save/reboot et interruption réelle : mêmes journaux/états de blocs, pas de duplication ni nouvelle charge salvée.
6. Revocation de droits à source/trajet, chunk non chargé, groupe en vol, ancien nonce/index de menu, apprentissage refusé, niveau/points insuffisants et spam : pas de défense/contrôle gagné côté client. Deux porteurs dans le même segment : un seul débit pour la première couverture admissible.
7. Petits écrans GUI320×180 et320×240, FR/EN, souris/clavier : les18pouvoirs et toutes les pratiques accessibles, aucun recouvrement des onglets/pager ; prérequis et tooltip du bouclier lisibles, bonnes requêtes serveur après pagination/redimensionnement.
8. Charge : plusieurs boucliers/groupes/tirs dans plusieurs dimensions ; vérifier bornes, latence et absence de chargement/scan global. Le plafond de balayages peut laisser passer des flèches et doit être mesuré, pas présenté comme infaillible.

Ce protocole est préparé seulement. Aucun test de fonctionnement ou phase P0–P7 validé par le code ou les lectures API.
