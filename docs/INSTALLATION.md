# Installation et exploitation — version 1.1.0

**Livraison actuelle1.1.0 : [JAR](../dist/legacyoftheforce-1.1.0.jar)**, refonte visuelle des items, même gameplay et protocole6. Installer ce JAR sur client et serveur, retirer l'ancien JAR actif du dossier mods/ et conserver une seule version du mod. Les deux programmes graphiques natifs ne demandent aucun shaderpack. [Rapport visuel et48captures finales](13_REFONTE_VISUELLE_ITEMS.md). SHA256 : `55E983A7AECF214BA07D9D6EF354AF897BFEB284A55C32FDD41533FF49504E94`. La livraison1.0 ci-dessous reste historique et disponible séparément.

**Version1.0.0 fonctionnelle livrée** pour Minecraft Java1.21.1, Java21 et NeoForge21.1.265. Force/RPG, sabres modulaires, speeders, six planètes et douze boss. [JAR installable](../dist/legacyoftheforce-1.0.0.jar) · [Rapport de livraison](12_RAPPORT_LIVRAISON_V1.md) · [Guide joueur](GUIDE_JOUEUR.md).

P0–P7 réconciliées avec preuves ; build156JUnit,170GameTests du même code et deux démarrages du JAR1.0 installés. Les vérifications humaines d'appréciation, d'écoute et de confort ainsi que les limites de matériel/mods tiers sont explicites dans le rapport. Empreinte SHA256 : `777D277F8607A27E7D385ECF4088D5459A85F569A2578B81C66BBF50309CE689`.

<details>
<summary>Historique des candidats précédents (statuts à leur date)</summary>

Dernier candidat vérifié : `70E764A8B6D1EAC89461C4926854C2212DE01A513489FB028D4E6CAA1925C1B0`, version `0.1.0-dev`/protocole6 ; installé fg10s2-p/deux boots/oracle0 et avancé fg10s4/deux clients/reprise/oracle0. P0–P6 sont réconciliées dans leurs portées ; finition P7 et version officielle restent à achever. Les paragraphes de candidats antérieurs ci-dessous sont historiques ; les commandes d'installation conservent la version de développement réelle.

État avant la campagne P5 : version officielle `0.1.0-dev`/protocole6 ; dernier JAR vérifié SHA256 `B1D343B161E99A40AD52D421DABA5B07865B36CCCFA5D82504DAD721366F3013` (fg08p1/fg09v1). Les sources postérieures renforcent la sauvegarde des formes et retravaillent les sièges ; elles ne sont pas encore compilées ni vérifiées. Les exemples ci-dessous utilisent la version de développement ; le JAR final1.0 attend la clôture des phases et la campagne regroupée. [Journal courant](03_ETAT_DU_PROJET.md) et [matrice](11_VALIDATION_PHASES_V1.md) font foi. Les paragraphes de campagne ci-dessous restent historiques et rattachés à leurs binaires.

Le candidat D361… a désormais aussi son audit statique effectivement exécuté : fg07t1/code OS0, après correction du lanceur initial qui avait omis l'argument JAR. L'historique erroné est conservé et expliqué dans validation/V1_PACKAGING_VERSIONNE.md. Les outils sélectionnent le nom de fichier depuis gradle.properties et refusent les métadonnées d'une autre version ; le passage officiel à1.0 reste conditionné à la matrice11, sans relancer les anciens parcours verts pour cette seule correction.

</details>

## Versions ciblées

| Composant | Version du dépôt |
|---|---|
| Minecraft Java | 1.21.1 |
| Java | JDK21,64bits |
| NeoForge | 21.1.265 |
| Gradle | Wrapper du dépôt,9.2.1 |
| Mod | legacyoftheforce,1.0.0 |
| Protocole mod obligatoire | 6 pour les sources actuelles |

Ces versions identifient la livraison actuelle. Le binaire prêt à installer est aussi fourni sous `dist/` avec SHA256SUMS. Les candidats et incidents antérieurs sont archivés dans le journal et les rapports de validation.

