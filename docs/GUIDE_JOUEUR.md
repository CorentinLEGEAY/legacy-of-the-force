# Guide joueur — version 1.1.0

Ce guide accompagne le [JAR1.1.0 installable](../dist/legacyoftheforce-1.1.0.jar) pour Minecraft1.21.1/Java21/NeoForge21.1.265. Consultez le [rapport de livraison](12_RAPPORT_LIVRAISON_V1.md) pour les preuves, les configurations et les vérifications humaines restantes. Les valeurs d'équilibrage restent configurables par le serveur. La version1.1.0 refait les modèles et matières des équipements ; recettes, progression et commandes restent compatibles avec ce guide. Les profils Vanilla/Amélioré/Cinématographique règlent les reflets. [Captures et détails](13_REFONTE_VISUELLE_ITEMS.md).

## Commencer en survie

Installez la même version du mod et de NeoForge sur le client et le serveur : voir [Installation](INSTALLATION.md). Le monde principal reste l’Overworld vanilla. Les recettes du mod relient fer, cuivre, redstone, quartz et composants de base ; utilisez le livre de recettes. Le premier terminal et le premier speeder ne demandent pas de cristal de sabre. Les commandes de débogage ne sont pas un moyen de progression normal.

1. Développez votre équipement vanilla et construisez un terminal galactique ainsi qu’une zone de départ libre.
2. Fabriquez une carte de coordonnées, des cellules énergétiques et votre équipement d’expédition. Les cartes des six destinations ont des recettes ; les coordonnées ne s’apprennent pas en sélectionnant simplement une planète.
3. Dans le terminal, sélectionnez une destination puis **Décoder**. Une planète inconnue masque ses détails. Une destination chargée et connue propose **Départ**, puis **Confirmer** sous dix secondes. Le devis inclut la réserve de retour lorsqu’elle est nécessaire ; le serveur contrôle le stock au moment du paiement.
4. Explorez, récoltez les ressources et revenez au terminal. **Retour**, puis confirmation, utilise votre réservation et le point de départ conservé. Si celui-ci est dangereux, le serveur recherche une arrivée sûre et peut employer le secours prévu. Gardez une zone libre autour de vos terminaux.
5. Assemblez votre équipement et poursuivez les expéditions, enseignements facultatifs et combats. Le journal aide à suivre les découvertes sans remplacer les preuves de fabrication ou de victoire.

Sélectionner une carte ne déclenche jamais un voyage. Les refus indiquent notamment une destination inconnue, un paiement insuffisant, un combat récent, une arrivée dangereuse ou une opération à reprendre. En cas d’incertitude de stockage, ne jetez pas les objets : conservez le monde et faites corriger la cause par l’administrateur.

## Force et progression

Dernier lot de développement, encore non vérifié en jeu : **Bouclier de débris**, pouvoir commun de niveau35 après Réflexes. Maintenez un vrai bloc ou groupe, sélectionnez ce pouvoir puis lancez-le (**K/O** ou `/lotf force power debris_shield`). Placez les blocs sur la trajectoire des flèches hostiles : la protection dépend de leur forme et position réelles. Elle a une durée, des charges et un coût par interception ; le maintien des blocs consomme toujours sa propre énergie. Elle ne protège pas des explosifs, des tirs de joueurs ou des objets récupérables. L'arbre et la page Pratique disposent désormais de pages sur les petits écrans ; les prérequis restent lisibles au survol des compétences.

La progression va du niveau1 au niveau100. L’XP et les points viennent du serveur ; les usages significatifs développent la maîtrise des pouvoirs. L’alignement est compris entre−100 et+100 : tuer volontairement un passif applique−0,1, un hostile+0,1, un boss Jedi−25 et un boss Sith+25, sous réserve d’attribution et d’éligibilité. Les morts automatiques et répétitions de fermes ne constituent pas une source garantie d’XP.

