"""Original hard-surface item design, baked through the pinned NeoForge OBJ loader.

Runtime material programs/registration live under client. No gameplay definition,
component, recipe or downloaded asset is changed by this generator.
Run after the historical asset generators: this file owns the final visual pass.
OBJ/MTL tint indices follow NeoForge 21.1.265 ObjMaterialLibrary, not a shader pack.
"""
import json
import math
import random
import runpy
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/legacyoftheforce'
MODELS = ASSETS / 'models/item'
OUT = MODELS / 'precision'
SIDES = 24
WRITTEN = {}
MATERIALS = {
    'alloy': (151, 164, 173), 'edge': (210, 220, 225),
    'gunmetal': (43, 51, 59), 'grip': (33, 30, 27),
    'copper': (181, 108, 65), 'indicator': (67, 178, 205),
    'button': (140, 35, 29), 'etch': (176, 183, 184),
    'ceramic': (205, 198, 180), 'pcb': (23, 58, 46),
    'paper': (194, 184, 155), 'ink': (42, 63, 76),
    'blue': (78, 149, 220), 'yellow': (218, 180, 71),
    'green': (77, 171, 113), 'orange': (218, 117, 58),
    'cyan': (79, 181, 194), 'purple': (151, 110, 206),
    'red': (192, 69, 63), 'white': (212, 230, 235),
    'satin': (232, 232, 232), 'polished': (237, 237, 237),
    'oxide': (139, 139, 139), 'enamel': (226, 226, 226),
    'frost': (154, 199, 218), 'resin': (161, 91, 29),
    'slag': (47, 43, 42), 'sand': (176, 147, 100),
    'stone': (154, 142, 116), 'bark': (71, 51, 35),
}
CRYSTALS=('blue','yellow','green','orange','cyan','purple','red','white')
SURFACES={'alloy':(.48,True),'edge':(.22,True),'gunmetal':(.82,True),
          'copper':(.45,True),'etch':(.5,True),'satin':(.4,True),
          'polished':(.14,True),'oxide':(.9,True),'enamel':(.3,False),
          'ceramic':(.38,False),'resin':(.2,False)}


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    text(path,json.dumps(value, ensure_ascii=False, indent=2)+'\n')


def text(path,value):
    if path.exists() and path.read_text(encoding='utf-8')==value:return
    temporary=path.with_name(path.name+'.tmp')
    temporary.write_text(value,encoding='utf-8')
    temporary.replace(path)


