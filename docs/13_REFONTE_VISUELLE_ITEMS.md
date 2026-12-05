# Refonte réaliste des items — objectif actif

Demande du concepteur : amélioration drastique, rendu hyper réaliste des objets. Cette refonte approfondit la direction06 ; elle dépasse la finition fonctionnelle de la première livraison1.0. Aucun rendu encore non observé n'est qualifié de réussi. Le JAR1.0 dans dist/ reste la livraison précédente, pas un aperçu des nouvelles sources.

## Mini-plan et fichiers

1. Remplacer les silhouettes cubiques des pièces mécaniques par des profils tournés et chanfreinés, des buses creuses et des assemblages crédibles. Conserver les ancrages de montage, types et finitions du sabre. `scripts/generate_realistic_items.py`, `assets/legacyoftheforce/models/item/precision`, modèles de pièces et variantes de finition.
2. Créer une bibliothèque de matériaux cohérente : grain du métal, cuivre, polymère/cuir, céramique, PCB et papier. Textures originales procédurales128px sous `textures/item/precision`. Les couleurs/gravures choisies restent fonctionnelles via les indices de teinte du loader OBJ NeoForge21.1.265.
3. Donner une silhouette dédiée aux consommables et outils actuellement représentés par des icônes vanilla ; approfondir cristaux, artefacts/cartes/holocrons et modules de speeder. Chaque famille doit être reconnaissable à petite taille comme en vue rapprochée. Les stations gardent leur silhouette de bloc cohérente avec Minecraft.
4. Une fois les développements du lot terminés, campagne groupée : ressources/compilation, génération reproductible, rendu natif inventaire/main/sol/atelier pour toutes les familles, finitions et rechargement, dédié sans classe client, contrôle du coût de rendu. Corriger ensuite les défauts constatés. Les clients de développement ciblent l'écran3.

Le matériau vanilla standard n'offre pas de réflexion physique dynamique/PBR. La qualité demandée sera recherchée par la géométrie, les normales, les vrais reliefs et les matériaux ; aucune promesse de photoréalisme par un simple changement de résolution. La comparaison native avant/après et les vues rapprochées sont indispensables à la clôture.

## Développement initial

Nouveau pipeline OBJ/MTL original, sans dépendance de rendu ajoutée. Lecture de ObjModel/ObjMaterialLibrary du source JAR NeoForge21.1.265 : faces triangulaires/quadrilatérales, normales explicites, extension `neoforge_TintIndex`. Profils tournés24segments, bords usinés, canons évidés, vis à tête fendue, carte électronique et coffret d'entretien/cellule énergétique dédiés. Les données de gameplay et les points d'ancrage des six familles du sabre restent indépendants des meshes.

Le générateur a maintenant produit293modèles d'items/finitions : six familles de pièces de sabre et leurs variantes, huit cristaux à facettes de croissance, modules mécaniques de speeder, consommables, cartes/plans/carnets, holocrons, reliques et six matériaux planétaires. Les sièges déjà ajustés et les lampes conservent leurs enveloppes/métadonnées d'émission ; les matières des stations sont harmonisées. Les meshes sont mutualisés entre finitions ; leur coût natif reste à mesurer (130fichiers OBJ, environ39Mo non compressés au stade initial, avant optimisation éventuelle).

Les vues des pièces détachées GUI/sol/main gauche/main droite/fixe sont définies séparément des ancrages d'assemblage NONE. Les engravures, motifs et couleurs restent distincts ; les montages et rayons de gameplay ne sont pas recalculés d'après les meshes. Les matériaux24×128px sont entièrement originaux, sans bitmap extrait, normal map externe ni shader requis.

