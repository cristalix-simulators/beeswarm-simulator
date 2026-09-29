package dev.matswuuu.simulator.beeswarm.util;

import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import lombok.experimental.UtilityClass;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * The bee level curve and the speed it buys. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.util.BeeUtil}, and <b>only the self-contained half of it</b>:
 * {@link #MAX_LEVEL}, {@link #BOND_PER_LEVEL}, {@link #getBeeLevel(long)} and
 * {@link #getSpeed(int, boolean)}.
 *
 * <h2>Why this exists: the 8-11% that was being thrown away</h2>
 *
 * <p>{@link EntityBee#getLevel()} and {@link EntityBee#getSpeed()} are abstract on this port,
 * because in the monolith they were {@code default} methods over this class and there was nothing
 * to call. Until something implements them, every bee moves at
 * {@link EntityBee#DEFAULT_SPEED} and nothing fails to compile, nothing fails a test, and the game
 * is quietly 8-11% poorer. Measured on the shipped formula:
 *
 * <pre>{@code
 *   DEFAULT_SPEED                       0.04000000   step 0.54000000
 *   level 44, not gifted   0.04+44/900  0.08888888   step 0.58888888   +9.05%
 *   level 44, gifted       0.04+44/700  0.10285714   step 0.60285714  +11.64%
 * }</pre>
 *
 * <p>The step is {@code speed + SPEED_MULTIPLIER} and the {@code 0.5} is in
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController}, so the percentage
 * above is the whole of the income difference: every cadence-sensitive behaviour is
 * {@code rate x t x step}, so a slower step is proportionally less travel, proportionally fewer
 * arrivals, and proportionally less honey and pollen.
 *
 * <h2>The curve is the monolith's, verbatim, including its overflow</h2>
 *
 * <p>{@code base 10, factor 2.7}, level {@code i} at {@code round(10 * 2.7^(i-1))} bond, which is
 * 0, 10, 27, 73, 197 ... and overflows to {@link Long#MAX_VALUE} at level 44 because
 * {@code 10 * 2.7^42} is about 1.3e19. {@code Math.round} saturates rather than wrapping, so the last
 * key is a real {@code Long.MAX_VALUE} and {@link #getBeeLevel(long)} never returns short of
 * {@link #MAX_LEVEL}. That is not a bug to repair: it is why a bond past the last threshold still
 * reads as the maximum level, and the alternative - a bee at level 43 forever - is a worse failure
 * than a saturating key.
 *
 * <h2>What is not here</h2>
 *
 * <p>{@code getNextBond}, the {@code getAmount}/{@code getGather}/{@code getProduction}/
 * {@code getDamage} family, and the {@code BeeList} aggregates. All of them take a
 * {@code BeeTypeData}, which comes from the monolith's {@code bee/beeType.yml} - a config that is
 * Task 13's, not this task's. The four members here need only a {@code long} and a {@code boolean},
 * which is why they can land before it. Nothing in this class changes when the bee types do.
 *
 * @see dev.matswuuu.simulator.beeswarm.bee.ServerBee for the {@link EntityBee} that calls this
 */
@UtilityClass
public class BeeUtil {

    /** The level curve's ceiling. The monolith's literal, and the size of {@link #BOND_PER_LEVEL}. */
    public static final int MAX_LEVEL = 44;

    /**
     * Bond needed to reach each level, ascending, keyed by the bond value.
     *
     * <p><b>Unmodifiable on purpose.</b> The monolith's is a bare {@code public static final
     * TreeMap}, which is a mutable map behind a final reference - anything can {@code put} into it
     * and silently change every bee's level for the rest of the process. Nothing writes to it here,
     * so the only honest thing is to close it.
     */
    public static final NavigableMap<Long, Integer> BOND_PER_LEVEL = buildBondPerLevel();

    private static NavigableMap<Long, Integer> buildBondPerLevel() {
        TreeMap<Long, Integer> levels = new TreeMap<>();
        levels.put(0L, 1);

        double base = 10D;
        double factor = 2.7;
        for (int i = 1; i < MAX_LEVEL; i++) {
            double bond = base * Math.pow(factor, i - 1);
            bond = Math.round(bond);
            bond = bond < 0 ? Long.MAX_VALUE : bond;
            levels.put((long) bond, i + 1);
        }
        return Collections.unmodifiableNavigableMap(levels);
    }

    /**
     * The level {@code bond} has earned: the highest level whose threshold it has reached.
     *
     * <p>A negative bond has no entry at or below it and answers {@link #MAX_LEVEL}, which is also
     * what the saturating last key answers for an enormous one. {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee}
     * clamps a negative bond to {@link Long#MAX_VALUE} first, exactly as the monolith's {@code Bee}
     * did, so the two spellings of "off the end of the curve" agree.
     */
    public int getBeeLevel(long bond) {
        var entry = BOND_PER_LEVEL.floorEntry(bond);
        return entry == null ? MAX_LEVEL : entry.getValue();
    }

    /**
     * Blocks per step, before {@code SPEED_MULTIPLIER} is added by
     * {@link dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController#getPosition}.
     *
     * <p>Verbatim: {@code DEFAULT_SPEED + level / (gifted ? 700 : 900)}. A gifted bee is faster,
     * which is the whole of what gifting buys a bee that can fly.
     */
    public float getSpeed(int level, boolean gifted) {
        return EntityBee.DEFAULT_SPEED + level / (gifted ? 700F : 900F);
    }

}
