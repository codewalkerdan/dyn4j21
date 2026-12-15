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
 * Used to test the {@link MotorJoint} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.0.0
 */
public class MotorJointTest extends BaseJointTest {
	/**
	 * Tests the successful creation case.
	 */
	@Test
	public void createWithTwoDifferentBodies() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);

		Assertions.assertEquals(0.0, mj.getAngularTarget());
		Assertions.assertEquals(b2.getWorldCenter(), mj.getLinearTarget());
		
		Assertions.assertEquals(0.3, mj.getCorrectionFactor());
		
		Assertions.assertEquals(1000.0, mj.getMaximumForce());
		Assertions.assertEquals(1000.0, mj.getMaximumTorque());
		
		Assertions.assertEquals(b1, mj.getBody1());
		Assertions.assertEquals(b2, mj.getBody2());
		
		Assertions.assertEquals(null, mj.getOwner());
		Assertions.assertEquals(null, mj.getUserData());
		Assertions.assertEquals(b2, mj.getOtherBody(b1));
		
		Assertions.assertEquals(false, mj.isCollisionAllowed());
		
		Assertions.assertNotNull(mj.toString());
	}
	
	/**
	 * Tests the create method passing a null body2.
	 */
	@Test
	public void createWithNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new MotorJoint<Body>(b1, null));
	}
	
	/**
	 * Tests the create method passing a null body1.
	 */
	@Test
	public void createWithNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new MotorJoint<Body>(null, b2));
	}
	
	/**
	 * Tests the create method passing the same body.
	 */
	@Test
	public void createWithSameBody() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new MotorJoint<Body>(b1, b1));
	}
	
	/**
	 * Tests valid correction factor values.
	 */
	@Test
	public void setValidCorrectionFactor() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		mj.setCorrectionFactor(0.0);
		Assertions.assertEquals(0.0, mj.getCorrectionFactor());
		
		mj.setCorrectionFactor(0.5);
		Assertions.assertEquals(0.5, mj.getCorrectionFactor());
		
		mj.setCorrectionFactor(1.0);
		Assertions.assertEquals(1.0, mj.getCorrectionFactor());
	}
	
	/**
	 * Tests a negative correction factor value.
	 */
	@Test
	public void setNegativeCorrectionFactor() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		Assertions.assertThrows(IllegalArgumentException.class, () -> mj.setCorrectionFactor(-1.0));
	}

	/**
	 * Tests a correction factor value greater than 1.
	 */
	@Test
	public void setCorrectionFactorGreaterThan1() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		Assertions.assertThrows(IllegalArgumentException.class, () -> mj.setCorrectionFactor(1.1));
	}

	/**
	 * Tests valid maximum torque values.
	 */
	@Test
	public void setMaximumTorque() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		mj.setMaximumTorque(0.0);
		Assertions.assertEquals(0.0, mj.getMaximumTorque());
		
		mj.setMaximumTorque(10.0);
		Assertions.assertEquals(10.0, mj.getMaximumTorque());
		
		mj.setMaximumTorque(2548.0);
		Assertions.assertEquals(2548.0, mj.getMaximumTorque());
	}
	
	/**
	 * Tests a negative maximum torque value.
	 */
	@Test
	public void setNegativeMaximumTorque() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		Assertions.assertThrows(IllegalArgumentException.class, () -> mj.setMaximumTorque(-2.0));
	}
	
	/**
	 * Tests valid maximum force values.
	 */
	@Test
	public void setMaximumForce() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		mj.setMaximumForce(0.0);
		Assertions.assertEquals(0.0, mj.getMaximumForce());
		
		mj.setMaximumForce(10.0);
		Assertions.assertEquals(10.0, mj.getMaximumForce());
		
		mj.setMaximumForce(2548.0);
		Assertions.assertEquals(2548.0, mj.getMaximumForce());
	}
	
	/**
	 * Tests a negative maximum force value.
	 */
	@Test
	public void setNegativeMaximumForce() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		Assertions.assertThrows(IllegalArgumentException.class, () -> mj.setMaximumForce(-2.0));
	}
	
	/**
	 * Tests the body's sleep state when changing the linear target.
	 */
	@Test
	public void setLinearTargetSleep() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		Vector2 defaultLinearTarget = mj.getLinearTarget();
		
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertTrue(defaultLinearTarget.equals(mj.getLinearTarget()));
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the target to the same value
		mj.setLinearTarget(defaultLinearTarget);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertTrue(defaultLinearTarget.equals(mj.getLinearTarget()));
		
		// set the target to a different value and make
		// sure the bodies are awakened
		Vector2 target = new Vector2(1.0, 1.0);
		mj.setLinearTarget(target);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertTrue(target.equals(mj.getLinearTarget()));
		
		// set the target to the same value
		b1.setAtRest(true);
		b2.setAtRest(true);
		mj.setLinearTarget(target);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertTrue(target.equals(mj.getLinearTarget()));
	}

	/**
	 * Tests the body's sleep state when changing the angular target.
	 */
	@Test
	public void setAngularTargetSleep() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		double defaultAngularTarget = mj.getAngularTarget();
		
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(defaultAngularTarget, mj.getAngularTarget());
		
		b1.setAtRest(true);
		b2.setAtRest(true);
		
		// set the target to the same value
		mj.setAngularTarget(defaultAngularTarget);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(defaultAngularTarget, mj.getAngularTarget());
		
		// set the target to a different value and make
		// sure the bodies are awakened
		mj.setAngularTarget(1.0);
		Assertions.assertFalse(b1.isAtRest());
		Assertions.assertFalse(b2.isAtRest());
		Assertions.assertEquals(1.0, mj.getAngularTarget());
		
		// set the target to the same value
		b1.setAtRest(true);
		b2.setAtRest(true);
		mj.setAngularTarget(1.0);
		Assertions.assertTrue(b1.isAtRest());
		Assertions.assertTrue(b2.isAtRest());
		Assertions.assertEquals(1.0, mj.getAngularTarget());
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		mj.setCollisionAllowed(true);
		mj.setOwner(new Object());
		mj.setUserData(new Object());
		mj.setMaximumForce(5);
		mj.setMaximumTorque(9);
		mj.setAngularTarget(Math.toRadians(40));
		mj.setCorrectionFactor(0.1);
		mj.setLinearTarget(3, 4);
		mj.angularError = 1;
		mj.angularImpulse = 7;
		mj.angularMass = 4;
		mj.K.m00 = 1;
		mj.K.m01 = 2;
		mj.K.m10 = 3;
		mj.K.m11 = 4;
		mj.linearError.set(2, 1);
		mj.linearImpulse.set(2, 3);
		
		MotorJoint<Body> mjc = mj.copy();
		
		Assertions.assertNotSame(mj, mjc);
		Assertions.assertNotSame(mj.bodies, mjc.bodies);
		Assertions.assertNotSame(mj.body1, mjc.body1);
		Assertions.assertNotSame(mj.body2, mjc.body2);
		Assertions.assertNotSame(mj.K, mjc.K);
		Assertions.assertNotSame(mj.linearError, mjc.linearError);
		Assertions.assertNotSame(mj.linearImpulse, mjc.linearImpulse);
		Assertions.assertNotSame(mj.linearTarget, mjc.linearTarget);
		Assertions.assertNotSame(mj.r1, mjc.r1);
		Assertions.assertNotSame(mj.r2, mjc.r2);
		Assertions.assertSame(mjc.body1, mjc.bodies.get(0));
		Assertions.assertSame(mjc.body2, mjc.bodies.get(1));
		Assertions.assertEquals(mj.bodies.size(), mjc.bodies.size());
		Assertions.assertEquals(mj.linearError.x, mjc.linearError.x);
		Assertions.assertEquals(mj.linearError.y, mjc.linearError.y);
		Assertions.assertEquals(mj.linearImpulse.x, mjc.linearImpulse.x);
		Assertions.assertEquals(mj.linearImpulse.y, mjc.linearImpulse.y);
		Assertions.assertEquals(mj.linearTarget.y, mjc.linearTarget.y);
		Assertions.assertEquals(mj.linearTarget.y, mjc.linearTarget.y);
		Assertions.assertEquals(mj.K.m00, mjc.K.m00);
		Assertions.assertEquals(mj.K.m01, mjc.K.m01);
		Assertions.assertEquals(mj.K.m10, mjc.K.m10);
		Assertions.assertEquals(mj.K.m11, mjc.K.m11);
		
		Assertions.assertNull(mjc.owner);
		Assertions.assertNull(mjc.userData);
		
		Assertions.assertEquals(mj.angularError, mjc.angularError);
		Assertions.assertEquals(mj.angularImpulse, mjc.angularImpulse);
		Assertions.assertEquals(mj.angularMass, mjc.angularMass);
		Assertions.assertEquals(mj.angularTarget, mjc.angularTarget);
		Assertions.assertEquals(mj.collisionAllowed, mjc.collisionAllowed);
		Assertions.assertEquals(mj.correctionFactor, mjc.correctionFactor);
		Assertions.assertEquals(mj.maximumForce, mjc.maximumForce);
		Assertions.assertEquals(mj.maximumTorque, mjc.maximumTorque);
		
		// test overriding the bodies
		mjc = mj.copy(b1, b2);
		
		Assertions.assertNotSame(mj, mjc);
		Assertions.assertNotSame(mj.bodies, mjc.bodies);
		Assertions.assertSame(mj.body1, mjc.body1);
		Assertions.assertSame(mj.body2, mjc.body2);
		Assertions.assertSame(mjc.body1, mjc.bodies.get(0));
		Assertions.assertSame(mjc.body2, mjc.bodies.get(1));
		Assertions.assertEquals(mj.bodies.size(), mjc.bodies.size());
		
		// test overriding body1
		mjc = mj.copy(b1, null);
		
		Assertions.assertNotSame(mj, mjc);
		Assertions.assertNotSame(mj.bodies, mjc.bodies);
		Assertions.assertSame(mj.body1, mjc.body1);
		Assertions.assertNotSame(mj.body2, mjc.body2);
		Assertions.assertSame(mjc.body1, mjc.bodies.get(0));
		Assertions.assertSame(mjc.body2, mjc.bodies.get(1));
		Assertions.assertEquals(mj.bodies.size(), mjc.bodies.size());

		// test overriding body2
		mjc = mj.copy(null, b2);
		
		Assertions.assertNotSame(mj, mjc);
		Assertions.assertNotSame(mj.bodies, mjc.bodies);
		Assertions.assertNotSame(mj.body1, mjc.body1);
		Assertions.assertSame(mj.body2, mjc.body2);
		Assertions.assertSame(mjc.body1, mjc.bodies.get(0));
		Assertions.assertSame(mjc.body2, mjc.bodies.get(1));
		Assertions.assertEquals(mj.bodies.size(), mjc.bodies.size());
	}
	
	/**
	 * Test the copy fail fast.
	 */
	@Test
	public void copyFailed() {
		TestBody b1 = new TestBody();
		TestBody b2 = new TestBody();
		
		MotorJoint<Body> mj = new MotorJoint<Body>(b1, b2);
		
		Assertions.assertThrows(ClassCastException.class, () -> mj.copy());
	}
}
