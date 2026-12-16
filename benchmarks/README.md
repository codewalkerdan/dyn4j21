# dyn4j21 benchmarks

JMH benchmarks that compile the library sources from `../src/main/java` directly,
so they always measure the current working tree.

```bash
# build (from the repository root)
./mvnw -f benchmarks/pom.xml clean package

# run everything (~10 minutes)
java -jar benchmarks/target/benchmarks.jar

# run a subset, e.g. only world stepping, and save results
java -jar benchmarks/target/benchmarks.jar WorldStep -rf json -rff results.json
```

Comparing two versions: check out commit A, build and run with `-rff a.json`,
check out commit B, build and run with `-rff b.json`, then compare the scores
(or load both files into https://jmh.morethan.io).

| Benchmark | What it stresses |
|---|---|
| `WorldStepBenchmark.step` (`PYRAMID`) | Contact solver: 210 stacked boxes |
| `WorldStepBenchmark.step` (`MIXED_PILE`) | Broadphase + narrowphase: 400 mixed shapes in a container |
| `WorldStepBenchmark.step` (`CHAIN`) | Joint solver: 100-link revolute chain |
| `GeometryBenchmark.*` | GJK/EPA, GJK distance, convex hull |

## Results

`results/baseline-phase0.json` holds the reference numbers for the unmodified
upstream code (dyn4j 6.0.0 sources), measured on JDK 25 on the developer's
machine. Numbers are only comparable when measured on the same machine and JDK.

## Profiling findings (Phase 5, December 2026)

Measured on an AMD Ryzen 9 5950X, JDK 25, with JMH's `gc` profiler and Java
Flight Recorder (`-prof jfr`, viewed with `jfr view hot-methods` and
`jfr view allocation-by-site`).

**Where the time goes.** There is no single hotspot. In the `PYRAMID` scene the
contact solver loops (`SequentialImpulses.solvePositionContraints` /
`solveVelocityContraints`) take about 19% of samples; the rest is spread over
collision detection (`Polygon.getFarthestVertexIndex`, GJK/EPA, clipping),
small vector operations, and `HashMap`/`ArrayList` access.

**Allocation.** Per simulated step: `PYRAMID` about 1.1 MB, `MIXED_PILE` about
635 KB, `CHAIN` about 40 KB. Garbage collection takes under 1% of the run time
(`gc.time` from `-prof gc`: about 18 ms per 5 s of `PYRAMID`). The
allocation experiment below shows that reducing allocation does not make the
engine faster.

**`Math.fma` was evaluated and rejected.** Raw results are in
`results/fma-experiment/` (two interleaved rounds per variant); the code is on
the local `experiment/fma` branch.

| Variant | Tests failing | World step vs. master |
|---|---|---|
| `fma` in `Vector2.dot`/`cross`/magnitude and all `Transform` methods | 18 | 0% to +3% (slower or equal) |
| Same, but `cross` left as plain arithmetic | 3 | -0.1% to +1.8% (equal) |

With `fma` in the cross product, `a.cross(b)` is no longer exactly
`-b.cross(a)`. The geometry code depends on that antisymmetry: hull
generators produced non-convex hulls, `GiftWrap` looped forever, and SAT
returned a flipped normal. Without it the results still change (for example a
GJK/EPA penetration depth moved from 0.654 to 0.757 in `CircleSliceTest`), and
there is no measurable speedup. `Math.fma` is also very slow on CPUs without
hardware FMA, where Java falls back to a software routine.

**Reducing allocation was evaluated and rejected.** Raw results are in
`results/alloc-experiment/` (`-prof gc`, two interleaved rounds per variant);
the code is on the local `experiment/alloc` branch. All variants kept the
simulation results bit-identical.

* A: `AABB.sweep(x, y)` instead of copy, translate and union in
  `computeSweptAABB`.
* B: `Segment.getFarthestPoint` (used by capsules) allocates only the vector it
  returns, not both transformed endpoints.
* C: a `Convex.getFarthestPoint(vector, transform, destination)` default method,
  implemented without allocation by polygons, segments, capsules and circles
  and used by `MinkowskiSum` for the second support point.

| World step | A+B time | A+B allocation | A+B+C time | A+B+C allocation |
|---|---|---|---|---|
| `PYRAMID` | +1.0% | -0.1% | +3.9% | +0.1% |
| `MIXED_PILE` | +1.9% | -7.9% | +3.3% | -13.5% |
| `CHAIN` | -0.6% | 0% | +1.2% | +0.2% |

Positive time is slower; run-to-run noise on this machine is about 3%. Fewer
allocations did not make anything faster, and C would silently bypass custom
subclasses that override only the two-argument `getFarthestPoint`.

**Do not trust JFR allocation sampling alone.** `jfr view allocation-by-site`
attributed about 32% of `PYRAMID` allocation to the `AABB` copy in
`computeSweptAABB`, but removing it changed `gc.alloc.rate.norm` by 0.1%: the
JIT already eliminates that copy by escape analysis, and JFR's samples include
the warm-up before that optimization happens. Confirm a hotspot with
`-prof gc` (`gc.alloc.rate.norm`) before acting on it.

**Conclusion.** Neither arithmetic (`Math.fma`) nor allocation limits this
engine's speed; the time is in the solver loops and collision detection
themselves. Meaningful gains would need algorithmic changes, for example in
broadphase pair handling or the constraint solver.

## Determinism (7.1.0)

`bench.Determinism` writes a hash of every body's state after each step of four
scenes, plus a comparison of the transcendental `Math` functions with
`StrictMath`; the `Determinism check` CI workflow runs it on several platforms
and compares the output (`.github/scripts/determinism_compare.py`).

With `Math`, x64 and ARM gave different results for `sin`, `cos` and `log`, and
`pow`/`cbrt` differed even between JDK versions and vendors on x64; ARM
simulations diverged from x64 after 1-69 steps. With `StrictMath` all 11 tested
combinations are bit-identical. The cost is not measurable (`results/strictmath/`,
two interleaved rounds; positive is slower):

| Benchmark | `Math` | `StrictMath` | Change |
|---|---|---|---|
| World step `PYRAMID` | 84.1 ms | 77.9 ms | -7.3% |
| World step `MIXED_PILE` | 86.0 ms | 85.6 ms | -0.4% |
| World step `CHAIN` | 12.4 ms | 11.1 ms | -10.8% |
| GJK/EPA penetration | 250 ns | 273 ns | +9.3% (one outlier round) |

The apparent speedups are machine drift and, for `CHAIN`, a slightly different
trajectory; trigonometric functions run a few times per body per step, not in
the inner loops.

