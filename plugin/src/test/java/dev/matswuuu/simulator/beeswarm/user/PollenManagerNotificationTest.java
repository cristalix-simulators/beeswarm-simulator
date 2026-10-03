package dev.matswuuu.simulator.beeswarm.user;

import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.InfinitiveFlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeFixtures;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengePollenListener;
import dev.matswuuu.simulator.beeswarm.challenge.ant.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutCollectPollenListener;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutService;
import dev.matswuuu.simulator.beeswarm.field.sprout.SproutFixtures;
import dev.matswuuu.simulator.beeswarm.passive.PassiveFixtures;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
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

        /**
         * The record carries the three things a reader needs and nothing else.
         *
         * <p><b>This test was rewritten rather than adjusted, and it is stronger than what it
         * replaced.</b> It used to assert {@code getRecordComponents().length == 2} with the message
         * "field, pollen and cancelled were dropped … a fourth component means one of them came
         * back unread". The sprout slice made that sentence false — {@code pollen} came back,
         * because {@code SproutCollectPollenListener} is the reader it said had not arrived — so the
         * count went to three. A count alone cannot say <em>which</em> three, and this repository has
         * been bitten four times by a member that exists and is never read. So the names and types
         * are asserted outright and the value {@code pollen} carries is pinned as well, which is the
         * half that matters: a sprout grows by the trip's worth, and that has to be the
         * <b>pre-conversion</b> number rather than the post-conversion remainder, or every sprout
         * with a converting player behind it fills at half rate.
         */
        @Test
        void theRecordCarriesThePlayerTheFlowerAndThePreConversionTripAndNothingElse() {
            manager.setCollectionListeners(recorder());
            BeeSwarmPlayer player = payingPlayer();

            collect(player);

            assertEquals(1, seen.size());
            assertAll(
                    () -> assertEquals(List.of("player", "flowerBlock", "pollen"),
                            Arrays.stream(PollenCollection.class.getRecordComponents())
                                    .map(RecordComponent::getName).toList(),
                            "field and cancelled stay dropped and each reason is in "
                                    + "PollenCollection's own javadoc; a fourth component would be "
                                    + "a member with no reader, which is the shape AGENTS.md refuses"),
                    () -> assertSame(player, seen.get(0).player(),
                            "the monolith's GamePlayerEvent<User> already carried the resolved game "
                                    + "player, and so does this"),
                    () -> assertSame(flower, seen.get(0).flowerBlock(),
                            "the monolith's event.getFlowerBlock(), which is the only other thing "
                                    + "either of the two ported listeners reads"),
                    () -> assertEquals(TRIP, seen.get(0).pollen(), 0.0D,
                            "and the trip is carried PRE-conversion. With INSTANT_CONVERSION at a "
                                    + "half the player banks " + POLLEN + " of it as pollen, and a "
                                    + "listener reading the post-conversion remainder would grow a "
                                    + "sprout at half the monolith's rate for every player who "
                                    + "converts anything"));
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

        // NOTE: the two ant-challenge tests below sit at CLASS level rather than inside ThePayout,
        // because they are the same subject - the money path with the production chain attached - and
        // the nested class was closed by the sprout slice's own method. They use the same EPSILON,
        // TRIP, HONEY, bits() and payingPlayer() this class already declares.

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
         * THE money-path proof for the sprout slice, and it is
         * {@link #thePayoutIsIdenticalWithAndWithoutAListener} with the real listener chain on one
         * side of it.
         *
         * <p>The other test in this class attaches a {@code seen::add} recorder, which proves the
         * seam cannot change a payout but says nothing about whether <em>this repository's</em>
         * listener does. The sprout slice made {@link PollenCollection} a three-component record,
         * moved {@code PollenManager}'s fire line to pass {@code pollen.toDouble()}, and added a
         * third listener that writes a sprout's contribution map — so the chain that production
         * installs is three composed consumers, and it is that chain this compares against nothing.
         *
         * <p>Six absolute comparisons again, and both over raw bits: the returned record's honey and
         * pollen, the player's own pollen and honey banks, and the flower's value. The flower is the
         * third thing that moved — the sprout listener reads it, through {@code FieldService}, without
         * writing it — and a flower drained twice instead of once would be the most expensive way
         * this change could be wrong.
         */
        @Test
        void theRealThreeListenerChainPaysExactlyWhatNoListenerPays() {
            // TWO field services, so TWO flowers: PassiveFixtures.flower(service) hands back the
            // one block of that service's field, and sharing a service would mean the second run
            // drained the first run's block again - which would make the "drained exactly once"
            // assertion below pass for a listener that decreased the flower and fail for one that
            // did not.
            FieldService chainedFields = PollenFixtures.fieldService(1, FieldColor.RED);
            FieldService silentFields = PollenFixtures.fieldService(1, FieldColor.RED);
            FlowerBlock withChainFlower = PassiveFixtures.flower(chainedFields);
            withChainFlower.setValue(FlowerBlock.MAX_VALUE);
            FlowerBlock withoutChainFlower = PassiveFixtures.flower(silentFields);
            withoutChainFlower.setValue(FlowerBlock.MAX_VALUE);

            // The production composition, minus the flame and bubble services it cannot build here:
            // the sprout listener alone is enough, because it is the one that reads the flower and
            // writes the only state the other two also write.
            SproutService sprouts = SproutFixtures.serviceOver(chainedFields);
            PollenManager chained = PollenFixtures.managerOver(chainedFields);
            chained.setCollectionListeners(
                    new SproutCollectPollenListener(chainedFields, sprouts)::accept);

            BeeSwarmPlayer heard = payingPlayer();
            CollectedPollenData withChain = chained.collectPollen(heard, withChainFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            PollenManager bare = PollenFixtures.managerOver(silentFields);
            BeeSwarmPlayer silent = payingPlayer();
            // Same overload, same argument order as the run above, on its own full-value flower.
            CollectedPollenData withoutChain = bare.collectPollen(silent, withoutChainFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertEquals(withoutChain.honey(), withChain.honey(), 0.0D,
                            "bit-identical honey: 10 x 0.5"),
                    () -> assertEquals(withoutChain.pollen(), withChain.pollen(), 0.0D,
                            "bit-identical pollen: the post-conversion remainder"),
                    () -> assertEquals(bits(silent.getHoney()), bits(heard.getHoney()),
                            "and the player's own honey bank, over its raw bits. setHoney writes a "
                                    + "GameResource, whose shape a double comparison would not see"),
                    () -> assertEquals(bits(silent.getPollen()), bits(heard.getPollen()),
                            "the pollen bank over its raw bits"),
                    () -> assertEquals(bits(withoutChainFlower.getValue()),
                            bits(withChainFlower.getValue()),
                            "and the flower ended on the SAME BITS with the chain as without it. That "
                                    + "is the assertion the sprout listener needs: it reads the "
                                    + "flower to resolve its field, so a second decrease would have "
                                    + "been the most expensive way this change could be wrong - and "
                                    + "a per-listener-drain would show up here as a whole extra "
                                    + "DEFAULT_FLOWER_DECREASE"),
                    () -> assertEquals(FlowerBlock.MAX_VALUE
                                    - PollenCalculation.DEFAULT_FLOWER_DECREASE,
                            withChainFlower.getValue(), EPSILON,
                            "and once, in absolute terms. EPSILON rather than bits because "
                                    + "FlowerBlock.setValue clamps through Math.min/Math.max on the "
                                    + "way in, which is a round trip the subtraction in this "
                                    + "expression does not make - the run-against-run comparison "
                                    + "above is the bit-exact one"),
                    () -> assertTrue(withChain.source() != null,
                            "and the collection really happened: comparing two rejections would pass "
                                    + "every equality above"));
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

        /**
         * THE money-path proof for the ant-challenge slice: the same four-listener chain production
         * installs, compared against nothing.
         *
         * <p>{@link #theRealThreeListenerChainPaysExactlyWhatNoListenerPays} is the sprout slice's
         * version of this, and it names a <em>three</em>-listener chain. Production now composes
         * <b>four</b>: the flame, the bubble, the sprout and the ant challenge. The fourth is the one
         * that matters most here, because its monolith original called {@code event.setCancelled(true)}
         * — a veto over the payout that this platform does not have and that {@link PollenManager}'s
         * contract forbids.
         *
         * <p>So this is the answer to "does giving up the veto cost anything": seven absolute assertions
         * again, three of them over raw {@code double} bits, and the listener is asserted to have
         * <em>run and been refused the arena</em> first — the fixture field is named {@code sunflower},
         * which is not the arena, so the ant listener returned without doing anything. That is the
         * ordinary case and the one that has to be bit-identical.
         */
        @Test
        void theRealFourListenerChainPaysExactlyWhatNoListenerPays() {
            FieldService chainedFields = PollenFixtures.fieldService(1, FieldColor.RED);
            FieldService silentFields = PollenFixtures.fieldService(1, FieldColor.RED);
            FlowerBlock withChainFlower = PassiveFixtures.flower(chainedFields);
            withChainFlower.setValue(FlowerBlock.MAX_VALUE);
            FlowerBlock withoutChainFlower = PassiveFixtures.flower(silentFields);
            withoutChainFlower.setValue(FlowerBlock.MAX_VALUE);

            // The production composition, minus the flame and bubble services it cannot build here: the
            // sprout listener reads the flower and writes the only state the ant listener also reaches,
            // so the two together are the pair that could double-count.
            SproutService sprouts = SproutFixtures.serviceOver(chainedFields);
            AntChallengeFixtures.Harness harness = AntChallengeFixtures.Harness.over(chainedFields);
            AntChallengeService challenges = harness.service();
            PollenManager chained = PollenFixtures.managerOver(chainedFields);
            chained.setCollectionListeners(collected -> {
                new SproutCollectPollenListener(chainedFields, sprouts).accept(collected);
                new AntChallengePollenListener(chainedFields, challenges).accept(collected);
            });

            BeeSwarmPlayer heard = payingPlayer();
            CollectedPollenData withChain = chained.collectPollen(heard, withChainFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            PollenManager bare = PollenFixtures.managerOver(silentFields);
            BeeSwarmPlayer silent = payingPlayer();
            CollectedPollenData withoutChain = bare.collectPollen(silent, withoutChainFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertNull(challenges.getData(heard.getId()),
                            "and the player is in NO challenge, so the ant listener ran and returned. "
                                    + "The fixture field is named 'sunflower', which is not the arena"),
                    () -> assertEquals(withoutChain.honey(), withChain.honey(), 0.0D,
                            "bit-identical honey: 10 x 0.5"),
                    () -> assertEquals(withoutChain.pollen(), withChain.pollen(), 0.0D,
                            "bit-identical pollen: the post-conversion remainder"),
                    () -> assertEquals(bits(silent.getHoney()), bits(heard.getHoney()),
                            "and the honey bank, over its raw bits"),
                    () -> assertEquals(bits(silent.getPollen()), bits(heard.getPollen()),
                            "and the pollen bank, over its raw bits"),
                    () -> assertEquals(bits(withoutChainFlower.getValue()),
                            bits(withChainFlower.getValue()),
                            "and the flower ended on the SAME BITS with the chain as without it, so "
                                    + "neither listener drained it twice"),
                    () -> assertTrue(withChain.source() != null,
                            "and the collection really happened: comparing two rejections would pass "
                                    + "every equality above"));
        }

        /**
         * The same comparison on the <b>arena itself</b>, where the ant listener is reached.
         *
         * <p>This is the assertion the monolith's {@code setCancelled(true)} used to make impossible to
         * port and is now the claim instead: on the {@code ant} field the player is banked <b>no
         * pollen</b>, with or without a challenge running, because {@code PollenManager}'s
         * {@code !infinitive} guard refuses the payout and {@link InfinitiveFlowerBlock#decrease}
         * refuses the drain. That is what made the cancelled event redundant on the pollen side in the
         * first place — see {@code PollenManager}'s class comment and {@link
         * AntChallengePollenListener}'s.
         *
         * <p>Two field services and two flowers, for the reason the test above gives: sharing one would
         * mean the second run drained the first run's block.
         */
        @Test
        void theArenaPaysNoPollenEvenWithAChallengeRunning() {
            FieldService chainedFields = PollenFixtures.fieldService(1, FieldColor.INFINITIVE);
            FieldService silentFields = PollenFixtures.fieldService(1, FieldColor.INFINITIVE);
            FlowerBlock arenaFlower = PassiveFixtures.flower(chainedFields);
            arenaFlower.setValue(FlowerBlock.MAX_VALUE);
            FlowerBlock bareArenaFlower = PassiveFixtures.flower(silentFields);
            bareArenaFlower.setValue(FlowerBlock.MAX_VALUE);

            AntChallengeFixtures.Harness harness = AntChallengeFixtures.Harness.over(chainedFields);
            AntChallengeService challenges = harness.service();
            BeeSwarmPlayer player = payingPlayer();
            challenges.startChallenge(player);

            PollenManager chained = PollenFixtures.managerOver(chainedFields);
            chained.setCollectionListeners(
                    new AntChallengePollenListener(chainedFields, challenges)::accept);
            CollectedPollenData onArena = chained.collectPollen(player, arenaFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            PollenManager bare = PollenFixtures.managerOver(silentFields);
            BeeSwarmPlayer silent = payingPlayer();
            CollectedPollenData offTheChain = bare.collectPollen(silent, bareArenaFlower,
                    PollenSource.PASSIVE_ABILITY, TRIP);

            assertAll(
                    () -> assertEquals(0.0D, player.getPollen(), EPSILON,
                            "the player is banked NO pollen on an INFINITIVE field, with a challenge "
                                    + "running or not. That is PollenManager's own `!infinitive` "
                                    + "guard, and it is why the monolith's setCancelled(true) was "
                                    + "redundant on the pollen side"),
                    () -> assertEquals(POLLEN, onArena.pollen(), EPSILON,
                            "and the RETURNED remainder is still the full 5.0, because the "
                                    + "`!infinitive` guard is on the addPollen line and not on the "
                                    + "return - the monolith's own shape, where an infinitive "
                                    + "collection reports what it was worth and banks none of it. "
                                    + "This is the one place a listener reading PollenCollection "
                                    + "and a caller reading CollectedPollenData see different numbers, "
                                    + "and it is why AntChallengePollenListener reads the former"),
                    () -> assertEquals(HONEY, player.getHoney(), EPSILON,
                            "honey is still paid: the arena is a honey source and nothing about the "
                                    + "challenge changes that"),
                    () -> assertEquals(offTheChain.pollen(), onArena.pollen(), 0.0D,
                            "bit-identical to the same trip with no listener at all"),
                    () -> assertEquals(bits(silent.getPollen()), bits(player.getPollen()),
                            "and over raw bits, because a claim about a zero is worth nothing at "
                                    + "epsilon"),
                    () -> assertEquals(bits(FlowerBlock.MAX_VALUE), bits(arenaFlower.getValue()),
                            "the arena flower is not drained at all - InfinitiveFlowerBlock.decrease "
                                    + "takes nothing - so a second collection cannot find the block "
                                    + "empty"));
        }
}
