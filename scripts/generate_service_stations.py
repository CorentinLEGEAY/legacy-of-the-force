"""Original mechanical station geometry; shared authored materials, no external assets."""
from pathlib import Path
import json
ROOT=Path(__file__).resolve().parents[1]/'src/main/resources'
ASSETS=ROOT/'assets/legacyoftheforce'
def save(path,value):path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def box(a,b,texture):return {'from':a,'to':b,'faces':{side:{'texture':'#'+texture} for side in ['up','down','north','south','east','west']}}
for name in ['crystal_inspector','speeder_charger']:
    parts=[box([1,0,1],[15,2,15],'metal'),box([2,2,2],[14,3,14],'dark')]
    if name=='crystal_inspector':
        parts += [box([5,3,5],[11,8,11],'metal'),box([3,8,3],[13,9,13],'metal')]
        for x,z in [(3,3),(11,3),(3,11),(11,11)]:parts +=[box([x,9,z],[x+2,13,z+2],'copper')]
        parts +=[box([5,8,5],[11,9.3,11],'copper')]
        recipe={'type':'minecraft:crafting_shaped','pattern':[' G ','CQC','III'],'key':{'G':{'item':'minecraft:glass'},'C':{'item':'minecraft:copper_ingot'},'Q':{'item':'minecraft:quartz'},'I':{'item':'minecraft:iron_ingot'}},'result':{'id':'legacyoftheforce:'+name,'count':1}}
    else:
        parts +=[box([3,3,4],[13,13,12],'metal'),box([4,13,3],[12,15,13],'metal'),box([5,8,3],[11,12,4],'copper')]
        for y in range(4,12,2):parts +=[box([2.5,y,5],[3.5,y+1,11],'copper'),box([12.5,y,5],[13.5,y+1,11],'copper')]
        parts +=[box([6,9,2.7],[10,11,3.2],'light')]
        recipe={'type':'minecraft:crafting_shaped','pattern':['CRC','IFI','III'],'key':{'C':{'item':'minecraft:copper_ingot'},'R':{'item':'minecraft:redstone'},'I':{'item':'minecraft:iron_ingot'},'F':{'item':'minecraft:furnace'}},'result':{'id':'legacyoftheforce:'+name,'count':1}}
    model={'parent':'minecraft:block/block','textures':{'metal':'legacyoftheforce:item/saber/gunmetal','dark':'legacyoftheforce:item/saber/gunmetal','copper':'legacyoftheforce:item/saber/copper','light':'minecraft:block/sea_lantern','particle':'legacyoftheforce:item/saber/gunmetal'},'elements':parts}
    save(ASSETS/'models/block'/f'{name}.json',model);save(ASSETS/'models/item'/f'{name}.json',{'parent':'legacyoftheforce:block/'+name});save(ASSETS/'blockstates'/f'{name}.json',{'variants':{'':{'model':'legacyoftheforce:block/'+name}}})
    save(ROOT/'data/legacyoftheforce/recipe'/f'{name}.json',recipe)
    save(ROOT/'data/legacyoftheforce/loot_table/blocks'/f'{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'legacyoftheforce:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
path=ROOT/'data/minecraft/tags/block/mineable/pickaxe.json';tag=json.loads(path.read_text(encoding='utf-8')) if path.exists() else {'replace':False,'values':[]}
for name in ['crystal_inspector','speeder_charger']:
    if 'legacyoftheforce:'+name not in tag['values']:tag['values'].append('legacyoftheforce:'+name)
save(path,tag)
for locale in ['fr_fr','en_us']:
    fr=locale=='fr_fr';path=ASSETS/'lang'/f'{locale}.json';values=json.loads(path.read_text(encoding='utf-8'))
    values.update({'block.legacyoftheforce.crystal_inspector':'Analyseur de cristal' if fr else 'Crystal inspection stand','block.legacyoftheforce.speeder_charger':'Borne de recharge' if fr else 'Speeder charging station','crystal.legacyoftheforce.inspector_heading':'Analyse du cristal tenu — il reste dans votre inventaire.' if fr else 'Held crystal analysis — it remains in your inventory.','crystal.legacyoftheforce.inspector_hint':'Tenez un cristal ou un sabre contenant un cristal pour examiner ses propriétés.' if fr else 'Hold a crystal or a saber containing one to inspect its properties.','crystal.legacyoftheforce.inspector_invalid':'Aucun cristal valide à examiner ; objet conservé.' if fr else 'No valid crystal to inspect; item retained.'})
    save(path,values)

# Full-height mechanical receiver supports the real block in the cell directly above.
name='kinetic_receiver'
base=[box([0,0,0],[16,3,16],'metal'),box([2,3,2],[14,13,14],'metal'),box([0,13,0],[16,16,16],'metal')]
for x,z in [(0,0),(13,0),(0,13),(13,13)]:base.append(box([x,3,z],[x+3,13,z+3],'copper'))
for powered in [False,True]:
    parts=list(base)
    parts.append(box([5,6,1.8],[11,10,2.1],'light' if powered else 'dark'))
    if powered:parts +=[box([7,10,1.5],[9,12,2.2],'light')]
    save(ASSETS/'models/block'/f'{name}{"_on" if powered else ""}.json',{'parent':'minecraft:block/block','textures':{'metal':'legacyoftheforce:item/saber/gunmetal','dark':'legacyoftheforce:item/saber/gunmetal','copper':'legacyoftheforce:item/saber/copper','light':'minecraft:block/sea_lantern','particle':'legacyoftheforce:item/saber/gunmetal'},'elements':parts})
save(ASSETS/'models/item'/f'{name}.json',{'parent':'legacyoftheforce:block/'+name})
save(ASSETS/'blockstates'/f'{name}.json',{'variants':{'powered=false':{'model':'legacyoftheforce:block/'+name},'powered=true':{'model':'legacyoftheforce:block/'+name+'_on'}}})
save(ROOT/'data/legacyoftheforce/recipe'/f'{name}.json',{'type':'minecraft:crafting_shaped','pattern':['CQC','IRI','III'],'key':{'C':{'item':'minecraft:copper_ingot'},'Q':{'item':'minecraft:quartz'},'I':{'item':'minecraft:iron_ingot'},'R':{'item':'minecraft:redstone'}},'result':{'id':'legacyoftheforce:'+name,'count':1}})
save(ROOT/'data/legacyoftheforce/loot_table/blocks'/f'{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'legacyoftheforce:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
path=ROOT/'data/minecraft/tags/block/mineable/pickaxe.json';tag=json.loads(path.read_text(encoding='utf-8'))
if 'legacyoftheforce:'+name not in tag['values']:tag['values'].append('legacyoftheforce:'+name)
save(path,tag)
for locale in ['fr_fr','en_us']:
    path=ASSETS/'lang'/f'{locale}.json';values=json.loads(path.read_text(encoding='utf-8'));values['block.legacyoftheforce.kinetic_receiver']='Récepteur cinétique' if locale=='fr_fr' else 'Kinetic receiver';save(path,values)

import runpy
runpy.run_path(str(Path(__file__).with_name('generate_station_design.py')), run_name='__main__')
