# Dernier lot de développement regroupé — à vérifier en fin de lot

Consigne : développements avant nouvelles campagnes, collecte des défauts puis corrections finales. Aucun test, build ou nouvelle JVM lancé pour ce lot. Les scénarios déjà engagés concernent exclusivement le code précédent ; leurs succès ne prouvent pas ces changements.

## Contenu codé

- SPEED-08 : archive personnelle plafonnée des modèles, même sauvegarde native que le plan physique, chargement/oubli confirmé et bouton Plans ; protocole6,3tests préparés non exécutés. Voir V1_ARCHIVE_PLANS_SPEEDER.md. Aucun lancement intermédiaire.

- CORE-08 : commande administrateur de diagnostic runtime, agrégats/timings immuables et bornés, aucun tick logger ou writer ; V1_DIAGNOSTICS_RUNTIME.md. Langues générées, non compilé/non exécuté.

- FORCE-07 : bouclier de débris commun par volumes des vraies prises, coûts/charges/budgets et cycle de vie serveur ;18e pouvoir, arbre/pratiques paginés et protocole5 obligatoire. Voir V1_BOUCLIER_DEBRIS.md. Aucune compilation ou exécution, seul générateur de donnée/langues utilisé.

- BOSS-04/CLIENT-08 : deux boss d'Ilum à modèles et atlas64 originaux, finitions textiles/armures et poignée ; couche de lame neutre distincte du vêtement pour les douze boss. Voir V1_DESIGN_BOSS_ILUM.md. Généré seulement, ni compilation ni observation de jeu.

- BOSS-07/P4-03 : seuils de phase configurables ensemble, validation d'ordre et de nombres finis ; calcul double identique aux défauts historiques, progression de phase monotone conservée dans l'entité.
- Réserve d'arène initiale/plafond configurables1–100, régénération existante ; lecture des anciennes réserves0–100 toujours acceptée, plafond appliqué au tick, aucune remise à plein au reload. Pas de changement de schéma ni de reçus/récompenses.
- LIGHT-04/08/09 : refus de lame pour circuit usé avec motif maintenance distinct, message aussi dans le tooltip FR/EN ; mêmes validations, aucune mutation ou dépense lors du refus. Générateur de langues synchronisé.
- Banc : tutoriel désactivé dans les prochains profils neufs pour éviter la bulle couvrant la barre de boss. Aucune relance pour refaire les captures existantes.

Fichiers principaux : BossConfig.java, BossPhaseRules.java, IlumBossEntity.java, SaberItem.java, deux langues, generate_kyber_assets.py. Tests préparés : BossPhaseRulesTest.java et extension de KyberGameTests.java. Documentation d'équilibrage et journal actualisés.

## Vérification finale regroupée prévue, non exécutée

1. Une compilation/build avec les suites unitaires et compilation gameTest. Le nouveau test couvre les seuils personnalisés, bornes flottantes exactes des défauts, ordre inversé/égal, tailles incorrectes, NaN/infini et limites de réserve.
2. Suite GameTest groupée : refus d'activation du circuit0 conserve l'assemblage/cristal et le cooldown. Les preuves textuelles de messages ne valent pas inspection graphique.
3. Dans une instance finale sur écran3, sabre valide/cristal éveillé à condition0 : clic droit refusé, actionbar et tooltip invitent à réparer à l'atelier dans les deux langues. Réparation normale payée puis activation, même UUID de cristal ; cristal absent/incompatible garde son propre motif, cristal dormant garde l'éveil.
4. Configuration bosses sur monde isolé, seuils0.85/0.15 et réserve60 : trois phases aux fractions prévues, dépenses réelles et régénération plafonnée. Save/restart d'une réserve non pleine sans recharge gratuite ; baisse du plafond40 ne doit pas rendre opaque une ancienne réserve60. Paire inversée/non finie corrigée ensemble ; aucun changement des récompenses±25.
5. Réutiliser les anciens cas verts pour leurs portées inchangées ; ne pas relancer les douze combats uniquement pour une traduction ou le tutoriel. Nouveau binaire/hash à identifier avant toute attribution de preuve à ce lot.

## Limites

Code non compilé/non exécuté à cette écriture. Géométrie fixe des structures, quelques durées historiques et équilibre en aventure continue ne sont pas déclarés réglés. La liste de validations globales P0–P7 reste entière : solo, deux sockets, six voyages, sauvegardes/protections/charge et appréciation des nouveaux assets/audio.
