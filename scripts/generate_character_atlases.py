"""Original UV-authored boss costumes; no sampled or external artwork.

128px atlas contract: head 0,0; torso 16,16; limbs 40,16 / 0,32;
cloth 64,32; metal 0,64; cloak 64,64; helmet 0,96;
hardware 96,0; relics 96,96; neutral visor 112,0.
"""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce/textures/entity'
# Cloth, plate, trim, skin/mask, illumination. Distinct planetary costumes.
PALETTES = {
 'ilum_guardian': ('b7ccd2','658f9e','dfede6','a6b4af','62dafa'),
 'ilum_frost_lord': ('222c49','637993','c0d9eb','35475c','b3d9ff'),
 'tatooine_wandering_knight': ('b49b72','746957','e3c88a','b88c69','f6cf67'),
 'tatooine_desert_exile': ('5c4138','89735c','ca9a6b','31272d','ee7663'),
 'endor_nature_keeper': ('3c624f','796d47','b5c77a','b98e75','a1e2a2'),
 'endor_night_assassin': ('252d3b','454954','997778','6a6066','ef6a87'),
 'mustafar_ruins_protector': ('57575d','7c838c','d7b478','b1937d','f2af68'),
 'mustafar_flame_lord': ('39282c','3c3a43','c4864c','3a2f38','ff7849'),
 'dagobah_force_hermit': ('777c62','5d6e63','bdba91','aa937b','8ce0d4'),
 'dagobah_illusion_master': ('444060','5f647f','a6a1cb','67728a','bea6fa'),
 'jedha_temple_guardian': ('d5c9a9','bba46d','f2e3b4','ac8a72','d0b1fa'),
 'jedha_relic_lord': ('352e46','64566a','b9965d','524150','d89cff'),
}

def rgb(value): return tuple(bytes.fromhex(value))
def shade(color,n): return tuple(max(0,min(255,c+n)) for c in color)

def weave(image,box,color,metal=False):
 for y in range(box[1],box[3]):
  for x in range(box[0],box[2]):
   grain=((x*7+y*13+x*y)%7)-3
   grain += ((y%4)-1)*2 if metal else (-7 if x%6==0 else 2 if (x+y)%2==0 else -2)
   image.putpixel((x,y),shade(color,grain))

def atlas(key,values):
 cloth,plate,trim,skin,light=map(rgb,values)
 image=Image.new('RGB',(128,128),cloth)
 weave(image,(0,0,64,64),cloth)
 weave(image,(64,32,112,64),cloth)
 weave(image,(64,64,112,96),shade(cloth,-9))
 weave(image,(0,64,64,96),plate,True)
 weave(image,(0,96,64,128),plate,True)
 weave(image,(96,0,112,32),(48,49,53),True)
 weave(image,(96,96,128,128),trim,True)
 weave(image,(96,64,112,80),plate,True)
 d=ImageDraw.Draw(image)
 # Vanilla cube UV front: eyes, nose, shadow under brow, separate skin.
 d.rectangle((8,8,15,15),fill=skin)
 d.line((8,8,15,8),fill=shade(skin,-30))
 for x in (10,13):
  d.point((x,11),fill=(28,31,34));d.point((x,12),fill=light if 'lord' in key or 'master' in key else (57,69,67))
 d.line((11,14,13,14),fill=shade(skin,-38))
 # Front torso seams, crossed lapels, layered belt and brass clasp.
 d.line((20,20,24,27,27,20),fill=trim,width=1)
 d.line((24,23,24,28),fill=shade(cloth,-25))
 d.rectangle((16,28,39,30),fill=(44,39,37))
 d.rectangle((23,28,25,30),fill=trim)
 # Shin plates on the front face; soles remain dark.
 d.rectangle((4,39,7,43),fill=plate)
 d.line((4,39,7,39),fill=trim)
 d.rectangle((0,44,15,47),fill=(36,39,42))
 # Etched armour plate, inset channels, brushed rim and restrained wear.
 for y in (67,73,79,85,91):
  d.line((1,y,60,y),fill=shade(plate,-29))
  d.line((1,y+1,60,y+1),fill=shade(plate,24))
 for x in range(3,62,7):
  d.point((x,69),fill=trim);d.point((x,87),fill=trim)
 for x in (66,73,80,87,94,101,108):
  d.line((x,66,x,92),fill=shade(cloth,-24))
 d.line((64,80,109,80),fill=trim)
 d.line((64,81,109,81),fill=shade(trim,-50))
 # Every cape carries an original broken diamond rather than a borrowed sigil.
 d.line((75,70,78,67,81,70,78,74,75,71),fill=trim)
 for x in range(2,61,6):d.point((x,99),fill=trim)
 for y in (100,103):d.line((3,y,30,y),fill=shade(plate,-35))
 d.rectangle((99,100,103,103),outline=trim,fill=light)
 d.rectangle((97,97,102,102),outline=trim,fill=light)
 d.rectangle((96,16,127,31),fill=trim)
 # Dedicated plated face UVs, separated from cloth and helmet trim.
 d.line((97,68,104,68),fill=shade(plate,-30))
 d.line((100,65,100,70),fill=shade(plate,24))
 d.rectangle((112,0,127,15),fill='white')
 return image

def people():
 palettes={
  'jedi':('84775f','d6c498','b48b70'), 'hermit':('667459','b1aa7d','ae9277'),
  'sith':('302f3e','a75a64','b99a84'), 'explorer':('466576','d7b16f','ae8365'),
  'merchant':('805b43','d3b479','b58e73'), 'pilot':('4e667b','e4a866','c59878'),
  'hunter':('4b615c','a9b5a2','ad8267')}
 target=OUT/'people';target.mkdir(parents=True,exist_ok=True)
 for role,values in palettes.items():
  cloth,trim,skin=map(rgb,values)
  im=Image.new('RGB',(64,64),cloth)
  weave(im,(0,0,64,64),cloth)
  weave(im,(0,32,16,64),(64,62,57),True)
  d=ImageDraw.Draw(im)
  d.rectangle((0,0,31,15),fill=skin)
  d.rectangle((8,8,15,9),fill=shade(cloth,-20))
  for x in (10,13):d.point((x,11),fill=(34,38,38))
  d.point((11,13),fill=shade(skin,-23));d.line((11,14,13,14),fill=shade(skin,-36))
  d.line((20,20,24,26,27,20),fill=trim,width=1)
  d.rectangle((16,28,39,30),fill=(47,42,38));d.rectangle((23,28,25,30),fill=trim)
  for x in (4,44):
   d.rectangle((x,26,x+3,31),fill=(46,43,41));d.line((x,26,x+3,26),fill=trim)
  for y in (35,41):
   d.line((0,y,15,y),fill=trim)
  for x in (20,27,34,41):d.line((x,43,x,59),fill=shade(cloth,-22))
  d.line((16,57,51,57),fill=trim)
  if role=='pilot':
   d.rectangle((8,10,15,12),fill=(24,41,50));d.line((9,10,14,10),fill=(130,202,214))
   d.rectangle((21,21,26,24),fill=(34,44,50));d.point((22,22),fill=(123,216,218));d.point((25,22),fill=trim)
  if role=='hunter':d.rectangle((8,13,15,15),fill=cloth)
  im.save(target/f'{role}.png')

def generate():
 OUT.mkdir(parents=True,exist_ok=True)
 for key,palette in PALETTES.items(): atlas(key,palette).save(OUT/f'{key}.png')
 people()

if __name__=='__main__':
 generate()
 print('Authored 12 original 128px boss atlases and 7 full costume UVs; native rendering remains to verify.')
