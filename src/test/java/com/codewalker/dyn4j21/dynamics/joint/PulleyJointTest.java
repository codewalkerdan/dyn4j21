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
package com.codewalker.dyn4j21.dynamics.joint;

import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Used to test the {@link PulleyJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 2.1.0
 */
public class PulleyJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 pa1 = new Vector2(-1.0, 1.0);
		Vector2 pa2 = new Vector2(1.0, 1.0);
		Vector2 a1 = new Vector2(-1.0, 0.0);
		Vector2 a2 = new Vector2(1.0, 0.0);
		
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, pa1, pa2, a1, a2);
		
		Assertions.assertEquals(pa1, pj.getPulleyAnchor1());
		Assertions.assertEquals(pa2, pj.getPulleyAnchor2());
		Assertions.assertNotSame(pa1, pj.getPulleyAnchor1());
		Assertions.assertNotSame(pa2, pj.getPulleyAnchor2());

		Assertions.assertEquals(a1, pj.getAnchor1());
		Assertions.assertEquals(a2, pj.getAnchor2());
		Assertions.assertNotSame(a1, pj.getAnchor1());
		Assertions.assertNotSame(a2, pj.getAnchor2());
		
		Assertions.assertEquals(pa1.distance(a1) + pa2.distance(a2), pj.getLength());
		Assertions.assertEquals(pa1.distance(a1), pj.getCurrentLength1());
		Assertions.assertEquals(pa2.distance(a2), pj.getCurrentLength2());
		
		Assertions.assertEquals(1.0, pj.getRatio());
		
		Assertions.assertEquals(b1, pj.getBody1());
		Assertions.assertEquals(b2, pj.getBody2());
		
		Assertions.assertEquals(null, pj.getOwner());
		Assertions.assertEquals(null, pj.getUserData());
		Assertions.assertEquals(b2, pj.getOtherBody(b1));
		
		Assertions.assertEquals(false, pj.isCollisionAllowed());
		Assertions.assertEquals(false, pj.isSlackEnabled());
		
		Assertions.assertNotNull(pj.toString());
	}

	/**
	 * Tests the create method passing a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(null, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2()));
	}

	/**
	 * Tests the create method passing a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(b1, null, new Vector2(), new Vector2(), new Vector2(), new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor1() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(b1, b2, null, new Vector2(), new Vector2(), new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor2() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(b1, b2, new Vector2(), null, new Vector2(), new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor3() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), null, new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor4() {
		Assertions.assertThrows(NullPointerException.class, () -> new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), null));
	}
	
	/**
	 * Tests the create method passing the same body.
	 */
	@Test
	public void createWithSameBody() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new PulleyJoint<Body>(b1, b1, new Vector2(), new Vector2(), new Vector2(), new Vector2()));
	}
	
	/**
	 * Tests the setRatio method.
	 */
	@Test
	public void setRatio() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		pj.setRatio(2.0);
		Assertions.assertEquals(2.0, pj.getRatio());
	}
	
	/**
	 * Tests the setRatio method passing a negative value.
	 */
	@Test
	public void setRatioNegative() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setRatio(-1.0));
	}
	
	/**
	 * Tests the setRatio method passing a zero value.
	 */
	@Test
	public void setRatioZero() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setRatio(0.0));
	}
	
	/**
	 * Tests the setRatio method wrt. sleeping.
	 */
	@Test
	public void setRatioSleep() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		double ratio = pj.getRatio();
		Assertions.assertEquals(1.0, ratio);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setRatio(ratio);
		Assertions.assertEquals(ratio, pj.getRatio());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		pj.setRatio(2.0);
		Assertions.assertEquals(2.0, pj.getRatio());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the setSlackEnabled method.
	 */
	@Test
	public void setSlackEnabled() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		Assertions.assertFalse(pj.isSlackEnabled());
		
		pj.setSlackEnabled(true);
		Assertions.assertTrue(pj.isSlackEnabled());
		
		pj.setSlackEnabled(false);
		Assertions.assertFalse(pj.isSlackEnabled());
	}
	
	/**
	 * Tests the setLength method.
	 */
	@Test
	public void setLength() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		pj.setLength(2.0);
		Assertions.assertEquals(2.0, pj.getLength());
	}
	
	/**
	 * Tests the setLength method passing a negative value.
	 */
	@Test
	public void setLengthNegative() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setLength(-1.0));
	}
	
	/**
	 * Tests the setRatio method wrt. sleeping.
	 */
	@Test
	public void setLengthSleep() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(), new Vector2(), new Vector2(), new Vector2());
		
		double length = pj.getLength();
		Assertions.assertEquals(0.0, length);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLength(length);
		Assertions.assertEquals(length, pj.getLength());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		pj.setLength(2.0);
		Assertions.assertEquals(2.0, pj.getLength());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the shiftCoordinates method.
	 * @since 3.1.0
	 */
	@Test
	public void shiftCoordinates() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(1.0, 0.0), new Vector2(-1.0, 1.0), new Vector2(), new Vector2());
		
		pj.shift(new Vector2(-1.0, 2.0));
		
		Assertions.assertEquals( 0.0, pj.getPulleyAnchor1().x, 1.0e-3);
		Assertions.assertEquals( 2.0, pj.getPulleyAnchor1().y, 1.0e-3);
		Assertions.assertEquals(-2.0, pj.getPulleyAnchor2().x, 1.0e-3);
		Assertions.assertEquals( 3.0, pj.getPulleyAnchor2().y, 1.0e-3);
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(1.0, 0.0), new Vector2(-1.0, 0.0), new Vector2(1.0, -1.0), new Vector2(-1.0, -1.0));
		pj.setCollisionAllowed(true);
		pj.setLength(5);
		pj.setRatio(0.4);
		pj.setSlackEnabled(true);
		pj.setOwner(new Object());
		pj.setUserData(new Object());
		pj.impulse = 9;
		pj.invK = 1;
		pj.n1.set(1, 2);
		pj.n2.set(4, 5);
		pj.overLength = true;
		
		PulleyJoint<Body> pjc = pj.copy();
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body1, pjc.body1);
		Assertions.assertNotSame(pj.body2, pjc.body2);
		Assertions.assertNotSame(pj.localAnchor1, pjc.localAnchor1);
		Assertions.assertNotSame(pj.localAnchor2, pjc.localAnchor2);
		Assertions.assertNotSame(pj.n1, pjc.n1);
		Assertions.assertNotSame(pj.n2, pjc.n2);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		Assertions.assertEquals(pj.pulleyAnchor1.x, pjc.pulleyAnchor1.x);
		Assertions.assertEquals(pj.pulleyAnchor1.y, pjc.pulleyAnchor1.y);
		Assertions.assertEquals(pj.pulleyAnchor2.x, pjc.pulleyAnchor2.x);
		Assertions.assertEquals(pj.pulleyAnchor2.y, pjc.pulleyAnchor2.y);
		Assertions.assertEquals(pj.localAnchor1.x, pjc.localAnchor1.x);
		Assertions.assertEquals(pj.localAnchor1.y, pjc.localAnchor1.y);
		Assertions.assertEquals(pj.localAnchor2.x, pjc.localAnchor2.x);
		Assertions.assertEquals(pj.localAnchor2.y, pjc.localAnchor2.y);
		Assertions.assertEquals(pj.n1.x, pjc.n1.x);
		Assertions.assertEquals(pj.n1.y, pjc.n1.y);
		Assertions.assertEquals(pj.n2.x, pjc.n2.x);
		Assertions.assertEquals(pj.n2.y, pjc.n2.y);
		
		Assertions.assertNull(pjc.owner);
		Assertions.assertNull(pjc.userData);
		
		Assertions.assertEquals(pj.collisionAllowed, pjc.collisionAllowed);
		Assertions.assertEquals(pj.impulse, pjc.impulse);
		Assertions.assertEquals(pj.invK, pjc.invK);
		Assertions.assertEquals(pj.length, pjc.length);
		Assertions.assertEquals(pj.overLength, pjc.overLength);
		Assertions.assertEquals(pj.ratio, pjc.ratio);
		Assertions.assertEquals(pj.slackEnabled, pjc.slackEnabled);
		
		// test overriding the bodies
		pjc = pj.copy(b1, b2);
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertSame(pj.body1, pjc.body1);
		Assertions.assertSame(pj.body2, pjc.body2);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		
		// test overriding body1
		pjc = pj.copy(b1, null);
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertSame(pj.body1, pjc.body1);
		Assertions.assertNotSame(pj.body2, pjc.body2);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());

		// test overriding body2
		pjc = pj.copy(null, b2);
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body1, pjc.body1);
		Assertions.assertSame(pj.body2, pjc.body2);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		PulleyJoint<Body> pj = new PulleyJoint<Body>(b1, b2, new Vector2(1.0, 0.0), new Vector2(-1.0, 1.0), new Vector2(), new Vector2());
		
		Assertions.assertThrows(ClassCastException.class, () -> pj.copy());
	}
}
