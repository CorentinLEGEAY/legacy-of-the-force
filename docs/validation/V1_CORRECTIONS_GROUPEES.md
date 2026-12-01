# Corrections issues de la campagne globale — suivi

Ce fichier distingue un défaut de production, un défaut de banc et une limite de preuve. Les corrections de production restantes doivent être regroupées après la collecte des cas indépendants. Aucun scope P0–P7 n’est retiré pour obtenir un résultat vert.

| Constat | Preuve et portée | État |
|---|---|---|
| Bouton de voyage resté « Go to Ilum » sur Jedha | Capture fv1ui2 ; traduction utilisée sans argument par les six destinations. | Corrigé aac1cf2 : « Voyager »/« Travel », générateur et JAR. |
| Auditeur refusant les fins CRLF de la bibliothèque MTL | Erreur du contrôleur, ressources présentes. | Corrigé aac1cf2 par normalisation de lignes, audit vert. |
| Pilote ne reconnaissant que les autels Ilum | fv1pn102 ne commençait aucun duel, arène Tatooine native présente. | Corrigé aa43062 ; chevalier réellement démarré ensuite. |
| Pilote dans la zone sûre de l’anneau | fv1pn202 attendait le dommage à moins de2,52blocs ; le code de l’attaque épargne cette zone. | Corrigé841c1e4 par marche/recul3,2–3,8 ; dégât SAND_RING confirmé fv1pn302. Aucun changement de portée/dégât. |
| Ancien oracle exigeant une lame allumée même après usure0 | fv1pn302 terminé, conditions0/active0,112/161attaques. SaberData.withCondition éteint normalement à0 ; LIGHT-04/08 prévoit la maintenance. | Oracle planétaire rectifié : conserve sabre/cristal/qualités, exige active si condition>0 et inactif à0, assez d’attaques au coût d’usure configuré. Relecture native verte sans relance ; ancien échec conservé. |
| Retour d’erreur ambigu après circuit usé | État0 natif constaté. Ancienne branche condition0/cannot_activate ambiguë malgré cristal intact. Le clic droit/message n’a pas encore été reproduit dans ce cas. | **Correction codée, non compilée/non testée** : motif maintenance distinct et tooltip FR/EN, générateur synchronisé ; mêmes données/éligibilité. Vérifications reportées à la fin du lot. |
| Toast de tutoriel sur les photos de boss | Images natives des profils neufs : la bulle Look around recouvre la droite de la barre. Le pilote tourne par API, sans accomplir le tutoriel souris. | tutorialStep:none codé pour les futurs profils, non exercé. Les images actuelles ne prouvent pas une barre coupée par le viewport ni une lisibilité générale. Aucun combat relancé pour ce toast. |
| Seuils de phase et plafond d'énergie encore constants | Confirmé dans IlumBossEntity : comparaisons doubles70%/30%, réserve100. Écart de configuration tracé dans04. | **Développement codé, non compilé/non testé** : paire validée ensemble, plafond1–100 compatible schéma existant, défauts inchangés. Procédure V1_DERNIER_LOT_DEVELOPPEMENT.md. Géométrie/durées historiques restent distinctes. |

Le profil JVM de fv1pn202 est une baseline limitée pendant une attente de signature, pas un résultat de forte charge. Voyages payés sur six planètes, aventure continue, solo, charge/protections pertinentes et appréciation visuelle/audio demeurent des gates distinctes.
