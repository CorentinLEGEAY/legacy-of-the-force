# Archive personnelle de modèles — développement non validé

## Actualisation — preuves obtenues et limites

Collecte04/JAR9EC0DA89… : compilation et trois tests de données verts ; fg04n5/oracle0 avec deux sockets non-OP pour sauvegarde A/B, plafond2/refusC, confidentialité, chargement vers UUID existant, mise à jour au plafond, oubli confirmé sans supprimer les items et clics Plans/Aperçu. Sauvegardes natives finales relues, arrêt propre. Ce scénario ne valide pas encore copie à la mort, formats opaques en serveur réel, abaissement de configuration en natif, reconnexion, nouvelle JVM joueur ou IO/crash ; le redémarrage installé est un smoke distinct. Les mentions non compilé/non exécuté plus bas sont historiques. Voir V1_CAMPAGNE_FINALE_04.md et sa preuve associée.

## Exigence et choix technique

SPEED-08 exige une quantité maximale configurable de plans sauvegardés par joueur, avec nom/auteur et partage sans matériaux. Les plans étaient seulement des items : nommage et save natif existaient, aucun plafond de modèles personnels. Ajout d'une archive de données de conception, alimentée aussi par Enregistrer du garage. La limite porte sur les entrées personnelles, pas sur les objets physiques partagés et stockés dans le monde ; elle ne confisque pas ces objets.

Mini-plan : BlueprintLibraryData/Service/Commands, attachment dans SpeederContent, configuration de plans, intégration à saveDraft/bouton67 du garage, accès Plans dans l'écran, câblage racine et protocole6, langues/générateur, tests de données préparés, documentation. Aucun lancement intermédiaire.

## Comportement et sauvegarde

- Archive schéma1 dans `neoforge:attachments/legacyoftheforce:speeder_blueprint_library`,64entrées/512Kio techniques. Modèles SpeederBlueprint1/2, champs opaques conservés, aucune instance de véhicule, matériau ou état de cargaison interprété. Le sérialiseur accepte un Tag générique pour retenir aussi un payload extérieur de type inconnu en lecture seule. L'auteur d'un modèle partagé reste celui du modèle ; l'archive appartient au propriétaire du playerdata.
- Plafond16 configurable1–64. Même UUID : mise à jour d'une entrée ; nouvel UUID à capacité : refus avant toute mutation. Abaisser la limite conserve les entrées au-delà du nouveau plafond, autorise leur mise à jour et l'oubli, bloque les nouveaux IDs. Versions futures, données corrompues/doublons : original complet retenu et mutations refusées, aucune réparation destructive automatique.
- Enregistrer du garage modifie le plan physique et son entrée d'archive dans le même agrégat joueur. Vérification du plan, source exacte, capacité et budget de playerdata avant mutation ; sauvegarde native VerifiedPlayerSaveBarrier puis égalité des inventaires et de l'attachment sur disque/en mémoire avant SAVED. Pas de nouveau writer, journal monde ou reçu de matériaux.
- Contrôle conservateur de taille : image native actuelle, remplacement du tag d'archive, majorant du nouveau composant physique et marge2048octets, sous4Mio. Un refus ne modifie rien. Échec après mutation/écriture incertaine : image vivante conservée, déconnexion/relecture native, ni statut SAVED ni restauration d'un ancien inventaire. Une reprise peut garder l'ancien ou le nouvel agrégat complet ; elle ne donne aucun matériau.
- Charger exige un plan physique identifié, complet ou vide, en main principale et un garage accessible à portée4. Le modèle archivé est revalidé avec le catalogue/limites du serveur. Son contenu de conception est copié sous l'UUID du plan tenu ; auteur source conservé, aucun item créé. Ce chargement n'ajoute pas une deuxième entrée automatiquement. La fabrication du véhicule utilise ensuite les mêmes coûts/validations.
- Oublier demande une confirmation liée à l'UUID et à la copie exacte du contenu. Délai borné, annulation au cycle de vie, aucun effet si un modèle a changé ou si la confirmation expire. Seule l'entrée personnelle est retirée après sauvegarde vérifiée ; plans physiques et véhicules restent disponibles. La copie de connaissance survit à la mort, pas les règles vanilla des objets physiques.

## Accès et configuration

`/lotf speeder plans list [page]`, `save`, `load <uuid>`, `forget <uuid>` puis `forget <uuid> confirm`. Joueur propriétaire uniquement ; inventaire personnel disponible, thread serveur, vivant/non-spectateur/non-fake. Sauvegarde/chargement près d'un garage dont les droits sont vérifiés ; oubli de connaissance possible sans atelier. Aucun accès aux archives d'autrui, aucun nom injecté dans une commande : les liens utilisent des UUID canoniques.

