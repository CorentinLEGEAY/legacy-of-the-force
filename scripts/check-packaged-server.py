"""Verify the distributed JAR, two standalone server boots and native persisted water flow."""
import argparse,hashlib,importlib.util,json,tomllib,zipfile
from pathlib import Path
from read_nbt import load
from artifact_identity import candidate_jar
spec=importlib.util.spec_from_file_location('ilum',Path(__file__).with_name('check-ilum-worlds.py'))
ilum=importlib.util.module_from_spec(spec);spec.loader.exec_module(ilum)

COMMON_MIXINS = {
    'legacyoftheforce.mixins.json': {'ArenaFluidFlowMixin','ArenaBucketMixin','ArenaBucketPickupMixin'},
    'legacyoftheforce.force.mixins.json': {'ItemOwnershipAccessor','MobSuspensionMovementMixin'},
    'legacyoftheforce.lightsaber.mixins.json': {
        'PlayerMenuStateMixin','PersonalMenuDropMixin','PersonalMenuCloseMixin','ExternalMenuCloseMixin',
        'CompoundStorageAccessor','EnderStorageAccessor','StorageInventoryLockMixin','HopperStorageLockMixin',
        'RareItemPickupMixin','RareItemMovementMixin','HopperRarePickupMixin','NativeRareAutomationMixin',
        'RareDispenserMixin','RareMobPickupMixin','RareInvWrapperMixin','RareSidedInvWrapperMixin',
        'RareDeathEntryMixin','RareDeathEquipmentMixin','RareDeathDropsMixin','RareDeathRespawnMixin'},
}
CLIENT_MIXINS = {'ResponsiveScreenMixin','ResponsiveGraphicsMixin','SpeederRiderPoseMixin'}
QUESTS = {'echo_of_ilum','path_of_traveler','holocron_ward','holocron_twin','holocron_precision','holocron_momentum',
          'expedition_ilum','expedition_tatooine','expedition_endor','expedition_mustafar','expedition_dagobah','expedition_jedha'}

def verify(repo,run):
    result=json.loads((repo/f'.tools/packaged-{run}-result.json').read_text(encoding='utf-8-sig'));root=Path(result['serverRoot']);world=Path(result['world'])
    assert len(result['phases'])==2 and len({p['pid'] for p in result['phases']})==2 and all(p['exitCode']==0 and not p['forced'] for p in result['phases'])
    jar=Path(result['sourceJar']) if 'sourceJar' in result else candidate_jar(repo);digest=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
    assert digest==result['jarSha256']==hashlib.sha256((root/'mods'/jar.name).read_bytes()).hexdigest().upper()
    with zipfile.ZipFile(jar) as archive:
        names=archive.namelist();assert not any(any(t in f for t in ('GameTests','ClientDriver','Validation')) for f in names)
        test_root=repo/'src/gameTest/java'
        test_stems=[p.relative_to(test_root).with_suffix('').as_posix() for p in test_root.rglob('*.java')]
        assert not any(name==stem+'.class' or name.startswith(stem+'$') for name in names for stem in test_stems), 'Test-only class distributed'
        assert 'com/legacyoftheforce/quests/QuestLifecycle.class' in names
        assert json.loads(archive.read('data/legacyoftheforce/quests/echo_of_ilum.json'))['rewards']=={'xp':0,'alignmentTenths':0}
        assert json.loads(archive.read('data/legacyoftheforce/worldgen/structure/echo_ruin.json'))['type']=='legacyoftheforce:echo_ruin'
        metadata=archive.read('META-INF/neoforge.mods.toml').decode()
        mods=tomllib.loads(metadata)['mods']
        assert len(mods)==1 and mods[0]['modId']=='legacyoftheforce'
        version=mods[0]['version']
        assert isinstance(version,str) and version and '${' not in version
        for config_name,expected in COMMON_MIXINS.items():
            config=json.loads(archive.read(config_name))
            assert config['required'] and config['injectors']['defaultRequire']==1 and set(config['mixins'])==expected
            assert not config.get('client'), 'Unexpected mixed-side configuration'
            for mixin in expected: assert config['package'].replace('.','/')+'/'+mixin+'.class' in names
            assert f'config="{config_name}"' in metadata
        client=json.loads(archive.read('legacyoftheforce.client.mixins.json'))
        assert client['required'] and client['injectors']['defaultRequire']==1 and not client.get('mixins') and set(client['client'])==CLIENT_MIXINS
        for mixin in CLIENT_MIXINS: assert client['package'].replace('.','/')+'/'+mixin+'.class' in names
        assert 'config="legacyoftheforce.client.mixins.json"' in metadata
        assert {Path(name).stem for name in names if name.startswith('data/legacyoftheforce/quests/') and name.endswith('.json')}==QUESTS
        for language in ('fr_fr','en_us'):
            language_data=json.loads(archive.read(f'assets/legacyoftheforce/lang/{language}.json'))
            assert language_data['boss.legacyoftheforce.fluid_locked'] and language_data['quest.legacyoftheforce.archive_unavailable']
            assert language_data['saber.legacyoftheforce.menu_recovery'] and language_data['saber.legacyoftheforce.menu_retained']
            assert language_data['saber.legacyoftheforce.cursor_waiting'] and language_data['saber.legacyoftheforce.storage_wait']
    for phase in (1,2):
        log=(repo/f'.tools/packaged-{run}-phase{phase}.log').read_text(encoding='utf-8-sig')
        assert 'mods folder locator' in log and f'Legacy of the Force {version} (legacyoftheforce)' in log and 'infrastructure loaded' in log
        assert 'Loaded 12 optional quest guides' in log
        assert f'LOTF_JAR_FLOW_PASS_{phase}' in log and 'Reward journal recovered; profiles synchronized.' in log and 'All dimensions are saved' in log
        assert 'MixinApplyError' not in log and 'InvalidInjectionException' not in log and "'/legacyoftheforce:ilum" in log
        if result.get('mixinVerbose'):
            console=(repo/f'.tools/packaged-{run}-phase{phase}-console.log').read_text(encoding='utf-8-sig')
            assert all(mixin in console for mixin in ('ArenaFluidFlowMixin','ArenaBucketMixin','ArenaBucketPickupMixin'))
            assert all(mixin in console for mixin in ('PlayerMenuStateMixin','PersonalMenuDropMixin','PersonalMenuCloseMixin','ExternalMenuCloseMixin','CompoundStorageAccessor','StorageInventoryLockMixin'))
    level=load(world/'level.dat')['Data'];assert 'Player' not in level
    chunk=ilum.read_chunk(world/'region',0,0);assert ilum.block(chunk,0,100,0)==ilum.block(chunk,1,100,0)=='minecraft:water'
    assert ilum.block(chunk,0,99,0)==ilum.block(chunk,1,99,0)=='minecraft:stone'
    assert ilum.block(chunk,4,100,0)==ilum.block(chunk,5,100,0)=='minecraft:chest'
    assert ilum.block(chunk,4,99,0)=='minecraft:hopper'
    return {'jarSha256':digest,'modVersion':version,'standaloneServerPids':[p['pid'] for p in result['phases']],'distributedHarnessClasses':0,'declaredRequiredCommonMixins':25,'declaredClientOnlyMixins':len(CLIENT_MIXINS),'questGuides':12,'nativeFlowSavedAcrossRestart':True,'ilumLoaded':True}
if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run');args=parser.parse_args();assert 1<=len(args.run)<=12 and all(c in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for c in args.run)
    print(json.dumps(verify(Path(__file__).resolve().parent.parent,args.run),indent=2))
