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
package com.codewalker.dyn4j21.world;

import java.util.Arrays;
import java.util.List;

import com.codewalker.dyn4j21.collision.BasicCollisionItem;
import com.codewalker.dyn4j21.collision.BasicCollisionPair;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.manifold.Manifold;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.dynamics.PhysicsBody;
import com.codewalker.dyn4j21.dynamics.Settings;
import com.codewalker.dyn4j21.dynamics.TimeStep;
import com.codewalker.dyn4j21.dynamics.contact.Contact;
import com.codewalker.dyn4j21.dynamics.contact.ContactConstraint;
import com.codewalker.dyn4j21.dynamics.contact.ContactConstraintSolver;
import com.codewalker.dyn4j21.dynamics.contact.ContactUpdateHandler;
import com.codewalker.dyn4j21.dynamics.contact.SequentialImpulses;
import com.codewalker.dyn4j21.dynamics.joint.AbstractJoint;
import com.codewalker.dyn4j21.dynamics.joint.AngleJoint;
import com.codewalker.dyn4j21.dynamics.joint.DistanceJoint;
import com.codewalker.dyn4j21.dynamics.joint.Joint;
import com.codewalker.dyn4j21.dynamics.joint.PinJoint;
import com.codewalker.dyn4j21.dynamics.joint.RevoluteJoint;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the {@link ConstraintGraph} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.0.0
 */
public class ConstraintGraphTest {
	/**
	 * Tests the constructors with various parameters.
	 */
	@Test
	public void create() {
		new ConstraintGraph<Body>();
		new ConstraintGraph<Body>(10, 5);
		new ConstraintGraph<Body>(-1, 5);
		new ConstraintGraph<Body>(0, 5);
		new ConstraintGraph<Body>(5, -5);
		new ConstraintGraph<Body>(10, 0);
	}
	
	/**
	 * Tests the addBody method.
	 */
	@Test
	public void addBody() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		Body b1 = new Body();
		
		g.addBody(b1);
		
		Assertions.assertTrue(g.containsBody(b1));
		
		ConstraintGraphNode<Body> node = g.getNode(b1);
		Assertions.assertNotNull(node);
		Assertions.assertEquals(node.body, b1);
		Assertions.assertNotNull(node.joints);
		Assertions.assertNotNull(node.jointsUnmodifiable);
		Assertions.assertNotNull(node.contactConstraints);
		Assertions.assertNotNull(node.contactConstraintsUnmodifiable);
		
		Assertions.assertEquals(node.getBody(), b1);
		Assertions.assertNotNull(node.getJoints());
		Assertions.assertNotNull(node.getContactConstraints());
		
		// test adding again (no error, but no side effect either)
		g.addBody(b1);
		
		Assertions.assertTrue(g.containsBody(b1));
		
		node = g.getNode(b1);
		Assertions.assertNotNull(node);
		Assertions.assertEquals(node.body, b1);
		Assertions.assertNotNull(node.joints);
		Assertions.assertNotNull(node.jointsUnmodifiable);
		Assertions.assertNotNull(node.contactConstraints);
		Assertions.assertNotNull(node.contactConstraintsUnmodifiable);
		