**I** ouvre l’arbre. Les branches communes, lumineuses et obscures montrent prérequis, points et état. La page **Pratique** présente les actions primitives et leur maîtrise. Un pouvoir appris devenu incompatible avec votre orientation reste acquis mais temporairement inactif ; ce statut est indiqué dans l’arbre et le profil. Le serveur décide de chaque apprentissage et de chaque dépense d’énergie.

**Profil** ouvre une page paginée : niveau, points, alignement, XP du niveau et totale gagnée, énergie actuelle/maximale, orientation et capacités. La commande `/lotf profile menu` ouvre directement cette page ; `/lotf profile` conserve le résumé dans le chat. Le raccourci de profil est à assigner dans les contrôles. Le bouton **Journal : cristaux et holocrons** ouvre le journal serveur, également accessible par `/lotf journal`.

Le HUD général indique le pouvoir sélectionné et les touches de sélection/lancement. Assignez **Inspecter avec la Force** dans les contrôles, puis maintenez cette touche pour demander un aperçu serveur de la cible visée ; accroupissez-vous en même temps pour inspecter un groupe de blocs connectés. L’inspection ne saisit rien et ne dépense aucune énergie. Elle présente la prise d’objet/bloc/groupe, la poussée pour un mob et la stabilisation pour un véhicule : ce n’est pas un devis de chaque pouvoir offensif. Le maintien réel affiche automatiquement son contexte, sans garder la touche d’inspection enfoncée.

Le réticule et le panneau distinguent [+] et [!], quantité, masse, portée et coût initial ou débit par seconde. Un maintien déjà prépayé n’annonce pas un nouveau paiement. Le prix reste indicatif : cible, énergie et droits sont revérifiés lors de l’action. Un groupe refusé peut montrer seulement la portion inspectée avant la limite. Sans projection récente, l’interface attend le serveur au lieu d’affirmer que la cible est autorisée. Avec peu de place sous les barres de boss, les détails secondaires du panneau cèdent la place aux éléments essentiels et au HUD vanilla. Ce nouveau HUD attend la campagne finale.

Pour la télékinésie, visez sans obstacle puis utilisez **V** pour prendre/déposer ; **G** annule et restitue. Les objets lâchés peuvent être attirés dès le début. Les classes de blocs, portées, groupes, coûts et masses dépendent de la progression et de la configuration. Les conteneurs et blocs interdits ne deviennent pas transportables avec un niveau plus élevé. Une prise conserve les règles de protection et ne donne pas un nouvel exemplaire du bloc.

Nouveau lot de contrôles, en attente de la campagne finale : assignez **Rapprocher** et **Éloigner** pour régler la distance d'un bloc ou groupe maintenu. Vous pouvez aussi maintenir **Inspecter avec la Force** et utiliser la molette : haut éloigne, bas rapproche, sans changer de case de hotbar. Les commandes `/lotf force nearer` et `/lotf force farther` font la même demande. La portée et les obstacles restent contraignants ; une distance demandée peut être inaccessible. Ces actions ne règlent pas la distance des mobs ou véhicules et ne redirigent pas un groupe déjà projeté.

| Action | Raccourci initial |
|---|---|
| Prendre/déposer, annuler | V, G |
| Pousser / attirer un mob | R / H |
| Pouvoir suivant / lancer | K / O |
| Arbre / profil | I / à assigner |
| Parade / posture / riposte | B / Y / M |
| Esquive arrière | Alt gauche |
| Stabiliser / freiner un speeder vide | J / N |
| Inspection, groupe, rotation, projection de blocs, autres esquives | À assigner |

Les contrôles Minecraft sont reconfigurables, notamment en cas de conflit avec un autre mod. Les actions de Force sur véhicule exigent les niveaux, permissions, portée et masse autorisés ; une monture occupée n’est pas une cible libre.

## Sabres et cristaux

