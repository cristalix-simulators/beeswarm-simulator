package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * The hive conversion spin. See {@link BeeHiveHandler} for why the landing count is the hive's
 * income and must not be shortened.
 */
class BeeHiveHandlerTest {

    private static final UUID PLAYER = new UUID(0, 0);
    private static final V3 PLAYER_POSITION = new V3(100, 0, 0);
    private static final V3 HIVE_SLOT = new V3(0, 0, 0);

    private final TestBees.StubController controller = new TestBees.StubController();
    private final List<Integer> paid = new ArrayList<>();

    @Test
    void declinesWhileThePlayerIsNotConverting() {
        var hive = handler();

        assertNull(hive.handle(PLAYER, 0, beeAt(PLAYER_POSITION)),
                "an idle hive costs the chain nothing");
        assertEquals(List.of(), paid);
    }

    @Test
    void fliesToThePlayerFirstAndOnlyThenStartsSpinning() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);
        var bee = beeAt(PLAYER_POSITION);

        assertSame(PLAYER_POSITION, hive.handle(PLAYER, 0, bee),
                "the first target is the player, and it is the player's live V3");
        assertEquals(0F, bee.yaw, "no spin until the bee has joined the player");

        assertSame(HIVE_SLOT, hive.handle(PLAYER, 0, bee), "then the hive slot");
        assertEquals(BeeHiveHandler.YAW_PER_LANDING, bee.yaw);
    }

    @Test
    void paysOutAfterOneFullTurnOfLandings() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);
        var bee = beeAt(PLAYER_POSITION);

        int paidOnCall = -1;
        for (int call = 1; call <= 200; call++) {
            hive.handle(PLAYER, 0, bee);
            if (!paid.isEmpty()) {
                paidOnCall = call;
                break;
            }
        }

        // 720 / 14 == 51.43, so the 52nd spin step crosses the threshold. That is call 1 for the
        // fly-to-player, call 2 for the first spin, hence 53.
        //
        // This asserts a CALL COUNT, not the constant, which is why it had to be retimed when
        // YAW_PER_LANDING doubled from 7 to 14. It is the test that pins the arrival count a hive
        // batch costs, and that count is the thing the 20 Hz tick rate broke — the step constant
        // cannot reach it. The constant is asserted separately, against bee.yaw, in
        // theTwoTestsAbove.
        assertEquals(53, paidOnCall, "one conversion is 52 landings plus the approach");
        assertEquals(List.of(0), paid);
    }

    @Test
    void theYawResetsAfterPayingSoTheNextTurnStartsFromZero() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);
        var bee = beeAt(PLAYER_POSITION);
        while (paid.isEmpty()) {
            hive.handle(PLAYER, 0, bee);
        }

        assertSame(PLAYER_POSITION, hive.handle(PLAYER, 0, bee),
                "after a turn the bee flies back out to the player before rejoining");
        assertSame(HIVE_SLOT, hive.handle(PLAYER, 0, bee));
        assertEquals(BeeHiveHandler.YAW_PER_LANDING, bee.yaw, "the second turn starts from zero");
    }

    @Test
    void leavingTheZoneStopsTheChainClaimingAnything() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);
        hive.setConverting(PLAYER, false);

        assertNull(hive.handle(PLAYER, 0, beeAt(PLAYER_POSITION)));
    }

    @Test
    void conversionStateIsPerPlayer() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);

        assertNull(hive.handle(new UUID(1, 1), 0, beeAt(PLAYER_POSITION)),
                "another player's bees are not part of this conversion");
    }

    @Test
    void anUnreachedBeeKeepsItsTargetAndDoesNotSpin() {
        controller.playerPosition = PLAYER_POSITION;
        var hive = handler();
        hive.setConverting(PLAYER, true);
        var bee = beeAt(PLAYER_POSITION);

        // Join the player, so the next phase begins...
        assertSame(PLAYER_POSITION, hive.handle(PLAYER, 0, bee));
        // ...then send it to the slot without ever arriving: position stays at the player while
        // the target is the hive slot, so isTargetReached is false on every later call.
        bee.setTarget(HIVE_SLOT);

        for (int call = 0; call < 200; call++) {
            assertSame(HIVE_SLOT, hive.handle(PLAYER, 0, bee));
        }
        assertEquals(0F, bee.yaw, "the spin only advances on arrival");
        assertEquals(List.of(), paid, "a bee that never arrives never pays out");
    }

    private BeeHiveHandler handler() {
        return new BeeHiveHandler(controller) {
            @Override
            public V3 getHiveSlotPosition(int beeIndex) {
                return HIVE_SLOT;
            }

            @Override
            public void makeHoney(UUID playerId, int beeIndex) {
                paid.add(beeIndex);
            }
        };
    }

    /** A bee parked on its target, so every call counts as an arrival. */
    private static TestBees.StubBee beeAt(V3 where) {
        var bee = new TestBees.StubBee(where.copy());
        bee.setTarget(where.copy());
        return bee;
    }

}
