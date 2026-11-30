"""Shared saber/loose-kyber transfer labels; legacy translation keys remain stable."""
import json
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]/'src/main/resources/assets/legacyoftheforce/lang'
for locale,fr in [('fr_fr',True),('en_us',False)]:
    path=ROOT/f'{locale}.json';v=json.loads(path.read_text(encoding='utf-8'))
    entries={'transfer_unavailable':'Transfert de l’objet rare indisponible ou trop rapproché ; objet conservé.' if fr else 'Rare item transfer unavailable or too soon; item retained.','transfer_pending':'Transfert de l’objet rare en récupération. Reconnectez-vous dans quelques instants ; si le stockage reste indisponible, faites corriger le serveur.' if fr else 'Rare item transfer is recovering. Reconnect shortly; if storage remains unavailable, have the server storage repaired.','transfer_clear_cursor':'Posez d’abord l’objet tenu par la souris ; objet rare conservé.' if fr else 'Set down the cursor item first; rare item retained.','transfer_close_menu':'Fermez les menus et videz la grille de fabrication ; objet rare conservé.' if fr else 'Close menus and empty the crafting grid; rare item retained.'}
    entries['death_pending']='Les objets du décès attendent leur sauvegarde. Reconnectez-vous dans quelques instants ; si cela persiste, faites vérifier le stockage du serveur.' if fr else 'Death items are awaiting durable storage. Reconnect shortly; if this persists, have the server storage checked.'
    entries['ender_pending']='Sauvegarde du coffre de l’Ender en attente. Reconnectez-vous pour recharger le profil natif.' if fr else 'Ender chest save is pending. Reconnect to reload the native profile.'
    entries['ender_wait']='Transfert Ender refusé ou trop rapproché. Pour jeter une pile ordinaire, placez-la d’abord dans votre inventaire et fermez le coffre.' if fr else 'Ender transfer refused or too soon. To drop an ordinary stack, move it into your inventory and close the chest first.'
    entries['manual_transfer']='Utilisez l’atelier ou un stockage adapté : ce menu ne peut pas transférer cet objet rare.' if fr else 'Use the workshop or supported storage: this menu cannot transfer this rare item.'
    entries['manual_tooltip']='Transferts manuels ; automatismes non pris en charge.' if fr else 'Manual transfers; automation is not supported.'
    for key,value in entries.items():v['saber.legacyoftheforce.'+key]=value
    path.write_text(json.dumps(v,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

import runpy
runpy.run_path(str(Path(__file__).with_name("generate_visual_options.py")))
