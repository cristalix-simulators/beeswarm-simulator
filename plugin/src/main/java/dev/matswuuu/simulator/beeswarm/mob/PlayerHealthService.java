package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

/**
 * The health of the players, which the mobs strike at, see {@link MobPursuitService}.
 *
 * <p>Every player has {@link MobConfig#getPlayerMaxHealth()} health and gets
 * {@link MobConfig#getPlayerHealthRegen()} of it back per second. The health is the game's own: the
 * player's hearts only show the share of it that is left, and never run out. A player whose health
 * does run out is sent to the spawn of the world they are in with full health.
 *
 * <p>Only the damage taken is kept, in {@link BeeSwarmPlayer#getDamageTaken()}, so a player who has
 * just joined has full health.
 */
@Slf4j
public class PlayerHealthService {

    public static final long TICKS_INTERVAL = 20;

    /**
     * The least the hearts show while the player is alive: half a heart. Emptying them would kill the
     * player for real.
     */
    private static final double MIN_HEARTS_HEALTH = 1;
    private static final String DEATH_MESSAGE = "§cВы погибли! §7Мобы отправили вас на спавн.";

    private final ConfigSupplier<MobConfig> mobConfig;
    private final SimulatorWorldService worldService;

    public PlayerHealthService(ConfigSupplier<MobConfig> mobConfig, SimulatorWorldService worldService) {
        this.mobConfig = mobConfig;
        this.worldService = worldService;
    }

    /**
     * Gives every damaged player a second's worth of health back.
     */
    public void tick() {
        double regen = mobConfig.get().getPlayerHealthRegen();
        if (regen <= 0) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(player.getUniqueId());
            if (simulatorPlayer == null || simulatorPlayer.getDamageTaken() <= 0) continue;

            simulatorPlayer.setDamageTaken(Math.max(0, simulatorPlayer.getDamageTaken() - regen));
            updateHearts(simulatorPlayer, player);
        }
    }

    /**
     * Takes the amount of health from the player and plays their hurt animation. If that was the last
     * of their health, they die: they are sent to the spawn of their world with full health.
     *
     * @return whether the player died
     */
    public boolean damage(BeeSwarmPlayer simulatorPlayer, double amount) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null || amount <= 0) return false;

        player.playEffect(EntityEffect.HURT);
        double damageTaken = simulatorPlayer.getDamageTaken() + amount;
        if (damageTaken < mobConfig.get().getPlayerMaxHealth()) {
            simulatorPlayer.setDamageTaken(damageTaken);
            updateHearts(simulatorPlayer, player);
            return false;
        }

        simulatorPlayer.setDamageTaken(0);
        updateHearts(simulatorPlayer, player);
        // Not SimulatorWorldService#teleport: dying is not a visit to the world, which that counts
        // towards the requirements.
        Location spawn = worldService.requireWorld(player.getWorld()).getMap()
                .requirePoint("spawn").getAdjustedLocation();
        player.teleport(spawn);
        player.sendMessage(DEATH_MESSAGE);
        log.debug("Player killed by a mob. playerId={}", simulatorPlayer.getId());
        return true;
    }

    /**
     * Shows the share of the player's health that is left on their hearts.
     */
    private void updateHearts(BeeSwarmPlayer simulatorPlayer, Player player) {
        double share = 1 - simulatorPlayer.getDamageTaken() / mobConfig.get().getPlayerMaxHealth();
        double maxHearts = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        player.setHealth(Math.clamp(maxHearts * share, Math.min(MIN_HEARTS_HEALTH, maxHearts), maxHearts));
    }

}
