"""Read native gallery observations and PNGs. Not artistic/audio, actual held-world, solo or combat certification."""
import argparse
import importlib.util
import json
from pathlib import Path
import re
from PIL import Image
from read_nbt import load

spec = importlib.util.spec_from_file_location('final_runtime', Path(__file__).with_name('check-final-runtime.py'))
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
MOD = base.MOD
STATIONS = ('galactic_terminal', 'saber_workshop', 'speeder_garage', 'crystal_inspector', 'speeder_charger', 'equipment_display', 'kinetic_receiver')
MATERIALS = ('ilum_frost_alloy', 'tatooine_silica', 'endor_resin', 'mustafar_slag', 'dagobah_essence', 'jedha_relic_dust')
COLORS = ('blue', 'yellow', 'green', 'orange', 'cyan', 'purple', 'red', 'white')
SABERS = ('single', 'short', 'curved', 'double', 'crossguard')


def stable(player):
    result = {k: player[k] for k in ('Inventory', 'EnderItems', 'legacyoftheforce:personal_menu', 'Health') if k in player}
    attachments = player.get('neoforge:attachments', {})
    return result | {MOD+k: attachments[MOD+k] for k in ('player_progress', 'learned_powers', 'power_mastery', 'speeder_blueprint_library') if MOD+k in attachments}


def verify(repo, run):
    assert re.fullmatch(r'[a-z0-9_-]{1,12}', run)
    result = json.loads((repo/f'.tools/final-{run}-result.json').read_text(encoding='utf-8-sig'))
    assert result['run'] == run and result['assetGallery'] and not result['planetVoyages'] and not result['recoveryFromRun']
    assert result['observed'] and result['failure'] is None and result['serverExitCode'] == 0 and not result['serverStillLive']
    assert len(result['clients']) == 2 and all(c['exitCode'] == 0 and not c['forced'] for c in result['clients'])
    artifact = base.verify_artifact(repo)
    assert artifact['jarSha256'] == result['jarSha256'].upper()
    world = repo/f'run-final-{run}/world'
    proof = load(world/'validation/final-assets-server.nbt')
    assert proof['schemaVersion'] == 1 and proof['passed'] and proof['source'] == result['source'] and 'error' not in proof
    assert proof['scope'] == 'native_client_preview_fixtures_no_gameplay_items_or_boss_fights'
    assert len(proof['before']) == len(proof['after']) == len(proof['sockets']) == 2
    assert len({s['remote'] for s in proof['sockets']}) == 2
    assert all(not s['operator'] and not s['memory'] and '127.0.0.1' in s['remote'] for s in proof['sockets'])
    assert len({proof['pid'], *(c['pid'] for c in result['clients'])}) == 3
    page_keys = [STATIONS, COLORS, MATERIALS, SABERS, STATIONS, COLORS, MATERIALS, SABERS, SABERS, COLORS, COLORS, COLORS, (), (), SABERS, SABERS, SABERS]
    contexts = ['GUI', 'GUI', 'GUI', 'FIXED', 'FIXED', 'FIXED', 'GROUND', 'FIRST_PERSON_LEFT_HAND', 'FIRST_PERSON_RIGHT_HAND', 'GROUND', 'FIRST_PERSON_LEFT_HAND', 'FIRST_PERSON_RIGHT_HAND', 'FIXED', 'FIXED', 'FIXED', 'FIXED', 'FIXED']
    for role, client in enumerate(result['clients']):
        assert client['name'] == ('FinalOne' if role == 0 else 'FinalTwo')
        before, after = proof['before'][role], proof['after'][role]
        owner = base.ilum.uid(before['UUID'])
        final = load(world/f'playerdata/{owner}.dat')
        assert stable(before) == stable(after) == stable(final) and not final['Inventory']
        profile = repo/f'run-final-client-{"one" if role == 0 else "two"}-{run}'
        cp = load(profile/'validation/final-runtime-client.nbt')
        assert cp['passed'] and cp['pid'] == client['pid'] and cp['owner'] == before['UUID'] == proof['sockets'][role]['owner']
        assert cp['language'] == ('fr_fr' if role == 0 else 'en_us') and not cp['forcedSmallGui']
        assert cp['guiWidth'] == 640 and cp['guiHeight'] == 360 and not cp['Inventory']
        actions = [a for a in cp['actions'] if 'kind' in a]
        assert len(actions) == 1 and actions[0]['kind'] == 'asset_gallery'
        pages = [a for a in cp['actions'] if 'page' in a]
        assert len(pages) == 21 and [a['page'] for a in pages] == list(range(17))+list(range(4))
        assert [bool(a['afterReload']) for a in pages] == [False]*17+[True]*4
        for index, row in enumerate(pages):
            page = row['page']
            assert row['context'] == contexts[page] and [m['key'] for m in row['models']] == list(page_keys[page])
            assert row['bosses'] == (2 if page in (12, 13) else 0)
            for model in row['models']:
                assert model['item'].startswith(MOD) and model['bakedClass']
                assert model['customRenderer'] or model['quads'] > 0
            if page in (14, 15, 16):
                assert row['profile'] == ('VANILLA', 'ENHANCED', 'CINEMATIC')[page-14]
            key = f'assets-{"reload" if index >= 17 else "page"}-{page}'
            images = list((profile/'screenshots').glob(f'final-*-{key}.png'))
            assert len(images) == 1
            with Image.open(images[0]) as image:
                assert image.size == (1280, 720)
                rgb = image.convert('RGB')
                assert sum(1 for pixel in rgb.getdata() if pixel == (248, 0, 248)) < 16, 'Missing-texture magenta in framebuffer'
        assert len(cp['frames']) == 21
        log = (profile/'logs/latest.log').read_text(encoding='utf-8', errors='replace')
        assert 'FINAL_NATIVE_CLIENT_PASS' in log and 'FINAL_NATIVE_CLIENT_FAILED' not in log and 'display=3' in log
        assert log.count('Reloading ResourceManager') >= 2
    log = (repo/f'run-final-{run}/logs/latest.log').read_text(encoding='utf-8', errors='replace')
    assert 'FINAL_ASSETS_SERVER_PASS' in log and 'FINAL_ASSETS_SERVER_FAILED' not in log and 'All dimensions are saved' in log
    return dict(run=run, source=result['source'], **artifact, nativeClients=2, framebufferPngs=42,
                galleryPagesPerClient=21, nativeResourceReloads=2, stations=7, crystals=8, materials=6, saberTypes=5,
                bossPreviewKinds=2, actualWorldHeldOrPlacedContextsCertified=False,
                artisticOrAudioQualityCertified=False, soloCertified=False, globalV1Certified=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run')
    args = parser.parse_args()
    print(json.dumps(verify(Path(__file__).resolve().parents[1], args.run), indent=2))
