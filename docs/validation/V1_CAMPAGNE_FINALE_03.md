# Campagne finale 03 — résultats acquis, corrections différées

Source de la collecte : `a4c455f5fab3e0a697b4c607101089eb67a3d590`, protocole6. JAR de développement SHA256 `6A1B89E60D6938569B945AB5FB3FFC1FD27600FA3D391341CAD9A04F8E1EAEF7`. Les changements de code ultérieurs ne sont pas certifiés par ces résultats.

## Résultats effectivement obtenus

- `scripts/gradle.ps1 build compileGameTestJava --console=plain` : sortie0 ;153JUnit,40rapports, aucun échec/erreur/test ignoré.
- Serveur GameTest :147tests requis réussis, arrêt/sauvegarde normaux, sortie0. Les exceptions injectées des cas de récupération restent dans les logs ; ce succès ne prouve pas tous les comportements des nouveaux systèmes.
- Audit statique :715JSON, six ressources de dimensions,29événements sonores originaux, huit maillages de cristaux,25mixins communs/deux clients, aucune classe de harnais distribuée.
- Serveur installé `fg03p1` : deux JVM natives20824/9564, sorties0 sans forçage, même monde sauvegardé puis rouvert. Oracle indépendant `scripts/check-packaged-server.py fg03p1` : sortie0. Chargement Ilum, guides, conservation des conteneurs/écoulement vérifiés dans la portée de ce scénario.
- Correspondance des octets :528classes principales et834ressources identiques entre le développement natif et ce JAR ; aucune surcharge de ressource par gameTest. Il s'agit d'une preuve de packaging.
- Réseau/UI `fg03ui` : copie de la sauvegarde payée arrêtée `v1jd1`, serveur5700, clients20524/16912 sur écran3, deux acteurs non-OP, FR/EN, fenêtre640×480 et GUI320×240. Sorties0 sans forçage. Oracle `scripts/check-v1-ui.py fg03ui --source v1jd1 --preparation v1ap1 --readers` : sortie0.22clics natifs d'inventaire,34captures, deux allers-retours aux vitrines, quatre contrôles de lecture ; inventaires/reçus/identités rares et deux véhicules peints conservés, mine toujours vide et loot non réémis. Les deux stations de vitrine vides sont des fixtures déclarées.
- Relecture agrégée des anciennes campagnes `fv1pn1/fv1pn2/fv1pn3` : sortie0 pour les six paires/douze combats. **Leur ancien binaire72523F52… demeure leur portée**, avec niveau/équipement et placements de fixture. Cela ne certifie ni les nouveaux modèles, ni les nouveaux paramètres, ni six voyages payés ou une aventure continue. Les manifestes initiaux, dont le refus d'oracle Tatooine, sont conservés.

Logs/oracles bruts : `.tools/campaign-final-v1-a4c455f-03/`. Synthèse portable : `V1_CAMPAGNE_FINALE_03_EVIDENCE.txt`. Aucun nouveau lancement nécessaire pour rétablir ces résultats dans le journal.

## Défauts et limites de la collecte

Lecture de la capture réelle `run-adventure-client-one-fg03ui/screenshots/v1-ui-garage.png`, puis des positions des widgets : Plans chevauche Aperçu3D. Le contrôle automatique de l'aperçu par appel direct au widget ne démontre donc pas son accessibilité à la souris. Des statistiques de conduite occupent aussi les rangées de boutons ; correction groupée dans SpeederGarageScreen, à vérifier après le lot de développement. Une sortie d'oracle0 ne constitue pas un jugement de qualité visuelle.

Le brouillon `FinalRuntimeClientDriver.java` existe exclusivement sous gameTest, compilé mais jamais exécuté. Il n'a encore ni coordinateur serveur ni oracle dédié ; il ne valide pas bouclier/archive/diagnostics. Sa finalisation et les lancements sont reportés à la campagne groupée, conformément à la consigne renouvelée de développer d'abord.

Les parcours nouveaux du bouclier/archive/diagnostics, leur conservation/IO/refus, le solo, les voyages réellement payés sur six planètes et l'aventure continue, la charge/protection/équilibrage et l'appréciation graphique/audio restent ouverts. Les nombres ci-dessus n'autorisent aucune validation globale P0–P7 ou release1.0.

## Cadence de reprise

La demande actuelle est de finir les développements/corrections ensemble puis de tester à la fin. Aucun nouveau build, GameTest, serveur ou client lancé pour corriger les positions du garage. Poursuivre les écarts de code confirmés dans les spécifications ; ne pas créer d'extensions facultatives ni de matrices intermédiaires. À la fin du lot, compiler et contrôler les comportements affectés, conserver les résultats antérieurs dans leur portée et corriger ensemble les défauts restants.
