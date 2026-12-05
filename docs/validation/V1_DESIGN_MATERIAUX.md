# Finition des six matériaux planétaires — développement, non validé

## Galerie native observée — fg04a1

Source4982791/JAR14097007… :42PNG, deux sockets FR/EN sur écran3, modèles/sprites natifs et reload vérifiés, wrapper0/oracle0, trois arrêts normaux. Vues de stations/cristaux/matériaux/sabres/boss effectivement inspectées ; cinq PNG et preuve portable dans V1_GALERIE_ASSETS_NATIVE.md. Les mentions non observé ci-dessous sont historiques. Galerie zoomée/fullbright uniquement : contextes réellement joués/solo, éclairages/performances, écoute et qualité artistique finale restent distincts. Ne pas répéter cette collecte verte ni les suites9EC… inchangées. Prochaine gate : continuation de l'aventure payée existante et objets réels, puis les autres validations P0–P7.


## Écart et lot intégré

La revue de CONTENT-04/06 et de la direction artistique06 a confirmé que les six matériaux de fabrication utilisaient la même silhouette de fragment que les cristaux. Ce lot différencie les matières obtenues en exploration, en conservant les identifiants existants.

| Objet | Forme et détails |
|---|---|
| Alliage givré d’Ilum | Lingot à épaulements, surface usinée, rainures et marquage incrusté. |
| Silice des dunes | Capsule large avec échantillon sableux visible, couvercle et renforts. |
| Résine sylvestre | Agrégat irrégulier, faces polies et inclusions d’écorce. |
| Scorie volcanique | Bloc fracturé sombre à inclusions cuivrées ; aucune incandescence artificielle. |
| Essence des marais | Flacon élancé scellé, réservoir cyan, graduation et armature. |
| Poussière de relique | Coffret de conservation peu profond, rebord métallique, attaches et échantillon. |

Les contenants représentent graphiquement la ressource de l’item : ils ne deviennent pas des objets additionnels restitués à la fabrication. Aucun paiement, recette, rareté, UUID, loot ou format de sauvegarde ne change.

Géométries JSON originales dans `scripts/generate_planet_material_models.py`, matériaux existants du projet, aucune image ajoutée ou extraite. Trois volumes disjoints composent les bagues à coins dégagés afin d’éviter la superposition de leurs faces supérieures. UV proportionnels pour préserver l’échelle des matières. Transformations explicites d’inventaire, sol, cadre et deux mains en première/troisième personne. Le générateur des cristaux appelle ce générateur en dernier pour conserver ces modèles lors d’une régénération complète.

## Réalisation et acceptation différée

Générateur exécuté pour écrire les six ressources. Une erreur de syntaxe du générateur a été corrigée avant leur génération. Ce n’est ni une compilation du mod ni une validation Minecraft. Aucun test, lancement de serveur ou client supplémentaire dans ce lot, selon la consigne renouvelée du concepteur de regrouper les développements avant les vérifications.

Lors de la campagne globale : charger les six objets depuis leur véritable récolte/loot ; vérifier l’identité d’item et les comptes avant/après craft. Observer inventaire, tooltips FR/EN, sol, cadre, deux mains et troisième personne ; petits écrans et profils graphiques. Contrôler proportions, silhouette sans dépendre de la couleur, clipping, faces manquantes, scintillement des volumes et éclairage neige/nuit/lave. Recharger les ressources et comparer les mêmes piles/recettes. La qualité visuelle et le chargement effectif ne sont pas déclarés validés.
