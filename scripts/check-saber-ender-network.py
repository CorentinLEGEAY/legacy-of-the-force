"""Reconcile two native Ender clients, mono-file checkpoints, identities and saved player aggregates."""
import argparse
from collections import Counter
import importlib.util
import json
from pathlib import Path
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('prep', Path(__file__).with_name('check-adventure-preparation.py'))
prep = importlib.util.module_from_spec(spec); spec.loader.exec_module(prep)
MOD = 'legacyoftheforce:'
MENU = MOD + 'personal_menu'


def owned(player):
    return {'Inventory': player['Inventory'], 'EnderItems': player.get('EnderItems', []), MENU: player[MENU]}


def entries(player):
    return player['Inventory'] + player.get('EnderItems', []) + player[MENU]['items']


def stock(items):
    result = Counter()
    for item in items:
        result[json.dumps({k: v for k, v in item.items() if k not in ('Slot', 'count')}, sort_keys=True)] += item['count']
    return result


def saber(item):
    raw = item.get('components', {}).get(MOD + 'saber_assembly', {}).get('saberId')
    return prep.ilum.uid(raw) if raw else None


def verify(repo, run, source, recovery):
    artifact = 'saberenderrecover' if recovery else 'saberender'
    world = repo / f'run-adventure-{run}/world'; origin = repo / f'run-adventure-{source}/world'
    proof = load(world / f'validation/adventure-{artifact}-server.nbt')
    result = json.loads((repo / f'.tools/adventure-{artifact}-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['observed'] and result['serverExitCode'] == 0 and not result['killed']
    assert proof['schemaVersion'] == 1 and bool(proof['recovery']) == recovery
    assert len(proof['before']) == len(proof['after']) == len(proof['targets']) == len(result['clients']) == 2
    pids, all_ids, reports = {proof['pid']}, set(), []
    expected_phases = ['opened', 'withdrawn', 'stored', 'closed'] if recovery else ['opened', 'selected', 'deposited', 'withdrawn', 'stored', 'closed']
    for role, suffix in enumerate(('one', 'two')):
        before, after = proof['before'][role], proof['after'][role]
        owner = prep.ilum.uid(before['UUID']); target = prep.ilum.uid(proof['targets'][role]['saber'])
        assert proof['targets'][role]['owner'] == before['UUID'] == after['UUID']
        original = load(origin / f'playerdata/{owner}.dat'); saved = load(world / f'playerdata/{owner}.dat')
        assert owned(before) == owned(original), 'Start must retain the stopped source aggregate'
        baseline = stock(entries(before)); ids = [saber(item) for item in entries(before) if saber(item)]
        assert len(ids) == len(set(ids)) == 2 and target in ids and not all_ids.intersection(ids)
        all_ids.update(ids)
        assert len(before.get('EnderItems', [])) == int(recovery)
        if recovery:
            previous = load(origin / 'validation/adventure-saberender-server.nbt')
            assert previous['targets'][role] == proof['targets'][role]
        assert owned(after) == owned(saved) and stock(entries(after)) == baseline and not after[MENU]['items']
        assert len(after['EnderItems']) == 1 and saber(after['EnderItems'][0]) == target and after['EnderItems'][0]['Slot'] == 0
        for actor in (before, after, saved):
            assert actor['Dimension'] == 'minecraft:overworld' and actor['Health'] > 0
            assert actor['neoforge:attachments'][MOD + 'player_progress'] == original['neoforge:attachments'][MOD + 'player_progress']
        assert before.get('neoforge:attachments', {}).get(MOD + 'saber_storage_receipt') == after.get('neoforge:attachments', {}).get(MOD + 'saber_storage_receipt'), 'Ender must not manufacture an external-container receipt'
        death_key = MOD + 'rare_death_receipt'
        assert before['neoforge:attachments'].get(death_key) == after['neoforge:attachments'].get(death_key) == saved['neoforge:attachments'].get(death_key) == original['neoforge:attachments'].get(death_key)
        frames = [frame for frame in proof['frames'] if prep.ilum.uid(frame['owner']) == owner]
        assert [frame['phase'] for frame in frames] == expected_phases
        for frame in frames:
            native = frame['disk']; assert owned(native) == owned(frame['live']) and stock(entries(native)) == baseline
            assert Counter(saber(item) for item in entries(native) if saber(item)) == Counter(ids)
            if frame['phase'] in ('selected', 'withdrawn'):
                assert not native.get('EnderItems', []) and len(native[MENU]['items']) == 1
                assert native[MENU]['items'][0]['Slot'] == 5 and saber(native[MENU]['items'][0]) == target
            elif frame['phase'] != 'opened' or recovery:
                assert not native[MENU]['items'] and len(native['EnderItems']) == 1 and saber(native['EnderItems'][0]) == target
        checkpoints = [checkpoint for checkpoint in proof['checkpoints'] if prep.ilum.uid(checkpoint['owner']) == owner]
        operations = 2 if recovery else 4
        assert len(checkpoints) == operations * 3
        operation_ids = set()
        for start in range(0, len(checkpoints), 3):
            a, b, c = checkpoints[start:start+3]
            assert [value['stage'] for value in (a, b, c)] == ['BEFORE_DURABLE', 'CLICK_APPLIED', 'AFTER_DURABLE']
            operation = prep.ilum.uid(a['operation']); assert operation not in operation_ids; operation_ids.add(operation)
            assert a['operation'] == b['operation'] == c['operation']
            assert owned(a['disk']) == owned(a['live']) == owned(b['disk'])
            assert owned(b['live']) == owned(c['disk']) == owned(c['live']) and owned(a['live']) != owned(b['live'])
            assert all(stock(entries(value[side])) == baseline for value in (a, b, c) for side in ('disk', 'live'))
        folder = repo / f'run-adventure-client-{suffix}-{run}'
        client = load(folder / f'validation/adventure-{artifact}-client.nbt')
        assert client['schemaVersion'] == 1 and bool(client['recovery']) == recovery and client['owner'] == before['UUID'] and client['target'] == proof['targets'][role]['saber']
        assert client['Inventory'] == after['Inventory'] and client['menu'] == after[MENU]
        assert [frame['phase'] for frame in client['frames']] == expected_phases
        for local, native in zip(client['frames'], frames):
            assert local['Inventory'] == native['disk']['Inventory'] and local['menu'] == native['disk'][MENU]
            if local['phase'] != 'closed': assert local['rows'] == 3 and local['EnderItems'] == native['disk'].get('EnderItems', [])
            with Image.open(folder / f'screenshots/saber-ender-{local["phase"]}.png') as capture: capture.verify()
        record = next(value for value in result['clients'] if value['name'] == ['AdventureOne', 'AdventureTwo'][role])
        assert record['pid'] == client['pid'] and record['exitCode'] == 0 and not record['forced']; pids.add(client['pid'])
        log = (folder / 'logs/latest.log').read_text(encoding='utf-8')
        assert 'Development window display=3 monitor=' in log and f'ADVENTURE_{artifact.upper()}_CLIENT_PASS' in log and f'ADVENTURE_{artifact.upper()}_CLIENT_FAILED' not in log
        x, y, z = 201+16*role, 100, 201
        chunk = prep.ilum.read_chunk(world / 'region', x//16, z//16)
        tile = next(be for be in chunk['block_entities'] if [be['x'], be['y'], be['z']] == [x, y, z])
        assert prep.ilum.block(chunk, x, y, z) == tile['id'] == 'minecraft:ender_chest' and not tile.get('Items', [])
        reports.append({'owner': owner, 'target': target, 'nativeClicks': operations, 'nativeCheckpointSnapshots': len(checkpoints), 'savedEnderTargets': 1})
    assert len(pids) == 3 and len(all_ids) == 4
    for entity in prep.entities(world):
        if entity['id'] == 'minecraft:item': assert saber(entity['Item']) not in all_ids
    for directory in ('saber_storage', 'saber_transfers'):
        assert not list((world / f'data/legacyoftheforce/{directory}').glob('*.nbt'))
    log = (world.parent / 'logs/latest.log').read_text(encoding='utf-8')
    assert 'All dimensions are saved' in log and f'ADVENTURE_{artifact.upper()}_SERVER_PASS' in log and f'ADVENTURE_{artifact.upper()}_SERVER_FAILED' not in log
    return {'scope': 'two_native_sockets_mono_file_ender_clicks_not_crash', 'pids': sorted(pids), 'recovery': recovery, 'players': reports, 'distinctOriginalHilts': 4}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('run'); parser.add_argument('--source', required=True); parser.add_argument('--recovery', action='store_true'); args = parser.parse_args()
    for value in (args.run, args.source): assert 1 <= len(value) <= 12 and all(letter in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for letter in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run, args.source, args.recovery), indent=2))
