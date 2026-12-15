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
 * Used to test the {@link WeldJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class WeldJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createSuccess() {
		Vector2 p = new Vector2(2.0, 4.0);
		
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, p);
		
		Assertions.assertEquals(p, wj.getAnchor1());
		Assertions.assertEquals(p, wj.getAnchor2());
		Assertions.assertNotSame(p, wj.getAnchor1());
		Assertions.assertNotSame(p, wj.getAnchor2());
		
		Assertions.assertEquals(0.3, wj.getSpringDampingRatio());
		Assertions.assertEquals(8.0, wj.getSpringFrequency());
		Assertions.assertEquals(0.0, wj.getSpringStiffness());
		Assertions.assertEquals(1000.0, wj.getMaximumSpringTorque());
		Assertions.assertEquals(0.0, wj.getLimitsReferenceAngle());
		Assertions.assertEquals(0.0, wj.getLowerLimit());
		Assertions.assertEquals(0.0, wj.getUpperLimit());
		
		Assertions.assertEquals(b1, wj.getBody1());
		Assertions.assertEquals(b2, wj.getBody2());
		
		Assertions.assertEquals(null, wj.getOwner());
		Assertions.assertEquals(null, wj.getUserData());
		Assertions.assertEquals(b2, wj.getOtherBody(b1));
		
		Assertions.assertEquals(false, wj.isCollisionAllowed());
		Assertions.assertEquals(false, wj.isSpringDamperEnabled());
		Assertions.assertEquals(false, wj.isSpringEnabled());
		Assertions.assertEquals(false, wj.isMaximumSpringTorqueEnabled());
		Assertions.assertEquals(false, wj.isLimitsEnabled());
		
		Assertions.assertNotNull(wj.toString());
	}

	/**
	 * Tests the create method passing a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new WeldJoint<Body>(null, b2, new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new WeldJoint<Body>(b1, null, new Vector2()));
	}
	
	/**
	 * Tests the create method passing a null anchor.
	 */
	@Test
	public void createWithNullAnchor() {
		Assertions.assertThrows(NullPointerException.class, () -> new WeldJoint<Body>(b1, b2, null));
	}
	
	/**
	 * Tests the create method passing the same body.
	 */
	@Test
	public void createWithSameBody() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new WeldJoint<Body>(b1, b1, new Vector2()));
	}
	

	/**
	 * Tests the isSpringEnabled method.
	 */
	@Test
	public void isSpringEnabled() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertFalse(wj.isSpringEnabled());
		
		wj.setSpringFrequency(1.0);
		Assertions.assertFalse(wj.isSpringEnabled());
		
		wj.setSpringEnabled(true);
		Assertions.assertTrue(wj.isSpringEnabled());

		wj.setSpringFrequency(50.0);
		Assertions.assertTrue(wj.isSpringEnabled());
		
		wj.setSpringEnabled(false);
		Assertions.assertFalse(wj.isSpringEnabled());
	}

	/**
	 * Tests the isSpringDamperEnabled method.
	 */
	@Test
	public void isSpringDamperEnabled() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertFalse(wj.isSpringDamperEnabled());
		
		wj.setSpringFrequency(1.0);
		Assertions.assertFalse(wj.isSpringDamperEnabled());
		
		wj.setSpringDampingRatio(0.4);
		Assertions.assertFalse(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(false);
		Assertions.assertFalse(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(true);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
		
		wj.setSpringEnabled(false);
		wj.setSpringDamperEnabled(true);
		Assertions.assertTrue(wj.isSpringDamperEnabled());
	}
	
	/**
	 * Tests valid damping ratio values.
	 */
	@Test
	public void setSpringDampingRatio() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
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
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringDampingRatio(-1.0));
	}
	
	/**
	 * Tests a greater than one damping ratio value.
	 */
	@Test
	public void setDampingRatioGreaterThan1() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringDampingRatio(2.0));
	}
	
	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringFrequency() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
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
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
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
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringStiffness(-0.3));
	}

	/**
	 * Tests valid frequency values.
	 */
	@Test
	public void setSpringStiffness() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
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
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setSpringFrequency(-0.3));
	}

	/**
	 * Tests setting a negative maximum force.
	 */
	@Test
	public void setSpringMaximumForceNegative() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		Assertions.assertThrows(IllegalArgumentException.class, () -> wj.setMaximumSpringTorque(-1.0));
	}
	
	/**
	 * Tests setting the maximum force.
	 */
	@Test
	public void setSpringMaximumForce() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		wj.setMaximumSpringTorque(0.0);
		Assertions.assertEquals(0.0, wj.getMaximumSpringTorque());
		
		wj.setMaximumSpringTorque(0.001);
		Assertions.assertEquals(0.001, wj.getMaximumSpringTorque());
		
		wj.setMaximumSpringTorque(1.0);
		Assertions.assertEquals(1.0, wj.getMaximumSpringTorque());
		
		wj.setMaximumSpringTorque(1000);
		Assertions.assertEquals(1000.0, wj.getMaximumSpringTorque());

		wj.setSpringEnabled(false);
		wj.setMaximumSpringTorqueEnabled(false);
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake them because its not enabled
		wj.setMaximumSpringTorque(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// this won't wake the bodies because the spring isn't enabled
		wj.setMaximumSpringTorqueEnabled(true);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());

		// enable the spring
		wj.setSpringEnabled(true);
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this won't wake the bodies because it's the same value
		wj.setMaximumSpringTorque(0.5);
		Assertions.assertTrue(this.b1.isAtRest());
		Assertions.assertTrue(this.b2.isAtRest());
		
		// this should wake them
		wj.setMaximumSpringTorque(0.6);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
		
		this.b1.setAtRest(true);
		this.b2.setAtRest(true);
		
		// this should wake them
		wj.setMaximumSpringTorqueEnabled(false);
		Assertions.assertFalse(this.b1.isAtRest());
		Assertions.assertFalse(this.b2.isAtRest());
	}

	/**
	 * Tests spring stiffness/frequency calculations
	 */
	@Test
	public void computeSpringStiffnessFrequency() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		wj.setSpringEnabled(true);
		wj.setSpringDamperEnabled(true);
		wj.setSpringFrequency(8.0);
		wj.setSpringDampingRatio(0.5);
		
		wj.updateSpringCoefficients();
		
		Assertions.assertEquals(8.0, wj.springFrequency);
		Assertions.assertEquals(0.5, wj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_FREQUENCY, wj.getSpringMode());
		Assertions.assertEquals(1984.401, wj.springStiffness, 1e-3);
		
		wj.setSpringStiffness(1000.0);
		wj.updateSpringCoefficients();
		
		Assertions.assertEquals(5.679, wj.springFrequency, 1e-3);
		Assertions.assertEquals(0.5, wj.springDampingRatio);
		Assertions.assertEquals(AbstractJoint.SPRING_MODE_STIFFNESS, wj.getSpringMode());
		Assertions.assertEquals(1000.0, wj.springStiffness, 1e-3);
	}
	
	/**
	 * Tests the successful setting of the maximum angle.
	 */
	@Test
	public void setUpperLimitSuccess() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		wj.setUpperLimit(Math.toRadians(10));
		
		Assertions.assertEquals(Math.toRadians(10), wj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum angle.
	 */
	@Test
	public void setLowerLimit() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		wj.setLowerLimit(Math.toRadians(-10));
		
		Assertions.assertEquals(Math.toRadians(-10), wj.getLowerLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimits() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		wj.setLimits(Math.toRadians(-30), Math.toRadians(20));
		
		Assertions.assertEquals(Math.toRadians(-30), wj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(20), wj.getUpperLimit(), 1e-6);
	}
	
	/**
	 * Tests the successful setting of the minimum and maximum angle.
	 */
	@Test
	public void setUpperAndLowerLimitsToSameValue() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		wj.setLimits(Math.toRadians(30));
		
		Assertions.assertEquals(Math.toRadians(30), wj.getLowerLimit(), 1e-6);
		Assertions.assertEquals(Math.toRadians(30), wj.getUpperLimit(), 1e-6);
	}

	/**
	 * Tests the get/set for the reference angle.
	 */
	@Test
	public void setLimitsReferenceAngle() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		Assertions.assertEquals(0.0, wj.getLimitsReferenceAngle());
	
		wj.setLimitsReferenceAngle(Math.toRadians(30.0));
		
		Assertions.assertEquals(Math.toRadians(30.0), wj.getLimitsReferenceAngle());
	}

	/**
	 * Tests setting the reference angle.
	 */
	@Test
	public void setLimitsReferenceAngleSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we set it to the same value, the bodies should not wake
		wj.setLimitsReferenceAngle(0.0);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		wj.setLimitsReferenceAngle(1.0);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitEnabledSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// lets disable it first and ensure that the bodies are awake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to the same value.
	 */
	@Test
	public void setLimitsSameSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLimits(defaultLowerLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimits(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(-Math.PI);
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(-Math.PI);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(-Math.PI, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits to different values.
	 */
	@Test
	public void setLimitsDifferentSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLimits(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(-2*Math.PI);
		Assertions.assertEquals(-2*Math.PI, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// now disable the limit, and the limits should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimits(Math.PI, 2*Math.PI);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the lower limit.
	 */
	@Test
	public void setLowerLimitSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the lower limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setLowerLimit(defaultLowerLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		wj.setLowerLimit(-Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// now disable the limit, and the lower limit should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLowerLimit(-2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(-2*Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the upper limit.
	 */
	@Test
	public void setUpperLimitSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the upper limit to the current value - since the value hasn't changed
		// the bodies should remain asleep
		wj.setUpperLimit(defaultUpperLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limit to a different value - the bodies should wake up
		wj.setUpperLimit(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// now disable the limit, and the upper limit should change
		// but the bodies should not wake
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setUpperLimit(2*Math.PI);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(2*Math.PI, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when changing the limits and enabling them.
	 */
	@Test
	public void setLimitsEnabledSameSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// the limit should already be enabled and the value isn't changing
		// so the bodies should not wake
		wj.setLimitsEnabled(defaultLowerLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// the limit should already be enabled and the value is changing
		// so the bodies should wake
		wj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setLimitsEnabled(false);
		
		// the limit is not enabled but the value isn't changing
		// so the bodies should still wake
		wj.setLimitsEnabled(Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
	}

	/**
	 * Tests the sleep interaction when changing the limits to different values and enabling them.
	 */
	@Test
	public void setLimitsEnabledDifferentSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is enabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		// the default upper and lower limits should be equal
		double defaultLowerLimit = wj.getLowerLimit();
		double defaultUpperLimit = wj.getUpperLimit();
		Assertions.assertEquals(defaultLowerLimit, defaultUpperLimit);

		// the bodies should be initially awake
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());

		// then put the bodies to sleep
		wj.setLimitsEnabled(true);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the limits to the current value - since the value hasn't changed
		// and the limit is already enabled the bodies should remain asleep
		wj.setLimitsEnabled(defaultLowerLimit, defaultUpperLimit);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultLowerLimit, wj.getLowerLimit());
		Assertions.assertEquals(defaultUpperLimit, wj.getUpperLimit());
		
		// set the limits to a different value - the bodies should wake up
		wj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the lower limit value changes
		wj.setLowerLimit(-2*Math.PI);
		Assertions.assertEquals(-2*Math.PI, wj.getLowerLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// test the scenario where only the upper limit value changes
		wj.setUpperLimit(2*Math.PI);
		Assertions.assertEquals(2*Math.PI, wj.getUpperLimit());
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
		
		// now disable the limit and make sure they wake
		// even though the limits don't change
		wj.setLimitsEnabled(false);
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		wj.setLimitsEnabled(-Math.PI, Math.PI);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(-Math.PI, wj.getLowerLimit());
		Assertions.assertEquals(Math.PI, wj.getUpperLimit());
	}
	
	/**
	 * Tests the sleep interaction when enabling/disabling the limits.
	 */
	@Test
	public void setLimitsEnabledSleep() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2());
		
		// by default the limit is disabled
		Assertions.assertFalse(wj.isLimitsEnabled());
		
		wj.setLimitsEnabled(true);
		
		// lets disable it first and ensure that the bodies are awake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// then put the bodies to sleep
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// if we disable it again, the bodies should not wake
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// when we enable it, we should awake the bodies
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		
		// if we enable it when it's already enabled and the bodies are asleep
		// it should not wake the bodies
		b1.setAtRest(true);
		b2.setAtRest(true);
		wj.setLimitsEnabled(true);
		Assertions.assertTrue(wj.isLimitsEnabled());
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		
		// if we disable the limit, then the bodies should be reawakened
		wj.setLimitsEnabled(false);
		Assertions.assertFalse(wj.isLimitsEnabled());
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
	}

	/**
	 * Tests the shift method.
	 */
	@Test
	public void shift() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		
		Assertions.assertEquals(-3.0, wj.getAnchor1().x);
		Assertions.assertEquals(0.5, wj.getAnchor1().y);
		Assertions.assertEquals(-3.0, wj.getAnchor2().x);
		Assertions.assertEquals(0.5, wj.getAnchor2().y);
		
		wj.shift(new Vector2(1.0, 3.0));
		
		// nothing should have changed
		Assertions.assertEquals(-3.0, wj.getAnchor1().x);
		Assertions.assertEquals(0.5, wj.getAnchor1().y);
		Assertions.assertEquals(-3.0, wj.getAnchor2().x);
		Assertions.assertEquals(0.5, wj.getAnchor2().y);
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		wj.setCollisionAllowed(true);
		wj.setLimits(2, 5);
		wj.setLimitsEnabled(true);
		wj.setOwner(new Object());
		wj.setUserData(new Object());
		wj.setLimitsReferenceAngle(2);
		wj.setMaximumSpringTorque(4);
		wj.setMaximumSpringTorqueEnabled(true);
		wj.setSpringDamperEnabled(true);
		wj.setSpringDampingRatio(0.3);
		wj.setSpringEnabled(true);
		wj.setSpringFrequency(4.0);
		wj.setSpringStiffness(0.4);
		wj.angle = 2;
		wj.axialMass = 3;
		wj.impulse.set(3, 4, 5);
		wj.K.m00 = 2;
		wj.K.m01 = 3;
		wj.K.m02 = 4;
		wj.K.m10 = 4;
		wj.K.m11 = 5;
		wj.K.m12 = 6;
		wj.K.m20 = 7;
		wj.K.m21 = 2;
		wj.K.m22 = 1;
		wj.lowerLimitImpulse = 5;
		wj.r1.set(4, 5);
		wj.r2.set(9, 5);
		wj.referenceAngle = 3;
		wj.upperLimitImpulse = 7;
		wj.bias = 4;
		wj.damping = 3;
		wj.gamma = 6;
		wj.springImpulse = 5;
		wj.springMass = 6;
		
		WeldJoint<Body> wjc = wj.copy();
		
		Assertions.assertNotSame(wj, wjc);
		Assertions.assertNotSame(wj.bodies, wjc.bodies);
		Assertions.assertNotSame(wj.body1, wjc.body1);
		Assertions.assertNotSame(wj.body2, wjc.body2);
		Assertions.assertNotSame(wj.impulse, wjc.impulse);
		Assertions.assertNotSame(wj.K, wjc.K);
		Assertions.assertNotSame(wj.localAnchor1, wjc.localAnchor1);
		Assertions.assertNotSame(wj.localAnchor2, wjc.localAnchor2);
		Assertions.assertNotSame(wj.r1, wjc.r1);
		Assertions.assertNotSame(wj.r2, wjc.r2);
		Assertions.assertSame(wjc.body1, wjc.bodies.get(0));
		Assertions.assertSame(wjc.body2, wjc.bodies.get(1));
		Assertions.assertEquals(wj.bodies.size(), wjc.bodies.size());
		Assertions.assertEquals(wj.impulse.x, wjc.impulse.x);
		Assertions.assertEquals(wj.impulse.y, wjc.impulse.y);
		Assertions.assertEquals(wj.K.m00, wjc.K.m00);
		Assertions.assertEquals(wj.K.m01, wjc.K.m01);
		Assertions.assertEquals(wj.K.m10, wjc.K.m10);
		Assertions.assertEquals(wj.K.m11, wjc.K.m11);
		Assertions.assertEquals(wj.localAnchor1.x, wjc.localAnchor1.x);
		Assertions.assertEquals(wj.localAnchor1.y, wjc.localAnchor1.y);
		Assertions.assertEquals(wj.localAnchor2.x, wjc.localAnchor2.x);
		Assertions.assertEquals(wj.localAnchor2.y, wjc.localAnchor2.y);
		Assertions.assertEquals(wj.r1.x, wjc.r1.x);
		Assertions.assertEquals(wj.r1.y, wjc.r1.y);
		Assertions.assertEquals(wj.r2.x, wjc.r2.x);
		Assertions.assertEquals(wj.r2.y, wjc.r2.y);
		
		Assertions.assertNull(wjc.owner);
		Assertions.assertNull(wjc.userData);
		
		Assertions.assertEquals(wj.angle, wjc.angle);
		Assertions.assertEquals(wj.axialMass, wjc.axialMass);
		Assertions.assertEquals(wj.bias, wjc.bias);
		Assertions.assertEquals(wj.collisionAllowed, wjc.collisionAllowed);
		Assertions.assertEquals(wj.damping, wjc.damping);
		Assertions.assertEquals(wj.gamma, wjc.gamma);
		Assertions.assertEquals(wj.limitsEnabled, wjc.limitsEnabled);
		Assertions.assertEquals(wj.lowerLimit, wjc.lowerLimit);
		Assertions.assertEquals(wj.lowerLimitImpulse, wjc.lowerLimitImpulse);
		Assertions.assertEquals(wj.springDamperEnabled, wjc.springDamperEnabled);
		Assertions.assertEquals(wj.springDampingRatio, wjc.springDampingRatio);
		Assertions.assertEquals(wj.springEnabled, wjc.springEnabled);
		Assertions.assertEquals(wj.springFrequency, wjc.springFrequency);
		Assertions.assertEquals(wj.springImpulse, wjc.springImpulse);
		Assertions.assertEquals(wj.springMass, wjc.springMass);
		Assertions.assertEquals(wj.springMaximumTorque, wjc.springMaximumTorque);
		Assertions.assertEquals(wj.springMaximumTorqueEnabled, wjc.springMaximumTorqueEnabled);
		Assertions.assertEquals(wj.springMode, wjc.springMode);
		Assertions.assertEquals(wj.springStiffness, wjc.springStiffness);
		Assertions.assertEquals(wj.referenceAngle, wjc.referenceAngle);
		Assertions.assertEquals(wj.upperLimit, wjc.upperLimit);
		Assertions.assertEquals(wj.upperLimitImpulse, wjc.upperLimitImpulse);
		
		// test overriding the bodies
		wjc = wj.copy(b1, b2);
		
		Assertions.assertNotSame(wj, wjc);
		Assertions.assertNotSame(wj.bodies, wjc.bodies);
		Assertions.assertSame(wj.body1, wjc.body1);
		Assertions.assertSame(wj.body2, wjc.body2);
		Assertions.assertSame(wjc.body1, wjc.bodies.get(0));
		Assertions.assertSame(wjc.body2, wjc.bodies.get(1));
		Assertions.assertEquals(wj.bodies.size(), wjc.bodies.size());
		
		// test overriding body1
		wjc = wj.copy(b1, null);
		
		Assertions.assertNotSame(wj, wjc);
		Assertions.assertNotSame(wj.bodies, wjc.bodies);
		Assertions.assertSame(wj.body1, wjc.body1);
		Assertions.assertNotSame(wj.body2, wjc.body2);
		Assertions.assertSame(wjc.body1, wjc.bodies.get(0));
		Assertions.assertSame(wjc.body2, wjc.bodies.get(1));
		Assertions.assertEquals(wj.bodies.size(), wjc.bodies.size());

		// test overriding body2
		wjc = wj.copy(null, b2);
		
		Assertions.assertNotSame(wj, wjc);
		Assertions.assertNotSame(wj.bodies, wjc.bodies);
		Assertions.assertNotSame(wj.body1, wjc.body1);
		Assertions.assertSame(wj.body2, wjc.body2);
		Assertions.assertSame(wjc.body1, wjc.bodies.get(0));
		Assertions.assertSame(wjc.body2, wjc.bodies.get(1));
		Assertions.assertEquals(wj.bodies.size(), wjc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		WeldJoint<Body> wj = new WeldJoint<Body>(b1, b2, new Vector2(-3.0, 0.5));
		
		Assertions.assertThrows(ClassCastException.class, () -> wj.copy());
	}
}
