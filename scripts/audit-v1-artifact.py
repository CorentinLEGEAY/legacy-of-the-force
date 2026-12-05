"""Static production artifact audit. Does not claim runtime, gameplay or client rendering validation."""
import argparse,hashlib,json,re,tomllib,zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
def audit(path):
    with zipfile.ZipFile(path) as archive:
        names=set(archive.namelist());parsed={name:json.loads(archive.read(name)) for name in names if name.endswith('.json')}
        metadata=tomllib.loads(archive.read('META-INF/neoforge.mods.toml').decode('utf-8'))
        assert len(metadata['mods'])==1 and metadata['mods'][0]['modId']=='legacyoftheforce','Expected exactly the single project mod'
        mod_version=metadata['mods'][0]['version']
        assert isinstance(mod_version,str) and re.fullmatch(r'[0-9][A-Za-z0-9._+-]{0,63}',mod_version),'Unresolved or unsafe artifact version'
        configs=[entry['config'] for entry in metadata['mixins']]
        expected={'legacyoftheforce.mixins.json','legacyoftheforce.force.mixins.json','legacyoftheforce.lightsaber.mixins.json','legacyoftheforce.client.mixins.json'}
        assert set(configs)==expected,'Mixin metadata differs from the intended distribution'
        common=[];client=[]
        for config in configs:
            data=parsed[config];assert data['required'] and data['injectors']['defaultRequire']==1
            for side,target in [('mixins',common),('client',client)]:
                for name in data.get(side,[]):
                    entry=data['package'].replace('.','/')+'/'+name+'.class';assert entry in names,f'Missing mixin {entry}';target.append(entry)
        assert len(common)==25 and len(client)==2,(len(common),len(client))
        assert not parsed['legacyoftheforce.client.mixins.json'].get('mixins'),'Client renderer mixins must not load on the dedicated server'
        for source in (ROOT/'src/gameTest/java').rglob('*.java'):
            stem=source.relative_to(ROOT/'src/gameTest/java').with_suffix('').as_posix()
            assert not any(name==stem+'.class' or name.startswith(stem+'$') for name in names),f'Test driver distributed: {stem}'
        required={'ilum','tatooine','endor','mustafar','dagobah','jedha'}
        dimensions={Path(name).stem for name in parsed if name.startswith('data/legacyoftheforce/dimension/')}
        assert required<=dimensions,'Missing planet dimension resources'
        boss_source=(ROOT/'src/main/java/com/legacyoftheforce/bosses/BossKind.java').read_text(encoding='utf-8')
        bosses=re.findall(r'\("([a-z]+_[a-z_]+)", RewardCategory\.',boss_source);assert len(bosses)==12
        for boss in bosses:
            texture=f'assets/legacyoftheforce/textures/entity/{boss}.png'
            data=archive.read(texture)
            assert data.startswith(b'\x89PNG\r\n\x1a\n'),f'Invalid boss atlas: {texture}'
            if boss in {'ilum_guardian','ilum_frost_lord'}:
                assert int.from_bytes(data[16:20],'big')==64 and int.from_bytes(data[20:24],'big')==64,f'Wrong Ilum atlas size: {texture}'
        assert 'assets/legacyoftheforce/textures/entity/boss_blade.png' in names,'Missing neutral boss blade material'
        sounds=parsed['assets/legacyoftheforce/sounds.json'];expected_sounds={'saber_ignite','saber_extinguish','saber_parry','saber_impact','speeder_engine'}|{'boss_'+boss+'_'+phase for boss in bosses for phase in ['warning','phase']}
        assert expected_sounds<=sounds.keys()
        audio_bytes=0
        for key in expected_sounds:
            event=sounds[key];assert event.get('subtitle'),f'No subtitle: {key}'
            for sound in event['sounds']:
                identifier=sound if isinstance(sound,str) else sound['name'];namespace,resource=identifier.split(':',1)
                data=archive.read(f'assets/{namespace}/sounds/{resource}.ogg');assert data.startswith(b'OggS'),f'Invalid Ogg: {identifier}';audio_bytes+=len(data)
        for locale in ['fr_fr','en_us']:
            language=parsed[f'assets/legacyoftheforce/lang/{locale}.json']
            for key in expected_sounds:assert language.get(sounds[key]['subtitle']),f'Missing {locale} subtitle {key}'
            for block in ['crystal_inspector','speeder_charger','kinetic_receiver','equipment_display']:
                assert language.get('block.legacyoftheforce.'+block)
                for location in [f'assets/legacyoftheforce/blockstates/{block}.json',f'assets/legacyoftheforce/models/block/{block}.json',f'assets/legacyoftheforce/models/item/{block}.json',f'data/legacyoftheforce/recipe/{block}.json',f'data/legacyoftheforce/loot_table/blocks/{block}.json']:assert location in parsed,location
        for particle in ['force_arc','speeder_wake']:
            assert f'assets/legacyoftheforce/particles/{particle}.json' in parsed
            assert archive.read(f'assets/legacyoftheforce/textures/particle/{particle}.png').startswith(b'\x89PNG\r\n\x1a\n')
        facets='assets/legacyoftheforce/models/item/kyber/kyber_facets.mtl'
        assert facets in names,'Missing original kyber material library'
        material=archive.read(facets).decode('utf-8')
        material_lines={line.strip() for line in material.splitlines()}
        for tone in ['clear','natural','shadow']:
            assert f'newmtl {tone}' in material_lines,f'Missing facet tone: {tone}'
        assert 'map_Kd #body' in material_lines,'Kyber materials must resolve the item texture'
        for color in ['blue','yellow','green','orange','cyan','purple','red','white']:
            model=parsed[f'assets/legacyoftheforce/models/item/crystal_{color}.json']
            assert model.get('loader')=='neoforge:obj',f'Missing faceted mesh loader: {color}'
            assert model.get('emissive_ambient') is False,'Facets must not depend on unlit ambient emission'
            namespace,resource=model['model'].split(':',1)
            mesh=archive.read(f'assets/{namespace}/{resource}').decode('utf-8')
            assert 'mtllib kyber_facets.mtl' in {line.strip() for line in mesh.splitlines()},f'Missing mesh material reference: {color}'
            assert any(line.startswith('f ') for line in mesh.splitlines()),f'Empty crystal mesh: {color}'
            for key in ['body','particle']:
                namespace,texture=model['textures'][key].split(':',1)
                assert f'assets/{namespace}/textures/{texture}.png' in names,f'Missing crystal texture: {texture}'
        return {'scope':'static artifact only; no runtime claim','modId':'legacyoftheforce','modVersion':mod_version,'jarSha256':hashlib.sha256(path.read_bytes()).hexdigest(),'jsonDocuments':len(parsed),'declaredCommonMixinClasses':len(common),'declaredClientMixinClasses':len(client),'harnessClassesDistributed':0,'planetDimensionResources':sorted(dimensions),'originalSoundEvents':len(expected_sounds),'audioBytes':audio_bytes,'facetedCrystalMeshes':8}
if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('jar',type=Path);args=parser.parse_args();print(json.dumps(audit(args.jar),indent=2))
