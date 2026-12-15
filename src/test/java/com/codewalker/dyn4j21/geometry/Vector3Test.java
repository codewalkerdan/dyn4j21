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
 * Test case for the {@link Vector3} class.
 * @author William Bittle
 * @version 5.0.2
 * @since 1.0.0
 */
public class Vector3Test {
	/**
	 * Tests the create methods.
	 */
	@Test
	public void create() {
		Vector3 v1 = new Vector3();
		// should default to zero
		Assertions.assertEquals(0.0, v1.x);
		Assertions.assertEquals(0.0, v1.y);
		Assertions.assertEquals(0.0, v1.z);
		Assertions.assertNotNull(v1.toString());
		
		Vector3 v2 = new Vector3(1.0, 2.0, 3.0);
		Assertions.assertEquals(1.0, v2.x);
		Assertions.assertEquals(2.0, v2.y);
		Assertions.assertEquals(3.0, v2.z);
		
		Vector3 v3 = new Vector3(v2);
		Assertions.assertFalse(v3 == v2);
		Assertions.assertEquals(1.0, v3.x);
		Assertions.assertEquals(2.0, v3.y);
		Assertions.assertEquals(3.0, v3.z);
		
		Vector3 v4 = new Vector3(0.0, 1.0, 1.0, 2.0, 3.0, 1.0);
		Assertions.assertEquals(2.0, v4.x);
		Assertions.assertEquals(2.0, v4.y);
		Assertions.assertEquals(0.0, v4.z);
		
		Vector3 v5 = new Vector3(v2, v1);
		Assertions.assertEquals(-1.0, v5.x);
		Assertions.assertEquals(-2.0, v5.y);
		Assertions.assertEquals(-3.0, v5.z);
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Vector3 v = new Vector3(1.0, 3.0, 2.0);
		Vector3 vc = v.copy();
		
		Assertions.assertFalse(v == vc);
		Assertions.assertEquals(v.x, vc.x);
		Assertions.assertEquals(v.y, vc.y);
		Assertions.assertEquals(v.z, vc.z);
	}
	
	/**
	 * Tests the distance methods.
	 */
	@Test
	public void distance() {
		Vector3 v = new Vector3();
		
		Assertions.assertEquals(4.000, v.distanceSquared(2.0, 0.0, 0.0), 1.0e-3);
		Assertions.assertEquals(9.000, v.distanceSquared(2.0, -1.0, 2.0), 1.0e-3);
		Assertions.assertEquals(2.000, v.distance(2.0, 0.0, 0.0), 1.0e-3);
		Assertions.assertEquals(3.000, v.distance(2.0, -1.0, 2.0), 1.0e-3);
		
		Assertions.assertEquals(4.000, v.distanceSquared(new Vector3(2.0, 0.0, 0.0)), 1.0e-3);
		Assertions.assertEquals(9.000, v.distanceSquared(new Vector3(2.0, -1.0, 2.0)), 1.0e-3);
		Assertions.assertEquals(2.000, v.distance(new Vector3(2.0, 0.0, 0.0)), 1.0e-3);
		Assertions.assertEquals(3.000, v.distance(new Vector3(2.0, -1.0, 2.0)), 1.0e-3);
	}
	
	/**
	 * Tests the triple product method.
	 */
	@Test
	public void tripleProduct() {
		Vector3 v1 = new Vector3(1.0, 1.0, 0.0);
		Vector3 v2 = new Vector3(0.0, -1.0, 1.0);
		
		Vector3 r = Vector3.tripleProduct(v1, v2, v2);
		
		Assertions.assertEquals(-2.000, r.x, 1.0e-3);
		Assertions.assertEquals(-1.000, r.y, 1.0e-3);
		Assertions.assertEquals(-1.000, r.z, 1.0e-3);
	}
	
