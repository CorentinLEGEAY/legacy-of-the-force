"""Prove only the named client renderers, visual assets and version metadata differ."""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import tomllib
import zipfile

CLIENT_VISUAL_CLASSES=('com/legacyoftheforce/client/PrecisionMaterialRenderTypes',
                       'com/legacyoftheforce/client/SpeederRenderer',
                       'com/legacyoftheforce/client/SpeederFrameRenderer')


def visual_class(name):
    return name.endswith('.class') and any(name==prefix+'.class' or name.startswith(prefix+'$') for prefix in CLIENT_VISUAL_CLASSES)


def files(path):
    with zipfile.ZipFile(path) as archive:
        names=[name for name in archive.namelist() if not name.endswith('/')]
        assert len(names)==len(set(names)),'Duplicate ZIP entries'
        return {name:archive.read(name) for name in names}


def verify(before,after):
    old,new=files(before),files(after)
    all_names=old.keys()|new.keys()
    changed=sorted(name for name in all_names if old.get(name)!=new.get(name))
    allowed=('assets/legacyoftheforce/models/','assets/legacyoftheforce/textures/','assets/legacyoftheforce/shaders/')
    assert changed and all(name=='META-INF/neoforge.mods.toml' or name.startswith(allowed) or visual_class(name) for name in changed),changed
    assert {name:raw for name,raw in old.items() if name.endswith('.class') and not visual_class(name)}=={
        name:raw for name,raw in new.items() if name.endswith('.class') and not visual_class(name)},'Non-authorized production class bytes changed'
    before_meta=tomllib.loads(old['META-INF/neoforge.mods.toml'].decode())
    after_meta=tomllib.loads(new['META-INF/neoforge.mods.toml'].decode())
    version=after_meta['mods'][0]['version'];normalized=copy.deepcopy(after_meta)
    normalized['mods'][0]['version']=before_meta['mods'][0]['version']
    assert before_meta==normalized,'Loader metadata other than version changed'
    return {'scope':'Named client rendering classes/visual assets/version only; not a visual or gameplay test',
            'beforeSha256':hashlib.sha256(Path(before).read_bytes()).hexdigest().upper(),
            'afterSha256':hashlib.sha256(Path(after).read_bytes()).hexdigest().upper(),
            'version':version,'unchangedProductionClasses':sum(name.endswith('.class') and old[name]==new.get(name) for name in old),
            'changedClientVisualClasses':[name for name in changed if visual_class(name)],
            'unchangedNonClientClasses':sum(name.endswith('.class') and not name.startswith('com/legacyoftheforce/client/') for name in old),
            'unchangedNonVisualResources':True,'changedFiles':changed}


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('before',type=Path);parser.add_argument('after',type=Path)
    args=parser.parse_args();print(json.dumps(verify(args.before,args.after),indent=2))
