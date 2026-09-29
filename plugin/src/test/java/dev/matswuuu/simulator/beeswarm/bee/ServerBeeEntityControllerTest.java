package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.EntityBee;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The tick loop: reconciliation, the world hooks, and the shipped step.
 *
 * <p>No Bukkit server is needed. {@code player(UUID)} and {@code onlinePlayers()} are overridable
 * for exactly this reason — the same seam {@code BeeGatherHandler.now()} uses — so a subclass
 * supplies both and nothing here reaches {@code Bukkit}.
 *
 * <p>Only {@code move} is stubbed. {@code getPlayerPosition} and {@code isPollen} are the
 * production implementations running against mocked Bukkit objects, because they are the two methods
 * this class exists to supply and stubbing them would test the stub.
 */
class ServerBeeEntityControllerTest {

    private static final UUID PLAYER_ID = new UUID(1, 2);
    private static final V3 PLAYER_POSITION = new V3(100, 64, 200);

    /** Records what the loop asked to move, and moves it one block so the state is observable. */
    private static class TestController extends ServerBeeEntityController {

        Player present = mock(Player.class);
        World world = mock(World.class);
        Block block = mock(Block.class);

        final List<Integer> movedIndices = new ArrayList<>();
        final List<Float> stepsUsed = new ArrayList<>();
        Integer throwOnIndex = null;
        Integer throwOnSeedIndex = null;

        TestController() {
            Location location = new Location(this.world,
                    PLAYER_POSITION.getX(), PLAYER_POSITION.getY(), PLAYER_POSITION.getZ());
            when(this.present.getLocation()).thenReturn(location);
            when(this.present.getWorld()).thenReturn(this.world);
            when(this.world.getBlockAt(anyInt(), anyInt(), anyInt())).thenReturn(this.block);
            // An unstubbed getChunk() returns null, which is exactly the state CraftBlock is in for a
            // chunk that was never loaded. The pollen tests set it explicitly.
        }

        @Override
        protected Player player(UUID playerId) {
            return this.present;
        }

        @Override
        protected Iterable<? extends Player> onlinePlayers() {
            return List.of();
        }

        @Override
        public void move(UUID playerId, int beeIndex, EntityBee bee, float partialTicks) {
            if (this.throwOnIndex != null && this.throwOnIndex == beeIndex) {
                throw new IllegalStateException("Stat 'X' is not registered");
            }
            this.movedIndices.add(beeIndex);
            this.stepsUsed.add(partialTicks);
            bee.setPrevPosition(bee.getPosition().copy());
            bee.setPosition(bee.getPosition().copy().add(1, 0, 0));
        }

        List<BeeHandler> chain() {
            return this.handlers;
        }

        @Override
        public V3 getPlayerPosition(UUID playerId) {
            if (this.throwOnSeedIndex != null) {
                // The seed is asked for once per bee, in roster order, so counting calls reproduces
                // the index being seeded without needing the loop to pass it.
                if (this.seedCalls++ == this.throwOnSeedIndex) {
                    throw new IllegalStateException("No online player for " + playerId);
                }
            }
            return super.getPlayerPosition(playerId);
        }

        int seedCalls = 0;
    }

    private static BeeSwarmPlayer playerWithBees(int count) {
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        for (int i = 0; i < count; i++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        }
        return player;
    }

    @Test
    void everyRosterBeeIsMovedOncePerTick() {
        TestController controller = new TestController();
        controller.tick(playerWithBees(5));

        assertEquals(List.of(0, 1, 2, 3, 4), controller.movedIndices);
        assertEquals(5, controller.getBees(PLAYER_ID).size());
    }

    @Test
    void theStepHandedToMoveIsTheShippedOne() {
        // The whole task in one assertion. If this reads 0.5 the game silently runs at half income;
        // if it were derived from SPEED_MULTIPLIER the client's cosmetic bees would be out of step.
        TestController controller = new TestController();
        controller.tick(playerWithBees(3));

        assertEquals(List.of(1.0F, 1.0F, 1.0F), controller.stepsUsed);
        assertEquals(1.0F, ServerBeeEntityController.STEP);
        assertEquals(0.5F, ServerBeeEntityController.MONOLITH_STEP, "the monolith's, for reference");
    }

    @Test
    void aFreshBeeIsSeededAtThePlayerBeforeItsFirstMove() {
        TestController controller = new TestController();
        controller.tick(playerWithBees(1));

        ServerBee bee = controller.getBees(PLAYER_ID).get(0);
        assertNotNull(bee.getPosition(), "an unseeded bee would NPE inside move()");
        // The stub's move adds one block, so the seed is one short of where the bee ended up.
        assertEquals(PLAYER_POSITION.getX() + 1, bee.getPosition().getX());
        assertEquals(PLAYER_POSITION.getY(), bee.getPosition().getY());
        assertEquals(PLAYER_POSITION.getZ(), bee.getPosition().getZ());
    }

