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
package com.codewalker.dyn4j21.dynamics.contact;

import com.codewalker.dyn4j21.collision.BasicCollisionItem;
import com.codewalker.dyn4j21.collision.BasicCollisionPair;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.CollisionPair;
import com.codewalker.dyn4j21.collision.manifold.IndexedManifoldPointId;
import com.codewalker.dyn4j21.collision.manifold.Manifold;
import com.codewalker.dyn4j21.collision.manifold.ManifoldPoint;
import com.codewalker.dyn4j21.collision.manifold.ManifoldPointId;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.dynamics.Settings;
import com.codewalker.dyn4j21.geometry.Geometry;
import com.codewalker.dyn4j21.geometry.Vector2;
import com.codewalker.dyn4j21.world.ValueMixer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the methods of the {@link ContactConstraint} class.
 * @author William Bittle
 * @version 5.0.1
 * @since 4.0.0
 */
public class ContactConstraintTest {
	private Body b1;
	private Body b2;
	private BodyFixture f1;
	private BodyFixture f2;
	private CollisionPair<CollisionItem<Body, BodyFixture>> cp;
	private CountingContactUpdateHandler cuh;
	
	private class CountingContactUpdateHandler implements ContactUpdateHandler {
		private final ValueMixer cm = ValueMixer.DEFAULT_MIXER;
		private int persist;
		private int end;
		private int begin;
		
		@Override
		public double getRestitution(BodyFixture fixture1, BodyFixture fixture2) { return cm.mixRestitution(fixture1.getRestitution(), fixture2.getRestitution()); }
		@Override
		public double getFriction(BodyFixture fixture1, BodyFixture fixture2) { return cm.mixFriction(fixture1.getFriction(), fixture2.getFriction()); }
		@Override
		public double getRestitutionVelocity(BodyFixture fixture1, BodyFixture fixture2) { return cm.mixRestitutionVelocity(fixture1.getRestitutionVelocity(), fixture2.getRestitutionVelocity()); }
		@Override
		public void begin(Contact contact) { this.begin++; }
		@Override
		public void persist(Contact oldContact, Contact newContact) { this.persist++; }
		@Override
		public void end(Contact contact) { this.end++; }
		public void clear() { this.begin = 0; this.persist = 0; this.end = 0; }
	};
	
	/**
	 * Sets up the test data.
	 */
	@BeforeEach
	public void setup() {
		this.b1 = new Body();
		this.b2 = new Body();
		this.f1 = b1.addFixture(Geometry.createCircle(0.5));
		this.f2 = b2.addFixture(Geometry.createCircle(0.5));
		this.cp = new BasicCollisionPair<CollisionItem<Body, BodyFixture>>(
				new BasicCollisionItem<Body, BodyFixture>(this.b1, this.f1), 
				new BasicCollisionItem<Body, BodyFixture>(this.b2, this.f2));

		this.cuh = new CountingContactUpdateHandler();
	}
	
