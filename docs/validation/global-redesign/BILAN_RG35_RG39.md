# Refonte graphique : bilan du candidat de développement

12 décembre 2026. **1.3.0-dev**, JAR SHA256 **37FEEF6065D4C63767030578470CBAF68BB8E602CCBEA9735CA02C6965B0584F**. Ce bilan ne publie pas une version finale 1.3 et ne remplace pas les JAR stables de `dist/`.

## Développement livré dans les sources

- Douze constructions de costumes de boss : coiffes, capuches, masques, armures assemblées, accessoires, capes et pans articulés. Les poignées ont noyau, facettes, bagues et émetteur ; les lames conservent leur rendu partagé. Les atlas originaux existants restent utilisés.
- Sept métiers d'habitants équipés en volume : manteaux, sacs, rouleaux, turban/châle, casque/visière/harnais et équipement de chasse. Ces accessoires ne créent pas d'inventaires ni de nouveaux pouvoirs.
- Les lots précédents de la refonte apportent les carrosseries modulaires, modèles Moto/Duo/Cargo, panneaux d'interface, mouvements tactiques des boss et six familles de reliefs/refuges générés dans les chunks vierges. Les mondes construits ne sont pas régénérés.
- Les instruments de combat laissent un tiers central libre et mesurent au maximum160pixels GUI. Posture/forme restent lisibles dans le HUD compact. Les nouvelles confirmations répétitives d'endurance/coup sont condensées seulement quand ces informations sont effectivement affichées ; actions et erreurs sont conservées.

## Vérifications du candidat actuel

Build et compilation GameTest réussis ; **181JUnit**, zéro échec/erreur/ignoré. Audit :1770 sorties préparées identiques au JAR,255 classes de harnais exclues. Delta strict depuis le checkpoint1011A240… :14 classes client uniquement ; ressources et classes serveur identiques. Voir [preuves techniques](rg37-technical/).

Les campagnes partielles RG37 et RG38 couvrent ensemble les six paires sur le **même JAR et les mêmes255 classes de harnais**. Leurs champs `complete=false` restent conservés : aucun résultat partiel n'est réécrit. [Consolidation vérifiée](rg38-technical/combined-combat.json) :12 boss,72 PNG natifs,18 processus arrêtés normalement (code 0), clients sur écran 3. Équipement/placement initiaux préparés, mondes de test séparés ; ce n'est pas une aventure continue ni un parcours de terminaux payants.

| Planète | Deux boss et effets/signatures vérifiés | Résultat |
|---|---|---|
| Ilum RG37 | Garde/cristaux, objets d'arène, HEAVY/NOVA | Scénario 0 / oracle 0 |
| Tatooine RG38 | Déplacement, tempête, CROSSCUT/SAND_RING | Scénario 0 / oracle 0 |
| Endor RG38 | Racines/doubles, CANOPY_WAVE/AMBUSH | Scénario 0 / oracle 0 |
| Mustafar RG38 | Sceaux/chaleur, RUIN_BREAKER/ERUPTION | Scénario 0 / oracle 0 |
| Dagobah RG38 | Perception/dégâts mentaux, MIRE_WAVE/SHADOW_CHORUS | Scénario 0 / oracle 0 |
| Jedha RG38 | Protection/drain, TEMPLE_WAVE/RELIC_STORM | Scénario 0 / oracle 0 |

Chaque victoire conserve deux contributeurs, XP/butin attendus et identités rares ; aucune victoire en attente et temporaires nettoyés. Traces originales : [Ilum](combat-rg37/manifest.json), [cinq autres planètes](combat-rg38/manifest.json).

**JAR réellement installé** dans NeoForge 21.1.265 : deux JVM 31076/13932 arrêtées0, écoulement natif sauvé/relu, Ilum chargé, zéro classe de harnais distribuée. Ancien1011… archivé par SHA avant remplacement dans l'installation de test. [Oracle et archives](packaged-rg38/packaged-rg38p-oracle.json).

**Solo actuel et réouverture** : RG39s, JVM 10096 en français sur écran 3, deux victoires Ilum ; oracle vert, quatre parades par boss, deux/une ripostes payées, interactions glace, XP 1600/alignementnet0, deux reliques/huit cellules, aucune victoire en attente. RG39sr dans nouvelle JVM 31360 : inventaire exact, propriétaire intégré74c215e8… et journaux conservés. Deux arrêts normaux0 sans fermeture forcée ;43 fichiers source archivés dans [solo-rg39](solo-rg39/manifest.json). Le HUD français à échelle 3 et le télégraphe du Givre en phase2 ont aussi été observés via Computer Use ; la capture de fenêtre est affichée dans la conversation, sans être présentée comme un PNG de framebuffer de l'archive.

## Revue des images

50 portraits RG35 consultés (36 vues de boss,14 vues d'habitants). Deux défauts trouvés : branches d'Endor et arc de Jedha détachés. Pivots/supports corrigés ;6 nouvelles vues RG35b consultées et raccords continus. [Première collecte conservée](native-rg35/manifest.json), [reprise ciblée](native-rg35b/manifest.json).

Des images de chacune des trois phases des douze boss ont été consultées. Certaines prises sont occultées par un coéquipier ou le décor ; d'autres angles ont été consultés quand disponibles, sans supprimer les prises gênées. Les images montrent des situations réelles, pas toute animation possible. Les confirmations de parade et délais de Force restent visibles ; le retour répétitif d'endurance disparaît du centre une fois les cartes disponibles.

La galerie web propose29 PNG originaux, copiés sans retouche avec provenance/SHA dans `website/assets/redesign/captures.json`. Portraits, combats, parcours et véhicules fournis pour les tests restent distingués. Les six marches naturelles version3 et la conduite/relecture Duo/Cargo conservent leurs preuves et candidats antérieurs dans [walk-rg29](walk-rg29/manifest.json) et [fleet-rg25](fleet-rg25/manifest.json) ; elles ne sont pas renommées en essais du JAR actuel.

## Limites et reprise

Appréciation artistique humaine, confort prolongé, narration, autres tailles d'interface et profils d'accessibilité : voir [procédure restante](RG37_REVUE_MANUELLE.md). Les vues françaises/anglaises à échelle 3 ont été observées ; cela ne couvre pas tous les libellés, menus ni résolutions. Aucun test automatique ne remplace cette appréciation. Les50 portraits utilisent des sujets de revue immobiles ; les accessoires des PNJ ne sont pas de nouvelles fonctionnalités de gameplay.

Le blocage historique d'arrêt à froid RG15b reste sans cause racine établie ; les nouveaux arrêts réussis ne l'effacent pas. Les échecs et sauvegardes précédents restent conservés. Une aventure complète depuis zéro et la certification globale P0–P7 restent distinctes de ce bilan graphique.

Pour essayer les sources depuis la racine du dépôt : `./scripts/gradle.ps1 runClient --console=plain` (écran 3 par défaut). Le JAR de développement est `build/libs/legacyoftheforce-1.3.0-dev.jar` ; installer le même fichier chez clients et serveur, dans une instance de test et avec une copie cohérente des sauvegardes.
