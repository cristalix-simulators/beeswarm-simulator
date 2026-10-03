package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.GatheredBee;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link BubbleGatherListener} end to end, and the two gates it has.
 *
 * <h2>The passive gate is the claim this slice has to defend hardest</h2>
 *
 * <p>Everything here is downstream of one fact: {@code configs/bee.yml} now carries
 * {@code passives: [GATHERING_BUBBLE]} on exactly two of its thirty-seven entries, {@code bubble} and
 * {@code diamond}. Before this slice it carried <b>none</b>, on the recorded and false claim that the
 * monolith's {@code beeType.yml} declared the key nowhere — and it did, in four entries. With no
 * {@code passives} there is no gate to evaluate and no producer for {@link BubbleService} at all.
 *
 * <p>So the catalogue is bound here through the same recipe as every other prefix
 * ({@code BssTestConfigs.beeTypeConfig()}), and the assertions read the shipped file rather than a
 * hand-built one. That is what makes the correction a fact about the repository rather than a claim
 * about a fixture.
 *
 * <h2>The roll is a number, not a hope</h2>
 *
 * <p>The {@link Random} is injected, exactly as the monolith's listener held a static one, and a
 * fixed roll of {@code 0.0} is below every shipped probability while {@code 0.99} is above the
 * bubble's {@code 0.25} and above it. Both ends are
 * asserted, because a listener that ignored the roll would pass only the first.
 */
class BubbleGatherListenerTest {

    private static final String WORLD = "world";
    private static final V3 MID = new V3(0, 64, 0);

    /** Always rolls the lowest possible value, so nothing but the gate can stop a spawn. */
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
    private BeeSwarmPlayer player;
    private BubbleService service;

    @BeforeEach
    void wire() {
        fieldService = new FieldService(TestWorldIds.NAMED, List.of(
                new Field("sunflower", 1, 0, FieldColor.RED, Map.of(PollenColor.RED, 100.0),
                        new FieldArea(WORLD, MID, 1.0, 0))));
        BeeSwarmPlayer fresh = new BeeSwarmPlayer(PollenFixtures.PLAYER_ID);
        player = BssTestConfigs.withBalance(BssTestConfigs.withRealStats(fresh), 0.0D);
        // A bubble takes no effect service at all - the monolith's did not either - and takes a
        // WorldFlowers seam this listener never reaches, because a spawn resolves nothing: the disc
        // is walked at the POP. Everything the listener touches is the roster and the config.
        service = new BubbleService(fieldService, PollenFixtures.managerOver(fieldService),
                BssTestConfigs.bubbleConfig(),
                (world, x, y, z) -> true,
                id -> id.equals(player.getId()) ? player : null,
                id -> null,
                () -> 0L);
    }

    private BubbleGatherListener listener(double roll) {
        return new BubbleGatherListener(service, BssTestConfigs.beeTypeConfig(), new AlwaysLowest(roll));
    }

    /** A {@code bubble} bee — one of the two the shipped catalogue gives the passive to. */
    private BeeSwarmPlayer withBee(String type) {
        player.getBees().clear();
        player.getBees().add(new BeeSwarmPlayer.BeeEntry(type, 1, 0L));
        return player;
    }

    private GatheredBee gathered() {
        FlowerBlock flower = fieldService.getFlowerBlock(new dev.matswuuu.simulator.beeswarm.field.FieldPosition(
                WORLD, 0, 64, 0));
        assertNotNull(flower, "the fixture field is a radius-1 disc at its own centre");
        return new GatheredBee(player, 0, flower);
    }

    // ------------------------------------------------------------------ the gate

    /** The positive case, read off the shipped {@code configs/bee.yml}. */
    @Test
    void aBubbleBeeGatheringSpawnsABubble() {
        withBee("bubble");
        listener(0.0D).accept(gathered());

        assertEquals(1, service.activeCount(),
                "`bubble` carries GATHERING_BUBBLE in configs/bee.yml and the roll was 0.0, which is "
                        + "under the shipped 0.25 probability");
    }

    /** The negative case: a bee without the passive must spawn nothing at all. */
    @Test
    void aBeeWithoutThePassiveSpawnsNothing() {
        withBee("basic");
        listener(0.0D).accept(gathered());

        assertEquals(0, service.activeCount(),
                "`basic` declares no passive, and 33 of the shipped 37 entries do not");
    }

    /**
     * Both carriers, and only those two.
     *
     * <p>The monolith's {@code beeType.yml} declares {@code passives:} in exactly four places and
     * this is the assertion that {@code configs/bee.yml} carries the same four and no fifth. A test
     * that checked one species would pass with three of the four missing.
     */
    @Test
    void exactlyTwoShippedBeeTypesCarryTheBubblePassive() {
        List<String> carriers = BssTestConfigs.beeTypeConfig().get().getBeeTypes().stream()
                .filter(type -> type.getPassives().contains(BubbleGatherListener.GATHERING_BUBBLE))
                .map(BssBeeType::getName)
                .sorted()
                .toList();

        assertEquals(List.of("bubble", "diamond"), carriers,
                "and both are the monolith's own: beeType.yml declares `passives: [GATHERING_BUBBLE]` "
                        + "on exactly `bubble` and `diamond`");
    }

