package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntDefinition;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntFireTrailDefinition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.mob.Mob;
import dev.matswuuu.simulator.beeswarm.mob.MobEntity;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * The fire the ants of one player's challenge leave on the flowers of the field they walk over. A
 * flower burns for the trail's duration after an ant last walked over it, and a player standing in it
 * is hurt every damage interval. The fire is shown to the player alone, with fake blocks.
 */
final class AntFireTrail {

    /**
     * How long a burning player shows the flames on them, in ticks. Fire does not hurt by itself:
     * simulator-core cancels that damage, so this is for show.
     */
    private static final int FIRE_TICKS = 20;

    private final FieldService fieldService;
    /**
     * key = bukkit block key
     */
    private final Map<Long, BurningFlower> burning = new HashMap<>();
    /** The tick the player may be hurt by the fire again from. */
    private int nextBurnTick;

    AntFireTrail(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    /**
     * Puts out the flowers whose fire is over, sets alight the ones the ants with a fire trail stand
     * on, and burns the player if they stand in the fire.
     *
     * @return whether the fire killed the player
     */
    boolean tick(Player player, Map<Mob, AntDefinition> ants, int tick, MobService mobService) {
        Iterator<BurningFlower> iterator = burning.values().iterator();
        while (iterator.hasNext()) {
            BurningFlower flower = iterator.next();
            if (tick >= flower.endTick) {
                show(player, flower.block, false);
                iterator.remove();
            }
        }

        for (Map.Entry<Mob, AntDefinition> entry : ants.entrySet()) {
            AntFireTrailDefinition trail = entry.getValue().getFireTrail();
            MobEntity entity = entry.getKey().getEntity();
            if (trail == null || entity == null) continue;

            Block block = entity.getLocation().getBlock();
            if (fieldService.getFieldFlower(block).isEmpty()) continue;

            BurningFlower flower = burning.get(block.getBlockKey());
            if (flower == null) {
                flower = new BurningFlower(block);
                burning.put(block.getBlockKey(), flower);
                show(player, block, true);
            }
            flower.endTick = tick + toTicks(trail.getDuration());
            flower.trail = trail;
        }

        BurningFlower standing = burning.get(player.getLocation().getBlock().getBlockKey());
        if (standing == null || tick < nextBurnTick) return false;

        nextBurnTick = tick + toTicks(standing.trail.getDamageInterval());
        player.setFireTicks(FIRE_TICKS);
        return mobService.damage(player, standing.trail.getDamage());
    }

    /**
     * Puts out every flower, as when the challenge ends.
     *
     * @param player the player to show the flowers to, {@code null} if they are gone
     */
    void clear(Player player) {
        if (player != null) {
            burning.values().forEach(flower -> show(player, flower.block, false));
            player.setFireTicks(0);
        }
        burning.clear();
    }

    @SuppressWarnings("deprecation")
    private static void show(Player player, Block block, boolean burning) {
        if (burning) {
            player.sendBlockChange(block.getLocation(), Material.FIRE, (byte) 0);
        } else {
            player.sendBlockChange(block.getLocation(), block.getType(), block.getData());
        }
    }

    private static int toTicks(Duration duration) {
        return (int) Math.max(1, duration.toMillis() / 50);
    }

    private static final class BurningFlower {

        private final Block block;
        private int endTick;
        /** The trail of the ant that walked over the flower last. */
        private AntFireTrailDefinition trail;

        private BurningFlower(Block block) {
            this.block = block;
        }

    }

}
