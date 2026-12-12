"""Independent native two-seat driving/restart oracle, not a paid crafting claim."""
import argparse
import json
import math
from pathlib import Path
from PIL import Image
from read_nbt import load
from importlib.util import spec_from_file_location,module_from_spec

spec=spec_from_file_location('vehicle',Path(__file__).with_name('check-final-vehicle.py'))
vehicle=module_from_spec(spec);spec.loader.exec_module(vehicle)


def verify(repo,run,recovery):
    first,second=vehicle.manifest(repo,run),vehicle.manifest(repo,recovery)
    assert first['vehicleProfile'] and not first['vehicleRecoveryFromRun']
    assert not second['vehicleProfile'] and second['vehicleRecoveryFromRun']==run
    artifact=vehicle.base.verify_artifact(repo)
    assert first['jarSha256']==second['jarSha256']==artifact['jarSha256']
    source=repo/f'run-final-{run}/world';world=repo/f'run-final-{recovery}/world'
    before=load(source/'validation/final-vehicle-server.nbt');after=load(world/'validation/final-vehicle-recovery.nbt')
    design=before['vehicleDesign'];assert design in ('duo','cargo') and after['vehicleDesign']==design
    assert before['passed'] and after['passed'] and not before['recovery'] and after['recovery']
    assert before['scope']=='native_two_socket_fleet_drive_free_vehicle_fixture' and not before['paidCraftingCertified']
    assert before['uninvitedBoardingRefused'] and before['nativeInvitationSaved']
    assert before['vehicle']==after['vehicle'] and before['pid']==after['originalPid'] and after['sourceRun']==run
    assert before['source']==first['source'] and after['source']==second['source']
    pids=[before['pid'],after['pid'],*[c['pid'] for m in (first,second) for c in m['clients']]];assert len(set(pids))==6
    initial,final=before['initialVehicle'],before['finalVehicle']
    assert len(initial['moduleHealth'])==len(initial['blueprint']['modules'])==({'duo':12,'cargo':17}[design])
    assert initial['blueprint']==final['blueprint'] and initial['moduleHealth']==final['moduleHealth']
    assert not initial.get('guests') and [g['id'] for g in final['guests']]==[before['sockets'][1]['owner']]
    assert before['finalVehicle']==after['finalVehicle']
    motion=before['fleetMotion'];assert len(motion)>=100 and all(len(r['riders'])==2 for r in motion)
    identities={tuple(s['owner']) for s in before['sockets']}
    for row in motion:
        assert {tuple(r['owner']) for r in row['riders']}==identities
        assert all(math.isfinite(row[k]) for k in ('x','y','z','yaw'))
        a,b=row['riders'];assert math.hypot(a['x']-b['x'],a['z']-b['z'])>.5
    start,end=before['beforeDrive'],before['afterDrive']
    assert math.hypot(end['x']-start['x'],end['z']-start['z'])>1 and 0<end['energy']<start['energy']
    assert abs((end['yaw']-start['yaw']+180)%360-180)>5
    frames=[]
    for result,proof,identity,reloaded in ((first,before,run,False),(second,after,recovery,True)):
        for role in range(2):
            player=proof['players'][role];uid=vehicle.base.ilum.uid(player['UUID'])
            assert vehicle.stable(before['initialPlayers'][role])==vehicle.stable(before['players'][role])
            native=load((world if reloaded else source)/f'playerdata/{uid}.dat')
            assert vehicle.stable(player)==vehicle.stable(native)==vehicle.stable(before['players'][role])
            assert 'RootVehicle' not in native
            socket=proof['sockets'][role];assert not socket['memory'] and not socket['operator']
            assert len({s['remote'] for s in proof['sockets']})==2
            profile=repo/f'run-final-client-{"one" if role==0 else "two"}-{identity}'
            client=load(profile/'validation/final-runtime-client.nbt')
            assert client['passed'] and client['owner']==player['UUID'] and client['pid']==result['clients'][role]['pid']
            assert client['Inventory']==player['Inventory']
            rows=client['vehicleSnapshots'];assert [r['label'] for r in rows]==(['recovered'] if reloaded else ['warm','parked'])
            for row in rows:
                assert row['UUID']==before['vehicle'] and row['renderReady'] and row['design']==final['blueprint']
                assert len(row['cachedModules'])==len(final['moduleHealth'])
            if not reloaded:
                samples=client['vehicleMotion'];assert len(samples)>=100 and all(r['riders']==2 for r in samples)
                assert all(bool(r['pilot'])==(role==0) for r in samples)
                kinds=[a['kind'] for a in client['actions']]
                assert all(k in kinds for k in ('vehicle_board','vehicle_drive','vehicle_dismount'))
                assert ('vehicle_guest' in kinds)==(role==0)
            for frame in client['frames']:
                path=profile/'screenshots'/frame['file']
                with Image.open(path) as image:assert image.size==(1280,720);image.verify()
                frames.append(path.relative_to(repo).as_posix())
            text=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
            assert 'display=3' in text and 'FINAL_NATIVE_CLIENT_PASS' in text and 'FINAL_NATIVE_CLIENT_FAILED' not in text
        entities=[e for e in vehicle.prep.entities(world if reloaded else source) if e['id']=='legacyoftheforce:speeder']
        assert len(entities)==1 and entities[0]['UUID']==before['vehicle'] and entities[0]['vehicleState']==proof['finalVehicle'] and not entities[0].get('Passengers')
        text=(repo/f'run-final-{identity}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
        assert 'FINAL_VEHICLE_SERVER_PASS' in text and 'FINAL_VEHICLE_SERVER_FAILED' not in text and 'All dimensions are saved' in text
    copy=json.loads((repo/f'.tools/final-{recovery}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert copy['sourceRun']==run and not copy['expectedAbnormalCut']
    for row in copy['files']:
        p=(source/row['path']).resolve();assert p.is_relative_to(source.resolve()) and vehicle.sha(p)==row['sha256']
    return dict(design=design,run=run,recovery=recovery,**artifact,nativePids=pids,nativeFrames=len(frames),frames=frames,
                drivingTicks=len(motion),nativePilotAndPassenger=True,uninvitedBoardingRefused=True,exactRestart=True,
                paidCraftingCertified=False,artisticApprovalCertified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');parser.add_argument('recovery');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.recovery),indent=2))
