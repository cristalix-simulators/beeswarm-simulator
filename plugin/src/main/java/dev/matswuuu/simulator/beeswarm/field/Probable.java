package dev.matswuuu.simulator.beeswarm.field;

/**
 * Something with a non-negative chance of being picked, so a list of them can seed a
 * {@link ProbabilityMap}. Verbatim from the monolith's
 * {@code dev.matswuuu.beeswarm.util.probability.Probable}.
 *
 * <p><b>Nothing in {@code src/main} implements this any more.</b> The monolith's eight callers of
 * {@code ProbabilityMap} all draw through
 * {@link dev.matswuuu.simulator.util.WeightedRandomPicker} now, and none of them reached for the
 * collection constructor — they held a weight map, which the platform's picker also takes. It is
 * kept beside {@link ProbabilityMap} for the same reason that class is: the two are the reference
 * implementation the migration test compares against, and an interface nothing implements cannot be
 * part of that comparison.
 */
public interface Probable {

    double getProbability();

}
