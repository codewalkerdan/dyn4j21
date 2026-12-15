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
package com.codewalker.dyn4j21.world.result;

import com.codewalker.dyn4j21.collision.continuous.TimeOfImpact;
import com.codewalker.dyn4j21.collision.narrowphase.Penetration;
import com.codewalker.dyn4j21.collision.narrowphase.Raycast;
import com.codewalker.dyn4j21.dynamics.Body;
import com.codewalker.dyn4j21.dynamics.BodyFixture;
import com.codewalker.dyn4j21.geometry.Geometry;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test cases for the static detection result classes.
 * @author William Bittle
 * @version 4.2.0
 * @since 4.0.0
 */
public class DetectResultTest {
	/**
	 * Tests the empty constructors.
	 */
	@Test
	public void createSuccess() {
		DetectResult<Body, BodyFixture> dr = new DetectResult<Body, BodyFixture>();
		ConvexCastResult<Body, BodyFixture> ccr = new ConvexCastResult<Body, BodyFixture>();
		ConvexDetectResult<Body, BodyFixture> cdr = new ConvexDetectResult<Body, BodyFixture>();
		RaycastResult<Body, BodyFixture> rr = new RaycastResult<Body, BodyFixture>();
		
		// the body-fixture will be null
		// but the other detail is final and non-null
		
		Assertions.assertNull(dr.getBody());
		Assertions.assertNull(dr.getFixture());
		
		Assertions.assertNull(ccr.getBody());
		Assertions.assertNull(ccr.getFixture());
		Assertions.assertNotNull(ccr.getTimeOfImpact());
		
		Assertions.assertNull(cdr.getBody());
		Assertions.assertNull(cdr.getFixture());
		Assertions.assertNotNull(cdr.getPenetration());
		
		Assertions.assertNull(rr.getBody());
		Assertions.assertNull(rr.getFixture());
		Assertions.assertNotNull(rr.getRaycast());
	}
	
	/**
	 * Tests the set methods.
	 */
	@Test
	public void set() {
		Body body = new Body();
		BodyFixture bf = new BodyFixture(Geometry.createCircle(0.5));
		
		DetectResult<Body, BodyFixture> dr = new DetectResult<Body, BodyFixture>();
		ConvexCastResult<Body, BodyFixture> ccr = new ConvexCastResult<Body, BodyFixture>();
		ConvexDetectResult<Body, BodyFixture> cdr = new ConvexDetectResult<Body, BodyFixture>();
		RaycastResult<Body, BodyFixture> rr = new RaycastResult<Body, BodyFixture>();
		
		// NOTE: the goal of this test is not to test the xxx.copy(xxx) methods of
		// the constituent objects, so we're just setting a value to test that
		// the result.setXXX method worked
		TimeOfImpact toi = new TimeOfImpact(); toi.setTime(0.5);
		Penetration pen = new Penetration(); pen.setDepth(5.0);
		Raycast ray = new Raycast(); ray.setDistance(4.0);

		dr.setBody(body);
		dr.setFixture(bf);
		
		ccr.setBody(body);
		ccr.setFixture(bf);
		ccr.setTimeOfImpact(toi);
		
		cdr.setBody(body);
		cdr.setFixture(bf);
		cdr.setPenetration(pen);
		
		rr.setBody(body);
		rr.setFixture(bf);
		rr.setRaycast(ray);
		
		Assertions.assertEquals(dr.getBody(), body);
		Assertions.assertEquals(dr.getFixture(), bf);
		
		Assertions.assertEquals(ccr.getBody(), body);
		Assertions.assertEquals(ccr.getFixture(), bf);
		Assertions.assertEquals(ccr.getTimeOfImpact().getTime(), toi.getTime());
		
		Assertions.assertEquals(cdr.getBody(), body);
		Assertions.assertEquals(cdr.getFixture(), bf);
		Assertions.assertEquals(cdr.getPenetration().getDepth(), pen.getDepth());
		
		Assertions.assertEquals(rr.getBody(), body);
		Assertions.assertEquals(rr.getFixture(), bf);
		Assertions.assertEquals(rr.getRaycast().getDistance(), ray.getDistance());
	}

