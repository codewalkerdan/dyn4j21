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
package com.codewalker.dyn4j21.world;

import com.codewalker.dyn4j21.collision.CollisionBody;
import com.codewalker.dyn4j21.collision.CollisionItem;
import com.codewalker.dyn4j21.collision.CollisionPair;
import com.codewalker.dyn4j21.collision.Fixture;
import com.codewalker.dyn4j21.collision.broadphase.BroadphaseDetector;

/**
 * Represents a class that defines rules to ignore results from {@link BroadphaseDetector}.
 * <p>
 * The intent is that instances of this class would be used to help filter {@link CollisionPair}s and 
 * {@link CollisionItem}s emitted from the {@link BroadphaseDetector}s.
 * @author William Bittle
 * @version 4.1.0
 * @since 4.1.0
 * @param <T> the {@link CollisionBody} type
 * @param <E> the {@link Fixture} type
 */
@FunctionalInterface
public interface BroadphaseCollisionDataFilter<T extends CollisionBody<E>, E extends Fixture> {
	/**
	 * Returns true if this result should be added to the results list.
	 * @param body1 the first {@link CollisionBody}
	 * @param fixture1 the first {@link CollisionBody}s {@link Fixture}
	 * @param body2 the second {@link CollisionBody}
	 * @param fixture2 the second {@link CollisionBody}s {@link Fixture}
	 * @return boolean
	 */
	public abstract boolean isAllowed(T body1, E fixture1, T body2, E fixture2);
}
