package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * A percentage stat whose value is a diminishing-returns curve over the units added to it:
 * {@code x / (1 + 1.3x)}. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.data.stat.ProgressiveStat}, which extended
 * {@code PercentageStat} the same way. The platform ships {@link FlatStat} and
 * {@link PercentStat} but has no equivalent of this curve, and {@link Stat#REGISTRY} plus
 * {@code StatDefinition.createStat()} exist so a game can add a subtype.
 *
 * <p><b>Deliberately not registered in {@link Stat#REGISTRY} yet.</b> That registry is not a
 * type-name lookup for config binding - it is what {@code StatDocument.from(stat)} consults to
 * find a stat class's <em>persisted</em> form, and {@code StatDocument.REGISTRY} holds only
 * {@code flat} and {@code percent}. Registering {@code progressive} without a matching
 * {@code ProgressiveStatDocument} therefore leaves {@code getSubclass("progressive")} null and
 * turns a comprehensible "unknown type" error at save time into a
 * {@code NullPointerException} inside the persistence path. The registration and a
 * {@code ProgressiveStatDocument} land together, when the platform's
 * {@code StatDefinitionMixin} can resolve the type from YAML. Until then this class is
 * unreachable from configuration - see {@link ProgressiveStatDefinition}.
 *
 * <p>The stored {@code value} is always derived from {@link #getNumbers()}; it is never an
 * independent input. {@code numbers} starts <em>empty</em> rather than holding a zero, so that
 * {@link #remove(double)} can undo the last {@link #add(double)} exactly and leave the sum at
 * zero. The consequence is that {@code setValue} only sets the starting value: the first
 * {@code add} or {@code remove} recomputes from {@code numbers} and discards it. Declare a
 * progressive stat with {@code defaultValue: 0.0}.
 */
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ProgressiveStat extends PercentStat {

    public static final String TYPE = "progressive";

    private static final double MAX = 1;
    private static final double MULTIPLIER = 1.3;

    /** The individual units the curve is evaluated over. Never contains a synthetic zero. */
    @Getter
    private final List<Double> numbers = new ArrayList<>();

    /**
     * Adds one unit of {@code value} to the curve.
     *
     * <p><b>A non-positive value is silently ignored.</b> The monolith's single
     * {@code sum(float)} used one method for both directions - {@code value < 0} removed a unit
     * and {@code value >= 0} added one - so a mechanical port of {@code sum(-5)} to
     * {@code add(-5)} would be a silent no-op where the monolith removed a unit. To remove one,
     * call {@link #remove(double)} with the absolute value.
     */
    public void add(double value) {
        if (value <= 0) {
            return;
        }
        numbers.add(value);
        recompute();
    }

    /**
     * Removes one unit equal to {@code value}; the sign is ignored, matching the monolith's
     * {@code sum}, which did the same. Matching is by value, not by position, so removing a unit
     * that was never added is a no-op - also the monolith's behaviour, and the reason
     * {@code numbers} starts empty.
     */
    public void remove(double value) {
        numbers.remove(Math.abs(value));
        recompute();
    }

    private void recompute() {
        double sum = 0;
        for (double number : numbers) {
            sum += number;
        }
        setValue(sum == 0 ? 0 : MAX * (sum / (1 + MULTIPLIER * sum)));
    }

    @Override
    public void merge(Stat stat) {
        if (!(stat instanceof ProgressiveStat other)) {
            throw new IllegalStateException("Different stat type");
        }
        if (!other.getName().equals(getName())) {
            throw new IllegalStateException("Different stat");
        }
        // The union of both unit lists, then one curve over the sum: merging two progressive
        // halves of the same curve is not the same as adding their already-curved values.
        numbers.addAll(other.numbers);
        recompute();
    }

    /**
     * Copies the units as well as the value. Recomputing instead would silently zero a stat
     * whose value was set directly through {@code setValue} (which is what
     * {@code ProgressiveStatDefinition.createStat} does) while its {@code numbers} list is
     * still empty.
     */
    @Override
    public Stat copy() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName(getName());
        stat.setDisplayName(getDisplayName());
        stat.setTextureDisplay(getTextureDisplay());
        stat.setValue(getValue());
        stat.numbers.addAll(this.numbers);
        return stat;
    }

}
