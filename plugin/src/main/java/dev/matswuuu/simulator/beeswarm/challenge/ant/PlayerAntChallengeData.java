package dev.matswuuu.simulator.beeswarm.challenge.ant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * One player's ant challenge in progress: when it began, when it ends, which rounds it has run, and
 * the two counters the client and the reward table read. The monolith's
 * {@code dev.matswuuu.beeswarm.structure.antaccessor.PlayerAntChallengeData}.
 *
 * <h2>The three-second lock is the whole of {@link #startRound}, and it is easy to lose</h2>
 *
 * <pre>{@code
 *     public boolean startRound(long required) {
 *         var currentRound = getRound();
 *         var index = currentRound - 2;
 *         if (index >= 0) {
 *             var time = rounds.get(index);
 *             if (time > System.currentTimeMillis() - 3_000) return false;
 *         }
 *         this.collected = 0;
 *         this.required = required;
 *         rounds.add(System.currentTimeMillis());
 *         return true;
 *     }
 * }</pre>
 *
 * <p>Three readings, all load-bearing:
 *
 * <ul>
 *   <li><b>The index is {@code currentRound - 2}, and that is the round <em>before last</em>.</b> Not
 *       {@code currentRound - 1}, which would be the round that just opened. So a transition is timed
 *       against <b>two transitions ago</b>, which means <b>any three consecutive round openings span
 *       at least three seconds</b> — not that consecutive openings are three seconds apart. The two
 *       readings differ, and the difference is not academic: {@code currentRound - 1} would index one
 *       past the end of the list on every call, so it throws {@link IndexOutOfBoundsException} instead
 *       of locking anything.</li>
 *   <li><b>What the lock is for, stated from the growth it bounds.</b> The requirement grows by
 *       {@link dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig#getRequirementPerRound()}
 *       on every accepted transition, and a transition happens the moment a collection fills the round
 *       it was in. Bees gathering on the arena bank pollen several times a second, so <b>without the
 *       lock the requirement would double once per collection</b>. With it, the fastest legal sequence
 *       — two rounds opening together, then the next pair three seconds later — doubles the
 *       requirement once every three seconds. That is the whole of the rule.</li>
 *   <li><b>The comparison is {@code >} against {@code now - 3000},</b> so a round that started
 *       exactly three seconds ago is <em>not</em> refused — {@code time > now - 3000} is false when
 *       they are equal — while 2.999 s is. Verbatim either way; the boundary is a millisecond wide
 *       and {@code PlayerAntChallengeDataTest} asserts both sides of it.</li>
 * </ul>
 *
 * <p><b>It reads the round list, not a "last round" field</b>, so the list must keep one entry per
 * round and never be pruned. Nothing here prunes it; a five-minute challenge is a hundred entries.
 *
 * <h2>A refused round still zeroed nothing, which is why the caller tests the answer</h2>
 *
 * <p>The method returns {@code false} <em>before</em> touching {@link #collected} or
 * {@link #required}, so a locked-out collection is dropped rather than banked — the monolith's
 * listener threw the pollen away on that path, and it does here too. The caller is
 * {@link AntChallengeService#collectPollen(BeeSwarmPlayer, double)}, which starts the next round only
 * when this returns {@code true}.
 *
 * <h2>Two of the monolith's seven members are gone</h2>
 *
 * <p>{@code Collection<EnemyMob> ants} and {@code Lawnmower lawnmower}. Both were written by the two
 * unported paths — the mob spawn listener and the lawnmower task — and both are read by unported
 * paths, so a field with either would be a slot nothing fills and something nothing asks. They
 * belong with the ant entity family, and this class's javadoc is where that is recorded so the next
 * slice finds it rather than assuming the data was never there. The monolith's {@code @Data} gave
 * every one of the seven a public setter; the four that survive are written through
 * {@link #startRound}, {@link #setCollected(long)} and {@link #setScore(int)}, so nothing else can
 * reach them.
 *
 * <h2>The clock is injected, and that is the only difference in the arithmetic</h2>
 *
 * <p>The monolith read {@code System.currentTimeMillis()} at five places in this class. All five are
 * one {@link LongSupplier} here, for the reason {@code SproutService} and {@code BssEffectService}
 * inject one: {@link #startRound}'s three-second lock and {@link #isEnded()} are both untestable
 * against a wall clock, and a test that waits out three real seconds is a test suite that takes
 * three real seconds.
 */
public class PlayerAntChallengeData {

    /** Wall-clock now at construction. See the class comment for why it is a field and not a call. */
    private final long startTime;

    /** Wall-clock now at which the challenge gives up. {@code startTime + duration}. */
    private final long endTime;

    /** One entry per round started, holding when that round began. Never pruned. */
    private final List<Long> rounds = new ArrayList<>();

    /** Ants killed this run, which is also the reward table's band. Zero unless mobs exist. */
    private int score;

    /** Pollen banked toward the current round. Reset by every accepted {@link #startRound}. */
    private long collected;

    /** What the current round wants. Reset by every accepted {@link #startRound}. */
    private long required;

    private final LongSupplier clock;

    /**
     * @param duration how long the challenge runs, in milliseconds — the monolith's
     *                 {@code challengeConfiguration.getDuration().toMillis()}
     * @param required what round one wants, which is the same number every challenge starts at
     * @param clock    wall-clock millis; see the class comment
     */
    public PlayerAntChallengeData(long duration, long required, LongSupplier clock) {
        this.clock = java.util.Objects.requireNonNull(clock, "clock");
        this.startTime = clock.getAsLong();
        this.endTime = this.startTime + duration;
        // The monolith's constructor ended with `startRound(required)`, so round one is opened by
        // construction and a fresh challenge is at round 1 with an empty rounds list - not at round
        // 0. That is what makes the `index >= 0` guard in startRound skip the lock on the very
        // first transition: there is no round before last to look at yet.
        startRound(required);
    }

    /**
     * Whether the challenge's clock has run out.
     *
     * <p>{@code >=} and not {@code >}, so a challenge ends on the exact millisecond of its deadline
     * rather than one tick later. The monolith's comparison, unchanged.
     *
     * <p>This is the first of the three conditions
     * {@link AntChallengeService#tick()} checks to drop a player, and it is checked first so a
     * player who is both out of time and out of the arena is dropped for the reason that needs no
     * Bukkit read.
     */
    public boolean isEnded() {
        return this.clock.getAsLong() >= this.endTime;
    }

    /**
     * Opens the next round, and answers whether it opened one.
     *
     * <p>The monolith's {@code startRound}, whole — see the class comment for the three-second lock's
     * index arithmetic and its boundary. A {@code false} answer has changed nothing, which is what
     * makes it safe for a caller to drop the pollen that triggered it.
     *
     * @param required what the new round wants. The monolith's listener passed
     *                 {@code this.required + requirementPerRound}, so the requirement is a running
     *                 sum and not a constant
     * @return whether a round was opened
     */
    public boolean startRound(long required) {
        int currentRound = getRound();
        int index = currentRound - 2;
        if (index >= 0) {
            long time = this.rounds.get(index);
            if (time > this.clock.getAsLong() - 3_000L) {
                return false;
            }
        }
        this.collected = 0L;
        this.required = required;
        this.rounds.add(this.clock.getAsLong());
        return true;
    }

    /**
     * How many rounds have been opened, which is {@link #rounds}' size.
     *
     * <p>Never zero: the constructor opens round one.
     */
    public int getRound() {
        return this.rounds.size();
    }

    /**
     * When each round began, oldest first.
     *
     * <p>Unmodifiable, and a fresh view each call, so a caller walking the list to work out when a
     * challenge started cannot append to it. The list itself is private and grows only in
     * {@link #startRound}.
     */
    public List<Long> getRounds() {
        return Collections.unmodifiableList(this.rounds);
    }

    /** When the challenge began. Read by nothing today; it is the start of the record. */
    public long getStartTime() {
        return this.startTime;
    }

    /** When the challenge ends, whatever happens in between. Read by nothing today. */
    public long getEndTime() {
        return this.endTime;
    }

    /** Ants killed this run. Written only by the unported defeat listener; see the class comment. */
    public int getScore() {
        return this.score;
    }

    /** One more kill. See {@link #getScore()} for who calls this. */
    public void setScore(int score) {
        this.score = score;
    }

    /** Pollen banked toward the current round. */
    public long getCollected() {
        return this.collected;
    }

    /**
     * Overwrites the round's progress.
     *
     * <p>The monolith's listener computed the sum as a {@code double} and narrowed it here, and the
     * narrowing is the caller's: this is a setter, exactly as it was there.
     */
    public void setCollected(long collected) {
        this.collected = collected;
    }

    /** What the current round wants. */
    public long getRequired() {
        return this.required;
    }

    @Override
    public String toString() {
        return "PlayerAntChallengeData[round=" + getRound() + ", collected=" + collected
                + ", required=" + required + ", score=" + score + "]";
    }

}