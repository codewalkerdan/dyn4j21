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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import com.codewalker.dyn4j21.dynamics.Body;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the abstract joint's methods.
 * @author William Bittle
 * @version 5.0.0
 * @since 5.0.0
 */
public class AbstractJointTest {
	/** The first body used for testing */
	protected Body b1;
	
	/** The second body used for testing */
	protected Body b2;
	
	/** The abstract joint */
	protected AbstractJoint<Body> aj;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.b1 = new Body();
		this.b2 = new Body();
		this.aj = new TestAbstractJoint(Arrays.asList(b1, b2));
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
		Assertions.assertNotNull(aj.getBodies());
		Assertions.assertNotNull(aj.getBodyIterator());
		Assertions.assertNotNull(aj.toString());
	}
	
	/**
	 * Tests receiving an NPE when passing a null list.
	 */
	@Test
	public void createNullList() {
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractJoint(null));
	}
	
	/**
	 * Tests receiving an NPE when passing a null list.
	 */
	@Test
	public void createListWithNullElement() {
		ArrayList<Body> list = new ArrayList<>();
		list.add(new Body());
		list.add(null);
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractJoint(list));
	}
	
	/**
	 * Tests receiving an NPE when passing a null list.
	 */
	@Test
	public void createEmptyList() {
		ArrayList<Body> list = new ArrayList<>();
		Assertions.assertThrows(IllegalArgumentException.class, () -> new TestAbstractJoint(list));
	}
	
	/**
	 * Tests the getBodies method.
	 */
	@Test
	public void getBodies() {
		List<Body> bodies = aj.getBodies();
		
		Assertions.assertNotNull(bodies);
		Assertions.assertEquals(2, bodies.size());
		Assertions.assertEquals(b1, bodies.get(0));
		Assertions.assertEquals(b2, bodies.get(1));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndAdd() {
		AbstractJoint<Body> aj = new TestAbstractJoint(Arrays.asList(b1, b2));
		Assertions.assertThrows(UnsupportedOperationException.class, () -> aj.getBodies().add(new Body()));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndRemove() {
		AbstractJoint<Body> aj = new TestAbstractJoint(Arrays.asList(b1, b2));
		Assertions.assertThrows(UnsupportedOperationException.class, () -> aj.getBodies().remove(0));
	}
	
	/**
	 * Tests successfully getting the bodies by index.
	 */
	@Test
	public void getBodyAtValidIndex() {
		Assertions.assertEquals(b1, aj.getBody(0));
		Assertions.assertEquals(b2, aj.getBody(1));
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
	 * Tests the get/set collision allowed methods.
	 */
	@Test
	public void getSetCollisionAllowed() {
		aj.setCollisionAllowed(false);
		Assertions.assertEquals(false, aj.isCollisionAllowed());
		
		aj.setCollisionAllowed(true);
		Assertions.assertEquals(true, aj.isCollisionAllowed());
		
		aj.setCollisionAllowed(false);
		Assertions.assertEquals(false, aj.isCollisionAllowed());
	}
	
	/**
	 * Tests the get/set user data methods.
	 */
	@Test
	public void getSetUserData() {
		aj.setUserData(null);
		Assertions.assertEquals(null, aj.getUserData());
		
		Object o = new Object();
		aj.setUserData(o);
		Assertions.assertEquals(o, aj.getUserData());
		
		aj.setUserData(null);
		Assertions.assertEquals(null, aj.getUserData());
	}

	/**
	 * Tests the get/set owner methods.
	 */
	@Test
	public void getSetOwner() {
		aj.setOwner(null);
		Assertions.assertEquals(null, aj.getOwner());
		
		Object o = new Object();
		aj.setOwner(o);
		Assertions.assertEquals(o, aj.getOwner());
		
		aj.setOwner(null);
		Assertions.assertEquals(null, aj.getOwner());
	}
	
	/**
	 * Tests the getConstraintImpulseMixing method.
	 */
	@Test
	public void getConstraintImpulseMixing() {
		double v = TestAbstractJoint.getConstraintImpulseMixing(2, 3, 4);
		Assertions.assertEquals(1.0 / 20.0, v);
	}
	
	/**
	 * Tests the getErrorReductionParameter method.
	 */
	@Test
	public void getErrorReductionParameter() {
		double v = TestAbstractJoint.getErrorReductionParameter(2, 3, 4);
		Assertions.assertEquals(0.3, v);
	}
	
	/**
	 * Tests the getFrequency method.
	 */
	@Test
	public void getFrequency() {
		double v = TestAbstractJoint.getFrequency(4);
		Assertions.assertEquals(2.0 / Math.PI, v);
	}
	
	/**
	 * Tests the getSpringStiffness method.
	 */
	@Test
	public void getSpringStiffness() {
		double v = TestAbstractJoint.getSpringStiffness(2, 3);
		Assertions.assertEquals(18.0, v);
	}
	
	/**
	 * Tests the getNaturalFrequency methods.
	 */
	@Test
	public void getNaturalFrequency() {
		double v = TestAbstractJoint.getNaturalFrequency(3);
		Assertions.assertEquals(6.0 * Math.PI, v);
		
		v = TestAbstractJoint.getNaturalFrequency(8, 2);
		Assertions.assertEquals(2.0, v);
	}
	
	/**
	 * Tests the getSpringDampingCoefficient method.
	 */
	@Test
	public void getSpringDampingCoefficient() {
		double v = TestAbstractJoint.getSpringDampingCoefficient(2, 3, 4);
		Assertions.assertEquals(48.0, v);
	}
}
