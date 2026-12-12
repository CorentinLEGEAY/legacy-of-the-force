# Refonte globale — boss, habitants, mondes, speeders et interfaces

## État courant après RG38/RG39 — 12 décembre 2026

**Lot graphique intégré ; candidat de développement37FEEF6065D4C63767030578470CBAF68BB8E602CCBEA9735CA02C6965B0584F.** Douze costumes et sept métiers, silhouettes/assemblages articulés, HUD de combat plus étroit et retours répétitifs condensés. Les carrosseries, reliefs et six architectures des lots précédents restent intégrés. [Bilan avec preuves et limites](validation/global-redesign/BILAN_RG35_RG39.md).

181JUnit verts,1770sorties préparées identiques au JAR/255classes de harnais exclues ;12combats/deux clients/six planètes sur le même candidat,72captures et18arrêts normaux0. JAR installé : deux démarrages/reprise verts. Solo Ilum actuel puis réouverture dans nouvelle JVM : progression/inventaire/journaux conservés, deux arrêts0. Les vues des costumes, du HUD anglais et du HUD français échelle3 ont été consultées. Galerie29images originales actualisée, archives des défauts et des reprises conservées.

Appréciation artistique humaine, confort prolongé, narration et autres tailles/profils restent explicitement à examiner dans la procédure manuelle. Cela ne déclare ni aventure continue depuis zéro, ni validation globale P0–P7, ni version finale1.3 ; les JAR de `dist/` restent conservés. Le blocage historique d'arrêt RG15b reste sans cause racine établie.

## Checkpoint RG37 / campagne RG38 — 12 décembre 2026

Candidat **37FEEF6065D4C63767030578470CBAF68BB8E602CCBEA9735CA02C6965B0584F**,181JUnit verts et1770sorties préparées identiques. Les cartes Force/sabre/boss gardent un tiers central libre et une largeur160GUImaximum ; le HUD compact montre posture/forme. Le bandeau d'endurance est condensé seulement si ces informations viennent réellement d'être rendues. Les replis narration/HUD masqué/faible hauteur sont documentés et restent à contrôler manuellement.

Ilum RG37 : deux combats/deux clients, phases et signatures, récompenses exactes, trois arrêts normaux0 et entrées figées. Captures inspectées, costumes animés et centre du HUD dégagé ; archive `combat-rg37/`, galerie29images sans retouche. Le delta vers1011… comporte14classes client uniquement. Campagne RG38 des cinq autres planètes en cours sur le même candidat ; résultats non anticipés. Cela ne déclare ni appréciation artistique humaine, ni aventure continue, ni livraison finale1.3.

## Lot artistique RG35/RG35b — 12 décembre 2026

Le candidat corrigé **90C75C76A7D46003E55FE24D04F6F91903047E3BAF34713F94D1196BFD8AA962** contient une seconde construction des douze costumes de boss et des sept métiers : silhouettes, volumes assemblés, équipements, tissus articulés et poignées mécaniques. Les atlas originaux restent inchangés. Le bandeau répétitif de confirmation de coup est condensé seulement lorsque la carte de sabre est effectivement affichée ; narration et messages d'erreur sont conservés.

Build et compilation GameTest réussis,181JUnit ; audit du JAR :1770sorties préparées identiques,255classes de harnais exclues. Cinquante portraits natifs RG35 inspectés sur écran3 ; raccords des bois d'Endor/halo de Jedha corrigés puis six vues RG35b inspectées. Deux clients de revue et leurs serveurs arrêtés normalement0, toutes dimensions sauvées. Archives `native-rg35/` et `native-rg35b/`, galerie27captures sans retouche. Le delta strict vers1011… concerne seulement13classes client, sans changement des ressources ni règles autoritaires. Les preuves de combat précédentes portent sur le checkpoint1011A240… : solo/relecture RG32, coin de projectiles natif RG32n, serveur installé RG32p et deux clients Ilum RG34. Elles ne constituent pas encore une revue des animations RG35. La reprise de combat Ilum RG36 est la prochaine vérification. Les six marches RG29 et combats Dagobah/Jedha RG30 restent identifiés par leurs candidats d'origine.