	/**
	 * Tests the equals method.
	 */
	@Test
	public void equals() {
		Vector3 v = new Vector3(1.0, 2.0, -1.0);
		
		Assertions.assertTrue(v.equals(v));
		Assertions.assertEquals(v.hashCode(), v.hashCode());
		Assertions.assertTrue(v.equals(v.copy()));
		Assertions.assertEquals(v.hashCode(), v.copy().hashCode());
		Assertions.assertTrue(v.equals(new Vector3(1.0, 2.0, -1.0)));
		Assertions.assertEquals(v.hashCode(), new Vector3(1.0, 2.0, -1.0).hashCode());
		Assertions.assertTrue(v.equals(1.0, 2.0, -1.0));
		
		Assertions.assertFalse(v.equals(v.copy().set(2.0, 1.0, -1.0)));
		Assertions.assertFalse(v.hashCode() == new Vector3(2.0, 1.0, -1.0).hashCode());
		Assertions.assertFalse(v.equals(2.0, 2.0, 3.0));
		Assertions.assertFalse(v.hashCode() == new Vector3(2.0, 2.0, 3.0).hashCode());
		
		Assertions.assertFalse(v.equals(null));
		Assertions.assertFalse(v.equals((Object)null));
		Assertions.assertFalse(v.equals(new Object()));
		Assertions.assertFalse(v.equals((Object)new Vector3(1, 1, 1)));
		Assertions.assertTrue(v.equals((Object)new Vector3(1, 2, -1)));
	}
	
	/**
	 * Tests the set methods.
	 */
	@Test
	public void set() {
		Vector3 v = new Vector3();
		
		Vector3 v2 = new Vector3(1.0, -3.0, 2.0);
		v.set(v2);
		
		Assertions.assertFalse(v == v2);
		Assertions.assertEquals(1.0, v.x);
		Assertions.assertEquals(-3.0, v.y);
		Assertions.assertEquals(2.0, v.z);
		
		v.set(-1.0, 0.0, 0.0);
		Assertions.assertEquals(-1.0, v.x);
		Assertions.assertEquals( 0.0, v.y);
		Assertions.assertEquals( 0.0, v.z);
		
		v.setMagnitude(3.0);
		Assertions.assertEquals(-3.0, v.x, 1.0e-3);
		Assertions.assertEquals( 0.0, v.y);
		Assertions.assertEquals( 0.0, v.z);
		
		v.setMagnitude(0.0);
		Assertions.assertEquals( 0.0, v.x, 1.0e-3);
		Assertions.assertEquals( 0.0, v.y);
		Assertions.assertEquals( 0.0, v.z);
	}
	
	/**
	 * Tests the get methods.
	 */
	@Test
	public void get() {
		Vector3 v = new Vector3(2.0, 1.0, -2.0);
		
		Vector3 x = v.getXComponent();
		Vector3 y = v.getYComponent();
		Vector3 z = v.getZComponent();
		
		Assertions.assertEquals(2.0, x.x);
		Assertions.assertEquals(0.0, x.y);
		Assertions.assertEquals(0.0, x.z);
		
		Assertions.assertEquals(0.0, y.x);
		Assertions.assertEquals(1.0, y.y);
		Assertions.assertEquals(0.0, y.z);
		
		Assertions.assertEquals( 0.0, z.x);
		Assertions.assertEquals( 0.0, z.y);
		Assertions.assertEquals(-2.0, z.z);
		
		Assertions.assertEquals(3.000, v.getMagnitude(), 1.0e-3);
		Assertions.assertEquals(9.000, v.getMagnitudeSquared(), 1.0e-3);
		
		Vector3 v2 = v.getNegative();
		Assertions.assertEquals(-2.0, v2.x);
		Assertions.assertEquals(-1.0, v2.y);
		Assertions.assertEquals( 2.0, v2.z);
		
		v2 = v.getNormalized();
		Assertions.assertEquals( 0.666, v2.x, 1.0e-3);
		Assertions.assertEquals( 0.333, v2.y, 1.0e-3);
		Assertions.assertEquals(-0.666, v2.z, 1.0e-3);
		
		v.set(0.0,0.0,0.0);
		v2 = v.getNormalized();
		Assertions.assertEquals( 0.0, v2.x, 1.0e-3);
		Assertions.assertEquals( 0.0, v2.y, 1.0e-3);
		Assertions.assertEquals( 0.0, v2.z, 1.0e-3);
	}
	