Sources identifiées1.1.0-dev pour éviter toute confusion avec le JAR1.0 immuable dans dist/. Nouveau contrôle `audit_obj_assets.py` : ressources réellement référencées dans le JAR, bibliothèques/matériaux/textures, indices de faces, UV d'atlas, normales finies/unitaires et winding. `check-visual-only-delta.py` doit prouver l'identité des classes de production et des données non visuelles avec la livraison1.0 ; cette preuve ne remplacera pas le rendu. Galerie locale `PrecisionItemGalleryScreen` uniquement sous gameTest, activée par `-Dlotf.validation.itemDesign=true`, commande client `/lotf_item_review`, boutons pages/contextes. Les objets affichés ne sont jamais introduits dans un inventaire serveur.

Échec d'auteur corrigé pendant le développement : largeur de chanfrein bornée trop près du quart de l'épaisseur, créant des faces dégénérées sur un PCB mince ; borne réduite au sixième. Second échec de chemin pour les motifs de speeder, noms OBJ aplatis pour garder une bibliothèque MTL voisine. Ce ne sont ni des tests Minecraft ni des succès graphiques. Génération finale293modèles effectuée ; compilation, audit du JAR, comparaison des bytes, observation native/éclairage/reload et performance toujours **NON EXÉCUTÉS** à ce point. Objectif actif, aucune qualité hyper réaliste déclarée sur la seule présence des fichiers.


## Campagne groupée dg01 — première collecte

Gel3de1195, JAR94585C5905C651350C4205223D6D615BEDDC0BF6FCD2495ADEFC5ADC95EE131C,1.1.0-dev. Six contrôles OS0 : build26s (tâche test exécutée), audit293modèles OBJ/130meshes/96510faces/1378slots de texture résolus, comparaison visuelle seulement, byte-preflight, deux boots installés8936/16788 et oracle. Les534classes de production et toutes les ressources non visuelles sont byte-identiques à1.0 ; aucun parcours RPG/Force/boss rejoué. Résultats portables sous validation/items-dg01, tentative native et qualité distinctes.

Observation dg01s1 : deux clients19156/1600, écran3 confirmé dans les logs ; galerie réellement ouverte, modèles chargés, aucun missing-model détecté sur ses échantillons. Défaut du harnais : Screen.render appelle renderBackground après le dessin des modèles, donc floute la galerie entière. Capture native INITIAL_GALLERY_BLUR.png conservée ; aucune appréciation de qualité déduite. Lecture de Screen.java épinglé, override renderBackground sans flou ajouté à la seule galerie gameTest. Compilation ciblée compileGameTestJava11s0, aucun nouveau build/JUnit/serveur installé. Deux clients fermés normalement par Alt+F4, sorties0. Serveur de la copie isolée maintenu pour reprise graphique avec de nouvelles JVM.

Préparation native : copie des49fichiers du monde run-seat-fg11s1, source intacte. Premier script interrompu sur eula.txt absent dans le profil dev, copie intégralement vérifiée puis réutilisation de l'EULA déjà acceptée du serveur installé ; aucun écrasement du monde. Premier lancement wrapper refusé par PowerShell (-I ambigu), corrigé par -GradleArguments explicite. Ces deux erreurs de préparation ne sont pas des défauts de gameplay.


## Revue native dg01s2 et corrections regroupées

Galerie corrigée réellement ouverte sur le second client :19pages GUI parcourues, puis FIXED/GROUND/main droite/main gauche de la page4. Modèles, matières et finitions visibles sans le flou précédent ; ce sont des previews natives, pas des fabrications ni des bras réellement équipés. Six images F2 brutes exportées sous validation/items-dg01/images, manifeste native-review.json. Pièces usinées/coffret/cellule plus crédibles ; aucune appréciation globale hyper réaliste anticipée.

Défauts relevés : deux caps coplanaires du pommeau conique, berceaux de moteurs détachés, reliques/grimoires trop identiques, fragment de givre beige, matières naturelles trop métalliques, argent peu distinct et cowling/gyro trop similaires. Toutes les corrections sont regroupées avant prochaine vérification : cône unique, berceaux boulonnés raccordés, profils distincts/capot formé, anneau transversal du gyroscope, glyphes d'holocrons, vrais carnets/affinités des reliques, six matières naturelles supplémentaires et argent plus clair. Cristaux : pass translucent et alpha de croissance natifs préparés après lecture de NamedRenderTypeManager de NeoForge21.1.265 ; cette translucidité reste à observer, sans réfraction/PBR prétendue. Traces PCB ajoutées.

