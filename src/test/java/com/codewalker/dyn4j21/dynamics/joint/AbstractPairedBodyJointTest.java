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
package com.codewalker.dyn4j21.dynamics.joint;

import java.util.Iterator;
import java.util.List;

import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.geometry.Mass;
import com.codewalker.dyn4j21.geometry.MassType;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the abstract paired-body joint's methods.
 * @author William Bittle
 * @version 5.0.0
 * @since 5.0.0
 */
public class AbstractPairedBodyJointTest {
	/** The first body used for testing */
	protected Body b1;

	/** The second body used for testing */
	protected Body b2;
	
	/** The abstract joint */
	protected AbstractPairedBodyJoint<Body> aj;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.b1 = new Body();
		this.b2 = new Body();
		this.aj = new TestAbstractPairedBodyJoint(this.b1, this.b2);
	}
	
	/**
	 * Tests the state of the joint at create time.
	 */
	@Test
	public void create() {
		Assertions.assertEquals(2, aj.getBodyCount());
		Assertions.assertNull(aj.owner);
		Assertions.assertNull(aj.getOwner());
		Assertions.assertNull(aj.userData);
		Assertions.assertNull(aj.getUserData());
		Assertions.assertFalse(aj.collisionAllowed);
		Assertions.assertFalse(aj.isCollisionAllowed());
		Assertions.assertEquals(b1, aj.getBody(0));
		Assertions.assertEquals(b2, aj.getBody(1));
		Assertions.assertEquals(b1, aj.getBody1());
		Assertions.assertEquals(b2, aj.getBody2());
		Assertions.assertNotNull(aj.getBodies());
		Assertions.assertNotNull(aj.getBodyIterator());
		Assertions.assertNotNull(aj.toString());
	}
	
	/**
	 * Tests receiving an NPE when passing a null first argument.
	 */
	@Test
	public void createNullBody1() {
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractPairedBodyJoint(null, this.b2));
	}
	
	/**
	 * Tests receiving an NPE when passing a null second argument.
	 */
	@Test
	public void createNullBody2() {
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractPairedBodyJoint(this.b1, null));
	}
	
	/**
	 * Tests receiving an NPE when passing a null second argument.
	 */
	@Test
	public void createNullBoth() {
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractPairedBodyJoint(null, null));
	}
	
	/**
	 * Tests receiving an exception when body1 and body2 are the same instance.
	 */
	@Test
	public void createSame() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new TestAbstractPairedBodyJoint(this.b1, this.b1));
	}
	
	/**
	 * Tests the getBodies method.
	 */
	@Test
	public void getBodies() {
		List<Body> bodies = aj.getBodies();
		
		Assertions.assertNotNull(bodies);
		Assertions.assertEquals(2, bodies.size());
		Assertions.assertEquals(b1, aj.getBody(0));
		Assertions.assertEquals(b2, aj.getBody(1));
		Assertions.assertEquals(b1, aj.getBody1());
		Assertions.assertEquals(b2, aj.getBody2());
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndAdd() {
		AbstractPairedBodyJoint<Body> aj = new TestAbstractPairedBodyJoint(this.b1, this.b2);
		Assertions.assertThrows(UnsupportedOperationException.class, () -> aj.getBodies().add(new Body()));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndRemove() {
		AbstractPairedBodyJoint<Body> aj = new TestAbstractPairedBodyJoint(this.b1, this.b2);
		Assertions.assertThrows(UnsupportedOperationException.class, () -> aj.getBodies().remove(0));
	}
	
	/**
	 * Tests successfully getting the bodies by index.
	 */
	@Test
	public void getBodyAtValidIndex() {
		Assertions.assertEquals(b1, aj.getBody(0));
	}
	
	/**
	 * Tests getting bodies at a negative index.
	 */
	@Test
	public void getBodyAtNegativeIndex() {
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> aj.getBody(-1));
	}
	
	/**
	 * Tests getting bodies at an index over the size.
	 */
	@Test
	public void getBodyAtTooHighIndex() {
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> aj.getBody(2));
	}
	
	/**
	 * Tests getting the body count.
	 */
	@Test
	public void getBodyCount() {
		Assertions.assertEquals(2, aj.getBodyCount());
	}
	
	/**
	 * Tests getting the body iterator and iterating through the bodies.
	 */
	@Test
	public void getBodyIterator() {
		Iterator<Body> it = aj.getBodyIterator();
		Assertions.assertNotNull(it);
		
		Body b1 = null;
		Body b2 = null;
		
		
		int n = 0;
		while (it.hasNext()) {
			if (n == 0) b1 = it.next();
			if (n == 1) b2 = it.next();
			n++;
		}
		
		Assertions.assertEquals(2, n);
		Assertions.assertEquals(this.b1, b1);
		Assertions.assertEquals(this.b2, b2);
	}
	
	/**
	 * Tests prevention of removal by the iterator.
	 */
	@Test
	public void getBodyIteratorRemove() {
		Iterator<Body> it = aj.getBodyIterator();
		it.next();
		Assertions.assertThrows(UnsupportedOperationException.class, it::remove);
	}
	
	/**
	 * Tests the isMember method.
	 */
	@Test
	public void isMember() {
		Assertions.assertTrue(aj.isMember(b1));
		Assertions.assertTrue(aj.isMember(b2));
		Assertions.assertFalse(aj.isMember(null));
		Assertions.assertFalse(aj.isMember(new Body()));
	}
	
	/**
	 * Tests the isEnabled method.
	 */
	@Test
	public void isEnabled() {
		Assertions.assertTrue(aj.isEnabled());
		
		b1.setEnabled(false);
		
		Assertions.assertFalse(aj.isEnabled());
		
		b2.setEnabled(false);
		
		Assertions.assertFalse(aj.isEnabled());
		
		b1.setEnabled(true);
		b2.setEnabled(true);
		
		Assertions.assertTrue(aj.isEnabled());
	}
	
	/**
	 * Tests the get other body method.
	 */
	@Test
	public void getOtherBody() {
		Assertions.assertEquals(b2, aj.getOtherBody(b1));
		Assertions.assertEquals(b1, aj.getOtherBody(b2));
		Assertions.assertEquals(null, aj.getOtherBody(null));
		Assertions.assertEquals(null, aj.getOtherBody(new Body()));
	}

	/**
	 * Tests the getReducedInertia method.
	 */
	@Test
	public void getReducedInertia() {
		b1.setMass(new Mass(new Vector2(), 1.0, 2.0));
		b2.setMass(new Mass(new Vector2(), 1.0, 2.0));
		
		double ri = aj.getReducedInertia();
		Assertions.assertEquals(1.0, ri);
		
		b1.setMassType(MassType.INFINITE);
		ri = aj.getReducedInertia();
		Assertions.assertEquals(2.0, ri);
		
		b1.setMassType(MassType.NORMAL);
		b2.setMassType(MassType.INFINITE);
		ri = aj.getReducedInertia();
		Assertions.assertEquals(2.0, ri);
		
		b1.setMassType(MassType.INFINITE);
		b2.setMassType(MassType.INFINITE);
		ri = aj.getReducedInertia();
		Assertions.assertEquals(0.0, ri);
	}
	
	/**
	 * Tests the getReducedMass method.
	 */
	@Test
	public void getReducedMass() {
		b1.setMass(new Mass(new Vector2(), 1.0, 2.0));
		b2.setMass(new Mass(new Vector2(), 1.0, 2.0));
		
		double ri = aj.getReducedMass();
		Assertions.assertEquals(0.5, ri);
		
		b1.setMassType(MassType.INFINITE);
		ri = aj.getReducedMass();
		Assertions.assertEquals(1.0, ri);
		
		b1.setMassType(MassType.NORMAL);
		b2.setMassType(MassType.INFINITE);
		ri = aj.getReducedMass();
		Assertions.assertEquals(1.0, ri);
		
		b1.setMassType(MassType.INFINITE);
		b2.setMassType(MassType.INFINITE);
		ri = aj.getReducedMass();
		Assertions.assertEquals(0.0, ri);
	}
}
