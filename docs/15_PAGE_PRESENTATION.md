# Présentation du mod et captures natives

Demande12décembre2026 : lancer le jeu, photographier les fonctionnalités importantes et créer une page web. Le site et ses sources restent dans le dépôt du mod.

Mini-plan : `src/gameTest/.../WebShowcaseScenes.java` et `WebShowcaseCapture.java` pour une session photo native isolée ; copie complète du monde avancé, sans modifier l'original. Sabres réellement détenus, manipulation serveur de blocs, véhicule de démonstration, atelier, progression, boss et paysages. Les éléments ajoutés et cadrages sont des mises en scène de démonstration, pas des fabrications payées ni un nouveau parcours de progression.

`website/index.html`, `styles.css`, `app.js`, `assets/` : page française responsive, direction spatiale, sélecteur des six planètes, galerie agrandissable, liens vers JAR/guide/dépôt. Captures originales du framebuffer Minecraft, sans image de gameplay inventée. Vérification du site sur ordinateur et petit écran après développement regroupé ; mise à jour du journal et commit Git.

Le candidat1.2.0 possède la refonte des planètes ; le test solo précédent restait suspendu à l'avertissement expérimental. La session photo dédiée ne sera pas présentée comme une validation de cette étape solo.

## Livraison du 12 décembre 2026

Page réalisée dans `website/`, sans build frontend, police distante ni service tiers. Direction sombre vert spatial et or, grand paysage d'Endor en ouverture, sections Force/sabres/speeders, sélecteur des six destinations, galerie agrandissable, configuration d'installation et FAQ. Fonctionne en fichier local ou via `python -m http.server 8765 --bind 127.0.0.1 --directory website`. Aucun hébergement public n'est annoncé.

Douze photos natives 1280 × 720, prises avec le client PID 11720 sur l'écran 3 : doubles sabres, télékinésie, speeder, atelier, profil RPG, Seigneur des flammes, Ilum, Tatooine, Endor, Mustafar, Dagobah et Jedha. Les PNG originaux sont copiés sans retouche ; 6 073 030 octets au total. `website/assets/captures.json` relie chaque image à son fichier natif, son SHA256 et sa dimension réelle ; les observations du collecteur sont archivées dans `docs/validation/web-showcase/`.

La session est une **démonstration préparée**, sur copie isolée `run-design-web01/world`. Les sabres et le profil proviennent de la vraie sauvegarde avancée de FinalOne. Six blocs réellement autorisés sont maintenus par le service serveur de télékinésie. Le speeder est instancié avec de vrais modules et le véritable rendu. L'atelier et l'arbre RPG sont les écrans natifs. Le boss est invoqué par le service normal d'arène puis immobilisé pour son portrait. Ces scènes ne prouvent ni un nouvel assemblage payé, ni une victoire, ni un nouveau parcours de progression. Les 49 fichiers du monde source ont été revérifiés sans changement.

Les erreurs de préparation ont été corrigées dans le seul harnais gameTest : affichage des mains masquées par F1, accessoires en pierre taillée non autorisés à la télékinésie remplacés par du cobblestone, accessoires restaurés qui cachaient le véhicule et position du photographe hors des limites de l'arène. Les mauvaises premières prises restent dans les profils locaux ; elles ne figurent pas sur le site. Les permissions du mod ne sont pas affaiblies. Le harnais exige une copie nommée `run-design-web01` et un opérateur de niveau 4 ; il est absent du JAR distribué.

## Vérification regroupée

- `compileGameTestJava` réussi après les corrections finales (3 secondes) ; aucun changement de classe de production et SHA256 du JAR inchangé.
- `node --check website/app.js` réussi. Contrôle statique : 30 identifiants HTML uniques, 28 références et destinations vérifiées, 12 PNG identiques octet pour octet aux captures source.
- Navigateur : page HTTP 200, rendu observé en 1440 × 1000 et 390 × 844, sans débordement horizontal. Les six onglets changent le panneau ; Home revient à Ilum. Menu mobile et navigation par ancre, agrandissement natif, fermeture par Échap avec retour du focus, FAQ vérifiés. Aucun avertissement ou erreur dans les journaux navigateur consultés. Lisibilité des petits libellés renforcée après inspection.
- Les pixels des six paysages et du véhicule sont inspectés ; les images de systèmes ont également été observées dans Minecraft. Les mesures FPS du manifeste sont ponctuelles, pas un benchmark.

État reproductible détaillé : `docs/validation/web-showcase/review.json`. La session est laissée ouverte à Endor, HUD visible, avec les deux sabres et le speeder devant le joueur. Le personnage de démonstration est invulnérable ; la sauvegarde originale est préservée. Le serveur local 25589 et l'aperçu web 8765 restent ouverts pour permettre l'essai demandé. Le serveur web écoute uniquement sur 127.0.0.1.

Prochaine tâche de validation du mod : achever le contrôle solo de l'aperçu planétaire décrit dans le rapport 14. La page conserve explicitement ce statut d'aperçu et propose aussi la version livrée 1.1.0.