	/**
	 * Tests the add and sum methods.
	 */
	@Test
	public void add() {
		Vector3 v1 = new Vector3(1.0, 2.0, 3.0);
		Vector3 v2 = new Vector3(-2.0, 1.0, -1.0);
		
		Vector3 v3 = v1.sum(v2);
		Assertions.assertEquals(-1.0, v3.x);
		Assertions.assertEquals( 3.0, v3.y);
		Assertions.assertEquals( 2.0, v3.z);
		
		v3 = v1.sum(3.0, -7.5, 2.0);
		Assertions.assertEquals( 4.0, v3.x);
		Assertions.assertEquals(-5.5, v3.y);
		Assertions.assertEquals( 5.0, v3.z);
		
		v1.add(v2);
		Assertions.assertEquals(-1.0, v1.x);
		Assertions.assertEquals( 3.0, v1.y);
		Assertions.assertEquals( 2.0, v1.z);
		
		v1.add(-2.0, 1.0, 0.0);
		Assertions.assertEquals(-3.0, v1.x);
		Assertions.assertEquals( 4.0, v1.y);
		Assertions.assertEquals( 2.0, v1.z);
	}
	
	/**
	 * Tests the subtact and difference methods.
	 */
	@Test
	public void subtract() {
		Vector3 v1 = new Vector3(1.0, 2.0, 3.0);
		Vector3 v2 = new Vector3(-2.0, 1.0, -1.0);
		
		Vector3 v3 = v1.difference(v2);
		Assertions.assertEquals(3.0, v3.x);
		Assertions.assertEquals(1.0, v3.y);
		Assertions.assertEquals(4.0, v3.z);
		
		v3 = v1.difference(3.0, -7.5, 2.0);
		Assertions.assertEquals(-2.0, v3.x);
		Assertions.assertEquals( 9.5, v3.y);
		Assertions.assertEquals( 1.0, v3.z);
		
		v1.subtract(v2);
		Assertions.assertEquals(3.0, v1.x);
		Assertions.assertEquals(1.0, v1.y);
		Assertions.assertEquals(4.0, v1.z);
		
		v1.subtract(-2.0, 1.0, 0.0);
		Assertions.assertEquals(5.0, v1.x);
		Assertions.assertEquals(0.0, v1.y);
		Assertions.assertEquals(4.0, v1.z);
	}
	
	/**
	 * Tests the to method.
	 */
	@Test
	public void to() {
		Vector3 p1 = new Vector3(1.0, 1.0, 1.0);
		Vector3 p2 = new Vector3(0.0, 1.0, 0.0);
		
		Vector3 r = p1.to(p2);
		
		Assertions.assertEquals(-1.0, r.x);
		Assertions.assertEquals( 0.0, r.y);
		Assertions.assertEquals(-1.0, r.z);
		
		r = p1.to(2.0, 0.0, -1.0);
		
		Assertions.assertEquals( 1.0, r.x);
		Assertions.assertEquals(-1.0, r.y);
		Assertions.assertEquals(-2.0, r.z);
	}
	
	/**
	 * Tests the multiply and product methods.
	 */
	@Test
	public void multiply() {
		Vector3 v1 = new Vector3(2.0, 1.0, -1.0);
		
		Vector3 r = v1.product(-1.5);
		Assertions.assertEquals(-3.0, r.x);
		Assertions.assertEquals(-1.5, r.y);
		Assertions.assertEquals( 1.5, r.z);
		
		v1.multiply(-1.5);
		Assertions.assertEquals(-3.0, v1.x);
		Assertions.assertEquals(-1.5, v1.y);
		Assertions.assertEquals( 1.5, v1.z);
	}
	
	/**
	 * Tests the dot method.
	 */
	@Test
	public void dot() {
		Vector3 v1 = new Vector3(1.0, 1.0, -1.0);
		Vector3 v2 = new Vector3(0.0, 1.0, 0.0);
		
		Assertions.assertEquals(1.0, v1.dot(v2));
		
		Assertions.assertEquals(1.0, v1.dot(0.0, 1.0, 0.0));
		
		// test a perpendicular vector
		Assertions.assertEquals(0.0, v1.dot(-1.0, 1.0, 0.0));
		
		Assertions.assertEquals(2.0, v1.dot(1.0, 1.0, 0.0));
	}
	
