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
 * Used to test the {@link RevoluteJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class RevoluteJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 p = new Vector2(1.0, 2.0);
		
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, p);
		
		Assertions.assertEquals(p, rj.getAnchor1());
		Assertions.assertEquals(p, rj.getAnchor2());
		Assertions.assertNotSame(p, rj.getAnchor1());
		Assertions.assertNotSame(p, rj.getAnchor2());
		
		Assertions.assertEquals(0.0, rj.getAngularTranslation());
		Assertions.assertEquals(1000.0, rj.getMaximumMotorTorque());
		Assertions.assertEquals(0.0, rj.getMotorSpeed());
		
		Assertions.assertEquals(0.0, rj.getLimitsReferenceAngle());
		Assertions.assertEquals(0.0, rj.getLowerLimit());
		Assertions.assertEquals(0.0, rj.getUpperLimit());
		
		Assertions.assertEquals(b1, rj.getBody1());
		Assertions.assertEquals(b2, rj.getBody2());
		
		Assertions.assertEquals(null, rj.getOwner());
		Assertions.assertEquals(null, rj.getUserData());
		Assertions.assertEquals(b2, rj.getOtherBody(b1));
		
		Assertions.assertEquals(false, rj.isCollisionAllowed());
		Assertions.assertEquals(false, rj.isLimitsEnabled());
		Assertions.assertEquals(false, rj.isMotorEnabled());
		Assertions.assertEquals(false, rj.isMaximumMotorTorqueEnabled());
		
		Assertions.assertNotNull(rj.toString());
	}
	
	/**
	 * Tests the create with a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new RevoluteJoint<Body>(null, b2, new Vector2()));
	}
	
	/**
	 * Tests the create with a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new RevoluteJoint<Body>(b1, null, new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor() {
		Assertions.assertThrows(NullPointerException.class, () -> new RevoluteJoint<Body>(b1, b2, null));
	}
	
	/**
	 * Tests the create method passing the same body.
	 */
	@Test
	public void createWithSameBody() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new RevoluteJoint<Body>(b1, b1, new Vector2()));
	}
	
	/**
	 * Tests valid maximum torque values.
	 */
	@Test
	public void setMaximumMotorTorque() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		rj.setMaximumMotorTorque(0.0);
		Assertions.assertEquals(0.0, rj.getMaximumMotorTorque());
		
		rj.setMaximumMotorTorque(10.0);
		Assertions.assertEquals(10.0, rj.getMaximumMotorTorque());
		
		rj.setMaximumMotorTorque(2548.0);
		Assertions.assertEquals(2548.0, rj.getMaximumMotorTorque());
	}

	/**
	 * Tests a negative maximum torque value.
	 */
	@Test
	public void setMaximumMotorTorqueNegative() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> rj.setMaximumMotorTorque(-2.0));
	}

	/**
	 * Tests the setting the maximum motor torque wrt. sleeping.
	 */
	@Test
	public void setMaximumMotorTorqueSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertEquals(1000.0, rj.getMaximumMotorTorque());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		rj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the max torque
		rj.setMaximumMotorTorque(1000.0);
		Assertions.assertEquals(1000.0, rj.getMaximumMotorTorque());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the max force
		rj.setMaximumMotorTorque(2.0);
		Assertions.assertEquals(2.0, rj.getMaximumMotorTorque());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		rj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setMaximumMotorTorque(1.0);
		Assertions.assertEquals(1.0, rj.getMaximumMotorTorque());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the setting the maximum motor torque wrt. sleeping.
	 */
	@Test
	public void setMaximumMotorTorqueEnabledSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertEquals(1000.0, rj.getMaximumMotorTorque());
		Assertions.assertFalse(rj.isMaximumMotorTorqueEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		rj.setMotorEnabled(true);
		rj.setMaximumMotorTorqueEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the flag
		rj.setMaximumMotorTorqueEnabled(true);
		Assertions.assertTrue(rj.isMaximumMotorTorqueEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// disable it
		rj.setMaximumMotorTorqueEnabled(false);
		Assertions.assertFalse(rj.isMaximumMotorTorqueEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		rj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setMaximumMotorTorqueEnabled(true);
		Assertions.assertTrue(rj.isMaximumMotorTorqueEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the enabling of the motor.
	 */
	@Test
	public void setMotorEnabled() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertFalse(rj.isMotorEnabled());
		
		rj.setMotorEnabled(true);
		Assertions.assertTrue(rj.isMotorEnabled());
		
		rj.setMotorEnabled(false);
		Assertions.assertFalse(rj.isMotorEnabled());
	}
	
	/**
	 * Tests the enabling of the motor wrt sleeping.
	 */
	@Test
	public void setMotorEnabledSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// disable the motor
		rj.setMotorEnabled(false);
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// enable the motor
		rj.setMotorEnabled(true);
		Assertions.assertTrue(rj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// set the motor to enabled again
		b1.setAtRest(true);
		b2.setAtRest(true);
		rj.setMotorEnabled(true);
		Assertions.assertTrue(rj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());		
		
		rj.setMotorEnabled(false);
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}

	/**
	 * Tests the setting the motor speed.
	 */
	@Test
	public void setMotorSpeed() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertEquals(0.0, rj.getMotorSpeed());
		
		rj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, rj.getMotorSpeed());
		
		rj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, rj.getMotorSpeed());
		
		rj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, rj.getMotorSpeed());
	}
	
	/**
	 * Tests the setting the motor speed wrt. sleeping.
	 */
	@Test
	public void setMotorSpeedSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertFalse(rj.isMotorEnabled());
		Assertions.assertEquals(0.0, rj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		rj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the speed
		rj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, rj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the speed
		rj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, rj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		rj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, rj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}
	
	/**
	 * Tests the successful setting of the maximum angle.
	 */
	@Test
	public void setUpperLimitSuccess() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		rj.setUpperLimit(Math.toRadians(10));
		
		Assertions.assertEquals(Math.toRadians(10), rj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum angle.
	 */
	@Test
	public void setLowerLimit() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		rj.setLowerLimit(Math.toRadians(-10));
		
		Assertions.assertEquals(Math.toRadians(-10), rj.getLowerLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimits() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		rj.setLimits(Math.toRadians(-30), Math.toRadians(20));
		
		Assertions.assertEquals(Math.toRadians(-30), rj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(20), rj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimitsToSameValue() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		rj.setLimits(Math.toRadians(30));
		
		Assertions.assertEquals(Math.toRadians(30), rj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(30), rj.getUpperLimit(), 1e-6);
	}

	/**
	 * Tests the get/set for the reference angle.
	 */
	@Test
	public void setLimitsReferenceAngle() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertEquals(0.0, rj.getLimitsReferenceAngle());
	
		rj.setLimitsReferenceAngle(Math.toRadians(30.0));
		
		Assertions.assertEquals(Math.toRadians(30.0), rj.getLimitsReferenceAngle());
	}

	/**
	 * Tests setting the reference angle.
	 */
	@Test
	public void setLimitsReferenceAngleSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		rj.setLimitsEnabled(true);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we set it to the same value, the bodies should not wake
		rj.setLimitsReferenceAngle(0.0);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		rj.setLimitsReferenceAngle(1.0);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitEnabledSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		rj.setLimitsEnabled(true);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		rj.setLimitsEnabled(true);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to the same value.
	 */
	@Test
	public void setLimitsSameSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		rj.setLimits(defaultLowerLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		rj.setLimits(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		rj.setLowerLimit(-Math.PI);
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		rj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, rj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		rj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(-Math.PI);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(-Math.PI, rj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to different values.
	 */
	@Test
	public void setLimitsDifferentSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		rj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		rj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		rj.setLowerLimit(-0.5*Math.PI);
		Assertions.assertEquals(-0.5*Math.PI, rj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		rj.setUpperLimit(0.5*Math.PI);
		Assertions.assertEquals(0.5*Math.PI, rj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		rj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimits(Math.PI, 2*Math.PI);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, rj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the lower limit.
	 */
	@Test
	public void setLowerLimitSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the lower limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		rj.setLowerLimit(defaultLowerLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		rj.setLowerLimit(-Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// now disable the limit, and the lower limit should change
		// but the bodies should not wake
		rj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLowerLimit(-2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-2*Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the upper limit.
	 */
	@Test
	public void setUpperLimitSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the upper limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		rj.setUpperLimit(defaultUpperLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		rj.setUpperLimit(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// now disable the limit, and the upper limit should change
		// but the bodies should not wake
		rj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setUpperLimit(2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, rj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits and enabling them.
	 */
	@Test
	public void setLimitsEnabledSameSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// the limit should already be enabled and the value isn't changing
		// so the bodies should not wake
		rj.setLimitsEnabled(defaultLowerLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// the limit should already be enabled and the value is changing
		// so the bodies should wake
		rj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		rj.setLimitsEnabled(false);
		
		// the limit is not enabled but the value isn't changing
		// so the bodies should still wake
		rj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the limits to different values and enabling them.
	 */
	@Test
	public void setLimitsEnabledDifferentSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is enabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = rj.getLowerLimit();
		double defaultUpperLimit = rj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		rj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// and the limit is already enabled the bodies should remain asleep
		rj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, rj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, rj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		rj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		rj.setLowerLimit(-0.5*Math.PI);
		Assertions.assertEquals(-0.5*Math.PI, rj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		rj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, rj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
		
		// now disable the limit and make sure they wake
		// even though the limits don't change
		rj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		rj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, rj.getLowerLimit());
		Assertions.assertEquals(Math.PI, rj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitsEnabledSleep() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(rj.isLimitsEnabled());
		
		rj.setLimitsEnabled(true);
		
		// lets disable it first and ensure that the bodies are awake
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		rj.setLimitsEnabled(true);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		rj.setLimitsEnabled(true);
		Assertions.assertTrue(rj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		rj.setLimitsEnabled(false);
		Assertions.assertFalse(rj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the shift method.
	 */
	@Test
	public void shift() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(-3.0, rj.getAnchor1().x);
		Assertions.assertEquals(0.5, rj.getAnchor1().y);
		Assertions.assertEquals(-3.0, rj.getAnchor2().x);
		Assertions.assertEquals(0.5, rj.getAnchor2().y);
		
		rj.shift(new Vector2(1.0, 3.0));
		
		// nothing should have changed
		Assertions.assertEquals(-3.0, rj.getAnchor1().x);
		Assertions.assertEquals(0.5, rj.getAnchor1().y);
		Assertions.assertEquals(-3.0, rj.getAnchor2().x);
		Assertions.assertEquals(0.5, rj.getAnchor2().y);
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		rj.setCollisionAllowed(true);
		rj.setLimits(2, 5);
		rj.setLimitsEnabled(true);
		rj.setOwner(new Object());
		rj.setUserData(new Object());
		rj.setLimitsReferenceAngle(2);
		rj.setMaximumMotorTorque(6);
		rj.setMaximumMotorTorqueEnabled(true);
		rj.setMotorEnabled(true);
		rj.setMotorSpeed(5);
		rj.angle = 2;
		rj.axialMass = 3;
		rj.fixedRotation = true;
		rj.impulse.set(6, 3);
		rj.K.m00 = 2;
		rj.K.m01 = 3;
		rj.K.m10 = 4;
		rj.K.m11 = 5;
		rj.lowerLimitImpulse = 5;
		rj.motorImpulse = 3;
		rj.r1.set(4, 5);
		rj.r2.set(9, 5);
		rj.referenceAngle = 3;
		rj.upperLimitImpulse = 7;
		
		RevoluteJoint<Body> rjc = rj.copy();
		
		Assertions.assertNotSame(rj, rjc);
		Assertions.assertNotSame(rj.bodies, rjc.bodies);
		Assertions.assertNotSame(rj.body1, rjc.body1);
		Assertions.assertNotSame(rj.body2, rjc.body2);
		Assertions.assertNotSame(rj.impulse, rjc.impulse);
		Assertions.assertNotSame(rj.K, rjc.K);
		Assertions.assertNotSame(rj.localAnchor1, rjc.localAnchor1);
		Assertions.assertNotSame(rj.localAnchor2, rjc.localAnchor2);
		Assertions.assertNotSame(rj.r1, rjc.r1);
		Assertions.assertNotSame(rj.r2, rjc.r2);
		Assertions.assertSame(rjc.body1, rjc.bodies.get(0));
		Assertions.assertSame(rjc.body2, rjc.bodies.get(1));
		Assertions.assertEquals(rj.bodies.size(), rjc.bodies.size());
		Assertions.assertEquals(rj.impulse.x, rjc.impulse.x);
		Assertions.assertEquals(rj.impulse.y, rjc.impulse.y);
		Assertions.assertEquals(rj.K.m00, rjc.K.m00);
		Assertions.assertEquals(rj.K.m01, rjc.K.m01);
		Assertions.assertEquals(rj.K.m10, rjc.K.m10);
		Assertions.assertEquals(rj.K.m11, rjc.K.m11);
		Assertions.assertEquals(rj.localAnchor1.x, rjc.localAnchor1.x);
		Assertions.assertEquals(rj.localAnchor1.y, rjc.localAnchor1.y);
		Assertions.assertEquals(rj.localAnchor2.x, rjc.localAnchor2.x);
		Assertions.assertEquals(rj.localAnchor2.y, rjc.localAnchor2.y);
		Assertions.assertEquals(rj.r1.x, rjc.r1.x);
		Assertions.assertEquals(rj.r1.y, rjc.r1.y);
		Assertions.assertEquals(rj.r2.x, rjc.r2.x);
		Assertions.assertEquals(rj.r2.y, rjc.r2.y);
		
		Assertions.assertNull(rjc.owner);
		Assertions.assertNull(rjc.userData);
		
		Assertions.assertEquals(rj.angle, rjc.angle);
		Assertions.assertEquals(rj.axialMass, rjc.axialMass);
		Assertions.assertEquals(rj.collisionAllowed, rjc.collisionAllowed);
		Assertions.assertEquals(rj.fixedRotation, rjc.fixedRotation);
		Assertions.assertEquals(rj.limitsEnabled, rjc.limitsEnabled);
		Assertions.assertEquals(rj.lowerLimit, rjc.lowerLimit);
		Assertions.assertEquals(rj.lowerLimitImpulse, rjc.lowerLimitImpulse);
		Assertions.assertEquals(rj.motorEnabled, rjc.motorEnabled);
		Assertions.assertEquals(rj.motorImpulse, rjc.motorImpulse);
		Assertions.assertEquals(rj.motorMaximumTorque, rjc.motorMaximumTorque);
		Assertions.assertEquals(rj.motorMaximumTorqueEnabled, rjc.motorMaximumTorqueEnabled);
		Assertions.assertEquals(rj.motorSpeed, rjc.motorSpeed);
		Assertions.assertEquals(rj.referenceAngle, rjc.referenceAngle);
		Assertions.assertEquals(rj.upperLimit, rjc.upperLimit);
		Assertions.assertEquals(rj.upperLimitImpulse, rjc.upperLimitImpulse);
		
		// test overriding the bodies
		rjc = rj.copy(b1, b2);
		
		Assertions.assertNotSame(rj, rjc);
		Assertions.assertNotSame(rj.bodies, rjc.bodies);
		Assertions.assertSame(rj.body1, rjc.body1);
		Assertions.assertSame(rj.body2, rjc.body2);
		Assertions.assertSame(rjc.body1, rjc.bodies.get(0));
		Assertions.assertSame(rjc.body2, rjc.bodies.get(1));
		Assertions.assertEquals(rj.bodies.size(), rjc.bodies.size());
		
		// test overriding body1
		rjc = rj.copy(b1, null);
		
		Assertions.assertNotSame(rj, rjc);
		Assertions.assertNotSame(rj.bodies, rjc.bodies);
		Assertions.assertSame(rj.body1, rjc.body1);
		Assertions.assertNotSame(rj.body2, rjc.body2);
		Assertions.assertSame(rjc.body1, rjc.bodies.get(0));
		Assertions.assertSame(rjc.body2, rjc.bodies.get(1));
		Assertions.assertEquals(rj.bodies.size(), rjc.bodies.size());

		// test overriding body2
		rjc = rj.copy(null, b2);
		
		Assertions.assertNotSame(rj, rjc);
		Assertions.assertNotSame(rj.bodies, rjc.bodies);
		Assertions.assertNotSame(rj.body1, rjc.body1);
		Assertions.assertSame(rj.body2, rjc.body2);
		Assertions.assertSame(rjc.body1, rjc.bodies.get(0));
		Assertions.assertSame(rjc.body2, rjc.bodies.get(1));
		Assertions.assertEquals(rj.bodies.size(), rjc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		
		Assertions.assertThrows(ClassCastException.class, () -> rj.copy());
	}
}