## État historique après RG29/RG30 — 12 décembre 2026

Le candidat de ce checkpoint était **1.3.0-dev / D89605892EBC567E5CB4D8ADD57CB4DB892047EAFFA954CA4AEFC7D10F32015A**. Les rubriques suivantes conservent l'historique des lots, leurs échecs et leurs reprises.

| Domaine | Preuve acquise | Limite |
|---|---|---|
| Build |179JUnit verts, JAR/1766sorties préparées identiques,254classes de harnais exclues | Les178GameTests standards précédents précèdent les derniers changements de HUD/accès |
| Mondes | Six nouveaux sites version3 générés naturellement, six parcours aller-retour réels et blocs sauvegardés vérifiés, archive `validation/global-redesign/walk-rg29/` | Placement/santé/équipement initiaux préparés ; pas un voyage payé continu |
| Boss | Dagobah/Jedha : quatre combats réels avec deux sockets, deux contributeurs et récompenses exactes, archive `validation/global-redesign/combat-rg30/` | Les quatre autres paires RG26 utilisent le candidat précédent A941… |
| Speeders | Duo/Cargo : deux passagers, conduite, permissions et relecture exacte, archive `validation/global-redesign/fleet-rg25/` | Candidat précédent A941… ; confort tous terrains et appréciation artistique distincts |
| Interface | Cartes Force/sabre bornées à180pixels GUI ; télégraphe à droite ; captures de combat RG30 à1280×720/échelle3 | Bandeau natif de confirmation de coup encore visible ; pas une approbation artistique finale |
| JAR installé | Deux JVM NeoForge autonomes, arrêts0, sauvegarde/écoulement d'eau et chargement d'Ilum, archive `validation/global-redesign/packaged-rg29/` | Ce contrôle dédié n'est pas une aventure client complète |

Solo puis réouverture de la sauvegarde en cours de collecte RG31, résultats non anticipés. Le blocage historique d'arrêt RG15b reste sans cause racine établie ; les nouveaux arrêts réussis ne l'effacent pas. La galerie web distingue portraits de revue, conduite, marche et combats réels, avec sources et empreintes des images originales. Aucun JAR1.3 de livraison déclaré final ni remplacement des versions stables dans `dist/`.

## Lot RG25 — historique du développement avant sa campagne

La distance d’engagement tient compte de la portée de l’attaque directe ; les zones ciblées au sol gardent leur portée de lancement. Les attaques attendues ne sont plus sautées pendant l’approche ou la recharge d’énergie. Givre/Ermite alternent posture proche et phase de Force distante. Le HUD speeder partage les panneaux holographiques et affiche le rôle et la vraie occupation, sans «1place» figée. L’arrêt après descente devient un zéro numérique stable pour la sauvegarde ; aucune tolérance de récupération ajoutée.179JUnit verts ; la nouvelle matrice, les conduites à deux/relectures, puis sockets/solo doivent encore valider cet état. Les captures de Cargo RG24 prouvent une conduite native, mais sa relecture restait rouge ; pas d’approbation artistique finale sur une simple vue arrière.

## Correction de combat RG22 — développement

Avant de verrouiller une attaque, un participant visible passe avant un joueur plus proche caché. Le Givre adopte une distance cohérente avec chaque phase : duel proche, salves à distance, nova proche. Navigation et approche utilisent les mêmes réglages existants ; aucune visée engagée n'est modifiée.178JUnit et178GameTests standards passent ; scène dédiée de visibilité valide et les deux combats contrôlés d'Ilum passent dans la campagne RG22e en cours. Les dix autres combats, les sockets réels et les nouvelles conduites restent à collecter. La flotte dispose d'un scénario natif ciblé et d'un oracle de relecture, sans résultat anticipé.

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

## Première revue native RG-10 — défauts constatés et corrections regroupées

