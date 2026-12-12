"""Copy reviewed original framebuffers; no resizing, cropping or image modification."""
import hashlib
import json
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
ARCHIVE = ROOT / 'docs/validation/global-redesign'


def main():
    sources = {
        'guardian': 'native-rg35/screenshots/global_boss_ilum_guardian_quarter.png',
        'hermit': 'native-rg35/screenshots/global_boss_dagobah_force_hermit_quarter.png',
        'flame': 'native-rg35/screenshots/global_boss_mustafar_flame_lord_quarter.png',
        'relic': 'native-rg35/screenshots/global_boss_jedha_relic_lord_quarter.png',
        'keeper': 'native-rg35b/screenshots/global_boss_endor_nature_keeper_quarter.png',
        'temple': 'native-rg35b/screenshots/global_boss_jedha_temple_guardian_quarter.png',
        'pilot': 'native-rg35/screenshots/global_person_pilot_quarter.png',
        'merchant': 'native-rg35/screenshots/global_person_merchant_quarter.png',
        'speeder': 'native-rg15b/global_speeder_small_quarter.png',
        'duo': 'native-rg19/screenshots/global_speeder_medium_quarter.png',
        'cargo': 'native-rg19/screenshots/global_speeder_large_quarter.png',
        'duo_driving': 'fleet-rg25/rg25d/client-one/screenshots/final-7-vehicle-two-riders-quarter.png',
        'cargo_driving': 'fleet-rg25/rg25c/client-one/screenshots/final-7-vehicle-two-riders-quarter.png',
        'walk_dagobah': 'walk-rg29/client/screenshots/outpost-walk-dagobah.png',
        'walk_endor': 'walk-rg29/client/screenshots/outpost-walk-endor.png',
        'combat_hermit': 'combat-rg30/dagobah/client-one/screenshots/boss-force_hermit-phase2.png',
        'combat_guardian': 'combat-rg30/jedha/client-one/screenshots/boss-temple_guardian-phase3.png',
        'combat_ilum': 'combat-rg37/ilum/client-one/screenshots/boss-guardian-phase3.png',
        'combat_frost': 'combat-rg37/ilum/client-one/screenshots/boss-frost_lord-phase2.png',
        'profile': 'native-rg15b/global_ui_profile_scale2.png',
        'journal': 'native-rg12/ui-rg12/screenshots/global_ui_journal_scale2.png',
        'models': 'native-rg19/screenshots/global_ui_models_scale3.png',
        'garage': 'native-rg19/screenshots/global_ui_garage_cargo_scale2.png',
    }
    for planet in ('ilum', 'tatooine', 'endor', 'mustafar', 'dagobah', 'jedha'):
        sources[planet] = f'native-rg15c/global_site_{planet}_quarter.png'
    # Validate every input before changing the gallery. Originals remain in their archives.
    images = []
    for name, relative in sources.items():
        source = ARCHIVE / relative
        data = source.read_bytes()
        assert data[:8] == b'\x89PNG\r\n\x1a\n', source
        assert (int.from_bytes(data[16:20], 'big'), int.from_bytes(data[20:24], 'big')) == (1280, 720), source
        images.append(dict(image=name+'.png', nativeCapture=source.relative_to(ROOT).as_posix(),
                           sha256=hashlib.sha256(data).hexdigest().upper()))
    output = ROOT / 'website/assets/redesign'
    for name, relative in sources.items():
        shutil.copyfile(ARCHIVE / relative, output / (name+'.png'))
    (output / 'captures.json').write_text(json.dumps(dict(date='2026-12-12', images=images,
        scope='Unedited native Minecraft framebuffers, development 1.3. Character portraits RG35 and corrected Endor/Jedha RG35b; staged frozen subjects, not combat. Ilum combat RG37 shows the second costume pass and narrower HUD. Dagobah/Jedha combat RG30 precedes this costume pass. Both real socket combat campaigns use initial equipment and between-fight placement fixtures. Courier and profile RG15b, staged fleet and garage RG19, two-socket fleet driving with exact restart RG25, natural sites RG15c, unchanged journal RG12. Natural version3 outpost walks RG29 use initial placement, health/food and operator fixtures. Vehicles supplied for driving fixtures; not continuous survival or final aesthetic approval.'), indent=2)+'\n', encoding='utf-8')
    print(f'Copied {len(images)} original captures with SHA-256 provenance')


if __name__ == '__main__':
    main()
