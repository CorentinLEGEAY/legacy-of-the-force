# Audit de complétude V1 — revue en cours

Cet audit ne remplace ni les SPEC ni les gates P0–P7. Il recense des écarts constatés dans les sources, avant la campagne regroupée demandée par le concepteur. **Audit partiel, V1 non validée.** Une compilation ne prouve aucune ligne de gameplay ou de rendu.

## État actuel des écarts confirmés

| Exigence officielle | Implémentation actuelle | Preuve restante |
|---|---|---|
| SPEED-01 / CLIENT-04 : aperçu du véhicule complet | v1gg3 deux sockets écran3/GUI320×240 : trois grilles, cycles3/5/7couches, orbite/clic/retour, modèle visible et CM recoupé au catalogue ; échelle conservée après correctif réel. Inventaire exact sans fuite. Rapport V1_CAMPAIGN_05_GARAGE.md. | Quatre modules de base seulement : toutes formes excentrées/max128, performances, finitions et toutes résolutions restent ouvertes. |
| CLIENT-03 : sabre tournable/zoomable | Rotation, zoom et inclinaison locaux ; correction de conservation exacte du sabre tenu inchangé. Le GameTest d’insertion vérifie cet aperçu. | Contrôles orbitaux et retour même menu/échelle/inventaire vérifiés en deux clients GUI320×240 ; cinq types/finissions, qualité globale et focus restent à compléter. |
| CLIENT-01 /06 : petites fenêtres | Canevas adaptatif et entrées transposées, mixins client séparés du serveur ; mode aperçu reste dans le même écran/menu. | Matrice320×180/320×240, inventaire/facture/erreurs, clavier et fenêtres réelles. |
| CLIENT-06 : narration des sélecteurs de pièces | Correctif Builder.createNarration : famille/pièce/stock requis,36annonces vérifiées via collecteur natif à640×480 sur deux clients, sans changer rendu ni inventaire. | Écoute avec voix et navigation clavier physique/narrateur complet restent à vérifier ; texte collecté ne certifie pas l’expérience audio. |
| SPEED-08 / CLIENT-04 : nommer un plan | v1gg3 : EditBox/bouton natifs, nom Unicode projeté serveur, nonce incorrect ignoré, save relu avant nouvelle persistance, réouverture puis reprise v1gg4 dans trois nouvelles JVM ; même UUID/auteur/modules/slots, seul nom changé.138JUnit verts. | Refus IO, spam, mauvais formats/tailles et autre propriétaire à exercer en natif ; tests unitaires ne valent pas sockets pour ces refus. |
| CLIENT-08 /06 : audio |29événements originaux au total, dont27nouveaux ; moteurs bornés/modulés, parades/impacts et douze paires avertissement/phase, sous-titres FR/EN. | Écoute, atténuation, rechargement/pause/déconnexion et visibilité des avertissements en jeu. Audit statique/Ogg ne remplace pas ces contrôles. |
| CLIENT-01 /06 : profils/LOD/options | Trois profils réels, LOD speeder, halos, densité cosmétiques, contraste HUD/contour de chaleur, lien accessibilité vanilla. | Matrice09 native, lisibilité et profilage ; pas de validation P7 implicite. |
| CONTENT-02 : stations et mécanisme | Analyseur tenu, chargeur réutilisant le journal, récepteur cinétique craftables. Dépôt réel Force/signal15/retrait signal0 passent en GameTest. | Chargeur/analyseur natifs, circuits/redémarrage/claims et deux clients. |
| Ender réseau | v1en3/v1en2 : deux sockets non-OP,4puis2clics/acteur avec frontières natives, mêmes quatre identités payées, contenu par propriétaire et reprise dans six JVM distinctes ; rapport V1_CAMPAIGN_06_ENDER.md. | Crash/IO, inventaire plein, Q et permissions/rejets malveillants restent ouverts. |
| Mort réseau récente | v1de4 : deux vrais décès/respawns, keepfalse27entités durables puis collecte native, keeptrue zéro publication et curseur restitué une fois ; témoin connecté/deux Health0, Ender/RPG/identités conservés. Reprise v1en4 dans trois nouvelles JVM et reçus exacts ; rapport V1_CAMPAIGN_07_DEATH.md. | Coupures JVM, IO/annulation tiers, inventaire plein, cristaux liés et mort/changement de dimension restent ouverts. |
| Persistance rare récente | Mort/réapparition, Ender et quatre menus natifs ajoutés aux GameTests ;143requis passent. JAR installé redémarré dans deux JVM, sorties0. | Interruptions de JVM, IO, annulation par mod tiers et reprise offline ; couverture réseau des nouveaux systèmes. Voir validation/V1_CAMPAIGN_02.md. |
| BOSSES/P6 : douze combats natifs | v1bm3 :12combats/6dimensions avec acteurs contrôlés, effets phase2 propres et dégâts réels des12signatures ; oracle natif structures/profils/reçus/loot/entités réussi. Harnais corrigé sans modifier la production, rapport V1_CAMPAIGN_04_BOSS_MATRIX.md. | Acteurs embarqués soignés/replacés : solo, deux sockets sur toutes les planètes, équilibre/contre-jeu, interruptions et rendu restent ouverts. Les144GameTests standards excluent toujours ce générateur dédié par défaut. |
| Documentation de livraison | README présente l’état des lots ;03 conserve les preuves et limites, ce tableau distingue code et validation. | Guide joueur/installateur, changelog/crédits et cohérence finale de toutes les pages avant release. |