Galerie gameTest approfondie pour la prochaine collecte : huit couleurs/états de cristaux explicites, détail d'un objet, orbite45° et métriques de240frames (CPU de soumission/FPS du jeu, pas temps GPU). Pas de contrôle caché de l'inventaire. Les matériaux et meshes du nouveau lot sont générés, mais pas encore compilés ni relus dans Minecraft.

Deux clients5100/16332 terminés0 normalement, serveur console51477 arrêté par stop puis sortie0 ;49fichiers du monde source inchangés. Cadrage du véhicule par spectateur/téléportation dans la copie, aucun nouvel assemblage payé. F3 ponctuel112 puis118FPS, cap120/VSync/1280×720/Ryzen5600X/RX6700XT, un seul client encore ouvert : observation locale, pas benchmark ni gain relatif. Les interfaces de modèle sont observées, mais vrais objets tenus/sol/reload/atelier/finitions complètes et vue rapprochée du véhicule restent à approfondir sur le candidat corrigé. Les liaisons de modules assemblés demandent une attention visuelle distincte des items isolés.

Écriture d'asset interrompue une fois par OSError22 sur grip_curved_e3.obj ; fichier non read-only, processus clients fermés et espace disque disponible vérifiés, cause système non établie. Générateur corrigé pour écrire chaque mesh partagé une seule fois par passe, ignorer les textes identiques et remplacer atomiquement les fichiers modifiés. Nouvelle génération293modèles/30matières terminée sans cette erreur ; ne pas prétendre avoir réparé un antivirus ou Windows.


## dg02 — corrections compilées, incident natif conservé

Gel8a6428b/JAR50EEE979664D54DD1E3878F52FA70F62875584F08ED47B4F602395AF641170C2. Six contrôles OS0 : build23s, audit293modèles/130meshes/99060faces/1396slots, delta purement visuel et métadonnées (534classes identiques à1.0), preflight, deux boots installés14152/19188 et oracle0. Preuves portables items-dg02 ; la réussite technique ne certifie pas le rendu.

Copie sous verrou des49fichiers du monde fg10s4-r, sabres/cristaux déjà fabriqués, niveaux100/configuration de campagne déclarés. Première lecture du lock par un second handle refusée par le verrou lui-même ; copie corrigée en lisant session.lock via son handle propriétaire, tous les octets comparés. Profil dg02s1 de siège préparé mais jamais démarré ; dg02s2 utilise la copie complète du monde avancé, sans mélange de playerdata. Difficulté peaceful et doMobSpawningfalse dans la copie pour cadrage seulement.

Serveur13816/console71189, clients9540/15908, écran3 : sabres réellement tenus en première personne observés par Computer Use, pas de capture F2 exportable avant incident. Après131,5s du premier JVM : EXCEPTION_ACCESS_VIOLATIONglfw.dll+0x101ab, sortie native−1073740791/wrapper1. La pile Java actuelle est inlinée jusque Minecraft.runTick/JNI.invokeV(J)V ; ne pas lui attribuer un caller précis non établi. Témoin expulsé pour spam ensuite, cause non établie, fermé normalement0. Serveur arrêté par stop0. Rapport natif complet conservé dans le profil, extrait/empreinte publics dans items-dg02. Aucun changement des protections réseau pour contourner ce refus.

