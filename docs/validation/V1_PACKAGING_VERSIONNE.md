# Packaging versionné et remontée fiable des échecs

## Résultat ciblé — fg07t1

Sourcec4d384e, sortie0 ; neuf fichiers PowerShell parsés et quatre modules Python compilés, sans build Java ni lancement Minecraft. Onze vérifications ciblées passent : vrais codes Python0/7, PowerShell9 et argparse2 ; résolutions0.1.0-dev/1.0.0 cohérentes entre Python/PowerShell, doublon/version contenant un chemin rejetés ; installation de ZIP de métadonnées synthétiques avec ancienne copie archivée conservée, canari d'autre mod intact et refus avant mutation. Les fixtures d'installation ne sont pas un nouveau boot NeoForge.

L'audit réel du candidat D3615104C0EFA39525EABF8669FB4B444F881334DF5748C36611D558157F8581 a ensuite reçu son chemin explicite : code OS0 consigné avec le PID réel dans le fichier process.json, identité legacyoftheforce/version0.1.0-dev,715JSON, six ressources de dimension,25mixins communs/2client, zéro harnais,29événements sonores originaux et huit meshes facettés. Rapport .tools/release-tooling-fg07t1/result.json et actual-candidate-static-audit.log/.process.json ; preuve portable V1_PACKAGING_VERSIONNE_EVIDENCE.txt. L'ancien audit manquant n'est pas réétiqueté vert : ce résultat est une nouvelle vérification statique distincte.

Les codes d'échec intentionnels restent non nuls dans leurs métadonnées de processus ; aucun LASTEXITCODE de scriptblock ne décide désormais du résultat du lanceur. Aucun fichier Java/ressource/gradle.properties changé, aucune campagne de gameplay réexécutée. La version officielle reste0.1.0-dev jusqu'à la clôture des phases et du packaging final. Les sections suivantes décrivent la préparation historique.

## Écart constaté à la clôture

Le log brut .tools/final-batch-fg07b1/artifact-audit.log contient une erreur argparse : audit-v1-artifact.py exige le chemin du JAR, omis dans le nouveau lanceur. Le manifeste a néanmoins enregistré exit0 : la capture de statut depuis un scriptblock PowerShell n'était pas fiable. L'affirmation précédente «10contrôles verts» était donc incorrecte pour cet audit. Le manifeste et les traces originaux restent conservés ; aucune réussite rétroactive.

La compilation156JUnit/168GameTests et les JSON complets des oracles installé/groupes/charge ont leurs preuves natives distinctes. Ils ne remplacent pas cet audit statique manquant. Ne pas répéter les campagnes Minecraft pour corriger le compte rendu du lanceur.

Autre écart confirmé : dix références au nom0.1.0-dev dans les outils auraient continué à sélectionner un ancien JAR après un passage à1.0. La version officielle reste encore0.1.0-dev ; aucun changement de version n'est autorisé par cette simple correction de chemins avant clôture des exigences.

## Mini-plan et fichiers

- lotf-artifact.ps1 et artifact_identity.py : identité et chemin issus de gradle.properties, propriétés requises/uniques et composants de nom bornés ; versions futures sans sélection arbitraire d'un autre JAR présent dans build/libs.
- lotf-process.ps1 et test-v1-final-batch.ps1 : chaque contrôle s'exécute dans son propre processus, code OS et PID/dates consignés séparément du log ; plus de décision à partir de LASTEXITCODE traversant un scriptblock. Chemin du JAR fourni à l'audit.
- test-packaged-server.ps1 : un seul artefact installé correspondant à la version et au mod du dépôt. Une ancienne copie n'est désactivée qu'après vérification de son archive par SHA256 et de son identité ; tous les fichiers sont prévalidés avant les déplacements littéraux dans mods/. Aucun effacement/écrasement d'artefact inconnu. Source, destination et copies désactivées consignées.
- Lanceurs final/solo/continuation et checkers Python : même résolution du candidat ; un ancien manifeste de serveur installé conserve son sourceJar explicite.
- audit-v1-artifact.py : identité du mod et version résolue vérifiées et incluses dans le rapport statique.

## Vérification ciblée prévue après le lot de corrections

Un seul lot d'outillage, sans lancer Minecraft : code0/code7 Python, code9 PowerShell et vrai argparse2 ; résolution0.1.0-dev/1.0.0 avec deux implémentations, refus des propriétés dupliquées et versions contenant un chemin ; installation sur fichiers de fixture, ancienne copie archivée conservée, canari d'autre mod intact/refus avant mutation. Puis audit réel du D361… avec son chemin et nouveau mécanisme de processus. Les fixtures d'outillage ne valent pas une nouvelle validation réseau.

États à cette écriture : code préparé, vérifications ciblées NON EXÉCUTÉES. La future version1.0 et son packaging final restent conditionnés par la matrice P0–P7 et leurs preuves ; aucun test vert de gameplay à relancer pour cette seule correction d'outillage.
