package dev.matswuuu.simulator.beeswarm.celebration;

import dev.matswuuu.simulator.beeswarm.celebration.configuration.EasterCelebrationConfiguration;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The celebration sweep, and every branch of the monolith's {@code updateCelebrations()}.
 *
 * <p><b>Why the clock is a seam, in the test's own terms.</b> The shipped window is
 * {@code 2025-04-19} to {@code 2025-05-04} and it is in the past, so a sweep driven by
 * {@link LocalDate#now()} could only ever reach the "no transition" branch — every start, every end
 * and the boot-inside-the-window case would be unreachable and this file would be six assertions that
 * all pass because nothing happened. Handing the service a date makes every one of them reachable,
 * and {@link #theShippedWindowIsInThePastAndThatIsWhyThisFileInjectsADate()} pins the fact that
 * keeps it honest.
 */
class CelebrationServiceTest {

    // The monolith's own numbers. Named so the assertions below read as the shipped config rather
    // than as arbitrary constants, and so a change to celebration.yml has to be made in two places
    // deliberately rather than one silently.
    private static final LocalDate START = LocalDate.of(2025, 4, 19);
    private static final LocalDate END = LocalDate.of(2025, 5, 4);

    /** A celebration over {@link #START}..{@link #END}, exactly as the shipped file declares it. */
    private static EasterCelebrationConfiguration easter() {
        EasterCelebrationConfiguration celebration = new EasterCelebrationConfiguration();
        celebration.setName("easter");
        celebration.setStartDate(START);
        celebration.setEndDate(END);
        return celebration;
    }

    /**
     * A service over one celebration, with the two seams and the date recorded rather than fired.
     *
     * <p>The seams are recorded rather than mocked so the assertions can talk about <em>order</em>
     * — which the monolith's body is particular about — as well as about which ones fired.
     */
    private static final class Harness {
        private final List<String> started = new ArrayList<>();
        private final List<String> ended = new ArrayList<>();
        private final AtomicReference<LocalDate> today =
                new AtomicReference<>(LocalDate.of(2025, 5, 1));
        private final CelebrationService service;

        Harness(Celebration... celebrations) {
            this.service = new CelebrationService(List.of(celebrations),
                    celebration -> this.started.add(celebration.getName()),
                    celebration -> this.ended.add(celebration.getName()),
                    this.today::get);
        }

        /** Moves the clock. The sweep is otherwise a pure function of the date. */
        void on(LocalDate date) {
            this.today.set(date);
        }

        int sweep() {
            return this.service.updateCelebrations();
        }

        /** {@code start..end} for the whole window inclusive, plus the day after each end. */
        List<String> trace() {
            List<String> trace = new ArrayList<>();
            for (LocalDate date = START.minusDays(1); !date.isAfter(END.plusDays(2)); date = date.plusDays(1)) {
                on(date);
                int transitions = sweep();
                trace.add(date + " -> " + transitions
                        + (transitions > 0 ? " " + started + ended : ""));
                started.clear();
                ended.clear();
            }
            return trace;
        }
    }

    @Nested
    class TheDateWindow {

        /**
         * <b>THE SHAPE OF THE WHOLE FAMILY, in one assertion.</b>
         *
         * <p>The monolith's two comparisons are both strict, so start is exclusive and end is
         * inclusive: nothing on {@code startDate}, one start on the day after, one end on the day
         * after {@code endDate}, and nothing either side. The window is therefore
         * {@code [start + 1, end + 1)} — fifteen days for the shipped pair.
         *
         * <p>Pinned as a whole trace rather than as four separate cases because the interesting
         * property is the <em>sequence</em>: a test that asserted only "starts once" and "ends once"
         * would pass against a service that started on {@code startDate} and ended on {@code endDate}
         * instead, which is the natural "fix" somebody would make to this code.
         */
        @Test
        void startsTheDayAfterStartDateAndEndsTheDayAfterEndDate() {
            Harness harness = new Harness(easter());

            assertEquals(List.of(
                    // Three days of nothing before the window opens.
                    "2025-04-18 -> 0",
                    "2025-04-19 -> 0",
                    // THE START DAY ITSELF IS INCLUSIVE-EXCLUSIVE: startDate.isBefore(today) is
                    // false when the two are the same day, so the bunnies do NOT appear on it.
                    "2025-04-20 -> 1 [easter][]",
                    // One start, and no end, on each of the fourteen following days.
                    "2025-04-21 -> 0",
                    "2025-04-22 -> 0",
                    "2025-04-23 -> 0",
                    "2025-04-24 -> 0",
                    "2025-04-25 -> 0",
                    "2025-04-26 -> 0",
                    "2025-04-27 -> 0",
                    "2025-04-28 -> 0",
                    "2025-04-29 -> 0",
                    "2025-04-30 -> 0",
                    "2025-05-01 -> 0",
                    "2025-05-02 -> 0",
                    "2025-05-03 -> 0",
                    // THE END DAY IS INCLUSIVE: endDate.isBefore(today) is false when the two are
                    // the same day, so the bunnies are still up and nothing is swept.
                    "2025-05-04 -> 0",
                    // And the day after it is the first day the celebration is not up.
                    "2025-05-05 -> 1 [][easter]",
                    "2025-05-06 -> 0"), harness.trace(),
                    "The whole life of one celebration, day by day. `startDate` is EXCLUSIVE and "
                            + "`endDate` is INCLUSIVE because both tests are strict isBefore/"
                            + "isAfter, which is the monolith's and is not corrected here");
        }

        /** The shipped window's width, which is 15 and not 16, and which the header claims. */
        @Test
        void theWindowIsFifteenDaysAndNotSixteen() {
            assertEquals(15, END.toEpochDay() - START.toEpochDay(),
                    "the distance between the two dates. The hunting window is this many days, "
                            + "because the start day itself contributes none");
        }

        /**
         * A server that boots <em>inside</em> the window announces a start on its first sweep,
         * because the active set is empty and the range test passes.
         *
         * <p>This is the monolith's behaviour and it is the reason restarting inside the window is
         * safe rather than broken: the bunnies come back, and because the found-bunny set is
         * persisted on the player's document no player is paid twice. See
         * {@code CelebrationEasterManager}'s class comment.
         */
        @Test
        void aServerBootingInsideTheWindowStartsTheCelebrationOnItsFirstSweep() {
            Harness harness = new Harness(easter());
            harness.on(LocalDate.of(2025, 4, 30));

            assertEquals(1, harness.sweep(),
                    "the first sweep on a server that started mid-window, which is what the "
                            + "monolith's empty active set does");
            assertEquals(List.of("easter"), harness.started);
            assertTrue(harness.service.activeCelebrations().contains("easter"));
        }

        /**
         * A server that boots <em>after</em> the window never fires at all — and with the shipped
         * config that is every boot from May 2025 onwards.
         *
         * <p>This is the standing state of the subsystem, asserted so it cannot become a silent
         * surprise: if this ever starts failing, an operator moved the dates, and the slice's report
         * needs updating rather than this test.
         */
        @Test
        void aServerBootingAfterTheWindowNeverFires() {
            Harness harness = new Harness(easter());
            harness.on(LocalDate.of(2026, 10, 4));

            assertEquals(0, harness.sweep());
            assertEquals(List.of(), harness.started);
            assertEquals(List.of(), harness.ended);
            assertEquals(Set.of(), harness.service.activeCelebrations());
        }

        /**
         * A celebration whose dates are the wrong way round is inert rather than crashing.
         *
         * <p>{@code startDate.isBefore(today) && endDate.isAfter(today)} can never both hold when the
         * ends are swapped, so there is no third outcome to handle and no reason for a cross-field
         * validator: {@code EasterCelebrationConfiguration} declined one on purpose, and this is the
         * reason it was safe to.
         */
        @Test
        void aReversedWindowIsInertRatherThanBroken() {
            EasterCelebrationConfiguration celebration = easter();
            celebration.setStartDate(END);
            celebration.setEndDate(START);
            Harness harness = new Harness(celebration);
            harness.on(LocalDate.of(2025, 4, 25));

            assertEquals(0, harness.sweep());
            assertEquals(List.of(), harness.started);
        }
    }

    @Nested
    class TheActiveSet {

        /**
         * A start fires <b>once</b>, however many sweeps run inside the window.
         *
         * <p>Without this the bunnies would be re-stood every minute, which is the failure mode the
         * name set exists to prevent — and it is the reason {@link CelebrationService} tracks names
         * rather than dates.
         */
        @Test
        void aStartFiresOnceHoweverManySweepsRunInsideTheWindow() {
            Harness harness = new Harness(easter());
            harness.on(LocalDate.of(2025, 4, 25));

            for (int sweep = 0; sweep < 10; sweep++) {
                assertEquals(sweep == 0 ? 1 : 0, harness.sweep(),
                        "sweep " + sweep + " inside the window");
            }
            assertEquals(List.of("easter"), harness.started);
        }

        /** The set holds <b>names</b>, which is the monolith's field verbatim and its whole design. */
        @Test
        void theSetHoldsNamesAndNotCelebrations() {
            Harness harness = new Harness(easter());
            harness.on(LocalDate.of(2025, 5, 1));
            harness.sweep();

            assertEquals(Set.of("easter"), harness.service.activeCelebrations());
            assertTrue(harness.service.isActive(easter()));
        }

        /**
         * A snapshot, not the live set — {@code PhenomenonService.activePhenomenons()}'s reason. A
         * caller that could remove a name would leave a celebration the sweep believes is running,
         * so it would never end.
         */
        @Test
        void theActiveSetIsASnapshotAndCannotBeMutatedByACaller() {
            Harness harness = new Harness(easter());
            harness.on(LocalDate.of(2025, 5, 1));
            harness.sweep();

            Set<String> snapshot = harness.service.activeCelebrations();
            assertThrows(UnsupportedOperationException.class, () -> snapshot.remove("easter"),
                    "a caller must not be able to end a celebration by editing the snapshot");
            assertEquals(Set.of("easter"), harness.service.activeCelebrations(),
                    "and the service's own set is untouched");
        }

        /**
         * Two celebrations sharing a name shadow each other, and the shadow is <b>total</b> for the
         * second instance: it is never announced at all, not even at the end.
         *
         * <p>This is the monolith's behaviour exactly, and the outcome is sharper than "they share a
         * name". Walking the pair inside the window: the first finds its name absent and starts it;
         * the second finds the name already present and is skipped. On the closing sweep the first
         * finds its end date passed, <b>removes the name</b> and fires its end — and the second is
         * then reached with the name already gone, so it falls into the start branch, finds its
         * window closed, and does nothing. One start, one end, and the second instance is silent for
         * the rest of the boot.
         *
         * <p>Pinned because the alternative — rejecting a duplicate name in the constructor — would
         * be a rule the monolith did not have, and because a reader who assumes the second gets an
         * end will mispredict the sweep. The fix, if a second celebration ever collides with the
         * first by name, is a name that does not collide.
         */
        @Test
        void twoCelebrationsSharingANameShadowEachOtherAndTheSecondIsNeverAnnounced() {
            Harness harness = new Harness(easter(), easter());
            harness.on(LocalDate.of(2025, 5, 1));

            assertEquals(1, harness.sweep(),
                    "only the first finds its name absent; the second finds it already active");
            assertEquals(List.of("easter"), harness.started);
            assertEquals(List.of(), harness.ended);

            harness.on(END.plusDays(1));
            assertEquals(1, harness.sweep(),
                    "ONE transition, not two: the first removes the name before the second is "
                            + "reached, so the second finds the name absent, tests a closed window "
                            + "and does nothing");
            assertEquals(List.of("easter"), harness.ended,
                    "so the second instance is never announced at all - not started and not ended");
            assertEquals(Set.of(), harness.service.activeCelebrations());
        }

        /** Two genuinely different celebrations run side by side, each keyed by its own name. */
        @Test
        void twoCelebrationsWithDifferentNamesEachStartAndEndOnTheirOwn() {
            EasterCelebrationConfiguration easter = easter();
            EasterCelebrationConfiguration other = new EasterCelebrationConfiguration();
            other.setName("winter");
            other.setStartDate(LocalDate.of(2025, 12, 1));
            other.setEndDate(LocalDate.of(2025, 12, 24));
            Harness harness = new Harness(easter, other);

            harness.on(LocalDate.of(2025, 5, 1));
            assertEquals(1, harness.sweep());
            assertEquals(List.of("easter"), harness.started);
            assertEquals(List.of(), harness.ended);

            // BOTH recorders cleared, so each assertion below is about its own sweep rather than
            // about everything this harness has ever fired.
            harness.started.clear();
            harness.ended.clear();
            harness.on(LocalDate.of(2025, 12, 10));
            assertEquals(2, harness.sweep(),
                    "TWO transitions in this one sweep: easter's window closed while winter's opened, "
                            + "so one ends and the other starts. The sweep is per-celebration and does "
                            + "not stop after a transition, so both happen on the same pass");
            assertEquals(List.of("winter"), harness.started);
            assertEquals(List.of("easter"), harness.ended);
            assertEquals(Set.of("winter"), harness.service.activeCelebrations(),
                    "only winter: easter's end removed its name on this very sweep, so a "
                            + "celebration can stop and the next one can start on one pass");

            // Cleared so the last assertion is about THIS sweep's end and not about both, which is
            // the difference between "winter ended" and "winter ended, after easter did".
            harness.started.clear();
            harness.ended.clear();
            harness.on(LocalDate.of(2026, 1, 1));
            assertEquals(1, harness.sweep(),
                    "by 2026 easter is already out of its set and its window is long closed, so only "
                            + "winter has a transition left");
            assertEquals(List.of("winter"), harness.ended);
            assertEquals(Set.of(), harness.service.activeCelebrations());
        }
    }

    @Nested
    class Construction {

        /**
         * Every argument and every element is null-checked, which the monolith was not: there, a
         * {@code null} celebration would have thrown inside the once-a-minute sweep and
         * {@code SafeScheduler} would have swallowed it every minute for the life of the server.
         */
        @Test
        void nullArgumentsAreRejectedAtConstructionRatherThanInTheSweep() {
            EasterCelebrationConfiguration celebration = easter();
            assertAll(
                    () -> assertThrows(NullPointerException.class, () -> new CelebrationService(
                            null, c -> {
                            }, c -> {
                            }, LocalDate::now), "celebrations"),
                    () -> assertThrows(NullPointerException.class, () -> new CelebrationService(
                            List.of(), null, c -> {
                            }, LocalDate::now), "onStart"),
                    () -> assertThrows(NullPointerException.class, () -> new CelebrationService(
                            List.of(), c -> {
                            }, null, LocalDate::now), "onEnd"),
                    () -> assertThrows(NullPointerException.class, () -> new CelebrationService(
                            List.of(), c -> {
                            }, c -> {
                            }, null), "clock"),
                    () -> assertThrows(NullPointerException.class, () -> new CelebrationService(
                            Arrays.asList(celebration, null), c -> {
                            }, c -> {
                            }, LocalDate::now), "a null element"));
        }

        /** An empty registry is legal and inert — it is a wiring bug, not a crash. */
        @Test
        void anEmptyRegistryIsLegalAndDoesNothing() {
            CelebrationService service = new CelebrationService(List.of(),
                    c -> {
                        throw new AssertionError("nothing registered can start");
                    },
                    c -> {
                        throw new AssertionError("nothing registered can end");
                    },
                    () -> LocalDate.of(2025, 5, 1));

            assertEquals(0, service.updateCelebrations());
            assertEquals(Set.of(), service.activeCelebrations());
        }

        /**
         * The collection is copied, so a list the composition root appends to after the service was
         * built cannot change what the sweep walks.
         */
        @Test
        void theRegistryIsCopiedAtConstruction() {
            List<Celebration> registry = new ArrayList<>();
            registry.add(easter());
            List<String> started = new ArrayList<>();
            CelebrationService service = new CelebrationService(registry,
                    c -> started.add(c.getName()), c -> {
                    }, () -> LocalDate.of(2025, 5, 1));

            registry.add(easter());
            assertEquals(1, service.updateCelebrations(),
                    "the copy has one celebration, so one start");
            assertEquals(List.of("easter"), started);
        }
    }

    @Nested
    class TheShippedFile {

        /**
         * <b>The shipped window is in the past, and that is asserted rather than left implicit.</b>
         *
         * <p>It is the reason {@code CelebrationService} takes a clock, the reason the wiring test
         * cannot use {@link LocalDate#now()}, and the first thing a reader of the slice report needs
         * to know. Asserting it means the fact cannot rot: an operator who moves the dates to make
         * bunnies appear fails <em>this</em> test, which says so, rather than quietly making the
         * subsystem live with nothing recording the change.
         *
         * <p>The {@code allOf} shape rather than two asserts so a failure names the window it saw.
         */
        @Test
        void theShippedWindowIsInThePastAndThatIsWhyThisFileInjectsADate() {
            EasterCelebrationConfiguration shipped = BssTestConfigs.celebrationConfig().get();

            assertEquals("easter", shipped.getName(), "the shipped celebration's id");
            assertEquals(START, shipped.getStartDate(),
                    "configs/celebration.yml's startDate, which is the monolith's 2025-04-19 "
                            + "unquoted-safe because it is quoted. If this fails, someone moved the "
                            + "window - see the slice report, which says it is dormant as shipped");
            assertEquals(END, shipped.getEndDate(),
                    "configs/celebration.yml's endDate, the monolith's 2025-05-04. Same caveat");
            assertTrue(shipped.getEndDate().isBefore(LocalDate.now()),
                    "THE STANDING STATE OF THIS SUBSYSTEM: the shipped window closed in May 2025, so "
                            + "the sweep cannot fire on a server started today. This is the "
                            + "monolith's own file carried verbatim and NOT a defect in the code; "
                            + "moving a date is an operator's decision. CelebrationServiceTest exists "
                            + "because of it");
        }

        /** The bound bean is a {@link Celebration}, which is how the service accepts it at all. */
        @Test
        void theBoundBeanIsACelebration() {
            Celebration shipped = BssTestConfigs.celebrationConfig().get();
            assertTrue(shipped instanceof Celebration);
            assertEquals(START, shipped.getStartDate());
            assertEquals(END, shipped.getEndDate());
        }
    }

    @Test
    void periodIsSixtySecondsAndTheTaskIsNamed() {
        assertEquals(1200L, CelebrationService.PERIOD_TICKS,
                "the monolith's @Scheduled(fixedRate = 1, TimeUnit.MINUTES) in ticks");
        assertEquals("beeswarm-celebration-sweep", CelebrationService.TASK_NAME,
                "SafeScheduler's task name, and the one the guard logs a throw under");
    }

    @Test
    void theNameTheManagerFilesProgressUnderIsTheShippedCelebrationsName() {
        assertEquals(BssTestConfigs.celebrationConfig().get().getName(),
                dev.matswuuu.simulator.beeswarm.celebration.easter.CelebrationEasterManager.NAME,
                "the celebration's own name constant, which is ALSO the key its per-player progress "
                        + "is filed under. The monolith had this string literal twice and never "
                        + "checked they agreed; here the manager reads one constant and the config "
                        + "is asserted to agree with it, so a renamed `name:` cannot silently orphan "
                        + "every player's saved bunny set");
    }
}