## Construire depuis les sources

Depuis la racine du dépôt, avec Git et un JDK21 installé :

```powershell
./scripts/gradle.ps1 build --console=plain
```

Le wrapper télécharge Gradle et les dépendances épinglées ; aucun Gradle système n’est requis. Le script détecte le JDK local sous `.tools/java` si JAVA_HOME est absent. Avec JAVA_HOME configuré, les wrappers standard fonctionnent également :

```powershell
./gradlew.bat build --console=plain
```

Sur Linux/macOS, utilisez `./gradlew build --console=plain`. Le résultat prévu est `build/libs/legacyoftheforce-1.1.0.jar`. Installez le JAR principal, pas un éventuel JAR de sources.

## Client et solo

1. Créez une instance Minecraft Java1.21.1 avec NeoForge21.1.265.
2. Fermez le jeu et placez le JAR principal dans `mods/` de cette instance. Gardez une seule version du mod.
3. Lancez le profil NeoForge avec Java21. Vérifiez la présence de Legacy of the Force dans le menu Mods.
4. Pour une première évaluation, créez un monde distinct de vos sauvegardes habituelles. Pour jouer en réseau, installez exactement le même binaire que le serveur.

Les ressources, sons et modèles du mod sont intégrés au même JAR. Aucun pack récupéré dans un jeu ou film n’est requis. Les shaders ne sont pas un prérequis. Les autres mods et plugins de protection doivent faire l’objet de vérifications de compatibilité propres au serveur.

## Serveur dédié

1. Préparez un dossier de serveur distinct et installez le serveur NeoForge21.1.265 pour Minecraft1.21.1 avec son installateur officiel.
2. Utilisez Java21 et les scripts de lancement générés par l’installateur. Prenez connaissance de l’EULA Minecraft et configurez son acceptation vous-même avant l’exploitation.
3. Placez le même JAR dans le dossier `mods/` du serveur. Aucun fichier de test, sourceSet gameTest, compte de test ni monde de campagne n’est à distribuer.
4. Conservez l’authentification Minecraft pour un serveur exposé. Les propriétés `online-mode=false`, ports locaux et comptes des harnais du dépôt sont réservés aux essais isolés et ne constituent pas une configuration de production.
5. Démarrez, laissez apparaître le message de fin de démarrage, puis utilisez `stop` pour un arrêt propre. Installez le même binaire chez les clients avant d’ouvrir les connexions.

Les journaux sont dans `logs/latest.log` et les éventuels rapports dans `crash-reports/`. Les fichiers TOML sont créés par NeoForge : conservez les réglages serveur du monde et les réglages client de chaque instance. Ne recopiez pas aveuglément une configuration de campagne avec ses volumes, permissions et règles de combat.

Les sources du dernier lot de développement exigent le **protocole6** pour l'archive des plans et les nouveaux statuts de menu ;5 introduisait le tableau de compétences étendu. Le JAR de développement9EC0DA89… est compilé, testé en parcours groupé à deux clients et installé sur serveur dédié avec reprise (V1_CAMPAGNE_FINALE_04.md). Il exige le protocole6 ; le JAR historique72523… reste au protocole4. Mettez à jour serveur et tous les clients avec le même JAR identifié ; ne mélangez pas ces versions. La V1 globale reste non validée. Les connaissances sauvegardées par identifiant et anciens plans1/2 gardent leur format. L'archive personnelle ajoute un attachment joueur versionné, à inclure dans les sauvegardes complètes ; ne rétrogradez pas une sauvegarde modifiée avec un ancien JAR.

## Développement interactif et écran3

Le dernier lot ajoute `/lotf diagnostics` pour la console ou un administrateur de niveau2, et `/lotf diagnostics log` pour conserver l'agrégat dans le journal. La commande est présente et exercée dans le JAR9EC0DA89… ; le JAR historique72523… ne la contient pas. Elle affiche temps de tick/collecte et compteurs Force/speeders/arènes, sans écrire les sauvegardes ni charger des chunks. Intervalle minimal configurable40ticks ; aucun sondage automatique. Voir validation/V1_DIAGNOSTICS_RUNTIME.md pour les vérifications et la portée des chiffres.

