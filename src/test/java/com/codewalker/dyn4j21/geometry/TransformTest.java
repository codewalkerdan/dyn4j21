/*
 * Copyright (c) 2010-2022 William Bittle  http://www.dyn4j.org/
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
 * Test case for the {@link Transform} object.
 * @author William Bittle
 * @version 4.2.2
 * @since 1.0.0
 */
public class TransformTest {
	/**
	 * Tests the identity method.
	 */
	@Test
	public void identity() {
		Transform t = new Transform();
		t.translate(5, 2);
		
		t.identity();
		
		Assertions.assertEquals(0.0, t.x);
		Assertions.assertEquals(0.0, t.y);
	}
	
	/**
	 * Test the translate method.
	 */
	@Test
	public void translate() {
		Transform t = new Transform();
		t.translate(2, -1);
		
		t.translate(4, 4);
		
		Assertions.assertEquals(6.000, t.getTranslationX(), 1.0e-3);
		Assertions.assertEquals(3.000, t.getTranslationY(), 1.0e-3);
	}
	
	/**
	 * Tests the rotate method.
	 */
	@Test
	public void rotate() {
		Transform t = new Transform();

		t.rotate(Math.toRadians(30));
		Assertions.assertEquals(Math.toRadians(30), t.getRotationAngle(), 1.0e-3);
		
		t.rotate(Rotation.ofDegrees(50));
		Assertions.assertEquals(Math.toRadians(80), t.getRotationAngle(), 1.0e-3);
		Assertions.assertEquals(Math.toRadians(80), t.getRotation().toRadians(), 1.0e-3);
		
		t.identity();
		
		t.translate(5, 5);
		t.rotate(Math.toRadians(90));
		
		Vector2 v = t.getTranslation();
		Assertions.assertEquals(-5.000, v.x, 1.0e-3);
		Assertions.assertEquals( 5.000, v.y, 1.0e-3);
		
		t.rotate(Rotation.ofDegrees(90));
		v = t.getTranslation();
		Assertions.assertEquals(-5.000, v.x, 1.0e-3);
		Assertions.assertEquals(-5.000, v.y, 1.0e-3);
		
		t.rotate(Math.toRadians(35), -5.0, -5.0);
		v = t.getTranslation();
		Assertions.assertEquals(-5.000, v.x, 1.0e-3);
		Assertions.assertEquals(-5.000, v.y, 1.0e-3);
		
		t.rotate(Rotation.ofDegrees(45), -1.0, -1.0);
		v = t.getTranslation();
		Assertions.assertEquals(-1.000, v.x, 1.0e-3);
		Assertions.assertEquals(-6.656, v.y, 1.0e-3);
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Transform t = new Transform();
		t.translate(2.0, -1.0);
		t.rotate(Math.toRadians(20), -2.0, 6.0);
		
		Transform tc = t.copy();
		
		Assertions.assertEquals(t.cost, tc.cost);
		Assertions.assertEquals(t.sint, tc.sint);
		//Assertions.assertEquals(t.m10, tc.m10);
		//Assertions.assertEquals(t.m11, tc.m11);
		Assertions.assertEquals(t.x,   tc.x);
		Assertions.assertEquals(t.y,   tc.y);
	}
	
	/**
	 * Tests the getTransformed methods.
	 */
	@Test
	public void getTransformed() {
		Transform t = new Transform();
		t.translate(2.0, 1.0);
		t.rotate(Math.toRadians(25), 1.0, -1.0);
		
		Vector2 v = new Vector2(1.0, 0.0);
		
		// test transformation
		Vector2 vt = t.getTransformed(v);
		Assertions.assertEquals(1.967, vt.x, 1.0e-3);
		Assertions.assertEquals(1.657, vt.y, 1.0e-3);
		Assertions.assertEquals(1.967, t.getTransformedX(v), 1.0e-3);
		Assertions.assertEquals(1.657, t.getTransformedY(v), 1.0e-3);
		
		vt.zero();
		t.getTransformed(v, vt);
		Assertions.assertEquals(1.967, vt.x, 1.0e-3);
		Assertions.assertEquals(1.657, vt.y, 1.0e-3);
		Assertions.assertEquals(1.967, t.getTransformedX(v), 1.0e-3);
		Assertions.assertEquals(1.657, t.getTransformedY(v), 1.0e-3);
		
		// test inverse transformation
		vt = t.getInverseTransformed(vt);
		Assertions.assertEquals(1.000, vt.x, 1.0e-3);
		Assertions.assertEquals(0.000, vt.y, 1.0e-3);
		
		Vector2 v2 = t.getTransformed(v);
		t.getInverseTransformed(v2, vt);
		Assertions.assertEquals(1.000, vt.x, 1.0e-3);
		Assertions.assertEquals(0.000, vt.y, 1.0e-3);
		
		// test just a rotation transformation
		vt = t.getTransformedR(v);
		Assertions.assertEquals(0.906, vt.x, 1.0e-3);
		Assertions.assertEquals(0.422, vt.y, 1.0e-3);
		
		vt.zero();
		t.getTransformedR(v, vt);
		Assertions.assertEquals(0.906, vt.x, 1.0e-3);
		Assertions.assertEquals(0.422, vt.y, 1.0e-3);
		
		// test inverse rotation transformation
		vt = t.getInverseTransformedR(v);
		vt = t.getTransformedR(vt);
		Assertions.assertTrue(vt.equals(v));
		
		t.getInverseTransformedR(v, vt);
		vt = t.getTransformedR(vt);
		Assertions.assertTrue(vt.equals(v));
	}
	
