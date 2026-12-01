"""Reconcile six successful planet cases across preserved campaign attempts.

Re-runs each independent native-file oracle. A green manifest, a matrix of
controlled actors, or five planets alone cannot certify this twelve-boss scope.
"""
import argparse
import importlib.util
import json
from pathlib import Path

spec=importlib.util.spec_from_file_location('planet_oracle',Path(__file__).with_name('check-boss-planet-network.py'))
planet_oracle=importlib.util.module_from_spec(spec);spec.loader.exec_module(planet_oracle)
PLANETS=('ilum','tatooine','endor','mustafar','dagobah','jedha')


def verify(repo,campaigns):
    selected={};attempts=[]
    for campaign in campaigns:
        root=repo/f'.tools/boss-six-{campaign}'
        result=json.loads((root/'result.json').read_text(encoding='utf-8-sig'))
        assert result['run']==campaign
        for case in result['cases']:
            assert case['planet'] in PLANETS
            attempts.append({'campaign':campaign,**case})
            if case['scenarioExit']!=0:
                continue
            # Keep original oracle failures in attempts; current native files decide validity.
            # This also permits a corrected checker to reconcile an already completed run.
            assert case['planet'] not in selected,f'Duplicate completed planet; select unambiguous campaign inputs: {case["planet"]}'
            selected[case['planet']]=case['run']
    assert set(selected)==set(PLANETS),f'Missing actual successful cases: {set(PLANETS)-set(selected)}'
    reports=[];kinds=set()
    for planet in PLANETS:
        report=planet_oracle.verify(repo,selected[planet],planet)
        assert len(report['bosses'])==2 and report['exactSharedLoot'] and report['pendingVictories']==0
        for battle in report['bosses']:
            assert battle['kind'] not in kinds and battle['contributors']==2
            kinds.add(battle['kind'])
        reports.append({'run':selected[planet],**report})
    assert len(kinds)==12
    return {'scope':'twelve real socket fights on six generated planets; initial loadout and arena placement fixtures',
            'planetCount':6,'nativeBossFights':12,'nativeFramebuffers':sum(r['nativeFramebuffers'] for r in reports),
            'perCasePids':{r['planet']:r['nativePids'] for r in reports},'reports':reports,
            'attempts':attempts,'terminalVoyagesCertified':False,'continuousSurvivalAdventureCertified':False,
            'visualOrAudioQualityCertified':False,'soloCertified':False,'globalV1Certified':False}


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--campaign',action='append',required=True)
    args=parser.parse_args()
    assert len(args.campaign)==len(set(args.campaign)) and len(args.campaign)<=12
    for value in args.campaign:
        assert 1<=len(value)<=8 and all(c in 'abcdefghijklmnopqrstuvwxyz0123456789_-' for c in value)
    print(json.dumps(verify(Path(__file__).resolve().parents[1],args.campaign),indent=2))
