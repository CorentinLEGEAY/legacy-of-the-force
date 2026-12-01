"""Original solid item models for the six planetary crafting materials.

Code-native geometry uses existing project materials, without importing images.
No item IDs, loot, recipes, components or gameplay values are generated here.
"""
import json
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce'
FACES = ('down', 'up', 'north', 'south', 'west', 'east')
TEXTURES = {
    **{name: f'legacyoftheforce:item/saber/{name}' for name in
       ('alloy', 'edge', 'gunmetal', 'grip', 'copper', 'indicator')},
    **{name: f'legacyoftheforce:item/kyber/{name}' for name in
       ('yellow', 'green', 'orange', 'cyan', 'purple', 'ilum_frost_alloy',
        'tatooine_silica', 'endor_resin', 'mustafar_slag', 'dagobah_essence',
        'jedha_relic_dust')},
}


def box(a, b, material, angle=0, origin=(8, 8, 8)):
    # Local, proportional UVs preserve machining scale between small details.
    x, y, z = a
    u, v, w = b
    uv = {'up': [x, z, u, w], 'down': [x, z, u, w],
          'north': [x, 16-v, u, 16-y], 'south': [x, 16-v, u, 16-y],
          'west': [z, 16-v, w, 16-y], 'east': [z, 16-v, w, 16-y]}
    result = {'from': a, 'to': b, 'faces': {
        side: {'texture': '#' + material, 'uv': uv[side]} for side in FACES}}
    if angle:
        result['rotation'] = {'origin': list(origin), 'axis': 'y', 'angle': angle}
    return result


def chamfer(y, height, radius, material):
    # Three disjoint solids relieve the corners without overlapping top faces.
    inset = radius * .72
    return [box([8-radius, y, 8-inset], [8+radius, y+height, 8+inset], material),
            box([8-inset, y, 8-radius], [8+inset, y+height, 8-inset], material),
            box([8-inset, y, 8+inset], [8+inset, y+height, 8+radius], material)]


def alloy():
    # Cast ingot, raised machining lands and recessed identification strip.
    parts = [box([2.6, 4, 5], [13.4, 4.65, 11], 'gunmetal'),
             box([2.1, 4.65, 4.6], [13.9, 6.8, 11.4], 'alloy'),
             box([2.65, 6.8, 5.15], [13.35, 7.3, 10.85], 'edge'),
             box([4.3, 7.3, 6.8], [11.7, 7.42, 9.2], 'ilum_frost_alloy')]
    for x in (3.15, 11.85):
        parts.append(box([x, 4.9, 4.4], [x+1, 6.5, 4.6], 'gunmetal'))
    for x in (5, 6.4, 7.8):
        parts.append(box([x, 7.43, 7.25], [x+.55, 7.5, 8.75], 'gunmetal'))
    return parts


def silica():
    # Wide lidded ore sample cup. Open viewing bands expose packed sand.
    parts = chamfer(2.4, .8, 3.2, 'gunmetal')
    parts += chamfer(3.2, 5.6, 2.85, 'tatooine_silica')
    parts += chamfer(8.8, .45, 3.1, 'edge')
    parts += chamfer(9.25, 1, 3.4, 'alloy')
    parts += chamfer(10.25, .35, 2.8, 'gunmetal')
    for x in (4.7, 10.75):
        parts.append(box([x, 3.2, 7.55], [x+.55, 8.8, 8.45], 'alloy'))
    parts.append(box([7.4, 9.5, 4.55], [8.6, 10, 4.65], 'yellow'))
    return parts


def resin():
    # Three irregular resin nuggets, with bark inclusions and polished faces.
    parts = [box([4, 3, 5.2], [10.5, 6, 10.8], 'endor_resin', 22.5),
             box([4.7, 6, 5.9], [9.6, 8.1, 10], 'green', 22.5),
             box([9.1, 2.5, 7.5], [12.4, 5.6, 10.7], 'endor_resin', -22.5),
             box([3.5, 2.4, 8.5], [6.8, 4, 12], 'endor_resin', -22.5),
             box([5.5, 3.3, 4.9], [6.15, 5.5, 5.2], 'grip', 22.5),
             box([8, 6.8, 7.5], [8.5, 8.25, 8.1], 'copper', 22.5)]
    return parts