class Mesh:
    def __init__(self):
        self.lines = ['# Original LOTF precision hard-surface geometry.',
                      'mtllib precision.mtl', 'o equipment', 's off']
        self.count = 0
        self.faces = 0

    def face(self, points, material, outward, vertex_normals=None):
        points = list(points)
        if vertex_normals is not None:vertex_normals=list(vertex_normals)
        a = [points[1][k]-points[0][k] for k in range(3)]
        b = [points[2][k]-points[0][k] for k in range(3)]
        n = [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]
        if sum(n[k]*outward[k] for k in range(3)) < 0:
            points.reverse()
            n = [-v for v in n]
            if vertex_normals is not None:vertex_normals.reverse()
        length = math.sqrt(sum(v*v for v in n))
        if length < 1e-8:
            raise ValueError('Degenerate authored face')
        # Planar mapping at a stable texel density, rather than stretching one
        # full 128px material onto every screw and every large panel alike.
        axis = max(range(3), key=lambda k: abs(n[k]))
        uv_axes = [k for k in range(3) if k != axis]
        start = self.count+1
        for index,p in enumerate(points):
            self.lines.append('v '+' '.join(f'{v/16:.7f}' for v in p))
            # Keep each face inside its stitched sprite (UV wrap is not an atlas wrap).
            self.lines.append(f'vt {p[uv_axes[0]]/32+.25:.7f} {p[uv_axes[1]]/32+.25:.7f}')
            normal=n if vertex_normals is None else vertex_normals[index]
            magnitude=math.sqrt(sum(v*v for v in normal))
            if magnitude<1e-8:raise ValueError('Degenerate authored vertex normal')
            self.lines.append('vn '+' '.join(f'{v/magnitude:.7f}' for v in normal))
        self.lines.extend(('usemtl '+material,
                           'f '+' '.join(f'{start+i}/{start+i}/{start+i}' for i in range(len(points)))))
        self.count += len(points)
        self.faces += 1

    def box(self, a, b, material='alloy', bevel=.08):
        # Eight-sided cross-section plus relieved top/bottom edges. The outer
        # bounds stay exactly at the authored module envelope.
        x,y,z = a; u,v,w = b
        bevel = min(bevel, (u-x)/6, (v-y)/6, (w-z)/6)
        if min(u-x,v-y,w-z) <= 0:
            raise ValueError('Non-positive box')
        if min(u-x,v-y,w-z)<.22 or bevel<.025:
            for points,normal in (
                ([(x,y,z),(u,y,z),(u,v,z),(x,v,z)],(0,0,-1)),
                ([(x,y,w),(u,y,w),(u,v,w),(x,v,w)],(0,0,1)),
                ([(x,y,z),(x,y,w),(x,v,w),(x,v,z)],(-1,0,0)),
                ([(u,y,z),(u,y,w),(u,v,w),(u,v,z)],(1,0,0)),
                ([(x,y,z),(u,y,z),(u,y,w),(x,y,w)],(0,-1,0)),
                ([(x,v,z),(u,v,z),(u,v,w),(x,v,w)],(0,1,0))):
                self.face(points,material,normal)
            return
        outline = [(x+bevel,z),(u-bevel,z),(u,z+bevel),(u,w-bevel),
                   (u-bevel,w),(x+bevel,w),(x,w-bevel),(x,z+bevel)]
        rings = []
        for height, inset in ((y,bevel),(y+bevel,0),(v-bevel,0),(v,bevel)):
            ring = []
            for px,pz in outline:
                ring.append((px+inset if px<(x+u)/2 else px-inset,
                             height,pz+inset if pz<(z+w)/2 else pz-inset))
            rings.append(ring)
        for first,second in zip(rings,rings[1:]):
            for j in range(8):
                nxt=(j+1)%8
                mid=((first[j][0]+first[nxt][0])/2-(x+u)/2,0,
                     (first[j][2]+first[nxt][2])/2-(z+w)/2)
                if first is rings[0]:mid=(mid[0],-bevel,mid[2])
                elif second is rings[-1]:mid=(mid[0],bevel,mid[2])
                self.face((first[j],first[nxt],second[nxt],second[j]),material,mid)
        for ring,ny in ((rings[0],-1),(rings[-1],1)):
            center=((x+u)/2,ring[0][1],(z+w)/2)
            for j in range(8):self.face((center,ring[j],ring[(j+1)%8]),material,(0,ny,0))

    def lathe(self, profile, material='alloy', x=8, z=8, bore=0, sides=SIDES):
        rings=[[(x+r*math.cos(math.tau*j/sides),y,z+r*math.sin(math.tau*j/sides))
                for j in range(sides)] for y,r in profile]
        for index,(first,second) in enumerate(zip(rings,rings[1:])):
            dy=profile[index+1][0]-profile[index][0]
            dr=profile[index+1][1]-profile[index][1]
            for j in range(sides):
                nxt=(j+1)%sides;angle=math.tau*(j+.5)/sides
                def normal(k):return (math.cos(math.tau*k/sides)*dy,-dr,math.sin(math.tau*k/sides)*dy)
                smooth=None if sides<=8 or material in ('slag','stone','resin','sand','bark','frost') else [normal(j),normal(nxt),normal(nxt),normal(j)]
                self.face((first[j],first[nxt],second[nxt],second[j]),material,
                          (math.cos(angle)*dy,-dr,math.sin(angle)*dy),smooth)
        for index,ny in ((0,-1),(-1,1)):
            y=profile[index][0];outer=rings[index]
            for j in range(sides):
                nxt=(j+1)%sides
                if bore:
                    inner=lambda k:(x+bore*math.cos(math.tau*k/sides),y,z+bore*math.sin(math.tau*k/sides))
                    self.face((outer[j],outer[nxt],inner(nxt),inner(j)),material,(0,ny,0))
                else:self.face(((x,y,z),outer[j],outer[nxt]),material,(0,ny,0))
        if bore:
            lo,hi=profile[0][0],profile[-1][0]
            for j in range(sides):
                nxt=(j+1)%sides
                def p(k,y):return (x+bore*math.cos(math.tau*k/sides),y,z+bore*math.sin(math.tau*k/sides))
                angle=math.tau*(j+.5)/sides
                self.face((p(j,lo),p(j,hi),p(nxt,hi),p(nxt,lo)),'gunmetal',(-math.cos(angle),0,-math.sin(angle)))

    def collar(self,y,height,radius,material='alloy',bore=0,x=8,z=8,sides=SIDES):
        cut=min(.1,height*.25,radius*.08)
        self.lathe([(y,radius-cut),(y+cut,radius),(y+height-cut,radius),(y+height,radius-cut)],material,x,z,bore,sides)

    def screw(self,x,y,z):
        self.collar(y,.12,.17,'edge',x=x,z=z,sides=6)
        self.box((x-.1,y+.12,z-.025),(x+.1,y+.135,z+.025),'gunmetal',.007)

    def extrude_x(self,outline,left,right,material):
        # Convex Y/Z contour: a continuous formed cowl instead of stacked slabs.
        center=(sum(p[0] for p in outline)/len(outline),sum(p[1] for p in outline)/len(outline))
        for j,(y,z) in enumerate(outline):
            u,w=outline[(j+1)%len(outline)]
            self.face(((left,y,z),(right,y,z),(right,u,w),(left,u,w)),material,
                      (0,(y+u)/2-center[0],(z+w)/2-center[1]))
        for x,nx in ((left,-1),(right,1)):
            for j in range(1,len(outline)-1):
                self.face(((x,*outline[0]),(x,*outline[j]),(x,*outline[j+1])),material,(nx,0,0))

    def along_z(self):
        # Rotate the authored Y-axis motor into a rear-facing Z-axis nozzle.
        result=[]
        for line in self.lines:
            if line.startswith(('v ','vn ')):
                tag,*values=line.split();x,y,z=map(float,values)
                values=(x,1-z,y) if tag=='v' else (x,-z,y)
                line=tag+' '+' '.join(f'{v:.7f}' for v in values)
            result.append(line)
        self.lines=result


