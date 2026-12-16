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
package com.codewalker.dyn4j21.collision.broadphase;

import com.codewalker.dyn4j21.collision.TestCollisionBody;
import com.codewalker.dyn4j21.geometry.AABB;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Class used to test the {@link AABBBroadphaseProxy} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.1.0
 */
class AABBBroadphaseProxyTest {
	/**
	 * Tests the helper classes.
	 */
	@Test
	void helpers() {
		var proxy = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 1);
		Assertions.assertNotNull(proxy.toString());
	}
	
	/**
	 * Tests the compareTo method.
	 */
	@Test
	void compareTo() {
		var proxy1 = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 2);
		var proxy2 = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 3);
		var proxy3 = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 4);
		var proxy4 = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 5);
		var proxy5 = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 6);
		
		proxy1.aabb.set(new AABB(0, 0, 10, 10));
		proxy2.aabb.set(new AABB(1, 1, 2, 2));
		proxy3.aabb.set(new AABB(0, 0, 5, 5));
		proxy4.aabb.set(new AABB(-1, 0, 5, 5));
		proxy5.aabb.set(new AABB(0, 1, 5, 5));
		
		// larger minx
		Assertions.assertEquals(-1, proxy1.compareTo(proxy2));
		
		// equal minx/miny
		Assertions.assertFalse(0 == proxy1.compareTo(proxy3));
		
		// smaller minx
		Assertions.assertEquals(1, proxy1.compareTo(proxy4));
		
		// same minx, but different miny
		Assertions.assertEquals(-1, proxy1.compareTo(proxy5));
	}

	/**
	 * Tests that identical AABBs are ordered by insertion sequence, not by hash code.
	 */
	@Test
	void compareToIdenticalAABBs() {
		var first = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 0);
		var second = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), 1);
		first.aabb.set(new AABB(0, 0, 1, 1));
		second.aabb.set(new AABB(0, 0, 1, 1));

		Assertions.assertTrue(first.compareTo(second) < 0);
		Assertions.assertTrue(second.compareTo(first) > 0);
		Assertions.assertEquals(0, first.compareTo(first));

		// extreme sequence numbers must not overflow
		var low = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), Long.MIN_VALUE);
		var high = new AABBBroadphaseProxy<TestCollisionBody>(new TestCollisionBody(), Long.MAX_VALUE);
		low.aabb.set(new AABB(0, 0, 1, 1));
		high.aabb.set(new AABB(0, 0, 1, 1));
		Assertions.assertTrue(low.compareTo(high) < 0);
		Assertions.assertTrue(high.compareTo(low) > 0);
	}
}
