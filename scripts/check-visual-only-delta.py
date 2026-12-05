"""Prove this design build changes only visual assets and its version metadata."""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import tomllib
import zipfile


def files(path):
    with zipfile.ZipFile(path) as archive:
        names=[name for name in archive.namelist() if not name.endswith('/')]
        assert len(names)==len(set(names)),'Duplicate ZIP entries'
        return {name:archive.read(name) for name in names}


def verify(before,after):
    old,new=files(before),files(after)
    all_names=old.keys()|new.keys()
    changed=sorted(name for name in all_names if old.get(name)!=new.get(name))
    allowed=('assets/legacyoftheforce/models/','assets/legacyoftheforce/textures/')
    assert changed and all(name=='META-INF/neoforge.mods.toml' or name.startswith(allowed) for name in changed),changed
    assert {name:raw for name,raw in old.items() if name.endswith('.class')}=={
        name:raw for name,raw in new.items() if name.endswith('.class')},'Production class bytes changed'
    before_meta=tomllib.loads(old['META-INF/neoforge.mods.toml'].decode())
    after_meta=tomllib.loads(new['META-INF/neoforge.mods.toml'].decode())
    version=after_meta['mods'][0]['version'];normalized=copy.deepcopy(after_meta)
    normalized['mods'][0]['version']=before_meta['mods'][0]['version']
    assert before_meta==normalized,'Loader metadata other than version changed'
    return {'scope':'visual/metadata byte delta only, not a visual or gameplay test',
            'beforeSha256':hashlib.sha256(Path(before).read_bytes()).hexdigest().upper(),
            'afterSha256':hashlib.sha256(Path(after).read_bytes()).hexdigest().upper(),
            'version':version,'unchangedProductionClasses':sum(name.endswith('.class') for name in old),
            'unchangedNonVisualResources':True,'changedFiles':changed}


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('before',type=Path);parser.add_argument('after',type=Path)
    args=parser.parse_args();print(json.dumps(verify(args.before,args.after),indent=2))