	/**
	 * Tests the cross product methods.
	 */
	@Test
	public void cross() {
		Vector3 v1 = new Vector3(1.0, 1.0, 0.0);
		Vector3 v2 = new Vector3(0.0, 1.0, -1.0);
		
		Vector3 r = v1.cross(v1);
		Assertions.assertEquals(0.0, r.x);
		Assertions.assertEquals(0.0, r.y);
		Assertions.assertEquals(0.0, r.z);
		
		r = v1.cross(v2);
		Assertions.assertEquals(-1.0, r.x);
		Assertions.assertEquals( 1.0, r.y);
		Assertions.assertEquals( 1.0, r.z);
		
		r = v1.cross(1.0, 1.0, 0.0);
		Assertions.assertEquals(0.0, r.x);
		Assertions.assertEquals(0.0, r.y);
		Assertions.assertEquals(0.0, r.z);
		
		r = v1.cross(0.0, 1.0, 1.0);
		Assertions.assertEquals( 1.0, r.x);
		Assertions.assertEquals(-1.0, r.y);
		Assertions.assertEquals( 1.0, r.z);
		
		r = v1.cross(-1.0, 1.0, -1.0);
		Assertions.assertEquals(-1.0, r.x);
		Assertions.assertEquals( 1.0, r.y);
		Assertions.assertEquals( 2.0, r.z);
	}
	
	/**
	 * Tests the isOrthoganal method.
	 */
	@Test
	public void isOrthogonal() {
		Vector3 v1 = new Vector3(1.0, 1.0, 0.0);
		Vector3 v2 = new Vector3(0.0, 1.0, 2.0);
		
		Assertions.assertFalse(v1.isOrthogonal(v2));
		Assertions.assertFalse(v1.isOrthogonal(v1));
		
		Assertions.assertFalse(v1.isOrthogonal(0.0, 1.0, 0.0));
		Assertions.assertTrue(v1.isOrthogonal(1.0, -1.0, 0.0));
		Assertions.assertTrue(v1.isOrthogonal(-1.0, 1.0, 0.0));
		Assertions.assertFalse(v1.isOrthogonal(1.0, 1.0, 0.0));
		Assertions.assertTrue(v1.isOrthogonal(0.0, 0.0, 0.0));
	}
	
	/**
	 * Tests the isZero method.
	 */
	@Test
	public void isZero() {
		Vector3 v = new Vector3();
		
		Assertions.assertTrue(v.isZero());
		
		v.set(1.0, 0.0, 0.0);
		Assertions.assertFalse(v.isZero());
		
		v.set(1.0, 1.0, 0.0);
		Assertions.assertFalse(v.isZero());
		
		v.set(0.0, 1.0, 1.0);
		Assertions.assertFalse(v.isZero());
		
		v.set(0.0, 0.0, 1.0);
		Assertions.assertFalse(v.isZero());
	}
	
	/**
	 * Tests the negate method.
	 */
	@Test
	public void negate() {
		Vector3 v = new Vector3(1.0, -6.0, 2.0);
		
		v.negate();
		Assertions.assertEquals(-1.0, v.x);
		Assertions.assertEquals( 6.0, v.y);
		Assertions.assertEquals(-2.0, v.z);
	}
	
	/**
	 * Tests the zero method.
	 */
	@Test
	public void zero() {
		Vector3 v = new Vector3(1.0, -2.0, 3.0);
		
		v.zero();
		Assertions.assertEquals( 0.0, v.x);
		Assertions.assertEquals( 0.0, v.y);
		Assertions.assertEquals( 0.0, v.z);
	}
	
	/**
	 * Tests the project method.
	 */
	@Test
	public void project() {
		Vector3 v1 = new Vector3(1.0, 1.0, 0.0);
		Vector3 v2 = new Vector3(0.5, 1.0, 1.0);
		
		Vector3 r = v1.project(v2);
		
		Assertions.assertEquals( 0.333, r.x, 1.0e-3);
		Assertions.assertEquals( 0.666, r.y, 1.0e-3);
		Assertions.assertEquals( 0.666, r.z, 1.0e-3);
		
		r = v1.project(new Vector3());
		Assertions.assertEquals( 0.0, r.x, 1.0e-3);
		Assertions.assertEquals( 0.0, r.y, 1.0e-3);
		Assertions.assertEquals( 0.0, r.z, 1.0e-3);
	}
	
