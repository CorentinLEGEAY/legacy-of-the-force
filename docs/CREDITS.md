# Provenance des ressources

- Sièges pilote/passager : géométrie originale dans generate_speeder_seats.py, partagée avec generate_speeder_expansion.py. Coque, assise et dossier redimensionnés pour le modèle vanilla, nervures, charnières, pieds boulonnés et détails de garniture. Matériaux originaux du projet réutilisés ; aucun asset extérieur. Génération ciblée des deux modèles réalisée, observation native/appui réel et appréciation esthétique encore à faire dans la campagne regroupée.

- Finition Ilum : IlumBossModel et generate_ilum_boss_materials.py créent les silhouettes/atlas64 des deux boss, avec textile tissé, coutures, rivets, plastrons, gantelets, bottes et visages dessinés par le code. Aucune image source ni média externe ; Pillow reste un outil de génération. Le pixel blanc boss_blade est original et neutre, destiné à séparer les douze lames de leurs vêtements. Hook dans generate_ilum_expansion_assets.py. Assets générés, rendu natif et appréciation à vérifier dans la campagne finale ; aucune qualité définitive annoncée.

- Refonte mécanique du23novembre2026 : sept modèles de pièces et quatre modèles de sabres originaux à colliers chanfreinés, nervures, grip, contacts cuivre et commandes distinctes. Sept textures32×32 originales dessinées par `scripts/generate_saber_design.py` (Pillow outil de développement uniquement). Aucun fichier externe/IA/photo/asset officiel en entrée. La lame garde ses références vanilla et ses données lumineuses ; la direction artistique globale demeure en cours. Cette entrée remplace la provenance des premiers matériaux vanilla pour ces onze modèles.

- `transaction_anchor.png` : texture originale 16×16 du projet, fond bleu sombre, bordure et diagonales cyan, générée par dessin de pixels. Modèle et blockstate JSON originaux.
- Les projections de blocs affichent les modèles déjà fournis par Minecraft pour les blocs du monde ; aucun asset de film ou jeu tiers extrait.
- Wrapper Gradle issu du MDK NeoForge officiel ; références et versions dans `validation/SOURCES_P0.md`, en-têtes du wrapper conservés.
- Aucun son ou modèle officiel Star Wars ajouté. La direction artistique complète et les crédits de release restent à finaliser en P7.
- Atelier, pièces et poignées P2-01 : géométries cuboïdes JSON originales du projet. Les matériaux référencent les textures vanilla déjà présentes dans Minecraft (fer, cuivre, béton noir et bloc de redstone) ; aucune image de Minecraft n'est recopiée dans le JAR du mod. Les deux émetteurs disposent de géométries distinctes. Sons et habillage avancés restent à produire.
- Cristal et lame P2-02 : géométries originales, références vanilla au verre bleu clair et au béton blanc. Matériau lumineux via les données de faces NeoForge ; aucun éclairage dynamique ajouté.
- Sons d'allumage/extinction : synthèse originale reproductible par `scripts/generate_saber_sounds.py` (oscillateurs, balayage et bruit déterministe), sans échantillon externe. Encodage de développement avec NumPy, SoundFile 0.13.1 (BSD-3-Clause) et libsndfile (LGPL) ; ces bibliothèques ne sont pas incorporées au JAR. Le mod contient uniquement les deux fichiers Ogg produits. Appréciation auditive finale à valider en P7.
- Garage et pièces de speeders P3 : géométries cuboïdes originales produites par `scripts/generate_speeder_assets.py`, avec références aux textures de fer, cuivre, béton, redstone déjà fournies par Minecraft. Le plan papier référence sa texture vanilla, sans copier d'image dans le mod. Aucun modèle de véhicule officiel ou asset de film extrait. Rendu prototype observé sur dédié ; animations et finition restent ouverts.
- Ilum P4-01 : plans de mine, temple, sanctuaire, ruines et modèle de gisement originaux, générés par code/JSON du projet. Palette de blocs et référence de texture blue_ice issues des ressources vanilla présentes à l'exécution ; aucune image ou structure Minecraft recopiée dans le JAR. Générateur de bruit vanilla utilisé par référence d'ID, biome et réglages de givre originaux dans `scripts/generate_ilum_assets.py`. Aucun asset de planète de film/jeu tiers extrait.
- Terminal P4-02 : géométrie cuboïde originale produite par `scripts/generate_travel_assets.py`, références aux textures vanilla iron_block/sea_lantern et carte vanilla pour l'item. Aucune image copiée ; aucun asset de film/jeu tiers extrait. Interface de navigation et traductions FR/EN créées dans le projet.

Particules cosmétiques force_arc/speeder_wake : sprites16×16 originaux générés mathématiquement par scripts/generate_visual_options.py (masque effilé/radial), aucun média externe. LOD distant référence la texture white_concrete fournie par Minecraft sans recopier son fichier. Ces ajouts et l’écran d’options restent à valider visuellement en jeu.

