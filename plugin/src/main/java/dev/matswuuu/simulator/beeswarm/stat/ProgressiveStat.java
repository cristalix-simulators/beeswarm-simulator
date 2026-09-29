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

    static {
        // Stat.REGISTRY is what StatDocument.from() consults to find the persisted form of a
        // stat class, so this must be in place before a ProgressiveStat is ever stored. A static
        // initialiser guarantees it the moment this class is first touched, which is strictly
        // earlier than any config binding or player load.
        Stat.REGISTRY.registerSubtype(TYPE, ProgressiveStat.class);
    }

    /** The individual units the curve is evaluated over. Never contains a synthetic zero. */
    @Getter
    private final List<Double> numbers = new ArrayList<>();

    public void add(double value) {
        if (value <= 0) {
            return;
        }
        numbers.add(value);
        recompute();
    }

    /**
     * Removes one unit equal to {@code value}. Matching is by value, not by position, so
     * removing a unit that was never added is a no-op - the monolith's behaviour, and the reason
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
