"""Verify a real owned JVM interruption of a native Ender click and a new two-client recovery."""
import argparse
import copy
import importlib.util
import json
from pathlib import Path
from read_nbt import load

spec = importlib.util.spec_from_file_location('ender', Path(__file__).with_name('check-saber-ender-network.py'))
ender = importlib.util.module_from_spec(spec); spec.loader.exec_module(ender)
MOD, MENU = ender.MOD, ender.MENU


def restored(image):
    result = copy.deepcopy(image)
    pending = result[MENU]['items']
    if not pending: return result
    assert len(pending) == 1 and pending[0]['Slot'] == 5
    used = {value['Slot'] & 255 for value in result['Inventory']}
    free = next(slot for slot in range(36) if slot not in used)
    item = pending.pop(); item['Slot'] = free
    result['Inventory'].append(item); result['Inventory'].sort(key=lambda value: value['Slot'] & 255)
    return result


def verify(repo, crash, recovery, preparation, deposit=False):
    origin = repo / f'run-adventure-{crash}/world'; world = repo / f'run-adventure-{recovery}/world'
    point = load(origin / ('validation/saber-ender-deposit-checkpoint.nbt' if deposit else 'validation/saber-ender-checkpoint.nbt'))
    final = load(world / 'validation/adventure-saberendercheckpointrecover-server.nbt')
    a = json.loads((repo / f'.tools/adventure-saberendercrash-{crash}-result.json').read_text(encoding='utf-8-sig'))
    b = json.loads((repo / f'.tools/adventure-saberendercheckpointrecover-{recovery}-result.json').read_text(encoding='utf-8-sig'))
    assert a['observed'] and a['killed'] and a['killedPid'] == point['pid'] and a['serverExitCode'] != 0 and a['killUtc']
    assert b['observed'] and not b['killed'] and b['serverExitCode'] == 0
    assert point['schemaVersion'] == final['schemaVersion'] == 1 and final['originalStage'] == point['stage']
    assert bool(point.get('deposit', False)) == bool(final.get('deposit', False)) == deposit
    stage = point['stage']; assert stage in ('BEFORE_DURABLE', 'CLICK_APPLIED', 'AFTER_DURABLE')
    assert len(point['before']) == len(point['disk']) == len(point['live']) == len(final['before']) == len(final['after']) == len(a['clients']) == len(b['clients']) == 2
    assert len(point['frames']) == (3 if deposit else 2)
    if deposit:
        assert point['frames'][-1]['phase'] == 'selected' and len(point['baseline']) == 2
    assert [value['stage'] for value in point['clicks']] == ['BEFORE_DURABLE', 'CLICK_APPLIED', 'AFTER_DURABLE'][:['BEFORE_DURABLE', 'CLICK_APPLIED', 'AFTER_DURABLE'].index(stage)+1]
    assert all(value['operation'] == point['operation'] for value in point['clicks'])
    pids, all_ids = {point['pid'], final['pid']}, set(); assert len(pids) == 2
    target = ender.prep.ilum.uid(point['target'])
    for role, suffix in enumerate(('one', 'two')):
        before = point['before'][role]; owner = ender.prep.ilum.uid(before['UUID'])
        paid_source = load(repo / f'run-adventure-{preparation}/world/playerdata/{owner}.dat')
        expected_source = restored(ender.owned(paid_source)) if deposit else ender.owned(paid_source)
        assert ender.owned(before) == expected_source, 'Only native deferred-cursor recovery is allowed before observing the paid source'
        baseline = ender.stock(ender.entries(before)); original = ender.owned(before)
        assert ender.stock(ender.entries(point['disk'][role])) == ender.stock(ender.entries(point['live'][role])) == baseline
        assert len(original['EnderItems']) == (0 if deposit and role == 0 else 1) and not original[MENU]['items']
        ids = [ender.saber(item) for item in ender.entries(before) if ender.saber(item)]
        assert len(ids) == len(set(ids)) == 2 and not all_ids.intersection(ids); all_ids.update(ids)
        saved_crash = load(origin / f'playerdata/{owner}.dat')
        assert ender.owned(saved_crash) == point['disk'][role]
        if role == 1:
            assert original == point['disk'][role] == point['live'][role]
            expected_final = original
            if deposit: assert point['baseline'][role] == original
        else:
            assert point['actor'] == before['UUID'] and target in ids
            click_before = copy.deepcopy(original)
            if deposit:
                matching = [item for item in click_before['Inventory'] if ender.saber(item) == target]
                assert len(matching) == 1
                item = matching[0]; click_before['Inventory'].remove(item); item['Slot'] = 5; click_before[MENU]['items'] = [item]
                assert point['baseline'][role] == click_before
                assert point['frames'][-1]['players'][role]['disk'] == point['frames'][-1]['players'][role]['live'] == click_before
                applied = copy.deepcopy(click_before); item = applied[MENU]['items'].pop(); item['Slot'] = 0; applied['EnderItems'] = [item]
                expected_final = applied
            else:
                applied = copy.deepcopy(original); item = applied['EnderItems'].pop(0); item['Slot'] = 5; applied[MENU]['items'] = [item]
                expected_final = original
            assert ender.saber(item) == target
            assert point['live'][role] == (click_before if stage == 'BEFORE_DURABLE' else applied)
            assert point['disk'][role] == (applied if stage == 'AFTER_DURABLE' else click_before)
        assert ender.owned(final['before'][role]) == restored(point['disk'][role]), 'Resume must load exactly the durable aggregate, with only native deferred-cursor recovery'
        after = final['after'][role]; saved = load(world / f'playerdata/{owner}.dat')
        assert after['UUID'] == before['UUID'] and ender.owned(saved) == ender.owned(after)
        assert ender.owned(after) == expected_final, 'Final real clicks must produce the exact expected owned image, including all unrelated slots'
        assert ender.stock(ender.entries(after)) == baseline and len(after['EnderItems']) == 1 and not after[MENU]['items']
        assert ender.saber(after['EnderItems'][0]) == (target if role == 0 else ender.saber(before['EnderItems'][0]))
        for actor in (saved_crash, final['before'][role], after, saved):
            for key in ('player_progress', 'rare_death_receipt', 'saber_storage_receipt'):
                assert actor['neoforge:attachments'].get(MOD + key) == before['neoforge:attachments'].get(MOD + key)
        for run, artifact, result in ((crash, 'saberendercrash', a), (recovery, 'saberendercheckpointrecover', b)):
            folder = repo / f'run-adventure-client-{suffix}-{run}'
            client = load(folder / f'validation/adventure-{artifact}-client.nbt')
            assert client['schemaVersion'] == 1 and client['owner'] == before['UUID'] and client['role'] == role
            assert bool(client.get('deposit', False)) == deposit
            record = next(value for value in result['clients'] if value['name'] == ['AdventureOne', 'AdventureTwo'][role])
            assert client['pid'] == record['pid'] and not record['forced'] and record['exitCode'] == 0 and client['pid'] not in pids; pids.add(client['pid'])
            observed = client['observed']; native = original if run == crash else ender.owned(final['before'][role])
            assert observed['Inventory'] == native['Inventory'] and observed['menu'] == native[MENU] and observed['EnderItems'] == native['EnderItems']
            assert client['disconnectObserved'] == (run == crash)
            if run == crash: assert client['sent'] == (role == 0)
            else: assert client['Inventory'] == after['Inventory'] and client['menu'] == after[MENU]
            log = (folder / 'logs/latest.log').read_text(encoding='utf-8')
            assert 'Development window display=3 monitor=' in log and f'ADVENTURE_{artifact.upper()}_CLIENT_PASS' in log and f'ADVENTURE_{artifact.upper()}_CLIENT_FAILED' not in log
    assert len(pids) == 6 and len(all_ids) == 4
    clicks = final['clicks']; assert len(clicks) == 6
    for offset in (0, 3):
        c, d, e = clicks[offset:offset+3]
        assert [value['stage'] for value in (c, d, e)] == ['BEFORE_DURABLE', 'CLICK_APPLIED', 'AFTER_DURABLE'] and c['operation'] == d['operation'] == e['operation']
        assert c['disk'] == c['live'] == d['disk'] and d['live'] == e['live'] == e['disk'] and c['live'] != d['live']
    for entity in ender.prep.entities(world):
        if entity['id'] == 'minecraft:item': assert ender.saber(entity['Item']) not in all_ids
    for directory in ('saber_storage', 'saber_transfers', 'rare_deaths'):
        assert not list((world / f'data/legacyoftheforce/{directory}').glob('*.nbt'))
    log = (world.parent / 'logs/latest.log').read_text(encoding='utf-8')
    assert 'All dimensions are saved' in log and 'ADVENTURE_SABERENDERCHECKPOINTRECOVER_SERVER_PASS' in log and 'SERVER_FAILED' not in log
    return {'scope': 'two_native_sockets_actual_ender_jvm_kill_and_reload', 'deposit': deposit, 'stage': stage, 'distinctPids': sorted(pids), 'originalHilts': 4, 'peerUnchanged': True, 'nativeResumeClicks': 2, 'pendingItemJournals': 0}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('crash'); parser.add_argument('recovery'); parser.add_argument('--source', required=True); parser.add_argument('--deposit', action='store_true'); args = parser.parse_args()
    for value in (args.crash, args.recovery, args.source): assert 1 <= len(value) <= 12 and all(letter in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for letter in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.crash, args.recovery, args.source, args.deposit), indent=2))
