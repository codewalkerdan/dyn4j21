package com.codewalker.dyn4j21.bench;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import com.codewalker.dyn4j21.collision.narrowphase.Gjk;
import com.codewalker.dyn4j21.collision.narrowphase.Penetration;
import com.codewalker.dyn4j21.collision.narrowphase.Separation;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.geometry.hull.HullGenerator;
import com.codewalker.dyn4j21.geometry.hull.MonotoneChain;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Micro benchmarks of hot geometry/narrowphase routines.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
@State(Scope.Thread)
public class GeometryBenchmark {
	private final Gjk gjk = new Gjk();
	private final Penetration penetration = new Penetration();
	private final Separation separation = new Separation();

	private Convex polygon1;
	private Convex polygon2;
	private Transform overlapping1;
	private Transform overlapping2;
	private Transform separated2;

	private final HullGenerator hullGenerator = new MonotoneChain();
	private Vector2[] points;

	@Setup
	public void setup() {
		this.polygon1 = Geometry.createUnitCirclePolygon(8, 1.0);
		this.polygon2 = Geometry.createUnitCirclePolygon(6, 1.0);

		this.overlapping1 = new Transform();
		this.overlapping2 = new Transform();
		this.overlapping2.translate(1.2, 0.3);
		this.overlapping2.rotate(0.4);

		this.separated2 = new Transform();
		this.separated2.translate(3.0, 0.5);
		this.separated2.rotate(0.4);

		Random random = new Random(7L);
		this.points = new Vector2[1000];
		for (int i = 0; i < this.points.length; i++) {
			this.points[i] = new Vector2(random.nextGaussian() * 10.0, random.nextGaussian() * 10.0);
		}
	}

	/** GJK detection + EPA penetration for two overlapping polygons. */
	@Benchmark
	public Penetration gjkEpaPenetration() {
		this.gjk.detect(this.polygon1, this.overlapping1, this.polygon2, this.overlapping2, this.penetration);
		return this.penetration;
	}

	/** GJK boolean detection for two separated polygons. */
	@Benchmark
	public boolean gjkDetectSeparated() {
		return this.gjk.detect(this.polygon1, this.overlapping1, this.polygon2, this.separated2);
	}

	/** GJK distance for two separated polygons. */
	@Benchmark
	public Separation gjkDistance() {
		this.gjk.distance(this.polygon1, this.overlapping1, this.polygon2, this.separated2, this.separation);
		return this.separation;
	}

	/**
	 * Convex hull of 1000 random points.
	 * <p>
	 * The generators sort their input in place, so each call works on a fresh copy;
	 * otherwise every call after the first would see presorted input. The copy
	 * (1000 references) is a small, constant part of the measured time.
	 */
	@Benchmark
	public Vector2[] convexHull1000() {
		return this.hullGenerator.generate(this.points.clone());
	}
}
