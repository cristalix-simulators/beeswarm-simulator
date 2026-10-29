package dev.matswuuu.simulator.beeswarm.treat;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreatServiceTest {

    private TreatService treatService;
    private BeeSwarmPlayer player;
    private Bee bee;
    private Treat treat;

    @BeforeEach
    void setUp() {
        GameObject.REGISTRY.registerSubtype(Treat.TYPE, Treat.class);
        treatService = new TreatService(new BeeSwarmPlayerService(null, null), new BeeService());
        player = new BeeSwarmPlayer(UUID.randomUUID());

        bee = bee();
        HiveSlot slot = new HiveSlot();
        slot.setBee(bee);
        player.getHiveSlots().put(0, slot);

        treat = treat();
        player.getInventory().getItems().put(SimulatorPlayerInventory.OTHER, treat);
    }

    @Test
    void feedingAddsXpPerTreatAndTakesTreats() {
        assertTrue(treatService.feedBee(player, bee, treat, new BigNumber(2)));

        assertEquals(new BigNumber(20), bee.getXp());
        assertEquals(new BigNumber(1), treat.getQuantity());
        assertTrue(inInventory(treat));
    }

    @Test
    void feedingWholeStackRemovesTreat() {
        assertTrue(treatService.feedBee(player, bee, treat, new BigNumber(3)));

        assertEquals(new BigNumber(25), bee.getXp());
        assertFalse(inInventory(treat));
    }

    @Test
    void fractionalQuantityIsFloored() {
        assertTrue(treatService.feedBee(player, bee, treat, new BigNumber(1.7)));

        assertEquals(new BigNumber(15), bee.getXp());
        assertEquals(new BigNumber(2), treat.getQuantity());
    }

    @Test
    void nonPositiveQuantityIsRejected() {
        assertFalse(treatService.feedBee(player, bee, treat, new BigNumber(0.5)));
        assertFalse(treatService.feedBee(player, bee, treat, new BigNumber(-1)));

        assertUnchanged();
    }

    @Test
    void insufficientTreatsAreRejected() {
        assertFalse(treatService.feedBee(player, bee, treat, new BigNumber(4)));

        assertUnchanged();
    }

    @Test
    void foreignBeeIsRejected() {
        Bee foreign = bee();

        assertFalse(treatService.feedBee(player, foreign, treat, new BigNumber(1)));

        assertEquals(new BigNumber(10), foreign.getXp());
        assertUnchanged();
    }

    @Test
    void treatOutsideInventoryIsRejected() {
        Treat foreign = treat();

        assertFalse(treatService.feedBee(player, bee, foreign, new BigNumber(1)));

        assertEquals(new BigNumber(3), foreign.getQuantity());
        assertUnchanged();
    }

    private void assertUnchanged() {
        assertEquals(new BigNumber(10), bee.getXp());
        assertEquals(new BigNumber(3), treat.getQuantity());
        assertTrue(inInventory(treat));
    }

    private boolean inInventory(Treat item) {
        return player.getInventory().getItems(Treat.class).stream().anyMatch(it -> it == item);
    }

    private static Bee bee() {
        Bee bee = new Bee();
        bee.setName("bee");
        bee.setXp(new BigNumber(10));
        return bee;
    }

    private static Treat treat() {
        Treat treat = new Treat();
        treat.setName("treat");
        treat.setXp(new BigNumber(5));
        treat.setQuantity(new BigNumber(3));
        return treat;
    }

}
