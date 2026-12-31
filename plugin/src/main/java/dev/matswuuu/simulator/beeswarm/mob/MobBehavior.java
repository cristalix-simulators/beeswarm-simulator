package dev.matswuuu.simulator.beeswarm.mob;

/**
 * How a spawned {@link Mob} moves about, see {@link MobService#tick()}.
 */
public enum MobBehavior {

    /**
     * Walks towards the player until they are within its reach, then stops there and strikes them.
     */
    CHASE,
    /**
     * Wanders from one random spot of its {@link Mob#getWanderZone() wander zone} to another, paying
     * the player no attention, and strikes them in passing whenever they are within its reach.
     */
    WANDER

}
