# Campagne RG13 — partielle et rouge

Les 88 fichiers originaux de cette archive sont référencés avec leur SHA-256 dans `manifest.json`. Aucun passage raté n'est requalifié en réussite.

| Monde | Cas | Résultat observé |
|---|---|---|
| Ilum | rg1301 | Les deux boss atteignent leurs mécaniques ; qualification finale des deux contributeurs refusée. Dernier crédit d'un acteur âgé de627ticks pour une limite de600. |
| Tatooine | rg1302 | Deux combats natifs complets, deux sockets/clients, trois phases/mécaniques/récompenses ; scénario et oracle indépendants verts, arrêts normaux. Voir `campaign/tatooine-oracle.json`. |
| Endor | rg1303 | Qualification finale des deux contributeurs refusée ; dernier crédit d'un acteur âgé de631ticks. |
| Mustafar | rg1304 | Refus de qualification des deux contributeurs au premier boss ; pas de paire complète validée. |
| Dagobah | rg1305 | Deux crashs clients avant combat utile : `Not building!`, nouveau rendu des lames. Serveur ensuite bloqué à l'arrêt ; terminaison forcée documentée. |
| Jedha | — | Non exécutée : campagne annulée pour éviter de répéter le crash déterministe. |

Les quatre premiers cas ont été lancés avant le nouveau chemin de rendu des lames. Les classes de gameplay des boss restent identiques ; les images de combat n'établissent pas l'apparence du candidat final. Le cas Dagobah ne dispose pas du résultat de processus habituel : le `finally` du runner a expiré avant sa collecte. Ne pas inventer de codes de sortie clients manquants.

`dagobah-thread-dump*.txt` : deux relevés réels du même serveur en arrêt, même boucle, CPU en hausse. `dagobah-forced-shutdown.json` : identité du monde isolé, terminaison forcée, absence de validation de sauvegarde finale. Les sauvegardes sources et tous les profils de test restent conservés.

Correction développée après collecte : acquisition séquentielle des buffers des lames ; garde carrée et saut sur collision des seuls clients de test. Les contraintes de contribution et récompenses de production restent strictement conservées. Nouveau passage natif encore requis ; aucune certification globale, solo, voyage payé ou plaisir de combat n'est apportée par cette archive.
