# Campagne des douze boss à deux sockets — lancée, non validée

## Écart de couverture traité

Les anciennes preuves réseau et solo du banc BossNetwork couvraient seulement Ilum. La matrice native des douze boss utilisait des acteurs internes, des soins et des dégâts contrôlés. Elle ne pouvait donc pas valider les douze combats avec deux vrais clients.

Le banc réseau existant est étendu par une sélection de planète explicite, sans modification de production. BossNetworkRoute partage uniquement l’itinéraire et les attaques signatures. Le serveur recherche les deux structures générées natives de la planète, conserve leurs débuts/limites, puis observe l’arène réelle. Deux clients locaux non-OP déclenchent le duel, se déplacent, attaquent, parent, utilisent la Force et mangent via les APIs natives. Ils ramassent le butin par le menu réel.

## Préparations et limites explicites

Chaque planète est un monde indépendant avec deux profils neufs : même couple de noms/UUID, mais pas une aventure continue entre six mondes. Le niveau15, le sabre bleu éveillé, l’armure et16pommes dorées sont fournis **une seule fois à l’initialisation**. Les joueurs sont placés au départ de chaque arène générée. Le spawn des mobs ordinaires est désactivé pour isoler les combats. Ces préparations sont enregistrées dans les preuves initiales.

Aucun soin, dégât, énergie, objet ou progression n’est injecté pendant le combat ; les pommes sont réellement consommées et leur compte est borné. Aucun chiffre d’équilibrage ou comportement de boss n’est changé pour faire passer le banc. Les placements de départ sont des téléportations de fixture ; ce parcours ne prouve aucun voyage payé au terminal, découverte libre ou survie depuis zéro. Ces gates restent dans l’objectif V1.

## Preuves exigées

- Deux sockets distincts, mêmes propriétaires vivants jusqu’à la fin, mode survie ; trois JVM distinctes.
- Deux boss de chaque planète, trois phases réellement observées et contribution minimale des deux joueurs.
- Observation native des effets propres de phase2 : déplacement/sable/racines/illusions/chaleur/épreuve/ward/drain selon le boss.
- Signature spécifique réellement commencée et ayant infligé un dégât positif à un des clients. Les marqueurs du banc avertissent les clients après observation ; ils ne déclenchent aucun pouvoir ou dommage serveur.
- Deux récompenses personnelles, XP/alignement exacts selon les reçus natifs ; conservation du même sabre/cristal et évolution de lien sans changement des identités/qualités.
- Butin publié dans l’autel copié à la frontière de victoire, puis exactement présent dans la somme des deux inventaires ; autel vide, reçu natif et cooldown d’arène, aucune victoire en attente ni boss dupliqué en région.
- Captures de vrais framebuffers des trois phases sur les deux clients. Elles doivent être observées séparément avant toute appréciation graphique.

L’oracle planétaire recoupe snapshots, fichiers playerdata/régions, reçus personnels, état d’arène et manifestes de processus. Les contrôles Ilum historiques restent disponibles ; aucune réussite historique n’est remplacée par une assertion plus faible pour couvrir artificiellement les autres planètes.

## Exécution en cours

Compilation `compileGameTestJava` : succès2s. Production non modifiée, JAR72523... conservé, suites de production récentes non inutilement rejouées pour cet ajout de banc.

Commande lancée : `scripts/test-boss-six-planets.ps1 -Run fv1pn1`. Session exec69109. Premier cas fv1pn101 (Ilum), clients14772/4740 observés connectés et premier boss en phase1. Pas de réussite annoncée. Le lanceur enchaîne les cas02..06 sans chevaucher les ports, conserve erreurs et oracles séparés, puis produit `.tools/boss-six-fv1pn1/result.json`. Il continue les mondes indépendants après un échec pour collecter les défauts avant corrections groupées ; un serveur encore à l’écoute interrompt l’enchaînement sans le relancer.

Lors d’une reprise, sonder la même session69109 ou vérifier les processus/port25588 et le journal global `.tools/boss-six-fv1pn1-session.log` avant tout nouveau lancement. Un fichier de statut seul ne prouve pas qu’un processus soit vivant ou arrêté. Ne jamais effacer les mondes pour réutiliser un identifiant. Les résultats seront ajoutés seulement après terminaison et vérification indépendantes.


## Premier résultat observé — Ilum terminé

fv1pn101 : scénario exit0, oracle planétaire exit0. Serveur4252, clients14772/4740, deux sockets ; sorties0 sans forçage, sauvegarde native. Deux boss, phases1/2/3, objets d’arène, signatures HEAVY/NOVA ayant infligé de vrais dégâts, deux contributeurs chacun. Gardien :4parades/3contres ; Givre :4parades/3contres. XP personnelle+1600, alignement net0 avec −25 puis+25 observés séparément ; même sabre/cristal et qualités, butin partagé exact, reçus/cooldowns natifs,12PNG présents, zéro victoire en attente. Oracle compact archivé dans V1_BOSS_SIX_PLANETES_ILUM_EVIDENCE.txt.

La capture phase2 du second client sur le Gardien a été lue : boss, lame et HUD présents. Un toast de tutoriel reste visible dans ce profil neuf ; ne pas en déduire une validation globale de lisibilité ou une absence de notifications gênantes. Les autres captures restent à examiner, PNG valide ne valant pas appréciation.

La même session69109 poursuit automatiquement fv1pn102/Tatooine. Clients18832/2344 observés connectés, Chevalier Errant préparé dans son temple généré. Les cinq paires suivantes ne sont pas déclarées réussies. Reprendre en sondant69109 et le statut natif avant toute relance, conserver le global et tous les mondes.