Reprise préparée avec le même JAR, une seule nouvelle JVM et collecte applicative native Screenshot.grab (aucun screenshot synthétique ni entrée Windows injectée). Galerie complète, détails/orbite, vrais objets tenus, vrai atelier, reload, dépôt/pickup natifs d'une scorie déjà détenue, métriques et durée minimale4200ticks. Les aperçus restent distincts des vrais objets. Driver uniquement gameTest, nouvelles propriétés explicites/identité source et JAR ; compilation ciblée6s0, aucun nouveau build/JUnit/installé. Profil alternatif maxFps260/VSynctrue : d'après Minecraft1.21.1, le limiteur software n'est alors pas appelé en monde ; la cause du crash n'étant pas isolée, cette variation ne sera jamais présentée comme une réparation générale de GLFW. Collecte encore NON EXÉCUTÉE à cette écriture.


## dg02s3 — collecte native isolée réussie

Driver0d8510c, même JAR50EEE979… : client2496 terminé0 après4203ticks, serveur9880/console10703 arrêté0.40PNG1280×720 natifs,35vues de galerie plus vrais sabres tenus/atelier/sol/reprise/reload,36fenêtres de240frames. Oracle indépendant14048/code0 : tous PNG/dimensions/hashes validés,49fichiers source inchangés ; inventaires/Ender et tous composants conservés, scorie déposée/reprise1→0→1 change seulement de case5 à1. Aucun matériau accordé. FPS affichés138–145, maximum des moyennes CPU de soumission2,11244ms ; scène et profil précis, pas temps GPU ni benchmark universel. Données et40images brutes sous items-dg02/auto.

Trois détails réellement inspectés à ce point : sabre, cristal bleu et moteur haute puissance. Berceaux raccordés et modèles lisibles ; la matière métallique reste trop mate pour l'objectif. La stabilité de cette collecte alternative ne prouve pas une correction générale du crash GLFW ni la cause du spam du témoin précédent. Toutes les tentatives précédentes restent conservées.

## Mini-plan ART-02 — matière réactive et assemblage crédible

Objectif complet inchangé : rendu des items aussi proche d'objets réels que possible, pas seulement des meshes chargeables. Ajouter des normales de révolution lissées et une réponse spéculaire native des métaux, plus une réponse optique des cristaux, sans shaderpack externe obligatoire ni émission artificielle dans le noir. Trois profils existants : Vanilla sobre, Enhanced/Cinematic avec reflets. Matériaux originaux uniquement. Les données de gameplay, transactions, masse et collisions restent du serveur.

Fichiers prévus : client/PrecisionMaterialRenderTypes.java, shaders/core/precision_item.vsh et fragments/JSON precision_metal/precision_crystal ; generate_realistic_items.py pour normales/surfaces et référence des passes ; SpeederRenderer.java et nouveau SpeederFrameRenderer.java pour rendre les attaches structurelles entre modules du plan au lieu de laisser flotter les éléments. Ces attaches sont purement visuelles, incluses dans l'apparence du châssis, pas de nouveau composant à stats. Update strict de check-visual-only-delta.py pour autoriser uniquement ces classes client nommées ; toutes les classes communes doivent rester identiques au JAR1.0.

Lire les APIs du source JAR NeoForge21.1.265, développer tout ce lot avant sa campagne groupée, puis contrôler compilation GLSL native, métal/cristaux sur fond clair/sombre et profils/reload, objets réellement tenus/sol/atelier et véhicule assemblé. Ne pas réutiliser les40images précédentes comme preuve des nouvelles matières. Objectif actif.


## ART-02 — développement du lot terminé, vérification à lancer

PrecisionMaterialRenderTypes est isolé Dist.CLIENT/Bus.MOD. Deux programmes GLSL150 originaux : réponse microfacette bornée des métaux/diélectriques et Fresnel/translucidité des cristaux. Lumières et lightmap Minecraft, réglage par profil existant (Vanilla0, Enhanced0,65, Cinematic1), aucune animation stroboscopique ni émission ajoutée dans le noir. Les imports fog/light sont fournis par Minecraft, aucun shaderpack/bibliothèque externe ajouté. Les instances ShaderInstance sont retenues via le callback officiel de RegisterShadersEvent pour le reload.

