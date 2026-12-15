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
package com.codewalker.dyn4j21.collision;

import com.codewalker.dyn4j21.geometry.AABB;
import com.codewalker.dyn4j21.geometry.Circle;
import com.codewalker.dyn4j21.geometry.Ellipse;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.Polygon;
import com.codewalker.dyn4j21.geometry.Rectangle;
import com.codewalker.dyn4j21.geometry.Segment;
import com.codewalker.dyn4j21.geometry.Triangle;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link AxisAlignedBounds} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 3.1.1
 */
public class AxisAlignedBoundsTest {
	/**
	 * Tests the constructor and the width and height getters.
	 */
	@Test
	public void create() {
		AxisAlignedBounds ab = new AxisAlignedBounds(10.0, 7.0);
		Assertions.assertEquals(10.0, ab.getWidth());
		Assertions.assertEquals(7.0, ab.getHeight());
	}
	
	/**
	 * Tests creating one with zero width.
	 */
	@Test
	public void createZeroWidth() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new AxisAlignedBounds(0.0, 7.0));
	}

	/**
	 * Tests creating one with zero height.
	 */
	@Test
	public void createZeroHeight() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new AxisAlignedBounds(10.0, 0.0));
	}
	
	/**
	 * Tests creating one with negative width.
	 */
	@Test
	public void createNegativeWidth() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new AxisAlignedBounds(-10.0, 7.0));
	}
	
	/**
	 * Tests creating one with negative height.
	 */
	@Test
	public void createNegativeHeight() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new AxisAlignedBounds(10.0, -40.0));
	}
	
	/**
	 * Tests the getBounds method.
	 */
	@Test
	public void getBounds() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		AABB aabb = bounds.getBounds();
		// should be centered about the origin
		Assertions.assertEquals(-10.0, aabb.getMinX());
		Assertions.assertEquals(-10.0, aabb.getMinY());
		Assertions.assertEquals(10.0, aabb.getMaxX());
		Assertions.assertEquals(10.0, aabb.getMaxY());
		
		// move it a bit
		bounds.translate(1.0, -2.0);
		aabb = bounds.getBounds();
		Assertions.assertEquals(-9.0, aabb.getMinX());
		Assertions.assertEquals(-12.0, aabb.getMinY());
		Assertions.assertEquals(11.0, aabb.getMaxX());
		Assertions.assertEquals(8.0, aabb.getMaxY());
	}
	
	/**
	 * Tests the toString method.
	 */
	@Test
	public void print() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		String str = bounds.toString();
		Assertions.assertNotNull(str);
		Assertions.assertTrue(str.length() > 0);
	}
	
	/**
	 * Tests the isOutside method on a {@link Circle}.
	 */
	@Test
	public void isOutsideCircle() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Circle c = new Circle(1.0);
		TestCollisionBody ct = new TestCollisionBody(c);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(9.5, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 9.5);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.5);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link Ellipse}.
	 */
	@Test
	public void isOutsideEllipse() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Ellipse c = new Ellipse(1.0, 0.5);
		TestCollisionBody ct = new TestCollisionBody(c);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(9.5, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 9.5);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.5);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link Rectangle}.
	 */
	@Test
	public void isOutsideRectangle() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Rectangle r = new Rectangle(1.0, 1.0);
		TestCollisionBody ct = new TestCollisionBody(r);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(10.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(0.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-0.6, 10.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.5);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link Polygon}.
	 */
	@Test
	public void isOutsidePolygon() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Polygon p = Geometry.createUnitCirclePolygon(6, 0.5);
		TestCollisionBody ct = new TestCollisionBody(p);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(10.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(0.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-0.6, 10.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.0);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link Triangle}.
	 */
	@Test
	public void isOutsideTriangle() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Triangle t = new Triangle(
				new Vector2( 0.0,  0.5),
				new Vector2(-0.5, -0.5),
				new Vector2( 0.5, -0.5)
			);
		TestCollisionBody ct = new TestCollisionBody(t);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(10.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(0.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-0.6, 10.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.5);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link Segment}.
	 */
	@Test
	public void isOutsideSegment() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		Segment s = new Segment(new Vector2(0.5, -0.5), new Vector2(-0.5, 0.5));
		TestCollisionBody ct = new TestCollisionBody(s);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test half way in and out
		ct.transform.translate(10.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(0.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-0.6, 10.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		ct.transform.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(ct));
		
		// test all the way out
		ct.transform.translate(1.6, 0.0);
		Assertions.assertTrue(bounds.isOutside(ct));
		
		// test half way out a corner
		ct.transform.translate(-1.5, 1.5);
		Assertions.assertFalse(bounds.isOutside(ct));
	}
	
	/**
	 * Tests the isOutside method on a {@link AABB}.
	 * @since 4.0.0
	 */
	@Test
	public void isOutsideAABB() {
		AxisAlignedBounds bounds = new AxisAlignedBounds(20.0, 20.0);
		
		// create some shapes
		AABB aabb = new AABB(0,0,1,1);
		
		// should be in
		Assertions.assertFalse(bounds.isOutside(aabb));
		Assertions.assertFalse(bounds.isOutside(aabb, null, null));
		
		// test half way in and out
		aabb.translate(9.5, 0.0);
		Assertions.assertFalse(bounds.isOutside(aabb));
		Assertions.assertFalse(bounds.isOutside(aabb, null, null));
		
		// test all the way out
		aabb.translate(1.5, 0.0);
		Assertions.assertTrue(bounds.isOutside(aabb));
		Assertions.assertTrue(bounds.isOutside(aabb, null, null));
		
		// test half way out a corner
		aabb.translate(-1.5, 9.5);
		Assertions.assertFalse(bounds.isOutside(aabb));
		Assertions.assertFalse(bounds.isOutside(aabb, null, null));
		
		// test moving the bounds
		bounds.translate(2.0, 1.0);
		
		// test half way in and out
		aabb.translate(2.0, 0.0);
		Assertions.assertFalse(bounds.isOutside(aabb));
		Assertions.assertFalse(bounds.isOutside(aabb, null, null));
		
		// test all the way out
		aabb.translate(1.0, 0.0);
		Assertions.assertTrue(bounds.isOutside(aabb));
		Assertions.assertTrue(bounds.isOutside(aabb, null, null));
		
		// test half way out a corner
		aabb.translate(-0.5, 1.0);
		Assertions.assertFalse(bounds.isOutside(aabb));
		Assertions.assertFalse(bounds.isOutside(aabb, null, null));
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		AxisAlignedBounds aab = new AxisAlignedBounds(1, 1);
		AxisAlignedBounds copy = aab.copy();
		
		Assertions.assertNotSame(aab, copy);
		Assertions.assertNotSame(aab.transform, copy.transform);
		Assertions.assertEquals(aab.transform.getCost(), copy.transform.getCost());
		Assertions.assertEquals(aab.transform.getSint(), copy.transform.getSint());
		Assertions.assertEquals(aab.transform.getTranslationX(), copy.transform.getTranslationX());
		Assertions.assertEquals(aab.transform.getTranslationY(), copy.transform.getTranslationY());
		Assertions.assertNotSame(aab.aabb, copy.aabb);
		Assertions.assertEquals(aab.aabb.getMinX(), copy.aabb.getMinX());
		Assertions.assertEquals(aab.aabb.getMinY(), copy.aabb.getMinY());
		Assertions.assertEquals(aab.aabb.getMaxX(), copy.aabb.getMaxX());
		Assertions.assertEquals(aab.aabb.getMaxY(), copy.aabb.getMaxY());
		
	}
}
