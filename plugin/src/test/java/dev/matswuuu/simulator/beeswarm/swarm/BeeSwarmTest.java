package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.bukkit.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BeeSwarmTest {

    private static final ModelDisplay MODEL = model("bedrock/beeswarm/bee.model");
    private static final ModelDisplay OTHER_MODEL = model("bedrock/beeswarm/other-bee.model");

    private final Map<Integer, HiveSlot> slots = new HashMap<>();
    private final BeeSwarmPlayer owner = mock(BeeSwarmPlayer.class);
    private final BeeSwarm swarm = new BeeSwarm(owner, 42L);

    @BeforeEach
    void setUp() {
        when(owner.getHiveSlots()).thenReturn(slots);
    }

    @Test
    void followsWithEveryBeeOrderedBySlot() {
        slots.put(30, slot(bee(MODEL)));
        slots.put(-10, slot(bee(null)));
        slots.put(20, slot(null));

        assertTrue(swarm.refresh());
        assertEquals(List.of(-10, 30), swarm.getBees().stream().map(SwarmBeeData::getSlotId).toList());
        assertNull(swarm.getBees().get(0).getModelDisplay());
        assertEquals(MODEL, swarm.getBees().get(1).getModelDisplay());
    }

    @Test
    void reportsOnlyRealChanges() {
        slots.put(1, slot(bee(MODEL)));
        assertTrue(swarm.refresh());
        assertFalse(swarm.refresh());

        slots.get(1).setBee(bee(model("bedrock/beeswarm/bee.model")));
        assertFalse(swarm.refresh());

        slots.get(1).setBee(bee(OTHER_MODEL));
        assertTrue(swarm.refresh());
    }

    @Test
    void keepsEachBeesSeedWhenOtherSlotsChange() {
        slots.put(1, slot(bee(MODEL)));
        swarm.refresh();
        long seed = swarm.getBees().get(0).getSeed();

        slots.put(0, slot(bee(MODEL)));
        swarm.refresh();

        assertEquals(seed, swarm.getBees().get(1).getSeed());
    }

    @Test
    void doesNotDrawModelsWithoutAPath() {
        slots.put(1, slot(bee(model(""))));
        swarm.refresh();

        assertNull(swarm.getBees().get(0).getModelDisplay());
    }

    @Test
    void locatesBeesAroundTheOwner() {
        slots.put(5, slot(bee(MODEL)));
        slots.put(9, slot(bee(MODEL)));
        swarm.refresh();
        Location ownerLocation = new Location(null, 100, 64, -20);

        Location location = swarm.getBeeLocation(9, ownerLocation, 1234).orElseThrow();

        double[] offset = new double[3];
        BeeMotion.follow(swarm.getBees().get(1).getSeed(), 1, 1234, offset);
        assertEquals(100 + offset[0], location.getX());
        assertEquals(64 + offset[1], location.getY());
        assertEquals(-20 + offset[2], location.getZ());
        assertTrue(swarm.getBeeLocation(7, ownerLocation, 1234).isEmpty());
    }

    @Test
    void timesFlightsByDistance() {
        Location from = new Location(null, 0, 64, 0);

        assertEquals(108, BeeSwarm.arrivalTick(100, from, new Location(null, 1, 64, 0)), "the shortest flight");
        assertEquals(113, BeeSwarm.arrivalTick(100, from, new Location(null, 5, 64, 0)));
        assertEquals(100, BeeSwarm.arrivalTick(100, from, new Location(null, 30, 64, 0)), "too far to fly");
        assertEquals(60, BeeSwarm.flightTicks(from, new Location(null, 30, 64, 0)), "the longest flight");
    }

    private static HiveSlot slot(Bee bee) {
        HiveSlot slot = new HiveSlot();
        slot.setBee(bee);
        return slot;
    }

    private static Bee bee(ModelDisplay model) {
        Bee bee = new Bee();
        bee.setName("basic-bee");
        bee.setModelDisplay(model);
        return bee;
    }

    private static ModelDisplay model(String path) {
        ModelDisplay model = new ModelDisplay();
        model.setPath(path);
        model.setTexturePath("texture");
        return model;
    }

}
