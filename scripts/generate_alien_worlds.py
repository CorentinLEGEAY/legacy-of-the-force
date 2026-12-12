"""Original planet lithology, flora and density fields; never edits a saved world.

Run after historical planet asset generators. All randomness is locally seeded.
"""
import copy,json,math,random
from pathlib import Path
from PIL import Image,ImageDraw

ROOT=Path(__file__).resolve().parents[1]/'src/main/resources'
ASSETS=ROOT/'assets/legacyoftheforce';DATA=ROOT/'data/legacyoftheforce';NS='legacyoftheforce:'
PALETTES={
 'ilum_glacier_stone':((57,90,120),'stone'),'ilum_rime':((172,206,221),'ice'),
 'ilum_veined_ice':((63,143,177),'ice'),'ilum_glow_geode':((103,221,242),'plant'),
 'tatooine_dune_crust':((196,141,79),'sand'),'tatooine_strata':((170,91,57),'strata'),
 'tatooine_ochre_rock':((109,62,47),'stone'),'tatooine_desert_spine':((91,123,105),'plant'),
 'endor_forest_humus':((54,69,55),'soil'),'endor_rootstone':((65,89,80),'stone'),
 'endor_redwood':((104,61,48),'bark'),'endor_canopy':((38,83,72),'leaves'),
 'endor_lantern_fern':((94,180,128),'plant'),
 'mustafar_ash_crust':((63,58,68),'soil'),'mustafar_obsidian_strata':((43,40,58),'strata'),
 'mustafar_emberstone':((77,37,35),'ember'),
 'dagobah_peat':((49,57,65),'soil'),'dagobah_rootstone':((55,76,88),'stone'),
 'dagobah_gnarled_wood':((76,73,91),'bark'),'dagobah_canopy':((43,91,102),'leaves'),
 'dagobah_shelf_fungus':((144,111,196),'plant'),
 'jedha_sacred_stone':((191,168,139),'stone'),'jedha_strata':((151,117,99),'strata'),
 'jedha_windstone':((222,198,154),'sand')}
LABELS=['Roche glaciaire d’Ilum','Givre compact d’Ilum','Glace veinée d’Ilum','Géode lumineuse décorative',
 'Croûte des dunes de Tatooine','Grès stratifié de Tatooine','Roche ocre de Tatooine','Épine des dunes',
 'Humus forestier d’Endor','Pierre racinaire d’Endor','Séquoia d’Endor','Canopée d’Endor','Fougère-lanterne d’Endor',
 'Croûte de cendres de Mustafar','Strates obsidiennes de Mustafar','Roche de braise de Mustafar',
 'Tourbe de Dagobah','Pierre racinaire de Dagobah','Bois noueux de Dagobah','Canopée de Dagobah','Champignon-lanterne de Dagobah',
 'Pierre sacrée de Jedha','Grès stratifié de Jedha','Pierre éolienne de Jedha']

def write(path,value):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def tag(registry,name,values):
 path=ROOT/f'data/minecraft/tags/{registry}/{name}.json'
 value=json.loads(path.read_text(encoding='utf-8')) if path.exists() else {'replace':False,'values':[]}
 value['values']=list(dict.fromkeys(value['values']+values));write(path,value)
