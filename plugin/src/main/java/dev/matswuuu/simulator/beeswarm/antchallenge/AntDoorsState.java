package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.LawnmowerDefinition;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The doors of one player's ant challenge. From the lawnmower's
 * {@link LawnmowerDefinition#getActivationRound() activation round} on, all doors are in play, and
 * they go round and round together: they rest for a random cooldown, then a door picked at random
 * blinks red for the warning duration, faster the higher the round, and lets a lawnmower out, which
 * drives straight across the field at the round's speed and hurts the player once if it runs into
 * them. Once the lawnmower is gone, the doors rest again.
 *
 * <p>The blinking is shown to the player alone, with fake blocks.
 */
final class AntDoorsState {

    private enum Phase {
        RESTING,
        WARNING,
        DRIVING
    }

    private final List<AntDoor> doors;
    private Phase phase = Phase.RESTING;
    /** Whether the activation round was reached and the doors have started resting. */
    private boolean activated;
    /** The door picked for the current warning and drive, {@code null} while resting. */
    private AntDoor door;
    /** The tick the current rest or warning ends at. */
    private int phaseEndTick;
    /** Whether the blinking door shows red right now. */
    private boolean lit;
    private int nextBlinkTick;
    private LawnmowerEntity lawnmower;
    /** Whether the lawnmower driving has hit the player already: it hits once per drive. */
    private boolean hit;

    /**
     * @param doors the doors to pick from, not empty
     */
    AntDoorsState(List<AntDoor> doors) {
        if (doors.isEmpty()) throw new IllegalArgumentException("There must be at least one door");
        this.doors = List.copyOf(doors);
    }

    /**
     * Moves the doors on to the tick.
     *
     * @return whether a lawnmower killed the player
     */
    boolean tick(Player player, int round, int tick, LawnmowerDefinition definition, MobService mobService) {
        if (round < definition.getActivationRound()) return false;
        if (!activated) {
            activated = true;
            rest(tick, definition);
        }

        return switch (phase) {
            case RESTING -> {
                if (tick >= phaseEndTick) {
                    door = doors.get(ThreadLocalRandom.current().nextInt(doors.size()));
                    phase = Phase.WARNING;
                    phaseEndTick = tick + toTicks(definition.getWarningDuration());
                    nextBlinkTick = tick;
                }
                yield false;
            }
            case WARNING -> {
                if (tick >= phaseEndTick) {
                    showLit(player, false, definition);
                    launch(player, round, definition);
                } else if (tick >= nextBlinkTick) {
                    showLit(player, !lit, definition);
                    nextBlinkTick = tick + definition.getBlinkIntervalTicks(round);
                }
                yield false;
            }
            case DRIVING -> drive(player, tick, definition, mobService);
        };
    }

    private void launch(Player player, int round, LawnmowerDefinition definition) {
        double blocksPerTick = definition.getSpeed(round) / 20;
        lawnmower = new LawnmowerEntity(FakeEntityAPI.getInstance(), definition, door, player.getUniqueId(), blocksPerTick);
        lawnmower.spawn();
        hit = false;
        phase = Phase.DRIVING;
    }

    private boolean drive(Player player, int tick, LawnmowerDefinition definition, MobService mobService) {
        boolean done = lawnmower.drive();
        boolean killed = false;
        if (!hit && lawnmower.intersects(player)) {
            hit = true;
            killed = mobService.damage(player, definition.getDamage());
        }
        if (done) {
            removeLawnmower();
            rest(tick, definition);
        }
        return killed;
    }

    private void rest(int tick, LawnmowerDefinition definition) {
        long min = definition.getMinCooldown().toMillis();
        long max = definition.getMaxCooldown().toMillis();
        long cooldown = max > min ? ThreadLocalRandom.current().nextLong(min, max + 1) : min;
        phase = Phase.RESTING;
        phaseEndTick = tick + (int) (cooldown / 50);
        door = null;
    }

    /**
     * Shows the picked door's blocks to the player red, or as they really are.
     */
    @SuppressWarnings("deprecation")
    private void showLit(Player player, boolean lit, LawnmowerDefinition definition) {
        this.lit = lit;
        if (door == null) return;
        for (Block block : door.blocks()) {
            if (lit) {
                player.sendBlockChange(block.getLocation(), definition.getBlinkMaterial(), (byte) definition.getBlinkData());
            } else {
                player.sendBlockChange(block.getLocation(), block.getType(), block.getData());
            }
        }
    }

    /**
     * Takes the lawnmower away and shows the doors as they really are, as when the challenge ends.
     *
     * @param player the player to show the doors to, {@code null} if they are gone
     */
    void clear(Player player, LawnmowerDefinition definition) {
        removeLawnmower();
        if (player != null && lit) {
            showLit(player, false, definition);
        }
    }

    private void removeLawnmower() {
        if (lawnmower != null) {
            lawnmower.remove();
            lawnmower = null;
        }
    }

    private static int toTicks(Duration duration) {
        return (int) Math.max(1, duration.toMillis() / 50);
    }

}
