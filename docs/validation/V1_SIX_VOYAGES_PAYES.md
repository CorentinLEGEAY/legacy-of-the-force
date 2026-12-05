# Six destinations — campagne groupée à deux clients

## Mini-plan et fichiers

PLAN-01/02/07 et CLIENT-05 : `FinalPlanetVoyagesValidation` sous gameTest, nouvelles actions du pilote `FinalRuntimeClientDriver`, option PlanetVoyages des deux lanceurs finaux et oracle `check-final-planet-voyages.py`. Pas de modification du mod de production. Une campagne couvre les six destinations pour chacun des deux joueurs, sans rejouer les153JUnit/153GameTests ni la reprise déjà verts.

## Portée et fournitures déclarées

Monde frais, deux sockets non-OP FinalOne/FinalTwo en survie. Seule préparation serveur : plateformes/terminaux de départ, positions de camp, absence de nouveaux mobs et, par joueur, six cartes finies, douze cellules et six terminaux portables. Aucun niveau/XP/pouvoir/arme attribué. Les objets de test ne constituent pas une acquisition survie naturelle. Les mondes aventure payés existants sont conservés sans changement.

Chaque planète est sélectionnée par clic réel ; le décodage consomme sa carte. Premier clic de départ : confirmation uniquement ; second clic : paiement natif de deux cellules et trajet par TravelService. Arrivée déterminée par le produit sur la dimension générée, sans téléportation du harnais après le camp initial. Pose native d'un terminal portable dans la portée réelle, confirmation du retour prépayé puis retour au camp enregistré. Les joueurs voyagent successivement, le second socket reste connecté pendant le trajet du premier.

Trois snapshots natifs par voyage (décodé/arrivé/retourné), chacun accompagné du journal durable DONE et de son opération unique. Le coordinateur compare le joueur à l'image active du journal (pending retiré par activation) ; aucune assimilation de l'image de paiement encore pending à l'état actif. Les quantités attendues suivent les mêmes prix par défaut verrouillés dans le profil de test. L'oracle calcule indépendamment les retraits item par item, compare la continuité d'un voyage au suivant et relit les régions pour retrouver les terminaux posés.36transactions et12allers-retours attendus, pas de succès anticipé.

Deux clients FR/EN sur écran3 ; six captures par planète et joueur (décodage, confirmation aller, arrivée, pose, confirmation retour, retour), soit72images attendues. La petite GUI320×180 reste un stress forcé sous le minimum vanilla sélectionnable ; l'autre GUI320×240 est native. Ne pas déduire une certification artistique ou audio de l'existence des PNG.

## Exécution différée

Après compilation ciblée des harnais et commit : `scripts/test-final-runtime.ps1 -Run fg04v1 -PlanetVoyages`, puis le Python existant `scripts/check-final-planet-voyages.py fg04v1`. Identifiant neuf obligatoire ; preuves de toute tentative refusée préservées. Cette campagne est incompatible avec RecoverFromRun afin de ne pas ajouter de fournitures au scénario de reprise en lecture seule. Pas de nouvel envoi réseau ajouté au JAR ; classes sous gameTest exclues du livrable.

À cette écriture : code préparé seulement, non compilé/non exécuté. L'aventure survie continue, les scénarios solo/crash/IO/claims/charge, l'équilibre et les observations visuelles/audio restent leurs propres gates. Aucun boss n'est déclaré combattu par ce parcours et aucun acquis de l'ancien binaire72523… transféré à ce candidat sans preuve.

Préparation compilée : compileGameTestJava0/11s, production/resources UP-TO-DATE. Syntaxe des deux scripts PowerShell et du vérificateur Python relue sans erreur. Aucun résultat de parcours annoncé.

## Résultat fg04v1 — réussi dans sa portée,05 décembre2026

Première exécution, source122d385db23caf9d851b31608e109870c9f9333c et JAR9EC0DA891BD4692627107343570807DA5017D07732C9AF2A4174F0C7C5BF59A3. Serveur6492, clients13224/11436 FR/EN non-OP sur écran3 : wrapper0, oracle indépendant0, trois sorties0 sans forçage et sauvegarde/arrêt normaux.12allers-retours,36opérations distinctes DONE,12terminaux natifs retrouvés dans les régions et72PNG. Inventaires continus, débits exacts, état final6destinations/révision18/aucun crédit ni pending et aucun item du kit restant.1363fichiers principaux comparés au JAR,196classes de harnais exclues. Aucune suite153JUnit/153GameTests ou reprise verte rejouée. PID finaux absents et port25589 libre ; preuve portable V1_SIX_VOYAGES_PAYES_EVIDENCE.txt.

Avertissement natif conservé :2917ms/58ticks de retard à la génération initiale, sans autre prétention de charge. Captures contenant le protocole de banc, toast Minecraft et parfois terrain en cours de chargement : traces du parcours, pas appréciation de rendu ou écoute. Fournitures initiales déclarées, aucun niveau/XP/pouvoir/arme attribué. L'acquisition survie naturelle, les combats/génération détaillée, reprise des atlas dans une nouvelle JVM, solo/IO/claims/charge et qualité artistique/audio restent distincts et ouverts. V1/P0–P7 non validés globalement.
