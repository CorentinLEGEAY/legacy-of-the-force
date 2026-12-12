# Page de présentation

Page statique française de **Legacy of the Force**. Ouvrir `index.html` dans un navigateur ; aucun build ni dépendance frontend nécessaire. Pour un aperçu HTTP, depuis la racine du dépôt :

```powershell
python -m http.server 8765 --bind 127.0.0.1 --directory website
```

Puis ouvrir `http://127.0.0.1:8765`. Les sources et assets peuvent également être servis tels quels par un hébergement statique. Aucun déploiement public n'est présumé par ce dossier.

Le sélecteur planétaire est utilisable au clavier (flèches, Home/End). La galerie utilise un dialogue natif, fermable par son bouton ou Échap. Le menu s'adapte aux petits écrans et les animations respectent les préférences de réduction du mouvement. Aucun compte, formulaire, traceur, bibliothèque distante ou police externe.

`assets/captures.json` conserve les empreintes des12captures originales, le profil local source, le PID du client, la dimension et l'écran effectivement observés. Les images proviennent de Minecraft, dans une copie de démonstration ; elles ne certifient pas un nouveau parcours de survie/fabrication. Les collecteurs Java sont uniquement dans `src/gameTest`.

Le téléchargement1.2.0 est explicitement présenté comme aperçu, avec sa limite de validation solo actuelle. La version livrée1.1.0 reste proposée séparément. État de vérification et session : `docs/15_PAGE_PRESENTATION.md`.

`redesign.html` présente séparément les premières captures natives de la refonte1.3 en développement. Les PNG originaux sont copiés sans retouche dans `assets/redesign/` ; leur provenance et leurs SHA-256 sont conservés dans `captures.json` dans ce même dossier. Les limites des portraits figés, prototypes et menus sont explicites ; aucun téléchargement1.3 ni validation finale n'est annoncé. La galerie fonctionne sans JavaScript, avec liens vers les images complètes et mise en page responsive.

Actualisation RG15 :13images, portraits RG14b, moto et vrais écrans RG15b, six architectures version2 cadrées vers leurs entrées RG15c, journal inchangé RG12. `scripts/update_redesign_gallery.py` recopie uniquement les PNG originaux archivés et régénère leurs empreintes ; il ne retouche aucun pixel. La vue Dagobah masquée de RG15b reste dans l'archive de diagnostic et n'est pas publiée dans la galerie.

Actualisation RG19 :15images. Ajout des Duo/Cargo et remplacement des captures du dialogue et du garage par les écrans à quatre modèles et le brouillon Cargo17pièces. Sources natives archivées dans `docs/validation/global-redesign/native-rg19/`. Conduite et deux passagers non certifiés par ces images.

Actualisation RG25 :17images. Deux vues natives à45° montrent les occupants du Duo/Cargo et le HUD de conduite. Les deux scénarios à sockets et leurs relectures exactes ont passé les oracles ; véhicules fournis pour ces essais, pas une fabrication en survie. Provenances : docs/validation/global-redesign/fleet-rg25/.

Actualisation RG35–RG39 : **29 images** dans l'atelier. Portraits des nouveaux costumes et habitants RG35/RG35b ; duels d'Ilum RG37, de Dagobah/Jedha RG38 sur le même candidat `37FEEF60…`, avec le HUD plus étroit. Deux vues de marche version3 RG29 complètent les parcours. Les vues des véhicules et autres écrans conservent leurs sources précédentes. Tous les PNG sont copiés sans retouche depuis les archives ; provenance et SHA256 dans `assets/redesign/captures.json`. La campagne des douze boss et le solo/rechargement sont détaillés dans `docs/validation/global-redesign/BILAN_RG35_RG39.md`.
