# Gel du lot consolidé — campagne finale regroupée

## État de développement, pas certification

La cadence demandée par le concepteur est respectée : regrouper les développements puis compiler/tester et corriger à la fin. Les écarts de code confirmés pendant la revue courante sont intégrés ; ce commit fige le lot candidat. Aucun test/build/nouveau processus de jeu pour les cinq lots ci-dessous jusqu'à ce gel. La génération de ressources, les lectures de sources API et la revue du diff ne prouvent pas leur fonctionnement.

| Lot | Sources intégrées | Vérification restante |
|---|---|---|
| 877358d | Phases/énergie de boss configurables, motif de maintenance et tooltip FR/EN du circuit usé. | Compilation, valeurs réelles/chargement TOML et saves, feedback natif sans mutation. |
| b331daf | Deux modèles/atlas originaux Ilum, couche de lame indépendante pour12boss. | Chargement natif, articulation/UV/invisibilité, qualité/profils/reload et coût graphique. |
| 9da78f7 | Bouclier18 utilisant les formes des vrais blocs, apprentissage/contrôles/arbre paginé. | Solo/deux sockets, vrais tirs et refus, ressources/claims/restauration, petites résolutions/charge. |
| f7ed273 | Diagnostic administrateur modulaire en lecture seule. | Permissions, compteurs/timings réels, rate gate/restart et absence de mutation/charge excessive. |
| 42e1ca3 | Archive de modèles personnels plafonnée, save conjointe, chargement/oubli et accès Plans. | Données/IO/crash/reboot/death, privacy/deux clients, conservation des items et UI. |
| Consolidation de ce gel | Engagement7/36 carrés, retry20, recul0,7 et Nova40 en config ; contrôle Force clamp(round(base4×magnitude),0,4). | Défauts inchangés, surcharges effectives et bornées, durées/saves cohérentes. |

Les valeurs carrées évitent une modification des seuils d'approche par arrondi. Le ralentissement Nova0 désactive seulement cet effet, pas le dégât. Le recul configure une nouvelle rencontre sans réécrire les attributs des rencontres sauvegardées. Les caps d'états, la géométrie de structures existantes et les règles±25 ne sont pas modifiés par cette consolidation. Les autres constantes historiques ne sont pas déclarées toutes réglées par ce seul paragraphe.

## Périmètre original maintenu

- P0 : bootstrap/config/réseau/versionnement/transactions et dédié ; protocole6 client/serveur courant.
- P1 : progression1–100, attribution/anti-fermes/alignement, énergie, vrais blocs et mobs, conservation et autorité.
- P2 : pièces/sabres/cristaux/lien et combat, maintenance, ateliers, identité/persistance.
- P3 : plans/construction/conduite/énergie/passagers/cargaison/dégâts/réparation/Force et sauvegardes.
- P4 : boucle Overworld/Ilum/cristal/deux boss/quête/retour/personnalisation, parcours réellement payés.
- P5 :18pouvoirs, groupes jusqu'à32 vrais blocs, états de contrôle, styles/double maniement/rituels et modules/peintures avancés.
- P6 : six dimensions et douze boss distincts, ressources/structures/découvertes/indices, voyages aller-retour et génération persistante.
- P7 : sauvegardes/permissions/requêtes invalides/charge, graphisme/sons originaux/FR-EN/accessibilité, guides/installateur/crédits et JAR installable identifié.

Ce rappel ne certifie pas ces points. Aucun scope n'est remplacé par le dernier petit lot ni par une simple liste de fichiers.

## Campagne à poursuivre après ce gel

1. Une compilation/build/suite unitaire et compilation de tous les harnais, logs et source exacte. Collecter toutes les erreurs de compilation bloquantes, corriger ensemble puis reprendre le même lot.
2. Suite GameTest globale, audit du JAR et serveur installé/save/restart ; nouvelle empreinte SHA256 obligatoire. Les tests de données préparés sont exécutés seulement à cette étape.
3. Parcours intégrés solo/deux sockets pour le delta et les gates manquantes :18pouvoirs/bouclier, archive/diagnostics/protocole6, six voyages payés/retours et aventure, ateliers/garages/découvertes/PNJ/quêtes.
4. Réseau/cycle de vie/protections/IO/crash pertinents pour les nouvelles écritures, droits et entrées ; comparer régions/playerdata/composants/UUID et ressources, garder les essais échoués.
5. Campagne graphique groupée sur écran3 : huit cristaux/six matériaux, modèles Ilum/lames, ateliers/lecture/arbre/archive, FR/EN/profils/tailles ; audio/narration et appréciation humaine explicitement séparés.
6. Charge/profiling/équilibre en conditions représentatives. Un snapshot diagnostic, un JFR d'attente ou une JVM idle ne prouve pas cette charge.
7. Correction groupée des défauts indépendants, puis vérifications affectées. Aucun remplacement d'assertion pour afficher un succès, aucun recommencement complet de cas inchangés sans justification.

## Preuves anciennes et reprise

Le JAR72523F52... est antérieur à tous ces lots ;147JUnit/147GameTests et les campagnes antérieures gardent leur portée sur leur source/binaire. Les six paires de boss possèdent leurs preuves individuelles natives avec deux sockets, équipement/niveau de fixture et placements déclarés, sans voyage au terminal ou aventure continue. La session5542 est TERMINÉE/exit1 à cause du premier oracle Tatooine, déjà relu vert après correction du contrôleur ; manifestes bruts conservés. Aucun client/serveur de cette campagne à relancer. L'agrégateur doit être relu pour ce seul ancien scope, pas comme preuve des nouveaux rendus ou configs.

À l'ouverture : créer un répertoire de campagne neuf avec le commit de ce gel, `git status` et commandes exactes ; `scripts/gradle.ps1 build compileGameTestJava --console=plain`. Ne pas supprimer les mondes pour réutiliser un run ID. Après lancement, reprendre le vrai handle/session et observer son état avant toute relance.

**V1/P0–P7 non validés globalement.** Le gel autorise la campagne finale, il n'autorise ni résultat anticipé ni release1.0.
