# dyn4j21

![Actions Status](https://github.com/codewalkerdan/dyn4j21/workflows/Maven%20CI/badge.svg)
![License](https://img.shields.io/github/license/codewalkerdan/dyn4j21)
![Java](https://img.shields.io/badge/java-21+-orange)
[![JitPack](https://jitpack.io/v/codewalkerdan/dyn4j21.svg)](https://jitpack.io/#codewalkerdan/dyn4j21)

A 100% Java 2D collision detection and physics engine, modernized for Java 21.
Rigid bodies, convex shapes, joints, continuous collision detection, raycasts
and other world queries, with no runtime dependencies.

## Origin

dyn4j21 is a fork of [dyn4j](https://github.com/dyn4j/dyn4j) by William Bittle,
forked from dyn4j 6.0.0. The original code is Copyright (c) 2010-2026 William Bittle
and licensed under the [BSD 3-Clause License](LICENSE.md). This fork is independent
and not endorsed by the original author. See [NOTICE.md](NOTICE.md) for details.

The original [dyn4j.org](https://dyn4j.org) documentation and
[dyn4j-samples](https://github.com/dyn4j/dyn4j-samples) still describe the engine's
concepts well; note that dyn4j21 uses different package names and has a few API
differences (see [Coming from dyn4j](#coming-from-dyn4j)).

## Requirements

* Java 21 or newer (it is built with `--release 21` and tested on JDK 21 and 25)
* No runtime dependencies

## Installation

dyn4j21 is published through [JitPack](https://jitpack.io/#codewalkerdan/dyn4j21),
which builds it from this repository's release tags. Add the JitPack repository
and the dependency.

Maven:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.codewalkerdan</groupId>
    <artifactId>dyn4j21</artifactId>
    <version>7.1.0</version>
</dependency>
```

Gradle:

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.codewalkerdan:dyn4j21:7.1.0'
}
```

To build it yourself instead, run `./mvnw clean install`; that installs it in
your local Maven repository as `com.codewalker:dyn4j21:7.1.0`.

dyn4j21 is a Java module. In a modular application add:

```java
requires com.codewalker.dyn4j21;
```

## Getting started

A `World` holds `Body` objects and advances them in time. A body is made of one or
more fixtures, each with a convex shape (create them with `Geometry`); after adding
fixtures, give the body a mass. `MassType.INFINITE` makes it immovable, which is
what you want for floors and walls. Joints constrain how bodies move relative to
each other or to a point in the world.

<!-- snippet: getting-started -->
```java
// 1. create a world (meters, kilograms, seconds; earth gravity by default)
var world = new World<Body>();

// 2. add a static floor and a falling circle
var floor = new Body();
floor.addFixture(Geometry.createRectangle(20.0, 1.0));
floor.setMass(MassType.INFINITE);
world.addBody(floor);

var ball = new Body();
ball.addFixture(Geometry.createCircle(0.5));
ball.translate(0.0, 5.0);
ball.setMass(MassType.NORMAL);
world.addBody(ball);

// 3. hang the ball from a springy pin
var pin = new PinJoint<>(ball, new Vector2(0.0, 6.0));
pin.setSpringEnabled(true);
pin.setSpringDamperEnabled(true);
pin.setSpringFrequency(8.0);
pin.setSpringDampingRatio(0.3);
pin.setMaximumSpringForceEnabled(true);
pin.setMaximumSpringForce(1000.0);
world.addJoint(pin);

// 4. advance the simulation: fixed steps here; in a game loop call
//    world.update(elapsedSeconds) once per frame instead
for (int i = 0; i < 100; i++) {
    world.step(1);
}
```
<!-- /snippet -->

### Reading the results

After each step every body's `Transform` holds its new position and rotation. Use
the body to convert local shape coordinates into world coordinates, for example to
draw it:

<!-- snippet: reading-output -->
```java
for (Body body : world.getBodies()) {
    Vector2 center = body.getWorldCenter();

    for (BodyFixture fixture : body.getFixtures()) {
        Convex shape = fixture.getShape();
        // polygons, rectangles, triangles and segments have vertices
        if (shape instanceof Wound wound) {
            for (Vector2 local : wound.getVertices()) {
                Vector2 point = body.getWorldPoint(local);
                drawn.add(point); // e.g. draw a line to the next vertex
            }
        }
    }
}
```
<!-- /snippet -->

### Callbacks and queries

Single-method callbacks such as `BoundsListener`, `BroadphaseFilter` and
`AABBExpansionMethod` are functional interfaces, so lambdas work. Small value types
such as `CategoryFilter` and `DetectFilter` are records.

<!-- snippet: lambdas-and-queries -->
```java
// remove bodies that leave a 100 x 100 area (BoundsListener is a functional interface)
world.setBounds(new AxisAlignedBounds(100.0, 100.0));
world.addBoundsListener(body -> System.out.println("left the world: " + body));

// collision categories are a record: category bits and mask bits
target.getFixture(0).setFilter(new CategoryFilter(0b01, 0b11));

// cast a ray to the right, ignoring sensors and disabled bodies
var ray = new Ray(new Vector2(0.0, 0.0), new Vector2(1.0, 0.0));
var filter = new DetectFilter<Body, BodyFixture>(true, true, null);
List<RaycastResult<Body, BodyFixture>> hits = world.raycast(ray, 10.0, filter);
for (RaycastResult<Body, BodyFixture> hit : hits) {
    System.out.println(hit.getBody() + " at " + hit.getRaycast().getPoint());
}
```
<!-- /snippet -->

The samples above are compiled and run as part of the test suite
(`ReadmeExamplesTest`), so they always match the current API.

## Determinism

Simulations are deterministic, also across platforms: the same inputs give
bit-identical results on Windows, Linux and macOS, on x64 and ARM, and on any
Java 21+ JDK. That makes lockstep multiplayer, replays and server-side
verification possible. The `Determinism check` CI workflow verifies it on every
change.

The guarantee holds when the application:

* advances the world in fixed time steps with `world.step(...)`;
  `world.update(elapsedTime)` depends on the measured frame time
* creates bodies, fixtures and joints and calls the world in the same order,
  with the same values, on every machine
* uses the same dyn4j21 version everywhere; any release may change results
* uses each world from a single thread

Code of your own that feeds the simulation (forces, spawn positions, AI) must be
deterministic too: use `StrictMath` instead of `Math` for `sin`, `cos`, `pow`,
`log` and similar functions, whose `Math` versions differ between CPUs and JDKs,
and do not iterate over `HashMap`s or `HashSet`s whose keys use identity hash
codes. Basic arithmetic and `Math.sqrt` are exact on every platform.

## Coming from dyn4j

dyn4j21 is based on dyn4j 6.0.0. To migrate:

* change the dependency to `com.github.codewalkerdan:dyn4j21` (see [Installation](#installation)) and the imports from
  `org.dyn4j.*` to `com.codewalker.dyn4j21.*` (and `requires org.dyn4j` to
  `requires com.codewalker.dyn4j21`)
* replace the APIs that were deprecated in dyn4j 6.0.0 and are now removed, for
  example `copy(other)` becomes `set(other)`
* apply the small API changes listed in [RELEASE-NOTES.md](RELEASE-NOTES.md), such as
  `SpringMode` replacing the `SPRING_MODE_*` int constants and record accessors like
  `CategoryFilter.category()` replacing `getCategory()`

## Building

```bash
./mvnw clean verify      # compile (all lint and javadoc checks are errors), test, package
```

* Tests: about 2,400 JUnit 6 tests (`src/test/java`)
* Benchmarks: JMH benchmarks for world stepping and collision detection, with
  profiling notes, in [benchmarks/](benchmarks/README.md)
* README samples: after changing `ReadmeExamplesTest`, run
  `python3 scripts/readme_snippets.py` (CI checks that they match)

## License

BSD 3-Clause; see [LICENSE.md](LICENSE.md) and [NOTICE.md](NOTICE.md).
