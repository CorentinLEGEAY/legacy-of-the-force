# Legacy of the Force

**Refonte globale 1.3.0 en développement** : douze costumes de boss, sept métiers d'habitants, carrosseries de speeders, interfaces et nouveaux lieux planétaires. [Galerie de 29 captures originales en jeu](website/redesign.html) : portraits, duels, marche dans les refuges et conduite à deux. [Développements, preuves et limites](docs/16_REFONTE_GLOBALE.md). La page principale ci-dessous conserve ses captures 1.2.0 ; les JAR livrés dans `dist/` ne sont pas remplacés par ce candidat de développement.

[Page de présentation du mod](website/index.html) : galerie de 12 captures natives, six planètes interactives, fonctionnalités et installation. Ouvrir le fichier localement ou [lancer l’aperçu web](website/README.md). [Session photo et vérifications](docs/15_PAGE_PRESENTATION.md).

**Version1.1.0 — refonte visuelle livrée.** [JAR installable](dist/legacyoftheforce-1.1.0.jar) : pièces mécaniques détaillées, matériaux réactifs, cristaux facettés, finitions et supports de speeders. [Captures natives, preuves et limites](docs/13_REFONTE_VISUELLE_ITEMS.md). Minecraft1.21.1 / Java21 / NeoForge21.1.265. Le gameplay de1.0 est conservé ; installer1.1.0 sur client et serveur.

**Version1.0.0 fonctionnelle livrée** pour Minecraft Java1.21.1, Java21 et NeoForge21.1.265. Force/RPG, sabres modulaires, speeders, six planètes et douze boss. [JAR installable](dist/legacyoftheforce-1.0.0.jar) · [Rapport de livraison](docs/12_RAPPORT_LIVRAISON_V1.md) · [Guide joueur](docs/GUIDE_JOUEUR.md).

P0–P7 réconciliées avec preuves ; build156JUnit,170GameTests du même code et deux démarrages du JAR1.0 installés. Les vérifications humaines d'appréciation, d'écoute et de confort ainsi que les limites de matériel/mods tiers sont explicites dans le rapport. Empreinte SHA256 : `777D277F8607A27E7D385ECF4088D5459A85F569A2578B81C66BBF50309CE689`.

<details>
<summary>Historique des candidats précédents (statuts à leur date)</summary>

Dernier état : candidat `70E764A8B6D1EAC89461C4926854C2212DE01A513489FB028D4E6CAA1925C1B0`, toujours `0.1.0-dev`/protocole6. Les sauvegardes des formes et le parcours avancé sont vérifiés à deux clients puis dans une autre JVM (fg10s4,79captures) ; serveur installé/deux boots également vérifié. [P5](docs/validation/P5_PHASE.md) et [P6](docs/validation/P6_PHASE.md) sont réconciliées avec leurs preuves et préparations déclarées. P7, l'observation des nouveaux sièges et la livraison officielle restent en cours. Les points ci-dessous retracent les candidats antérieurs ; [le journal courant](docs/03_ETAT_DU_PROJET.md) fait foi.

État avant la campagne P5 : développement V1 en cours, socles P0–P4 réconciliés. Dernier candidat vérifié : `B1D343B161E99A40AD52D421DABA5B07865B36CCCFA5D82504DAD721366F3013`, version `0.1.0-dev`, protocole6 ; campagne atelier fg08p1 et rendu/Force speeder fg09v1. Les sources ajoutent depuis une confirmation renforcée de sauvegarde des formes de combat et une finition des sièges, **non compilées/non vérifiées**. Les prochaines validations sont regroupées après le gel des développements. Voir [état du projet](docs/03_ETAT_DU_PROJET.md), [matrice P0–P7](docs/11_VALIDATION_PHASES_V1.md) et [lot P5](docs/validation/P5_CLOTURE.md). Aucune release1.0 annoncée.

Les campagnes et candidats décrits ci-dessous sont historiques ; leurs versions et portées restent distinctes du dernier code source.

L'audit statique omis par le premier lanceur de campagne06 a été réellement complété dans fg07t1 après correction, sur le même JAR D361… ; aucun test de gameplay rejoué. Les outils suivent maintenant la version de gradle.properties. Voir [rectification et preuves](docs/validation/V1_PACKAGING_VERSIONNE.md) et [matrice de clôture](docs/11_VALIDATION_PHASES_V1.md) : la version officielle reste0.1.0-dev jusqu'à validation des phases restantes.

Candidat historiqueD3615104… (source de production9b7bcf7) : distance des blocs/groupes réglable et enveloppe bornée à la portée ; campagne regroupée fg07b1 verte avec156JUnit/168GameTests, serveur installé sauvegarde/reprise, rotation/distance/dépôt/projection à deux clients, vraie coupure en maintien32 et reprise dans une nouvelle JVM. Mesure actuelle32blocs :~20ticks/s et p95pré/post1,7525ms, FPS29–30 limités30. Voir [preuves et limites](docs/validation/V1_CAMPAGNE_FINALE_06.md). Les résultats ci-dessous restent historiques et rattachés à leurs binaires ; la clôture P0–P7/livraison est encore en cours, aucune release1.0 annoncée.

