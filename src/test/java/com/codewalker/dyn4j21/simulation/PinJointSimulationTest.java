/*
 * Copyright (c) 2010-2020 William Bittle  http://www.dyn4j.org/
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
package com.codewalker.dyn4j21.simulation;

import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.joint.PinJoint;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.world.World;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Used to test the {@link PinJoint} class.
 * @author William Bittle
 * @version 4.0.0
 * @since 1.0.2
 */
public class PinJointSimulationTest {
	/**
	 * Tests the pin joint with a body who has FIXED_LINEAR_VELOCITY as its
	 * mass type.  The pin joint applied at a point on the body should rotate
	 * the body (before it wasn't doing anything).
	 */
	@Test
	public void fixedLinearVelocity() {
		World<Body> w = new World<Body>();
		
		Body body = new Body();
		body.addFixture(Geometry.createCircle(1.0));
		body.setMass(MassType.FIXED_LINEAR_VELOCITY);
		w.addBody(body);
		
		PinJoint<Body> pj = new PinJoint<Body>(body, new Vector2(0.5, 0.0));
		w.addJoint(pj);
		
		pj.setTarget(new Vector2(0.7, 0.5));
		
		double invdt = w.getTimeStep().getInverseDeltaTime();
		w.step(1);
		
		Assertions.assertTrue(pj.getReactionForce(invdt).getMagnitude() > 0);
		Assertions.assertTrue(pj.getSpringForce(invdt) > 0.0);
		Assertions.assertTrue(body.getTransform().getRotationAngle() != 0.0);
		Assertions.assertEquals(0.0, pj.getReactionTorque(invdt));
	}
	
	/**
	 * Tests the pin joint with the spring-damper disabled.
	 */
	@Test
	public void noSpringDamper() {
		World<Body> w = new World<Body>();
		
		Body body = new Body();
		body.addFixture(Geometry.createCircle(1.0));
		body.setMass(MassType.NORMAL);
		w.addBody(body);
		
		Assertions.assertEquals(0.0, body.getWorldCenter().x);
		Assertions.assertEquals(0.0, body.getWorldCenter().y);
		
		PinJoint<Body> pj = new PinJoint<Body>(body, new Vector2(0.0, 0.0));
		pj.setSpringEnabled(false);
		pj.setSpringDamperEnabled(false);
		pj.setMaximumSpringForceEnabled(false);
		
		w.addJoint(pj);
		
		pj.setTarget(new Vector2(0.7, 0.5));
		
		Assertions.assertEquals(0.0, body.getWorldCenter().x);
		Assertions.assertEquals(0.0, body.getWorldCenter().y);
		
		double invdt = w.getTimeStep().getInverseDeltaTime();
		w.step(30);
		
		Assertions.assertTrue(pj.getReactionForce(invdt).getMagnitude() > 0);
		Assertions.assertEquals( 0.0, pj.getReactionTorque(invdt));
		Assertions.assertEquals( 0.0, pj.getSpringForce(invdt));
		Assertions.assertEquals(30.754, pj.getCorrectionForce(invdt), 1e-3);
		Assertions.assertEquals( 0.699, body.getWorldCenter().x, 1e-3);
		Assertions.assertEquals( 0.499, body.getWorldCenter().y, 1e-3);
	}
}
