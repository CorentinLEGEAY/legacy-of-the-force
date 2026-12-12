"""Authored 64px cloth/armour atlases and neutral blade material; no source images.

UV zones follow IlumBossModel. Deterministic woven cloth, brushed plates, seams,
frost wear, clasps and an original face are drawn from geometry, not sampled.
This is asset authoring only; it does not launch or certify Minecraft rendering.
"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce/textures/entity'


def shifted(color, delta):
    return tuple(max(0, min(255, channel + delta)) for channel in color)


def tile(image, bounds, color, material):
    left, top, right, bottom = bounds
    for y in range(top, bottom):
        for x in range(left, right):
            grain = ((x * 19 + y * 31 + x * y * 3) % 9) - 4
            if material == 'cloth':
                grain += 3 if (x + y) % 2 == 0 else -2
                grain -= 5 if x % 5 == 0 else 0
            else:
                grain += (y % 3) * 2
            image.putpixel((x, y), shifted(color, grain))


def atlas(dark):
    cloth = (39, 43, 62) if dark else (175, 194, 198)
    plate = (85, 109, 136) if dark else (123, 154, 168)
    edge = (158, 194, 217) if dark else (211, 231, 234)
    seam = (17, 24, 37) if dark else (68, 96, 111)
    accent = (170, 101, 135) if dark else (73, 163, 183)
    leather = (27, 31, 43) if dark else (50, 64, 71)
    image = Image.new('RGB', (64, 64), cloth)
    tile(image, (0, 0, 36, 18), cloth, 'cloth')
    tile(image, (16, 16, 40, 32), cloth, 'cloth')
    tile(image, (40, 16, 56, 32), plate, 'metal')
    tile(image, (0, 32, 16, 48), cloth, 'cloth')
    tile(image, (16, 40, 54, 60), cloth, 'cloth')
    tile(image, (32, 32, 64, 42), plate, 'metal')
    tile(image, (0, 48, 36, 60), plate, 'metal')
    draw = ImageDraw.Draw(image)
    # Head cube front (8..15, 8..15): original face/mask under the hood.
    skin = (112, 125, 141) if dark else (167, 174, 170)
    draw.rectangle((8, 8, 15, 15), fill=skin)
    draw.line((8, 8, 15, 8), fill=seam)
    draw.point((10, 11), fill=edge)
    draw.point((13, 11), fill=edge)
    draw.line((11, 14, 13, 14), fill=shifted(skin, -30))
    # Chest front, overlapping lapels, belt and a clasp; no borrowed insignia.
    draw.line((20, 20, 23, 27), fill=edge)
    draw.line((27, 20, 24, 27), fill=seam)
    draw.line((23, 23, 23, 27), fill=accent)
    draw.rectangle((16, 28, 39, 30), fill=leather)
    draw.rectangle((23, 28, 25, 30), outline=edge, fill=plate)
    for x in (18, 30, 36):
        draw.point((x, 29), fill=edge)
    # Functional gauntlet and boot segmentation.
    for left, right in ((40, 55), (0, 15)):
        y = 28 if left else 43
        draw.rectangle((left, y, right, y + 3), fill=leather)
        draw.line((left, y, right, y), fill=seam)
        draw.line((left, y + 2, right, y + 2), fill=shifted(leather, 13))
    for x in (44, 48, 52):
        draw.line((x, 21, x, 26), fill=seam)
        draw.point((x + 1, 21), fill=edge)
    # Cloth hem and panel folds, plate rims and rivets.
    draw.line((16, 57, 52, 57), fill=seam)
    draw.line((16, 58, 52, 58), fill=edge)
    for x in (22, 27, 32, 37, 42):
        draw.line((x, 46, x, 55), fill=shifted(cloth, -15))
    draw.line((32, 38, 63, 38), fill=seam)
    draw.line((32, 39, 63, 39), fill=edge)
    for x in range(34, 63, 6):
        draw.point((x, 35), fill=edge)
    for x in (3, 10, 17, 24, 31):
        draw.point((x, 53), fill=edge)
    # Reserved neutral swatch for the thin tinted visor (UV48,0).
    draw.rectangle((48, 0, 63, 15), fill=(255, 255, 255))
    return image


def generate():
    ROOT.mkdir(parents=True, exist_ok=True)
    atlas(False).save(ROOT / 'ilum_guardian.png')
    atlas(True).save(ROOT / 'ilum_frost_lord.png')
    Image.new('RGB', (1, 1), (255, 255, 255)).save(ROOT / 'boss_blade.png')
    # Keep historical generators from restoring the retired 64px costume contract.
    from generate_character_atlases import generate as finish_characters
    finish_characters()


if __name__ == '__main__':
    generate()
    print('Authored Ilum boss atlases and neutral blade material; native visual verification pending.')