def texture(name,base,kind):
 rng=random.Random(17519+sum((i+1)*ord(c) for i,c in enumerate(name)))
 image=Image.new('RGBA',(32,32),(0,0,0,0))
 if kind=='plant':
  draw=ImageDraw.Draw(image)
  if 'geode' in name:
   for x,y,w in [(6,11,7),(15,3,7),(23,16,5)]:
    draw.polygon([(x,y+4),(x+w//2,y),(x+w,y+4),(x+w-1,31),(x+1,31)],fill=base+(255,))
    draw.line([(x+w//2,y+2),(x+w//2,30)],fill=(195,243,250,255),width=1)
  elif 'fungus' in name:
   draw.rectangle((14,15,17,31),fill=(83,75,105,255))
   for y,r in [(8,13),(17,10),(24,7)]:
    draw.ellipse((16-r,y,16+r,y+5),fill=base+(255,));draw.line((16-r+2,y+3,16+r-2,y+3),fill=(130,221,216,255))
  else:
   draw.line((16,31,16,4),fill=base+(255,),width=2)
   for y in range(7,29,4):
    r=4+(29-y)//3
    for sign in (-1,1):draw.polygon([(16,y+3),(16+sign*r,y-4),(16+sign*(r-2),y+1)],fill=base+(255,))
   if 'lantern' in name:draw.ellipse((13,2,19,8),fill=(177,230,130,255))
 else:
  for y in range(32):
   for x in range(32):
    grain=rng.uniform(-6,6)+2*math.sin(x*.7+y*.3)
    if kind=='strata':grain+=11*math.sin(y*.53+1.4*math.sin(x*.13))+4*math.sin(y*1.7)
    elif kind=='bark':grain+=13*math.sin(x*.9+math.sin(y*.19))+5*math.sin(x*2.7)
    elif kind=='ice':grain+=7*math.sin(x*.19+y*.4)+(11 if (x+y//3)%19==0 else 0)
    elif kind=='soil':grain+=5*math.sin(x*.5)*math.sin(y*.63)
    elif kind=='sand':grain+=4*math.sin(y*.6+math.sin(x*.2))
    elif kind=='leaves':grain+=13*math.sin(x*.7)*math.cos(y*.6)
    else:grain+=5*math.sin(y*.23+x*.31)
    color=tuple(max(0,min(255,round(c+grain))) for c in base)
    if kind=='ember' and abs(math.sin(x*.17+math.sin(y*.2)))<.08:color=(235,102+int(30*math.sin(y)),35)
    alpha=0 if kind=='leaves' and math.sin(x*.8)*math.cos(y*.7)>.83 else 255
    image.putpixel((x,y),color+(alpha,))
 path=ASSETS/f'textures/block/planets/{name}.png';path.parent.mkdir(parents=True,exist_ok=True);image.save(path)

def materials():
 for name,(color,kind) in PALETTES.items():
  texture(name,color,kind);tex=NS+'block/planets/'+name
  model={'parent':'minecraft:block/cross','textures':{'cross':tex},'render_type':'minecraft:cutout'} if kind=='plant' else {'parent':'minecraft:block/cube_all','textures':{'all':tex}}
  if kind=='leaves':model['render_type']='minecraft:cutout'
  if kind=='bark':
   model={'parent':'minecraft:block/cube_column','textures':{'side':tex,'end':tex}}
   write(ASSETS/f'blockstates/{name}.json',{'variants':{'axis=y':{'model':NS+'block/'+name},'axis=x':{'model':NS+'block/'+name,'x':90,'y':90},'axis=z':{'model':NS+'block/'+name,'x':90}}})
  else:write(ASSETS/f'blockstates/{name}.json',{'variants':{'':{'model':NS+'block/'+name}}})
  write(ASSETS/f'models/block/{name}.json',model)
  write(ASSETS/f'models/item/{name}.json',{'parent':NS+'block/'+name})
  write(DATA/f'loot_table/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':NS+name}], 'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
 stone=[NS+n for n,(_,k) in PALETTES.items() if k in ('stone','ice','strata','ember')]
 tag('block','mineable/pickaxe',stone);tag('block','base_stone_overworld',[NS+n for n in ('ilum_glacier_stone','endor_rootstone','dagobah_rootstone','jedha_sacred_stone','tatooine_ochre_rock','mustafar_obsidian_strata')])
 tag('block','mineable/shovel',[NS+n for n,(_,k) in PALETTES.items() if k in ('sand','soil')])
 for registry in ('block','item'):
  tag(registry,'logs',[NS+'endor_redwood',NS+'dagobah_gnarled_wood']);tag(registry,'logs_that_burn',[NS+'endor_redwood',NS+'dagobah_gnarled_wood'])
  tag(registry,'leaves',[NS+'endor_canopy',NS+'dagobah_canopy'])
 tag('block','mineable/axe',[NS+'endor_redwood',NS+'dagobah_gnarled_wood'])
 tag('block','dirt',[NS+'endor_forest_humus',NS+'dagobah_peat'])
 tag('block','animals_spawnable_on',[NS+'endor_forest_humus'])
 tag('block','wolves_spawnable_on',[NS+'endor_forest_humus'])
 tag('block','sand',[NS+'tatooine_dune_crust'])
 for wood,planks in [('endor_redwood','spruce_planks'),('dagobah_gnarled_wood','mangrove_planks')]:
  write(DATA/f'recipe/{wood}_planks.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':[{'item':NS+wood}],'result':{'id':'minecraft:'+planks,'count':4}})
 for locale in ('fr_fr','en_us'):
  path=ASSETS/f'lang/{locale}.json';values=json.loads(path.read_text(encoding='utf-8'))
  for (name,_),label in zip(PALETTES.items(),LABELS):values['block.'+NS.replace(':','.')+name]=label if locale=='fr_fr' else name.replace('_',' ').title()
  write(path,values)

def binary(kind,a,b):return {'type':'minecraft:'+kind,'argument1':a,'argument2':b}
def add(a,b):return binary('add',a,b)
def mul(a,b):return binary('mul',a,b)
def noise(name,octave,amplitudes,y=0):
 write(DATA/f'worldgen/noise/{name}.json',{'firstOctave':octave,'amplitudes':amplitudes})
 return {'type':'minecraft:noise','noise':NS+name,'xz_scale':1,'y_scale':y}
def grad(a,b,low=1,high=-1):return {'type':'minecraft:y_clamped_gradient','from_y':a,'to_y':b,'from_value':low,'to_value':high}
def block(name):return {'type':'minecraft:block','result_state':{'Name':name}}

def skies():
 colors={'ilum':(156,188,216),'tatooine':(255,209,127),'endor':(170,139,112),
         'mustafar':(172,105,117),'dagobah':(122,156,171),'jedha':(205,174,137)}
 for planet,color in colors.items():
  image=Image.new('RGBA',(128,128),(0,0,0,0))
  for y in range(128):
   for x in range(128):
    nx=(x-63.5)/59;ny=(y-63.5)/59;r2=nx*nx+ny*ny
    if r2>=1:continue
    depth=math.sqrt(1-r2);light=max(.10,.65*depth-.5*nx-.23*ny)
    grain=1+.025*math.sin(x*.71+y*.37)
    if planet=='endor':grain+=.11*math.sin(ny*43+math.sin(nx*3))+.04*math.sin(ny*110)
    else:grain+=.06*math.sin(nx*31)*math.sin(ny*23)+.035*math.cos(nx*73+ny*54)
    if planet=='tatooine':light=.9+.1*depth;grain=1+.035*math.sin(nx*31+ny*38)
    rgb=tuple(max(0,min(255,round(c*light*grain))) for c in color)
    image.putpixel((x,y),rgb+(round(255*min(1,(1-r2)*20)),))
  path=ASSETS/f'textures/environment/{planet}_body.png';path.parent.mkdir(parents=True,exist_ok=True);image.save(path)

def worlds():
 # Values are density amplitudes, not physical block heights. Each router is bounded at both build extremes.
 styles={
  'ilum':(48,192,32,.9,.20,'ilum_glacier_stone',0x789BAE,0x243D69,3,30,9),
  'tatooine':(32,160,32,.85,.23,'tatooine_ochre_rock',0xBA8F76,0x8072A3,5,24,5),
  'endor':(16,176,54,.72,.16,'endor_rootstone',0x456D69,0x6E9DAB,8,24,22),
  'mustafar':(16,176,66,.85,.30,'mustafar_obsidian_strata',0x653F48,0x321D36,3,24,0),
  'dagobah':(16,112,64,.25,.07,'dagobah_rootstone',0x3E626B,0x456174,5,20,24),
  'jedha':(32,192,32,1.05,.20,'jedha_sacred_stone',0xB49D92,0x6D739F,6,26,0)}
 for planet,(lo,hi,sea,macro_amp,detail_amp,rock,fog,sky,chance,height,details) in styles.items():
  source=DATA/f'worldgen/noise_settings/{planet}.json'
  settings=json.loads(source.read_text()) if source.exists() else copy.deepcopy(json.loads((DATA/'worldgen/noise_settings/endor.json').read_text()))
  macro=noise(planet+'_alien_macro',-8,[1,.65,.25]);detail=noise(planet+'_alien_detail',-5,[1,.45,.2])
  folds=noise(planet+'_alien_folds',-6,[1,.4,.15])
  rock_warp=noise(planet+'_alien_rock_warp',-4,[1,.35],y=.75)
  folded={'type':'minecraft:abs','argument':folds}
  ridge={'type':'minecraft:abs','argument':macro}
  shape=add(mul(macro_amp,macro),mul(detail_amp,detail))
  if planet=='ilum':shape=add(add(mul(1.25,ridge),-.45),mul(.23,detail))
  if planet=='mustafar':shape=add(add(mul(1.4,ridge),-.65),mul(.3,detail))
  if planet=='tatooine':
   canyon={'type':'minecraft:range_choice','input':ridge,'min_inclusive':0,'max_exclusive':.11,'when_in_range':-.85,'when_out_of_range':.20}
   shape=add(add(mul(.9,macro),mul(.22,detail)),canyon)
  if planet=='jedha':
   terraces={'type':'minecraft:range_choice','input':detail,'min_inclusive':-.12,'max_exclusive':.18,'when_in_range':.15,'when_out_of_range':mul(.4,detail)}
   shape=add(mul(macro_amp,macro),terraces)
  # A separate middle scale breaks the old smooth hills; the small 3D term
  # forms local shelves/overhangs without replacing the broad planetary silhouette.
  if planet=='ilum':shape=add(shape,add(mul(.22,folded),mul(.14,rock_warp)))
  if planet=='tatooine':shape=add(shape,add(mul(.18,folded),mul(.08,rock_warp)))
  if planet=='endor':shape=add(shape,add(mul(-.20,folded),mul(.08,rock_warp)))
  if planet=='mustafar':shape=add(shape,add(mul(-.18,folded),mul(.12,rock_warp)))
  if planet=='dagobah':shape=add(shape,add(mul(.18,folded),-.08))
  if planet=='jedha':shape=add(shape,add(mul(.12,folded),mul(.16,rock_warp)))
  density=add(grad(lo,hi),shape)
  density=binary('min',binary('max',density,grad(-64,-48,4,-4)),grad(240,272,4,-4))
  settings['noise_router']['initial_density_without_jaggedness']=density
  settings['noise_router']['final_density']=density
  settings['sea_level']=sea;settings['default_fluid']={'Name':'minecraft:lava' if planet=='mustafar' else 'minecraft:water'}
  settings['default_block']={'Name':'minecraft:stone'}
  # Keep the existing surface soil for trees/arrival generators; new native palette is applied after their pass.
  sequence=settings['surface_rule']['sequence'];sequence[-1]=block(NS+rock)
  if planet=='ilum':
   sequence=[sequence[0],{'type':'minecraft:condition','if_true':{'type':'minecraft:stone_depth','offset':2,'add_surface_depth':False,'secondary_depth_range':0,'surface_type':'floor'},'then_run':block('minecraft:snow_block')},block(NS+rock)]
   settings['surface_rule']={'type':'minecraft:sequence','sequence':sequence}
  if planet=='mustafar':
   settings['surface_rule']={'type':'minecraft:sequence','sequence':[sequence[0],{'type':'minecraft:condition','if_true':{'type':'minecraft:stone_depth','offset':1,'add_surface_depth':False,'secondary_depth_range':0,'surface_type':'floor'},'then_run':block('minecraft:basalt')},block(NS+rock)]}
  write(source,settings)
  dimension=DATA/f'dimension/{planet}.json';value=json.loads(dimension.read_text());value['generator']['settings']=NS+planet;write(dimension,value)
  if planet=='mustafar':
   dimension_type=DATA/'dimension_type/mustafar.json';value=json.loads(dimension_type.read_text())
   value['fixed_time']=11000;value['ambient_light']=.16;write(dimension_type,value)
  structure_chance={'ilum':18,'tatooine':12,'endor':10,'mustafar':14,'dagobah':10,'jedha':12}[planet]
  write(DATA/f'worldgen/configured_feature/{planet}_alien_landscape.json',{'type':NS+'alien_landscape','config':{'planet':planet,'landmark_chance':chance,'maximum_height':height,'detail_attempts':details,'structure_chance':structure_chance,'maximum_foundation_depth':8}})
  write(DATA/f'worldgen/placed_feature/{planet}_alien_landscape.json',{'feature':NS+planet+'_alien_landscape','placement':[]})
  for path in (DATA/'worldgen/biome').glob(planet+'_*.json'):
   value=json.loads(path.read_text());value['effects']['fog_color']=fog;value['effects']['sky_color']=sky
   value['effects']['ambient_loop_sound']=NS+'ambience_'+planet
   value['features'][10]=[v for v in value['features'][10] if not v.endswith('_alien_landscape')]+[NS+planet+'_alien_landscape']
   if planet=='dagobah':value['effects'].update(water_color=0x284E58,water_fog_color=0x192F39,grass_color=0x486878,foliage_color=0x357F86)
   if planet=='endor':value['effects'].update(grass_color=0x4A765E,foliage_color=0x356D62)
   write(path,value)

if __name__=='__main__':
 materials();worlds();skies();print('Authored24 planet materials,6 density fields,6 celestial textures and11 biome palettes; native generation/visual verification pending.')