Candidat antérieur26A75E3B… (source de production7051c03) : réutilisation des données de rendu speeder,153JUnit/153GameTests verts, audit JAR et deux démarrages du serveur installé avec reprise vérifiés. Solo avancé fg05s6 également vérifié : point/compétence conservés après nouvelle JVM, sabre, saut, pilotage, fabrication/voyage payés et atlas8 ; source inchangée. Les candidats et résultats cités ci-dessous restent historiques et rattachés à leurs binaires. Voir [campagne05](docs/validation/V1_CAMPAGNE_FINALE_05.md) et [installation](docs/INSTALLATION.md).

Candidat antérieur2A621F53… : correction des faces de sol des stations et reprise dédiée de deux atlas avancés vérifiées (fg04o1), sans refaire les paiements. Objets/RPG et reçus conservés,12captures réelles, trois arrêts normaux. Voir [rapport](docs/validation/V1_REPRISE_ATLAS_SOL.md). Ce JAR de développement ne constitue pas une release1.0.


Candidat visuel construit le05 décembre2026 : JAR14097007… avec sept stations mécaniques refaites. Compilation et galerie native fg04a1 réussies :42captures, deux clients et reload. Contextes réellement joués, audio et qualité finale restent à vérifier. Les preuves de gameplay/reprise/voyages du JAR9EC… restent historiques et rattachées à ce binaire archivé. Voir [galerie native](docs/validation/V1_GALERIE_ASSETS_NATIVE.md).


Mod unique Minecraft Java1.21.1 / NeoForge21.1.265 / Java21. **Version de développement ; V1.0 non validée.** Le code actuel comprend progression Force1–100, pouvoirs et vrais blocs mobiles, sabres modulaires/kyber, speeders, six planètes et douze boss. Les premières campagnes ont vérifié144GameTests standards,138tests unitaires, le JAR installé après redémarrage et une boucle guidée à deux clients vers Ilum avec boss/retour/personnalisation. Une matrice dédiée a ensuite vérifié les douze combats sur six dimensions avec acteurs contrôlés, effets de phase et dégâts réels de signature, puis relecture des sauvegardes. Le solo et les deux clients sur toutes les planètes, les pannes et la finition globale restent à vérifier ; les preuves sont rattachées à leurs binaires.

- Force : arbre de18pouvoirs et pratiques historiques, groupes/rotation/projection, touches reconfigurables et maîtrise. Le bouclier de débris lié aux vrais blocs maintenus est compilé et exercé à deux clients (tirs, coûts, charges, restitution) ; solo/IO/charge restent ouverts. Voir le journal pour les conditions serveur.
- Sabres :25pièces/cinq types, double maniement/formes, six familles de cristaux, éveil/rituels, finitions/gravures et aperçu orbital. Atelier valide ressources et identités.
- Speeders :17modules, trois classes/grilles, passagers invités, cargaison, dégâts/entretien, quatre couleurs/motifs, répartition des masses et plans nommables. Archive personnelle plafonnée, chargement/oubli et confidentialité exercés à deux clients ; cycle de vie/IO encore ouverts ; fabrication et entretien restent serveur.
- Exploration : Ilum, Tatooine, Endor, Mustafar, Dagobah et Jedha, chacune avec ressources/structures/cristal et deux boss codés. Journal d’expéditions et sept rôles de PNJ, dialogues/aide/réputation distincte de l’alignement.
- Finition : profils graphiques, accessibilité, aperçus des ateliers, LOD speeder, sprites et audio originaux. Leur qualité visuelle/auditive et leur performance attendent observation en jeu.

Statut précis : [journal](docs/03_ETAT_DU_PROJET.md), [audit des écarts](docs/10_AUDIT_COMPLETUDE_V1.md), [campagnes prévues](docs/09_LOTS_V1.md), [preuves d’intégration](docs/validation/V1_CAMPAIGN_02.md), [parcours et correction d’éligibilité](docs/validation/V1_CAMPAIGN_03_PARTY_JOURNEY.md). Aucun JAR de développement ne constitue une release1.0 vérifiée.

## Jouer et installer

- [Guide joueur](docs/GUIDE_JOUEUR.md) : première expédition, Force, sabres, speeders, commandes et contrôles.
- [Installation et sauvegardes](docs/INSTALLATION.md) : versions épinglées, solo, serveur, lancement sur écran3 et mise à jour cohérente.
- [Changements](CHANGELOG.md) et [crédits des ressources](docs/CREDITS.md).

**Dernière collecte groupée** :153JUnit et153GameTests requis réussis, JAR audité, parcours natif à deux clients FR/EN sur écran3 (archive, diagnostics, bouclier, vrais clics du garage) et serveur installé sauvegarde/reprise vérifiés. Empreinte du JAR testé : `9EC0DA891BD4692627107343570807DA5017D07732C9AF2A4174F0C7C5BF59A3`, protocole6. Les fixtures et limites sont explicites ; aucun résultat n'efface les essais refusés. Voir [preuves et portée](docs/validation/V1_CAMPAGNE_FINALE_04.md) et [journal courant](docs/03_ETAT_DU_PROJET.md). Les douze combats historiques restent liés à leur ancien binaire et à leurs fixtures ; solo, six voyages payés/aventure continue, sécurité/charge et finition globale restent ouverts. Aucune release1.0 annoncée.

