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
 * Used to test the {@link WheelJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 3.0.0
 */
public class WheelJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 p = new Vector2(1.0, 1.0);
		Vector2 a = new Vector2(0.0, 1.0);
		
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, p, a);
		
		Assertions.assertEquals(p, wj.getAnchor1());
		Assertions.assertEquals(p, wj.getAnchor2());
		Assertions.assertNotSame(p, wj.getAnchor1());
		Assertions.assertNotSame(p, wj.getAnchor2());
		Assertions.assertEquals(a, wj.getAxis());
		
		Assertions.assertEquals(0.0, wj.getAngularSpeed());
		Assertions.assertEquals(0.0, wj.getAngularTranslation());
		Assertions.assertEquals(0.0, wj.getLinearSpeed());
		Assertions.assertEquals(0.0, wj.getLinearTranslation());
		
		Assertions.assertEquals(0.3, wj.getSpringDampingRatio());
		Assertions.assertEquals(8.0, wj.getSpringFrequency());
		Assertions.assertEquals(0.0, wj.getSpringStiffness());
		Assertions.assertEquals(1000.0, wj.getMaximumSpringForce());
		Assertions.assertEquals(0.0, wj.getSpringRestOffset());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		Assertions.assertEquals(1000.0, wj.getMaximumMotorTorque());
		Assertions.assertEquals(0.0, wj.getMotorSpeed());
		
		Assertions.assertEquals(b1, wj.getBody1());
		Assertions.assertEquals(b2, wj.getBody2());
		
		Assertions.assertEquals(null, wj.getOwner());
		Assertions.assertEquals(null, wj.getUserData());
		Assertions.assertEquals(b2, wj.getOtherBody(b1));
		
		Assertions.assertEquals(false, wj.isCollisionAllowed());
		Assertions.assertEquals(false, wj.isLowerLimitEnabled());
		Assertions.assertEquals(false, wj.isUpperLimitEnabled());
		Assertions.assertEquals(false, wj.isMotorEnabled());
		Assertions.assertEquals(false, wj.isMaximumMotorTorqueEnabled());
		Assertions.assertEquals(true, wj.isSpringDamperEnabled());
		Assertions.assertEquals(true, wj.isSpringEnabled());
		Assertions.assertEquals(false, wj.isMaximumSpringForceEnabled());
		
		Assertions.assertNotNull(wj.toString());
	}

	/**
	 * Tests the create method passing a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new WheelJoint<Body>(null, b2, new Vector2(), new Vector2(0.0, 1.0)));
	}

	/**
	 * Tests the create method passing a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new WheelJoint<Body>(b1, null, new Vector2(), new Vector2(0.0, 1.0)));
	}

	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor() {
		Assertions.assertThrows(NullPointerException.class, () -> new WheelJoint<Body>(b1, b2, null, new Vector2(0.0, 1.0)));
	}

	/**
	 * Tests the create method passing a null axis.
	 */
	@Test
	public void createWithNullAxis() {
		Assertions.assertThrows(NullPointerException.class, () -> new WheelJoint<Body>(b1, b2, new Vector2(), null));
	}
	
	/**
	 * Tests the isSpringEnabled method.
	 */
	@Test
	public void isSpringEnabled() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertTrue(wj.isSpringEnabled());
		
		wj.setSpringFrequency(1.0);
		Assertions.assertTrue(wj.isSpringEnabled());
		
		wj.setSpringFrequency(100.0);
		Assertions.assertTrue(wj.isSpringEnabled());
		
		wj.setSpringEnabled(false);
		Assertions.assertFalse(wj.isSpringEnabled());

		wj.setSpringFrequency(50.0);
		Assertions.assertFalse(wj.isSpringEnabled());
		
		wj.setSpringEnabled(true);
		Assertions.assertTrue(wj.isSpringEnabled());
	}

	/**
	 * Tests the isSpringDamperEnabled method.
	 */
	@Test
	public void isSpringDamperEnabled() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringFrequency(1.0);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringFrequency(100.0);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringDampingRatio(0.4);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringDampingRatio(1.0);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(false);
		wj.setSpringDamperEnabled(true);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(true);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(false);
		Assertions.assertFalse(wj.isSpringDamperEnabled());
	}
	
	/**
	 * Tests valid distance values.
	 */
	@Test
	public void setSpringRestOffset() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setSpringRestOffset(0.0);
		Assertions.assertEquals(0.0, wj.getSpringRestOffset());
		
		wj.setSpringRestOffset(1.0);
		Assertions.assertEquals(1.0, wj.getSpringRestOffset());
		
		wj.setSpringRestOffset(-1.0);
		Assertions.assertEquals(-1.0, wj.getSpringRestOffset());
	}
	
	/**
	 * Tests valid damping ratio values.
	 */
	@Test
	public void setSpringDampingRatio() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setSpringDampingRatio(0.0);
		Assertions.assertEquals(0.0, wj.getSpringDampingRatio());
		
		wj.setSpringDampingRatio(0.001);
		Assertions.assertEquals(0.001, wj.getSpringDampingRatio());
		
		wj.setSpringDampingRatio(1.0);
		Assertions.assertEquals(1.0, wj.getSpringDampingRatio());
		
		wj.setSpringDampingRatio(0.2);
		Assertions.assertEquals(0.2, wj.getSpringDampingRatio());

		wj.setSpringEnabled(false);
		wj.setSpringDamperEnabled(false);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake them because its not enabled
		wj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		wj.setSpringDamperEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// enable the spring
		wj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		wj.setSpringDampingRatio(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// this should wake them
		wj.setSpringDampingRatio(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests a negative damping ratio value.
	 */
	@Test
	public void setNegativeDampingRatio() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringDampingRatio(-1.0));
	}
	
	/**
	 * Tests a greater than one damping ratio value.
	 */
	@Test
	public void setDampingRatioGreaterThan1() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringDampingRatio(2.0));
	}
	
	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringFrequency() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setSpringFrequency(0.0);
		Assertions.assertEquals(0.0, wj.getSpringFrequency());
		
		wj.setSpringFrequency(0.001);
		Assertions.assertEquals(0.001, wj.getSpringFrequency());
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, wj.getSpringMode());
		
		wj.setSpringFrequency(1.0);
		Assertions.assertEquals(1.0, wj.getSpringFrequency());
		
		wj.setSpringFrequency(29.0);
		Assertions.assertEquals(29.0, wj.getSpringFrequency());
		
		// at rest testing
		
		wj.setSpringEnabled(false);
		wj.setSpringDamperEnabled(false);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		wj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// enabling the spring should wake the bodies
		wj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());

		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		wj.setSpringFrequency(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// the frequency is changing, they should wake
		wj.setSpringFrequency(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// this should wake the bodies
		wj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests the spring mode changing.
	 */
	@Test
	public void setSpringMode() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		// test mode swapping
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, wj.getSpringMode());
		wj.setSpringStiffness(0.3);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, wj.getSpringMode());
		wj.setSpringFrequency(0.5);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, wj.getSpringMode());
	}
	
	/**
	 * Tests a negative stiffness value.
	 */
	@Test
	public void setSpringStiffnessNegative() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringStiffness(-0.3));
	}

	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringStiffness() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setSpringStiffness(0.0);
		Assertions.assertEquals(0.0, wj.getSpringStiffness());
		
		wj.setSpringStiffness(0.001);
		Assertions.assertEquals(0.001, wj.getSpringStiffness());
		
		wj.setSpringStiffness(1.0);
		Assertions.assertEquals(1.0, wj.getSpringStiffness());
		
		wj.setSpringStiffness(29.0);
		Assertions.assertEquals(29.0, wj.getSpringStiffness());
		
		// at rest testing
		wj.setSpringEnabled(false);
		wj.setSpringDamperEnabled(false);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// the spring isn't enabled so it shouldn't wake the bodies
		wj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// enabling the spring should wake the bodies
		wj.setSpringEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());

		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// if the spring frequency doesn't change, then the bodies should
		// state at rest
		wj.setSpringStiffness(3.0);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// the frequency is changing, they should wake
		wj.setSpringStiffness(5.0);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);

		// this should wake the bodies
		wj.setSpringDamperEnabled(true);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}
	
	/**
	 * Tests a negative frequency value.
	 */
	@Test
	public void setSpringFrequencyNegative() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringFrequency(-0.3));
	}

	/**
	 * Tests setting a negative maximum force.
	 */
	@Test
	public void setSpringMaximumForceNegative() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setMaximumSpringForce(-1.0));
	}
	
	/**
	 * Tests setting the maximum force.
	 */
	@Test
	public void setSpringMaximumForce() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setMaximumSpringForce(0.0);
		Assertions.assertEquals(0.0, wj.getMaximumSpringForce());
		
		wj.setMaximumSpringForce(0.001);
		Assertions.assertEquals(0.001, wj.getMaximumSpringForce());
		
		wj.setMaximumSpringForce(1.0);
		Assertions.assertEquals(1.0, wj.getMaximumSpringForce());
		
		wj.setMaximumSpringForce(1000);
		Assertions.assertEquals(1000.0, wj.getMaximumSpringForce());

		wj.setSpringEnabled(false);
		wj.setMaximumSpringForceEnabled(false);
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake them because its not enabled
		wj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		wj.setMaximumSpringForceEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// enable the spring
		wj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		wj.setMaximumSpringForce(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// this should wake them
		wj.setMaximumSpringForce(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this should wake them
		wj.setMaximumSpringForceEnabled(false);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}

	/**
	 * Tests spring stiffness/frequency calculations
	 */
	@Test
	public void computeSpringStiffnessFrequency() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(true);
		wj.setSpringFrequency(8.0);
		wj.setSpringDampingRatio(0.5);
		
		wj.updateSpringCoefficients();
		
		Assertions.assertEquals(8.0, wj.springFrequency);
		Assertions.assertEquals(0.5, wj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, wj.getSpringMode());
		Assertions.assertEquals(3968.803, wj.springStiffness, 1e-3);
		
		wj.setSpringStiffness(1000.0);
		wj.updateSpringCoefficients();
		
		Assertions.assertEquals(4.015, wj.springFrequency, 1e-3);
		Assertions.assertEquals(0.5, wj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, wj.getSpringMode());
		Assertions.assertEquals(1000.0, wj.springStiffness, 1e-3);
	}
	
	/**
	 * Tests the body's sleep state when changing the distance.
	 */
	@Test
	public void setSpringRestOffsetAtRest() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		double distance = wj.getSpringRestOffset();
		
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(distance, wj.getSpringRestOffset());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the distance to the same value
		wj.setSpringRestOffset(distance);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(distance, wj.getSpringRestOffset());
		
		// set the distance to a different value and make
		// sure the bodies are awakened
		wj.setSpringRestOffset(10);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(10.0, wj.getSpringRestOffset());
	}
	
	/**
	 * Tests valid maximum torque values.
	 */
	@Test
	public void setMotorMaximumTorque() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setMaximumMotorTorque(0.0);
		Assertions.assertEquals(0.0, wj.getMaximumMotorTorque());
		
		wj.setMaximumMotorTorque(10.0);
		Assertions.assertEquals(10.0, wj.getMaximumMotorTorque());
		
		wj.setMaximumMotorTorque(2548.0);
		Assertions.assertEquals(2548.0, wj.getMaximumMotorTorque());
	}
	
	/**
	 * Tests a negative maximum torque value.
	 */
	@Test
	public void setMaximumMotorTorqueNegative() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setMaximumMotorTorque(-2.0));
	}

	/**
	 * Tests the setting the maximum motor torque wrt. sleeping.
	 */
	@Test
	public void setMaximumMotorTorqueSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertEquals(1000.0, wj.getMaximumMotorTorque());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		wj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the max torque
		wj.setMaximumMotorTorque(1000.0);
		Assertions.assertEquals(1000.0, wj.getMaximumMotorTorque());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the max force
		wj.setMaximumMotorTorque(2.0);
		Assertions.assertEquals(2.0, wj.getMaximumMotorTorque());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		wj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setMaximumMotorTorque(1.0);
		Assertions.assertEquals(1.0, wj.getMaximumMotorTorque());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the setting the maximum motor torque wrt. sleeping.
	 */
	@Test
	public void setMaximumMotorTorqueEnabledSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertEquals(1000.0, wj.getMaximumMotorTorque());
		Assertions.assertFalse(wj.isMaximumMotorTorqueEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		wj.setMotorEnabled(true);
		wj.setMaximumMotorTorqueEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the flag
		wj.setMaximumMotorTorqueEnabled(true);
		Assertions.assertTrue(wj.isMaximumMotorTorqueEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// disable it
		wj.setMaximumMotorTorqueEnabled(false);
		Assertions.assertFalse(wj.isMaximumMotorTorqueEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		wj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setMaximumMotorTorqueEnabled(true);
		Assertions.assertTrue(wj.isMaximumMotorTorqueEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the enabling of the motor.
	 */
	@Test
	public void setMotorEnabled() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertFalse(wj.isMotorEnabled());
		
		wj.setMotorEnabled(true);
		Assertions.assertTrue(wj.isMotorEnabled());
		
		wj.setMotorEnabled(false);
		Assertions.assertFalse(wj.isMotorEnabled());
	}
	
	/**
	 * Tests the enabling of the motor wrt sleeping.
	 */
	@Test
	public void setMotorEnabledSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// disable the motor
		wj.setMotorEnabled(false);
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// enable the motor
		wj.setMotorEnabled(true);
		Assertions.assertTrue(wj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// set the motor to enabled again
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setMotorEnabled(true);
		Assertions.assertTrue(wj.isMotorEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());		
		
		wj.setMotorEnabled(false);
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}

	/**
	 * Tests the setting the motor speed.
	 */
	@Test
	public void setMotorSpeed() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getMotorSpeed());
		
		wj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, wj.getMotorSpeed());
		
		wj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, wj.getMotorSpeed());
		
		wj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, wj.getMotorSpeed());
	}
	
	/**
	 * Tests the setting the motor speed wrt. sleeping.
	 */
	@Test
	public void setMotorSpeedSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertFalse(wj.isMotorEnabled());
		Assertions.assertEquals(0.0, wj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		wj.setMotorEnabled(true);

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// don't change the speed
		wj.setMotorSpeed(0.0);
		Assertions.assertEquals(0.0, wj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// change the speed
		wj.setMotorSpeed(2.0);
		Assertions.assertEquals(2.0, wj.getMotorSpeed());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// disable the motor and change the value
		// the bodies shouldn't wake up
		wj.setMotorEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setMotorSpeed(-1.0);
		Assertions.assertEquals(-1.0, wj.getMotorSpeed());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
	}

	/**
	 * Tests the successful setting of the upper limit.
	 */
	@Test
	public void setUpperLimitSuccess() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		wj.setLowerLimit(-5.0);
		
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		wj.setUpperLimit(2.0);
		Assertions.assertEquals(2.0, wj.getUpperLimit(), 1e-6);
		
		wj.setUpperLimit(-2.0);
		Assertions.assertEquals(-2.0, wj.getUpperLimit(), 1e-6);
		
		wj.setUpperLimit(0.0);
		Assertions.assertEquals(0.0, wj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the failed setting of the upper limit because it would be less than the lower.
	 */
	@Test
	public void setUpperLimitInvalid() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setUpperLimit(-0.5));
	}
	
	/**
	 * Tests the successful setting of the lower limit.
	 */
	@Test
	public void setLowerLimit() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		wj.setUpperLimit(5.0);
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		
		wj.setLowerLimit(-1.0);
		Assertions.assertEquals(-1.0, wj.getLowerLimit(), 1e-6);
		
		wj.setLowerLimit(0.0);
		Assertions.assertEquals(0.0, wj.getLowerLimit(), 1e-6);
		
		wj.setLowerLimit(2.0);
		Assertions.assertEquals(2.0, wj.getLowerLimit(), 1e-6);
	}
	
	/**
	 * Tests the failed setting of the lower limit because it would be higher than the upper.
	 */
	@Test
	public void setLowerLimitInvalid() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setLowerLimit(1.5));
	}
	
	/**
	 * Tests the successful setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimits() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		wj.setLimits(0.0, 1.0);		
		Assertions.assertEquals(0.0, wj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(1.0, wj.getUpperLimit(), 1e-6);
		
		wj.setLimits(-1.0, 2.0);		
		Assertions.assertEquals(-1.0, wj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(2.0, wj.getUpperLimit(), 1e-6);
		
		wj.setLimits(-1.0, -1.0);
		Assertions.assertEquals(-1.0, wj.getLowerLimit());
		Assertions.assertEquals(-1.0, wj.getUpperLimit());
		
		wj.setLimits(-4.0, -1.0);
		Assertions.assertEquals(-4.0, wj.getLowerLimit());
		Assertions.assertEquals(-1.0, wj.getUpperLimit());
		
		wj.setLimits(3.0, 5.0);
		Assertions.assertEquals(3.0, wj.getLowerLimit());
		Assertions.assertEquals(5.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the failed setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimitsInvalid1() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setLimits(1.0, 0.0));
	}

	/**
	 * Tests the failed setting of the lower and upper limits.
	 */
	@Test
	public void setUpperAndLowerLimitsInvalid2() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setLimits(0.0, -1.0));
	}
	
	/**
	 * Tests the successful setting of the lower and upper limits.
	 */
	@Test
	public void setSameLimitValid() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		wj.setLimits(2.0);
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		wj.setLimits(-2.0);
		Assertions.assertEquals(-2.0, wj.getLowerLimit());
		Assertions.assertEquals(-2.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitsEnabledSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isUpperLimitEnabled());
		Assertions.assertFalse(wj.isLowerLimitEnabled());

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isUpperLimitEnabled());
		Assertions.assertFalse(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isUpperLimitEnabled());
		Assertions.assertFalse(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to the same value.
	 */
	@Test
	public void setLimitsSameSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimits(2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(0.0);
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(3.0);
		Assertions.assertEquals(3.0, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(1.0);
		Assertions.assertFalse(wj.isUpperLimitEnabled());
		Assertions.assertFalse(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(1.0, wj.getLowerLimit());
		Assertions.assertEquals(1.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to different values.
	 */
	@Test
	public void setLimitsDifferentSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimits(2.0, 3.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(3.0, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(1.0);
		Assertions.assertEquals(1.0, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(0.0, 3.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(3.0, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(2.0);
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(0.0, 1.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(1.0, wj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(1.0, 2.0);
		Assertions.assertFalse(wj.isUpperLimitEnabled());
		Assertions.assertFalse(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(1.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the lower limit.
	 */
	@Test
	public void setLowerLimitSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the lower limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLowerLimit(defaultLowerLimit);
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		wj.setLowerLimit(-0.5);
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-0.5, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// now disable the limit, and the lower limit should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLowerLimit(-0.2);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-0.2, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the upper limit.
	 */
	@Test
	public void setUpperLimitSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the upper limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setUpperLimit(defaultUpperLimit);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		wj.setUpperLimit(2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// now disable the limit, and the upper limit should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setUpperLimit(3.0);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(3.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits and enabling them.
	 */
	@Test
	public void setLimitsEnabledSameSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// the limit should already be enabled and the value isn't changing
		// so the bodies should not wake
		wj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// the limit should already be enabled and the value is changing
		// so the bodies should wake
		wj.setLimitsEnabled(2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(2.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setLimitsEnabled(false);
		
		// the limit is not enabled but the value isn't changing
		// so the bodies should still wake
		wj.setLimitsEnabled(1.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(1.0, wj.getLowerLimit());
		Assertions.assertEquals(1.0, wj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the limits to different values and enabling them.
	 */
	@Test
	public void setLimitsEnabledDifferentSleep() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		wj.setLowerLimitEnabled(true);
		wj.setUpperLimitEnabled(true);
		
		// by default the limit is enabled
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// and the limit is already enabled the bodies should remain asleep
		wj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(0.5);
		Assertions.assertEquals(0.5, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(3.0);
		Assertions.assertEquals(3.0, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(0.0, 2.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(2.0, wj.getUpperLimit());
		
		// now disable the limit and make sure they wake
		// even though the limits don't change
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(0.5, 4.0);
		Assertions.assertTrue(wj.isUpperLimitEnabled());
		Assertions.assertTrue(wj.isLowerLimitEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(0.5, wj.getLowerLimit());
		Assertions.assertEquals(4.0, wj.getUpperLimit());
	}
	
	/**
	 * Tests the shift method.
	 */
	@Test
	public void shift() {
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(1.0, wj.getAnchor1().x);
		Assertions.assertEquals(2.0, wj.getAnchor1().y);
		Assertions.assertEquals(1.0, wj.getAnchor2().x);
		Assertions.assertEquals(2.0, wj.getAnchor2().y);
		
		wj.shift(new Vector2(1.0, 3.0));
		
		// nothing should have changed
		Assertions.assertEquals(1.0, wj.getAnchor1().x);
		Assertions.assertEquals(2.0, wj.getAnchor1().y);
		Assertions.assertEquals(1.0, wj.getAnchor2().x);
		Assertions.assertEquals(2.0, wj.getAnchor2().y);
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		WheelJoint<Body> pj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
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
		pj.setMaximumMotorTorque(6);
		pj.setMaximumMotorTorqueEnabled(true);
		pj.setMotorEnabled(true);
		pj.setMotorSpeed(8);
		pj.setSpringRestOffset(1);
		pj.setSpringStiffness(7);
		pj.axialMass = 3;
		pj.bias = 5;
		pj.damping = 1;
		pj.gamma = 4;
		pj.impulse = 5;
		pj.invK = 8;
		pj.lowerLimitImpulse = 7;
		pj.upperLimitImpulse = 4;
		pj.motorImpulse = 6;
		pj.motorMass = 10;
		pj.springImpulse = 10;
		pj.springMass = 7;
		pj.translation = 3;
		pj.xAxis.set(1, 2);
		pj.yAxis.set(4, 5);
		pj.springStiffness = 3;
		pj.s1x = 1;
		pj.s1y = 2;
		pj.s2x = 3;
		pj.s2y = 4;
		pj.wxAxis.set(1, 2);
		pj.wyAxis.set(4, 5);
		
		WheelJoint<Body> pjc = pj.copy();
		
		Assertions.assertNotSame(pj, pjc);
		Assertions.assertNotSame(pj.bodies, pjc.bodies);
		Assertions.assertNotSame(pj.body1, pjc.body1);
		Assertions.assertNotSame(pj.body2, pjc.body2);
		Assertions.assertNotSame(pj.localAnchor1, pjc.localAnchor1);
		Assertions.assertNotSame(pj.localAnchor2, pjc.localAnchor2);
		Assertions.assertNotSame(pj.wxAxis, pjc.wxAxis);
		Assertions.assertNotSame(pj.wyAxis, pjc.wyAxis);
		Assertions.assertNotSame(pj.xAxis, pjc.xAxis);
		Assertions.assertNotSame(pj.yAxis, pjc.yAxis);
		Assertions.assertSame(pjc.body1, pjc.bodies.get(0));
		Assertions.assertSame(pjc.body2, pjc.bodies.get(1));
		Assertions.assertEquals(pj.bodies.size(), pjc.bodies.size());
		Assertions.assertEquals(pj.localAnchor1.x, pjc.localAnchor1.x);
		Assertions.assertEquals(pj.localAnchor1.y, pjc.localAnchor1.y);
		Assertions.assertEquals(pj.localAnchor2.x, pjc.localAnchor2.x);
		Assertions.assertEquals(pj.localAnchor2.y, pjc.localAnchor2.y);
		Assertions.assertEquals(pj.wxAxis.x, pjc.wxAxis.x);
		Assertions.assertEquals(pj.wxAxis.y, pjc.wxAxis.y);
		Assertions.assertEquals(pj.wyAxis.x, pjc.wyAxis.x);
		Assertions.assertEquals(pj.wyAxis.y, pjc.wyAxis.y);
		Assertions.assertEquals(pj.xAxis.x, pjc.xAxis.x);
		Assertions.assertEquals(pj.xAxis.y, pjc.xAxis.y);
		Assertions.assertEquals(pj.yAxis.x, pjc.yAxis.x);
		Assertions.assertEquals(pj.yAxis.y, pjc.yAxis.y);
		
		Assertions.assertNull(pjc.owner);
		Assertions.assertNull(pjc.userData);
		
		Assertions.assertEquals(pj.s1x, pjc.s1x);
		Assertions.assertEquals(pj.s1y, pjc.s1y);
		Assertions.assertEquals(pj.s2x, pjc.s2x);
		Assertions.assertEquals(pj.s2y, pjc.s2y);
		Assertions.assertEquals(pj.axialMass, pjc.axialMass);
		Assertions.assertEquals(pj.bias, pjc.bias);
		Assertions.assertEquals(pj.collisionAllowed, pjc.collisionAllowed);
		Assertions.assertEquals(pj.damping, pjc.damping);
		Assertions.assertEquals(pj.gamma, pjc.gamma);
		Assertions.assertEquals(pj.impulse, pjc.impulse);
		Assertions.assertEquals(pj.invK, pjc.invK);
		Assertions.assertEquals(pj.lowerLimit, pjc.lowerLimit);
		Assertions.assertEquals(pj.lowerLimitEnabled, pjc.lowerLimitEnabled);
		Assertions.assertEquals(pj.lowerLimitImpulse, pjc.lowerLimitImpulse);
		Assertions.assertEquals(pj.upperLimit, pjc.upperLimit);
		Assertions.assertEquals(pj.upperLimitEnabled, pjc.upperLimitEnabled);
		Assertions.assertEquals(pj.upperLimitImpulse, pjc.upperLimitImpulse);
		Assertions.assertEquals(pj.motorEnabled, pjc.motorEnabled);
		Assertions.assertEquals(pj.motorImpulse, pjc.motorImpulse);
		Assertions.assertEquals(pj.motorSpeed, pjc.motorSpeed);
		Assertions.assertEquals(pj.motorMass, pjc.motorMass);
		Assertions.assertEquals(pj.motorMaximumTorque, pjc.motorMaximumTorque);
		Assertions.assertEquals(pj.motorMaximumTorqueEnabled, pjc.motorMaximumTorqueEnabled);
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
		
		WheelJoint<Body> wj = new WheelJoint<Body>(b1, b2, new Vector2(1.0, 2.0), new Vector2(-3.0, 0.5));
		
		Assertions.assertThrows(ClassCastException.class, () -> wj.copy());
	}
}
