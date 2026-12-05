"""Read both native socket views, owned process-cut evidence and the separately recovered world.

Declared level100/energy10000 fixture; this is not natural progression or global V1 certification.
"""
import argparse
from datetime import datetime
import hashlib
import importlib.util
import json
import math
from pathlib import Path
import re

from PIL import Image
from read_nbt import load


def module(name, filename):
    spec = importlib.util.spec_from_file_location(name, Path(__file__).with_name(filename))
    result = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(result)
    return result


base = module('final_groups_base', 'check-final-runtime.py')
engine = module('final_groups_states', 'check-block-groups.py')
prep = module('final_groups_entities', 'check-adventure-preparation.py')
MOD = 'legacyoftheforce:'
LABELS = ['held', 'rotated', 'farther', 'nearer', 'deposited', 'thrown', 'held32']


def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest().upper()
def milliseconds(text): return datetime.fromisoformat(text.replace('Z', '+00:00')).timestamp() * 1000
def state_map(rows):
    result = {tuple(row['pos']): row['state'] for row in rows}
    assert len(result) == len(rows)
    return result


def progress(raw): return raw['neoforge:attachments'][MOD+'player_progress']
def stable(raw):
    attachments = raw['neoforge:attachments']
    assert MOD+'player_progress' in attachments
    return {key: raw[key] for key in ('Inventory', 'EnderItems') if key in raw} | {
        key: attachments[key] for key in (MOD+'player_progress', MOD+'learned_powers', MOD+'power_mastery') if key in attachments
    }


def displays(rows):
    result = {base.ilum.uid(row['UUID']): row for row in rows}
    assert len(result) == len(rows)
    return result


def position(row): return row.get('Pos', [row.get('x'), row.get('y'), row.get('z')])
def distance(a, b): return math.sqrt(sum((x-y)**2 for x, y in zip(position(a), position(b))))


class World:
    def __init__(self, path): self.path, self.chunks = path, {}
    def chunk(self, pos):
        key = pos[0]//16, pos[2]//16
        if key not in self.chunks: self.chunks[key] = base.ilum.read_chunk(self.path/'region', *key)
        return self.chunks[key]
    def state(self, pos): return engine.block_state(self.chunk(pos), *pos)
    def scan(self, excluded):
        found = {}
        for x in range(188, 220):
            for y in range(65, 80):
                for z in range(188, 220):
                    pos = x, y, z
                    if pos in excluded: continue
                    state = self.state(pos)
                    if state['Name'] != 'minecraft:air': found[pos] = state
        return found


