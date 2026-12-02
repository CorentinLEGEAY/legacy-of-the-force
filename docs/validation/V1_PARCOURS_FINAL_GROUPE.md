# Parcours final regroupé — code de validation préparé

## État : non compilé, non exécuté

Les correctifs de production connus sont intégrés : a411d64 (garage),655ccc0 (ordre des impacts du bouclier),6d657a9 (confirmation des sauvegardes RPG/kyber). Le JAR6A1B89E6… et les153JUnit/147GameTests acquis sur a4c455f sont antérieurs. Cette préparation ne lance aucun build, test, serveur ou client, et ne ferme aucune gate.

Mini-plan/réalisation : FinalRuntimeValidation serveur, FinalRuntimeClientDriver, run-final-runtime-server.ps1, test-final-runtime.ps1 et check-final-runtime.py ; ce rapport et le journal. Le harnais reste exclusivement dans gameTest, jamais dans le JAR installé. Les scripts sont des outils de développement, pas une fonctionnalité livrée au joueur.

## Scénarios regroupés

1. Archive : deux propriétaires/sockets non-OP, chacun avec trois plans de fixture valides. Sauver A/B, refuser C au plafond2 sans altérer l'item ; refuser le chargement d'un ID privé du pair ; listes privées ; charger A dans l'item B en gardant l'UUID destinataire, mettre à jour cet ID malgré le plafond, demander/confirmer l'oubli de A en conservant son item. Relecture de tous les plans, auteurs/UUID/modules et tags d'archive. Clics natifs sur Aperçu3D, Retour puis Plans au garage, rectangles disjoints et inventaires/connaissances inchangés.
2. Diagnostics : commande envoyée par chaque vrai client non-OP, aucune réception de l'en-tête réservé ; vrai appel console puis répétition immédiatement refusée ; compteurs joueurs/baux recoupés et progression/inventaires inchangés. Le snapshot ne vaut pas profilage de charge.
3. Bouclier : apprendre perception/saut/vitesse/réflexes par commandes normales, puis le bouclier par le bouton réel de l'arbre ; coût cumulé du catalogue consommé (quatre points par défaut pour cinq connaissances, Perception étant gratuite). Refuser sans couverture sans énergie/cooldown gagnés. Saisir une vraie pierre, la déplacer par le regard du client pour sortir de la vraie ancre solide, armer le pouvoir. Cinq flèches physiques : ordinaire hostile absorbée, victime avant couverture réellement blessée, flèche de joueur récupérable non absorbée et blessant réellement le porteur, spectrale absorbée puis dernière charge absorbée. Trois débits exacts observés entre Pre et effet payé, contexte du vrai tireur, maîtrise une fois pour ce même contexte. Annuler la prise puis vérifier la pierre restaurée, aucun bloc mobile/bail résiduel. Relecture des fichiers natifs, dégâts et images.

Le serveur reçoit uniquement des acquittements numérotés d'actions de test ; ils ne changent aucun gameplay. Commandes, apprentissage, clics et regard sont effectués par le vrai client. Le serveur lit les états obtenus et les événements de la physique réelle. Il collecte les assertions de cas indépendants quand les clients ont terminé leurs actions ; perte de socket ou action inachevée bloque la poursuite sûre et conserve une preuve incomplète. Les assertions des observateurs de projectile sont reportées au coordinateur, sans faire planter volontairement le serveur.

## Fixtures et portée explicites

Monde neuf loopback127.0.0.1:25589, deux clients Java distincts FinalOne/FinalTwo, survie non-OP. **Attribution initiale déclarée**, pas une progression gagnée : niveau35/34points/100énergie, trois plans finis chacun, camp/garage/pierre. Profil serveur de test : archive plafonnée à2, régénération Force0, spawns naturels et régénération naturelle de santé désactivés. Les défauts livrés ne sont pas changés. Aucun rééquipement, attribution de points/énergie ou téléportation joueur après cette préparation.

Tireur squelette sans IA, vache intermédiaire et flèches sont des fixtures explicitement créées pour sonder la physique native, pas des tirs autonomes d'IA ou d'un joueur ayant payé des munitions. La vache est retirée seulement après la preuve de son dommage ; les flèches doivent finir par la logique du jeu, pas par nettoyage du harnais. Les blocs suivent les coordonnées et journaux réels. La source conserve son ancre solide, qui ne doit pas être supprimée pour faciliter le cas.

Écran3 demandé à chaque Java. Client FR640×360 : GUI de stress320×180 imposée par Window.setGuiScale(2), **sous le minimum sélectionnable vanilla**, explicitement enregistrée dans la preuve. Client EN640×480 : GUI native320×240. Les clics passent par mouseClicked/mouseReleased, avec conversion du canevas adaptatif du garage ; aucun onPress direct. L'arbre doit réellement paginer sur le premier client et rester sur une page sur le second. Les PNG attestent des framebuffers ; la qualité graphique, la narration et l'audio demandent encore observation.

Le validateur indépendant exige trois cas réussis, sorties propres des trois JVM, sockets distinctes/non-OP, actions et images, UUID/composants/points/maîtrise et archives relus dans les vrais playerdata, pierre dans la région native et conservation des items des clients. Il compare également les octets de toutes les classes/ressources principales avec le JAR identifié et refuse un harnais distribué. Les scripts conservent les mondes/preuves et refusent de réutiliser un identifiant. Le préflight des octets a lieu avant lancement des instances : un vieux JAR ne doit pas accompagner des classes de dev plus récentes.

## Exécution prévue en fin de lot — aucune commande exécutée ici

Après commit du lot complet : une compilation/suite regroupée `scripts/gradle.ps1 build compileGameTestJava --console=plain`, puis la suite GameTest globale (incluant les six cas préparés collisions/sauvegardes), audit du JAR/serveur installé selon les besoins du nouveau binaire, puis `scripts/test-final-runtime.ps1 -Run <neuf> -PythonPath <python-existant>` et `<python-existant> scripts/check-final-runtime.py <neuf>`.

Ne pas répéter les campagnes inchangées pour un nouveau libellé. Conserver les échecs bruts, collecter les cas indépendants et corriger ensemble ; revalider seulement les comportements affectés et les gates encore manquantes. La compilation du nouveau harnais n'a pas encore eu lieu : des erreurs de compilation ou de banc restent possibles, sans présumer un défaut de production.

Ce parcours ne remplace pas : solo, apprentissage survie, voyages payés sur six planètes et aventure continue, douze combats sur le nouveau binaire, IO/crash/mort/restart des nouvelles écritures, protections/charge/équilibrage et appréciation graphique/audio. Les essais spécifiques kyber de6d657a9 restent eux aussi requis. **V1/P0–P7 non validés globalement.**
