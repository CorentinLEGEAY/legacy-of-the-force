# RG14 — preuves techniques, rendu encore à observer

**Mise à jour native : le candidat ci-dessous a provoqué deux crashs `Not building!` au dessin des lames sur Dagobah. Il ne doit pas être distribué.** L'audit statique et les tests verts ne prouvaient pas ce chemin de rendu. Traces : `../combat-rg13/`. Correction développée ensuite : terminer la passe opaque avant d'acquérir le buffer translucide ; nouveau candidat 558B5E4F…, vérification native suivante encore nécessaire.

Candidat 1.3.0-dev : `55F79493521C399E1C39C31C971C3AFD398F22CD34B8FE494CC30C429072522F`. JAR local conservé sous `.tools/global-rg14/candidate.jar` ; aucun nouveau JAR copié dans `dist/`.

- `junit-summary.json` : 173 tests, 47 suites, zéro échec/erreur/ignoré. Les nouveaux cas géométriques vérifient notamment qu'aucune baie vide n'est remplie et qu'un attachement latéral ne reçoit pas une tour artificielle jusqu'au sol. Un pont joint ne multiplie pas les proues internes.
- `artifact-audit.json` : audit statique du véritable JAR, absence de classes du harnais, ressources et déclarations. Aucun démarrage installé prouvé par cet audit.
- `boss-delta.json` : comparaison des entrées ZIP décompressées. Les classes sous `com/legacyoftheforce/bosses/` sont inchangées ; les modèles et rendus client changent. La campagne de gameplay RG13 conserve les mêmes règles et contrôleurs de boss malgré la passe de rendu.
- `source-world.json` : préparation d'une scène de revue, copie sous verrou de 48 fichiers du monde source avancé. Ne prouve pas une connexion client.

Commandes exécutées : `scripts/gradle.ps1 -GradleArguments @('build','--console=plain')`, puis `python scripts/audit-v1-artifact.py .tools/global-rg14/candidate.jar`. Les scripts de vérification ont été exécutés avec le Python existant du runtime et le Java21 local du projet.

Collecte native **non encore exécutée** : serveur isolé via `.tools/global-rg14/server.init.gradle`, `lotf_global_check` pour les quatre plans, puis `scripts/launch-global-art-review-client.ps1 -Run rg14 -PolishOnly`. Attendre la fin de la campagne à deux clients avant d'ajouter un client graphique. Inspecter les 28 images, les éventuels dépassements de texte et l'adaptation des carrosseries ; ne pas présenter ce dossier technique comme une validation esthétique.
