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
635 KB, `CHAIN` about 40 KB. About a third of the `PYRAMID` allocation comes
from `Polygon.getFarthestPoint`, which returns a new `Vector2` from
`Transform.getTransformed` on every GJK support call; escape analysis does not
remove it because the vector is returned to the caller. Removing it would
require a destination-vector variant of `Convex.getFarthestPoint` on all
shapes. That is an API change with an uncertain gain and has not been done.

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
