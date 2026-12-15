/*
 * Copyright (c) 2010-2022 William Bittle  http://www.dyn4j.org/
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

import java.util.Iterator;
import java.util.List;

import com.codewalker.dyn4j21.collision.AxisAlignedBounds;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.CollisionPair;
import com.codewalker.dyn4j21.collision.broadphase.AABBExpansionMethod;
import com.codewalker.dyn4j21.collision.broadphase.AABBProducer;
import com.codewalker.dyn4j21.collision.broadphase.BroadphaseDetector;
import com.codewalker.dyn4j21.collision.broadphase.BroadphaseFilter;
import com.codewalker.dyn4j21.collision.broadphase.CollisionBodyAABBProducer;
import com.codewalker.dyn4j21.collision.broadphase.CollisionBodyBroadphaseFilter;
import com.codewalker.dyn4j21.collision.broadphase.Sap;
import com.codewalker.dyn4j21.collision.broadphase.StaticValueAABBExpansionMethod;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.dynamics.Settings;
import com.codewalker.dyn4j21.dynamics.TimeStep;
import com.codewalker.dyn4j21.dynamics.contact.Contact;
import com.codewalker.dyn4j21.dynamics.contact.ContactConstraint;
import com.codewalker.dyn4j21.dynamics.contact.ContactConstraintSolver;
import com.codewalker.dyn4j21.dynamics.contact.ForceCollisionTimeOfImpactSolver;
import com.codewalker.dyn4j21.dynamics.contact.SequentialImpulses;
import com.codewalker.dyn4j21.dynamics.contact.SolvedContact;
import com.codewalker.dyn4j21.dynamics.joint.AngleJoint;
import com.codewalker.dyn4j21.dynamics.joint.DistanceJoint;
import com.codewalker.dyn4j21.dynamics.joint.Joint;
import com.codewalker.dyn4j21.dynamics.joint.PinJoint;
import com.codewalker.dyn4j21.dynamics.joint.RevoluteJoint;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.world.listener.ContactListener;
import com.codewalker.dyn4j21.world.listener.ContactListenerAdapter;
import com.codewalker.dyn4j21.world.listener.DestructionListener;
import com.codewalker.dyn4j21.world.listener.DestructionListenerAdapter;
import com.codewalker.dyn4j21.world.listener.StepListener;
import com.codewalker.dyn4j21.world.listener.StepListenerAdapter;
import com.codewalker.dyn4j21.world.listener.TimeOfImpactListener;
import com.codewalker.dyn4j21.world.listener.TimeOfImpactListenerAdapter;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link AbstractPhysicsWorld} class.
 * @author William Bittle
 * @version 5.0.1
 * @since 4.0.0
 */
public class AbstractPhysicsWorldTest {
	private class TestWorld extends AbstractPhysicsWorld<Body, WorldCollisionData<Body>> {
		public TestWorld() {
			super();
		}
		
		public TestWorld(int initialBodyCapacity, int initialJointCapacity) {
			super(initialBodyCapacity, initialJointCapacity);
		}

		@Override
		protected WorldCollisionData<Body> createCollisionData(CollisionPair<CollisionItem<Body, BodyFixture>> pair) {
			return new WorldCollisionData<Body>(pair);
		}
	}
	
	/**
	 * Step listener for testing.
	 * @author William Bittle
	 * @version 4.0.0
	 * @since 4.0.0
	 */
	private class StepListenerCounter implements StepListener<Body> {
		/** The number of steps performed */
		public int steps;
		@Override
		public void begin(TimeStep step, PhysicsWorld<Body, ?> world) {}
		@Override
		public void updatePerformed(TimeStep step, PhysicsWorld<Body, ?> world) {}
		@Override
		public void postSolve(TimeStep step, PhysicsWorld<Body, ?> world) {}
		@Override
		public void end(TimeStep step, PhysicsWorld<Body, ?> world) {
			this.steps++;
		}
	}
	
	/**
	 * Destruction listener for testing.
	 * @author William Bittle
	 * @version 4.0.0
	 * @since 4.0.0
	 */
	private class DestructionListenerCounter implements DestructionListener<Body> {
		/** The number of times called */
		public int called;
		@Override
		public void destroyed(Joint<Body> joint) { this.called++; }
		@Override
		public void destroyed(ContactConstraint<Body> contactConstraint) { this.called++; }
		@Override
		public void destroyed(Body body) { this.called++; }
	}
	
	/**
	 * Contact listener for testing.
	 * @author William Bittle
	 * @version 4.0.0
	 * @since 4.0.0
	 */
	private class ContactListenerCounter implements ContactListener<Body> {
		/** The number of times called */
		public int end;
		public int destroyed;
		@Override
		public void preSolve(ContactCollisionData<Body> collision, Contact contact) { }
		@Override
		public void begin(ContactCollisionData<Body> collision, Contact contact) { }
		@Override
		public void end(ContactCollisionData<Body> collision, Contact contact) { this.end++; }
		@Override
		public void destroyed(ContactCollisionData<Body> collision, Contact contact) { this.destroyed++; }
		@Override
		public void persist(ContactCollisionData<Body> collision, Contact oldContact, Contact newContact) { }
		@Override
		public void postSolve(ContactCollisionData<Body> collision, SolvedContact contact) { }
		@Override
		public void collision(ContactCollisionData<Body> collision) { }
	}
	
	/**
	 * Tests the successful creation of a world object.
	 */
	@Test
	public void createSuccess() {
		TestWorld w = new TestWorld();
		
		Assertions.assertNotNull(w.bodies);
		Assertions.assertNotNull(w.bodiesUnmodifiable);
		Assertions.assertNull(w.bounds);
		Assertions.assertNotNull(w.boundsListeners);
		Assertions.assertNotNull(w.broadphaseDetector);
		Assertions.assertNotNull(w.collisionData);
		Assertions.assertNotNull(w.collisionListeners);
		Assertions.assertNotNull(w.broadphaseFilter);
		Assertions.assertNotNull(w.manifoldSolver);
		Assertions.assertNotNull(w.narrowphaseDetector);
		Assertions.assertNotNull(w.narrowphasePostProcessor);
		Assertions.assertNotNull(w.raycastDetector);
		Assertions.assertNotNull(w.timeOfImpactDetector);
		Assertions.assertNull(w.userData);
		
		Assertions.assertNotNull(w.valueMixer);
		Assertions.assertNotNull(w.contactCollisions);
		Assertions.assertNotNull(w.contactConstraintSolver);
		Assertions.assertNotNull(w.contactListeners);
		Assertions.assertNotNull(w.contactListenersUnmodifiable);
		Assertions.assertNotNull(w.destructionListeners);
		Assertions.assertNotNull(w.destructionListenersUnmodifiable);
		Assertions.assertNotNull(w.gravity);
		Assertions.assertNotNull(w.constraintGraph);
		Assertions.assertNotNull(w.joints);
		Assertions.assertNotNull(w.jointsUnmodifiable);
		Assertions.assertNotNull(w.settings);
		Assertions.assertNotNull(w.timeStep);
		Assertions.assertNotNull(w.stepListeners);
		Assertions.assertNotNull(w.stepListenersUnmodifiable);
		Assertions.assertEquals(0.0, w.time);
		Assertions.assertNotNull(w.timeOfImpactDetector);
		Assertions.assertNotNull(w.timeOfImpactListeners);
		Assertions.assertNotNull(w.timeOfImpactListenersUnmodifiable);
		Assertions.assertNotNull(w.timeOfImpactSolver);
		Assertions.assertTrue(w.updateRequired);
		
		// test create with initial size
		w = new TestWorld(16, 2);
		w = new TestWorld(-16, 2);
		w = new TestWorld(0, 2);
		w = new TestWorld(5, -2);
		w = new TestWorld(5, 0);
		w = new TestWorld(-5, -2);
		w = new TestWorld(0, 0);
	}
	
