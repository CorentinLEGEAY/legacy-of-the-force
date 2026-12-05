"""Reconcile real workshop clicks, native player-file cuts and separate two-socket recovery boots."""
import argparse
from collections import Counter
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


base=module('workshop_base','check-final-runtime.py')
prep=module('workshop_entities','check-adventure-preparation.py')
MOD='legacyoftheforce:'


def sha(path): return hashlib.sha256(path.read_bytes()).hexdigest().upper()
def stable(raw):
    attachments=raw.get('neoforge:attachments',{})
    return {k:raw[k] for k in ('Inventory','EnderItems') if k in raw}|{
        k:attachments[k] for k in (MOD+'player_progress',MOD+'learned_powers',MOD+'power_mastery') if k in attachments}
def saber(item): return item.get('components',{}).get(MOD+'saber_assembly')
def crystal(item): return item.get('components',{}).get(MOD+'kyber')
def stock(items): return Counter({item['id']:sum(i['count'] for i in items if i['id']==item['id']) for item in items})


def manifest(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['observed'] and result['failure'] is None and not result['serverStillLive']
    assert not any(result[k] for k in ('groupCut','groupRecoveryFromRun','recoveryFromRun','loadProfile','assetGallery','planetVoyages'))
    assert len(result['clients'])==2 and all(c['exitCode']==0 and not c['forced'] for c in result['clients'])
    return result


def verify(repo,cut_run,recovery_run):
    first,second=manifest(repo,cut_run),manifest(repo,recovery_run)
    assert first['workshopCut'] in ('assemble','exchange','awaken') and not first['workshopRecoveryFromRun'] and first['serverExitCode']!=0
    assert not second['workshopCut'] and second['workshopRecoveryFromRun']==cut_run and second['serverExitCode']==0
    artifact=base.verify_artifact(repo);assert first['jarSha256']==second['jarSha256']==artifact['jarSha256']
    source=repo/f'run-final-{cut_run}/world';world=repo/f'run-final-{recovery_run}/world'
    checkpoint=source/'validation/final-workshop-cut.nbt';cut=load(checkpoint);restored=load(world/'validation/final-workshop-recovery.nbt')
    operation=first['workshopCut'];assert cut['operation']==restored['operation']==operation
    assert cut['source']==first['source'] and restored['source']==second['source'] and cut['schemaVersion']==restored['schemaVersion']==1
    assert cut['checkpointReady'] and not cut['passed'] and cut['stage']=='NATIVE_PLAYER_REPLACED_BEFORE_BARRIER_RETURN'
    assert not cut['recovery'] and restored['recovery'] and restored['passed'] and restored['sourceRun']==cut_run
    assert restored['originalPid']==cut['pid'] and len({cut['pid'],restored['pid'],*[c['pid'] for r in (first,second) for c in r['clients']]})==6
    kill=first['nativeKill'];assert kill['pid']==cut['pid'] and kill['nativeExitCode']!=0 and kill['run']==cut_run and kill['listenerPort']==25589
    assert kill['checkpointSha256']==sha(checkpoint)==sha(world/'validation/final-workshop-cut.nbt')
    assert cut['savedAtCut']==load(source/f'playerdata/{base.ilum.uid(cut["savedAtCut"]["UUID"])}.dat')
    stored_ids=[]
    for role,expected in enumerate((cut['savedAtCut'],cut['peerAtCut'])):
        assert expected['EnderItems']==cut['before'][role]['EnderItems']
        ender=expected['EnderItems'];assert len(ender)==2
        stored=next(i for i in ender if i['Slot']==0);diamonds=next(i for i in ender if i['Slot']==1)
        assert stored['id']==MOD+'ilum_crystal' and stored['count']==1 and crystal(stored)
        assert diamonds['id']=='minecraft:diamond' and diamonds['count']==3
        stored_ids.append(crystal(stored)['crystalId'])
    assert stored_ids[0]!=stored_ids[1]
    assert stable(cut['before'][1])==stable(cut['peerAtCut'])
    before=cut['before'][0]['Inventory'];after=cut['savedAtCut']['Inventory']
    hilts=[i for i in after if i['id']==MOD+'lightsaber'];assert len(hilts)==1 and hilts[0]['count']==1
    data=saber(hilts[0]);assert data and data['saberId']
    if operation=='assemble':
        assert len(before)==6 and len(after)==7 and all(i['count']==2 for i in before)
        assert stock([i for i in after if i['id']!=MOD+'lightsaber'])==Counter({i['id']:1 for i in before})
        assert 'crystal' not in data
    else:
        original=next(i for i in before if i['id']==MOD+'lightsaber');old=saber(original)
        assert data['saberId']==old['saberId'] and data['parts']==old['parts']
        if operation=='exchange':
            assert len(before)==len(after)==36
            incoming=next(i for i in before if i['Slot']==1);returned=next(i for i in after if i['Slot']==1)
            incoming_crystal=crystal(incoming);returned_crystal=crystal(returned)
            assert incoming_crystal and returned_crystal and data['crystal']==incoming_crystal and returned_crystal==old['crystal']
            assert incoming_crystal['crystalId']!=returned_crystal['crystalId']
            assert [i for i in before if i['Slot']>=2]==[i for i in after if i['Slot']>=2]
        else:
            assert len(before)==len(after)==3 and data['crystal']['crystalId']==old['crystal']['crystalId']
            assert old['crystal']['bondLevel']==0 and data['crystal']['bondLevel']==1
            for key in ('originPlanet','baseKind','state','resonance','purity','stability'): assert data['crystal'][key]==old['crystal'][key]
            assert stock([i for i in after if i['id']!=MOD+'lightsaber'])==Counter({'minecraft:amethyst_shard':1,'minecraft:lapis_lazuli':1})
    for role in range(2):
        expected=cut['savedAtCut'] if role==0 else cut['peerAtCut']
        owner=base.ilum.uid(expected['UUID']);saved=load(world/f'playerdata/{owner}.dat')
        assert stable(expected)==stable(restored['after'][role])==stable(saved)
        for result,proof,run,recovery in ((first,cut,cut_run,False),(second,restored,recovery_run,True)):
            socket=proof['sockets'][role];assert socket['owner']==expected['UUID'] and not socket['memory'] and not socket['operator']
            assert len({s['remote'] for s in proof['sockets']})==2
            client=result['clients'][role];profile=repo/f'run-final-client-{"one" if role==0 else "two"}-{run}'
            cp=load(profile/'validation/final-runtime-client.nbt')
            assert cp['pid']==client['pid'] and cp['passed'] and cp['owner']==expected['UUID'] and cp['language']==['fr_fr','en_us'][role]
            snapshots=cp['workshopSnapshots'];assert len(snapshots)==1 and snapshots[0]['label']==('recovered' if recovery else 'before')
            assert snapshots[0]['Inventory']==(expected['Inventory'] if recovery else cut['before'][role]['Inventory'])
            if recovery: assert cp['Inventory']==expected['Inventory']
            else:
                assert cp['expectedDisconnect'] and cp['scope']=='native_workshop_pending_action_socket_disconnect'
                assert bool(cp.get('nativeWorkshopButtonSent',False))==(role==0)
                if role==0: assert cp['workshopButton']==cut['button']=={'assemble':0,'exchange':2,'awaken':3}[operation]
            for frame in cp['frames']:
                with Image.open(profile/'screenshots'/frame['file']) as image: assert image.size==(1280,720);image.verify()
            text=(profile/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
            assert 'display=3' in text and 'FINAL_NATIVE_CLIENT_FAILED' not in text
            assert ('FINAL_NATIVE_CLIENT_PASS' if recovery else 'FINAL_WORKSHOP_CLIENT_DISCONNECTED') in text
    for entity in prep.entities(world):
        assert not(entity['id']=='minecraft:item' and entity.get('Item',{}).get('id') in (MOD+'lightsaber',MOD+'ilum_crystal'))
    copied=json.loads((repo/f'.tools/final-{recovery_run}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert copied['sourceRun']==cut_run and copied['expectedAbnormalCut']
    for row in copied['files']:
        path=(source/row['path']).resolve();assert path.is_relative_to(source.resolve()) and sha(path)==row['sha256']
    log=(world.parent/'logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'FINAL_WORKSHOP_SERVER_PASS' in log and 'All dimensions are saved' in log and 'FINAL_WORKSHOP_SERVER_FAILED' not in log
    return dict(operation=operation,cut=cut_run,recovery=recovery_run,**artifact,nativeServerPids=[cut['pid'],restored['pid']],nativeSocketClients=4,
                ownNativeMenuClick=True,actualProcessCut=True,oneNativePlayerAggregatePreserved=True,sourceWorldUnchanged=True,
                allP2Certified=False,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('runs',nargs='+');parser.add_argument('--all-operations',action='store_true');args=parser.parse_args()
    assert len(args.runs)%2==0
    reports=[verify(Path(__file__).resolve().parents[1],args.runs[i],args.runs[i+1]) for i in range(0,len(args.runs),2)]
    if args.all_operations: assert len(reports)==3 and {r['operation'] for r in reports}=={'assemble','exchange','awaken'}
    print(json.dumps(dict(cases=reports,allThreeOperations=args.all_operations,globalV1Certified=False),indent=2))
