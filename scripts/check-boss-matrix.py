"""Independent six-dimension oracle for controlled native boss battles, not a natural-player certification."""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import struct
import uuid
from read_nbt import load

spec = importlib.util.spec_from_file_location('regions', Path(__file__).with_name('check-ilum-worlds.py'))
regions = importlib.util.module_from_spec(spec)
spec.loader.exec_module(regions)
MOD = 'legacyoftheforce:'
CASES = [
    ('ilum', 'guardian', False, 800, 'HEAVY', 'arena_objects'),
    ('ilum', 'frost_lord', True, 800, 'NOVA', 'arena_objects'),
    ('tatooine', 'wandering_knight', False, 1100, 'CROSSCUT', 'vault_displacement'),
    ('tatooine', 'desert_exile', True, 1100, 'SAND_RING', 'sandstorm'),
    ('endor', 'nature_keeper', False, 1200, 'CANOPY_WAVE', 'root_snare'),
    ('endor', 'night_assassin', True, 1200, 'AMBUSH', 'shadow_double'),
    ('mustafar', 'ruins_protector', False, 1500, 'RUIN_BREAKER', 'TERRAIN_SEAL'),
    ('mustafar', 'flame_lord', True, 1500, 'ERUPTION', 'HEAT_POOL'),
    ('dagobah', 'force_hermit', False, 1400, 'MIRE_WAVE', 'perception_trial'),
    ('dagobah', 'illusion_master', True, 1400, 'SHADOW_CHORUS', 'mental_spike_damage'),
    ('jedha', 'temple_guardian', False, 1700, 'TEMPLE_WAVE', 'temple_ward'),
    ('jedha', 'relic_lord', True, 1700, 'RELIC_STORM', 'relic_drain_damage'),
]


def named(text):
    return str(uuid.UUID(bytes=hashlib.md5(text.encode()).digest(), version=3))


