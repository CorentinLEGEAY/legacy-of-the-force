"""Reconcile two native socket views,32 real blocks, measured ticks and saved restoration."""
import argparse
import importlib.util
import json
import math
from pathlib import Path
import re
from PIL import Image
from read_nbt import load


def module(name, filename):
    spec=importlib.util.spec_from_file_location(name,Path(__file__).with_name(filename))
    result=importlib.util.module_from_spec(spec);spec.loader.exec_module(result);return result


base=module('load_base','check-final-runtime.py')
prep=module('load_entities','check-adventure-preparation.py')
MOD=base.MOD


def progress(raw):return raw['neoforge:attachments'][MOD+'player_progress']
def p95(values):return sorted(values)[math.ceil(len(values)*.95)-1]
def moved(rows):return max(r['centerX'] for r in rows)-min(r['centerX'] for r in rows)>.05


def verify(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['loadProfile'] and not result['planetVoyages'] and not result['assetGallery'] and not result['recoveryFromRun']
    assert result['observed'] and result['failure'] is None and result['serverExitCode']==0 and not result['serverStillLive']
    assert len(result['clients'])==2 and all(c['exitCode']==0 and not c['forced'] for c in result['clients'])
    artifact=base.verify_artifact(repo);assert artifact['jarSha256']==result['jarSha256'].upper()
    world=repo/f'run-final-{run}/world';proof=load(world/'validation/final-load-server.nbt')
    assert proof['schemaVersion']==1 and proof['passed'] and proof['error']=='' and proof['source']==result['source']
    assert proof['scope']=='two_native_sockets_level100_capacity10000_32dirt_60second_load'
    assert len({proof['pid'],*[c['pid'] for c in result['clients']]})==3
    native=proof['nativeTickNanos'];observed=proof['observedTickNanos']
    assert proof['tickSamples']==len(native)==len(observed)==1200 and min(native)>0 and min(observed)>0
    wall=(proof['wallEndNanos']-proof['wallStartNanos'])/1e9;assert wall>0
    tps=1199/wall;assert tps>=18 and p95(observed)<=50_000_000
    assert proof['energyBefore']==10000>proof['energyAfterGrab']>proof['energyAfter']>0
    assert len(proof['sockets'])==2 and len({s['remote'] for s in proof['sockets']})==2
    assert all(not s['memory'] and not s['operator'] for s in proof['sockets'])
    assert [s['name'] for s in proof['sockets']]==['FinalOne','FinalTwo']
    assert len(proof['held'])==32 and all(e['block_state']['Name']=='minecraft:dirt' for e in proof['held'])
    held={base.ilum.uid(e['UUID']) for e in proof['held']};assert len(held)==32
    samples=proof['samples'];assert len(samples)==60 and moved(samples)
    assert all(s['server.players']==2 and s['force.moving_blocks']==32 and s['force.group_sessions']==1 for s in samples)
    assert [s['gameTime'] for s in samples]==list(range(proof['measurementStartGameTime'],proof['measurementStartGameTime']+1200,20))
    assert all(a['energy']>b['energy'] for a,b in zip(samples,samples[1:]))
    assert len(proof['sources'])==32 and len({tuple(s['pos']) for s in proof['sources']})==32
    chunks={}
    for source in proof['sources']:
        x,y,z=source['pos'];key=x//16,z//16
        if key not in chunks:chunks[key]=base.ilum.read_chunk(world/'region',*key)
        assert base.ilum.block(chunks[key],x,y,z)==source['block']=='minecraft:dirt'
    entities=prep.entities(world)
    assert not any(e['id']=='minecraft:block_display' and e.get('NeoForgeData',e.get('ForgeData',{})).get('legacyoftheforce:block_move')==1 for e in entities)
    assert proof['finalMetrics']['force.moving_blocks']==proof['finalMetrics']['force.group_sessions']==0
    client_reports=[]
    for role,client in enumerate(result['clients']):
        assert client['name']==['FinalOne','FinalTwo'][role]
        profile=repo/f'run-final-client-{"one" if role==0 else "two"}-{run}'
        cp=load(profile/'validation/final-runtime-client.nbt')
        assert cp['passed'] and cp['pid']==client['pid'] and cp['owner']==proof['sockets'][role]['owner']
        assert cp['server']=='127.0.0.1:25589' and cp['language']==['fr_fr','en_us'][role] and not cp['forcedSmallGui']
        rows=cp['loadSamples'];assert len(rows)==65 and [r['elapsedTicks'] for r in rows]==list(range(0,1281,20))
        assert all(r['count']==32 and 0<r['fps']<=1000 for r in rows) and moved(rows)
        assert {base.ilum.uid(e['id']) for e in rows[0]['ids']}==held
        matched=[]
        for row in rows:
            if samples[0]['gameTime']<=row['gameTime']<=samples[-1]['gameTime']:
                nearest=min(samples,key=lambda s:abs(s['gameTime']-row['gameTime']))
                tick_delta=abs(nearest['gameTime']-row['gameTime'])
                distance=math.sqrt(sum((row['center'+axis]-nearest['center'+axis])**2 for axis in 'XYZ'))
                assert tick_delta<=10 and distance<=.15, 'Native client group center must match the server at the sampled game time'
                matched.append(distance)
        assert len(matched)>=58,'Both clients must overlap almost the entire measured server interval'
        assert len(cp['frames'])==4
        for frame in cp['frames']:
            with Image.open(profile/'screenshots'/frame['file']) as image:assert image.size==(1280,720);image.verify()
        assert cp['Inventory']==[]
        original=proof['initial'][role];final=proof['finalPlayers'][role]
        saved=load(world/f'playerdata/{base.ilum.uid(original["UUID"])}.dat')
        assert final['UUID']==saved['UUID']==original['UUID'] and final['Inventory']==saved['Inventory']==original['Inventory']==[]
        for raw in (original,final,saved):
            p=progress(raw);assert p['level']==100 and p['skillPoints']==99 and p['maxForceEnergy']==10000
            assert p['totalXpEarned']==progress(original)['totalXpEarned'] and p['alignmentTenths']==progress(original)['alignmentTenths']
        assert progress(final)['forceEnergy']==progress(saved)['forceEnergy']
        log=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
        assert 'FINAL_NATIVE_CLIENT_PASS' in log and 'FINAL_NATIVE_CLIENT_FAILED' not in log and 'display=3' in log
        client_reports.append(dict(name=client['name'],pid=client['pid'],samples=len(rows),matchedServerSamples=len(matched),maximumGroupCenterErrorBlocks=max(matched),minimumFps=min(r['fps'] for r in rows),meanFps=sum(r['fps'] for r in rows)/len(rows),maximumFps=max(r['fps'] for r in rows)))
    log=(repo/f'run-final-{run}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'FINAL_LOAD_SERVER_PASS' in log and 'FINAL_LOAD_SERVER_FAILED' not in log and 'All dimensions are saved' in log
    return dict(run=run,source=result['source'],**artifact,nativeServerPid=proof['pid'],nativeSocketClients=client_reports,
                blocks=32,serverSamples=1200,wallSeconds=wall,effectiveTps=tps,nativeP95Ms=p95(native)/1e6,
                observedP95Ms=p95(observed)/1e6,observedMaximumMs=max(observed)/1e6,
                energyBefore=proof['energyBefore'],energyAfter=proof['energyAfter'],originalBlocksRestored=True,
                defaultBalanceCertified=False,speederRenderingGainCertified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run),indent=2))
