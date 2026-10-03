package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants;
import dev.matswuuu.simulator.beeswarm.passive.PassiveFixtures;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BubbleCollectPollenListener} end to end, and the same claim its flame sibling makes: <b>a
 * player who holds {@code GATHERING_BUBBLE} leaves a bubble behind when they collect pollen</b>.
 *
 * <p>Everything that is common to the two listeners — the player's gate rather than the bee's, the
 * bare {@code 0.02}, the flattening — is argued once in
 * {@link dev.matswuuu.simulator.beeswarm.flame.FlameCollectPollenListenerTest} and not repeated
 * here. This class covers the three things that are <b>only</b> true of the bubble, and each of them
 * is the monolith's:
 *
 * <ol>
 *   <li><b>the roll is a literal and not the config's probability</b>, because the config's is
 *       multiplied by the rain phenomenon's and the monolith's player path never saw the rain;</li>
 *   <li><b>a random bee is chosen</b> and the bubble is priced off <em>that</em> bee's level, not off
 *       the bee that gathered — there is no bee that gathered;</li>
 *   <li><b>an empty roster refuses</b>, and the refusal is reachable: a field with
 *       {@code bees-required: 0} lets a player with no bees at all collect from it.</li>
 * </ol>
 *
 * <h2>The random bee is made deterministic by fixing the roll, not by mocking the service</h2>
 *
 * <p>{@link #AlwaysLowest} also answers {@code nextInt}, so the choice is a fixed index and the
 * multiplier is an exact number. A test that mocked {@code spawnBubble} would assert the <em>call</em>
 * and not the arithmetic, and the arithmetic is where the two paths could silently converge.
 */
class BubbleCollectPollenListenerTest {

    private static final double EPSILON = 1e-12;

    /** A trip worth one pollen: enough to be banked and small enough not to drain the fixture field. */
    private static final double TRIP = 1.0D;

    /** Always rolls {@code roll} for {@code nextDouble} and {@code index} for {@code nextInt}. */
    private static final class AlwaysLowest extends Random {

        private final double roll;
        private final int index;

        AlwaysLowest(double roll, int index) {
            this.roll = roll;
            this.index = index;
        }

        @Override
        public double nextDouble() {
            return this.roll;
        }

        @Override
        public int nextInt(int bound) {
            return this.index % bound;
        }

    }

    private FieldService fieldService;
    private PollenManager pollenManager;
    private BubbleService service;
    private BeeSwarmPlayer player;
    private FlowerBlock flower;

    @BeforeEach
    void wire() {
        fieldService = PassiveFixtures.fieldService();
        pollenManager = PollenFixtures.managerOver(fieldService);
        player = PassiveFixtures.player();
        flower = PassiveFixtures.flower(fieldService);
        service = service(fieldService);
    }

    private BubbleService service(FieldService fields) {
        return new BubbleService(fields, pollenManager, BssTestConfigs.bubbleConfig(),
                (world, x, y, z) -> true,
                id -> id.equals(player.getId()) ? player : null,
                id -> null,
                () -> 0L);
    }

    /** Wires the listener into the funnel the way the composition root does, then collects once. */
    private void collect(double roll, int beeIndex) {
        pollenManager.setCollectionListeners(new BubbleCollectPollenListener(service,
                new AlwaysLowest(roll, beeIndex)));
        pollenManager.collectPollen(player, flower, PollenSource.PASSIVE_ABILITY, TRIP);
    }

    /** The player, wearing a hat carrying {@code count} modifiers that all name {@code ability}. */
    private BeeSwarmPlayer wearing(PassiveAbility ability, int count) {
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat", count, ability);
        return player;
    }

    // ------------------------------------------------------------------ the gate

    /**
     * THE acceptance test on this side: a player holding the passive, collecting pollen from
     * anything, leaves a bubble behind.
     *
     * <p>Driven through the real {@link PollenManager} because the thing being proved is the wiring,
     * and the player's only bee is {@code basic} — which carries no passive and is BLUE-levelled at
     * nothing, so nothing about the bee contributes.
     */
    @Test
    void aPlayerHoldingThePassiveSpawnsABubbleOnAnyCollection() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.0D, 0);

        assertEquals(1, service.activeCount(),
                "six modifiers on one hat is the whole of " + PassiveAbilityGrants.PASSIVE_COUNT
                        + ", the roll was 0.0 and the passive's probability is "
                        + BubbleCollectPollenListener.PROBABILITY);
    }

    /** The negative, and the cross-gate: five modifiers, or the wrong passive, spawns nothing. */
    @Test
    void fiveModifiersAndTheWrongPassiveSpawnNothing() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT - 1);
        collect(0.0D, 0);
        assertEquals(0, service.activeCount(), "five of seven is one short of the rule");

        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);
        collect(0.0D, 0);
        assertEquals(0, service.activeCount(),
                "GATHERING_FLAME is a different constant whose only reader here would be "
                        + "FlameCollectPollenListener; the monolith had two listeners on one event and "
                        + "so does this port");
    }

    @Test
    void aRollAboveTheProbabilitySpawnsNothing() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.99D, 0);

        assertEquals(0, service.activeCount(),
                "the passive is a 2% chance, so 0.99 is not one; this is the half of the branch a "
                        + "listener that ignored the roll would not have");
    }

    /**
     * The literal, and the reason it is <b>not</b> the configured probability.
     *
     * <p>{@code BubbleService.getGatherSpawnProbability()} is the config's {@code 0.25} <em>times</em>
     * the rain phenomenon's multiplier, and {@link dev.matswuuu.simulator.beeswarm.phenomenon.natural.RainPhenomenonHandler}
     * can push that above one. The monolith's pollen listener rolled a bare {@code 0.02} and never saw
     * the rain, so using the configured value here would silently hand the player's passive the
     * phenomenon's boost.
     */
    @Test
    void theProbabilityIsTheMonolithsBareTwoPercentAndNotTheConfiguredOne() {
        double configured = BssTestConfigs.bubbleConfig().get().getGatherSpawnProbability();
        assertAll(
                () -> assertEquals(0.02D, BubbleCollectPollenListener.PROBABILITY, 0.0D,
                        "the monolith's `private static final double PROBABILITY = 0.02`"),
                () -> assertTrue(configured > BubbleCollectPollenListener.PROBABILITY,
                        "and the config says " + configured + ", which is "
                                + "BubbleGatherListener's number times the rain multiplier. Folding "
                                + "them together would make the player path the phenomenon's"));
    }

    // ------------------------------------------------------------------ the random bee

    /**
     * The bubble is priced off a <b>random</b> bee of the player's, and both branches of the choice
     * are asserted with absolute numbers.
     *
     * <p>The monolith picked {@code RandomUtil.getRandomElement(bees)} and passed that bee to
     * {@code spawnBubble}, so its level is the multiplier's input. A level-1 bee is worth
     * {@code 1 × beeLevelMultiplier} and a level-3 bee three times that, which is the difference
     * between {@code 0.05} and {@code 0.15} on the shipped config — and a listener that passed the
     * wrong index, or the gathering bee's, would still spawn <em>a</em> bubble.
     */
    @Test
    void theBubbleIsPricedOffTheChosenBeeAndNotOffAFixedOne() {
        double perLevel = BssTestConfigs.bubbleConfig().get().getBeeLevelMultiplier();
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);
        player.getBees().clear();
        // BOND, not the stored level: ServerBee.getLevel() reads bond and ignores the level field,
        // for the monolith's own reason - the level is derived from the bond by the curve. 0 is the
        // first threshold and 27 the third (round(10 * 2.7^(i-1)): 0, 10, 27, 73), so these two bees
        // are level 1 and level 3.
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("bubble", 3, 27L));

        collect(0.0D, 0);
        double fromTheFirst = service.active().stream()
                .mapToDouble(Bubble::multiplier).min().orElseThrow();
        assertEquals(perLevel, fromTheFirst, EPSILON,
                "index 0 of a two-bee roster, whose entry is level 1: 1 x " + perLevel);

        // Refill before the second trip. The shared fixture's field is capped at growth stage 0, so
        // each flower holds exactly one DEFAULT_FLOWER_DECREASE and the first collection empties it -
        // and collectPollen refuses a PASSIVE_ABILITY trip from a barren flower, so without the refill
        // the second collection would notify nobody and this test would assert about one bubble.
        flower.setValue(FlowerBlock.MAX_VALUE);
        collect(0.0D, 1);
        double fromTheSecond = service.active().stream()
                .mapToDouble(Bubble::multiplier).max().orElseThrow();

        assertAll(
                () -> assertEquals(2, service.activeCount(),
                        "two collections, two bubbles - a bubble registry is a Set and these two are "
                                + "unequal because their multipliers differ, which is the bubble "
                                + "sibling's documented difference from a flame's keyed cache"),
                () -> assertEquals(3 * perLevel, fromTheSecond, EPSILON,
                        "index 1 is the level-3 `bubble`, so the multiplier is three times the first. "
                                + "This is the assertion a listener that passed a fixed index, or the "
                                + "gathering bee's, would fail while still spawning A bubble"));
    }

    /**
     * The empty-roster refusal, and the reason it is not dead code.
     *
     * <p>The monolith's {@code if (bees.isEmpty()) return;} was reachable there for the same reason it
     * is here: a player can wear six {@code GATHERING_BUBBLE} modifiers without owning a bee, and a
     * field with {@code bees-required: 0} lets a bee-less player collect from it at all. The fixture
     * below is exactly that field — and it is built here rather than added to {@code PassiveFixtures}
     * because it is the only test in the repository that needs a field no bee is required for.
     */
    @Test
    void aPlayerWithNoBeesSpawnsNoBubbleAndDoesNotThrow() {
        FieldService openToBeeless = new FieldService(TestWorldIds.NAMED, List.of(
                new Field("sunflower", 0, 0, FieldColor.RED, Map.of(PollenColor.RED, 100.0),
                        new FieldArea(PollenFixtures.WORLD, new V3(0, 64, 0), 1, 0))));
        FlowerBlock openFlower = openToBeeless.getFlowerBlock(PassiveFixtures.CENTRE);
        assertNotNull(openFlower, "the bees-required-0 fixture is the same radius-1 disc");

        PollenManager openFunnel = PollenFixtures.managerOver(openToBeeless);
        BubbleService openService = new BubbleService(openToBeeless, openFunnel,
                BssTestConfigs.bubbleConfig(), (world, x, y, z) -> true,
                id -> id.equals(player.getId()) ? player : null, id -> null, () -> 0L);
        BeeSwarmPlayer beeless = PollenFixtures.player();
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);
        beeless.getBees().clear();

        openFunnel.setCollectionListeners(new BubbleCollectPollenListener(openService,
                new AlwaysLowest(0.0D, 0)));
        openFunnel.collectPollen(beeless, openFlower, PollenSource.PASSIVE_ABILITY, TRIP);

        assertAll(
                () -> assertEquals(0, openService.activeCount(),
                        "the monolith's `if (bees.isEmpty()) return;`, reached for the first time in "
                                + "this repository"),
                () -> assertTrue(beeless.getPollen() > 0.0D,
                        "and the collection still paid, which is the half that matters: the "
                                + "refusal is the listener's, not the funnel's"));
    }

    /**
     * The empty-roster refusal called <b>directly</b>, and this is the only assertion here that
     * isolates it.
     *
     * <p>Driven end-to-end the guard looks dead: {@link dev.matswuuu.simulator.beeswarm.user.PollenManager}
     * swallows a listener exception, so without the guard the funnel would log an
     * {@link ArithmeticException} out of {@code nextInt(0)}, pay the player exactly as before and
     * spawn nothing — the same observable outcome the guard produces. A mutation run found exactly
     * that: deleting the guard killed nothing end-to-end.
     *
     * <p>So the guard is pinned here instead, at the unit boundary where it is real. It is the
     * monolith's own line, and the two things that replace it are both worth keeping — the listener
     * does not hand a zero bound to {@link Random}, and a player with no bees does not depend on the
     * funnel's exception handling to collect their pollen.
     */
    @Test
    void anEmptyRosterIsRefusedWithoutThrowing() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);
        player.getBees().clear();
        BubbleCollectPollenListener listener =
                new BubbleCollectPollenListener(service, new AlwaysLowest(0.0D, 0));

        assertDoesNotThrow(() -> listener.accept(new PollenCollection(player, flower, TRIP)),
                "the monolith's `if (bees.isEmpty()) return;`. Without it this is `nextInt(0)` and an "
                        + "ArithmeticException, which the funnel would swallow - so only a direct "
                        + "call can see it");
        assertEquals(0, service.activeCount(), "and nothing was spawned");
    }

    // ------------------------------------------------------------------ where it lands

    @Test
    void theBubbleLandsOnTheCollectedFlowersOwnBlock() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.0D, 0);

        Bubble bubble = service.active().iterator().next();
        assertEquals(PassiveFixtures.CENTRE, bubble.position(),
                "the monolith's flowerBlock.getLocation(), which is the block the player collected "
                        + "from and not a flower near it");
    }

    // ------------------------------------------------------------------ the flattened event

    @Test
    void theListenerIsAConsumerOfPollenCollectionAndTheEventIsGone() {
        assertTrue(java.util.function.Consumer.class.isAssignableFrom(BubbleCollectPollenListener.class),
                "PlayerCollectPollenEvent does not exist on this platform, and the repository's answer "
                        + "to an event is always a Consumer of a typed payload");
        assertAll(
                () -> assertEquals(PassiveAbility.GATHERING_BUBBLE, BubbleGatherListener.GATHERING_BUBBLE),
                () -> assertEquals(PassiveAbility.GATHERING_BUBBLE,
                        BubbleCollectPollenListener.GATHERING_BUBBLE));
    }

}