"""Read native files, sockets, actions, images and packaged bytes for the named final fixture run.

Not a natural RPG adventure, paid travel, solo, crash/IO, load or visual/audio certification.
The first client deliberately stresses a GUI height below vanilla's selectable minimum.
"""
import argparse
import copy
import hashlib
import importlib.util
import json
from pathlib import Path
import re
import zipfile
from PIL import Image
from read_nbt import load
from artifact_identity import candidate_jar

MOD = 'legacyoftheforce:'
spec = importlib.util.spec_from_file_location('ilum', Path(__file__).with_name('check-ilum-worlds.py'))
ilum = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ilum)


def attachments(player):
    return player.get('neoforge:attachments', {})


def plans(player):
    items = player['Inventory']
    assert len(items) == 3 and {item['Slot'] for item in items} == {0, 1, 2}
    assert all(item['id'] == MOD+'speeder_blueprint' and item['count'] == 1 for item in items)
    return {item['Slot']: item['components'][MOD+'speeder_blueprint'] for item in items}


def saved_plans(player):
    archive = attachments(player)[MOD+'speeder_blueprint_library']
    assert archive['schemaVersion'] == 1
    entries = archive['entries']
    result = {ilum.uid(entry['blueprintId']): entry for entry in entries}
    assert len(result) == len(entries)
    return result


def stable(player):
    return {key: player[key] for key in ('Inventory', 'EnderItems') if key in player} | {
        'progress': attachments(player)[MOD+'player_progress'],
        'learned': attachments(player).get(MOD+'learned_powers', {'schemaVersion': 1, 'powers': []}),
    }


def verify_artifact(repo):
    jar = candidate_jar(repo)
    with zipfile.ZipFile(jar) as package:
        assert not any('FinalRuntime' in name or name.endswith('GameTests.class') for name in package.namelist())
        test_base = repo/'build/classes/java/gameTest'
        test_classes = list(test_base.rglob('*.class'))
        assert test_classes, 'Compiled test output is required to audit harness exclusion'
        for path in test_classes:
            assert path.relative_to(test_base).as_posix() not in package.namelist(), 'A compiled harness class must not be distributed'
        compared = 0
        for base in (repo/'build/classes/java/main', repo/'build/resources/main'):
            files = [p for p in base.rglob('*') if p.is_file()]
            assert files, 'Compiled main output is required for byte equivalence'
            for path in files:
                assert package.read(path.relative_to(base).as_posix()) == path.read_bytes(), 'Named run main bytes must match its packaged artifact'
                compared += 1
    return {'jarSha256': hashlib.sha256(jar.read_bytes()).hexdigest().upper(), 'packagedFilesCompared': compared,
            'harnessClassesExcluded': len(test_classes)}


