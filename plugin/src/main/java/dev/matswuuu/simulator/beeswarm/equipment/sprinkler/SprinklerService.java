package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.VisualObjectService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Places the sprinklers of players on fields and restores the collected flowers around them.
 *
 * <p>A placed sprinkler belongs to the field it stands on. Every
 * {@link Sprinkler#getUsageInterval() usageInterval}, it restores the collected flowers of that
 * field whose blocks lie within {@link Sprinkler#getRadius() radius} blocks of its own on x and z.
 * It is drawn as a {@link SprinklerModel}, seen by the owner only.
 *
 * <p>A player has up to {@link Sprinkler#getCount() count} sprinklers placed; placing one more
 * removes the oldest. Sprinklers are runtime only and are removed when the owner leaves or changes
 * or takes off their sprinkler.
 */
@Slf4j
public class SprinklerService {

    public static final long TICKS_INTERVAL = 5;

    /**
     * How many blocks below the given location a flower is searched for to stand the sprinkler on,
     * so a player placing it mid-jump still puts it on the ground.
     */
    private static final int GROUND_DEPTH = 2;
    private static final double BLOCK_HALF_WIDTH = 0.5;

    private final FieldService fieldService;
    private final FlowerService flowerService;
    private final VisualObjectService visualObjectService;

    /**
     * key = owner id, value = the owner's placed sprinklers, oldest first
     */
    private final Map<UUID, List<PlacedSprinkler>> sprinklers = new HashMap<>();

    public SprinklerService(FieldService fieldService,
                            FlowerService flowerService,
                            VisualObjectService visualObjectService) {
        this.fieldService = fieldService;
        this.flowerService = flowerService;
        this.visualObjectService = visualObjectService;
    }

    /**
     * Places the player's equipped sprinkler at the location, removing their oldest placed one if
     * they already have as many as the sprinkler allows.
     *
     * @return {@code false} if the player wears no sprinkler or the location is off a field
     */
    public boolean placeSprinkler(BeeSwarmPlayer simulatorPlayer, Location location) {
        Sprinkler sprinkler = simulatorPlayer.<Sprinkler>getEquipment(EquipmentType.SPRINKLER).orElse(null);
        if (sprinkler == null) return false;

        Field field = fieldService.getFieldAt(location).orElse(null);
        if (field == null) return false;

        List<PlacedSprinkler> ownerSprinklers =
                sprinklers.computeIfAbsent(simulatorPlayer.getId(), _ -> new ArrayList<>());
        while (ownerSprinklers.size() >= sprinkler.getCount()) {
            visualObjectService.removeVisualObjects(ownerSprinklers.removeFirst().model);
        }

        Location center = pickCenter(location);
        SprinklerModel model = new SprinklerModel(center, sprinkler.getRadius() + BLOCK_HALF_WIDTH,
                sprinkler.getModelDisplay(), sprinkler.getUsageInterval());
        model.getWhoCanView().add(simulatorPlayer.getId());
        visualObjectService.addVisualObjects(model);

        long nextUseTime = System.currentTimeMillis() + sprinkler.getUsageInterval().toMillis();
        ownerSprinklers.add(new PlacedSprinkler(simulatorPlayer, sprinkler, field, center.getBlock(), nextUseTime, model));
        return true;
    }

    /**
     * @return the middle of the bottom of the flower block at the location or up to
     * {@value #GROUND_DEPTH} blocks below it, or of the block at the location if there is none,
     * turned the way the location faces
     */
    private Location pickCenter(Location location) {
        Block block = location.getBlock();
        for (int depth = 0; depth <= GROUND_DEPTH; depth++) {
            Block below = block.getRelative(BlockFace.DOWN, depth);
            if (fieldService.getFieldFlower(below).isPresent()) {
                block = below;
                break;
            }
        }

        Location center = block.getLocation().add(BLOCK_HALF_WIDTH, 0, BLOCK_HALF_WIDTH);
        center.setYaw(location.getYaw());
        return center;
    }

    /**
     * Restores the collected flowers of the sprinkler's field within its radius.
     */
    private void useSprinkler(PlacedSprinkler placed) {
        int radius = placed.sprinkler.getRadius();
        int radiusSquared = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radiusSquared) continue;

                Flower flower = fieldService.getFieldFlower(placed.block.getRelative(dx, 0, dz)).orElse(null);
                if (flower == null || flower.isAlive()) continue;
                if (!flower.getFieldName().equals(placed.field.getName())) continue;

                flowerService.respawnFlower(flower);
            }
        }
    }

    /**
     * Uses every placed sprinkler whose use time came, and removes the sprinklers of owners who
     * left.
     *
     * <p>A failure is contained to its owner, so it does not stall everyone else's sprinklers.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        for (UUID ownerId : List.copyOf(sprinklers.keySet())) {
            List<PlacedSprinkler> ownerSprinklers = sprinklers.get(ownerId);
            if (ownerSprinklers.isEmpty()) {
                sprinklers.remove(ownerId);
                continue;
            }

            BeeSwarmPlayer simulatorPlayer = ownerSprinklers.getFirst().simulatorPlayer;
            try {
                tickOwner(simulatorPlayer, ownerSprinklers, now);
            } catch (Exception exception) {
                log.error("Failed to tick sprinklers. playerId={}", ownerId, exception);
            }
        }
    }

    private void tickOwner(BeeSwarmPlayer simulatorPlayer, List<PlacedSprinkler> ownerSprinklers, long now) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null || !player.isOnline()) {
            removeSprinklers(simulatorPlayer);
            return;
        }

        for (PlacedSprinkler placed : ownerSprinklers) {
            if (placed.nextUseTime > now) continue;

            // From now rather than from the missed use time, so a stalled server does not make
            // the sprinkler catch up with a burst of uses.
            placed.nextUseTime = now + placed.sprinkler.getUsageInterval().toMillis();
            useSprinkler(placed);
        }
    }

    /**
     * Removes every sprinkler the player has placed.
     */
    public void removeSprinklers(BeeSwarmPlayer simulatorPlayer) {
        List<PlacedSprinkler> ownerSprinklers = sprinklers.remove(simulatorPlayer.getId());
        if (ownerSprinklers != null) {
            ownerSprinklers.forEach(placed -> visualObjectService.removeVisualObjects(placed.model));
        }
    }

    private static final class PlacedSprinkler {

        private final BeeSwarmPlayer simulatorPlayer;
        private final Sprinkler sprinkler;
        /**
         * The field the sprinkler stands on and restores the flowers of.
         */
        private final Field field;
        /**
         * The block the sprinkler stands in, the middle of its area.
         */
        private final Block block;
        private final SprinklerModel model;
        /**
         * The epoch millis the sprinkler is used next at.
         */
        private long nextUseTime;

        private PlacedSprinkler(BeeSwarmPlayer simulatorPlayer,
                                Sprinkler sprinkler,
                                Field field,
                                Block block,
                                long nextUseTime,
                                SprinklerModel model) {
            this.simulatorPlayer = simulatorPlayer;
            this.sprinkler = sprinkler;
            this.field = field;
            this.block = block;
            this.nextUseTime = nextUseTime;
            this.model = model;
        }

    }

}
