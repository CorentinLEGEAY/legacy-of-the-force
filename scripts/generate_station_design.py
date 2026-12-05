"""Authored utility instruments: mechanical assemblies and original 32px instrument graphics.

No external assets, emissive loader, gameplay state or stored decorative equipment.
Run after any historical station generator; the output is deterministic.
"""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]/'src/main/resources/assets/legacyoftheforce'
FACES = ('down', 'up', 'north', 'south', 'west', 'east')
NAMES = ('galactic_terminal', 'saber_workshop', 'speeder_garage', 'crystal_inspector',
         'speeder_charger', 'equipment_display', 'kinetic_receiver')
NS = 'legacyoftheforce:'


def box(a, b, material, rotation=None):
    result = {'from': list(a), 'to': list(b), 'faces': {face: {'texture': '#'+material} for face in FACES}}
    if rotation:
        result['rotation'] = rotation
    return result


def fasteners(parts, y, corners=((2, 2), (13, 2), (2, 13), (13, 13))):
    for x, z in corners:
        parts.append(box((x, y, z), (x+.8, y+.22, z+.8), 'edge'))
        parts.append(box((x+.15, y+.22, z+.32), (x+.65, y+.25, z+.48), 'dark'))


def foot():
    parts = [box((1, 0, 1), (15, .7, 15), 'rubber'), box((1, .7, 1), (15, 1.6, 15), 'edge'),
             box((1.5, 1.6, 1.5), (14.5, 2.5, 14.5), 'dark')]
    fasteners(parts, 2.5)
    return parts


def vents(parts, x, y, z, count=4):
    for index in range(count):
        parts.append(box((x, y+index*.7, z), (x+3.3, y+.3+index*.7, z+.25), 'rubber'))


def panel(parts, rotation=None):
    parts.extend([box((2, 11, 3), (14, 12, 14), 'dark', rotation),
                  box((2.3, 12, 3.3), (13.7, 12.35, 13.7), 'edge', rotation),
                  box((2.8, 12.35, 3.8), (13.2, 12.55, 11.6), 'rubber', rotation)])
    screen = box((3.1, 12.55, 4.1), (12.9, 12.65, 11.3), 'dark', rotation)
    screen['faces']['up'] = {'texture': '#screen', 'uv': [0, 0, 16, 16]}
    parts.append(screen)
    for x in (4, 6, 8, 10):
        parts.append(box((x, 12.35, 12), (x+1.3, 12.65, 13), 'rubber', rotation))


def terminal():
    parts = foot()
    parts.extend([box((5, 2.5, 5), (11, 10.8, 11), 'dark'),
                  box((5.5, 3, 4.7), (10.5, 9.5, 5), 'alloy'),
                  box((4.7, 3.5, 6.5), (5, 9.5, 7.3), 'copper'),
                  box((11, 3.5, 8.7), (11.3, 9.5, 9.5), 'copper')])
    vents(parts, 6.3, 4, 10.8)
    panel(parts, {'origin': [8, 11, 8], 'axis': 'x', 'angle': 22.5})
    return parts


