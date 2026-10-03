package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants;
import dev.matswuuu.simulator.beeswarm.passive.PassiveFixtures;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.user.PollenCollection;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link FlameCollectPollenListener} end to end, and the claim this slice has to make: <b>a player
 * who holds {@code GATHERING_FLAME} leaves a flame behind when they collect pollen</b>.
 *
 * <h2>This is the acceptance test the item asked for, corrected</h2>
 *
 * <p>The brief's stated acceptance test — "a {@code fire} or {@code demon} bee gathering pollen now
 * produces a flame, and a {@code bubble} or {@code diamond} bee produces a bubble" — was
 * <b>already passing at HEAD</b>, in {@code FlameGatherListenerTest.aFireBeeGatheringSpawnsAFlame}
 * and its bubble sibling, wired by the flame/bubble slice and held down by mutation M9 and M10. It
 * asks about the <b>bee type's</b> passive, which is {@link FlameGatherListener}'s gate.
 *
 * <p>The two listeners this slice ports ask a different question — the <b>player's</b> passive, off
 * a modifier — and their producer was {@code PlayerCollectPollenEvent}, which nothing fired. So the
 * acceptance test here is that one, and the difference is not a detail: a {@code basic} bee gathering
 * for a player who wears six flame modifiers spawns a flame, and nothing about the bee matters.
 *
 * <h2>The gate is the six-of-seven rule, and it is asserted from the wrong side too</h2>
 *
 * <p>{@link PassiveAbilityGrants} owns the rule; this class asserts that reaching it needs what it
 * says — six modifiers on ONE equipped hat — and that five do not. The threshold itself is
 * {@code PassiveAbilityGrantsTest}'s; what is new is that the answer now has a consequence a player
 * can see.
 *
 * <h2>The multiplier is the red-bee one, and that is asserted with absolute numbers</h2>
 *
 * <p>The monolith's player path has no bee to name: it sums {@code redBeeMultiplier} over every RED
 * bee the player owns. One RED bee is worth the shipped {@code 0.02} and two are worth {@code 0.04},
 * and a colourless bee is worth nothing — so a flame for a player whose only bee is {@code basic} is
 * spawned with a multiplier of zero, which is the monolith's behaviour and is asserted rather than
 * smoothed into a "no spawn".
 *
 * <h2>The roll is a number, not a hope</h2>
 *
 * <p>{@link #AlwaysLowest} returns a fixed value, {@code 0.0} below every probability and {@code
 * 0.99} above {@link FlameCollectPollenListener#PROBABILITY}. Both ends are asserted, because a
 * listener that ignored the roll would pass only the first — and the literal {@code 0.02} is
 * asserted against the constant rather than read through it, for the reason
 * {@code WalkingPassiveServiceTest} records about asserting against your own constant.
 */
class FlameCollectPollenListenerTest {

    private static final double EPSILON = 1e-12;

    /** A trip worth one pollen: enough to be banked and small enough not to drain the fixture field. */
    private static final double TRIP = 1.0D;

    /** Always rolls one value, so nothing but the gate can stop a spawn. */
    private static final class AlwaysLowest extends Random {

        private final double roll;

        AlwaysLowest(double roll) {
            this.roll = roll;
        }

        @Override
        public double nextDouble() {
            return this.roll;
        }

    }

    private FieldService fieldService;
    private PollenManager pollenManager;
    private FlameService service;
    private BeeSwarmPlayer player;
    private FlowerBlock flower;

    @BeforeEach
    void wire() {
        fieldService = PassiveFixtures.fieldService();
        pollenManager = PollenFixtures.managerOver(fieldService);
        player = PassiveFixtures.player();
        flower = PassiveFixtures.flower(fieldService);
        service = new FlameService(fieldService, pollenManager,
                new BssEffectService(BssTestConfigs.statService(), () -> 0L, List::of),
                BssTestConfigs.flameConfig(),
                BssTestConfigs.beeTypeConfig(),
                id -> id.equals(player.getId()) ? player : null,
                id -> null,
                () -> 0L);
    }

    /** Wires the listener into the funnel the way the composition root does, then collects once. */
    private void collect(double roll) {
        pollenManager.setCollectionListeners(new FlameCollectPollenListener(service,
                new AlwaysLowest(roll)));
        pollenManager.collectPollen(player, flower, PollenSource.PASSIVE_ABILITY, TRIP);
    }

    /** The player, wearing a hat carrying {@code count} modifiers that all name {@code ability}. */
    private BeeSwarmPlayer wearing(PassiveAbility ability, int count) {
        PassiveFixtures.equip(player, EquipmentSlot.HAT, "hat", count, ability);
        return player;
    }

    // ------------------------------------------------------------------ the gate

    /**
     * THE acceptance test: a player holding the passive, collecting pollen from anything, leaves a
     * flame behind.
     *
     * <p>Driven through the real {@link PollenManager} rather than by calling the listener directly,
     * because the thing being proved is the <em>wiring</em>: three slices failed to produce it and
     * the failure was always the missing call site rather than the listener's body.
     *
     * <p>The player's only bee is {@code basic}, which carries no passive — so nothing about the
     * gathering bee contributes here and the flame is unambiguously the player's.
     */
    @Test
    void aPlayerHoldingThePassiveSpawnsAFlameOnAnyCollection() {
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.0D);

        assertEquals(1, service.activeCount(),
                "six modifiers on one hat is the whole of " + PassiveAbilityGrants.PASSIVE_COUNT
                        + ", the roll was 0.0 and the passive's probability is "
                        + FlameCollectPollenListener.PROBABILITY);
    }

    /** The negative: five of seven is not the threshold, and a bee carrying the passive is no help. */
    @Test
    void fiveModifiersAndNoPassiveSpawnsNothing() {
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT - 1);

        collect(0.0D);

        assertEquals(0, service.activeCount(),
                "`basic` carries no GATHERING_FLAME and five modifiers is one short of the rule, so "
                        + "neither gate opens");
    }

    /** The player's other passive must not open this one. */
    @Test
    void theBubblePassiveDoesNotSpawnAFlame() {
        wearing(PassiveAbility.GATHERING_BUBBLE, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.0D);

        assertEquals(0, service.activeCount(),
                "GATHERING_BUBBLE is a different constant and its only reader is "
                        + "BubbleCollectPollenListener; the two gates are independent because the "
                        + "monolith had two listeners here too");
    }

    // ------------------------------------------------------------------ the roll

    @Test
    void aRollAboveTheProbabilitySpawnsNothing() {
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);

        collect(0.99D);

        assertEquals(0, service.activeCount(),
                "the passive is a 2% chance, so a roll of 0.99 is not one; this is the half of the "
                        + "branch a listener that ignored the roll would not have");
    }

    /**
     * The literal, asserted against itself rather than read through the constant.
     *
     * <p>It is <b>not</b> the flame config's {@code gatherSpawnProbability}, which is {@code 0.1}
     * and belongs to {@link FlameGatherListener}. The monolith hard-coded {@code 0.02} in both of its
     * pollen listeners, and using the configured value here would make the player's passive five
     * times likelier than the bee's.
     */
    @Test
    void theProbabilityIsTheMonolithsBareTwoPercent() {
        assertAll(
                () -> assertEquals(0.02D, FlameCollectPollenListener.PROBABILITY, 0.0D,
                        "the monolith's `private static final double PROBABILITY = 0.02`"),
                () -> assertEquals(0.1D, BssTestConfigs.flameConfig().get().getGatherSpawnProbability(),
                        0.0D,
                        "and a DIFFERENT number from the config, which is FlameGatherListener's. If "
                                + "these two ever became one value, the bee path and the player path "
                                + "would stop being the monolith's two different rolls"));
    }

    // ------------------------------------------------------------------ where the flame lands

    @Test
    void theFlameLandsOnTheCollectedFlowersOwnBlock() {
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);
        FieldPosition centre = PassiveFixtures.CENTRE;

        collect(0.0D);

        Optional<Flame> spawned = service.at(player.getId(), centre);
        assertNotNull(spawned.orElse(null), "a flame for " + player.getId() + " at " + centre);
        assertAll(
                () -> assertEquals(centre, spawned.orElseThrow().position(),
                        "the monolith's flowerBlock.getLocation(), which is the block the player "
                                + "collected from and not a flower near it"),
                () -> assertTrue(spawned.orElseThrow().flowerBlocks().contains(flower),
                        "and it holds the flower it was spawned on, because the flame's disc is "
                                + "resolved around that same block"));
    }

    // ------------------------------------------------------------------ the multiplier

    /**
     * The player's path sums {@code redBeeMultiplier} over every RED bee they own — and that is a
     * different flame from the gathering path's, which prices off one bee's level.
     *
     * <p>Absolute numbers, and against the shipped config's value rather than a literal: the config
     * is the input and the assertion is about the <em>arithmetic</em> (per RED bee, summed, ignoring
     * every other colour).
     */
    @Test
    void theFlameIsPricedFromEveryRedBeeThePlayerOwnsAndNothingElse() {
        double redBee = BssTestConfigs.flameConfig().get().getRedBeeMultiplier();
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);
        // `fire` is one of the eight RED species and `basic` is one of the twenty-one colourless
        // ones; `cool` is BLUE. Read off the shipped catalogue rather than assumed.
        player.getBees().clear();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("cool", 1, 0L));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));

        collect(0.0D);

        Flame flame = service.active().iterator().next();
        assertAll(
                () -> assertEquals(redBee, flame.multiplier(), EPSILON,
                        "ONE RED bee out of three, and the blue and colourless ones contribute "
                                + "nothing - the monolith's `if (bee.getBeeType().getColor() != "
                                + "Bee.Color.RED) continue;`"),
                () -> assertTrue(redBee < BssTestConfigs.flameConfig().get().getBeeLevelMultiplier(),
                        "which is the point: a level-1 bee's own flame is worth 0.1 and this one is "
                                + "worth " + redBee + ", so the player path is a much smaller flame "
                                + "than the bee path and that is the monolith's arithmetic"));
    }

    /** Two RED bees are worth twice, which is what "summed over every RED bee" means. */
    @Test
    void twoRedBeesAreWorthTwiceOne() {
        double redBee = BssTestConfigs.flameConfig().get().getRedBeeMultiplier();
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);
        player.getBees().clear();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("demon", 1, 0L));

        collect(0.0D);

        assertEquals(2 * redBee, service.active().iterator().next().multiplier(), EPSILON,
                "a per-bee SUM and not a cap, a max or a count: the monolith's loop had no "
                        + "accumulator other than `+=`");
    }

    /**
     * A colourless bee only still spawns a flame, worth nothing.
     *
     * <p>The awkward one, and the reason the assertion is written rather than skipped. A listener that
     * treated "multiplier is zero" as "nothing to spawn" would pass every other test in this class,
     * because the player in each of them has at least one RED bee.
     */
    @Test
    void aPlayerWithNoRedBeeStillGetsAFlameAndItIsWorthNothing() {
        wearing(PassiveAbility.GATHERING_FLAME, PassiveAbilityGrants.PASSIVE_COUNT);
        player.getBees().clear();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));

        collect(0.0D);

        Flame flame = service.active().iterator().next();
        assertAll(
                () -> assertEquals(1, service.activeCount(),
                        "the monolith's `spawnFlame` has no zero-multiplier guard; refusing here "
                                + "would mean the passive does nothing at all for a player with no "
                                + "RED bee, which is not what the monolith did"),
                () -> assertEquals(0.0D, flame.multiplier(), 0.0D));
    }

    // ------------------------------------------------------------------ the flattened event

    @Test
    void theListenerIsAConsumerOfPollenCollectionBecauseThatIsTheFlattenedEvent() {
        assertTrue(java.util.function.Consumer.class.isAssignableFrom(FlameCollectPollenListener.class),
                "PlayerCollectPollenEvent does not exist on this platform, and the repository's "
                        + "answer to an event is always a Consumer of a typed payload");
    }

    @Test
    void theGatheringListenerAndThisOneReadTwoDifferentThings() {
        assertAll(
                () -> assertEquals(PassiveAbility.GATHERING_FLAME, FlameGatherListener.GATHERING_FLAME),
                () -> assertEquals(PassiveAbility.GATHERING_FLAME, FlameCollectPollenListener.GATHERING_FLAME),
                () -> assertEquals(List.of("player", "flowerBlock", "pollen"),
                        Arrays.stream(PollenCollection.class.getRecordComponents())
                                .map(RecordComponent::getName).toList(),
                        "the payload this one takes is the pollen one and not the gather one; if "
                                + "they had been merged, the bee-type gate and the player's gate "
                                + "would have been collapsed into one"),
                () -> assertEquals(double.class, PollenCollection.class.getRecordComponents()[2].getType(),
                        "and the third component is named rather than merely counted, because the "
                                + "sprout slice added it and a count alone could not tell a fourth "
                                + "unread field from the one a reader needs. It is the "
                                + "PRE-conversion trip: a sprout grows by what the trip was worth, "
                                + "not by what the conversion chain left in the bank"));
    }

}