		Assertions.assertEquals(node.getBody(), b1);
		Assertions.assertNotNull(node.getJoints());
		Assertions.assertNotNull(node.getContactConstraints());		
	}
	
	/**
	 * Tests the addContactConstraint method.
	 */
	@Test
	public void addContactConstraint() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		g.addBody(b1);
		g.addBody(b2);
		
		ContactConstraint<Body> cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc);
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.containsContactConstraint(cc));
		
		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(1, n1.contactConstraints.size());
		Assertions.assertEquals(cc, n1.contactConstraints.get(0));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(1, n2.contactConstraints.size());
		Assertions.assertEquals(cc, n2.contactConstraints.get(0));
		
		// it's reference equals, so check that
		cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		Assertions.assertFalse(g.containsContactConstraint(cc));
	}
	
	/**
	 * Tests the addContactConstraint method when the bodies haven't been added.
	 */
	@Test
	public void addContactConstraintBodiesNotAdded() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		ContactConstraint<Body> cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc);
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.containsContactConstraint(cc));
		
		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(1, n1.contactConstraints.size());
		Assertions.assertEquals(cc, n1.contactConstraints.get(0));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(1, n2.contactConstraints.size());
		Assertions.assertEquals(cc, n2.contactConstraints.get(0));
	}
	
	/**
	 * Tests the addJoint method.
	 */
	@Test
	public void addJoint() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		g.addJoint(j);

		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(1, n1.joints.size());
		Assertions.assertEquals(j, n1.joints.get(0));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(1, n2.joints.size());
		Assertions.assertEquals(j, n2.joints.get(0));

		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.containsJoint(j));
		
		// it's reference equals, so check that
		j = new AngleJoint<Body>(b1, b2);
		Assertions.assertFalse(g.containsJoint(j));
	}
	
	/**
	 * Tests the addJoint method when the bodies haven't been added.
	 */
	@Test
	public void addJointBodiesNotAdded() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		g.addJoint(j);

		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(1, n1.joints.size());
		Assertions.assertEquals(j, n1.joints.get(0));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(1, n2.joints.size());
		Assertions.assertEquals(j, n2.joints.get(0));

		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.containsJoint(j));
		
		// it's reference equals, so check that
		j = new AngleJoint<Body>(b1, b2);
		Assertions.assertFalse(g.containsJoint(j));
	}
	
	/**
	 * Tests the removeAllContactConstraints method.
	 */
	@Test
	public void removeAllContactConstraints() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		g.addBody(b1);
		g.addBody(b2);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc1);
		
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc2);

		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(2, n1.contactConstraints.size());
		Assertions.assertEquals(cc1, n1.contactConstraints.get(0));
		Assertions.assertEquals(cc2, n1.contactConstraints.get(1));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(2, n2.contactConstraints.size());
		Assertions.assertEquals(cc1, n2.contactConstraints.get(0));
		Assertions.assertEquals(cc2, n2.contactConstraints.get(1));
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));
		
		g.removeAllContactConstraints();

		n1 = g.getNode(b1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		
		n2 = g.getNode(b2);
		Assertions.assertEquals(0, n2.contactConstraints.size());
		
		Assertions.assertFalse(g.isInContact(b1, b2));
		Assertions.assertFalse(g.containsContactConstraint(cc1));
		Assertions.assertFalse(g.containsContactConstraint(cc2));
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
	}
	
	/**
	 * Tests the removeAllJoints method.
	 */
	@Test
	public void removeAllJoints() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		g.addJoint(j1);
		g.addJoint(j2);
		
		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(2, n1.joints.size());
		Assertions.assertEquals(j1, n1.joints.get(0));
		Assertions.assertEquals(j2, n1.joints.get(1));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(2, n2.joints.size());
		Assertions.assertEquals(j1, n2.joints.get(0));
		Assertions.assertEquals(j2, n2.joints.get(1));
		
		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.containsJoint(j1));
		Assertions.assertTrue(g.containsJoint(j2));
		
		g.removeAllJoints();
		
		n1 = g.getNode(b1);
		Assertions.assertEquals(0, n1.joints.size());
		
		n2 = g.getNode(b2);
		Assertions.assertEquals(0, n2.joints.size());
		
		Assertions.assertFalse(g.isJoined(b1, b2));
		Assertions.assertFalse(g.containsJoint(j1));
		Assertions.assertFalse(g.containsJoint(j2));
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
	}
	
	/**
	 * Tests the removeBody method.
	 */
	@Test
	public void removeBody() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Convex c3 = Geometry.createCircle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		Body b3 = new Body();
		BodyFixture f3 = b3.addFixture(c3);
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b3);
		Joint<Body> j3 = new AngleJoint<Body>(b2, b3);

		g.addJoint(j1);
		g.addJoint(j2);
		g.addJoint(j3);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		ContactConstraint<Body> cc3 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b2, f2),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		g.addContactConstraint(cc3);

		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(2, n1.contactConstraints.size());
		Assertions.assertEquals(cc1, n1.contactConstraints.get(0));
		Assertions.assertEquals(cc2, n1.contactConstraints.get(1));
		Assertions.assertEquals(2, n1.joints.size());
		Assertions.assertEquals(j1, n1.joints.get(0));
		Assertions.assertEquals(j2, n1.joints.get(1));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(2, n2.contactConstraints.size());
		Assertions.assertEquals(cc1, n2.contactConstraints.get(0));
		Assertions.assertEquals(cc3, n2.contactConstraints.get(1));
		Assertions.assertEquals(2, n2.joints.size());
		Assertions.assertEquals(j1, n2.joints.get(0));
		Assertions.assertEquals(j3, n2.joints.get(1));
		
		ConstraintGraphNode<Body> n3 = g.getNode(b3);
		Assertions.assertEquals(2, n3.contactConstraints.size());
		Assertions.assertEquals(cc2, n3.contactConstraints.get(0));
		Assertions.assertEquals(cc3, n3.contactConstraints.get(1));
		Assertions.assertEquals(2, n3.joints.size());
		Assertions.assertEquals(j2, n3.joints.get(0));
		Assertions.assertEquals(j3, n3.joints.get(1));
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.isInContact(b1, b3));
		Assertions.assertTrue(g.isInContact(b2, b3));
		Assertions.assertTrue(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));
		Assertions.assertTrue(g.containsContactConstraint(cc3));
		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.isJoined(b1, b3));
		Assertions.assertTrue(g.isJoined(b2, b3));
		Assertions.assertTrue(g.containsJoint(j1));
		Assertions.assertTrue(g.containsJoint(j2));
		Assertions.assertTrue(g.containsJoint(j3));
		
		g.removeBody(b1);

		Assertions.assertNull(g.getNode(b1));
		Assertions.assertFalse(g.containsBody(b1));
		
		n2 = g.getNode(b2);
		Assertions.assertEquals(1, n2.contactConstraints.size());
		Assertions.assertEquals(cc3, n2.contactConstraints.get(0));
		Assertions.assertEquals(1, n2.joints.size());
		Assertions.assertEquals(j3, n2.joints.get(0));
		
		n3 = g.getNode(b3);
		Assertions.assertEquals(1, n3.contactConstraints.size());
		Assertions.assertEquals(cc3, n3.contactConstraints.get(0));
		Assertions.assertEquals(1, n3.joints.size());
		Assertions.assertEquals(j3, n3.joints.get(0));
		
		Assertions.assertFalse(g.isInContact(b1, b2));
		Assertions.assertFalse(g.isInContact(b1, b3));
		Assertions.assertTrue(g.isInContact(b2, b3));
		Assertions.assertFalse(g.containsContactConstraint(cc1));
		Assertions.assertFalse(g.containsContactConstraint(cc2));
		Assertions.assertTrue(g.containsContactConstraint(cc3));
		Assertions.assertFalse(g.isJoined(b1, b2));
		Assertions.assertFalse(g.isJoined(b1, b3));
		Assertions.assertTrue(g.isJoined(b2, b3));
		Assertions.assertFalse(g.containsJoint(j1));
		Assertions.assertFalse(g.containsJoint(j2));
		Assertions.assertTrue(g.containsJoint(j3));
	}
	
	/**
	 * Tests the clear method.
	 */
	@Test
	public void clear() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Convex c3 = Geometry.createCircle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		Body b3 = new Body();
		BodyFixture f3 = b3.addFixture(c3);
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b3);
		Joint<Body> j3 = new AngleJoint<Body>(b2, b3);

		g.addJoint(j1);
		g.addJoint(j2);
		g.addJoint(j3);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		ContactConstraint<Body> cc3 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b2, f2),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		g.addContactConstraint(cc3);
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.isInContact(b1, b3));
		Assertions.assertTrue(g.isInContact(b2, b3));
		Assertions.assertTrue(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));
		Assertions.assertTrue(g.containsContactConstraint(cc3));
		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.isJoined(b1, b3));
		Assertions.assertTrue(g.isJoined(b2, b3));
		Assertions.assertTrue(g.containsJoint(j1));
		Assertions.assertTrue(g.containsJoint(j2));
		Assertions.assertTrue(g.containsJoint(j3));
		
		g.clear();
		
		Assertions.assertNull(g.getNode(b1));
		Assertions.assertNull(g.getNode(b2));
		Assertions.assertNull(g.getNode(b3));
		
		Assertions.assertFalse(g.isInContact(b1, b2));
		Assertions.assertFalse(g.isInContact(b1, b3));
		Assertions.assertFalse(g.isInContact(b2, b3));
		Assertions.assertFalse(g.containsContactConstraint(cc1));
		Assertions.assertFalse(g.containsContactConstraint(cc2));
		Assertions.assertFalse(g.containsContactConstraint(cc3));
		Assertions.assertFalse(g.isJoined(b1, b2));
		Assertions.assertFalse(g.isJoined(b1, b3));
		Assertions.assertFalse(g.isJoined(b2, b3));
		Assertions.assertFalse(g.containsJoint(j1));
		Assertions.assertFalse(g.containsJoint(j2));
		Assertions.assertFalse(g.containsJoint(j3));
	}
	
	/**
	 * Test the removeJoint method.
	 */
	@Test
	public void removeJoint() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		g.addJoint(j1);
		g.addJoint(j2);
		
		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertTrue(g.containsJoint(j1));
		Assertions.assertTrue(g.containsJoint(j2));
		
		g.removeJoint(j1);
		
		Assertions.assertTrue(g.isJoined(b1, b2));
		Assertions.assertFalse(g.containsJoint(j1));
		Assertions.assertTrue(g.containsJoint(j2));
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
		
		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(1, n1.joints.size());
		Assertions.assertEquals(j2, n1.joints.get(0));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(1, n2.joints.size());
		Assertions.assertEquals(j2, n2.joints.get(0));
	}
	
	/**
	 * Test the removeContactConstraint method.
	 */
	@Test
	public void removeContactConstraint() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		g.addBody(b1);
		g.addBody(b2);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		
		ConstraintGraphNode<Body> n1 = g.getNode(b1);
		Assertions.assertEquals(2, n1.contactConstraints.size());
		Assertions.assertEquals(cc1, n1.contactConstraints.get(0));
		Assertions.assertEquals(cc2, n1.contactConstraints.get(1));
		
		ConstraintGraphNode<Body> n2 = g.getNode(b2);
		Assertions.assertEquals(2, n2.contactConstraints.size());
		Assertions.assertEquals(cc1, n2.contactConstraints.get(0));
		Assertions.assertEquals(cc2, n2.contactConstraints.get(1));
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertTrue(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));
		
		g.removeContactConstraint(cc1);

		Assertions.assertFalse(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));

		n1 = g.getNode(b1);
		Assertions.assertEquals(1, n1.contactConstraints.size());
		Assertions.assertEquals(cc2, n1.contactConstraints.get(0));
		
		n2 = g.getNode(b2);
		Assertions.assertEquals(1, n2.contactConstraints.size());
		Assertions.assertEquals(cc2, n2.contactConstraints.get(0));
		
		Assertions.assertTrue(g.isInContact(b1, b2));
		Assertions.assertFalse(g.containsContactConstraint(cc1));
		Assertions.assertTrue(g.containsContactConstraint(cc2));
	}
	
	/**
	 * Tests the size method.
	 */
	@Test
	public void size() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Convex c3 = Geometry.createCircle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		Body b3 = new Body();
		BodyFixture f3 = b3.addFixture(c3);
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b3);
		Joint<Body> j3 = new AngleJoint<Body>(b2, b3);

		g.addJoint(j1);
		g.addJoint(j2);
		g.addJoint(j3);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		ContactConstraint<Body> cc3 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b2, f2),
				new BasicCollisionItem<Body, BodyFixture>(b3, f3)));
		
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		g.addContactConstraint(cc3);
		
		Assertions.assertEquals(3, g.size());

		g.removeBody(b1);

		Assertions.assertEquals(2, g.size());
		
		g.removeContactConstraint(cc3);
		
		Assertions.assertEquals(2, g.size());
		
		g.removeJoint(j3);
		
		Assertions.assertEquals(2, g.size());
		
		g.clear();
		
		Assertions.assertEquals(0, g.size());
	}
	
	/**
	 * Tests the isJoined method.
	 */
	@Test
	public void isJoined() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Body b3 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		
		// test null test
		Assertions.assertFalse(g.isJoined(b1, null));
		
		// test no connections
		Assertions.assertFalse(g.isJoined(b1, b2));
				
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		g.addJoint(j);
		
		// test no connection to b3
		Assertions.assertFalse(g.isJoined(b1, b3));
		
		// test that they are connected
		Assertions.assertTrue(g.isJoined(b1, b2));
	}
	
	/**
	 * Tests a case where two or more joints are connecting
	 * two bodies one of which allows collision and another
	 * does not.
	 * @since 2.2.2
	 */
	@Test
	public void isJointCollisionAllowed() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		g.addJoint(rj);
		g.addJoint(aj);
		
		// test both with no collision
		Assertions.assertFalse(g.isJointCollisionAllowed(b1, b2));
		
		// set one joint to allow collision
		aj.setCollisionAllowed(true);
		
		Assertions.assertTrue(g.isJointCollisionAllowed(b1, b2));
		
		Assertions.assertFalse(g.isJointCollisionAllowed(b1, null));
		Assertions.assertFalse(g.isJointCollisionAllowed(null, b2));
		Assertions.assertFalse(g.isJointCollisionAllowed(null, null));
		Assertions.assertFalse(g.isJointCollisionAllowed(b1, new Body()));
		Assertions.assertFalse(g.isJointCollisionAllowed(new Body(), b2));
		
		Body b3 = new Body();
		
		g.addBody(b3);
		Assertions.assertTrue(g.isJointCollisionAllowed(b3, b1));
	}

	/**
	 * Tests the getJoinedBodies method.
	 */
	@Test
	public void getJoinedBodies() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		List<Body> bodies = g.getJoinedBodies(b1);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		g.addJoint(j);
		
		bodies = g.getJoinedBodies(b1);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
	}
	
	/**
	 * Tests the getJoints method.
	 */
	@Test
	public void getJointsForBody() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		List<Joint<Body>> joints = g.getJoints(b1);
		Assertions.assertNotNull(joints);
		Assertions.assertTrue(joints.isEmpty());
		
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		g.addJoint(j);
		
		joints = g.getJoints(b1);
		Assertions.assertNotNull(joints);
		Assertions.assertFalse(joints.isEmpty());
		Assertions.assertSame(j, joints.get(0));
		
		joints = g.getJoints(null);
		Assertions.assertNotNull(joints);
		Assertions.assertTrue(joints.isEmpty());
	}
	
	/**
	 * Test the getInContactBodies method.
	 */
	@Test
	public void getInContactBodies() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		g.addBody(b1);
		g.addBody(b2);
		
		List<Body> bodies = g.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		bodies = g.getInContactBodies(b1, true);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		Settings settings = new Settings();
		ContactConstraint<Body> cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc);
		
		bodies = g.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
		
		f1.setSensor(true);
		cc.update(new Manifold(), settings, new ContactUpdateHandler() {
			@Override
			public void persist(Contact oldContact, Contact newContact) {}
			@Override
			public double getRestitutionVelocity(BodyFixture fixture1, BodyFixture fixture2) { return 0; }
			@Override
			public double getRestitution(BodyFixture fixture1, BodyFixture fixture2) { return 0; }
			@Override
			public double getFriction(BodyFixture fixture1, BodyFixture fixture2) { return 0; }
			@Override
			public void end(Contact contact) {}
			@Override
			public void begin(Contact contact) {}
		});
		
		bodies = g.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		bodies = g.getInContactBodies(b1, true);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
	}
	
	/**
	 * Test the getContacts method.
	 */
	@Test
	public void getContacts() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		g.addBody(b1);
		g.addBody(b2);
		
		List<ContactConstraint<Body>> contacts = g.getContacts(b1);
		Assertions.assertNotNull(contacts);
		Assertions.assertTrue(contacts.isEmpty());
		
		ContactConstraint<Body> cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc);
		
		contacts = g.getContacts(b1);
		Assertions.assertNotNull(contacts);
		Assertions.assertFalse(contacts.isEmpty());
		
		contacts = g.getContacts(null);
		Assertions.assertNotNull(contacts);
		Assertions.assertTrue(contacts.isEmpty());
	}

	/**
	 * Test the isInContact method.
	 */
	@Test
	public void isInContact() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		g.addBody(b1);
		g.addBody(b2);
		
		Assertions.assertFalse(g.isInContact(b1, b2));
		
		ContactConstraint<Body> cc = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		g.addContactConstraint(cc);
		
		Assertions.assertTrue(g.isInContact(b1, b2));
	}
	
	/**
	 * Tests bodies joined by multiple joints ensuring that the
	 * getJoinedBodies method only returns one instance of the joined
	 * body.
	 */
	@Test
	public void getJoinedBodiesMulti() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		g.addBody(b1);
		g.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		g.addJoint(j1);
		g.addJoint(j2);
		
		List<Body> jbs = g.getJoinedBodies(b1);
		Assertions.assertEquals(1, jbs.size());
	}
	
	/**
	 * Tests bodies in contact with multiple fixtures ensuring that the
	 * getInContactBodies method only returns one instance of the in contact
	 * body.
	 */
	@Test
	public void getInContactBodiesMulti() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		BodyFixture f1 = b1.addFixture(Geometry.createRectangle(15.0, 1.0));
		b1.setMass(MassType.NORMAL);
		
		BodyFixture f2 = b2.addFixture(Geometry.createSquare(1.0));
		Convex c = Geometry.createSquare(1.0);
		c.translate(-0.5, 0.0);
		BodyFixture f3 = b2.addFixture(c);
		b2.setMass(MassType.NORMAL);
		b2.translate(0.0, 0.75);
		
		g.addBody(b1);
		g.addBody(b2);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f3)));
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		
		List<Body> cbs = g.getInContactBodies(b1, false);
		Assertions.assertEquals(1, cbs.size());
	}
	
	private final class TestBody extends Body {
		boolean integrated = false;
		@Override
		public void integrateVelocity(Vector2 gravity, TimeStep timestep, Settings settings) {
			if (this.integrated) throw new IllegalStateException();
			super.integrateVelocity(gravity, timestep, settings);
			this.integrated = true;
		}
	}
	
	/**
	 * Test for issue 179 where bodies were being added to the Island
	 * more than one time (and therefore being integrated more than once
	 * per frame)
	 */
	@Test
	public void multiCollision() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new TestBody();
		Body b2 = new TestBody();
		Body b3 = new TestBody();
		Body b4 = new TestBody();
		
		BodyFixture f1 = b1.addFixture(Geometry.createRectangle(15.0, 1.0));
		b1.setMass(MassType.NORMAL);
		
		BodyFixture f2 = b2.addFixture(Geometry.createSquare(1.0));
		Convex c = Geometry.createSquare(1.0);
		c.translate(-0.5, 0.0);
		BodyFixture f3 = b2.addFixture(c);
		b2.setMass(MassType.NORMAL);
		b2.translate(0.0, 0.75);
		
		BodyFixture f4 = b3.addFixture(Geometry.createCircle(1.0));
		b3.setMass(MassType.NORMAL);
		
		BodyFixture f5 = b4.addFixture(Geometry.createCircle(0.5));
		b4.setMass(MassType.NORMAL);
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		g.addBody(b4);
		
		ContactConstraint<Body> cc1 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f2)));
		ContactConstraint<Body> cc2 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b2, f3)));
		ContactConstraint<Body> cc3 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b1, f1),
				new BasicCollisionItem<Body, BodyFixture>(b3, f4)));
		ContactConstraint<Body> cc4 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b3, f4),
				new BasicCollisionItem<Body, BodyFixture>(b4, f5)));
		ContactConstraint<Body> cc5 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b2, f2),
				new BasicCollisionItem<Body, BodyFixture>(b3, f4)));
		ContactConstraint<Body> cc6 = new ContactConstraint<Body>(new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(b2, f2),
				new BasicCollisionItem<Body, BodyFixture>(b4, f5)));
		
		g.addContactConstraint(cc1);
		g.addContactConstraint(cc2);
		g.addContactConstraint(cc3);
		g.addContactConstraint(cc4);
		g.addContactConstraint(cc5);
		g.addContactConstraint(cc6);
		
		Settings settings = new Settings();
		TimeStep step = new TimeStep(settings.getStepFrequency());
		Vector2 gravity = new Vector2();
		ContactConstraintSolver<Body> solver = new SequentialImpulses<Body>();
		
		g.solve(solver, gravity, step, settings);
	}

	/**
	 * Tests removing a body that's linked to a unary joint. In versions
	 * 4.0.0 through 4.1.2 this would throw a NullPointerException.
	 * @since 4.1.3
	 */
	@Test
	public void testRemoveBodyWithUnaryJoint() {
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		Body b1 = new Body();
		g.addBody(b1);
		
		Joint<Body> j1 = new PinJoint<Body>(b1, b1.getWorldCenter());
		g.addJoint(j1);
		
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsJoint(j1));
		
		g.removeBody(b1);
		
		Assertions.assertFalse(g.containsBody(b1));
		Assertions.assertFalse(g.containsJoint(j1));
	}
	
	// a temporary class for testing multi-body joints
	@SuppressWarnings("javadoc")
	final class QuadrupleBodyJoint<T extends PhysicsBody> extends AbstractJoint<T> {
		public QuadrupleBodyJoint(T b1, T b2, T b3, T b4) {
			super(Arrays.asList(b1, b2, b3, b4));
		}

		@Override
		public void initializeConstraints(TimeStep step, Settings settings) {}
		@Override
		public void solveVelocityConstraints(TimeStep step, Settings settings) {}
		@Override
		public boolean solvePositionConstraints(TimeStep step, Settings settings) { return false; }
		@Override
		public Vector2 getReactionForce(double invdt) { return null; }
		@Override
		public double getReactionTorque(double invdt) { return 0; }
		@Override
		public void shift(Vector2 shift) {}
		@Override
		public QuadrupleBodyJoint<T> copy() { return null; }
	}
	
	/**
	 * Tests the adding and removal of bodies/joints with multi-body joints.
	 */
	@Test
	public void removeBodyWithQuadrupleJoint() {
		Body b1 = new Body();
		Body b2 = new Body();
		Body b3 = new Body();
		Body b4 = new Body();
		
		Joint<Body> j = new QuadrupleBodyJoint<Body>(b1, b2, b3, b4);
		
		ConstraintGraph<Body> g = new ConstraintGraph<Body>();
		
		g.addBody(b1);
		g.addBody(b2);
		g.addBody(b3);
		g.addBody(b4);
		g.addJoint(j);
		
		// verify everything is added correctly
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
		Assertions.assertTrue(g.containsBody(b3));
		Assertions.assertTrue(g.containsBody(b4));
		Assertions.assertTrue(g.containsJoint(j));
		
		// remove one of the bodies, the joint
		// should get implicitly removed along
		// with the body that was removed
		g.removeBody(b3);
		
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
		Assertions.assertFalse(g.containsBody(b3));
		Assertions.assertTrue(g.containsBody(b4));
		Assertions.assertFalse(g.containsJoint(j));
		
		// add them back, and check the joint
		// removal
		g.addBody(b3);
		g.addJoint(j);
		
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
		Assertions.assertTrue(g.containsBody(b3));
		Assertions.assertTrue(g.containsBody(b4));
		Assertions.assertTrue(g.containsJoint(j));
		
		g.removeJoint(j);
		
		Assertions.assertTrue(g.containsBody(b1));
		Assertions.assertTrue(g.containsBody(b2));
		Assertions.assertTrue(g.containsBody(b3));
		Assertions.assertTrue(g.containsBody(b4));
		Assertions.assertFalse(g.containsJoint(j));
	}
}
