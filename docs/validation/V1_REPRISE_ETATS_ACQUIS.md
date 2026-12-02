# Reprise des états acquis — préparation

Mini-plan CORE-06/07, RPG-04/06 et SPEED-08 : étendre les lanceurs `test-final-runtime.ps1` et `run-final-runtime-server.ps1`, ajouter `FinalRuntimeRecoveryValidation` sous gameTest, l'action client `review_state` et `check-final-runtime-recovery.py`. Réutiliser la campagne arrêtée fg04n5 ; aucune modification du code de production, aucun nouveau don ou téléportation. Les suites153JUnit/153GameTests vertes de la collecte04 ne sont pas à relancer pour ce seul harnais.

Le lanceur exige le même JAR et un manifeste source de sortie propre, puis verrouille session.lock exclusivement pendant la copie vers un dossier neuf. Les hashes de tous les autres fichiers sources sont conservés. Configurations, objets et états joueurs copiés sans réinitialisation ; le coordinateur initial de fixtures est désactivé. Les preuves originales sont conservées sous leur nom ; preuve distincte `final-runtime-recovery-server.nbt`.

Deux nouvelles connexions non-OP FinalOne/FinalTwo, FR/EN sur écran3. Comparaison exacte des objets natifs, archive personnelle, progression/énergie/points, connaissances, maîtrise et santé : avant connexion, en mémoire, relecture après écriture native, après consultation UI et fichiers après déconnexion. Les checkpoints techniques de sauvegarde et le temps du monde évoluent normalement. Aucun test de consommation ou de combat nouveau dans ce parcours de conservation.

L'interface ouvre l'arbre puis le profil par clic réel et liste les archives privées ; trois captures par joueur. L'oracle indépendant relit les fichiers, sockets, actions et images, les hashes du monde source, la restauration de la pierre et l'exclusion des harnais du JAR. Le coordinateur vérifie l'absence de projections/baux temporaires après reprise.

Commandes de la campagne différée : `scripts/test-final-runtime.ps1 -Run fg04r1 -RecoverFromRun fg04n5`, puis Python existant `scripts/check-final-runtime-recovery.py fg04r1`. Identifiant neuf obligatoire. Pas de réussite annoncée avant exécution et oracle. La copie reprend des états acquis sur des fixtures déclarées : ce n'est pas une progression survie naturelle, six voyages payés, un test solo, crash/IO/claims/charge ou une appréciation artistique/audio. Toutes les gates P0–P7 restent ouvertes selon leur preuve propre.

Préparation : compileGameTestJava réussit en2s, production/resources UP-TO-DATE ; analyse syntaxique des deux scripts PowerShell et du vérificateur Python réussie. Aucun test de gameplay lancé à ce stade. JAR9EC… inchangé.
