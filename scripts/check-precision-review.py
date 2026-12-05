"""Read an isolated native rendering campaign; never infer aesthetic quality from its flags."""
import argparse,copy,hashlib,json,math,re,zipfile
from pathlib import Path
from PIL import Image
from read_nbt import load


def verify(repo,run,batch):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}',run) and re.fullmatch(r'[a-z0-9_-]{1,20}',batch)
    profile=repo/f'run-design-client-{run}'
    launch=json.loads((repo/f'.tools/design-{run}-client.json').read_text(encoding='utf-8-sig'))
    proof=json.loads((profile/'validation/precision-review.json').read_text(encoding='utf-8'))
    assert launch['exitCode']==0 and proof['passed'] and proof['pid']==launch['pid'] and proof['clientTicks']>=4200
    assert proof['driverSource']==launch['source'] and proof['artifactSha256']==launch['jarSha256'] and proof['display']=='3'
    artifact=repo/f'.tools/candidates/{proof["artifactSha256"]}.jar'
    assert hashlib.sha256(artifact.read_bytes()).hexdigest().upper()==proof['artifactSha256']
    with zipfile.ZipFile(artifact) as package:
        native_materials='com/legacyoftheforce/client/PrecisionMaterialRenderTypes.class' in package.namelist()
    if native_materials:assert proof['nativeMaterialProgramsAndModelPassesVerified']
    assert proof['actualWorkshopOpened'] and proof['resourceReloadCompleted'] and proof['nativeDropPickupCompleted']
    assert proof['slagOwnedBefore']==proof['slagOwnedAfter']>=1
    files=[frame['file'] for frame in proof['frames']]
    assert len(files)==len(set(files))==proof['plannedGalleryFrames']+5
    for name in ('actual_held_sabers','actual_workshop','actual_ground_slag','actual_after_pickup','after_reload_white'):
        assert f'precision_{name}.png' in files
    image_records=[]
    for row in proof['frames']:
        name=row['file'];assert re.fullmatch(r'precision_[a-z0-9_]+\.png',name)
        if name.startswith(('precision_grid_','precision_detail_','precision_engine_rear','precision_grip_context_','precision_after_reload_')):
            assert row['actualRenderedFrames']>=240
        path=profile/'screenshots'/name
        with Image.open(path) as image:assert image.format=='PNG' and image.size==(1280,720);image.verify()
        image_records.append({'file':name,'sha256':hashlib.sha256(path.read_bytes()).hexdigest().upper()})
    metrics=[json.loads(line) for line in (profile/'validation/item-review-metrics.jsonl').read_text().splitlines()]
    assert len(metrics)==proof['plannedGalleryFrames']+1
    assert all(m['frames']==240 and m['minDisplayedFps']>0 and math.isfinite(m['meanCpuSubmissionMs']) and m['meanCpuSubmissionMs']>0 for m in metrics)
    image_checks={}
    if native_materials:
        def pixels(name):
            with Image.open(profile/'screenshots'/('precision_'+name+'.png')) as image:
                return list(image.convert('RGB').crop((400,100,880,590)).getdata())
        vanilla,cinematic=pixels('material_vanilla'),pixels('material_cinematic')
        image_checks['profileChangedNativePixels']=any(a!=b for a,b in zip(vanilla,cinematic))
        light,dark=pixels('material_light'),pixels('material_dark')
        image_checks['studioMeanRgb']=sum(sum(p) for p in light)/(3*len(light))
        image_checks['darkMeanRgb']=sum(sum(p) for p in dark)/(3*len(dark))
        assert image_checks['profileChangedNativePixels'],'Native material profile has no visible pixel effect'
        assert image_checks['studioMeanRgb']>image_checks['darkMeanRgb'],'Packed dark lighting did not darken the actual material'
    snapshot=json.loads((repo/f'.tools/{batch}/auto-source-world.json').read_text(encoding='utf-8-sig'))
    source=Path(snapshot['source']);world=Path(snapshot['copy'])
    source.relative_to(repo);world.relative_to(repo)
    current={p.relative_to(source).as_posix():hashlib.sha256(p.read_bytes()).hexdigest() for p in source.rglob('*') if p.is_file()}
    assert current==snapshot['files'],'Original source world changed'
    for player in (source/'playerdata').glob('*.dat'):
        before=load(player,maximum=4*1024*1024);after=load(world/'playerdata'/player.name,maximum=4*1024*1024)
        for field in ('Inventory','EnderItems'):
            def owned(data):
                result=copy.deepcopy(data.get(field,[]))
                # The single dropped stack can move from its emptied slot5 to
                # the first empty slot1. Every component/count remains exact.
                for item in result:
                    if item['id']=='legacyoftheforce:mustafar_slag':item.pop('Slot',None)
                return sorted((json.dumps(item,sort_keys=True) for item in result))
            assert owned(before)==owned(after),(player.name,field,'Owned stack/components changed')
    return {'scope':'Native collection/PNG/metric and owned-item consistency, not aesthetic certification',
            'artifactSha256':proof['artifactSha256'],'driverSource':proof['driverSource'],'nativeClientPid':proof['pid'],
            'clientExitCode':0,'clientTicks':proof['clientTicks'],'nativePngCount':len(files),'metricWindows':len(metrics),
            'sourceWorldFilesByteIdentical':len(current),'ownedStacksAndComponentsExact':True,'slagSlotMayChange':True,
            'minDisplayedFps':min(m['minDisplayedFps'] for m in metrics),'maxDisplayedFps':max(m['maxDisplayedFps'] for m in metrics),
            'maxMeanCpuSubmissionMs':max(m['meanCpuSubmissionMs'] for m in metrics),'nativeMaterialPixelChecks':image_checks,'frames':image_records}


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');parser.add_argument('--batch',required=True)
    args=parser.parse_args();print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.batch),indent=2))
