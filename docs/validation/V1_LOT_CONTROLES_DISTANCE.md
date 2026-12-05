# Lot de développement — distance de télékinésie

## Résultat courant

Campagne06/source9b7bcf7/JARD361… : compilation réussie,156JUnit dont les trois nouveaux cas/168GameTests requis verts ; deux vrais clients fg07b1-g observent les mêmes trois UUID et une distance native2,999889→3,499871→2,999889blocs après les intentions farther/nearer. Dépôt/projection puis vraie coupure32/reprise et oracle indépendants0, charge courante verte. Rapport/limites V1_CAMPAGNE_FINALE_06.md. Le geste physique de molette, l'affectation des touches et les changements de focus ne sont pas certifiés par les commandes natives ; les mentions NON COMPILÉ ci-dessous sont historiques. Aucune nouvelle exécution nécessaire pour une modification documentaire.

## Cadence et périmètre

Consigne du concepteur du5décembre2026 : terminer les développements, puis campagnes regroupées et corrections. Aucun build, suite, oracle ou nouveau processus Minecraft lancé pour ce lot. Les tests ajoutés sont préparés, pas exécutés.

Références : FORCE-02/03/04/09, CLIENT-07, CORE-04/05, décisions00 et architecture01. Écart constaté dans les deux coordinateurs : la cible de maintien utilisait exclusivement holdDistance, sans entrée permettant de l'ajuster. Les contrôles proposés dans les SPEC sont modifiables ; garder le V prendre/déposer documenté depuis P1 et le R de poussée existant. Ne pas changer les raccourcis attribués aux joueurs.

Mini-plan : HoldDistance.java/ForceConfig.java, BlockMoveCoordinator.java/BlockGroupCoordinator.java/ForceModule.java ; ForceKeys.java/ClientBootstrap.java ; langues FR/EN et generate_kyber_assets.py ; HoldDistanceTest.java, guide, équilibrage, audit et journal.

## Implémentation

- Deux intentions sans nombre libre : /lotf force nearer et farther. Même fil serveur, même rate gate individuel/global et même refus des autres canalisations que les actions Force existantes.
- Distance demandée propre à chaque session de bloc/groupe, initialisée au holdDistance configuré. Pas configurable holdDistanceStep=.5blocs (.1–2). Bornes1bloc à portée courante−.5bloc ; réduction de portée appliquée de nouveau à chaque tick. Les gardes natives du maintien restent responsables du niveau, de l'énergie, des sources et de la dimension.
- Modifier cette consigne n'applique ni déplacement immédiat ni restauration ni téléportation. Le déplacement réel conserve sa vitesse massique, ses balayages de collision/permission, ses chunks chargés et son coût à distance. Le groupe déjà projeté refuse l'ajustement. Reprise/annulation garde les journaux antérieurs : la consigne est éphémère, sans nouveau schéma ni migration.
- Rapprocher/Éloigner assignables dans les contrôles Minecraft. Maintenir Inspecter avec la Force et utiliser la molette : haut éloigne, bas rapproche ; hotbar non changée dans ce contexte. Hors de ce contexte, comportement vanilla. Rafales de molette fusionnées en une direction et limitées localement à une commande/10ticks ; rate gate serveur toujours souverain. File bornée à une intention, vidée à fermeture d'écran/perte de focus/monde/connexion ou relâchement du modificateur pour la molette.
- Retour d'action et feedback HUD FR/EN : distance augmentée/réduite ou limite atteinte. Aucun nouveau payload ni calcul d'énergie côté client.

## Acceptation préparée pour la campagne finale

Trois JUnit écrits, non exécutés : saturation/inversion aux deux limites, réduction de portée/portée nulle et paramètres non finis/invalides.

Collecter les cas suivants dans une même campagne avec le nouveau binaire, puis corriger les échecs ensemble :

1. Bloc puis groupe orienté : rapprocher/éloigner au clavier et à la molette, deux clients observant les mêmes projections ; déplacement progressif, limites, dépôt/restitution exactement une fois. Vérifier la régression de publication DB2E… dans la suite finale.
2. Mur, unique cellule protégée, bord de chunk non chargé et portée réduite pendant maintien : aucune traversée/publication, baisse de portée et énergie selon les règles existantes ; perte de droits/énergie provoque la compensation normale. La distance demandée n'est pas une promesse de destination atteignable.
3. Absence de maintien, objet/mob/véhicule, groupe en vol, mort/spectateur/menu/transfert : refus correct sans déplacement indu. Spam direct des deux commandes doit rester borné.
4. Molette sans Inspecter conserve la hotbar ; avec Inspecter ne change pas la hotbar, même quand aucune prise n'existe (le serveur refuse alors not_holding). Perte de focus/changement de monde/reconnexion n'exécute pas une ancienne intention. Clavier/trackpad et FR/EN, nouvelle affectation et sauvegarde des contrôles.
5. Fermer/redémarrer pendant maintien ajusté : restauration normale des vrais blocs, aucun nouvel état durable attendu. Faire aussi la vraie interruption de JVM et reprise des groupes encore manquantes dans la campagne finale.

## État et limites

NON COMPILÉ / NON EXÉCUTÉ. Le JAR DB2E… est antérieur à ce développement. Il ne prouve pas les nouveaux contrôles, et le lot n'annonce ni P5 ni V1 terminés. Les rapports historiques conservent leurs binaires et leurs portées ; ne pas répéter maintenant leurs parcours verts.

fg06g5, déjà lancé avant la nouvelle consigne, était terminé au moment de la reprise : sourcebf05aec, groupthrow observé positif, arrêt serveur0 sans forçage, manifeste conservé. Aucun nouvel oracle lancé ici ; l'agrégation des14cas n'est pas revendiquée vérifiée. Ces sources de production sont antérieures au présent lot ; toute relecture historique doit les identifier explicitement.