	/**
	 * Tests the transform methods.
	 * @since 3.1.0
	 */
	@Test
	public void transform() {
		Transform t = new Transform();
		t.translate(2.0, 1.0);
		t.rotate(Math.toRadians(25), 1.0, -1.0);
		
		Vector2 v = new Vector2(1.0, 0.0);

		Vector2 v2 = v.copy();
		t.transformX(v2);
		Assertions.assertEquals(1.967, v2.x, 1.0e-3);
		Assertions.assertEquals(0.0, v2.y, 1.0e-3);
		
		v2 = v.copy();
		t.transformY(v2);
		Assertions.assertEquals(1.0, v2.x, 1.0e-3);
		Assertions.assertEquals(1.657, v2.y, 1.0e-3);
		
		// test transformation
		t.transform(v);
		Assertions.assertEquals(1.967, v.x, 1.0e-3);
		Assertions.assertEquals(1.657, v.y, 1.0e-3);
		
		// test inverse transformation
		t.inverseTransform(v);
		Assertions.assertEquals(1.000, v.x, 1.0e-3);
		Assertions.assertEquals(0.000, v.y, 1.0e-3);
		
		// test just a rotation transformation
		t.transformR(v);
		Assertions.assertEquals(0.906, v.x, 1.0e-3);
		Assertions.assertEquals(0.422, v.y, 1.0e-3);
		
		// test inverse rotation transformation
		t.inverseTransformR(v);
		t.transformR(v);
		Assertions.assertTrue(v.equals(v));
	}
	
	/**
	 * Tests the setTransform method.
	 */
	@Test
	public void setTransform() {
		Transform tx = new Transform();
		tx.rotate(Math.toRadians(30));
		tx.translate(2.0, 0.5);
		Transform tx2 = new Transform();
		tx2.set(tx);
		
		// shouldnt be the same object reference
		Assertions.assertNotSame(tx2, tx);
		
		// should be the same transformation
		Assertions.assertEquals(tx.cost, tx2.cost);
		Assertions.assertEquals(tx.sint, tx2.sint);
		//Assertions.assertEquals(tx.m10, tx2.m10);
		//Assertions.assertEquals(tx.m11, tx2.m11);
		Assertions.assertEquals(tx.x, tx2.x);
		Assertions.assertEquals(tx.y, tx2.y);
	}
	
	/**
	 * Tests the setTranslation methods.
	 */
	@Test
	public void setTranslation() {
		Transform tx = new Transform();
		tx.translate(1.0, 2.0);
		tx.rotate(Math.toRadians(45));
		tx.setTranslation(0.0, 0.0);
		
		Assertions.assertEquals(0.0, tx.x);
		Assertions.assertEquals(0.0, tx.y);
		Assertions.assertEquals(Math.toRadians(45.000), tx.getRotationAngle(), 1.0e-3);
		
		tx.setTranslationX(2.0);
		Assertions.assertEquals(2.0, tx.x);
		Assertions.assertEquals(0.0, tx.y);
		Assertions.assertEquals(Math.toRadians(45.000), tx.getRotationAngle(), 1.0e-3);
		
		tx.setTranslationY(3.0);
		Assertions.assertEquals(2.0, tx.x);
		Assertions.assertEquals(3.0, tx.y);
		Assertions.assertEquals(Math.toRadians(45.000), tx.getRotationAngle(), 1.0e-3);
		
		tx.setTranslation(new Vector2(5, -7));
		Assertions.assertEquals(5.0, tx.x);
		Assertions.assertEquals(-7.0, tx.y);
		Assertions.assertEquals(Math.toRadians(45.000), tx.getRotationAngle(), 1.0e-3);
	}
	
