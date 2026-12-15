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
 * Used to test the {@link PinJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class PinJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 p = new Vector2(1.0, -1.0);
		PinJoint<Body> pj = new PinJoint<Body>(b1, p);
		
		Assertions.assertEquals(p, pj.getAnchor());
		Assertions.assertNotSame(p, pj.getAnchor());
		
		Assertions.assertEquals(0.3, pj.getSpringDampingRatio());
		Assertions.assertEquals(8.0, pj.getSpringFrequency());
		Assertions.assertEquals(1000.0, pj.getMaximumSpringForce());
		Assertions.assertTrue(pj.isSpringDamperEnabled());
		Assertions.assertTrue(pj.isSpringEnabled());
		Assertions.assertTrue(pj.isMaximumSpringForceEnabled());
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
		
		Assertions.assertEquals(b1, pj.getBody());
		
		Assertions.assertEquals(null, pj.getOwner());
		Assertions.assertEquals(null, pj.getUserData());
		
		Assertions.assertEquals(false, pj.isCollisionAllowed());
		Assertions.assertEquals(p, pj.getTarget());
		
		Assertions.assertNotNull(pj.toString());
	}
	
	/**
	 * Tests the create method passing a null body.
	 */
	@Test
	public void createWithNullBody() {
		Assertions.assertThrows(NullPointerException.class, () -> new PinJoint<Body>(null, new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null target point.
	 */
	@Test
	public void createWithNullTarget() {
		Assertions.assertThrows(NullPointerException.class, () -> new PinJoint<Body>(b1, null));
	}
	
	/**
	 * Tests setting a valid target.
	 */
	@Test
	public void setTarget() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		Vector2 v1 = new Vector2();
		pj.setTarget(v1);
		Assertions.assertTrue(v1.equals(pj.getTarget()));
		
		Vector2 v2 = new Vector2(2.0, 1.032);
		pj.setTarget(v2);
		Assertions.assertTrue(v2.equals(pj.getTarget()));
	}
	
	/**
	 * Tests setting a null target.
	 */
	@Test
	public void setNullTarget() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(NullPointerException.class, () -> pj.setTarget(null));
	}
	

	/**
	 * Tests the isSpringEnabled method.
	 */
	@Test
	public void isSpringEnabled() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertTrue(pj.isSpringEnabled());
		
		pj.setSpringEnabled(false);
		
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringFrequency(1.0);
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringFrequency(100.0);
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringEnabled(true);
		Assertions.assertTrue(pj.isSpringEnabled());
		
		pj.setSpringEnabled(false);
		Assertions.assertFalse(pj.isSpringEnabled());
	}

	/**
	 * Tests the isSpringDamperEnabled method.
	 */
	@Test
	public void isSpringDamperEnabled() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertTrue(pj.isSpringEnabled());
		Assertions.assertTrue(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(false);
		
		Assertions.assertFalse(pj.isSpringEnabled());
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringFrequency(1.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringFrequency(100.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringDampingRatio(0.4);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringDampingRatio(1.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(true);
		Assertions.assertTrue(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(true);
		pj.setSpringDamperEnabled(true);
		Assertions.assertTrue(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(true);
		pj.setSpringDamperEnabled(false);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
	}
	
	/**
	 * Tests valid damping ratio values.
	 */
	@Test
	public void setSpringDampingRatio() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		pj.setSpringDampingRatio(0.0);
		Assertions.assertEquals(0.0, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(0.001);
		Assertions.assertEquals(0.001, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(1.0);
		Assertions.assertEquals(1.0, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(0.2);
		Assertions.assertEquals(0.2, pj.getSpringDampingRatio());

		pj.setSpringEnabled(false);
		
		this.b1.setAtRest(true);
		
		// this won't wake them because its not enabled
		pj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		pj.setSpringDamperEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());

		// enable the spring
		pj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		pj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// this should wake them
		pj.setSpringDampingRatio(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
	}
	
	/**
	 * Tests a negative damping ratio value.
	 */
	@Test
	public void setNegativeDampingRatio() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringDampingRatio(-1.0));
	}
	
	/**
	 * Tests a greater than one damping ratio value.
	 */
	@Test
	public void setDampingRatioGreaterThan1() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringDampingRatio(2.0));
	}
	
	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringFrequency() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		pj.setSpringFrequency(0.0);
		Assertions.assertEquals(0.0, pj.getSpringFrequency());
		
		pj.setSpringFrequency(0.001);
		Assertions.assertEquals(0.001, pj.getSpringFrequency());
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
		
		pj.setSpringFrequency(1.0);
		Assertions.assertEquals(1.0, pj.getSpringFrequency());
		
		pj.setSpringFrequency(29.0);
		Assertions.assertEquals(29.0, pj.getSpringFrequency());
		
		// at rest testing
		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(false);
		this.b1.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		pj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// enabling the spring should wake the bodies
		pj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());

		this.b1.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		pj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// the frequency is changing, they should wake
		pj.setSpringFrequency(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		
		this.b1.setAtRest(true);

		// this should wake the bodies
		pj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
	}
	
	/**
	 * Tests the spring mode changing.
	 */
	@Test
	public void setSpringMode() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		// test mode swapping
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
		pj.setSpringStiffness(0.3);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, pj.getSpringMode());
		pj.setSpringFrequency(0.5);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
	}
	
	/**
	 * Tests a negative stiffness value.
	 */
	@Test
	public void setSpringStiffnessNegative() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringStiffness(-0.3));
	}

	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringStiffness() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		pj.setSpringStiffness(0.0);
		Assertions.assertEquals(0.0, pj.getSpringStiffness());
		
		pj.setSpringStiffness(0.001);
		Assertions.assertEquals(0.001, pj.getSpringStiffness());
		
		pj.setSpringStiffness(1.0);
		Assertions.assertEquals(1.0, pj.getSpringStiffness());
		
		pj.setSpringStiffness(29.0);
		Assertions.assertEquals(29.0, pj.getSpringStiffness());
		
		// at rest testing
		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(false);
		
		this.b1.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		pj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// enabling the spring should wake the bodies
		pj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());

		this.b1.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		pj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// the frequency is changing, they should wake
		pj.setSpringStiffness(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		
		this.b1.setAtRest(true);
		
		// this should wake the bodies
		pj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
	}
	
	/**
	 * Tests a negative frequency value.
	 */
	@Test
	public void setSpringFrequencyNegative() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringFrequency(-0.3));
	}

	/**
	 * Tests setting a negative maximum force.
	 */
	@Test
	public void setSpringMaximumForceNegative() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setMaximumSpringForce(-1.0));
	}
	
	/**
	 * Tests setting the maximum force.
	 */
	@Test
	public void setSpringMaximumForce() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		pj.setMaximumSpringForce(0.0);
		Assertions.assertEquals(0.0, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(0.001);
		Assertions.assertEquals(0.001, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(1.0);
		Assertions.assertEquals(1.0, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(1000);
		Assertions.assertEquals(1000.0, pj.getMaximumSpringForce());

		pj.setSpringEnabled(false);
		
		this.b1.setAtRest(true);
		
		// this won't wake them because its not enabled
		pj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		pj.setMaximumSpringForceEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());

		// enable the spring
		pj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		pj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		
		// this should wake them
		pj.setMaximumSpringForce(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		
		this.b1.setAtRest(true);
		
		// this should wake them
		pj.setMaximumSpringForceEnabled(false);
		Assertions.assertFalse(this.b1.isAtRest());
	}

	/**
	 * Tests spring stiffness/frequency calculations
	 */
	@Test
	public void computeSpringStiffnessFrequency() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		pj.setSpringEnabled(true);
		pj.setSpringDamperEnabled(true);
		pj.setSpringFrequency(8.0);
		pj.setSpringDampingRatio(0.5);
		
		pj.updateSpringCoefficients();
		
		Assertions.assertEquals(8.0, pj.springFrequency);
		Assertions.assertEquals(0.5, pj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
		Assertions.assertEquals(7937.606, pj.springStiffness, 1e-3);
		
		pj.setSpringStiffness(1000.0);
		pj.updateSpringCoefficients();
		
		Assertions.assertEquals(2.839, pj.springFrequency, 1e-3);
		Assertions.assertEquals(0.5, pj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, pj.getSpringMode());
		Assertions.assertEquals(1000.0, pj.springStiffness, 1e-3);
	}
	
	/**
	 * Tests the shift method.
	 * @since 3.1.0
	 */
	@Test
	public void shiftCoordinates() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		pj.setTarget(new Vector2(1.0, -1.0));
		
		pj.shift(new Vector2(-1.0, 2.0));
		
		Assertions.assertEquals(0.0, pj.getTarget().x, 1.0e-3);
		Assertions.assertEquals(1.0, pj.getTarget().y, 1.0e-3);
	}
	
	/**
	 * Tests the body's sleep state when changing the target.
	 */
	@Test
	public void setTargetSleep() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		
		Vector2 defaultTarget = pj.getTarget();
		
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertTrue(defaultTarget.equals(pj.getTarget()));
		
		b1.setAtRest(true);
		
		// set the target to the same value
		pj.setTarget(defaultTarget);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(defaultTarget.equals(pj.getTarget()));
		
		// set the target to a different value and make
		// sure the bodies are awakened
		Vector2 target = new Vector2(1.0, 1.0);
		pj.setTarget(target);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertTrue(target.equals(pj.getTarget()));
		
		// set the target to the same value
		b1.setAtRest(true);
		pj.setTarget(target);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(target.equals(pj.getTarget()));
	}
	
	/**
	 * Tests get/set of the correction factor.
	 */
	@Test
	public void getSetCorrectionFactor() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertEquals(0.3, pj.getCorrectionFactor());
		
		pj.setCorrectionFactor(0.0);
		Assertions.assertEquals(0.0, pj.getCorrectionFactor());
		
		pj.setCorrectionFactor(0.3);
		Assertions.assertEquals(0.3, pj.getCorrectionFactor());
		
		pj.setCorrectionFactor(1.0);
		Assertions.assertEquals(1.0, pj.getCorrectionFactor());
	}

	/**
	 * Tests a negative correction factor.
	 */
	@Test
	public void setNegativeCorrectionFactor() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setCorrectionFactor(-1.0));
	}
	
	/**
	 * Tests a correction factor greater than 1.
	 */
	@Test
	public void setGreaterThan1CorrectionFactor() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setCorrectionFactor(5.0));
	}

	/**
	 * Tests a correction factor greater than 1.
	 */
	@Test
	public void setLessThanZeroCorrectionMaximumForce() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setMaximumCorrectionForce(-1.0));
	}

	/**
	 * Tests get/set of the correction maximum force.
	 */
	@Test
	public void getSetCorrectionMaximumForce() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2());
		Assertions.assertEquals(1000.0, pj.getMaximumCorrectionForce());
		
		pj.setMaximumCorrectionForce(0.0);
		Assertions.assertEquals(0.0, pj.getMaximumCorrectionForce());
		
		pj.setMaximumCorrectionForce(0.3);
		Assertions.assertEquals(0.3, pj.getMaximumCorrectionForce());
		
		pj.setMaximumCorrectionForce(100.0);
		Assertions.assertEquals(100.0, pj.getMaximumCorrectionForce());
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		PinJoint<Body> pj = new PinJoint<Body>(b1, new Vector2(5, 7));
		pj.setCollisionAllowed(true);
		pj.setOwner(new Object());
		pj.setUserData(new Object());
		pj.setMaximumSpringForce(3);
		pj.setMaximumSpringForceEnabled(true);
		pj.setSpringDamperEnabled(true);
		pj.setSpringDampingRatio(0.5);
		pj.setSpringEnabled(true);
		pj.setSpringFrequency(1.0);
		pj.setCorrectionFactor(0.5);
		pj.setMaximumCorrectionForce(4);
		pj.setTarget(2, 3);
		pj.bias.set(2, 5);
		pj.damping = 1;
		pj.gamma = 4;
		pj.impulse.set(3, 5);
		pj.K.m00 = 1;
		pj.K.m01 = 2;
		pj.K.m10 = 3;
		pj.K.m11 = 4;
		pj.linearError.set(2, 6);
		pj.r.set(3, 2);
		
		PinJoint<Body> pjc = pj.copy();
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body, pjc.body);
		Assertions.assertNotSame(pj.localAnchor, pjc.localAnchor);
		Assertions.assertNotSame(pj.bias, pjc.bias);
		Assertions.assertNotSame(pj.impulse, pjc.impulse);
		Assertions.assertNotSame(pj.K, pjc.K);
		Assertions.assertNotSame(pj.linearError, pjc.linearError);
		Assertions.assertNotSame(pj.r, pjc.r);
		Assertions.assertNotSame(pj.target, pjc.target);
		Assertions.assertSame(pjc.body, pjc.bodies.get(0));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		Assertions.assertEquals(pj.localAnchor.x, pjc.localAnchor.x);
		Assertions.assertEquals(pj.localAnchor.y, pjc.localAnchor.y);
		Assertions.assertEquals(pj.target.x, pjc.target.x);
		Assertions.assertEquals(pj.target.y, pjc.target.y);
		Assertions.assertEquals(pj.K.m00, pjc.K.m00);
		Assertions.assertEquals(pj.K.m01, pjc.K.m01);
		Assertions.assertEquals(pj.K.m10, pjc.K.m10);
		Assertions.assertEquals(pj.K.m11, pjc.K.m11);
		Assertions.assertEquals(pj.bias.x, pjc.bias.x);
		Assertions.assertEquals(pj.bias.y, pjc.bias.y);
		Assertions.assertEquals(pj.impulse.x, pjc.impulse.x);
		Assertions.assertEquals(pj.impulse.y, pjc.impulse.y);
		Assertions.assertEquals(pj.linearError.x, pjc.linearError.x);
		Assertions.assertEquals(pj.linearError.y, pjc.linearError.y);
		Assertions.assertEquals(pj.r.x, pjc.r.x);
		Assertions.assertEquals(pj.r.y, pjc.r.y);
		
		Assertions.assertNull(pjc.owner);
		Assertions.assertNull(pjc.userData);
		
		Assertions.assertEquals(pj.collisionAllowed, pjc.collisionAllowed);
		Assertions.assertEquals(pj.correctionFactor, pjc.correctionFactor);
		Assertions.assertEquals(pj.correctionMaximumForce, pjc.correctionMaximumForce);
		Assertions.assertEquals(pj.damping, pjc.damping);
		Assertions.assertEquals(pj.gamma, pjc.gamma);
		Assertions.assertEquals(pj.springDamperEnabled, pjc.springDamperEnabled);
		Assertions.assertEquals(pj.springDampingRatio, pjc.springDampingRatio);
		Assertions.assertEquals(pj.springEnabled, pjc.springEnabled);
		Assertions.assertEquals(pj.springFrequency, pjc.springFrequency);
		Assertions.assertEquals(pj.springMaximumForce, pjc.springMaximumForce);
		Assertions.assertEquals(pj.springMaximumForceEnabled, pjc.springMaximumForceEnabled);
		Assertions.assertEquals(pj.springMode, pjc.springMode);
		Assertions.assertEquals(pj.springStiffness, pjc.springStiffness);
		
		// test overriding the body
		pjc = pj.copy(b1);
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertSame(pj.body, pjc.body);
		Assertions.assertSame(pjc.body, pjc.bodies.get(0));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		
		// test not overriding the body
		pjc = pj.copy(null);
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body, pjc.body);
		Assertions.assertSame(pjc.body, pjc.bodies.get(0));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		DistanceJoint<Body> dj = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertThrows(ClassCastException.class, () -> dj.copy());
	}
}