def entities(folder):
    result = []
    for path in folder.glob('r.*.*.mca'):
        _, rx, rz, _ = path.name.split('.')
        with path.open('rb') as stream:
            header = stream.read(8192)
        if not header:
            continue
        assert len(header) == 8192, 'Truncated native entity region'
        for index in range(1024):
            if struct.unpack_from('>I', header, index * 4)[0]:
                result.extend(regions.read_chunk(folder, int(rx) * 32 + index % 32, int(rz) * 32 + index // 32)['Entities'])
    return result


def phase_two(proof, kind, expected):
    evidence = proof['phaseTwoEvidence']
    assert evidence['effect'] == expected
    state = evidence['boss']['lotfBoss']
    assert state['phase'] == 2 and evidence['boss']['Health'] > 0
    assert evidence['boss']['UUID'] == proof['encounter']
    if kind in ('guardian', 'frost_lord'):
        assert evidence['objects'] > 0
    elif kind == 'wandering_knight':
        assert evidence['displacementSquared'] > .04
    elif kind == 'desert_exile':
        assert state['desertCombat']['stormTicks'] > 0
    elif kind == 'nature_keeper':
        assert state['forestCombat']['rootRecovery']
    elif kind == 'night_assassin':
        assert evidence['illusions'] > 0
    elif kind in ('ruins_protector', 'flame_lord'):
        assert any(zone['action'] == expected and zone['ticks'] > 0 for zone in state['volcanicCombat']['zones'])
    elif kind == 'force_hermit':
        assert state['swampCombat']['trialTicks'] > 0 and evidence['illusions'] > 0
    elif kind == 'temple_guardian':
        assert state['sacredCombat']['wardTicks'] > 0 and evidence['objects'] > 0
    elif kind in ('illusion_master', 'relic_lord'):
        assert any(hit['phase'] == 2 and hit['phaseTwoEffect'] and hit['amount'] > 0 for hit in proof['nativeDamage'])
        if kind == 'relic_lord':
            assert state['sacredCombat']['drainPhases'] & 4


def verify(repo, run):
    world = repo / f'run-boss-{run}/world'
    log = (repo / f'.tools/boss-{run}-server.log').read_text(encoding='utf-8-sig')
    assert 'All dimensions are saved' in log
    assert not any(error in log for error in ('failed at', 'Boss arenas paused', 'Encountered an unexpected exception'))
    owners, encounters, pids, reports = set(), set(), set(), []
    for planet, kind, dark, xp, signature, effect in CASES:
        proof = load(world / f'validation/boss-{kind}.nbt')
        assert proof['schemaVersion'] == proof['passed'] == 1 and proof['kind'] == kind.upper()
        assert proof['controlledTargets'] == proof['controlledHealing'] == proof['controlledDamage'] == 1
        assert proof['dimension'] == MOD + planet and proof['signatureAttack'] == signature
        assert proof['signatureReleased'] and proof['actualDamage'] and {1, 2, 3} <= set(proof['phases'])
        assert f'BOSS_GAME_TEST_PASS kind={kind.upper()}' in log
        encounter = regions.uid(proof['encounter'])
        assert encounter not in encounters
        encounters.add(encounter); pids.add(proof['serverPid'])
        phase_two(proof, kind, effect)
        evidence = proof['signatureEvidence']
        assert evidence['effect'] == signature and evidence['boss']['lotfBoss']['phase'] == 3
        assert evidence['boss']['UUID'] == proof['encounter'] and evidence['boss']['Health'] > 0
        assert any(hit['phase'] == 3 and hit['signatureEffect'] and hit['amount'] > 0 for hit in proof['nativeDamage'])
        assert all(hit['amount'] > 0 for hit in proof['nativeDamage'])
        arena = proof['arena']
        assert arena['state'] == 'COOLDOWN' and arena['kind'] == kind.upper() and arena['dimension'] == MOD + planet
        assert arena['encounter'] == proof['encounter'] and proof['expectedXpDelta'] == xp
        arena_id = named(f'{MOD}{planet}/{proof["altar"]}/{kind.upper()}')
        assert load(world / f'data/legacyoftheforce/bosses/arenas/{arena_id}.nbt') == arena
        current_owners = set()
        relics = cells = 0
        for actor in proof['players']:
            owner = regions.uid(actor['owner'])
            assert owner not in owners
            current_owners.add(owner)
            native = actor['native']; saved = load(world / f'playerdata/{owner}.dat')
            progress = native['neoforge:attachments'][MOD + 'player_progress']
            final = saved['neoforge:attachments'][MOD + 'player_progress']
            assert progress['totalXpEarned'] == final['totalXpEarned'] == actor['initialXp'] + xp
            assert progress['alignmentTenths'] == final['alignmentTenths'] == actor['initialAlignment'] + (250 if dark else -250)
            assert actor['status'] == 'AWARDED' and progress['bossRewardCooldowns'][MOD + planet + '_' + kind] > 72000
            assert saved['Inventory'] == native['Inventory'] and saved['Dimension'] == native['Dimension'] == MOD + planet
            receipt_id = named(f'boss/{encounter}/{owner}')
            receipt = load(world / f'data/legacyoftheforce/rewards/receipts/{receipt_id[:3]}/{receipt_id}.nbt')
            assert regions.uid(receipt['owner']) == owner and regions.uid(receipt['event']) == receipt_id and receipt['accepted']
            relics += sum(item['count'] for item in saved['Inventory'] if item['id'] == MOD + planet + '_boss_relic')
            cells += sum(item['count'] for item in saved['Inventory'] if item['id'] == MOD + 'speeder_energy_cell')
        assert len(current_owners) == 2 and relics == 1 and cells == 4
        assert {str(owner) for owner in arena['lootOwners']} == current_owners
        assert {regions.uid(hit['target']) for hit in proof['nativeDamage']} <= current_owners
        owners.update(current_owners)
        tile = proof['altarNative']; x, y, z = tile['x'], tile['y'], tile['z']
        region = world / 'dimensions/legacyoftheforce' / planet / 'region'
        chunk = regions.read_chunk(region, x // 16, z // 16)
        actual = next(item for item in chunk['block_entities'] if [item['x'], item['y'], item['z']] == [x, y, z])
        assert actual['lotfSchemaVersion'] == 1 and actual['lootVictory'] == proof['encounter'] and not actual['Items']
        altar_id = ('sith_trial_altar' if dark else 'jedi_trial_altar') if planet == 'ilum' else planet + ('_sith_altar' if dark else '_jedi_altar')
        assert regions.block(chunk, x, y, z) == MOD + altar_id
        site = proof['generatedSite']
        assert site['id'] == MOD + planet + ('_sith_sanctum' if dark else '_jedi_temple')
        source = regions.read_chunk(region, *site['startChunk'])['structures']['starts'][site['id']]
        assert len(source['Children']) == 1 and source['Children'][0]['BB'] == site['bounds']
        definition = json.loads((repo / f'src/main/resources/data/legacyoftheforce/worldgen/structure/{site["id"].split(":")[1]}.json').read_text())
        assert source['Children'][0]['schemaVersion'] == 1 and source['Children'][0]['siteKind'] == definition['site_kind']
        bx, by, bz, _, _, _ = site['bounds']
        assert [x, y, z] == [bx + (5 if planet == 'ilum' else 6), by + 1, bz + (8 if planet == 'ilum' else 9)]
        reports.append({'kind': kind, 'dimension': planet, 'personalXp': xp, 'phaseTwoEffect': effect, 'damagingSignature': signature})
    assert len(owners) == 24 and len(encounters) == 12 and len(pids) == 1
    for planet in {case[0] for case in CASES}:
        for entity in entities(world / 'dimensions/legacyoftheforce' / planet / 'entities'):
            if 'UUID' in entity:
                assert regions.uid(entity['UUID']) not in encounters, 'A defeated native boss was saved again'
            for key in ('lotfArenaIce', 'lotfIllusion'):
                if key in entity and 'owner' in entity[key]:
                    assert regions.uid(entity[key]['owner']) not in encounters, 'Temporary encounter objects remained after victory'
    assert not list((world / 'data/legacyoftheforce/bosses/victories').glob('*.nbt'))
    return {'scope': 'controlled_native_targets_not_natural_players', 'serverPid': next(iter(pids)),
            'dimensions': 6, 'nativeBattles': reports, 'contributors': 24, 'pendingVictories': 0,
            'soloOrTwoSocketCertification': False}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__); parser.add_argument('run'); args = parser.parse_args()
    assert 1 <= len(args.run) <= 12 and all(letter in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for letter in args.run)
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run), indent=2))
