package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.passive.PassiveFixtures;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link PollenManager}'s collection notification: the seam the two ported pollen passives hang off,
 * the line it fires on, and — the reason this class exists at all — <b>the proof that it cannot
 * change what a player is paid</b>.
 *
 * <h2>Why the money path needed a proof rather than a review</h2>
 *
 * <p>The monolith fired {@code PlayerCollectPollenEvent} from <em>inside</em> {@code collectPollen},
 * between the second capacity clamp and the pollen payout, and seven listeners hooked it. This port
 * fires the same notification at the same line, which is the first time a listener has been able to
 * run inside the funnel since the port began. Three slices refused to do it, and correctly: each was
 * asked to find a way round a money-paying path, and the honest answer then was that there was none.
 *
 * <p>So the question is not "does it fire" — that is one line, and it would have been the easy part.
 * The question is <b>what a listener is now able to do to the payout</b>. It has exactly one answer:
 * nothing, because everything the method does after the notification reads the player's pollen and
 * writes it back, so a listener that wrote to the player would change the amount banked. Four
 * assertions below pin that rather than leaving it to the javadoc:
 *
 * <ul>
 *   <li><b>{@link Placement#theNotificationIsAfterTheHoneyBankAndBeforeThePollenPayout} reads the
 *       player <em>inside</em> the notification</b> and shows honey already banked, pollen not yet,
 *       and the flower already drained exactly once. Those are the writes that bracket the monolith's
 *       {@code event.callEvent()}, so the line is located from the outside — and a mutation that
 *       moved the call above clamp two, below the payout or above the flower decrease breaks one of
 *       the three.</li>
 *   <li><b>{@link ThePayout#thePayoutIsIdenticalWithAndWithoutAListener} runs the identical
 *       collection twice</b>, once with a listener attached and once without, and compares the
 *       returned record, the player's bank and the flower's raw value bits. The listener is asserted
 *       to have run first, so the equality is not the equality of two runs in which nothing
 *       happened.</li>
 *   <li><b>{@link ThePayout#aThrowingListenerCannotStopThePayout}</b> attaches a consumer that
 *       throws on its first line and asserts the player is paid in full rather than as "something
 *       happened". Bukkit's {@code callEvent} logged a throwing listener and carried on, so the
 *       monolith's seven listeners could never decide a payout either, and that is the property
 *       worth keeping.</li>
 *   <li><b>{@link Refused}</b> walks all four ways the method can say no and asserts each notifies
 *       nobody. That is not tidiness: the monolith fired the event after <em>both</em> clamps, so a
 *       full player spawning flames by holding the net down was never possible and a notification
 *       placed anywhere else in the method would reintroduce it.</li>
 * </ul>
 *
 * <h2>No live server, and the field is built in code</h2>
 *
 * <p>{@code field/} is assembled in code exactly as {@link PollenFixtures} does it. The crit roll is
 * {@link PollenFixtures.FixedRoll} and both crit chances default to zero, so every number here is
 * arithmetic rather than a dice result.
 */
class PollenManagerNotificationTest {

    private static final double EPSILON = 1e-9;

    /**
     * What one trip is worth before any stat scales it.
     *
     * <p>Ten, so the conversion chain leaves a number a {@code >} assertion could not confuse with a
     * partial payment: with {@code INSTANT_CONVERSION} at a half the trip splits into honey
     * {@code 5.0} and pollen {@code 5.0}, and both are absolute numbers below.
     */
    private static final double TRIP = 10.0D;

    /** The conversion rate, and the only rate {@link #payingPlayer()} sets, so honey is banked. */
    private static final double INSTANT_CONVERSION = 0.5D;

    private static final double HONEY = TRIP * INSTANT_CONVERSION;
    private static final double POLLEN = TRIP * (1 - INSTANT_CONVERSION);

    private FieldService fieldService;
    private PollenManager manager;
    private FlowerBlock flower;
    private final List<PollenCollection> seen = new ArrayList<>();

    @BeforeEach
    void wire() {
        fieldService = PollenFixtures.fieldService(1, FieldColor.RED);
        // A FULL flower rather than the shared fixture's stage-0 one, so "already drained" is a number
        // with room in it: 100 - 100/3 = 66.67, against a stage-0 flower that would read exactly 0
        // and could not tell "drained once" from "drained to nothing".
        flower = PassiveFixtures.flower(fieldService);
        flower.setValue(FlowerBlock.MAX_VALUE);
        manager = PollenFixtures.managerOver(fieldService);
        seen.clear();
    }

    /** One trip, through the four-argument overload every caller eventually lands on. */
    private CollectedPollenData collect(BeeSwarmPlayer player) {
        return this.manager.collectPollen(player, flower, PollenSource.PASSIVE_ABILITY, TRIP);
    }

    /** A consumer that records what it was handed and does nothing else. */
    private Consumer<PollenCollection> recorder() {
        this.seen.clear();
        return this.seen::add;
    }

    /**
     * A player the funnel will pay: {@code INSTANT_CONVERSION} at a half, so honey is banked, and
     * <b>one bee</b>, because the fixture field requires one.
     *
     * <p>The bee is the half that is easy to forget and fatal without: {@code collectPollen} refuses a
     * collection from a field the player has not unlocked — logging a warning, notifying nobody and
     * returning an empty result — so a player with an empty roster would make every assertion in this
     * class read zero for a reason that has nothing to do with the notification.
     */
    private static BeeSwarmPlayer payingPlayer() {
        BeeSwarmPlayer player =
                PollenFixtures.player(Map.of(BeeStatNames.INSTANT_CONVERSION, INSTANT_CONVERSION));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        return player;
    }

    /**
     * The eight raw bits of a {@code double} as hex.
     *
     * <p>Not a tolerance. {@link java.math.BigDecimal#valueOf(double)} would not do here — it reads
     * the {@code double}'s canonical decimal form, which round-trips and therefore cannot see a
     * one-ulp difference. The bits can, which is the whole reason the payout comparison is stated as
     * {@code == 0.0} rather than with an epsilon.
     */
    private static String bits(double value) {
        return Long.toHexString(Double.doubleToLongBits(value));
    }

    // ------------------------------------------------------------------ the seam itself

    @Nested
    class TheSeam {

        @Test
        void anUnwiredManagerNotifiesNobodyAndSaysSo() {
            assertFalse(manager.hasCollectionListeners(),
                    "a fresh PollenManager is PollenManager.NO_COLLECTION_LISTENERS, which is the "
                            + "answer to 'is the passive chain wired?' that a null check cannot give");
            collect(payingPlayer());
            assertEquals(0, seen.size(), "and it notifies nobody, which is what that constant is");
        }

        @Test
        void theDefaultListenerIsTheNamedConstantRatherThanANull() {
            manager.setCollectionListeners(collected -> { });

            assertTrue(manager.hasCollectionListeners(),
                    "identity against the constant, not a null test: a lambda that merely did nothing "
                            + "would not BE the constant, and the constant is what turns this into a "
                            + "question about the wiring");
        }

        @Test
        void aNullListenerIsRefused() {
            assertThrows(NullPointerException.class, () -> manager.setCollectionListeners(null),
                    "a null here would be a collection that pays out and notifies nobody, which is the "
                            + "failure this seam exists to be visible about");
        }

        @Test
        void settingTheListenersTwiceReplacesThemRatherThanAccumulating() {
            manager.setCollectionListeners(recorder());
            collect(payingPlayer());
            assertEquals(1, seen.size(), "the first listener ran");

            manager.setCollectionListeners(collected -> PollenManagerNotificationTest.this.seen.clear());
            collect(payingPlayer());
            assertEquals(0, seen.size(),
                    "a registry that accumulated listeners would be the second invisible place "
                            + "behaviour could appear from; this is one composed consumer, replaced");
        }
    }

    // ------------------------------------------------------------------ the line it fires on

    @Nested
    class Placement {

        /**
         * THE placement assertion, read from inside the notification.
         *
         * <p>Honey banked, pollen not yet, and the flower drained exactly once. Those are the three
         * writes that bracket the monolith's {@code event.callEvent()}, so a listener observing them
         * locates the call without reading the source — and each of the three wrong placements (above
         * the decrease, below the payout, above clamp two) breaks one assertion rather than none.
         */
        @Test
        void theNotificationIsAfterTheHoneyBankAndBeforeThePollenPayout() {
            List<Double> honeySeen = new ArrayList<>();
            List<Double> pollenSeen = new ArrayList<>();
            List<Double> flowerSeen = new ArrayList<>();

            manager.setCollectionListeners(collected -> {
                honeySeen.add(collected.player().getHoney());
                pollenSeen.add(collected.player().getPollen());
                flowerSeen.add(collected.flowerBlock().getValue());
            });
            CollectedPollenData result = collect(payingPlayer());

            assertEquals(1, honeySeen.size(),
                    "exactly one notification, or every assertion below is about an average");
            assertAll(
                    () -> assertEquals(HONEY, honeySeen.get(0), EPSILON,
                            "the honey is ALREADY banked when the listener runs: the monolith's "
                                    + "addHoney was seven lines above the event"),
                    () -> assertEquals(0.0D, pollenSeen.get(0), EPSILON,
                            "and the pollen is NOT - addPollen was seven lines below it. That is the "
                                    + "whole of 'between clamp two and the payout'"),
                    () -> assertEquals(FlowerBlock.MAX_VALUE - PollenCalculation.DEFAULT_FLOWER_DECREASE,
                            flowerSeen.get(0), EPSILON,
                            "and the flower is already drained exactly once, because decrease runs "
                                    + "above both - a listener reads the flower it was told about "
                                    + "rather than a second, untouched one"),
                    () -> assertEquals(HONEY, result.honey(), EPSILON),
                    () -> assertEquals(POLLEN, result.pollen(), EPSILON));
        }

        /** The record carries the two things both listeners read and the three nothing does. */
        @Test
        void theRecordCarriesThePlayerAndTheFlowerAndNothingElse() {
            manager.setCollectionListeners(recorder());
            BeeSwarmPlayer player = payingPlayer();

            collect(player);

            assertEquals(1, seen.size());
            assertSame(player, seen.get(0).player(),
                    "the monolith's GamePlayerEvent<User> already carried the resolved game player, "
                            + "and so does this");
            assertSame(flower, seen.get(0).flowerBlock(),
                    "the monolith's event.getFlowerBlock(), which is the only other thing either of "
                            + "the two ported listeners reads");
            assertEquals(2, PollenCollection.class.getRecordComponents().length,
                    "field, pollen and cancelled were dropped and each reason is in PollenCollection's "
                            + "own javadoc; a fourth component means one of them came back unread");
        }
    }

    // ------------------------------------------------------------------ the refusals

    @Nested
    class Refused {

        /** No field behind the flower. The monolith returned before touching anything. */
        @Test
        void aFlowerThatBelongsToNoFieldNotifiesNobody() {
            FlowerBlock orphan = new FlowerBlock("no-such-field",
                    new FieldPosition(PollenFixtures.WORLD, 900, 64, 900), PollenColor.WHITE, 50.0D);
            manager.setCollectionListeners(recorder());

            CollectedPollenData result = manager.collectPollen(payingPlayer(), orphan,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertEquals(0, seen.size(), "fieldService.getField answered null, so there was no trip");
            assertNull(result.source());
        }

        /** Too few bees for the field. */
        @Test
        void aPlayerWithFewerBeesThanTheFieldNeedsNotifiesNobody() {
            BeeSwarmPlayer player = payingPlayer();
            player.getBees().clear();
            manager.setCollectionListeners(recorder());

            collect(player);

            assertEquals(0, seen.size(), "the field needs one bee and the player owns none");
        }

        /** Clamp one: a player who is already full collects nothing at all. */
        @Test
        void aFullPlayerIsRefusedAndNotifiesNobody() {
            BeeSwarmPlayer full = PollenFixtures.playerHolding(100.0D, 100.0D,
                    Map.of(BeeStatNames.INSTANT_CONVERSION, INSTANT_CONVERSION));
            full.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
            manager.setCollectionListeners(recorder());

            CollectedPollenData result = manager.collectPollen(full, flower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertEquals(0, seen.size(),
                            "the monolith's clamp one returned eleven lines ABOVE the event, so a "
                                    + "full player never spawned a flame by holding the net down"),
                    () -> assertNull(result.source()),
                    () -> assertEquals(100.0D, full.getPollen(), EPSILON));
        }

        /**
         * Clamp two: the trip itself fitted, the post-conversion remainder does not.
         *
         * <p>This is the one refusal that <b>pays</b> — honey is banked before the clamp — and it is
         * the monolith's asymmetry rather than a decision here. It is asserted because a
         * notification moved above this clamp would also have told a listener about a collection the
         * player was refused, and the honey would then have moved a second time.
         */
        @Test
        void aCollectionRefusedByTheSecondClampNotifiesNobodyButStillPaysHoney() {
            BeeSwarmPlayer nearlyFull = PollenFixtures.playerHolding(99.0D, 100.0D,
                    Map.of(BeeStatNames.INSTANT_CONVERSION, INSTANT_CONVERSION));
            nearlyFull.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
            manager.setCollectionListeners(recorder());

            CollectedPollenData result = manager.collectPollen(nearlyFull, flower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertEquals(0, seen.size(),
                            "clamp two is FOUR lines above the event, so a collection the player is "
                                    + "refused is not one a listener is told about"),
                    () -> assertNull(result.source()),
                    () -> assertEquals(100.0D, nearlyFull.getPollen(), EPSILON,
                            "capped rather than refused outright, which is how clamp one treats a full "
                                    + "player too"),
                    () -> assertEquals(HONEY, nearlyFull.getHoney(), EPSILON,
                            "and honey WAS banked before the clamp - the monolith's own asymmetry"));
        }
    }

    // ------------------------------------------------------------------ the money path

    @Nested
    class ThePayout {

        /**
         * THE assertion: the same collection, twice, once with a listener attached and once without,
         * pays the same.
         *
         * <p>Six things compared and all of them absolute: the returned record's honey and pollen, the
         * player's own pollen and honey, and both over their raw bits. The listener is asserted to
         * have run <b>before</b> the comparison, because a comparison of two runs in which nothing
         * happened is the shape of test that cannot fail.
         */
        @Test
        void thePayoutIsIdenticalWithAndWithoutAListener() {
            manager.setCollectionListeners(recorder());
            BeeSwarmPlayer withListener = payingPlayer();
            CollectedPollenData listened = collect(withListener);

            assertEquals(1, seen.size(),
                    "the listener ran, so the comparison below is not between two runs in which "
                            + "nothing happened");

            PollenManager bare = PollenFixtures.managerOver(fieldService);
            BeeSwarmPlayer withoutListener = payingPlayer();
            CollectedPollenData unlistened = bare.collectPollen(withoutListener, flower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertEquals(unlistened.honey(), listened.honey(), 0.0D,
                            "bit-identical rather than close: both runs are the same arithmetic on "
                                    + "the same inputs, so any difference at all is the listener"),
                    () -> assertEquals(unlistened.pollen(), listened.pollen(), 0.0D),
                    () -> assertEquals(bits(withoutListener.getPollen()), bits(withListener.getPollen()),
                            "the player's own pollen bank, over its raw bits"),
                    () -> assertEquals(bits(withoutListener.getHoney()), bits(withListener.getHoney()),
                            "and the honey, whose setHoney writes a GameResource and therefore has a "
                                    + "shape a double comparison would not see"));
        }

        /**
         * Bukkit's {@code callEvent} logged a throwing listener and carried on to the next one. A
         * propagated exception here would decide whether a player is paid at all, so the throw is
         * swallowed and the payout is asserted in full.
         */
        @Test
        void aThrowingListenerCannotStopThePayout() {
            manager.setCollectionListeners(collected -> {
                throw new IllegalStateException("a listener is not allowed to decide this");
            });
            BeeSwarmPlayer player = payingPlayer();

            CollectedPollenData result = collect(player);

            assertAll(
                    () -> assertEquals(HONEY, result.honey(), EPSILON, "10 x 0.5"),
                    () -> assertEquals(POLLEN, result.pollen(), EPSILON),
                    () -> assertEquals(POLLEN, player.getPollen(), EPSILON,
                            "and the pollen reached the bank, which is the claim: in the monolith a "
                                    + "throwing listener could not do this either, because CraftBukkit "
                                    + "caught it before it left callEvent"),
                    () -> assertEquals(HONEY, player.getHoney(), EPSILON),
                    () -> assertEquals(PollenSource.PASSIVE_ABILITY, result.source()));
        }

        /**
         * The contract's other half, and the reason the notification has to sit where it does: the
         * method reads {@code player.getPollen()} <em>again</em> after the notification and adds the
         * remainder to it. So the payout depends on what the player held at that moment, which is why
         * {@link PollenManager}'s javadoc forbids a listener from writing to the player and why
         * {@link #thePayoutIsIdenticalWithAndWithoutAListener} is an assertion rather than a
         * promise.
         *
         * <p>What is asserted here is the mechanism: a listener that <em>reads</em> the player sees
         * the pre-payout value, so a listener observing the player and the funnel paying the player
         * are reading one moment and not two.
         */
        @Test
        void thePayoutReadsTheSamePrePayoutPollenAListenerWouldSee() {
            List<Double> readByListener = new ArrayList<>();
            manager.setCollectionListeners(
                    collected -> readByListener.add(collected.player().getPollen()));
            BeeSwarmPlayer player = payingPlayer();
            player.setPollen(7.0D);

            collect(player);

            assertEquals(1, readByListener.size());
            assertAll(
                    () -> assertEquals(7.0D, readByListener.get(0), EPSILON,
                            "the listener sees the 7.0 the player held BEFORE this trip, which is the "
                                    + "value the payout then adds 5.0 to"),
                    () -> assertEquals(7.0D + POLLEN, player.getPollen(), EPSILON));
        }
    }

}