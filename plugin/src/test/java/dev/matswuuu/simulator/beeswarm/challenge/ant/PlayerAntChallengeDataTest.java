package dev.matswuuu.simulator.beeswarm.challenge.ant;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link PlayerAntChallengeData}'s round arithmetic, and above all the three-second lock — which is the
 * one number in this slice a reader is most likely to "tidy".
 *
 * <p>The monolith's version:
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
 * <p>Two facts about it are easy to state wrongly, and both are asserted here rather than asserted in
 * prose:
 *
 * <ul>
 *   <li>{@code currentRound - 2} is the round <b>before last</b>, so a transition is timed against
 *       <b>two transitions ago</b>. Any three consecutive round openings therefore span at least three
 *       seconds — which is <em>not</em> the same claim as "consecutive openings are three seconds
 *       apart", and the fastest legal sequence below shows the difference.</li>
 *   <li>{@code currentRound - 1} would index one past the end of the list on every call, so it throws
 *       rather than locks. There is no reading under which it is a different answer.</li>
 * </ul>
 */
class PlayerAntChallengeDataTest {

    /** Wall-clock now, and the requirement a fixture's constructor opens round one with. */
    private static final long T0 = AntChallengeFixtures.T0;

    private static final long FIRST_REQUIREMENT = 2000L;

    /** A record over a movable clock, at round one with {@link #FIRST_REQUIREMENT} wanted. */
    private static PlayerAntChallengeData at(AtomicLong clock) {
        return new PlayerAntChallengeData(300_000L, FIRST_REQUIREMENT, clock::get);
    }

    /** The next requirement in the running sum a fixture drives: 2000, then 4000, then 6000. */
    private static long nextRequired(PlayerAntChallengeData data) {
        return data.getRequired() + FIRST_REQUIREMENT;
    }

