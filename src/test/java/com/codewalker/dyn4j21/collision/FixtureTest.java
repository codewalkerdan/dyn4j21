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
package com.codewalker.dyn4j21.collision;

import org.junit.jupiter.api.Assertions;

import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Geometry;
import org.junit.jupiter.api.Test;

/**
 * Test case for the {@link Fixture} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 3.1.1
 */
public class FixtureTest {
	/**
	 * Tests the successful creation of a fixture.
	 */
	@Test
	public void createSuccess() {
		new Fixture(Geometry.createCircle(1.0));
	}
	
	/**
	 * Tests the failed creation of a fixture by passing a null
	 * shape.
	 */
	@Test
	public void createNullFixture() {
		Assertions.assertThrows(NullPointerException.class, () -> new Fixture((Convex)null));
	}
	
	/**
	 * Tests the getShape method.
	 */
	@Test
	public void getShape() {
		Convex c = Geometry.createCircle(1.0);
		Fixture f = new Fixture(c);
		
		Assertions.assertNotNull(f.getShape());
		Assertions.assertEquals(c, f.getShape());
	}

	/**
	 * Tests the getShape method.
	 */
	@Test
	public void tostring() {
		Convex c = Geometry.createCircle(1.0);
		Fixture f = new Fixture(c);
		
		Assertions.assertNotNull(f.toString());
	}
	
	/**
	 * Tests setting the filter.
	 */
	@Test
	public void getSetFilter() {
		Fixture fixture = new Fixture(Geometry.createCircle(1.0));
		Filter f = new CategoryFilter();
		fixture.setFilter(f);
		Assertions.assertEquals(f, fixture.getFilter());
	}

	/**
	 * Tests setting a null filter.
	 */
	@Test
	public void setNullFilter() {
		Fixture fixture = new Fixture(Geometry.createCircle(1.0));
		Assertions.assertThrows(NullPointerException.class, () -> fixture.setFilter(null));
	}
	
	/**
	 * Tests the set/get sensor methods.
	 */
	@Test
	public void getSetSensor() {
		Fixture fixture = new Fixture(Geometry.createCircle(1.0));
		// by default it should be false
		Assertions.assertFalse(fixture.isSensor());
		
		fixture.setSensor(true);
		Assertions.assertTrue(fixture.isSensor());
		
		fixture.setSensor(false);
		Assertions.assertFalse(fixture.isSensor());
	}
	
	/**
	 * Make sure storage of user data is working.
	 */
	@Test
	public void getSetUserData() {
		Fixture fixture = new Fixture(Geometry.createCircle(1.0));
		// should be initial null
		Assertions.assertNull(fixture.getUserData());
		
		String obj = "hello";
		fixture.setUserData(obj);
		Assertions.assertNotNull(fixture.getUserData());
		Assertions.assertSame(obj, fixture.getUserData());
		
		fixture.setUserData(null);
		Assertions.assertNull(fixture.getUserData());
	}

	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		Fixture fixture = new Fixture(Geometry.createCircle(1.0));
		fixture.setFilter(new CategoryFilter(2, 6));
		fixture.setSensor(true);
		fixture.setUserData(new Object());
		
		Fixture copy = fixture.copy();
		
		Assertions.assertNotSame(fixture, copy);
		Assertions.assertNotSame(fixture.shape, copy.shape);
		Assertions.assertNotSame(fixture.filter, copy.filter);
		Assertions.assertNull(copy.userData);
		Assertions.assertEquals(fixture.sensor, copy.sensor);
		Assertions.assertNotSame(fixture.shape.getCenter(), copy.shape.getCenter());
		Assertions.assertEquals(fixture.shape.getCenter().x, copy.shape.getCenter().x);
		Assertions.assertEquals(fixture.shape.getCenter().y, copy.shape.getCenter().y);
		Assertions.assertEquals(fixture.shape.getRadius(), copy.shape.getRadius());
	}
}
