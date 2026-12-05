"""Reconcile real two-socket vehicle Force, native renderer cache, paid maintenance and a recovery JVM."""
import argparse
from collections import Counter
import hashlib
import importlib.util
import json
from pathlib import Path
import re

from PIL import Image, ImageChops
from read_nbt import load


def module(name, filename):
    spec=importlib.util.spec_from_file_location(name,Path(__file__).with_name(filename))
    result=importlib.util.module_from_spec(spec);spec.loader.exec_module(result);return result


base=module('vehicle_base','check-final-runtime.py')
prep=module('vehicle_entities','check-adventure-preparation.py')
MOD='legacyoftheforce:'


def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest().upper()
def stock(items):
    out=Counter()
    for item in items:out[item['id']]+=item['count']
    return out
def stable(raw):
    out={k:raw[k] for k in ('Inventory','EnderItems',MOD+'personal_menu') if k in raw}
    attachments=raw.get('neoforge:attachments',{})
    out.update({k:attachments[k] for k in (MOD+'player_progress',MOD+'learned_powers',MOD+'power_mastery',MOD+'speeder_recharge_receipt') if k in attachments})
    return out
def unchanged_vehicle(before,after,except_fields):
    assert {k:v for k,v in before.items() if k not in except_fields}=={k:v for k,v in after.items() if k not in except_fields}
def near(a,b,tolerance=1e-7):assert abs(a-b)<tolerance,(a,b)