Onze cartes *_surface128px encodent la rugosité dans l'alpha, uniquement pour la passe opaque dédiée ; cartes RGB des blocs placés/particules conservées. Normales de révolution lissées autour des cylindres, faces planes des hexagones/roches conservées. Cristaux/givre utilisent leur propre passe translucide. Les matériaux de pièces, variantes et items de stations gardent couleurs/gravures et positions de montage.

SpeederFrameRenderer : attaches visuelles orthogonales et platines sous les modules, arbre de supports clairsemé calculé une seule fois avec le plan immutable. Limite128 du contrat SpeederBlueprint, détails omis au LOD lointain, atlas recherché après reload ; aucun objet serveur ni nouvelle masse/hitbox. SpeederRenderer conserve les piles/plan du cache et ne recalcule pas les supports à chaque tick. Les données de conduite restent inchangées.

Audit étendu aux ressources GLSL/surfaces ; delta binaire autorisé limité aux trois familles de classes client nommées (PrecisionMaterialRenderTypes, SpeederRenderer, SpeederFrameRenderer), assets visuels et version. Tout autre changement de classe ou de donnée commune doit être rejeté. Galerie/collecteur préparés pour vérifier les programmes réellement chargés et les passes des modèles, deux profils et deux éclairages sur le même objet ; comparaison des pixels natifs et vrais objets/reload comme précédemment. Nouveau récepteur de quatre photos du véhicule réel, cadrage spectateur/TP par console, aucun véhicule fabriqué par le driver.

Aucun build ni chargement GLSL de ce lot exécuté à cette écriture. Les40PNG de dg02s3 restent une baseline, pas la validation de cette passe. Prochaine collecte unique dg03, puis correction des défauts concrets.

Campagne dg03 : build réussi ; audit arrêté sur référence absente saber/finish/etch_surface.png. Le générateur conservait le chemin historique avant de lui ajouter le suffixe de matière. Références de finitions normalisées vers la bibliothèque precision existante, puis293modèles régénérés. Échec conservé sous .tools/design-dg03, aucune validation graphique déduite. Reprise ciblée du lot corrigé sous dg03b.


## Livraison 1.1.0 — lot visuel vérifié le 5 décembre 2026

[JAR installable](../dist/legacyoftheforce-1.1.0.jar), 6 653 823 octets. SHA256 `55E983A7AECF214BA07D9D6EF354AF897BFEB284A55C32FDD41533FF49504E94`. Minecraft1.21.1 / Java21 / NeoForge21.1.265, même mod unique. La version1.0 reste disponible séparément. Installer la même version1.1.0 côté client et serveur, en remplaçant l'ancien JAR dans mods/ ; conserver une seule version active. Sauvegarder le monde avant mise à jour comme pour toute installation.

293modèles/variantes,130meshes partagés et30matières originales : chanfreins, bagues usinées, émetteurs creux, ailettes cuivre, berceaux boulonnés, PCB, cuir, contenants, carnets et six reliques distinctes. Onze cartes de surface et deux programmes GLSL natifs ajoutent rugosité, reflets bornés et réponse facettée des cristaux. Les trois profils existants règlent l'intensité ; aucun shaderpack obligatoire. Les attaches des modules de speeders sont calculées avec le plan puis mises en cache. Les règles de jeu, prix, masses, collisions, sauvegardes et protocole6 restent ceux de1.0.

### Campagne regroupée dg03b

Gel de production38ca197527b0e1d6d0e9f7044040023d886a9cc9 ; candidat7D791751… . Build21s/code0 (156JUnit/41suites), audit293modèles/130meshes/99060faces/1396slots, deux programmes/11surfaces, delta binaire strict, preflight et deux boots installés4812/8948/oracle0.532classes existantes restent identiques, dont toutes les473classes hors client ; seules les trois familles de rendu client nommées sont autorisées à différer/être ajoutées. Les autres données sont byte-identiques à1.0. Les anciens170GameTests et parcours RPG/planètes restent rattachés au code commun1.0 inchangé ; ils n'ont pas été rejoués pour cette refonte.

