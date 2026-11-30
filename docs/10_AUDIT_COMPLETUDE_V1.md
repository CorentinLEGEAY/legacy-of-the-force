# Audit de complétude V1 — revue en cours

Cet audit ne remplace ni les SPEC ni les gates P0–P7. Il recense des écarts constatés dans les sources, avant la campagne regroupée demandée par le concepteur. **Audit partiel, V1 non validée.** Une compilation ne prouve aucune ligne de gameplay ou de rendu.

## Écarts confirmés et ordre de développement

| Exigence officielle | État observé | Travail restant / preuve attendue |
|---|---|---|
| SPEED-01 / CLIENT-04 : aperçu 3D tournant du véhicule complet | SpeederGarageScreen.render ne dessine que les icônes de la couche sélectionnée. LOD du véhicule en monde ajouté séparément ; cela ne constitue pas un aperçu du garage. | Ajouter vue du plan entier tournable/zoomable sans perdre l’éditeur, grille/propulsion/centre de masse et diagnostics projetés serveur. Captures/contrôles natifs sur grilles et formes excentrées. |
| CLIENT-03 : sabre tournable/zoomable | SaberWorkshopScreen fait une rotation automatique à échelle fixe3,25. Le mode réduit la stoppe ; pas encore de commande de rotation/zoom. | Commandes de présentation locales accessibles, sans modifier l’assemblage/stock. Gros/petit écrans et cinq types/finissions à examiner en jeu. |
| CLIENT-01 /06 : petites fenêtres | Atelier sabre fixe360×252 ; garage vise≥320×230. Le nouvel écran d’options pagine, mais cela ne corrige pas ces ateliers. | Adapter leurs panneaux/pages et contrôles à320×180/320×240, tester inventaire, facture, erreurs et focus clavier sans boutons hors écran. |
| SPEED-08 / CLIENT-04 : nommer un plan | SpeederBlueprint.Plan et NBT possèdent déjà name, borné40 et sans caractères de contrôle. Pas de contrôle de renommage trouvé dans GarageMenu/Screen. | Ajouter vraie requête serveur bornée et sauvegarde native, conserver UUID/auteur/modules/unknowns/versions ; nom ne transfère aucun objet/énergie. Refus IO/spam/autre propriétaire à couvrir. |
| CLIENT-08 /06 : son moteur modulé, parades/chocs, avertissements uniques | sounds.json contient uniquement saber_ignite et saber_extinguish originaux. Aucun producteur de son trouvé dans speeder/client pour moteur. Les sons vanilla d’autres modules ne constituent pas une banque originale complète. | Synthèse originale, sous-titres FR/EN, atténuation/volume/cycle de vie du moteur, événements de parade/choc/phase réels et contrôles d’écoute en jeu. |
| CLIENT-01 /06 : profils/LOD/options | Lot b64e66a codé : profils réels, LOD speeder, halos, densité des deux nouvelles particules cosmétiques, contraste HUD/contour de chaleur, lien accessibilité vanilla. | Exécuter matrice09, injection/registries sur dédié+client, apprécier lisibilité et profiler ; ne pas classer P7 validée. |
| Documentation de livraison cohérente | README et section État courant de09 conservent descriptions intermédiaires disant Jedha/boss non intégrés, onze pièces, etc. Les sources et03 indiquent des lots ultérieurs codés. | Réécrire la présentation autour de l’état présent en séparant implémenté et vérifié ; préserver les rapports historiques et leurs limites. Guide, changelog/installateur/crédits à contrôler. |

## Suite de l’audit

Continuer la lecture de tous les modules, décisions/équilibrage/catalogue et contrats persistants avant d’affirmer que le développement est achevé. Inventorier les chemins de survie/solo, boucles de dépendances, six planètes/douze boss, progression1–100, rétablissement des sauvegardes et claims ; les anciennes preuves natives concernent d’anciens binaires. Documenter chaque écart avec source et test d’acceptation, sans transformer un contrôle partiel en garantie globale.

Prochain lot concret : aperçu/contrôles et petites fenêtres des ateliers, avec projection serveur du centre de masse/propulsion et conservation des protocoles natifs. Ensuite nom du plan/audio et manques confirmés restants, puis campagnes regroupées. La restriction des transferts rares non adaptés reste explicite dans03/README ; elle n’autorise pas à omettre les parcours manuels prescrits.

## Mise à jour après lot ateliers

Les trois premières lignes possèdent maintenant un chemin codé (aperçu orbital du menu existant, zoom/rotation et canevas adaptatif) ; leurs observations précédentes décrivent la source antérieure au lot. Ne pas les marquer validées : compilation uniquement, matrices natives/visuelles dans09 toujours non exécutées. Prochaine implémentation confirmée : nommage des plans et audio original/moteur, puis poursuite de l’audit transversal.

Nommage : code, interface, sauvegarde native relue et tests ajoutés au lot suivant ; compilation seulement. L’écart d’implémentation est traité, validations manuelles/IO et tests restent ouverts. Audio original/moteur est le prochain manque confirmé.

Audio :27cues originaux, moteur local modulé/borné, parades/impacts Post et douze paires warning/phase codés ; format Ogg relu, compilation réussie, écoute et runtime restent ouverts. La prochaine revue porte sur les blocs fonctionnels explicitement listés dans CONTENT-02 : socle d’holocron déjà présent, station de charge séparée/support de cristal/mécanisme de Force à confronter à leurs producteurs effectifs. FORCE-08 marque le niveau95 comme futur, sans l’ajouter artificiellement aux gates V1.

CONTENT-02 : analyseur de cristal tenu et borne de recharge séparée désormais codés avec recettes/loot/modèles. L’inspection garde l’objet dans l’inventaire, la borne réutilise la recharge journalisée ; pas de stockage de cristal implicite. Tests natifs encore ouverts. Prochaine vérification de complétude : mécanisme de présence/charge activé par Force, puis lancement de campagne après derniers développements confirmés.

Mécanisme Force : récepteur cinétique réel ajouté, armé après dépôt simple/groupe clos, source/présence/droits vérifiés, signal natif et retrait désarmant. Il couvre la fonction d’activateur sans autoriser une disparition permanente de blocs. Écarts confirmés désormais codés ; commencer la campagne d’intégration/acceptation, continuer la revue de tous les invariants. Ne pas convertir cet état en audit exhaustif ou validation P0–P7.
