package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.simulator.beeswarm.field.Probable;

/**
 * One ability a <em>bee</em> carries, with the two numbers that are the bee's rather than the
 * ability's: how likely it is to be the one that bee flies out for, and whether only a gifted bee
 * may produce it.
 *
 * <p>The monolith's {@code dev.matswuuu.beeswarm.bee.configuration.BeeAbilityProperties}, which is
 * a two-field record of exactly this — {@code probability} and {@code gifted} — and was the value
 * type of a bee type's {@code abilities} map in {@code beeType.yml}:
 *
 * <pre>{@code
 *     abilities:
 *       buzz-bomb:
 *         probability: 1
 *       inspire:
 *         gifted: true
 *         probability: 0.5
 * }</pre>
 *
 * <h2>Why these two numbers are not on the ability</h2>
 *
 * <p>The monolith's {@code AbilityService.createAbility(name, properties)} did
 * {@code objectMapper.readValue(json, abilityClass)} and then copied {@code probability} and
 * {@code gifted} onto the fresh instance — so every bee owned its own copy of every ability it
 * could produce, identical except for those two fields. This platform has one shared
 * {@link AbstractAbility} per catalogue entry, and the bee-side pair is here instead. The
 * behaviour is the same; what changes is that a buff is not copied per bee, which matters because
 * {@code Stat} is mutable and shared copies are how two bees would end up sharing one another's
 * buff.
 *
 * <h2>{@code beeType.yml} is not ported, so nothing builds these yet</h2>
 *
 * <p>That file is {@code simulator.beeswarm.bee}, still deferred. This record is the shape the
 * slice that ports it will hand to {@link AbilityService#select}, and it is deliberately the
 * <em>whole</em> of that slice's output rather than something this one fills with a placeholder:
 * an {@link AbilityService} wired to a constant list would select from abilities no bee has.
 *
 * @see AbilityService#select
 */
public record AbilitySlot(String abilityName, double probability, boolean gifted) implements Probable {

    /**
     * {@inheritDoc}
     *
     * <p>{@code ProbabilityMap} skips an entry whose weight is not positive, so a zero here means
     * "this bee never produces that ability" without needing a filter — which is what the monolith
     * relied on too, since {@code beeType.yml} gives some entries a probability and omits others
     * entirely (and an omitted {@code double} is {@code 0.0}).
     */
    @Override
    public double getProbability() {
        return probability;
    }
}