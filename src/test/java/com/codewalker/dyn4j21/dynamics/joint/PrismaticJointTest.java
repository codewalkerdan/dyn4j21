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
 * Used to test the {@link PrismaticJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class PrismaticJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 anchor = new Vector2();
		Vector2 axis = new Vector2(0.0, 1.0);
		
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, anchor, axis);
		
		Assertions.assertEquals(anchor, pj.getAnchor1());
		Assertions.assertEquals(anchor, pj.getAnchor2());
		Assertions.assertNotSame(anchor, pj.getAnchor1());
		Assertions.assertNotSame(anchor, pj.getAnchor2());
		Assertions.assertEquals(axis, pj.getAxis());
		Assertions.assertNotSame(axis, pj.getAxis());
		
		Assertions.assertEquals(1000.0, pj.getMaximumMotorForce());
		Assertions.assertEquals(0.0, pj.getMotorSpeed());
		
		Assertions.assertEquals(0.0, pj.getReferenceAngle());
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		Assertions.assertEquals(b1, pj.getBody1());
		Assertions.assertEquals(b2, pj.getBody2());
		
		Assertions.assertEquals(null, pj.getOwner());
		Assertions.assertEquals(null, pj.getUserData());
		Assertions.assertEquals(b2, pj.getOtherBody(b1));
		
		Assertions.assertEquals(false, pj.isCollisionAllowed());
		Assertions.assertEquals(false, pj.isLowerLimitEnabled());
		Assertions.assertEquals(false, pj.isUpperLimitEnabled());
		Assertions.assertEquals(false, pj.isMotorEnabled());
		Assertions.assertEquals(false, pj.isMaximumMotorForceEnabled());
		
		Assertions.assertNotNull(pj.toString());
	}
	
	/**
	 * Tests the create method passing a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new PrismaticJoint<Body>(null, b2, new Vector2(), new Vector2(0.0, 1.0)));
	}
	
	/**
	 * Tests the create method passing a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new PrismaticJoint<Body>(b1, null, new Vector2(), new Vector2(0.0, 1.0)));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor() {
		Assertions.assertThrows(NullPointerException.class, () -> new PrismaticJoint<Body>(b1, b2, null, new Vector2(0.0, 1.0)));
	}

	/**
	 * Tests the create method passing a null axis.
	 */
	@Test
	public void createWithNullAxis() {
		Assertions.assertThrows(NullPointerException.class, () -> new PrismaticJoint<Body>(b1, b2, new Vector2(), null));
	}
	
	/**
	 * Tests valid maximum force values.
	 */
	@Test
	public void setMotorMaximumForce() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setMaximumMotorForce(0.0);
		Assertions.assertEquals(0.0, pj.getMaximumMotorForce());
		
		pj.setMaximumMotorForce(10.0);
		Assertions.assertEquals(10.0, pj.getMaximumMotorForce());
		
		pj.setMaximumMotorForce(2548.0);
		Assertions.assertEquals(2548.0, pj.getMaximumMotorForce());
	}
	
	/**
	 * Tests a negative maximum force value.
	 */
	@Test
	public void setNegativeMaximumMotorForce() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setMaximumMotorForce(-2.0));
	}

	/**
	 * Tests the setting the maximum motor force wrt. sleeping.
	 */
	@Test
	public void setMotorMaximumForceSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertFalse(pj.isMotorEnabled());
		Assertions.assertEquals(1000.0, pj.getMaximumMotorForce());
		Assertions.assertFalse(pj.isMaximumMotorForceEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		pj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the max force
		pj.setMaximumMotorForce(1000.0);
		Assertions.assertEquals(1000.0, pj.getMaximumMotorForce());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the max force
		pj.setMaximumMotorForce(2.0);
		Assertions.assertEquals(2.0, pj.getMaximumMotorForce());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		pj.setMaximumMotorForceEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// change the max force
		pj.setMaximumMotorForce(2.0);
		Assertions.assertEquals(2.0, pj.getMaximumMotorForce());
		Assertions.assertTrue(pj.isMaximumMotorForceEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the max force
		pj.setMaximumMotorForce(4.0);
		Assertions.assertEquals(4.0, pj.getMaximumMotorForce());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		pj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setMaximumMotorForce(1.0);
		Assertions.assertEquals(1.0, pj.getMaximumMotorForce());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the enabling of the motor.
	 */
	@Test
	public void setMotorEnabled() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertFalse(pj.isMotorEnabled());
		
		pj.setMotorEnabled(true);
		Assertions.assertTrue(pj.isMotorEnabled());
		
		pj.setMotorEnabled(false);
		Assertions.assertFalse(pj.isMotorEnabled());
	}
	
	/**
	 * Tests the enabling of the motor wrt sleeping.
	 */
	@Test
	public void setMotorEnabledSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertFalse(pj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// disable the motor
		pj.setMotorEnabled(false);
		Assertions.assertFalse(pj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// enable the motor
		pj.setMotorEnabled(true);
		Assertions.assertTrue(pj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// set the motor to enabled again
		b1.setAtRest(true);
		b2.setAtRest(true);
		pj.setMotorEnabled(true);
		Assertions.assertTrue(pj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());		
		
		pj.setMotorEnabled(false);
		Assertions.assertFalse(pj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}

	/**
	 * Tests the setting the motor speed.
	 */
	@Test
	public void setMotorSpeed() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getMotorSpeed());
		
		pj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, pj.getMotorSpeed());
		
		pj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, pj.getMotorSpeed());
		
		pj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, pj.getMotorSpeed());
	}
	
	/**
	 * Tests the setting the motor speed wrt. sleeping.
	 */
	@Test
	public void setMotorSpeedSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertFalse(pj.isMotorEnabled());
		Assertions.assertEquals(0.0, pj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		pj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the speed
		pj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, pj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the speed
		pj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, pj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		pj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, pj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the successful setting of the reference angle.
	 */
	@Test
	public void setReferenceAngle() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getReferenceAngle());
		
		pj.setReferenceAngle(Math.toRadians(30));
		
		Assertions.assertEquals(Math.toRadians(30), pj.getReferenceAngle());
	}

	/**
	 * Tests the shift method.
	 */
	@Test
	public void shift() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(1.0, 1.0), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(1.0, pj.getAnchor1().x);
		Assertions.assertEquals(1.0, pj.getAnchor1().y);
		Assertions.assertEquals(1.0, pj.getAnchor2().x);
		Assertions.assertEquals(1.0, pj.getAnchor2().y);
		
		pj.shift(new Vector2(1.0, 3.0));
		
		// nothing should have changed
		Assertions.assertEquals(1.0, pj.getAnchor1().x);
		Assertions.assertEquals(1.0, pj.getAnchor1().y);
		Assertions.assertEquals(1.0, pj.getAnchor2().x);
		Assertions.assertEquals(1.0, pj.getAnchor2().y);
	}
	
	/**
	 * Tests the successful setting of the upper limit.
	 */
	@Test
	public void setUpperLimitSuccess() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		pj.setLowerLimit(-5.0);
		
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		pj.setUpperLimit(2.0);
		Assertions.assertEquals(2.0, pj.getUpperLimit(), 1e-6);
		
		pj.setUpperLimit(-2.0);
		Assertions.assertEquals(-2.0, pj.getUpperLimit(), 1e-6);
		
		pj.setUpperLimit(0.0);
		Assertions.assertEquals(0.0, pj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the failed setting of the upper limit because it would be less than the lower.
	 */
	@Test
	public void setUpperLimitInvalid() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setUpperLimit(-0.5));
	}
	
	/**
	 * Tests the successful setting of the lower limit.
	 */
	@Test
	public void setLowerLimit() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		pj.setUpperLimit(5.0);
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		
		pj.setLowerLimit(-1.0);
		Assertions.assertEquals(-1.0, pj.getLowerLimit(), 1e-6);
		
		pj.setLowerLimit(0.0);
		Assertions.assertEquals(0.0, pj.getLowerLimit(), 1e-6);
		
		pj.setLowerLimit(2.0);
		Assertions.assertEquals(2.0, pj.getLowerLimit(), 1e-6);
	}
	
	/**
	 * Tests the failed setting of the lower limit because it would be higher than the upper.
	 */
	@Test
	public void setLowerLimitInvalid() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setLowerLimit(1.5));
	}
	
	/**
	 * Tests the successful setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimits() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		pj.setLimits(0.0, 1.0);		
		Assertions.assertEquals(0.0, pj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(1.0, pj.getUpperLimit(), 1e-6);
		
		pj.setLimits(-1.0, 2.0);		
		Assertions.assertEquals(-1.0, pj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(2.0, pj.getUpperLimit(), 1e-6);
		
		pj.setLimits(-1.0, -1.0);
		Assertions.assertEquals(-1.0, pj.getLowerLimit());
		Assertions.assertEquals(-1.0, pj.getUpperLimit());
		
		pj.setLimits(-4.0, -1.0);
		Assertions.assertEquals(-4.0, pj.getLowerLimit());
		Assertions.assertEquals(-1.0, pj.getUpperLimit());
		
		pj.setLimits(3.0, 5.0);
		Assertions.assertEquals(3.0, pj.getLowerLimit());
		Assertions.assertEquals(5.0, pj.getUpperLimit());
	}
	
	/**
	 * Tests the failed setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimitsInvalid1() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setLimits(1.0, 0.0));
	}

	/**
	 * Tests the failed setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimitsInvalid2() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setLimits(0.0, -1.0));
	}
	
	/**
	 * Tests the successful setting of the lower and upper limits.
	 */
	@Test
	public void setSameLimitValid() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(0.0, pj.getUpperLimit());
		
		pj.setLimits(2.0);
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		pj.setLimits(-2.0);
		Assertions.assertEquals(-2.0, pj.getLowerLimit());
		Assertions.assertEquals(-2.0, pj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitsEnabledSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		pj.setLimitsEnabled(false);
		Assertions.assertFalse(pj.isUpperLimitEnabled());
		Assertions.assertFalse(pj.isLowerLimitEnabled());

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		pj.setLimitsEnabled(false);
		Assertions.assertFalse(pj.isUpperLimitEnabled());
		Assertions.assertFalse(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		pj.setLimitsEnabled(true);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		pj.setLimitsEnabled(true);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		pj.setLimitsEnabled(false);
		Assertions.assertFalse(pj.isUpperLimitEnabled());
		Assertions.assertFalse(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to the same value.
	 */
	@Test
	public void setLimitsSameSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		pj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		pj.setLimits(2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		pj.setLowerLimit(0.0);
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		pj.setUpperLimit(3.0);
		Assertions.assertEquals(3.0, pj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		pj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(1.0);
		Assertions.assertFalse(pj.isUpperLimitEnabled());
		Assertions.assertFalse(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(1.0, pj.getLowerLimit());
		Assertions.assertEquals(1.0, pj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to different values.
	 */
	@Test
	public void setLimitsDifferentSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		pj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		pj.setLimits(2.0, 3.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(3.0, pj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		pj.setLowerLimit(1.0);
		Assertions.assertEquals(1.0, pj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(0.0, 3.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(3.0, pj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		pj.setUpperLimit(2.0);
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(0.0, 1.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(1.0, pj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		pj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimits(1.0, 2.0);
		Assertions.assertFalse(pj.isUpperLimitEnabled());
		Assertions.assertFalse(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(1.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the lower limit.
	 */
	@Test
	public void setLowerLimitSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the lower limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		pj.setLowerLimit(defaultLowerLimit);
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		pj.setLowerLimit(-0.5);
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-0.5, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// now disable the limit, and the lower limit should change
		// but the bodies should not wake
		pj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLowerLimit(-0.2);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-0.2, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the upper limit.
	 */
	@Test
	public void setUpperLimitSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the upper limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		pj.setUpperLimit(defaultUpperLimit);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		pj.setUpperLimit(2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// now disable the limit, and the upper limit should change
		// but the bodies should not wake
		pj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setUpperLimit(3.0);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(3.0, pj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits and enabling them.
	 */
	@Test
	public void setLimitsEnabledSameSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// the limit should already be enabled and the value isn't changing
		// so the bodies should not wake
		pj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// the limit should already be enabled and the value is changing
		// so the bodies should wake
		pj.setLimitsEnabled(2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		pj.setLimitsEnabled(false);
		
		// the limit is not enabled but the value isn't changing
		// so the bodies should still wake
		pj.setLimitsEnabled(1.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(1.0, pj.getLowerLimit());
		Assertions.assertEquals(1.0, pj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the limits to different values and enabling them.
	 */
	@Test
	public void setLimitsEnabledDifferentSleep() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setLowerLimitEnabled(true);
		pj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = pj.getLowerLimit();
		double defaultUpperLimit = pj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// and the limit is already enabled the bodies should remain asleep
		pj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, pj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, pj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		pj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		pj.setLowerLimit(0.5);
		Assertions.assertEquals(0.5, pj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		pj.setUpperLimit(3.0);
		Assertions.assertEquals(3.0, pj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, pj.getLowerLimit());
		Assertions.assertEquals(2.0, pj.getUpperLimit());
		
		// now disable the limit and make sure they wake
		// even though the limits don't change
		pj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		pj.setLimitsEnabled(0.5, 4.0);
		Assertions.assertTrue(pj.isUpperLimitEnabled());
		Assertions.assertTrue(pj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.5, pj.getLowerLimit());
		Assertions.assertEquals(4.0, pj.getUpperLimit());
	}
	

	/**
	 * Tests the isSpringEnabled method.
	 */
	@Test
	public void isSpringEnabled() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringFrequency(1.0);
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringFrequency(100.0);
		Assertions.assertFalse(pj.isSpringEnabled());
		
		pj.setSpringEnabled(true);
		Assertions.assertTrue(pj.isSpringEnabled());

		pj.setSpringFrequency(50.0);
		Assertions.assertTrue(pj.isSpringEnabled());
		
		pj.setSpringEnabled(false);
		Assertions.assertFalse(pj.isSpringEnabled());
	}

	/**
	 * Tests the isSpringDamperEnabled method.
	 */
	@Test
	public void isSpringDamperEnabled() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringFrequency(1.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringFrequency(100.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringDampingRatio(0.4);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringDampingRatio(1.0);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(true);
		pj.setSpringDamperEnabled(false);
		Assertions.assertFalse(pj.isSpringDamperEnabled());
		
		pj.setSpringDamperEnabled(true);
		Assertions.assertTrue(pj.isSpringDamperEnabled());
		
		pj.setSpringEnabled(false);
		Assertions.assertTrue(pj.isSpringDamperEnabled());
	}
	
	/**
	 * Tests valid distance values.
	 */
	@Test
	public void setSpringRestOffset() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setSpringRestOffset(0.0);
		Assertions.assertEquals(0.0, pj.getSpringRestOffset());
		
		pj.setSpringRestOffset(1.0);
		Assertions.assertEquals(1.0, pj.getSpringRestOffset());
		
		pj.setSpringRestOffset(-1.0);
		Assertions.assertEquals(-1.0, pj.getSpringRestOffset());
	}
	
	/**
	 * Tests valid damping ratio values.
	 */
	@Test
	public void setSpringDampingRatio() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setSpringDampingRatio(0.0);
		Assertions.assertEquals(0.0, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(0.001);
		Assertions.assertEquals(0.001, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(1.0);
		Assertions.assertEquals(1.0, pj.getSpringDampingRatio());
		
		pj.setSpringDampingRatio(0.2);
		Assertions.assertEquals(0.2, pj.getSpringDampingRatio());

		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(false);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake them because its not enabled
		pj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		pj.setSpringDamperEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// enable the spring
		pj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		pj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// this should wake them
		pj.setSpringDampingRatio(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests a negative damping ratio value.
	 */
	@Test
	public void setNegativeDampingRatio() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringDampingRatio(-1.0));
	}
	
	/**
	 * Tests a greater than one damping ratio value.
	 */
	@Test
	public void setDampingRatioGreaterThan1() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringDampingRatio(2.0));
	}
	
	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringFrequency() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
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
		this.b2.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		pj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// enabling the spring should wake the bodies
		pj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());

		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		pj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// the frequency is changing, they should wake
		pj.setSpringFrequency(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// this should wake the bodies
		pj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests the spring mode changing.
	 */
	@Test
	public void setSpringMode() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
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
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringStiffness(-0.3));
	}

	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringStiffness() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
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
		this.b2.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		pj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// enabling the spring should wake the bodies
		pj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());

		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		pj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// the frequency is changing, they should wake
		pj.setSpringStiffness(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// this should wake the bodies
		pj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests a negative frequency value.
	 */
	@Test
	public void setSpringFrequencyNegative() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setSpringFrequency(-0.3));
	}

	/**
	 * Tests setting a negative maximum force.
	 */
	@Test
	public void setSpringMaximumForceNegative() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		Assertions.assertThrows(IllegalArgumentException.class, () -> pj.setMaximumSpringForce(-1.0));
	}
	
	/**
	 * Tests setting the maximum force.
	 */
	@Test
	public void setSpringMaximumForce() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		pj.setMaximumSpringForce(0.0);
		Assertions.assertEquals(0.0, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(0.001);
		Assertions.assertEquals(0.001, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(1.0);
		Assertions.assertEquals(1.0, pj.getMaximumSpringForce());
		
		pj.setMaximumSpringForce(1000);
		Assertions.assertEquals(1000.0, pj.getMaximumSpringForce());

		pj.setSpringEnabled(false);
		pj.setMaximumSpringForceEnabled(false);
		Assertions.assertFalse(pj.isMaximumSpringForceEnabled());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake them because its not enabled
		pj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		pj.setMaximumSpringForceEnabled(true);
		Assertions.assertTrue(pj.isMaximumSpringForceEnabled());
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// enable the spring
		pj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		pj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// this should wake them
		pj.setMaximumSpringForce(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this should wake them
		pj.setMaximumSpringForceEnabled(false);
		Assertions.assertFalse(pj.isMaximumSpringForceEnabled());
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}

	/**
	 * Tests spring stiffness/frequency calculations
	 */
	@Test
	public void computeSpringStiffnessFrequency() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		pj.setSpringEnabled(true);
		pj.setSpringDamperEnabled(true);
		pj.setSpringFrequency(8.0);
		pj.setSpringDampingRatio(0.5);
		
		pj.updateSpringCoefficients();
		
		Assertions.assertEquals(8.0, pj.springFrequency);
		Assertions.assertEquals(0.5, pj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, pj.getSpringMode());
		Assertions.assertEquals(3968.803, pj.springStiffness, 1e-3);
		
		pj.setSpringStiffness(1000.0);
		pj.updateSpringCoefficients();
		
		Assertions.assertEquals(4.015, pj.springFrequency, 1e-3);
		Assertions.assertEquals(0.5, pj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, pj.getSpringMode());
		Assertions.assertEquals(1000.0, pj.springStiffness, 1e-3);
	}
	
	/**
	 * Tests the body's sleep state when changing the distance.
	 */
	@Test
	public void setSpringRestOffsetAtRest() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(), new Vector2(0.0, 1.0));
		
		double distance = pj.getSpringRestOffset();
		
		pj.setSpringEnabled(true);
		
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(distance, pj.getSpringRestOffset());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the distance to the same value
		pj.setSpringRestOffset(distance);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(distance, pj.getSpringRestOffset());
		
		// set the distance to a different value and make
		// sure the bodies are awakened
		pj.setSpringRestOffset(10);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(10.0, pj.getSpringRestOffset());
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(1, 1), new Vector2(4.0, 1.0));
		pj.setCollisionAllowed(true);
		pj.setOwner(new Object());
		pj.setUserData(new Object());
		pj.setMaximumSpringForce(3);
		pj.setMaximumSpringForceEnabled(true);
		pj.setSpringDamperEnabled(true);
		pj.setSpringDampingRatio(0.5);
		pj.setSpringEnabled(true);
		pj.setSpringFrequency(1.0);
		pj.setLimits(2, 4);
		pj.setLimitsEnabled(true);
		pj.setMaximumMotorForce(2);
		pj.setMaximumMotorForceEnabled(true);
		pj.setMotorEnabled(true);
		pj.setMotorSpeed(8);
		pj.setReferenceAngle(Math.toRadians(10));
		pj.setSpringRestOffset(1);
		pj.a1 = 1;
		pj.a2 = 2;
		pj.axialMass = 3;
		pj.axis.set(9, 3);
		pj.bias = 5;
		pj.damping = 1;
		pj.gamma = 4;
		pj.impulse.set(3, 5);
		pj.K.m00 = 1;
		pj.K.m01 = 2;
		pj.K.m10 = 3;
		pj.K.m11 = 4;
		pj.lowerLimitImpulse = 7;
		pj.upperLimitImpulse = 4;
		pj.motorImpulse = 6;
		pj.perp.set(2, 1);
		pj.s1 = 9;
		pj.s2 = 4;
		pj.springImpulse = 10;
		pj.springMass = 7;
		pj.translation = 3;
		pj.xAxis.set(1, 2);
		pj.yAxis.set(4, 5);
		pj.springStiffness = 3;
		
		PrismaticJoint<Body> pjc = pj.copy();
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body1, pjc.body1);
		Assertions.assertNotSame(pj.body2, pjc.body2);
		Assertions.assertNotSame(pj.axis, pjc.axis);
		Assertions.assertNotSame(pj.impulse, pjc.impulse);
		Assertions.assertNotSame(pj.K, pjc.K);
		Assertions.assertNotSame(pj.localAnchor1, pjc.localAnchor1);
		Assertions.assertNotSame(pj.localAnchor2, pjc.localAnchor2);
		Assertions.assertNotSame(pj.perp, pjc.perp);
		Assertions.assertNotSame(pj.xAxis, pjc.xAxis);
		Assertions.assertNotSame(pj.yAxis, pjc.yAxis);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		Assertions.assertEquals(pj.localAnchor1.x, pjc.localAnchor1.x);
		Assertions.assertEquals(pj.localAnchor1.y, pjc.localAnchor1.y);
		Assertions.assertEquals(pj.localAnchor2.x, pjc.localAnchor2.x);
		Assertions.assertEquals(pj.localAnchor2.y, pjc.localAnchor2.y);
		Assertions.assertEquals(pj.axis.x, pjc.axis.x);
		Assertions.assertEquals(pj.axis.y, pjc.axis.y);
		Assertions.assertEquals(pj.perp.x, pjc.perp.x);
		Assertions.assertEquals(pj.perp.y, pjc.perp.y);
		Assertions.assertEquals(pj.K.m00, pjc.K.m00);
		Assertions.assertEquals(pj.K.m01, pjc.K.m01);
		Assertions.assertEquals(pj.K.m10, pjc.K.m10);
		Assertions.assertEquals(pj.K.m11, pjc.K.m11);
		Assertions.assertEquals(pj.impulse.x, pjc.impulse.x);
		Assertions.assertEquals(pj.impulse.y, pjc.impulse.y);
		Assertions.assertEquals(pj.xAxis.x, pjc.xAxis.x);
		Assertions.assertEquals(pj.xAxis.y, pjc.xAxis.y);
		Assertions.assertEquals(pj.yAxis.x, pjc.yAxis.x);
		Assertions.assertEquals(pj.yAxis.y, pjc.yAxis.y);
		
		Assertions.assertNull(pjc.owner);
		Assertions.assertNull(pjc.userData);
		
		Assertions.assertEquals(pj.a1, pjc.a1);
		Assertions.assertEquals(pj.a2, pjc.a2);
		Assertions.assertEquals(pj.axialMass, pjc.axialMass);
		Assertions.assertEquals(pj.bias, pjc.bias);
		Assertions.assertEquals(pj.collisionAllowed, pjc.collisionAllowed);
		Assertions.assertEquals(pj.damping, pjc.damping);
		Assertions.assertEquals(pj.gamma, pjc.gamma);
		Assertions.assertEquals(pj.lowerLimit, pjc.lowerLimit);
		Assertions.assertEquals(pj.lowerLimitEnabled, pjc.lowerLimitEnabled);
		Assertions.assertEquals(pj.lowerLimitImpulse, pjc.lowerLimitImpulse);
		Assertions.assertEquals(pj.upperLimit, pjc.upperLimit);
		Assertions.assertEquals(pj.upperLimitEnabled, pjc.upperLimitEnabled);
		Assertions.assertEquals(pj.upperLimitImpulse, pjc.upperLimitImpulse);
		Assertions.assertEquals(pj.maximumMotorForce, pjc.maximumMotorForce);
		Assertions.assertEquals(pj.maximumMotorForceEnabled, pjc.maximumMotorForceEnabled);
		Assertions.assertEquals(pj.motorEnabled, pjc.motorEnabled);
		Assertions.assertEquals(pj.motorImpulse, pjc.motorImpulse);
		Assertions.assertEquals(pj.motorSpeed, pjc.motorSpeed);
		Assertions.assertEquals(pj.referenceAngle, pjc.referenceAngle);
		Assertions.assertEquals(pj.s1, pjc.s1);
		Assertions.assertEquals(pj.s2, pjc.s2);
		Assertions.assertEquals(pj.referenceAngle, pjc.referenceAngle);
		Assertions.assertEquals(pj.springDamperEnabled, pjc.springDamperEnabled);
		Assertions.assertEquals(pj.springDampingRatio, pjc.springDampingRatio);
		Assertions.assertEquals(pj.springEnabled, pjc.springEnabled);
		Assertions.assertEquals(pj.springFrequency, pjc.springFrequency);
		Assertions.assertEquals(pj.springMaximumForce, pjc.springMaximumForce);
		Assertions.assertEquals(pj.springMaximumForceEnabled, pjc.springMaximumForceEnabled);
		Assertions.assertEquals(pj.springMode, pjc.springMode);
		Assertions.assertEquals(pj.springStiffness, pjc.springStiffness);
		Assertions.assertEquals(pj.springImpulse, pjc.springImpulse);
		Assertions.assertEquals(pj.springMass, pjc.springMass);
		Assertions.assertEquals(pj.springRestOffset, pjc.springRestOffset);
		Assertions.assertEquals(pj.translation, pjc.translation);
		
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
		
		PrismaticJoint<Body> pj = new PrismaticJoint<Body>(b1, b2, new Vector2(1, 1), new Vector2(4.0, 1.0));
		
		Assertions.assertThrows(ClassCastException.class, () -> pj.copy());
	}
}
