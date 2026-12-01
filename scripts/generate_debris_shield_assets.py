"""Server power data and FR/EN labels for the physical held-block defense."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources'
POWER = {'schemaVersion': 1, 'branch': 'common', 'level': 35, 'minAlignment': -1000,
         'maxAlignment': 1000, 'points': 1, 'energy': 12, 'cooldown': 160, 'range': 6,
         'duration': 100, 'magnitude': 3, 'prerequisite': 'legacyoftheforce:reflexes'}
LABELS = {
    'power.legacyoftheforce.debris_shield': ('Bouclier de débris', 'Debris shield'),
    'power.legacyoftheforce.debris_shield_help': (
        'Les vrais blocs maintenus interceptent les flèches hostiles qui les traversent. Les tirs de joueurs, objets récupérables et explosifs sont exclus.',
        'Real held blocks intercept hostile arrows crossing them. Player shots, recoverable projectiles and explosives are excluded.'),
    'power.legacyoftheforce.page': ('Compétences %s/%s', 'Skills %s/%s'),
    'power.legacyoftheforce.prerequisite': ('Prérequis : %s', 'Prerequisite: %s'),
    'force.legacyoftheforce.debris_armed': ('Bouclier prêt : placez les blocs face aux flèches.', 'Shield ready: place held blocks in the path of arrows.'),
    'force.legacyoftheforce.debris_needs_blocks': ('Maintenez un vrai bloc à portée pour préparer le bouclier.', 'Hold a real block within range to prepare the shield.'),
    'force.legacyoftheforce.debris_blocked': ('Flèche interceptée · charges restantes : %s', 'Arrow intercepted · charges remaining: %s'),
    'force.legacyoftheforce.debris_ended': ('Le bouclier de débris prend fin.', 'The debris shield ends.'),
}


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    write(ROOT / 'data/legacyoftheforce/powers/debris_shield.json', POWER)
    for locale, column in [('fr_fr', 0), ('en_us', 1)]:
        path = ROOT / f'assets/legacyoftheforce/lang/{locale}.json'
        content = json.loads(path.read_text(encoding='utf-8'))
        content.update({key: pair[column] for key, pair in LABELS.items()})
        write(path, content)
    print('Debris shield data and labels authored; runtime validation remains pending.')
