"""Reconcile advanced powers, forms, paid rituals and real item handoffs across two native JVM boots.

Levels, learned powers, previous crystal history, target motion and injected strikes are declared
fixtures. This is neither natural acquisition nor subjective art/audio certification.
"""
import argparse
from collections import Counter
import hashlib
import importlib.util
import json
from pathlib import Path
import re

from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('systems_base', Path(__file__).with_name('check-final-runtime.py'))
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
MOD = 'legacyoftheforce:'
POWERS = {'sense', 'speed', 'reflexes', 'freeze', 'levitate', 'throw', 'wave', 'protect',
          'heal', 'support', 'fear', 'dominate', 'choke', 'drain', 'lightning', 'chain_lightning'}


def owned(raw):
    return {k: raw[k] for k in ('Inventory', 'EnderItems', MOD+'personal_menu') if k in raw}


def stable(raw):
    return owned(raw) | {k: v for k, v in raw.get('neoforge:attachments', {}).items()
                         if k in {MOD+x for x in ('player_progress', 'learned_powers', 'power_mastery', 'saber_discipline')}}


def stock(raw):
    result = Counter()
    for item in raw['Inventory']:
        result[item['id']] += item['count']
    return result


def blade(raw, crystal_id):
    items = [i for i in raw['Inventory'] if i.get('components', {}).get(MOD+'saber_assembly', {})
             .get('crystal', {}).get('crystalId') == crystal_id]
    assert len(items) == 1 and items[0]['count'] == 1
    return items[0]['components'][MOD+'saber_assembly']


