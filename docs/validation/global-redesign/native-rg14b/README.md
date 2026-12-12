# RG14b — 28 captures natives, deux défauts de largeur

Candidat301CCC1F52B5F5DC27CCA7A78B2C821A1C92F82EAB51F66354A598C11207EC9E. Les64 fichiers originaux sont hashés dans `manifest.json` ; les images sont non retouchées.

- 12boss en trois quarts : nouveau rendu radial des sabres, cœur clair réellement visible. Sujets figés, ne prouve pas les combats ni les animations en mouvement.
- 4véhicules ×3angles : véritable plan de départ et trois exemples, tous acceptés par le validateur natif. Préflight `LOTF_GLOBAL_PROTOTYPES_VALID 4` dans `server.log`. Démonstration gratuite du rendu, pas paiement de fabrication ou conduite.
- Profil et garage ×2échelles : vrais menus et support au sol contrôlé. Les deux cas garage sont **rouges** au contrôle de largeur : FR `part_short_engine_racer`74px/70 et `status_short_too_far`132px/130. Les26 autres contextes sont verts. Les deux libellés ont été raccourcis ensuite dans les sources ; leur nouvelle largeur native n'est pas certifiée par ces PNG.

Client21428 sur écran3, sortie0 ; arrêt serveur demandé par le client opérateur à la fin, sauvegarde complète observée, runner0. Aucun crash de rendu. Le contrôle automatisé mesure la présence/contexte et les textes, pas la qualité artistique. Les véhicules restent à améliorer : plusieurs équipements sur des supports trop hauts et grand modèle encore trop transversal. Aucun benchmark FPS, test solo, reprise de combat, coût de construction ou certification finale n'est revendiqué.

`artifact-audit.json`, `boss-delta.json`, `junit-summary.json` : audit statique du JAR, comparaison des classes de gameplay boss inchangées et173JUnit/47suites sans échec au build. `source-world.json` conserve la copie sous verrou des48fichiers du monde source avancé. `server-preflight-first.log` est le premier préflight corrigé, avant ajustement de la seule caméra et nouvelle ouverture.
