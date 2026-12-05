# Changements

## 1.1.0 — 5 décembre 2026

Refonte des équipements :293modèles/variantes,130meshes originaux,30matières et11cartes de surface, deux programmes graphiques natifs pour métaux/cristaux. Chanfreins, normales lissées, émetteurs creux, cuivre, cuir, PCB, finitions/gravures et modules de speeders raccordés. Intensité des reflets par profil existant ; aucun shaderpack obligatoire. Données communes et gameplay1.0 conservés.

Campagne groupée : build/audits/delta strict et deux boots installés réussis,44captures d'items plus quatre vues finales du véhicule, ressources rechargées, inventaires/entité sauvegardés conservés. Version finale byte-identique au candidat observé hors métadonnées. [Rapport et limites](docs/13_REFONTE_VISUELLE_ITEMS.md). Les incidents et clichés mal cadrés restent archivés séparément.

## 1.0.0 — 5 décembre 2026

Livraison du JAR installable dans dist/ avec SHA256SUMS, pour Minecraft1.21.1/Java21/NeoForge21.1.265. Force/RPG1–100, sabres modulaires/cristaux/formes/rituels, speeders constructibles, six planètes et douze boss ; sauvegardes, coûts et permissions contrôlés côté serveur. Sièges détaillés et orientation du corps des passagers corrigée, ressources originales et interfaces FR/EN.

P0–P7 réconciliées : build156JUnit/41suites verts,170GameTests verts sur le même code, deux boots du JAR1.0 installés ; parcours solo/réseau/crash et charge conservés avec leurs versions/fixtures. Seules version et description TOML changent depuis le dernier candidat natif. Oracle installé corrigé pour lire la version du JAR ; premier échec conservé. [Rapport, preuves et limites humaines](docs/12_RAPPORT_LIVRAISON_V1.md). Aucun test universel des mods tiers ni publication GitHub Release séparée revendiqués.

Les entrées suivantes sont historiques ; les statuts non compilé/non exécuté décrivent leur date.

## Non publié — sources de développement0.1.0-dev

Candidat70E764… :156JUnit/170GameTests verts après une erreur garage non reproduite et conservée, confirmation durable des formes exercée en GameTest et à deux sockets ;63étapes avancées, reprise native sans attribution,79fragments/79PNG et oracle final0. Serveur installé/deux boots/oracle0. Les erreurs des collecteurs sont conservées et corrigées sans changer le gameplay pour les satisfaire. P5/P6 réconciliées ; nouvelle géométrie de sièges compilée mais contact rendu encore à observer en P7. Aucune release1.0 annoncée.

Développements postérieurs au dernier candidat B1D343… : apprentissage/sélection des formes de combat confirment l'agrégat discipline+objets natifs/mémoire avant succès ; reprise sans rollback incertain en cas de divergence. Géométrie des sièges pilote/passager retravaillée : assise adaptée aux proportions vanilla, dossier dégagé, charnières et garnitures détaillées. Ces changements ne sont pas encore compilés ni validés. Parcours avancé regroupé pouvoirs/formes/rituels/reprise et oracle préparés, aucune exécution prétendue. Sources et documentation enregistrées ; version officielle inchangée.

