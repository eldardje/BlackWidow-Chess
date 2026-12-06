"""Generates the graph-based castling test cases (Prime Path Coverage) and their expected results.

Expected castle outcomes come from python-chess, never from BlackWidow. Writes cases.json and
cases.tsv to the current directory. Run through run-graph-tests.bat.
"""
import chess, csv, itertools, json, sys
KS = {'k1':({'g1':'N'},set(),'4-9'), 'k2':({},{'h1'},'4-5-9'), 'k3':({'f5':'r'},set(),'4-5-6-9'),
      'k4':({'e2':'p'},set(),'4-5-6-7-9'), 'k5':({},set(),'4-5-6-7-8-9')}
QS = {'q1':({'b1':'N'},set(),'9-14'), 'q2':({},{'a1'},'9-10-14'), 'q3':({'d5':'r'},set(),'9-10-11-14'),
      'q4':({'e2':'p'},set(),'9-10-11-12-14'), 'q5':({},set(),'9-10-11-12-13-14')}
KSD = {'k1':'f1/g1 occupied','k2':'h1 rook missing','k3':'f1 attacked','k4':'enemy pawn on e2','k5':'king side castle added'}
QSD = {'q1':'b1/c1/d1 occupied','q2':'a1 rook missing','q3':'d1 attacked','q4':'enemy pawn on e2','q5':'queen side castle added'}
def fen(pieces, rights='KQ', stm='w'):
    b = chess.Board(None); b.turn = stm=='w'
    for s,p in pieces.items(): b.set_piece_at(chess.parse_square(s), chess.Piece.from_symbol(p))
    rows = b.board_fen()
    return f"{rows} {stm} {rights or '-'} - 0 1"
base = {'e1':'K','a1':'R','h1':'R','e8':'k'}
cases = []  # id, fen, setup, white_path, desc, purpose
def add(cid, pieces, rights, setup, path, desc, purpose):
    cases.append(dict(id=cid, fen=fen(pieces, rights), setup=setup, path=path, desc=desc, purpose=purpose))
add('G01', base, '', '', '1-2', 'No castling rights in FEN', 'TR')
add('G02', base, 'KQ', 'e1d1 e8d8 d1e1 d8e8', '1-2', 'King moved and returned (rights lost)', 'TR')
p = dict(base); del p['e1']; p['d1']='K'
add('G03', p, 'KQ', '', '1-3-14', 'Rights held but king not on e1', 'TR')
n = 4
for k, q in itertools.product(KS, QS):
    if (k,q) in [('k4','q5'),('k5','q4')]: continue
    p = dict(base); p.update(KS[k][0]); p.update(QS[q][0])
    for r in KS[k][1] | QS[q][1]: p.pop(r)
    add(f'G{n:02d}', p, 'KQ', '', '1-3-'+KS[k][2]+'-'+QS[q][2][2:], f'{KSD[k]}; {QSD[q]}', 'TR'); n += 1
# extra spec-graph checks
add(f'G{n:02d}', base, 'Q', '', '1-3-4-5-6-7-9-10-11-12-13-14', 'Only queen-side right in FEN', 'SPEC')
n += 1
add(f'G{n:02d}', base, 'K', '', '1-3-4-5-6-7-8-9-10-11-12-14', 'Only king-side right in FEN', 'SPEC')
p = dict(base); p['h1']='N'
n += 1
add(f'G{n:02d}', p, 'KQ', '', '1-3-4-5-6-9-10-11-12-13-14', 'Knight on h1 instead of rook', 'SPEC')

def mirror_fen(f):
    parts = f.split()
    rows = '/'.join(r.swapcase() for r in reversed(parts[0].split('/')))
    return f"{rows} {'b' if parts[1]=='w' else 'w'} {parts[2].swapcase() if parts[2]!='-' else '-'} - 0 1"
def mirror_sq(s): return s[0]+str(9-int(s[1]))
def bpath(wp, cid):
    nodes = [x for x in wp.split('-') if x not in ('6','11')]
    out = '-'.join(nodes)
    return out
rows = []
for c in cases:
    for side in 'WB':
        f = c['fen']; setup = c['setup']; ks, qs = 'e1g1','e1c1'; path = c['path']
        if side=='B':
            f = mirror_fen(f)
            setup = ' '.join(m[:0]+mirror_sq(m[:2])+mirror_sq(m[2:4]) for m in setup.split()) if setup else ''
            ks, qs = 'e8g8','e8c8'; path = bpath(path, c['id'])
        b = chess.Board(f)
        for m in setup.split(): b.push_uci(m)
        legal = {u: chess.Move.from_uci(u) in b.legal_moves for u in (ks,qs)}
        rows.append(dict(id=c['id']+side, base=c['id'], side=side, fen=f, setup=setup, ks=ks, qs=qs, path=path,
                         oracle_ks=legal[ks], oracle_qs=legal[qs], desc=c['desc'], purpose=c['purpose']))
json.dump(rows, open('cases.json','w'), indent=1)
with open('cases.tsv','w') as o:
    for r in rows: o.write('\t'.join([r['id'], r['fen'], r['setup'], r['side'], r['ks'], r['qs']])+'\n')
print(len(rows), 'rows')