Client 14868 sur écran 3 : 50 portraits natifs, douze boss en trois vues et sept PNJ en deux vues. Le premier prototype de véhicule orientait tous ses modules à 90°, rejet légitime de propulsion par la validation native ; le collecteur initial a ensuite terminé en erreur de marqueur (sortie −1), sans crash GLFW revendiqué. La reprise 11040 a produit trois vraies vues du petit véhicule ; le prototype moyen a été rejeté pour manque de portance. Ce second collecteur a conservé l'interruption puis fermé normalement 0. Aucun de ces passages n'est présenté comme une campagne complète réussie. Les prototypes corrigés conservent les contraintes de production et ajoutent de vrais modules de sustentation si nécessaire.

Ces images montrent des défauts réels : visière sombre couvrant les yeux, lames pointant vers la caméra à peine visibles et équipements du véhicule encore perchés sur des supports fins. Corrections développées : yeux et masques séparés, détails faciaux et agrafes, pose de garde oblique, volumes de carrosserie reliant le pont aux équipements supérieurs. Les sept PNJ ne changent pas après ces corrections : leurs portraits restent liés au candidat initial et le delta vérifie leurs classes/textures inchangées.

Génération native avec le serveur 21548, seed 20261202 : recherche de 128 chunks par monde, arrêt à 74 sur Dagobah où le refuge est reconnu exactement (145 blocs, variante 0, rotation 2, chunk 105/100, Y67). Aucun outpost trouvé sur les cinq autres zones échantillonnées ; pas de réussite inventée. Deux obstacles de placement ont été identifiés : sa propre flore décorative était considérée comme obstruction et une fondation exigeant moins de quatre blocs de dénivelé s'adaptait mal au terrain. Correction : accepter les quatre décorations ordinaires de la même passe, ancrer l'entrée à la surface et terrasser uniquement roche/sol ordinaires de nouveaux chunks, dans une profondeur configurable 1–16 (défaut 8). Troncs, minerais, cristaux rares, fluides hors pilotis et conteneurs restent des obstacles ; les réservations de structures sont conservées. Les entrées ont de vrais raccords au sol. Nouvelle recherche naturelle indispensable pour valider cette correction.

Preuves originales (53 PNG non retouchés, observations, interruptions et six recherches) dans `validation/global-redesign/native-rg10/`. Copie sous verrou : 48 fichiers hors `session.lock`, source avancée revérifiée byte-identique. Les deux serveurs de revue ont été arrêtés normalement après sauvegarde. Ces photos de sujets immobiles ne prouvent pas les combats. Les corrections suivantes doivent faire l'objet d'une nouvelle collecte ; elles ne rendent pas les premières images rétroactivement valides.

## RG-11 — reprise ciblée et deuxième correction de placement

Le candidat CC9E8113… a produit 36 vues des boss corrigés et neuf vues des trois véhicules, tous prototypes validés au préalable. Le premier écran RPG a été capturé, mais la scène de test passait de spectateur à survie à Y120,8, dans le sol de la plateforme : chute du personnage puis déconnexion anti-vol. La capture montre réellement le menu, mais ne valide pas cette transition ni l'ensemble de la collecte. Le client a été fermé normalement ; correction du seul harnais à Y121 avec vérification du support natif. Aucun réglage anti-vol de production désactivé.

Ilum, Tatooine, Endor et Jedha ont désormais des outposts reconnus dans leur génération naturelle après respectivement 24, 12, 7 et 64 chunks demandés. Mustafar et Dagobah restent sans résultat dans les zones étendues de 256 chunks. L'inspection des générateurs montre qu'ils pouvaient encore placer un cône ou un tronc dans leurs propres sites candidats ; la réservation déterministe est étendue à ces deux générateurs. Les basaltes polis, magma et obsidienne ordinaires peuvent être terrassés en génération neuve, sans toucher aux minerais/objets rares ni aux réservations de structures. Ces derniers changements sont compilés, tests unitaires verts ; nouvelle génération naturelle encore nécessaire.