Socles P2–P4 réconciliés depuis leurs preuves : fg08p1 (156JUnit/169GameTests, opérations d'atelier/coupures/reprises et serveur installé) et fg09v1 (commandes Force sur véhicule, caches natifs, entretien et reprise à deux sockets). Les portées/fixtures et les anciens binaires sont conservés dans les bilans de phase ; aucune clôture V1 globale déduite.

Outillage c4d384e : chemin du JAR déterminé par gradle.properties, identité/version contrôlées avant installation, ancienne copie connue conservée sous extension inactive ; processus de contrôle séparés avec vrais codes OS/PID/dates et chemin explicite de l'audit. Corrige le faux exit0 de l'audit omis dans fg07b1 ; fg07t1 vérifie onze cas ciblés et l'audit réel D361… sans nouveau Minecraft. Matrice de clôture des phases ajoutée, douze combats historiques réconciliés séparément ; aucune version1.0 publiée.

Campagne regroupée06 (source9b7bcf7, candidatD361…) :156JUnit/168GameTests, audits/installé/reprise, rotation/distance/dépôt/projection partagée, vraie coupure32/reprise et mesure de charge actuelles vérifiés dans leurs portées. Distance des blocs/groupes réglable via nearer/farther, raccourcis et molette avec Inspecter ; portée contrôlée pour l'enveloppe complète. Le geste physique de molette/clavier et la validation globale/livraison restent distincts. Voir docs/validation/V1_CAMPAGNE_FINALE_06.md ; les mentions non compilé/non exécuté des lots historiques ci-dessous ne décrivent pas ce candidat.

Ce document décrit les fonctionnalités présentes dans les sources. Ce n’est pas une annonce de release1.0, et les anciens JAR/preuves ne valident pas les développements ajoutés ensuite. Les validations précises et leurs limites figurent dans [le journal](docs/03_ETAT_DU_PROJET.md) et [l’audit](docs/10_AUDIT_COMPLETUDE_V1.md).

Candidat courantDB2E6683…/source4877b8a : corrige la position initiale des projections de groupe avant publication au tracking natif, qui pouvait figer les vues clientes loin du joueur. Régression153JUnit/154GameTests, deux vrais clients avec32blocs mobiles/restitution et serveur installé avec reprise vérifiés ; portée/chiffres dans V1_CHARGE_32.md. La collecte initiale rouge est conservée. Ce résultat ne clôture pas à lui seul tous les critères V1.

Collecte antérieure : candidat26A75E3B…/source7051c03, protocole6 ; réutilisation des projections et piles de rendu speeder, invalidation sur changement de conception et sommets LOD partagés.153JUnit/153GameTests et serveur installé sauvegarde/reprise réussis ; solo avancé fg05s6 et reprise du point/compétence/atlas vérifiés dans deux JVM. Le gain de performance relatif du cache speeder n'est pas mesuré. Les mentions « non compilé/non exécuté » des anciennes entrées décrivent l'état lors de leur ajout, pas les résultats acquis ensuite.

### Gameplay intégré au développement

- Consolidation du lot final : distances d'engagement/attente énergie/recul/Nova des boss configurables ; contrôle Force réglé par base serveur et magnitude de définition. Défauts historiques conservés. Sources figées pour campagne regroupée, aucune validation anticipée.

- Archive personnelle plafonnée des modèles de speeders : sauvegarde conjointe avec le plan du garage, liste paginée/chargement/oubli confirmé, accès Plans et FR/EN ; conservation des modèles lors d'une baisse de limite et des données inconnues. Chargement exige un plan physique existant, aucun matériau accordé. Non compilé/non exécuté, protocole6.

- /lotf diagnostics [log] codé pour les administrateurs : temps de tick/collecte et compteurs modulaires Force/speeders/arènes, lecture seule et délai configurable, sans tâche périodique ni nouveau paquet. Non compilé/non exécuté.

- Bouclier de débris commun codé : défense directionnelle par formes des vrais blocs maintenus, flèches hostiles non récupérables, énergie/charges/durée/portée/budgets bornés ;18e pouvoir dans les contrôles/arbre FR/EN. Non compilé/non exécuté.
- Arbre et pratiques paginés selon la hauteur, prérequis traduits dans les tooltips ; protocole obligatoire5 pour les nouveaux tableaux de slots. Connaissances sauvegardées par ID conservées. À vérifier dans le lot final.

- Finition codée, non compilée/non observée : deux silhouettes d'Ilum à atlas64 originaux (capuche et armure, couronne et manteau), accessoires de poignée et matériau lumineux séparé des vêtements pour les douze lames de boss.

- Dernier lot non compilé/non validé : seuils de phase des boss configurables ensemble et réserve d'énergie1–100, défauts historiques conservés ; motif/tooltip de maintenance du sabre usé distincts de l'assemblage incompatible, en FR/EN.

- Progression Force1–100, énergie, points, alignement, attribution des récompenses et maîtrise des pouvoirs ; arbre commun/lumière/obscur et pratiques primitives.
- Télékinésie d’objets, blocs et groupes, projection, interactions de mobs et de speeders, contrôles et permissions serveur.
- Sabres composés, cristaux identifiés, cinq types, postures, parade/riposte, lien et rituels ; finitions par zone et aperçus3D.
- Construction de speeders par plans, trois grilles, sièges/modules, comportement selon disposition, entretien, peintures, motifs et recyclage d’épaves.
- Six dimensions avec ressources, structures et voyages ; douze boss à phases, arènes, contributions et butin ; guides, holocrons et PNJ facultatifs.
- Journaux et reçus durables pour les opérations sensibles, restrictions des transferts rares non adaptés, reprise et protections. La couverture globale des pannes reste à démontrer.
- Profils graphiques, réglages d’accessibilité, modèles/matériaux et sons originaux, localisation française et anglaise.

### Lot courant — campagne finale en cours

- Lames à maillage radial, pointe arrondie, coeur blanc/halo et transitions locales d’allumage/extinction respectant le mouvement réduit.
- Diagnostics spatiaux des plans serveur, repères2D/3D, infobulles par cellule et comparaison de statistiques dans le garage.
- Précontrôle du bouton de fabrication des sabres, motif d’indisponibilité et compteurs de pièces manquantes.
- Carte galactique avec les six destinations, détails masqués avant découverte, victoires projetées depuis les preuves serveur et double action de confirmation du voyage. Le retour réservé utilise la planète courante, même après sélection d’une autre destination.
- Vitrine d’équipement craftable : présentation réelle d’un cristal ou d’un sabre, inspection, inventaire natif adapté au journal, format versionné conservateur et retrait seulement à vide.
- HUD de combat : lames, endurance, posture/forme, parade/riposte, recharge et cristal projetés par le serveur ; panneau de phase/attaque/avertissement des douze boss et ordre de rendu commun.
- HUD de télékinésie : inspection serveur sur abonnement limité, réticule avec symboles, quantité/masse/portée/coût et maintien réel ; aperçu de groupes et raccourcis du pouvoir sélectionné.
- Page de profil RPG paginée : XP, énergie, orientation serveur, capacités acquises/inactives et accès au journal ; `/lotf profile menu` et raccourci assignable.
- Guide joueur, installation/exploitation et notes de changements.

### Compatibilité

Le protocole obligatoire des sources est6 pour l'archive de plans/statuts ;5 introduisait le nouveau tableau de compétences,4 les extensions précédentes des menus natifs. Client et serveur doivent utiliser le même binaire. Les formats existants sont conservés ; vitrine et archive ajoutent chacune leur format versionné1. Les résultats147JUnit/147GameTests, boots installés et campagnes réseau restent rattachés à leurs binaires dans le journal ; le dernier JAR72523F52… est antérieur aux développements courants de configuration/maintenance/finition Ilum/bouclier/diagnostics/archive, non compilés à cette écriture. Parcours réseau/graphique/pannes et gates P0–P7 restent ouverts ; aucune release1.0 annoncée.

### Validation avant release

Les phases P0–P7 restent soumises à leurs gates. Il reste à exécuter la campagne finale sur toutes les sources intégrées, corriger les résultats puis produire et identifier le JAR installable validé. Les tests de réseau, stockage, progression, charge et rendu ne sont pas remplacés par ces notes. Les observations humaines nécessaires sont documentées explicitement.
