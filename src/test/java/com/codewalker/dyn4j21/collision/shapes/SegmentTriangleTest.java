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
import com.codewalker.dyn4j21.collision.narrowphase.Sat;
import com.codewalker.dyn4j21.collision.narrowphase.Separation;
import com.codewalker.dyn4j21.geometry.Segment;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Triangle;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for {@link Segment} - {@link Triangle} collision detection.
 * @author William Bittle
 * @version 4.2.1
 * @since 1.0.0
 */
public class SegmentTriangleTest extends AbstractNarrowphaseShapeTest {
	/** The test {@link Segment} */
	private Segment seg;
	
	/** The test {@link Triangle} */
	private Triangle tri;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.seg = new Segment(new Vector2(-0.3, 0.2), new Vector2(0.0, -0.1));
		this.tri = new Triangle(
						new Vector2(0.45, -0.12),
						new Vector2(-0.45, 0.38),
						new Vector2(-0.15, -0.22));
	}
	
	/**
	 * Tests {@link Sat}.
	 */
	@Test
	public void detectSat() {
		Penetration p = new Penetration();
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		Vector2 n = null;
		
		// test containment
		Assertions.assertTrue(this.sat.detect(seg, t1, tri, t2, p));
		Assertions.assertTrue(this.sat.detect(seg, t1, tri, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.894, n.x, 1.0e-3);
		Assertions.assertEquals(0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.187, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.sat.detect(tri, t2, seg, t1, p));
		Assertions.assertTrue(this.sat.detect(tri, t2, seg, t1));
		n = p.getNormal();
		Assertions.assertEquals(-0.894, n.x, 1.0e-3);
		Assertions.assertEquals(-0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.187, p.getDepth(), 1.0e-3);
		
		// test overlap
		p.clear();
		t2.translate(0.15, 0.0);
		Assertions.assertTrue(this.sat.detect(seg, t1, tri, t2, p));
		Assertions.assertTrue(this.sat.detect(seg, t1, tri, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.894, n.x, 1.0e-3);
		Assertions.assertEquals(0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.053, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.sat.detect(tri, t2, seg, t1, p));
		Assertions.assertTrue(this.sat.detect(tri, t2, seg, t1));
		n = p.getNormal();
		Assertions.assertEquals(-0.894, n.x, 1.0e-3);
		Assertions.assertEquals(-0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.053, p.getDepth(), 1.0e-3);
		
		// test AABB overlap
		p.clear();
		t2.translate(0.0, 0.2);
		Assertions.assertFalse(this.sat.detect(seg, t1, tri, t2, p));
		Assertions.assertFalse(this.sat.detect(seg, t1, tri, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.sat.detect(tri, t2, seg, t1, p));
		Assertions.assertFalse(this.sat.detect(tri, t2, seg, t1));
		
		// test no overlap
		p.clear();
		t2.translate(0.0, 0.5);
		Assertions.assertFalse(this.sat.detect(seg, t1, tri, t2, p));
		Assertions.assertFalse(this.sat.detect(seg, t1, tri, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.sat.detect(tri, t2, seg, t1, p));
		Assertions.assertFalse(this.sat.detect(tri, t2, seg, t1));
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
		Assertions.assertTrue(this.gjk.detect(seg, t1, tri, t2, p));
		Assertions.assertTrue(this.gjk.detect(seg, t1, tri, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.894, n.x, 1.0e-3);
		Assertions.assertEquals(0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.187, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(tri, t2, seg, t1, p));
		Assertions.assertTrue(this.gjk.detect(tri, t2, seg, t1));
		n = p.getNormal();
		Assertions.assertEquals(-0.894, n.x, 1.0e-3);
		Assertions.assertEquals(-0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.187, p.getDepth(), 1.0e-3);
		
		// test overlap
		p.clear();
		t2.translate(0.15, 0.0);
		Assertions.assertTrue(this.gjk.detect(seg, t1, tri, t2, p));
		Assertions.assertTrue(this.gjk.detect(seg, t1, tri, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.894, n.x, 1.0e-3);
		Assertions.assertEquals(0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.053, p.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(tri, t2, seg, t1, p));
		Assertions.assertTrue(this.gjk.detect(tri, t2, seg, t1));
		n = p.getNormal();
		Assertions.assertEquals(-0.894, n.x, 1.0e-3);
		Assertions.assertEquals(-0.447, n.y, 1.0e-3);
		Assertions.assertEquals(0.053, p.getDepth(), 1.0e-3);
		
		// test AABB overlap
		p.clear();
		t2.translate(0.0, 0.2);
		Assertions.assertFalse(this.gjk.detect(seg, t1, tri, t2, p));
		Assertions.assertFalse(this.gjk.detect(seg, t1, tri, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(tri, t2, seg, t1, p));
		Assertions.assertFalse(this.gjk.detect(tri, t2, seg, t1));
		
		// test no overlap
		p.clear();
		t2.translate(0.0, 0.5);
		Assertions.assertFalse(this.gjk.detect(seg, t1, tri, t2, p));
		Assertions.assertFalse(this.gjk.detect(seg, t1, tri, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(tri, t2, seg, t1, p));
		Assertions.assertFalse(this.gjk.detect(tri, t2, seg, t1));
	}
	
	/**
	 * Tests the {@link Gjk} distance method.
	 */
	@Test
	public void gjkDistance() {
		Separation s = new Separation();
		
		Transform t1 = new Transform();
		Transform t2 = new Transform();
		
		Vector2 n, p1, p2;
		
		// test containment
		Assertions.assertFalse(this.gjk.distance(seg, t1, tri, t2, s));
		
		// try reversing the shapes
		s.clear();
		Assertions.assertFalse(this.gjk.distance(tri, t2, seg, t1, s));
		
		// test overlap
		s.clear();
		t2.translate(0.15, 0.0);
		Assertions.assertFalse(this.gjk.distance(seg, t1, tri, t2, s));
		
		// try reversing the shapes
		s.clear();
		Assertions.assertFalse(this.gjk.distance(tri, t2, seg, t1, s));
		
		// test AABB overlap
		s.clear();
		t2.translate(0.0, 0.2);
		Assertions.assertTrue(this.gjk.distance(seg, t1, tri, t2, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.056, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(0.707, n.x, 1.0e-3);
		Assertions.assertEquals(0.707, n.y, 1.0e-3);
		Assertions.assertEquals(-0.040, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.060, p1.y, 1.0e-3);
		Assertions.assertEquals(0.000, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.019, p2.y, 1.0e-3);
		
		// try reversing the shapes
		s.clear();
		Assertions.assertTrue(this.gjk.distance(tri, t2, seg, t1, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.056, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.707, n.x, 1.0e-3);
		Assertions.assertEquals(-0.707, n.y, 1.0e-3);
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.019, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.040, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.060, p2.y, 1.0e-3);
		
		// test no overlap
		s.clear();
		t2.translate(0.0, 0.5);
		Assertions.assertTrue(this.gjk.distance(seg, t1, tri, t2, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.410, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(0.707, n.x, 1.0e-3);
		Assertions.assertEquals(0.707, n.y, 1.0e-3);
		Assertions.assertEquals(-0.290, p1.x, 1.0e-3);
		Assertions.assertEquals(0.190, p1.y, 1.0e-3);
		Assertions.assertEquals(0.000, p2.x, 1.0e-3);
		Assertions.assertEquals(0.480, p2.y, 1.0e-3);
		
		// try reversing the shapes
		s.clear();
		Assertions.assertTrue(this.gjk.distance(tri, t2, seg, t1, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.410, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.707, n.x, 1.0e-3);
		Assertions.assertEquals(-0.707, n.y, 1.0e-3);
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(0.480, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.290, p2.x, 1.0e-3);
		Assertions.assertEquals(0.190, p2.y, 1.0e-3);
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
		this.gjk.detect(seg, t1, tri, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t1, tri, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(tri, t2, seg, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, tri, t2, seg, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// test containment sat
		p.clear();
		m.clear();
		this.sat.detect(seg, t1, tri, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t1, tri, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.sat.detect(tri, t2, seg, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, tri, t2, seg, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		t2.translate(0.15, 0.0);
		
		// test overlap gjk
		p.clear();
		m.clear();
		this.gjk.detect(seg, t1, tri, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t1, tri, t2, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.100, p1.y, 1.0e-3);
		Assertions.assertEquals(0.053, mp.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(tri, t2, seg, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, tri, t2, seg, t1, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.100, p1.y, 1.0e-3);
		Assertions.assertEquals(0.053, mp.getDepth(), 1.0e-3);
		
		// test overlap sat
		p.clear();
		m.clear();
		this.sat.detect(seg, t1, tri, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t1, tri, t2, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.100, p1.y, 1.0e-3);
		Assertions.assertEquals(0.053, mp.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.sat.detect(tri, t2, seg, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, tri, t2, seg, t1, m));
		Assertions.assertEquals(1, m.getPoints().size());
		mp = m.getPoints().get(0);
		p1 = mp.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.100, p1.y, 1.0e-3);
		Assertions.assertEquals(0.053, mp.getDepth(), 1.0e-3);
	}
}
