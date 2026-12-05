# P2 — socle sabre/cristal minimal validé

## Décision de clôture et portée

Tickets P2-01 à P2-04 de la roadmap : socle MVP validé par les preuves complémentaires ci-dessous, réconciliées le5décembre2026. La dernière correction de confirmation native est compilée et éprouvée dans fg08p1/JARB1D343B161E99A40AD52D421DABA5B07865B36CCCFA5D82504DAD721366F3013. Cette clôture ne transforme ni les anciennes fixtures en acquisition survie naturelle, ni les anciens binaires en nouveaux essais ; elle ne certifie pas les approfondissements P5, toutes les compatibilités de claims ou la V1 globale.

| Ticket | Exigence satisfaite | Preuves et limites conservées |
|---|---|---|
| P2-01 | Pièces versionnées, compatibilité, atelier basique, paiement unique et rejet sans pièces. | P2-01_NATIVE sw2→sr1 :14recettes, deux variantes d'émetteurs, deux sockets, replay refusé, vraie mort/reconnexion/nouvelle JVM et mêmes objets. fg08p1-a-c→r ajoute la confirmation de tous les objets possédés et une vraie coupure après écriture native de l'assemblage. |
| P2-02 | Cristal bleu identifié, stats persistantes, remplacement sécurisé, activation/lame colorée. | P2-02 solo install/remplacement/allumage/rechargement exact ; P2_DEDICATED_EVIDENCE et parcours payé P4-05 pour extraction/sertissage réels. fg08p1-x-c→r :36slots pleins, même sabre, entrée montée/ancien cristal restitué exactement, deux sockets et reprise indépendante. Les lames et catalogues ont aussi leurs galeries natives ; pas de nouvelle appréciation artistique prétendue. |
| P2-03 | Dégâts serveur, parade/endurance/cooldown et attribution XP/alignement. | P2-03 parcours client réel : dégât7,5/endurance92, parade résolue1,25 sous difficulté Easy, kill passif+1XP/−0,1, reload identique. P4-03_NETWORK et douze combats historiques fg07a1 ajoutent deux contributeurs réels et récompenses éligibles ; les fournitures de combat sont déclarées, pas obtenues naturellement. Suite169 conserve les refus et calculs de combat. |
| P2-04 | Modèle lien0–4, premier bonus plafonné, UI. | P2-04 complément17:48 : poussées payées/kill attribué/parade réelle, même cristal, diversité, tooltip harmonisé+5%, dégât1,225, spécialisation volontaire et882caractères conservés après nouvelle JVM. Seuils accélérés2/4/6 explicitement utilisés puis défauts30/90/180 restaurés. Modèle0–4/diversité/quotas/plafonds couverts par tests ; fg08p1-w-c→r éprouve l'éveil0→1 payé sans duplication sous coupure réelle. Le niveau4 en aventure et les rituels avancés sont des acceptations P5 distinctes. |

## Conservation et autorité transversales

Les anciennes limites «transferts/crash non prouvés» des en-têtes P2 ne sont plus un bilan actuel : P2-01_TRANSFERS/CHECKPOINTS/WINDOWS_IO/PERSONAL_MENU/STORAGE/STORAGE_CHECKPOINTS/STORAGE_DEPOSIT/STORAGE_IO, V1_CAMPAIGN_06_ENDER, V1_CAMPAIGN_07_DEATH et V1_CAMPAIGN_08_ENDER_CRASH apportent leurs véritables clics, reprises et contrôles natifs. Garder leurs bornes, chemins autorisés et refus d'automatisation rare ; aucun registre global d'identité universel ni compatibilité avec tous les setters de mods tiers n'en découle.

Le solo fg05s6 reprend un équipement payé existant dans deux JVM intégrées et bascule réellement la lame, sans changer ses identités ; il n'est pas une nouvelle campagne de combat. Les ateliers/cristaux des parcours réseau avancés et de fg08p1 établissent les deux sockets distinctes. Les événements de dégâts et les récompenses passent par le serveur ; aucun nouveau payload de gain n'a été ajouté. Protocole6 et formats existants conservés.

fg08p1 :156JUnit/169GameTests/15contrôles de collecte passent ; JAR installé/reprise vérifiés, vingt processus natifs fermés. Rapports détaillés, source exacte, empreinte, PID, fichiers et limitation de la capture EN dans [P2_CLOTURE.md](P2_CLOTURE.md). Ne pas rejouer ce lot vert pour réécrire un statut.

## Suite

Prochaine clôture : P3-01 à04 puis P4–P7 depuis leurs preuves acquises. Distinguer les validations encore absentes des développements déjà présents ; tout nouveau cas doit répondre à un manque précis, être regroupé avec les autres cas restants et éviter les campagnes vertes inchangées. Le candidat demeure0.1.0-dev jusqu'à la clôture globale et la livraison finale.
