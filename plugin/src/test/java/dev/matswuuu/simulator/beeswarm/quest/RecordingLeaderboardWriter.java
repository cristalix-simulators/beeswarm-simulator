package dev.matswuuu.simulator.beeswarm.quest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The {@link LeaderboardWriter} the tests use: it records what was written instead of writing it.
 *
 * <p>Exists because {@link StatisticLeaderboardWriter} is a {@code NoClassDefFoundError} on the
 * {@code :plugin} test classpath by design — {@code ru.cristalix.core:bukkit-api} must not be
 * there — and because a criterion nobody recorded is a board that can never be filled. So the
 * attribution half of the bridge is asserted against a record, which is the only way to assert it
 * at all.
 *
 * <p><b>It is a double, not a stub.</b> A Mockito mock would answer every call with {@code 0} and
 * every {@code verify} would pass on a bridge that wrote nothing; a stub with a fixed return also
 * accepts a criterion name that no board could ever rank. This records the criterion and the
 * amount, and sums by criterion, so a test can say what was written and how much of it — and a
 * mutation that removes one of the two writes a collection makes is visible as a missing half.
 *
 * <p>Not thread-safe. Every test drives the bridge through a direct executor, so the writes happen
 * on the calling thread and the ordering is the order in the source.
 */
public final class RecordingLeaderboardWriter implements LeaderboardWriter {

    private final List<Write> writes = new ArrayList<>();

    @Override
    public void add(UUID playerId, String criterion, double amount) {
        this.writes.add(new Write(playerId, criterion, amount));
    }

    /** Every write, in order. */
    public List<Write> writes() {
        return List.copyOf(this.writes);
    }

    /** The criteria written, in order, with repeats — so a test can count the writes too. */
    public List<String> criteria() {
        return this.writes.stream().map(Write::criterion).toList();
    }

    /**
     * The total written to {@code criterion}, summed. Zero for a criterion that was never written,
     * which is what a test asserting "nothing was attributed" wants.
     */
    public double total(String criterion) {
        return this.writes.stream()
                .filter(write -> write.criterion().equals(criterion))
                .mapToDouble(Write::amount)
                .sum();
    }

    /** The total written to {@code criterion}, in the order the writes happened. */
    public List<Double> amountsFor(String criterion) {
        return this.writes.stream()
                .filter(write -> write.criterion().equals(criterion))
                .map(Write::amount)
                .toList();
    }

    public boolean wrote(String criterion) {
        return this.writes.stream().anyMatch(write -> write.criterion().equals(criterion));
    }

    /** Nothing at all — the shape a rejection produces, and the first thing to assert about it. */
    public boolean isEmpty() {
        return this.writes.isEmpty();
    }

    /** Cleared between phases of a test that reuses one writer. */
    public void clear() {
        this.writes.clear();
    }

    /**
     * The writes grouped by criterion, in first-written order. A convenience for an assertion that
     * wants "exactly these criteria, with these totals" in one comparison.
     */
    public Map<String, Double> totals() {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Write write : this.writes) {
            totals.merge(write.criterion(), write.amount(), Double::sum);
        }
        return totals;
    }

    public record Write(UUID playerId, String criterion, double amount) {
    }

}
