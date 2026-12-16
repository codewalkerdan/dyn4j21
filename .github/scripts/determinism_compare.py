#!/usr/bin/env python3
"""Compares the output of bench.Determinism from several platforms.

usage: determinism_compare.py <results-dir> <reference-platform>

Exits with status 1 if any platform's simulation differs from the reference
(or its results are missing), so CI fails on a determinism regression. The
Math-vs-StrictMath probe is informational only: the library uses StrictMath.

<results-dir> holds one sub-directory per platform. The report is printed,
added to the GitHub job summary, and emitted as ::notice annotations (which
can be read through the public check-runs API).
"""
import os
import pathlib
import sys

SCENES = ['PYRAMID', 'MIXED_PILE', 'CHAIN', 'SAP_DUPLICATES']


def load(d):
    r = {'platform': (d / 'platform.txt').read_text().strip() if (d / 'platform.txt').exists() else '?'}
    for s in SCENES:
        f = d / f'steps-{s}.txt'
        r[s] = [line.split()[1] for line in f.read_text().splitlines()] if f.exists() else None
    r['math'] = {}
    if (d / 'math.txt').exists():
        for line in (d / 'math.txt').read_text().splitlines():
            parts = line.split()
            r['math'][parts[0]] = dict(p.split('=') for p in parts[1:])
    return r


def main():
    root, ref_name = pathlib.Path(sys.argv[1]), sys.argv[2]
    runs = {d.name: load(d) for d in sorted(root.iterdir()) if d.is_dir()}
    if ref_name not in runs:
        print(f'::error title=Determinism::reference results {ref_name} are missing')
        sys.exit(1)
    ref = runs[ref_name]
    deterministic = True
    out = [f'Reference: {ref_name} ({ref["platform"]})', '']

    out.append('Simulation (600 steps; "same" = bit-identical every step, else first differing step):')
    out.append('%-28s %s' % ('platform', '  '.join('%-12s' % s for s in SCENES)))
    for name, r in runs.items():
        cells = []
        for s in SCENES:
            a, b = ref[s], r[s]
            if b is None:
                cells.append('missing')
                deterministic = False
            elif a == b:
                cells.append('same')
            else:
                deterministic = False
                first = next(i for i, (x, y) in enumerate(zip(a, b)) if x != y) + 1
                cells.append(f'step {first}')
        out.append('%-28s %s' % (name, '  '.join('%-12s' % c for c in cells)))

    out.append('')
    out.append('Math functions: groups of platforms with identical results; differ = results != StrictMath:')
    funcs = list(ref['math'])
    for fn in funcs:
        groups = {}
        for name, r in runs.items():
            m = r['math'].get(fn)
            if m:
                groups.setdefault(m['Math'], []).append(f'{name}(differ={m["differ"].split("/")[0]})')
        strict = {r['math'][fn]['StrictMath'] for r in runs.values() if fn in r['math']}
        out.append(f'{fn}: {len(groups)} distinct Math result set(s); StrictMath identical everywhere: {len(strict) == 1}')
        for i, members in enumerate(groups.values(), 1):
            out.append(f'  group {i}: ' + ', '.join(members))

    out.append('')
    out.append('Platforms:')
    for name, r in runs.items():
        out.append(f'  {name}: {r["platform"]}')

    report = '\n'.join(out)
    print(report)
    if 'GITHUB_STEP_SUMMARY' in os.environ:
        with open(os.environ['GITHUB_STEP_SUMMARY'], 'a') as f:
            f.write('```\n' + report + '\n```\n')
    # annotations: split into chunks so each stays well under the size limit
    chunk = []
    for line in out:
        chunk.append(line)
        if len(chunk) == 25:
            print('::notice title=Determinism::' + '%0A'.join(chunk))
            chunk = []
    if chunk:
        print('::notice title=Determinism::' + '%0A'.join(chunk))
    if not deterministic:
        print('::error title=Determinism::simulation results differ between platforms (see the table above)')
        sys.exit(1)


if __name__ == '__main__':
    main()