	/**
	 * Tests the normalize method.
	 */
	@Test
	public void normalize() {
		Vector3 v = new Vector3(2.0, 1.0, 2.0);
		v.normalize();
		
		Assertions.assertEquals( 2.0 / 3.0, v.x, 1.0e-3);
		Assertions.assertEquals( 1.0 / 3.0, v.y, 1.0e-3);
		Assertions.assertEquals( 2.0 / 3.0, v.z, 1.0e-3);
	}
	
	/**
	 * Tests the interpolate methods.
	 * @since 5.0.2
	 */
	@Test
	public void interpolate() {
		Vector3 start = new Vector3(1, 1, 1);
		Vector3 end = new Vector3(2, 2, 2);
		
		// go to middle
		start.lerp(end, 0.5);
		Assertions.assertEquals(start.x, 1.5, 1e-5);
		Assertions.assertEquals(start.y, 1.5, 1e-5);
		Assertions.assertEquals(start.z, 1.5, 1e-5);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// try again
		start.lerp(end, 0.5);
		Assertions.assertEquals(start.x, 1.75, 1e-5);
		Assertions.assertEquals(start.y, 1.75, 1e-5);
		Assertions.assertEquals(start.z, 1.75, 1e-5);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// negative change
		start.set(1, 1, 1);
		start.lerp(end, -0.5);
		Assertions.assertEquals(start.x, 0.5, 1e-5);
		Assertions.assertEquals(start.y, 0.5, 1e-5);
		Assertions.assertEquals(start.z, 0.5, 1e-5);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// no change
		start.lerp(end, 0);
		Assertions.assertEquals(start.x, 0.5, 1e-5);
		Assertions.assertEquals(start.y, 0.5, 1e-5);
		Assertions.assertEquals(start.z, 0.5, 1e-5);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// try another non-middle value
		start.lerp(end, 0.1);
		Assertions.assertEquals(start.x, 0.65, 1e-5);
		Assertions.assertEquals(start.y, 0.65, 1e-5);
		Assertions.assertEquals(start.z, 0.65, 1e-5);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		/// now try the other method
		Vector3 dest = new Vector3();
		
		// go to middle
		start.set(1, 1, 1);
		dest.lerp(start, end, 0.5);
		Assertions.assertEquals(dest.x, 1.5, 1e-5);
		Assertions.assertEquals(dest.y, 1.5, 1e-5);
		Assertions.assertEquals(dest.z, 1.5, 1e-5);
		Assertions.assertEquals(start.x, 1.0);
		Assertions.assertEquals(start.y, 1.0);
		Assertions.assertEquals(start.z, 1.0);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// try again
		dest.lerp(start, end, 0.5);
		Assertions.assertEquals(dest.x, 1.5, 1e-5);
		Assertions.assertEquals(dest.y, 1.5, 1e-5);
		Assertions.assertEquals(dest.z, 1.5, 1e-5);
		Assertions.assertEquals(start.x, 1.0);
		Assertions.assertEquals(start.y, 1.0);
		Assertions.assertEquals(start.z, 1.0);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// negative change
		dest.lerp(start, end, -0.5);
		Assertions.assertEquals(dest.x, 0.5, 1e-5);
		Assertions.assertEquals(dest.y, 0.5, 1e-5);
		Assertions.assertEquals(dest.z, 0.5, 1e-5);
		Assertions.assertEquals(start.x, 1.0);
		Assertions.assertEquals(start.y, 1.0);
		Assertions.assertEquals(start.z, 1.0);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// no change
		dest.lerp(start, end, 0);
		Assertions.assertEquals(dest.x, 1.0, 1e-5);
		Assertions.assertEquals(dest.y, 1.0, 1e-5);
		Assertions.assertEquals(dest.z, 1.0, 1e-5);
		Assertions.assertEquals(start.x, 1.0);
		Assertions.assertEquals(start.y, 1.0);
		Assertions.assertEquals(start.z, 1.0);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
		
		// try another non-middle value
		dest.lerp(start, end, 0.1);
		Assertions.assertEquals(dest.x, 1.1, 1e-5);
		Assertions.assertEquals(dest.y, 1.1, 1e-5);
		Assertions.assertEquals(dest.z, 1.1, 1e-5);
		Assertions.assertEquals(start.x, 1.0);
		Assertions.assertEquals(start.y, 1.0);
		Assertions.assertEquals(start.z, 1.0);
		Assertions.assertEquals(end.x, 2.0);
		Assertions.assertEquals(end.y, 2.0);
		Assertions.assertEquals(end.z, 2.0);
	}
	
