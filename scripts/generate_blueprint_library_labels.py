"""Original FR/EN library actions; no material, vehicle or item generation."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/legacyoftheforce/lang'
LABELS = {
    'open': ('Plans', 'Plans'),
    'open_help': ('Ouvrir l’archive personnelle dans le chat. Un brouillon non enregistré demande confirmation.', 'Open the personal archive in chat. Unsaved drafts require confirmation.'),
    'header': ('Archive de plans : %s/%s · page %s/%s', 'Blueprint archive: %s/%s · page %s/%s'),
    'empty': ('Aucun modèle archivé. Enregistrez un plan valide au garage.', 'No archived designs. Save a valid blueprint at the garage.'),
    'entry': ('%s · %s modules', '%s · %s modules'),
    'help': ('Ouvrez le chat pour utiliser les liens, puis validez la commande proposée avec Entrée. Charger exige un plan physique et un garage accessible.', 'Open chat to use the links, then press Enter to confirm the suggested command. Loading requires a physical blueprint and an accessible garage.'),
    'load_link': ('[Charger]', '[Load]'), 'forget_link': ('[Oublier]', '[Forget]'),
    'confirm_link': ('[Confirmer]', '[Confirm]'), 'previous': ('[Page précédente]', '[Previous page]'),
    'next': ('[Page suivante]', '[Next page]'),
    'confirm': ('Oublier « %s » dans votre archive ? Les plans physiques restent disponibles.', 'Forget “%s” from your archive? Physical blueprints remain available.'),
    'cooldown': ('Attendez avant une nouvelle action sur l’archive.', 'Wait before another archive action.'),
    'saved': ('Modèle archivé.', 'Design archived.'),
    'loaded': ('Modèle chargé sur le plan tenu. Ouvrez le garage pour l’examiner.', 'Design loaded onto the held blueprint. Open the garage to inspect it.'),
    'forgotten': ('Modèle retiré de votre archive.', 'Design removed from your archive.'),
    'full': ('Limite de stockage des plans atteinte. Oubliez un modèle archivé avant d’en enregistrer un nouveau.', 'Blueprint storage limit reached. Forget an archived design before saving a new one.'),
    'unavailable': ('Archive en lecture seule ou inventaire occupé.', 'Archive is read only or inventory is busy.'),
    'invalid': ('Ce modèle est incompatible avec le catalogue du serveur.', 'This design is incompatible with the server catalog.'),
    'hold_plan': ('Tenez un plan de speeder dans la main principale.', 'Hold a speeder blueprint in your main hand.'),
    'near_garage': ('Approchez-vous d’un garage accessible.', 'Move near an accessible garage.'),
    'changed': ('Le modèle ou la confirmation a changé. Rouvrez l’archive.', 'The design or confirmation changed. Reopen the archive.'),
    'pending': ('Enregistrement incertain : reconnectez-vous pour charger le profil sauvegardé.', 'Save uncertain: reconnect to load the saved profile.'),
}
GARAGE = {
    'library_full': LABELS['full'], 'library_unavailable': LABELS['unavailable'],
    'library_confirm': ('Brouillon non enregistré : cliquez encore sur Plans pour l’abandonner et ouvrir l’archive.', 'Unsaved draft: click Plans again to discard it and open the archive.'),
}

if __name__ == '__main__':
    for locale, column in [('fr_fr', 0), ('en_us', 1)]:
        path = ROOT / f'{locale}.json'
        content = json.loads(path.read_text(encoding='utf-8'))
        content.update({'library.legacyoftheforce.' + key: pair[column] for key, pair in LABELS.items()})
        content.update({'speeder.legacyoftheforce.' + key: pair[column] for key, pair in GARAGE.items()})
        path.write_text(json.dumps(content, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('Blueprint library labels authored; native gameplay verification remains pending.')
