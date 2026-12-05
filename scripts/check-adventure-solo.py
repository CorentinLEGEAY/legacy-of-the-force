"""Verify paid-owner gameplay and a second real integrated JVM. No grant, boss-fight or load certification."""
import argparse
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
paid=module('paid','check-adventure-continuation.py')
prep=module('preparation','check-adventure-preparation.py')
MOD=base.MOD


def progress(raw):return raw['neoforge:attachments'][MOD+'player_progress']
def atlas(raw):return raw['neoforge:attachments'][MOD+'travel_state']
def learned(raw):return raw['neoforge:attachments'][MOD+'learned_powers']['powers']


def verify(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/solo-adventure-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['observed'] and result['failure'] is None
    assert len(result['jvms'])==2 and [j['mode'] for j in result['jvms']]==['First','Reload']
    assert all(j['observed'] and j['failure'] is None and j['exitCode']==0 and not j['forced'] for j in result['jvms'])
    source_run=result['sourceWorld'];assert re.fullmatch(r'[a-z0-9_-]{1,12}',source_run)
    source=repo/f'run-adventure-{source_run}/world';profile=repo/f'run-adventure-solo-{run}';world=profile/'saves/AdventureSolo'
    hashes=json.loads((repo/f'.tools/solo-adventure-{run}-source.json').read_text(encoding='utf-8-sig'))
    assert hashes['sourceRun']==source_run and len({r['path'] for r in hashes['files']})==len(hashes['files'])
    assert {str(p.relative_to(source)) for p in source.rglob('*') if p.is_file() and p.name!='session.lock'}=={r['path'] for r in hashes['files']}
    for row in hashes['files']:
        path=(source/row['path']).resolve();assert path.is_relative_to(source.resolve())
        assert hashlib.sha256(path.read_bytes()).hexdigest().upper()==row['sha256']
    original=load(source/f'playerdata/{result["owner"]}.dat')
    assert (source/f'playerdata/{result["peer"]}.dat').read_bytes()==(world/f'playerdata/{result["peer"]}.dat').read_bytes()
    first=load(world/'validation/solo-adventure-first-server.nbt');second=load(world/'validation/solo-adventure-reload-server.nbt')
    for index,(mode,proof) in enumerate((('first',first),('reload',second))):
        assert proof['schemaVersion']==1 and proof['passed'] and proof['mode']==mode and proof['source']==result['source'] and 'error' not in proof
        assert proof['serverClass']=='net.minecraft.client.server.IntegratedServer' and proof['singleplayerOwner'] and proof['memoryConnection']
        assert proof['owner']==original['UUID'] and proof['pid']==result['jvms'][index]['pid']
        cp=load(profile/f'validation/solo-adventure-{mode}-client.nbt')
        assert cp['passed'] and cp['pid']==proof['pid'] and cp['owner']==original['UUID']
        log=(repo/f'.tools/solo-adventure-{run}-{mode}-native.log').read_text(encoding='utf-8',errors='replace')
        assert 'SOLO_ADVENTURE_SERVER_PASS' in log and 'SOLO_ADVENTURE_CLIENT_PASS' in log and 'All dimensions are saved' in log and 'display=3' in log
        assert 'SOLO_ADVENTURE_SERVER_FAILED' not in log and 'SOLO_ADVENTURE_CLIENT_FAILED' not in log
        for frame in cp['frames']:
            with Image.open(profile/'screenshots'/frame['file']) as image:assert image.size==(1280,720);image.verify()
    assert second['jvmStartedEpochMillis']>first['jvmStartedEpochMillis']
    phases=('LEARNED','SABER_OFF','SABER_ON','LEAP','BLOCK_DENIED','MOUNTED','DRIVEN','PARKED','CRAFTED','AWAY','PLACED','HOME','FINISHED')
    rows={r['phase']:r for r in first['snapshots']}
    assert [r['phase'] for r in first['snapshots']]==list(phases)
    assert first['baseline']['Inventory']==first['loaded']['Inventory']==original['Inventory']
    assert progress(first['loaded'])==progress(original) and progress(original)['skillPoints']==10
    assert atlas(first['loaded'])==atlas(original) and atlas(original)['revision']==6
    for row in first['snapshots']:
        p=progress(row['player'])
        assert p['skillPoints']==9 and p['level']==progress(original)['level']==11 and p['totalXpEarned']==progress(original)['totalXpEarned']
        assert p['alignmentTenths']==progress(original)['alignmentTenths']
        assert {MOD+'sense',MOD+'leap'} <= set(learned(row['player']))
    saber=lambda raw:next(s for s in raw['Inventory'] if s['id']==MOD+'lightsaber')['components'][MOD+'saber_assembly']
    assert not saber(rows['SABER_OFF']['player'])['active']
    assert saber(rows['SABER_ON']['player'])==saber(original) and rows['SABER_ON']['player']['Inventory']==original['Inventory']
    assert rows['LEAP']['maxY']>original['Pos'][1]+.2 and progress(rows['LEAP']['player'])['forceEnergy']<94
    assert rows['BLOCK_DENIED']['requiredStoneLevel']==35
    assert progress(rows['BLOCK_DENIED']['player'])['forceEnergy']==progress(rows['BLOCK_DENIED']['player'])['maxForceEnergy']
    assert rows['BLOCK_DENIED']['player']['Inventory']==original['Inventory']
    mounted=rows['MOUNTED']['vehicle'];driven=rows['DRIVEN']['vehicle']
    assert base.ilum.uid(mounted['UUID'])==base.ilum.uid(driven['UUID'])==result['vehicle']
    assert sum((mounted['Pos'][i]-driven['Pos'][i])**2 for i in (0,2))>.0001
    assert driven['vehicleState']['energy']<mounted['vehicleState']['energy']
    cp=load(profile/'validation/solo-adventure-first-client.nbt');assert len(cp['crafts'])==2 and cp['stoneLevelRefusal']
    previous=rows['PARKED']['player']['Inventory']
    for craft in cp['crafts']:
        assert craft['recipe']==MOD+'speeder_energy_cell' and craft['clicks']>0
        assert paid.stock(craft['before']['Inventory'])==paid.stock(previous)
        assert paid.stock(craft['after']['Inventory'])==paid.debit(previous,{'minecraft:copper_ingot':1,'minecraft:redstone':4},{'id':MOD+'speeder_energy_cell','count':1})
        previous=craft['after']['Inventory']
    assert paid.stock(rows['CRAFTED']['player']['Inventory'])==paid.stock(previous)
    away,home=rows['AWAY'],rows['HOME']
    assert paid.stock(away['player']['Inventory'])==paid.debit(previous,{MOD+'speeder_energy_cell':2})
    placed=rows['PLACED']
    assert paid.stock(placed['player']['Inventory'])==paid.debit(away['player']['Inventory'],{MOD+'galactic_terminal':1})
    assert placed['player']['Inventory']==home['player']['Inventory']
    tx,ty,tz=placed['terminal'];terminal_chunk=base.ilum.read_chunk(world/'dimensions/legacyoftheforce/ilum/region',tx//16,tz//16)
    assert base.ilum.block(terminal_chunk,tx,ty,tz)==MOD+'galactic_terminal'
    for row,kind,revision,dimension,credit in ((away,'OUTBOUND',7,MOD+'ilum',True),(home,'RETURN',8,'minecraft:overworld',False)):
        raw=row['player'];journal=row['journal']
        assert raw['Dimension']==dimension and atlas(raw)['revision']==revision and bool(atlas(raw)['returnCredit'])==credit and 'pending' not in atlas(raw)
        assert journal['owner']==original['UUID'] and journal['kind']==kind and journal['phase']=='DONE' and journal['after']['Inventory']==raw['Inventory']
    final_first=rows['FINISHED']['player'];assert final_first['Inventory']==home['player']['Inventory']
    assert [r['phase'] for r in second['snapshots']]==['FINISHED']
    before_second=load(profile/'validation/solo-reload-baseline-player.nbt')
    embedded=load(profile/'validation/solo-first-final-level.nbt')['Data']['Player']
    final=load(world/f'playerdata/{result["owner"]}.dat')
    for raw in (embedded,before_second,second['baseline'],second['loaded'],second['snapshots'][0]['player'],final,load(world/'level.dat')['Data']['Player']):
        assert raw['UUID']==original['UUID'] and raw['Inventory']==final_first['Inventory']
        assert progress(raw)==progress(before_second) and progress(raw)['skillPoints']==9
        assert set(learned(raw))==set(learned(final_first)) and atlas(raw)==atlas(final_first) and atlas(raw)['revision']==8
    chunk=base.ilum.read_chunk(world/'region',201//16,201//16);assert base.ilum.block(chunk,201,99,201)=='minecraft:stone'
    entities=prep.entities(world)
    assert not any(e.get('NeoForgeData',e.get('ForgeData',{})).get('legacyoftheforce:block_move')==1 for e in entities)
    vehicles=[e for e in entities if e['id']==MOD+'speeder'];assert len(vehicles)==2
    vehicle=next(e for e in vehicles if base.ilum.uid(e['UUID'])==result['vehicle'])
    assert vehicle['vehicleState']==second['snapshots'][0]['vehicle']['vehicleState']
    artifact=base.verify_artifact(repo);assert artifact['jarSha256']==result['jarSha256'].upper()
    return dict(run=run,sourceWorld=source_run,source=result['source'],**artifact,nativeIntegratedJvms=2,
                originalOwnerUuidRetained=True,earnedLeapPersisted=True,skillPointsSpent=1,stoneLevelGateRespected=True,
                ownedSpeederDriven=True,paidIlumRoundTrip=True,atlasRevision=8,offlinePeerFileUnchanged=True,
                sourceWorldUnchanged=True,bossCombatOrLoadCertified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run),indent=2))