	/**
	 * Tests the equals w/ epsilon method.
	 */
	@Test
	public void equalsEpsilon() {
		Vector3 v1 = new Vector3(1, 1, 1);
		Vector3 v2 = new Vector3(2, 2, 2);
		
		Assertions.assertFalse(v1.equals(v2, 0.0));
		Assertions.assertFalse(v1.equals(v2, 0.1));
		Assertions.assertFalse(v1.equals(v2, 0.99));
		Assertions.assertTrue(v1.equals(v2, 1.0));
		Assertions.assertTrue(v1.equals(v2, 5.0));
		Assertions.assertTrue(v1.equals(v2, Double.MAX_VALUE));
		
		// extremes
		v1.set(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
		v2.set(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE);
		
		Assertions.assertFalse(v1.equals(v2, 0.1));
		Assertions.assertFalse(v1.equals(v2, 1.0));
		Assertions.assertFalse(v1.equals(v2, 5.0));
		Assertions.assertFalse(v1.equals(v2, Double.MAX_VALUE));
		Assertions.assertTrue(v1.equals(v2, Double.POSITIVE_INFINITY));
		
		v1.set(1, 1, 1);
		
		Assertions.assertFalse(v1.equals(2, 2, 2, 0.0));
		Assertions.assertFalse(v1.equals(2, 2, 2, 0.1));
		Assertions.assertFalse(v1.equals(2, 2, 2, 0.99));
		Assertions.assertTrue(v1.equals(2, 2, 2, 1.0));
		Assertions.assertTrue(v1.equals(2, 2, 2, 5.0));
		Assertions.assertTrue(v1.equals(2, 2, 2, Double.MAX_VALUE));
		
		// extremes
		v1.set(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
		
		Assertions.assertFalse(v1.equals(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 0.1));
		Assertions.assertFalse(v1.equals(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 1.0));
		Assertions.assertFalse(v1.equals(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, 5.0));
		Assertions.assertFalse(v1.equals(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE));
		Assertions.assertTrue(v1.equals(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, Double.POSITIVE_INFINITY));
		
		// others
		Assertions.assertFalse(v1.equals(null, 0));
		Assertions.assertTrue(v1.equals(v1, 0));
		
		// x component matches exactly, but y is off
		v1.set(1, 2, 1);
		v2.set(1, 3, 1);
		
		Assertions.assertFalse(v1.equals(v2, 0.0));
		Assertions.assertFalse(v1.equals(v2, 0.1));
		Assertions.assertFalse(v1.equals(v2, 0.99));
		Assertions.assertTrue(v1.equals(v2, 1.0));
		Assertions.assertTrue(v1.equals(v2, 5.0));
		Assertions.assertTrue(v1.equals(v2, Double.MAX_VALUE));
		
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.0));
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.1));
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.99));
		Assertions.assertTrue(v1.equals(1, 3, 1, 1.0));
		Assertions.assertTrue(v1.equals(1, 3, 1, 5.0));
		Assertions.assertTrue(v1.equals(1, 3, 1, Double.MAX_VALUE));
		
		// x & y component matches exactly, but z is off
		v1.set(1, 3, 0);
		v2.set(1, 3, 1);
		
		Assertions.assertFalse(v1.equals(v2, 0.0));
		Assertions.assertFalse(v1.equals(v2, 0.1));
		Assertions.assertFalse(v1.equals(v2, 0.99));
		Assertions.assertTrue(v1.equals(v2, 1.0));
		Assertions.assertTrue(v1.equals(v2, 5.0));
		Assertions.assertTrue(v1.equals(v2, Double.MAX_VALUE));
		
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.0));
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.1));
		Assertions.assertFalse(v1.equals(1, 3, 1, 0.99));
		Assertions.assertTrue(v1.equals(1, 3, 1, 1.0));
		Assertions.assertTrue(v1.equals(1, 3, 1, 5.0));
		Assertions.assertTrue(v1.equals(1, 3, 1, Double.MAX_VALUE));
	}
}