def slag():
    # Dense fractured clinker. Restrained cold seams, no fake incandescent light.
    parts = [box([3.6, 2.8, 4.7], [11.8, 6, 11.6], 'mustafar_slag', 22.5),
             box([4.8, 6, 5.7], [10.4, 9.1, 10.2], 'gunmetal', 22.5),
             box([8.9, 3.2, 8.1], [12.5, 6.5, 11.4], 'mustafar_slag', -22.5),
             box([5.7, 9.1, 6.5], [8.8, 10, 9], 'mustafar_slag', 22.5),
             box([5.1, 4.1, 4.5], [5.55, 6.1, 4.72], 'copper', 22.5),
             box([7, 6.05, 5.45], [9.4, 6.3, 5.72], 'orange', 22.5)]
    return parts


def essence():
    # Tall sealed flask with a visible cyan reservoir and protective rails.
    parts = chamfer(1.5, .7, 2.3, 'gunmetal')
    parts += chamfer(2.2, .4, 2.6, 'edge')
    parts += chamfer(2.6, 6.6, 2, 'dagobah_essence')
    parts += chamfer(9.2, .6, 2.5, 'alloy')
    parts += chamfer(9.8, 1.5, 1.5, 'gunmetal')
    parts += chamfer(11.3, .7, 1.9, 'copper')
    for z in (5.7, 9.85):
        parts.append(box([7.7, 2.6, z], [8.3, 9.2, z+.45], 'alloy'))
    for y in (4, 5.2, 6.4):
        parts.append(box([6.7, y, 5.97], [7.3, y+.14, 6.1], 'edge'))
    parts.append(box([7.3, 11.3, 6], [8.7, 11.8, 6.12], 'cyan'))
    return parts


def relic_dust():
    # Shallow conservation casket; an inset sample sits behind the metal rim.
    parts = [box([3.5, 2.5, 4.5], [12.5, 3.2, 11.5], 'gunmetal'),
             box([4, 3.2, 5], [12, 4.3, 11], 'jedha_relic_dust')]
    for a, b in (([3.5, 3.2, 4.5], [12.5, 5, 5]),
                 ([3.5, 3.2, 11], [12.5, 5, 11.5]),
                 ([3.5, 3.2, 5], [4, 5, 11]),
                 ([12, 3.2, 5], [12.5, 5, 11])):
        parts.append(box(a, b, 'alloy'))
    for x in (4, 11.1):
        parts.append(box([x, 4.2, 4.2], [x+.9, 5.3, 5.5], 'copper'))
    parts += [box([6.7, 4.3, 6.5], [8.5, 4.7, 8], 'purple', 22.5),
              box([8.8, 4.3, 8.2], [10.1, 4.55, 9.5], 'edge', -22.5)]
    return parts


def generate():
    for name, builder in (('ilum_frost_alloy', alloy), ('tatooine_silica', silica),
                          ('endor_resin', resin), ('mustafar_slag', slag),
                          ('dagobah_essence', essence), ('jedha_relic_dust', relic_dust)):
        elements = builder()
        used = {face['texture'][1:] for element in elements for face in element['faces'].values()}
        model = {'gui_light': 'side',
                 'textures': {**{key: TEXTURES[key] for key in sorted(used)}, 'particle': TEXTURES[name]},
                 'elements': elements, 'display': {
                     'gui': {'rotation': [27, 225, -10], 'translation': [0, 1, 0], 'scale': [1.05]*3},
                     'ground': {'translation': [0, 2, 0], 'scale': [.45]*3},
                     'fixed': {'rotation': [0, 180, 0], 'scale': [.75]*3},
                     **{f'{view}_{hand}': {'rotation': [0, sign*45, 0],
                         'translation': [0, 1.5, 0], 'scale': [.65]*3}
                        for view in ('firstperson', 'thirdperson')
                        for hand, sign in (('righthand', 1), ('lefthand', -1))}}}
        (ASSETS / f'models/item/{name}.json').write_text(
            json.dumps(model, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    generate()
