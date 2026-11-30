# Ender à deux clients — 30 novembre2026

**Réussi : clics natifs et reprise normale, sans crash simulé ni grant de sabre.** JAR de production inchangé4D0F97603D6C153B991C63C99280EFC92704FB636F91A64C5709CB40258D0B75.

```powershell
./scripts/test-adventure-preparation.ps1 -Run v1en3 -Mode SaberEnder -PreparationRun v1sw2
python scripts/check-saber-ender-network.py v1en3 --source v1sw2
./scripts/test-adventure-preparation.ps1 -Run v1en2 -Mode SaberEnderRecover -PreparationRun v1en3
python scripts/check-saber-ender-network.py v1en2 --source v1en3 --recovery
./scripts/gradle.ps1 build --console=plain
```

Lanceurs et oracles sortie0. v1en3 : serveur22860/clients20692et6160 ; reprise v1en2 : serveur23548/clients21692et6180. Six JVM distinctes, deux sockets survie non-OP, écran3 confirmé dans chaque journal, arrêts0 sans forçage. Nouveaux noms de run obligatoires ; sources copiées après arrêt et verrouillage, mondes précédents conservés.

Deux blocs Ender vides constituent le banc ; les quatre sabres avaient été fabriqués et payés dans v1sw2. Aucun item ajouté ni stock restauré par les pilotes. Chaque acteur déplace l’un de ses deux sabres par clics natifs : inventaire→curseur externe→Ender→curseur→Ender puis ferme. Quatre clics, douze relevés des frontières BEFORE_DURABLE/CLICK_APPLIED/AFTER_DURABLE par joueur. Après reprise, retrait/dépôt du même objet : deux clics/six relevés par joueur.

L’oracle recoupe stocks et UUID des quatre sabres, composants exacts, positions finales, snapshots clients, fichiers joueurs avant/après, régions et progression RPG inchangée. À CLICK_APPLIED, le fichier contient encore l’avant-image et le vivant l’après-image ; à AFTER_DURABLE, fichier et vivant concordent. Les trois frontières conservent exactement le stock possédé dans Inventory+personal_menu+EnderItems. Le curseur externe est enregistré en Slot5, puis vidé après dépôt. Chaque propriétaire retrouve son seul sabre dans son Ender personnel ; aucune identité n’est partagée entre les deux joueurs. Cela ne constitue pas un test de claim/paquet malveillant entre propriétaires.

Les blocs du monde ne contiennent aucun Items de sabre ; seuls les playerdata possèdent le contenu Ender. Aucun sabre de ces quatre identités au sol ni journal de transfert/coffre restant. Les captures des menus sont lisibles par Pillow ; aucune appréciation graphique globale ajoutée.

v1en1 a parcouru les clics mais échoué à l’écriture du rapport final4MiB : répétition inutile des profils complets. Correction du pilote uniquement, agrégats d’items pour relevés intermédiaires, profils complets initiaux/finaux, même budget et mêmes assertions. Échec et monde conservés, aucune modification de production. Build19s/138JUnit0échec/erreur/skip ;144GameTests standards précédents non rejoués pour ce lot de harnais.

Preuves : `.tools/campaign-v1-ender{1,2,3}.log`, `-oracle.log`, `-recovery-oracle.log`, `-build.log`, mondes `run-adventure-v1en{1,2,3}` et profils clients correspondants ; `world/validation/adventure-saberender{recover,}-server.nbt`. Sessions86849/62707/3162/10398 terminées.

Restent : coupure réelle de JVM à ces frontières, IO, menu plein, Q rare depuis Ender, permissions et rejets hostiles, mort avec Ender et reprise hors ligne. Cette preuve ne clôture pas à elle seule P2 ou P7.
