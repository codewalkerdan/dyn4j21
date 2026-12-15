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
