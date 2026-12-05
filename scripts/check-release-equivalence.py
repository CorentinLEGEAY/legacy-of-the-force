"""Verify a metadata-only release against a preserved, natively observed candidate."""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import tomllib
import zipfile


def files(path):
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if not name.endswith('/')]
        assert len(names) == len(set(names)), 'Duplicate ZIP entries'
        return {name: archive.read(name) for name in names}


def verify(before, after, version):
    left, right = files(before), files(after)
    assert left.keys() == right.keys(), 'Release adds/removes packaged files'
    changed = sorted(name for name in left if left[name] != right[name])
    assert changed == ['META-INF/neoforge.mods.toml'], changed
    old_meta = tomllib.loads(left[changed[0]].decode('utf-8'))
    new_meta = tomllib.loads(right[changed[0]].decode('utf-8'))
    assert len(old_meta['mods']) == len(new_meta['mods']) == 1
    assert new_meta['mods'][0]['modId'] == 'legacyoftheforce' and new_meta['mods'][0]['version'] == version
    comparable = copy.deepcopy(new_meta)
    for key in ('version', 'description'):
        comparable['mods'][0][key] = old_meta['mods'][0][key]
    assert comparable == old_meta, 'Other loader metadata changed'
    return {'scope': 'byte equivalence outside version/description metadata; not a new gameplay run',
            'baselineJarSha256': hashlib.sha256(Path(before).read_bytes()).hexdigest().upper(),
            'jarSha256': hashlib.sha256(Path(after).read_bytes()).hexdigest().upper(),
            'modVersion': version, 'changedFiles': changed, 'identicalFiles': len(left)-1,
            'unchangedClassFiles': sum(name.endswith('.class') for name in left),
            'noAddedOrRemovedFiles': True, 'loaderDependenciesAndMixinsUnchanged': True}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('baseline')
    parser.add_argument('release')
    parser.add_argument('--version', required=True)
    args = parser.parse_args()
    print(json.dumps(verify(args.baseline, args.release, args.version), indent=2))
