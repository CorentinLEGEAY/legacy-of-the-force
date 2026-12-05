# Reprise de l'atlas avancé et sols des stations

## Mini-plan et fichiers

CORE-06/07, PLAN-07, CLIENT-08 et correctif V1_STATIONS_OCCLUSION : étendre les lanceurs aventure avec `ObserveOnly`, les gardes AdventureRecoveryValidation/AdventureContinuationValidation et le pilote AdventureContinuationClientDriver ; ajouter `check-adventure-observation.py`. Réutiliser la sauvegarde arrêtée fg04c1, sans recopier l'ancien v1jd1 à sa place ni refaire les paiements.

La reprise lit explicitement les deux snapshots FINISHED de la continuation réussie. Elle compare ces nouveaux inventaires et atlas (Ilum+Tatooine, révision6) au chargement natif. Elle conserve les anciens fichiers Recovery/Continuation et écrit `adventure-observation-recovery-server.nbt` puis `adventure-observation-server.nbt`. Le sourcePid renvoie au serveur ayant acquis cet état avancé. Le clone reste protégé par le verrou exclusif et les hashes de la source.

## Contrôles groupés

Les deux joueurs non-OP FR/EN sur écran3 conservent leurs objets/UUID, ressources, XP/niveaux, reçus, positions et atlas. Aucun craft, voyage, placement, soin ou ajout d'équipement n'est autorisé par cette branche. Les sept stations sont interrogées nativement pour canOcclude=false ; le récepteur est aussi vérifié à l'état powered. Les quatre déclarations corrigées gardent leur collision pleine préexistante.

Les six véritables sols de pierre sous les ateliers/garages/terminaux des deux camps sont contrôlés par `Block.shouldRenderFace` dans leur monde sauvegardé, puis photographiés. Les images doivent montrer la pierre à travers les volumes ouverts, au lieu du décor sous la plateforme. L'analyseur/borne/vitrine ont déjà noOcclusion ; le récepteur non possédé faute de quartz n'est pas ajouté artificiellement.

La caméra et les préférences de bras sont temporaires. Le sabre éveillé est montré ON dans les vues droite/gauche/troisième personne, en partant de son état réellement sauvegardé ; il reste ON si tel était son état initial. Une éventuelle bascule sert uniquement à observer puis rétablir cet état. La poignée vide reste inactive. Le mode ne réexécute pas les cues d'allumage/extinction déjà constatés dans fg04c1 et ne prétend pas effectuer une écoute humaine.

Six captures par joueur attendues ; serveur et deux clients sortent normalement pour valider la sauvegarde. L'oracle relit les playerdata/régions/journaux, les copies de preuves originales et hashes du monde source. Aucune réussite n'est annoncée avant exécution. Le JAR corrigé doit être compilé et identifié séparément des1409… et9EC… déjà archivés ; leurs preuves restent dans leur périmètre historique.

## Exécution différée

Après compilation ciblée JAR+harnais et commit : `scripts/test-adventure-preparation.ps1 -Run fg04o1 -Mode Recovery -PreparationRun fg04c1 -ContinueJourney -ObserveOnly`, puis Python existant `scripts/check-adventure-observation.py fg04o1`. Nouveau Run obligatoire, port25586 libre. Pas de nouvelle galerie, préparation d'équipement ou reprise des12voyages/153JUnit/153GameTests pour ce delta.

À cette écriture : code préparé seulement, non compilé/non exécuté. Les autres gates de la mission (notamment solo/IO/claims/charge et parcours non couverts) restent requises. V1/P0–P7 non validés globalement.

Préparation compilée : jar+compileGameTestJava0/9s, SHA2562A621F53BB2821097EF6DD7C1D672E0825CA7421B7AFFCF008DD8A2A70F7E59A. Quatre avertissements de dépréciation dans les fixtures existantes, aucune erreur. Scripts PS et vérificateur Python relus syntaxiquement. Aucune observation native annoncée à ce stade.