Un circuit à0 d'état empêche l'allumage : réparez le sabre à l'atelier. Le dernier lot ajoute une indication de maintenance dans le tooltip et au clic droit ; ce nouveau libellé attend la vérification finale. Le cristal reste serti avec la même identité.

Fabriquez un établi et les familles de pièces requises : poignée, émetteur, col, interrupteur, circuit et pommeau ; le cristal est serti séparément. Choisissez les variantes et le type connu. Le devis et les statistiques sont projetés par le serveur. **Assembler** demande un curseur libre et les matériaux annoncés ; son précontrôle client ne réserve pas votre stock et le serveur recalcule tout.

Un sabre sans cristal est une poignée. Tenez-le en main principale à l’établi, puis utilisez **Cristal** : la main secondaire est prioritaire, sinon le cristal disponible de l’inventaire principal. Un échange restitue l’ancien cristal avec son identité. Le clic droit allume/éteint la lame. Les cinq types et les compatibilités de pièces/enseignements sont indiqués par l’atelier ; un choix indisponible ne peut pas être contourné par l’aperçu.

**Finitions** propose les zones de matériaux, teintes et gravures. Prévisualiser est gratuit ; fabriquer ou appliquer sur le sabre tenu consomme le prix annoncé. La couleur de la lame dépend du cristal. La vue3D permet rotation et zoom, puis retour au même atelier. L’aperçu ne possède aucun objet réel et ne change ni dégâts ni portée.

Les cristaux rares proviennent des expéditions. Leur tooltip précise origine, qualités, identité, lien et état naturel/corrompu/purifié. **Lier** démarre l’éveil avec les matières demandées ; pratique, découvertes et sanctuaires/victoires éligibles soutiennent ensuite les paliers supérieurs. Les rituels de corruption/purification et leurs conditions sont affichés par l’atelier. L’analyseur permet de consulter un cristal sans en créer un autre.

Le HUD de sabre montre l’état des lames, l’endurance, la posture et la forme, puis les délais d’attaque/parade, la fenêtre de riposte et le cristal/état mécanique. Les valeurs viennent du serveur ; les secondes précédées de ~ sont une aide visuelle. Une recharge positive n’est annoncée disponible qu’après confirmation serveur. Une fenêtre dont la projection est devenue trop ancienne indique son actualisation. Le sabre secondaire est identifié séparément ; sa présence n’accorde pas à elle seule une technique à deux armes. En petite fenêtre, les informations secondaires cèdent la place aux fenêtres de combat et aux barres vanilla.

En combat, utilisez les attaques vanilla avec une lame active et une recharge suffisante. Parade, postures, riposte et esquives partagent des contraintes d’endurance et de délai. Une parade n’est pas une protection universelle : angle, type de dommage et fenêtre comptent. Les tooltips et messages de refus explicitent les conditions.

## Présenter un cristal ou un sabre

La **Vitrine d’équipement** complète l’analyseur : six lingots de fer, une vitre, un quartz et une redstone donnent le support. Son menu natif comporte27emplacements ; le premier présente dans le monde un cristal identifié ou une poignée de sabre. Les autres emplacements servent au rangement et ne sont pas projetés publiquement. Déposez et reprenez manuellement vos objets dans ce menu, avec les mêmes droits et contrôles de stockage que les coffres adaptés.

Accroupissez-vous et interagissez avec la vitrine, main vide, pour examiner les propriétés du cristal présenté, y compris lorsqu’il est serti dans le sabre. L’analyseur reste utile pour consulter le cristal tenu sans le déposer. La vitrine montre la poignée du sabre ; elle ne commande pas son activation.

Videz la vitrine avant de la retirer. Son contenu bloque le démontage, les explosions et la destruction par créatures ; les pistons ne la déplacent pas. Une transaction en attente ou un format inconnu conserve le contenu et refuse l’accès ; ne supprimez pas les journaux pour forcer une ouverture. Les transferts rares automatisés restent interdits. Ce nouveau support, son rendu et son parcours de sauvegarde sont codés mais attendent la campagne finale.

