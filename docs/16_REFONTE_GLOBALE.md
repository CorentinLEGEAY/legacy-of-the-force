# Refonte globale — boss, habitants, mondes, speeders et interfaces

Objectif actif du concepteur : renforcer réellement le graphisme général, les skins **et le gameplay** des boss, les mobs du mod, les structures/décors et reliefs planétaires, les véhicules et l'interface. La page web précédente ne valide pas cette demande. Les preuves des versions 1.0/1.1 restent historiques ; aucune clôture de cette refonte n'est présumée.

## Lots de développement avant campagne regroupée

1. **RG-01 personnages** : `client/IlumBossModel.java`, `IlumBossRenderer.java`, générateur d'atlas originaux pour les douze boss. Silhouettes propres, vrais UV par matière, équipement, manteaux articulés et animation anticipant les attaques synchronisées. Puis équipements/silhouettes des habitants dans `AdventurePersonRenderer` et modèles associés. Examiner le catalogue d'entités avant de prétendre couvrir tous les mobs.
2. **RG-02 speeders** : géométrie de carrosserie construite à partir du plan réel, carénages inclinés, panneaux, nacelles et commandes reliés aux points d'attache. Partager le rendu avec l'aperçu du garage ; conserver couleurs, modules, collisions, places et sauvegardes. Aucun véhicule monolithique substitué aux créations libres.
3. **RG-03 interfaces** : langage commun de panneaux holographiques sobres, hiérarchie des titres/actions, HUD compact lisible, ateliers et écrans RPG revus. Préserver clavier, contrastes et responsive ; les widgets ne deviennent pas l'autorité de validation.
4. **RG-04 exploration et combats** : compléter les six mondes avec architecture originale et décors traversables, densité/configuration et variété du relief. Placement uniquement à la génération, sans réécrire les constructions. Revoir rythmes, engagements, réponses/esquives et télégraphes des douze combats sur les services serveur existants ; aucune récompense gratuite ni changement des règles d'alignement.
5. **RG-05 vérification groupée** : compilation/tests après développement, corrections des échecs ; client natif sur écran 3, solo et deux clients dédiés, sauvegardes, combats et parcours. Captures originales avant/après, limites et résultats rattachés au JAR effectivement observé. Aucune nouvelle réussite déduite des campagnes anciennes.

## Critères de revue

Chaque boss doit se reconnaître à sa silhouette et ses matériaux sans lire son nom. Les attaques nécessitent anticipation, réponse possible et récupération lisibles. Un speeder doit former un véhicule compréhensible en profil/face/trois-quarts, y compris dans le garage, tout en exprimant son plan réel. Les six mondes doivent contenir des lieux explorables distincts du vanilla. Les écrans doivent améliorer la lecture et l'action, pas seulement changer de couleur.

État : développements engagés. Pas de nouvelle validation native revendiquée. Le contrôle solo restant de l'aperçu 1.2.0 sera intégré à la campagne, sans le faire passer rétrospectivement.

## Lot figé RG-01 — développements réalisés

- Douze modèles articulés : capuches, masques, couronnes, bois, cuirasses, capes, tabards, bâton et accessoires propres à chaque boss. Tous utilisent désormais un vrai atlas 128px avec régions distinctes ; les dix anciens atlas 16px ne servent plus. Les swings natifs synchronisés gardent une animation de frappe après la remise à zéro de l'action. Le mode mouvements réduits limite l'animation décorative.
- Sept habitants du catalogue actuel : modèles avec capuche/robe, sac, turban, casque de vol, équipement de chasse et textures complètes de 64px. Pas de nouvelle espèce prétendue. Générateur original `generate_character_atlases.py`, intégré en finition aux générateurs historiques Ilum/PNJ.
- Carrosseries calculées à partir des cellules réellement placées : ponts jointifs, panneaux chanfreinés, capots inclinés, nacelles, commandes, écrans et marchepieds. Le monde et l'aperçu du garage utilisent la même géométrie. Les modules originaux restent visibles, peintures conservées, aucune modification de masse, hitbox, place, inventaire ni format sauvegardé. Cache borné à 16 configurations, géométrie limitée à 128 modules ; le LOD distant existant reste utilisé.
- Panneaux holographiques communs sur sept écrans, boutons natifs redessinés sur les ateliers, terminal, RPG, journal, conversations, aperçu et options. Focus clavier, narration, défilement des libellés, tooltips et validation serveur conservés. Le HUD Force devient une carte de largeur bornée avec hiérarchie, énergie segmentée et traductions FR/EN.
- Déplacements tactiques serveur entre attaques : approche/orbite des duellistes, maintien d'une distance pour les lanceurs, arrêt avant la prochaine anticipation, arrêt en vulnérabilité après parade. Navigation native, limites d'arène et visée verrouillée restent en place. Fréquence, amplitude latérale, période d'alternance et temps d'arrêt configurables. Les attaques, coûts, récompenses et règles d'alignement ne sont pas remplacés.
- Six architectures traversables de 13 × 13 au maximum : relais polaire, cour désertique et tours, station forestière avec escalier, relais thermique, refuge sur pilotis, colonnade sacrée. Préflight intégral du volume et des appuis, aucune référence de structure existante, aucun coffre/loot rare, aucun chargement voisin. Le paramètre datapack `structure_chance` vaut 0 pour désactiver, sinon 1–128 ; les anciens datapacks reçoivent la valeur 18. Densités choisies par monde : 18/12/10/14/10/12.
- Six reliefs enrichis par une échelle intermédiaire de plis et des variations tridimensionnelles locales de roche, en complément des silhouettes précédentes. Paramètres dans les JSON de bruit ; bornes hautes/basses conservées. Aucune régénération des anciens terrains, jonctions possibles entre versions.