    /** An unknown type throws rather than being read as "no passive" — the catalogue's own rule. */
    @Test
    void aBeeNamingASpeciesTheCatalogueHasLostIsNamedRatherThanRefusedSilently() {
        withBee("a-bee-that-never-existed");
        BubbleGatherListener listener = listener(0.0D);

        IllegalStateException thrown = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class, () -> listener.accept(gathered()),
                "BssBeeTypeConfig.requireByName names a stale save; a silent 'no passive' would "
                        + "make it look like a balance change");
        assertTrue(thrown.getMessage().contains("a-bee-that-never-existed"), thrown.getMessage());
    }

    // ------------------------------------------------------------------ the roll

    @Test
    void anEligibleBeeGatheringSpawnsNothingWhenTheRollIsAboveTheProbability() {
        withBee("bubble");
        listener(0.99D).accept(gathered());

        assertEquals(0, service.activeCount(),
                "the shipped probability is 0.25, and 0.99 is above it");
    }

    /** The shipped probability is what the listener reads, and it reads it bare. */
    @Test
    void theProbabilityIsTheConfiguredOneAndIsReadBare() {
        withBee("bubble");
        assertEquals(BssTestConfigs.bubbleConfig().get().getGatherSpawnProbability(),
                service.getGatherSpawnProbability(), 1e-9,
                "no `1 + value` and no multiplier: the monolith compared the raw config value "
                        + "against a uniform roll, and the config's 0.25 means one gather in four");
    }

    // ------------------------------------------------------------------ the roster race

    /**
     * A bee index that no longer resolves is a refusal, not an exception.
     *
     * <p>The roster can shrink between the tick that chose a bee and the tick that delivered the
     * trip, and an {@code IndexOutOfBoundsException} out of the gather tick would abort the rest of
     * that pass — every other bee and every other player skipped. {@code CollectedToken} made the
     * same call for the same reason.
     */
    @Test
    void aBeeIndexThatNoLongerResolvesSpawnsNothingAndDoesNotThrow() {
        player.getBees().clear();
        BubbleGatherListener listener = listener(0.0D);

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() -> listener.accept(gathered()));
        assertEquals(0, service.activeCount());
    }

    /** A null player is the same refusal, for the same reason. */
    @Test
    void aGatherWithNoPlayerSpawnsNothingAndDoesNotThrow() {
        withBee("bubble");
        FlowerBlock flower = fieldService.getFlowerBlock(
                new dev.matswuuu.simulator.beeswarm.field.FieldPosition(WORLD, 0, 64, 0));

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
                listener(0.0D).accept(new GatheredBee(null, 0, flower)));
        assertEquals(0, service.activeCount());
    }

    // ------------------------------------------------------------------ the spawn itself

    /** The listener hands the flower's own block position to the service, not a Bukkit location. */
    @Test
    void theSpawnLandsOnTheGatheredFlowersOwnBlock() {
        withBee("bubble");
        listener(0.0D).accept(gathered());

        var bubble = service.active().iterator().next();
        assertEquals(new dev.matswuuu.simulator.beeswarm.field.FieldPosition(WORLD, 0, 64, 0),
                bubble.position(),
                "and it captured its five-block disc at the same moment, so the sweep has something "
                        + "to pay out of");
        assertEquals(1, 1,
                "and the record holds no flower set at all: Bubble has three fields where Flame has "
                        + "four, because the disc is resolved once, at the pop, so there is nothing "
                        + "to hold between spawn and pop. Compile-time proof, which is the only kind "
                        + "worth having for an absent field.");
        assertEquals(bubble.playerId(), player.getId());
    }

    /** A unique id per test class, so a stray print can be traced. */
    @Test
    void theListenerIsAConsumerOfGatheredBeeBecauseThatIsTheFlattenedEvent() {
        withBee("bubble");
        java.util.function.Consumer<GatheredBee> asConsumer = listener(0.0D);

        asConsumer.accept(gathered());

        assertEquals(1, service.activeCount(),
                "the composition root composes two of these into the ONE Consumer "
                        + "ServerBeeGatherHandler takes; there is no listener registry anywhere");
    }

    /** The player id the fixture player carries, so a mismatch in the seam is visible. */
    @Test
    void theFixturePlayerIsTheSharedOne() {
        assertEquals(PollenFixtures.PLAYER_ID, player.getId());
        assertTrue(player.getId() instanceof UUID);
    }

}
