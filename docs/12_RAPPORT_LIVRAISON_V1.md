# Rapport de livraison V1.0 — version fonctionnelle livrée

## Identité et mini-plan final

Périmètre : CODEX_MISSION_AUTONOME.md, décisions00/architecture01, dix SPEC de modules et roadmap P0–P7. Les gates fonctionnelles sont réconciliées dans la matrice11 et les bilans de phase ; le dernier candidat natif C9628FAD… est conservé. La version officielle est préparée à1.0.0, protocole6, sans changement de gameplay. Le descriptif de métadonnées enlève la mention Development build.

Fichiers de livraison : gradle.properties, META-INF/neoforge.mods.toml, README, INSTALLATION, CHANGELOG, présent rapport et journal03. Produire build/libs/legacyoftheforce-1.0.0.jar, auditer son contenu et comparer ses octets au candidat natif ; seul META-INF/neoforge.mods.toml est attendu différent. Vérifier le build et deux démarrages du serveur installé avec reprise, conserver les sorties réelles, archiver le hash, puis déposer le même JAR et son SHA256 sous dist/ dans le dépôt. Ne pas publier de release GitHub séparée ni rejouer les parcours verts sans changement pertinent.

Statut : **V1.0 VALIDÉE dans les périmètres fonctionnels documentés**, P0–P7 réconciliées. Les contrôles humains ci-dessous conservent leur statut propre. Aucun résultat de test ne certifie tous les matériels ou mods tiers.

## Identité finale et résultats réellement collectés

- Binaire : [dist/legacyoftheforce-1.0.0.jar](../dist/legacyoftheforce-1.0.0.jar), **2278229 octets**, version1.0.0/protocole6 ; sources de production20084ad79994177ab50689bfb6d57eee725630bf. Les commits de livraison ultérieurs concernent documentation, vérificateur et copie du même binaire.
- SHA256 : `777D277F8607A27E7D385ECF4088D5459A85F569A2578B81C66BBF50309CE689` ; [SHA256SUMS](../dist/SHA256SUMS). Copie de distribution identique au build, à l'archive et au fichier installé.
- fg12r1 : build officiel réussi25s, **156JUnit/41suites, zéro échec/erreur/ignoré**, tâche test réellement exécutée. Les170GameTests réussis de fg11c2 ne sont pas présentés comme une nouvelle exécution du build1.0.
- Delta ZIP depuisC9628FAD… : **1375 fichiers identiques dont534classes**, aucun ajout/retrait, seul META-INF/neoforge.mods.toml diffère (version/description), dépendances/mixins inchangés. Les dernières observations graphiques fg11s4 restent donc applicables au même code et aux mêmes ressources.
- Deux serveurs réellement installés, PID19000 puis15268, sorties0/non forcées ; Ilum,12guides, journaux/régions et flux vanilla conservés après reprise. Zéro classe de harnais,25mixins communs/3client.
- L'oracle initial ne revendique aucun succès : processus5376/code1, car son texte attendu restait0.1.0-dev. Correction du vérificateur pour lire la version dans le TOML du JAR ; relecture des **mêmes** deux boots, PID18588/code0. Aucun nouveau lancement Minecraft et aucun changement de gameplay. Le résultat rouge original reste intact.
- [Manifestes et sorties réelles](validation/release-1.0.0/manifest.json), [delta binaire](validation/release-1.0.0/release-equivalence.log), [collecte originale](validation/release-1.0.0/result.json), [oracle corrigé](validation/release-1.0.0/installed-server-oracle-corrected.log). Gradle signale des dépréciations avantGradle10 ; le wrapper épinglé9.2.1 reste la cible.

La revue finale recoupe les décisions, dix SPEC et tous les tickets de la roadmap avec les bilans P0–P7 de la matrice11 : aucune nouvelle fonction V1 laissée en attente dans ces bilans. Les fixtures et différences de versions restent attachées à chaque preuve. Les contrôles subjectifs et de compatibilité listés plus bas sont des limites explicites, pas des succès déduits de la compilation.

## Exigences et preuves fonctionnelles

