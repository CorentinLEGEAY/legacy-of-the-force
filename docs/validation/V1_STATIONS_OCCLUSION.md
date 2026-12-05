# Faces de sol masquées sous les stations — correction de fin de collecte

## Défaut reproduit et cause

La campagne fg04c1 dessine les stations réellement placées dans le monde payé, avec le JAR14097007… . Les images montrent le décor sous la plateforme à travers le vide de l'établi et de son voisinage. La relecture indépendante de la région confirme la pierre toujours présente sous les stations :198/99/200,202/99/200 et200/99/198. Ce n'est pas une perte de blocs ou une fausse texture de galerie.

Les déclarations SaberContent.WORKSHOP, SpeederContent.GARAGE, PlanetContent.TERMINAL et KineticContent.RECEIVER conservaient canOcclude=true alors que leurs modèles possèdent des volumes ouverts. Le moteur supprime alors des faces des blocs adjacents. Les trois autres instruments (analyseur, borne, vitrine) ont déjà noOcclusion. Les constructeurs des blocs affectés passent leurs propriétés sans correction intermédiaire.

## Mini-plan et fichiers

Modifier ces quatre déclarations uniquement, en utilisant le même `Properties.noOcclusion()` de la version épinglée21.1.265. Aucun identifiant, état, collision explicite, inventaire, composant, recette, droit ou paquet nouveau. C'est une correction d'occultation/lumière et de rendu des surfaces adjacentes, pas une suppression de blocs ou un changement du moteur de collision. Conserver les preuves du défaut et les JAR antérieurs.

À cette écriture : correction codée seulement, non compilée/non observée. Le JAR14097007… reste celui du parcours et du défaut, pas celui de la correction. Les images et vérifications de cette version ne sont pas transformées en réussite du correctif.

## Vérification groupée de reprise

Reprendre une copie arrêtée de `fg04c1` (inventaires réellement payés, atlas Ilum+Tatooine révision6), sans refaire les fabrications ou les voyages. Le garde initial de Recovery qui compare encore à l'ancien paint v1jd1 doit accepter explicitement les snapshots FINISHED de la continuation et écrire une preuve distincte, en conservant les preuves originales.

Préparer un mode d'observation seule dans le parcours existant : comparer les sauvegardes avant/après, native canOcclude=false pour les sept instruments et état on du récepteur, `Block.shouldRenderFace` sur les six sols sous les trois stations réellement placées, collisions préexistantes inchangées pour les quatre blocs concernés. Photographier les sols maintenant visibles et les objets réels dans les lumières du monde. Le récepteur n'est pas présent dans l'inventaire source faute de quartz : ses propriétés peuvent être vérifiées sans fabriquer un exemplaire gratuit, sa pose réelle reste à couvrir.

Le sabre éveillé était déjà ON dans la source : fg04c1 le montre ON dans les vues initiales de stations, OFF dans les vues explicites droite/gauche/troisième personne, puis restaure exactement ON. Aucun défaut d'allumage prétendu. Pour observer les vues ON des deux bras, choisir les interactions depuis l'état réellement sauvegardé, sans supposer OFF au départ ; une poignée vide doit toujours rester inactive. Sons natifs déjà constatés, écoute humaine non exécutée.

Une compilation ciblée du prochain candidat et une reprise regroupée suffisent pour ce delta ; ne pas relancer les153JUnit/153GameTests,12voyages,42pages de galerie ou les crafts/Tatooine verts. Les autres gates de la V1 restent intégralement requises.
