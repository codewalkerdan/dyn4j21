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

import com.codewalker.dyn4j21.collision.manifold.ManifoldPointId;
import com.codewalker.dyn4j21.geometry.Vector2;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Tests the methods of the {@link SolvableContact} class.
 * @author William Bittle
 * @version 5.0.1
 * @since 4.1.0
 */
public class SolvableContactTest {
	/**
	 * Tests the creation.
	 */
	@Test
	public void create() {
		ManifoldPointId id = ManifoldPointId.DISTANCE;
		Vector2 p = new Vector2(1, 3);
		double d = 5.0;
		Vector2 p1 = new Vector2(3, 4);
		Vector2 p2 = new Vector2(5, 6);
		SolvableContact c = new SolvableContact(id, p, d, p1, p2);
		
		Assertions.assertEquals(id, c.getId());
		Assertions.assertEquals(p.x, c.getPoint().x);
		Assertions.assertEquals(p.y, c.getPoint().y);
		Assertions.assertEquals(p1.x, c.p1.x);
		Assertions.assertEquals(p1.y, c.p1.y);
		Assertions.assertEquals(p2.x, c.p2.x);
		Assertions.assertEquals(p2.y, c.p2.y);
		Assertions.assertEquals(d, c.getDepth());
		Assertions.assertEquals(0.0, c.getNormalImpulse());
		Assertions.assertEquals(0.0, c.getTangentialImpulse());
		Assertions.assertEquals(0.0, c.jp);
		Assertions.assertEquals(0.0, c.massN);
		Assertions.assertEquals(0.0, c.massT);
		Assertions.assertEquals(0.0, c.vb);
		Assertions.assertEquals(false, c.ignored);
		Assertions.assertEquals(null, c.r1);
		Assertions.assertEquals(null, c.r2);
		Assertions.assertEquals(false, c.isSolved());
		
		
	}
	
	/**
	 * Tests the isSolved method.
	 */
	@Test
	public void isSolved() {
		ManifoldPointId id = ManifoldPointId.DISTANCE;
		Vector2 p = new Vector2(1, 3);
		double d = 5.0;
		Vector2 p1 = new Vector2(3, 4);
		Vector2 p2 = new Vector2(5, 6);
		SolvableContact c = new SolvableContact(id, p, d, p1, p2);
		
		Assertions.assertEquals(false, c.ignored);
		Assertions.assertEquals(false, c.isSolved());
		
		c.ignored = true;
		Assertions.assertEquals(true, c.ignored);
		Assertions.assertEquals(false, c.isSolved());
		
		c.solved = true;
		Assertions.assertEquals(true, c.ignored);
		Assertions.assertEquals(true, c.isSolved());
	}
}