</details>

## Objectif
Construire **un mod Minecraft Java unique**, organisé en modules internes, mêlant survie Minecraft, RPG Star Wars, combats, Force physique, sabres laser personnalisés et évolutifs, speeders construits sur mesure et exploration de six planètes. Direction artistique : **monde Minecraft + équipements et effets cinématographiques**.

## Premier démarrage avec Codex
1. Copiez le contenu de ce dossier à la racine d'un **dépôt Git**. Ouvrez ce dépôt dans Codex.
2. Faites lire à Codex **`AGENTS.md`**, puis **`docs/00_DECISIONS.md`**, **`docs/01_ARCHITECTURE.md`**, **`docs/02_ROADMAP.md`** et la fiche du module concerné.
3. Commencez par **l'étape P0** : amorcer le projet Gradle/NeoForge, lancer client et serveur de développement et vérifier que le JAR se construit.
4. Suivez la cadence autorisée du projet : développements par lots, puis campagnes de tests groupées et corrections ; ne validez aucune phase sans preuves.
5. Faites actualiser `docs/03_ETAT_DU_PROJET.md` après chaque tâche terminée.

## Structure du dossier
```text
legacy-of-the-force/
├── AGENTS.md                          Consignes permanentes de Codex
├── README.md                          Porte d'entrée
├── docs/
│   ├── 00_DECISIONS.md                Vision, règles figées et hypothèses
│   ├── 01_ARCHITECTURE.md             Dépendances, API, sauvegardes, réseau
│   ├── 02_ROADMAP.md                  Phases et tickets ordonnés
│   ├── 03_ETAT_DU_PROJET.md           Journal des tâches (à maintenir)
│   ├── 04_EQUILIBRAGE.md              Règles chiffrées initiales
│   ├── 05_TESTS_ET_SECURITE.md        Tests de conformité et anti-exploits
│   ├── 06_DIRECTION_ARTISTIQUE.md     Style, modèles, effets, accessibilité
│   ├── 07_CATALOGUE_DONNEES.md        Schémas et exemples de données
│   └── 08_PROMPTS_CODEX.md            Prompts prêts à copier
└── modules/
    ├── core/SPEC.md                   Infrastructure commune
    ├── rpg/SPEC.md                    XP, niveaux, alignement, compétences
    ├── force/SPEC.md                  Télékinésie, pouvoirs, cibles
    ├── lightsaber/SPEC.md             Sabres, cristaux, combat
    ├── speeder/SPEC.md                Constructeur et simulation
    ├── planets/SPEC.md                Dimensions, voyages, ressources
    ├── bosses/SPEC.md                 12 boss, IA, arènes, récompenses
    ├── quests/SPEC.md                 Holocrons, PNJ, factions, quêtes
    ├── client/SPEC.md                 HUD, menus, contrôle, effets visuels
    └── content/SPEC.md                Blocs, items, recettes, équilibre
```

## Règles non négociables
- **Un seul mod**, identifiant `legacyoftheforce` ; aucun mod supplémentaire obligatoire sans décision explicite.
- **Gameplay côté serveur** : le client envoie une intention, le serveur valide, applique et synchronise.
- **Sauvegarde fiable** : jamais de duplication/perte d'objets, de blocs ou de véhicules après crash, mort, déconnexion, changement de dimension.
- **Un monde Minecraft jouable** : ne pas supprimer les mécaniques vanilla ; protéger les constructions des autres joueurs.
- **Data-driven** : valeurs d'équilibrage dans des fichiers de configuration/données, pas dispersées dans le code.
- **Fonctions de base avant effets sophistiqués** : une démonstration jouable prime sur les modèles finaux.

## Technologie de départ — décision révisable une seule fois avant P0
- **Minecraft Java 1.21.1 + NeoForge 21.1.x + JDK 21**, pour partir d'une documentation de version explicite et réduire les erreurs d'API.
- Choisir et verrouiller dans Gradle une version **réelle et disponible** de NeoForge 21.1.x avant le premier commit de code ; **ne jamais inventer un numéro de version**.
- Vérifier avant installation de bibliothèques optionnelles (animation, shaders, etc.) qu'une version compatible existe.
- Si le portage vers une version plus récente est souhaité, le faire par ticket séparé, après validation de P0.

Docs utiles : https://docs.neoforged.net/docs/1.21.1/gettingstarted/ ; https://docs.neoforged.net/docs/1.21.1/items/datacomponents/ ; https://docs.neoforged.net/docs/1.21.1/datastorage/attachments/ .

## Ce qui reste à inventer / valider
Les valeurs de design non verrouillées restent à calibrer par tests. Le journal distingue les fonctionnalités codées de celles effectivement validées sur un binaire identifié. Aucun asset officiel Star Wars n'est fourni dans ce dossier : créer des graphismes/sons originaux, et vérifier le cadre juridique avant diffusion publique.

## Développement exécutable