Liste native par8modèles, liens SUGGEST_COMMAND à confirmer avec Entrée, pagination/nom/nombre de modules FR/EN. Le bouton Plans du garage ferme le menu puis affiche cette liste. Si un brouillon non enregistré sera abandonné, le premier clic affiche la demande et seul le second clic sur le même brouillon dans le délai confirme. Annuler/attendre ou continuer à éditer conserve le brouillon. Une entrée d'archive n'est pas créée par la simple lecture.

TOML speeder : `plans.maximumSavedPerPlayer=16`, `plans.minimumActionIntervalTicks=20`, `plans.forgetConfirmationTicks=100`. Fenêtre d'oubli au moins deux intervalles de commande pour rester confirmable si l'intervalle est augmenté. Limites et confirmations éphémères nettoyées à déconnexion/clone/dimension/arrêt selon leur rôle. Pas de scan mondial des items ; recherche de garage bornée et seulement sur chunks chargés.

Nouveau type persistant et statuts de menu : protocole6 obligatoire. Aucune migration destructive des anciens plans1/2, connaissances ou inventaires. Le JAR72523... reste au protocole4 et ne contient aucun lot récent.

## État réel

Langues générées via generate_blueprint_library_labels.py. BlueprintLibraryDataTest écrit : capacité/mises à jour après baisse, oubli, roundtrip/copies immuables, futurs/doublons conservés. **Tests NON EXÉCUTÉS, sources NON COMPILÉES, gameplay NON OBSERVÉ.** Aucun résultat ancien147JUnit/147GT/duels n'est attribué à cette archive. Le contrat native save et ses limites doivent être vérifiés avec le nouveau champ, pas supposés depuis l'ancien saveDraft.

## Procédure finale regroupée — non exécutée

1. Build/suites du lot complet ; JAR identifié, serveur dédié, clients6 ; ancien client5 refusé. Nouveau joueur sans archive, anciens plans1/2 et future bibliothèque : formats/intégrité conservés, aucun crash/effacement ni harnais distribué.
2. Solo puis dédié/deux clients sur écran3 : réaliser un modèle au garage, Enregistrer, vérifier plan physique+archive dans le même playerdata et slots/rares/XP inchangés. Reconnexion/nouvelle JVM/rechargement : même nom/auteur/modules/couleurs/UUID. Même modèle modifié ne consomme pas de place supplémentaire.
3. Plafond2 de fixture, deux UUID archivés, troisième refusé sans mutation physique ; baisse à1 conserve les deux et permet de modifier l'un, aucun nouvel ID. Oublier puis enregistrer : place libérée une seule fois. Gros plans128modules/64entrées et taille du profil : refus avant mutation au-delà des budgets.
4. Charger A sur un plan physique B : UUID B conservé, auteur/conception A, seul composant attendu changé, aucun matériau/cargaison/énergie/vehicle donné ; retour au garage et construction réellement payée. Sans plan, trop loin, claim refusé, catalogue changé/ID inconnu : aucun remplacement de B.
5. Oublier sans confirmation/confirmation expirée/autre UUID/contenu changé/replay : aucun retrait. Confirmation valide : retrait unique de l'entrée, pas des plans physiques/vehicules. Deux comptes avec mêmes liens : chacun ne peut accéder qu'à ses propres données.
6. Bouton Plans avec brouillon modifié : premier clic conserve le menu et demande confirmation, autre modification réarme, expiration invalide, second clic ferme une fois ; curseur/grille/inventaire plein restent exacts. Chat FR/EN/pagination/Entrée, petites résolutions et aperçu orbital : aucune superposition ou action involontaire.
7. Mort keepInventory false/true et dimension : connaissance conservée, physique suit vanilla. Déconnexion/crash/IO Windows lors de save/load/forget, nouvelle JVM et relecture indépendante : ancien ou nouvel agrégat complet, rares inchangés, pas de SAVED prématuré, aucune création gratuite d'item. Inclure les saves de sortie et hooks de stockage rare.
8. Charge : actions concurrentes/rate gate, temps de recherche/validation/fsync et taille du playerdata. Observer les journaux natifs, ne pas annoncer un résultat de performance depuis la seule lecture du code.

Toutes les gates P0–P7 et le reste de la campagne finale restent requis. Ce document prépare la vérification, il ne valide aucune phase.
