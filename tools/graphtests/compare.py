"""Compares traced paths and castle outcomes (results.tsv) with the expected values (cases.json).
Writes graph_results.csv and exits with 1 if any case fails.
"""
import csv, json, sys
rows = json.load(open('cases.json'))
res = {l.split('\t')[0]: l.rstrip('\n').split('\t') for l in open('results.tsv')}
out=[]
for r in rows:
    _, path, ks, qs, kf = res[r['id']]
    bw_ks, bw_qs = ks=='DONE', qs=='DONE'
    path_ok = path == r['path']; oracle_ok = (bw_ks==r['oracle_ks']) and (bw_qs==r['oracle_qs'])
    r.update(actual_path=path, bw_ks=ks, bw_qs=qs, king_first=kf, path_ok=path_ok, oracle_ok=oracle_ok,
             result='Pass' if path_ok and oracle_ok else 'Fail')
    out.append(r)
    print(r['id'], r['result'], r['path']==path, path, ks, qs, r['oracle_ks'], r['oracle_qs'], kf if r['base']=='G02' else '')
json.dump(out, open('results.json','w'), indent=1)
# coverage
for side in 'WB':
    paths = {r['actual_path'] for r in out if r['side']==side and r['purpose']=='TR'}
    edges=set()
    for p in {r['actual_path'] for r in out if r['side']==side}:
        n=p.split('-'); edges |= set(zip(n,n[1:]))
    print(side, 'distinct TR paths', len(paths), 'edges', len(edges))

PURPOSE = {'TR': 'Prime path TR', 'SPEC': 'Specification check'}
with open('graph_results.csv', 'w', newline='') as fh:
    w = csv.writer(fh)
    w.writerow(['ID','Side','Purpose','FEN','Setup moves','Condition','Expected path','Actual path',
                'Oracle KS legal','Oracle QS legal','BlackWidow KS status','BlackWidow QS status','Result'])
    for r in out:
        w.writerow([r['id'], r['side'], PURPOSE[r['purpose']], r['fen'], r['setup'], r['desc'],
                    r['path'] if r['purpose']=='TR' else '(oracle decides)', r['actual_path'],
                    r['oracle_ks'], r['oracle_qs'], r['bw_ks'], r['bw_qs'], r['result']])
fails = [r['id'] for r in out if r['result'] != 'Pass']
print(f"{len(out)} executions: {len(out)-len(fails)} passed, {len(fails)} failed {fails}")
sys.exit(1 if fails else 0)
