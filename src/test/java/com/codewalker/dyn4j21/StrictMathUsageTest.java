package com.codewalker.dyn4j21;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Keeps simulations cross-platform deterministic.
 * <p>
 * The transcendental functions in {@link Math} (sin, cos, pow, ...) may return different
 * results on different CPUs, JDK versions and vendors; {@link StrictMath} returns the same
 * bit-exact result everywhere. The basic operations ({@code + - * /}, {@code Math.sqrt},
 * {@code min}, {@code max}, {@code abs}, ...) are exact on every platform and may use
 * {@link Math}.
 */
class StrictMathUsageTest {
	private static final Pattern NON_STRICT = Pattern.compile(
		"(?<![A-Za-z0-9_.])Math\\.(sin|cos|tan|asin|acos|atan|atan2|exp|expm1|log|log10|log1p|pow|hypot|cbrt|sinh|cosh|tanh)\\(");

	@Test
	void libraryUsesStrictMathForTranscendentalFunctions() throws IOException {
		List<String> violations = new ArrayList<>();
		try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
			for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".java"))::iterator) {
				List<String> lines = Files.readAllLines(file);
				for (int i = 0; i < lines.size(); i++) {
					if (NON_STRICT.matcher(lines.get(i)).find()) {
						violations.add(file + ":" + (i + 1) + ": " + lines.get(i).strip());
					}
				}
			}
		}
		Assertions.assertTrue(violations.isEmpty(),
			"use StrictMath instead of Math for these calls (cross-platform determinism):\n"
			+ String.join("\n", violations));
	}
}
