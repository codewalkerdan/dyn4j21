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

import com.codewalker.dyn4j21.geometry.Convex;
import com.codewalker.dyn4j21.geometry.Shape;

/**
 * Represents a {@link ManifoldPointId} that uses edge indexing.
 * <p>
 * The the edge and vertex indicies are the indicies of the edges
 * and verticies in the reference and incident {@link Convex} {@link Shape}s in
 * the collision.
 * <p>
 * The flipped flag is set when the default reference edge is swapped
 * to be the incident edge.
 * <p>
 * For a given {@link Convex} {@link Shape} the indicies should not change, although
 * there is no mechanism preventing this. In the case they change, this should only
 * affect any caching of this information.
 * @author William Bittle
 * @version 6.0.0
 * @since 1.0.0
 * @see ManifoldPointId#DISTANCE
 * @param referenceEdgeIndex the index of the edge on the reference convex; the reference
 * edge is the edge that is most perpendicular to the collision normal
 * @param incidentEdgeIndex the index of the edge on the incident convex
 * @param incidentVertexIndex the index of the deepest collision point of the incident edge
 * @param flipped true if the reference and incident edges were swapped
 */
public record IndexedManifoldPointId(int referenceEdgeIndex, int incidentEdgeIndex, int incidentVertexIndex, boolean flipped) implements ManifoldPointId {
	/**
	 * Optional constructor.
	 * @param referenceEdgeIndex the reference edge index
	 * @param incidentEdgeIndex the incident edge index
	 * @param incidentVertexIndex the incident vertex index
	 * @since 3.1.5
	 */
	public IndexedManifoldPointId(int referenceEdgeIndex, int incidentEdgeIndex, int incidentVertexIndex) {
		this(referenceEdgeIndex, incidentEdgeIndex, incidentVertexIndex, false);
	}
	
	/**
	 * {@inheritDoc}
	 * <p>
	 * Returns a new, equal {@link IndexedManifoldPointId}.
	 * @since 6.0.0
	 * @return {@link IndexedManifoldPointId}
	 */
	@Override
	public IndexedManifoldPointId copy() {
		return new IndexedManifoldPointId(this.referenceEdgeIndex, this.incidentEdgeIndex, this.incidentVertexIndex, this.flipped);
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "IndexedManifoldPointId[ReferenceEdge=" + this.referenceEdgeIndex
			+ "|IncidentEdge=" + this.incidentEdgeIndex
			+ "|IncidentVertex=" + this.incidentVertexIndex
			+ "|IsFlipped=" + this.flipped
			+ "]";
	}
}
