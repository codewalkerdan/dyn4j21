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
package com.codewalker.dyn4j21.world;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import com.codewalker.dyn4j21.collision.AxisAlignedBounds;
import com.codewalker.dyn4j21.collision.CategoryFilter;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.CollisionPair;
import com.codewalker.dyn4j21.collision.broadphase.AABBExpansionMethod;
import com.codewalker.dyn4j21.collision.broadphase.AABBProducer;
import com.codewalker.dyn4j21.collision.broadphase.BroadphaseFilter;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemBroadphaseDetector;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemBroadphaseDetectorAdapter;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemBroadphaseFilter;
import com.codewalker.dyn4j21.collision.broadphase.CollisionItemAABBProducer;
import com.codewalker.dyn4j21.collision.broadphase.Sap;
import com.codewalker.dyn4j21.collision.broadphase.StaticValueAABBExpansionMethod;
import com.codewalker.dyn4j21.collision.continuous.ConservativeAdvancement;
import com.codewalker.dyn4j21.collision.continuous.TimeOfImpactDetector;
import com.codewalker.dyn4j21.collision.manifold.ClippingManifoldSolver;
import com.codewalker.dyn4j21.collision.manifold.Manifold;
import com.codewalker.dyn4j21.collision.manifold.ManifoldSolver;
import com.codewalker.dyn4j21.collision.narrowphase.Gjk;
import com.codewalker.dyn4j21.collision.narrowphase.LinkPostProcessor;
import com.codewalker.dyn4j21.collision.narrowphase.NarrowphaseDetector;
import com.codewalker.dyn4j21.collision.narrowphase.NarrowphasePostProcessor;
import com.codewalker.dyn4j21.collision.narrowphase.RaycastDetector;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.geometry.AABB;
import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Ray;
import com.codewalker.dyn4j21.geometry.Transform;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.world.listener.BoundsListener;
import com.codewalker.dyn4j21.world.listener.BoundsListenerAdapter;
import com.codewalker.dyn4j21.world.listener.CollisionListener;
import com.codewalker.dyn4j21.world.listener.CollisionListenerAdapter;
import com.codewalker.dyn4j21.world.result.ConvexCastResult;
import com.codewalker.dyn4j21.world.result.ConvexDetectResult;
import com.codewalker.dyn4j21.world.result.DetectResult;
import com.codewalker.dyn4j21.world.result.RaycastResult;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests for the AbstractCollisionWorld class.
 * @author William Bittle
 * @version 4.0.0
 * @since 4.0.0
 */
public class AbstractCollisionWorldTest {
	private class TestWorld extends AbstractCollisionWorld<Body, BodyFixture, WorldCollisionData<Body>> {

		public TestWorld() {
			super();
		}

		public TestWorld(int initialBodyCapacity) {
			super(initialBodyCapacity);
		}

		@Override
		protected WorldCollisionData<Body> createCollisionData(CollisionPair<CollisionItem<Body, BodyFixture>> pair) {
			return new WorldCollisionData<Body>(pair);
		}

		@Override
		protected void processCollisions(Iterator<WorldCollisionData<Body>> iterator) {
			while (iterator.hasNext()) {
				iterator.next();
			}
		}
	}
	
	private class BoundsListenerCounter extends BoundsListenerAdapter<Body, BodyFixture> {
		int n = 0;
		@Override
		public void outside(Body body) {
			n++;
		}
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
		
		// test create with initial size
		w = new TestWorld(16);
		w = new TestWorld(-16);
		w = new TestWorld(0);
	}
	
	/**
	 * Tests the add body method.
	 */
	@Test
	public void addBody() {
		TestWorld w = new TestWorld();
		
		Body b = new Body();
		b.addFixture(Geometry.createCapsule(1.0, 0.5));
		
		Assertions.assertNull(b.getOwner());
		Assertions.assertNull(b.getFixtureModificationHandler());
		Assertions.assertEquals(0, w.bodies.size());
		
		w.addBody(b);
		Assertions.assertEquals(1, w.bodies.size());
		
		// make sure the body's world reference is there
		Assertions.assertNotNull(b.getOwner());
		Assertions.assertEquals(w, b.getOwner());
		Assertions.assertNotNull(b.getFixtureModificationHandler());
		
		// make sure it was added to the broadphase
		Assertions.assertTrue(w.broadphaseDetector.contains(b));
		Assertions.assertTrue(w.broadphaseDetector.contains(b, b.getFixture(0)));
	}

