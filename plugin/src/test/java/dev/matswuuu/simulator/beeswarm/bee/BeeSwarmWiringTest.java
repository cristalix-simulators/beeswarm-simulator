package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The composition root's two unported seams, and the fact that wiring them is safe today.
 *
 * <p>Neither is reachable yet: {@code HiveSlotSource} is read only by
 * {@link ServerBeeHiveHandler#getHiveSlotPosition}, and {@code BeeProductionSource} only by
 * {@code makeHoney}, and neither is reached until a player is in {@code convertingBeeMap}. These
 * tests exist so that the day {@code HiveManager} arrives, the failure is a test rather than a
 * player's silently lost income.
 */
class BeeSwarmWiringTest {

    private static final UUID PLAYER_ID = new UUID(3, 4);
    private static final V3 AT_ORIGIN = new V3(0, 0, 0);

    /**
     * The shape the composition root builds: a controller, a conversion service over it, and a
     * handler that registers itself into the controller's chain. Returns the controller.
     */
    private static ServerBeeEntityController wired(HiveSlotSource slots,
                                                    BeeProductionSource production) {
        ServerBeeEntityController controller = new ServerBeeEntityController();
        PollenConversionService conversion =
                new PollenConversionService(controller, TestBridges.recording());
        new ServerBeeHiveHandler(controller, slots, conversion, production, id -> null);
        return controller;
    }

    // --- the production source ---

    @Test
    void theUnportedProductionSourceRefusesRatherThanPayingNothing() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        BeeProductionSource source = new UnportedBeeProduction();

        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class,
                () -> source.productionAmount(player, 0));

        // The message has to name what is missing, or the next reader inherits a mystery.
        assertTrue(thrown.getMessage().contains("beeType.yml"),
                "names the missing config: " + thrown.getMessage());
    }

    /**
     * Why the production source throws rather than answering zero — checked against the real
     * service rather than asserted in a comment. {@code convert} with a zero amount pays no honey
     * and then falls into its drain-to-zero branch, so a placeholder zero would make the hive look
     * alive while producing nothing, every spin, forever.
     */
    @Test
    void aZeroProductionSourcePaysNothingOnEverySpin() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.registerStat(flat(BeeStatNames.CONVERT_RATE, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        player.setPollen(1_000_000.0);

        PollenConversionService conversion = new PollenConversionService(
                new ServerBeeEntityController(), TestBridges.recording());

        assertEquals(0.0, conversion.convert(player, 0.0),
                "a placeholder zero would spin the hive and pay nothing, without logging");
        assertEquals(0.0, player.getHoney());
        assertEquals(1_000_000.0, player.getPollen(), "and would also trip the drain-to-zero stop");
    }

    // --- the slot source ---

    @Test
    void slotsAreSortedByHeightNotByMapOrder() {
        // Sorted by height, because the bee index IS the slot index. The monolith sorted the list
        // and then indexed it; nothing re-derives the mapping, so a player whose bees are
        // persisted against slot indices would find them in different slots after an unsorted build.
        WorldHiveSlots slots = new WorldHiveSlots(List.of(
                new V3(0, 70, 0), new V3(0, 64, 0), new V3(0, 66, 0)));

        assertEquals(3, slots.size());
        assertEquals(64.0, slots.position(0).getY());
        assertEquals(66.0, slots.position(1).getY());
        assertEquals(70.0, slots.position(2).getY());
    }

    @Test
    void slotsAtTheSameHeightKeepTheInputOrder() {
        // The tie-break half of "the order is load-bearing". A plain sort on y leaves ties in
        // whatever order the platform enumerated the worlds, and that would make slot 1 mean
        // different coordinates on two servers. Fixing the input order (worlds by id, points by
        // declaration) before the stable y-sort is what makes the result total.
        WorldHiveSlots slots = new WorldHiveSlots(List.of(
                new V3(0, 64, 3), new V3(0, 64, 1), new V3(0, 64, 2)));

        assertEquals(3.0, slots.position(0).getZ());
        assertEquals(1.0, slots.position(1).getZ());
        assertEquals(2.0, slots.position(2).getZ());
    }

    @Test
    void aSlotIsHandedOutAsAFreshVectorPerCall() {
        // The value goes straight into bee.setTarget, which stores it. A shared instance would be
        // aliased by every converting bee, and one bee's target would overwrite another's.
        WorldHiveSlots slots = new WorldHiveSlots(List.of(new V3(1, 64, 2)));

        V3 first = slots.position(0);
        V3 second = slots.position(0);

        assertNotSame(first, second, "two calls must not hand back the same instance");
        assertEquals(1.0, first.getX());
        assertEquals(64.0, first.getY());
        assertEquals(2.0, first.getZ());
    }

    @Test
    void mutatingAHandedOutSlotDoesNotMoveTheStoredOne() {
        // The consequence of the copy, stated as a test: BeeHiveHandler stores the vector it is
        // given, and a shared one would let one bee's target rewrite every converting bee's.
        WorldHiveSlots slots = new WorldHiveSlots(List.of(new V3(1, 64, 2)));

        slots.position(0).set(99, 99, 99);

        assertEquals(1.0, slots.position(0).getX());
    }

    /**
     * A map with no {@code hiveslot} point is empty, not a boot failure. The monolith threw from
     * {@code getPoints} on a missing point; here that would be a throw inside {@code registerBeans()},
     * which takes the whole plugin down before anything is playable.
     */
    @Test
    void aMapWithNoHiveslotPointIsEmptyRatherThanFatal() {
        WorldHiveSlots slots = new WorldHiveSlots(List.of());

        assertEquals(0, slots.size());
        assertThrows(IndexOutOfBoundsException.class, () -> slots.position(0));
    }

    @Test
    void thePointNameIsTheMonoliths() {
        assertEquals("hiveslot", WorldHiveSlots.POINT_NAME);
    }

    // --- the wiring as a whole ---

    @Test
    void aHandlerRegistersItselfSoTheConversionServiceCanFindIt() {
        ServerBeeEntityController controller = wired(index -> AT_ORIGIN.copy(),
                new UnportedBeeProduction());

        assertNotNull(controller.getHandler(BeeHiveHandler.class),
                "PollenConversionService reads the chain back through getHandler, so registration "
                        + "must have happened before any conversion runs. It happened as a side "
                        + "effect of ServerBeeHiveHandler's constructor, which is why this wiring "
                        + "order in registerBeans() is load-bearing.");
    }

    /**
     * The concrete claim: the composition root's graph is safe to run. A tick moves bees through
     * the chain, the hive declines, and neither seam is read — because neither is reachable until a
     * player is converting, and nothing sets that.
     */
    @Test
    void aFullyWiredControllerRunsATickWithoutTouchingEitherUnportedSeam() {
        ServerBeeEntityController controller = new ServerBeeEntityController() {
            @Override
            protected Player player(UUID playerId) {
                Player player = mock(Player.class);
                when(player.getLocation()).thenReturn(new Location(mock(World.class), 0, 64, 0));
                return player;
            }
        };
        new ServerBeeHiveHandler(
                controller,
                index -> { throw new AssertionError("the slot seam must not be read while idle"); },
                new PollenConversionService(controller, TestBridges.recording()),
                (player, index) -> { throw new AssertionError("production must not be read while idle"); },
                id -> null);

        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        for (int i = 0; i < 3; i++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        }

        controller.tick(player);

        assertEquals(3, controller.getBees(PLAYER_ID).size());
    }

    /**
     * The chain's composability, and the reason the unported seams are unreachable: an idle hive
     * costs one map lookup and declines, so the bee falls through to the swarm formation.
     */
    @Test
    void anIdleHiveDeclinesRatherThanClaimingTheBee() {
        ServerBeeEntityController controller = wired(index -> AT_ORIGIN.copy(),
                new UnportedBeeProduction());
        BeeHandler hive = controller.getHandler(BeeHiveHandler.class);

        assertNull(hive.handle(PLAYER_ID, 0, new TestBees.StubBee(AT_ORIGIN.copy())),
                "handle returns null for a player who is not converting");
    }

    @Test
    void theHiveDeclinesEvenForABeeSittingExactlyOnASlot() {
        // Guards the guard. setConverting(playerId, true) is the single entry point into the
        // converting state, and nothing calls it yet — so the seams are unreachable no matter what
        // shape the bee is in. This pins that the decline is about the player's state, not geometry.
        ServerBeeEntityController controller = wired(index -> AT_ORIGIN.copy(),
                new UnportedBeeProduction());
        TestBees.StubBee bee = new TestBees.StubBee(AT_ORIGIN.copy());
        bee.setTarget(AT_ORIGIN.copy());

        assertTrue(controller.isTargetReached(bee),
                "the bee is on the slot, so this is the shape that would reach the seam");
        assertNull(controller.getHandler(BeeHiveHandler.class).handle(PLAYER_ID, 0, bee),
                "and the handler still declines, because the player is not converting");
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

}
