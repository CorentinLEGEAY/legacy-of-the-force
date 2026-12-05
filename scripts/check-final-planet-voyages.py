"""Verify twelve paid native round trips, using explicitly supplied charts/fuel/portable terminals."""
import argparse
import copy
import importlib.util
import json
from pathlib import Path
import re
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('final_runtime', Path(__file__).with_name('check-final-runtime.py'))
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
MOD = base.MOD
PLANETS = ('ilum', 'tatooine', 'endor', 'mustafar', 'dagobah', 'jedha')


def debit(inventory, item, amount):
    result = copy.deepcopy(inventory)
    for stack in result:
        if stack['id'] == item and amount:
            take = min(amount, stack['count'])
            stack['count'] -= take
            amount -= take
    assert amount == 0, 'Actual supplies must fund every payment'
    return [stack for stack in result if stack['count']]


def atlas(player):
    return player['neoforge:attachments'][MOD+'travel_state']


def verify(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    result = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run'] == run and result['planetVoyages'] and not result['recoveryFromRun']
    assert result['observed'] and result['failure'] is None and result['serverExitCode'] == 0 and not result['serverStillLive']
    assert len(result['clients']) == 2 and all(c['exitCode'] == 0 and not c['forced'] for c in result['clients'])
    artifact = base.verify_artifact(repo)
    assert result['jarSha256'].upper() == artifact['jarSha256']
    world = repo/f'run-final-{run}/world'
    proof = load(world/'validation/final-planet-voyages-server.nbt')
    assert proof['schemaVersion'] == 1 and proof['passed'] and proof['source'] == result['source']
    assert proof['scope'] == 'six_planets_twelve_paid_round_trips_supplied_charts_fuel_portable_terminals'
    assert 'error' not in proof and 'incompleteCase' not in proof
    assert len(proof['initial']) == len(proof['after']) == len(proof['sockets']) == 2
    sockets = proof['sockets']
    assert len({s['remote'] for s in sockets}) == 2
    assert all(not s['operator'] and not s['memory'] and '127.0.0.1' in s['remote'] for s in sockets)
    assert len(proof['cases']) == 12
    operations = set()
    for role, client in enumerate(result['clients']):
        assert client['name'] == ('FinalOne' if role == 0 else 'FinalTwo')
        start = proof['initial'][role]
        owner = base.ilum.uid(start['UUID'])
        assert sockets[role]['owner'] == start['UUID']
        assert len(start['Inventory']) == 8 and atlas(start)['revision'] == 0
        expected = [{'id': MOD+'galactic_terminal', 'count': 6, 'Slot': 0},
                    {'id': MOD+'speeder_energy_cell', 'count': 12, 'Slot': 1}]
        expected += [{'id': MOD+p+'_coordinates', 'count': 1, 'Slot': i+2} for i, p in enumerate(PLANETS)]
        assert start['Inventory'] == expected
        previous = start
        rows = [c for c in proof['cases'] if c['role'] == role]
        assert [c['planet'] for c in rows] == [MOD+p for p in PLANETS]
        for index, case in enumerate(rows):
            planet = case['planet']
            before = case['before']
            assert before['UUID'] == start['UUID'] and before['Dimension'] == 'minecraft:overworld'
            assert before['Inventory'] == previous['Inventory'] and atlas(before) == atlas(previous)
            expected_inventory = debit(before['Inventory'], planet+'_coordinates', 1)
            for name, kind, cost, dimension, revision in (
                ('decoded', 'DISCOVER', 1, 'minecraft:overworld', index*3+1),
                ('arrived', 'OUTBOUND', 2, planet, index*3+2),
                ('returned', 'RETURN', 0, 'minecraft:overworld', index*3+3),
            ):
                snapshot = case[name]['player']
                journal = case[name]['journal']
                if name == 'arrived':
                    expected_inventory = debit(expected_inventory, MOD+'speeder_energy_cell', 2)
                if name == 'returned':
                    expected_inventory = debit(expected_inventory, MOD+'galactic_terminal', 1)
                assert snapshot['UUID'] == start['UUID'] and snapshot['Dimension'] == dimension
                assert snapshot['Inventory'] == expected_inventory
                assert atlas(snapshot)['revision'] == revision and 'pending' not in atlas(snapshot)
                assert set(atlas(snapshot)['knownPlanets']) == {MOD+p for p in PLANETS[:index+1]}
                assert bool(atlas(snapshot)['returnCredit']) == (name == 'arrived')
                assert journal['owner'] == start['UUID'] and journal['planet'] == planet
                assert journal['phase'] == 'DONE' and journal['kind'] == kind and journal['cost'] == cost
                operation = base.ilum.uid(journal['operation'])
                assert operation not in operations
                operations.add(operation)
                assert journal['after']['Inventory'] == snapshot['Inventory']
                active = copy.deepcopy(journal['after']['atlas'])
                active.pop('pending')
                assert active == atlas(snapshot)
            previous = case['returned']['player']
        final = load(world/f'playerdata/{owner}.dat')
        assert not final['Inventory'] and final['Dimension'] == 'minecraft:overworld'
        assert atlas(final) == atlas(previous) == atlas(proof['after'][role])
        assert load(world/f'data/legacyoftheforce/travel/{owner}.nbt') == rows[-1]['returned']['journal']
        profile = repo/f'run-final-client-{"one" if role == 0 else "two"}-{run}'
        cp = load(profile/'validation/final-runtime-client.nbt')
        assert cp['passed'] and cp['pid'] == client['pid'] and cp['owner'] == start['UUID']
        assert cp['server'] == '127.0.0.1:25589' and not cp['Inventory']
        assert cp['language'] == ('fr_fr' if role == 0 else 'en_us') and bool(cp['forcedSmallGui']) == (role == 0)
        actions = [a for a in cp['actions'] if 'kind' in a]
        assert [a['kind'] for a in actions] == ['travel_decode', 'travel_out', 'travel_return']*6
        placements = [a for a in cp['actions'] if 'placement' in a]
        assert [a['placement'] for a in placements] == list(PLANETS)
        for index, placement in enumerate(placements):
            assert placement['countBefore'] == 6-index and placement['countAfter'] == 5-index
            x, y, z = placement['position']
            chunk = base.ilum.read_chunk(world/f'dimensions/legacyoftheforce/{PLANETS[index]}/region', x//16, z//16)
            assert base.ilum.block(chunk, x, y, z) == MOD+'galactic_terminal'
            for label in ('decoded', 'out-confirm', 'arrived', 'portable', 'return-confirm', 'returned'):
                images = list((profile/'screenshots').glob(f'final-*-travel-{PLANETS[index]}-{label}.png'))
                assert len(images) == 1
                with Image.open(images[0]) as image:
                    assert image.size == (640, 360 if role == 0 else 480)
                    image.verify()
        log = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
        assert 'FINAL_NATIVE_CLIENT_PASS' in log and 'FINAL_NATIVE_CLIENT_FAILED' not in log and 'display=3' in log
    log = (repo/f'run-final-{run}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
    assert 'FINAL_VOYAGES_SERVER_PASS' in log and 'FINAL_VOYAGES_SERVER_FAILED' not in log and 'All dimensions are saved' in log
    assert len(operations) == 36
    return dict(run=run, source=result['source'], **artifact, nativeClients=2, planets=6, paidRoundTrips=12,
                uniqueDurableTransactions=36, portableTerminalsPlaced=12, framebufferPngs=72,
                suppliesAreFixtures=True, naturalSurvivalAcquisitionCertified=False, globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run')
    args = parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run), indent=2))
