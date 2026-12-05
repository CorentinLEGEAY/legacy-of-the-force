# Galerie native des assets — préparation groupée

## Mini-plan et fichiers

CLIENT-08 et direction06 : étendre le pilote final et les lanceurs existants, ajouter `V1AssetGalleryScreen` côté client gameTest, `FinalAssetGalleryValidation` côté serveur gameTest et `check-final-assets.py`. Aucun nouveau contenu serveur ni protocole distribué. Les classes de galerie sont exclues du JAR.

L'option `AssetGallery` est exclusive des modes de reprise et voyages, avec monde neuf et deux connexions non-OP FR/EN sur écran3. Les clients1280×720/GUI640×360 observent17pages, forcent un reload natif des ressources puis reprennent quatre pages.42captures attendues ; aucun succès annoncé à cette écriture. L'ancien JAR9EC… est déjà archivé ; le prochain JAR contenant les stations sera identifié séparément.

## Portée exacte

Les objets d'aperçu ne sont jamais ajoutés à un inventaire ou un paquet serveur. Les deux boss d'aperçu sont construits localement et dessinés par le vrai renderer, sans insertion dans un monde et sans IA/combat. Le serveur compare les objets possédés, progression/connaissances/maîtrise/archive et santé avant/après ; les checkpoints de sauvegarde évoluent normalement. Aucun objet/point/niveau/soin/téléportation n'est attribué par ce coordinateur.

Les pages couvrent : sept stations GUI/FIXED ; huit cristaux GUI/FIXED/GROUND/contextes première personne gauche/droite ; six matériaux GUI/GROUND ; cinq types de sabre FIXED et contextes première personne, puis comparaison des trois profils graphiques ; deux boss d'Ilum de face et de côté. Cristaux rouges/blancs et sabres éveillés sont des données de fixture locales déclarées, pas des rituels ni une pratique acquise en survie. Les contraintes des composants sont respectées ; aucun contournement du jeu distribué.

Le renderer natif utilise les contextes demandés, avec zoom de galerie et lumière maximale pour inspecter les formes. Cela ne remplace pas un objet réellement tenu, tombé, encadré ou posé dans un monde éclairé naturellement. Les silhouettes, UV et matières peuvent être examinés sur ces images ; elles ne certifient pas tous les éclairages, l'anti-crénelage, le contre-jour, la performance ou la qualité artistique. Les profils sont temporairement changés dans les clients isolés et rétablis avant acquittement ; aucune sauvegarde des préférences utilisateur demandée.

La galerie refuse les BakedModel manquants et les sprites missing dans leurs quads ; elle exige huit modèles d'override de cristal distincts et les vrais renderers des boss. L'oracle relit les observations, les inventaires natifs et les PNG, avec vérification du candidat/JAR. Les captures n'ont pas valeur de test de gameplay ou d'écoute audio. La propriété intellectuelle reste celle des assets originaux du dépôt.

## Campagne différée

Après compilation ciblée et construction du nouveau JAR : `scripts/test-final-runtime.ps1 -Run fg04a1 -AssetGallery`, puis Python existant `scripts/check-final-assets.py fg04a1`. Identifiant neuf obligatoire, tout refus conservé ; corriger les défauts de rendu en fin de collecte. Aucune répétition des153JUnit/153GameTests ou12voyages verts pour ces seuls assets. Les preuves correspondantes restent liées au JAR9EC…, pas automatiquement au nouveau candidat.

À cette écriture : sources préparées uniquement, non compilées/non exécutées. Prochaine action : construction groupée JAR+harnais, observation native et oracle, inspection réelle des images puis corrections groupées nécessaires. Restent aussi les contextes réellement joués/solo, l'écoute audio, l'aventure continue, reprise des atlas et les autres gates P0–P7 ; aucun achèvement global annoncé.

Préparation compilée : jar+compileGameTestJava0/6s, Java principal UP-TO-DATE, ressources empaquetées. Nouveau SHA25614097007458806A7B77EADE5221A107D397CA9E7D2FED30E7A9101455EF6FD1D ; ancien9EC… conservé sous .tools/candidates/. Syntaxes PS/Python relues sans erreur. Avertissement d'API dépréciée dans la galerie de test et avertissements Gradle conservés ; aucune nouvelle observation de rendu à ce stade.

## Résultat fg04a1 — galerie observée,05 décembre2026

Source498279163cf86cd55f6ae4cea09e4822337d4871, JAR14097007458806A7B77EADE5221A107D397CA9E7D2FED30E7A9101455EF6FD1D. Serveur6388, clients5944/10256 non-OP FR/EN sur écran3,1280×720 : wrapper0 et oracle indépendant0.42PNG,21pages/client, trois profils et deux reloads natifs ; mêmes objets possédés/RPG/archive/santé. Trois sorties0 sans forçage, sauvegarde/arrêt normaux.1370fichiers principaux comparés au JAR et200classes de harnais exclues. L'avertissement de dépréciation Pillow getdata est conservé dans la sortie brute, sans échec ni modification de capture.

Les captures0/1/2/3/8/12 FR ont été effectivement inspectées : stations assemblées et schémas lisibles en gros plan, huit volumes facettés distincts, six matières/objets, cinq silhouettes de sabre/lames et deux boss d'Ilum distincts. Aucun missing observé sur ces vues. Le toast vanilla de chat non signé recouvre la première capture ; les exports stations/cristaux/matériaux/sabres proviennent des vues après reload, sans retouche. Les profils nommés dans les frames sont observés, pas un benchmark. Les contextes de galerie ne sont pas un personnage tenant réellement l'objet, un ItemEntity, un cadre ou une station placée dans un éclairage de monde. Boss locaux non insérés : aucune validation de combat par ces images. Écoute et approbation artistique humaine non exécutées.

Preuve portable V1_GALERIE_ASSETS_NATIVE_EVIDENCE.txt, cinq frames natives avec hashes et sources exactes : [stations](images/V1_ASSETS_STATIONS_GUI.png), [cristaux](images/V1_ASSETS_KYBER_GUI.png), [matériaux](images/V1_ASSETS_MATERIALS_GUI.png), [sabres](images/V1_ASSETS_SABERS_FIXED.png), [boss Ilum](images/V1_ASSETS_BOSS_ILUM.png). Aucune répétition des153JUnit/153GameTests ou12voyages verts. Ne pas rejouer ce parcours sans défaut pertinent ; reprendre les objets effectivement payés/stockés de l'aventure v1jd1 pour la prochaine gate, sans nouvelle attribution. V1/P0–P7 toujours non validés globalement.