Les systèmes présentés en introduction sont intégrés au code de développement. La V1.0 n’est pas terminée : les phases restent soumises aux preuves du journal, et les campagnes doivent porter sur le binaire actuel. Le JAR build/libs/legacyoftheforce-0.1.0-dev.jar reste un artefact de développement. Les rapports sous docs/validation distinguent observations et contrôles automatisés, avec leurs limites.

Prérequis : JDK 21 x64, Git. Le wrapper télécharge Gradle et les dépendances NeoForge 21.1.265. Aucun Gradle global nécessaire.

```powershell
./scripts/gradle.ps1 build --console=plain
./scripts/smoke-server.ps1
./scripts/gradle.ps1 runClient --console=plain
```

Avec JAVA_HOME configuré, les commandes standard `./gradlew.bat build` (Windows) ou `./gradlew build` (Linux/macOS) fonctionnent également. Le JDK local dans `.tools/java` est détecté par le script PowerShell.

Les clients de développement ciblent l'écran Windows3. Changer temporairement ce choix avec `./scripts/gradle.ps1 runClient -PlotfDisplay=2 --console=plain`. Le placement intervient une fois au démarrage de la fenêtre de jeu et ne déplace aucune autre application. Si l'écran demandé est absent, le client conserve sa position et écrit un avertissement. Les lancements installés ordinaires n'imposent aucun écran.

Le smoke utilise exclusivement `127.0.0.1:25575`, un monde isolé conservé entre lancements, et vérifie démarrage + arrêt + sauvegarde. Les configurations de dev ne remplacent pas un serveur de production authentifié.

Profil : `/lotf profile` affiche aussi l’orientation calculée par le serveur. Dans la section `[rpg]` de `config/legacyoftheforce-server.toml`, `alignmentThresholds = [-500, -200, 200, 500]` règle les quatre seuils de présentation en dixièmes (obscur confirmé/tendance obscure/tendance lumineuse/lumineux confirmé). Garder quatre entiers strictement ordonnés autour de zéro ; une liste invalide est corrigée intégralement aux défauts par NeoForge. Une surcharge par monde est possible sous `world/serverconfig/legacyoftheforce-server.toml`. Cela ne change ni le score sauvegardé, ni les conditions des pouvoirs, ni la couleur du cristal.

Profil : `/lotf profile`. Test administrateur : `/lotf debug spend_energy 50`. Diagnostic de protocole : `/lotf_probe 1` (sonde client, vérifiée par le serveur). Procédures et limites dans `docs/validation/`.

Les récompenses RPG disposent d'un journal de reprise et de reçus durables sous le dossier du monde `data/legacyoftheforce/rewards`. Sauvegarder ce dossier avec le monde et les profils joueur. En cas d'erreur de stockage, les actions de progression concernées sont suspendues et les données conservées ; `/lotf rpg recover` (administrateur) réessaie la récupération après correction du problème. Voir `docs/validation/P1_RPG_REPRISE.md`.


La télékinésie minimale de blocs est désormais jouable : niveau 15 pour terre/planches/laine, 35 pour pierre. V saisit/dépose, G restitue ; touches reconfigurables. Voir `docs/validation/P1-04.md` pour les règles, les preuves et les limites. Les autres systèmes sont désormais intégrés aux sources ; leur validation globale reste ouverte.

R pousse un mob dès le niveau 5 ; H l'attire dès le niveau 15. Viser une cible à moins de 6 blocs, sans mur. Énergie, masse, résistance, permissions et cooldown partagé sont calculés côté serveur. Les joueurs, montures occupées, animaux d'autrui et mobs désactivés par `NoAI` sont refusés ; les boss résistent, sauf fenêtre de contre explicitement ouverte par leur IA. Touches reconfigurables ; commandes équivalentes : `/lotf force push` et `/lotf force pull`. Voir `docs/validation/P1-05.md` et `docs/validation/P4-03.md`.

Atelier de sabres : fabriquer le bloc et ses pièces via les recettes vanilla débloquées avec du fer, puis ouvrir l'atelier. Conserver dans l'inventaire principal un émetteur, un col, une poignée, un interrupteur, un circuit et un pommeau. Choisir l'émetteur et cliquer « Assembler » ; le serveur consomme une pièce de chaque famille et livre une poignée avec UUID et données persistantes. Les variantes, types connus et compatibilités sont proposés par l’atelier actuel. Détails et limites : `docs/validation/P2-01.md`.

Pour installer un cristal, tenir le sabre en main principale, ouvrir l'atelier et cliquer « Cristal ». Le cristal en main secondaire est prioritaire, sinon le premier de l'inventaire principal. En remplacement, l'ancien cristal revient dans cet emplacement avec son identité conservée. Le clic droit hors atelier allume/éteint la lame bleue, avec délai serveur et sons originaux. Les mines rares d'Ilum produisent maintenant un cristal bleu identifié, à récolter avec une pioche en fer ou meilleure ; le terminal de voyage est disponible (voir plus bas). Les commandes créatives restent des outils de développement. Preuves et limites : `docs/validation/P2-02.md` et `docs/validation/P4-01.md`.

