"""Import unmodified native screenshots and their provenance into the static showcase."""
import argparse,hashlib,json,shutil,struct
from pathlib import Path

def main(profile):
    repo=Path(__file__).resolve().parents[1];source=(repo/profile).resolve()
    assert source.is_relative_to(repo) and source.is_dir(),'Expected a repository-local native capture profile'
    output=repo/'website/assets';output.mkdir(parents=True,exist_ok=True)
    selected={name:name for name in ['sabers','force','workshop','progression','boss']};selected['speeder']='speeder_detail'
    selected.update({'planet-'+p:'planet_'+p for p in ['ilum','tatooine','endor','mustafar','dagobah','jedha']})
    records=[]
    for name,capture in selected.items():
        path=source/f'screenshots/showcase_{capture}.png';proof=json.loads((source/f'validation/web-showcase/{capture}.json').read_text())
        raw=path.read_bytes();assert raw[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',raw[16:24])==(1280,720)
        assert proof['scene']==capture and proof['fps']>0
        if name.startswith('planet-'):assert proof['dimension']=='legacyoftheforce:'+name.removeprefix('planet-')
        destination=output/(name+'.png');shutil.copy2(path,destination);assert destination.read_bytes()==raw
        records.append({'image':name+'.png','sha256':hashlib.sha256(raw).hexdigest(),'nativeCapture':path.relative_to(repo).as_posix(),**proof})
    (output/'captures.json').write_text(json.dumps({'scope':'Original Minecraft framebuffer captures; staged demonstration, no invented gameplay images','images':records},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('Imported12 original native screenshots and provenance; no image pixels edited.')

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('profile');args=parser.parse_args();main(args.profile)
