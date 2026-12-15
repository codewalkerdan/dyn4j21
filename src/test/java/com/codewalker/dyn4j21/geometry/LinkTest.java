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

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link Segment} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.2.2
 */
public class LinkTest {
	/**
	 * Tests a failed create using one null point.
	 * @since 3.1.0
	 */
	@Test
	public void createNullPoint1() {
		Assertions.assertThrows(NullPointerException.class, () -> new Link(null, null, new Vector2(), null));
	}
	
	/**
	 * Tests a failed create using one null point.
	 * @since 3.1.0
	 */
	@Test
	public void createNullPoint2() {
		Assertions.assertThrows(NullPointerException.class, () -> new Link(null, new Vector2(), null, null));
	}
	
	/**
	 * Tests coincident points.
	 */
	@Test
	public void createCoincident() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Link(null, new Vector2(), new Vector2(), null));
	}
	
	/**
	 * Tests a successful creation.
	 */
	@Test
	public void creatSuccess() {
		Link l = new Link(
			null,
			new Vector2(0.0, 1.0),
			new Vector2(1.0, 2.0),
			null
		);
		
		Assertions.assertEquals(0.500, l.center.x, 1.0e-3);
		Assertions.assertEquals(1.500, l.center.y, 1.0e-3);
		Assertions.assertNotNull(l.toString());
		Assertions.assertNotNull(l.getVertexIterator());
		Assertions.assertEquals(WoundIterator.class, l.getVertexIterator().getClass());
		Assertions.assertNotNull(l.getNormalIterator());
		Assertions.assertEquals(WoundIterator.class, l.getNormalIterator().getClass());
		Assertions.assertNull(l.getPoint0());
		Assertions.assertNotNull(l.getPoint1());
		Assertions.assertNotNull(l.getPoint2());
		Assertions.assertEquals(l.vertices[0], l.getPoint1());
		Assertions.assertEquals(l.vertices[1], l.getPoint2());
		Assertions.assertNull(l.getPoint3());
	}
	
	/**
	 * Tests the rotate method.
	 */
	@Test
	public void rotate() {
		List<Link> links = Geometry.createLinks(new Vector2[] {
			new Vector2(0.0, 0.0), 
			new Vector2(1.0, 0.0), 
			new Vector2(2.0, 1.0), 
			new Vector2(3.0, 1.0), 
		}, false);
		
		Assertions.assertEquals(3, links.size());
		
		for (Link link : links) {
			try { link.rotate(Math.toRadians(30)); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotate(Rotation.of(Math.toRadians(40))); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotate(Math.toRadians(40), new Vector2(1, 2)); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotate(Rotation.of(Math.toRadians(20)), new Vector2(0, 3)); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotate(Math.toRadians(10), 2, -1); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotate(Rotation.of(Math.toRadians(45)), -1, -1); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.rotateAboutCenter(Math.toRadians(26)); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
		}
	}
	
	/**
	 * Tests the translate method.
	 */
	@Test
	public void translate() {
		List<Link> links = Geometry.createLinks(new Vector2[] {
			new Vector2(0.0, 0.0), 
			new Vector2(1.0, 0.0), 
			new Vector2(2.0, 1.0), 
			new Vector2(3.0, 1.0), 
		}, false);
		
		Assertions.assertEquals(3, links.size());
		
		for (Link link : links) {
			try { link.translate(new Vector2(1, 1)); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
			try { link.translate(6, 7); Assertions.fail(); } catch (UnsupportedOperationException ex) { }
		}
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Link link = new Link(
				new Vector2(0, 0), 
				new Vector2(1, 1), 
				new Vector2(2, 1), 
				new Vector2(3, 0));
		link.setUserData(new Object());
		
		Link copy = link.copy();
		
		Assertions.assertNotSame(link, copy);
		Assertions.assertNotSame(link.point0, copy.point0);
		Assertions.assertNotSame(link.point3, copy.point3);
		Assertions.assertNotSame(link.center, copy.center);
		Assertions.assertNotSame(link.normals, copy.normals);
		Assertions.assertNotSame(link.vertices, copy.vertices);
		Assertions.assertEquals(link.length, copy.length);
		Assertions.assertEquals(link.radius, copy.radius);
		Assertions.assertNull(copy.userData);
		
		Assertions.assertEquals(link.center.x, copy.center.x);
		Assertions.assertEquals(link.center.y, copy.center.y);
		Assertions.assertEquals(link.point0.x, copy.point0.x);
		Assertions.assertEquals(link.point0.y, copy.point0.y);
		Assertions.assertEquals(link.point3.x, copy.point3.x);
		Assertions.assertEquals(link.point3.y, copy.point3.y);
		
		Assertions.assertEquals(link.normals.length, copy.normals.length);
		for (int i = 0; i < link.normals.length; i++) {
			Assertions.assertEquals(link.normals[i].x, copy.normals[i].x);
			Assertions.assertEquals(link.normals[i].y, copy.normals[i].y);
		}
		
		Assertions.assertEquals(link.vertices.length, copy.vertices.length);
		for (int i = 0; i < link.vertices.length; i++) {
			Assertions.assertEquals(link.vertices[i].x, copy.vertices[i].x);
			Assertions.assertEquals(link.vertices[i].y, copy.vertices[i].y);
		}
	}
	
	/**
	 * Tests the copy method with a non-loop to verify copy works when point0 or point3 are null.
	 */
	@Test
	public void copyNonLoop() {
		List<Vector2> points = new ArrayList<Vector2>();
		points.add(new Vector2(0, 0));
		points.add(new Vector2(1, 0));
		points.add(new Vector2(2, 1));
		points.add(new Vector2(3, 1));
		points.add(new Vector2(2, 2));
		
		List<Link> links = Geometry.createLinks(points, false);
		
		for (Link link : links) {
			Link copy = link.copy();
			
			Assertions.assertNotSame(link, copy);
			if (link.point0 != null) {
				Assertions.assertNotSame(link.point0, copy.point0);
			} else { 
				Assertions.assertNull(copy.point0);
			}
			if (link.point3 != null) {
				Assertions.assertNotSame(link.point3, copy.point3);
		 	} else {
				Assertions.assertNull(copy.point3);
			}
			Assertions.assertNotSame(link.center, copy.center);
			Assertions.assertNotSame(link.normals, copy.normals);
			Assertions.assertNotSame(link.vertices, copy.vertices);
			Assertions.assertEquals(link.length, copy.length);
			Assertions.assertEquals(link.radius, copy.radius);
			Assertions.assertNull(copy.userData);
			
			Assertions.assertEquals(link.center.x, copy.center.x);
			Assertions.assertEquals(link.center.y, copy.center.y);
			if (link.point0 != null) {
				Assertions.assertEquals(link.point0.x, copy.point0.x);
				Assertions.assertEquals(link.point0.y, copy.point0.y);
			}
			if (link.point3 != null) {
				Assertions.assertEquals(link.point3.x, copy.point3.x);
				Assertions.assertEquals(link.point3.y, copy.point3.y);
			}
			
			Assertions.assertEquals(link.normals.length, copy.normals.length);
			for (int i = 0; i < link.normals.length; i++) {
				Assertions.assertEquals(link.normals[i].x, copy.normals[i].x);
				Assertions.assertEquals(link.normals[i].y, copy.normals[i].y);
			}
			
			Assertions.assertEquals(link.vertices.length, copy.vertices.length);
			for (int i = 0; i < link.vertices.length; i++) {
				Assertions.assertEquals(link.vertices[i].x, copy.vertices[i].x);
				Assertions.assertEquals(link.vertices[i].y, copy.vertices[i].y);
			}
		}
	}
}