Depuis le dépôt :

```powershell
./scripts/gradle.ps1 runClient --console=plain
```

Le lancement de développement cible l’écran Windows3, selon les arguments configurés dans le projet. Si cet écran est absent, la fenêtre garde sa position et un avertissement est journalisé. Pour une dérogation explicite :

```powershell
./scripts/gradle.ps1 runClient '-PlotfDisplay=2' --console=plain
```

Ce réglage place la fenêtre Minecraft, sans déplacer les autres applications. Il n’impose aucun écran à une installation normale du JAR. Les scripts `run-adventure-*` et autres campagnes sont des harnais de validation, pas des lanceurs de partie ordinaire.

## Sauvegarder et mettre à jour

Arrêtez proprement le serveur ou quittez le monde solo, puis copiez ensemble :

- Le dossier complet du monde : playerdata, régions, données d’entités, dimensions et `data/legacyoftheforce/` sans filtrer les sous-dossiers.
- Les configurations du serveur et du monde, datapacks et liste exacte des mods.
- Le JAR utilisé, son SHA256 et le commit correspondant si la compilation est locale.

Les reçus RPG, opérations de Force, voyages, transactions rares et véhicules retirés font partie de la sauvegarde. Ne restaurez jamais séparément un vieux playerdata, un seul journal ou une dimension d’un autre instant : ils participent au même état durable. Pour revenir en arrière, restaurez une copie cohérente entière avec son binaire compatible.

Avant une mise à jour, testez la copie dans une instance distincte, gardez l’original, mettez à jour serveur et clients ensemble puis vérifiez chargement et sauvegarde. Ne forcez pas la suppression de données d’un schéma inconnu ; le refus conservateur protège l’original. Aucun retour vers un ancien format n’est promis. La validation de migrations et des parcours de reprise reste une gate de livraison, pas une conséquence d’un démarrage réussi.

## Dépannage

| Symptôme | Action |
|---|---|
| Client refusé, protocole différent | Installer le même JAR sur les deux côtés ; comparer SHA256, Java, Minecraft et NeoForge. |
| Java incompatible | Configurer le lanceur ou le script serveur pour Java21, puis relancer. |
| Recette/commande absente | Vérifier le chargement du mod et la bonne instance ; lire le livre de recettes et le guide joueur. |
| Fabrication refusée | Libérer le curseur, lire le motif, vérifier pièces/permissions/espace ; le serveur contrôle le devis final. |
| Progression ou objet en attente | Conserver les données et logs, corriger stockage/droits/espace disque ; laisser les reprises prévues fonctionner. |
| Blocage de récupération RPG | Après correction du stockage, l’administrateur peut utiliser `/lotf rpg recover` ; voir validation/P1_RPG_REPRISE.md. |
| Fenêtre sur un autre écran | Vérifier la présence de l’écran Windows3 et le log Development window ; le réglage de dev n’est pas actif dans un profil installé ordinaire. |

Pour un défaut reproductible, relevez commit/SHA256, versions, contexte solo ou réseau, actions exactes et logs utiles. Ne publiez pas de jetons, adresses personnelles ou sauvegardes d’autres joueurs.

## Gates avant publication1.0

La campagne finale doit porter sur le binaire actuel et conserver les résultats : compilation/tests, démarrage du JAR installé et redémarrage, solo, deux vrais clients, six voyages, douze combats, progression, protections, inventaires et sauvegardes. Écoute, appréciation artistique, lisibilité et performance réelle demandent des observations en jeu ; les preuves automatisées ne certifient pas ces aspects. Voir [journal](03_ETAT_DU_PROJET.md), [audit](10_AUDIT_COMPLETUDE_V1.md) et [exigences de tests](05_TESTS_ET_SECURITE.md).
