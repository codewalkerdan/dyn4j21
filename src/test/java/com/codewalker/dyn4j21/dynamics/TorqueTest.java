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
package com.codewalker.dyn4j21.dynamics;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Class used to test the {@link Torque} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class TorqueTest {
	/**
	 * Tests successful creation.
	 */
	@Test
	public void createSuccess() {
		Torque t = new Torque();
		t = new Torque(0.2);
		Assertions.assertEquals(0.2, t.torque);
		Assertions.assertEquals(0.2, t.getTorque());
		
		t = new Torque(-3.5);
		Assertions.assertEquals(-3.5, t.torque);
		Assertions.assertEquals(-3.5, t.getTorque());
		
		Torque t2 = new Torque(t);
		Assertions.assertEquals(-3.5, t2.torque);
		Assertions.assertEquals(-3.5, t.getTorque());
	}
	
	/**
	 * Tests the set methods successfully.
	 */
	@Test
	public void setSuccess() {
		Torque t = new Torque();
		t.set(0.32);
		Assertions.assertEquals(0.32, t.torque);
		Assertions.assertEquals(0.32, t.getTorque());
		
		Torque t2 = new Torque(3.42);
		t.set(t2);
		Assertions.assertEquals(3.42, t.torque);
		Assertions.assertEquals(3.42, t.getTorque());
	}
	
	/**
	 * Tests creation using a null torque.
	 */
	@Test
	public void createNullTorque() {
		Assertions.assertThrows(NullPointerException.class, () -> new Torque(null));
	}
	
	/**
	 * Tests setting the torque using a null torque.
	 */
	@Test
	public void setNullTorque() {
		Torque t = new Torque();
		Assertions.assertThrows(NullPointerException.class, () -> t.set(null));
	}

	/**
	 * Tests the toString method.
	 */
	@Test
	public void tostring() {
		Torque t = new Torque();
		Assertions.assertNotNull(t.toString());
		
		t.set(0.32);
		Assertions.assertNotNull(t.toString());
	}

	/**
	 * Tests the default isComplete method.
	 */
	@Test
	public void isComplete() {
		Torque t = new Torque();
		
		// by default it should be true
		Assertions.assertTrue(t.isComplete(0.0));
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Torque to = new Torque(5);
		Torque tc = to.copy();
		
		Assertions.assertNotSame(to, tc);
		Assertions.assertEquals(to.torque, tc.torque);
	}
}
