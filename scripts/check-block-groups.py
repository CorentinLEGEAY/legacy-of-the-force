"""Verify selected native engine fixtures and their saved blocks/journals; not a socket or OS-crash test."""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import re
import subprocess
from read_nbt import load

spec=importlib.util.spec_from_file_location('groups_base',Path(__file__).with_name('check-final-runtime.py'))
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)
CASES=('grouptierbudgets','grouprotationdeposit','groupprotectedsweep','groupoccupieddeposit','groupenergyrefusal','grouppermissionrevocation','groupthrow','grouppreparedrecovery','groupheldrecovery','groupstagedrecovery','groupcommittedrecovery','grouplateedit','groupopaquerecovery','groupforeignsource')


def block_state(chunk,x,y,z):
    section=next((s for s in chunk.get('sections',[]) if s['Y']==y//16),None)
    if section is None or 'block_states' not in section:return {'Name':'minecraft:air'}
    states=section['block_states'];palette=states['palette']
    if len(palette)==1:return palette[0]
    bits=max(4,(len(palette)-1).bit_length());per_long=64//bits
    index=(y%16)*256+(z%16)*16+x%16
    word=states['data'][index//per_long]&((1<<64)-1)
    return palette[(word>>((index%per_long)*bits))&((1<<bits)-1)]


def verify_run(repo,run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run)
    result=json.loads((repo/f'.tools/groups-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run']==run and result['serverExitCode']==0 and not result['serverStillLive']
    requested=result.get('requested',list(CASES));completed=result['completed'];failed=[r['name'] for r in result['failed']]
    assert requested and len(set(requested))==len(requested) and set(requested)<=set(CASES)
    assert len(set(completed))==len(completed) and len(set(failed))==len(failed) and not set(completed)&set(failed)
    assert set(completed)|set(failed)==set(requested)
    assert bool(result['observed'])==(not failed) and (result['failure'] is None)==(not failed)
    world=repo/f'run-groups-{run}/world';chunks={};proofs={};pids=set();total_states=0
    log=(repo/f'run-groups-{run}/logs/latest.log').read_text(encoding='utf-8',errors='replace')
    assert 'All dimensions are saved' in log
    for name in completed:
        proof=load(world/f'validation/groups/{name}.nbt');proofs[name]=proof
        assert proof['schemaVersion']==1 and proof['passed'] and proof['error']=='' and proof['case']==name and proof['source']==result['source']
        assert proof['scope']=='native_embedded_actor_progress_stub_no_socket_no_process_kill'
        assert proof['displays']==0 and proof['checks'] and all(row['passed'] for row in proof['checks'])
        assert f'GROUP_CASE_PASS name={name}' in log and not re.search(r'GROUP_CASE_FAILED name='+re.escape(name)+r'\b',log);pids.add(proof['pid'])
        assert proof['worldStates'] and len({tuple(row['pos']) for row in proof['worldStates']})==len(proof['worldStates'])
        for row in proof['worldStates']:
            x,y,z=row['pos'];key=x//16,z//16
            if key not in chunks:chunks[key]=base.ilum.read_chunk(world/'region',*key)
            assert block_state(chunks[key],x,y,z)==row['state'],f'Saved world differs: {name} {row["pos"]}'
            total_states+=1
        directory=(world/proof['journalDirectory']).resolve();assert directory.is_relative_to(world.resolve())
        assert {f.stem for f in directory.glob('*.nbt')}=={base.ilum.uid(row['id']) for row in proof['journals']}
        for row in proof['journals']:
            path=directory/f'{base.ilum.uid(row["id"])}.nbt';raw=load(path)
            assert hashlib.sha256(path.read_bytes()).hexdigest()==row['sha256']
            assert raw['payload']==row['payload'] and raw['phase']==row['phase'] and raw['operationId']==row['id']
        if name not in ('groupopaquerecovery','groupforeignsource'):assert not proof['journals']
    assert len(pids)==1
    if 'grouptierbudgets' in proofs:
        tiers=proofs['grouptierbudgets']['details']['tiers']
        assert [(r['level'],r['acceptedCount'],r['rejectedCount']) for r in tiers]==[(15,1,2),(35,3,4),(60,8,9),(85,16,17),(100,32,33)]
        assert all(r['energyBeforeRefusal']==r['energyAfterRefusal'] for r in tiers)
    for name in ('groupprotectedsweep','groupoccupieddeposit','groupenergyrefusal','grouppermissionrevocation','grouppreparedrecovery','groupheldrecovery','groupstagedrecovery','groupopaquerecovery'):
        if name not in proofs:continue
        states={tuple(r['pos']):r['state'] for r in proofs[name]['worldStates']}
        assert all(states[tuple(row['pos'])]==row['state'] for row in proofs[name]['originals'])
    if 'groupenergyrefusal' in proofs:assert proofs['groupenergyrefusal']['energy']==1
    for name in ('grouprotationdeposit','groupcommittedrecovery'):
        if name not in proofs:continue
        states=[row['state'] for row in proofs[name]['worldStates']]
        assert sum(state['Name']=='minecraft:oak_log' for state in states)==1
        assert next(state for state in states if state['Name']=='minecraft:oak_log')['Properties']['axis']=='z'
        assert sum(state['Name']=='minecraft:dirt' for state in states)==2
    if 'groupthrow' in proofs:
        impact=proofs['groupthrow']['details'];assert 0<impact['impactDamage']<=12.001
        assert abs(impact['targetHealthBefore']-impact['targetHealthAfter']-impact['impactDamage'])<.001
        assert len(impact['damageEvents'])==1 and impact['damageEvents'][0]['actor']==proofs['groupthrow']['actor'] and impact['damageEvents'][0]['damage']>0
    for name in ('groupopaquerecovery','groupforeignsource'):
        if name not in proofs:continue
        proof=proofs[name];assert len(proof['journals'])==1 and proof['details']['journalBeforeSha256']==proof['journals'][0]['sha256']
    if 'groupopaquerecovery' in proofs:
        future=proofs['groupopaquerecovery']['journals'][0]['payload'];assert future['schemaVersion']==99 and future['futureCanary']=='preserve'
    if 'groupforeignsource' in proofs:assert any(s['state']['Name']=='minecraft:bedrock' for s in proofs['groupforeignsource']['worldStates'])
    if 'grouplateedit' in proofs:
        edited=proofs['grouplateedit'];pos=tuple(edited['details']['edited']);assert next(r['state'] for r in edited['worldStates'] if tuple(r['pos'])==pos)['Name']=='minecraft:gold_block'
    return dict(run=run,source=result['source'],nativeServerPid=next(iter(pids)),collectionObserved=bool(result['observed']),cases=completed,failedCasesRetained=failed,savedBlockStatesCompared=total_states)


def signature(repo,source):
    assert re.fullmatch(r'[0-9a-f]{40}',source)
    refs=[source+':'+p for p in ('src/main','build.gradle','gradle.properties')]
    return subprocess.check_output(['git','rev-parse',*refs],cwd=repo,text=True).splitlines()


def verify(repo,runs):
    assert len(set(runs))==len(runs)
    current=subprocess.check_output(['git','rev-parse','HEAD'],cwd=repo,text=True).strip();expected=signature(repo,current)
    reports=[];covered=set()
    for run in runs:
        report=verify_run(repo,run);assert signature(repo,report['source'])==expected,'Reused cases require identical production sources/resources and build settings'
        reports.append(report);covered.update(report['cases'])
    assert covered==set(CASES),'Required cases still missing: '+','.join(sorted(set(CASES)-covered))
    artifact=base.verify_artifact(repo)
    return dict(**artifact,collections=reports,selectedCasesVerified=len(covered),opaqueAndConflictingJournalsPreserved=True,nativeSocketClients=0,actualProcessCrashes=0,globalV1Certified=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('runs',nargs='+');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.runs),indent=2))
