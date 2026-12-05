"""Verify native paid continuation and real owned equipment. Not natural acquisition of the original kit, solo, balance or human listening."""
import argparse
from collections import Counter
import copy
import hashlib
import importlib.util
import json
from pathlib import Path
import re
from PIL import Image
from read_nbt import load

def module(name, filename):
    spec=importlib.util.spec_from_file_location(name,Path(__file__).with_name(filename))
    result=importlib.util.module_from_spec(spec);spec.loader.exec_module(result);return result

base=module('final_runtime','check-final-runtime.py')
prep=module('preparation','check-adventure-preparation.py')
MOD=base.MOD
PHASES=('VIEWED','CRAFTED','DECODED','ARRIVED','PLACED','RETURNED','FINISHED')


def stock(inventory):
    result=Counter()
    for raw in inventory:
        stack=copy.deepcopy(raw);stack.pop('Slot',None);count=stack.pop('count')
        if stack.get('components')=={}:stack.pop('components')
        result[json.dumps(stack,sort_keys=True)]+=count
    return +result


def itemkey(item):return json.dumps({'id':item},sort_keys=True)
def debit(before, materials, output=None):
    result=stock(before)
    for item,count in materials.items():
        key=itemkey(item);assert result[key]>=count,('Unfunded payment',item);result[key]-=count
    if output:
        assert not output.get('components')
        result[itemkey(output['id'])]+=output['count']
    return +result


def bill(repo, recipe):
    if recipe=='minecraft:compass':
        return {'minecraft:iron_ingot':4,'minecraft:redstone':1}, {'id':'minecraft:compass','count':1}
    data=json.loads((repo/f'src/main/resources/data/legacyoftheforce/recipe/{recipe.split(":")[1]}.json').read_text(encoding='utf-8-sig'))
    if data['type']=='minecraft:crafting_shaped':
        counts=Counter(c for row in data['pattern'] for c in row if c!=' ')
        materials={data['key'][key]['item']:count for key,count in counts.items()}
    else:
        assert data['type']=='minecraft:crafting_shapeless'
        materials=Counter(ingredient['item'] for ingredient in data['ingredients'])
    return materials,data['result']


def atlas(player):return player['neoforge:attachments'][MOD+'travel_state']