| Périmètre explicite | Preuves de fonctionnement, pas seulement présence de code |
|---|---|
| Un mod NeoForge/Java21, modules internes/protocole/autorité serveur | P0 dans matrice11, audits de packaging et démarrages installés ; contrats core.api, rejets réseau et accès admin. Le JAR exclut les harnais et garde les classes client hors du dédié. |
| RPG1–100, XP/énergie/alignement et sécurité | P1_PHASE, morts/reprises solo/dédié, attribution/anti-fermes et bornes ; dixièmes±0,1mobs/±25boss, points/connaissances/maîtrises conservés. Les niveaux de fixture ne sont pas présentés comme une progression naturelle. |
| Force/vrais blocs/groupes/mobs/pouvoirs | P1/P5_PHASE, fg07b1 groupes/coupure32/reprise/charge, bouclier fg04n5 et seize pouvoirs avancés fg10s4 : déplacements, coûts, dégâts attribués, alignement/niveaux/canaux finis et observations des deux clients. |
| Sabres modulaires et cristaux évolutifs | P2_PHASE/P5_PHASE : composants payés, types/compatibilité, UUID natifs, cristaux/échanges/transferts/stockage/mort/crash ; formes/styles/combat et mêmes cristaux rouge puis blanc/Focus/reprise fg10s4. |
| Speeders fonctionnels/modulaires | P3_PHASE : assemblage payé/conduite/collisions/énergie/garage/maintenance/cargo/plans/permissions/reprises ; Force et cache fg09v1. Rendu des deux sièges et rotation corrigée fg11s4, passager monté normalement, même entité et inventaires conservés. |
| Six planètes et douze boss | P4_PHASE/P6_PHASE, génération/minage/structures, fg04v1 douze trajets payés et réconciliation fg07a1 de douze combats réels à deux sockets, loot/victoires exacts et sans attente. Chaque preuve garde sa version et ses préparations. |
| Progression libre/quêtes/holocrons/contenu | P4_PHASE/P6_PHASE, journaux personnels, découvertes et retours, recettes/crafts natifs ; aventure ap4→ad4→ar1/ar3 et solo fg05s6. Aucune quête ne devient un verrou obligatoire ajouté. |
| Sauvegardes/protections/MP/performance | Journaux/transactions des bilans de phase, vrais kills à leurs frontières et cas IO séparés ; charge32 mesurée et deux clients natifs. Pas de garantie de tous les mods de claims ou de100joueurs déduite. |
| Visuels/FR-EN/sons/contrôles et livrables | P7_PHASE : galeries et vrais objets vus, ressources originales CREDITS, options/profils/reload, UI bilingue/petite fenêtre ; guide, installation, équilibrage, tests/sécurité et changelog. JAR1.0 et hash livrés ci-dessus. |

Les détails de sources/versions/PID/commandes/erreurs sont conservés dans docs/validation. Une preuve étroite n'est pas étendue à tous les modes : assemblage et véhicule de fixture restent distincts, IO injectée et kill OS aussi. Les dernières classes de gameplay sont inchangées depuis le candidat natif ; la comparaison binaire finale le confirme (1375 fichiers identiques).

## Vérifications humaines et limites pratiques

| Contrôle | Statut et procédure reproductible |
|---|---|
| Appréciation artistique globale | À valider par humain : installer le JAR, comparer les profils graphiques, regarder sabres/cristaux/modules en inventaire, en main, au sol et aux ateliers, puis sièges en F5. Les images attestent le rendu observé, pas un jugement universel de beauté. |
| Écoute/mixage subjectif | À valider par humain : sons activés, allumer/éteindre/parrer au sabre, moteur du speeder puis télégraphes des boss ; régler le mix dans les options. Formats et ressources originales sont contrôlés, pas l'écoute humaine. |
| Confort physique des contrôles | À valider par humain : remapper les touches, tenir le mode Force et ajuster à la molette, tester rotation/dépôt et conduite/maintien de Shift. Commandes et entrées natives ont leurs preuves ; une pression très courte injectée n'est pas un maintien. |
| Longue aventure et matériel/mods tiers | À valider dans la configuration concernée : copie cohérente d'un monde, mêmes JAR client/serveur, rythme1–100 et charges adaptées ; vérifier chaque mod de protection installé. Les valeurs sont initiales/configurables et le benchmark est lié à son matériel/scène. |

Les trois premiers jugements subjectifs ne peuvent pas être certifiés par des logs. Une vérification simplement non exécutée n'est pas rebaptisée impossible : les parcours fonctionnels requis ont des preuves distinctes dans la matrice, et les observations humaines ci-dessus conservent leur statut.

Un ancien profil de cadrage a planté dans glfw.dll/RenderSystem.limitDisplayFPS, son témoin a été expulsé pour spam ; rapports et logs conservés, causes non établies. La dernière observation à deux clients sous VSync s'est terminée normalement, sans affirmer une correction générale du driver. Un refus garage initial non reproduit et les erreurs des harnais ne sont pas effacés ; les collectes corrigées ont leurs propres statuts. Voir P5_CLOTURE et V1_DESIGN_SIEGES.

SPEED-09 et FORCE-08 ont une formulation différente du niveau95 ; journal/P2_CLOTURE conservent la contradiction et la proposition d'harmonisation. La projection95 reste future selon FORCE-08, comportement le moins destructif retenu ; aucune extension de vaisseaux/factions/moteur universel ajoutée.

## Installation, configuration et sauvegardes

Minecraft Java1.21.1, JDK21, NeoForge21.1.265, même JAR sur client et serveur. Voir INSTALLATION.md et GUIDE_JOUEUR.md. NeoForge génère les TOML de configuration du client/serveur/monde ; définitions et valeurs initiales dans04_EQUILIBRAGE, catalogues datapack dans le JAR. Ne pas distribuer les profils/worlds de campagne ou leurs réserves de fixture comme des réglages normaux.

Sauvegarder le monde entier et ses configurations/reçus/journaux avec le JAR identifié, serveur arrêté proprement. Ne pas mélanger un ancien playerdata avec un journal/dimension plus récent. Formats inconnus conservés en lecture sûre ; aucun downgrade destructif promis. Les instances de développement ciblent l'écran3 ; une installation normale n'impose pas cet écran.
