"""Validate collection integrity and preserve original character framebuffers, not aesthetic approval."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import shutil

ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run')
    parser.add_argument('--expected', required=True, type=int)
    args = parser.parse_args()
    assert re.fullmatch(r'rg[a-z0-9]{1,10}', args.run), 'Invalid isolated run'
    client = ROOT / f'run-global-client-{args.run}'
    server = ROOT / f'run-global-{args.run}'
    record = ROOT / f'.tools/global-{args.run}'
    proof = json.loads((client / 'validation/global-art/review.json').read_text(encoding='utf-8-sig'))
    process = json.loads((record / 'client-process.json').read_text(encoding='utf-8-sig'))
    assert process['exitCode'] == 0 and process['display'] == 3, process
    assert proof['passed'] and proof['failures'] == 0 and proof['cases'] == args.expected, proof
    results = proof['results']
    assert len(results) == args.expected and len({r['case'] for r in results}) == args.expected
    pictures = []
    for result in results:
        assert result['case'].startswith(('boss_', 'person_')), result
        assert result['pid'] == process['pid'] and result['artifactSha256'] == process['jarSha256']
        assert result['source'] == process['source'] and result['display'] == '3'
        assert result['expectedSubjectOrScreen'] and result['nativeFrames'] >= 120
        assert (result['windowWidth'], result['windowHeight']) == (1280, 720)
        picture = client / 'screenshots' / ('global_' + result['case'] + '.png')
        data = picture.read_bytes()
        assert data[:8] == b'\x89PNG\r\n\x1a\n' and tuple(int.from_bytes(data[i:i+4], 'big') for i in (16, 20)) == (1280, 720)
        pictures.append(picture)
    assert len(list((client / 'screenshots').glob('*.png'))) == args.expected
    log = (server / 'logs/latest.log').read_text(encoding='utf-8')
    assert 'All dimensions are saved' in log and 'Stopping server' in log
    assert '/ERROR]' not in log and '/FATAL]' not in log, 'Inspect server errors before archiving'
    archive = ROOT / 'docs/validation/global-redesign' / ('native-' + args.run)
    assert not archive.exists(), 'Preserve prior evidence; choose a fresh run'
    archive.mkdir()
    files = [(p, 'screenshots/' + p.name) for p in pictures]
    files += [(p, 'validation/' + p.name) for p in (client / 'validation/global-art').glob('*.json')]
    files += [(p, 'record/' + p.name) for p in record.iterdir() if p.is_file()]
    files += [(client / 'logs/latest.log', 'client.log'), (server / 'logs/latest.log', 'server.log')]
    manifest = []
    for source, relative in files:
        target = archive / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(source, target)
        data = target.read_bytes()
        assert data == source.read_bytes()
        manifest.append(dict(path=relative, bytes=len(data), sha256=hashlib.sha256(data).hexdigest().upper()))
    (archive / 'manifest.json').write_text(json.dumps(dict(
        run=args.run, jarSha256=process['jarSha256'], source=process['source'],
        scope='Original staged frozen-subject native captures. Collection integrity only; inspect images and combat separately.',
        images=args.expected, clientExit=0, serverSaved=True, files=manifest), indent=2)+'\n', encoding='utf-8')
    print(json.dumps(dict(archive=str(archive), originalImages=args.expected, files=len(manifest))))


if __name__ == '__main__':
    main()