Combat initial : attaquer normalement avec la lame active consomme de l'endurance et exige la recharge de l'attaque. B (reconfigurable) ouvre une parade de 6 ticks, réduisant un seul coup de mêlée frontal ; elle ne protège pas des tirs ni de la chute. Les coûts et délais sont calculés par le serveur. L'endurance apparaît dans la barre d'action lors d'une attaque/parade ou via `/lotf saber status`. Les récompenses suivent le système RPG existant. Vérifications et limites de P2-03 : `docs/validation/P2-03.md`.

Lien initial : tenir le sabre avec cristal dans l'atelier puis « Lier ». Le tooltip indique les matières de l'éveil (4 améthystes et 2 lapis par défaut). La pratique variée contre des ennemis éligibles permet l'harmonisation et un petit bonus de parade ; les quotas et l'historique restent attachés au cristal. Les paliers supérieurs dépendent notamment des sanctuaires, découvertes et victoires éligibles désormais intégrés aux sources. Le rituel et le bonus sont testés, mais le parcours de progression réel reste en cours de validation : `docs/validation/P2-04.md`.

Speeders : fabriquer le garage et un plan papier (huit papiers autour d'une poche d'encre), tenir le plan et ouvrir le garage. Éditer les couches de la grille (3,5ou7 selon la taille), ou charger Base ; rotation 0=nord. Un châssis, moteur, batterie et pilote reliés sont requis. Enregistrer conserve le même papier et son schéma ; fermer sans enregistrer abandonne le brouillon. **Créer** consomme les pièces réelles une seule fois et place le véhicule sur l'un des côtés libres du garage ; garder le curseur vide et enregistrer le plan avant fabrication. Le plan reste réutilisable, rouvrir le menu pour fabriquer un autre véhicule avec de nouvelles pièces. Monter par clic droit en tant que propriétaire, avancer/reculer pour accélérer/freiner, gauche/droite pour tourner et accroupir pour descendre ; le HUD affiche vos touches. Énergie et physique côté serveur, véhicule conservé dans sa dimension après déconnexion. Preuves et limites : `docs/validation/P3-01.md`, `docs/validation/P3-02_ENTITY.md` et `docs/validation/P3-02_ASSEMBLY.md`.

Aperçu du garage : le bouton **Aperçu3D** ouvre une vue orbitale du plan, avec zoom/rotation, centre de masse et propulsion. Le retour conserve le menu et son échelle. Saisir un nom puis **Valider le nom** modifie le brouillon ; **Enregistrer** le rend durable sur le même papier. Trois grilles, caméra, compteur de couches, nommage et sauvegarde vérifiés à deux clients sur écran3/GUI320×240 ; formes avancées, performance et refus IO restent ouverts (`docs/validation/V1_CAMPAIGN_05_GARAGE.md`).

Entretien : ouvrir le garage puis **Diagnostic**, même sans plan tenu, pour sélectionner votre véhicule le plus proche. Véhicule arrêté et vide, curseur libre : **Recharger** consomme une cellule (cuivre1/redstone4) pour ajouter jusqu'à250énergie, sans dépasser la capacité ; **Réparer** consomme une trousse (fer2/cuivre1/redstone1) pour restaurer jusqu'à25HP sur le module le plus abîmé. Valeurs serveur configurables. Batterie déjà pleine ou modules tous intacts : aucun débit. Un moteur abîmé réduit la conduite, une batterie abîmée réduit sa capacité ; la réparer ne redonne pas l'énergie perdue. Les coups directs du propriétaire et les impacts contre le terrain peuvent endommager les pièces. Châssis ou siège détruit : réparer pour piloter de nouveau ; l'épave conserve son UUID. Preuves de stockage et limites graphiques/réseau : `docs/validation/P3-02_RECHARGE.md`, `docs/validation/P3-02_RECHARGE_CRASH.md` et `docs/validation/P3-03.md`.

Peinture : colonne de droite du garage, **Teinte** parcourt16 couleurs ; **Zone1** vise châssis/siège, **Zone2** moteur/batterie. En édition, **Plan** colore le brouillon gratuitement : Enregistrer pour garder la palette, appliquée à une fabrication neuve. Dans Diagnostic, **Peindre** change la zone de votre véhicule contre une teinture sélectionnée (tarif serveur configurable), sans modifier son plan papier, ses HP ni sa charge. Une couleur déjà identique ne coûte rien. Deux teintes, recharge, réparation et conduite ont été observées sur dédié avec un client ; limites et preuves : `docs/validation/P3-03_PAINT.md` et `docs/validation/P3-03_NATIVE.md`.

Recyclage : dans Diagnostic, **Recycler** puis **Valider** sous5 secondes retire définitivement une épave possédée, vide et arrêtée. Les parties survivantes rendent des matières selon leurs HP ; prévoyez la place dans l'inventaire. Véhicule intact, stockage inconnu ou place insuffisante : aucun retrait. Le papier reste réutilisable. Sauvegardez le monde entier, notamment `data/legacyoftheforce/retired_speeders` qui empêche de réutiliser un UUID retiré. Test serveur automatisé du bouton et des reprises, observation graphique encore ouverte : `docs/validation/P3-03_RECYCLE.md`.

