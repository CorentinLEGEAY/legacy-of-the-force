"""Independent two-socket boss-pair oracle for each generated planet.

Initial equipment/level and between-fight placement are test fixtures. This is
not a paid terminal voyage or a certification of a survival adventure from zero.
"""
import argparse
from collections import Counter
import importlib.util
import json
import tomllib
from pathlib import Path
from read_nbt import load


def module(name, filename):
    spec=importlib.util.spec_from_file_location(name,Path(__file__).with_name(filename))
    result=importlib.util.module_from_spec(spec);spec.loader.exec_module(result);return result


matrix=module('matrix','check-boss-matrix.py')
network=module('network','check-boss-network.py')
MOD='legacyoftheforce:'


def stock(items):
    result=Counter()
    for item in items:
        value={key:value for key,value in item.items() if key not in ('Slot','count')}
        result[json.dumps(value,sort_keys=True)]+=item['count']
    return result


def saber(player):
    found=[item for item in player['Inventory'] if item['id']==MOD+'lightsaber']
    assert len(found)==1 and found[0]['count']==1
    result=found[0]['components'][MOD+'saber_assembly']
    condition=result.get('condition',100)
    assert 0<=condition<=100 and result['active'] in (0,1)
    # This route never toggles a healthy blade. Normal wear must switch it off at zero.
    assert bool(result['active'])==(condition>0)
    return result


