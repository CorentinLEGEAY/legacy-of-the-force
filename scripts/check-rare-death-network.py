"""Reconcile two real deaths/respawns, durable drop batches, retained cursor and an unchanged Ender witness."""
import argparse
from collections import Counter
import importlib.util
import json
from pathlib import Path
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('ender', Path(__file__).with_name('check-saber-ender-network.py'))
ender = importlib.util.module_from_spec(spec); spec.loader.exec_module(ender)
MOD, MENU = ender.MOD, ender.MENU
RECEIPT = MOD + 'rare_death_receipt'


def receipt(actor):
    return actor['receipt'] if 'receipt' in actor else actor['neoforge:attachments'][RECEIPT]


def verify(repo, run, source):
    world = repo / f'run-adventure-{run}/world'; origin = repo / f'run-adventure-{source}/world'
    proof = load(world / 'validation/adventure-raredeath-server.nbt')
    result = json.loads((repo / f'.tools/adventure-raredeath-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['observed'] and result['serverExitCode'] == 0 and not result['killed'] and len(result['clients']) == 2
    assert proof['schemaVersion'] == 1 and len(proof['before']) == len(proof['after']) == 2
    pids, all_ids = {proof['pid']}, set()
    for role, suffix in enumerate(('one', 'two')):
        before, after = proof['before'][role], proof['after'][role]; owner = ender.prep.ilum.uid(before['UUID'])
        original = load(origin / f'playerdata/{owner}.dat'); saved = load(world / f'playerdata/{owner}.dat')
        assert before['UUID'] == after['UUID'] and ender.owned(before) == ender.owned(original)
        assert ender.owned(after) == ender.owned(saved) and ender.stock(ender.entries(after)) == ender.stock(ender.entries(before))
        assert after['EnderItems'] == before['EnderItems'] and len(after['EnderItems']) == 1 and not after[MENU]['items']
        assert after['Health'] > 0 and after['Dimension'] == 'minecraft:overworld'
        assert after['neoforge:attachments'][MOD+'player_progress'] == before['neoforge:attachments'][MOD+'player_progress'] == original['neoforge:attachments'][MOD+'player_progress']
        ids = [ender.saber(item) for item in ender.entries(before) if ender.saber(item)]
        assert len(ids) == len(set(ids)) == 2 and not all_ids.intersection(ids); all_ids.update(ids)
        folder = repo / f'run-adventure-client-{suffix}-{run}'
        client = load(folder / 'validation/adventure-raredeath-client.nbt')
        assert client['schemaVersion'] == 1 and client['owner'] == before['UUID'] and client['role'] == role
        assert client['Inventory'] == after['Inventory'] and client['menu'] == after[MENU]
        assert client['deaths'] == client['respawnRequests'] == (2 if role == 0 else 0)
        assert len(client['peerDeaths']) == (0 if role == 0 else 2)
        if role == 1:
            assert all(value['owner'] == proof['before'][0]['UUID'] and value['Health'] == 0 for value in client['peerDeaths'])
            assert client['peerDeaths'][0]['tick'] < client['peerDeaths'][1]['tick']
        record = next(value for value in result['clients'] if value['name'] == ['AdventureOne', 'AdventureTwo'][role])
        assert record['pid'] == client['pid'] and record['exitCode'] == 0 and not record['forced']; pids.add(client['pid'])
        log = (folder / 'logs/latest.log').read_text(encoding='utf-8')
        assert 'Development window display=3 monitor=' in log and 'ADVENTURE_RAREDEATH_CLIENT_PASS' in log and 'ADVENTURE_RAREDEATH_CLIENT_FAILED' not in log
        if role == 1:
            assert receipt(after) == receipt(before) and ender.owned(after) == ender.owned(before)
            continue
        baseline = ender.stock(before['Inventory']); progress = before['neoforge:attachments'][MOD+'player_progress']
        assert receipt(after)['revision'] == receipt(before)['revision'] + 2
        assert receipt(after)['keep'] and receipt(after)['settled'] and not receipt(after)['admission'] and not receipt(after)['retainedMenu']['items']
        frames = proof['frames']; assert [frame['phase'] for frame in frames] == ['cursor', 'dead', 'respawned', 'collected', 'cursor', 'dead', 'respawned', 'returned', 'collected']
        for frame in frames:
            actor, peer = frame['actor'], frame['peer']
            assert actor['UUID'] == before['UUID'] and actor['EnderItems'] == before['EnderItems'] and actor['progress'] == progress
            assert peer['Health'] > 0 and ender.owned(peer) == ender.owned(proof['before'][1])
            if frame['phase'] == 'dead': assert actor['Health'] == 0
            if frame['phase'] in ('cursor', 'collected', 'returned'):
                assert ender.stock(actor['Inventory'] + actor[MENU]['items']) == baseline
                if frame['phase'] == 'returned':
                    # A personal PICKUP moves within one native-file owner. It does not force a new save.
                    released = next(value['actor'] for value in frames if value['phase'] == 'respawned' and value['keep'])
                    assert ender.owned(frame['disk']) == ender.owned(released)
                    assert ender.stock(ender.entries(frame['disk'])) == ender.stock(ender.entries(actor))
                else:
                    assert ender.owned(actor) == ender.owned(frame['disk'])
        assert [bool(frame['keep']) for frame in frames] == [False]*4 + [True]*5
        assert Counter(frame['phase'] for frame in client['frames']) == Counter({'cursor': 2, 'death-screen': 2, 'respawned': 2, 'returned': 1})
        for frame in client['frames']:
            if frame['phase'] == 'death-screen': assert frame['screen'] == 'DeathScreen'
            if frame['phase'] == 'respawned': assert frame['screen'] == 'none'
            if frame['phase'] == 'cursor':
                assert len(frame['menu']['items']) == 1 and frame['menu']['items'][0]['Slot'] == 0 and frame['menu']['items'][0]['id'] == MOD+'lightsaber'
                assert ender.stock(frame['Inventory'] + frame['menu']['items']) == baseline
        operations = set()
        for keep in (False, True):
            checkpoints = [value for value in proof['checkpoints'] if bool(value['keep']) == keep]
            stages = [value['stage'] for value in checkpoints]
            required = ['PREPARED', 'DROPS_SEALED', 'PLAYER_DURABLE', 'ENTITY_DURABLE', 'COMMITTED', 'CLOSED'] + (['MENU_RELEASED'] if keep else [])
            assert stages == required
            ids_in_case = {ender.prep.ilum.uid(value['operation']) for value in checkpoints}
            assert len(ids_in_case) == 1 and not operations.intersection(ids_in_case); operations.update(ids_in_case)
            sealed = next(value for value in checkpoints if value['stage'] == 'DROPS_SEALED')['journal']['payload']
            assert bool(sealed['keep']) == keep and not sealed['cancelled'] and sealed['actor'] == before['UUID']
            assert ender.stock(sealed['before']['Inventory'] + sealed['before'][MENU]['items']) == baseline
            assert len(sealed['before'][MENU]['items']) == 1 and sealed['before'][MENU]['items'][0]['Slot'] == 0
            assert receipt(sealed['after'])['revision'] == receipt(before)['revision'] + (2 if keep else 1)
            sources = sealed['entities']
            if keep:
                assert not sources and sealed['after']['Inventory'] == sealed['before']['Inventory']
                assert receipt(sealed['after'])['retainedMenu'] == sealed['before'][MENU]
            else:
                assert not sealed['after']['Inventory'] and len(sources) > 1 and sum(value['menu'] for value in sources) == 1
                assert ender.stock([value['data']['Item'] for value in sources]) == baseline
                assert all(ender.saber(value['data']['Item']) != ender.saber(before['EnderItems'][0]) for value in sources)
            durable = next(value for value in checkpoints if value['stage'] == 'ENTITY_DURABLE')
            native = {ender.prep.ilum.uid(value['UUID']): value for value in durable['nativeEntities']}
            assert len(native) == len(sources)
            for value in sources:
                data = value['data']; assert native[ender.prep.ilum.uid(data['UUID'])]['Item'] == data['Item']
            for checkpoint in checkpoints:
                assert checkpoint['actor']['EnderItems'] == before['EnderItems'] and checkpoint['actor']['progress'] == progress
            assert durable['actor']['Health'] == 0 and ender.owned(durable['actor']) == ender.owned(durable['disk'])
            paid_stock = durable['actor']['Inventory'] + durable['actor'][MENU]['items'] + receipt(durable['actor'])['retainedMenu']['items']
            assert ender.stock(paid_stock + [value['data']['Item'] for value in sources]) == baseline
        assert len(operations) == 2
        for number in (1, 2):
            with Image.open(folder / f'screenshots/rare-death-{number}-death-screen.png') as capture: capture.verify()
    assert len(pids) == 3 and len(all_ids) == 4
    for entity in ender.prep.entities(world):
        if entity['id'] == 'minecraft:item': assert ender.saber(entity['Item']) not in all_ids
    assert not list((world / 'data/legacyoftheforce/rare_deaths').glob('*.nbt'))
    log = (world.parent / 'logs/latest.log').read_text(encoding='utf-8')
    assert 'All dimensions are saved' in log and 'ADVENTURE_RAREDEATH_SERVER_PASS' in log and 'ADVENTURE_RAREDEATH_SERVER_FAILED' not in log
    return {'scope': 'two_native_sockets_actual_deaths_and_respawns_not_crash', 'pids': sorted(pids), 'keepInventoryCases': [False, True], 'distinctOriginalHilts': 4, 'enderUnchanged': True, 'pendingDeathJournals': 0}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('run'); parser.add_argument('--source', required=True); args = parser.parse_args()
    for value in (args.run, args.source): assert 1 <= len(value) <= 12 and all(letter in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for letter in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run, args.source), indent=2))