Force et speeder : viser votre véhicule léger **inoccupé**, **J** stabilise ponctuellement sa vitesse verticale (niveau25), **N** freine sa course horizontale (niveau45). Touches reconfigurables ; commandes `/lotf force stabilize` et `/lotf force brake`. Coût de Force selon masse et délai commun, validation de portée/visibilité/droits sur serveur. Aucun effet sur un véhicule immobile, étranger, occupé ou en entretien ; aucune recharge/réparation ni lévitation gratuite. Tests et limites : `docs/validation/P3-04.md`.

Ilum P4-01 : dimension `legacyoftheforce:ilum`, biome glaciaire, relief enneigé, mines scellées avec escalier, temples Jedi, sanctuaires Sith et ruines. Une mine contient un seul gisement à cristal ; Fortune et Toucher de soie rendent toujours un seul cristal, jamais un bloc source réutilisable. UUID, provenance et qualités sont attribués par le butin serveur. Les nouveaux temples et sanctuaires accueillent désormais leurs autels de boss ; les chunks existants ne sont pas régénérés. Procédures et preuves : `docs/validation/P4-01.md` et `docs/validation/P4-03.md`.

Boss Ilum P4-03 : en survie, interagir avec l'autel et entrer dans la salle pour participer. Gardien Jedi : duel/parade ; seigneur du givre : assauts, attraction et glace à briser ou renvoyer. Trois phases, attaques annoncées et reset si la salle reste vide. PV de base configurables40–1024 ; groupe plafonné à1024, sans soin lors d’une arrivée tardive. Chaque contributeur éligible reçoit800XP et −25/Jedi ou +25/Sith ; délai personnel une heure, arène dix minutes par défaut. Ouvrir ensuite l'autel pour partager une relique et quatre cellules : clic sur le butin pour **tout collecter vers l'inventaire**, curseur vide et place suffisante. Relique+fer donnent quatre trousses. Les fluides et seaux ne peuvent pas modifier une arène protégée ; un refus conserve le contenu initial du seau côté client. Les autels sont aussi fabricables selon `QIQ/ADA/QQQ` (Q=quartz pour Jedi, briques d'ardoise pour Sith ; I=glace bleue, A=éclat d'améthyste, D=diamant), sur Ilum avec sol solide9×9 centré trois blocs au nord. Deux duels complets et collectes vérifiés avec deux vrais clients ; parades, Force et récompenses personnelles constatées. Collecte également éprouvée par onze checkpoints et sept kills/reprises dédiés. Autres validations de reprise et de protection encore ouvertes. Sauvegarder le monde entier, notamment `data/legacyoftheforce/bosses/loot` avec les profils et régions. Rapports : `docs/validation/P4-03.md`, `docs/validation/P4-03_LOOT.md` et `docs/validation/P4-03_NETWORK.md`. Solo intégré : les deux duels/collectes et le rechargement natif du propriétaire passent aussi (`docs/validation/P4-03_SOLO.md`) ; Seize arrêts/reprises de publication et victoire passent également (`docs/validation/P4-03_ARENA_CRASH.md`) ; Mort avec/sans conservation, sortie de dimension autorisée et reconnexion natives sont vérifiées avec reçu de collecte conservé (`docs/validation/P4-03_LIFECYCLE.md`) ; les protections et autres combinaisons de panne restent ouvertes.

Voyage P4-02 : fabriquez deux terminaux avec la recette `IGI / CRC / III` (I=fer, G=verre, C=cuivre, R=redstone). Posez-en un à la base et emportez l'autre. Une carte d'Ilum se fabrique sans ordre avec boussole, papier, éclat d'améthyste et lapis ; **Lire la carte** dans le terminal la consomme pour débloquer Ilum. Le premier départ consomme deux cellules énergétiques, dont une réserve le retour. Sur Ilum, posez le terminal transporté et choisissez **Retour à la base**. Départ et retour cherchent un emplacement sûr sans effacer de terrain ; pas de transport des véhicules. Refus en combat, en monture, sans autorisation ou sans arrivée sûre. Réglages serveur dans `legacyoftheforce-travel.toml`. Aller-retour observé sur dédié avec un vrai client ; deux redémarrages supplémentaires vérifiés sans client graphique. Solo, deux clients et vrais arrêts forcés ont depuis été éprouvés ; les combinaisons restantes sont tracées dans `docs/validation/P4-02_NETWORK.md`, `docs/validation/P4-02_CRASH.md` et `docs/validation/P4-02_DISCONNECT.md`.

Protection des fluides et correction des prédictions éprouvées avec deux clients et en solo : `docs/validation/P4-03_FLUIDS.md`. Le JAR0.1.0-dev a aussi démarré/redémarré dans NeoForge installé hors environnement de développement, injections réellement appliquées : `docs/validation/PACKAGED_SERVER.md`. Ces contrôles ne constituent pas une validation globale de la V1.0.

Un holocron rare apparaît dans les nouvelles ruines de pierre moussue de l’Overworld. Le lire près de son socle conserve un guide facultatif vers Ilum et son premier cristal. `/lotf journal` permet ensuite de relire les indices sans objet en inventaire ; visite et cristal identifié peuvent être acquis avant l’holocron. Aucun objet consommé ni gain d’XP/alignement par cette quête. Journal vérifié en solo avec rechargement du propriétaire et sur deux vrais clients réseau ; recharge des données et autres limites encore suivies dans docs/validation/P4-04.md. P4 et V1.0 restent en cours.


