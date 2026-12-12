# RG25 — portées, HUD et arrêt numérique

12 décembre2026. Candidat A94127DC203E9FF5CE08A3D26B8313970DDB667CBC1116771706F9FAACDB55A9. Build final179JUnit verts, comparaison exacte de1766fichiers du JAR avec les sorties préparées,250classes de harnais exclues. Delta brut avec9FC04E… conservé : deux langues, classes de combat, HUD et SpeederMotion avec ses classes de records (numéros de lignes de debug également changés). Aucun nouveau format de plan/état/paquet.

Le runner standard de run-gametest-rg25 a passé178GameTests avec l’arrêt numérique déjà corrigé ; sa première exécution build reste rouge sur une assertion JUnit distinguant +0/-0 de déplacement. Cette assertion a été corrigée à une égalité numérique avec delta zéro ; la vitesse de stockage reste exigée strictement+0. Les179JUnit finaux incluent ensuite le contrôle des portées directes contre rayons de zones et les deux postures par phase. Les logs rouges et XML initial sont conservés.

Les dernières modifications de portée des boss et du HUD ne sont pas déclarées validées graphiquement ou par douze combats sur la foi du runner standard. Les campagnes dédiées/flotte/relecture suivantes doivent les exercer. Les matrices RG22e/RG24m et flottes RG23/RG24 restent des tentatives historiques, partiellement rouges ; ne pas les additionner pour annoncer un candidat global vert.
