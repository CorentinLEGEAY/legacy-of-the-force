# P7 — Réutilisation des projections de rendu des speeders

## Mini-plan et références

Références : SPEED-05/08/10, CLIENT-08/09, direction artistique06 (LOD et modules détaillés), exigences de charge05. La lecture du chemin de rendu montre un décodage NBT du plan et sa copie à chaque demande visualPlan, cinq parcours de limites par image, une pile et ses composants visuels reconstruits par module rendu. Le LOD crée également neuf tableaux de sommets par module/image. Ce constat de code ne mesure pas un coût CPU ni une amélioration de FPS.

Fichiers : SpeederEntity.java, client/SpeederRenderer.java et SpeederLod.java ; assertions préparées dans SpeederEntityGameTests.java et SpeederPaintGameTests.java. Pas de nouvelle fonctionnalité de gameplay ou de nouveau protocole.

## Développement regroupé

- Projection de plan immuable réutilisée par l'entité, y compris les résultats invalides/vides. Invalidation lors de la mise à jour native DESIGN, avant le recalcul des dimensions et des ancrages de sièges qui lisent cette projection.
- Dispositions de rendu réutilisées par le renderer : limites, coordonnées, indices et deux piles d'aperçu par module connu, pour les variantes alimentée/éteinte. Les plans restent bornés à128modules. Les clés d'entités sont faibles et les valeurs ne conservent aucune référence à l'entité ou au monde.
- Santé et charge restent lues à chaque image pour l'overlay et l'alimentation ; changer un réglage de profil/LOD reste immédiat. Les modèles et textures sont toujours résolus par le moteur au rendu, sans référence de modèle conservée dans ce cache.
- LOD : mêmes faces, coordonnées, UV et normales à partir de signes de sommets partagés, sans reconstruire le tableau de géométrie à chaque dessin.

Ces piles sont exclusivement visuelles, jamais ajoutées à un inventaire. Aucune modification du schéma sauvegardé, de collision, de coûts, de performances calculées du véhicule ou des droits.

## Acceptation réservée à la campagne finale

Aucune compilation, suite ou JVM lancée pour ce lot, conformément à la cadence demandée. Le JAR2A62… reste l'ancien binaire ; ses résultats ne valident pas ces sources.

1. Build et compilation de tous les harnais à la clôture des développements. Assertions préparées : projection vide avant initialisation, géométrie/ancrage du siège après initialisation, peinture réellement payée après lecture de l'ancien plan, deuxième zone et reprise d'un état plus récent ; l'ancien snapshot doit rester immuable.
2. Deux clients sur écran3 : même speeder possédé, observation proche/lointaine, peinture primaire/secondaire/accent/éclairage/motif par les chemins de production ; aucun ancien aspect après mise à jour native. Modules endommagés/détruits, charge0 puis recharge payée : overlays et variantes alimentées changent sans devoir repeindre.
3. Rechargement de ressources natif puis changement de profil/LOD, sortie/reconnexion et nouvelle dimension/monde : textures et couleurs actuelles, pas d'ancien modèle ni de véhicule fantôme. Contrôler les silhouettes et sièges par comparaison aux vues natives antérieures.
4. Profiling représentatif avec nombres de véhicules/modules annoncés, mêmes distances/réglages et charge de gameplay ; distinguer mémoire retenue et allocations par image. L'amélioration chiffrée et la tenue de charge ne sont pas prouvées par cette revue de code.

Les suites vertes inchangées n'ont pas à être répétées pour une nouvelle formulation du rapport. Les contrôles affectés par ce changement appartiennent à la campagne finale groupée. V1/P0–P7 restent non validés globalement.