Jedha dispose maintenant aussi de ses deux profils de boss, chacun à six actions, avec arènes, boucliers déplaçables, éclairs à visée annoncée, drain limité et butin violet renouvelable sous cooldown. Les douze boss sont codés ; leurs combats et leur intégration attendent la campagne globale. La finition visuelle et la V1.0 ne sont pas déclarées validées.


Complément Ilum : le métal gelé des nouvelles cavernes se mine avec une pioche de fer puis se fond. Il alimente le propulseur cryogénique, plus porteur mais plus lourd et moins propulsif que le vectoriel. Butin Ilum renouvelable sous cooldown et carnet facultatif ajoutés ; minage, fabrication et performances attendent la campagne générale.


Force70 : `/lotf force lift_vehicle` lève son speeder léger vide pendant un court maintien prépayé. V ou G le libère ; touche de lancement à assigner dans les contrôles. Le serveur vérifie masse, propriété, collisions et permissions ; la cargaison et l’embarquement sont verrouillés pendant le contrôle. Ce soulèvement compile mais attend la campagne de physique/réseau/sauvegarde.


Formes avancées et deux lames : des holocrons d’expédition enseignent Précision, Protection, Élan et Deux lames (niveaux25/30/40/35 par défaut). `/lotf saber form list` affiche vos accès ; `form <nom>` choisit une forme compatible. Pour Deux lames : deux vrais sabres **simples** éveillés, `/lotf saber ignite main` puis `ignite offhand`, et `/lotf saber offhand` pour le coup secondaire. Touches forme/coup secondaire à assigner. Endurance et cooldown partagés, aucun échange des objets. Intégration compilée, pas encore validée en jeu.


Force débutant : **V** attire un objet lâché visé, puis libère la prise ; G annule. `/lotf force item` cible explicitement un item. L’objet existant se déplace, ses règles de propriété/collecte restent natives. `/lotf force status` affiche portée et budget réels. Cinq masses et les paliers de portée sont maintenant codés (maximum24 au niveau100), avec limites de nombre/masse, distance et coût serveur. Compilation réussie, campagne native encore à faire ; voir09 pour les changements de configuration de portée.


Le soulèvement appris des mobs utilise maintenant une suspension physique bornée plutôt qu’une potion : la cible monte, reste tenue brièvement et reprend sa physique après G/V ou expiration. Le maintien revalide trajet/permissions et coûte de la Force. Ce nouveau garde natif compile ; son chargement et ses parcours attendent la campagne globale.

Le nouveau journal `/lotf journal` regroupe les six expéditions et les quatre enseignements de combat, avec filtres locaux et indices FR/EN. Visites, cristaux par origine et victoires viennent des preuves serveur ; aucune récompense RPG supplémentaire. Cette extension compile mais attend la campagne globale : les anciennes observations du guide Ilum ne la valident pas.

Les nouvelles structures peuvent accueillir sept rôles de PNJ facultatifs. Interagissez avec eux pour un conseil, une aide unique donnant de la réputation factionnelle ou un troc de composants courants confirmé. Videz la grille d’artisanat personnelle et le curseur avant de discuter. La réputation ne change ni l’alignement ni l’XP. Paiement et résultat partagent le profil natif ; en cas de stockage incertain, reconnectez-vous après correction du stockage. Ce lot compile, mais population, rendu et transactions attendent encore la campagne globale.

Le guide facultatif « L’établi du voyageur » suit l’assemblage réel d’un sabre, le sertissage, le dépôt d’un bloc par la Force, la fabrication achevée d’un speeder et une aide PNJ choisie. Il devient lisible après l’écho d’Ilum et accepte des étapes déjà accomplies avec preuve conservée. Posséder un objet reçu ne prouve pas l’avoir fabriqué ; les vieux historiques non démontrables ne sont pas inventés. Ce développement compile et attend la campagne globale, sans récompense supplémentaire.

Le garage propose maintenant quatre zones de couleur (primaire, secondaire, accent, éclairage) et les motifs uni/bandes/chevrons/circuit. En zone « motif », le bouton de teinture sélectionne le décor ; son infobulle indique aussi le colorant consommé pour repeindre une instance. Le plan réutilisable et le véhicule existant se modifient séparément. Une lentille de lampe alimentée utilise un matériau lumineux ; elle n’éclaire pas dynamiquement le terrain. Ce lot compile, mais les nouveaux rendus et reprises attendent la campagne globale.

La disposition des pièces influence désormais la direction du speeder. Des masses dispersées rendent le véhicule moins réactif ; une poussée décentrée crée une légère tendance à tourner, compensable par le pilote et réduite par les stabilisateurs. Le garage projette les estimations serveur et explique comment équilibrer le plan. La cargaison et les occupants comptent, les peintures restent purement cosmétiques. La conduite de ce nouveau lot attend encore la campagne de validation.

