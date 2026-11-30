# Matrice native des douze boss — 30 novembre 2026

**Réussie dans la portée `controlled_native_targets_not_natural_players`. P6 et V1 restent non validés globalement.**

Sur base a463ce1, correction du harnais hérité : dimension/autel/structure propres à chaque planète, XP et relique configurés par planète, observation spécifique de phase2 et de signature. Les deux acteurs par combat sont des ServerPlayer embarqués, soignés et replacés par le pilote, avec dégâts contrôlés. Aucun changement de code de production. Cela exerce réellement les contrôleurs et fichiers natifs, sans certifier difficulté, esquive, jeu solo ou deux connexions réseau.

## Reproduction et preuves

```powershell
./scripts/test-bosses.ps1 -Run v1bm3 -AllKinds -BattlesOnly
python scripts/check-boss-matrix.py v1bm3
./scripts/gradle.ps1 build --console=plain
```

Employer un nouveau nom de run pour toute répétition : le lanceur refuse d’écraser un monde existant. Python utilise uniquement sa bibliothèque standard. `-BattlesOnly` omet explicitement les scénarios auxiliaires Ilum de sécurité/reprise ; les anciennes commandes demeurent disponibles.

- v1bm1 : compilation refusée pour import manquant ; corrigé, aucun serveur lancé.
- v1bm2 : les trois premiers combats passent, Exilé du Désert au délai1400ticks. Le pilote frappait le décor avant la libération de SANDSTORM, interrompant l’effet attendu. Correction du pilote : laisser se produire l’effet avant de le contrer ; préserver la signature jusqu’aux dégâts. Monde et échec conservés.
- v1bm3 : **12/12**, serveur PID19492, compilation puis campagne6m13s, arrêt normal, six dimensions sauvegardées, sorties0 du lanceur et du contrôle indépendant. Aucun ERROR dans le journal serveur.
- Build : **138JUnit**, aucun échec/erreur/skip,27s. Les144GameTests standards du lot précédent n’ont pas été rejoués ; ils excluent ces combats dédiés par défaut.

| Planète | Boss Jedi : effet phase2 / signature dommageable | Boss Sith : effet phase2 / signature dommageable | XP personnelle |
|---|---|---|---|
| Ilum | objets d’arène / HEAVY | objets d’arène / NOVA |800|
| Tatooine | déplacement VAULT / CROSSCUT | tempête / SAND_RING |1100|
| Endor | racines / CANOPY_WAVE | double / AMBUSH |1200|
| Mustafar | TERRAIN_SEAL / RUIN_BREAKER | HEAT_POOL / ERUPTION |1500|
| Dagobah | épreuve avec illusions / MIRE_WAVE | dégâts MENTAL_SPIKE / SHADOW_CHORUS |1400|
| Jedha | bouclier et objets / TEMPLE_WAVE | dégâts RELIC_DRAIN / RELIC_STORM |1700|

Les preuves NBT contiennent snapshots natifs du même boss vivant, phases1/2/3, événements de dégâts positifs avec cible/attaque/tick, effets spécifiques et portée contrôlée explicite. Pour les canaux/zones, l’état de l’effet est pris en compte même après le windup.

L’oracle relit indépendamment les six régions et structures générées, leurs bornes/schéma/type et les douze autels. Il recoupe les24profils sauvegardés avec inventaires et RPG de fin, les reçus personnels, XP et alignement±250dixièmes, cooldowns et propriétaires du butin. Chaque groupe collecte une relique propre à sa planète et quatre cellules ; les autels restent vides avec stamp de victoire, l’arène en COOLDOWN. Aucun UUID de boss vaincu, objet temporaire de sa rencontre ni victoire en attente ne subsiste dans les fichiers natifs inspectés. Ce contrôle ne couvre pas tous les autres objets possibles du butin.

Preuves conservées : `run-boss-v1bm3/world/validation/boss-*.nbt`, profils/régions/journaux du même monde ; `.tools/campaign-v1-bossmatrix{1,2,3}.log`, `.tools/boss-v1bm3-server.log`, `.tools/campaign-v1-bossmatrix-oracle.log`, `.tools/campaign-v1-bossmatrix-build.log`. Sessions62984 et52558 terminées, sans client graphique lancé par ce lot.

JAR inchangé : `build/libs/legacyoftheforce-0.1.0-dev.jar`, SHA256 `12BD55D77D3ED5B25E052576E26F8955B0859553C5C613F2C6EE4C38F8B5C8FC`. Le nouveau code appartient uniquement au sourceSet gameTest et aux scripts/docs.

## Validations restantes

Parcours naturel solo et deux clients sur chaque planète, progression complète, contre-stratégies/parades/interruption volontaire des signatures, équilibre et charge. Vérifier rendu/audio et lisibilité des douze boss en clients, puis les transitions mort/dimension/reconnexion/crash. Les anciennes preuves Ilum à deux clients et solo gardent leurs propres binaires et ne sont pas étendues aux dix autres boss par cette matrice.
