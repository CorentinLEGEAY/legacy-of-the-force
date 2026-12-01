# Ender — coupures réelles de JVM, 1er décembre2026

**Réussi dans cette portée : retrait natif d’un sabre, interruption du serveur dédié à une frontière précise, puis reprise dans trois nouvelles JVM avec deux vrais clients.** Pas de test IO ni de coupure pendant dépôt dans ce lot. JAR de production inchangé4D0F97603D6C153B991C63C99280EFC92704FB636F91A64C5709CB40258D0B75.

## Reproduction

Source arrêtée v1en2, deux sabres déjà payés par joueur, un en inventaire et un dans son Ender. Les anciens mondes sont conservés ; choisir de nouveaux noms pour répéter.

```powershell
$boundaries = @('BEFORE_DURABLE','CLICK_APPLIED','AFTER_DURABLE')
for ($i=0; $i -lt 3; $i++) {
    $number=$i+1
    ./scripts/test-adventure-preparation.ps1 -Run "v1ec$number" -Mode SaberEnderCrash -PreparationRun v1en2 -TransferStage $boundaries[$i]
    if ($LASTEXITCODE -ne 0) { throw 'Interruption failed' }
    ./scripts/test-adventure-preparation.ps1 -Run "v1er$number" -Mode SaberEnderCheckpointRecover -PreparationRun "v1ec$number"
    if ($LASTEXITCODE -ne 0) { throw 'Recovery failed' }
    python scripts/check-saber-ender-crash.py "v1ec$number" "v1er$number" --source v1en2
    if ($LASTEXITCODE -ne 0) { throw 'Independent verification failed' }
}
```

Les pilotes test seulement ouvrent les vrais menus Ender. Deux acquittements après projection des stocks natifs sont nécessaires ; seul le primaire envoie le clic de retrait, le pair reste témoin. L’observateur de RareEnderCheckpoint enregistre fichier et mémoire, puis suspend le thread serveur15secondes. Le lanceur confirme chemin du monde, PID java.exe, commande serverRun, propriété du port loopback25586 et heure de création postérieure au début du test avant Stop-Process du seul PID confirmé. Aucun kill global de Java, aucune restauration d’image d’inventaire par le pilote.

## Contrôle indépendant

L’oracle vérifie le processus tué et les deux connexions réellement rompues, les sorties0 non forcées des clients, puis trois nouvelles JVM et un arrêt normal du serveur de reprise. Chaque client confirme écran3 dans son journal. Les snapshots sont recoupés avec les playerdata des mondes interrompus et de la source payée ; ni marqueur PASS ni booléen de fixture ne suffit.

BEFORE_DURABLE : fichier et mémoire possèdent encore le sabre dans Ender. CLICK_APPLIED : seul le vivant a retiré le sabre vers le curseur, le fichier conserve la source Ender. AFTER_DURABLE : fichier et vivant possèdent le même curseur externe Slot5 et l’Ender vide. La reprise doit charger exactement cette image durable. À AFTER_DURABLE, seule la récupération native du curseur différé vers le premier emplacement libre est autorisée : pas de retour à une ancienne image ni de copie supplémentaire.

Après reprise, le primaire effectue deux vrais clics (retrait/dépôt ou sélection/dépôt selon le propriétaire récupéré). Six nouvelles observations BEFORE/CLICK/AFTER recoupent la persistance du stock. Même image finale complète, slots compris, composants, quatre UUID de sabres, progression RPG et reçus de mort/coffre. Le témoin reste inchangé. Aucun de ces sabres au sol ni journal de transfert/coffre/mort restant.

## Résultats établis

| Frontière | Coupure/reprise | JVM distinctes du scénario | Résultat indépendant |
|---|---|---|---|
| BEFORE_DURABLE |v1ec1/v1er1|5248,7992,10356,11960,13900,14108|sortie0|
| CLICK_APPLIED |v1ec2/v1er2|4388,5308,7000,14976,15500,19164|sortie0|
| AFTER_DURABLE |v1ec3/v1er3|5892,6908,8896,10844,12184,13912|sortie0|

Les six lanceurs et trois oracles finaux sortent0. Les serveurs coupés sont13900/5308/6908 ; ceux de reprise10356/15500/8896. Les oracles ont aussi été relancés avec égalité exacte de l’image finale possédée, slots compris : trois sorties0.

Compilation des pilotes réussie9s ; build complet40s,138JUnit0échec/erreur/skip relevés dans les XML du même lot. Aucune modification du code de production. Les144GameTests standards précédents ne sont pas annoncés rejoués pour ces seuls pilotes.

Preuves : `.tools/campaign-v1-ender-crash{1,2,3}.log`, `-resume{1,2,3}.log`, `-crash-oracle{1,2,3}.log`, `-crash-build.log`, `.tools/adventure-saberendercrash-*-result.json`, `.tools/adventure-saberendercheckpointrecover-*-result.json`, mondes/profils correspondants et `validation/saber-ender-checkpoint.nbt`. Le serveur interrompu n’a volontairement pas de sortie normale ; seul celui de reprise doit sauvegarder toutes les dimensions et sortir0.

Restent : interruptions de dépôt, IO/stockage indisponible, inventaire plein, cristaux liés ou libres dans ces mêmes campagnes, décès interrompus, autres dimensions et parcours offline. Ce lot ne clôture pas à lui seul P2/P7 ni la V1.
