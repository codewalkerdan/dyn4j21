package com.codewalker.dyn4j21.dynamics.joint;

/**
 * Indicates which spring parameter a spring joint keeps fixed.
 * <p>
 * A spring is described either by its frequency or by its stiffness; the other
 * value is derived from the bodies' masses. The mode records which one was set
 * last (via {@link LinearSpringJoint#setSpringFrequency(double)} or
 * {@link LinearSpringJoint#setSpringStiffness(double)}, and the angular
 * equivalents) and is therefore preserved when the masses change.
 * @since 7.0.0
 */
public enum SpringMode {
	/** The current frequency is used to calculate the spring stiffness. */
	FREQUENCY,

	/** The current stiffness is used to calculate the spring frequency. */
	STIFFNESS
}
