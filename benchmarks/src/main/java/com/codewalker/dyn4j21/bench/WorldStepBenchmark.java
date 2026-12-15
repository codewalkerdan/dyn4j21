package com.codewalker.dyn4j21.bench;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.joint.RevoluteJoint;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.world.World;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * End-to-end world simulation benchmarks.
 * <p>
 * Each invocation builds a fresh, deterministic scene and simulates {@link #STEPS}
 * fixed time steps, so every invocation does the same work regardless of how the
 * scene evolved in previous invocations. Invocations take milliseconds, which is
 * long enough for {@link Level#Invocation} setup to be accurate.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 2)
@Fork(2)
@State(Scope.Thread)
public class WorldStepBenchmark {
	/** Number of 1/60s steps simulated per invocation (2 seconds of simulated time). */
	static final int STEPS = 120;

	/** The scene to simulate. */
	@Param({"PYRAMID", "MIXED_PILE", "CHAIN"})
	public String scene;

	private World<Body> world;

	@Setup(Level.Invocation)
	public void setup() {
		this.world = new World<Body>();
		// keep every body active for the whole run so the workload is stable
		this.world.getSettings().setAtRestDetectionEnabled(false);
		switch (this.scene) {
			case "PYRAMID": buildPyramid(this.world, 20); break;
			case "MIXED_PILE": buildMixedPile(this.world, 400, 42L); break;
			case "CHAIN": buildChain(this.world, 100); break;
			default: throw new IllegalArgumentException(this.scene);
		}
	}

	@Benchmark
	public World<Body> step() {
		this.world.step(STEPS);
		return this.world;
	}

	// scenes

	static Body ground(World<Body> world, double width) {
		Body ground = new Body();
		ground.addFixture(Geometry.createRectangle(width, 1.0));
		ground.translate(0.0, -0.5);
		ground.setMass(MassType.INFINITE);
		world.addBody(ground);
		return ground;
	}

	/** A pyramid of boxes; mostly resting contact, stresses the contact solver. */
	static void buildPyramid(World<Body> world, int base) {
		ground(world, base * 2.0);
		double size = 1.0;
		for (int row = 0; row < base; row++) {
			int count = base - row;
			double startX = -(count - 1) * size * 0.5;
			for (int i = 0; i < count; i++) {
				Body box = new Body();
				box.addFixture(Geometry.createSquare(size));
				box.setMass(MassType.NORMAL);
				box.translate(startX + i * size, size * 0.5 + row * size);
				world.addBody(box);
			}
		}
	}

	/** Many mixed shapes dropped into a container; stresses broadphase and narrowphase. */
	static void buildMixedPile(World<Body> world, int count, long seed) {
		Random random = new Random(seed);
		double width = 30.0;
		ground(world, width);
		for (int side = -1; side <= 1; side += 2) {
			Body wall = new Body();
			wall.addFixture(Geometry.createRectangle(1.0, 40.0));
			wall.translate(side * (width * 0.5 + 0.5), 20.0);
			wall.setMass(MassType.INFINITE);
			world.addBody(wall);
		}
		int perRow = 20;
		for (int i = 0; i < count; i++) {
			Convex shape;
			switch (i % 4) {
				case 0: shape = Geometry.createCircle(0.3 + random.nextDouble() * 0.3); break;
				case 1: shape = Geometry.createRectangle(0.5 + random.nextDouble() * 0.5, 0.5 + random.nextDouble() * 0.5); break;
				case 2: shape = Geometry.createUnitCirclePolygon(3 + random.nextInt(6), 0.3 + random.nextDouble() * 0.3); break;
				default: shape = Geometry.createCapsule(0.8 + random.nextDouble() * 0.4, 0.4); break;
			}
			Body body = new Body();
			body.addFixture(shape);
			body.setMass(MassType.NORMAL);
			body.translate(-width * 0.5 + 1.0 + (i % perRow) * 1.4, 2.0 + (i / perRow) * 1.4);
			body.rotate(random.nextDouble() * Math.PI);
			world.addBody(body);
		}
	}

	/** A long hanging chain of revolute joints; stresses the joint solver. */
	static void buildChain(World<Body> world, int links) {
		Body anchor = ground(world, 2.0);
		Body previous = anchor;
		double linkLength = 0.5;
		for (int i = 0; i < links; i++) {
			Body link = new Body();
			link.addFixture(Geometry.createRectangle(linkLength, 0.1));
			link.setMass(MassType.NORMAL);
			link.translate((i + 0.5) * linkLength, 0.0);
			world.addBody(link);
			world.addJoint(new RevoluteJoint<Body>(previous, link, new Vector2(i * linkLength, 0.0)));
			previous = link;
		}
	}
}