	/**
	 * Tests the setRotation method.
	 */
	@Test
	public void setRotation() {
		Transform tx = new Transform();
		tx.rotate(Math.toRadians(45.0));
		tx.translate(1.0, 0.0);
		
		tx.setRotation(Math.toRadians(30.0));
		Assertions.assertEquals(30.000, Math.toDegrees(tx.getRotationAngle()), 1.0e-3);
		Assertions.assertEquals(1.0, tx.x);
		Assertions.assertEquals(0.0, tx.y);
		
		tx.setRotation(Rotation.rotation135());
		Assertions.assertEquals(135.000, Math.toDegrees(tx.getRotationAngle()), 1.0e-3);
		Assertions.assertEquals(1.0, tx.x);
		Assertions.assertEquals(0.0, tx.y);
	}
	
	/**
	 * Tests the linear interpolation methods.
	 */
	@Test
	public void lerp() {
		Vector2 p = new Vector2();
		
		Transform start = new Transform();
		start.translate(1.0, 0.0);
		start.rotate(Math.toRadians(45));
		
		Transform end = new Transform();
		end.set(start);
		end.translate(3.0, 2.0);
		end.rotate(Math.toRadians(20));
		
		Vector2 s = start.getTransformed(p);
		Vector2 e = end.getTransformed(p);
		
		final double alpha = 0.5;
		
		Transform mid = new Transform();
		start.lerp(end, alpha, mid);
		start.lerp(end, alpha);
		
		Vector2 m = mid.getTransformed(p);
		// this test only works this way for the mid point
		// otherwise we would have to replicate the lerp method
		Assertions.assertEquals((s.x + e.x) * alpha, m.x, 1.0e-9);
		Assertions.assertEquals((s.y + e.y) * alpha, m.y, 1.0e-9);
		
		m = start.getTransformed(p);
		// this test only works this way for the mid point
		// otherwise we would have to replicate the lerp method
		Assertions.assertEquals((s.x + e.x) * alpha, m.x, 1.0e-9);
		Assertions.assertEquals((s.y + e.y) * alpha, m.y, 1.0e-9);
		
		// test opposing sign angles
		start.identity();
		start.rotate(Math.toRadians(174.0));
		
		end.identity();
		end.rotate(Math.toRadians(-168));
		
		Transform l = start.lerped(end, alpha);
		Assertions.assertEquals(-3.089, l.getRotationAngle(), 1.0e-3);
		
		// test opposing sign angles
		start.identity();
		start.rotate(Math.toRadians(354.0));
		
		end.identity();
		end.rotate(Math.toRadians(2.0));
		
		l = start.lerped(end, alpha);
		Assertions.assertEquals(-0.034, l.getRotationAngle(), 1.0e-3);
		
		start.identity();
		start.translate(1.0, 0.0);
		start.lerp(new Vector2(1.0, 0.0), Math.toRadians(90), 0.5);
		Assertions.assertEquals(Math.toRadians(45), start.getRotationAngle(), 1.0e-3);
		Assertions.assertEquals(1.5, start.getTranslationX(), 1.0e-3);
		Assertions.assertEquals(0.0, start.getTranslationY(), 1.0e-3);
	}
	
	/**
	 * Tests the getValues method.
	 * @since 3.0.1
	 */
	@Test
	public void values() {
		Transform t = new Transform();
		t.translate(2.0, -1.0);
		
		double[] values = t.getValues();
		Assertions.assertEquals(1.0, values[0]);
		Assertions.assertEquals(-0.0, values[1]);
		Assertions.assertEquals(2.0, values[2]);
		Assertions.assertEquals(0.0, values[3]);
		Assertions.assertEquals(1.0, values[4]);
		Assertions.assertEquals(-1.0, values[5]);
	}

	/**
	 * Tests the getTranslation|RotationTransform method.
	 * @since 4.2.2
	 */
	@Test
	public void getTranslationRotationTransform() {
		Transform t = new Transform();
		t.rotate(Math.toRadians(30));
		t.translate(2.0, -1.0);
		
		Transform t2 = t.getTranslationTransform();
		Assertions.assertEquals( 2.0, t2.x);
		Assertions.assertEquals(-1.0, t2.y);
		Assertions.assertEquals(0.0, t2.getRotationAngle(), 1.0e-3);
		
		t2 = t.getRotationTransform();
		Assertions.assertEquals( 0.0, t2.x);
		Assertions.assertEquals( 0.0, t2.y);
		Assertions.assertEquals( Math.toRadians(30), t2.getRotationAngle(), 1.0e-3);
	}
}
