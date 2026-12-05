import json,hashlib,shutil,sys,importlib.util
from pathlib import Path
from PIL import Image
repo=Path.cwd();sys.path.insert(0,str(repo/'scripts'))
from read_nbt import load
spec=importlib.util.spec_from_file_location('recharge',repo/'scripts/check-recharge-recovery.py');module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
read=lambda path:json.loads(path.read_text(encoding='utf-8-sig'))
source_info=read(repo/'.tools/design-dg03b/vehicle-source-world.json');source=Path(source_info['source']);world=Path(source_info['copy'])
assert {p.relative_to(source).as_posix():hashlib.sha256(p.read_bytes()).hexdigest() for p in source.rglob('*') if p.is_file()}==source_info['files']
for player in (source/'playerdata').glob('*.dat'):
    before=load(player);after=load(world/'playerdata'/player.name)
    for key in ['Inventory','EnderItems']:assert before.get(key)==after.get(key),(player,key)
def vehicle(path):return next(v for v in module.region_entities(path,{'x':200.5,'z':206.0136}) if v.get('id')=='legacyoftheforce:speeder')
assert vehicle(source)==vehicle(world),'Saved vehicle changed'
server=read(repo/'.tools/design-dg03v1-server.json');assert server['exitCode']==0
out=repo/'docs/validation/items-dg03/vehicle';out.mkdir(exist_ok=True)
records=[]
for run,folder in [('dg03v1','initial-cropping'),('dg03v2','images')]:
    profile=repo/('run-design-client-'+run);proof=read(profile/'validation/vehicle-review.json');ready=read(profile/'validation/vehicle-review-ready.json');client=read(repo/('.tools/design-'+run+'-client.json'))
    assert proof['passed'] and client['exitCode']==0 and proof['pid']==ready['pid']==client['pid'] and ready['programsReady'] and ready['modules']==6
    assert proof['source']==client['source'] and proof['artifactSha256']==client['jarSha256']
    assert {row['view'] for row in proof['frames']}=={'front','right','rear','left'}
    dest=out/folder;dest.mkdir(exist_ok=True)
    images=[]
    for path in (profile/'screenshots').glob('*.png'):
        with Image.open(path) as image:assert image.size==(1280,720);image.verify()
        shutil.copy2(path,dest/path.name);images.append({'file':path.name,'sha256':hashlib.sha256(path.read_bytes()).hexdigest().upper()})
    assert len(images)==4
    (out/(run+'-native.json')).write_text(json.dumps(proof,indent=2)+'\n')
    (out/(run+'-client-process.json')).write_text(json.dumps(client,indent=2)+'\n')
    records.append({'run':run,'pid':client['pid'],'exitCode':0,'croppingCorrected':run=='dg03v2','frames':images})
(out/'server-process.json').write_text(json.dumps(server,indent=2)+'\n')
print(json.dumps({'scope':'Read-only native PNG/process/source-world and saved entity consistency; aesthetic judgment separate','sourceWorldFilesByteIdentical':len(source_info['files']),'savedVehicleNbtEntirelyIdentical':True,'ownedInventoriesExact':True,'vehicleUuid':ready['vehicle'],'modules':6,'records':records},indent=2))
