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
package com.codewalker.dyn4j21.collision.shapes;

import com.codewalker.dyn4j21.collision.manifold.ClippingManifoldSolver;
import com.codewalker.dyn4j21.collision.manifold.Manifold;
import com.codewalker.dyn4j21.collision.manifold.ManifoldPoint;
import com.codewalker.dyn4j21.collision.narrowphase.Gjk;
import com.codewalker.dyn4j21.collision.narrowphase.Penetration;
import com.codewalker.dyn4j21.collision.narrowphase.Separation;
import com.codewalker.dyn4j21.geometry.HalfEllipse;
import com.codewalker.dyn4j21.geometry.Segment;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for {@link Segment} - {@link HalfEllipse} collision detection.
 * @author William Bittle
 * @version 4.2.1
 * @since 3.1.5
 */
public class SegmentHalfEllipseTest extends AbstractNarrowphaseShapeTest {
	/** The test {@link Segment} */
	private Segment s;
	
	/** The test {@link HalfEllipse} */
	private HalfEllipse e;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.s = new Segment(new Vector2(-1.5, 1.0), new Vector2(1.5, -1.0));
		this.e = new HalfEllipse(2.0, 0.5);
	}
	
	/**
	 * Tests that SAT is not supported.
	 */
	@Test
	public void detectSat() {
		Penetration p = new Penetration();
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		Assertions.assertThrows(UnsupportedOperationException.class, () -> this.sat.detect(s, t1, e, t2, p));
	}
	
	/**
	 * Tests {@link Gjk}.
	 */
	@Test
	public void detectGjk() {
		Penetration p = new Penetration();
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		Vector2 n = null;
		
		// test containment
		Assertions.assertTrue(this.gjk.detect(s, t1, e, t2, p));
		Assertions.assertTrue(this.gjk.detect(s, t1, e, t2));
		n = p.getNormal();
		Assertions.assertEquals( 0.554, n.x, 1.0e-3);
		Assertions.assertEquals( 0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.554, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(e, t2, s, t1, p));
		Assertions.assertTrue(this.gjk.detect(e, t2, s, t1));
		n = p.getNormal();
		Assertions.assertEquals(-0.554, n.x, 1.0e-3);
		Assertions.assertEquals(-0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.554, p.getDepth(), 1.0e-3);
		
		// test overlap
		p.clear();
		t1.translate(0.6, 0.0);
		Assertions.assertTrue(this.gjk.detect(s, t1, e, t2, p));
		Assertions.assertTrue(this.gjk.detect(s, t1, e, t2));
		n = p.getNormal();
		Assertions.assertEquals(-0.554, n.x, 1.0e-3);
		Assertions.assertEquals(-0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.360, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(e, t2, s, t1, p));
		Assertions.assertTrue(this.gjk.detect(e, t2, s, t1));
		n = p.getNormal();
		Assertions.assertEquals( 0.554, n.x, 1.0e-3);
		Assertions.assertEquals( 0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.360, p.getDepth(), 1.0e-3);
		
		// test AABB overlap
		p.clear();
		t2.translate(0.0, -0.5);
		Assertions.assertFalse(this.gjk.detect(s, t1, e, t2, p));
		Assertions.assertFalse(this.gjk.detect(s, t1, e, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(e, t2, s, t1, p));
		Assertions.assertFalse(this.gjk.detect(e, t2, s, t1));
		
		// test no overlap
		p.clear();
		t2.translate(-3.0, 0.0);
		Assertions.assertFalse(this.gjk.detect(s, t1, e, t2, p));
		Assertions.assertFalse(this.gjk.detect(s, t1, e, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(e, t2, s, t1, p));
		Assertions.assertFalse(this.gjk.detect(e, t2, s, t1));
	}
	
	/**
	 * Tests the {@link Gjk} distance method.
	 */
	@Test
	public void gjkDistance() {
		Separation se = new Separation();
		
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		Vector2 n, p1, p2;
		
		// test containment
		Assertions.assertFalse(this.gjk.distance(s, t1, e, t2, se));
		
		// try reversing the shapes
		se.clear();
		Assertions.assertFalse(this.gjk.distance(e, t2, s, t1, se));
		
		// test overlap
		se.clear();
		t1.translate(0.6, 0.0);
		Assertions.assertFalse(this.gjk.distance(s, t1, e, t2, se));
		
		// try reversing the shapes
		se.clear();
		Assertions.assertFalse(this.gjk.distance(e, t2, s, t1, se));
		
		// test AABB overlap
		se.clear();
		t2.translate(0.0, -0.5);
		Assertions.assertTrue(this.gjk.distance(s, t1, e, t2, se));
		n = se.getNormal();
		p1 = se.getPoint1();
		p2 = se.getPoint2();
		Assertions.assertEquals( 0.055, se.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.554, n.x, 1.0e-3);
		Assertions.assertEquals(-0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.830, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.153, p1.y, 1.0e-3);
		Assertions.assertEquals( 0.799, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.199, p2.y, 1.0e-3);
		
		// try reversing the shapes
		se.clear();
		Assertions.assertTrue(this.gjk.distance(e, t2, s, t1, se));
		n = se.getNormal();
		p1 = se.getPoint1();
		p2 = se.getPoint2();
		Assertions.assertEquals( 0.055, se.getDistance(), 1.0e-3);
		Assertions.assertEquals( 0.554, n.x, 1.0e-3);
		Assertions.assertEquals( 0.832, n.y, 1.0e-3);
		Assertions.assertEquals( 0.799, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.199, p1.y, 1.0e-3);
		Assertions.assertEquals( 0.830, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.153, p2.y, 1.0e-3);
		
		// test no overlap
		se.clear();
		t2.translate(-3.0, 0.0);
		Assertions.assertTrue(this.gjk.distance(s, t1, e, t2, se));
		n = se.getNormal();
		p1 = se.getPoint1();
		p2 = se.getPoint2();
		Assertions.assertEquals( 1.755, se.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.691, n.x, 1.0e-3);
		Assertions.assertEquals(-0.722, n.y, 1.0e-3);
		Assertions.assertEquals(-0.900, p1.x, 1.0e-3);
		Assertions.assertEquals( 1.000, p1.y, 1.0e-3);
		Assertions.assertEquals(-2.113, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.268, p2.y, 1.0e-3);
		
		// try reversing the shapes
		se.clear();
		Assertions.assertTrue(this.gjk.distance(e, t2, s, t1, se));
		n = se.getNormal();
		p1 = se.getPoint1();
		p2 = se.getPoint2();
		Assertions.assertEquals( 1.755, se.getDistance(), 1.0e-3);
		Assertions.assertEquals( 0.691, n.x, 1.0e-3);
		Assertions.assertEquals( 0.722, n.y, 1.0e-3);
		Assertions.assertEquals(-2.113, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.268, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.900, p2.x, 1.0e-3);
		Assertions.assertEquals( 1.000, p2.y, 1.0e-3);
	}
	
	/**
	 * Test the {@link ClippingManifoldSolver}.
	 */
	@Test
	public void getClipManifold() {
		Manifold m = new Manifold();
		Penetration p = new Penetration();
		
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		ManifoldPoint mp;
		Vector2 p1;
		
		// test containment gjk
		this.gjk.detect(s, t1, e, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, s, t1, e, t2, m));
		Assertions.assertEquals(1, m.getPoints().size());
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(e, t2, s, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, e, t2, s, t1, m));
		Assertions.assertEquals(1, m.getPoints().size());
		
		t1.translate(0.6, 0.0);
		
		// test overlap gjk
		p.clear();
		m.clear();
		this.gjk.detect(s, t1, e, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, s, t1, e, t2, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals( 0.800, p1.x, 1.0e-3);
		Assertions.assertEquals( 0.299, p1.y, 1.0e-3);
		Assertions.assertEquals( 0.360, mp.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(e, t2, s, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, e, t2, s, t1, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals( 0.800, p1.x, 1.0e-3);
		Assertions.assertEquals( 0.299, p1.y, 1.0e-3);
		Assertions.assertEquals( 0.360, mp.getDepth(), 1.0e-3);
	}
}
