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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the abstract single-body joint's methods.
 * @author William Bittle
 * @version 5.0.0
 * @since 5.0.0
 */
public class AbstractSingleBodyJointTest {
	/** The first body used for testing */
	protected Body b1;
	
	/** The abstract joint */
	protected AbstractSingleBodyJoint<Body> aj;
	
	/**
	 * Sets up the test.
	 */
	@BeforeEach
	public void setup() {
		this.b1 = new Body();
		this.aj = new TestAbstractSingleBodyJoint(this.b1);
	}
	
	/**
	 * Tests the state of the joint at create time.
	 */
	@Test
	public void create() {
		Assertions.assertEquals(1, aj.getBodyCount());
		Assertions.assertNull(aj.owner);
		Assertions.assertNull(aj.getOwner());
		Assertions.assertNull(aj.userData);
		Assertions.assertNull(aj.getUserData());
		Assertions.assertFalse(aj.collisionAllowed);
		Assertions.assertFalse(aj.isCollisionAllowed());
		Assertions.assertEquals(b1, aj.getBody(0));
		Assertions.assertEquals(b1, aj.getBody());
		Assertions.assertNotNull(aj.getBodies());
		Assertions.assertNotNull(aj.getBodyIterator());
		Assertions.assertNotNull(aj.toString());
	}
	
	/**
	 * Tests receiving an NPE when passing a null list.
	 */
	@Test
	public void createNullBody() {
		Assertions.assertThrows(NullPointerException.class, () -> new TestAbstractSingleBodyJoint(null));
	}
	
	/**
	 * Tests the getBodies method.
	 */
	@Test
	public void getBodies() {
		List<Body> bodies = aj.getBodies();
		
		Assertions.assertNotNull(bodies);
		Assertions.assertEquals(1, bodies.size());
		Assertions.assertEquals(b1, bodies.get(0));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndAdd() {
		AbstractSingleBodyJoint<Body> aj = new TestAbstractSingleBodyJoint(b1);
		Assertions.assertThrows(UnsupportedOperationException.class, () -> aj.getBodies().add(new Body()));
	}
	
	/**
	 * Makes sure the returned list is unmodifiable.
	 */
	@Test
	public void getBodiesAndRemove() {
		AbstractSingleBodyJoint<Body> aj = new TestAbstractSingleBodyJoint(b1);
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
		Assertions.assertThrows(IndexOutOfBoundsException.class, () -> aj.getBody(1));
	}
	
	/**
	 * Tests getting the body count.
	 */
	@Test
	public void getBodyCount() {
		Assertions.assertEquals(1, aj.getBodyCount());
	}
	
	/**
	 * Tests getting the body iterator and iterating through the bodies.
	 */
	@Test
	public void getBodyIterator() {
		Iterator<Body> it = aj.getBodyIterator();
		Assertions.assertNotNull(it);
		
		Body b1 = null;
		
		int n = 0;
		while (it.hasNext()) {
			if (n == 0) b1 = it.next();
			n++;
		}
		
		Assertions.assertEquals(1, n);
		Assertions.assertEquals(this.b1, b1);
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
		
		b1.setEnabled(true);
		
		Assertions.assertTrue(aj.isEnabled());
	}
}