def manifest(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    row = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert row['run'] == run and row['observed'] and row['failure'] is None
    assert row['serverExitCode'] == 0 and not row['serverStillLive']
    assert len(row['clients']) == 2 and all(c['exitCode'] == 0 and not c['forced'] for c in row['clients'])
    assert not any(row[k] for k in ('groupCut', 'groupRecoveryFromRun', 'recoveryFromRun', 'loadProfile',
                                   'assetGallery', 'planetVoyages', 'workshopCut', 'workshopRecoveryFromRun',
                                   'vehicleProfile', 'vehicleRecoveryFromRun'))
    return row


def verify(repo, run, recovery):
    first, second = manifest(repo, run), manifest(repo, recovery)
    assert first['systemsProfile'] and not first['systemsRecoveryFromRun']
    assert not second['systemsProfile'] and second['systemsRecoveryFromRun'] == run
    artifact = base.verify_artifact(repo)
    assert first['jarSha256'] == second['jarSha256'] == artifact['jarSha256']
    source, world = repo/f'run-final-{run}/world', repo/f'run-final-{recovery}/world'
    initial = load(source/'validation/final-systems-server.nbt')
    restored = load(world/'validation/final-systems-recovery.nbt')
    assert initial['passed'] and restored['passed'] and not initial['recovery'] and restored['recovery']
    assert initial['schemaVersion'] == restored['schemaVersion'] == 1
    assert initial['source'] == first['source'] and restored['source'] == second['source']
    assert restored['originalPid'] == initial['pid'] and restored['sourceRun'] == run
    pids = [initial['pid'], restored['pid'], *[c['pid'] for m in (first, second) for c in m['clients']]]
    assert len(set(pids)) == 6
    cases = {c['name']: c for c in initial['cases']}
    assert len(cases) == len(initial['cases']) and all(c['passed'] for c in cases.values())
    accepted = {c['power']: c for c in cases.values() if 'power' in c and c['expectedAccepted']}
    assert set(accepted) == POWERS
    for name in ('blocked-lightning-level', 'blocked-chain-level', 'blocked-lightning-side'):
        row = cases[name]
        assert not row['expectedAccepted'] and row['commands'] == 1
        assert row['before']['energy'] == row['after']['energy']
        assert all(t['health'] == 200 for t in row['afterTargets'])
    for key, row in accepted.items():
        assert row['commands'] == 1 and row['after']['energy'] < row['before']['energy']
        assert len(row['beforeTargets']) == len(row['afterTargets']) == 4
        assert not any(t['noAI'] for t in row['beforeTargets'])
        if key == 'sense':
            assert row['legendaryFromDeclaredHistory'] and all(t['glowing'] for t in row['afterTargets'])
        if key == 'speed':
            assert row['after']['speed'] and row['maxTravel'] >= 3
        if key in ('protect', 'reflexes'):
            assert row['after']['resistance'] and row['injectedResistanceStrike']
            assert 0 <= row['healthBeforeStrike']-row['healthAfterStrike'] < 4
        if key in ('heal', 'drain'):
            assert 12 < row['after']['health'] <= 20
        if key == 'support':
            assert row['after']['absorption'] > 0 and row['allyAbsorption'] > 0
        if key in ('freeze', 'dominate', 'choke'):
            assert row['declaredMovementSeedAtCommand'] and row['sawSlowness']
            assert row['minimumMobSpeed'] < row['movementAttributeBefore']
        if key == 'levitate':
            assert row['maxRise'] >= .8
        if key in ('lightning', 'chain_lightning'):
            assert row['hits'] and row['afterTargets'][0]['health'] < 200
            assert all(h['actor'] == row['before']['owner'] and h['damage'] > 0 for h in row['hits'])
        if key == 'chain_lightning':
            pulses = {}
            for hit in row['hits']:
                pulses.setdefault(hit['tick'], set()).add(tuple(hit['target']))
            assert pulses and max(map(len, pulses.values())) == 3
            assert sum(t['health'] < 200 for t in row['afterTargets']) >= 3
        if key in ('throw', 'wave', 'fear'):
            before, after = row['beforeTargets'][0], row['afterTargets'][0]
            assert sum((after[a]-before[a])**2 for a in ('x', 'y', 'z')) > .15**2
    teaching = [r for n, r in cases.items() if n.startswith('teach-')]
    forms = [r for n, r in cases.items() if n.startswith('form-')]
    assert len(teaching) == 8 and len(forms) == 7
    for row in teaching+forms:
        assert owned(row['producerNative']) == owned(row['after'])
        assert row['producerNative']['neoforge:attachments'][MOD+'saber_discipline'] == row['after']['discipline']
        if row in teaching:
            assert sum((stock(row['before'])-stock(row['after'])).values()) == 1
            assert not stock(row['after'])-stock(row['before'])
        else:
            assert abs(row['after']['attackDamage']-row['after']['expectedAttackDamage']) < 1e-6
    for label in ('style-defensive', 'style-balanced', 'style-aggressive', 'second-lame', 'counter'):
        row = cases[label]
        assert row['hits'] and row['afterTargets'][0]['health'] < 200
        assert row['minimumEndurance'] < row['before']['endurance']
        assert all(h['actor'] == row['before']['owner'] and h['damage'] > 0 for h in row['hits'])
    assert cases['counter']['commands'] == 2 and len(cases['counter']['hits']) == 1
    assert cases['counter']['injectedCounterStrike']
    assert all(h['hand'] == 'OFF_HAND' for h in cases['second-lame']['hits'])
    for direction in ('back', 'left', 'right'):
        row = cases['dodge-'+direction]
        assert row['maxTravel'] > .2 and row['minimumEndurance'] < row['before']['endurance']
    assert cases['dodge-wall']['maxTravel'] < .05
    # Pinned SaberConfig defaults; initialization supplies cost+1, not a higher price.
    costs = {'corrupt': {MOD+'mustafar_slag': 3, 'minecraft:blaze_powder': 2},
             'purify': {MOD+'jedha_relic_dust': 3, 'minecraft:amethyst_shard': 4},
             'focus': {MOD+'dagobah_essence': 1}}
    for label, consumed in costs.items():
        row = cases[label]
        assert row['expectedAccepted']
        assert stock(row['before'])-stock(row['after']) == Counter(consumed)
        assert not stock(row['after'])-stock(row['before'])
    dark = initial['darkCrystal']
    original = blade(initial['initialPlayers'][0], dark)
    corrupted = blade(cases['corrupt']['after'], dark)
    purified = blade(cases['purify']['after'], dark)
    assert original['saberId'] == corrupted['saberId'] == purified['saberId']
    assert original['parts'] == corrupted['parts'] == purified['parts']
    assert original['crystal']['state'] == 'natural' and original['crystal']['bondLevel'] == 3
    assert original['crystal']['bondProgress'] == 179
    assert blade(accepted['sense']['after'], dark)['crystal']['bondLevel'] == 4
    assert corrupted['crystal']['state'] == 'corrupted' and purified['crystal']['state'] == 'purified'
    for key in ('crystalId', 'originPlanet', 'baseKind', 'bondLevel', 'bondProgress'):
        assert corrupted['crystal'][key] == purified['crystal'][key]
    assert not corrupted['active'] and not purified['active']
    focused = next(i['components'][MOD+'saber_assembly']['crystal'] for i in cases['focus']['after']['Inventory']
                   if i['Slot'] == 0)
    assert focused['bondLevel'] == 3 and focused['bondPractice']['specialization'] == 'focus'
    for label in ('wrong-purify', 'wrong-corrupt'):
        row = cases[label]
        assert not row['expectedAccepted'] and row['before']['Inventory'] == row['after']['Inventory']
    assert len({tuple(cases[n]['itemEntity']) for n in ('drop-0-to-1', 'drop-1-to-0')}) == 2
    for n in ('pickup-0', 'pickup-1', 'received-0', 'received-1'):
        assert n in cases
    frames = []
    for role in range(2):
        expected = initial['players'][role]
        owner = base.ilum.uid(expected['UUID'])
        native = load(world/f'playerdata/{owner}.dat')
        assert stable(expected) == stable(restored['players'][role]) == stable(native)
        if role == 0:
            assert blade(expected, dark)['crystal'] == purified['crystal']
        else:
            assert not any(i.get('components', {}).get(MOD+'saber_assembly', {}).get('crystal', {})
                           .get('crystalId') == dark for i in expected['Inventory'])
        for result, proof, identity, is_recovery in ((first, initial, run, False), (second, restored, recovery, True)):
            socket = proof['sockets'][role]
            assert socket['owner'] == expected['UUID'] and not socket['memory'] and not socket['operator']
            assert len({s['remote'] for s in proof['sockets']}) == 2
            profile = repo/f'run-final-client-{"one" if role == 0 else "two"}-{identity}'
            cp = load(profile/'validation/final-runtime-client.nbt')
            assert cp['passed'] and cp['pid'] == result['clients'][role]['pid'] and cp['owner'] == expected['UUID']
            assert cp['language'] == ('fr_fr' if role == 0 else 'en_us') and cp['Inventory'] == expected['Inventory']
            rows, samples_by_label = {}, {}
            for entry in cp['systemsFiles']:
                label = entry['label']
                assert re.fullmatch(r'[a-z0-9_-]{1,60}', label) and label not in rows
                assert entry['file'] == f'systems/{label}.nbt'
                shard = load(profile/'validation'/entry['file'], maximum=2*1024*1024)
                assert shard['schemaVersion'] == 1 and shard['pid'] == cp['pid'] and shard['owner'] == expected['UUID']
                assert shard['snapshot']['label'] == label and shard['snapshot']['owner'] == expected['UUID']
                rows[label] = shard['snapshot']
                samples_by_label[label] = shard['samples']
                assert len(shard['samples']) == entry['samples'] and all(s['label'] == label for s in shard['samples'])
            assert rows and all(r['renderReady'] for r in rows.values())
            if is_recovery:
                assert set(rows) == {'recovered'}
            else:
                assert POWERS <= rows.keys() and 'final' in rows
                for key in POWERS:
                    samples = samples_by_label[key]
                    assert len(samples) >= 20 and len({tuple(s['target']) for s in samples}) == 1
                    if key == 'levitate':
                        assert max(s['y'] for s in samples)-min(s['y'] for s in samples) >= .7
                    if key in ('lightning', 'chain_lightning'):
                        assert min(s['health'] for s in samples) < 200
                    if key == 'sense':
                        assert len(rows[key]['mobs']) == 4 and all(m['glowing'] for m in rows[key]['mobs'])
            for frame in cp['frames']:
                path = profile/'screenshots'/frame['file']
                with Image.open(path) as image:
                    assert image.size == (1280, 720)
                    image.verify()
                frames.append(str(path.relative_to(repo)))
            text = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
            assert 'display=3' in text and 'FINAL_NATIVE_CLIENT_PASS' in text and 'FINAL_NATIVE_CLIENT_FAILED' not in text
    copy = json.loads((repo/f'.tools/final-{recovery}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert copy['sourceRun'] == run and not copy['expectedAbnormalCut']
    for row in copy['files']:
        path = (source/row['path']).resolve()
        assert path.is_relative_to(source.resolve()) and hashlib.sha256(path.read_bytes()).hexdigest().upper() == row['sha256']
    for identity in (run, recovery):
        text = (repo/f'run-final-{identity}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
        assert 'FINAL_SYSTEMS_SERVER_PASS' in text and 'FINAL_SYSTEMS_SERVER_FAILED' not in text and 'All dimensions are saved' in text
    return dict(run=run, recovery=recovery, **artifact, nativePids=pids, nativeFrames=len(frames), frames=frames,
                powerCases=len(accepted), teachingCases=len(teaching), formCases=len(forms),
                declaredFixtures=True, sourceWorldUnchanged=True, globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run')
    parser.add_argument('recovery')
    args = parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run, args.recovery), indent=2))
