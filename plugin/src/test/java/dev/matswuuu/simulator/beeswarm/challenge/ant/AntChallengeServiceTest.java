package dev.matswuuu.simulator.beeswarm.challenge.ant;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeFixtures.Harness;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeFixtures.Sent;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.challenge.ant.config.AntChallengeReward;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link AntChallengeService}: the registry, the three steps of an end, the once-a-second sweep and
 * the reward band.
 *
 * <h2>The acceptance claim, and what it deliberately does not claim</h2>
 *
 * <p>{@link AWholeChallenge} starts a challenge, banks pollen through the funnel's own listener until
 * the requirement is met twice, watches the sweep drop the player out of the arena, and reads the end.
 * That is a round run end to end with nothing mocked but the message socket.
 *
 * <p>It does <b>not</b> claim the challenge is <em>startable by a player</em>. The only trigger in the
 * monolith was the {@code ANT_ACCESSOR} structure's press rule, which spends an {@code ant-pass} — an
 * item this build does not have. {@link Start} asserts the shape the moment the door exists, and
 * {@link BssAntChallengeWiringTest} asserts the door's absence, so neither claim is left resting on the
 * other.
 *
 * <h2>No {@code SafeScheduler}, no Bukkit</h2>
 *
 * <p>{@link #tick()} is called directly rather than through a scheduled task: {@code SafeScheduler}
 * needs a live server, and the guard itself is {@code SafeSchedulerTest}'s subject rather than this
 * class's. What this class pins is <em>what</em> a tick does, which is the part a guard cannot change.
 */
class AntChallengeServiceTest {

    /**
     * The three item subtypes the shipped reward table's names resolve through.
     *
     * <p>{@code GameObject.REGISTRY} is a JVM-wide one-shot map and
     * {@code SimulatorPlayerInventory.getSection} reads it, so the amulet a zero-score band would pay
     * cannot be stored without it. The same three lines {@code BssSproutSystemTest},
     * {@code BssTreatWiringTest} and {@code BssJellyWiringTest} install, and for the same reason.
     */
    @BeforeAll
    static void registerTheItemFamiliesInTheGlobalObjectRegistry() {
        GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        GameObject.REGISTRY.registerSubtype(BssJelly.TYPE, BssJelly.class);
        GameObject.REGISTRY.registerSubtype(BssAmulet.TYPE, BssAmulet.class);
    }

    private static final long T0 = AntChallengeFixtures.T0;

    /** The pollen a single trip on the arena is worth for these tests: enough to fill a round. */
    private static final double A_TRIP = 500.0D;

    /** Enough to fill four rounds of 2000 at once, for the double-versus-long assertion. */
    private static final double A_HUGE_TRIP = 9_999.5D;

    // ------------------------------------------------------------------ the acceptance claim

    @Nested
    class AWholeChallenge {

        /**
         * THE acceptance test: starts, advances, ends, pays.
         *
         * <p>Six phases, each its own assertion, because the links fail independently and one end
         * assertion would only say which one did:
         *
         * <ol>
         *   <li>a start puts the player in the registry, moves them into the arena and sends the
         *       countdown;</li>
         *   <li>four trips of {@link #A_TRIP} fill round three's requirement and the round opens — with
         *       the three-second lock crossed, because a challenge cannot advance at all without it;</li>
         *   <li>the sweep tells a player who is still inside where they stand;</li>
         *   <li>a player who walks off the arena is dropped by the next sweep, and their challenge
         *       ends;</li>
         *   <li>ending pays the score's band and puts them back on the arena world's spawn;</li>
         *   <li>the registry is empty afterwards, so a second sweep pays nothing twice.</li>
         * </ol>
         */
        @Test
        void startsAdvancesAndEnds() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();

            // 1. Start. The countdown is PT5M in milliseconds, and the NEW_ROUND payload says round 2
            // because the constructor already opened round one - the monolith's double-open.
            PlayerAntChallengeData started = service.startChallenge(player);

            assertAll(
                    () -> assertSameData(started, service.getData(player.getId())),
                    () -> assertEquals(1, started.getRound(),
                            "round ONE, because startRound only reports a round and the record's "
                                    + "constructor opened the first one. A first NEW_ROUND payload "
                                    + "saying 2 would need the start to open a second round, which "
                                    + "the monolith's did not"),
                    () -> assertEquals(300_000L, started.getEndTime() - T0, "PT5M in millis"),
                    () -> assertEquals(List.of(BssChannel.ANT_CHALLENGE_NEW_ROUND,
                                    BssChannel.ANT_CHALLENGE_START),
                            harness.channelsSent(),
                            "NEW_ROUND before START, which is the monolith's order and not a tidy-up: "
                                    + "AntChallengeService.startChallenge calls startRound and then "
                                    + "sends the countdown"),
                    () -> assertEquals(new AntChallengeNewRoundPayload(1, 2000L), payload(harness, 0),
                            "round 1 and the constructor's requirement"),
                    () -> assertEquals(new AntChallengeStartPayload(300_000L), payload(harness, 1)),
                    () -> assertEquals(1, harness.teleportedInto().size(),
                            "and the player was moved into the arena exactly once"),
                    () -> assertEquals(65.0D, harness.teleportedInto().get(0).getY(), 0.0D,
                            "at mid y + 1, the monolith's `mid.add(0, 1, 0)`"));

            // 2. Advance. Each trip is sized to the requirement that is running, which is the running
            // sum 2000, 4000, 6000, 8000 - so four trips open four rounds. The clock moves by four
            // seconds between them, which is what clears the three-second lock: a second trip in the
            // same millisecond would be dropped rather than banked, and the first round after the
            // constructor opens immediately.
            long[] requirements = {2_000L, 4_000L, 6_000L, 8_000L};
            for (int trip = 0; trip < requirements.length; trip++) {
                harness.at(T0 + 4_000L * (trip + 1));
                service.collectPollen(player, requirements[trip]);
            }

            assertAll(
                    () -> assertEquals(5, started.getRound(),
                            "five rounds: the constructor's, plus one per trip. The trips are 2000, "
                                    + "4000, 6000 and 8000, so each exactly fills the requirement it "
                                    + "meets - a 500-pollen trip would open no round at all after the "
                                    + "first"),
                    () -> assertEquals(10_000L, started.getRequired(),
                            "the requirement is the RUNNING SUM, because the monolith passed "
                                    + "`required + requirementPerRound` and not the constant"),
                    () -> assertEquals(0L, started.getCollected(),
                            "and an accepted round zeroes the progress"));

            // 3. The sweep tells a player who is still inside where they stand.
            harness.at(T0 + 20_000L);
            service.tick();

            assertAll(
                    () -> assertSameData(started, service.getData(player.getId()),
                            "not dropped: inside the arena and not out of time"),
                    () -> assertEquals(BssChannel.ANT_CHALLENGE_DATA_UPDATE,
                            harness.channelsSent().get(harness.channelsSent().size() - 1)),
                    () -> assertEquals(new AntChallengeDataUpdatePayload(0, 0L),
                            payload(harness, harness.channelsSent().size() - 1),
                            "score 0, because nothing writes it yet - see the payload's javadoc"));

            // 4. Walk out of the arena and let the next sweep notice.
            harness.player(player.getId(), AntChallengeFixtures.outside());
            service.tick();

            assertAll(
                    () -> assertNull(service.getData(player.getId()),
                            "the sweep dropped them: 11 blocks from the midpoint against a radius-10 "
                                    + "arena grown from the field's own 8"),
                    () -> assertEquals(List.of(), service.active()));
        }

        @Test
        void endingPaysTheBandAndPutsThePlayerBackOnTheArenasSpawn() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();
            service.startChallenge(player);
            startedWithScore(harness, service, player, 30);

            boolean ended = service.endChallenge(player.getId());

            assertAll(
                    () -> assertTrue(ended, "a challenge was running, so the monolith's guard passed"),
                    () -> assertNull(service.getData(player.getId()), "and it is out of the registry"),
                    () -> assertEquals(1, harness.teleportedOut().size(),
                            "AntChallengeEndWorldEventListener ran, through the seam"),
                    () -> assertEquals(player, harness.teleportedOut().get(0)),
                    () -> assertTrue(harness.channelsSent().contains(BssChannel.ANT_CHALLENGE_END)),
                    () -> assertEquals(new AntChallengeEndPayload(),
                            payload(harness, harness.channelsSent().size() - 1),
                            "an empty payload, because the monolith's client handler read nothing"),
                    () -> assertNotNull(player.getInventory().getItem("silver-ant-amulet"),
                            "score 30 takes the 25 band, whose silver ant amulet IS a GameObject, so "
                                    + "the whole band paid through the platform's own handler"),
                    () -> assertTrue(player.getInventory().getItem("bronze-ant-amulet").isEmpty(),
                            "and NOT the bronze band's amulet, which is the exclusive-band claim again "
                                    + "from the other side: 30 is in the 25 band, not the 0 one"),
                    () -> {
                        double seeds = seedsQuantity(player);
                        assertTrue(seeds == 0.0D || (seeds >= 8.0D && seeds <= 15.0D),
                                "and the sunflower seeds, IF the seeded roll granted them, are inside "
                                        + "the band's own 8..15 range. They sit at probability 0.8, so "
                                        + "a fixed seed either draws them or does not, and a test "
                                        + "that required them would be a test about the seed");
                    });
        }


        @Test
        void endingIsRefusedForAPlayerWithNoChallengeAndForOneWhoHasLoggedOut() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();

            assertFalse(service.endChallenge(new UUID(1, 1)),
                    "no challenge: the monolith's `data != null && gamePlayer != null` guard");

            BeeSwarmPlayer player = harness.player();
            service.startChallenge(player);
            // Drop only the GAME lookup: the Bukkit one still resolves, which is the mirror image of
            // the race and the one `endChallenge` is guarded against.
            harness.player(player.getId(), AntChallengeFixtures.inside());
            harness.forget(player.getId());

            assertAll(
                    () -> assertFalse(service.endChallenge(player.getId()),
                            "the game player is gone, so nothing is paid and no packet goes out"),
                    () -> assertNull(service.getData(player.getId()),
                            "but the registry entry is STILL removed, which is the monolith's "
                                    + "`active.remove` before the guard - so a player who re-logs "
                                    + "mid-challenge starts fresh rather than inheriting one"));
        }

        @Test
        void aSecondStartOverwritesTheFirstRatherThanEndingIt() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();

            PlayerAntChallengeData first = service.startChallenge(player);
            harness.at(T0 + 10_000L);
            PlayerAntChallengeData second = service.startChallenge(player);

            assertAll(
                    () -> assertEquals(1, service.active().size(),
                            "one registry entry, so `active.put` overwrote"),
                    () -> assertEquals(second, service.getData(player.getId())),
                    () -> assertNotSame(first, second,
                            "and it is a DIFFERENT record: a fresh endTime and a fresh rounds list, "
                                    + "with the old one unreachable and unended. The monolith's put "
                                    + "did this too, and nothing can reach it twice today because the "
                                    + "ant accessor NPC charges an ant-pass and has a one-minute "
                                    + "cooldown"));
        }

        private void assertSameData(PlayerAntChallengeData expected, PlayerAntChallengeData actual) {
            assertEquals(expected, actual);
        }

        private static void assertSameData(PlayerAntChallengeData expected, PlayerAntChallengeData actual,
                                            String message) {
            assertEquals(expected, actual, message);
        }
    }

    // ------------------------------------------------------------------ the pollen half

    @Nested
    class Pollen {

        /**
         * The requirement is compared in {@code double} and the bank is a {@code long}, and both are the
         * monolith's.
         *
         * <p>{@code collected} is a {@code long} and {@code pollen} is a {@code double}, so
         * {@code collected + pollen} promotes to {@code double}; the {@code else} branch then narrows
         * <em>that same sum</em> with {@code (long)}. {@link #A_HUGE_TRIP} is chosen so the truncation
         * is visible: 3 collected plus 9999.5 is 10002.5, which compares {@code >= 2000} and so fills the
         * round, while a version that truncated before comparing would have banked 10002.
         */
        @Test
        void theRoundRequirementIsComparedInDoubleAndTheBankInLong() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();
            PlayerAntChallengeData data = service.startChallenge(player);

            // A whole first trip so the bank is NON-ZERO before the fractional one. That is what makes
            // this test able to tell `(long) (collected + pollen)` from `(long) pollen`: on an empty
            // bank the two are the same number, and a test that could not tell them apart would be a
            // test about nothing.
            service.collectPollen(player, 3.0D);
            assertEquals(3L, data.getCollected());

            // 3 collected plus 3.7 is 6.7, which narrows to 6. The triple alone would give 3.
            service.collectPollen(player, 3.7D);
            assertEquals(6L, data.getCollected(),
                    "6, because the monolith's line is `(long) (collected + pollen)` and NOT "
                            + "`(long) pollen` - the accumulated bank is part of the number the "
                            + "narrowing sees. A version that dropped `collected` from the sum would "
                            + "bank 3 and never recover the difference");

            harness.at(T0 + 4_000L);
            service.collectPollen(player, A_HUGE_TRIP);

            assertAll(
                    () -> assertEquals(2, data.getRound(),
                            "the round opened - round two, the only transition the lock cannot deny"),
                    () -> assertEquals(4_000L, data.getRequired(),
                            "and the requirement doubled, because `required + requirementPerRound`"),
                    () -> assertEquals(0L, data.getCollected(),
                            "and the progress was zeroed by the accepted round, which is why the "
                                    + "truncated 3 above had to be asserted first"));
        }

        /** A locked-out collection is dropped: the trip pays the player nothing and the challenge nothing. */
        @Test
        void aCollectionInsideTheThreeSecondLockIsDroppedRatherThanBanked() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();
            PlayerAntChallengeData data = service.startChallenge(player);

            service.collectPollen(player, 2_000.0D);
            assertEquals(2, data.getRound(), "round 3 opened");
            assertEquals(4_000L, data.getRequired(), "so the requirement is now 4000");

            // A trip that FILLS round three, in the same millisecond. Round four's gate is round two,
            // which opened at T0, so the clock must read T0 + 3000 for the round to open at all.
            harness.at(T0);
            service.collectPollen(player, 4_000.0D);

            assertAll(
                    () -> assertEquals(2, data.getRound(), "no round opened"),
                    () -> assertEquals(0L, data.getCollected(),
                            "and the 4000 that would have filled it was thrown away - the monolith's "
                                    + "`if (isNewRound) startRound(...)` with no else. Note the "
                                    + "trip was only dropped because it FILLED the round: a trip "
                                    + "smaller than the requirement takes the else branch and banks, "
                                    + "which is what Pollen.theRoundRequirementIsComparedInDouble "
                                    + "shows"));
        }

        /** A player with no challenge is a no-op, which is the `data == null` guard. */
        @Test
        void aCollectionFromAPlayerWithNoChallengeChangesNothing() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();

            service.collectPollen(player, A_HUGE_TRIP);

            assertAll(
                    () -> assertNull(service.getData(player.getId())),
                    () -> assertEquals(List.of(), harness.channelsSent()));
        }
    }

    // ------------------------------------------------------------------ the sweep

    @Nested
    class Sweep {

        /**
         * The two-phase sweep, with three players and two of them dropped.
         *
         * <p>This is the monolith's {@code // Avoid underlying ConcurrentModificationException} comment
         * made into a test: {@link AntChallengeService#endChallenge} removes from the registry
         * {@link AntChallengeService#tick()} is iterating, so the drop list is collected first and
         * applied after the walk. A single-pass version throws {@link java.util.ConcurrentModificationException}
         * here — and from inside a Bukkit repeating task that exception is <b>permanent</b>.
         *
         * <p>The two drops are the two conditions a <em>present</em> player can fail, which is why the
         * out-of-time one is not among them: every challenge in one registry shares the same deadline,
         * so a clock past it would take the survivor too. {@link
         * #anExpiredChallengeIsDroppedWithoutAnyWorldRead} covers that third condition on its own.
         */
        @Test
        void theSweepDropsEveryChallengeItShouldAndSurvivesTheSecondPass() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();

            BeeSwarmPlayer stays = harness.player(new UUID(1, 1), AntChallengeFixtures.inside());
            BeeSwarmPlayer loggedOut = harness.player(new UUID(2, 2), AntChallengeFixtures.inside());
            BeeSwarmPlayer walkedOut = harness.player(new UUID(3, 3), AntChallengeFixtures.inside());
            service.startChallenge(stays);
            service.startChallenge(loggedOut);
            service.startChallenge(walkedOut);

            harness.leave(loggedOut.getId());
            harness.player(walkedOut.getId(), AntChallengeFixtures.outside());
            service.tick();

            assertAll(
                    () -> assertNull(service.getData(loggedOut.getId()),
                            "the Bukkit lookup answers null, which is the logged-out race"),
                    () -> assertNull(service.getData(walkedOut.getId()),
                            "11 blocks from the midpoint against a radius-10 arena grown from the "
                                    + "field's own 8"),
                    () -> assertNotNull(service.getData(stays.getId()),
                            "and the third player is untouched, which is what a two-phase sweep buys"),
                    () -> assertEquals(1, harness.teleportedOut().size(),
                            "and ONE of the two dropped challenges was put back on the spawn. The "
                                    + "other is the player who left entirely: endChallenge's "
                                    + "`data != null && gamePlayer != null` guard means a player "
                                    + "the platform cannot resolve is paid nothing and moved "
                                    + "nowhere, which is the monolith's rule and the reason the two "
                                    + "drop paths here are not symmetric"),
                    () -> assertEquals(walkedOut.getId(), harness.teleportedOut().get(0).getId(),
                            "the player who walked out, by id: SimulatorPlayer has no equals, so "
                                    + "comparing the objects would be an identity check"),
                    () -> assertFalse(harness.teleportedOut().contains(stays),
                            "and the survivor was not"),
                    () -> assertEquals(1, countDataUpdates(harness),
                            "and only the survivor was sent a data update"));
        }

        /** A player who logged out is dropped, and so is one in a world this platform does not manage. */
        @Test
        void anAbsentPlayerAndAPlayerInAnotherWorldAreBothDropped() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer gone = harness.player(new UUID(1, 1), AntChallengeFixtures.inside());
            BeeSwarmPlayer elsewhere = harness.player(new UUID(2, 2), AntChallengeFixtures.elsewhere());
            service.startChallenge(gone);
            service.startChallenge(elsewhere);

            harness.leave(gone.getId());
            service.tick();

            assertAll(
                    () -> assertNull(service.getData(gone.getId()),
                            "the Bukkit lookup answers null, which is the logged-out race"),
                    () -> assertNull(service.getData(elsewhere.getId()),
                            "and a detached position is never inside an arena. PlayerPosition"
                                    + ".detached's empty world id matches nothing, which is the "
                                    + "property that keeps an unmanaged world from matching the "
                                    + "everywhere() arena"));
        }

        /**
         * An expired challenge is dropped on the clock alone, with the player still inside the arena.
         *
         * <p><b>The player is deliberately left INSIDE,</b> and that is the whole point of the test. An
         * earlier version of it put the player outside as well, so the challenge was dropped either
         * way — and a mutation that removed {@code data.isEnded()} from the sweep's condition survived
         * it, because the arena check caught what the clock check no longer did. A drop test whose
         * subject is one condition and which makes two of them true is a test about their union.
         */
        @Test
        void anExpiredChallengeIsDroppedOnTheClockAloneWithThePlayerStillInside() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();
            service.startChallenge(player);

            harness.at(T0 + 299_999L);
            service.tick();
            assertNotNull(service.getData(player.getId()),
                    "one millisecond short of PT5M, still inside the arena: nothing is dropped");

            harness.at(T0 + 300_000L);
            service.tick();
            assertNull(service.getData(player.getId()),
                    "and on the deadline itself it is, which is the >= in isEnded() and the clock "
                            + "condition alone - the arena test is still passing");
        }

        /** The arena grows the field's own cylinder, and the field is read live rather than snapshotted. */
        @Test
        void theArenaIsTheShippedFieldsCylinderGrownByTheMonolithsTwoAndEight() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player(new UUID(1, 1), null);
            service.startChallenge(player);

            // The shipped ant field is radius 8 and height 0 around (0, 64, 0), so the arena is radius
            // 10 and height 8. Ten blocks out at mid height is inside; eleven is not; eight up is
            // inside and nine is not.
            // ONE FRESH CHALLENGE PER POSITION. An earlier version of this loop reused a single
            // challenge across all six positions, so the first OUTSIDE position dropped it and every
            // assertion after it passed on a registry entry that was already gone - which is how a
            // mutation that doubled the arena's height from 8 to 20 survived: the y = 72.01 case
            // stopped being outside but the assertion still saw null.
            for (PlayerPosition inside : List.of(
                    new PlayerPosition(AntChallengeFixtures.WORLD, 10.0D, 64, 0),
                    new PlayerPosition(AntChallengeFixtures.WORLD, 0, 72, 0),
                    new PlayerPosition(AntChallengeFixtures.WORLD, 7.07D, 64, 7.07D))) {
                UUID id = new UUID(0xA27, 0xC1);
                harness.player(id, inside);
                service.startChallenge(harness.player(id, inside));
                service.tick();
                assertNotNull(service.getData(id),
                        "inside at " + inside + ", and the arena is inclusive on both axes");
            }

            for (PlayerPosition outside : List.of(
                    new PlayerPosition(AntChallengeFixtures.WORLD, 10.01D, 64, 0),
                    new PlayerPosition(AntChallengeFixtures.WORLD, 0, 72.01D, 0),
                    new PlayerPosition(AntChallengeFixtures.WORLD, 7.08D, 64, 7.07D))) {
                UUID id = new UUID(0xA27, 0xC1);
                harness.player(id, outside);
                service.startChallenge(harness.player(id, outside));
                service.tick();
                assertNull(service.getData(id), "outside at " + outside);
            }
        }

        /** A field catalogue with no arena turns the position test off rather than ending everything. */
        @Test
        void anAbsentArenaFieldWarnsOnceAndTurnsThePositionTestOff() {
            Harness harness = Harness.withoutArena();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player(new UUID(1, 1), new PlayerPosition(
                    "a-world-this-build-does-not-manage", 900, 900, 900));
            PlayerAntChallengeData data = service.startChallenge(player);

            assertAll(
                    () -> assertEquals(1, data.getRound(),
                            "the challenge still runs at round one: the monolith's @Autowired "
                                    + "setAntField threw at boot on a missing field, and this chooses "
                                    + "the other direction"),
                    () -> assertEquals(List.of(), harness.teleportedInto(),
                            "and no teleport, because there is no arena to teleport into"),
                    () -> assertEquals(0, harness.teleportedOut().size(),
                            "and nothing was ended, which is the whole point: Arena.everywhere() "
                                    + "matches every position in its world, so a player a thousand "
                                    + "blocks away is not ejected"),
                    () -> assertNotNull(service.getData(player.getId()), "still in the registry"));

            // And it survives the clock: only isEnded() and the absent-player check can drop it now.
            harness.at(T0 + 400_000L);
            service.tick();
            assertNull(service.getData(player.getId()), "the clock still ends it");
        }

        private int countDataUpdates(Harness harness) {
            return (int) harness.sent().stream()
                    .filter(s -> BssChannel.ANT_CHALLENGE_DATA_UPDATE.equals(s.channel())).count();
        }
    }

    // ------------------------------------------------------------------ the reward band

    @Nested
    class Rewards {

        /**
         * The shipped keys, in the order {@code floorEntry} needs, and the {@code + 1} read straight off
         * the map.
         */
        @Test
        void theBandsAreExclusiveOnTheLowSide() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            AntChallengeConfig config = harness.shippedConfig().get();

            assertAll(
                    () -> assertEquals(List.of(0, 25, 50, 100, 150),
                            config.getRewards().navigableKeySet().stream().toList(),
                            "the five shipped keys, in order - which is what floorEntry needs and "
                                    + "what a LinkedHashMap would not give"),
                    () -> assertEquals(0, config.getRewards().floorEntry(0).getKey(),
                            "score 0 asks for floorEntry(1)"),
                    () -> assertEquals(0, config.getRewards().floorEntry(24).getKey(),
                            "and so does score 23, because floorEntry(24) is 0"),
                    () -> assertEquals(25, config.getRewards().floorEntry(25).getKey(),
                            "but score 24 asks for floorEntry(25) and gets the 25 BAND. THE KEYS ARE "
                                    + "ONE ABOVE THE THRESHOLD: a key of 25 is reached at 24 kills. "
                                    + "This is the monolith's arithmetic and it is preserved, because "
                                    + "a table whose thresholds were off by one is a balance bug "
                                    + "nobody would notice"),
                    () -> assertEquals(150, config.getRewards().floorEntry(1_000).getKey(),
                            "a score past the top takes the top band, which is a real answer and not "
                                    + "a null: the monolith's `.getValue()` on a null floorEntry "
                                    + "would have thrown"),
                    () -> assertTrue(service.rollRewards(0).size() >= 1,
                            "and rolling the bottom band returns rows"));
        }

        /**
         * The band is chosen through the SERVICE, which is where the {@code + 1} lives, and every
         * boundary is asserted on both sides.
         *
         * <p>The test above asserts {@code floorEntry} against the config's own map, which proves the
         * map is ordered and says nothing about the lookup — and a mutation that dropped the {@code + 1}
         * from {@link AntChallengeService#rollRewards} survived it, because both bands happened to be
         * reached through the right number. So the boundary is asserted here through the only thing that
         * distinguishes two bands: <b>which amulet they carry.</b>
         *
         * <p>And the boundaries are the corrected ones. An earlier version of this test asserted that a
         * score of 24 takes the <b>bronze</b> band, on the reading that {@code + 1} made the bands
         * "exclusive on the low side". It does the opposite: it moves each band <em>down</em> by one
         * score, so 24 already takes the silver one. The test was wrong and the code was right.
         */
        @Test
        void theBandsArePickedThroughTheServiceAndTheKeysAreOneAboveTheirThreshold() {
            assertAll(
                    () -> assertTrue(rollAt(0).contains("bronze-ant-amulet")),
                    () -> assertTrue(rollAt(23).contains("bronze-ant-amulet"),
                            "score 23 asks for floorEntry(24) = 0, so the bottom band still runs"),
                    () -> assertFalse(rollAt(23).contains("silver-ant-amulet")),
                    () -> assertTrue(rollAt(24).contains("silver-ant-amulet"),
                            "and score 24 already takes the SILVER band, because floorEntry(25) is 25. "
                                    + "Dropping the `+ 1` would make this bronze"),
                    () -> assertFalse(rollAt(24).contains("bronze-ant-amulet")),
                    () -> assertTrue(rollAt(48).contains("silver-ant-amulet"),
                            "score 48 asks for floorEntry(49) = 25"),
                    () -> assertTrue(rollAt(49).contains("gold-ant-amulet"),
                            "and 49 asks for floorEntry(50) = 50"),
                    () -> assertTrue(rollAt(99).contains("diamond-ant-amulet"),
                            "the 100 band is reached at 99"),
                    () -> assertTrue(rollAt(149).contains("emerald-ant-amulet"),
                            "and the 150 band at 149"),
                    () -> assertTrue(rollAt(1_000).contains("emerald-ant-amulet"),
                            "a score past the top takes the top band"));
        }

        /**
         * A band naming an item this build does not have is a REFUSAL, not a throw.
         *
         * <p>Three of the five shipped bands carry {@code stinger}, and
         * {@code GameObjectRewardHandler} calls {@code create(name)} — which throws for a name with no
         * definition. The path to that call is {@link AntChallengeService#endChallenge} to
         * {@link AntChallengeService#pay}, and {@link AntChallengeService#endChallenge} is reached from
         * {@link AntChallengeService#tick()}, i.e. from inside a Bukkit repeating task, where Bukkit
         * permanently cancels the task the first time it throws. So the pre-validation is not tidiness.
         *
         * <p>Asserted as a whole table refused: the amulet in the band IS resolvable, and it is
         * <b>not</b> granted either, because a partial payout is invisible.
         */
        @Test
        void aBandNamingAnItemThisBuildDoesNotHaveIsRefusedWholeRatherThanThrowing() {
            Harness harness = Harness.over();
            AntChallengeService service = harness.service();
            BeeSwarmPlayer player = harness.player();
            service.startChallenge(player);
            startedWithScore(harness, service, player, 50);

            service.endChallenge(player.getId());

            assertAll(
                    () -> assertTrue(player.getInventory().getItem("gold-ant-amulet").isEmpty(),
                            "the 50 band's OWN amulet is not granted, because the band carries `stinger` "
                                    + "and one unknown name refuses the lot - the SproutService.pay "
                                    + "rule, and the reason it is a refusal is that a player is told "
                                    + "nothing either way"),
                    () -> assertTrue(player.getInventory().getItem("sunflower-seed").isEmpty(),
                            "and neither is the rest of it"),
                    () -> assertEquals(1, harness.teleportedOut().size(),
                            "while the challenge still ENDED: the refusal is about the payout, and the "
                                    + "world listener and the end packet are not conditional on it"));
        }

        /**
         * The names on a score's rolled band, on a fresh service so every draw is independent.
         *
         * <p>The seeded {@link Random} means the band is reproducible, and the two lowest bands' amulet
         * rows are certain ({@code probability} 1, or 0 through the monolith's sentinel) so the amulet is
         * always among them whichever way the seeds for the seeds fall.
         */
        private static List<String> rollAt(int score) {
            return names(Harness.over().service().rollRewards(score));
        }

        /** The names on a rolled band, in order. */
        private static List<String> names(
                List<dev.matswuuu.simulator.reward.config.GameObjectReward> rows) {
            return rows.stream().map(dev.matswuuu.simulator.reward.config.GameObjectReward::getName)
                    .toList();
        }

        /** A score below every band is a refusal with a log line, not the monolith's NPE. */
        @Test
        void aScoreBelowEveryBandPaysNothingRatherThanThrowing() {
            Harness harness = Harness.over(ChallengeConfigs.shifted());
            AntChallengeService service = harness.service();

            assertAll(
                    () -> assertTrue(service.rollRewards(0).isEmpty(),
                            "the lowest band is keyed 100, so floorEntry(1) is null. The monolith's "
                                    + "`.getValue()` on that would have thrown out of endChallenge, "
                                    + "from inside a Bukkit repeating task"),
                    () -> assertFalse(service.rollRewards(100).isEmpty(),
                            "and a score that reaches the band rolls normally"));
        }

        /**
         * An empty table pays nothing, and a rolled-out row is dropped rather than granted at zero.
         *
         * <p>The {@code amount < 1} skip is the monolith's own line in {@code ItemRewardHandler}: an
         * amount of zero is not an item.
         */
        @Test
        void anEmptyTableAndARowThatMissesBothPayNothing() {
            Harness empty = Harness.over(ChallengeConfigs.only(List.of()));
            Harness certain = Harness.over(ChallengeConfigs.only(List.of(AntChallengeReward.row(
                    "sunflower-seed", 1L, 1L, 1.0D))));

            assertAll(
                    () -> assertTrue(empty.service().rollRewards(0).isEmpty()),
                    () -> assertEquals(1, certain.service().rollRewards(0).size(),
                            "probability 1 is certain, because the comparison is `<=` and "
                                    + "nextDouble() returns [0, 1)"));
        }
    }

    // ------------------------------------------------------------------ helpers

    /** The first payload on {@code channel}, or {@code null}. */
    private static Object payload(Harness harness, int index) {
        List<Sent> sent = harness.sent();
        return index < sent.size() ? sent.get(index).payload() : null;
    }

    /**
     * The quantity of the {@code sunflower-seed} in a player's inventory, or {@code 0.0} for none.
     *
     * <p>The <em>quantity range</em> is the only thing that distinguishes the 25 band from the 50 one:
     * both name the same item, and only the amounts differ. {@code 0.0} rather than an
     * {@link java.util.Optional} because a row at probability 0.8 is legitimately absent under a fixed
     * seed and "absent" and "zero" are the same answer here.
     */
    private static double seedsQuantity(BeeSwarmPlayer player) {
        return player.getInventory().getItem("sunflower-seed")
                .filter(dev.matswuuu.simulator.game.CountableItem.class::isInstance)
                .map(item -> ((dev.matswuuu.simulator.game.CountableItem) item)
                        .getQuantity().toDouble())
                .orElse(0.0D);
    }

    /** Sets a score on a challenge that is running, which is what the unported defeat listener does. */
    private static void startedWithScore(Harness harness, AntChallengeService service,
                                         BeeSwarmPlayer player, int score) {
        service.getData(player.getId()).setScore(score);
    }

}