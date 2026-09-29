package dev.matswuuu.simulator.beeswarm.field;

/**
 * Something with a non-negative chance of being picked, so a list of them can seed a
 * {@link ProbabilityMap}. Verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.util.probability.Probable}.
 */
public interface Probable {

    double getProbability();

}