## Speeders

Dans la **branche de développement1.3 uniquement**, **Modèles** propose Base (4pièces), Moto basse (8pièces), Transport duo (12pièces/deux places) et Cargaison (17pièces/deux places/trois caisses). Les équipements restent au niveau du châssis, les sièges au-dessus. Charger remplace le brouillon non enregistré ; **Enregistrer** conserve le résultat sur votre papier et **Créer** exige toutes les pièces réelles. La finition graphique et la conduite de ces derniers modèles sont encore en validation. Ces nouveautés ne sont pas incluses dans le JAR1.1 lié en tête de ce guide.

Dernier lot, non encore vérifié en jeu : **Enregistrer** conserve aussi le modèle dans une archive personnelle (16modèles par défaut, réglable par le serveur). **Plans** ouvre sa liste dans le chat ; un brouillon non enregistré demande un second clic pour être abandonné. Ouvrez le chat pour cliquer sur Charger/Oublier, puis validez la commande proposée avec Entrée. Commandes : `/lotf speeder plans list`, `save`, `load <id>`, `forget <id>` puis sa confirmation. Sauvegarde/chargement exigent un garage accessible ; charger demande un plan physique en main et conserve son identité. L'archive stocke vos modèles sans matériaux ; construire le véhicule reste payant. Oublier libère une place personnelle après confirmation et laisse les plans physiques disponibles.

Fabriquez un garage et un plan papier. Tenez le plan, ouvrez le garage, chargez **Base** ou composez les couches de la grille. Un châssis, un moteur, une batterie et un pilote reliés sont nécessaires. Ajoutez stabilisateurs, sièges et autres modules compatibles avec les tailles, masses et capacités autorisées. Les diagnostics signalent notamment les modules détachés, sièges bloqués et obstacles à la propulsion.

**Aperçu3D** montre le plan entier, centre de masse et propulsion. La comparaison présente les statistiques serveur par rapport au premier plan valide de la session ; un signal local favorable ne garantit pas la fabrication. Les peintures ont quatre zones et des motifs. Le nom est limité à40caractères sûrs : validez le nom, puis **Enregistrer** pour conserver le brouillon sur le même papier. Fermer sans enregistrer abandonne le brouillon.

**Créer** consomme les pièces réelles et exige une place libre autour du garage. Le plan reste réutilisable avec de nouvelles pièces. Le propriétaire monte par clic droit ; commandes de monture pour accélérer, reculer/freiner et tourner, accroupissement pour descendre. Les permissions des passagers et l’état des sièges sont contrôlés par le serveur. Le véhicule reste dans sa dimension lors d’une déconnexion.

**Diagnostic** sélectionne un véhicule possédé proche, même sans papier. Pour entretenir, videz-le, arrêtez-le et libérez le curseur. **Recharger** utilise des cellules, **Réparer** une trousse pour les pièces endommagées, **Peindre** la teinture annoncée. Une batterie pleine ou une couleur inchangée n’entraîne pas un paiement utile inventé. **Recycler**, suivi de sa confirmation, retire définitivement une épave éligible et restitue des matières selon ses pièces survivantes ; ce n’est pas un bouton de récupération gratuit d’un véhicule intact.

## Six expéditions et douze adversaires

Cette table décrit le périmètre et contient des révélations ; la carte en jeu cache les détails des destinations inconnues. Aucun guide ne fournit les coordonnées exactes d’un cristal rare.

| Destination | Biomes / cristal | Boss Jedi / Sith |
|---|---|---|
| Ilum | Glaces et cavernes / bleu | Gardien des cristaux / Seigneur du givre |
| Tatooine | Dunes et canyons / jaune | Chevalier errant / Exilé du désert |
| Endor | Forêts et ruines / vert | Gardienne de la nature / Assassin nocturne |
| Mustafar | Volcans et lave / orange | Protecteur des ruines / Seigneur des flammes |
| Dagobah | Marais et grottes / cyan | Ermite de la Force / Maître des illusions |
| Jedha | Falaises et sanctuaires / violet | Gardien du temple / Seigneur des reliques |

