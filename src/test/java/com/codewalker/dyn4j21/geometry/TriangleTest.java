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

import org.junit.jupiter.api.Test;

/**
 * Test case for the {@link Triangle} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.0
 */
public class TriangleTest {
	/**
	 * Tests the failed creation of a triangle with one point being null.
	 * @since 3.1.0
	 */
	@Test
	public void createNullPoint1() {
		Assertions.assertThrows(NullPointerException.class, () -> new Triangle(
			null,
			new Vector2(-0.5, -0.5),
			new Vector2( 0.5, -0.5)
		));
	}
	
	/**
	 * Tests the failed creation of a triangle with one point being null.
	 * @since 3.1.0
	 */
	@Test
	public void createNullPoint2() {
		Assertions.assertThrows(NullPointerException.class, () -> new Triangle(
			new Vector2(-0.5, -0.5),
			null,
			new Vector2( 0.5, -0.5)
		));
	}

	/**
	 * Tests the failed creation of a triangle with one point being null.
	 * @since 3.1.0
	 */
	@Test
	public void createNullPoint3() {
		Assertions.assertThrows(NullPointerException.class, () -> new Triangle(
			new Vector2(-0.5, -0.5),
			new Vector2( 0.5, -0.5),
			null
		));
	}
	
	/**
	 * Tests the toString method.
	 */
	@Test
	public void tostring() {
		Triangle t = new Triangle(
			new Vector2( 0.0,  0.5),
			new Vector2(-0.5, -0.5),
			new Vector2( 0.5, -0.5)
		);

		String s = t.toString();
		
		Assertions.assertNotNull(s);
		Assertions.assertTrue(s.length() > 0);
	}
	
	/**
	 * Tests the contains method.
	 */
	@Test
	public void contains() {
		Triangle t = new Triangle(
			new Vector2( 0.0,  0.5),
			new Vector2(-0.5, -0.5),
			new Vector2( 0.5, -0.5)
		);
		Transform tx = new Transform();
		
		// outside
		Vector2 p = new Vector2(1.0, 1.0);
		Assertions.assertFalse(t.contains(p, tx));
		
		// inside
		p.set(0.2, 0.0);
		Assertions.assertTrue(t.contains(p, tx));
		
		// on edge
		p.set(0.3, -0.5);
		Assertions.assertTrue(t.contains(p, tx));
		
		// move the triangle a bit
		tx.rotate(Math.toRadians(90));
		tx.translate(0.0, 1.0);
		
		// still outside
		p.set(1.0, 1.0);
		Assertions.assertFalse(t.contains(p, tx));
		
		// inside
		p.set(0.4, 1.0);
		Assertions.assertTrue(t.contains(p, tx));
		
		// on edge
		p.set(0.0, 0.76);
		// 0.76 should be 0.75 but it fails because of floating point problems
		Assertions.assertTrue(t.contains(p, tx));
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Triangle tri = new Triangle(
				new Vector2( 0.0,  0.5),
				new Vector2(-0.5, -0.5),
				new Vector2( 0.5, -0.5)
			);
		tri.setUserData(new Object());
		Triangle copy = tri.copy();
		
		Assertions.assertNotSame(tri, copy);
		Assertions.assertNotSame(tri.center, copy.center);
		Assertions.assertNotSame(tri.normals, copy.normals);
		Assertions.assertNotSame(tri.vertices, copy.vertices);
		Assertions.assertEquals(tri.radius, copy.radius);
		Assertions.assertNull(copy.userData);
		
		Assertions.assertEquals(tri.center.x, copy.center.x);
		Assertions.assertEquals(tri.center.y, copy.center.y);
		
		Assertions.assertEquals(tri.normals.length, copy.normals.length);
		for (int i = 0; i < tri.normals.length; i++) {
			Assertions.assertEquals(tri.normals[i].x, copy.normals[i].x);
			Assertions.assertEquals(tri.normals[i].y, copy.normals[i].y);
		}
		
		Assertions.assertEquals(tri.vertices.length, copy.vertices.length);
		for (int i = 0; i < tri.vertices.length; i++) {
			Assertions.assertEquals(tri.vertices[i].x, copy.vertices[i].x);
			Assertions.assertEquals(tri.vertices[i].y, copy.vertices[i].y);
		}
	}
}
