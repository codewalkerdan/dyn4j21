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
package com.codewalker.dyn4j21.collision.narrowphase;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link Containment} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.2.1
 */
public class ContainmentTest {
	/**
	 * Tests the constructor
	 */
	@Test
	public void create() {
		Containment con = new Containment();
		
		Assertions.assertFalse(con.aContainedInB);
		Assertions.assertFalse(con.bContainedInA);
		Assertions.assertFalse(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
		
		con = new Containment(true, false);
		
		Assertions.assertTrue(con.aContainedInB);
		Assertions.assertFalse(con.bContainedInA);
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
		
		Assertions.assertNotNull(con.toString());
	}
	
	/**
	 * Tests the getters/setters.
	 */
	@Test
	public void getSet() {
		Containment con = new Containment();
		
		Assertions.assertFalse(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
		
		con.setAContainedInB(true);
		
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
		
		con.setBContainedInA(true);
		
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertTrue(con.isBContainedInA());
		

		con.setAContainedInB(false);
		
		Assertions.assertFalse(con.isAContainedInB());
		Assertions.assertTrue(con.isBContainedInA());
		

		con.setBContainedInA(false);
		
		Assertions.assertFalse(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
	}
	
	/**
	 * Tests the clear method.
	 */
	@Test
	public void clear() {
		Containment con = new Containment(true, true);
		
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertTrue(con.isBContainedInA());
		
		con.clear();
		
		Assertions.assertFalse(con.isAContainedInB());
		Assertions.assertFalse(con.isBContainedInA());
	}
	
	/**
	 * Tests the copy methods.
	 */
	@Test
	public void copy() {
		Containment con = new Containment(true, true);
		
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertTrue(con.isBContainedInA());
		
		Containment con3 = con.copy();
		
		Assertions.assertTrue(con3.isAContainedInB());
		Assertions.assertTrue(con3.isBContainedInA());
	}

	/**
	 * Tests the set methods.
	 */
	@Test
	public void set() {
		Containment con = new Containment(true, true);
		
		Assertions.assertTrue(con.isAContainedInB());
		Assertions.assertTrue(con.isBContainedInA());
		
		Containment con3 = new Containment();
		con3.set(con);
		
		Assertions.assertTrue(con3.isAContainedInB());
		Assertions.assertTrue(con3.isBContainedInA());
	}
}
