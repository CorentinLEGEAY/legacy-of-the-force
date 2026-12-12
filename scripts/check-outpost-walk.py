"""Reconcile native survival waypoint crossings, original frames and unchanged saved worldgen."""
import argparse
import hashlib
import importlib.util
import json
import math
import os
from pathlib import Path
import re
from PIL import Image


def module(name,filename):
    spec=importlib.util.spec_from_file_location(name,Path(__file__).with_name(filename))
    value=importlib.util.module_from_spec(spec);spec.loader.exec_module(value);return value


saved=module('walk_saved','check-global-outpost-saves.py')
runtime=module('walk_runtime','check-final-runtime.py')


def verify(repo,run,java):
    assert re.fullmatch(r'rg[a-z0-9]{1,10}',run)
    record=repo/f'.tools/global-{run}'
    process=json.loads((record/'client-process.json').read_text(encoding='utf-8-sig'))
    assert process['exitCode']==0 and process['display']==3
    artifact=runtime.verify_artifact(repo);assert process['jarSha256']==artifact['jarSha256']
    profile=repo/f'run-global-client-{run}';world=repo/f'run-global-{run}/world'
    client=json.loads((profile/'validation/global-walk/review.json').read_text())
    assert client['passed'] and client['schemaVersion']==1 and client['pid']==process['pid']
    assert client['source']==process['source'] and client['artifactSha256']==artifact['jarSha256']
    assert len(client['results'])==6 and {r['planet'] for r in client['results']}==set(saved.PLANETS)
    sessions=list((world/'validation/global-walk').glob('session-*'));assert len(sessions)==1
    assert not (sessions[0]/'failed.json').exists()
    server_pid=int(sessions[0].name.removeprefix('session-'));assert server_pid!=client['pid']
    checks=[]
    for row in client['results']:
        planet=row['planet'];proof=json.loads((sessions[0]/f'{planet}.json').read_text())
        assert proof['passed'] and proof['schemaVersion']==1 and proof['planet']==planet and proof['serverPid']==server_pid
        assert proof['owner']==client['owner']
        assert proof['initialPlacementFixture'] and proof['initialHealthFoodFixture'] and proof['inheritedEffectsCleared'] and not proof['paidTravelCertified']
        assert not proof['memoryConnection'] and proof['endpoint'].startswith('/127.0.0.1:') and proof['operator']
        assert proof['dimension']==row['dimension']==f'legacyoftheforce:{planet}'
        assert proof['verifiedHeadroomBeforeAndAfter'] and proof['layoutVersion']==2
        points=proof['waypoints'];assert len(points)==proof['checkpoints']==row['checkpoints']
        assert 2<=len(points)<=32 and len(points)%2==0 and points[-1]==proof['origin']
        half=len(points)//2;assert points[half:]==list(reversed([proof['origin']]+points[:half-1]))
        visited=proof['visited'];assert len(visited)==len(points)
        for index,(point,actual) in enumerate(zip(points,visited)):
            assert actual['index']==index and math.hypot(actual['x']-point[0]-.5,actual['z']-point[2]-.5)<.35
            assert abs(actual['y']-point[1])<.65
            assert index==0 or actual['tick']>visited[index-1]['tick']
        samples=proof['samples'];assert len(samples)>=4 and proof['nativeTicks']>=20
        assert all(math.isfinite(r[k]) for r in samples for k in ('x','y','z'))
        assert all(samples[i]['tick']<samples[i+1]['tick'] for i in range(len(samples)-1))
        assert row['passed'] and row['nativeFrames']>30 and row['display']=='3' and row['pid']==client['pid']
        assert row['screenshot']==f'outpost-walk-{planet}.png';picture=profile/'screenshots'/row['screenshot']
        with Image.open(picture) as image:assert image.size==(1280,720);image.verify()
        checks.append(dict(planet=planet,nativeCheckpoints=len(points),nativeTicks=proof['nativeTicks'],
                           screenshot=picture.relative_to(repo).as_posix(),sha256=hashlib.sha256(picture.read_bytes()).hexdigest().upper()))
    classes=os.pathsep.join(str(repo/p) for p in ('build/classes/java/main','build/classes/java/gameTest'))
    disk=saved.verify(world,java,classes)
    assert all(c['verifiedSavedBlocks']==json.loads((sessions[0]/f'{c["planet"]}.json').read_text())['verifiedBlocksBeforeAndAfter'] for c in disk['cases'])
    source=json.loads((record/'source-world.json').read_text(encoding='utf-8-sig'));assert source['lockedSnapshot']
    source_root=Path(source['source']).resolve()
    for name,digest in source['files'].items():
        original=(source_root/name).resolve();assert original.is_relative_to(source_root)
        assert hashlib.sha256(original.read_bytes()).hexdigest().upper()==digest
    server_log=(world.parent/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
    client_log=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'All dimensions are saved' in server_log and 'OUTPOST_WALK_FAILED' not in server_log
    assert server_log.count('OUTPOST_WALK_PASS planet=')==6 and 'OUTPOST_WALK_CLIENT_FAILED' not in client_log and 'display=3' in client_log
    return dict(passed=True,run=run,**artifact,serverPid=server_pid,clientPid=client['pid'],cases=checks,
                verifiedSavedBlocks=sum(c['verifiedSavedBlocks'] for c in disk['cases']),sourceWorldUnchanged=True,
                scope='One real socket, survival walking and native jumps; initial health/food/placement and OP command fixtures',
                paidTravelCertified=False,continuousSurvivalAdventureCertified=False,artisticApprovalCertified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');parser.add_argument('--java',required=True,type=Path);args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.java.resolve()),indent=2))