	/**
	 * Tests the copy methods.
	 */
	@Test
	public void copy() {
		Body body = new Body();
		BodyFixture bf = new BodyFixture(Geometry.createCircle(0.5));
		
		DetectResult<Body, BodyFixture> dr = new DetectResult<Body, BodyFixture>();
		ConvexCastResult<Body, BodyFixture> ccr = new ConvexCastResult<Body, BodyFixture>();
		ConvexDetectResult<Body, BodyFixture> cdr = new ConvexDetectResult<Body, BodyFixture>();
		RaycastResult<Body, BodyFixture> rr = new RaycastResult<Body, BodyFixture>();
		
		// NOTE: the goal of this test is not to test the xxx.copy(xxx) methods of
		// the constituent objects, so we're just setting a value to test that
		// the result.setXXX method worked
		TimeOfImpact toi = new TimeOfImpact(); toi.setTime(0.5);
		Penetration pen = new Penetration(); pen.setDepth(5.0);
		Raycast ray = new Raycast(); ray.setDistance(4.0);

		dr.setBody(body);
		dr.setFixture(bf);
		
		ccr.setBody(body);
		ccr.setFixture(bf);
		ccr.setTimeOfImpact(toi);
		
		cdr.setBody(body);
		cdr.setFixture(bf);
		cdr.setPenetration(pen);
		
		rr.setBody(body);
		rr.setFixture(bf);
		rr.setRaycast(ray);
		
		// test standard copy
		
		DetectResult<Body, BodyFixture> dr2 = dr.copy();
		ConvexCastResult<Body, BodyFixture> ccr2 = ccr.copy();
		ConvexDetectResult<Body, BodyFixture> cdr2 = cdr.copy();
		RaycastResult<Body, BodyFixture> rr2 = rr.copy();
		
		Assertions.assertEquals(dr2.getBody(), body);
		Assertions.assertEquals(dr2.getFixture(), bf);
		
		Assertions.assertEquals(ccr2.getBody(), body);
		Assertions.assertEquals(ccr2.getFixture(), bf);
		Assertions.assertEquals(ccr2.getTimeOfImpact().getTime(), toi.getTime());
		Assertions.assertTrue(ccr2.getTimeOfImpact() != toi);
		
		Assertions.assertEquals(cdr2.getBody(), body);
		Assertions.assertEquals(cdr2.getFixture(), bf);
		Assertions.assertEquals(cdr2.getPenetration().getDepth(), pen.getDepth());
		Assertions.assertTrue(cdr2.getPenetration() != pen);
		
		Assertions.assertEquals(rr2.getBody(), body);
		Assertions.assertEquals(rr2.getFixture(), bf);
		Assertions.assertEquals(rr2.getRaycast().getDistance(), ray.getDistance());
		Assertions.assertTrue(rr2.getRaycast() != ray);
		
		// test updates to the copy don't update the original

		ccr.getTimeOfImpact().setTime(0.7);
		cdr.getPenetration().setDepth(1.0);
		rr.getRaycast().setDistance(2.0);
		
		Assertions.assertEquals(ccr2.getTimeOfImpact().getTime(), toi.getTime());
		Assertions.assertEquals(cdr2.getPenetration().getDepth(), pen.getDepth());
		Assertions.assertEquals(rr2.getRaycast().getDistance(), ray.getDistance());
		
		// test copy(other)
		
		dr2 = new DetectResult<Body, BodyFixture>();
		ccr2 = new ConvexCastResult<Body, BodyFixture>();
		cdr2 = new ConvexDetectResult<Body, BodyFixture>();
		rr2 = new RaycastResult<Body, BodyFixture>();
		
		dr2.set(dr);
		ccr2.set(ccr);
		cdr2.set(cdr);
		rr2.set(rr);
		
		Assertions.assertEquals(dr2.getBody(), body);
		Assertions.assertEquals(dr2.getFixture(), bf);
		
		Assertions.assertEquals(ccr2.getBody(), body);
		Assertions.assertEquals(ccr2.getFixture(), bf);
		Assertions.assertEquals(ccr2.getTimeOfImpact().getTime(), ccr.getTimeOfImpact().getTime());
		Assertions.assertTrue(ccr2.getTimeOfImpact() != ccr.getTimeOfImpact());
		
		Assertions.assertEquals(cdr2.getBody(), body);
		Assertions.assertEquals(cdr2.getFixture(), bf);
		Assertions.assertEquals(cdr2.getPenetration().getDepth(), cdr.getPenetration().getDepth());
		Assertions.assertTrue(cdr2.getPenetration() != cdr.getPenetration());
		
		Assertions.assertEquals(rr2.getBody(), body);
		Assertions.assertEquals(rr2.getFixture(), bf);
		Assertions.assertEquals(rr2.getRaycast().getDistance(), rr.getRaycast().getDistance());
		Assertions.assertTrue(rr2.getRaycast() != rr.getRaycast());
	}
	
	/**
	 * Tests the compareTo methods.
	 */
	@Test
	public void compareTo() {
		Body body = new Body();
		BodyFixture bf = new BodyFixture(Geometry.createCircle(0.5));
		
		ConvexCastResult<Body, BodyFixture> ccr = new ConvexCastResult<Body, BodyFixture>();
		RaycastResult<Body, BodyFixture> rr = new RaycastResult<Body, BodyFixture>();
		
		TimeOfImpact toi = new TimeOfImpact(); toi.setTime(0.5);
		Raycast ray = new Raycast(); ray.setDistance(4.0);

		ccr.setBody(body);
		ccr.setFixture(bf);
		ccr.setTimeOfImpact(toi);
		
		rr.setBody(body);
		rr.setFixture(bf);
		rr.setRaycast(ray);
		
		// test compareto
		
		ConvexCastResult<Body, BodyFixture> ccr2 = ccr.copy();
		RaycastResult<Body, BodyFixture> rr2 = rr.copy();
		
		ccr2.getTimeOfImpact().setTime(6.0);
		rr2.getRaycast().setDistance(2.0);
		
		Assertions.assertTrue(ccr.compareTo(ccr2) < 0);
		Assertions.assertTrue(rr.compareTo(rr2) > 0);
	}
}