def bench(garage):
    parts = []
    for x in (1, 12.5):
        for z in (1, 12.5):
            parts.extend([box((x, 0, z), (x+2.5, .7, z+2.5), 'rubber'),
                          box((x+.3, .7, z+.3), (x+2.2, 9.7, z+2.2), 'dark')])
    parts.extend([box((1, 4, 1), (15, 8.8, 6), 'dark'), box((1, 8.8, 1), (15, 9.5, 15), 'edge'),
                  box((1.4, 9.5, 1.4), (14.6, 10, 14.6), 'alloy')])
    fasteners(parts, 10)
    for x in (2, 8):
        parts.extend([box((x, 4.7, .8), (x+5, 8.1, 1), 'alloy'),
                      box((x+1.4, 6, .55), (x+3.6, 6.5, .8), 'dark')])
    if garage:
        for x in (4, 11):
            parts.extend([box((x, 10, 4), (x+1, 11.4, 12), 'dark'),
                          box((x+.2, 11.4, 4), (x+.8, 11.7, 12), 'copper')])
        parts.extend([box((2, 10, 12), (3.3, 15, 13.5), 'alloy'),
                      box((12.7, 10, 12), (14, 15, 13.5), 'alloy'),
                      box((2, 14, 12), (14, 15.5, 13.5), 'dark')])
    else:
        parts.extend([box((5, 10, 4), (6.2, 11, 10), 'dark'), box((9.8, 10, 4), (11, 11, 10), 'dark'),
                      box((5, 11, 6.5), (6.5, 11.8, 8), 'rubber'), box((9.5, 11, 6.5), (11, 11.8, 8), 'rubber'),
                      box((2, 10, 12), (3.2, 14, 13.5), 'dark'), box((2, 13, 9.5), (7, 14, 13.5), 'alloy')])
    return parts


def inspector():
    parts = foot()
    parts.extend([box((5.3, 2.5, 5.3), (10.7, 9.8, 10.7), 'dark'),
                  box((4, 9.8, 4), (12, 10.7, 12), 'edge'), box((4.5, 10.7, 4.5), (11.5, 11, 11.5), 'rubber')])
    for x in (3.3, 11.7):
        parts.extend([box((x, 8, 7), (x+1, 14.4, 9), 'alloy'),
                      box((x-.3, 13.2, 6.7), (x+1.3, 14, 9.3), 'copper')])
    parts.append(box((3.3, 14.4, 7), (12.7, 15.4, 9), 'dark'))
    return parts


def charger():
    parts = foot()
    parts.extend([box((4, 2.5, 4), (12, 13, 12), 'dark'), box((4.4, 3, 3.6), (11.6, 11.5, 4), 'alloy'),
                  box((3.5, 3.3, 4.5), (4, 12, 11.5), 'alloy'), box((12, 3.3, 4.5), (12.5, 12, 11.5), 'alloy'),
                  box((5, 13, 5), (11, 13.7, 11), 'edge')])
    for z in (5, 7.5, 10):
        parts.append(box((12.5, 6, z), (13.3, 10, z+.55), 'copper'))
    vents(parts, 6, 4, 11.9, 6)
    return parts


def display():
    parts = foot()
    parts.extend([box((5.5, 2.5, 5.5), (10.5, 7.5, 10.5), 'dark'),
                  box((5, 7.5, 5), (11, 8.5, 11), 'edge'), box((6, 8.5, 6), (10, 9, 10), 'rubber')])
    # Keep the presentation volume around y=.91 clear, as required by EquipmentDisplayRenderer.
    for x, z, w, d in ((5.3, 6.6, .8, 2.8), (9.9, 6.6, .8, 2.8), (6.6, 5.3, 2.8, .8), (6.6, 9.9, 2.8, .8)):
        parts.extend([box((x, 8.5, z), (x+w, 10.5, z+d), 'alloy'),
                      box((x+.12, 10.5, z+.12), (x+w-.12, 11, z+d-.12), 'rubber')])
    return parts


def receiver():
    parts = foot()
    parts.extend([box((2.5, 2.5, 2.5), (13.5, 4, 13.5), 'alloy'),
                  box((4, 4, 4), (12, 4.5, 12), 'rubber')])
    for x, z, w, d in ((3, 3, 1, 10), (12, 3, 1, 10), (4, 3, 8, 1), (4, 12, 8, 1)):
        parts.append(box((x, 4.5, z), (x+w, 5, z+d), 'copper'))
    for x in (3, 12):
        parts.append(box((x, 3, 1.7), (x+1, 4.1, 2.1), 'signal'))
    return parts


