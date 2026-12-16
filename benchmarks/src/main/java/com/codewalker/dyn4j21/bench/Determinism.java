package com.codewalker.dyn4j21.bench;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;

import com.codewalker.dyn4j21.collision.broadphase.CollisionItemAABBProducer;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemBroadphaseDetectorAdapter;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemBroadphaseFilter;
import com.codewalker.dyn4j21.collision.broadphase.Sap;
import com.codewalker.dyn4j21.collision.broadphase.StaticValueAABBExpansionMethod;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.world.World;

/**
 * Records data for comparing simulation results across platforms.
 * <p>
 * Writes to the output directory:
 * <ul>
 * <li>{@code steps-<scene>.txt}: a hash of every body's state after each step</li>
 * <li>{@code state-<scene>.txt}: every body's exact final state (raw double bits)</li>
 * <li>{@code math.txt}: for each transcendental {@code Math} function the library uses,
 * a hash of its results over fixed inputs, the same for {@code StrictMath}, and how
 * many results differ between the two on this platform</li>
 * <li>{@code platform.txt}: JVM, OS and CPU architecture</li>
 * </ul>
 * The state is read without calling any trig function (cos/sin of the rotation are
 * stored in the transform), so the measurement itself cannot add differences.
 * <p>
 * usage: {@code java -cp benchmarks.jar com.codewalker.dyn4j21.bench.Determinism <out-dir>}
 */
public final class Determinism {
	static final int STEPS = 600;
	static final int SAMPLES = 1_000_000;

	private Determinism() {}

	public static void main(String[] args) throws Exception {
		Path out = Path.of(args.length > 0 ? args[0] : "determinism-out");
		Files.createDirectories(out);

		String platform = System.getProperty("java.vendor") + " " + System.getProperty("java.runtime.version")
			+ " | " + System.getProperty("os.name") + " " + System.getProperty("os.arch")
			+ " | " + String.join(" ", java.lang.management.ManagementFactory.getRuntimeMXBean().getInputArguments());
		Files.writeString(out.resolve("platform.txt"), platform + "\n");
		System.out.println(platform);

		for (String scene : new String[] {"PYRAMID", "MIXED_PILE", "CHAIN", "SAP_DUPLICATES"}) {
			simulate(scene, out);
		}
		probeMath(out);
	}

	private static World<Body> build(String scene) {
		var world = new World<Body>();
		switch (scene) {
			case "PYRAMID" -> WorldStepBenchmark.buildPyramid(world, 20);
			case "MIXED_PILE" -> WorldStepBenchmark.buildMixedPile(world, 400, 42L);
			case "SAP_DUPLICATES" -> {
				// the sweep-and-prune broadphase, plus pairs of bodies created at exactly the
				// same place: their AABBs are identical, which exercises the tie-break order
				world.setBroadphaseDetector(new CollisionItemBroadphaseDetectorAdapter<Body, BodyFixture>(new Sap<>(
					new CollisionItemBroadphaseFilter<>(), new CollisionItemAABBProducer<>(),
					new StaticValueAABBExpansionMethod<>(0.2))));
				WorldStepBenchmark.buildMixedPile(world, 200, 7L);
				for (int i = 0; i < 20; i++) {
					for (int copy = 0; copy < 2; copy++) {
						var body = new Body();
						body.addFixture(Geometry.createSquare(0.5));
						body.translate(-10.0 + i, 25.0);
						body.setMass(MassType.NORMAL);
						world.addBody(body);
					}
				}
			}
			default -> WorldStepBenchmark.buildChain(world, 100);
		}
		return world;
	}

	private static void simulate(String scene, Path out) throws IOException, NoSuchAlgorithmException {
		World<Body> world = build(scene);
		try (var steps = new PrintWriter(Files.newBufferedWriter(out.resolve("steps-" + scene + ".txt")))) {
			for (int i = 1; i <= STEPS; i++) {
				world.step(1);
				steps.println(i + " " + stateHash(world));
			}
		}
		try (var state = new PrintWriter(Files.newBufferedWriter(out.resolve("state-" + scene + ".txt")))) {
			int i = 0;
			for (Body b : world.getBodies()) {
				var t = b.getTransform();
				state.println(i++ + " " + bits(t.getTranslationX()) + " " + bits(t.getTranslationY())
					+ " " + bits(t.getCost()) + " " + bits(t.getSint())
					+ " " + bits(b.getLinearVelocity().x) + " " + bits(b.getLinearVelocity().y)
					+ " " + bits(b.getAngularVelocity()) + " " + b.isAtRest());
			}
		}
		System.out.println(scene + " final " + stateHash(world));
	}

