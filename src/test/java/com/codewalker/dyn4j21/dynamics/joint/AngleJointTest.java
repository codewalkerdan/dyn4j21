/*
 * Copyright (c) 2010-2026 William Bittle  http://www.dyn4j.org/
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
 * Test case for the {@link AngleJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 2.2.2
 */
public class AngleJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation of an angle joint.
	 */
	@Test
	public void create() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		Assertions.assertEquals(0.0, aj.getAngularTranslation());
		Assertions.assertEquals(1.0, aj.getRatio());
		
		Assertions.assertEquals(0.0, aj.getLimitsReferenceAngle());
		Assertions.assertEquals(0.0, aj.getLowerLimit());
		Assertions.assertEquals(0.0, aj.getUpperLimit());
		
		Assertions.assertEquals(b1, aj.getBody1());
		Assertions.assertEquals(b2, aj.getBody2());
		
		Assertions.assertEquals(null, aj.getOwner());
		Assertions.assertEquals(null, aj.getUserData());
		Assertions.assertEquals(b2, aj.getOtherBody(b1));
		
		Assertions.assertEquals(false, aj.isCollisionAllowed());
		Assertions.assertEquals(true, aj.isLimitsEnabled());
		
		Assertions.assertNotNull(aj.toString());
	}
	
	/**
	 * Tests the successful setting of the maximum angle.
	 */
	@Test
	public void setUpperLimitSuccess() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		aj.setUpperLimit(Math.toRadians(10));
		
		Assertions.assertEquals(Math.toRadians(10), aj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum angle.
	 */
	@Test
	public void setLowerLimit() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		aj.setLowerLimit(Math.toRadians(-10));
		
		Assertions.assertEquals(Math.toRadians(-10), aj.getLowerLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimits() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		aj.setLimits(Math.toRadians(-30), Math.toRadians(20));
		
		Assertions.assertEquals(Math.toRadians(-30), aj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(20), aj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimitsToSameValue() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		aj.setLimits(Math.toRadians(30));
		
		Assertions.assertEquals(Math.toRadians(30), aj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(30), aj.getUpperLimit(), 1e-6);
	}

	/**
	 * Tests the get/set for the reference angle.
	 */
	@Test
	public void setLimitsReferenceAngle() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		Assertions.assertEquals(0.0, aj.getLimitsReferenceAngle());
	
		aj.setLimitsReferenceAngle(Math.toRadians(30.0));
		
		Assertions.assertEquals(Math.toRadians(30.0), aj.getLimitsReferenceAngle());
	}

	/**
	 * Tests the get/set for the ratio.
	 */
	@Test
	public void setRatio() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		Assertions.assertEquals(1.0, aj.getRatio());
	
		aj.setRatio(1.5);
		
		Assertions.assertEquals(1.5, aj.getRatio());
		
		aj.setRatio(-1.0);
		
		Assertions.assertEquals(-1.0, aj.getRatio());
	}
	
	/**
	 * Tests the scenario where the ratio is zero.
	 */
	@Test
	public void setRatioZero() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		Assertions.assertThrows(IllegalArgumentException.class, () -> aj.setRatio(0.0));
	}

	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitEnabledSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		aj.setLimitsEnabled(false);
		Assertions.assertFalse(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		aj.setLimitsEnabled(false);
		Assertions.assertFalse(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		aj.setLimitsEnabled(true);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		aj.setLimitsEnabled(true);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		aj.setLimitsEnabled(false);
		Assertions.assertFalse(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to the same value.
	 */
	@Test
	public void setLimitsSameSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		aj.setLimits(defaultLowerLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		aj.setLimits(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		aj.setLowerLimit(-Math.PI);
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		aj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, aj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		aj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(-Math.PI);
		Assertions.assertFalse(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(-Math.PI, aj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to different values.
	 */
	@Test
	public void setLimitsDifferentSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		aj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		aj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		aj.setLowerLimit(-2*Math.PI);
		Assertions.assertEquals(-2*Math.PI, aj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		aj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, aj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		aj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimits(Math.PI, 2*Math.PI);
		Assertions.assertFalse(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, aj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the lower limit.
	 */
	@Test
	public void setLowerLimitSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the lower limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		aj.setLowerLimit(defaultLowerLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		aj.setLowerLimit(-Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// now disable the limit, and the lower limit should change
		// but the bodies should not wake
		aj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLowerLimit(-2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-2*Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the upper limit.
	 */
	@Test
	public void setUpperLimitSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the upper limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		aj.setUpperLimit(defaultUpperLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		aj.setUpperLimit(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// now disable the limit, and the upper limit should change
		// but the bodies should not wake
		aj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setUpperLimit(2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, aj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits and enabling them.
	 */
	@Test
	public void setLimitsEnabledSameSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// the limit should already be enabled and the value isn't changing
		// so the bodies should not wake
		aj.setLimitsEnabled(defaultLowerLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// the limit should already be enabled and the value is changing
		// so the bodies should wake
		aj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		aj.setLimitsEnabled(false);
		
		// the limit is not enabled but the value isn't changing
		// so the bodies should still wake
		aj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the limits to different values and enabling them.
	 */
	@Test
	public void setLimitsEnabledDifferentSleep() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		// by default the limit is enabled
		Assertions.assertTrue(aj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = aj.getLowerLimit();
		double defaultUpperLimit = aj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// and the limit is already enabled the bodies should remain asleep
		aj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, aj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, aj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		aj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		aj.setLowerLimit(-2*Math.PI);
		Assertions.assertEquals(-2*Math.PI, aj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		aj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, aj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
		
		// now disable the limit and make sure they wake
		// even though the limits don't change
		aj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		aj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(aj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, aj.getLowerLimit());
		Assertions.assertEquals(Math.PI, aj.getUpperLimit());
	}
	
	/**
	 * Tests the shift method (nothing should happen).
	 */
	@Test
	public void shift() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		Vector2 p1 = b1.getWorldCenter();
		Vector2 p2 = b2.getWorldCenter();
		
		aj.shift(new Vector2(1, 2));
		
		// there's nothing to check...
		Assertions.assertEquals(p1, b1.getWorldCenter());
		Assertions.assertEquals(p2, b2.getWorldCenter());
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		aj.setCollisionAllowed(true);
		aj.setLimits(2, 5);
		aj.setLimitsEnabled(true);
		aj.setOwner(new Object());
		aj.setRatio(0.5);
		aj.setUserData(new Object());
		
		AngleJoint<Body> ajc = aj.copy();
		
		Assertions.assertNotSame(aj, ajc);
		Assertions.assertNotSame(aj.bodies, ajc.bodies);
		Assertions.assertNotSame(aj.body1, ajc.body1);
		Assertions.assertNotSame(aj.body2, ajc.body2);
		Assertions.assertSame(ajc.body1, ajc.bodies.get(0));
		Assertions.assertSame(ajc.body2, ajc.bodies.get(1));
		Assertions.assertEquals(aj.bodies.size(), ajc.bodies.size());
		
		Assertions.assertNull(ajc.owner);
		Assertions.assertNull(ajc.userData);
		
		Assertions.assertEquals(aj.angle, ajc.angle);
		Assertions.assertEquals(aj.axialMass, ajc.axialMass);
		Assertions.assertEquals(aj.collisionAllowed, ajc.collisionAllowed);
		Assertions.assertEquals(aj.fixedRotation, ajc.fixedRotation);
		Assertions.assertEquals(aj.impulse, ajc.impulse);
		Assertions.assertEquals(aj.limitsEnabled, ajc.limitsEnabled);
		Assertions.assertEquals(aj.lowerLimitImpulse, ajc.lowerLimitImpulse);
		Assertions.assertEquals(aj.lowerLimit, ajc.lowerLimit);
		Assertions.assertEquals(aj.ratio, ajc.ratio);
		Assertions.assertEquals(aj.referenceAngle, ajc.referenceAngle);
		Assertions.assertEquals(aj.upperLimitImpulse, ajc.upperLimitImpulse);
		Assertions.assertEquals(aj.upperLimit, ajc.upperLimit);
		
		// test overriding the bodies
		ajc = aj.copy(b1, b2);
		
		Assertions.assertNotSame(aj, ajc);
		Assertions.assertNotSame(aj.bodies, ajc.bodies);
		Assertions.assertSame(aj.body1, ajc.body1);
		Assertions.assertSame(aj.body2, ajc.body2);
		Assertions.assertSame(ajc.body1, ajc.bodies.get(0));
		Assertions.assertSame(ajc.body2, ajc.bodies.get(1));
		Assertions.assertEquals(aj.bodies.size(), ajc.bodies.size());
		
		// test overriding body1
		ajc = aj.copy(b1, null);
		
		Assertions.assertNotSame(aj, ajc);
		Assertions.assertNotSame(aj.bodies, ajc.bodies);
		Assertions.assertSame(aj.body1, ajc.body1);
		Assertions.assertNotSame(aj.body2, ajc.body2);
		Assertions.assertSame(ajc.body1, ajc.bodies.get(0));
		Assertions.assertSame(ajc.body2, ajc.bodies.get(1));
		Assertions.assertEquals(aj.bodies.size(), ajc.bodies.size());

		// test overriding body2
		ajc = aj.copy(null, b2);
		
		Assertions.assertNotSame(aj, ajc);
		Assertions.assertNotSame(aj.bodies, ajc.bodies);
		Assertions.assertNotSame(aj.body1, ajc.body1);
		Assertions.assertSame(aj.body2, ajc.body2);
		Assertions.assertSame(ajc.body1, ajc.bodies.get(0));
		Assertions.assertSame(ajc.body2, ajc.bodies.get(1));
		Assertions.assertEquals(aj.bodies.size(), ajc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		AngleJoint<TestBody> aj = new AngleJoint<TestBody>(b1, b2);
		
		Assertions.assertThrows(ClassCastException.class, () -> aj.copy());
	}
}
