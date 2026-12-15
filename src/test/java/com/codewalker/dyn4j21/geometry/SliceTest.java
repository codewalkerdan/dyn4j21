/*
 * Copyright (c) 2010-2024 William Bittle  http://www.dyn4j.org/
 * All rights reserved.
 * 
 * Redistribution and use in source and binary forms, with or without modification, are permitted 
 * provided that the following conditions are met:
 * 
 *   * Redistributions of source code must retain the above copyright notice, this list of conditions 
 *     and the following disclaimer.
 *   * Redistributions in binary form must reproduce the above copyright notice, this list of conditions 
 *     and the following disclaimer in the documentation and/or other materials provided with the 
 *     distribution.
 *   * Neither the name of the copyright holder nor the names of its contributors may be used to endorse or 
 *     promote products derived from this software without specific prior written permission.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR 
 * IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND 
 * FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR 
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL 
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, 
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER 
 * IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT 
 * OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.codewalker.dyn4j21.geometry;

import org.junit.jupiter.api.Assertions;

import com.codewalker.dyn4j21.Epsilon;
import org.junit.jupiter.api.Test;

/**
 * Test case for the {@link Slice} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 3.1.5
 */
public class SliceTest {
	/** Identity Transform instance */
	private static final Transform IDENTITY = new Transform();
	
