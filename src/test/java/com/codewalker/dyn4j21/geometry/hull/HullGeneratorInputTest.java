package com.codewalker.dyn4j21.geometry.hull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.codewalker.dyn4j21.geometry.Vector2;

/**
 * Verifies that every {@link HullGenerator} leaves its input untouched.
 */
class HullGeneratorInputTest {
	static Stream<HullGenerator> generators() {
		return Stream.of(new GiftWrap(), new GrahamScan(), new MonotoneChain(), new DivideAndConquer());
	}

	private static Vector2[] cloud(int size) {
		var random = new Random(42L);
		Vector2[] points = new Vector2[size];
		for (int i = 0; i < size; i++) {
			points[i] = new Vector2(random.nextDouble() * 2.0 - 1.0, random.nextDouble() * 2.0 - 1.0);
		}
		return points;
	}

	/**
	 * The array version must not reorder or replace the caller's points.
	 * @param generator the generator under test
	 */
	@ParameterizedTest
	@MethodSource("generators")
	void arrayInputNotModified(HullGenerator generator) {
		Vector2[] points = cloud(50);
		Vector2[] original = points.clone();

		generator.generate(points);

		Assertions.assertArrayEquals(original, points);
		for (int i = 0; i < points.length; i++) {
			Assertions.assertSame(original[i], points[i]);
		}
	}

	/**
	 * The list version must not reorder or replace the caller's points.
	 * @param generator the generator under test
	 */
	@ParameterizedTest
	@MethodSource("generators")
	void listInputNotModified(HullGenerator generator) {
		List<Vector2> points = new ArrayList<>(List.of(cloud(50)));
		List<Vector2> original = List.copyOf(points);

		generator.generate(points);

		Assertions.assertEquals(original, points);
	}

	/**
	 * Small inputs are returned as a copy, not as the caller's array.
	 * @param generator the generator under test
	 */
	@ParameterizedTest
	@MethodSource("generators")
	void smallInputReturnsCopy(HullGenerator generator) {
		Vector2[] points = cloud(2);

		Vector2[] hull = generator.generate(points);

		Assertions.assertNotSame(points, hull);
		Assertions.assertArrayEquals(points, hull);
	}
}
