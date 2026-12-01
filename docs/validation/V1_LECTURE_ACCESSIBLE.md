# Journal, profil et dialogues — développement regroupé

## Écart confirmé et intégration

CLIENT-01/06/07 et QUEST-07 demandent une lecture accessible dans les petites fenêtres. Le journal et le profil ne proposaient que deux boutons de page ; les paragraphes des dialogues étaient dessinés sans limite de hauteur, donc pouvaient empiéter sur les choix en faible résolution ou avec un texte long.

`ReadOnlyTextPane` est un widget client commun : texte multiligne mis en cache, scissor, barre de position, focus visible, molette, flèches haut/bas, Page Up/Down, Home/End et narration des lignes visibles avec leur position. Les boutons de pages conservent leurs symboles et obtiennent un nom narré et une infobulle FR/EN. Tab permet d’atteindre le panneau ; le reste de la navigation reste natif.

- Journal : filtres/statuts existants conservés, remise en tête au changement de filtre, position conservée au redimensionnement.
- Profil : mêmes valeurs projetées et capacités, même accès au journal/arbre/pratique ; position mémorisée entre les onglets et au redimensionnement.
- Dialogue : réputation, coût, contenu et avertissement facultatif dans une zone défilante ; les choix/confirmations restent en dessous. Changement de page remet en tête, redimensionnement de la même page conserve la position. Les choix envoient les mêmes identifiants au même menu serveur.

Le panneau ne possède aucun slot, aucun accès réseau et aucune logique de récompense. Lire, défiler ou narrer ne déclenche jamais une confirmation de troc ou d’aide. Aucun format de sauvegarde/protocole ne change. Les classes restent dans `client`.

API inspectée sur le JAR fusionné NeoForge21.1.265 de ce dépôt : signatures de `AbstractWidget`, `Screen`, `NarrationElementOutput`, `NarratedElementType` et `GuiGraphics`, plus l’usage existant du Builder de boutons dans SaberWorkshopScreen. Cette lecture n’est pas une compilation.

## Vérification différée dans la campagne globale

Aucun test, compilation ni lancement d’instance pour ce lot, selon la consigne de développement groupé. Procédure à exécuter avec le prochain binaire, en solo puis deux clients non-OP sur écran3 :

1. Journal avec suffisamment d’indices pour dépasser une page : molette dans/hors du panneau, flèches après focus par Tab/clic, pages et début/fin. Tous les textes doivent être atteignables ; les filtres repartent en tête et la fermeture reste accessible. Tester aussi journal vide et une seule ligne.
2. Profil rempli : défilement, bascule arbre/pratique/profil et retour ; position restaurée/clampée, pas de déblocage de talent lors des touches de lecture. Projections après synchro/reconnexion à comparer avec les fichiers serveur.
3. Sept rôles de PNJ, branches disponibles et confirmations d’aide/troc : textes longs FR/EN et toutes les lignes de prix lisibles ; boutons visibles et séparés du texte. Défiler ne modifie aucun stock ni réputation. Seule la confirmation payée existante peut les changer.
4. Fenêtres GUI320×180,320×240 et16:9 : focus, Tab/Shift+Tab, molette de trackpad, Page Up/Down, Home/End, redimensionnement au milieu puis fin de texte. Pas de rendu au-dessus des choix ou de la barre d’onglets. Ouvrir des tooltips et changer de langue/recharger les ressources.
5. Narrateur activé : titre, plage de lignes, texte de la page et instructions audibles ; boutons de pages nommés. Écoute humaine nécessaire : la présence d’un callback ne certifie pas l’expérience vocale.
6. Recouper inventaires, identité des rares, énergie, XP, alignement, réputation et reçus avant/après lecture seule. Dédié sans chargement de classes client. Les anciennes preuves fv1ui1 précèdent ce changement et ne le valident pas.
