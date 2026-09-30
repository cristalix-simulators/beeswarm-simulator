package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;

/**
 * The server half of the hive chain. Everything the handler does is delegation — to the slot source,
 * to the conversion service, to the player lookup — so these tests are about the wiring of those
 * three and about the two ways {@code makeHoney} can go wrong, not about the economy, which
 * {@code PollenConversionServiceTest} covers.
 */
class ServerBeeHiveHandlerTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(11, 11);
    private static final V3 PLAYER_POSITION = new V3(5, 5, 5);

    private final TestBees.StubController controller = new TestBees.StubController();
    private final List<Boolean> clientNotices = new ArrayList<>();
    private final List<Integer> productionQueries = new ArrayList<>();
    // withBalance(0.0): honey is a GameResource since the shop landed, so a bare player has none
    // and its balance reads zero whatever the hive pays.
    private final BeeSwarmPlayer player =
            BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);

    private final List<V3> slots = List.of(new V3(1, 0, 0), new V3(2, 0, 0), new V3(3, 0, 0));
    private final double productionAmount = 5.0;

    private final ServerBeeHiveHandler handler = new TestableServerBeeHiveHandler(
            controller,
            index -> slots.get(index),
            new PollenConversionService(controller, TestBridges.recording()),
            (who, index) -> {
                assertSame(player, who, "the production source is asked about the looked-up player");
                productionQueries.add(index);
                return productionAmount;
            },
            id -> id.equals(PLAYER_ID) ? player : null,
            clientNotices);

    @Test
    void registersItselfInTheChainAsASideEffectOfConstruction() {
        assertSame(handler, controller.getHandler(BeeHiveHandler.class),
                "BeeEntityController constructs nothing, so a handler that did not register would be "
                        + "silently absent and getHandler would answer null");
    }

    @Test
    void hiveSlotPositionComesFromTheSlotSource() {
        for (int index = 0; index < slots.size(); index++) {
            assertSame(slots.get(index), handler.getHiveSlotPosition(index),
                    "the V3 is handed to bee.setTarget unchanged, so it is the same instance");
        }
    }

    @Test
    void makeHoneyConvertsThePlayerTheLookupReturns() {
        given(1000.0);

        handler.makeHoney(PLAYER_ID, 0);

        assertEquals(productionAmount, player.getHoney(), EPSILON,
                "rate 1 and 1 honey per pollen turn 5 of production into 5 of honey");
        assertEquals(1000.0 - productionAmount, player.getPollen(), EPSILON);
    }

    @Test
    void makeHoneyAsksTheProductionSourceForThatBeeIndex() {
        given(1000.0);

        handler.makeHoney(PLAYER_ID, 2);

        assertEquals(List.of(2), productionQueries, "the bee index, not a constant 0");
    }

    /**
     * A player who logged out between the spin starting and it finishing resolves to nothing. That is
     * a normal race — the zone exit is a quit event — so it is dropped rather than thrown, or one
     * disconnect would take the whole tick loop down with it.
     */
    @Test
    void makeHoneyIsSkippedForAPlayerWhoHasLoggedOut() {
        given(1000.0);

        handler.makeHoney(new UUID(12, 12), 0);

        assertEquals(1000.0, player.getPollen(), EPSILON,
                "a player who is gone is not converted for, and the one who is here is untouched");
        assertEquals(0.0, player.getHoney(), EPSILON);
        assertEquals(0, productionQueries.size(), "the production source is never asked");
        assertEquals(List.of(), clientNotices, "and the client is not told about a conversion");
    }

    @Test
    void setConvertingDrivesTheChainAndTellsTheClient() {
        handler.setConverting(PLAYER_ID, true);

        assertEquals(List.of(true), clientNotices);
        assertNotNull(handler.handle(PLAYER_ID, 0, beeAt(PLAYER_POSITION)),
                "a converting player is claimed by the chain");

        handler.setConverting(PLAYER_ID, false);

        assertEquals(List.of(true, false), clientNotices);
        assertNull(handler.handle(PLAYER_ID, 0, beeAt(PLAYER_POSITION)),
                "and leaving the zone takes the bee back out of the chain");
    }

    private void given(double pollen) {
        player.registerStat(percent(BeeStatNames.CONVERT_RATE, 1.0));
        player.registerStat(flat(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        player.setPollen(pollen);
    }

    private static TestBees.StubBee beeAt(V3 where) {
        var bee = new TestBees.StubBee(where.copy());
        bee.setTarget(where.copy());
        return bee;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /**
     * The only method on the handler that needs a live server is {@code notifyClient}, which is
     * {@code protected} for exactly this reason — the same seam {@code BeeGatherHandler.now()} is.
     */
    private static final class TestableServerBeeHiveHandler extends ServerBeeHiveHandler {

        private final List<Boolean> clientNotices;

        private TestableServerBeeHiveHandler(
                BeeEntityController controller,
                HiveSlotSource hiveSlots,
                PollenConversionService conversionService,
                BeeProductionSource beeProduction,
                Function<UUID, BeeSwarmPlayer> playerLookup,
                List<Boolean> clientNotices) {
            super(controller, hiveSlots, conversionService, beeProduction, playerLookup);
            this.clientNotices = clientNotices;
        }

        @Override
        protected void notifyClient(UUID playerId, boolean converting) {
            clientNotices.add(converting);
        }

    }

}
