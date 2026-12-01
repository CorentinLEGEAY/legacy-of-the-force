"""Original flat-shaded kyber meshes for NeoForge's bundled OBJ loader.

Pure geometry generation; existing original project textures are referenced.
Units in the authoring parameters are pixels, OBJ coordinates are block units.
"""
import json
import math
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce'
SHAPES = {
    'blue': [(8, 8, 1.5, 12, 2, 0), (5.7, 8.4, 2, 7, 1.1, -12)],
    'yellow': [(8, 8, 1, 13, 1.5, 0), (10.4, 7.7, 2.5, 6, 1, 14)],
    'green': [(8, 8, 2, 10, 2.2, 0), (5.4, 8.5, 2, 7, 1.2, -15),
              (10.5, 8, 2, 5, 1, 18)],
    'orange': [(8, 8, 2.5, 8, 2.7, 0), (5.4, 8, 2, 6, 1.3, -18),
               (10.7, 7.5, 2, 5, 1.2, 20)],
    'cyan': [(6.9, 8, 1.5, 12, 1.25, -5), (9.5, 8, 2, 10, 1.3, 5)],
    'purple': [(8, 8, 3, 9, 2.6, 0), (5.4, 8, 3, 6, 1.3, -20),
               (10.6, 8, 3, 6, 1.3, 20)],
    'red': [(8, 8, 1, 12, 1.8, -5), (10.1, 7.7, 2.5, 7, 1.2, 17)],
    'white': [(8, 8, 2, 11, 2.4, 0)],
}


class Mesh:
    def __init__(self):
        self.lines = ['# Original Legacy of the Force geometry; no external model input.',
                      'mtllib kyber_facets.mtl', 'o kyber',
                      'vt 0 0', 'vt 0 1', 'vt 1 1', 'vt 1 0', 's off']
        self.vertices = 0
        self.normals = 0

    def face(self, points, material, inside):
        points = list(points)
        a = [points[1][k]-points[0][k] for k in range(3)]
        b = [points[2][k]-points[0][k] for k in range(3)]
        normal = [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]
        center = [sum(p[k] for p in points)/len(points) for k in range(3)]
        if sum(normal[k]*(center[k]-inside[k]) for k in range(3)) < 0:
            points.reverse()
            normal = [-v for v in normal]
        length = math.sqrt(sum(v*v for v in normal))
        start = self.vertices + 1
        for point in points:
            self.lines.append('v ' + ' '.join(f'{v/16:.7f}' for v in point))
        self.vertices += len(points)
        self.normals += 1
        self.lines.append('vn ' + ' '.join(f'{v/length:.7f}' for v in normal))
        self.lines.append('usemtl ' + material)
        self.lines.append('f ' + ' '.join(
            f'{start+i}/{i+1}/{self.normals}' for i in range(len(points))))

    def shard(self, x, z, y, height, radius, tilt):
        angle = math.radians(tilt)

        def place(px, py, pz):
            # Tilt about the foot, preserving a shared cluster origin.
            return (x+px*math.cos(angle)+py*math.sin(angle),
                    y-px*math.sin(angle)+py*math.cos(angle), z+pz)

        inside = place(0, height*.46, 0)
        rings = [[place(radius*math.cos(math.tau*j/6), height*t,
                        radius*.82*math.sin(math.tau*j/6)) for j in range(6)]
                 for t in (.15, .76)]
        bottom, top = place(0, 0, 0), place(radius*.12, height, 0)
        for j in range(6):
            nxt = (j+1) % 6
            material = ('clear', 'natural', 'shadow')[j % 3]
            self.face((bottom, rings[0][nxt], rings[0][j]), 'shadow', inside)
            self.face((rings[0][j], rings[0][nxt], rings[1][nxt], rings[1][j]), material, inside)
            self.face((rings[1][j], rings[1][nxt], top), 'clear', inside)


def generate():
    directory = ASSETS / 'models/item/kyber'
    directory.mkdir(parents=True, exist_ok=True)
    materials = ['# Original facet tones; texture supplied by the item JSON.']
    for name, shade in (('clear', 1), ('natural', .91), ('shadow', .78)):
        materials.extend((f'newmtl {name}', f'Kd {shade} {shade} {shade}',
                          'Ka 0 0 0', 'map_Kd #body', 'd 1', ''))
    (directory / 'kyber_facets.mtl').write_text('\n'.join(materials), encoding='utf-8')
    for color, shapes in SHAPES.items():
        mesh = Mesh()
        for shape in shapes:
            mesh.shard(*shape)
        (directory / f'{color}.obj').write_text('\n'.join(mesh.lines)+'\n', encoding='utf-8')
        model = {
            'loader': 'neoforge:obj', 'model': f'legacyoftheforce:models/item/kyber/{color}.obj',
            'automatic_culling': False, 'shade_quads': True, 'flip_v': True,
            'emissive_ambient': False, 'ambientocclusion': False, 'gui_light': 'side',
            'textures': {'body': f'legacyoftheforce:item/kyber/{color}',
                         'particle': f'legacyoftheforce:item/kyber/{color}'},
            'display': {
                'gui': {'rotation': [20, 225, -12], 'scale': [1.05]*3},
                'ground': {'rotation': [0, 0, 70], 'translation': [0, 2, 0], 'scale': [.45]*3},
                'fixed': {'rotation': [0, 180, 0], 'scale': [.8]*3},
                **{f'{view}_{hand}': {'rotation': [0, sign*45, 0],
                    'translation': [0, 2 if view == 'thirdperson' else 0, 0], 'scale': [.5]*3}
                   for view in ('firstperson', 'thirdperson')
                   for hand, sign in (('righthand', 1), ('lefthand', -1))},
            },
        }
        (ASSETS / f'models/item/crystal_{color}.json').write_text(
            json.dumps(model, indent=2)+'\n', encoding='utf-8')


if __name__ == '__main__':
    generate()
