"""Reconcile the integrated two-socket UI route with native files and real PNGs.

This verifies the binary used by the named run, not newer sources. Image validity
is not an assertion of visual quality, narrator audio or a natural survival craft.
"""
import argparse
from collections import Counter
import importlib.util
import json
from pathlib import Path
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('recovery', Path(__file__).with_name('check-adventure-recovery.py'))
recovery = importlib.util.module_from_spec(spec)
spec.loader.exec_module(recovery)
MOD = recovery.MOD
RECEIPT = MOD+'saber_storage_receipt'
FRAMES = ['saber-world', 'saber-guard-early', 'saber-guard-late', 'profile', 'journal',
          'tree', 'practice', 'workshop-disabled', 'workshop-refusal', 'saber-orbit',
          'stand-menu', 'stand-world', 'force-inspection', 'garage', 'garage-orbit',
          'map-known', 'map-unknown']


def stock(items):
    result = Counter()
    for item in items:
        value = {k:v for k,v in item.items() if k not in ('Slot', 'count')}
        result[json.dumps(value, sort_keys=True)] += item['count']
    return result


def revision(player):
    return player.get('neoforge:attachments', {}).get(RECEIPT, {}).get('revision', 0)


def verify(repo, run, source, preparation, readers=False):
    base = recovery.verify(repo, run, source, preparation)
    world = repo/f'run-adventure-{run}/world'
    proof = load(world/'validation/v1-ui-server.nbt')
    assert proof['schemaVersion'] == 1 and proof['pid'] == base['pids'][0]
    assert proof['scope'] == 'two_sockets_original_paid_inventory_empty_station_fixtures'
    assert len(proof['before']) == 2 and len(proof['snapshots']) == 4
    snapshots = {(s['role'], s['phase']):s for s in proof['snapshots']}
    assert set(snapshots) == {(role,phase) for role in range(2) for phase in ('displayed','finished')}
    result = json.loads((repo/f'.tools/adventure-recovery-{run}-result.json').read_text(encoding='utf-8-sig'))
    frame_count = 0
    for role, before in enumerate(proof['before']):
        owner = recovery.prep.ilum.uid(before['UUID'])
        stages = [snapshots[role,phase] for phase in ('displayed','finished')]
        paid = [item for item in before['Inventory'] if item['id'] == MOD+'lightsaber']
        assert len(paid) == 1 and paid[0]['count'] == 1
        for stage in stages:
            player, display = stage['player'], stage['display']
            assert player['UUID'] == before['UUID'] and player['Pos'] == before['Pos']
            assert display['id'] == MOD+'equipment_display' and display[MOD+'display_schema'] == 1
            assert (display['x'],display['y'],display['z']) == (201+16*role,100,201)
            for key in ['player_progress','travel_state','speeder_assembly_receipt','speeder_recharge_receipt','boss_loot_receipt']:
                assert player['neoforge:attachments'][MOD+key] == before['neoforge:attachments'][MOD+key]
            assert stock(player['Inventory']+display.get('Items',[])) == stock(before['Inventory'])
        shown, finished = stages
        contents = {item['Slot']:item for item in shown['display']['Items']}
        assert set(contents) == {0,26}
        assert stock([contents[0]]) == stock(paid)
        assert contents[26] == {'Slot':26,'id':'minecraft:glass','count':1}
        assert finished['display'].get('Items',[]) == []
        assert finished['player']['Inventory'] == before['Inventory']
        # Only the two clicks moving the rare saber are journalled in each direction.
        # Ordinary glass clicks are native but do not claim a rare-storage receipt.
        assert revision(shown['player']) == revision(before)+2
        assert revision(finished['player']) == revision(before)+4
        marker = MOD+'saber_storage'
        identity = shown['display']['NeoForgeData'][marker]
        assert identity['schemaVersion'] == 1
        assert finished['display']['NeoForgeData'][marker] == identity
        x,y,z = (finished['display'][key] for key in ('x','y','z'))
        chunk = recovery.prep.ilum.read_chunk(world/'region',x//16,z//16)
        tile = next(b for b in chunk['block_entities'] if (b['x'],b['y'],b['z']) == (x,y,z))
        assert tile['id'] == MOD+'equipment_display' and tile.get('Items',[]) == []
        assert tile['NeoForgeData'][marker] == identity and tile[MOD+'display_schema'] == 1
        native = load(world/f'playerdata/{owner}.dat')
        assert native['Inventory'] == before['Inventory'] and native['Pos'] == before['Pos']
        assert native['neoforge:attachments'][RECEIPT] == finished['player']['neoforge:attachments'][RECEIPT]
        profile = repo/f'run-adventure-client-{["one","two"][role]}-{run}'
        client = load(profile/'validation/v1-ui-client.nbt')
        assert client['schemaVersion'] == 1 and client['role'] == role and client['owner'] == before['UUID']
        assert client['pid'] == result['clients'][role]['pid'] == base['pids'][role+1]
        assert client['before'] == client['Inventory'] == before['Inventory'] and client['nativeClicks'] == 11
        assert client['language'] == ['fr_fr','en_us'][role]
        assert [f['name'] for f in client['frames']] == FRAMES
        ticks = [f['tick'] for f in client['frames']]
        assert all(b>a for a,b in zip(ticks,ticks[1:]))
        for frame in client['frames']:
            assert (frame['width'],frame['height'],frame['guiWidth'],frame['guiHeight']) == (640,480,320,240)
            with Image.open(profile/f'screenshots/v1-ui-{frame["name"]}.png') as image:
                assert image.size == (640,480)
                image.verify()
            frame_count += 1
        by_name = {f['name']:f for f in client['frames']}
        assert by_name['map-known']['planet'] == 'ilum' and by_name['map-known']['known']
        assert by_name['map-unknown']['planet'] == 'jedha' and not by_name['map-unknown']['known']
        assert by_name['workshop-refusal']['status'] == 'MISSING'
        for name in ['garage','garage-orbit','map-known','map-unknown']:
            assert by_name[name]['Inventory'] == before['Inventory']
        log = (profile/'logs/latest.log').read_text(encoding='utf-8-sig')
        assert 'V1_UI_CLIENT_PASS' in log and 'V1_UI_CLIENT_FAILED' not in log
        assert 'Development window display=3 ' in log
        if readers:
            for screen in ['SkillScreen','QuestJournalScreen']:
                marker=f'V1_UI_READER role={role} screen={screen} lastLine='
                records=[line.split(marker,1)[1] for line in log.splitlines() if marker in line]
                assert len(records)==1 and 'inventoryUnchanged=true' in records[0],f'Missing native reader check: {screen}'
                if screen=='QuestJournalScreen':
                    assert int(records[0].split()[0])>0,'Journal must really exceed a page'
    log = (repo/f'run-adventure-{run}/logs/latest.log').read_text(encoding='utf-8-sig')
    assert 'V1_UI_SERVER_FINISHED' in log and 'V1_UI_SERVER_FAILED' not in log
    return {**base, 'scope':'named run binary only; empty display station fixtures',
            'displayNativeRoundTrips':2,'nativeClientClicks':22,'framebufferPngs':frame_count,
            'physicalResolution':[640,480],'guiResolution':[320,240],'languages':['fr_fr','en_us'],
            'displayPrivateSlotVerifiedServerSide':26,'sameRareComponentsAndFinalSlots':True,
            'nativeReaderChecks':4 if readers else 0,
            'visualQualityOrNarratorCertification':False,'newerSourcesCertified':False}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run'); parser.add_argument('--source',required=True)
    parser.add_argument('--preparation',required=True)
    parser.add_argument('--readers',action='store_true'); args=parser.parse_args()
    for value in (args.run,args.source,args.preparation):
        assert 1 <= len(value) <= 12 and all(c in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for c in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.source,args.preparation,args.readers),indent=2))
