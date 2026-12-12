# RG15 — première collecte, défaut visuel conservé

11 PNG natifs originaux, client2008 sur écran3, arrêt normal0. Candidat2F07D4DF… du commit1b140ee. Trois angles de la moto basse de production, profil/garage/choix de modèles/brouillon moto aux échelles2/3. Le collecteur contrôle présence, menu, huit modules et largeurs du garage ; ses11 contextes sont verts, pas une approbation artistique ni un test de conduite. Les nouveaux libellés garage n'ont plus de dépassement.

Inspection réelle : équipements abaissés mais siège trop massif ; dialogue Modèles flouté sous ses boutons, donc explications illisibles. Minecraft1.21.1 appelle `renderBackground` depuis `Screen.render` : le second passage floute le panneau déjà dessiné. Ce défaut n'est pas détecté par le contrôle de type du menu. Les PNG et résultats restent intacts ; correction et nouvelle collecte séparées.

La scène de véhicule est figée et créée par le harnais : elle emploie les huit mêmes modules que la fabrique de production, mais ne prouve ni fabrication payante ni pilotage. Le paiement réel et la sauvegarde sont couverts séparément par les GameTests embarqués, pas par deux clients. La copie de monde source est documentée dans `source-world.json` ; aucun monde utilisateur modifié.
