package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * Has the mobs spawned for a player chase that player and strike them.
 *
 * <p>A mob walks towards its player at its speed, finding its way round obstacles, until the player
 * is within its reach. There it stops, faces the player and strikes them every
 * {@link Mob#getAttackInterval()}, each strike taking {@link Mob#getDamage()} of the player's health,
 * see {@link PlayerHealthService}. It sets off again as soon as the player steps out of its reach.
 *
 * <p>The chase ends with the mob: the mob despawns when the player leaves its spawn zone, dying
 * included, see {@link MobZoneListener}.
 */
@Slf4j
public class MobPursuitService {

    public static final long TICKS_INTERVAL = 1;

    /**
     * How far from the side of the mob, horizontally, the player is within its reach.
     */
    private static final double REACH = 1.5;
    /**
     * How far above the top of the mob, or below its feet, the player's feet are still within its
     * reach.
     */
    private static final double VERTICAL_REACH = 1;
    /**
     * The least ticks between two searches for a path by the same mob.
     */
    private static final int PATH_INTERVAL_TICKS = 10;
    /**
     * How far, in blocks, the player moves from where a walking mob is heading before it looks for a
     * new path.
     */
    private static final double PATH_TARGET_TOLERANCE = 1;

    private final PlayerHealthService playerHealthService;

    public MobPursuitService(PlayerHealthService playerHealthService) {
        this.playerHealthService = playerHealthService;
    }

    /**
     * Moves the chase of every spawned mob on by a tick.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's mobs.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        for (Player player : Bukkit.getOnlinePlayers()) {
            BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(player.getUniqueId());
            if (simulatorPlayer == null) continue;

            try {
                for (Mob mob : simulatorPlayer.getMobs().values()) {
                    // A player who died is at the spawn already: the other mobs do not strike them.
                    if (pursue(simulatorPlayer, player, mob, tick)) break;
                }
            } catch (Exception exception) {
                log.error("Failed to move mobs. playerId={}", simulatorPlayer.getId(), exception);
            }
        }
    }

    /**
     * @return whether the mob killed the player
     */
    private boolean pursue(BeeSwarmPlayer simulatorPlayer, Player player, Mob mob, int tick) {
        MobEntity entity = mob.getEntity();
        if (entity == null) return false;

        Location playerLocation = player.getLocation();
        Location location = entity.getLocation();
        if (!Objects.equals(location.getWorld(), playerLocation.getWorld())) return false;

        if (isWithinReach(mob, location, playerLocation)) {
            entity.stopMoving();
            entity.lookAt(playerLocation);
            if (mob.getDamage() <= 0 || tick < entity.getNextAttackTick()) return false;

            entity.setNextAttackTick(tick + BeeSwarm.animationTicks(mob.getAttackInterval()));
            entity.playSwing();
            return playerHealthService.damage(simulatorPlayer, mob.getDamage());
        }

        // No path leads to a player in mid-air: the mob keeps the one it has until they land.
        if (mob.getSpeed() <= 0 || tick < entity.getNextPathTick() || !player.isOnGround()) return false;

        // Still on its way to where the player is, give or take: the path it has will do.
        Location pathTarget = entity.getPathTarget();
        if (entity.getNavigator().isActive() && pathTarget != null
                && pathTarget.distanceSquared(playerLocation) <= PATH_TARGET_TOLERANCE * PATH_TARGET_TOLERANCE) {
            return false;
        }

        entity.setNextPathTick(tick + PATH_INTERVAL_TICKS);
        entity.setPathTarget(playerLocation.clone());
        entity.moveTo(playerLocation, mob.getSpeed());
        return false;
    }

    private static boolean isWithinReach(Mob mob, Location location, Location playerLocation) {
        double reach = mob.getWidth() / 2.0 + REACH;
        double dx = playerLocation.getX() - location.getX();
        double dz = playerLocation.getZ() - location.getZ();
        double dy = playerLocation.getY() - location.getY();
        return dx * dx + dz * dz <= reach * reach
                && dy >= -VERTICAL_REACH && dy <= mob.getHeight() + VERTICAL_REACH;
    }

}
