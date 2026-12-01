# Campagne globale après intégration9730e82 — résultats partiels

## Périmètre et cadence

Les développements matériaux, cristaux facettés et lecture accessible sont intégrés avant cette campagne. Aucun nouveau système facultatif ajouté pendant celle-ci. Sources de production de départ9730e82, compilation complète, suites complètes, JAR installé puis parcours intégré sur inventaires réellement payés. Les erreurs observées sont corrigées après collecte ; aucune phase P0–P7 n’est déclarée globalement validée par ce rapport.

## Compilation et suites

`scripts/gradle.ps1 build --console=plain` : exit0,22s ; compilation main/gameTest,147JUnit/38fichiers de suite,0échec/erreur/skip. Les avertissements Gradle de dépréciation sont conservés.

`scripts/gradle.ps1 runGameTestServer -PlotfGameTestDirectory=.tools/campaign-final-v1-9730e82-01/gametest --console=plain` : exit0,24s,147GameTests requis réussis,9,712s de tests ; sauvegarde complète/arrêt normal. Les trois cas de vitrine sont inclus. Ce sont des acteurs de fixture, pas une preuve de deux clients ni de qualité graphique. Les erreurs d’IO volontairement injectées de la suite restent dans le log.

Audit du premier JAR :714JSON, six dimensions,29sons,25mixins communs/2client, zéro classe de harnais, huit OBJ et bibliothèque MTL présents avec leurs références de textures. Le premier passage de l’auditeur a refusé la bibliothèque à cause de sa comparaison de fins de ligne LF contre CRLF Windows ; correction du contrôle par lignes normalisées, puis exit0. Aucun modèle manquant n’a été masqué ou retiré.

## JAR installé et redémarrage

`test-packaged-server.ps1 -Run fv102` : JVM13360 puis12160, sorties0, sans kill forcé, même monde sauvegardé puis relu. Oracle `check-packaged-server.py fv102` exit0 : mixins/métadonnées/absence de harnais, flux d’eau natif conservé, containers, Ilum chargé,12guides optionnels. Ce smoke ne prouve ni GUI ni combat.

JAR exercé : `11BE94043507F478512AABF66F3D989D3383EE7B3179F442E2E23DE280185512`.

## Parcours intégré à deux vrais clients

`test-adventure-preparation.ps1 -Run fv1ui2 -Mode Recovery -PreparationRun v1jd1 -UiGallery -SmallViewport` : serveur7468, clients3912/11208 ; sorties0 sans forçage, deux sockets non-OP, écran3 confirmé dans chaque log, FR/EN, framebuffer640×480/GUI320×240.

Sourcev1jd1 conservée : aventure avec vrai paiement, minage, cristal lié, boss et retour/personnalisation. Aucun objet/XP/énergie/position réinjecté. Deux vitrines **vides** sont préparées par fixture ; ce parcours ne prouve pas leur fabrication en survie.

Le pilote attend30secondes avant les pages pour laisser disparaître les toasts initiaux. Il exerce profil/journal/arbre/pratique, atelier invalide et refus serveur, aperçu orbital, dépôt/retrait de la vraie poignée dans la vitrine, objet ordinaire au slot privé26, observation des deux projections publiques, inspection Force, garage/aperçu et carte connue/inconnue avec confirmation annulée lors de la sélection.22clics natifs,34PNG de vrais framebuffers ; aucun déplacement de pile via setter serveur.

Oracle `check-v1-ui.py fv1ui2 --source v1jd1 --preparation v1ap1 --readers` : exit0. Recoupements indépendants : inventaires finaux exacts slots/composants/UUID, agrégat joueur+vitrine conservé au dépôt, deux reçus rares à chaque direction (les clics de verre ne prétendent pas produire de reçu rare), même identité de stockage dans les snapshots et région native, vitrines vides à la fin, positions/progression/cinq reçus métier inchangés, deux véhicules peints intacts, mine toujours vide et loot non réémis. Le client observe les objets présentés sans charger les26slots privés, assertion du pilote ; l’oracle recoupe le véritable stock privé serveur.11clics/client et langues/dimensions/framebuffers vérifiés.

Lecture native : quatre passages sur les véritables widgets de profil/journal. End/Home/PageDown/molette, journal dépassant réellement une page (dernier décalage20), retour en tête et inventaire inchangé. Captures profil/journal FR relues : texte et contrôles visibles sans les toasts précédents ; inspection Force montre le motif protégé et les champs, carte EN masque les détails de Jedha inconnue. Ce constat ne certifie pas tous les écrans, dialogues, résolutions ou l’écoute du narrateur.

Le parcours antérieur fv1ui1 a aussi été recoupé sans le relancer : même oracle de stocks/34PNG, sans les contrôles du nouveau lecteur. Ses images de profil étaient recouvertes par les notifications de première connexion ; elles n’ont pas été utilisées pour prétendre prouver la lisibilité.

## Correction après observation

Capture de carte EN : bouton « Go to Ilum » encore affiché malgré Jedha sélectionnée. Correction des traductions et du générateur de voyage : libellé générique « Voyager » / « Travel ». Identifiants de menu, confirmation, sélection et paiement inchangés.

`gradle.ps1 jar` : exit0/3s, nouvel audit exit0. JAR courant : `72523F52DF01DAB913556A830BCC244462C665C8938BF06B6E6B1D97D8E4541E`.

Comparaison intégrale des entrées avec le JAR installé de fv102 : **seuls** les deux fichiers de langue diffèrent ; classes et toutes autres ressources identiques. Preuve label-fix-artifact-diff.json. Le nouveau libellé n’est pas annoncé photographié ; ni la suite serveur ni les147GameTests ne sont inutilement rejoués pour ces deux chaînes. Les preuves runtime précédentes sont rapportées avec leur hash exact.

## Preuves et limites

Logs/oracles : `.tools/campaign-final-v1-9730e82-01/` (build,unit-summary,gametest,artifact-audit,packaged-server/packaged-oracle,prior-ui-oracle,ui-session/ui-oracle,jar-after-label-fix,artifact-after-label-fix,label-fix-artifact-diff). Mondes et profils fv1ui1/fv1ui2 et monde installé fv102 conservés ; manifestes `.tools/adventure-recovery-fv1ui2-result.json` et `.tools/packaged-fv102-result.json`. Les références et résultats compacts sont aussi archivés dans V1_CAMPAGNE_FINALE_02_EVIDENCE.txt.

Les clients actuels n’ont pas émis d’erreur de modèle OBJ/texture recherchée dans leurs logs ; cela ne prouve pas que chaque nouveau matériau ou silhouette de cristal ait été observé de près. Restent notamment : huit cristaux/six matériaux dans tous les contextes, dialogues et narration audible, autres petites résolutions, solo, six expéditions/douze combats avec vrais joueurs, protections/reprises pertinentes/charge et équilibre. La matrice native fv1bm1 terminée reste une preuve de12combats avec acteurs contrôlés, pas un remplacement de ces joueurs. L’objectif complet demeure actif.
