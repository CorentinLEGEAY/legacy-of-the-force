# Reprise payée : objets réels et expédition Tatooine

## Mini-plan et fichiers

P4-05/P6/CLIENT-08 : étendre les scripts `test-adventure-preparation.ps1` et `run-adventure-test-server.ps1`, la reprise AdventureRecovery serveur/client, ajouter AdventureContinuationValidation, AdventureContinuationClientDriver et `check-adventure-continuation.py`. Continuer la sauvegarde arrêtée `v1jd1`, en copie exclusive et hashée ; ne pas réexécuter la préparation/Ilum ni leurs récompenses.

Le candidat14097007… possède désormais sa galerie native. Cette nouvelle étape observe de vrais objets, hors visualiseur : les deux personnages niveau11, leurs speeders peints, un sabre bleu éveillé et une poignée vide, ainsi que l'atelier/garage/terminal déjà placés dans la sauvegarde payée. Pas de nouveau don, XP, soin, téléportation ou modification du monde par le coordinateur. Le kit initial de l'ancienne préparation était déclaré ; cette continuation ne prétend pas prouver son acquisition par minage naturel.

## Parcours regroupé

Deux clients non-OP FR/EN1280×720 sur écran3. Vues réelles des trois stations et des poignées/sabres possédés. Activation native du sabre éveillé et refus natif de la poignée vide ; vue main droite, changement d'option de bras réellement synchronisé, vue main gauche et troisième personne. Extinction et restauration exacte des données/slots, avant tout craft. Les préférences sont remises à leur valeur précédente. Le chat de banc est effacé localement entre étapes pour les captures ; événements et erreurs restent dans les logs/preuves.

Les quatre nouvelles stations qui demandent du quartz ne sont pas ajoutées artificiellement : les joueurs n'en ont pas. Les fournitures de voyage sont fabriquées via la vraie table et les ingrédients déjà possédés : boussole/carte Tatooine si la carte manque, terminal galactique pour chacun. Le second joueur possède déjà une carte issue du parcours Ilum et ne la refabrique pas. Aucun déblocage de recette ou ajout d'item direct.

Décodage de la carte, confirmation du prix normal de deux cellules (aller+réserve), véritable aller, pose native d'un terminal portable et retour prépayé. Les acteurs voyagent successivement ; aucune modification d'arrivée ou téléportation par le banc. L'atlas Ilum révision3 est étendu à Ilum+Tatooine/révision6. Chaque étape est acquittée par le propriétaire connecté et enregistrée par une vraie sauvegarde/journal natif. L'oracle compare les factures, composants, quantités, UUID et régions ; aucune récompense de boss rejouée. Les deux véhicules peints doivent rester identiques dans les fichiers d'entités.

Les événements PlaySoundSourceEvent de NeoForge21.1.265 constatent le démarrage des canaux natifs d'allumage/extinction du sabre réellement possédé. Ils sont relevés depuis une file concurrente, sans changer l'instance ou le canal. Démarrage de canal et volume positif ne certifient ni la sortie physique du système ni l'appréciation auditive humaine. Aucun son artificiel de fixture n'est envoyé.

## Préparation et exécution différée

`scripts/test-adventure-preparation.ps1 -Run fg04c1 -Mode Recovery -PreparationRun v1jd1 -ContinueJourney`, puis Python existant `scripts/check-adventure-continuation.py fg04c1`. Nouveau Run obligatoire, port25586 libre, candidat/JAR identique aux classes/ressources principales. Le mode de reprise initial conserve son contrôle strict de l'inventaire/recettes/Ilum/loot, puis le coordinateur de continuation observe les nouvelles mutations réellement payées. Son oracle dédié est requis ; ne pas interpréter le fichier client Recovery final marqué continued comme une reprise en lecture seule.

À cette écriture : préparation compilée uniquement (compileGameTestJava0/2s, Java principal/ressources UP-TO-DATE), pas de nouvelle instance ni résultat de gameplay annoncé. Les153JUnit/153GameTests,12voyages et42captures verts ne sont pas à rejouer. Prochaine action : terminer le contrôle syntaxique/préparation, commit, campagne groupée, oracle et revue des images ; corriger les défauts recueillis à la fin. D'autres planètes/boss, solo, reprise atlas, IO/claims/charge, contextes/éclairages non couverts et écoute/qualité finale restent requis. V1/P0–P7 non validés globalement.

Préparation finale compilée0/2s ; Java principal/ressources UP-TO-DATE, même JAR14097007… . Scripts PowerShell et vérificateur Python relus syntaxiquement sans erreur. Aucune nouvelle observation de gameplay annoncée avant la campagne.

## Résultat fg04c1 — continuation payée observée,05 décembre2026

Sourcea43422756b9a991349ba85f39f20ea8c73aced8e, JAR14097007458806A7B77EADE5221A107D397CA9E7D2FED30E7A9101455EF6FD1D. Serveur12260, clients14600/18580 non-OP FR/EN sur écran3,1280×720. Wrapper0, trois sorties0 sans forçage, sauvegarde/arrêt normaux ; PID absents et port25586 libre. Premier oracle arrêté sur pattern absent de la carte shapeless ; prise en charge explicite du type sans forme ajoutée au lecteur, aucune assertion de débit supprimée. Même corpus relu avec oracle0, sans relancer Minecraft.

18PNG d'objets effectivement possédés et stations placées, quatre fabrications natives avec matériaux existants, deux voyages Tatooine/6opérations uniques DONE, deux terminaux posés puis retour, révision atlas3→6 avec Ilum conservé. Sourcev1jd1 inchangée selon hashes, deux speeders peints conservés, identités/composants/ressources vérifiés.1370fichiers principaux comparés au JAR,204classes de harnais exclues. Canaux audio d'allumage/extinction démarrés, pas une écoute humaine.

État réel du sabre : déjà ON dans la source, donc ON dans les trois vues initiales de stations et OFF dans les vues droite/gauche/troisième personne après la première bascule ; seconde bascule restaure exactement ON. Poignée vide inactive. Aucune image de lame ON main gauche prétendue. La vue d'atelier révèle des faces de sol masquées ; pierre native toujours présente, défaut d'occultation et correction future dans V1_STATIONS_OCCLUSION.md. La réussite de paiement ne certifie pas ce défaut visuel.

Preuve portable V1_AVENTURE_CONTINUATION_TATOOINE_EVIDENCE.txt et captures sans retouche : [atelier avant correction](images/V1_AVENTURE_WORKSHOP_BEFORE_OCCLUSION_FIX.png), [main droite OFF réelle](images/V1_AVENTURE_SABER_RIGHT_ACTUAL_OFF.png), [arrivée Tatooine](images/V1_AVENTURE_TATOOINE_ARRIVAL.png). Correctif noOcclusion codé après collecte, non compilé/non observé ; JAR1409… archivé. Reprendre le monde avancé fg04c1 pour vérifier atlas6 et correctif dans une nouvelle JVM sans refaire les paiements ; préserver les preuves originales et produire une preuve distincte. V1/P0–P7 restent non validés globalement.