def manifest(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['observed'] and result['failure'] is None and not result['serverStillLive'] and result['serverExitCode']==0
    assert not any(result[k] for k in ('groupCut','groupRecoveryFromRun','recoveryFromRun','loadProfile','assetGallery','planetVoyages','workshopCut','workshopRecoveryFromRun'))
    assert len(result['clients'])==2 and all(c['exitCode']==0 and not c['forced'] for c in result['clients'])
    return result


def verify(repo,run,recovery):
    first,second=manifest(repo,run),manifest(repo,recovery)
    assert first['vehicleProfile'] and not first['vehicleRecoveryFromRun'] and not second['vehicleProfile'] and second['vehicleRecoveryFromRun']==run
    artifact=base.verify_artifact(repo);assert first['jarSha256']==second['jarSha256']==artifact['jarSha256']
    source=repo/f'run-final-{run}/world';world=repo/f'run-final-{recovery}/world'
    initial=load(source/'validation/final-vehicle-server.nbt');restored=load(world/'validation/final-vehicle-recovery.nbt')
    assert initial['passed'] and restored['passed'] and not initial['recovery'] and restored['recovery']
    assert initial['schemaVersion']==restored['schemaVersion']==1 and initial['source']==first['source'] and restored['source']==second['source']
    assert initial['vehicle']==restored['vehicle'] and restored['originalPid']==initial['pid'] and restored['sourceRun']==run
    pids=[initial['pid'],restored['pid'],*[c['pid'] for m in (first,second) for c in m['clients']]];assert len(set(pids))==6
    assert initial['batteryDrainedAsFixture']
    observations=initial['observations'];assert len(observations)==13
    by_kind={r['kind']:r for r in observations};assert len(by_kind)==13
    assert set(by_kind)=={'foreign','claim','stabilize','cooldown','brake','lift',*[f'paint{i}' for i in range(5)],'repair','recharge'}
    for kind in ('foreign','claim','cooldown'):
        row=by_kind[kind];assert not row.get('accepted',False) and not row['expectedAccepted']
        assert row['energyBefore']==row['energyAfterObservation']
    for kind in ('stabilize','brake','lift'):
        row=by_kind[kind];assert row['accepted'] and row['expectedAccepted'] and 0<=row['energyAfter']<row['energyBefore']
        assert row['energyAfterObservation']==row['energyAfter']
        before,after=row['beforeVehicle'],row['afterVehicle']
        unchanged_vehicle(before,after,{'speed','verticalSpeed','x','y','z'})
        assert before['vehicleId']==initial['vehicle']
        if kind=='stabilize':near(after['verticalSpeed'],before['verticalSpeed']*.25);near(after['speed'],before['speed'])
        if kind=='brake':near(after['speed'],before['speed']*.25);near(after['verticalSpeed'],before['verticalSpeed'])
        if kind=='lift':assert 0<after['y']-before['y']<=.1
    assert len(initial['liftSamples'])>=10
    base_y=by_kind['lift']['beforeVehicle']['y'];assert 1<=max(s['y'] for s in initial['liftSamples'])-base_y<=1.21
    for zone,dye in enumerate(('blue','orange','cyan','lime','red')):
        row=by_kind[f'paint{zone}'];before,after=row['beforeVehicle'],row['afterVehicle']
        unchanged_vehicle(before,after,{'blueprint','lastMaintenance'})
        left,right=before['blueprint'],after['blueprint'];key=('primary','secondary','accent','lighting','pattern')[zone]
        assert left.get(key)!=right[key]
        # Schema1 gains default appearance fields on the first extended appearance operation.
        assert left['blueprintId']==right['blueprintId'] and left['authorId']==right['authorId'] and left['modules']==right['modules']
        delta=stock(row['beforeItems']['Inventory'])-stock(row['afterItems']['Inventory'])
        assert delta==Counter({f'minecraft:{dye}_dye':1})
        assert not stock(row['afterItems']['Inventory'])-stock(row['beforeItems']['Inventory'])
    repaired=by_kind['repair'];assert repaired['beforeVehicle']['moduleHealth']!=repaired['afterVehicle']['moduleHealth']
    assert all(v==100 for v in repaired['afterVehicle']['moduleHealth'])
    assert stock(repaired['beforeItems']['Inventory'])-stock(repaired['afterItems']['Inventory'])==Counter({MOD+'speeder_repair_kit':1})
    charged=by_kind['recharge'];assert charged['beforeVehicle']['energy']==0 and charged['afterVehicle']['energy']==250
    assert stock(charged['beforeItems']['Inventory'])-stock(charged['afterItems']['Inventory'])==Counter({MOD+'speeder_energy_cell':1})
    assert initial['finalVehicle']==restored['finalVehicle']
    native_entities=[e for e in prep.entities(world) if e['id']==MOD+'speeder']
    assert len(native_entities)==1 and native_entities[0]['UUID']==initial['vehicle'] and native_entities[0]['vehicleState']==restored['finalVehicle']
    states={r['label']:r['vehicleState'] for r in initial['states']}
    labels=['warm','before-paint',*[f'paint{i}' for i in range(5)],'damaged','repaired','empty','recharged','reloaded','vanilla','cinematic']
    all_frames=[]
    for role in range(2):
        expected=initial['players'][role];owner=base.ilum.uid(expected['UUID']);native=load(world/f'playerdata/{owner}.dat')
        assert stable(expected)==stable(restored['players'][role])==stable(native)
        if role==0:
            assert all(i['count']==1 for i in expected['Inventory']) and len(expected['Inventory'])==7
        else:assert stock(expected['Inventory'])==Counter({'minecraft:quartz':32})
        for result,proof,identity,is_recovery in ((first,initial,run,False),(second,restored,recovery,True)):
            socket=proof['sockets'][role];assert socket['owner']==expected['UUID'] and not socket['memory'] and not socket['operator']
            assert len({s['remote'] for s in proof['sockets']})==2
            profile=repo/f'run-final-client-{"one" if role==0 else "two"}-{identity}'
            cp=load(profile/'validation/final-runtime-client.nbt')
            assert cp['pid']==result['clients'][role]['pid'] and cp['passed'] and cp['owner']==expected['UUID'] and cp['language']==('fr_fr' if role==0 else 'en_us')
            assert cp['Inventory']==expected['Inventory']
            rows=cp['vehicleSnapshots'];assert [r['label'] for r in rows]==(['recovered'] if is_recovery else labels)
            for row in rows:
                assert row['UUID']==initial['vehicle'] and row['renderReady'] and len(row['cachedModules'])==4
                target=restored['finalVehicle'] if is_recovery else states.get(row['label'],initial['finalVehicle'])
                assert row['design']==target['blueprint'] and row['health']==target['moduleHealth'];near(row['charge'],target['energy'],.001)
                for cached in row['cachedModules']:
                    assert cached['powered']['id']==cached['unpowered']['id']
                    assert cached['powered']['components']!=cached['unpowered']['components']
            if not is_recovery:
                lookup={r['label']:r for r in rows};assert all(lookup[f'paint{z}']['cacheChanged'] for z in range(5))
                assert not any(lookup[k]['cacheChanged'] for k in ('before-paint','damaged','repaired','empty','recharged','reloaded','vanilla','cinematic'))
                assert lookup['empty']['charge']==0 and lookup['recharged']['charge']==250
                assert lookup['vanilla']['profile']=='VANILLA' and lookup['cinematic']['profile']=='CINEMATIC'
                motion=cp['vehicleMotion'];assert len(motion)>=60 and max(s['y'] for s in motion)-min(s['y'] for s in motion)>=.8
                assert all(s['UUID']==initial['vehicle'] for s in motion)
            for frame in cp['frames']:
                path=profile/'screenshots'/frame['file']
                with Image.open(path) as image:assert image.size==(1280,720);image.verify()
                all_frames.append(str(path.relative_to(repo)))
            if not is_recovery:
                images={label:profile/'screenshots'/next(f['file'] for f in cp['frames'] if f['file'].endswith(f'vehicle-{label}.png')) for label in ('before-paint','paint0')}
                with Image.open(images['before-paint']) as a,Image.open(images['paint0']) as b:
                    assert ImageChops.difference(a.convert('RGB').crop((420,230,900,590)),b.convert('RGB').crop((420,230,900,590))).getbbox()
            text=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
            assert 'display=3' in text and 'FINAL_NATIVE_CLIENT_FAILED' not in text and 'FINAL_NATIVE_CLIENT_PASS' in text
    copy=json.loads((repo/f'.tools/final-{recovery}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert copy['sourceRun']==run and not copy['expectedAbnormalCut']
    for row in copy['files']:
        path=(source/row['path']).resolve();assert path.is_relative_to(source.resolve()) and sha(path)==row['sha256']
    for identity in (run,recovery):
        text=(repo/f'run-final-{identity}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
        assert 'FINAL_VEHICLE_SERVER_PASS' in text and 'FINAL_VEHICLE_SERVER_FAILED' not in text and 'All dimensions are saved' in text
    return dict(run=run,recovery=recovery,**artifact,nativePids=pids,nativeFrames=len(all_frames),frames=all_frames,
                realNativeForceCommands=True,declaredVehicleAndMotionFixtures=True,paidMaintenanceViaProductionService=True,
                actualWarmedRendererCacheInspected=True,sourceWorldUnchanged=True,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');parser.add_argument('recovery');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.recovery),indent=2))