	/**
	 * Tests the addBody method,
	 */
	@Test
	public void addBody() {
		TestWorld w = new TestWorld();
		Body b = new Body();
		b.addFixture(Geometry.createCapsule(1.0, 0.5));
		
		Assertions.assertFalse(w.constraintGraph.containsBody(b));
		
		w.addBody(b);
		
		Assertions.assertTrue(w.constraintGraph.containsBody(b));
	}
	
	/**
	 * Tests adding a joint.
	 */
	@Test
	public void addJoint() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body(); b1.addFixture(Geometry.createCapsule(1.0, 0.5));
		Body b2 = new Body(); b2.addFixture(Geometry.createCapsule(1.0, 0.5));
		
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		Assertions.assertNull(j.getOwner());
		Assertions.assertEquals(0, w.joints.size());
		Assertions.assertFalse(w.constraintGraph.containsBody(b1));
		Assertions.assertFalse(w.constraintGraph.containsBody(b2));
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		Assertions.assertEquals(1, w.joints.size());
		
		// make sure the joint has the right owner
		Assertions.assertNotNull(j.getOwner());
		Assertions.assertEquals(w, j.getOwner());
		Assertions.assertTrue(w.constraintGraph.containsBody(b1));
		Assertions.assertTrue(w.constraintGraph.containsBody(b2));
		Assertions.assertTrue(w.constraintGraph.containsJoint(j));
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(1, n1.joints.size());
		
		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(1, n2.joints.size());