def verify(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/adventure-continuation-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['continueJourney'] and result['observed'] and not result['killed'] and result['serverExitCode']==0
    assert len(result['clients'])==2 and all(c['exitCode']==0 and not c['forced'] for c in result['clients'])
    source_run=result['sourceWorld'];assert re.fullmatch(r'[a-z0-9_-]{1,12}',source_run) and source_run!=run
    source=repo/f'run-adventure-{source_run}/world';world=repo/f'run-adventure-{run}/world'
    hashes=json.loads((repo/f'.tools/adventure-continuation-{run}-source.json').read_text(encoding='utf-8-sig'))
    assert hashes['sourceRun']==source_run and len({r['path'] for r in hashes['files']})==len(hashes['files'])
    assert {str(p.relative_to(source)) for p in source.rglob('*') if p.is_file() and p.name!='session.lock'}=={r['path'] for r in hashes['files']}
    for row in hashes['files']:
        path=(source/row['path']).resolve();assert path.is_relative_to(source.resolve())
        assert hashlib.sha256(path.read_bytes()).hexdigest().upper()==row['sha256']
    for name in ('adventure-journey-server','adventure-personalization-stage','adventure-crystal-stage','adventure-duel-stage'):
        assert (source/f'validation/{name}.nbt').read_bytes()==(world/f'validation/{name}.nbt').read_bytes()
    paint=load(source/'validation/adventure-personalization-stage.nbt')
    proof=load(world/'validation/adventure-continuation-server.nbt')
    recovery=load(world/'validation/adventure-recovery-server.nbt')
    assert proof['schemaVersion']==1 and proof['passed'] and proof['source']==result['source']
    assert proof['scope']=='paid_adventure_real_owned_equipment_native_crafting_tatooine_round_trip'
    assert len(proof['before'])==len(recovery['players'])==2 and len(proof['snapshots'])==14
    assert len(proof['sockets'])==2 and len({s['remote'] for s in proof['sockets']})==2
    assert all(not s['memory'] and not s['operator'] and '127.0.0.1' in s['remote'] for s in proof['sockets'])
    assert len({proof['pid'],*(c['pid'] for c in result['clients'])})==3
    operations=set();frames=0
    for role,client in enumerate(result['clients']):
        assert client['name']==('AdventureOne' if role==0 else 'AdventureTwo')
        before=proof['before'][role];owner=base.ilum.uid(before['UUID'])
        original=load(source/f'playerdata/{owner}.dat')
        assert before['UUID']==paint['players'][role]['UUID'] and before['Inventory']==original['Inventory']==paint['players'][role]['Inventory']
        assert proof['sockets'][role]['owner']==before['UUID'] and proof['sockets'][role]['name']==client['name']
        assert atlas(before)['revision']==3 and set(atlas(before)['knownPlanets'])=={MOD+'ilum'}
        rows=[r for r in proof['snapshots'] if r['role']==role]
        assert [r['phase'] for r in rows]==list(PHASES)
        viewed,crafted,decoded,arrived,placed,returned,finished=[r['player'] for r in rows]
        assert viewed['Inventory']==before['Inventory'] and viewed['Pos']==before['Pos']
        for raw in (before,*(r['player'] for r in rows)):
            assert raw['UUID']==before['UUID']
            for key in ('player_progress','speeder_assembly_receipt','speeder_recharge_receipt','boss_loot_receipt'):
                assert raw['neoforge:attachments'][MOD+key]==before['neoforge:attachments'][MOD+key]
        profile=repo/f'run-adventure-client-{"one" if role==0 else "two"}-{run}'
        cp=load(profile/'validation/adventure-continuation-client.nbt')
        assert cp['passed'] and cp['pid']==client['pid'] and cp['owner']==before['UUID'] and cp['before']==before['Inventory']
        assert cp['language']==('fr_fr' if role==0 else 'en_us')
        has_chart=stock(before['Inventory'])[itemkey(MOD+'tatooine_coordinates')]>0
        expected_recipes=[] if has_chart else ['minecraft:compass',MOD+'tatooine_coordinates']
        expected_recipes.append(MOD+'galactic_terminal')
        assert [c['recipe'] for c in cp['crafts']]==expected_recipes
        previous=viewed['Inventory']
        for craft in cp['crafts']:
            assert craft['grid']==3 and craft['clicks']>0 and stock(craft['before']['Inventory'])==stock(previous)
            materials,output=bill(repo,craft['recipe'])
            assert craft['result']['id']==output['id'] and craft['result']['count']==output['count']
            assert stock(craft['after']['Inventory'])==debit(previous,materials,output)
            previous=craft['after']['Inventory']
        assert stock(crafted['Inventory'])==stock(previous)
        assert stock(decoded['Inventory'])==debit(crafted['Inventory'],{MOD+'tatooine_coordinates':1})
        assert stock(arrived['Inventory'])==debit(decoded['Inventory'],{MOD+'speeder_energy_cell':2})
        assert stock(placed['Inventory'])==debit(arrived['Inventory'],{MOD+'galactic_terminal':1})
        assert returned['Inventory']==placed['Inventory']==finished['Inventory']==cp['Inventory']
        for row,kind,cost,revision,dimension,credit in (
            (rows[2],'DISCOVER',1,4,'minecraft:overworld',False),
            (rows[3],'OUTBOUND',2,5,MOD+'tatooine',True),
            (rows[5],'RETURN',0,6,'minecraft:overworld',False),
        ):
            journal=row['journal'];raw=row['player']
            assert journal['owner']==before['UUID'] and journal['planet']==MOD+'tatooine' and journal['phase']=='DONE'
            assert journal['kind']==kind and journal['cost']==cost and journal['after']['Inventory']==raw['Inventory']
            active=copy.deepcopy(journal['after']['atlas']);active.pop('pending');assert active==atlas(raw)
            assert atlas(raw)['revision']==revision and bool(atlas(raw)['returnCredit'])==credit and raw['Dimension']==dimension
            assert set(atlas(raw)['knownPlanets'])=={MOD+'ilum',MOD+'tatooine'}
            operation=base.ilum.uid(journal['operation']);assert operation not in operations;operations.add(operation)
        x,y,z=rows[4]['terminal'];assert [x,y,z]==cp['terminal']
        chunk=base.ilum.read_chunk(world/'dimensions/legacyoftheforce/tatooine/region',x//16,z//16)
        assert base.ilum.block(chunk,x,y,z)==MOD+'galactic_terminal'
        final=load(world/f'playerdata/{owner}.dat');assert final['Inventory']==finished['Inventory'] and atlas(final)==atlas(finished)
        assert load(world/f'data/legacyoftheforce/travel/{owner}.nbt')==rows[5]['journal']
        names=('world-workshop','world-garage','world-terminal','saber-right','saber-left','saber-third','tatooine-arrival','portable-placed','home-returned')
        assert [f['name'] for f in cp['frames']]==list(names)
        original_saber=next(s for s in original['Inventory'] if s['id']==MOD+'lightsaber')['components'][MOD+'saber_assembly']
        for name in names:
            frame=next(f for f in cp['frames'] if f['name']==name)
            image=profile/'screenshots'/frame['file']
            with Image.open(image) as png:assert png.size==(1280,720);png.verify()
            frames+=1
            if name in ('saber-right','saber-left','saber-third'):
                actual=frame['held']['components'][MOD+'saber_assembly']
                expected=copy.deepcopy(original_saber)
                if 'crystal' in expected:expected['active']=not expected['active']
                assert actual==expected
        assert next(f for f in cp['frames'] if f['name']=='saber-left')['arm']=='LEFT'
        if 'crystal' in original_saber:
            assert {MOD+'saber_ignite',MOD+'saber_extinguish'} <= {s['id'] for s in cp['soundChannels'] if s['volume']>0}
        log=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
        assert 'ADVENTURE_CONTINUATION_CLIENT_PASS' in log and 'ADVENTURE_RECOVERY_CLIENT_FAILED' not in log and 'display=3' in log
    vehicles=[e for e in prep.entities(world) if e['id']==MOD+'speeder']
    assert len(vehicles)==2
    for expected in paint['vehicles']:
        actual=next(e for e in vehicles if e['UUID']==expected['UUID'])
        assert actual['vehicleState']==expected['vehicleState']
    log=(repo/f'run-adventure-{run}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'ADVENTURE_CONTINUATION_SERVER_PASS' in log and 'ADVENTURE_CONTINUATION_SERVER_FAILED' not in log and 'All dimensions are saved' in log
    artifact=base.verify_artifact(repo);assert artifact['jarSha256']==result['jarSha256'].upper()
    return dict(run=run,sourceWorld=source_run,source=result['source'],**artifact,nativeClients=2,
                realOwnedEquipmentFrames=18,paidTatooineRoundTrips=2,uniqueDurableTravelTransactions=len(operations),
                sourceWorldUnchanged=True,originalPaintedSpeeders=2,nativeSaberAudioChannelsObserved=True,
                originalKitNaturalAcquisitionCertified=False,humanListeningOrArtApprovalCertified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run),indent=2))
