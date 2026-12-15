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

/**
 * dyn4j21: a 2D collision detection and physics engine for Java 21, forked from dyn4j.
 * <p>
 * Start with {@link com.codewalker.dyn4j21.world.World}, add
 * {@link com.codewalker.dyn4j21.dynamics.Body bodies} built from the shapes in
 * {@link com.codewalker.dyn4j21.geometry.Geometry}, and call
 * {@link com.codewalker.dyn4j21.world.World#step(int)} or
 * {@link com.codewalker.dyn4j21.world.World#update(double)}.
 */
// the "dyn4j21" component ends in digits, which javac's module lint discourages; the name is intentional
@SuppressWarnings("module")
module com.codewalker.dyn4j21
{
  exports com.codewalker.dyn4j21.collision.broadphase;
  exports com.codewalker.dyn4j21.collision.continuous;
  exports com.codewalker.dyn4j21.collision.manifold;
  exports com.codewalker.dyn4j21.collision.narrowphase;
  exports com.codewalker.dyn4j21.collision;
  exports com.codewalker.dyn4j21.dynamics.contact;
  exports com.codewalker.dyn4j21.dynamics.joint;
  exports com.codewalker.dyn4j21.dynamics;
  exports com.codewalker.dyn4j21.exception;
  exports com.codewalker.dyn4j21.geometry.simplify;
  exports com.codewalker.dyn4j21.geometry.decompose;
  exports com.codewalker.dyn4j21.geometry.hull;
  exports com.codewalker.dyn4j21.geometry;
  exports com.codewalker.dyn4j21.world;
  exports com.codewalker.dyn4j21.world.listener;
  exports com.codewalker.dyn4j21.world.result;
  exports com.codewalker.dyn4j21;
}
