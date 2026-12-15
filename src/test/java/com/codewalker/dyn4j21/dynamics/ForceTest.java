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

import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Class used to test the {@link Force} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.2
 */
public class ForceTest {
	/**
	 * Tests successful creation.
	 */
	@Test
	public void createSuccess() {
		Force f = new Force();
		f = new Force(0.3, 2.0);
		Assertions.assertEquals(0.3, f.force.x);
		Assertions.assertEquals(2.0, f.force.y);
		Assertions.assertEquals(0.3, f.getForce().x);
		Assertions.assertEquals(2.0, f.getForce().y);
		
		Force f2 = new Force(f);
		Assertions.assertEquals(0.3, f2.force.x);
		Assertions.assertEquals(2.0, f2.force.y);
		Assertions.assertNotSame(f.force, f2.force);
		Assertions.assertEquals(0.3, f2.getForce().x);
		Assertions.assertEquals(2.0, f2.getForce().y);
		Assertions.assertNotSame(f.getForce(), f2.getForce());
		
		f = new Force(new Vector2(2.0, 1.0));
		Assertions.assertEquals(2.0, f.force.x);
		Assertions.assertEquals(1.0, f.force.y);
		Assertions.assertEquals(2.0, f.getForce().x);
		Assertions.assertEquals(1.0, f.getForce().y);
	}
	
	/**
	 * Tests the set methods successfully.
	 */
	@Test
	public void setSuccess() {
		Force f = new Force();
		f.set(3.0, -2.0);
		Assertions.assertEquals(3.0, f.force.x);
		Assertions.assertEquals(-2.0, f.force.y);
		
		f.set(new Vector2(2.0, 1.0));
		Assertions.assertEquals(2.0, f.force.x);
		Assertions.assertEquals(1.0, f.force.y);
		
		Force f2 = new Force(0.5, -2.0);
		f.set(f2);
		Assertions.assertEquals(0.5, f.force.x);
		Assertions.assertEquals(-2.0, f.force.y);
		Assertions.assertNotSame(f.force, f2.force);
	}
	
	/**
	 * Tests creation using a null force.
	 */
	@Test
	public void createNullForce() {
		Assertions.assertThrows(NullPointerException.class, () -> new Force((Force) null));
	}
	
	/**
	 * Tests creation using a null force vector.
	 */
	@Test
	public void createNullVector() {
		Assertions.assertThrows(NullPointerException.class, () -> new Force((Vector2) null));
	}
	
	/**
	 * Tests setting the force using a null force.
	 */
	@Test
	public void setNullForce() {
		Force f = new Force();
		Assertions.assertThrows(NullPointerException.class, () -> f.set((Force) null));
	}
	
	/**
	 * Tests setting the force using a null force vector.
	 */
	@Test
	public void setNullVector() {
		Force f = new Force();
		Assertions.assertThrows(NullPointerException.class, () -> f.set((Vector2) null));
	}
	
	/**
	 * Tests the toString method.
	 */
	@Test
	public void tostring() {
		Force f = new Force();
		
		Assertions.assertNotNull(f.toString());
		
		f.set(2.0, 0.4);
		Assertions.assertNotNull(f.toString());
	}
	
	/**
	 * Tests the default isComplete method.
	 */
	@Test
	public void isComplete() {
		Force f = new Force();
		
		// by default it should be true
		Assertions.assertTrue(f.isComplete(0.0));
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Force fo = new Force(new Vector2(1, 1));
		Force fc = fo.copy();
		
		Assertions.assertNotSame(fo, fc);
		Assertions.assertNotSame(fo.force, fc.force);
		Assertions.assertEquals(fo.force.x, fc.force.x);
		Assertions.assertEquals(fo.force.y, fc.force.y);
	}
}