def materials():
    directory=ASSETS/'textures/item/precision';directory.mkdir(parents=True,exist_ok=True)
    for index,(name,base) in enumerate(MATERIALS.items()):
        rng=random.Random(92031+index)
        image=Image.new('RGBA' if name in CRYSTALS else 'RGB',(128,128))
        for y in range(128):
            for x in range(128):
                grain=rng.uniform(-1.4,1.4)
                if name in ('alloy','edge','gunmetal','copper','etch','satin','polished','oxide'):
                    grain+=2.2*math.sin(y*1.9)+1.4*math.sin(y*.43)+.8*math.sin(x*.09)
                    # Restrained tool marks and a few irregular scratches.
                    if y%37==8 and 13<(x+y*3)%113<43:grain+=6
                elif name=='grip':
                    grain+=3*math.sin((x+y*.3)*.65)+2*math.cos(y*.14)
                    if (y+x//9)%29==0:grain-=7
                elif name=='paper':grain+=rng.uniform(-2,2)+2*math.sin(x*.2)
                elif name in CRYSTALS:
                    # Restrained internal growth planes/inclusions; no repeated
                    # painted emblem pretending to be an optical crystal facet.
                    vein=math.sin(x*.105+y*.037+math.sin(y*.043)*1.3)
                    grain+=8*vein+2*math.cos(y*.16)
                    if abs(vein)<.035 and (x*7+y*3)%23<14:grain+=16
                elif name in ('frost','resin','slag','sand','stone','bark'):
                    grain+=rng.uniform(-5,5)+3*math.sin(x*.31)*math.cos(y*.17)
                    if name=='resin':grain+=8*math.sin(x*.061+y*.047+math.sin(y*.08))
                    elif name=='bark':grain+=6*math.sin(x*.45+math.sin(y*.06))
                    elif name=='slag' and rng.random()<.05:grain-=15
                    elif name=='frost' and (x+y*3)%47==0:grain+=18
                elif name in ('indicator','button'):grain+=3*math.cos(x*.06)
                else:grain+=1.2*math.sin(x*.4)*math.cos(y*.3)
                rgb=tuple(max(0,min(255,round(c+grain))) for c in base)
                image.putpixel((x,y),rgb+(round(222+12*math.sin(x*.105+y*.037)),) if name in CRYSTALS else rgb)
        image.save(directory/(name+'.png'))
        if name in SURFACES:
            roughness,metal=SURFACES[name];surface=image.convert('RGBA')
            for y in range(128):
                for x in range(128):
                    # The custom opaque pass decodes this alpha as roughness,
                    # not transparency. Plain block/particle maps remain RGB.
                    marker=(.8 if metal else .4)+.19*roughness+.0015*math.sin(y*1.9)
                    surface.putpixel((x,y),surface.getpixel((x,y))[:3]+(round(255*marker),))
            surface.save(directory/(name+'_surface.png'))
    # Material keys remain per-model texture references: existing finish overrides
    # can use silver/gold/enamel maps without copying a mesh per finish.
    lines=['# Original LOTF materials. NeoForge 21.1.265 tint-index extension.']
    for name in MATERIALS:
        for tint in (-1,0,1,2):
            key=name if tint==-1 else f'{name}_t{tint}'
            lines += [f'newmtl {key}','Kd 1 1 1','Ka 0 0 0',f'map_Kd #{name}',f'neoforge_TintIndex {tint}','d 1','']
    for name in CRYSTALS:
        for tone,value in (('light',1),('mid',.88),('dark',.69)):
            lines += [f'newmtl {name}_{tone}',f'Kd {value} {value} {value}','Ka 0 0 0',f'map_Kd #{name}','d 1','']
    text(OUT/'precision.mtl','\n'.join(lines))


def saber(name, engraving=0):
    mesh=Mesh();family=name.split('_')[0]
    metal='alloy_t0';edge='edge_t0';dark='gunmetal';copper='copper_t0'
    if family=='pommel':
        r=2.05 if name=='pommel_balanced' else 1.85
        if name=='pommel_cone':mesh.lathe([(.25,.85),(.6,1.35),(1.35,1.75)],metal)
        else:
            mesh.collar(.25,.36,r,edge);mesh.collar(.61,.74,r-.13,dark)
        mesh.collar(1.35,.25,1.65,copper if name=='pommel_connector' else edge)
        for j in range(8):
            a=math.tau*j/8
            mesh.collar(.16,.12,.11,dark,x=8+1.15*math.cos(a),z=8+1.15*math.sin(a),sides=6)
    elif family=='grip':
        mesh.collar(1.6,5.4,1.48,dark)
        mesh.collar(1.6,.38,1.74,edge);mesh.collar(7,.45,1.79,edge)
        count=6 if name=='grip_short' else 9
        for i in range(count):
            radius=1.48+.2*abs(i-4)/4 if name=='grip_curved' else 1.68
            mesh.collar(2.03+i*4.77/count,3.78/count,radius,'grip_t0' if name=='grip_leather' else metal)
        # A real recessed spine and separate inset rails, rather than a square tube.
        for x in (6.98,8.76):mesh.box((x,2.1,6.37),(x+.26,6.82,6.55),dark,.045)
        if name=='grip_engraved' or engraving:
            for y in (2.65,4.35,6.05):mesh.collar(y,.075,1.72,'copper_t0' if name=='grip_engraved' else 'etch_t1')
        if engraving==2:
            for i in range(5):mesh.box((7.7,2.5+i*.72,6.3),(7.81,2.75+i*.72,6.42),'etch_t1',.018)
        if engraving==3:
            for x in (7.5,8.35):mesh.box((x,2.5,6.3),(x+.07,6.25,6.42),'etch_t1',.01)
            for y in (3.2,5.4):mesh.box((7.5,y,6.3),(8.42,y+.07,6.42),'etch_t1',.01)
    elif family=='control':
        mesh.collar(7.45,1.95,1.6,metal)
        mesh.box((7.05,7.65,6.03),(8.95,9.12,6.6),dark,.12)
        mesh.box((7.23,7.88,5.88),(8.13,8.64,6.08),'button',.09)
        mesh.box((8.37,7.92,5.98),(8.62,8.77,6.08),'indicator',.04)
        for x in (7.2,8.65):mesh.screw(x,9.13,6.25)
        if name=='control_trigger':
            mesh.box((9.45,7.6,7.35),(10.25,7.9,8.65),edge)
            mesh.box((10,7.9,7.35),(10.25,9.15,8.65),dark)
        if name=='control_lever':mesh.box((7.3,8.55,5.65),(8.85,8.75,5.98),copper)
    elif family=='neck':
        mesh.collar(9.4,.28,1.76,edge)
        mesh.collar(9.68,1.29,1.21,dark)
        fins=(9.82,10.22,10.62) if name=='neck_basic' else (9.9,10.6) if name=='neck_short' else (9.78,10.03,10.28,10.53,10.78)
        for y in fins:mesh.collar(y,.13,1.6 if name=='neck_long' else 1.42,copper)
        if name=='neck_curved':mesh.box((7.65,9.7,6.4),(8.35,10.95,6.8),edge,.09)
        mesh.collar(10.97,.28,1.72,edge)
    elif family=='emitter':
        mesh.collar(11.25,.44,1.78,metal)
        mesh.collar(11.69,.2,1.87,dark)
        radius=2.35 if name in ('emitter_ring','emitter_flared') else 1.95
        profile=[(11.89,1.84),(12.05,radius),(12.99,radius),(13.17,radius-.16)]
        if name=='emitter_flared':profile=[(11.89,1.55),(12.2,1.7),(12.99,2.35),(13.17,2.35)]
        mesh.lathe(profile,metal,bore=1.02)
        mesh.collar(13.17,.23,radius-.12,edge,bore=1.02)
        mesh.collar(12.4,.13,.93,copper,bore=.65)
        mesh.collar(13.4,.25,.82,dark,bore=.55)
        if name=='emitter_claw':
            for x in (5.8,9.65):
                mesh.box((x,11.86,7.38),(x+.55,15.25,8.62),metal,.11)
        if name=='emitter_guard':
            for x in (2.8,9.8):mesh.box((x,12,7.35),(x+3.4,12.85,8.65),dark,.18)
        if name=='emitter_twin':
            for x in (6.25,9.4):mesh.box((x,11.9,7.4),(x+.35,13.3,8.6),copper)
    elif family=='circuit':
        mesh.box((6,4.4,7.7),(10,11.5,8.15),'pcb',.15)
        for x in (6.22,9.5):
            for y in (4.8,5.4,6,6.6,7.2,7.8,8.4,9,9.6,10.2,10.8):
                mesh.box((x,y,7.58),(x+.22,y+.25,7.7),'copper',.025)
        for y in (5.3,7.5,9.7):
            mesh.box((7.12,y,7.15),(8.88,y+1.12,7.7),'ceramic' if name=='circuit_efficient' else dark,.1)
            mesh.box((7.4,y+.22,7.05),(8.6,y+.37,7.15),'ink',.02)
            for x in (6.6,8.85):
                mesh.box((x,y+.26,7.53),(x+.55,y+.32,7.6),'copper',.01)
                mesh.box((x,y+.3,7.53),(x+.07,y+1.6,7.6),'copper',.01)
        if name=='circuit_power':
            for y in (5,6.1,7.2,8.3,9.4,10.5):mesh.box((5.65,y,7.18),(6.1,y+.45,8.5),'copper',.06)
    else:raise ValueError(name)
    return mesh


def utility(name):
    mesh=Mesh()
    if name=='speeder_energy_cell':
        mesh.collar(2,.7,2.65,'gunmetal');mesh.collar(2.7,7.8,2.35,'ceramic')
        for y in (3.15,9.6):mesh.collar(y,.42,2.53,'copper')
        mesh.collar(10.5,.75,2.65,'alloy');mesh.collar(11.25,.8,1.65,'gunmetal')
        for x in (7.2,8.8):mesh.collar(12.05,.65,.3,'copper',x=x,sides=12)
        for y in (4.5,5.6,6.7,7.8):mesh.box((7.5,y,5.61),(8.5,y+.45,5.77),'indicator',.05)
    elif name=='speeder_repair_kit':
        mesh.box((2.3,3.8,4.1),(13.7,8.3,11.9),'gunmetal',.45)
        mesh.box((2.3,8.3,4.1),(13.7,9.1,11.9),'alloy',.3)
        for x in (3.6,11.4):mesh.box((x,6.9,3.75),(x+1,8.8,4.35),'copper',.14)
        for x in (5.4,10):mesh.box((x,9.1,7.6),(x+.6,10.7,8.4),'grip',.12)
        mesh.box((5.4,10.4,7.6),(10.6,11.1,8.4),'grip',.15)
        for x in (3.3,12.4):
            for z in (5.2,10.8):mesh.screw(x,9.1,z)
    elif name.endswith(('blueprint','coordinates','field_notes')):
        notes=name.endswith('field_notes')
        mesh.box((2.3,3.8,3),(13.7,4.35,13),'grip' if notes else 'gunmetal',.18)
        for i in range(3):mesh.box((2.65,4.35+i*.09,3.3),(13.35,4.42+i*.09,12.7),'paper',.015)
        if notes:
            mesh.box((2.3,4.62,3),(3.1,4.9,13),'bark',.08)
            for z in (4.1,4.8,5.5,6.2,7.8,8.5,9.2,10.6,11.3):
                mesh.box((3.7,4.63,z),(10.5 if z<8 else 12,4.65,z+.055),'ink',.005)
        else:
            for x in (3.3,5.1,6.9,8.7,10.5,12.3):
                mesh.box((x,4.63,4),(x+.035,4.65,12),'ink',.005)
            for z in (4,5.6,7.2,8.8,10.4,12):mesh.box((3.3,4.63,z),(12.3,4.65,z+.035),'ink',.005)
        if name=='speeder_blueprint':
            for x in (5,9.5):mesh.box((x,4.66,6),(x+1.6,4.69,10.5),'ink',.005)
            mesh.box((6.6,4.66,7),(9.5,4.69,9.8),'ink',.005)
        elif name=='saber_blueprint':
            mesh.box((7.2,4.66,5.1),(8.6,4.69,11),'ink',.005)
            for z in (5.6,6.6,9,10):mesh.box((6.7,4.66,z),(9.1,4.69,z+.12),'copper',.005)
        else:
            planet=name.split('_')[0]
            index=('ilum','tatooine','endor','mustafar','dagobah','jedha').index(planet)
            for j in range(3+index%3):
                mesh.collar(4.66,.08,.28,'copper',x=4.8+j*1.5,z=5.1+(j*2+index)%6,sides=8)
        for z in (4.4,11):mesh.box((2.1,4.4,z),(3.1,4.85,z+.55),'copper',.08)
    elif 'holocron' in name:
        mesh.box((4.1,3.1,4.1),(11.9,10.9,11.9),'gunmetal',.45)
        for x in (3.8,11.35):
            for z in (3.8,11.35):mesh.box((x,2.8,z),(x+.85,11.2,z+.85),'copper',.2)
        for y in (2.8,10.4):
            for z in (3.8,11.35):mesh.box((3.8,y,z),(12.2,y+.8,z+.85),'copper',.18)
            for x in (3.8,11.35):mesh.box((x,y,4.65),(x+.85,y+.8,11.35),'copper',.18)
        symbol=0 if name=='ilum_holocron' else ('holocron_ward','holocron_twin','holocron_precision','holocron_momentum').index(name)+1
        for side in (-1,1):
            z=3.92 if side<0 else 11.92
            if symbol==1:
                glyphs=[(5.5,8.9,5,.3),(5.5,5.7,.3,3.2),(10.2,5.7,.3,3.2),(6.1,5,3.8,.3),(7.7,4.5,.6,.7)]
            elif symbol==2:glyphs=[(6.2,4.8,.6,4.5),(9.2,4.8,.6,4.5),(5.5,6.8,5,.3)]
            elif symbol==3:glyphs=[(5.5,6.7,5,.35),(7.8,4.6,.35,4.6),(6.8,5.7,2.4,.3),(6.8,8,2.4,.3)]
            elif symbol==4:glyphs=[(5.5+j*.7,5+j*.65,2.8,.3) for j in range(4)]
            else:glyphs=[(7.7,4.8,.6,4.6),(5.5,6.6,5,.6)]
            for x,y,w,h in glyphs:mesh.box((x,y,z),(x+w,y+h,z+.1),'indicator',.02)
        mesh.collar(11.2,.3,1.3,'edge');mesh.collar(11.5,.4,.7,'indicator')
    elif name.endswith('boss_relic'):
        planet=name.split('_')[0]
        index=('ilum','tatooine','endor','mustafar','dagobah','jedha').index(planet)
        surface=('frost','sand','bark','slag','green','stone')[index]
        metal=('edge','copper','copper','gunmetal','copper','edge')[index]
        mesh.collar(2,.7,3.35,'gunmetal',sides=12)
        mesh.collar(2.7,.5,3.05,metal,sides=12)
        if planet=='endor':mesh.lathe([(3.2,1.9),(4.1,1.4),(8.2,1.6),(11.3,.8)],surface,sides=8)
        elif planet=='mustafar':mesh.lathe([(3.2,2.4),(5.4,2.1),(7.2,2.4),(10.1,.45)],surface,sides=5)
        elif planet=='dagobah':mesh.collar(3.2,6.8,1.65,surface,sides=16)
        elif planet=='tatooine':mesh.lathe([(3.2,2.4),(5.6,2.7),(7.8,1.2),(9.5,1.5)],surface,sides=7)
        else:mesh.lathe([(3.2,2.3),(5.4,1.1),(8.8,1.35),(10.9,.4)],surface,sides=6+index)
        for j in range(3):
            a=math.tau*j/3; x=8+2.2*math.cos(a);z=8+2.2*math.sin(a)
            mesh.collar(3.2,3.4,.4,metal,x=x,z=z,sides=6)
        if planet=='mustafar':
            for y in (4,6.4,8):mesh.box((7.5,y,6.35),(7.7,y+1.1,6.65),'orange',.025)
        elif planet=='jedha':
            for y in (5,6.1,7.2):mesh.box((7.5,y,6.6),(8.5,y+.13,6.8),'copper',.02)
    elif name=='ilum_frost_fragment':
        mesh.lathe([(3,.8),(4.5,2.35),(8.7,2.0),(12.2,.15)],'frost',sides=7)
    elif name=='ilum_frost_alloy':
        mesh.box((2.3,4,4.7),(13.7,7.2,11.3),'alloy',.55)
        mesh.box((4,7.2,6.8),(12,7.24,9.2),'ink',.01)
        for x in (4.8,6.1,7.4):mesh.box((x,7.24,7.2),(x+.35,7.28,8.8),'edge',.01)
    elif name in ('tatooine_silica','dagobah_essence','jedha_relic_dust'):
        tall=name=='dagobah_essence';height=8.5 if tall else 6.2
        radius=2 if tall else 3
        mesh.collar(2,.65,radius+.35,'gunmetal')
        mesh.collar(2.65,height,radius,'sand' if name=='tatooine_silica' else 'cyan' if tall else 'stone')
        for x in (8-radius-.25,8+radius-.15):
            mesh.box((x,2.65,7.7),(x+.4,2.65+height,8.3),'alloy',.06)
        mesh.collar(2.65+height,.5,radius+.3,'edge')
        mesh.collar(3.15+height,.75,radius*.8,'gunmetal')
        mesh.collar(3.9+height,.25,radius*.7,'copper')
        for y in (4,5.1,6.2):mesh.box((7.2,y,7.9-radius),(7.7,y+.1,8.1-radius),'ink',.01)
    elif name in ('endor_resin','mustafar_slag'):
        mesh.lathe([(2,1.3),(3,3.8),(6.1,3.3),(8.6,1.7),(9,.5)],'resin' if name=='endor_resin' else 'slag',sides=7)
        mesh.lathe([(2.2,.4),(3.3,1.5),(5.5,.7),(5.9,.15)],'grip',x=11.2,z=9.6,sides=5)
    else:raise ValueError(name)
    return mesh


def module(name,pattern=0):
    m=Mesh();paint='alloy_t0';edge='edge_t1';light='indicator_t2'
    if name.startswith(('engine_','thruster_')):
        high=name in ('engine_high_power','thruster_cryo')
        radius=3.9 if high else 3.2
        m.collar(2,1.1,radius+.35,'gunmetal');m.collar(3.1,6.4,radius,paint)
        fins=(3.5,5.4,7.3) if name=='engine_racer' else (3.5,4.25,5,5.75,6.5,7.25,8) if high else (3.5,4.6,5.7,6.8,7.9)
        fin_material='edge_t1' if name=='thruster_cryo' else 'copper'
        for y in fins:m.collar(y,.32,radius+.48,fin_material)
        m.collar(9.5,1.25,radius+.35,edge)
        m.lathe([(10.75,radius),(12.2,radius-.6),(14.6,radius-.3)],'gunmetal',bore=radius-1.1)
        m.collar(14.6,.35,radius-.3,edge,bore=radius-1.1)
        m.collar(12.5,.25,radius-1.2,light,bore=radius-1.65)
        if name=='thruster_vector':
            for x in (4.4,11):m.box((x,10.7,7.45),(x+.6,14.4,8.55),edge,.1)
        if name=='engine_high_power':
            for x in (3.4,11.9):m.box((x,4.1,7),(x+.7,8.7,9),paint,.15)
        m.along_z()
        for x in (3.1,11.7):m.box((x,2.2,3),(x+1.2,4.1,13),edge,.18)
        # Two bolted saddles actually meet the lowest cylindrical housing.
        for z in (4,10.5):
            m.box((3.1,4.1,z),(12.9,5.15,z+1),edge,.16)
            for x in (3.7,12.3):m.screw(x,5.15,z+.5)
    elif name=='battery_small':
        m.box((3.6,2.2,3.6),(12.4,11.8,12.4),'gunmetal',.45)
        for x in (5.4,10.6):
            for z in (5.4,10.6):m.collar(3,8.4,1.65,paint,x=x,z=z,sides=16)
        m.box((3.3,11.8,3.3),(12.7,12.7,12.7),edge,.3)
        for x in (6,10):m.collar(12.7,.7,.5,'copper',x=x)
        for y in (5,6.5,8):m.box((6.8,y,3.3),(9.2,y+.45,3.65),light,.05)
    elif name.startswith('stabilizer_'):
        m.collar(2.4,.6,4.4,'gunmetal')
        m.collar(3,1.1,4,paint);m.collar(4.1,.4,4.4,edge)
        m.collar(4.5,1.4,3.3,'copper',bore=2)
        m.collar(5.9,.6,4,edge,bore=2.5)
        m.collar(6.5,1.3,2.6,'gunmetal',bore=1.6)
        m.collar(7.8,.5,2.7,light,bore=2)
        for x in (2.8,11.9):m.box((x,2.3,6.4),(x+1.3,8.8,9.6),paint,.16)
        if name=='stabilizer_gyro':
            ring=Mesh();ring.collar(6.7,.6,3.8,edge,bore=3.1);ring.along_z()
            # Merge indices through authored faces, not a second render pass.
            offset=m.count
            for line in ring.lines:
                if line.startswith(('v ','vt ','vn ','usemtl ')):m.lines.append(line)
                elif line.startswith('f '):
                    refs=['/'.join(str(int(v)+offset) for v in ref.split('/')) for ref in line.split()[1:]]
                    m.lines.append('f '+' '.join(refs))
            m.count+=ring.count;m.faces+=ring.faces
        else:
            for y in (4.5,5.05,5.6):m.collar(y,.23,3.6,'copper',bore=2)
    elif name=='circuit_energy':
        m.box((2.5,3.2,2.5),(13.5,3.8,13.5),'pcb',.25)
        for x in (4,7.3,10.6):
            for z in (4,8):
                m.box((x,3.8,z),(x+1.8,5.3,z+2.4),'gunmetal',.12)
                m.box((x+.3,5.3,z+.5),(x+1.5,5.34,z+.65),'ceramic',.01)
        for x in (3,12.5):
            for z in (3,12.5):m.screw(x,3.8,z)
    elif name in ('chassis_light','chassis_forest','body_cowling','armor_plate','cargo_crate'):
        if name=='cargo_crate':
            m.box((2.2,2,2.2),(13.8,11.8,13.8),paint,.55)
            m.box((2,11.8,2),(14,12.6,14),edge,.3)
            for x in (3,12):m.box((x,2,1.9),(x+.8,12,2.3),'gunmetal',.1)
        else:
            m.box((.7,4,.7),(15.3,6.8,15.3),paint,.45)
            for x in (1.1,13.8):m.box((x,3.3,1.3),(x+1.1,7.4,14.7),'gunmetal',.2)
            if name=='chassis_forest':
                m.box((2,6.8,2),(14,8.4,14),paint,.5)
                for x in (1.3,13.7):
                    for z in (2.3,12.7):m.box((x,7.4,z),(x+1,11.3,z+1),edge,.16)
                    m.box((x,10.4,2.3),(x+1,11.3,13.7),edge,.16)
            if name=='body_cowling':
                m.extrude_x([(6.8,1.8),(7.7,1.8),(10,5.4),(8.2,14.2),(6.8,14.2)],2,14,paint)
                for x in (4.5,6.3,8.1,9.9):
                    m.extrude_x([(9.15,9.7),(9.27,9.7),(8.7,12.5),(8.58,12.5)],x,x+.65,'gunmetal')
            for x in (2.8,13.2):
                for z in (2.8,13.2):m.screw(x,8.4 if name in ('chassis_forest','body_cowling') else 6.8,z)
            if pattern:
                y=8.41 if name in ('chassis_forest','body_cowling') else 6.81
                if pattern==1:
                    for x in (5,10):m.box((x,y,3),(x+.65,y+.025,13),'etch_t1',.005)
                elif pattern==2:
                    for j in range(5):
                        spread=(4-j)*.55
                        for x in (7.7-spread,7.7+spread):m.box((x,y,4+j*1.6),(x+.6,y+.025,4.7+j*1.6),'etch_t1',.005)
                else:
                    for x in (5,10):m.box((x,y,3),(x+.18,y+.025,13),'etch_t1',.005)
                    for z in (5,8,11):m.box((5,y,z),(10.18,y+.025,z+.18),'etch_t1',.005)
    else:raise ValueError(name)
    return m


def crystal(color,shapes):
    mesh=Mesh()
    for x,z,y,height,radius,tilt in shapes:
        angle=math.radians(tilt);sides=10
        def place(px,py,pz):
            return (x+px*math.cos(angle)+py*math.sin(angle),
                    y-px*math.sin(angle)+py*math.cos(angle),z+pz)
        # Additional shoulder facets catch the native directional light. The
        # outer contour stays distinct between the eight original families.
        rings=[]
        for t,r in ((.12,.72),(.26,1),(.72,.96),(.83,.74)):
            rings.append([place(radius*r*math.cos(math.tau*j/sides),height*t,
                                radius*r*.82*math.sin(math.tau*j/sides)) for j in range(sides)])
        foot=place(0,0,0);tip=place(radius*.13,height,0)
        for j in range(sides):
            nxt=(j+1)%sides;a=math.tau*(j+.5)/sides
            outward=(math.cos(a),0,math.sin(a))
            mesh.face((foot,rings[0][j],rings[0][nxt]),color+'_dark',(outward[0],-.5,outward[2]))
            for first,second in zip(rings,rings[1:]):
                mesh.face((first[j],first[nxt],second[nxt],second[j]),
                          color+'_'+('light','mid','dark')[j%3],outward)
            mesh.face((rings[-1][j],rings[-1][nxt],tip),color+'_light',(outward[0],.5,outward[2]))
    return mesh


def model(name,mesh,source,mesh_name=None):
    mesh_name=(mesh_name or name).replace('/','_')
    path=OUT/(mesh_name+'.obj')
    data='\n'.join(mesh.lines)+'\n'
    if mesh_name in WRITTEN:
        if WRITTEN[mesh_name]!=data:raise ValueError('Two different geometries share a mesh name: '+mesh_name)
    else:
        text(path,data)
        WRITTEN[mesh_name]=data
    textures={k:'legacyoftheforce:item/precision/'+k for k in MATERIALS}
    # Preserve the selected original finish, using monochrome finish maps for
    # tint multiplication. Non-finish source materials receive the new library.
    for key,value in source.get('textures',{}).items():
        if '/finish/' in value:
            finish_material=value.rsplit('/',1)[1].removesuffix('_surface')
            textures[key]='legacyoftheforce:item/precision/'+finish_material
    if name.startswith('saber_finish/'):
        _,finish,_=name.rsplit('_',2)
        if int(finish):
            surface='oxide' if finish=='2' else 'enamel' if finish=='5' else 'satin'
            for key in ('alloy','copper','grip'):textures[key]='legacyoftheforce:item/precision/'+surface
            textures['edge']='legacyoftheforce:item/precision/polished'
    particle=textures['alloy']
    crystal_color=name.removeprefix('crystal_')
    is_crystal=crystal_color in CRYSTALS
    if is_crystal:particle=textures[crystal_color]
    elif name in ('ilum_frost_fragment','endor_resin','mustafar_slag','tatooine_silica'):
        particle=textures[{'ilum_frost_fragment':'frost','endor_resin':'resin','mustafar_slag':'slag','tatooine_silica':'sand'}[name]]
    for key,value in textures.items():
        if value.rsplit('/',1)[1] in SURFACES:textures[key]=value+'_surface'
    textures['particle']=particle
    display=source.get('display',{})
    utility_view=(name in ('speeder_energy_cell','speeder_repair_kit','ilum_frost_fragment','ilum_frost_alloy',
                          'tatooine_silica','dagobah_essence','jedha_relic_dust','endor_resin','mustafar_slag')
                  or name.endswith(('blueprint','coordinates','field_notes','boss_relic')) or 'holocron' in name)
    if utility_view:
        display={'gui':{'rotation':[22,225,-12],'translation':[0,-.7,0],'scale':[1.05]*3},
                 'ground':{'translation':[0,2,0],'scale':[.45]*3},
                 'fixed':{'rotation':[0,180,0],'scale':[.8]*3}}
    if name.startswith(('emitter_','grip_','control_','neck_','circuit_','pommel_','saber_finish/')):
        # ItemDisplayContext.NONE stays at the assembly anchor. Other contexts
        # center the loose component, so a neck does not float above the hand.
        shift=display.get('gui',{}).get('translation',[0,0,0])[1]
        display=dict(display)
        display['ground']={'translation':[0,2+shift*.4,0],'scale':[.4]*3}
        display['fixed']={'rotation':[0,180,0],'translation':[0,shift,0],'scale':[.85]*3}
        for hand,sign in (('righthand',1),('lefthand',-1)):
            display['firstperson_'+hand]={'rotation':[0,sign*55,-sign*15],
                                         'translation':[sign*1,shift*.75,0],'scale':[.75]*3}
            display['thirdperson_'+hand]={'rotation':[0,sign*90,0],
                                         'translation':[0,2+shift*.6,0],'scale':[.6]*3}
    elif utility_view:
        for hand,sign in (('righthand',1),('lefthand',-1)):
            display['firstperson_'+hand]={'rotation':[0,sign*45,-sign*12],
                                         'translation':[0,0,0],'scale':[.65]*3}
            display['thirdperson_'+hand]={'rotation':[0,sign*90,0],
                                         'translation':[0,2,0],'scale':[.45]*3}
    result={'loader':'neoforge:obj','model':f'legacyoftheforce:models/item/precision/{mesh_name}.obj',
            'automatic_culling':False,'shade_quads':True,'flip_v':True,'emissive_ambient':False,
            'ambientocclusion':False,'gui_light':'side','textures':textures,'display':display}
    result['render_type']='legacyoftheforce:precision_crystal' if is_crystal or name=='ilum_frost_fragment' else 'legacyoftheforce:precision_metal'
    if source.get('overrides'):result['overrides']=source['overrides']
    write(MODELS/(name+'.json'),result)
    return mesh.faces


def generate():
    WRITTEN.clear()
    OUT.mkdir(parents=True,exist_ok=True);materials()
    report={}
    parts=sorted((ROOT/'src/main/resources/data/legacyoftheforce/saber_parts').glob('*.json'))
    for part in parts:
        source=json.loads((MODELS/(part.stem+'.json')).read_text(encoding='utf-8'))
        report[part.stem]=model(part.stem,saber(part.stem),source)
    for path in sorted((MODELS/'saber_finish').glob('*.json')):
        base,finish,engraving=path.stem.rsplit('_',2)
        source=json.loads(path.read_text(encoding='utf-8'))
        report['saber_finish/'+path.stem]=model('saber_finish/'+path.stem,saber(base,int(engraving)),source,base+'_e'+engraving)
    for name in ('speeder_energy_cell','speeder_repair_kit'):
        report[name]=model(name,utility(name),json.loads((MODELS/(name+'.json')).read_text(encoding='utf-8')))
    for path in sorted(MODELS.glob('*.json')):
        name=path.stem
        if name.endswith(('blueprint','coordinates','field_notes','boss_relic')) or 'holocron' in name or name=='ilum_frost_fragment':
            report[name]=model(name,utility(name),json.loads(path.read_text(encoding='utf-8')))
    for name in ('ilum_frost_alloy','tatooine_silica','endor_resin','mustafar_slag','dagobah_essence','jedha_relic_dust'):
        report[name]=model(name,utility(name),json.loads((MODELS/(name+'.json')).read_text(encoding='utf-8')))
    shapes=runpy.run_path(str(ROOT/'scripts/generate_faceted_kyber_models.py'))['SHAPES']
    for color,shape in shapes.items():
        name='crystal_'+color
        source=json.loads((MODELS/(name+'.json')).read_text(encoding='utf-8'))
        report[name]=model(name,crystal(color,shape),source)
    for definition in sorted((ROOT/'src/main/resources/data/legacyoftheforce/speeder_modules').glob('*.json')):
        name=definition.stem;path=MODELS/(name+'.json')
        if name in ('seat_pilot','seat_passenger','lamp_module'):
            # Preserve the already fitted seat envelope and the lamp emission
            # metadata while upgrading their shared material surface.
            source=json.loads(path.read_text(encoding='utf-8'))
            for key in MATERIALS:
                if key in source.get('textures',{}):source['textures'][key]='legacyoftheforce:item/precision/'+key
            write(path,source)
            continue
        report[name]=model(name,module(name),json.loads(path.read_text(encoding='utf-8')))
        for variant in sorted((MODELS/'speeder_style').glob(name+'_pattern_*.json')):
            pattern=int(variant.stem.rsplit('_',1)[1])
            report['speeder_style/'+variant.stem]=model('speeder_style/'+variant.stem,module(name,pattern),json.loads(variant.read_text(encoding='utf-8')))
    # Block-items keep the same placed geometry; bring their metal/rubber
    # surfaces into the equipment material family instead of changing hitboxes.
    for path in sorted((ASSETS/'models/block').rglob('*.json')):
        value=json.loads(path.read_text(encoding='utf-8'));changed=False
        for key,texture in value.get('textures',{}).items():
            if texture.startswith('legacyoftheforce:item/saber/') and texture.rsplit('/',1)[1] in MATERIALS:
                value['textures'][key]='legacyoftheforce:item/precision/'+texture.rsplit('/',1)[1];changed=True
        if changed:write(path,value)
    for path in sorted((MODELS/'speeder_style').glob('lamp_*.json')):
        value=json.loads(path.read_text(encoding='utf-8'))
        for key,texture in value.get('textures',{}).items():
            if texture.startswith('legacyoftheforce:item/saber/') and texture.rsplit('/',1)[1] in MATERIALS:
                value['textures'][key]='legacyoftheforce:item/precision/'+texture.rsplit('/',1)[1]
        write(path,value)
    # Cuboid seats/lamps and block-items use the same material response without
    # replacing their fitted geometry or changing the placed block render layer.
    for path in sorted(MODELS.rglob('*.json')):
        value=json.loads(path.read_text(encoding='utf-8'));parent=value.get('parent','')
        if value.get('loader')=='neoforge:obj':continue
        if parent.startswith('legacyoftheforce:item/crystal_'):
            value['render_type']='legacyoftheforce:precision_crystal';write(path,value);continue
        if parent.startswith('legacyoftheforce:block/'):
            block_path=ASSETS/'models'/('block/'+parent.rsplit('/',1)[1]+'.json')
            if not block_path.exists():continue
            parent_value=json.loads(block_path.read_text(encoding='utf-8'))
            if not any('/precision/' in texture for texture in parent_value.get('textures',{}).values()):continue
            textures=dict(parent_value.get('textures',{}));textures.update(value.get('textures',{}))
        elif value.get('elements') and any('/precision/' in texture for texture in value.get('textures',{}).values()):
            textures=dict(value['textures'])
        else:continue
        for key,texture in textures.items():
            base=texture.rsplit('/',1)[1].removesuffix('_surface')
            if key!='particle' and '/precision/' in texture and base in SURFACES:
                textures[key]='legacyoftheforce:item/precision/'+base+'_surface'
        value['textures']=textures;value['render_type']='legacyoftheforce:precision_metal';write(path,value)
    shader_definitions()
    # Keep authoring reports outside the runtime model namespace.
    (OUT/'design_manifest.json').unlink(missing_ok=True)
    write(ROOT/'docs/validation/ITEMS_REDESIGN_DEVELOPMENT.json',{'schemaVersion':1,'generator':'scripts/generate_realistic_items.py',
          'purpose':'Geometry inventory, not native visual validation','sides':SIDES,
          'materialCount':len(MATERIALS),'roughnessSurfaceTextures':len(SURFACES),
          'meshCount':len(WRITTEN),'facesByModel':report})
    print(f'Authored {len(report)} detailed item/finish models; native visual verification pending.')


def shader_definitions():
    identity=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]
    uniforms=[{'name':name,'type':kind,'count':len(values),'values':values} for name,kind,values in (
        ('ModelViewMat','matrix4x4',identity),('ProjMat','matrix4x4',identity),
        ('ColorModulator','float',[1,1,1,1]),('Light0_Direction','float',[0,0,1]),
        ('Light1_Direction','float',[0,1,0]),('FogStart','float',[0]),('FogEnd','float',[1]),
        ('FogColor','float',[0,0,0,0]),('FogShape','int',[0]),('MaterialHighlights','float',[.65]))]
    for name in ('metal','crystal'):
        write(ASSETS/f'shaders/core/precision_{name}.json',{
            'vertex':'legacyoftheforce:precision_item','fragment':'legacyoftheforce:precision_'+name,
            'attributes':['Position','Color','UV0','UV1','UV2','Normal'],
            'samplers':[{'name':'Sampler'+str(i)} for i in range(3)],'uniforms':uniforms})


if __name__=='__main__':generate()