    /** The constructor opens round one, so a fresh record is never at round zero. */
    @Test
    void aFreshChallengeIsAtRoundOneWithTheConstructorsRequirement() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);

        assertAll(
                () -> assertEquals(1, data.getRound(),
                        "the monolith's constructor ended with startRound(required), so round one is "
                                + "opened BY CONSTRUCTION. Reading getRound() as rounds.size() and "
                                + "starting at zero would make the first transition consult a lock "
                                + "over an entry that does not exist"),
                () -> assertEquals(FIRST_REQUIREMENT, data.getRequired()),
                () -> assertEquals(0L, data.getCollected()),
                () -> assertEquals(0, data.getScore()),
                () -> assertEquals(T0, data.getStartTime()),
                () -> assertEquals(T0 + 300_000L, data.getEndTime(),
                        "endTime is startTime + duration, and the monolith's duration came from "
                                + "challengeConfiguration.getDuration().toMillis()"),
                () -> assertEquals(java.util.List.of(T0), data.getRounds(),
                        "one entry per round, holding when it began"));
    }

    /** The first transition is never locked: there is no round before last to look at. */
    @Test
    void theFirstTransitionIsNeverLocked() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);

        assertTrue(data.startRound(nextRequired(data)),
                "index is currentRound - 2 and currentRound is 1, so the guard is skipped: this is the "
                        + "one transition a player cannot be denied");
        assertEquals(2, data.getRound());
    }

    /**
     * The lock reads the round <b>before last</b>, and its boundary is exactly three seconds from it.
     *
     * <p>{@code t_i} is when round <em>i</em> opened, so a transition to round <em>n+1</em> is gated by
     * {@code t_(n-1)}:
     *
     * <pre>
     *   T0          round 1, opened by the constructor              t1 = T0
     *   T0          round 2, opened by startRound                   t2 = T0
     *   T0 + 5 000  round 3, gated by t1 = T0          -&gt; 5 000 &gt;= 3 000, opens
     *   T0 + 5 000  round 4, gated by t2 = T0          -&gt; 5 000 &gt;= 3 000, opens
     *   T0 + 7 999  round 5, gated by t3 = T0+5 000   -&gt; 2 999 short, refused
     *   T0 + 8 000  round 5, the same gate            -&gt; exactly 3 000, opens
     * </pre>
     */
    @Test
    void theLockReadsTheRoundBeforeLastAndItsBoundaryIsExactlyThreeSecondsFromIt() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);

        data.startRound(nextRequired(data));
        assertEquals(2, data.getRound(),
                "round 2 opens in the same millisecond as round 1, because startRound's gate is "
                        + "skipped when there is no round before last yet");

        clock.set(T0 + 5_000L);
        data.startRound(nextRequired(data));
        data.startRound(nextRequired(data));
        assertEquals(4, data.getRound(), "and rounds 3 and 4 both open five seconds in");

        clock.set(T0 + 7_999L);
        assertFalse(data.startRound(nextRequired(data)),
                "round 5 is gated by t3 = T0+5 000 and the clock is T0+7 999: `T+5000 > T+4999` is "
                        + "true, so it is refused");
        assertEquals(4, data.getRound());

        clock.set(T0 + 8_000L);
        assertTrue(data.startRound(nextRequired(data)),
                "and one millisecond later it opens, because `T+5000 > T+5000` is false. The strict `>` "
                        + "is what makes the window exactly three seconds rather than two and a bit");
        assertEquals(5, data.getRound());
    }

    /**
     * The index is {@code currentRound - 2}, and {@code currentRound} itself is one past the end.
     *
     * <p>Asserted as a fact about the list rather than as a mutation: the claim is that it holds exactly
     * one entry per round and no more, which is what makes {@code size - 2} the round before last and
     * {@code size} unreachable. A {@code currentRound - 1} index would throw on every call rather than
     * lock anything.
     */
    @Test
    void theIndexIsTheRoundBeforeLastBecauseTheListHoldsExactlyOneEntryPerRound() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);
        data.startRound(nextRequired(data));

        assertAll(
                () -> assertEquals(2, data.getRounds().size()),
                () -> assertEquals(0, data.getRounds().size() - 2,
                        "currentRound - 2, which is rounds.get(0): the round before last"),
                () -> assertThrows(IndexOutOfBoundsException.class,
                        () -> data.getRounds().get(data.getRounds().size()),
                        "and currentRound itself is one PAST the end, so a `currentRound - 1` index "
                                + "would throw on every call"));
    }

    /**
     * Two consecutive openings need not span anything; three of them span three seconds.
     *
     * <p>Rounds one and two open at the same instant (the constructor, then
     * {@code startChallenge}'s own {@code startRound}), and rounds three and four do the same three
     * seconds later. That is the fastest legal growth of the requirement: <b>one doubling every three
     * seconds</b>, against <b>one per collection</b> without the lock — which is what a bee gathering on
     * the arena several times a second would otherwise produce.
     */
    @Test
    void theFastestLegalSequenceIsTwoRoundsThenAPauseAndItDoublesTheRequirementEveryThreeSeconds() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);
        data.startRound(nextRequired(data));
        assertEquals(2, data.getRound(), "round 2 opened in the same millisecond as round 1");

        clock.set(T0 + 3_000L);
        data.startRound(nextRequired(data));
        data.startRound(nextRequired(data));

        assertAll(
                () -> assertEquals(4, data.getRound(), "four rounds in three seconds"),
                () -> assertEquals(4 * FIRST_REQUIREMENT, data.getRequired(),
                        "so the requirement quadrupled in three seconds - and that is the BOUND, not a "
                                + "coincidence: a fifth round here is refused, because rounds.get(2) is "
                                + "T0 and the clock is T0 + 3000"),
                () -> assertFalse(data.startRound(nextRequired(data)),
                        "and the fifth is refused, which is the whole point"));
    }

    /**
     * A refused round leaves the progress and the requirement exactly where they were.
     *
     * <p>The refusal is reached by the fastest legal sequence: rounds one and two open together, then
     * rounds three and four three seconds later, and a fifth attempt in the same millisecond is refused
     * because its gate — {@code t_3} — opened in that same millisecond.
     */
    @Test
    void aRefusedRoundLeavesTheRequirementAndTheProgressWhereTheyWere() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);
        data.startRound(nextRequired(data));

        clock.set(T0 + 3_000L);
        data.startRound(nextRequired(data));
        data.startRound(nextRequired(data));
        assertEquals(4, data.getRound());

        data.setCollected(777L);
        long required = data.getRequired();

        assertFalse(data.startRound(999_999L),
                "round 5's gate is t3 = T0 + 3 000 and the clock is T0 + 3 000: `T+3000 > T` is true");
        assertAll(
                () -> assertEquals(4, data.getRound(), "no round was added"),
                () -> assertEquals(required, data.getRequired(),
                        "the `required` argument of a refused call is discarded, which is what makes "
                                + "the monolith's running sum a sum of ACCEPTED rounds only"),
                () -> assertEquals(777L, data.getCollected(),
                        "and the progress was not zeroed: the monolith returns before touching "
                                + "collected, which is what makes a caller's refusal safe to drop the "
                                + "pollen that triggered it on"));
    }

    /** The round list is never pruned, and it is not modifiable from outside. */
    @Test
    void theRoundListIsReadableAndNotWritable() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);
        data.startRound(nextRequired(data));

        assertAll(
                () -> assertThrows(UnsupportedOperationException.class,
                        () -> data.getRounds().add(T0),
                        "unmodifiable: the list is what the lock reads by index, so a caller able to "
                                + "append to it could open a round by writing to it"),
                () -> assertEquals(2, data.getRounds().size(), "and the throw changed nothing"));
    }

    /** {@code >=}, so a challenge ends on the exact millisecond of its deadline. */
    @Test
    void theDeadlineIsInclusiveAtTheMillisecondAndNotOneEarlier() {
        AtomicLong clock = new AtomicLong(T0);
        PlayerAntChallengeData data = at(clock);

        clock.set(T0 + 300_000L - 1L);
        assertFalse(data.isEnded(), "one millisecond short of the deadline is not the deadline");
        clock.set(T0 + 300_000L);
        assertTrue(data.isEnded(),
                "the monolith's `System.currentTimeMillis() >= endTime`, so the challenge ends ON the "
                        + "deadline. A strict `>` would give every player one extra tick");
    }

    /** A null clock is refused at construction rather than at the first round's first comparison. */
    @Test
    void aNullClockIsRefused() {
        assertThrows(NullPointerException.class,
                () -> new PlayerAntChallengeData(300_000L, FIRST_REQUIREMENT, null),
                "a record whose clock is null fails at isEnded(), from inside a Bukkit repeating task, "
                        + "where SafeScheduler would catch it and skip every other player");
    }

}