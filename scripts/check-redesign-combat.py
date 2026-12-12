"""Combine completed native campaigns only when the exact JAR and compiled harness agree."""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLANETS = {'ilum', 'tatooine', 'endor', 'mustafar', 'dagobah', 'jedha'}


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('campaigns', nargs='+')
    args = parser.parse_args()
    candidate = None
    harness = None
    rows = []
    pids = set()
    for campaign in args.campaigns:
        assert campaign.isalnum() and len(campaign) <= 8
        folder = ROOT / '.tools' / ('boss-six-' + campaign)
        result = read(folder / 'result.json')
        inputs = read(folder / 'candidate-inputs.json')
        initial = read(folder / 'artifact-initial.json')
        final = read(folder / 'artifact-final.json')
        assert result['frozenInputs'] and not result['stopped'] and initial == final
        assert result['jarSha256'] == inputs['jarSha256'] == final['jarSha256']
        assert result['source'] == inputs['source']
        current_harness = {r['path']: r['sha256'] for r in inputs['harness']}
        if candidate is None:
            candidate, harness = result['jarSha256'], current_harness
        assert candidate == result['jarSha256'] and harness == current_harness
        for case in result['cases']:
            assert case['passed'] and case['scenarioExit'] == case['oracleExit'] == 0
            oracle = read(folder / (case['planet'] + '-oracle.json'))
            processes = read(ROOT / '.tools' / ('boss-network-' + case['run'] + '-result.json'))
            assert processes['observed'] and processes['serverExitCode'] == 0
            assert len(processes['clients']) == 2
            assert all(p['exitCode'] == 0 and not p['forced'] for p in processes['clients'])
            for side in ('one', 'two'):
                client_log = (ROOT / f'run-boss-network-client-{side}-{case["run"]}' / 'logs/latest.log').read_text(encoding='utf-8')
                assert 'Development window display=3 monitor=' in client_log
                assert 'BOSS_NETWORK_CLIENT_PASS' in client_log
            assert oracle['planet'] == case['planet'] and len(oracle['bosses']) == 2
            assert all(b['contributors'] == 2 and b['phaseTwoEffect'] and b['damagingSignature'] for b in oracle['bosses'])
            assert oracle['exactSharedLoot'] and oracle['pendingVictories'] == 0
            assert oracle['temporaryEncounterEntitiesCleared'] and oracle['nativeFramebuffers'] == 12
            assert len(set(oracle['nativePids'])) == 3
            # Windows may reuse a terminated PID in a later isolated case.
            pids.update((case['run'], pid) for pid in oracle['nativePids'])
            rows.append(dict(campaign=campaign, run=case['run'], **oracle))
    assert len(rows) == 6 and {r['planet'] for r in rows} == PLANETS, 'All six distinct planet pairs required'
    print(json.dumps(dict(
        scope='Six native planet pairs across completed partial campaigns; initial gear/placement fixtures, no terminal voyage or survival-from-zero claim. Image review and aesthetic judgment remain separate.',
        jarSha256=candidate, sameCompiledHarness=True, harnessClasses=len(harness),
        planets=6, bosses=12, nativeFramebuffers=sum(r['nativeFramebuffers'] for r in rows),
        normalNativeProcesses=len(pids), cases=rows), indent=2))


if __name__ == '__main__':
    main()