Le candidat suivant est 254B41DC53E40FCF730458439689A2B79ABF5C4D98E19AE3F458C5FF4396032C. Les changements de production depuis les 45 vues corrigées concernent seulement la génération ; les classes et textures de personnages/véhicules sont conservées. Reprendre uniquement menus et génération, puis la campagne réelle de combats. Aucun résultat de rendu, génération ou gameplay non observé n'est anticipé.

## RG-12 — six lieux naturels et interfaces collectés

Huit vues natives de quatre menus, deux échelles, vérification du support réel : collecte complète. Six recherches natives avec décalage 256 trouvent chacune un lieu exact ; visite photographique sans collage. Les six images ont été inspectées : styles distincts, mais silhouettes encore simples et accès parfois peu lisibles contre le relief. Les véhicules restent trop rectilignes pour déclarer la finition acquise. Le statut long du garage dispose de son survol complet, mais sa ligne principale tronquée reste à améliorer.

Archives, limites et hashes : `validation/global-redesign/native-rg12/README.md`. Le candidat 8FE9C75A… ajoute seulement des diagnostics ciblés de placement, désactivés par défaut. La comparaison des ZIP confirme l'identité des classes client et ressources avec les vues CC9E8113…. Les trois clients se sont arrêtés normalement 0, le serveur a sauvegardé normalement. La persistance des six sites après une nouvelle ouverture et le combat réel restent distincts. Campagne groupée `test-boss-six-planets.ps1 -Run rg13` lancée, sans résultat anticipé. RG-05 et l'objectif global ne sont pas déclarés terminés.

Relecture des régions arrêtées : 1265 blocs attendus conformes ; détails et commande reproductible dans l'archive. Nouvelle galerie de développement `website/redesign.html` : 11 PNG originaux, provenance et limites explicites, affichage navigateur et liens contrôlés. Aucun déploiement public.

## Reprise après collecte RG13 — plan de correction, non réalisé

Laisser `scripts/test-boss-six-planets.ps1 -Run rg13` collecter les six paires avant de corriger les cas rouges. Le résultat partiel et les journaux sont dans `.tools/boss-six-rg13/`, les mondes `run-boss-rg1301` à `run-boss-rg1306`. Ne pas relancer un second serveur sur le même port ni superposer des clients supplémentaires. Le premier cas Ilum est rouge : contribution finale d'un acteur âgée de 627 ticks pour une limite native de 600, malgré ses 177,99 dégâts cumulés. Aucun assouplissement de la règle de récompense. Examiner la poursuite du harnais : sa restriction circulaire de rayon 3,4 peut le retenir alors que le boss utilise les coins de l'arène carrée. Fichier probable : `src/gameTest/java/com/legacyoftheforce/client/BossNetworkClientDriver.java`. La comparaison avec les autres cas doit précéder la correction et sa reprise ciblée.

Tranche artistique suivante, à regrouper avant une nouvelle collecte :

- `client/SpeederHullGeometry.java`, générateurs des modèles et fixture de revue : obtenir une silhouette longitudinale cohérente, car les exemples actuels s'allongent transversalement sur X tandis que le pilote regarde selon Z ; conserver les cellules, rotations, coûts et sauvegardes des plans existants. Photographier aussi le vrai plan de départ, pas seulement des prototypes étendus. Éviter les grands raccords verticaux uniformes qui masquent la mécanique.
- `client/SpeederGarageScreen.java` et traductions FR/EN : mieux hiérarchiser l'état du brouillon et les actions, rendre les libellés essentiels lisibles sans attendre leur défilement. Le texte complet est déjà accessible au survol ; ne pas le supprimer.
- `planets/PlanetOutpostGeometry.java`, `AlienLandscapeFeature.java` : enrichir les silhouettes et les accès des sites observés, préserver le préflight atomique, les réservations et les obstacles rares. Les nénuphars ordinaires de Dagobah peuvent encore provoquer des refus ; ne pas généraliser l'autorisation aux fluides ou végétaux rares. Tester une entrée à pied avant de déclarer les structures accessibles.