Banque gameplay (lot audio) :27Ogg mono22,05kHz originaux synthétisés par generate_gameplay_audio.py (oscillateurs, harmoniques et bruit déterministe ; moteur à cycles entiers pour boucle), sans échantillon externe. Deux sons sabre, moteur et24cues des12boss. NumPy/SoundFile/libsndfile sont uniquement des outils de développement, non inclus dans le JAR. Relecture de format réalisée ; écoute et mixage à valider en jeu.

Analyseur de cristal et borne : géométries originales dans generate_service_stations.py, matériaux gunmetal/cuivre originaux du projet et référence de lampe sea_lantern vanilla sans copie de texture. Aucun item stocké ou faux cristal décoratif présenté comme objet possédé. Recettes/loot/localisation créés dans le dépôt. Rendu natif à valider.


Lot visuel intégré : maillage radial/caps arrondis des lames, halo et transitions d’allumage/extinction originaux dans SaberBladeRenderer ; aucune image, modèle ou capture de film/jeu utilisée. Repères de grille, cadres de diagnostics et textes FR/EN créés dans le dépôt. Ces nouveaux rendus sont codés, non encore compilés ni observés ; appréciation et performances reportées à la campagne globale demandée par le concepteur.


Vitrine d’équipement : géométrie originale à socle biseauté et pinces mécaniques générée par scripts/generate_equipment_display.py. Références aux matériaux originaux du projet (alliage, gunmetal, arêtes et cuivre) et à sea_lantern vanilla sans recopier son image. Le modèle d’équipement présenté est celui de l’item réellement stocké, projeté au client en lecture seule ; aucun asset officiel extrait ni ItemEntity décorative. Appréciation/rendu et proportions restent à valider dans la campagne finale.


Matériaux planétaires : six géométries originales dans generate_planet_material_models.py (lingot, capsule, résine, scorie, flacon et coffret), utilisant les textures originales du projet déjà présentes. Aucun bitmap ni asset externe ajouté. Ces formes remplacent les six copies de fragment du premier générateur kyber ; elles ne changent pas les cristaux rares. Validation visuelle reportée à la campagne globale.


Cristaux facettés : huit meshes OBJ et bibliothèque MTL originaux créés par generate_faceted_kyber_models.py. Prismes/terminaisons/satellites et normales calculés par le projet, textures originales kyber existantes réutilisées. Loader OBJ fourni par NeoForge21.1.265, aucune bibliothèque ajoutée au mod. Aucun asset officiel ou tiers extrait ; rendu/performance encore à valider.

Stations mécaniques : huit modèles originaux et sept schémas32px créés par scripts/generate_station_design.py, matériaux originaux sabre réutilisés. Aucun asset externe extrait. Écrans géométriques sans texte, surfaces usinées, assemblages et fixations dessinés dans le dépôt. Les cinq générateurs historiques concernés appellent cette finition en dernier. Appréciation et rendu natif encore à valider dans la campagne groupée ; V1_DESIGN_STATIONS.md.


Refonte precision1.1 : scripts/generate_realistic_items.py, geometres de revolution24segments, boitiers chanfreines, mecanique/PCB/artefacts et24materiaux proceduraux128px originaux. Aucun modele, photo ou texture tiers importe ; generation deterministe. OBJ/MTL et teintes utilises par le loader fourni avec NeoForge21.1.265, sans bibliotheque graphique ajoutee. Les mentions historiques de validation differee ci-dessus gardent leur date ; etat actuel de cette nouvelle passe dans13_REFONTE_VISUELLE_ITEMS.md, rendu natif encore non observe.


ART-02 : programmes GLSL precision_item/precision_metal/precision_crystal originaux, réponse spéculaire GGX bornée et Fresnel sous les lumières Minecraft. Références aux helpers fog/light du runtime Minecraft, sans extraction ni redistribution de leurs assets. Cartes de rugosité, normales de révolution et supports de véhicule créés par le projet ; aucune texture photographique, modèle commercial ou ressource de film/jeu importée. État de vérification de cette nouvelle passe dans13_REFONTE_VISUELLE_ITEMS.md.

PLAN-ART-01 :24textures/matériaux32px, végétaux et reliefs originaux produits par scripts/generate_alien_worlds.py ; six ambiances16s synthétisées sans échantillons externes par scripts/generate_planet_ambience.py. Aucun asset extrait d'un film ou jeu. Collecte et appréciation native documentées séparément dans14.

PLAN-ART-01 : six textures célestes originales128px (sphères éclairées et bandes atmosphériques) générées mathématiquement par generate_alien_worlds.py ; aucune extraction de textures officielles.

RG-01 à RG-04, développement 1.3 : douze costumes UV 128px et sept costumes de PNJ 64px originaux (`generate_character_atlases.py`), silhouettes articulées, carrosserie modulaire à facettes et panneaux holographiques dessinés dans le code. Six architectures planétaires et couches de relief supplémentaires conçues dans le dépôt. Aucun skin, modèle, son ou illustration extrait d'un autre jeu ou d'un film. Le rendu et les combats restent à contrôler dans la campagne native ; les images web de 1.2 ne prouvent pas cette refonte.