À proximité d’un boss, un panneau complémentaire aux barres vanilla indique phase, attaque et temps d’avertissement. En présence de plusieurs boss, il privilégie un avertissement actif puis le plus proche. Ce panneau décrit le combat observé : il n’affirme ni participation ni récompense acquise. Les signaux natifs, sons et télégraphes restent présents. Les nouveaux HUD attendent leur validation en jeu dans la campagne finale.

Explorez les structures et interagissez avec les autels pour les combats. Une arène impose place, état, permissions et éligibilité ; observer une victoire ne garantit pas une récompense. Les télégraphes, fenêtres et trois phases font partie du contre-jeu. Les boss résistent aux contrôles ordinaires, avec des exceptions annoncées par leur comportement. Le loot et la progression suivent les contributions et délais individuels.

Les holocrons et guides restent facultatifs. Les PNJ peuvent proposer conseils, aide et troc confirmé ; la réputation de faction ne remplace pas l’alignement Force. Le journal distingue découvertes et accomplissements démontrés. Recevoir un sabre ou un véhicule ne prouve pas l’avoir fabriqué.

## Objets rares, sauvegardes et accessibilité

Les sabres et cristaux identifiés utilisent les transferts manuels pris en charge : inventaire, ateliers et stockages natifs adaptés, dont le coffre de l’Ender. Leurs transferts automatiques sont refusés en conservant la source ; les transformations/stockages tiers sans adapter, cadres, porte-armures et Allays ne constituent pas des stockages compatibles. Les objets ordinaires restent soumis aux mécanismes vanilla. Dans un menu Ender protégé, replacez une pile ordinaire dans votre inventaire avant de fermer si le menu le demande. Ces restrictions ne valent pas certification de tous les cas de panne : consulter le journal de validation.

En présence d’un refus de stockage, gardez les journaux et la sauvegarde entière. Ne supprimez pas les reçus, fichiers de reprise ou UUID. Une sauvegarde coordonnée inclut monde, profils, dimensions et données du mod ; voir le guide d’installation.

Dans **Mods → Legacy of the Force → Configuration**, choisissez Vanilla, Amélioré ou Cinématographique et ajustez halo, particules, détails des speeders, HUD, atmosphère, contraste et mouvement réduit. Le bouton d’accessibilité Minecraft donne accès aux sous-titres et réglages natifs. Les effets ne créent pas de lumière dynamique dans le terrain. Le placement automatique sur écran3 concerne les lancements de développement configurés, pas les installations ordinaires.


## Reconnaître les matériaux planétaires

Le lot graphique prévu distingue l’alliage d’Ilum sous forme de lingot, la silice en capsule, la résine en fragments irréguliers, la scorie sombre, l’essence en flacon et la poussière de relique dans un coffret. Les noms traduits restent la référence pour reconnaître les ressources ; les contenants dessinés ne sont pas des objets de recette supplémentaires. Ces modèles sont inclus dans le JAR de développement courant ; leur appréciation visuelle détaillée reste à effectuer en jeu.


## Lire les journaux et dialogues

Dans le prochain lot d’interface, la molette fait défiler le texte du journal, du profil et des dialogues. Sélectionnez le panneau avec Tab ou un clic pour utiliser les flèches haut/bas, Page précédente/suivante, Début et Fin. Tab permet ensuite de rejoindre les filtres ou les choix ; lire le texte ne confirme jamais un achat ou une aide. Les boutons de page restent disponibles dans le journal et le profil. Le narrateur annonce la plage de lignes et le contenu visible. Les commandes de lecture du profil et du journal ont été exercées à640×480 sur deux clients ; dialogues, autres résolutions et écoute du narrateur restent à vérifier.