def verify(repo,run,planet):
    world=repo/f'run-boss-{run}/world'
    prefix=repo/f'.tools/boss-network-{run}'
    launch=json.loads(Path(str(prefix)+'-result.json').read_text(encoding='utf-8-sig'))
    assert launch['observed'] and launch['serverExitCode']==0 and launch['planet']==planet and launch['campaign']
    assert len(launch['clients'])==2 and all(c['exitCode']==0 and not c.get('forced',True) for c in launch['clients'])
    assert json.loads((world.parent/'ops.json').read_text(encoding='utf-8-sig'))==[],'Fixture privileges must be removed'
    proof=load(world/'validation/boss-network-server.nbt')
    assert proof['schemaVersion']==1 and proof['planet']==planet and proof['campaign'] and not proof['solo']
    assert proof['fixtureScope']=='initial_loadout_and_between_fight_placement_only'
    assert proof['serverClass']=='net.minecraft.server.dedicated.DedicatedServer'
    initial={matrix.regions.uid(p['UUID']):p for p in proof['initialPlayers']}
    players={matrix.regions.uid(p['owner']):p for p in proof['players']}
    assert len(initial)==len(players)==2 and initial.keys()==players.keys()
    assert len({p['endpoint'] for p in players.values()})==2
    assert all(not p['memoryConnection'] and p['endpoint'].startswith('/127.0.0.1:') for p in players.values())
    cases=[case for case in matrix.CASES if case[0]==planet]
    assert len(cases)==len(proof['battles'])==2
    assert [b['kind'] for b in proof['battles']]==[case[1].upper() for case in cases]
    wear=tomllib.loads((world.parent/'config/legacyoftheforce-saber.toml').read_text(encoding='utf-8-sig'))['maintenance']['wearPerAttack']
    clients={};pids={proof['serverPid']};pngs=0;rare_ids=set();broken=0
    for item in launch['clients']:
        profile=Path(item['profile']);client=load(profile/'validation/boss-network-client.nbt')
        assert client['schemaVersion']==1 and client['planet']==planet and client['campaign'] and client['pid']==item['pid']
        owner=matrix.regions.uid(client['lastPlayer']['owner']);assert owner in players and players[owner]['name']==item['name']
        clients[owner]=client;pids.add(client['pid'])
        native=players[owner]['native'];saved=load(world/f'playerdata/{owner}.dat')
        assert saved['Inventory']==native['Inventory']==client['lastPlayer']['Inventory']
        assert saved['Dimension']==native['Dimension']==client['lastPlayer']['dimension']==MOD+planet
        assert saved['playerGameType']==native['playerGameType']==0 and saved['Health']>0
        for item in saved['Inventory']:
            identities=[]
            if item['id']==MOD+'lightsaber':
                assembly=item['components'][MOD+'saber_assembly']
                identities=[assembly['saberId'],assembly['crystal']['crystalId']]
            elif item['id']==MOD+'ilum_crystal':
                identities=[item['components'][MOD+'kyber']['crystalId']]
            if identities:
                assert item['count']==1
                for identity in identities:
                    key=matrix.regions.uid(identity)
                    assert key not in rare_ids,'Duplicate native rare identity'
                    rare_ids.add(key)
        start=network.profile(initial[owner]);end=network.profile(saved)
        assert start['level']==15 and start['totalXpEarned']==proof['initialXp'] and start['alignmentTenths']==0
        assert end['totalXpEarned']==proof['initialXp']+2*cases[0][3] and end['alignmentTenths']==0
        a,b=saber(initial[owner]),saber(saved)
        assert a.get('condition',100)==100 and a['active']==1
        assert a['saberId']==b['saberId'] and a['parts']==b['parts'] and a['type']==b['type']
        for key in ['crystalId','originPlanet','baseKind','purity','stability']:
            assert a['crystal'][key]==b['crystal'][key]
        assert 0<=b.get('condition',100)<=a.get('condition',100) and b['crystal']['bondProgress']>0
        if b.get('condition',100)==0:
            assert wear>0 and client['attacks']*wear>=100,'A depleted circuit needs sufficient real attack attempts'
            broken+=1
        assert network.count(initial[owner]['Inventory'],'minecraft:golden_apple')==16
        assert 0<=network.count(saved['Inventory'],'minecraft:golden_apple')<=16
        receipt=network.loot_receipt(saved);assert receipt==network.loot_receipt(native)
        if receipt['revision']:
            record=load(world/f'data/legacyoftheforce/bosses/loot/{owner}.nbt')
            assert record['phase']=='DONE' and record['operation']==receipt['operation']
        assert client['attacks']>0
        log=(profile/'logs/latest.log').read_text(encoding='utf-8-sig')
        assert 'BOSS_NETWORK_CLIENT_PASS' in log and 'BOSS_NETWORK_CLIENT_FAILED' not in log
        assert 'Development window display=3 ' in log
        from PIL import Image
        for case in cases:
            for phase in (1,2,3):
                path=profile/f'screenshots/boss-{case[1]}-phase{phase}.png'
                with Image.open(path) as image:
                    assert image.width>=640 and image.height>=360;image.verify()
                pngs+=1
    # BOSS-07 permits shared loot: one eligible player may collect both rewards.
    # Exact published stock, native inventories and receipts are checked below.
    assert sum(client['menuClicks'] for client in clients.values())>0
    assert len(pids)==3 and clients.keys()==players.keys()
    loot=Counter();claims=set();encounters=set();reports=[]
    for index,(case,battle) in enumerate(zip(cases,proof['battles'])):
        _,kind,dark,xp,signature,effect=case
        encounter=matrix.regions.uid(battle['encounter']);assert encounter not in encounters;encounters.add(encounter)
        assert battle['dimension']==MOD+planet and {1,2,3}<=set(battle['phases']) and battle['signature']
        assert battle['signatureAttack']==signature
        matrix.phase_two(battle,kind,effect)
        evidence=battle['signatureEvidence'];assert evidence['effect']==signature
        assert evidence['boss']['UUID']==battle['encounter'] and evidence['boss']['lotfBoss']['phase']==3
        assert any(hit['amount']>0 and hit['signatureEffect'] and hit['phase']==3 for hit in battle['nativeDamage'])
        loot.update(stock(battle['publishedLoot']));assert battle['publishedLoot']
        assert {matrix.regions.uid(p['owner']) for p in battle['players']}==players.keys()
        for actor in battle['players']:
            owner=matrix.regions.uid(actor['owner']);assert actor['damage']>=2
            progress=network.profile(actor['native'])
            assert progress['totalXpEarned']==proof['initialXp']+xp*(index+1)
            assert progress['alignmentTenths']==(-250 if index==0 else 0)
            reward=matrix.named(f'boss/{encounter}/{owner}')
            receipt=load(world/f'data/legacyoftheforce/rewards/receipts/{reward[:3]}/{reward}.nbt')
            assert receipt['accepted']==1 and matrix.regions.uid(receipt['owner'])==owner and matrix.regions.uid(receipt['event'])==reward
            seen=next(b for b in clients[owner]['battles'] if b['encounter']==battle['encounter'])
            assert seen['kind']==kind.upper() and {1,2,3}<=set(seen['phases'])
            assert seen['signature'] and seen['defeated'] and seen['phaseTwoAcknowledged'] and seen['damagingSignatureAcknowledged']
        tile=battle['altarNative'];x,y,z=(tile[k] for k in ('x','y','z'))
        chunk=matrix.regions.read_chunk(world/f'dimensions/legacyoftheforce/{planet}/region',x//16,z//16)
        actual=next(b for b in chunk['block_entities'] if (b['x'],b['y'],b['z'])==(x,y,z))
        assert actual==tile and tile['Items']==[] and tile['lootVictory']==battle['encounter'] and 'pendingClaim' not in tile
        claims.add(matrix.regions.uid(tile['lastClaim']))
        packed=((x&0x3ffffff)<<38)|((z&0x3ffffff)<<12)|(y&0xfff)
        packed=packed if packed<2**63 else packed-2**64
        arena_id=matrix.named(f'{MOD}{planet}/{packed}/{kind.upper()}')
        arena=load(world/f'data/legacyoftheforce/bosses/arenas/{arena_id}.nbt')
        assert arena['state']=='COOLDOWN' and arena['encounter']==battle['encounter'] and set(arena['lootOwners'])==players.keys()
        site=battle['generatedSite'];cx,cz=site['startChunk']
        region=matrix.regions.read_chunk(world/f'dimensions/legacyoftheforce/{planet}/region',cx,cz)
        start=region['structures']['starts'][site['id']]
        assert len(start['Children'])==1 and start['Children'][0]['BB']==site['bounds']
        bx,by,bz,*_=site['bounds'];assert (x,y,z)==(bx+(5 if planet=='ilum' else 6),by+1,bz+(8 if planet=='ilum' else 9))
        reports.append({'kind':kind,'phaseTwoEffect':effect,'damagingSignature':signature,'contributors':2})
    pooled=[]
    for player in players.values():
        pooled.extend(item for item in player['native']['Inventory'] if item['id'].startswith(MOD) and item['id']!=MOD+'lightsaber')
    assert stock(pooled)==loot,'Published native altar loot must reach the two inventories exactly'
    assert sum(network.loot_receipt(p['native'])['revision'] for p in players.values())==2 and len(claims)==2
    assert not list((world/'data/legacyoftheforce/bosses/victories').glob('*.nbt'))
    for entity in matrix.entities(world/f'dimensions/legacyoftheforce/{planet}/entities'):
        assert 'UUID' not in entity or matrix.regions.uid(entity['UUID']) not in encounters
        assert entity['id'] not in {MOD+planet+'_'+case[1] for case in cases},'A second boss of the tested pair remains'
        for field in ('lotfArenaIce','lotfIllusion'):
            if field in entity:
                assert matrix.regions.uid(entity[field]['owner']) not in encounters,'Temporary encounter entity remains after cleanup'
        if entity['id']=='minecraft:item':
            assert entity['Item']['id'] not in {MOD+'lightsaber',MOD+'ilum_crystal'},'Rare loot must not also remain as a world item'
    log=Path(str(prefix)+'-server.log').read_text(encoding='utf-8-sig')
    assert 'BOSS_NETWORK_SERVER_PASS clients=2 battles=2' in log and 'All dimensions are saved' in log
    assert not any(token in log for token in ['BOSS_NETWORK_SERVER_FAILED','Boss arenas paused'])
    return {'scope':'real socket combat; fixture initial loadout and between-fight placement; no terminal voyage claim',
            'planet':planet,'nativePids':sorted(pids),'bosses':reports,'personalXpDelta':2*cases[0][3],
            'netAlignment':0,'exactSharedLoot':True,'nativeFramebuffers':pngs,'pendingVictories':0,
            'normallyWornOutSabers':broken,'rareIdentitiesPreserved':len(rare_ids),'temporaryEncounterEntitiesCleared':True}


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run')
    parser.add_argument('--planet',required=True,choices=['ilum','tatooine','endor','mustafar','dagobah','jedha'])
    args=parser.parse_args();assert 1<=len(args.run)<=12 and all(c in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for c in args.run)
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.run,args.planet),indent=2))
