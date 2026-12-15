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
package com.codewalker.dyn4j21.collision.manifold;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

/**
 * Test case for the {@link IndexedManifoldPointId} class.
 * @author William Bittle
 * @version 6.0.0
 * @since 4.0.0
 */
public class IndexedManifoldPointIdTest {
	/**
	 * Tests the constructors.
	 */
	@Test
	public void create() {
		IndexedManifoldPointId id = new IndexedManifoldPointId(0, 1, 0);
		
		Assertions.assertEquals(0, id.referenceEdgeIndex);
		Assertions.assertEquals(1, id.incidentEdgeIndex);
		Assertions.assertEquals(0, id.incidentVertexIndex);
		Assertions.assertEquals(false, id.flipped);
		
		Assertions.assertEquals(0, id.getReferenceEdgeIndex());
		Assertions.assertEquals(1, id.getIncidentEdgeIndex());
		Assertions.assertEquals(0, id.getIncidentVertexIndex());
		Assertions.assertEquals(false, id.isFlipped());
		
		id = new IndexedManifoldPointId(1, 2, 3, true);
		
		Assertions.assertEquals(1, id.referenceEdgeIndex);
		Assertions.assertEquals(2, id.incidentEdgeIndex);
		Assertions.assertEquals(3, id.incidentVertexIndex);
		Assertions.assertEquals(true, id.flipped);
		
		Assertions.assertEquals(1, id.getReferenceEdgeIndex());
		Assertions.assertEquals(2, id.getIncidentEdgeIndex());
		Assertions.assertEquals(3, id.getIncidentVertexIndex());
		Assertions.assertEquals(true, id.isFlipped());
	}
	
	/**
	 * Tests the equals method.
	 */
	@Test
	public void equals() {
		IndexedManifoldPointId id1 = new IndexedManifoldPointId(0, 1, 0);
		IndexedManifoldPointId id2 = new IndexedManifoldPointId(0, 1, 0);
		
		Assertions.assertEquals(id1, id1);
		Assertions.assertEquals(id1, id2);
		Assertions.assertNotSame(id1, id2);
		
		IndexedManifoldPointId id3 = new IndexedManifoldPointId(0, 1, 2);
		
		Assertions.assertFalse(id3.equals(id2));
		
		IndexedManifoldPointId id4 = new IndexedManifoldPointId(0, 0, 0);
		
		Assertions.assertFalse(id4.equals(id2));
		
		IndexedManifoldPointId id5 = new IndexedManifoldPointId(1, 0, 0);
		
		Assertions.assertFalse(id5.equals(id2));
		
		IndexedManifoldPointId id6 = new IndexedManifoldPointId(0, 1, 0, true);
		
		Assertions.assertFalse(id6.equals(id2));
		
		// test null
		Assertions.assertFalse(id1.equals(null));
		
		// test different object type
		Assertions.assertFalse(id1.equals(new Object()));
	}
	
	/**
	 * Tests the hashCode method.
	 */
	@Test
	public void hashcode() {
		IndexedManifoldPointId id1 = new IndexedManifoldPointId(0, 1, 0);
		IndexedManifoldPointId id2 = new IndexedManifoldPointId(0, 1, 0);
		
		Assertions.assertEquals(id1.hashCode(), id2.hashCode());
		
		IndexedManifoldPointId id3 = new IndexedManifoldPointId(0, 1, 2);
		
		Assertions.assertFalse(id3.hashCode() == id1.hashCode());
		
		IndexedManifoldPointId id4 = new IndexedManifoldPointId(0, 1, 0, true);
		
		Assertions.assertFalse(id4.hashCode() == id1.hashCode());
	}
	
	/**
	 * Tests the toString method.
	 */
	@Test
	public void tostring() {
		IndexedManifoldPointId id = new IndexedManifoldPointId(0, 1, 0);
		Assertions.assertNotNull(id.toString());
	}
	
	/**
	 * Tests the copy method.
	 */
	@Test
	public void copy() {
		IndexedManifoldPointId id = new IndexedManifoldPointId(0, 1, 0);
		IndexedManifoldPointId copy = id.copy();
		
		Assertions.assertEquals(id.incidentEdgeIndex, copy.incidentEdgeIndex);
		Assertions.assertEquals(id.incidentVertexIndex, copy.incidentVertexIndex);
		Assertions.assertEquals(id.referenceEdgeIndex, copy.referenceEdgeIndex);
		Assertions.assertEquals(id.flipped, copy.flipped);
	}
}
