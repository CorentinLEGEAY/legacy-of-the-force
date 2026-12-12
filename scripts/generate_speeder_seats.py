"""Original full-width mechanical seating, shared with the complete module generator.

Only the two seat item models are rewritten when invoked directly. No external assets.
The cushion remains at y=7 to match the native passenger attachment contract.
"""
import json
from pathlib import Path


def seat_geometry(box, pilot):
    # One module renders at half scale: 15 model pixels support 0.46875 blocks,
    # matching the seated vanilla player's combined thigh width (8/16 * .9375).
    parts = [
        box([0, 3, 2], [16, 5, 14], 'alloy', True),
        box([.5, 5, 2.5], [15.5, 7, 12], 'grip'),
        box([4.5, 0, 4.5], [11.5, 2, 11.5], 'gunmetal'),
        box([6, 2, 6], [10, 3, 10], 'copper'),
        box([1, 4, 1], [15, 5, 2], 'gunmetal'),
        box([.5, 6.2, 2.4], [15.5, 6.8, 2.6], 'gunmetal'),
    ]
    # A low reclining pilot back reads as vehicle seating. Cushion width and y=7
    # are kept for the actual passenger attachment, rather than moving the rider.
    top = 12.5 if pilot else 15
    back = [box([1, 7, 12.4], [15, 9.5, 14.5], 'alloy', True),
            box([2, 9.5, 12.4], [14, top, 14.5], 'alloy', True),
            box([2, 7.3, 12], [14, 9.5, 12.5], 'grip'),
            box([3, 9.5, 12], [13, top-.5, 12.5], 'grip')]
    for y in (8, 10, 12):
        if y < top-.5:
            back.append(box([3, y, 11.94], [13, y+.14, 12.04], 'gunmetal'))
    for x in (2, 13):
        back.append(box([x, 7, 14.5], [x+1, top-.3, 15.1], 'gunmetal'))
    for part in back:
        part['rotation'] = {'origin': [8, 7, 12.5], 'axis': 'x', 'angle': 22.5}
    parts += back
    for x in (0, 15):
        parts.append(box([x, 7, 5], [x+1, 8.4, 12], 'edge'))
    # Recessed upholstery channels, narrow piped edges and exposed rear ribs.
    for x in (4, 8, 12):
        parts.append(box([x-.08, 6.96, 3], [x+.08, 7, 11.6], 'gunmetal'))
    # Hinge axles and bolted mounting feet make the seat read as an assembled part.
    for x in (0, 14.5):
        parts.append(box([x, 5.2, 11.5], [x+1.5, 6.8, 13.2], 'copper'))
    for x in (1, 14):
        for z in (2.5, 13):
            parts.append(box([x, 4.8, z], [x+.8, 5.3, z+.8], 'edge'))
    if pilot:
        parts += [box([1, 4, .5], [2, 8, 1.5], 'gunmetal'),
                  box([14, 4, .5], [15, 8, 1.5], 'gunmetal'),
                  box([1, 8, .5], [6, 9, 1.5], 'grip'),
                  box([10, 8, .5], [15, 9, 1.5], 'grip'),
                  box([6, 8, .5], [10, 10, 1.5], 'indicator')]
    else:
        for x in (3, 12):
            button = box([x, 10, 11.8], [x+1, 13, 12.05], 'button')
            button['rotation'] = {'origin': [8, 7, 12.5], 'axis': 'x', 'angle': 22.5}
            parts.append(button)
    return parts


def box(start, end, material='alloy', tint=False):
    size = [max(.25, b-a) for a, b in zip(start, end)]
    faces = {}
    for face in ('up', 'down', 'north', 'south', 'east', 'west'):
        w, h = ((size[0], size[2]) if face in ('up', 'down') else
                (size[2], size[1]) if face in ('east', 'west') else (size[0], size[1]))
        faces[face] = {'texture': '#'+material, 'uv': [0, 0, min(16, w), min(16, h)]}
        if tint:
            faces[face]['tintindex'] = 0
    return {'from': start, 'to': end, 'faces': faces}


def main():
    from generate_speeder_style import patch_materials
    folder = Path(__file__).resolve().parents[1]/'src/main/resources/assets/legacyoftheforce/models/item'
    for name in ('seat_pilot', 'seat_passenger'):
        path = folder/f'{name}.json'
        model = json.loads(path.read_text(encoding='utf-8'))
        model['elements'] = seat_geometry(box, name == 'seat_pilot')
        patch_materials(model)
        path.write_text(json.dumps(model, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')


if __name__ == '__main__':
    main()