Client natif8720/serveur18696 :4203ticks, sorties normales0.44PNG1280×720 bruts,20pages/120échantillons dont états de cristaux et finitions explicitement préparés, détails, contextes, vrais sabres tenus, véritable atelier existant, reload et dépôt/reprise d'une scorie déjà détenue. Deux programmes compilés/chargés et passes des modèles vérifiés effectivement, aucune certification sur le shader fallback.40fenêtres de240frames ;141–144FPS affichés sous VSync/max260, maximum des moyennes CPU de soumission1,749ms, sur cette scène/RX6700XT/Ryzen5600X uniquement. Ce n'est pas un temps GPU ni une garantie sur tout matériel. Oracle indépendant10884/code0 : tous PNG/dimensions/hashes,49fichiers du monde original inchangés et composants/inventaires conservés ; la scorie1→0→1 change seulement de case5 à1.

Les44images ont été inspectées visuellement : silhouettes distinctes, pièces raccordées, matières naturelles séparées des métaux, finitions/gravures lisibles, cristal blanc et couleurs présents après reload, pas de texture manquante ou de clipping majeur observé. Comparaison native du même sabre en Vanilla/Cinematic : effet visible des reflets ; éclairage nul assombrit réellement le matériau. [Preuves et métriques](validation/items-dg03/auto/oracle.json).

Véhicule réel préexistant6modules/UUID14c39326-51a3-49ba-9a09-829303401266, copie cohérente du monde de sièges : clients376 puis10952, sorties0, serveur arrêté0. La première paire de photos était mal cadrée par `facing entity ... eyes` ; les quatre clichés initiaux sont conservés comme diagnostic. Angles numériques corrigés à distance2,4m/hauteur+0,4m/pitch34°, quatre images finales toutes inspectées. Châssis, sièges, peinture, moteur et batterie sont présents et raccordés sans défaut majeur observé sur ce prototype ; aucun nouvel assemblage payé ou pilotage revendiqué. Oracle9736/code0 : NBT complet du véhicule exactement conservé, inventaires exacts,49fichiers source inchangés. [Photos finales](validation/items-dg03/vehicle/images/) et [oracle reproductible](validation/items-dg03/vehicle/oracle-script.py).

Promotion1.1.0 : tâche jar uniquement, puis comparaison indépendante avec le candidat réellement observé. Seul META-INF/neoforge.mods.toml change (version),1556autres fichiers/538classes identiques, aucune dépendance ajoutée. Pas de nouvelle campagne de gameplay pour cette promotion de métadonnées. [Preuve d'équivalence](validation/items-dg03/release-equivalence.json).

### Limites explicites

La cible est un réalisme mécanique intégré à Minecraft : lumières natives et réponse spéculaire, sans lancer de rayons, réfraction volumétrique ni environnement HDR inventé. Les appréciations de photoréalisme et de confort restent subjectives. Les previews sont distinguées des objets réellement détenus ; la galerie n'accorde aucun matériau. Tous les clients de cette campagne sont lancés sur l'écran3. Les programmes de collecte restent dans gameTest et sont absents du JAR livré.

L'incident GLFW de dg02s2 et l'expulsion du témoin sont conservés : leur cause n'est pas établie, la réussite de la collecte isolée ne prétend pas les corriger universellement. Pas de nouvelle paire de clients ni de test de tous les shaderpacks/mods tiers pour des classes communes inchangées. L'échec initial de référence de gravure et la correction de cadrage sont conservés séparément des résultats finaux. L'export JSON a rencontré un avertissement Pillow ajouté après la sortie JSON ; extraction du premier document JSON uniquement, log brut conservé localement. Aucun résultat de jeu n'a été changé pour cet export.

![Sabre et matières natives](validation/items-dg03/auto/images/precision_material_cinematic.png)

![Moteur détaillé](validation/items-dg03/auto/images/precision_detail_engine_high_power.png)