	private static String stateHash(World<Body> world) throws NoSuchAlgorithmException {
		var digest = MessageDigest.getInstance("SHA-256");
		var buffer = ByteBuffer.allocate(7 * Double.BYTES + 1);
		for (Body b : world.getBodies()) {
			var t = b.getTransform();
			buffer.clear();
			buffer.putDouble(t.getTranslationX()).putDouble(t.getTranslationY())
				.putDouble(t.getCost()).putDouble(t.getSint())
				.putDouble(b.getLinearVelocity().x).putDouble(b.getLinearVelocity().y)
				.putDouble(b.getAngularVelocity()).put((byte) (b.isAtRest() ? 1 : 0));
			digest.update(buffer.array());
		}
		return HexFormat.of().formatHex(digest.digest()).substring(0, 16);
	}

	private static String bits(double value) {
		return Long.toHexString(Double.doubleToRawLongBits(value));
	}

	// --- Math vs StrictMath probe ---

	/** SplitMix64, written out so the inputs do not depend on any JDK random generator. */
	private static long seed;

	private static double next(double min, double max) {
		long z = (seed += 0x9E3779B97F4A7C15L);
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		return min + (z >>> 11) * 0x1.0p-53 * (max - min);
	}

	private static void probeMath(Path out) throws IOException, NoSuchAlgorithmException {
		try (var math = new PrintWriter(Files.newBufferedWriter(out.resolve("math.txt")))) {
			unary(math, "sin", Math::sin, StrictMath::sin, -4 * Math.PI, 4 * Math.PI);
			unary(math, "cos", Math::cos, StrictMath::cos, -4 * Math.PI, 4 * Math.PI);
			unary(math, "acos", Math::acos, StrictMath::acos, -1.0, 1.0);
			unary(math, "cbrt", Math::cbrt, StrictMath::cbrt, -1000.0, 1000.0);
			unary(math, "log", Math::log, StrictMath::log, 1.0e-6, 1000.0);
			binary(math, "atan2", Math::atan2, StrictMath::atan2, -10.0, 10.0, -10.0, 10.0);
			binary(math, "hypot", Math::hypot, StrictMath::hypot, -10.0, 10.0, -10.0, 10.0);
			binary(math, "pow", Math::pow, StrictMath::pow, 1.0e-3, 10.0, -3.0, 3.0);
		}
	}

	private static void unary(PrintWriter w, String name, DoubleUnaryOperator m, DoubleUnaryOperator s, double min, double max)
			throws NoSuchAlgorithmException {
		seed = name.hashCode();
		var dm = MessageDigest.getInstance("SHA-256");
		var ds = MessageDigest.getInstance("SHA-256");
		var bm = ByteBuffer.allocate(Double.BYTES);
		var bs = ByteBuffer.allocate(Double.BYTES);
		int differ = 0;
		for (int i = 0; i < SAMPLES; i++) {
			double x = next(min, max);
			double rm = m.applyAsDouble(x), rs = s.applyAsDouble(x);
			if (Double.doubleToRawLongBits(rm) != Double.doubleToRawLongBits(rs)) differ++;
			dm.update(bm.clear().putDouble(rm).array());
			ds.update(bs.clear().putDouble(rs).array());
		}
		report(w, name, dm, ds, differ);
	}

	private static void binary(PrintWriter w, String name, DoubleBinaryOperator m, DoubleBinaryOperator s,
			double min1, double max1, double min2, double max2) throws NoSuchAlgorithmException {
		seed = name.hashCode();
		var dm = MessageDigest.getInstance("SHA-256");
		var ds = MessageDigest.getInstance("SHA-256");
		var bm = ByteBuffer.allocate(Double.BYTES);
		var bs = ByteBuffer.allocate(Double.BYTES);
		int differ = 0;
		for (int i = 0; i < SAMPLES; i++) {
			double a = next(min1, max1), b = next(min2, max2);
			double rm = m.applyAsDouble(a, b), rs = s.applyAsDouble(a, b);
			if (Double.doubleToRawLongBits(rm) != Double.doubleToRawLongBits(rs)) differ++;
			dm.update(bm.clear().putDouble(rm).array());
			ds.update(bs.clear().putDouble(rs).array());
		}
		report(w, name, dm, ds, differ);
	}

	private static void report(PrintWriter w, String name, MessageDigest dm, MessageDigest ds, int differ) {
		String line = String.format("%-6s Math=%s StrictMath=%s differ=%d/%d", name,
			HexFormat.of().formatHex(dm.digest()).substring(0, 16),
			HexFormat.of().formatHex(ds.digest()).substring(0, 16), differ, SAMPLES);
		w.println(line);
		System.out.println(line);
	}
}