def textures():
    directory = ROOT/'textures/block/stations'
    directory.mkdir(parents=True, exist_ok=True)
    for name in NAMES:
        image = Image.new('RGB', (32, 32), (11, 25, 32))
        draw = ImageDraw.Draw(image)
        for x in range(3, 31, 4):
            draw.line((x, 2, x, 29), fill=(20, 45, 54))
        for y in range(3, 31, 4):
            draw.line((2, y, 29, y), fill=(20, 45, 54))
        ink = (117, 200, 206)
        if name == 'galactic_terminal':
            for radius in (5, 11):
                draw.ellipse((16-radius, 16-radius, 16+radius, 16+radius), outline=(52, 110, 125))
            for x, y in ((9, 8), (24, 12), (20, 26), (12, 19), (17, 7), (5, 21)):
                draw.rectangle((x, y, x+1, y+1), fill=ink)
            draw.line((9, 8, 12, 19, 20, 26), fill=(153, 167, 130))
        elif name == 'crystal_inspector':
            draw.polygon(((16, 5), (23, 12), (20, 24), (12, 24), (9, 12)), outline=ink)
            draw.line((16, 5, 16, 24), fill=(66, 122, 141))
        elif name == 'speeder_charger':
            draw.rectangle((5, 7, 26, 25), outline=ink)
            draw.polygon(((18, 8), (11, 17), (16, 17), (13, 24), (22, 14), (17, 14)), outline=ink)
        elif name == 'speeder_garage':
            draw.polygon(((7, 19), (5, 11), (11, 7), (22, 7), (26, 11), (24, 19)), outline=ink)
            draw.line((6, 22, 25, 22), fill=(157, 167, 132))
        else:
            draw.rectangle((6, 6, 25, 25), outline=ink)
            draw.line((10, 16, 22, 16), fill=ink, width=2)
            draw.line((16, 10, 16, 22), fill=ink)
        image.save(directory/(name+'.png'))


def main():
    textures()
    shapes = dict(zip(NAMES, (terminal(), bench(False), bench(True), inspector(), charger(), display(), receiver())))
    for name, parts in shapes.items():
        materials = {key: NS+'item/saber/'+value for key, value in
                     {'alloy': 'alloy', 'edge': 'edge', 'dark': 'gunmetal', 'rubber': 'grip', 'copper': 'copper'}.items()}
        materials.update(screen=NS+'block/stations/'+name, signal=NS+'item/saber/gunmetal', particle=NS+'item/saber/gunmetal')
        if name in ('crystal_inspector', 'speeder_charger'):
            # A static schematic, not a fictional live charge/scan result.
            p = box((5, 6, 3.4), (11, 10, 3.6), 'dark')
            p['faces']['north'] = {'texture': '#screen', 'uv': [0, 0, 16, 16]}
            parts.append(p)
        elif name in ('saber_workshop', 'speeder_garage'):
            p = box((2.3, 5, .47), (5.7, 7.7, .55), 'dark')
            p['faces']['north'] = {'texture': '#screen', 'uv': [0, 0, 16, 16]}
            parts.append(p)
        model = {'parent': 'minecraft:block/block', 'textures': materials, 'elements': parts,
                 'display': {'gui': {'rotation': [25, 225, 0], 'translation': [0, 0, 0], 'scale': [.75, .75, .75]},
                             'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 1, 0], 'scale': [.38]*3},
                             'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 1, 0], 'scale': [.38]*3}}}
        path = ROOT/'models/block'/f'{name}.json'
        path.write_text(json.dumps(model, indent=2)+'\n', encoding='utf-8')
        if name == 'kinetic_receiver':
            active = json.loads(json.dumps(model))
            active['textures']['signal'] = NS+'item/saber/indicator'
            (path.parent/'kinetic_receiver_on.json').write_text(json.dumps(active, indent=2)+'\n', encoding='utf-8')
    print('Authored seven utility stations, eight block models and seven original 32px schematics.')


if __name__ == '__main__':
    main()
