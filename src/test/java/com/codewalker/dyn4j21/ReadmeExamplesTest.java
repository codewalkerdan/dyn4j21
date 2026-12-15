package com.codewalker.dyn4j21;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.codewalker.dyn4j21.collision.AxisAlignedBounds;
import com.codewalker.dyn4j21.collision.CategoryFilter;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.dynamics.joint.PinJoint;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Ray;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.geometry.Wound;
import com.codewalker.dyn4j21.world.DetectFilter;
import com.codewalker.dyn4j21.world.World;
import com.codewalker.dyn4j21.world.result.RaycastResult;

/**
 * Compiles and runs the code samples shown in README.md.
 * <p>
 * Each test contains a README snippet verbatim (between the BEGIN/END markers),
 * followed by assertions. If you change a snippet here, update README.md too.
 */
class ReadmeExamplesTest {
	@Test
	void gettingStarted() {
		// BEGIN README: getting-started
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
		// END README: getting-started

		// the spring keeps the ball near the pin instead of letting it fall to the floor
		Assertions.assertTrue(ball.getWorldCenter().y > 4.0, "ball fell: " + ball.getWorldCenter());
		Assertions.assertTrue(ball.getWorldCenter().y < 6.0, "ball rose: " + ball.getWorldCenter());
	}

	@Test
	void readingOutput() {
		var world = new World<Body>();
		var box = new Body();
		box.addFixture(Geometry.createSquare(1.0));
		box.setMass(MassType.NORMAL);
		world.addBody(box);
		world.step(10);
		List<Vector2> drawn = new ArrayList<>();

		// BEGIN README: reading-output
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
		// END README: reading-output

		Assertions.assertEquals(4, drawn.size());
		// gravity pulled the box down from the origin
		Assertions.assertTrue(box.getWorldCenter().y < 0.0);
	}

	@Test
	void lambdasAndQueries() {
		var world = new World<Body>();
		var ball = new Body();
		ball.addFixture(Geometry.createCircle(0.5));
		ball.setMass(MassType.NORMAL);
		world.addBody(ball);
		var target = new Body();
		target.addFixture(Geometry.createSquare(1.0));
		target.translate(5.0, 0.0);
		target.setMass(MassType.INFINITE);
		world.addBody(target);

		// BEGIN README: lambdas-and-queries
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
		// END README: lambdas-and-queries

		// the ray starts inside the ball and also hits the target
		Assertions.assertTrue(hits.stream().anyMatch(h -> h.getBody() == target));
	}
}