## Vérification technique effectivement exécutée

Source versionnée `1.3.0-dev`, aucun remplacement des JAR livrés dans `dist/`. Candidat courant local `build/libs/legacyoftheforce-1.3.0-dev.jar`, SHA256 **72D46493F7AE505E76C2EA5C9BD2E0B346203577B94937F3043DA77E708D341B**.

Compilation principale, gameTest et tests réussies ; **169 tests JUnit, 46 suites, zéro échec/erreur**. Les nouveaux tests couvrent les objectifs tactiques bornés des douze boss, les faces/normales/rotations/budget de carrosserie, les 72 variantes de géométrie d'outposts, les accès et escaliers, le codec et la désactivation de génération. Le premier passage de 167 tests avait détecté l'entrée de Mustafar obstruée : décor retiré du couloir central, preuve de l'échec conservée. Ces tests ne certifient pas un rendu natif.

Audit du JAR réussi : douze atlas 128px, ressources, mixins et absence de harnais distribué contrôlés. Le JAR installé **5F600FFA…** a démarré deux fois en serveur dédié (PID 6016 et 7540), sauvegardes/reprise et oracle natif réussis, deux sorties normales 0. Le contrôle d'archivage a d'abord refusé de remplacer l'ancien 1.2 : sa copie exacte issue de `dist/` a été archivée par SHA avant reprise, sans suppression. Après ces boots, seule une allocation temporaire par face a été retirée du renderer client : le delta strict vers **72D46493…** contient uniquement `client/SpeederHullRenderer.class`. Toutes les ressources et classes serveur sont identiques aux boots observés.

Preuves : `docs/validation/global-redesign/` (`junit.json`, `artifact.json`, `installed-result.json`, `installed-oracle.json`, `installed-delta.json`, premier échec). Les profils de jeu précédents ne sont pas présentés comme une validation de 1.3.

## Campagne RG-05 restante — objectif toujours actif

1. Préparer une nouvelle copie de sauvegarde avancée, avec vérification SHA de la source ; démarrer le candidat figé et des profils clients neufs sur écran 3. Conserver les anciens profils et les prises ratées.
2. Photographier les douze boss, les sept PNJ et les véhicules en face/profil/trois-quarts, jour/nuit et détails. Contrôler UV, transparence, clipping, accessoires, animation et cohérence garage/monde ; tester trois tailles de véhicules et des rotations atypiques. Les pièces ne doivent pas sembler flotter.
3. Vérifier les ateliers et cartes HUD à plusieurs tailles GUI, au clavier, en contraste élevé et mouvements réduits. Contrôler les messages longs FR/EN et la conservation des actions/aperçus.
4. Générer réellement de nouveaux terrains dans les six dimensions et repérer chaque nouvelle architecture dans sa génération naturelle. Mesurer le coût, tester accès/appuis/absence de blocs flottants et préserver les zones d'arrivée/structures. Les géométries posées artificiellement pour photographier ne suffiront pas à valider la génération.
5. Jouer les douze combats et trois phases, observer esquives/parades/contrôles et nouvelles distances à deux clients ; vérifier reprises, gains uniques, déconnexion et charge. Terminer le passage solo restant sur six mondes. Regrouper les défauts constatés, corriger, puis reprendre seulement les vérifications concernées.

**Ni qualité graphique finale, ni amélioration du plaisir de combat, ni livraison 1.3 ne sont encore déclarées validées.** La suite doit partir de ce candidat et de ce périmètre complet, pas réduire l'objectif aux tests techniques déjà verts.
