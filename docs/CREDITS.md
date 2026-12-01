# Provenance des ressources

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
