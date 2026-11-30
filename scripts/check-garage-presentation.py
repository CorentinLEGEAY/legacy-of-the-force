"""Read native garage snapshots, paid plan identity and rendered camera frames; no crash/IO certification."""
import argparse
from collections import Counter
import copy
import importlib.util
import json
import math
from pathlib import Path
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('prep', Path(__file__).with_name('check-adventure-preparation.py'))
prep = importlib.util.module_from_spec(spec)
spec.loader.exec_module(prep)
MOD = 'legacyoftheforce:'
PARTS = ['chassis_light', 'engine_standard', 'battery_small', 'seat_pilot']


def stock(inventory):
    return Counter(json.dumps({k: v for k, v in stack.items() if k != 'Slot'}, sort_keys=True) for stack in inventory)


def blueprint(inventory):
    plans = [stack for stack in inventory if stack['id'] == MOD + 'speeder_blueprint']
    assert len(plans) == 1 and plans[0]['count'] == 1
    return plans[0]['components'][MOD + 'speeder_blueprint']


def pixels(folder, grid):
    with Image.open(folder / f'screenshots/garage-{grid}-open.png') as raw_a, Image.open(folder / f'screenshots/garage-{grid}-motion.png') as raw_b:
        assert raw_a.size == raw_b.size == (640, 480)
        a, b = raw_a.convert('RGB'), raw_b.convert('RGB')
        roi = [(x, y) for y in range(192, 360) for x in range(224, 416)]
        first = sum(a.getpixel(point) != (23, 44, 60) for point in roi)
        second = sum(b.getpixel(point) != (23, 44, 60) for point in roi)
        changed = sum(a.getpixel(point) != b.getpixel(point) for point in roi)
        assert min(first, second) > 200, 'Vehicle region is empty'
        assert changed > 100, 'Camera inputs produced no visible vehicle change'
        return {'modelPixels': [first, second], 'changedPixels': changed}


def verify(repo, run, source):
    world = repo / f'run-adventure-{run}/world'
    result = json.loads((repo / f'.tools/adventure-saberrecover-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['observed'] and not result['killed'] and result['serverExitCode'] == 0
    assert len(result['clients']) == 2 and all(client['exitCode'] == 0 and not client['forced'] for client in result['clients'])
    server_pid = load(world / 'validation/adventure-saberrecover-server.nbt')['pid']
    log = (world.parent / 'logs/latest.log').read_text(encoding='utf-8')
    assert 'All dimensions are saved' in log and 'GARAGE_PRESENTATION_FAILED' not in log and 'Encountered an unexpected exception' not in log
    reports, pids, owners = [], set(), set()
    for role, suffix in enumerate(('one', 'two')):
        folder = repo / f'run-adventure-client-{suffix}-{run}'
        client = load(folder / 'validation/garage-client.nbt')
        owner = prep.ilum.uid(client['owner']); assert owner not in owners; owners.add(owner)
        native = load(world / f'validation/garage-{owner}.nbt')
        assert native['schemaVersion'] == client['schemaVersion'] == 1 and native['owner'] == client['owner']
        assert native['pid'] == server_pid and native['pid'] != client['pid']
        pids.update((native['pid'], client['pid']))
        assert client['pid'] == next(item['pid'] for item in result['clients'] if item['name'] == ['AdventureOne', 'AdventureTwo'][role])
        before, after = native['before'], native['after']
        original = load(repo / f'run-adventure-{source}/world/playerdata/{owner}.dat')
        saved = load(world / f'playerdata/{owner}.dat')
        assert stock(original['Inventory']) == stock(before['Inventory'])
        expected = copy.deepcopy(before['Inventory']); plan = blueprint(expected)
        assert prep.ilum.uid(plan['authorId']) == owner and plan['schemaVersion'] == 1
        assert plan['gridSize'] == [5, 3, 3] and len(plan['modules']) == 4
        name = f'Aurore {role+1} — Éclaireur'; plan['name'] = name
        assert client['name'] == native['draftName'] == name
        assert expected == after['Inventory'] == saved['Inventory'] == client['Inventory']
        assert native['live']['Inventory'] == after['Inventory']
        for actor in (before, after, saved):
            assert actor['neoforge:attachments'][MOD + 'player_progress'] == original['neoforge:attachments'][MOD + 'player_progress']
            assert actor['Dimension'] == 'minecraft:overworld' and actor['Health'] > 0
        assert client['guiWidth'] == 320 and client['guiHeight'] == 240
        assert client['layerChecks'] == [[f'Couche {layer}/{height}' for layer in range(1, height+1)] for height in (3, 5, 7)]
        frames = client['frames']; assert len(frames) == 13
        assert [frame['phase'] for frame in frames] == ['open', 'motion', 'back'] * 3 + ['named', 'stale-refused', 'saved', 'reloaded']
        initial = blueprint(before['Inventory']); center = [0., 0., 0.]; mass = 0
        expected_cells = []
        for part in initial['modules']:
            kind = part['kind'].split(':')[1]; definition = json.loads((repo / f'src/main/resources/data/legacyoftheforce/speeder_modules/{kind}.json').read_text())
            mass += definition['mass']
            for axis in range(3): center[axis] += definition['mass'] * part['at'][axis]
            expected_cells.append({'at': part['at'], 'part': PARTS.index(kind), 'rotation': part['rotation'], 'thrust': int(definition['thrust'] > 0 and definition['family'] in ('engine', 'thruster'))})
        center = [value / mass for value in center]
        for i, frame in enumerate(frames):
            grid = i // 3 if i < 9 else 0
            assert frame['grid'] == grid and frame['size'] == [[5, 3, 3], [9, 5, 4], [12, 7, 5]][grid]
            assert frame['centerReady'] and all(math.isclose(frame[key], value, abs_tol=.001) for key, value in zip(('centerX', 'centerY', 'centerZ'), center))
            assert sorted(frame['cells'], key=lambda c: c['part']) == sorted(expected_cells, key=lambda c: c['part'])
            assert math.isfinite(frame['scale']) and frame['scale'] == frames[0]['scale']
            if i < 11: assert frame['Inventory'] == before['Inventory']
            else: assert frame['Inventory'] == expected
            if i < 9: assert frame['preview'] == (i % 3 != 2) and frame['menuId'] == frames[0]['menuId']
            if i in (1, 4, 7):
                previous = frames[i-1]
                assert frame['yaw'] != previous['yaw'] and frame['pitch'] != previous['pitch'] and frame['zoom'] > previous['zoom']
        assert frames[9]['status'] == frames[10]['status'] == 'NAME_CHANGED' and frames[11]['status'] == 'SAVED'
        assert all(frame['draftName'] == name for frame in frames[9:]) and frames[-1]['menuId'] != frames[0]['menuId']
        client_log = (folder / 'logs/latest.log').read_text(encoding='utf-8')
        assert 'Development window display=3 monitor=' in client_log and 'ADVENTURE_SABERRECOVER_CLIENT_PASS' in client_log and 'ADVENTURE_SABERRECOVER_CLIENT_FAILED' not in client_log
        reports.append({'owner': owner, 'name': name, 'grids': [pixels(folder, grid) for grid in range(3)]})
    assert len(pids) == 3
    return {'scope': 'two_native_sockets_garage_ui_and_graceful_save_not_crash', 'pids': sorted(pids), 'players': reports}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('run'); parser.add_argument('--source', required=True); args = parser.parse_args()
    for value in (args.run, args.source): assert 1 <= len(value) <= 12 and all(letter in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for letter in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run, args.source), indent=2, ensure_ascii=False))
