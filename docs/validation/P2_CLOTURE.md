# P2 — réconciliation et dernier lot ciblé

## Revue des exigences

Les tickets P2-01..04 demandent poignée composée, cristal bleu/échange/activation, combat/parade/XP et modèle de lien0–4 avec premier bonus plafonné. Les rapports P2 originaux restent partiels, mais leurs limites de transfert ont depuis des preuves DROP/PICKUP, curseur, stockage, Ender et décès. Ne pas rejouer ces cas verts ni confondre leurs frontières avec une coupure pendant l'écriture d'un assemblage, échange ou rituel.

Sources inspectées : LIGHT-01/02/04/05/06/07/08, SaberWorkshopMenu/Actions, CrystalExchange, KyberRitual, VerifiedPlayerSaveBarrier et tests/rapports P2. Assemblage/échange modifient un agrégat joueur puis comparent inventaire natif relu et mémoire ; le rituel ne vérifiait que le checkpoint générique. Ce dernier atteste l'écriture, pas l'intégrité de l'inventaire du producteur.

## Mini-plan du lot avant exécution

- KyberRitual.java : même confirmation de l'image d'inventaire que l'atelier/échange. Dérive fichier ou mémoire après sauvegarde : refus et déconnexion de reprise, sans rollback d'une décision éventuellement durable. Écart identifié en revue ; aucune perte native déjà reproduite prétendue.
- KyberBondGameTests.java : hook SaveToFile altérant une sauvegarde avec checkpoint valide ; le rituel doit refuser le succès.
- FinalWorkshopValidation.java, FinalRuntimeClientDriver.java, modes WorkshopCut/WorkshopRecoverFromRun des lanceurs, oracle et orchestration de clôture : trois opérations regroupées, vrais menus/boutons natifs/deux sockets, coupure contrôlée après remplacement natif du playerdata et avant retour de la barrière, puis nouvelle JVM sans réattribution. Hook de pause exclusivement dans gameTest, jamais dans le JAR.
- Mettre à jour la matrice11 et les statuts P2 seulement d'après les résultats ; ne pas déduire une validation P2/P5/P7 globale de ce seul lot.

Fixtures initiales déclarées : ressources/sabres/cristaux identifiés, niveau35, plateforme et atelier. Le remplacement utilise un inventaire plein et doit rendre le même ancien cristal dans le slot consommé ; l'éveil conserve l'identité et paie les matériaux une seule fois. La reprise ne recrée aucun objet. Les anciennes preuves combat/parade et bonus harmonisé gardent leurs propres préparations, versions et portées.

Code en préparation, NON COMPILÉ/NON EXÉCUTÉ à cette écriture. Candidat D361… antérieur à la nouvelle vérification du rituel. Collecter toutes les erreurs en fin de ce lot avant corrections ; aucune nouvelle campagne native de groupe/charge/voyages/galerie prévue.

## Cadence confirmée : développement d'abord

Instruction du concepteur renouvelée : différer les vérifications jusqu'à la fin des développements. Le lanceur `scripts/test-p2-closure.ps1` est préparé, pas exécuté. Il conserve les codes de sortie de processus, poursuit les trois cas indépendants après un échec et conserve les mondes ; un échec de compilation interdit d'utiliser un ancien JAR pour prétendre vérifier les nouvelles sources. Les trois parcours visent l'écran3. La nouvelle régression utilise le lecteur public du checkpoint ; elle ne dépend pas d'une méthode interne d'un autre package.

Revue de code complémentaire, sans test : la bibliothèque de plans vérifie déjà inventaires natif/mémoire et archive, les dialogues vérifient déjà paiement/réputation natifs et mémoire, la masse des speeders inclut déjà cargaison et passagers. Ces fonctions ne sont pas recodées ni présentées comme nouvellement validées. Le freinage, la stabilisation et le soulèvement passent par l'adaptateur core et les permissions serveur ; leurs limites de validation natives restent distinctes.

Divergence de spécification à conserver dans la clôture : SPEED-09 appelle la projection/détachement95 «avancé», FORCE-08 la qualifie explicitement «fonctionnalité future». Le code existant ne l'implémente pas et l'équilibrage documente déjà cette exclusion. Solution la moins destructive : conserver ce comportement ; proposer d'ajouter la même mention «fonctionnalité future» à SPEED-09, sans modifier silencieusement les décisions ni ajouter cette extension à la V1.

Prochaine étape de développement : terminer la revue des acceptations P3–P7 et intégrer tout manque concret identifié dans le même lot ; ensuite seulement campagne regroupée, corrections des erreurs collectées et validation des phases sur preuves. Ce document et le harnais ne certifient pas P2.

## Complément du même lot : objets conservés dans le fichier joueur

La revue des confirmations montre une différence avec KyberBondService/RpgPlayerSave : rituel, échange et fabrication comparaient seulement Inventory alors que leur écriture remplace aussi EnderItems et le menu personnel. Mini-plan : réutiliser NativeOwnedItems dans KyberRitual.java, CrystalExchange.java et SaberWorkshopActions.java ; ne changer ni writer, schéma, reçu, recette ni nombre de sauvegardes. Capturer l'image dans le try de confirmation pour que les erreurs de sérialisation suivent le refus/reprise existant. Préparer un cas d'altération Ender en complément de l'inventaire ; pas d'exécution intermédiaire. Ce contrôle protège les champs d'objets existants, pas tous les champs vanilla ni un stockage distant.

Complément implémenté en source uniquement. Chaque propriétaire du parcours atelier reçoit également dans son Ender un cristal bleu identifié distinct et trois diamants de fixture. L'oracle exige leur image exacte avant/coupure/reprise et les deux identités distinctes ; le pair inactif doit conserver tout son agrégat d'objets/RPG. La régression préparée retire successivement Inventory ou EnderItems dans le callback natif et exige le refus malgré une génération valide. Aucun test ni compilation lancé pour ce complément.