def verify(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    result = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run'] == run and result['observed'] and result['failure'] is None
    assert result['serverExitCode'] == 0 and not result['serverStillLive']
    assert re.fullmatch(r'[0-9a-f]{40}', result['source'])
    clients = result['clients']
    assert len(clients) == 2 and [c['name'] for c in clients] == ['FinalOne', 'FinalTwo']
    assert all(c['exitCode'] == 0 and not c['forced'] for c in clients)
    world = repo/f'run-final-{run}/world'
    proof = load(world/'validation/final-runtime-server.nbt')
    assert proof['schemaVersion'] == 1 and proof['passed'] and proof['source'] == result['source']
    assert proof['scope'] == 'two_native_sockets_declared_level35_blueprints_and_projectile_fixtures'
    assert 'incompleteCase' not in proof and 'pendingShot' not in proof
    assert len({proof['pid'], *(c['pid'] for c in clients)}) == 3
    sockets = proof['sockets']
    assert len(sockets) == 2 and len({s['remote'] for s in sockets}) == 2
    assert all(not s['memory'] and not s['operator'] and '127.0.0.1' in s['remote'] for s in sockets)
    cases = proof['cases']
    assert [c['name'] for c in cases] == ['archive', 'diagnostics', 'shield']
    assert all(c['passed'] and c['error'] == '' and len(c['before']) == len(c['after']) == 2 for c in cases)
    assert len(proof['initial']) == 2
    initial_ids = set()
    power_costs = {power: json.loads((repo/f'src/main/resources/data/legacyoftheforce/powers/{power}.json').read_text(encoding='utf-8-sig'))['points']
                   for power in ('sense', 'leap', 'speed', 'reflexes', 'debris_shield')}
    frames = 0
    for role, name in enumerate(('FinalOne', 'FinalTwo')):
        initial = proof['initial'][role]
        owner = ilum.uid(initial['UUID'])
        assert sockets[role]['name'] == name and sockets[role]['owner'] == initial['UUID']
        first = plans(initial)
        assert [p['name'] for p in first.values()] == [name+'-'+letter for letter in 'ABC']
        assert all(p['authorId'] == initial['UUID'] and len(p['modules']) == 4 for p in first.values())
        identities = {ilum.uid(p['blueprintId']) for p in first.values()}
        assert len(identities) == 3 and initial_ids.isdisjoint(identities)
        initial_ids.update(identities)
        assert plans(cases[0]['before'][role]) == first
        archived = cases[0]['after'][role]
        after = plans(archived)
        expected = copy.deepcopy(first)
        if role == 0:
            expected[1] = dict(copy.deepcopy(first[0]), blueprintId=first[1]['blueprintId'])
        assert after == expected
        knowledge = saved_plans(archived)
        keys = {ilum.uid(first[i]['blueprintId']) for i in ([1] if role == 0 else [0, 1])}
        assert set(knowledge) == keys
        assert all(knowledge[ilum.uid(expected[i]['blueprintId'])] == expected[i] for i in ([1] if role == 0 else [0, 1]))
        assert stable(cases[1]['before'][role]) == stable(cases[1]['after'][role])
        assert plans(cases[1]['after'][role]) == expected
        final = cases[2]['after'][role]
        assert plans(final) == expected and saved_plans(final) == knowledge
        progress = attachments(final)[MOD+'player_progress']
        initial_points = attachments(initial)[MOD+'player_progress']['skillPoints']
        assert progress['level'] == 35 and progress['skillPoints'] == initial_points-sum(power_costs.values())
        assert progress['totalXpEarned'] == progress['xpInLevel'] == progress['alignmentTenths'] == 0
        assert 0 <= progress['forceEnergy'] <= progress['maxForceEnergy'] == 100
        powers = attachments(final)[MOD+'learned_powers']
        assert powers['schemaVersion'] == 1 and set(powers['powers']) == {MOD+p for p in ('sense', 'leap', 'speed', 'reflexes', 'debris_shield')}
        if role == 0:
            mastery = attachments(final)[MOD+'power_mastery']
            assert next(e for e in mastery['entries'] if e['power'] == MOD+'debris_shield')['uses'] == 1
        native = load(world/f'playerdata/{owner}.dat')
        assert native['UUID'] == final['UUID'] and native['Inventory'] == final['Inventory']
        for key in ('player_progress', 'learned_powers', 'power_mastery', 'speeder_blueprint_library'):
            assert attachments(native).get(MOD+key) == attachments(final).get(MOD+key)
        profile = repo/f'run-final-client-{("one", "two")[role]}-{run}'
        client = load(profile/'validation/final-runtime-client.nbt')
        assert client['schemaVersion'] == 1 and client['passed'] and client['owner'] == initial['UUID'] and client['pid'] == clients[role]['pid']
        assert client['Inventory'] == native['Inventory'] and client['server'] == '127.0.0.1:25589'
        assert client['language'] == ('fr_fr', 'en_us')[role]
        assert (client['guiWidth'], client['guiHeight']) == (320, (180, 240)[role])
        assert bool(client['forcedSmallGui']) == (role == 0)
        actions = [a for a in client['actions'] if 'kind' in a]
        assert len({a['sequence'] for a in actions}) == len(actions)
        assert any(a['kind'] == 'command' and a['value'] == 'lotf diagnostics' for a in actions)
        assert any(a['kind'] == 'garage' for a in actions)
        learned = [a for a in client['actions'] if 'pointsBefore' in a]
        assert len(learned) == 1 and learned[0]['pointsBefore'] - learned[0]['pointsAfter'] == learned[0]['pointCost'] == power_costs['debris_shield'] and learned[0]['state'] == 3
        assert bool(learned[0]['paged']) == (role == 0)
        text = '\n'.join(m['text'] for m in client['messages'] if not m['text'].startswith('LOTF_FINAL_'))
        language = json.loads((repo/f'src/main/resources/assets/legacyoftheforce/lang/{client["language"]}.json').read_text(encoding='utf-8-sig'))
        assert language['diagnostics.legacyoftheforce.header'] not in text, 'Console data must not leak to non-OP clients'
        other = ('FinalTwo', 'FinalOne')[role]
        assert all(other+'-'+letter not in text for letter in 'ABC'), 'A private list must not reveal peer blueprint names'
        names = {f['file'] for f in client['frames']}
        assert len(names) == len(client['frames']) and len(names) >= 7
        for frame in client['frames']:
            assert re.fullmatch(r'final-[0-9]+-[a-z0-9_-]+\.png', frame['file'])
            assert (frame['width'], frame['height']) == (320, (180, 240)[role])
            with Image.open(profile/'screenshots'/frame['file']) as image:
                assert image.size == (640, (360, 480)[role]); image.verify()
            frames += 1
        log = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
        assert 'Development window display=3 ' in log and 'FINAL_NATIVE_CLIENT_PASS' in log
        assert 'FINAL_NATIVE_CLIENT_FAILED' not in log
    shots = proof['shots']
    assert [s['case'] for s in shots] == ['firstArrow', 'victimBeforeCover', 'playerArrowPasses', 'spectralArrow', 'lastCharge']
    assert len({ilum.uid(s['arrow']) for s in shots}) == 5
    for shot in shots:
        assert shot['nativeRemoved'] and shot['flightSegmentIntersectsCover'] and shot['finishTick'] >= shot['startTick'] and 'eventError' not in shot
        if shot['expected'] == 'blocked':
            assert shot['blocked'] and not shot['damaged'] and shot['expectedCost'] > 0
            assert abs(shot['energyBefore']-shot['energyAfter']-shot['expectedCost']) < 1e-7
        else:
            assert not shot['blocked'] and shot['damaged'] and shot['nativeDamage'] > 0
            if shot['expected'] == 'victim':
                assert shot['victimBeforeCoverInSameSegment']
    chunk = ilum.read_chunk(world/'region', 200//16, 203//16)
    assert ilum.block(chunk, 200, 66, 203) == 'minecraft:stone'
    log = (repo/f'run-final-{run}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
    assert 'FINAL_NATIVE_SERVER_PASS' in log and 'All dimensions are saved' in log
    assert 'FINAL_NATIVE_SERVER_FAILED' not in log and 'FINAL_NATIVE_CASE_FAILED' not in log
    artifact = verify_artifact(repo)
    assert artifact['jarSha256'] == result['jarSha256'].upper()
    return dict(source=result['source'], jarSha256=result['jarSha256'], pids=[proof['pid'], *(c['pid'] for c in clients)],
                cases=[c['name'] for c in cases], nativeArrowProbes=5, nativeInterceptions=3, framebufferPngs=frames,
                packagedFilesCompared=artifact['packagedFilesCompared'], declaredFixture=True, forcedSmallGui=True,
                soloCertified=False, crashIoCertified=False, paidVoyagesCertified=False, continuousAdventureCertified=False,
                loadCertified=False, visualOrAudioQualityCertified=False, globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run', nargs='?')
    parser.add_argument('--artifact-only', action='store_true')
    args = parser.parse_args()
    repo = Path(__file__).resolve().parents[1]
    if not args.artifact_only and not args.run:
        parser.error('A named run or --artifact-only is required')
    print(json.dumps(verify_artifact(repo) if args.artifact_only else verify(repo, args.run), indent=2))
