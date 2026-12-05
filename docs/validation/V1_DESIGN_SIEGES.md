# Finition des sièges — développement avant campagne

## Écart confirmé et mini-plan

P3-03_SEAT et P3-03_NATIVE laissent explicitement ouvert le contact visuel bassin/coussin. Le modèle courant présente un coussin de8pixels, soit0,25bloc à l'échelle de rendu0,5. Le modèle joueur assis présente une largeur de cuisses cumulée8/16×0,9375=0,46875bloc. Les coordonnées de montage étaient déjà vérifiées ; une modification arbitraire de l'ancrage ne corrige pas cette largeur.

Fichiers : scripts/generate_speeder_seats.py, scripts/generate_speeder_expansion.py, deux modèles item seat_pilot/seat_passenger.json, CREDITS et journal03. Géométrie originale générée en code ; aucun bitmap/asset externe. Régénérer uniquement les deux modèles pour éviter des changements accessoires de données/langues/recettes. Le générateur complet partage la même fonction de géométrie.

## Changement préparé

Coussin15pixels/0,46875bloc, coque et dossier16pixels, dossier reculé pour dégager le bassin. Hauteur du dessus7 conservée, conforme à l'ancrage natif existant. Nervures arrière, charnières/cuivre, pieds boulonnés, canaux d'assise, passepoils et accoudoirs rembourrés ; commandes propres au pilote et attaches propres au passager. Tous les volumes restent dans la cellule16³. Matériaux originaux existants et indices de teinture de carrosserie/garniture/indicateurs conservés par patch_materials. Aucun changement de performances, masse, coûts, plan, capacité ou point de montage.

## Acceptation future regroupée, non exécutée

Relever dans le nouveau JAR les modèles et leurs textures/teintes ; observer même véhicule/personnage assis, vue latérale puis avant/arrière, orientations du véhicule0/90/180/270 et siège passager. Vérifier visuellement appui du bassin, dégagement du dossier/cuisses/commandes, modèle en main et garage. L'assertion native existante de hauteur ne prouve pas ce contact rendu. Pas de nouvelle fabrication/conduite/entretien payés à rejouer uniquement pour regarder le siège. Les preuves antérieures conservent leurs anciens modèles.

À ce stade NON COMPILÉ/NON OBSERVÉ en jeu. La génération de ressources fait partie du développement, pas une exécution de tests. L'appréciation esthétique finale reste humaine ; le contrôle de géométrie/chargement et les vues du vrai modèle restent réalisables par l'agent et ne doivent pas être classés impossibles.
