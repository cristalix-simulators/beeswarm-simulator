package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.reward.config.Reward;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import dev.matswuuu.world.zone.WorldZone;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Location;

import java.time.Duration;
import java.util.List;

/**
 * A player's own copy of a {@link dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition}, with its
 * spawn zone and spawn point resolved.
 */
@Builder
@Data
public class Mob {

    private final int entityTypeId;
    private final String id;
    private final String displayName;
    private final double speed;
    private final float width;
    private final float height;
    private final double maxHealth;
    private final double damage;
    private final EntityModelDisplay modelDisplay;
    private final String walkAnimation;
    private final String attackAnimation;
    private final Duration attackAnimationDuration;
    private final int level;
    private final Duration respawnInterval;
    private final WorldZone spawnZone;
    private final Location spawnPoint;
    private final List<Reward> rewards;
    private final boolean saveHealth;

    /** Remaining health of the mob. */
    private double health;
    /**
     * Epoch millis the mob killed last respawns at, {@code 0} if it has not been killed since it
     * last spawned.
     */
    private long respawnAt;
    /** The fake entity of the mob while it is spawned for the player, otherwise {@code null}. */
    private MobEntity entity;

    /**
     * @return whether the mob was killed and its respawn interval has not passed by {@code now}
     */
    public boolean isRespawning(long now) {
        return respawnAt > now;
    }

}