L’établi propose une page « Finitions » : cinq zones, matériaux d’origine/argent/noirci/dorure/cuivre/émail et trois gravures supplémentaires. Les devis serveur distinguent le supplément d’un nouveau sabre de la finition du sabre tenu. Les choix d’aperçu restent gratuits ; appliquer ou fabriquer consomme les matériaux annoncés. Plans et sabres conservent l’apparence, la lame garde la couleur de son cristal. Matériaux originaux64px et200variantes codés ; rendu, coûts en réseau et persistance attendent encore la campagne globale.

Le journal de transfert au sol couvre désormais aussi les cristaux bruts identifiés, avec contrôle de l’identité d’un cristal déjà serti. L’inventaire personnel, les coffres/barils adaptés, l’atelier et le garage partagent ce traitement des dépôts. Un objet engagé attend la reprise en cas de stockage incertain. Ce lot compile mais attend les essais natifs de panne et de réseau ; mort, menus non adaptés et automatisation ordinaire restent des domaines de sécurité ouverts.

## Transferts des objets rares — lot de développement non validé

Les sabres et cristaux identifiés se transfèrent manuellement par inventaire, atelier/garage et stockages natifs adaptés : coffres/barils, boîtes de Shulker, distributeurs/droppers/entonnoirs ouverts à la main et coffre de l’Ender. La dépose/collecte au sol utilise le journal serveur. Ces extensions compilent ; leur campagne native reste à exécuter.

L’automatisation de ces items est désactivée : hoppers/wagonnets, comportements de distributeur/dropper et wrappers NeoForge refusent leur transfert en conservant la source. Les objets ordinaires continuent normalement. Les menus de transformation/stockages tiers sans adapter, cadres, porte-armures et Allays ne prennent pas ces objets ; les commandes administrateur et modifications directes de données restent hors contrat. Les tooltips signalent les transferts manuels. Dans un menu Ender protégé, déposer une pile ordinaire demande de la placer dans son inventaire puis fermer le coffre.

## Options graphiques — lot P7 non validé

Dans **Mods → Legacy of the Force → Configuration**, choisir Vanilla, Amélioré ou Cinématographique, puis régler indépendamment animation réduite, contraste/repères daltoniens, HUD/brumes, densité des particules cosmétiques, halo des lames et distance de détails des speeders. Tab/Entrée et les pages utilisent les widgets Minecraft ; Done ou Esc sauvegarde le TOML client. Un bouton ouvre l’accessibilité Minecraft (sous-titres, narration, secousse native).

À distance, le speeder utilise des modules simplifiés suivant son plan réel. La densité vise uniquement les particules d’arc de Force et de sillage, pas les avertissements des boss. Réduire le halo à0 conserve le cœur de lame ; le contraste ajoute fonds HUD et segments de danger. Ces options compilent mais rendu, lisibilité et performance attendent la campagne native ; aucun gain de FPS garanti.

Aperçus d’atelier (lot non validé) : **Aperçu3D** ouvre une vue du sabre ou du plan speeder complet dans le menu existant, curseur vide et hors diagnostic. Glisser/flèches pour tourner, molette/+/− pour zoomer, Début pour reset, Échap pour revenir à l’atelier. Le centre de masse du brouillon vide et les repères de propulsion sont projetés par le serveur. Les ateliers utilisent un canevas adaptatif pour les petites fenêtres ; lisibilité/coordonnées/touchscreen restent à tester. Client et serveur de ce lot doivent utiliser le même binaire : canal réseau obligatoire version4.

Nommage des plans (codé, validation à venir) : saisir le nom dans le garage puis **Valider le nom** ou Entrée. Le serveur confirme le brouillon ; **Enregistrer** sauvegarde le plan complet valide.40caractères maximum, sans caractères de contrôle/mise en forme ; la saisie des nombres ne change pas la hotbar. Client/serveur doivent désormais utiliser le même binaire avec canal obligatoire4.

Audio gameplay (lot non validé) : sons originaux de parade/impact et avertissement/phase pour chaque boss ; moteur local modulé, réglable via Configuration et la catégorie sons de blocs Minecraft. Le volume moteur0 n’enlève pas les avertissements des boss. Registres/fichiers générés et compilation vérifiés ; écoute, mixage et fonctionnement natif encore à tester.

Stations (lot non validé) : l’**Analyseur de cristal** examine le cristal ou sabre tenu et affiche ses propriétés ; l’objet reste dans votre inventaire. La **Borne de recharge** recharge le véhicule proche qui vous appartient avec les cellules de l’inventaire, via la transaction serveur existante ; véhicule vide et arrêté requis. Les deux blocs ont recettes et modèles, en attente de tests natifs.

**Récepteur cinétique** (codé, validation à venir) : déposer par Force un bloc solide sur le récepteur pour alimenter une lampe/porte/circuit redstone. Une pose manuelle ne l’arme pas ; retrait de la charge coupe le signal. Après crash avant sauvegarde du signal, refaire le dépôt si nécessaire. Le bloc reste un vrai bloc du monde ; aucun objet ou gain d’XP n’est créé par le récepteur.
> Les nouveaux réglages de distance sont compilés et exercés par commandes natives à deux clients dans fg07b1. Le geste physique de molette/clavier reste distinct de cette preuve : [détails](docs/validation/V1_LOT_CONTROLES_DISTANCE.md).