	/**
	 * Tests a zero radius.
	 */
	@Test
	public void createZeroRadius() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Slice(0.0, Math.toRadians(50)));
	}
	
	/**
	 * Tests a negative radius.
	 */
	@Test
	public void createNegativeRadius() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Slice(-1.0, Math.toRadians(50)));
	}
	
	/**
	 * Tests a zero theta.
	 */
	@Test
	public void createZeroTheta() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Slice(1.0, 0));
	}
	
	/**
	 * Tests a negative theta.
	 */
	@Test
	public void createNegativeTheta() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Slice(1.0, -Math.toRadians(50)));
	}
	
	/**
	 * Tests the constructor.
	 */
	@Test
	public void createSuccess() {
		Slice slice = new Slice(1.0, Math.toRadians(50));
		
		// the circle center should be the origin
		Assertions.assertEquals(0.000, slice.getCircleCenter().x, 1.0e-3);
		Assertions.assertEquals(0.000, slice.getCircleCenter().y, 1.0e-3);
		Assertions.assertNotNull(slice.toString());
	}
	
	/**
	 * Tests the contains method.
	 */
	@Test
	public void contains() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		Transform t = new Transform();
		Vector2 p = new Vector2(0.5, -0.3);
		
		// shouldn't be inside
		Assertions.assertTrue(!e.contains(p, t));
		Assertions.assertTrue(!e.contains(p, t, false));
		
		// move it a bit
		t.translate(-0.25, 0.0);
		
		// should be inside
		Assertions.assertTrue(e.contains(p, t));
		Assertions.assertTrue(e.contains(p, t, false));
		
		p.set(0.75, 0.0);
		// should be on the edge
		Assertions.assertTrue(e.contains(p, t));
		Assertions.assertFalse(e.contains(p, t, false));
	}
	
	/**
	 * Tests the project method.
	 */
	@Test
	public void project() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		Transform t = new Transform();
		Vector2 x = new Vector2(1.0, 0.0);
		Vector2 y = new Vector2(0.0, 1.0);
		
		// try some translation
		t.translate(1.0, 0.5);
		
		Interval i = e.project(x, t);
		Assertions.assertEquals( 1.000, i.min, 1.0e-3);
		Assertions.assertEquals( 2.000, i.max, 1.0e-3);
		
		// try some rotation
		t.rotate(Math.toRadians(30), t.getTransformed(e.getCenter()));
		
		i = e.project(y, t);
		Assertions.assertEquals(0.177, i.min, 1.0e-3);
		Assertions.assertEquals(0.996, i.max, 1.0e-3);
		
		// try some local rotation
		e.translate(1.0, 0.5);
		e.rotateAboutCenter(Math.toRadians(30));
		
		i = e.project(y, IDENTITY);
		Assertions.assertEquals(0.177, i.min, 1.0e-3);
		Assertions.assertEquals(0.996, i.max, 1.0e-3);
		
		t.identity();
		t.translate(0.0, 1.0);
		i = e.project(y, t);
		Assertions.assertEquals(1.177, i.min, 1.0e-3);
		Assertions.assertEquals(1.996, i.max, 1.0e-3);
	}
	
	/**
	 * Tests the farthest methods.
	 */
	@Test
	public void getFarthest() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		Transform t = new Transform();
		Vector2 x = new Vector2(1.0, 0.0);
		Vector2 y = new Vector2(0.0, 1.0);
		
		// try some translation
		t.translate(1.0, 0.5);
		
		Vector2 p = e.getFarthestPoint(x, t);
		Assertions.assertEquals( 2.000, p.x, 1.0e-3);
		Assertions.assertEquals( 0.500, p.y, 1.0e-3);
		
		// try some rotation
		t.rotate(Math.toRadians(30), 1.0, 0.5);
		
		p = e.getFarthestPoint(y, t);
		Assertions.assertEquals( 1.573, p.x, 1.0e-3);
		Assertions.assertEquals( 1.319, p.y, 1.0e-3);
		
		// try some local rotation
		e.translate(1.0, 0.5);
		e.rotate(Math.toRadians(30), 1.0, 0.5);
		
		p = e.getFarthestPoint(y, IDENTITY);
		Assertions.assertEquals( 1.573, p.x, 1.0e-3);
		Assertions.assertEquals( 1.319, p.y, 1.0e-3);
		
		t.identity();
		t.translate(0.0, 1.0);
		p = e.getFarthestPoint(y, t);
		Assertions.assertEquals( 1.573, p.x, 1.0e-3);
		Assertions.assertEquals( 2.319, p.y, 1.0e-3);
	}
	
	/**
	 * Tests the getAxes method.
	 */
	@Test
	public void getAxes() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		// should be two axes + number of foci
		Vector2[] foci = new Vector2[] {
			new Vector2(2.0, -0.5),
			new Vector2(1.0, 3.0)
		};
		Vector2[] axes = e.getAxes(foci, IDENTITY);
		Assertions.assertEquals(4, axes.length);
		
		// make sure we get back the right axes
		axes = e.getAxes(null, IDENTITY);
		Assertions.assertEquals(-0.422, axes[0].x, 1.0e-3);
		Assertions.assertEquals( 0.906, axes[0].y, 1.0e-3);
		Assertions.assertEquals(-0.422, axes[1].x, 1.0e-3);
		Assertions.assertEquals(-0.906, axes[1].y, 1.0e-3);
	}
	
	/**
	 * Tests the getFoci method.
	 */
	@Test
	public void getFoci() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		Vector2[] foci = e.getFoci(IDENTITY);
		// should be two foci
		Assertions.assertEquals(1, foci.length);
		// make sure the foci are correct
		Assertions.assertEquals( 0.000, foci[0].x, 1.0e-3);
		Assertions.assertEquals( 0.000, foci[0].y, 1.0e-3);
	}
	
	/**
	 * Tests the rotate methods.
	 */
	@Test
	public void rotate() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		// note: the center is not at the origin
		
		// rotate about center
		e.translate(1.0, 1.0);
		e.rotateAboutCenter(Math.toRadians(30));
		Assertions.assertEquals(1.645, e.center.x, 1.0e-3);
		Assertions.assertEquals(1.000, e.center.y, 1.0e-3);
		
		// rotate about the origin
		e.rotate(Math.toRadians(90));
		Assertions.assertEquals(-1.000, e.center.x, 1.0e-3);
		Assertions.assertEquals( 1.645, e.center.y, 1.0e-3);
		e.translate(e.getCenter().getNegative());
		
		// should move the center
		e.rotate(Math.toRadians(90), 1.0, -1.0);
		Assertions.assertEquals( 0.000, e.center.x, 1.0e-3);
		Assertions.assertEquals(-2.000, e.center.y, 1.0e-3);
	}
	
	/**
	 * Tests the translate methods.
	 */
	@Test
	public void translate() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		
		e.translate(1.0, -0.5);
		
		Assertions.assertEquals( 1.645, e.center.x, 1.0e-3);
		Assertions.assertEquals(-0.500, e.center.y, 1.0e-3);
	}
	
	/**
	 * Tests the generated AABB.
	 */
	@Test
	public void createAABB() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		
		// using an identity transform
		AABB aabb = e.createAABB(IDENTITY);
		Assertions.assertEquals( 0.000, aabb.getMinX(), 1.0e-3);
		Assertions.assertEquals(-0.422, aabb.getMinY(), 1.0e-3);
		Assertions.assertEquals( 1.000, aabb.getMaxX(), 1.0e-3);
		Assertions.assertEquals( 0.422, aabb.getMaxY(), 1.0e-3);
		
		// try using the default method
		AABB aabb2 = e.createAABB();
		Assertions.assertEquals(aabb.getMinX(), aabb2.getMinX());
		Assertions.assertEquals(aabb.getMinY(), aabb2.getMinY());
		Assertions.assertEquals(aabb.getMaxX(), aabb2.getMaxX());
		Assertions.assertEquals(aabb.getMaxY(), aabb2.getMaxY());
		
		// test using a rotation and translation matrix
		Transform tx = new Transform();
		tx.rotate(Math.toRadians(30.0));
		tx.translate(1.0, 2.0);
		
		aabb = e.createAABB(tx);
		Assertions.assertEquals( 1.000, aabb.getMinX(), 1.0e-3);
		Assertions.assertEquals( 2.000, aabb.getMinY(), 1.0e-3);
		Assertions.assertEquals( 1.996, aabb.getMaxX(), 1.0e-3);
		Assertions.assertEquals( 2.819, aabb.getMaxY(), 1.0e-3);
	}
	
	/**
	 * Verifies the output of the getRadius and getSliceRadius methods.
	 */
	@Test
	public void sliceRadius() {
		Slice e = new Slice(1.0, Math.toRadians(50));
		Assertions.assertEquals(1.000, e.getSliceRadius(), 1.0e-3);
		Assertions.assertFalse(Math.abs(1.0 - e.getRadius()) < Epsilon.E);
		Assertions.assertFalse(Math.abs(e.getSliceRadius() - e.getRadius()) < Epsilon.E);
	}
	
	/**
	 * Tests the createMass method.
	 */
	@Test
	public void createMass() {
		Slice s = new Slice(0.5, Math.toRadians(30));
		Mass mass = s.createMass(1.0);
		Assertions.assertEquals(0.065, mass.getMass(), 1.0e-3);
		Assertions.assertEquals(0.001, mass.getInertia(), 1.0e-3);
		Assertions.assertEquals(15.278, mass.getInverseMass(), 1.0e-3);
		Assertions.assertEquals(931.395, mass.getInverseInertia(), 1.0e-3);
		Assertions.assertEquals(0.329, mass.getCenter().x, 1.0e-3);
		Assertions.assertEquals(0.0, mass.getCenter().y, 1.0e-3);
		Assertions.assertEquals(MassType.NORMAL, mass.getType());
		
		mass = s.createMass(2.0);
		Assertions.assertEquals(0.130, mass.getMass(), 1.0e-3);
		Assertions.assertEquals(0.002, mass.getInertia(), 1.0e-3);
		Assertions.assertEquals(7.639, mass.getInverseMass(), 1.0e-3);
		Assertions.assertEquals(465.697, mass.getInverseInertia(), 1.0e-3);
		Assertions.assertEquals(0.329, mass.getCenter().x, 1.0e-3);
		Assertions.assertEquals(0.0, mass.getCenter().y, 1.0e-3);
		Assertions.assertEquals(MassType.NORMAL, mass.getType());
		
		mass = s.createMass(0);
		Assertions.assertEquals(0.000, mass.getMass(), 1e-3);
		Assertions.assertEquals(0.000, mass.getInertia(), 1e-3);
		Assertions.assertEquals(0.000, mass.getInverseMass(), 1e-3);
		Assertions.assertEquals(0.000, mass.getInverseInertia(), 1e-3);
		Assertions.assertEquals(0.329, mass.getCenter().x, 1e-3);
		Assertions.assertEquals(0.000, mass.getCenter().y, 1e-3);
		Assertions.assertEquals(MassType.INFINITE, mass.getType());
	}
	
	/**
	 * Tests the createMass method.
	 */
	@Test
	public void getArea() {
		Slice s = new Slice(0.5, Math.toRadians(30));
		Assertions.assertEquals(0.065, s.getArea(), 1.0e-3);
	}
	
	/**
	 * Tests the getRadius(Vector2) method.
	 */
	@Test
	public void getRadiusAtPoint() {
		// NOTE: the center is NOT the circle center, it's the center of mass of the section
		Slice s = new Slice(0.5, Math.toRadians(30));
		Assertions.assertEquals(0.329, s.getRadius(s.getCenter()), 1e-3);
		
		// if we rotate it about the circle center then it should be the circle radius
		Assertions.assertEquals(0.5, s.getRadius(new Vector2(0.0, 0.0)), 1e-3);
	}

	/**
	 * Tests the getRadius(Vector2) method.
	 */
	@Test
	public void getRotation() {
		Slice s = new Slice(0.5, Math.toRadians(30));
		Assertions.assertNotNull(s.getRotation());
		Assertions.assertEquals(1.0, s.getRotation().cost, 1e-3);
		Assertions.assertEquals(0.0, s.getRotation().sint, 1e-3);
		Assertions.assertEquals(0.0, s.getRotationAngle(), 1e-3);
		
		// rotate the shape
		s.rotate(Math.toRadians(30));
		Assertions.assertNotNull(s.getRotation());
		Assertions.assertEquals(0.866, s.getRotation().cost, 1e-3);
		Assertions.assertEquals(0.499, s.getRotation().sint, 1e-3);
		Assertions.assertEquals(Math.toRadians(30), s.getRotationAngle(), 1e-3);
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Slice slice = new Slice(1.0, Math.toRadians(45));
		slice.setUserData(new Object());
		Slice copy = slice.copy();
		
		Assertions.assertNotSame(slice, copy);
		Assertions.assertNotSame(slice.rotation, copy.rotation);
		Assertions.assertNotSame(slice.center, copy.center);
		Assertions.assertNotSame(slice.normals, copy.normals);
		Assertions.assertNotSame(slice.vertices, copy.vertices);
		Assertions.assertEquals(slice.alpha, copy.alpha);
		Assertions.assertEquals(slice.radius, copy.radius);
		Assertions.assertEquals(slice.cosAlpha, copy.cosAlpha);
		Assertions.assertEquals(slice.sliceRadius, copy.sliceRadius);
		Assertions.assertNull(copy.userData);
		
		Assertions.assertEquals(slice.center.x, copy.center.x);
		Assertions.assertEquals(slice.center.y, copy.center.y);
		Assertions.assertEquals(slice.rotation.cost, copy.rotation.cost);
		Assertions.assertEquals(slice.rotation.sint, copy.rotation.sint);
		
		Assertions.assertEquals(slice.normals.length, copy.normals.length);
		for (int i = 0; i < slice.normals.length; i++) {
			Assertions.assertEquals(slice.normals[i].x, copy.normals[i].x);
			Assertions.assertEquals(slice.normals[i].y, copy.normals[i].y);
		}
		
		Assertions.assertEquals(slice.vertices.length, copy.vertices.length);
		for (int i = 0; i < slice.vertices.length; i++) {
			Assertions.assertEquals(slice.vertices[i].x, copy.vertices[i].x);
			Assertions.assertEquals(slice.vertices[i].y, copy.vertices[i].y);
		}
	}
}
