# Première mesure JVM — deux clients réels, pas une validation de forte charge

## Contexte réel

Enregistrement JFR du serveur12304 de fv1pn202/Tatooine, le1décembre2026 de19:14:41UTC pendant120secondes. Deux sockets natifs connectés, combat en phase3 de l’Exilé. Le pilote attendait un dégât de l’anneau en restant dans sa zone sûre ; cette tentative a ensuite été arrêtée proprement et n’est pas déclarée réussie. La mesure décrit donc ce contexte précis, pas une aventure équilibrée ni une partie chargée.

Le propriétaire du port25588 a été confirmé ; le premier garde d’identité ne trouvait pas les propriétés JVM dans la ligne de commande (elles venaient d’un argument file), donc n’a rien attaché. Les propriétés natives `bossPlanet=tatooine` et `bossNetwork=true` ont ensuite été vérifiées par jcmd avant le démarrage du recorder. Aucun autre JVM instrumenté.

Commande native : `jcmd 12304 JFR.start name=lotf-network-campaign settings=profile duration=120s filename=.../tatooine-server.jfr dumponexit=true`. Aucun changement de code/configuration du mod. Le recorder ajoute son propre coût de diagnostic ; il ne s’agit pas d’une mesure sans instrumentation.

## Résultats effectivement extraits

JFR version2.1, durée120s, fichier957591octets.118échantillons CPULoad.

| Mesure | Valeur |
|---|---:|
| Fraction CPU JVM rapportée moyenne (user+system) | 0,0138838113 |
| Fraction CPU JVM rapportée maximale | 0,1756498250 |
| Fraction CPU machine rapportée moyenne | 0,0964609487 |
| Collectes GC | 3 |
| Événements de pause GC | 4 |
| Plus longue pause GC | 14,3963ms |
| Somme des pauses GC sélectionnées | 24,0129ms |
| Plus grand heapUsed observé aux points GC | 642918408octets |
| Échantillons Java ExecutionSample | 262 |

Les262échantillons Java sélectionnés concernent Server thread. Premier frame du projet rencontré dans la pile : SaberData.parts6fois, KyberBond.read5, KyberData.state4, SaberData.type2, SaberSlot.key2, puis quatre méthodes1fois chacune. Ce sont des comptes de piles échantillonnées, **pas** des durées exclusives ; ils ne démontrent aucun goulot d’étranglement et n’ont pas motivé de modification de production.

## Portée et suite

La durée d’un tick Minecraft, ses percentiles, le rendu/GPU et la latence réseau n’ont pas été mesurés. Un point heap au GC n’est pas un maximum continu du processus. Les pauses observées ne prouvent pas à elles seules le respect du budget de tick. Forte charge, nombreux véhicules/groupes de32blocs, joueurs supplémentaires et récupération après unload restent requis par P7. Aucune certification de performance globale n’est déduite.

Preuves conservées dans `.tools/boss-six-fv1pn2/` : tatooine-server.jfr, tatooine-jfr-manifest.json, tatooine-jfr-summary.txt, tatooine-jfr-events.json et tatooine-jfr-analysis.json. Le JSON compact est archivé dans V1_PROFIL_JVM_01_EVIDENCE.txt ; le fichier brut reste local. La suite doit mesurer les scénarios représentatifs avec leurs nombres d’entités/modules/joueurs et seuils, en réutilisant cette méthode plutôt que relancer un benchmark sans contexte.