		Assertions.assertTrue(w.getJointCount() == 1);
		Assertions.assertTrue(w.isJoined(b1, b2));
		Assertions.assertTrue(!w.isJointCollisionAllowed(b1, b2));
	}

	/**
	 * Tests the add joint method passing a null value.
	 */
	@Test
	public void addNullJoint() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.addJoint((Joint<Body>) null));
	}

	/**
	 * Tests adding a joint that's on another world.
	 */
	@Test
	public void addJointFromOtherWorld() {
		TestWorld w1 = new TestWorld();
		TestWorld w2 = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		w1.addBody(b1);
		w1.addBody(b2);
		w1.addJoint(j);
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> w2.addJoint(j));
	}
	
	/**
	 * Tests adding a joint that's already on this world.
	 */
	@Test
	public void addSameJointToSameWorld() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		Assertions.assertThrows(IllegalArgumentException.class, () -> w.addJoint(j));
	}

	/**
	 * Tests adding a joint that's already on this world.
	 */
	@Test
	public void addJointWithoutBodies() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		// you must add the bodies first
		Assertions.assertThrows(IllegalArgumentException.class, () -> w.addJoint(j));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getJointsAndAdd() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(UnsupportedOperationException.class, () -> w.getJoints().add(new AngleJoint<Body>(new Body(), new Body())));
	}

	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getJointsAndRemove() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(UnsupportedOperationException.class, () -> w.getJoints().remove(0));
	}

	/**
	 * Tests the successful getJoint(int) method.
	 */
	@Test
	public void getJointAtIndex() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		Assertions.assertEquals(j, w.getJoint(0));
	}
	
	/**
	 * Tests the getJoint(int) method w/ a negative value.
	 */
	@Test
	public void getJointAtNegativeIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.getJoint(-1));
	}

	/**
	 * Tests the getJoint(int) method w/ a value out of range.
	 */
	@Test
	public void getJointAtBadIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.getJoint(1));
	}
	
	/**
	 * Tests the getJoint(int) method w/ a value out of range.
	 */
	@Test
	public void getJointCount() {
		TestWorld w = new TestWorld();
		
		Assertions.assertEquals(0, w.getJointCount());
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new AngleJoint<Body>(b1, b2);
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		Assertions.assertEquals(1, w.getJointCount());
	}

	/**
	 * Tests the getJointIterator method.
	 */
	@Test
	public void getJointIterator() {
		TestWorld w = new TestWorld();
		
		Assertions.assertNotNull(w.getJointIterator());
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		w.addJoint(j1);
		w.addJoint(j2);
		
		Assertions.assertNotNull(w.getJointIterator());
		
		int i = 0;
		Iterator<Joint<Body>> it = w.getJointIterator();
		while (it.hasNext()) {
			Assertions.assertNotNull(it.next());
			i++;
		}
		
		Assertions.assertEquals(w.joints.size(), i);
		
		i = 0;
		it = w.getJointIterator();
		while (it.hasNext()) {
			i++;
			it.next();
			it.remove();
			Assertions.assertEquals(2 - i, w.joints.size());
		}
	}
	
	/**
	 * Tests the getJointIterator method.
	 */
	@Test
	public void getJointIteratorFailure() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		w.addJoint(j1);
		w.addJoint(j2);
		
		// test overflow
		Iterator<Joint<Body>> it = w.getJointIterator();
		try {
			it.next();
			it.next();
			it.next();
			Assertions.fail();
		} catch (IndexOutOfBoundsException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test remove
		it = w.getJointIterator();
		try {
			it.remove();
			Assertions.fail();
		} catch (IllegalStateException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test second remove
		it = w.getJointIterator();
		try {
			it.next();
			it.remove();
			it.remove();
			Assertions.fail();
		} catch (IllegalStateException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test source modification before remove
		it = w.getJointIterator();
		try {
			it.next();
			w.removeAllJoints();
			it.remove();
			Assertions.fail();
		} catch (IndexOutOfBoundsException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}

	/**
	 * Tests the containsJoint method.
	 */
	@Test
	public void containsJoint() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		
		w.addJoint(j1);

		Assertions.assertTrue(w.containsJoint(j1));
		Assertions.assertFalse(w.containsJoint(null));
		Assertions.assertFalse(w.containsJoint(new AngleJoint<Body>(b1, b2)));
	}

	/**
	 * Tests the removeJoint method w/ a negative index.
	 */
	@Test
	public void removeJointNegativeIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.removeJoint(-1));
	}
	
	/**
	 * Tests the removeJoint method w/ a non-existent index.
	 */
	@Test
	public void removeJointBadIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.removeJoint(2));
	}
	
	/**
	 * Tests the removeJoint method.
	 */
	@Test
	public void removeJoint() {
		TestWorld w = new TestWorld();
		
		// test removing a null body
		boolean success = w.removeJoint((Joint<Body>) null);
		Assertions.assertFalse(success);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// create a joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		w.addJoint(j);
		
		Assertions.assertEquals(1, w.joints.size());
		// remove a joint and make sure destruction events are called
		Assertions.assertTrue(w.removeJoint(j));
		// make sure the world has zero joints
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has both bodies
		Assertions.assertEquals(2, w.bodies.size());
		Assertions.assertNull(j.getOwner());
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.joints.size());

		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(0, n2.joints.size());
	}

	/**
	 * Tests the removeAllBodies method.
	 */
	@Test
	public void removeAllJoints() {
		TestWorld w = new TestWorld();
		DestructionListenerCounter dlc = new DestructionListenerCounter();
		w.addDestructionListener(dlc);
		
		// test removing a null body
		boolean success = w.removeJoint((Joint<Body>) null);
		Assertions.assertFalse(success);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// create a joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		w.addJoint(j);
		
		// remove a joint and make sure destruction events are called
		w.removeAllJoints();
		
		// make sure the world has zero joints
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has both bodies
		Assertions.assertEquals(2, w.bodies.size());
		Assertions.assertNull(j.getOwner());
		Assertions.assertEquals(0, dlc.called);
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.joints.size());

		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(0, n2.joints.size());
		
		// try without notification
		w.addJoint(j);
		dlc.called = 0;
		
		// remove a joint and make sure destruction events are called
		w.removeAllJoints(true);
		
		// make sure the world has zero joints
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has both bodies
		Assertions.assertEquals(2, w.bodies.size());
		Assertions.assertNull(j.getOwner());
		Assertions.assertEquals(1, dlc.called);
		
		n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.joints.size());

		n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNotNull(n2);
		Assertions.assertEquals(0, n2.joints.size());
	}

	/**
	 * Test the fixture modification handler.
	 */
	@Test
	public void fixtureModification() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); BodyFixture f1 = b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); BodyFixture f2 = b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		// sanity checks
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertEquals(1, w.collisionData.size());
		WorldCollisionData<Body> data = w.getCollisionData(b1, f1, b2, f2);
		Assertions.assertNotNull(data);
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertTrue(data.isContactConstraintCollision());
		Assertions.assertEquals(1, w.constraintGraph.getNode(b1).getContactConstraints().size());
		Assertions.assertEquals(1, w.constraintGraph.getNode(b2).getContactConstraints().size());
		
		// test adding a new fixture
		BodyFixture f3 = b1.addFixture(c2);
		w.detect();
		
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f3));
		Assertions.assertEquals(2, w.collisionData.size());
		data = w.getCollisionData(b1, f3, b2, f2);
		Assertions.assertNotNull(data);
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertTrue(data.isContactConstraintCollision());
		Assertions.assertEquals(2, w.constraintGraph.getNode(b1).getContactConstraints().size());
		Assertions.assertEquals(2, w.constraintGraph.getNode(b2).getContactConstraints().size());
		
		// test removing a fixture
		b1.removeFixture(f1);
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f3));
		Assertions.assertEquals(1, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, f2);
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, f3, b2, f2);
		Assertions.assertNotNull(data);
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertTrue(data.isContactConstraintCollision());
		Assertions.assertEquals(1, w.constraintGraph.getNode(b1).getContactConstraints().size());
		Assertions.assertEquals(1, w.constraintGraph.getNode(b2).getContactConstraints().size());
		
		// add f1 back
		b1.addFixture(f1);
		w.detect();
		
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertEquals(2, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, f2);
		Assertions.assertNotNull(data);
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertTrue(data.isContactConstraintCollision());
		Assertions.assertEquals(2, w.constraintGraph.getNode(b1).getContactConstraints().size());
		Assertions.assertEquals(2, w.constraintGraph.getNode(b2).getContactConstraints().size());
		
		// test removing all fixtures
		b1.removeAllFixtures();
		
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f3));
		Assertions.assertEquals(0, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, f2);
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, f3, b2, f2);
		Assertions.assertNull(data);
		Assertions.assertEquals(0, w.constraintGraph.getNode(b1).getContactConstraints().size());
		Assertions.assertEquals(0, w.constraintGraph.getNode(b2).getContactConstraints().size());
	}
	
	/**
	 * Test the various listener methods (add, remove, remove all, get).
	 */
	@Test
	public void listeners() {
		TestWorld w = new TestWorld();
		
		ContactListener<Body> cl = new ContactListenerAdapter<Body>();
		StepListener<Body> sl = new StepListenerAdapter<Body>();
		DestructionListener<Body> dl = new DestructionListenerAdapter<Body>();
		TimeOfImpactListener<Body> tl = new TimeOfImpactListenerAdapter<Body>();
		
		w.addContactListener(cl);
		w.addStepListener(sl);
		w.addDestructionListener(dl);
		w.addTimeOfImpactListener(tl);
		
		Assertions.assertEquals(0, w.collisionListeners.size());
		Assertions.assertEquals(0, w.boundsListeners.size());
		Assertions.assertEquals(1, w.contactListeners.size());
		Assertions.assertEquals(1, w.stepListeners.size());
		Assertions.assertEquals(1, w.destructionListeners.size());
		Assertions.assertEquals(1, w.timeOfImpactListeners.size());
		
		List<ContactListener<Body>> cls = w.getContactListeners();
		List<StepListener<Body>> sls = w.getStepListeners();
		List<DestructionListener<Body>> dls = w.getDestructionListeners();
		List<TimeOfImpactListener<Body>> tls = w.getTimeOfImpactListeners();
		
		Assertions.assertEquals(1, cls.size());
		Assertions.assertEquals(1, sls.size());
		Assertions.assertEquals(1, dls.size());
		Assertions.assertEquals(1, tls.size());
		
		Assertions.assertEquals(cl, cls.get(0));
		Assertions.assertEquals(sl, sls.get(0));
		Assertions.assertEquals(dl, dls.get(0));
		Assertions.assertEquals(tl, tls.get(0));
		
		// confirm duplicates are allowed
		w.addContactListener(cl);
		w.addStepListener(sl);
		w.addDestructionListener(dl);
		w.addTimeOfImpactListener(tl);
		
		Assertions.assertEquals(2, cls.size());
		Assertions.assertEquals(2, sls.size());
		Assertions.assertEquals(2, dls.size());
		Assertions.assertEquals(2, tls.size());
		
		// test removing a single one
		
		w.removeContactListener(cl);
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(1, cls.size());
		Assertions.assertEquals(2, sls.size());
		Assertions.assertEquals(2, dls.size());
		Assertions.assertEquals(2, tls.size());
		
		w.removeStepListener(sl);
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(1, cls.size());
		Assertions.assertEquals(1, sls.size());
		Assertions.assertEquals(2, dls.size());
		Assertions.assertEquals(2, tls.size());
		
		w.removeDestructionListener(dl);
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(1, cls.size());
		Assertions.assertEquals(1, sls.size());
		Assertions.assertEquals(1, dls.size());
		Assertions.assertEquals(2, tls.size());
		
		w.removeTimeOfImpactListener(tl);
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(1, cls.size());
		Assertions.assertEquals(1, sls.size());
		Assertions.assertEquals(1, dls.size());
		Assertions.assertEquals(1, tls.size());
		
		// test removing all of a specific type
		
		w.removeAllContactListeners();
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(0, cls.size());
		Assertions.assertEquals(1, sls.size());
		Assertions.assertEquals(1, dls.size());
		Assertions.assertEquals(1, tls.size());
		
		w.removeAllStepListeners();
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(0, cls.size());
		Assertions.assertEquals(0, sls.size());
		Assertions.assertEquals(1, dls.size());
		Assertions.assertEquals(1, tls.size());
		
		w.removeAllDestructionListeners();
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(0, cls.size());
		Assertions.assertEquals(0, sls.size());
		Assertions.assertEquals(0, dls.size());
		Assertions.assertEquals(1, tls.size());
		
		w.removeAllTimeOfImpactListeners();
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(0, cls.size());
		Assertions.assertEquals(0, sls.size());
		Assertions.assertEquals(0, dls.size());
		Assertions.assertEquals(0, tls.size());
		
		// test removing all
		
		w.addContactListener(cl);
		w.addStepListener(sl);
		w.addDestructionListener(dl);
		w.addTimeOfImpactListener(tl);
		w.removeAllListeners();
		cls = w.getContactListeners();
		sls = w.getStepListeners();
		dls = w.getDestructionListeners();
		tls = w.getTimeOfImpactListeners();
		Assertions.assertEquals(0, cls.size());
		Assertions.assertEquals(0, sls.size());
		Assertions.assertEquals(0, dls.size());
		Assertions.assertEquals(0, tls.size());
	}
	
	/**
	 * Tests the get/set AccumulatedTime methods.
	 */
	@Test
	public void getSetAccumulatedTime() {
		TestWorld w = new TestWorld();
		
		Assertions.assertEquals(0.0, w.getAccumulatedTime());
		
		double halfStep = Settings.DEFAULT_STEP_FREQUENCY * 0.5;
		w.update(halfStep);
		Assertions.assertEquals(halfStep, w.getAccumulatedTime());
		
		w.update(halfStep);
		Assertions.assertEquals(0.0, w.getAccumulatedTime());
		
		w.setAccumulatedTime(halfStep);
		Assertions.assertEquals(halfStep, w.getAccumulatedTime());
		
		// try setting to 0 or less
		
		w.setAccumulatedTime(0);
		Assertions.assertEquals(0.0, w.getAccumulatedTime());
		
		w.setAccumulatedTime(halfStep);
		w.setAccumulatedTime(-10);
		Assertions.assertEquals(halfStep, w.getAccumulatedTime());
	}
	
	/**
	 * Tests the get/set ValueMixer method.
	 */
	@Test
	public void getSetValueMixer() {
		TestWorld w = new TestWorld();
		
		Assertions.assertEquals(ValueMixer.DEFAULT_MIXER, w.getValueMixer());
		
		ValueMixer cm = new ValueMixer() {
			@Override
			public double mixRestitution(double restitution1, double restitution2) { return (restitution1 + restitution2) * 0.5; }
			@Override
			public double mixFriction(double friction1, double friction2) { return (friction1 + friction2) * 0.5; }
			@Override
			public double mixRestitutionVelocity(double restitutionVelocity1, double restitutionVelocity2) { return 0; }
		};
		w.setValueMixer(cm);
		
		Assertions.assertEquals(cm, w.getValueMixer());
	}
	
	/**
	 * Tests the set value mixer method passing a null value.
	 */
	@Test
	public void setNullVaueMixer() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setValueMixer(null));
	}
	
	/**
	 * Tests the get/set methods for the ContactConstraintSolver.
	 */
	@Test
	public void getSetContactConstraintSolver() {
		TestWorld w = new TestWorld();
		
		ContactConstraintSolver<Body> ccs = new ContactConstraintSolver<Body>() {
			@Override
			public void solveVelocityContraints(List<ContactConstraint<Body>> contactConstraints, TimeStep step, Settings settings) {}
			@Override
			public boolean solvePositionContraints(List<ContactConstraint<Body>> contactConstraints, TimeStep step, Settings settings) { return false; }
			@Override
			public void initialize(List<ContactConstraint<Body>> contactConstraints, TimeStep step, Settings settings) {}
		};
		w.setContactConstraintSolver(ccs);
		
		Assertions.assertEquals(ccs, w.getContactConstraintSolver());
	}
	
	/**
	 * Tests the set contact constraint solver method passing a null value.
	 */
	@Test
	public void setNullContactConstraintSolver() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setContactConstraintSolver(null));
	}
	
	/**
	 * Tests the get/set gravity methods.
	 */
	@Test
	public void getSetGravity() {
		TestWorld w = new TestWorld();
		
		Assertions.assertEquals(PhysicsWorld.EARTH_GRAVITY, w.getGravity());
		
		Vector2 g = new Vector2(0.0, -10.0);
		w.setGravity(g);
		Assertions.assertEquals(g, w.getGravity());
	}
	
	/**
	 * Tests the set gravity method passing a null value.
	 */
	@Test
	public void setNullGravity() {
		TestWorld w = new TestWorld();
		w.setGravity(0.0, -4.0);
		
		w.setGravity(null);
		
		Assertions.assertNotNull(w.getGravity());
		Assertions.assertEquals(0.0, w.getGravity().x);
		Assertions.assertEquals(-4.0, w.getGravity().y);
	}
	
	/**
	 * Tests the set CCD broadphase detector method.
	 */
	@Test
	public void setNullCCDBroadphaseDetector() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setContinuousCollisionDetectionBroadphaseDetector(null));
	}
	
	/**
	 * Tests the set CCD broadphase detector method.
	 */
	@Test
	public void getAndSetCCDBroadphaseDetector() {
		TestWorld w = new TestWorld();
		
		Body b = new Body();
		b.addFixture(Geometry.createCircle(1.0));
		w.addBody(b);
		
		BroadphaseDetector<Body> original = w.getContinuousCollisionDetectionBroadphaseDetector();
		Assertions.assertNotNull(original);
		
		BroadphaseFilter<Body> broadphaseFilter = new CollisionBodyBroadphaseFilter<Body>();
		AABBProducer<Body> aabbProducer = new CollisionBodyAABBProducer<Body>();
    	AABBExpansionMethod<Body> aabbExpansionMethod = new StaticValueAABBExpansionMethod<Body>(0.2);
    	BroadphaseDetector<Body> bd = new Sap<Body>(broadphaseFilter, aabbProducer, aabbExpansionMethod); 
		
		w.setContinuousCollisionDetectionBroadphaseDetector(bd);
		Assertions.assertSame(bd, w.getContinuousCollisionDetectionBroadphaseDetector());
		Assertions.assertNotSame(original, w.getContinuousCollisionDetectionBroadphaseDetector());
		
		// test bodies are re-added
		Assertions.assertTrue(w.ccdBroadphase.contains(b));
	}
	
	/**
	 * Tests the isJoined method.
	 */
	@Test
	public void isJoined() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		Body b3 = new Body();
		
		w.addBody(b1);
		w.addBody(b2);
		w.addBody(b3);
		
		// test null test
		Assertions.assertFalse(w.isJoined(b1, null));
		
		// test no connections
		Assertions.assertFalse(w.isJoined(b1, b2));
				
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		w.addJoint(j);
		
		// test no connection to b3
		Assertions.assertFalse(w.isJoined(b1, b3));
		
		// test that they are connected
		Assertions.assertTrue(w.isJoined(b1, b2));
	}
	
	/**
	 * Tests a case where two or more joints are connecting
	 * two bodies one of which allows collision and another
	 * does not.
	 * @since 2.2.2
	 */
	@Test
	public void isJointCollisionAllowed() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		w.addBody(b1);
		w.addBody(b2);
		
		RevoluteJoint<Body> rj = new RevoluteJoint<Body>(b1, b2, new Vector2());
		AngleJoint<Body> aj = new AngleJoint<Body>(b1, b2);
		
		w.addJoint(rj);
		w.addJoint(aj);
		
		// test both with no collision
		Assertions.assertFalse(w.isJointCollisionAllowed(b1, b2));
		
		// set one joint to allow collision
		aj.setCollisionAllowed(true);
		
		Assertions.assertTrue(w.isJointCollisionAllowed(b1, b2));
	}

	/**
	 * Tests the getJoinedBodies method.
	 */
	@Test
	public void getJoinedBodies() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		w.addBody(b1);
		w.addBody(b2);
		
		List<Body> bodies = w.getJoinedBodies(b1);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		w.addJoint(j);
		
		bodies = w.getJoinedBodies(b1);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
	}
	
	/**
	 * Tests the getJoints method.
	 */
	@Test
	public void getJointsForBody() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		w.addBody(b1);
		w.addBody(b2);
		
		List<Joint<Body>> joints = w.getJoints(b1);
		Assertions.assertNotNull(joints);
		Assertions.assertTrue(joints.isEmpty());
		
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		w.addJoint(j);
		
		joints = w.getJoints(b1);
		Assertions.assertNotNull(joints);
		Assertions.assertFalse(joints.isEmpty());
		Assertions.assertSame(j, joints.get(0));
	}
	
	/**
	 * Test the getInContactBodies method.
	 */
	@Test
	public void getInContactBodies() {
		TestWorld w = new TestWorld();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		BodyFixture f1 = b1.addFixture(c1);
		Body b2 = new Body();
		b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		w.addBody(b1);
		w.addBody(b2);
		
		List<Body> bodies = w.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		bodies = w.getInContactBodies(b1, true);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		w.step(1);
		
		bodies = w.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
		
		f1.setSensor(true);
		w.step(1);
		
		bodies = w.getInContactBodies(b1, false);
		Assertions.assertNotNull(bodies);
		Assertions.assertTrue(bodies.isEmpty());
		
		bodies = w.getInContactBodies(b1, true);
		Assertions.assertNotNull(bodies);
		Assertions.assertFalse(bodies.isEmpty());
		Assertions.assertSame(b2, bodies.get(0));
	}
	
	/**
	 * Test the getContacts method.
	 */
	@Test
	public void getContacts() {
		TestWorld w = new TestWorld();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		b1.addFixture(c1);
		Body b2 = new Body();
		b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		w.addBody(b1);
		w.addBody(b2);
		
		List<ContactConstraint<Body>> contacts = w.getContacts(b1);
		Assertions.assertNotNull(contacts);
		Assertions.assertTrue(contacts.isEmpty());
		
		w.step(1);
		
		contacts = w.getContacts(b1);
		Assertions.assertNotNull(contacts);
		Assertions.assertFalse(contacts.isEmpty());
	}

	/**
	 * Test the isInContact method.
	 */
	@Test
	public void isInContact() {
		TestWorld w = new TestWorld();
		
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		
		Body b1 = new Body();
		b1.addFixture(c1);
		Body b2 = new Body();
		b2.addFixture(c2);
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertFalse(w.isInContact(b1, b2));
		
		w.step(1);
		
		Assertions.assertTrue(w.isInContact(b1, b2));
	}
	
	/**
	 * Tests bodies joined by multiple joints ensuring that the
	 * getJoinedBodies method only returns one instance of the joined
	 * body.
	 */
	@Test
	public void getJoinedBodiesMulti() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		w.addBody(b1);
		w.addBody(b2);
		
		Joint<Body> j1 = new AngleJoint<Body>(b1, b2);
		Joint<Body> j2 = new AngleJoint<Body>(b1, b2);
		
		w.addJoint(j1);
		w.addJoint(j2);
		
		List<Body> jbs = w.getJoinedBodies(b1);
		Assertions.assertEquals(1, jbs.size());
	}
	
	/**
	 * Tests bodies in contact with multiple fixtures ensuring that the
	 * getInContactBodies method only returns one instance of the in contact
	 * body.
	 */
	@Test
	public void getInContactBodiesMulti() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		b1.addFixture(Geometry.createRectangle(15.0, 1.0));
		b1.setMass(MassType.NORMAL);
		
		b2.addFixture(Geometry.createSquare(1.0));
		Convex c = Geometry.createSquare(1.0);
		c.translate(-0.5, 0.0);
		b2.addFixture(c);
		b2.setMass(MassType.NORMAL);
		b2.translate(0.0, 0.75);
		
		w.addBody(b1);
		w.addBody(b2);
		
		w.step(1);
		
		List<Body> cbs = w.getInContactBodies(b1, false);
		Assertions.assertEquals(1, cbs.size());
	}

	/**
	 * Tests the setSettings method.
	 * @since 3.0.3
	 */
	@Test
	public void setSettings() {
		TestWorld w = new TestWorld();
		Settings s = new Settings();
		s.setLinearTolerance(10000.0);
		w.setSettings(s);
		Assertions.assertNotSame(s, w.getSettings());
		Assertions.assertEquals(10000.0, w.getSettings().getLinearTolerance());
	}
	
	/**
	 * Tests setting the settings to null.
	 */
	@Test
	public void setNullSettings() {
		TestWorld w = new TestWorld();
		w.getSettings().setAngularTolerance(4.0);
		
		w.setSettings(null);
		
		Assertions.assertNotNull(w.getSettings());
		Assertions.assertEquals(4.0, w.getSettings().getAngularTolerance());
	}
	
	/**
	 * Tests the get/set methods for the TimeOfImpactSolver.
	 */
	@Test
	public void getSetTimeOfImpactSolver() {
		TestWorld w = new TestWorld();
		
		ForceCollisionTimeOfImpactSolver<Body> tois = new ForceCollisionTimeOfImpactSolver<Body>();
		w.setTimeOfImpactSolver(tois);
		
		Assertions.assertEquals(tois, w.getTimeOfImpactSolver());
	}
	
	/**
	 * Tests the set contact constraint solver method passing a null value.
	 */
	@Test
	public void setNullTimeOfImpactSolver() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setTimeOfImpactSolver(null));
	}
	
	/**
	 * Tests the getTimeStep method.
	 */
	@Test
	public void getTimeStep() {
		TestWorld w = new TestWorld();
		
		Assertions.assertNotNull(w.getTimeStep());
		
		TimeStep step = w.getTimeStep();
		Assertions.assertEquals(Settings.DEFAULT_STEP_FREQUENCY, step.getDeltaTime());
		
		w.step(1);
		
		Assertions.assertEquals(Settings.DEFAULT_STEP_FREQUENCY, step.getDeltaTime());
	}

	/**
	 * Tests the isEmpty method.
	 * @since 3.0.2
	 */
	@Test
	public void isEmpty() {
		TestWorld w = new TestWorld();
		
		Assertions.assertTrue(w.isEmpty());
		
		Body b1 = new Body();
		Body b2 = new Body();
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		
		w.addBody(b1);
		Assertions.assertFalse(w.isEmpty());
		
		w.removeAllBodiesAndJoints();
		Assertions.assertTrue(w.isEmpty());
		
		w.addBody(b1);
		w.addBody(b2);
		Assertions.assertFalse(w.isEmpty());
		
		w.addJoint(j);
		Assertions.assertFalse(w.isEmpty());
	}
	
	/**
	 * Tests the get/set UpdateRequired methods.
	 */
	@Test
	public void getSetUpdateRequired() {
		TestWorld w = new TestWorld();
		
		Assertions.assertTrue(w.isUpdateRequired());
		
		w.step(1);
		
		Assertions.assertFalse(w.isUpdateRequired());
		
		w.setUpdateRequired(true);
		
		Assertions.assertTrue(w.isUpdateRequired());
	}
	
	/**
	 * Test the shift method.
	 */
	@Test
	public void shift() {
		TestWorld w = new TestWorld();
		AxisAlignedBounds bounds = new AxisAlignedBounds(20, 20);
		w.setBounds(bounds);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		PinJoint<Body> joint = new PinJoint<Body>(b1, new Vector2());
		
		w.addJoint(joint);
		
		w.shift(new Vector2(5.0, 6.0));
		
		Assertions.assertEquals(5.0, joint.getAnchor().x);
		Assertions.assertEquals(6.0, joint.getAnchor().y);
	}
	
	/**
	 * Tests the update method.
	 */
	@Test
	public void update() {
		Settings s = new Settings();
		TestWorld w = new TestWorld();
		
		// update using enough elapsed time to make a step happen
		boolean stepped = w.update(s.getStepFrequency());
		Assertions.assertTrue(stepped);
		
		stepped = w.update(s.getStepFrequency() * 2.5, 10);
		Assertions.assertTrue(stepped);
		// verify left over time
		Assertions.assertEquals(s.getStepFrequency() * 0.5, w.getAccumulatedTime(), 1.0e-8);
		
		// make sure negative or zero does nothing
		stepped = w.update(-2.0);
		Assertions.assertFalse(stepped);
		stepped = w.update(0.0);
		Assertions.assertFalse(stepped);
		
		w.setAccumulatedTime(0.0);
		Assertions.assertTrue(w.update(0.02, 0.01));
		Assertions.assertEquals(0.02 - w.getSettings().getStepFrequency(), w.getAccumulatedTime());
		
		w.setAccumulatedTime(0.0);
		Assertions.assertTrue(w.update(w.getSettings().getStepFrequency()*4, 0.01, 5));
		Assertions.assertEquals(0.0, w.getAccumulatedTime(), 1e-8);
	}
	
	/**
	 * Tests the updatev method.
	 */
	@Test
	public void updatev() {
		TestWorld w = new TestWorld();
		StepListenerCounter sl = new StepListenerCounter();
		w.addStepListener(sl);
		
		// a step is always taken unless the update time
		// is zero or less
		w.updatev(3.0);
		Assertions.assertEquals(1, sl.steps);
		
		// shouldnt step at all
		w.updatev(0.0);
		Assertions.assertEquals(1, sl.steps);
		// shouldnt step at all
		w.updatev(-1.0);
		Assertions.assertEquals(1, sl.steps);
	}
	
	/**
	 * Tests the step a discrete number of times method.
	 */
	@Test
	public void stepInt() {
		TestWorld w = new TestWorld();
		StepListenerCounter sl = new StepListenerCounter();
		w.addStepListener(sl);
		
		// make sure the specified number of steps are taken
		w.step(3);
		Assertions.assertEquals(3, sl.steps);
		
		// test zero and negative
		w.step(0);
		Assertions.assertEquals(3, sl.steps);
		w.step(-2);
		Assertions.assertEquals(3, sl.steps);
	}
	
	/**
	 * Tests the step a discrete number of times method using
	 * a specified elapsed time.
	 */
	@Test
	public void stepIntElapsed() {
		TestWorld w = new TestWorld();
		StepListenerCounter sl = new StepListenerCounter();
		w.addStepListener(sl);
		
		// make sure the specified number of steps are taken
		w.step(3, 1.0 / 50.0);
		Assertions.assertEquals(3, sl.steps);
		
		// test zero and negative
		w.step(0, 1.0 / 50.0);
		Assertions.assertEquals(3, sl.steps);
		w.step(-2, 1.0 / 50.0);
		Assertions.assertEquals(3, sl.steps);
		
		// test zero elapsed time (no steps should occur)
		w.step(1, 0);
		Assertions.assertEquals(3, sl.steps);
		
		// test negative elapsed time (no steps should occur)
		w.step(1, -1);
		Assertions.assertEquals(3, sl.steps);
	}
	
	/**
	 * Tests the remove body method.
	 */
	@Test
	public void removeBody() {
		TestWorld w = new TestWorld();
		
		// setup the destruction listener
		ContactListenerCounter cl = new ContactListenerCounter();
		DestructionListenerCounter dl = new DestructionListenerCounter();
		w.addContactListener(cl);
		w.addDestructionListener(dl);
		
		// test removing a null body
		boolean success = w.removeBody((Body) null);
		Assertions.assertFalse(success);
		
		// test removing a body not in the list
		success = w.removeBody(new Body());
		Assertions.assertFalse(success);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// remove one of them
		success = w.removeBody(b1, true);
		Assertions.assertTrue(success);
		Assertions.assertEquals(1, w.bodies.size());
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b1));
		
		// add that one back
		w.addBody(b1);
		Assertions.assertNotNull(b1.getOwner());
		Assertions.assertNotNull(b1.getFixtureModificationHandler());
		Assertions.assertTrue(w.broadphaseDetector.contains(b1));
		
		// create a joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		w.addJoint(j);
		
		// perform a world step to get contacts
		w.step(1);
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		// remove a body and make sure destruction events are called
		success = w.removeBody(b2, true);
		Assertions.assertTrue(success);
		// make sure it was added to the broadphase
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		// make sure the world has zero joints now
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has the first body
		Assertions.assertEquals(1, w.bodies.size());
		// make sure it really is the first body
		Assertions.assertEquals(b1, w.getBody(0));
		Assertions.assertEquals(1, cl.destroyed);
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		Assertions.assertEquals(0, n1.joints.size());

		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNull(n2);

		// make sure the destruction listener was called for the one
		// joint and one contact
		Assertions.assertEquals(2, dl.called);
		
		// make sure the collision data was cleaned up
		Assertions.assertEquals(0, w.collisionData.size());
		
		// test no notification
		w.addBody(b2);
		w.addJoint(j);
		
		// perform a world step to get contacts
		w.step(1);
		
		// reset the destruction listener count
		dl.called = 0;
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		// remove a body and make sure destruction events are called
		success = w.removeBody(b2, false);
		Assertions.assertTrue(success);
		// make sure it was added to the broadphase
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		// make sure the world has zero joints now
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has the first body
		Assertions.assertEquals(1, w.bodies.size());
		// make sure it really is the first body
		Assertions.assertEquals(b1, w.getBody(0));
		
		n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		Assertions.assertEquals(0, n1.joints.size());

		n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNull(n2);

		// make sure the destruction listener was NOT called
		Assertions.assertEquals(0, dl.called);
		
		// make sure the collision data was cleaned up
		Assertions.assertEquals(0, w.collisionData.size());
	}
	
	/**
	 * Tests the remove body method.
	 */
	@Test
	public void removeBodyAtIndex() {
		TestWorld w = new TestWorld();
		
		// setup the destruction listener
		DestructionListenerCounter dl = new DestructionListenerCounter();
		w.addDestructionListener(dl);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// remove one of them
		boolean success = w.removeBody(0);
		Assertions.assertTrue(success);
		Assertions.assertEquals(1, w.bodies.size());
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b1));
		
		// add that one back
		w.addBody(b1);
		Assertions.assertNotNull(b1.getOwner());
		Assertions.assertNotNull(b1.getFixtureModificationHandler());
		Assertions.assertTrue(w.broadphaseDetector.contains(b1));
		
		// create a joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		w.addJoint(j);
		
		// perform a world step to get contacts
		w.step(1);
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		// remove a body and make sure destruction events are called
		success = w.removeBody(0, true);
		Assertions.assertTrue(success);
		// make sure it was added to the broadphase
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		// make sure the world has zero joints now
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has the first body
		Assertions.assertEquals(1, w.bodies.size());
		// make sure it really is the first body
		Assertions.assertEquals(b1, w.getBody(0));
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		Assertions.assertEquals(0, n1.joints.size());

		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNull(n2);

		// make sure the destruction listener was called for the one
		// joint and one contact
		Assertions.assertEquals(2, dl.called);
		
		// make sure the collision data was cleaned up
		Assertions.assertEquals(0, w.collisionData.size());
		
		// test no notification
		w.addBody(b2);
		w.addJoint(j);
		
		// perform a world step to get contacts
		w.step(1);
		
		// reset the destruction listener count
		dl.called = 0;
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		// remove a body and make sure destruction events are called
		success = w.removeBody(1, false);
		Assertions.assertTrue(success);
		// make sure it was added to the broadphase
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		// make sure the world has zero joints now
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has the first body
		Assertions.assertEquals(1, w.bodies.size());
		// make sure it really is the first body
		Assertions.assertEquals(b1, w.getBody(0));
		
		n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		Assertions.assertEquals(0, n1.joints.size());

		n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNull(n2);

		// make sure the destruction listener was NOT called
		Assertions.assertEquals(0, dl.called);
		
		// make sure the collision data was cleaned up
		Assertions.assertEquals(0, w.collisionData.size());
	}
	
	/**
	 * Tests the remove body method ensuring that leaked collisions are cleaned up.
	 */
	@Test
	public void removeBodyMemoryLeak() {
		TestWorld w = new TestWorld();
		
		// setup the destruction listener
		DestructionListenerCounter dl = new DestructionListenerCounter();
		w.addDestructionListener(dl);
		
		// test removing a null body
		boolean success = w.removeBody((Body) null);
		Assertions.assertFalse(success);
		
		// test removing a body not in the list
		success = w.removeBody(new Body());
		Assertions.assertFalse(success);
		
		// setup the bodies
		Convex c1 = Geometry.createSquare(1.0);
		Convex c2 = Geometry.createSquare(1.0);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		b1.translate(0.5, 1.1);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// remove one of them
		success = w.removeBody(b1, true);
		Assertions.assertTrue(success);
		Assertions.assertEquals(1, w.bodies.size());
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b1));
		
		// add that one back
		w.addBody(b1);
		Assertions.assertNotNull(b1.getOwner());
		Assertions.assertNotNull(b1.getFixtureModificationHandler());
		Assertions.assertTrue(w.broadphaseDetector.contains(b1));
		
		// create a joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		w.addJoint(j);
		
		// perform a world step to get contacts
		w.step(1);
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		// remove a body and make sure destruction events are called
		success = w.removeBody(b2, true);
		Assertions.assertTrue(success);
		// make sure it was added to the broadphase
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		// make sure the world has zero joints now
		Assertions.assertEquals(0, w.joints.size());
		// make sure the world still has the first body
		Assertions.assertEquals(1, w.bodies.size());
		// make sure it really is the first body
		Assertions.assertEquals(b1, w.getBody(0));
		
		ConstraintGraphNode<Body> n1 = w.constraintGraph.getNode(b1);
		Assertions.assertNotNull(n1);
		Assertions.assertEquals(0, n1.contactConstraints.size());
		Assertions.assertEquals(0, n1.joints.size());

		ConstraintGraphNode<Body> n2 = w.constraintGraph.getNode(b2);
		Assertions.assertNull(n2);

		// make sure the destruction listener was called for the joint
		Assertions.assertEquals(1, dl.called);
		
		// NOTE: the collision will remain because it didn't make it to
		// the contact constraint stage, but it should be cleaned up
		// in the next iteration of the engine
		Assertions.assertEquals(1, w.collisionData.size());
		
		// step the engine
		w.step(1);
		
		// make sure the leaked collision was cleaned up
		Assertions.assertEquals(0, w.collisionData.size());
	}
	
	/**
	 * Tests the removeAll method.
	 */
	@Test
	public void removeAll() {
		TestWorld w = new TestWorld();
		
		// setup the listener
		DestructionListenerCounter dl = new DestructionListenerCounter();
		w.addDestructionListener(dl);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// setup the joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		// perform a world step to generate contacts
		w.step(1);
		
		// call the clear method
		w.removeAllBodiesAndJoints(true);
		
		// verify that it cleared everything and made all the callbacks
		Assertions.assertEquals(0, w.constraintGraph.size());
		Assertions.assertEquals(0, w.collisionData.size());
		Assertions.assertEquals(0, w.joints.size());
		Assertions.assertEquals(0, w.bodies.size());

		// one contact, one joint, and two bodies
		Assertions.assertEquals(4, dl.called);
	}
	
	/**
	 * Tests the removeAllBodies method.
	 * @since 3.0.2
	 */
	@Test
	public void removeAllBodies() {
		TestWorld w = new TestWorld();
		
		// setup the listener
		ContactListenerCounter cl = new ContactListenerCounter();
		DestructionListenerCounter dl = new DestructionListenerCounter();
		w.addContactListener(cl);
		w.addDestructionListener(dl);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// setup the joint
		Joint<Body> j = new DistanceJoint<Body>(b1, b2, new Vector2(), new Vector2());
		j.setCollisionAllowed(true);
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		// perform a world step to generate contacts
		w.step(1);
		
		// call the remove all bodies method
		w.removeAllBodies(true);
		
		// this method should remove everything because joints cannot exist
		// without the bodies
		
		// verify that it cleared everything and made all the callbacks
		Assertions.assertEquals(0, w.constraintGraph.size());
		Assertions.assertEquals(0, w.collisionData.size());
		Assertions.assertEquals(0, w.joints.size());
		Assertions.assertEquals(0, w.bodies.size());
		
		// one contact, one joint, and two bodies
		Assertions.assertEquals(4, dl.called);
		Assertions.assertEquals(1, cl.destroyed);
		Assertions.assertEquals(0, cl.end);
		
		// now try without notification
		dl.called = 0;
		cl.destroyed = 0;
		
		w.addBody(b1);
		w.addBody(b2);
		w.addJoint(j);
		
		// perform a world step to generate contacts
		w.step(1);
		
		// call the remove all bodies method
		w.removeAllBodies();
		
		// this method should remove everything because joints cannot exist
		// without the bodies
		
		// verify that it cleared everything and made all the callbacks
		Assertions.assertEquals(0, w.constraintGraph.size());
		Assertions.assertEquals(0, w.collisionData.size());
		Assertions.assertEquals(0, w.joints.size());
		Assertions.assertEquals(0, w.bodies.size());
		
		// one contact, one joint, and two bodies
		Assertions.assertEquals(0, dl.called);
		Assertions.assertEquals(0, cl.destroyed);
		Assertions.assertEquals(0, cl.end);
	}

	/**
	 * Tests a bug introduced in 4.1.0 where the world would try to do a remove twice
	 * on an iterator and throw an IllegalStateException.
	 * @since 4.1.1
	 */
	@Test
	public void removeBodyIllegalStateException() {
		// NOTE: this method will throw an IllegalStateException in the following condition:
		// 1. Two bodies are overlapping wrt. CCD AABBs
		// 2. One of those bodies is removed
		// 3. Either of the removed bodies is moved to where they're AABBs are no longer overlapping
		// This causes the iterator.remove() method to be called twice, thus producing the
		// IllegalStateException.
		
		// This method sets up the above scenario and is successful if it DOES NOT throw
		// an IllegalStateException
		
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		b1.addFixture(Geometry.createCircle(1.0));
		b1.setMass(MassType.NORMAL);
		w.addBody(b1);
		
		Body b2 = new Body();
		b2.addFixture(Geometry.createCircle(1.0));
		b2.setMass(MassType.NORMAL);
		w.addBody(b2);
		
		w.step(1);
		
		w.removeBody(b2);
		
		// force the problem case
		w.getContinuousCollisionDetectionBroadphaseDetector().setUpdated(b1);
		Transform tx = new Transform();
		tx.translate(10, 10);
		b2.setTransform(tx);
		b2.getPreviousTransform().set(b2.getTransform());
		
		w.step(1);
	}
	
	/**
	 * Make sure disabled or sensor contacts don't make it into
	 * the solve stage.
	 */
	@Test
	public void disabledAndSensor() {
		TestWorld world = new TestWorld();
		world.setGravity(World.ZERO_GRAVITY);
		
		Convex c1 = Geometry.createUnitCirclePolygon(6, 0.7);
		Convex c2 = Geometry.createEquilateralTriangle(1.0);
		Convex c3 = Geometry.createCircle(1.0);
		Convex c4 = Geometry.createSquare(1.2);
		
		Body b1 = new Body();
		b1.addFixture(c1);
		b1.setMass(MassType.NORMAL);
		world.addBody(b1);
		
		Body b2 = new Body();
		BodyFixture f2 = b2.addFixture(c2);
		f2.setSensor(true);
		b2.setMass(MassType.NORMAL);
		world.addBody(b2);
		
		Body b3 = new Body();
		b3.addFixture(c3);
		b3.setMass(MassType.NORMAL);
		world.addBody(b3);
		
		Body b4 = new Body();
		b4.addFixture(c4);
		b4.setMass(MassType.NORMAL);
		world.addBody(b4);
		
		// override the contact adapter to simulate a disabled contact
		world.addContactListener(new ContactListenerAdapter<Body>() {
			@Override
			public void begin(ContactCollisionData<Body> collision, Contact contact) {
				
				if ((collision.getBody1() == b1 && collision.getBody2() == b2) ||
					(collision.getBody1() == b2 && collision.getBody2() == b1)) {
					collision.getContactConstraint().setEnabled(false);
				}
				
				super.begin(collision, contact);
			}
		});
		
		// override the contact constraint solver
		// to check for any disabled or sensor contacts
		world.setContactConstraintSolver(new SequentialImpulses<Body>() {
			@Override
			public void initialize(List<ContactConstraint<Body>> contactConstraints, TimeStep step, Settings settings) {
				for (ContactConstraint<Body> cc : contactConstraints) {
					if (!cc.isEnabled() || cc.isSensor()) {
						Assertions.fail();
					}
				}
				super.initialize(contactConstraints, step, settings);
			}
		});
		
		world.step(1);
	}
	
	/**
	 * Tests the scenario where a sensor fixture is removed and as such
	 * triggers any sensor contact bodies to have their atRest flag reset.
	 * @since 4.1.4
	 */
	@Test
	public void sensorRemovalShouldNotClearAtRestState() {
		TestWorld w = new TestWorld();
		w.setGravity(0.0, 0.0);
		
		Body b1 = new Body();
		BodyFixture bf = b1.addFixture(Geometry.createCircle(1.0));
		bf.setSensor(true);
		b1.translate(-0.5, 0.0);
		b1.setMass(MassType.INFINITE);
		w.addBody(b1);
		
		Body b2 = new Body();
		b2.addFixture(Geometry.createCircle(1.0));
		b2.translate(0.4, 0.0);
		b2.setMass(MassType.NORMAL);
		w.addBody(b2);
		
		w.step(10);
		
		b2.setAtRest(true);
		Assertions.assertTrue(b2.isAtRest());
		
		b1.removeFixture(bf);
		Assertions.assertTrue(b2.isAtRest());
		
		// now try the remove all method
		
		b1.addFixture(bf);
		w.step(1);
		b2.setAtRest(true);
		Assertions.assertTrue(b2.isAtRest());
		
		b1.removeAllFixtures();
		Assertions.assertTrue(b2.isAtRest());
		
		// try removal when the state of the contact is disabled
		
		bf.setSensor(false);
		b1.addFixture(bf);
		
		w.addContactListener(new ContactListenerAdapter<Body>() {
			@Override
			public void collision(ContactCollisionData<Body> collision) {
				collision.getContactConstraint().setEnabled(false);
			}
		});
		
		w.step(1);
		b2.setAtRest(true);
		Assertions.assertTrue(b2.isAtRest());
		
		b1.removeFixture(bf);
		Assertions.assertTrue(b2.isAtRest());
	}
	
	/**
	 * Tests the solved flag state.
	 * @since 5.0.1
	 */
	@Test
	public void solvedFlag() {
		TestWorld w = new TestWorld();
		w.setGravity(0.0, 0.0);
		
		Body b1 = new Body();
		Body b2 = new Body();
		BodyFixture bf1 = b1.addFixture(Geometry.createSquare(0.5));
		BodyFixture bf2 = b2.addFixture(Geometry.createSquare(0.5));
		
		b1.setMass(MassType.NORMAL);
		b2.setMass(MassType.NORMAL);
		bf1.setRestitution(0.1);
		bf2.setRestitution(0.1);
		b1.translate(0.450, 0.499);
		w.addBody(b1);
		w.addBody(b2);
		
		// set one to a sensor
		bf1.setSensor(true);
		
		w.step(1);
		
		List<ContactConstraint<Body>> ccs = w.getContacts(b1);
		ContactConstraint<Body> cc = ccs.get(0);
		Assertions.assertEquals(2, cc.getContacts().size());
		Assertions.assertFalse(cc.getContacts().get(0).isSolved());
		Assertions.assertFalse(cc.getContacts().get(1).isSolved());
		
		// disable, but reset sensor to false
		bf1.setSensor(false);
		cc.setEnabled(false);
		
		w.step(1);
		
		Assertions.assertEquals(2, cc.getContacts().size());
		Assertions.assertFalse(cc.getContacts().get(0).isSolved());
		Assertions.assertFalse(cc.getContacts().get(1).isSolved());
		
		// disable, but reset sensor to false
		cc.setEnabled(true);
		
		w.step(1);
		
		Assertions.assertEquals(2, cc.getContacts().size());
		Assertions.assertTrue(cc.getContacts().get(0).isSolved());
		Assertions.assertTrue(cc.getContacts().get(1).isSolved());
	}
}