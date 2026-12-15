/*
 * Copyright (c) 2010-2021 William Bittle  http://www.dyn4j.org/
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

import com.codewalker.dyn4j21.collision.BasicCollisionItem;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.Fixture;
import com.codewalker.dyn4j21.collision.TestCollisionBody;
import com.codewalker.dyn4j21.geometry.AABB;
import com.codewalker.dyn4j21.geometry.Geometry;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Class used to test the {@link CollisionItemAABBProducer} class.
 * @author William Bittle
 * @version 4.1.0
 * @since 4.1.0
 */
public class CollisionItemAABBProducerTest {
	/**
	 * Tests null input to the producer.
	 */
	@Test
	public void computeNull() {
		CollisionItemAABBProducer<TestCollisionBody, Fixture> producer = new CollisionItemAABBProducer<TestCollisionBody, Fixture>();
		Assertions.assertThrows(NullPointerException.class, () -> producer.compute(null));
	}
	
	/**
	 * Tests null input to the producer.
	 */
	@Test
	public void computeNullBody() {
		CollisionItemAABBProducer<TestCollisionBody, Fixture> producer = new CollisionItemAABBProducer<TestCollisionBody, Fixture>();
		Assertions.assertThrows(NullPointerException.class, () -> producer.compute(null, new AABB(0,0,0,0)));
	}
	
	/**
	 * Tests null input to the producer.
	 */
	@Test
	public void computeNullResult() {
		CollisionItemAABBProducer<TestCollisionBody, Fixture> producer = new CollisionItemAABBProducer<TestCollisionBody, Fixture>();
		Assertions.assertThrows(NullPointerException.class, () -> producer.compute(new BasicCollisionItem<TestCollisionBody, Fixture>(null, null), null));
	}
	
	/**
	 * Tests null input to the producer.
	 */
	@Test
	public void computeNullBoth() {
		CollisionItemAABBProducer<TestCollisionBody, Fixture> producer = new CollisionItemAABBProducer<TestCollisionBody, Fixture>();
		Assertions.assertThrows(NullPointerException.class, () -> producer.compute(null, null));
	}
	
	/**
	 * Tests valid input to the producer.
	 */
	@Test
	public void computeSuccess() {
		CollisionItemAABBProducer<TestCollisionBody, Fixture> producer = new CollisionItemAABBProducer<TestCollisionBody, Fixture>();
		
		TestCollisionBody ct1 = new TestCollisionBody(Geometry.createCircle(1.0));
		TestCollisionBody ct2 = new TestCollisionBody(Geometry.createCircle(1.0));
		
		CollisionItem<TestCollisionBody, Fixture> item1 = new BasicCollisionItem<TestCollisionBody, Fixture>(ct1, ct1.getFixture(0));
		CollisionItem<TestCollisionBody, Fixture> item2 = new BasicCollisionItem<TestCollisionBody, Fixture>(ct2, ct2.getFixture(0));
		
		AABB aabb1 = ct1.getFixture(0).getShape().createAABB();
		AABB aabb2 = ct2.getFixture(0).getShape().createAABB();
		
		AABB aabb = producer.compute(item1);
		
		Assertions.assertEquals(aabb1.getMinX(), aabb.getMinX());
		Assertions.assertEquals(aabb1.getMinY(), aabb.getMinY());
		Assertions.assertEquals(aabb1.getMaxX(), aabb.getMaxX());
		Assertions.assertEquals(aabb1.getMaxY(), aabb.getMaxY());
		
		aabb = producer.compute(item2);
		
		Assertions.assertEquals(aabb2.getMinX(), aabb.getMinX());
		Assertions.assertEquals(aabb2.getMinY(), aabb.getMinY());
		Assertions.assertEquals(aabb2.getMaxX(), aabb.getMaxX());
		Assertions.assertEquals(aabb2.getMaxY(), aabb.getMaxY());
		
		// test overwrite
		ct1.getFixture(0).getShape().computeAABB(aabb1);
		producer.compute(item1, aabb);
		
		Assertions.assertEquals(aabb1.getMinX(), aabb.getMinX());
		Assertions.assertEquals(aabb1.getMinY(), aabb.getMinY());
		Assertions.assertEquals(aabb1.getMaxX(), aabb.getMaxX());
		Assertions.assertEquals(aabb1.getMaxY(), aabb.getMaxY());
	}
}
