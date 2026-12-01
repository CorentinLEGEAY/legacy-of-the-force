"""Original FR/EN labels for the administrator's read-only runtime snapshot."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce/lang'
LABELS = {
    'header': ('Diagnostic serveur — lecture seule', 'Server diagnostics — read only'),
    'entry': ('%s : %s', '%s: %s'),
    'cooldown': ('Attendez avant une nouvelle collecte de diagnostic.', 'Wait before collecting another diagnostic snapshot.'),
    'unavailable': ('Source de diagnostic indisponible : %s', 'Diagnostic source unavailable: %s'),
    'more': ('%s autres compteurs disponibles dans le journal avec diagnostics log.', '%s more counters available in the log with diagnostics log.'),
    'server.players': ('Joueurs connectés', 'Connected players'),
    'server.tick_average_ns': ('Tick moyen natif (ms)', 'Native average tick (ms)'),
    'server.tick_maximum_ns': ('Tick maximal de la fenêtre native (ms)', 'Maximum tick in the native window (ms)'),
    'server.query_ns': ('Temps de collecte (ms)', 'Collection time (ms)'),
    'force.moving_blocks': ('Blocs en projection active', 'Actively projected blocks'),
    'force.single_sessions': ('Prises simples suivies', 'Tracked single-block sessions'),
    'force.group_sessions': ('Prises groupées suivies', 'Tracked block-group sessions'),
    'force.power_channels': ('Canalisations de pouvoirs', 'Power channels'),
    'force.debris_leases': ('Baux de bouclier de débris', 'Debris shield leases'),
    'speeders.loaded': ('Speeders chargés', 'Loaded speeders'),
    'speeders.occupied': ('Speeders occupés', 'Occupied speeders'),
    'bosses.available': ('Service des arènes disponible (1/0)', 'Arena service available (1/0)'),
    'bosses.tracked_arenas': ('Arènes en mémoire', 'Tracked arena records'),
    'bosses.active_arenas': ('Arènes marquées actives', 'Arenas marked active'),
}

if __name__ == '__main__':
    for locale, column in [('fr_fr', 0), ('en_us', 1)]:
        path = ROOT / f'{locale}.json'
        content = json.loads(path.read_text(encoding='utf-8'))
        content.update({'diagnostics.legacyoftheforce.' + key: pair[column] for key, pair in LABELS.items()})
        path.write_text(json.dumps(content, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('Administrator diagnostic labels authored; native command validation remains pending.')
