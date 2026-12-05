"""Original clamped equipment pedestal; references project materials and vanilla light by ID."""
import json
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]/"src/main/resources"
ASSETS=ROOT/"assets/legacyoftheforce"
NAME="equipment_display"

def write(path,value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

def box(a,b,texture):
    return {"from":a,"to":b,"faces":{side:{"texture":"#"+texture}for side in ["down","up","north","south","west","east"]}}

def main():
    parts=[box([1,0,1],[15,1.2,15],"dark"),box([1.5,1.2,1.5],[14.5,2.1,14.5],"edge"),
           box([2,2.1,2],[14,3,14],"metal"),box([5.5,3,5.5],[10.5,7.5,10.5],"dark"),
           box([5,7.5,5],[11,8.5,11],"edge"),box([6,8.5,6],[10,9,10],"light"),
           box([2,1.25,1.3],[6,2,1.55],"copper"),box([10,1.25,1.3],[14,2,1.55],"copper")]
    for x,z in [(5.3,6.6),(9.9,6.6),(6.6,5.3),(6.6,9.9)]:
        w,d=(.8,2.8)if x in [5.3,9.9] else(2.8,.8)
        parts.extend([box([x,8.5,z],[x+w,10.5,z+d],"metal"),box([x+.12,10.5,z+.12],[x+w-.12,11,z+d-.12],"dark")])
    model={"parent":"minecraft:block/block","textures":{"metal":"legacyoftheforce:item/saber/alloy","edge":"legacyoftheforce:item/saber/edge","dark":"legacyoftheforce:item/saber/gunmetal","copper":"legacyoftheforce:item/saber/copper","light":"minecraft:block/sea_lantern","particle":"legacyoftheforce:item/saber/gunmetal"},"elements":parts}
    write(ASSETS/"models/block"/(NAME+".json"),model)
    write(ASSETS/"models/item"/(NAME+".json"),{"parent":"legacyoftheforce:block/"+NAME})
    write(ASSETS/"blockstates"/(NAME+".json"),{"variants":{"facing="+face:{"model":"legacyoftheforce:block/"+NAME,"y":angle}for face,angle in [("north",0),("east",90),("south",180),("west",270)]}})
    write(ROOT/"data/legacyoftheforce/recipe"/(NAME+".json"),{"type":"minecraft:crafting_shaped","pattern":["IGI","IQI","IRI"],"key":{"I":{"item":"minecraft:iron_ingot"},"G":{"item":"minecraft:glass_pane"},"Q":{"item":"minecraft:quartz"},"R":{"item":"minecraft:redstone"}},"result":{"id":"legacyoftheforce:"+NAME,"count":1}})
    write(ROOT/"data/legacyoftheforce/loot_table/blocks"/(NAME+".json"),{"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"legacyoftheforce:"+NAME}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
    write(ROOT/"data/legacyoftheforce/advancement/recipes/decorations"/(NAME+".json"),{"parent":"minecraft:recipes/root","criteria":{"has_iron":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":["minecraft:iron_ingot"]}]}},"has_the_recipe":{"trigger":"minecraft:recipe_unlocked","conditions":{"recipe":"legacyoftheforce:"+NAME}}},"requirements":[["has_iron","has_the_recipe"]],"rewards":{"recipes":["legacyoftheforce:"+NAME]}})
    path=ROOT/"data/minecraft/tags/block/mineable/pickaxe.json";tag=json.loads(path.read_text(encoding="utf-8"))
    if "legacyoftheforce:"+NAME not in tag["values"]:tag["values"].append("legacyoftheforce:"+NAME)
    write(path,tag)
    texts={
        "block.legacyoftheforce.equipment_display":("Vitrine d’équipement","Equipment display stand"),
        "display.legacyoftheforce.hint":("Le premier emplacement présente un cristal ou un sabre. Accroupi, main vide : examiner. Videz la vitrine avant de la retirer.","The first slot displays a crystal or a saber. Crouch with an empty hand to examine it. Empty the stand before removing it."),
        "display.legacyoftheforce.unavailable":("Vitrine inaccessible : vérifiez droits, curseur et disponibilité des données.","Display unavailable: check access, cursor and stored data."),
        "display.legacyoftheforce.empty_first":("Videz la vitrine avant de la retirer ; son contenu est conservé.","Empty the display before removing it; its contents are retained.")}
    for lang,index in [("fr_fr",0),("en_us",1)]:
        path=ASSETS/"lang"/(lang+".json");values=json.loads(path.read_text(encoding="utf-8"))
        for key,pair in texts.items():values[key]=pair[index]
        write(path,values)

if __name__=="__main__":
    main()
    import runpy
    runpy.run_path(str(Path(__file__).with_name('generate_station_design.py')),run_name='__main__')
