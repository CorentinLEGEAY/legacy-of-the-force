# Finition des sièges — développement avant campagne

## Observation native du5décembre et correction d'orientation

Source d49b89a/JAR70E764…, copie sous verrou/hash du monde fg09v1-r vers run-seat-fg11s1 ; ancien monde conservé. Premier client18736, écran3, montage normal par Utiliser temporairement K dans ce profil de test, F5 accepté. Le cadrage par drag de souris est inexploitable (caméra plongeante). Console de ce premier serveur non interactive ; Java4428 identifié par chemin/commande/port127.0.0.1:25589 puis arrêt forcé sur cette copie seulement, fichier .tools/seat-fg11s1-console-restart.json. Aucun succès d'arrêt propre revendiqué pour celui-ci.

Console attachée ensuite, client3436/3080 : crash natif EXCEPTION_ACCESS_VIOLATION dans glfw.dll+0x101ab/RenderSystem.limitDisplayFPS, hs_err_pid3436.log et sortie−1073740791 conservés. Le témoin est ensuite expulsé pour spam, cause non établie, pas attribuée arbitrairement au mod. Aucun test de stabilité général validé par ces tentatives. Serveur arrêté proprement par stop.

Profils frais fg11s3, synchronisation verticale/limite120, clients3864/4184 écran3 : observation stable sur les vues suivantes, sans preuve de correction globale de GLFW. Pilote survie monté par commande de cadrage ride ; le montage normal a sa preuve distincte précédente. Témoin spectateur/téléportations de cadrage, jour fixé ; aucune nouvelle fabrication/conduite payée prétendue. Clichés natifs F2 de profil et face : bassin posé sur la nouvelle assise, jambes dégagées du dossier. Images sans retouche P7_SEAT_SIDE_70.png/P7_SEAT_FRONT_70.png.

Rotation de fixture du même véhicule à90° par modification du champ natif vehicleState.yaw, sans changer composants : défaut réellement visible, siège tourné et bassin/jambes restant orientés0°. Rotation du joueur0° et du véhicule90° confirmées par data get ; capture P7_SEAT_ROTATION_DEFECT_70.png. Le modèle LivingEntityRenderer1.21.1 interpole yBodyRot du joueur ; le véhicule n'est pas un LivingEntity et ne lui impose pas l'orientation de son siège. Les anciens tests d'ancrage vertical ne détectaient pas ce défaut de rendu.

Correction préparée : SpeederEntity partage la résolution du siège entre ancrage et projection publique en lecture seule passengerSeatFacing (véhicule interpolé +rotation du module, occupants réels seulement). SpeederRiderPoseMixin remplace uniquement les deux interpolations de corps/tête du renderer ; pose assise alignée, regard visuel borné85°, caméra/angles/paquets/hitboxes inchangés. Pas d'état d'entité temporairement muté ni de restauration dépendant d'un événement annulable. Mixin strictement client, troisième entrée du seul tableau client ; aucun chargement dédié. Fichiers supplémentaires : test d'ancrage SpeederEntityGameTests, audits statique/installé (25communs/3client), journal03. Pas de nouveau format ou protocole.

Assertions préparées : quatre orientations, interpolation, non-passager et NaN ; cas d'ancrage existant conservé. À compiler puis vérifier en une collecte ciblée avec les vues corrigées, les différentes orientations/siège passager et la descente native. Les campagnes vertes P5/planètes/charge ne sont pas à rejouer pour cette pose ; le JAR installé devra vérifier l'exclusion serveur du nouveau mixin. NON COMPILÉ/NON OBSERVÉ pour ce correctif à cette écriture.

fg11c1/source5f096ae : Java et GameTest compilés, nouveau JAR produit ;169/170GameTests passés, nouveau cas d'ancrage en échec à sa dernière préparation. Cause établie : la fixture essayait d'initialiser un cockpit de rotation1, déjà interdit par BlueprintValidator (PROPULSION) ; sièges passagers également rotation0 dans les plans jouables. Le produit doit conserver cette règle, pas l'assouplir pour le test. Fixture corrigée pour vérifier explicitement le refus ; les quatre rotations du véhicule, l'interpolation, le non-passager et NaN avaient passé leurs assertions précédentes. Aucun échec de pose native corrigée encore observé : clients non relancés à cette collecte, audits/installé non exécutés après le garde-fou. Reprendre uniquement compilation GameTest/régression d'ancrage et gates restantes ; pas de build/JUnit/anciens parcours P5 à refaire.

## Écart confirmé et mini-plan

P3-03_SEAT et P3-03_NATIVE laissent explicitement ouvert le contact visuel bassin/coussin. Le modèle courant présente un coussin de8pixels, soit0,25bloc à l'échelle de rendu0,5. Le modèle joueur assis présente une largeur de cuisses cumulée8/16×0,9375=0,46875bloc. Les coordonnées de montage étaient déjà vérifiées ; une modification arbitraire de l'ancrage ne corrige pas cette largeur.

Fichiers : scripts/generate_speeder_seats.py, scripts/generate_speeder_expansion.py, deux modèles item seat_pilot/seat_passenger.json, CREDITS et journal03. Géométrie originale générée en code ; aucun bitmap/asset externe. Régénérer uniquement les deux modèles pour éviter des changements accessoires de données/langues/recettes. Le générateur complet partage la même fonction de géométrie.

## Changement préparé

Coussin15pixels/0,46875bloc, coque et dossier16pixels, dossier reculé pour dégager le bassin. Hauteur du dessus7 conservée, conforme à l'ancrage natif existant. Nervures arrière, charnières/cuivre, pieds boulonnés, canaux d'assise, passepoils et accoudoirs rembourrés ; commandes propres au pilote et attaches propres au passager. Tous les volumes restent dans la cellule16³. Matériaux originaux existants et indices de teinture de carrosserie/garniture/indicateurs conservés par patch_materials. Aucun changement de performances, masse, coûts, plan, capacité ou point de montage.

## Acceptation future regroupée, non exécutée

Relever dans le nouveau JAR les modèles et leurs textures/teintes ; observer même véhicule/personnage assis, vue latérale puis avant/arrière, orientations du véhicule0/90/180/270 et siège passager. Vérifier visuellement appui du bassin, dégagement du dossier/cuisses/commandes, modèle en main et garage. L'assertion native existante de hauteur ne prouve pas ce contact rendu. Pas de nouvelle fabrication/conduite/entretien payés à rejouer uniquement pour regarder le siège. Les preuves antérieures conservent leurs anciens modèles.

À ce stade NON COMPILÉ/NON OBSERVÉ en jeu. La génération de ressources fait partie du développement, pas une exécution de tests. L'appréciation esthétique finale reste humaine ; le contrôle de géométrie/chargement et les vues du vrai modèle restent réalisables par l'agent et ne doivent pas être classés impossibles.
