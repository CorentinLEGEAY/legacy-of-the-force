"""Compact, distinct garage labels; detailed native item names and status tooltips remain available."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PARTS = {
    'chassis_light': ('Châssis léger', 'Light frame'),
    'engine_standard': ('Moteur', 'Engine'),
    'battery_small': ('Batterie', 'Battery'),
    'seat_pilot': ('Pilotage', 'Pilot seat'),
    'thruster_vector': ('Propulseur', 'Thruster'),
    'stabilizer_gyro': ('Gyroscope', 'Gyroscope'),
    'seat_passenger': ('Passager', 'Passenger'),
    'body_cowling': ('Carénage', 'Cowling'),
    'armor_plate': ('Blindage', 'Armor'),
    'lamp_module': ('Éclairage', 'Lamp'),
    'cargo_crate': ('Coffre', 'Cargo'),
    'engine_racer': ('Moteur sport', 'Race engine'),
    'chassis_forest': ('Châssis forêt', 'Forest frame'),
    'engine_high_power': ('Moteur lourd', 'Heavy engine'),
    'stabilizer_levitation': ('Lévitation', 'Levitation'),
    'circuit_energy': ('Circuit', 'Circuit'),
    'thruster_cryo': ('Prop. cryo', 'Cryo thruster'),
}
STATUS = {
    'editing': ('Brouillon modifié', 'Unsaved design'),
    'saved': ('Plan enregistré', 'Plan saved'),
    'hold_blueprint': ('Plan en main requis', 'Hold a blueprint'),
    'read_only': ('Plan en lecture seule', 'Read-only plan'),
    'changed': ('Plan changé : rouvrir', 'Plan changed: reopen'),
    'too_far': ('Approcher du garage', 'Move closer to garage'),
    'cooldown': ('Patienter', 'Please wait'),
    'build_built': ('Véhicule assemblé', 'Vehicle assembled'),
    'build_invalid': ('Corriger le plan', 'Fix the design'),
    'build_save_first': ('Enregistrer le plan', 'Save the plan first'),
    'build_clear_cursor': ('Libérer le curseur', 'Clear carried item'),
    'build_missing': ('Pièces manquantes', 'Missing parts'),
    'build_space': ('Dégager la sortie', 'Clear the spawn area'),
    'build_permission': ('Fabrication interdite', 'Assembly not allowed'),
    'build_busy': ('Garage occupé', 'Garage busy'),
    'build_unavailable': ('Fabrication indisponible', 'Assembly unavailable'),
    'build_pending': ('Assemblage en reprise', 'Assembly recovering'),
    'name_changed': ('Nom enregistré', 'Name saved'),
    'name_invalid': ('Nom invalide', 'Invalid name'),
    'name_denied': ('Renommage refusé', 'Rename refused'),
    'save_unavailable': ('Sauvegarde indisponible', 'Save unavailable'),
    'save_pending': ('Sauvegarde en attente', 'Save pending'),
    'library_full': ('Archive pleine', 'Library full'),
    'library_unavailable': ('Archive indisponible', 'Library unavailable'),
    'library_confirm': ('Confirmer le chargement', 'Confirm loading'),
    'error_none': ('Plan valide : enregistrer', 'Valid design: save'),
    'error_format': ('Données invalides', 'Invalid data'),
    'error_too_large': ('Grille trop grande', 'Grid too large'),
    'error_unknown_module': ('Pièce inconnue', 'Unknown module'),
    'error_outside': ('Pièce hors grille', 'Module outside grid'),
    'error_overlap': ('Pièces superposées', 'Modules overlap'),
    'error_required': ('Modules essentiels requis', 'Required modules missing'),
    'error_pilots': ('Un seul pilote requis', 'Exactly one pilot'),
    'error_detached': ('Pièce détachée', 'Disconnected module'),
    'error_seat_blocked': ('Accès du siège bloqué', 'Seat access blocked'),
    'error_propulsion': ('Propulsion mal orientée', 'Check propulsion'),
    'error_too_heavy': ('Véhicule trop lourd', 'Vehicle too heavy'),
    'error_lift': ('Portance insuffisante', 'Not enough lift'),
    'error_energy': ('Batterie requise', 'Battery required'),
    'error_stability': ('Stabilité insuffisante', 'Not enough stability'),
    'error_too_many_seats': ('Trop de sièges', 'Too many seats'),
}
MODELS = {
    'models_open': ('Modèles', 'Designs'),
    'models_title': ('Charger un modèle', 'Load a design'),
    'model_basic': ('Base : 4 pièces', 'Basic: 4 parts'),
    'model_courier': ('Moto basse', 'Low courier'),
    'models_warning': ('Remplace le brouillon non enregistré. Aucun matériau fourni.', 'Replaces the unsaved draft. No materials included.'),
    'models_help': (
        'Choisissez un point de départ. Le modèle remplace les pièces du brouillon ; le plan tenu reste intact jusqu’à son enregistrement.\n\nBase : quatre pièces pour apprendre.\nMoto : silhouette basse, moteurs latéraux et poste central.\n\nAucun matériau offert. Enregistrez puis assemblez avec les vraies pièces demandées au garage.',
        'Choose a starting point. The design replaces draft modules; the held blueprint stays unchanged until saved.\n\nBasic: four parts for learning.\nCourier: low body, side engines and a central pilot.\n\nNo free materials. Save, then assemble with the real parts required by the garage.'),
}


def main():
    for index, locale in enumerate(('fr_fr', 'en_us')):
        path = ROOT / f'src/main/resources/assets/legacyoftheforce/lang/{locale}.json'
        values = json.loads(path.read_text(encoding='utf-8'))
        for key, labels in PARTS.items():
            values['speeder.legacyoftheforce.part_short_' + key] = labels[index]
        for key, labels in STATUS.items():
            values['speeder.legacyoftheforce.status_short_' + key] = labels[index]
        for key,labels in MODELS.items():
            values['speeder.legacyoftheforce.'+key]=labels[index]
        values['profile.legacyoftheforce.energy_title']=('Énergie de Force','Force energy')[index]
        values['profile.legacyoftheforce.alignment_title']=('Alignement','Alignment')[index]
        values['speeder.legacyoftheforce.rotate_short'] = 'Rot.'
        path.write_text(json.dumps(values, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
