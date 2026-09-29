package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * What one collection takes from a flower, ported from the monolith's
 * {@code dev.matswuuu.beeswarm.user.Calculation}.
 *
 * <p>Everything a caller can vary about a single {@link PollenManager#collectPollen} call: the
 * base amount, per-call stat adjustments, the extra conversion steps, and how much the flower
 * loses. The monolith's version was a Lombok {@code @Data} bean, so it was mutable after
 * construction and every caller wrote {@code new Calculation()} followed by three setters. That
 * is the same four-method {@code with*} shape here, minus the mutation window.
 *
 * <h2>The flower decrease is an AMOUNT, not a stage count</h2>
 *
 * <p><b>This is the one place a mechanical port is silently wrong.</b> The monolith's
 * {@code flowerDecrease} defaulted to {@code 1} and was spent on
 * {@code FlowerBlock.decrease(int layers)}, which retreated the world block by that many
 * <em>block-data stages</em> — the value was always 1, 2 or {@code Integer.MAX_VALUE}, and only
 * ever meant "one growth step".
 *
 * <p>{@link FlowerBlock#decrease(double)} on this platform takes pollen and floors at zero, so
 * {@code 1} would shave a hundredth of a percent off a flower that holds up to
 * {@link FlowerBlock#MAX_VALUE} — a flower that a bee can gather from a hundred thousand times
 * would look untouched. The default is therefore {@link #flowerDecrease} below, which is what
 * "one stage" means after {@code Task 9} replaced block data with a value.
 *
 * <p>{@code Integer.MAX_VALUE} has no literal analogue and does not need one: the callers that
 * spent it — the beam storm, the bomb and the triangulation ability — are later waves, and
 * {@link FlowerBlock#MAX_VALUE} is the honest spelling of "empty this flower".
 *
 * <h2>What a caller sets is added to the player's stat, not multiplied by it</h2>
 *
 * <p>{@link #getStats(String)} mirrors the monolith's
 * {@code statMap.getValue(name) + stats.getOrDefault(name, 0F)}: a per-call adjustment is an
 * <em>additive</em> override layered on the player's own stat for this call only. A caller that
 * wants "instant conversion at 50% regardless of the player's stat" puts
 * {@code 0.5 - playerStat} here, which is awkward enough that in practice the callers all read
 * the player's stat first. The shape is kept because removing it would mean every caller
 * re-deriving the sum, and {@link PollenManager} is the only place that knows how.
 */
@Getter
@Accessors(fluent = true, chain = true)
public final class PollenCalculation {

    /**
     * The default cost of one collection, in pollen: {@link FlowerBlock#increaseStep()}, which is
     * what one of the monolith's three block-data stages is worth once the value is a number.
     *
     * <p>It is a constant rather than a field initialiser so a caller reading the default reads it
     * from one place, and so {@link FlowerBlock#MAX_VALUE} is the ceiling on the whole type.
     */
    public static final double DEFAULT_FLOWER_DECREASE = FlowerBlock.increaseStep();

    /** How much pollen this call is worth, given the flower. The monolith's {@code function}. */
    private final Function<FlowerBlock, Double> function;

    /** Per-call additive stat overrides, by stat name. The monolith's {@code stats}. */
    private final Map<String, Float> stats;

    /**
     * Extra conversion steps, applied in order after {@code INSTANT_<COLOR>_CONVERSION} and before
     * {@code GOO_CONVERSION}. The monolith's {@code instantStats}.
     *
     * <p>The monolith used {@code StatName.INSTANT_BOMB_CONVERSION},
     * {@code INSTANT_FLAME_CONVERSION} and {@code INSTANT_BUBBLE_CONVERSION} here — all later
     * waves' abilities — and {@code Set.of()} everywhere else. All three are in
     * {@link BeeStatNames#allRequired()}, so they will read once their abilities are ported.
     *
     * <p><b>Nothing here is validated, and nothing can be.</b> These are caller-supplied stat
     * names, so {@code StatRegistry} has never seen them and the startup check that covers the six
     * fixed names in {@link PollenManager} says nothing about these. A name that is not registered
     * on the player throws {@link IllegalStateException} from {@code getStatValue} — inside the
     * tick loop, where {@code SafeScheduler.guard} catches it. Adding its stat to {@code stat.yml}
     * and granting it through a {@code StatProvider} is the caller's job, and the deliberate cost
     * of that is a louder failure than the monolith's silent {@code 0}. See {@link PollenManager}
     * for the full argument.
     */
    private final Collection<String> instantStats;

    /** Pollen taken off the flower by this call. See the class comment. */
    private final double flowerDecrease;

    private PollenCalculation(Function<FlowerBlock, Double> function,
                              Map<String, Float> stats,
                              Collection<String> instantStats,
                              double flowerDecrease) {
        this.function = function;
        this.stats = stats;
        this.instantStats = instantStats;
        this.flowerDecrease = flowerDecrease;
    }

    /** The monolith's {@code new Calculation()}: pays nothing and takes nothing. */
    public PollenCalculation() {
        this(_ -> 0D, Map.of(), List.of(), DEFAULT_FLOWER_DECREASE);
    }

    /**
     * The common case: a fixed amount, no stat overrides, no extra conversion steps. The monolith
     * built this inline in {@code PollenManager.collectPollen(user, flower, source, collected)}.
     *
     * @param collected the pollen this call is worth before {@code POLLEN} and the colour stat
     */
    public static PollenCalculation fixed(double collected) {
        return new PollenCalculation(_ -> collected, Map.of(), List.of(), DEFAULT_FLOWER_DECREASE);
    }

    public PollenCalculation withFunction(Function<FlowerBlock, Double> function) {
        return new PollenCalculation(function, this.stats, this.instantStats, this.flowerDecrease);
    }

    public PollenCalculation withStats(Map<String, Float> stats) {
        return new PollenCalculation(this.function, Map.copyOf(stats), this.instantStats,
                this.flowerDecrease);
    }

    public PollenCalculation withInstantStats(Collection<String> instantStats) {
        return new PollenCalculation(this.function, this.stats, List.copyOf(instantStats),
                this.flowerDecrease);
    }

    public PollenCalculation withInstantStats(String... instantStats) {
        return withInstantStats(List.of(instantStats));
    }

    public PollenCalculation withFlowerDecrease(double flowerDecrease) {
        return new PollenCalculation(this.function, this.stats, this.instantStats, flowerDecrease);
    }

    /** The player's stat for {@code statName} with this call's override added, read bare. */
    public double getStats(String statName, double playerValue) {
        return playerValue + this.stats.getOrDefault(statName, 0F);
    }

}
