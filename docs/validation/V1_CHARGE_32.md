# P7 — Mesure de charge à deux sockets et32blocs mobiles

## Mini-plan et fichiers

Références : FORCE-03/04/09, CLIENT-09, CORE-08 et objectif indicatif de performance05 : profiler deux joueurs et32blocs mobiles. Réutiliser les lanceurs natifs finaux et leur pilote de commandes/captures, sans rejouer leurs anciennes campagnes. Fichiers prévus : force/FinalLoadValidation.java, client/FinalRuntimeClientDriver.java, scripts/test-final-runtime.ps1 et run-final-runtime-server.ps1, oracle scripts/check-final-load.py, présent rapport et journal03.

Mode LoadProfile exclusif des voyages/galerie/reprise. Monde neuf, deux vraies sockets non-OP en survie, deux JVM clientes FR/EN1280×720 sur écran3. Fixture initiale déclarée : plateforme, groupe connecté de32terres hors du sol, niveau100 et réserve10000 autorisée par la configuration serveur, régénération0. Aucun autre grant, setter de position/vitesse/progression pendant la mesure. Cette réserve finance le maintien pendant une minute aux coûts normaux ; le scénario ne mesure pas l'équilibrage par défaut100.

Demande group normale du premier client, second observateur ;32UUID de displays serveur et client concordants, mouvements par le regard, une minute de durées natives Minecraft et durée pré/post du tick observée, FPS natifs des clients et débit mural. Restauration par cancel normal,32terres d'origine et zéro projection/bail restants, sauvegardes/arrêts natifs. Seuil indicatif déclaré avant mesure : p95 pré/post50ms et débit au moins18ticks/s ; maximum et pics toujours rapportés. Pas de certification GPU, cent joueurs, nombreux speeders ou gain relatif du cache de rendu.

À cette écriture : préparation seulement, aucun résultat anticipé. Conserver toute tentative rouge et son monde ; ne pas relancer les153JUnit/153GameTests, le solo, voyages ou galerie verts pour cet ajout de harnais.
