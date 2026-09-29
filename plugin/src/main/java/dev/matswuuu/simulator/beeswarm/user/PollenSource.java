package dev.matswuuu.simulator.beeswarm.user;

/**
 * Who asked for the pollen, verbatim from the monolith's {@code dev.matswuuu.beeswarm.user.PollenSource}.
 *
 * <p>It rides on {@link CollectedPollenData} and nothing in Wave 1 reads it: the monolith's
 * {@code ServerBeeGatherHandler} used {@code pollenData.source() != null} as a "the collection
 * actually happened" signal before firing {@code BeeGatherEvent}, and that is the one use worth
 * preserving. The ability sources are all later waves — {@code TOOL} is the net,
 * {@code BEE_ABILITY} is the beam storm, bomb, triangulation, flame, bubble, ice blast and
 * heart wave, and {@code PASSIVE_ABILITY} is walking through a field — but the enum has to carry
 * all four now, because a value that only exists once its feature does is a value nothing can be
 * compiled against.
 *
 * <p>{@link PollenSource#BEE} is load-bearing in {@link PollenManager#collectPollen}: a bee may
 * collect from a block that holds no pollen, and no other source may. See
 * {@link PollenManager#collectPollen} for why.
 */
public enum PollenSource {

    TOOL,
    BEE,
    BEE_ABILITY,
    PASSIVE_ABILITY

}
