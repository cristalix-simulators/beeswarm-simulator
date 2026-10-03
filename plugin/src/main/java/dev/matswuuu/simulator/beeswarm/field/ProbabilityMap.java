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
 * <h2>This class has no production reader, and is kept anyway</h2>
 *
 * <p>It had eight callers outside the field in the monolith — jelly beans, the amulet, the sprout
 * configuration, bee abilities, phenomena, the item modifier reward handler and the sprout summoner —
 * and every one of them now draws through simulator-core's
 * {@link dev.matswuuu.simulator.util.WeightedRandomPicker} instead.
 * {@code FieldService} was the last production reader and it went when {@code field/} was unfrozen,
 * so <b>nothing in {@code src/main} calls this any more.</b>
 *
 * <p>It is <b>not deleted</b>, and the reason is worth stating rather than discovering later:
 * {@code WeightedPickerMigrationTest} uses this class as the <em>reference oracle</em> for the
 * migration, reading its cumulative axis to prove that the new picker assigns an exact boundary
 * point to the same entry it did, and {@code ProbabilityMapTest} is its own unit test. Deleting the
 * class means deleting both, which loses the only executable statement of what the boundary
 * behaviour was before — the comparison the migration was justified by. Keeping it costs a dead
 * class; removing it costs the comparison. If it is ever removed, move it to {@code src/test/java}
 * first so the oracle survives the production reader.
 *
 * <h3>Moving it to {@code commons} is not a file move</h3>
 *
 * <p>{@code commons} compiles at <b>Java 8</b> and {@link #get()} calls
 * {@code RANDOM.nextDouble(0, sum)} — the two-argument {@code nextDouble} is a
 * {@code java.util.RandomGenerator} default method that arrived in <b>Java 17</b>, so that line
 * does not compile there. Either bump {@code commons} to a newer toolchain, or rewrite the draw as
 * {@code sum * RANDOM.nextDouble()}, which is what {@code nextDouble(0, sum)} is defined to be
 * ({@code origin + bound * nextDouble()}, with {@code origin == 0}) and so preserves the
 * distribution exactly.
 *
 * <p>Mind the empty map when you do. The rewrite stops rejecting a zero-width range:
 * {@code nextDouble(0, 0)} throws {@link IllegalArgumentException}, which is what
 * {@link #get()}'s {@code @throws} promises and what {@code ProbabilityMapTest} pins, while
 * {@code 0 * nextDouble()} quietly yields {@code 0.0} and falls through to
 * {@link NavigableMap#higherEntry(Object)} on an empty map. That method <em>returns null</em>
 * rather than throwing, so the failure surfaces one line later as a
 * {@link NullPointerException} from {@code getValue()}. Guard the empty case explicitly rather
 * than letting the exception type change under a caller that catches it.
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
     * @throws IllegalArgumentException if nothing was ever put in. The monolith's code appears to
     *                                  promise a no-such-element failure from {@code higherEntry},
     *                                  but with an empty map {@code sum} is 0, and
     *                                  {@code nextDouble(0, 0)} rejects a zero-width range before
     *                                  the map is ever consulted — so the map's emptiness is caught
     *                                  here, not by a null return from {@code higherEntry}.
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
