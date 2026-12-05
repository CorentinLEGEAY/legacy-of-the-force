# Famille mécanique des stations — développement groupé

## Galerie native observée — fg04a1

Source4982791/JAR14097007… :42PNG, deux sockets FR/EN sur écran3, modèles/sprites natifs et reload vérifiés, wrapper0/oracle0, trois arrêts normaux. Vues de stations/cristaux/matériaux/sabres/boss effectivement inspectées ; cinq PNG et preuve portable dans V1_GALERIE_ASSETS_NATIVE.md. Les mentions non observé ci-dessous sont historiques. Galerie zoomée/fullbright uniquement : contextes réellement joués/solo, éclairages/performances, écoute et qualité artistique finale restent distincts. Ne pas répéter cette collecte verte ni les suites9EC… inchangées. Prochaine gate : continuation de l'aventure payée existante et objets réels, puis les autres validations P0–P7.


## Écart confirmé et mini-plan

CONTENT-02/04, CLIENT-08, direction06 et demande de réalisme du concepteur : le terminal, l'atelier et le garage conservaient fer/cuivre/béton vanilla ; quatre autres instruments employaient encore une sea_lantern comme matériau graphique. La capture native `run-final-client-one-fg04v1/screenshots/final-3-travel-ilum-portable.png` et les modèles JSON ont motivé cette passe. La capture est affectée par le chargement du terrain et le protocole de banc ; ce n'est pas une certification de qualité.

Fichiers : nouveau `scripts/generate_station_design.py`, huit modèles sous `assets/legacyoftheforce/models/block/`, sept textures32 sous `textures/block/stations/`, appels finaux des générateurs sabre/speeder/voyage/vitrine/stations. Procédure : concevoir la famille entière, générer ses assets, conserver le candidat précédent, puis regrouper chargement/rendu/reload et corrections. Aucune campagne intermédiaire pendant ce développement.

## Rendus réalisés

| Station | Construction graphique |
|---|---|
| Terminal | Socle à patins, colonne avec conduits cuivrés et ventilation ; pupitre incliné22,5°, cadre d'écran, commandes physiques et carte stellaire originale. |
| Atelier sabre | Établi à quatre pieds, patins, plateau usiné, tiroirs et poignées ; mors rembourrés et bras supérieur. Aucun sabre décoratif possédé implicitement. |
| Garage | Même famille d'établi, rails de support, montants et traverse arrière ; panneau technique propre au véhicule. Aucun speeder miniature offert ou stocké. |
| Analyseur | Piédestal, plateau vide et arceau de lecture à deux montants, bagues et liaison supérieure ; schéma de cristal, sans faux cristal stocké. |
| Borne | Boîtier ventilé, panneaux latéraux, connecteurs cuivrés et capot supérieur ; symbole de recharge statique, sans fausse indication de batterie pleine. |
| Vitrine | Socle et pinces mécaniques, volume supérieur conservé libre pour la projection de l'objet réellement stocké par EquipmentDisplayRenderer. |
| Récepteur | Plateau encastré et cadre conducteur ; deux indicateurs graphiques utilisent uniquement l'état natif off/on déjà présent. |

Matériaux : textures32 originales existantes de sabre (alliage, arête, gunmetal, grip et cuivre) et sept schémas32 originaux, non localisés car sans texte. Visserie avec fente, patins et joints sont en volume. Formes différentes en inventaire, avec transformations GUI et première personne explicites. Les parents d'items réutilisent leurs vrais modèles de blocs, sans nouvel identifiant.

Les schémas sont des marquages statiques, pas des données de diagnostic inventées. L'état on du récepteur conserve la même géométrie et utilise uniquement le matériau indicator existant sur ses deux capteurs. Aucune texture vanilla restante dans ces huit modèles, aucun shader/effet d'éclairage dynamique requis, aucune texture ou modèle externe extrait. Pas de nouveau format, stockage, paiement, recette, droit ou paquet. Formes d'interaction/collision serveur préexistantes inchangées ; les détails graphiques ne sont pas un nouveau moteur de collision.

## Validation différée et limites

À cette écriture : génération uniquement, pas de nouveau build/test/serveur/client. JAR9EC… et ses preuves antérieures ne contiennent pas cette finition. La génération n'est pas une preuve de chargement ou de qualité. Le générateur est le propriétaire de ces huit modèles ; ses appels après les générateurs historiques évitent un retour silencieux aux prototypes. Les autres scripts autonomes de matériaux ne réécrivent pas ces fichiers.

Campagne groupée à préparer avec les huit cristaux facettés, six matériaux et les nouveaux boss d'Ilum : modèles natifs en GUI, deux mains, sol/cadre et monde ; inspecter arêtes, UV, intersection des petits éléments, proportions, silhouettes, lisibilité16px et texture manquante. Reload ressources et trois profils graphiques, vue de l'objet réel dans la vitrine, deux clients sur écran3 et contexte solo. Comparer les inventaires/identités et observer les états du récepteur sans les simuler. Compléter l'écoute des cues originaux ; résolution d'un event n'est pas une écoute. Approbation artistique et réglages audio restent à documenter séparément.

Conserver le JAR9EC… avant le prochain build sous `.tools/candidates/` pour ne pas effacer l'artifact auquel les campagnes04/reprise/voyages sont rattachées. Ne pas rejouer leurs153JUnit/153GameTests ou12voyages pour ces seuls assets. La V1 et toutes les gates originales restent requises.

Génération réellement exécutée : huit modèles19à31éléments chacun ; JSON/bornes et références PNG relus sans erreur. Aucun rendu natif ni test de gameplay lancé. Ancien candidat9EC… copié sous .tools/candidates/ et vérifié identique octet pour octet ; aucun nouveau JAR construit.
