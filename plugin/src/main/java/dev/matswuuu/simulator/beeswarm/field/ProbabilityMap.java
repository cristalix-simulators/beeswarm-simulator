package dev.matswuuu.simulator.beeswarm.field;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Random;
import java.util.TreeMap;

/**
 * A weighted picker, ported from the monolith's
 * {@code dev.matswuuu.beeswarm.util.probability.ProbabilityMap}.
 *
 * <p>Entries are laid out on a cumulative-weight axis in a {@link TreeMap} keyed by the running
 * total, and {@link #get()} draws {@code uniform[0, sum)} and takes the last key at or below the
 * draw. That is a prefix-sum layout, and it is why the monolith could not key the map by its
 * entries: the key <em>is</em> the cumulative weight, not the weight itself.
 *
 * <p>Only {@link #get()} is ported. The monolith's {@code get(long)} rescaled by
 * {@code amount / (100 / key)} — which divides by the cumulative weight, not the weight, and so is
 * not the operation its comment described — and {@code get(int, T)} was its companion. Neither had
 * a caller outside this class in the monolith; the rarity and ability pickers that would have used
 * them all call {@code get()}. They are left out rather than copied, and whichever later wave
 * needs a weighted pick should re-derive it.
 *
 * <h2>Lives in {@code field} for now</h2>
 *
 * <p>The monolith's copy sat in {@code beeswarm-constants} and had eight callers outside the field:
 * jelly beans, the amulet, the sprout configuration, bee abilities, phenomena, the item modifier
 * reward handler and the sprout summoner. They are all later waves, and the first one to need this
 * from outside this package should move it to {@code commons}, the Bukkit-free module it belongs
 * in. Do not add a second copy.
 *
 * @param <T> what is being picked
 */
public class ProbabilityMap<T> {

    /**
     * Shared, unlike the monolith's {@code new Random()} per draw. {@link Random} is thread-safe,
     * and one instance does not change the distribution — only how often two draws in the same
     * nanosecond can collide.
     */
    private static final Random RANDOM = new Random();

    private final NavigableMap<Double, T> objects = new TreeMap<>();
    private double sum;

    public ProbabilityMap() {
    }

    /**
     * Seeds from a list of self-weighting entries. The cast is the monolith's and is as unchecked
     * there: it assumes every {@link Probable} in the collection is a {@code T}, which the
     * collection's own type argument is there to say but cannot.
     */
    @SuppressWarnings("unchecked")
    public ProbabilityMap(Collection<? extends Probable> entries) {
        for (Probable entry : entries) {
            double probability = entry.getProbability();
            if (probability > 0) {
                objects.put(sum, (T) entry);
                sum += probability;
            }
        }
    }

    /** Entries with a weight of zero or less are skipped, so a {@code 0} weight means "never". */
    public ProbabilityMap(Map<T, Double> weights) {
        for (Map.Entry<T, Double> entry : weights.entrySet()) {
            double probability = entry.getValue();
            if (probability > 0) {
                objects.put(sum, entry.getKey());
                sum += probability;
            }
        }
    }

    /**
     * One weighted draw.
     *
     * <p>A draw below the first key — which {@code nextDouble(0, sum)} can produce when
     * {@code sum} is not exactly representable — returns the first entry rather than throwing,
     * as the monolith's {@code headMap(index).isEmpty()} branch did.
     *
     * @throws IllegalArgumentException if nothing was ever put in. Not the {@code higherEntry}
     *                                  no-such-element the monolith's code appears to promise: with
     *                                  an empty map {@code sum} is 0, and
     *                                  {@code nextDouble(0, 0)} rejects a zero-width range before
     *                                  the map is ever consulted.
     */
    public T get() {
        double index = RANDOM.nextDouble(0, sum);
        NavigableMap<Double, T> view = objects.headMap(index, true);
        if (view.isEmpty()) {
            return objects.higherEntry(0D).getValue();
        }
        return view.get(view.lastKey());
    }

    public int size() {
        return objects.size();
    }

    /** The cumulative weights, keyed by total. Exposed so a caller can see what a draw ranges over. */
    public NavigableMap<Double, T> getObjects() {
        return objects;
    }

    /** The total weight, which is the upper bound of a draw. */
    public double getSum() {
        return sum;
    }

    /**
     * The monolith's builder, kept for the later reward and phenomenon lists that build their maps
     * through it.
     */
    public static final class Builder<T> {

        private final Map<T, Double> objects = new HashMap<>();

        public Builder<T> put(double probability, T object) {
            objects.put(object, probability);
            return this;
        }

        public ProbabilityMap<T> build() {
            return new ProbabilityMap<>(objects);
        }

    }

}