    @Test
    void positionIsSeededOnceAndThenLeftToTheMove() {
        TestController controller = new TestController();
        BeeSwarmPlayer player = playerWithBees(1);

        controller.tick(player);
        // The player walks away. A re-seed would teleport the bee; a seeded-once bee keeps flying.
        when(controller.present.getLocation())
                .thenReturn(new Location(controller.world, 0, 0, 0));
        controller.tick(player);

        assertEquals(PLAYER_POSITION.getX() + 2,
                controller.getBees(PLAYER_ID).get(0).getPosition().getX(),
                "two ticks past the original seed, not the new player position");
    }

    /**
     * Identity, not equality: a replaced bee starts a new flight rather than inheriting the old
     * one's position. Two entries of identical type and level are {@code equal}, so a value-based
     * check would keep the stale position here.
     */
    @Test
    void aReplacedBeeStartsFromScratchWhileSurvivorsKeepFlying() {
        TestController controller = new TestController();
        BeeSwarmPlayer player = playerWithBees(2);
        controller.tick(player);
        controller.getBees(PLAYER_ID).get(1).setYaw(42F);

        BeeSwarmPlayer.BeeEntry replacement = new BeeSwarmPlayer.BeeEntry("basic", 1, 0L);
        assertEquals(player.getBees().get(0), replacement, "the replacement equals the original");
        player.getBees().set(0, replacement);

        controller.tick(player);

        assertEquals(42F, controller.getBees(PLAYER_ID).get(1).getYaw(),
                "the untouched bee kept its flight");
        assertEquals(0F, controller.getBees(PLAYER_ID).get(0).getYaw(),
                "the replaced one did not inherit it");
        assertSame(replacement, controller.getBees(PLAYER_ID).get(0).getEntry());
        assertSame(player.getBees().get(1), controller.getBees(PLAYER_ID).get(1).getEntry());
    }

    /**
     * A hole in the roster is legal in the document, and the monolith's loop skipped it. It must
     * not shift the remaining bees' indices, because the index is the hive slot
     * {@code ServerBeeHiveHandler} is handed.
     */
    @Test
    void aNullRosterEntrySkipsWithoutShiftingTheIndices() {
        TestController controller = new TestController();
        BeeSwarmPlayer player = playerWithBees(2);
        player.getBees().set(0, null);

        controller.tick(player);

        assertEquals(List.of(1), controller.movedIndices, "only the second bee moved");
        assertNull(controller.getBees(PLAYER_ID).get(0));
    }

    @Test
    void aShrinkingRosterDropsTheExtraBees() {
        TestController controller = new TestController();
        BeeSwarmPlayer player = playerWithBees(3);
        controller.tick(player);
        assertEquals(3, controller.getBees(PLAYER_ID).size());

        player.getBees().remove(2);
        controller.tick(player);

        assertEquals(2, controller.getBees(PLAYER_ID).size());
    }

    @Test
    void aGrowingRosterAddsBees() {
        TestController controller = new TestController();
        BeeSwarmPlayer player = playerWithBees(1);
        controller.tick(player);

        player.getBees().add(new BeeSwarmPlayer.BeeEntry("basic", 1, 0L));
        controller.tick(player);

        assertEquals(2, controller.getBees(PLAYER_ID).size());
    }

    @Test
    void aPlayerWithNoBeesCostsNothing() {
        TestController controller = new TestController();
        controller.tick(playerWithBees(0));

        assertEquals(List.of(), controller.movedIndices);
    }

    /**
     * One bee's failure must not cost the tick. Without the per-bee guard, an
     * {@code IllegalStateException} from an unregistered stat name read inside {@code collectPollen}
     * would abort the whole pass — every other bee, every other player — and leave the throwing
     * bee's state half-updated. {@code SafeScheduler.guard} catches one level too coarsely for that.
     */
    @Test
    void aThrowingBeeDoesNotStopTheOthers() {
        TestController controller = new TestController();
        controller.throwOnIndex = 1;

        controller.tick(playerWithBees(4));

        assertEquals(List.of(0, 2, 3), controller.movedIndices,
                "the bees after the failure still moved, which is the point of the per-bee guard");
    }

    /**
     * A throw from {@code getPlayerPosition} — the seed, not {@code move} — must not cost the tick
     * either.
     *
     * <p>This is the case the per-bee guard did <em>not</em> cover while the seed sat outside the
     * {@code try}: a player who leaves between the online snapshot and their own pass aborts every
     * remaining bee <em>and</em> every remaining player, contradicting the contract the class
     * advertises. A bee whose seeding failed keeps a null position and is simply retried next tick.
     */
    @Test
    void aThrowWhileSeedingABeeDoesNotStopTheOthers() {
        TestController controller = new TestController();
        controller.throwOnSeedIndex = 1;

        controller.tick(playerWithBees(4));

        assertEquals(List.of(0, 2, 3), controller.movedIndices,
                "a failure to seed bee 1 must not skip bees 2 and 3, which is why the seed is inside "
                        + "the per-bee try rather than before it");
    }