def manifest(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    result = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run'] == run and result['observed'] and result['failure'] is None and not result['serverStillLive']
    assert not any(result[key] for key in ('planetVoyages', 'assetGallery', 'loadProfile', 'recoveryFromRun'))
    assert len(result['clients']) == 2 and [c['name'] for c in result['clients']] == ['FinalOne', 'FinalTwo']
    assert all(c['exitCode'] == 0 and not c['forced'] for c in result['clients'])
    return result


def verify(repo, cut_run, recovery_run):
    assert cut_run != recovery_run
    cut_result, recovery_result = manifest(repo, cut_run), manifest(repo, recovery_run)
    assert cut_result['groupCut'] and not cut_result['groupRecoveryFromRun'] and cut_result['serverExitCode'] != 0
    assert not recovery_result['groupCut'] and recovery_result['groupRecoveryFromRun'] == cut_run and recovery_result['serverExitCode'] == 0
    artifact = base.verify_artifact(repo)
    assert cut_result['jarSha256'].upper() == recovery_result['jarSha256'].upper() == artifact['jarSha256']
    cut_world, recovered_world = repo/f'run-final-{cut_run}/world', repo/f'run-final-{recovery_run}/world'
    cut_path, recovered_path = cut_world/'validation/final-group-cut.nbt', recovered_world/'validation/final-group-recovery.nbt'
    cut, recovered = load(cut_path), load(recovered_path)
    assert cut['schemaVersion'] == recovered['schemaVersion'] == 1 and not cut['recovery'] and recovered['recovery']
    assert cut['source'] == cut_result['source'] and recovered['source'] == recovery_result['source']
    assert cut['checkpointReady'] and cut['journeyObserved'] and not cut['passed']
    assert cut['stage'] == 'HELD32_BEFORE_OWNED_PROCESS_CUT' and recovered['passed'] and recovered['sourceRun'] == cut_run
    assert recovered['originalPid'] == cut['pid'] and cut['pid'] != recovered['pid']
    all_pids = [cut['pid'], recovered['pid'], *[c['pid'] for r in (cut_result, recovery_result) for c in r['clients']]]
    assert len(set(all_pids)) == 6, 'Two native servers and four native client processes must be distinct'
    kill = cut_result['nativeKill']
    assert kill == json.loads((repo/f'.tools/final-{cut_run}-native-kill.json').read_text(encoding='utf-8-sig'))
    assert kill['run'] == cut_run and kill['pid'] == cut['pid'] and kill['nativeExitCode'] != 0 and kill['listenerPort'] == 25589
    assert kill['checkpointSha256'] == sha(cut_path) == sha(recovered_world/'validation/final-group-cut.nbt')
    assert Path(kill['world']).resolve() == cut_world.resolve()
    assert 0 <= cut['jvmStartedEpochMillis'] - milliseconds(kill['nativeStartedUtc']) < 15000
    assert milliseconds(kill['issuedUtc']) <= milliseconds(kill['exitedUtc'])
    assert recovered['jvmStartedEpochMillis'] > milliseconds(kill['issuedUtc'])

    frames = {row['label']: row for row in cut['frames']}
    assert len(frames) == len(cut['frames']) == 8 and set(frames) == set(LABELS) | {'before_throw'}
    held = displays(frames['held']['displays'])
    assert len(held) == 3 and sorted(e['block_state']['Name'] for e in held.values()) == ['minecraft:dirt']*2+['minecraft:oak_log']
    assert next(e for e in held.values() if e['block_state']['Name'] == 'minecraft:oak_log')['block_state']['Properties']['axis'] == 'x'
    for label in ('rotated', 'farther', 'nearer'):
        actual = displays(frames[label]['displays'])
        assert actual.keys() == held.keys()
        assert next(e for e in actual.values() if e['block_state']['Name'] == 'minecraft:oak_log')['block_state']['Properties']['axis'] == 'z'
    assert cut['farDistance'] > cut['initialDistance'] + .35 and abs(cut['nearDistance'] - cut['initialDistance']) < .15
    assert all(a['energy'] >= b['energy'] for a, b in zip(cut['frames'], cut['frames'][1:]))
    deposited = state_map(frames['deposited']['settled'])
    assert deposited == {(200,67,197): {'Name':'minecraft:oak_log','Properties':{'axis':'z'}},
                         (200,67,198): {'Name':'minecraft:dirt'}, (199,67,198): {'Name':'minecraft:dirt'}}
    assert frames['deposited']['displays'] == frames['thrown']['displays'] == []
    assert len(cut['damage']) == 1 and cut['damage'][0]['actor'] == cut['sockets'][0]['owner']
    assert 0 < cut['damage'][0]['damage'] <= 12.001 and abs(100-cut['targetHealth']-cut['damage'][0]['damage']) < .01
    settled, sources = state_map(cut['settled']), state_map(cut['sources32'])
    assert len(settled) == 3 and sorted(state['Name'] for state in settled.values()) == ['minecraft:dirt']*2+['minecraft:oak_log']
    assert next(s for s in settled.values() if s['Name'] == 'minecraft:oak_log')['Properties']['axis'] == 'z'
    assert len(sources) == 32 and all(state == {'Name':'minecraft:dirt'} for state in sources.values())
    assert set(sources) == {(x,y,z) for x in range(208,212) for y in range(67,69) for z in range(200,204)}
    assert cut['operationPhase'] == 'HELD' and len(cut['operationPayload']['members']) == 32
    journal_dir = cut_world/'data/legacyoftheforce/block_groups'
    journals = list(journal_dir.glob('*.nbt')); assert len(journals) == 1
    wal = load(journals[0]); assert wal['phase'] == 'HELD' and wal['payload'] == cut['operationPayload']
    assert journals[0].stem == base.ilum.uid(cut['operation'])
    cw, rw = World(cut_world), World(recovered_world)
    assert cw.scan(set(sources)) == rw.scan(set(sources)) == settled == state_map(recovered['settled'])
    for pos, original in sources.items():
        assert cw.state(pos)['Name'] == MOD+'transaction_anchor' and rw.state(pos) == original
        anchor = [be for be in cw.chunk(pos).get('block_entities', []) if (be['x'],be['y'],be['z']) == pos]
        assert len(anchor) == 1 and anchor[0]['operationId'] == cut['operation'] and anchor[0]['schemaVersion'] == 1
    assert not list((recovered_world/'data/legacyoftheforce/block_groups').glob('*.nbt'))
    cut_entities, recovered_entities = prep.entities(cut_world), prep.entities(recovered_world)
    assert len([e for e in cut_entities if e['id'] == 'minecraft:block_display']) == 32
    assert not any(e['id'] == 'minecraft:block_display' for e in recovered_entities)
    for entities in (cut_entities, recovered_entities):
        targets = [e for e in entities if e['UUID'] == cut['target']]
        assert len(targets) == 1 and targets[0]['id'] == 'minecraft:iron_golem' and abs(targets[0]['Health'] - cut['targetHealth']) < .001
    for key in ('force.moving_blocks', 'force.group_sessions'):
        assert cut['cutMetrics'][key] == (32 if key.endswith('moving_blocks') else 1)
        assert recovered['finalMetrics'][key] == 0

    reports = []
    for role in range(2):
        initial, paid, final = cut['initialPlayers'][role], cut['cutPlayers'][role], recovered['finalPlayers'][role]
        owner = base.ilum.uid(paid['UUID']); disk = load(recovered_world/f'playerdata/{owner}.dat')
        assert paid['UUID'] == final['UUID'] == disk['UUID'] == initial['UUID']
        assert stable(paid) == stable(final) == stable(disk)
        assert initial['Inventory'] == paid['Inventory'] == [] and 10000 == progress(initial)['forceEnergy'] >= progress(paid)['forceEnergy'] > 0
        for key in ('level', 'skillPoints', 'totalXpEarned', 'xpInLevel', 'alignmentTenths', 'maxForceEnergy'):
            assert progress(initial)[key] == progress(paid)[key]
        for result, proof, run, recovery in ((cut_result, cut, cut_run, False), (recovery_result, recovered, recovery_run, True)):
            client = result['clients'][role]; profile = repo/f'run-final-client-{"one" if role == 0 else "two"}-{run}'
            cp = load(profile/'validation/final-runtime-client.nbt')
            assert cp['passed'] and cp['pid'] == client['pid'] and cp['owner'] == proof['sockets'][role]['owner'] == paid['UUID']
            assert cp['server'] == '127.0.0.1:25589' and cp['language'] == ['fr_fr','en_us'][role] and cp['Inventory'] == [] and not cp['forcedSmallGui']
            for socket in proof['sockets']: assert not socket['memory'] and not socket['operator']
            assert len({socket['remote'] for socket in proof['sockets']}) == 2
            native = {r['label']:r for r in cp['groupSnapshots']}
            assert list(native) == (['recovered'] if recovery else LABELS)
            for label, sample in native.items():
                sf = recovered['frames'][0] if recovery else frames[label]
                ours, theirs = displays(sample['displays']), displays(sf['displays'])
                assert ours.keys() == theirs.keys()
                for uid, entity in ours.items():
                    assert entity['block_state'] == theirs[uid]['block_state'] and distance(entity, theirs[uid]) <= .03
                assert state_map(sample['settled']) == state_map(sf['settled'])
                assert all(row['state']['Name'] == ('minecraft:dirt' if recovery or label != 'held32' else MOD+'transaction_anchor') for row in sample['sources32'])
            log = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
            assert 'display=3' in log and 'FINAL_NATIVE_CLIENT_FAILED' not in log
            if recovery:
                assert 'FINAL_NATIVE_CLIENT_PASS' in log and cp['groupFlights'] == []
            else:
                assert cp['expectedDisconnect'] and cp['scope'] == 'native_group_socket_disconnection_after_held_snapshot'
                assert cp['armedEpochMillis'] <= milliseconds(kill['issuedUtc']) <= cp['disconnectedEpochMillis']+1000
                assert 'FINAL_GROUP_CLIENT_DISCONNECTED' in log and len(cp['groupFlights']) == 1
                flight = cp['groupFlights'][0]; assert flight['role'] == role and bool(flight.get('commandSent', False)) == (role == 0)
                start = displays(flight['initial']); samples = flight['samples']
                assert len(start) == 3 and len(samples) == 141 and [r['elapsed'] for r in samples] == list(range(141))
                assert samples[-1]['displays'] == []
                maximum = 0
                for sample in samples:
                    actual = displays(sample['displays']); assert actual.keys() <= start.keys()
                    for uid, entity in actual.items(): maximum = max(maximum, distance(entity, start[uid]))
                assert maximum > .2, 'Both native clients must observe real projection movement before disappearance'
            for frame in cp['frames']:
                with Image.open(profile/'screenshots'/frame['file']) as image: assert image.size == (1280,720); image.verify()
            reports.append(dict(run=run, client=client['name'], pid=client['pid'], snapshots=list(native), images=len(cp['frames'])))
    copied = json.loads((repo/f'.tools/final-{recovery_run}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert copied['sourceRun'] == cut_run and copied['expectedAbnormalCut']
    for row in copied['files']:
        path = (cut_world/row['path']).resolve(); assert path.is_relative_to(cut_world.resolve()) and sha(path) == row['sha256']
    recovery_log = (repo/f'run-final-{recovery_run}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
    assert 'FINAL_GROUP_SERVER_PASS' in recovery_log and 'FINAL_GROUP_SERVER_FAILED' not in recovery_log and 'All dimensions are saved' in recovery_log
    return dict(cutRun=cut_run, recoveryRun=recovery_run, **artifact, nativeProcessIds=all_pids,
                socketViews=reports, restoredOriginalBlocks=32, rotatedProjectedBlocksConserved=3,
                realOwnedAbnormalProcessCut=True, sourceWorldUnchanged=True,
                naturalProgressionCertified=False, defaultBalanceCertified=False, globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('cut_run'); parser.add_argument('recovery_run'); args = parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.cut_run, args.recovery_run), indent=2))