Ces points sont des travaux restants, pas des réalisations validées. La prochaine collecte devra cibler les visuels effectivement modifiés ; les portraits inchangés ne nécessitent pas une troisième campagne identique. Solo, combats, nouvelle ouverture de sauvegarde et JAR installé restent des validations distinctes.

## RG-14 — deuxième passe de carrosserie et lisibilité développée

Les deux premiers points du plan ci-dessus ont leur implémentation, encore sans nouvelle approbation visuelle : raccords inclinés plutôt que grandes colonnes pleines, proue et jupes suivant les cellules exposées ; libellés courts du garage en FR/EN, état regroupé en bandeau, descriptions complètes conservées. Les exemples artistiques suivent désormais leur orientation de pilotage et incluent le véritable plan de départ. Le harnais ajoute une mesure réelle des libellés avec la police du jeu. Les trois nouveaux exemples doivent être acceptés par le validateur natif avant toute photo, sans réduire la masse ni gonfler la portance arbitrairement.

Les lames des boss, qui apparaissaient comme un simple volume coloré, reçoivent un cœur clair et deux enveloppes lumineuses bornées. Intensité du halo liée au réglage local existant, aucun scintillement ajouté ni nécessité de shaderpack. L'apparence doit être vérifiée en mouvement et dans les différents profils ; la compilation ne la certifie pas.

Premier résultat natif : deux crashs Dagobah `Not building!` avec le candidat55F79493…. Correction558B5E4F… : terminer la passe du cœur avant d'acquérir le buffer translucide. Les tests unitaires ne couvraient pas ce chemin graphique. Traces complètes dans `validation/global-redesign/combat-rg13/`. La collecte `-PolishOnly` envoie désormais `lotf_global_check` avant les photos sur la même connexion native ; vérifier aussi le marqueur serveur `LOTF_GLOBAL_PROTOTYPES_VALID 4`, le statut du collecteur seul n'en tient pas lieu. `-StopServerWhenDone` permet au client opérateur de demander l'arrêt normal de ce serveur de revue isolé en fin de collecte. Ces deux changements du harnais sont compilés ; résultat natif suivant non anticipé.

`build` complet, 173 JUnit/47 suites verts, audit du JAR vert. Preuves techniques : `validation/global-redesign/rg14-technical/`. Candidat 55F79493…, classes de gameplay des boss inchangées byte à byte ; les rendus client ont changé. Collecte ciblée préparée `-PolishOnly`, 28 images prévues, après fin de RG13. Les images du site continuent de documenter RG11/RG12 et ne sont pas rebaptisées en résultat RG14. Enrichissement des structures, parcours de leurs entrées, solo, reprises et nouvelle distribution restent ouverts.

### Résultat de la reprise RG14b

Candidat301CCC1F…, rendu radial partagé avec les sabres joueurs : 28captures originales, aucun crash, préflight des quatre plans vert, client/serveur arrêtés normalement. Archive `validation/global-redesign/native-rg14b/`. Le collecteur garde26contextes verts et2rouges : deux libellés FR du garage dépassent leur budget de4/2px. Ils sont raccourcis dans les sources, pas encore revérifiés en jeu. Les lames montrent maintenant leur cœur clair. Les véhicules restent insuffisants : les exemples élèvent inutilement leurs moteurs/batteries et le grand modèle demeure une plateforme transversale. Ne pas confondre le préflight technique et la finition.

### Prochaine tranche de développement regroupée

Priorité réelle, avant une nouvelle campagne graphique : ajouter un modèle de véhicule bas accessible dans le garage, pas uniquement un meilleur exemple du harnais. Conserver le plan de départ à quatre pièces, les plans enregistrés, les matériaux réels, la grille et ses limites. Fichiers à examiner : `speeder/SpeederGarageMenu.java`, `speeder/SpeederContent.java`, nouveau catalogue/fabrique de modèles, `client/SpeederGarageScreen.java` et traductions. Le modèle bas doit placer les équipements au même niveau que le châssis lorsque leurs connecteurs et prises d'air le permettent ; aucun rabais arbitraire de masse, portance ou coût pour rendre le dessin valide. Ajouter un vrai chargement de brouillon via les contrôles serveur existants et le vérifier ensuite avec fabrication/conduite.