    /**
     * The pruning that makes a quit listener unnecessary: the map is bounded by the online
     * population, so a player who logs out does not leave flight state behind forever.
     */
    @Test
    void flightStateForADepartedPlayerIsDropped() {
        TestController controller = new TestController();
        controller.tick(playerWithBees(2));
        assertEquals(2, controller.getBees(PLAYER_ID).size());

        // Nobody online, so the prune at the end of tick() empties the map.
        controller.tick();

        assertEquals(List.of(), controller.getBees(PLAYER_ID));
    }

    // --- the two world hooks, running the production implementations ---

    @Test
    void thePlayerPositionIsReadFromTheBukkitLocation() {
        TestController controller = new TestController();
        when(controller.present.getLocation())
                .thenReturn(new Location(mock(World.class), 1.5, 64.0, -2.5));

        V3 position = controller.getPlayerPosition(PLAYER_ID);

        assertEquals(1.5, position.getX());
        assertEquals(64.0, position.getY());
        assertEquals(-2.5, position.getZ());
    }

    /**
     * A fresh {@link V3} per call, because the value is stored by {@code bee.setTarget}. A shared
     * instance would be aliased by every converting bee on the server.
     */
    @Test
    void thePlayerPositionIsNotSharedBetweenCallers() {
        TestController controller = new TestController();

        V3 first = controller.getPlayerPosition(PLAYER_ID);
        V3 second = controller.getPlayerPosition(PLAYER_ID);

        assertFalse(first == second, "two calls must not hand back the same instance");
    }

    /**
     * A loud failure rather than a fabricated origin. Inventing (0, 0, 0) would send every bee
     * quietly to the world spawn, which is far harder to notice than a stack trace.
     */
    @Test
    void thePlayerPositionOfAnAbsentPlayerThrows() {
        TestController controller = new TestController();
        controller.present = null;

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> controller.getPlayerPosition(PLAYER_ID));
        assertTrue(thrown.getMessage().contains(PLAYER_ID.toString()),
                "the message must name the player: " + thrown.getMessage());
    }

    /**
     * The monolith answered {@code -1} for an unloaded chunk, and {@code -1} is not a pollen id, so
     * the answer was "not pollen". On this platform {@code CraftBlock.getTypeId()} throws on a null
     * chunk instead, so the guard has to come first — and the controller must route through
     * {@code PollenBlocks} rather than reading the id itself.
     */
    @Test
    void anUnloadedChunkIsNotPollenAndIsNeverReadForABlockId() {
        TestController controller = new TestController();
        when(controller.block.getChunk()).thenReturn(null);

        assertFalse(controller.isPollen(PLAYER_ID, 1, 2, 3));

        verify(controller.block, never()).getTypeId();
    }

    @Test
    void aLoadedPollenBlockIsPollen() {
        TestController controller = new TestController();
        when(controller.block.getChunk()).thenReturn(mock(Chunk.class));
        when(controller.block.getTypeId()).thenReturn(38);

        assertTrue(controller.isPollen(PLAYER_ID, 1, 2, 3));
    }

    @Test
    void anOrdinaryBlockIsNotPollen() {
        TestController controller = new TestController();
        when(controller.block.getChunk()).thenReturn(mock(Chunk.class));
        when(controller.block.getTypeId()).thenReturn(1);

        assertFalse(controller.isPollen(PLAYER_ID, 1, 2, 3));
    }

    /** The monolith skipped a null player; {@code false} is the same "not pollen" answer. */
    @Test
    void anAbsentPlayerIsNotPollen() {
        TestController controller = new TestController();
        controller.present = null;

        assertFalse(controller.isPollen(PLAYER_ID, 1, 2, 3));
    }

    @Test
    void thePollenLookupUsesTheCoordinatesItWasHanded() {
        TestController controller = new TestController();
        when(controller.block.getChunk()).thenReturn(mock(Chunk.class));
        when(controller.block.getTypeId()).thenReturn(38);

        assertTrue(controller.isPollen(PLAYER_ID, -11, 22, -33));

        verify(controller.world).getBlockAt(-11, 22, -33);
    }

    // --- the handler chain ---

    @Test
    void theChainIsEmptyUntilAHandlerRegistersItself() {
        // The composition root constructs ServerBeeHiveHandler, and its constructor is what puts it
        // in the chain. A controller built on its own has none, so every bee takes the
        // swarm-formation fallback.
        assertEquals(List.of(), new TestController().chain());
    }

    @Test
    void aHandlerRegistersItselfInTheChainAsASideEffectOfConstruction() {
        TestController controller = new TestController();
        BeeHandler handler = new BeeHiveHandler(controller) {
            @Override
            public V3 getHiveSlotPosition(int beeIndex) {
                return new V3(0, 0, 0);
            }

            @Override
            public void makeHoney(UUID playerId, int beeIndex) {
            }
        };

        assertEquals(List.of(handler), controller.chain());
    }

}
