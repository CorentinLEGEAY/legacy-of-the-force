"""Bounded resource/data audit for the actual packaged planetary expansion."""
import io,json,struct
from generate_alien_worlds import PALETTES

def audit_planets(package,parsed):
    ns='legacyoftheforce:';root='assets/legacyoftheforce/';data='data/legacyoftheforce/'
    for name in PALETTES:
        for path in [root+f'blockstates/{name}.json',root+f'models/block/{name}.json',root+f'models/item/{name}.json',data+f'loot_table/blocks/{name}.json']:
            assert path in parsed,path
        png=package.read(root+f'textures/block/planets/{name}.png')
        assert png[:8]==b'\x89PNG\r\n\x1a\n' and struct.unpack('>II',png[16:24])==(32,32),name
        for locale in ['fr_fr','en_us']:assert parsed[root+f'lang/{locale}.json'].get('block.legacyoftheforce.'+name)
    for planet in ['ilum','tatooine','endor','mustafar','dagobah','jedha']:
        assert parsed[data+f'dimension/{planet}.json']['generator']['settings']==ns+planet
        settings=parsed[data+f'worldgen/noise_settings/{planet}.json']
        assert settings['noise']=={'min_y':-64,'height':384,'size_horizontal':1,'size_vertical':2}
        assert settings['noise_router']['final_density']==settings['noise_router']['initial_density_without_jaggedness']
        def references(value):
            if isinstance(value,dict):
                if value.get('type')=='minecraft:noise' and value.get('noise','').startswith(ns):
                    assert data+'worldgen/noise/'+value['noise'].split(':')[1]+'.json' in parsed
                for child in value.values():references(child)
            elif isinstance(value,list):
                for child in value:references(child)
        references(settings)
        feature=parsed[data+f'worldgen/configured_feature/{planet}_alien_landscape.json']
        assert feature['type']==ns+'alien_landscape' and feature['config']['planet']==planet
        cfg=feature['config'];assert 1<=cfg['landmark_chance']<=64 and 8<=cfg['maximum_height']<=36 and 0<=cfg['detail_attempts']<=32
        biomes=[v for k,v in parsed.items() if k.startswith(data+'worldgen/biome/'+planet+'_')]
        assert biomes
        for biome in biomes:
            assert biome['features'][10][-1]==ns+planet+'_alien_landscape'
            assert biome['effects']['ambient_loop_sound']==ns+'ambience_'+planet
        sound=parsed[root+'sounds.json']['ambience_'+planet]
        assert sound['sounds'][0]['stream'] and sound['sounds'][0]['volume']<=.5
        assert package.read(root+f'sounds/ambience/{planet}.ogg').startswith(b'OggS')
    return {'originalPlanetMaterials':len(PALETTES),'ownPlanetDensityFields':6,'originalPlanetAmbiences':6,
            'scope':'Resource references and bounded settings only; not native terrain/visual/listening validation'}
