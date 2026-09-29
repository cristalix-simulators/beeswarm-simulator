package dev.matswuuu.simulator.beeswarm;

/**
 * Carries the game's services to the player initializer and to services that need them. Exists
 * to avoid the 27-positional-argument constructor that {@code alien-simulator} uses.
 *
 * <p>Empty on purpose. Each wave adds the components it actually builds — bee swarm, hive,
 * incubator and so on — one component at a time, each a one-line change here plus one at the
 * construction site. A field for a service that does not exist yet would be a lie the compiler
 * could not catch.
 */
public record GameServices() {

}
