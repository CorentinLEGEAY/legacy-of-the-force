# Campagne V1 — première intégration globale

Statut : EN COURS, V1 non validée. Les rapports historiques ne valident pas ce nouveau binaire.

## Build et tests unitaires

- build1 :5échecs/137tests. Deux fixtures tentaient l’activation d’un cristal dormant, désormais refusée par le contrat d’éveil ; les fixtures sont éveillées et un refus explicite du dormant ajouté. Le test de mise à jour pratique vérifie une vraie mutation avec même identité/lame active.
- Trois échecs de performances : une cargaison vide lisait inutilement la configuration avant chargement. Correction : masse0 sans lecture ; surcharge explicite de masse pour calcul pur/non vide. Nouveau test chargé64objets à0,02 prouve masse9,28 et rejet NaN.
- build2 : `./scripts/gradle.ps1 build --console=plain` réussit. XML JUnit agrégés :138tests,0échec/erreur/skip. Compilation main/test/GameTest incluse ; avertissements makeMockServerPlayer déprécié, non masqués.

## Audit statique du JAR

`audit-v1-artifact.py` vérifie JSON, dimensions, références/métadonnées mixins, absence de toutes les classes du sourceSet gameTest, Ogg et sous-titres/stations/sprites.

SHA256 : `c7807448f082e00107d9c6e91bfce35606739912a78778e7e3c72b007f53b7be`. 708JSON,25classes mixin communes+2client,0classe de harnais distribuée,6ressources de dimension,29événements sonores originaux (anciens2+nouveaux27). **Audit statique uniquement : pas de preuve de rendu, injection complète, combat ou production installé.**

## GameTests natifs de développement

- Première invocation : argument PowerShell -P non cité séparé en tâche, échec Gradle avant lancement. Aucun serveur relancé sur simple timeout.
- Invocation corrigée : `./scripts/gradle.ps1 runGameTestServer '-PlotfGameTestDirectory=.tools/campaign-v1-gametest-1' --console=plain`. Répertoire neuf conservé. Session81407 terminée, code Gradle1/JVM26.
-134GameTests terminés en14,18s côté jeu,26requis échoués. Log intégral `.tools/campaign-v1-gametest2.log`, monde `.tools/campaign-v1-gametest-1/world`. Les AccessDenied des fixtures de refus IO ne doivent pas être confondus avec une panne de déploiement ; analyser chaque assertion. Ce lancement emploie les harnais de développement, pas une preuve du JAR installé ni de deux sockets.

| Test échoué | Message |
|---|---|
| dropandpickuppersistreceiptwithinventoryandentityexactlyonce | Committed pickup must remove entity |
| heldbladereconcilesconfigandcatalogreloadwithoutremovingotherbonuses | Cannot activate unsupported, dormant, broken or empty saber |
| insertionmovesthesamecrystalandsaveloadpreservesbothids | Modification preview must show the real held saber |
| productionrpgservicepaysandpersistsvehiclepowercooldown | Real profile must pay8 and share cooldown |
| bladekillusestheexistingrpgrewardpipeline | Cannot activate unsupported, dormant, broken or empty saber |
| serverraystabilizesfallingvehicleandsavesactualreducedmotion | Mass8 costs8 Force, never repairs or recharges |
| parryreducesonefrontalmeleehitbutnotthenext | Cannot activate unsupported, dormant, broken or empty saber |
| grabanddepositconserveonerealblock | Grab must spend real configured energy once |
| selectedemitterisconsumedandeachassemblyhasuniqueid | Assembly UUIDs must differ |
| ownershipmalformedinputandfuturesavesfailwithouterasure | Owner can mount |
| actualentityhoversdrivesandcollideswiththewall | Owner must occupy the pilot seat |
| intactfullprotectedandunknownstoragearepreserved | No value present |
| invalidtargetsandpermissionsdonotconsumeenergy | Unsafe block must be refused |
| fullinventoryreplacementreturnstheoriginalintheinputslot | Cannot activate unsupported, dormant, broken or empty saber |
| identificationandactivationareserverownedandratelimited | Valid crystal must ignite |
| respawncopiesfatigueandcooldownswithoutrestoringtheguardwindow | Cannot activate unsupported, dormant, broken or empty saber |
| levelsenergyoccupiedforeignprotectedandlockedvehiclesspendnothing | Occupied mass includes pilot, but no occupied control |
| sequencednetworkintentexpiresandcannotmoveanothervehicle | First pilot command accepted |
| rearandenvironmentaldamageremaindangerous | Cannot activate unsupported, dormant, broken or empty saber |
| protectedcellinsidethefootprintstopsthewholevehicle | A protected center cell must block movement even when all AABB corners are allowed |
| workshopritualconsumesexactmaterialsonceandpreservesidentities | Cannot activate unsupported, dormant, broken or empty saber |
| offhandpriorityandduplicateorunknowndataaresafe | Offhand crystal should be accepted |
| invalidfullmissinganddistantrequestsdonotconsume | Full reason must be explicit |
| sourcelockandoccupieddestinationpreservebothplayersworld | Rejected attempts must not spend energy |
| realassemblypaysonceandpublishesonepersisteddrivablevehicle | Paid vehicle is genuinely driveable |
| realvanillaattackusesbladedamageandcannotreplay | Cannot activate unsupported, dormant, broken or empty saber |

## Prochaine action

Classer les26échecs depuis sources et traces : activation/fixtures d’éveil, règles de masses/coûts, échange/atelier, accès pilotage/montage et sauvegardes. Corriger la cause réelle sans supprimer de test ni assouplir les protections pour faire passer un harnais. Préserver ce répertoire ; utiliser un nouveau suffixe de campagne au prochain lancement. Le vérificateur de serveur installé historique doit aussi être adapté explicitement aux25mixins communs et au catalogue actuel avant une nouvelle preuve de production.

Restent ensuite : JAR dédié frais et redémarrage, solo/deux clients sur écran3, scénarios complets six planètes/douze boss/progression/objets, pannes natives, rendu/audio/performance et audit d’acceptation P0–P7.
