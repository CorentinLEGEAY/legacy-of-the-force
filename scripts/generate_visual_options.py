"""Original steady cosmetic sprites and client accessibility labels, reproducible without media downloads."""
import json, math
from pathlib import Path
from PIL import Image
ROOT=Path(__file__).resolve().parents[1]/'src/main/resources/assets/legacyoftheforce'
for name,wake in [('force_arc',False),('speeder_wake',True)]:
    sprite=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            dx=(x-7.5)/7.5;dy=(y-7.5)/7.5
            distance=math.hypot(dx,dy) if wake else max(abs(dx)*.45,abs(dy))*1.15
            alpha=round(255*max(0,1-distance)**2)
            if not wake and abs(dx+dy*.25)>.23:alpha=0
            sprite.putpixel((x,y),(235,247,255,alpha))
    path=ROOT/'textures/particle'/f'{name}.png';path.parent.mkdir(parents=True,exist_ok=True);sprite.save(path)
    path=ROOT/'particles'/f'{name}.json';path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps({'textures':[f'legacyoftheforce:{name}']},indent=2)+'\n',encoding='utf-8')
FR={'engine_volume':'Volume moteur : %s %%','title':'Image et accessibilité','profile':'Profil : %s','profile_vanilla':'Vanilla','profile_enhanced':'Amélioré','profile_cinematic':'Cinématographique','motion':'Animation réduite : %s','contrast':'Contraste / repères daltoniens : %s','hud':'HUD du mod : %s','atmosphere':'Brumes planétaires : %s','density':'Particules cosmétiques : %s %%','halo':'Halo des lames : %s %%','detail':'Détails des speeders jusqu’à %s blocs','vanilla_accessibility':'Sous-titres, narration et secousse (Minecraft)','help':'Options locales, sans effet sur les dégâts ou les collisions. Le profil module densité et distance de détails. Les indications de danger restent visibles. Tab/Entrée pour naviguer.','page':'Page %s','previous':'Page précédente','next':'Page suivante'}
EN={'engine_volume':'Engine volume: %s %%','title':'Graphics and accessibility','profile':'Profile: %s','profile_vanilla':'Vanilla','profile_enhanced':'Enhanced','profile_cinematic':'Cinematic','motion':'Reduced animation: %s','contrast':'Contrast / color-blind cues: %s','hud':'Mod HUD: %s','atmosphere':'Planet atmosphere: %s','density':'Cosmetic particles: %s %%','halo':'Blade halo: %s %%','detail':'Speeder detail up to %s blocks','vanilla_accessibility':'Subtitles, narration and camera tilt (Minecraft)','help':'Local options do not change damage or collisions. The profile scales density and detail distance. Danger indicators remain visible. Navigate with Tab/Enter.','page':'Page %s','previous':'Previous page','next':'Next page'}
for locale,labels in [('fr_fr',FR),('en_us',EN)]:
    path=ROOT/'lang'/f'{locale}.json';values=json.loads(path.read_text(encoding='utf-8'))
    values.update({'visual.legacyoftheforce.'+key:value for key,value in labels.items()})
    path.write_text(json.dumps(values,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

PREVIEW_FR={'open':'Aperçu 3D','title':'Aperçu du plan — lecture seule','help':'Glisser : orbite · Molette : zoom · Flèches : rotation · Début : réinitialiser · Échap : retour. Croix blanche : centre de masse ; flèches jaunes : propulsion.','left':'Gauche','right':'Droite','up':'Haut','down':'Bas','out':'Zoom −','in':'Zoom +','reset':'Réinitialiser','back':'Retour','mass':'Centre de masse du brouillon vide : %s / %s / %s','invalid':'Plan non valide : centre de masse indisponible'}
PREVIEW_EN={'open':'3D preview','title':'Read-only design preview','help':'Drag: orbit · Wheel: zoom · Arrows: rotate · Home: reset · Escape: back. White cross: mass center; yellow arrows: thrust.','left':'Left','right':'Right','up':'Up','down':'Down','out':'Zoom −','in':'Zoom +','reset':'Reset','back':'Back','mass':'Empty draft mass center: %s / %s / %s','invalid':'Invalid design: mass center unavailable'}
for locale,labels in [('fr_fr',PREVIEW_FR),('en_us',PREVIEW_EN)]:
    path=ROOT/'lang'/f'{locale}.json';values=json.loads(path.read_text(encoding='utf-8'))
    values.update({'preview.legacyoftheforce.'+key:value for key,value in labels.items()})
    path.write_text(json.dumps(values,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

NAME_FR={'draft_name':'Nom du brouillon','name_apply':'Valider le nom','name_help':'Modifie le nom du brouillon sur le serveur. Cliquez ensuite Enregistrer pour sauvegarder le plan complet. Aucun matériau inclus.','name_current':'Nom confirmé : %s','name_changed':'Nom du brouillon modifié ; enregistrez le plan.','name_invalid':'Nom : 1–40 caractères, sans contrôle, mise en forme ni espaces aux extrémités.','name_denied':'Nommage refusé : atelier protégé, état indisponible ou inventaire engagé.','save_unavailable':'Enregistrement indisponible ; plan tenu conservé.','save_pending':'Sauvegarde du plan en attente. Reconnectez-vous pour recharger le profil natif.'}
NAME_EN={'draft_name':'Draft name','name_apply':'Apply name','name_help':'Changes the draft name on the server. Then click Save to persist the complete design. No materials are included.','name_current':'Confirmed name: %s','name_changed':'Draft name changed; save the design.','name_invalid':'Name: 1–40 characters, no controls, formatting or leading/trailing whitespace.','name_denied':'Naming refused: protected garage, unavailable state or pending inventory.','save_unavailable':'Save unavailable; held design retained.','save_pending':'Design save is pending. Reconnect to reload the native profile.'}
for locale,labels in [('fr_fr',NAME_FR),('en_us',NAME_EN)]:
    path=ROOT/'lang'/f'{locale}.json';values=json.loads(path.read_text(encoding='utf-8'))
    values.update({'speeder.legacyoftheforce.'+key:value for key,value in labels.items()})
    path.write_text(json.dumps(values,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

import runpy
runpy.run_path(str(Path(__file__).with_name("generate_service_stations.py")))
