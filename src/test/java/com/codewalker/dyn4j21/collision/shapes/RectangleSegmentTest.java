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
import com.codewalker.dyn4j21.geometry.Rectangle;
import com.codewalker.dyn4j21.geometry.Segment;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for {@link Rectangle} - {@link Segment} collision detection.
 * @author William Bittle
 * @version 4.2.1
 * @since 1.0.0
 */
public class RectangleSegmentTest extends AbstractNarrowphaseShapeTest {
	
	/** The test {@link Rectangle} */
	private Rectangle rect;
	
	/** The test {@link Segment} */
	private Segment seg;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.rect = new Rectangle(1.0, 1.0);
		this.seg = new Segment(new Vector2(0.1, -0.3), new Vector2(-0.8, 0.2));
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
		Assertions.assertTrue(this.sat.detect(rect, t1, seg, t2, p));
		Assertions.assertTrue(this.sat.detect(rect, t1, seg, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.466, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.sat.detect(seg, t2, rect, t1, p));
		Assertions.assertTrue(this.sat.detect(seg, t2, rect, t1));
		n = p.getNormal();
		Assertions.assertEquals(0.466, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		
		// test overlap
		p.clear();
		t1.translate(-0.5, 0.0);
		Assertions.assertTrue(this.sat.detect(rect, t1, seg, t2, p));
		Assertions.assertTrue(this.sat.detect(rect, t1, seg, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.650, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.sat.detect(seg, t2, rect, t1, p));
		Assertions.assertTrue(this.sat.detect(seg, t2, rect, t1));
		n = p.getNormal();
		Assertions.assertEquals(0.650, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		
		// test AABB overlap
		p.clear();
		t1.translate(-0.3, -0.7);
		Assertions.assertFalse(this.sat.detect(rect, t1, seg, t2, p));
		Assertions.assertFalse(this.sat.detect(rect, t1, seg, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.sat.detect(seg, t2, rect, t1, p));
		Assertions.assertFalse(this.sat.detect(seg, t2, rect, t1));
		
		// test no overlap
		p.clear();
		t1.translate(0.0, -0.3);
		Assertions.assertFalse(this.sat.detect(rect, t1, seg, t2, p));
		Assertions.assertFalse(this.sat.detect(rect, t1, seg, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.sat.detect(seg, t2, rect, t1, p));
		Assertions.assertFalse(this.sat.detect(seg, t2, rect, t1));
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
		Assertions.assertTrue(this.gjk.detect(rect, t1, seg, t2, p));
		Assertions.assertTrue(this.gjk.detect(rect, t1, seg, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.466, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(seg, t2, rect, t1, p));
		Assertions.assertTrue(this.gjk.detect(seg, t2, rect, t1));
		n = p.getNormal();
		Assertions.assertEquals(0.466, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		
		// test overlap
		p.clear();
		t1.translate(-0.5, 0.0);
		Assertions.assertTrue(this.gjk.detect(rect, t1, seg, t2, p));
		Assertions.assertTrue(this.gjk.detect(rect, t1, seg, t2));
		n = p.getNormal();
		Assertions.assertEquals(0.650, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		Assertions.assertTrue(this.gjk.detect(seg, t2, rect, t1, p));
		Assertions.assertTrue(this.gjk.detect(seg, t2, rect, t1));
		n = p.getNormal();
		Assertions.assertEquals(0.650, p.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		
		// test AABB overlap
		p.clear();
		t1.translate(-0.3, -0.7);
		Assertions.assertFalse(this.gjk.detect(rect, t1, seg, t2, p));
		Assertions.assertFalse(this.gjk.detect(rect, t1, seg, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(seg, t2, rect, t1, p));
		Assertions.assertFalse(this.gjk.detect(seg, t2, rect, t1));
		
		// test no overlap
		p.clear();
		t1.translate(0.0, -0.3);
		Assertions.assertFalse(this.gjk.detect(rect, t1, seg, t2, p));
		Assertions.assertFalse(this.gjk.detect(rect, t1, seg, t2));
		
		// try reversing the shapes
		p.clear();
		Assertions.assertFalse(this.gjk.detect(seg, t2, rect, t1, p));
		Assertions.assertFalse(this.gjk.detect(seg, t2, rect, t1));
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
		Assertions.assertFalse(this.gjk.distance(rect, t1, seg, t2, s));
		
		// try reversing the shapes
		s.clear();
		Assertions.assertFalse(this.gjk.distance(seg, t2, rect, t1, s));
		
		// test overlap
		s.clear();
		t1.translate(-0.5, 0.0);
		Assertions.assertFalse(this.gjk.distance(rect, t1, seg, t2, s));
		
		// try reversing the shapes
		s.clear();
		Assertions.assertFalse(this.gjk.distance(seg, t2, rect, t1, s));
		
		// test AABB overlap
		s.clear();
		t1.translate(-0.3, -0.7);
		Assertions.assertTrue(this.gjk.distance(rect, t1, seg, t2, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.106, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		Assertions.assertEquals(-0.300, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.200, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.248, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.106, p2.y, 1.0e-3);
		
		// try reversing the shapes
		s.clear();
		Assertions.assertTrue(this.gjk.distance(seg, t2, rect, t1, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.106, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		Assertions.assertEquals(-0.248, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.106, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.300, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.200, p2.y, 1.0e-3);
		
		// test no overlap
		s.clear();
		t1.translate(0.0, -0.3);
		Assertions.assertTrue(this.gjk.distance(rect, t1, seg, t2, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.369, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(0.485, n.x, 1.0e-3);
		Assertions.assertEquals(0.874, n.y, 1.0e-3);
		Assertions.assertEquals(-0.300, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.500, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.120, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.177, p2.y, 1.0e-3);
		
		// try reversing the shapes
		s.clear();
		Assertions.assertTrue(this.gjk.distance(seg, t2, rect, t1, s));
		n = s.getNormal();
		p1 = s.getPoint1();
		p2 = s.getPoint2();
		Assertions.assertEquals(0.369, s.getDistance(), 1.0e-3);
		Assertions.assertEquals(-0.485, n.x, 1.0e-3);
		Assertions.assertEquals(-0.874, n.y, 1.0e-3);
		Assertions.assertEquals(-0.120, p1.x, 1.0e-3);
		Assertions.assertEquals(-0.177, p1.y, 1.0e-3);
		Assertions.assertEquals(-0.300, p2.x, 1.0e-3);
		Assertions.assertEquals(-0.500, p2.y, 1.0e-3);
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
		
		ManifoldPoint mp1, mp2;
		Vector2 p1, p2;
		
		// test containment gjk
		this.gjk.detect(rect, t1, seg, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, rect, t1, seg, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(seg, t2, rect, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t2, rect, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// test containment sat
		p.clear();
		m.clear();
		this.sat.detect(rect, t1, seg, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, rect, t1, seg, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.sat.detect(seg, t2, rect, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t2, rect, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		
		t1.translate(-0.5, 0.0);
		
		// test overlap gjk
		p.clear();
		m.clear();
		this.gjk.detect(rect, t1, seg, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, rect, t1, seg, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		mp1 = m.getPoints().get(0);
		mp2 = m.getPoints().get(1);
		p1 = mp1.getPoint();
		p2 = mp2.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(0.500, p1.y, 1.0e-3);
		Assertions.assertEquals(0.650, mp1.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.633, p2.x, 1.0e-3);
		Assertions.assertEquals(0.500, p2.y, 1.0e-3);
		Assertions.assertEquals(0.343, mp2.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.gjk.detect(seg, t2, rect, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t2, rect, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		mp1 = m.getPoints().get(0);
		mp2 = m.getPoints().get(1);
		p1 = mp1.getPoint();
		p2 = mp2.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(0.500, p1.y, 1.0e-3);
		Assertions.assertEquals(0.650, mp1.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.633, p2.x, 1.0e-3);
		Assertions.assertEquals(0.500, p2.y, 1.0e-3);
		Assertions.assertEquals(0.343, mp2.getDepth(), 1.0e-3);
		
		// test overlap sat
		p.clear();
		m.clear();
		this.sat.detect(rect, t1, seg, t2, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, rect, t1, seg, t2, m));
		Assertions.assertEquals(2, m.getPoints().size());
		mp1 = m.getPoints().get(0);
		mp2 = m.getPoints().get(1);
		p1 = mp1.getPoint();
		p2 = mp2.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(0.500, p1.y, 1.0e-3);
		Assertions.assertEquals(0.650, mp1.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.633, p2.x, 1.0e-3);
		Assertions.assertEquals(0.500, p2.y, 1.0e-3);
		Assertions.assertEquals(0.343, mp2.getDepth(), 1.0e-3);
		
		// try reversing the shapes
		p.clear();
		m.clear();
		this.sat.detect(seg, t2, rect, t1, p);
		Assertions.assertTrue(this.cmfs.getManifold(p, seg, t2, rect, t1, m));
		Assertions.assertEquals(2, m.getPoints().size());
		mp1 = m.getPoints().get(0);
		mp2 = m.getPoints().get(1);
		p1 = mp1.getPoint();
		p2 = mp2.getPoint();
		Assertions.assertEquals(0.000, p1.x, 1.0e-3);
		Assertions.assertEquals(0.500, p1.y, 1.0e-3);
		Assertions.assertEquals(0.650, mp1.getDepth(), 1.0e-3);
		Assertions.assertEquals(-0.633, p2.x, 1.0e-3);
		Assertions.assertEquals(0.500, p2.y, 1.0e-3);
		Assertions.assertEquals(0.343, mp2.getDepth(), 1.0e-3);
	}
}
