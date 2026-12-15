/*
 * Copyright (c) 2010-2020 William Bittle  http://www.dyn4j.org/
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
package com.codewalker.dyn4j21.world;

import com.codewalker.dyn4j21.collision.CategoryFilter;
import com.codewalker.dyn4j21.collision.Filter;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.geometry.Geometry;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link DetectFilter} class.
 * @author William Bittle
 * @version 4.0.0
 * @since 4.0.0
 */
public class DetectFilterTest {
	/**
	 * Tests creation of a filter
	 */
	@Test
	public void create() {
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				null);

		Assertions.assertFalse(filter.isIgnoreSensorsEnabled());
		Assertions.assertFalse(filter.IsIgnoreDisabledEnabled());
		Assertions.assertNull(filter.getFilter());

		filter = new DetectFilter<Body, BodyFixture>(
				true,
				false,
				null);

		Assertions.assertTrue(filter.isIgnoreSensorsEnabled());
		Assertions.assertFalse(filter.IsIgnoreDisabledEnabled());
		Assertions.assertNull(filter.getFilter());
		
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				true,
				null);

		Assertions.assertFalse(filter.isIgnoreSensorsEnabled());
		Assertions.assertTrue(filter.IsIgnoreDisabledEnabled());
		Assertions.assertNull(filter.getFilter());
		
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				Filter.DEFAULT_FILTER);

		Assertions.assertFalse(filter.isIgnoreSensorsEnabled());
		Assertions.assertFalse(filter.IsIgnoreDisabledEnabled());
		Assertions.assertNotNull(filter.getFilter());
		Assertions.assertEquals(Filter.DEFAULT_FILTER, filter.getFilter());
	}
	
	/**
	 * Tests filtering by sensor.
	 */
	@Test
	public void sensor() {
		Body body = new Body(); 
		BodyFixture fixture = body.addFixture(Geometry.createCircle(0.5));

		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				true,
				false,
				null);
		
		// default behavior
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// when the fixture is flagged as a sensor
		fixture.setSensor(true);
		Assertions.assertFalse(filter.isAllowed(body, fixture));
		
		// when the fixture is re-flagged as not a sensor
		fixture.setSensor(false);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// when the filter is set to ignore the sensor check
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				null);
		fixture.setSensor(true);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
	}
	
	/**
	 * Tests filtering by disabled.
	 */
	@Test
	public void disabled() {
		Body body = new Body(); 
		BodyFixture fixture = body.addFixture(Geometry.createCircle(0.5));

		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				false,
				true,
				null);
		
		// default behavior
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// when the body is disabled
		body.setEnabled(false);
		Assertions.assertFalse(filter.isAllowed(body, fixture));
		
		// when the body is re-enabled
		body.setEnabled(true);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// when the disabled filter is turned off
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				null);
		body.setEnabled(false);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
	}

	/**
	 * Tests filtering by a filter.
	 */
	@Test
	public void filter() {
		Body body = new Body(); 
		BodyFixture fixture = body.addFixture(Geometry.createCircle(0.5));
		
		long m1 = 1;
		long m2 = 2;
		long m3 = 4;
		
		CategoryFilter cf = new CategoryFilter(m1, m1 | m2 | m3);
		CategoryFilter cfa = new CategoryFilter(m3, m3);
		CategoryFilter cfb = new CategoryFilter(m3, m1 | m2);
		
		DetectFilter<Body, BodyFixture> filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				null);

		// test no filter (null-DEFAULT)
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// test filter type mis-match (CFA-DEFAULT)
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				cfa);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// test filter match (CFB-CF)
		fixture.setFilter(cf);
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				cfb);
		Assertions.assertTrue(filter.isAllowed(body, fixture));
		
		// test filter no match (CFA-CF)
		fixture.setFilter(cf);
		filter = new DetectFilter<Body, BodyFixture>(
				false,
				false,
				cfa);
		Assertions.assertFalse(filter.isAllowed(body, fixture));
	}
}
