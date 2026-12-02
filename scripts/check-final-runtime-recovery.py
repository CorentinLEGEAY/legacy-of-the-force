"""Independent read-only recovery oracle. No survival, travel, solo, IO or artistic certification."""
import argparse
from datetime import datetime
import hashlib
import importlib.util
import json
from pathlib import Path
import re
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('final_runtime', Path(__file__).with_name('check-final-runtime.py'))
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
FIELDS = ('player_progress', 'learned_powers', 'power_mastery', 'speeder_blueprint_library')


def stable(player):
    result = {key: player[key] for key in ('Inventory', 'EnderItems', 'legacyoftheforce:personal_menu') if key in player}
    attachments = player['neoforge:attachments']
    return result | {'Health': player['Health']} | {base.MOD+field: attachments[base.MOD+field] for field in FIELDS}


def verify(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    manifest = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    source_run = manifest['recoveryFromRun']
    assert source_run != run and re.fullmatch(r'[a-z0-9_-]{1,12}', source_run)
    previous = json.loads((repo/f'.tools/final-{source_run}-result.json').read_text(encoding='utf-8-sig'))
    for result in (manifest, previous):
        assert result['observed'] and result['failure'] is None
        assert result['serverExitCode'] == 0 and not result['serverStillLive']
        assert len(result['clients']) == 2 and all(c['exitCode'] == 0 and not c['forced'] for c in result['clients'])
    assert datetime.fromisoformat(manifest['startedUtc']) > datetime.fromisoformat(previous['finishedUtc'])
    artifact = base.verify_artifact(repo)
    assert manifest['jarSha256'].upper() == previous['jarSha256'].upper() == artifact['jarSha256']
    source = repo/f'run-final-{source_run}/world'
    world = repo/f'run-final-{run}/world'
    hashes = json.loads((repo/f'.tools/final-{run}-recovery-source.json').read_text(encoding='utf-8-sig'))
    assert hashes['sourceRun'] == source_run
    paths = {row['path'] for row in hashes['files']}
    assert len(paths) == len(hashes['files'])
    assert paths == {str(p.relative_to(source)) for p in source.rglob('*') if p.is_file() and p.name != 'session.lock'}
    for row in hashes['files']:
        path = (source/row['path']).resolve()
        assert path.is_relative_to(source.resolve())
        assert hashlib.sha256(path.read_bytes()).hexdigest().upper() == row['sha256']
    old_path = source/'validation/final-runtime-server.nbt'
    assert old_path.read_bytes() == (world/'validation/final-runtime-server.nbt').read_bytes()
    old = load(old_path)
    assert old['passed'] and len(old['cases']) == 3 and all(c['passed'] for c in old['cases'])
    proof = load(world/'validation/final-runtime-recovery-server.nbt')
    assert proof['schemaVersion'] == 1 and proof['passed'] and 'error' not in proof
    assert proof['scope'] == 'read_only_reconnect_of_declared_fixture_acquired_state'
    assert proof['sourceRun'] == source_run and proof['source'] == manifest['source']
    assert proof['originalPid'] == old['pid']
    assert proof['diagnostics']['force.moving_blocks'] == proof['diagnostics']['force.debris_leases'] == 0
    assert proof['jvmStartedEpochMillis'] > datetime.fromisoformat(previous['finishedUtc']).timestamp()*1000
    sockets = proof['sockets']
    assert len(sockets) == 2 and len({s['remote'] for s in sockets}) == 2
    assert all(not s['operator'] and not s['memory'] and '127.0.0.1' in s['remote'] for s in sockets)
    assert len(proof['baseline']) == len(proof['reloaded']) == len(proof['after']) == 2
    frames = 0
    for role, client in enumerate(manifest['clients']):
        assert client['name'] == ('FinalOne' if role == 0 else 'FinalTwo')
        owner = base.ilum.uid(old['sockets'][role]['owner'])
        expected = load(source/f'playerdata/{owner}.dat')
        assert sockets[role]['owner'] == expected['UUID']
        for raw in (proof['baseline'][role], proof['reloaded'][role], proof['after'][role], load(world/f'playerdata/{owner}.dat')):
            assert raw['UUID'] == expected['UUID'] and stable(raw) == stable(expected)
        profile = repo/f'run-final-client-{"one" if role == 0 else "two"}-{run}'
        client_proof = load(profile/'validation/final-runtime-client.nbt')
        assert client_proof['passed'] and client_proof['pid'] == client['pid']
        assert client_proof['owner'] == expected['UUID'] and client_proof['Inventory'] == expected['Inventory']
        assert client_proof['language'] == ('fr_fr' if role == 0 else 'en_us')
        assert bool(client_proof['forcedSmallGui']) == (role == 0)
        actions = [a for a in client_proof['actions'] if 'kind' in a]
        assert [a['kind'] for a in actions] == ['review_state', 'command', 'capture']
        assert actions[1]['value'] == 'lotf speeder plans list'
        for label in ('reloaded-tree', 'reloaded-profile', 'reloaded-library'):
            images = list((profile/'screenshots').glob(f'final-*-{label}.png'))
            assert len(images) == 1
            with Image.open(images[0]) as image:
                assert image.size == (640, 360 if role == 0 else 480)
                image.verify()
            frames += 1
        log = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
        assert 'FINAL_NATIVE_CLIENT_PASS' in log and 'FINAL_NATIVE_CLIENT_FAILED' not in log
        assert 'display3' in log or 'display 3' in log or 'display=3' in log
    log = (repo/f'run-final-{run}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
    assert 'FINAL_RECOVERY_SERVER_PASS' in log and 'FINAL_RECOVERY_SERVER_FAILED' not in log
    assert 'FINAL_NATIVE_STEP' not in log and 'All dimensions are saved' in log
    chunk = base.ilum.read_chunk(world/'region', 200//16, 203//16)
    assert base.ilum.block(chunk, 200, 66, 203) == 'minecraft:stone'
    return dict(run=run, sourceRun=source_run, source=manifest['source'], **artifact,
                players=2, framebufferPngs=frames, sourceWorldUnchanged=True, noGameplayGrants=True,
                scope=proof['scope'], globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run')
    args = parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run), indent=2))