	/**
	 * Tests the add body method passing a null value.
	 */
	@Test
	public void addNullBody() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.addBody((Body) null));
	}
	
	/**
	 * Tests the add body method attempting to add the
	 * same body more than once.
	 */
	@Test
	public void addSameBodyToSameWorld() {
		TestWorld w = new TestWorld();
		Body b1 = new Body();
		w.addBody(b1);
		Assertions.assertThrows(IllegalArgumentException.class, () -> w.addBody(b1));
	}

	/**
	 * Tests the add body method attempting to add the
	 * same body more than once.
	 */
	@Test
	public void addBodyFromOtherWorld() {
		TestWorld w1 = new TestWorld();
		TestWorld w2 = new TestWorld();
		Body b1 = new Body();
		w1.addBody(b1);
		Assertions.assertThrows(IllegalArgumentException.class, () -> w2.addBody(b1));
	}
	
	/**
	 * Tests the removeAllBodies method.
	 */
	@Test
	public void removeAllBodies() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertEquals(0, w.bodies.size());
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		Assertions.assertNotNull(b1.getOwner());
		Assertions.assertNotNull(b1.getFixtureModificationHandler());
		Assertions.assertNotNull(b2.getOwner());
		Assertions.assertNotNull(b2.getFixtureModificationHandler());
		Assertions.assertEquals(2, w.bodies.size());
		
		Assertions.assertTrue(w.broadphaseDetector.contains(b1));
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, b1.getFixture(0)));
		Assertions.assertTrue(w.broadphaseDetector.contains(b2));
		Assertions.assertTrue(w.broadphaseDetector.contains(b2, b2.getFixture(0)));
		
		Assertions.assertEquals(1, w.collisionData.size());
		
		w.removeAllBodies();
		
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertEquals(0, w.bodies.size());
		
		Assertions.assertFalse(w.broadphaseDetector.contains(b1));
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, b1.getFixture(0)));
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		Assertions.assertFalse(w.broadphaseDetector.contains(b2, b2.getFixture(0)));
		
		Assertions.assertEquals(0, w.collisionData.size());
	}
	
	/**
	 * Tests the containsBody method.
	 */
	@Test
	public void containsBody() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);

		Assertions.assertTrue(w.containsBody(b1));
		Assertions.assertTrue(w.containsBody(b2));
		Assertions.assertFalse(w.containsBody(null));
		Assertions.assertFalse(w.containsBody(new Body()));
	}

	/**
	 * Tests the removeBody method w/ a negative index.
	 */
	@Test
	public void removeBodyNegativeIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.removeBody(-1));
	}
	
	/**
	 * Tests the removeBody method w/ a non-existent index.
	 */
	@Test
	public void removeBodyBadIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.removeBody(2));
	}
	
	/**
	 * Tests the removeBody method.
	 */
	@Test
	public void removeBody() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		// test removing a null body
		Assertions.assertFalse(w.removeBody((Body) null));
		
		// test removing a body not in the list
		Assertions.assertFalse(w.removeBody(new Body()));
		
		Assertions.assertTrue(w.removeBody(b1));
		
		Assertions.assertNull(b1.getOwner());
		Assertions.assertNull(b1.getFixtureModificationHandler());
		Assertions.assertNotNull(b2.getOwner());
		Assertions.assertNotNull(b2.getFixtureModificationHandler());
		Assertions.assertEquals(1, w.bodies.size());
		
		Assertions.assertFalse(w.broadphaseDetector.contains(b1));
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, b1.getFixture(0)));
		Assertions.assertTrue(w.broadphaseDetector.contains(b2));
		Assertions.assertTrue(w.broadphaseDetector.contains(b2, b2.getFixture(0)));
		
		// NOTE: collision data will be removed in the next iteration
		Assertions.assertEquals(1, w.collisionData.size());
		
		w.detect();
		
		// it should be removed now
		Assertions.assertEquals(0, w.collisionData.size());
		
		Assertions.assertTrue(w.removeBody(0));
		Assertions.assertNull(b2.getOwner());
		Assertions.assertNull(b2.getFixtureModificationHandler());
		Assertions.assertEquals(0, w.bodies.size());
		
		Assertions.assertFalse(w.broadphaseDetector.contains(b2));
		Assertions.assertFalse(w.broadphaseDetector.contains(b2, b2.getFixture(0)));
	}
	
	/**
	 * Tests the getBodies method.
	 */
	@Test
	public void getBodies() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertEquals(2, w.getBodies().size());
	}
	
	/**
	 * Tests the getBodies method when trying to remove an item.
	 */
	@Test
	public void getBodiesAndRemove() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(UnsupportedOperationException.class, () -> w.getBodies().remove(0));
	}

	/**
	 * Tests the getBodies method when trying to remove an item.
	 */
	@Test
	public void getBodiesAndAdd() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(UnsupportedOperationException.class, () -> w.getBodies().add(new Body()));
	}
	
	/**
	 * Tests the getBody w/ index method.
	 */
	@Test
	public void getBodyAtIndex() {
		TestWorld w = new TestWorld();
		
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertEquals(b1, w.getBody(0));
		Assertions.assertEquals(b2, w.getBody(1));
	}
	
	/**
	 * Tests the getBody method w/ a negative index.
	 */
	@Test
	public void getBodyAtNegativeIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.getBody(-1));
	}
	
	/**
	 * Tests the getBody method w/ a non-existent index.
	 */
	@Test
	public void getBodyAtBadIndex() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> w.getBody(2));
	}
	
	/**
	 * Tests the getBodies method.
	 */
	@Test
	public void getBodyCount() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertEquals(2, w.getBodyCount());
	}
	
	/**
	 * Tests the isEmpty method.
	 */
	@Test
	public void isEmpty() {
		TestWorld w = new TestWorld();
		
		Assertions.assertTrue(w.isEmpty());
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertFalse(w.isEmpty());
	}
	
	/**
	 * Tests the getBodyIterator method.
	 */
	@Test
	public void getBodyIterator() {
		TestWorld w = new TestWorld();
		
		Assertions.assertNotNull(w.getBodyIterator());
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertNotNull(w.getBodyIterator());
		
		int i = 0;
		Iterator<Body> it = w.getBodyIterator();
		while (it.hasNext()) {
			Assertions.assertNotNull(it.next());
			i++;
		}
		
		Assertions.assertEquals(w.bodies.size(), i);
		
		i = 0;
		it = w.getBodyIterator();
		while (it.hasNext()) {
			i++;
			it.next();
			it.remove();
			Assertions.assertEquals(2 - i, w.bodies.size());
		}
	}
	
	/**
	 * Tests the getBodyIterator method.
	 */
	@Test
	public void getBodyIteratorFailure() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Body b1 = new Body();
		Body b2 = new Body();
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// test overflow
		Iterator<Body> it = w.getBodyIterator();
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
		it = w.getBodyIterator();
		try {
			it.remove();
			Assertions.fail();
		} catch (IllegalStateException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test second remove
		it = w.getBodyIterator();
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
		it = w.getBodyIterator();
		try {
			it.next();
			w.removeAllBodies();
			it.remove();
			Assertions.fail();
		} catch (IndexOutOfBoundsException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}

	/**
	 * Tests the getBounds and setBounds methods.
	 */
	@Test
	public void getAndSetBounds() {
		TestWorld w = new TestWorld();
		Assertions.assertNull(w.getBounds());
		
		AxisAlignedBounds bounds = new AxisAlignedBounds(10, 10);
		w.setBounds(bounds);
		
		Assertions.assertNotNull(w.getBounds());
		Assertions.assertEquals(bounds, w.getBounds());
		
		w.setBounds(null);
	}
	
	/**
	 * Tests the set broadphase detector method.
	 */
	@Test
	public void getAndSetBroadphaseDetector() {
		TestWorld w = new TestWorld();
		
		Body b = new Body();
		b.addFixture(Geometry.createCircle(1.0));
		w.addBody(b);
		
		CollisionItemBroadphaseDetector<Body, BodyFixture> original = w.getBroadphaseDetector();
		Assertions.assertNotNull(original);
		
		BroadphaseFilter<CollisionItem<Body, BodyFixture>> broadphaseFilter = new CollisionItemBroadphaseFilter<Body, BodyFixture>();
		AABBProducer<CollisionItem<Body, BodyFixture>> aabbProducer = new CollisionItemAABBProducer<Body, BodyFixture>();
    	AABBExpansionMethod<CollisionItem<Body, BodyFixture>> aabbExpansionMethod = new StaticValueAABBExpansionMethod<CollisionItem<Body, BodyFixture>>(0.2);
		CollisionItemBroadphaseDetector<Body, BodyFixture> bd = 
    			new CollisionItemBroadphaseDetectorAdapter<Body, BodyFixture>(
    					new Sap<CollisionItem<Body, BodyFixture>>(
    							broadphaseFilter, 
    							aabbProducer, 
    							aabbExpansionMethod)); 
		
		w.setBroadphaseDetector(bd);
		Assertions.assertSame(bd, w.getBroadphaseDetector());
		Assertions.assertNotSame(original, w.getBroadphaseDetector());
		
		// test bodies are re-added
		Assertions.assertTrue(w.broadphaseDetector.contains(b));
		Assertions.assertTrue(w.broadphaseDetector.contains(b, b.getFixture(0)));
	}
	
	/**
	 * Tests the set broadphase detector method passing a null value.
	 */
	@Test
	public void setNullBroadphaseDetector() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setBroadphaseDetector(null));
	}
	
	/**
	 * Tests the get/set broadphase filter methods.
	 */
	@Test
	public void getAndSetBroadphaseFilter() {
		TestWorld w = new TestWorld();
		
		BroadphaseCollisionDataFilter<Body, BodyFixture> original = w.getBroadphaseCollisionDataFilter();
		Assertions.assertNotNull(original);
		
		CollisionBodyBroadphaseCollisionDataFilter<Body, BodyFixture> filter = new CollisionBodyBroadphaseCollisionDataFilter<Body, BodyFixture>();
		w.setBroadphaseCollisionDataFilter(filter);
		
		Assertions.assertSame(filter, w.getBroadphaseCollisionDataFilter());
		Assertions.assertNotSame(original, w.getBroadphaseCollisionDataFilter());
	}
	
	/**
	 * Tests the set broadphase filter method passing a null value.
	 */
	@Test
	public void setNullBroadphaseFilter() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setBroadphaseCollisionDataFilter(null));
	}
	
	/**
	 * Tests the set narrowphase detector method.
	 */
	@Test
	public void getAndSetNarrowphaseDetector() {
		TestWorld w = new TestWorld();
		
		NarrowphaseDetector original = w.getNarrowphaseDetector();
		Assertions.assertNotNull(original);
		
		NarrowphaseDetector nd = new Gjk();
		w.setNarrowphaseDetector(nd);
		
		Assertions.assertSame(nd, w.getNarrowphaseDetector());
		Assertions.assertNotSame(original, w.getNarrowphaseDetector());
	}
	
	/**
	 * Tests the set narrowphase detector method passing a null value.
	 */
	@Test
	public void setNullNarrowphaseDetector() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setNarrowphaseDetector(null));
	}

	/**
	 * Tests the get/set narrowphase post processor methods.
	 */
	@Test
	public void getAndSetNarrowphasePostProcessor() {
		TestWorld w = new TestWorld();
		
		NarrowphasePostProcessor original = w.getNarrowphasePostProcessor();
		Assertions.assertNotNull(original);
		
		NarrowphasePostProcessor npp = new LinkPostProcessor();
		w.setNarrowphasePostProcessor(npp);
		
		Assertions.assertSame(npp, w.getNarrowphasePostProcessor());
		Assertions.assertNotSame(original, w.getNarrowphasePostProcessor());
	}
	
	/**
	 * Tests the set narrowphase post processor method passing a null value.
	 */
	@Test
	public void setNullNarrowphasePostProcessor() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setNarrowphasePostProcessor(null));
	}
	
	/**
	 * Tests the set manifold solver method.
	 */
	@Test
	public void setManifoldSolver() {
		TestWorld w = new TestWorld();
		
		ManifoldSolver original = w.getManifoldSolver();
		Assertions.assertNotNull(original);
		
		ManifoldSolver ms = new ClippingManifoldSolver();
		w.setManifoldSolver(ms);
		
		Assertions.assertSame(ms, w.getManifoldSolver());
		Assertions.assertNotSame(original, w.getManifoldSolver());
	}
	
	/**
	 * Tests the set manifold solver method passing a null value.
	 */
	@Test
	public void setNullManifoldSolver() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setManifoldSolver(null));
	}
	
	/**
	 * Tests the set time of impact detector method.
	 * @since 1.2.0
	 */
	@Test
	public void setTimeOfImpactDetector() {
		TestWorld w = new TestWorld();
		
		TimeOfImpactDetector original = w.getTimeOfImpactDetector();
		Assertions.assertNotNull(original);
		
		TimeOfImpactDetector toid = new ConservativeAdvancement();
		w.setTimeOfImpactDetector(toid);
		
		Assertions.assertSame(toid, w.getTimeOfImpactDetector());
		Assertions.assertNotSame(original, w.getTimeOfImpactDetector());
	}
	
	/**
	 * Tests the set time of impact detector method passing a null value.
	 * @since 1.2.0
	 */
	@Test
	public void setNullTimeOfImpactDetector() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setTimeOfImpactDetector(null));
	}
	
	/**
	 * Tests the set raycast detector method.
	 * @since 2.0.0
	 */
	@Test
	public void setRaycastDetector() {
		TestWorld w = new TestWorld();
		w.setRaycastDetector(new Gjk());
		
		RaycastDetector original = w.getRaycastDetector();
		Assertions.assertNotNull(original);
		
		RaycastDetector rd = new Gjk();
		w.setRaycastDetector(rd);
		
		Assertions.assertSame(rd, w.getRaycastDetector());
		Assertions.assertNotSame(original, w.getRaycastDetector());
	}
	
	/**
	 * Tests the set raycast detector method passing a null value.
	 * @since 2.0.0
	 */
	@Test
	public void setNullRaycastDetector() {
		TestWorld w = new TestWorld();
		Assertions.assertThrows(NullPointerException.class, () -> w.setRaycastDetector(null));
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
		
		AABB aabb1 = w.broadphaseDetector.getAABB(b1, b1.getFixture(0)).copy();
		AABB aabb2 = w.broadphaseDetector.getAABB(b2, b2.getFixture(0)).copy();
		
		w.detect();
		
		WorldCollisionData<Body> data = w.getCollisionData(b1, b1.getFixture(0), b2, b2.getFixture(0));
		Manifold m0 = data.getManifold().copy();
		
		w.shift(new Vector2(1.0, 1.0));
		
		// shift bodies
		Assertions.assertEquals(1.0, b1.getWorldCenter().x);
		Assertions.assertEquals(1.0, b1.getWorldCenter().y);
		Assertions.assertEquals(1.0, b2.getWorldCenter().x);
		Assertions.assertEquals(1.0, b2.getWorldCenter().y);
		
		// shift AABBs in broadphase
		Assertions.assertEquals(aabb1.getMinX() + 1.0, w.broadphaseDetector.getAABB(b1, b1.getFixture(0)).getMinX());
		Assertions.assertEquals(aabb1.getMinY() + 1.0, w.broadphaseDetector.getAABB(b1, b1.getFixture(0)).getMinY());
		Assertions.assertEquals(aabb1.getMaxX() + 1.0, w.broadphaseDetector.getAABB(b1, b1.getFixture(0)).getMaxX());
		Assertions.assertEquals(aabb1.getMaxY() + 1.0, w.broadphaseDetector.getAABB(b1, b1.getFixture(0)).getMaxY());
		Assertions.assertEquals(aabb2.getMinX() + 1.0, w.broadphaseDetector.getAABB(b2, b2.getFixture(0)).getMinX());
		Assertions.assertEquals(aabb2.getMinY() + 1.0, w.broadphaseDetector.getAABB(b2, b2.getFixture(0)).getMinY());
		Assertions.assertEquals(aabb2.getMaxX() + 1.0, w.broadphaseDetector.getAABB(b2, b2.getFixture(0)).getMaxX());
		Assertions.assertEquals(aabb2.getMaxY() + 1.0, w.broadphaseDetector.getAABB(b2, b2.getFixture(0)).getMaxY());
		
		// shift bounds
		Assertions.assertEquals(1.0, bounds.getTranslation().x);
		Assertions.assertEquals(1.0, bounds.getTranslation().y);
		
		// shift manifolds
		Assertions.assertEquals(m0.getPoints().size(), data.getManifold().getPoints().size());
		Assertions.assertEquals(m0.getPoints().get(0).getPoint().x + 1.0, data.getManifold().getPoints().get(0).getPoint().x);
		Assertions.assertEquals(m0.getPoints().get(0).getPoint().y + 1.0, data.getManifold().getPoints().get(0).getPoint().y);
	}
	
	/**
	 * Test the getCollisionData method.
	 */
	@Test
	public void getCollisionData() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);
		Convex c3 = Geometry.createCircle(2.0);
		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		Body b3 = new Body(); b3.addFixture(c3); b3.setMass(MassType.INFINITE); b3.translate(-5.0, 0.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		w.addBody(b3);
		
		w.detect();
		
		WorldCollisionData<Body> data = w.getCollisionData(b1, b1.getFixture(0), b2, b2.getFixture(0));
		Assertions.assertNotNull(data);
		Assertions.assertNotNull(data.getPair());
		Assertions.assertTrue(data.getBody1() == b1 || data.getBody1() == b2);
		Assertions.assertTrue(data.getBody2() == b1 || data.getBody2() == b2);
		Assertions.assertTrue(data.getFixture1() == b1.getFixture(0) || data.getFixture1() == b2.getFixture(0));
		Assertions.assertTrue(data.getFixture2() == b1.getFixture(0) || data.getFixture2() == b2.getFixture(0));
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertNotNull(data.getPenetration());
		Assertions.assertNotNull(data.getManifold());
		Assertions.assertTrue(data.getManifold().getNormal().x != 0 || data.getManifold().getNormal().y != 0);
		Assertions.assertEquals(1, data.getManifold().getPoints().size());
		
		// test non-existent collision
		data = w.getCollisionData(b1, b1.getFixture(0), b3, b3.getFixture(0));
		Assertions.assertNull(data);
		
		// test body/fixture not in world
		data = w.getCollisionData(new Body(), b1.getFixture(0), b2, b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, b1.getFixture(0), new Body(), b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, new BodyFixture(Geometry.createCircle(0.5)), b2, b2.getFixture(0));
		Assertions.assertNull(data);
		
		// test null
		data = w.getCollisionData(null, b1.getFixture(0), new Body(), b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, b1.getFixture(0), null, b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(null, b1.getFixture(0), null, b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(null, null, null, b3.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(null, null, null, null);
		Assertions.assertNull(data);
	}

	/**
	 * Test the getCollisionDataIterator method.
	 */
	@Test
	public void getCollisionDataIterator() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		// test the iterator
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		
		Assertions.assertTrue(it.hasNext());
		
		WorldCollisionData<Body> data = it.next();
		Assertions.assertNotNull(data);
		Assertions.assertNotNull(data.getPair());
		Assertions.assertTrue(data.getBody1() == b1 || data.getBody1() == b2);
		Assertions.assertTrue(data.getBody2() == b1 || data.getBody2() == b2);
		Assertions.assertTrue(data.getFixture1() == b1.getFixture(0) || data.getFixture1() == b2.getFixture(0));
		Assertions.assertTrue(data.getFixture2() == b1.getFixture(0) || data.getFixture2() == b2.getFixture(0));
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertNotNull(data.getPenetration());
		Assertions.assertNotNull(data.getManifold());
		Assertions.assertTrue(data.getManifold().getNormal().x != 0 || data.getManifold().getNormal().y != 0);
		Assertions.assertEquals(1, data.getManifold().getPoints().size());
		
		// test with a broadphase only collision
		Convex c3 = Geometry.createCircle(1.0);
		Body b3 = new Body(); b3.addFixture(c3); b3.setMass(MassType.INFINITE); b3.translate(-5.0, 0.0);
		Convex c4 = Geometry.createCircle(1.0);
		Body b4 = new Body(); b4.addFixture(c4); b4.setMass(MassType.INFINITE); b4.translate(-3.5, 1.5);
		
		w.addBody(b3);
		w.addBody(b4);
		
		w.detect();
		
		it = w.getCollisionDataIterator();
		
		Assertions.assertTrue(it.hasNext());
		
		data = it.next();
		Assertions.assertNotNull(data);
		Assertions.assertNotNull(data.getPair());
		Assertions.assertTrue(data.getBody1() == b1 || data.getBody1() == b2);
		Assertions.assertTrue(data.getBody2() == b1 || data.getBody2() == b2);
		Assertions.assertTrue(data.getFixture1() == b1.getFixture(0) || data.getFixture1() == b2.getFixture(0));
		Assertions.assertTrue(data.getFixture2() == b1.getFixture(0) || data.getFixture2() == b2.getFixture(0));
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		Assertions.assertNotNull(data.getPenetration());
		Assertions.assertNotNull(data.getManifold());
		Assertions.assertTrue(data.getManifold().getNormal().x != 0 || data.getManifold().getNormal().y != 0);
		Assertions.assertEquals(1, data.getManifold().getPoints().size());
		
		Assertions.assertTrue(it.hasNext());
		
		data = it.next();
		Assertions.assertNotNull(data);
		Assertions.assertNotNull(data.getPair());
		Assertions.assertTrue(data.getBody1() == b3 || data.getBody1() == b4);
		Assertions.assertTrue(data.getBody2() == b3 || data.getBody2() == b4);
		Assertions.assertTrue(data.getFixture1() == b3.getFixture(0) || data.getFixture1() == b4.getFixture(0));
		Assertions.assertTrue(data.getFixture2() == b3.getFixture(0) || data.getFixture2() == b4.getFixture(0));
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertFalse(data.isNarrowphaseCollision());
		Assertions.assertFalse(data.isManifoldCollision());
		
		// test removal and filtering
		w.removeBody(b3);
		
		Assertions.assertEquals(2, w.collisionData.size());
		
		data = w.getCollisionData(b3, b3.getFixture(0), b4, b4.getFixture(0));
		Assertions.assertNull(data);
		
		it = w.getCollisionDataIterator();
		Assertions.assertTrue(it.hasNext());
		data = it.next();
		Assertions.assertFalse(it.hasNext());
		
		w.addBody(b3);
		w.detect();
		w.removeBody(b4);
		
		Assertions.assertEquals(2, w.collisionData.size());
		
		data = w.getCollisionData(b3, b3.getFixture(0), b4, b4.getFixture(0));
		Assertions.assertNull(data);
		
		it = w.getCollisionDataIterator();
		Assertions.assertTrue(it.hasNext());
		data = it.next();
		Assertions.assertFalse(it.hasNext());
	}
	
	/**
	 * Test the getCollisionDataIterator remove method.
	 */
	@Test
	public void getCollisionDataIteratorFailure() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		it.next();
		
		// test remove
		try {
			it.remove();
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test next-ing after completion
		try {
			it.next();
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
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
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		// sanity checks
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertEquals(1, w.collisionData.size());
		WorldCollisionData<Body> data = w.getCollisionData(b1, f1, b2, b2.getFixture(0));
		Assertions.assertNotNull(data);
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		
		// test adding a new fixture
		BodyFixture f2 = b1.addFixture(c2);
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f2));
		
		// test removing a fixture
		b1.removeFixture(f1);
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f2));
		
		// the collision is still there, but public methods should report it missing
		Assertions.assertEquals(1, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, b2.getFixture(0));
		Assertions.assertNull(data);
		
		w.detect();
		
		// now it should be gone (there's new collision B1-F2)
		Assertions.assertEquals(1, w.collisionData.size());
		data = w.getCollisionData(b1, f2, b2, b2.getFixture(0));
		Assertions.assertNotNull(data);
		data = w.getCollisionData(b1, f1, b2, b2.getFixture(0));
		Assertions.assertNull(data);
		
		b1.addFixture(f1);
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertTrue(w.broadphaseDetector.contains(b1, f2));
		
		w.detect();
		
		b1.removeAllFixtures();
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f1));
		Assertions.assertFalse(w.broadphaseDetector.contains(b1, f2));
		
		// the collision is still there, but public methods should report it missing
		Assertions.assertEquals(2, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, f2, b2, b2.getFixture(0));
		Assertions.assertNull(data);
		
		w.detect();
		
		Assertions.assertEquals(0, w.collisionData.size());
		data = w.getCollisionData(b1, f1, b2, b2.getFixture(0));
		Assertions.assertNull(data);
		data = w.getCollisionData(b1, f2, b2, b2.getFixture(0));
		Assertions.assertNull(data);
	}
	
	/**
	 * Test the various listener methods (add, remove, remove all, get).
	 */
	@Test
	public void listeners() {
		TestWorld w = new TestWorld();
		
		BoundsListener<Body, BodyFixture> bl = new BoundsListenerAdapter<Body, BodyFixture>();
		CollisionListener<Body, BodyFixture> cl = new CollisionListenerAdapter<Body, BodyFixture>();
		
		w.addBoundsListener(bl);
		w.addCollisionListener(cl);
		
		Assertions.assertEquals(1, w.boundsListeners.size());
		Assertions.assertEquals(1, w.collisionListeners.size());
		
		List<BoundsListener<Body, BodyFixture>> bls = w.getBoundsListeners();
		List<CollisionListener<Body, BodyFixture>> cls = w.getCollisionListeners();
		
		Assertions.assertEquals(1, bls.size());
		Assertions.assertEquals(1, cls.size());
		
		Assertions.assertEquals(bl, bls.get(0));
		Assertions.assertEquals(cl, cls.get(0));
		
		// confirm duplicates are allowed
		w.addBoundsListener(bl);
		w.addCollisionListener(cl);
		
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		
		Assertions.assertEquals(2, bls.size());
		Assertions.assertEquals(2, cls.size());
		
		w.removeBoundsListener(bl);
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		Assertions.assertEquals(1, bls.size());
		Assertions.assertEquals(2, cls.size());
		
		w.removeCollisionListener(cl);
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		Assertions.assertEquals(1, bls.size());
		Assertions.assertEquals(1, cls.size());		
		
		w.removeAllBoundsListeners();
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		Assertions.assertEquals(0, bls.size());
		Assertions.assertEquals(1, cls.size());
		
		w.removeAllCollisionListeners();
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		Assertions.assertEquals(0, bls.size());
		Assertions.assertEquals(0, cls.size());
		
		w.addBoundsListener(bl);
		w.addBoundsListener(bl);
		w.addCollisionListener(cl);
		w.removeAllListeners();
		bls = w.getBoundsListeners();
		cls = w.getCollisionListeners();
		Assertions.assertEquals(0, bls.size());
		Assertions.assertEquals(0, cls.size());
	}
	
	/**
	 * Tests the get/set of user data;
	 */
	@Test
	public void getSetUserData() {
		TestWorld w = new TestWorld();
		
		Assertions.assertNull(w.userData);
		
		Object obj = new Object();
		w.setUserData(obj);
		
		Assertions.assertNotNull(w.getUserData());
		Assertions.assertEquals(obj, w.getUserData());
		
		w.setUserData(null);
		
		Assertions.assertNull(w.getUserData());
	}

	/**
	 * Tests the detect method.
	 */
	@Test
	public void detectBroadphaseFilterNotAllowed() {
		TestWorld w = new TestWorld();
		w.setBroadphaseCollisionDataFilter(new CollisionBodyBroadphaseCollisionDataFilter<Body, BodyFixture>() {
			@Override
			public boolean isAllowed(Body body1, BodyFixture fixture1, Body body2, BodyFixture fixture2) {
				boolean allowed = super.isAllowed(body1, fixture1, body2, fixture2);
				allowed &= (body1.getMass().getType() != MassType.INFINITE || body2.getMass().getType() != MassType.INFINITE);
				return allowed;
			}
		});
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.INFINITE);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.INFINITE);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// test broadphase filtering
		w.detect();
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			WorldCollisionData<Body> data = it.next();
			Assertions.assertFalse(data.isBroadphaseCollision());
			Assertions.assertFalse(data.isNarrowphaseCollision());
			Assertions.assertFalse(data.isManifoldCollision());
		}
	}
	
	/**
	 * Tests the detect method.
	 */
	@Test
	public void detectNoLongerColliding() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.INFINITE);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.INFINITE);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// test broadphase filtering
		w.detect();
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		Assertions.assertTrue(it.hasNext());
		
		// test no longer overlapping
		b1.translate(10,  10);
		
		w.detect();
		
		it = w.getCollisionDataIterator();
		Assertions.assertFalse(it.hasNext());
	}
	
	/**
	 * Tests the detect iterator remove method.
	 */
	@Test
	public void detectIteratorRemove() {
		TestWorld w = new TestWorld() {
			@Override
			protected void processCollisions(Iterator<WorldCollisionData<Body>> iterator) {
				while (iterator.hasNext()) {
					iterator.next();
					iterator.remove();
				}
			}
		};
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		Assertions.assertThrows(UnsupportedOperationException.class, () -> w.detect());
	}
	
	/**
	 * Tests the detect method wrt. listeners.
	 */
	@Test
	public void detectWithListeners() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createEquilateralTriangle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// test filtering in the broadphase listener
		w.addCollisionListener(new CollisionListenerAdapter<Body, BodyFixture>(){
			@Override
			public boolean collision(BroadphaseCollisionData<Body, BodyFixture> collision) {
				return false;
			}
		});
		
		w.detect();
		
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			WorldCollisionData<Body> data = it.next();
			Assertions.assertFalse(data.isBroadphaseCollision());
			Assertions.assertFalse(data.isNarrowphaseCollision());
			Assertions.assertFalse(data.isManifoldCollision());
		}
		
		// test filtering in the narrowphase listener
		w.removeAllCollisionListeners();
		w.addCollisionListener(new CollisionListenerAdapter<Body, BodyFixture>(){
			@Override
			public boolean collision(NarrowphaseCollisionData<Body, BodyFixture> collision) {
				return false;
			}
		});
		
		w.detect();
		
		it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			WorldCollisionData<Body> data = it.next();
			Assertions.assertTrue(data.isBroadphaseCollision());
			Assertions.assertFalse(data.isNarrowphaseCollision());
			Assertions.assertFalse(data.isManifoldCollision());
		}
		
		// test filtering in the narrowphase listener
		w.removeAllCollisionListeners();
		w.addCollisionListener(new CollisionListenerAdapter<Body, BodyFixture>(){
			@Override
			public boolean collision(ManifoldCollisionData<Body, BodyFixture> collision) {
				return false;
			}
		});
		
		w.detect();
		
		it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			WorldCollisionData<Body> data = it.next();
			Assertions.assertTrue(data.isBroadphaseCollision());
			Assertions.assertTrue(data.isNarrowphaseCollision());
			Assertions.assertFalse(data.isManifoldCollision());
		}
	}
	
	/**
	 * Test the fixture modification handler with fixture removal and detection.
	 */
	@Test
	public void detectWithFixtureModification() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);
		Convex c3 = Geometry.createCircle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.addFixture(c3); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		// should be collisions: b1-f1<=>b2-f1 and b1-f2<=>b2-f1
		int n = 0;
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			it.next();
			n++;
		}
		Assertions.assertEquals(2, n);
		
		// test removal of fixture with the collision info
		b1.removeFixture(1);
		
		// it's not removed until the next "detect"
		Assertions.assertEquals(2, w.collisionData.size());
		
		// but the iterator shouldn't return it
		n = 0;
		it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			it.next();
			n++;
		}
		Assertions.assertEquals(1, n);
		
		// run a detect
		w.detect();
		
		// after detect, the data should be removed
		Assertions.assertEquals(1, w.collisionData.size());
		
		// and the iterator should be the same
		n = 0;
		it = w.getCollisionDataIterator();
		while (it.hasNext()) {
			it.next();
			n++;
		}
		Assertions.assertEquals(1, n);
	}
	
	/**
	 * Tests the detect method wrt. bounds.
	 */
	@Test
	public void detectWithBounds() {
		TestWorld w = new TestWorld();
		BoundsListenerCounter bl = new BoundsListenerCounter();
		
		w.setBounds(new AxisAlignedBounds(10, 10));
		w.addBoundsListener(bl);
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createCircle(0.5);
		Convex c3 = Geometry.createCircle(0.5);
		c3.translate(1, 0);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.addFixture(c3); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		Assertions.assertEquals(0, bl.n);
		
		bl.n = 0;
		b1.translate(20, 20);
		
		w.detect();
		
		Assertions.assertEquals(1, bl.n);
		
		// halfway outside of the bounds
		bl.n = 0;
		b1.translate(-20, -20);
		b2.translate(5.0, 0.0);
		
		w.detect();
		
		Assertions.assertEquals(0, bl.n);
	}

	/**
	 * Tests the detect method wrt. disabled bodies.
	 */
	@Test
	public void detectWithDisabled() {
		TestWorld w = new TestWorld();
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(1.0);
		Convex c2 = Geometry.createCircle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		w.detect();
		
		Iterator<WorldCollisionData<Body>> it = w.getCollisionDataIterator();
		Assertions.assertTrue(it.hasNext());
		WorldCollisionData<Body> data = it.next();
		Assertions.assertTrue(data.isBroadphaseCollision());
		Assertions.assertTrue(data.isNarrowphaseCollision());
		Assertions.assertTrue(data.isManifoldCollision());
		
		b1.setEnabled(false);
		
		w.detect();
		
		it = w.getCollisionDataIterator();
		Assertions.assertTrue(it.hasNext());
		data = it.next();
		Assertions.assertFalse(data.isBroadphaseCollision());
		Assertions.assertFalse(data.isNarrowphaseCollision());
		Assertions.assertFalse(data.isManifoldCollision());
	}
	
	/**
	 * Tests the detect AABB methods.
	 */
	@Test
	public void detectAABB() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test standard detect
		AABB aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		List<DetectResult<Body, BodyFixture>> results = w.detect(aabb, filter);
		Assertions.assertEquals(2, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.detect(aabb, filter);
		Assertions.assertEquals(1, results.size());
		
		// test a sensor fixture
		b2.getFixture(0).setSensor(true);
		results = w.detect(aabb, filter);
		Assertions.assertEquals(0, results.size());
		
		b1.setEnabled(true);
		b2.getFixture(0).setSensor(false);
		
		// test a smaller AABB region
		aabb = new AABB(-2.0, 1.0, -1.0, 2.0);
		results = w.detect(aabb, filter);
		Assertions.assertEquals(1, results.size());
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		results = w.detect(aabb, filter);
		Assertions.assertEquals(0, results.size());
	}
	
	/**
	 * Tests the detect AABB (against a body) methods.
	 */
	@Test
	public void detectAABBAgainstSingleBody() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test standard detect
		AABB aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		List<DetectResult<Body, BodyFixture>> results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(1, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(0, results.size());
		b1.setEnabled(true);
		
		// test a sensor fixture
		b1.getFixture(0).setSensor(true);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(0, results.size());
		b1.getFixture(0).setSensor(false);
		
		// test a smaller AABB region
		aabb = new AABB(-2.0, 1.0, -1.0, 2.0);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(1, results.size());
		
		// test a smaller AABB region 2
		aabb = new AABB(0.0, -2.0, 2.0, 0.0);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// test filter 2
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf);
		
		aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		results = w.detect(aabb, b1, filter);
		Assertions.assertEquals(1, results.size());
	}

	/**
	 * Tests the detect AABB iterator method where we call hasNext many times 
	 * before calling the next method to ensure that the next() method is the
	 * only way to advance the iteration.
	 */
	@Test
	public void detectAABBIterator() {
		TestWorld w = new TestWorld();
		AABB aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		
		// test getting an iterator for an empty world
		Iterator<DetectResult<Body, BodyFixture>> it = w.detectIterator(aabb, null);
		Assertions.assertFalse(it.hasNext());
		
		it = w.detectIterator(aabb, new Body(), null);
		Assertions.assertFalse(it.hasNext());
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		it = w.detectIterator(aabb, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
		
		it = w.detectIterator(aabb, b1, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
	}

	/**
	 * Tests the detect AABB iterator method.
	 */
	@Test
	public void detectAABBIteratorFailures() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		AABB aabb = new AABB(-2.0, -2.0, 2.0, 2.0);
		Iterator<DetectResult<Body, BodyFixture>> it = w.detectIterator(aabb, null);
		
		// test remove method
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body remove method
		it = w.detectIterator(aabb, b1, null);
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test not checking hasNext
		it = w.detectIterator(aabb, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body not checking hasNext
		it = w.detectIterator(aabb, b1, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}
	
	/**
	 * Tests the detect convex methods.
	 */
	@Test
	public void detectConvex() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Convex convex = Geometry.createCircle(0.5);
		Transform tx = new Transform();
		tx.translate(-0.5, 0.0);
		
		// test standard detect
		List<ConvexDetectResult<Body, BodyFixture>> results = w.detect(convex, tx, filter);
		Assertions.assertEquals(2, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.detect(convex, tx, filter);
		Assertions.assertEquals(1, results.size());
		
		// test a sensor fixture
		b2.getFixture(0).setSensor(true);
		results = w.detect(convex, tx, filter);
		Assertions.assertEquals(0, results.size());
		
		b1.setEnabled(true);
		b2.getFixture(0).setSensor(false);
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		results = w.detect(convex, tx, filter);
		Assertions.assertEquals(0, results.size());

		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test a smaller AABB region
		convex = Geometry.createCircle(0.25);
		tx.identity();
		results = w.detect(convex, tx, filter);
		Assertions.assertEquals(1, results.size());
	}
	
	/**
	 * Tests the detect convex (against a body) methods.
	 */
	@Test
	public void detectConvexAgainstSingleBody() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Convex convex = Geometry.createCircle(0.5);
		Transform tx = new Transform();
		tx.translate(-0.5, 0.0);
		
		// test standard detect
		List<ConvexDetectResult<Body, BodyFixture>> results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(1, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(0, results.size());
		b1.setEnabled(true);
		
		// test a sensor fixture
		b1.getFixture(0).setSensor(true);
		results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(0, results.size());
		b1.getFixture(0).setSensor(false);
		
		// test a smaller AABB region
		convex = Geometry.createCircle(0.25);
		results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// test a smaller AABB region 2
		tx.identity();
		results = w.detect(convex, tx, b2, filter);
		Assertions.assertEquals(1, results.size());
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		convex = Geometry.createCircle(0.5);
		results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// test filter 2
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf);
		
		results = w.detect(convex, tx, b1, filter);
		Assertions.assertEquals(1, results.size());
	}

	/**
	 * Tests the detect AABB iterator method where we call hasNext many times 
	 * before calling the next method to ensure that the next() method is the
	 * only way to advance the iteration.
	 */
	@Test
	public void detectContexIterator() {
		TestWorld w = new TestWorld();
		
		Convex convex = Geometry.createCircle(0.5);
		Transform tx = new Transform();
		tx.translate(-0.5, 0.0);
		
		// test getting an iterator for an empty world
		Iterator<ConvexDetectResult<Body, BodyFixture>> it = w.detectIterator(convex, tx, null);
		Assertions.assertFalse(it.hasNext());
		
		it = w.detectIterator(convex, tx, new Body(), null);
		Assertions.assertFalse(it.hasNext());
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		it = w.detectIterator(convex, tx, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
		
		it = w.detectIterator(convex, tx, b1, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
	}

	/**
	 * Tests the detect Convex iterator method.
	 */
	@Test
	public void detectConvexIteratorFailures() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(-1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		Convex convex = Geometry.createCircle(0.5);
		Transform tx = new Transform();
		tx.translate(-0.5, 0.0);
		
		Iterator<ConvexDetectResult<Body, BodyFixture>> it = w.detectIterator(convex, tx, null);
		
		// test remove method
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body remove method
		it = w.detectIterator(convex, tx, b1, null);
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test not checking hasNext
		it = w.detectIterator(convex, tx, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body not checking hasNext
		it = w.detectIterator(convex, tx, b1, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}

	/**
	 * Tests the raycast methods.
	 */
	@Test
	public void raycast() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Ray ray = new Ray(new Vector2(-1, -1),  new Vector2(1, 1));
		
		// test standard detect
		List<RaycastResult<Body, BodyFixture>> results = w.raycast(ray, Double.MAX_VALUE, filter);
		Assertions.assertEquals(2, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.raycast(ray, Double.MAX_VALUE, filter);
		Assertions.assertEquals(1, results.size());
		
		// test a sensor fixture
		b2.getFixture(0).setSensor(true);
		results = w.raycast(ray, Double.MAX_VALUE, filter);
		Assertions.assertEquals(0, results.size());
		
		b1.setEnabled(true);
		b2.getFixture(0).setSensor(false);
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		results = w.raycast(ray, Double.MAX_VALUE, filter);
		Assertions.assertEquals(0, results.size());
		
		// raycast closest (no match due to filter)
		RaycastResult<Body, BodyFixture> result = w.raycastClosest(ray, 0, filter);
		Assertions.assertNull(result);

		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test length bounds
		double length = Math.sqrt(1.5*1.5 + 1.3*1.3);
		results = w.raycast(ray, length, filter);
		Assertions.assertEquals(1, results.size());
		
		// raycast closest
		result = w.raycastClosest(ray, Double.MAX_VALUE, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b2, result.getBody());
		Assertions.assertEquals(b2.getFixture(0), result.getFixture());
		
		// raycast closest w/ length
		result = w.raycastClosest(ray, length, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b2, result.getBody());
		Assertions.assertEquals(b2.getFixture(0), result.getFixture());
		
		// test ray starting in object (it shouldn't detect one of them)
		ray = new Ray(new Vector2(0, 0),  new Vector2(1, 1));
		results = w.raycast(ray, -1, filter);
		Assertions.assertEquals(1, results.size());
		
		// test ray starting in object (it shouldn't detect one of them) w/ closest
		result = w.raycastClosest(ray, Double.MAX_VALUE, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(0), result.getFixture());
		
		// test zero results
		ray = new Ray(new Vector2(0, 0),  new Vector2(-1, -1));
		results = w.raycast(ray, length, filter);
		Assertions.assertEquals(0, results.size());

		// another zero result test
		ray = new Ray(new Vector2(-1, 1),  new Vector2(-2, 2));
		results = w.raycast(ray, -1, filter);
		Assertions.assertEquals(0, results.size());
	}

	/**
	 * Tests the raycast (against a body) methods.
	 */
	@Test
	public void raycastAgainstSingleBody() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);
		Convex c3 = Geometry.createCircle(0.5);

		Body b1 = new Body(); b1.addFixture(c1); BodyFixture f3 = b1.addFixture(c3); f3.getShape().translate(0.75, 0.75); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b1.getFixture(1).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Ray ray = new Ray(new Vector2(-1, -1),  new Vector2(1, 1));
		
		// test standard detect
		List<RaycastResult<Body, BodyFixture>> results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(2, results.size());
		
		// raycast closest
		RaycastResult<Body, BodyFixture> result = w.raycastClosest(ray, -1, b1, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(0), result.getFixture());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(0, results.size());
		b1.setEnabled(true);
		
		// test a sensor fixture
		b1.getFixture(0).setSensor(true);
		results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(1, results.size());
		b1.getFixture(0).setSensor(false);
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// raycast closest (no match due to filter)
		result = w.raycastClosest(ray, 0, b1, filter);
		Assertions.assertNull(result);
		
		// test filter 2
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf);
		
		results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(2, results.size());
		
		// test length bounds
		double length = Math.sqrt(1.5*1.5 + 1.3*1.3);
		results = w.raycast(ray, length, b1, filter);
		Assertions.assertEquals(0, results.size());
		
		// test length bounds (body2)
		results = w.raycast(ray, length, b2, filter);
		Assertions.assertEquals(1, results.size());
		
		// test ray starting in object (it shouldn't detect one of them)
		ray = new Ray(new Vector2(0, 0),  new Vector2(1, 1));
		results = w.raycast(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertEquals(2, results.size());
		
		// raycast closest
		result = w.raycastClosest(ray, Double.MAX_VALUE, b1, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(0), result.getFixture());
		
		// test zero results
		ray = new Ray(new Vector2(0, 0),  new Vector2(-1, -1));
		results = w.raycast(ray, length, b1, filter);
		Assertions.assertEquals(0, results.size());

		// another zero result test (negative - which will mean infinite length)
		ray = new Ray(new Vector2(-1, 1),  new Vector2(-2, 2));
		results = w.raycast(ray, -1, b1, filter);
		Assertions.assertEquals(0, results.size());
	}

	/**
	 * Tests the raycast iterator method where we call hasNext many times 
	 * before calling the next method to ensure that the next() method is the
	 * only way to advance the iteration.
	 */
	@Test
	public void raycastIterator() {
		TestWorld w = new TestWorld();
		
		Ray ray = new Ray(new Vector2(-1, -1),  new Vector2(1, 1));
		
		// test getting an iterator for an empty world
		Iterator<RaycastResult<Body, BodyFixture>> it = w.raycastIterator(ray, Double.MAX_VALUE, null);
		Assertions.assertFalse(it.hasNext());
		
		it = w.raycastIterator(ray, 0, new Body(), null);
		Assertions.assertFalse(it.hasNext());
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		it = w.raycastIterator(ray, Double.MAX_VALUE, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
		
		it = w.raycastIterator(ray, Double.MAX_VALUE, b1, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
	}

	/**
	 * Tests the detect Convex iterator method.
	 */
	@Test
	public void raycastIteratorFailures() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		Ray ray = new Ray(new Vector2(-1, -1),  new Vector2(1, 1));
		
		Iterator<RaycastResult<Body, BodyFixture>> it = w.raycastIterator(ray, 0.0, null);
		
		// test remove method
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body remove method
		it = w.raycastIterator(ray, 0.0, b1, null);
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test not checking hasNext
		it = w.raycastIterator(ray, 0.0, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test body not checking hasNext
		it = w.raycastIterator(ray, 0.0, b1, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}
	
	/**
	 * Test the convex cast methods.
	 */
	@Test
	public void convexCast() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);
		Convex c3 = Geometry.createCircle(0.5);
		c3.translate(0.75, 0.75);

		Body b1 = new Body(); b1.addFixture(c1); b1.addFixture(c3); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		b1.getFixture(1).setFilter(cf);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Convex convex = Geometry.createRectangle(0.5, 0.5);
		Transform tx = new Transform(); 
		tx.translate(-1.0, -1.0);
		Vector2 dp = new Vector2(3, 3);
		double da = Math.toRadians(45);
		
		// test standard detect
		List<ConvexCastResult<Body, BodyFixture>> results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(3, results.size());
		
		// test something disabled
		b1.setEnabled(false);
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(1, results.size());
		
		// test a sensor fixture
		b2.getFixture(0).setSensor(true);
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(0, results.size());
		
		b1.setEnabled(true);
		b2.getFixture(0).setSensor(false);
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(0, results.size());
		
		// cast closest (no match due to filter)
		ConvexCastResult<Body, BodyFixture> result = w.convexCastClosest(convex, tx, dp, da, filter);
		Assertions.assertNull(result);

		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test shorter cast
		dp = new Vector2(0.5, 0.5);
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(1, results.size());
		
		// cast closest
		result = w.convexCastClosest(convex, tx, dp, da, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b2, result.getBody());
		Assertions.assertEquals(b2.getFixture(0), result.getFixture());
		
		// cast closest w/ long length
		dp = new Vector2(5, 5);
		result = w.convexCastClosest(convex, tx, dp, da, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b2, result.getBody());
		Assertions.assertEquals(b2.getFixture(0), result.getFixture());
		
		// test ray starting in object (it shouldn't detect one of them)
		tx.identity();
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(2, results.size());
		
		// test ray starting in object (it shouldn't detect one of them) w/ closest
		result = w.convexCastClosest(convex, tx, dp, da, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(0), result.getFixture());
		
		// test zero results
		dp = new Vector2(-5, 5);
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(0, results.size());

		// another zero result test
		dp = new Vector2(0.25, 0.25);
		results = w.convexCast(convex, tx, dp, da, filter);
		Assertions.assertEquals(0, results.size());
	}
	

	/**
	 * Tests the convex cast (against a body) methods.
	 */
	@Test
	public void convexCastAgainstSingleBody() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);
		Convex c3 = Geometry.createCircle(0.5);
		c3.translate(0.75, 0.75);

		Body b1 = new Body(); b1.addFixture(c1); b1.addFixture(c3); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2);
		b1.getFixture(0).setFilter(cf);
		b2.getFixture(0).setFilter(cf);
		b1.getFixture(1).setFilter(cf);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		Convex convex = Geometry.createRectangle(0.5, 0.5);
		Transform tx = new Transform(); 
		tx.translate(-1.0, -1.0);
		Vector2 dp = new Vector2(3, 3);
		double da = Math.toRadians(45);
		
		// test standard detect
		ConvexCastResult<Body, BodyFixture> result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNotNull(result);
		
		// test something disabled
		b1.setEnabled(false);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNull(result);
		
		// test a sensor fixture
		b1.setEnabled(true);
		b1.getFixture(0).setSensor(true);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNotNull(result);
		
		b1.getFixture(0).setSensor(false);
		
		// test filter
		CategoryFilter cf2 = new CategoryFilter(m3, m3);
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				cf2);
		
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNull(result);
		
		filter = new DetectFilter<Body, BodyFixture>(
				true,
				true,
				null);
		
		// test shorter cast
		dp = new Vector2(0.5, 0.5);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNull(result);
		
		// cast closest w/ long length
		dp = new Vector2(5, 5);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(0), result.getFixture());
		
		// test ray starting in object (it shouldn't detect one of them)
		tx.identity();
		tx.translate(0.75, 0.75);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(b1, result.getBody());
		Assertions.assertEquals(b1.getFixture(1), result.getFixture());
		
		// test zero results
		dp = new Vector2(-5, 5);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNull(result);

		// another zero result test
		dp = new Vector2(0.25, 0.25);
		result = w.convexCastClosest(convex, tx, dp, da, b1, filter);
		Assertions.assertNull(result);
	}

	/**
	 * Tests the convex cast iterator method where we call hasNext many times 
	 * before calling the next method to ensure that the next() method is the
	 * only way to advance the iteration.
	 */
	@Test
	public void convexCastIterator() {
		TestWorld w = new TestWorld();
		
		Convex convex = Geometry.createRectangle(0.5, 0.5);
		Transform tx = new Transform(); 
		tx.translate(-1.0, -1.0);
		Vector2 dp = new Vector2(3, 3);
		double da = Math.toRadians(45);
		
		// test getting an iterator for an empty world
		Iterator<ConvexCastResult<Body, BodyFixture>> it = w.convexCastIterator(convex, tx, dp, da, null);
		Assertions.assertFalse(it.hasNext());
		
		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		it = w.convexCastIterator(convex, tx, dp, da, null);
		for (int i = 0; i < 20; i++) {
			it.hasNext();
		}
		
		it.next();
	}

	/**
	 * Tests the convex cast iterator method.
	 */
	@Test
	public void convexCastIteratorFailures() {
		TestWorld w = new TestWorld();

		// setup the bodies
		Convex c1 = Geometry.createCircle(0.5);
		Convex c2 = Geometry.createRectangle(1.0, 0.5);

		Body b1 = new Body(); b1.addFixture(c1); b1.setMass(MassType.NORMAL);
		Body b2 = new Body(); b2.addFixture(c2); b2.setMass(MassType.NORMAL);
		
		b1.translate(1.0, 1.0);
		
		// add them to the world
		w.addBody(b1);
		w.addBody(b2);
		
		// since the list based methods are built on top of the iterator methods
		// we only need to test the failure cases for the iterator methods
		
		Convex convex = Geometry.createRectangle(0.5, 0.5);
		Transform tx = new Transform(); 
		tx.translate(-1.0, -1.0);
		Vector2 dp = new Vector2(3, 3);
		double da = Math.toRadians(45);
		
		Iterator<ConvexCastResult<Body, BodyFixture>> it = w.convexCastIterator(convex, tx, dp, da, null);
		
		// test remove method
		try {
			while (it.hasNext()) {
				it.next();
				it.remove();
			}
			Assertions.fail();
		} catch (UnsupportedOperationException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
		
		// test not checking hasNext
		it = w.convexCastIterator(convex, tx, dp, da, null);
		try {
			for (int i = 0; i < 10; i++) {
				it.next();
			}
			Assertions.fail();
		} catch (NoSuchElementException ex) {
		} catch (Exception ex) {
			Assertions.fail();
		}
	}
}
