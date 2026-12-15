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
package com.codewalker.dyn4j21.world.listener;

import com.codewalker.dyn4j21.dynamics.PhysicsBody;
import com.codewalker.dyn4j21.dynamics.TimeStep;
import com.codewalker.dyn4j21.world.PhysicsWorld;

/**
 * Convenience class for implementing the {@link StepListener} interface.
 * @author William Bittle
 * @version 4.0.0
 * @since 1.0.0
 * @param <T> the {@link PhysicsBody} type
 */
public class StepListenerAdapter<T extends PhysicsBody> implements StepListener<T> {
	/**
	 * Default constructor.
	 */
	public StepListenerAdapter() {}
	
	/* (non-Javadoc)
	 * @see com.codewalker.dyn4j21.world.listener.StepListener#begin(com.codewalker.dyn4j21.dynamics.TimeStep, com.codewalker.dyn4j21.world.PhysicsWorld)
	 */
	@Override
	public void begin(TimeStep step, PhysicsWorld<T, ?> world) {}

	/* (non-Javadoc)
	 * @see com.codewalker.dyn4j21.world.listener.StepListener#updatePerformed(com.codewalker.dyn4j21.dynamics.TimeStep, com.codewalker.dyn4j21.world.PhysicsWorld)
	 */
	@Override
	public void updatePerformed(TimeStep step, PhysicsWorld<T, ?> world) {}

	/* (non-Javadoc)
	 * @see com.codewalker.dyn4j21.world.listener.StepListener#postSolve(com.codewalker.dyn4j21.dynamics.TimeStep, com.codewalker.dyn4j21.world.PhysicsWorld)
	 */
	@Override
	public void postSolve(TimeStep step, PhysicsWorld<T, ?> world) {}

	/* (non-Javadoc)
	 * @see com.codewalker.dyn4j21.world.listener.StepListener#end(com.codewalker.dyn4j21.dynamics.TimeStep, com.codewalker.dyn4j21.world.PhysicsWorld)
	 */
	@Override
	public void end(TimeStep step, PhysicsWorld<T, ?> world) {}

}
