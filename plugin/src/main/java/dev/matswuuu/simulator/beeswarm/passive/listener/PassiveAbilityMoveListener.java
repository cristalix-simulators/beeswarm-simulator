package dev.matswuuu.simulator.beeswarm.passive.listener;

import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.CooldownUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.time.Duration;

/**
 * Applies every worn passive ability of type {@code T} when its owner steps into another block.
 *
 * <p>An ability with a {@link PassiveAbility#getCooldown() cooldown} applies at most once per
 * cooldown; one without it applies on every step.
 */
public abstract class PassiveAbilityMoveListener<T extends PassiveAbility> implements Listener {

    private final Class<T> type;

    protected PassiveAbilityMoveListener(Class<T> type) {
        this.type = type;
    }

    /**
     * @param standingBlock the block the player stepped into
     */
    protected abstract void apply(BeeSwarmPlayer simulatorPlayer, Block standingBlock, T ability);

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEvent(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to == null || isSameBlock(event.getFrom(), to)) return;

        BeeSwarmPlayer simulatorPlayer = event.getPlayer().getBungeePlayer();
        if (simulatorPlayer == null) return;

        Block standingBlock = to.getBlock();
        for (T ability : simulatorPlayer.getPassiveAbilities(type)) {
            Duration cooldown = ability.getCooldown();
            if (cooldown == null || cooldown.isZero() || cooldown.isNegative()) {
                apply(simulatorPlayer, standingBlock, ability);
                continue;
            }
            CooldownUtils.execute(simulatorPlayer.getId() + "-passive-" + ability.getName(),
                    () -> apply(simulatorPlayer, standingBlock, ability), cooldown.toMillis());
        }
    }

    private static boolean isSameBlock(Location from, Location to) {
        return from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()
                && from.getWorld() == to.getWorld();
    }

}