Les sections suivantes conservent la chronologie de l’audit ; leurs « prochaine implémentation » historiques ne remplacent pas le tableau actuel ni le journal03.

## Suite de l’audit

Continuer la lecture de tous les modules, décisions/équilibrage/catalogue et contrats persistants avant d’affirmer que le développement est achevé. Inventorier les chemins de survie/solo, boucles de dépendances, six planètes/douze boss, progression1–100, rétablissement des sauvegardes et claims ; les anciennes preuves natives concernent d’anciens binaires. Documenter chaque écart avec source et test d’acceptation, sans transformer un contrôle partiel en garantie globale.

Prochain lot concret : aperçu/contrôles et petites fenêtres des ateliers, avec projection serveur du centre de masse/propulsion et conservation des protocoles natifs. Ensuite nom du plan/audio et manques confirmés restants, puis campagnes regroupées. La restriction des transferts rares non adaptés reste explicite dans03/README ; elle n’autorise pas à omettre les parcours manuels prescrits.

## Mise à jour après lot ateliers

Les trois premières lignes possèdent maintenant un chemin codé (aperçu orbital du menu existant, zoom/rotation et canevas adaptatif) ; leurs observations précédentes décrivent la source antérieure au lot. Ne pas les marquer validées : compilation uniquement, matrices natives/visuelles dans09 toujours non exécutées. Prochaine implémentation confirmée : nommage des plans et audio original/moteur, puis poursuite de l’audit transversal.

Nommage : code, interface, sauvegarde native relue et tests ajoutés au lot suivant ; compilation seulement. L’écart d’implémentation est traité, validations manuelles/IO et tests restent ouverts. Audio original/moteur est le prochain manque confirmé.

Audio :27cues originaux, moteur local modulé/borné, parades/impacts Post et douze paires warning/phase codés ; format Ogg relu, compilation réussie, écoute et runtime restent ouverts. La prochaine revue porte sur les blocs fonctionnels explicitement listés dans CONTENT-02 : socle d’holocron déjà présent, station de charge séparée/support de cristal/mécanisme de Force à confronter à leurs producteurs effectifs. FORCE-08 marque le niveau95 comme futur, sans l’ajouter artificiellement aux gates V1.

CONTENT-02 : analyseur de cristal tenu et borne de recharge séparée désormais codés avec recettes/loot/modèles. L’inspection garde l’objet dans l’inventaire, la borne réutilise la recharge journalisée ; pas de stockage de cristal implicite. Tests natifs encore ouverts. Prochaine vérification de complétude : mécanisme de présence/charge activé par Force, puis lancement de campagne après derniers développements confirmés.

Mécanisme Force : récepteur cinétique réel ajouté, armé après dépôt simple/groupe clos, source/présence/droits vérifiés, signal natif et retrait désarmant. Il couvre la fonction d’activateur sans autoriser une disparition permanente de blocs. Écarts confirmés désormais codés ; commencer la campagne d’intégration/acceptation, continuer la revue de tous les invariants. Ne pas convertir cet état en audit exhaustif ou validation P0–P7.
