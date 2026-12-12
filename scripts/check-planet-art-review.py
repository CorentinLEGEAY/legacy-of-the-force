"""Read-only native planet review oracle; never certifies visual taste or listening."""
import argparse,hashlib,importlib.util,json,sys,zipfile
from pathlib import Path
from PIL import Image
from read_nbt import load

def read(path):return json.loads(path.read_text(encoding='utf-8-sig'))
def verify(repo,solo):
    result={'scope':'Native dimensions, framebuffers, processes, saved construction and inventory; aesthetic/listening judgment separate','campaigns':[]}
    for run,cases in [('pa02',[(p,i) for p in ['ilum','tatooine','endor','mustafar','dagobah','jedha'] for i in [0,1]]),
                      ('pa03',[(p,i) for p in ['endor','jedha'] for i in [0,1]])]:
        candidate=read(repo/f'.tools/planets-{run}/candidate.json');artifact=repo/f'.tools/planets-{run}/candidate.jar'
        assert hashlib.sha256(artifact.read_bytes()).hexdigest().upper()==candidate['jarSha256']
        campaign={'run':run,'artifactSha256':candidate['jarSha256'],'frames':[],'generationMs':[]}
        for planet,site in cases:
            server=read(repo/f'run-planets-{run}/world/validation/planet-art/{planet}_{site}.json')
            assert server['seed']==20261209 and len(server['actors'])==2 and server['nativeMaterialSamples']
            campaign['generationMs'].append(server['generationWallMs'])
            for actor in ['one','two']:
                profile=repo/f'run-planets-client-{run}-{actor}';process=read(repo/f'.tools/planet-{run}-{actor}-client.json')
                assert process['exitCode']==0 and process['jarSha256']==candidate['jarSha256']
                proof=read(profile/f'validation/planet-art/{planet}_{site}.json')
                assert proof['pid']==process['pid'] and proof['dimension']=='legacyoftheforce:'+planet and proof['display']=='3'
                assert proof['nativeFrames']>=240 and proof['minimumDisplayedFps']>0
                image=profile/f'screenshots/planet_{planet}_{site}.png'
                with Image.open(image) as png:assert png.size==(1280,720);png.verify()
                campaign['frames'].append({'actor':actor,'planet':planet,'site':site,'sha256':hashlib.sha256(image.read_bytes()).hexdigest().upper(),
                    'pid':proof['pid'],'nativeFrames':proof['nativeFrames'],'minimumDisplayedFps':proof['minimumDisplayedFps'],'maximumDisplayedFps':proof['maximumDisplayedFps']})
        result['campaigns'].append(campaign)
    if solo:
        snapshot=read(repo/'.tools/planets-pa03/solo-source.json');source=Path(snapshot['source']);copy=Path(snapshot['copy'])
        source.relative_to(repo);copy.relative_to(repo)
        assert {p.relative_to(source).as_posix():hashlib.sha256(p.read_bytes()).hexdigest() for p in source.rglob('*') if p.is_file()}==snapshot['files']
        process=read(repo/'.tools/planet-pa03solo-one-client.json');assert process['exitCode']==0
        artifact=repo/'build/libs/legacyoftheforce-1.2.0.jar'
        assert hashlib.sha256(artifact.read_bytes()).hexdigest().upper()==process['jarSha256']
        frames=[];profile=repo/'run-planets-client-pa03solo-one'
        for planet in ['ilum','tatooine','endor','mustafar','dagobah','jedha']:
            proof=read(profile/f'validation/planet-art/{planet}_1.json');native=read(copy/f'validation/planet-art-solo/{planet}_1.json')
            assert proof['dimension']=='legacyoftheforce:'+planet and proof['pid']==process['pid']==native['serverPid']
            assert len(native['actors'])==1 and proof['nativeFrames']>=240 and native['nativeMaterialSamples']
            image=profile/f'screenshots/planet_{planet}_1.png'
            with Image.open(image) as png:assert png.size==(1280,720);png.verify()
            frames.append({'planet':planet,'sha256':hashlib.sha256(image.read_bytes()).hexdigest().upper()})
        for player in (source/'playerdata').glob('*.dat'):
            before=load(player);after=load(copy/'playerdata'/player.name)
            for key in ['Inventory','EnderItems']:assert before.get(key)==after.get(key),(player,key)
        spec=importlib.util.spec_from_file_location('ilum_reader',repo/'scripts/check-ilum-worlds.py');reader=importlib.util.module_from_spec(spec);spec.loader.exec_module(reader)
        signatures=[]
        for planet in ['endor','jedha']:
            for x,z in [(8,8),(40,32)]:
                before=reader.read_chunk(source/f'dimensions/legacyoftheforce/{planet}/region',x,z)
                after=reader.read_chunk(copy/f'dimensions/legacyoftheforce/{planet}/region',x,z)
                blocks=lambda chunk:sorted([(s['Y'],s.get('block_states')) for s in chunk['sections']],key=lambda v:v[0])
                assert blocks(before)==blocks(after),(planet,x,z,'Saved blocks changed across solo reopening')
                signatures.append({'planet':planet,'chunk':[x,z],'blockStatesSha256':hashlib.sha256(json.dumps(blocks(before),sort_keys=True).encode()).hexdigest()})
        marker=reader.read_chunk(copy/'dimensions/legacyoftheforce/endor/region',8,8)
        assert reader.block(marker,130,250,130)=='minecraft:gold_block','Saved construction marker lost'
        result['solo']={'pid':process['pid'],'exitCode':0,'artifactSha256':process['jarSha256'],'sourceFilesUnchanged':len(snapshot['files']),
            'copiedWorldReopenedOnIntegratedServer':True,'ownedInventoriesExact':True,'constructionMarkerRetained':True,'savedChunkBlockStates':signatures,'frames':frames}
    return result

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--solo',action='store_true');args=parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.solo),indent=2))