Regrouper avec l'enrichissement des six architectures (`PlanetOutpostGeometry`, placement/entrées dans `AlienLandscapeFeature`) et une meilleure hiérarchie du profil (`SkillScreen`, projections en lecture seule). Puis compilation/tests de ce lot et nouvelle campagne ciblée. Le harnais réseau corrigé sera exercé sur les cinq paires rouges/manquantes, Tatooine verte conservée et réconciliée par l'agrégateur existant. Ne pas rouvrir cinq fois les mêmes menus pour des corrections de texte isolées.

### RG15 — implémentation du lot regroupé

Moto basse de production via `SpeederDesigns` et action native68, dialogue réel accessible dans le garage ; sauvegarde, matériaux et valeurs du catalogue inchangés. Huit pièces dans une grille3×3×3 compatible LIGHT, pilote seul en hauteur. Version2 des six architectures : voûte glaciaire, auvents désertiques, toits de passerelles forestières, cheminées et escalier volcanique, refuge sur pilotis couvert, second portique de Jedha. Approches de trois blocs, parcours dégagé et fondations contrôlées. Placement désormais limité au contexte natif `WorldGenRegion`, y compris contre `/place feature` sur un monde existant. Profil énergie/alignement en deux cartes lisibles avec repli pour petite fenêtre et narration.

Build complet et176 JUnit verts ; 174 GameTests natifs requis verts après le garde de génération. Preuves `validation/global-redesign/rg15-technical/`. Nouvelle campagne graphique ciblée11contextes (moto/trois angles et profil/garage/modèles/moto chargée aux échelles2/3), puis six recherches naturelles version2 à exécuter. Ne pas réutiliser les1265blocs version1 comme validation de ces architectures. Aucun résultat visuel, conduite, marche aux entrées ou campagne réseau anticipé ; grands véhicules toujours à reprendre.

### Résultats RG15 / RG15b / RG15c

RG15 :11captures, dialogue flouté et siège trop massif ; correction groupée de deux écrans/deux modèles, sans autre delta du JAR. RG15b :17captures, dialogue net, vraie moto chargée, largeurs garage vertes ; Dagobah masquée par du feuillage et arrêt serveur bloqué dans le déchargement des chunks, terminaison forcée documentée. Ne pas transformer le JSON technique17/17 en approbation visuelle ou arrêt propre.

RG15c : six vues dégagées orientées vers les entrées, aucune retouche/pose artificielle. Relecture native des1773blocs et des hauteurs libres sur le monde sauvegardé, puis client/serveur0 et sauvegarde des dimensions. Une attente de400ticks avant arrêt laisse la boucle normale traiter ses tâches ; cause du blocage précédent encore ouverte. Archives originales séparées et hashes. Galerie web actualisée,13PNG provenant de leurs campagnes réelles. RG16 exerce ensuite les cinq paires réseau rouges/manquantes avec le harnais de poursuite corrigé ; pas de résultat global anticipé.

## Flotte RG19 — 12 décembre 2026

Les modèles Duo12 et Cargo17 sont désormais les compositions de production réelles, avec deux places et trois caisses pour le Cargo. Le garage propose quatre choix.177JUnit/178GameTests verts (menus, sauvegardes et paiements réels), puis12vues natives avec arrêt client/serveur propre. Galerie de15captures, preuves `validation/global-redesign/native-rg19/` et `rg19-technical/`. La revue immobile ne valide ni le confort à deux ni la conduite. Mustafar RG20 passe les deux combats réseau ; Ilum reste rouge sur l’interaction glace et sa reprise ciblée RG21 est en cours.
