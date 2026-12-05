"""Read-only advanced paid-world reload and station floor observations; no craft/travel replay."""
import argparse
from datetime import datetime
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


def verify(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/adventure-continuation-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['continueJourney'] and result['observeOnly']
    assert result['observed'] and result['serverExitCode']==0 and not result['killed']
    assert len(result['clients'])==2 and all(c['exitCode']==0 and not c['forced'] for c in result['clients'])
    source_run=result['sourceWorld'];assert re.fullmatch(r'[a-z0-9_-]{1,12}',source_run) and source_run!=run
    previous=json.loads((repo/f'.tools/adventure-continuation-{source_run}-result.json').read_text(encoding='utf-8-sig'))
    assert previous['observed'] and previous['serverExitCode']==0 and not previous['killed']
    assert datetime.fromisoformat(result['startedUtc'])>datetime.fromisoformat(previous['finishedUtc'])
    source=repo/f'run-adventure-{source_run}/world';world=repo/f'run-adventure-{run}/world'
    hashes=json.loads((repo/f'.tools/adventure-continuation-{run}-source.json').read_text(encoding='utf-8-sig'))
    assert hashes['sourceRun']==source_run and len({r['path'] for r in hashes['files']})==len(hashes['files'])
    assert {str(p.relative_to(source)) for p in source.rglob('*') if p.is_file() and p.name!='session.lock'}=={r['path'] for r in hashes['files']}
    for row in hashes['files']:
        path=(source/row['path']).resolve();assert path.is_relative_to(source.resolve())
        assert hashlib.sha256(path.read_bytes()).hexdigest().upper()==row['sha256']
    for name in ('adventure-journey-server','adventure-personalization-stage','adventure-crystal-stage','adventure-duel-stage','adventure-recovery-server','adventure-continuation-server'):
        assert (source/f'validation/{name}.nbt').read_bytes()==(world/f'validation/{name}.nbt').read_bytes()
    old=load(source/'validation/adventure-continuation-server.nbt');assert old['passed']
    proof=load(world/'validation/adventure-observation-server.nbt')
    recovery=load(world/'validation/adventure-observation-recovery-server.nbt')
    assert proof['passed'] and proof['schemaVersion']==1 and proof['source']==result['source']
    assert proof['scope']=='paid_atlas_reload_real_equipment_observation_no_crafting'
    assert proof['jvmStartedEpochMillis']>datetime.fromisoformat(previous['finishedUtc']).timestamp()*1000
    assert recovery['sourcePid']==old['pid'] and recovery['pid']==proof['pid']
    assert len(proof['before'])==len(recovery['players'])==len(recovery['vehicles'])==len(proof['sockets'])==2
    assert len({s['remote'] for s in proof['sockets']})==2 and all(not s['memory'] and not s['operator'] and '127.0.0.1' in s['remote'] for s in proof['sockets'])
    assert len({proof['pid'],*(c['pid'] for c in result['clients'])})==3
    assert len(proof['snapshots'])==4 and len(proof['floorFaces'])==6
    assert all(f['visible'] for f in proof['floorFaces'])
    for floor in proof['floorFaces']:
        x,y,z=floor['position'];chunk=base.ilum.read_chunk(world/'region',x//16,z//16)
        assert base.ilum.block(chunk,x,y,z)=='minecraft:stone'
        assert base.ilum.block(chunk,x,y+1,z) in {MOD+n for n in ('saber_workshop','speeder_garage','galactic_terminal')}
    props={p['station']:p for p in proof['stationProperties']}
    assert set(props)=={'saber_workshop','speeder_garage','galactic_terminal','kinetic_receiver','crystal_inspector','speeder_charger','equipment_display'}
    assert all(not p['canOcclude'] for p in props.values()) and not props['kinetic_receiver']['poweredCanOcclude']
    assert all(props[k]['fullCollision'] for k in ('saber_workshop','speeder_garage','galactic_terminal','kinetic_receiver'))
    for role,client in enumerate(result['clients']):
        assert client['name']==('AdventureOne' if role==0 else 'AdventureTwo')
        baseline=next(r['player'] for r in old['snapshots'] if r['role']==role and r['phase']=='FINISHED')
        owner=base.ilum.uid(baseline['UUID']);original=load(source/f'playerdata/{owner}.dat')
        rows=[r for r in proof['snapshots'] if r['role']==role]
        assert [r['phase'] for r in rows]==['VIEWED','FINISHED']
        for raw in (original,proof['before'][role],recovery['players'][role],*(r['player'] for r in rows),load(world/f'playerdata/{owner}.dat')):
            assert raw['UUID']==baseline['UUID'] and raw['Inventory']==baseline['Inventory'] and raw['Pos']==baseline['Pos']
            for key in ('player_progress','travel_state','speeder_assembly_receipt','speeder_recharge_receipt','boss_loot_receipt'):
                assert raw['neoforge:attachments'][MOD+key]==baseline['neoforge:attachments'][MOD+key]
            for key in ('learned_powers','power_mastery','speeder_blueprint_library'):
                assert raw['neoforge:attachments'].get(MOD+key)==baseline['neoforge:attachments'].get(MOD+key)
        atlas=baseline['neoforge:attachments'][MOD+'travel_state']
        assert atlas['revision']==6 and set(atlas['knownPlanets'])=={MOD+'ilum',MOD+'tatooine'} and not atlas['returnCredit'] and 'pending' not in atlas
        assert (source/f'data/legacyoftheforce/travel/{owner}.nbt').read_bytes()==(world/f'data/legacyoftheforce/travel/{owner}.nbt').read_bytes()
        profile=repo/f'run-adventure-client-{"one" if role==0 else "two"}-{run}'
        cp=load(profile/'validation/adventure-observation-client.nbt')
        assert cp['passed'] and cp['observeOnly'] and cp['pid']==client['pid'] and cp['owner']==baseline['UUID']
        assert cp['before']==cp['Inventory']==baseline['Inventory'] and not cp['crafts'] and 'terminal' not in cp
        assert cp['language']==('fr_fr' if role==0 else 'en_us')
        expected=('world-workshop','world-garage','world-terminal','saber-right','saber-left','saber-third')
        assert [f['name'] for f in cp['frames']]==list(expected)
        saber=next(s for s in baseline['Inventory'] if s['id']==MOD+'lightsaber')['components'][MOD+'saber_assembly']
        assert bool(saber['active'])==('crystal' in saber)
        for frame in cp['frames']:
            assert frame['dimension']=='minecraft:overworld'
            assert frame['held']['components'][MOD+'saber_assembly']==saber
            with Image.open(profile/'screenshots'/frame['file']) as image:assert image.size==(1280,720);image.verify()
        assert next(f for f in cp['frames'] if f['name']=='saber-left')['arm']=='LEFT'
        log=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
        assert 'ADVENTURE_OBSERVATION_CLIENT_PASS' in log and 'ADVENTURE_RECOVERY_CLIENT_FAILED' not in log and 'display=3' in log
    vehicles=[e for e in prep.entities(world) if e['id']==MOD+'speeder']
    assert len(vehicles)==2
    for expected in recovery['vehicles']:
        actual=next(e for e in vehicles if e['UUID']==expected['UUID']);assert actual['vehicleState']==expected['vehicleState']
    log=(repo/f'run-adventure-{run}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'ADVENTURE_OBSERVATION_SERVER_PASS' in log and 'ADVENTURE_OBSERVATION_SERVER_FAILED' not in log and 'All dimensions are saved' in log
    artifact=base.verify_artifact(repo);assert artifact['jarSha256']==result['jarSha256'].upper()
    return dict(run=run,sourceWorld=source_run,source=result['source'],**artifact,nativeClients=2,
                paidAtlasNativeReloads=2,visibleNativeFloorFaces=6,stationPropertiesChecked=7,realEquipmentFrames=12,
                sourceWorldUnchanged=True,noCraftOrTravelReplay=True,soloCertified=False,humanArtOrListeningApprovalCertified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run),indent=2))