	/**
	 * Tests the creation.
	 */
	@Test
	public void create() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		
		// test initialization state
		Assertions.assertNotNull(cc.contacts);
		Assertions.assertNotNull(cc.getContacts());
		Assertions.assertEquals(0, cc.contacts.size());
		Assertions.assertEquals(0, cc.getContacts().size());
		Assertions.assertNotNull(cc.contactsUnmodifiable);
		Assertions.assertEquals(0, cc.contactsUnmodifiable.size());
		Assertions.assertTrue(cc.enabled);
		Assertions.assertTrue(cc.isEnabled());
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.friction);
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.getFriction());
		Assertions.assertNull(cc.invK);
		Assertions.assertNull(cc.K);
		Assertions.assertNotNull(cc.normal);
		Assertions.assertNotNull(cc.getNormal());
		Assertions.assertEquals(0.0, cc.normal.x);
		Assertions.assertEquals(0.0, cc.normal.y);
		Assertions.assertNotNull(cc.pair);
		Assertions.assertNotNull(cc.getCollisionPair());
		Assertions.assertEquals(this.cp, cc.pair);
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.b1, cc.getBody1());
		Assertions.assertEquals(this.b2, cc.getBody2());
		Assertions.assertEquals(this.f1, cc.getFixture1());
		Assertions.assertEquals(this.f2, cc.getFixture2());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.restitution);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.getRestitution());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.restitutionVelocity);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.getRestitutionVelocity());
		Assertions.assertFalse(cc.sensor);
		Assertions.assertFalse(cc.isSensor());
		Assertions.assertNotNull(cc.tangent);
		Assertions.assertNotNull(cc.getTangent());
		Assertions.assertEquals(0.0, cc.tangent.x);
		Assertions.assertEquals(0.0, cc.tangent.y);
		Assertions.assertEquals(0.0, cc.tangentSpeed);
		Assertions.assertEquals(0.0, cc.getTangentSpeed());
	
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getBody(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getBody(this.b2));
		Assertions.assertEquals(null, cc.getBody(new Body()));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getFixture(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getFixture(this.b2));
		Assertions.assertEquals(null, cc.getFixture(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getOtherBody(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getOtherBody(this.b2));
		Assertions.assertEquals(null, cc.getOtherBody(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getOtherFixture(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getOtherFixture(this.b2));
		Assertions.assertEquals(null, cc.getOtherFixture(new Body()));
	}

	/**
	 * Tests the toString method.
	 */
	@Test
	public void update() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		Settings s = new Settings();
		
		Manifold m = new Manifold();
		m.setNormal(new Vector2(1.0, 1.0));
		ManifoldPoint mp0 = new ManifoldPoint(ManifoldPointId.DISTANCE);
		mp0.setDepth(1.0);
		mp0.setPoint(new Vector2(2.0, 2.0));
		m.getPoints().add(mp0);
		
		// test begin
		
		ManifoldPoint mp1 = new ManifoldPoint(new IndexedManifoldPointId(0, 0, 0));
		mp1.setDepth(2.0);
		mp1.setPoint(new Vector2(2.0, 3.0));
		m.getPoints().add(mp1);
		
		cc.update(m, s, this.cuh);
		
		// test initialization state
		Assertions.assertNotNull(cc.contacts);
		Assertions.assertNotNull(cc.getContacts());
		Assertions.assertEquals(2, cc.contacts.size());
		Assertions.assertEquals(2, cc.getContacts().size());
		Assertions.assertNotNull(cc.contactsUnmodifiable);
		Assertions.assertEquals(2, cc.contactsUnmodifiable.size());
		Assertions.assertTrue(cc.enabled);
		Assertions.assertTrue(cc.isEnabled());
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.friction);
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.getFriction());
		Assertions.assertNull(cc.invK);
		Assertions.assertNull(cc.K);
		Assertions.assertNotNull(cc.normal);
		Assertions.assertNotNull(cc.getNormal());
		Assertions.assertEquals(m.getNormal().x, cc.normal.x);
		Assertions.assertEquals(m.getNormal().y, cc.normal.y);
		Assertions.assertNotNull(cc.pair);
		Assertions.assertNotNull(cc.getCollisionPair());
		Assertions.assertEquals(this.cp, cc.pair);
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.b1, cc.getBody1());
		Assertions.assertEquals(this.b2, cc.getBody2());
		Assertions.assertEquals(this.f1, cc.getFixture1());
		Assertions.assertEquals(this.f2, cc.getFixture2());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.restitution);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.getRestitution());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.restitutionVelocity);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.getRestitutionVelocity());
		Assertions.assertFalse(cc.sensor);
		Assertions.assertFalse(cc.isSensor());
		Assertions.assertNotNull(cc.tangent);
		Assertions.assertNotNull(cc.getTangent());
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().x, cc.tangent.x);
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().y, cc.tangent.y);
		Assertions.assertEquals(0.0, cc.tangentSpeed);
		Assertions.assertEquals(0.0, cc.getTangentSpeed());
		
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getBody(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getBody(this.b2));
		Assertions.assertEquals(null, cc.getBody(new Body()));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getFixture(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getFixture(this.b2));
		Assertions.assertEquals(null, cc.getFixture(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getOtherBody(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getOtherBody(this.b2));
		Assertions.assertEquals(null, cc.getOtherBody(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getOtherFixture(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getOtherFixture(this.b2));
		Assertions.assertEquals(null, cc.getOtherFixture(new Body()));
		
		Assertions.assertEquals(2, this.cuh.begin);
		
		// test persist
		
		// don't do this :), but for the test this works
		m.getPoints().get(0).getPoint().x = 2.0001;
		m.getPoints().get(1).getPoint().x = 2.0001;
		
		ManifoldPoint mp2 = new ManifoldPoint(new IndexedManifoldPointId(0, 0, 1));
		mp2.setDepth(2.0);
		mp2.setPoint(new Vector2(2.0, 3.0));
		m.getPoints().add(0, mp2);
		
		this.f1.setSensor(true);
		
		this.cuh.clear();
		cc.update(m, s, this.cuh);
		
		// test initialization state
		Assertions.assertNotNull(cc.contacts);
		Assertions.assertNotNull(cc.getContacts());
		Assertions.assertEquals(3, cc.contacts.size());
		Assertions.assertEquals(3, cc.getContacts().size());
		Assertions.assertNotNull(cc.contactsUnmodifiable);
		Assertions.assertEquals(3, cc.contactsUnmodifiable.size());
		Assertions.assertTrue(cc.enabled);
		Assertions.assertTrue(cc.isEnabled());
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.friction);
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.getFriction());
		Assertions.assertNull(cc.invK);
		Assertions.assertNull(cc.K);
		Assertions.assertNotNull(cc.normal);
		Assertions.assertNotNull(cc.getNormal());
		Assertions.assertEquals(m.getNormal().x, cc.normal.x);
		Assertions.assertEquals(m.getNormal().y, cc.normal.y);
		Assertions.assertNotNull(cc.pair);
		Assertions.assertNotNull(cc.getCollisionPair());
		Assertions.assertEquals(this.cp, cc.pair);
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.b1, cc.getBody1());
		Assertions.assertEquals(this.b2, cc.getBody2());
		Assertions.assertEquals(this.f1, cc.getFixture1());
		Assertions.assertEquals(this.f2, cc.getFixture2());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.restitution);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.getRestitution());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.restitutionVelocity);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.getRestitutionVelocity());
		Assertions.assertTrue(cc.sensor);
		Assertions.assertTrue(cc.isSensor());
		Assertions.assertNotNull(cc.tangent);
		Assertions.assertNotNull(cc.getTangent());
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().x, cc.tangent.x);
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().y, cc.tangent.y);
		Assertions.assertEquals(0.0, cc.tangentSpeed);
		Assertions.assertEquals(0.0, cc.getTangentSpeed());
		
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getBody(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getBody(this.b2));
		Assertions.assertEquals(null, cc.getBody(new Body()));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getFixture(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getFixture(this.b2));
		Assertions.assertEquals(null, cc.getFixture(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getOtherBody(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getOtherBody(this.b2));
		Assertions.assertEquals(null, cc.getOtherBody(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getOtherFixture(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getOtherFixture(this.b2));
		Assertions.assertEquals(null, cc.getOtherFixture(new Body()));
		
		Assertions.assertEquals(1, this.cuh.begin);
		Assertions.assertEquals(2, this.cuh.persist);
		
		// test end
		
		m.getPoints().remove(0);
		this.f1.setSensor(false);
		this.cuh.clear();
		cc.update(m, s, this.cuh);
		
		// test initialization state
		Assertions.assertNotNull(cc.contacts);
		Assertions.assertNotNull(cc.getContacts());
		Assertions.assertEquals(2, cc.contacts.size());
		Assertions.assertEquals(2, cc.getContacts().size());
		Assertions.assertNotNull(cc.contactsUnmodifiable);
		Assertions.assertEquals(2, cc.contactsUnmodifiable.size());
		Assertions.assertTrue(cc.enabled);
		Assertions.assertTrue(cc.isEnabled());
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.friction);
		Assertions.assertEquals(BodyFixture.DEFAULT_FRICTION, cc.getFriction());
		Assertions.assertNull(cc.invK);
		Assertions.assertNull(cc.K);
		Assertions.assertNotNull(cc.normal);
		Assertions.assertNotNull(cc.getNormal());
		Assertions.assertEquals(m.getNormal().x, cc.normal.x);
		Assertions.assertEquals(m.getNormal().y, cc.normal.y);
		Assertions.assertNotNull(cc.pair);
		Assertions.assertNotNull(cc.getCollisionPair());
		Assertions.assertEquals(this.cp, cc.pair);
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.b1, cc.getBody1());
		Assertions.assertEquals(this.b2, cc.getBody2());
		Assertions.assertEquals(this.f1, cc.getFixture1());
		Assertions.assertEquals(this.f2, cc.getFixture2());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.restitution);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION, cc.getRestitution());
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.restitutionVelocity);
		Assertions.assertEquals(BodyFixture.DEFAULT_RESTITUTION_VELOCITY, cc.getRestitutionVelocity());
		Assertions.assertFalse(cc.sensor);
		Assertions.assertFalse(cc.isSensor());
		Assertions.assertNotNull(cc.tangent);
		Assertions.assertNotNull(cc.getTangent());
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().x, cc.tangent.x);
		Assertions.assertEquals(m.getNormal().getLeftHandOrthogonalVector().y, cc.tangent.y);
		Assertions.assertEquals(0.0, cc.tangentSpeed);
		Assertions.assertEquals(0.0, cc.getTangentSpeed());
		
		Assertions.assertEquals(this.cp, cc.getCollisionPair());
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getBody(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getBody(this.b2));
		Assertions.assertEquals(null, cc.getBody(new Body()));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getFixture(this.b1));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getFixture(this.b2));
		Assertions.assertEquals(null, cc.getFixture(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getBody(), cc.getOtherBody(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getBody(), cc.getOtherBody(this.b2));
		Assertions.assertEquals(null, cc.getOtherBody(new Body()));
		Assertions.assertEquals(this.cp.getSecond().getFixture(), cc.getOtherFixture(this.b1));
		Assertions.assertEquals(this.cp.getFirst().getFixture(), cc.getOtherFixture(this.b2));
		Assertions.assertEquals(null, cc.getOtherFixture(new Body()));
		
		Assertions.assertEquals(0, this.cuh.begin);
		Assertions.assertEquals(2, this.cuh.persist);
		Assertions.assertEquals(1, this.cuh.end);
	}
	
	/**
	 * Tests the get/set sensor methods.
	 */
	@Test
	public void getSetEnabled() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		
		cc.setEnabled(true);
		Assertions.assertTrue(cc.isEnabled());
		
		cc.setEnabled(false);
		Assertions.assertFalse(cc.isEnabled());
		
		cc.setEnabled(true);
		Assertions.assertTrue(cc.isEnabled());
	}
	
	/**
	 * Tests the get/set tanget speed methods.
	 */
	@Test
	public void getSetTangentSpeed() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		
		cc.setTangentSpeed(0.5);
		Assertions.assertEquals(0.5, cc.getTangentSpeed());
		
		cc.setTangentSpeed(0.0);
		Assertions.assertEquals(0.0, cc.getTangentSpeed());
		
		cc.setTangentSpeed(50.0);
		Assertions.assertEquals(50.0, cc.getTangentSpeed());
		
		cc.setTangentSpeed(-0.5);
		Assertions.assertEquals(-0.5, cc.getTangentSpeed());
	}
	
	/**
	 * Tests the toString method.
	 */
	@Test
	public void tostring() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		Settings s = new Settings();
		
		Manifold m = new Manifold();
		m.setNormal(new Vector2(1.0, 1.0));
		ManifoldPoint mp0 = new ManifoldPoint(ManifoldPointId.DISTANCE);
		mp0.setDepth(1.0);
		mp0.setPoint(new Vector2(2.0, 2.0));
		m.getPoints().add(mp0);
		
		Assertions.assertNotNull(cc.toString());
		
		ManifoldPoint mp1 = new ManifoldPoint(ManifoldPointId.DISTANCE);
		mp1.setDepth(2.0);
		mp1.setPoint(new Vector2(3.0, 2.0));
		m.getPoints().add(mp1);
		cc.update(m, s, this.cuh);
		
		Assertions.assertNotNull(cc.toString());
	}

	/**
	 * Tests the shift method.
	 */
	@Test
	public void shift() {
		ContactConstraint<Body> cc = new ContactConstraint<Body>(this.cp);
		Settings s = new Settings();
		
		Manifold m = new Manifold();
		m.setNormal(new Vector2(1.0, 1.0));
		
		ManifoldPoint mp0 = new ManifoldPoint(ManifoldPointId.DISTANCE);
		mp0.setDepth(1.0);
		mp0.setPoint(new Vector2(2.0, 2.0));
		m.getPoints().add(mp0);

		ManifoldPoint mp1 = new ManifoldPoint(ManifoldPointId.DISTANCE);
		mp1.setDepth(2.0);
		mp1.setPoint(new Vector2(3.0, 2.0));
		m.getPoints().add(mp1);
		cc.update(m, s, this.cuh);
		
		Assertions.assertEquals(1.0, cc.getNormal().x);
		Assertions.assertEquals(1.0, cc.getNormal().y);
		Assertions.assertEquals(1.0, cc.getTangent().x);
		Assertions.assertEquals(-1.0, cc.getTangent().y);
		Assertions.assertEquals(1.0, cc.contacts.get(0).getDepth());
		Assertions.assertEquals(2.0, cc.getContacts().get(0).getPoint().x);
		Assertions.assertEquals(2.0, cc.getContacts().get(0).getPoint().y);
		Assertions.assertEquals(2.0, cc.contacts.get(1).getDepth());
		Assertions.assertEquals(3.0, cc.getContacts().get(1).getPoint().x);
		Assertions.assertEquals(2.0, cc.getContacts().get(1).getPoint().y);
		
		cc.shift(new Vector2(2.0, -1.0));
		
		Assertions.assertEquals(1.0, cc.getNormal().x);
		Assertions.assertEquals(1.0, cc.getNormal().y);
		Assertions.assertEquals(1.0, cc.getTangent().x);
		Assertions.assertEquals(-1.0, cc.getTangent().y);
		Assertions.assertEquals(1.0, cc.contacts.get(0).getDepth());
		Assertions.assertEquals(4.0, cc.getContacts().get(0).getPoint().x);
		Assertions.assertEquals(1.0, cc.getContacts().get(0).getPoint().y);
		Assertions.assertEquals(2.0, cc.contacts.get(1).getDepth());
		Assertions.assertEquals(5.0, cc.getContacts().get(1).getPoint().x);
		Assertions.assertEquals(1.0, cc.getContacts().get(1).getPoint().y);
	}
}
