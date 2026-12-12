"""Read saved native region blocks against exported production geometry, without starting Minecraft.

This verifies disk persistence after save, not a second live-server reload or walkable entrances.
Geometry is deliberately shared with production; region decoding is independent of the live probe.
"""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import subprocess

spec = importlib.util.spec_from_file_location('regions', Path(__file__).with_name('check-ilum-worlds.py'))
regions = importlib.util.module_from_spec(spec)
spec.loader.exec_module(regions)
PLANETS = ('ilum', 'tatooine', 'endor', 'mustafar', 'dagobah', 'jedha')


def verify(world, java, classes):
    # A running Minecraft server holds this lock on Windows. Do not inspect a live save.
    import os
    if os.name == 'nt':
        import msvcrt
        with (world / 'session.lock').open('r+b') as lock:
            msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
            msvcrt.locking(lock.fileno(), msvcrt.LK_UNLCK, 1)
    results = []
    for planet in PLANETS:
        proof_path = world / 'validation/global-generation' / f'{planet}.json'
        proof = json.loads(proof_path.read_text(encoding='utf-8-sig'))
        assert proof['found'] and proof['generatedRatherThanPasted'] and proof['planet'] == planet
        cx, cz, base = proof['chunkX'], proof['chunkZ'], proof['baseY']
        layout = subprocess.run([str(java), '-cp', str(classes),
            'com.legacyoftheforce.planets.GlobalOutpostLayoutDump', planet,
            str(proof['variant']), str(proof['rotation'])], check=True, capture_output=True, text=True).stdout
        cells = [line.split(',') for line in layout.splitlines()]
        assert len(cells) == proof['exactNativeBlocks'] and cells
        folder = world / 'dimensions/legacyoftheforce' / planet / 'region'
        native = regions.read_chunk(folder, cx, cz)
        assert native['xPos'] == cx and native['zPos'] == cz and native['Status'] == 'minecraft:full'
        for x, y, z, material in cells:
            actual = regions.block(native, cx * 16 + int(x), base + int(y), cz * 16 + int(z))
            assert actual == material, (planet, x, y, z, material, actual)
        region = folder / f'r.{cx // 32}.{cz // 32}.mca'
        results.append(dict(planet=planet, chunkX=cx, chunkZ=cz, baseY=base, verifiedSavedBlocks=len(cells),
            region=str(region), regionSha256=hashlib.sha256(region.read_bytes()).hexdigest().upper(),
            probeSha256=hashlib.sha256(proof_path.read_bytes()).hexdigest().upper(),
            layoutSha256=hashlib.sha256(layout.replace('\r\n', '\n').encode()).hexdigest().upper()))
    return dict(passed=True, scope='Exact saved blocks after shutdown; shared production geometry, independent region decoder. No live reload or entrance traversal claimed.', cases=results)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('world', type=Path)
    parser.add_argument('--java', type=Path, required=True)
    parser.add_argument('--classes', type=Path, required=True)
    args = parser.parse_args()
    print(json.dumps(verify(args.world.resolve(), args.java.resolve(), args.classes.resolve()), indent=2))
