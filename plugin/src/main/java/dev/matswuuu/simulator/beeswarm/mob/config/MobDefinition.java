package dev.matswuuu.simulator.beeswarm.mob.config;

import dev.matswuuu.simulator.reward.HasRewards;
import dev.matswuuu.simulator.reward.config.Reward;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * A mob that lives in the world: every player gets their own copy of it, which spawns while they are
 * in its spawn zone and respawns after it is killed.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class MobDefinition extends BaseMobDefinition implements HasRewards {

    @Min(1)
    private int level = 1;
    @NotNull
    private Duration respawnInterval;
    /**
     * The zone the mob lives in. A player walking into it gets the mob spawned for them, and
     * walking out of it despawns the mob.
     */
    @NotBlank
    private String spawnZone;
    /**
     * The point the mob spawns at.
     */
    @NotBlank
    private String spawnPoint;
    @NotNull
    private List<@Valid @NotNull Reward> rewards = new ArrayList<>();
    /**
     * Whether the mob keeps the health it had when it despawned, across spawns and sessions,
     * instead of spawning with {@code maxHealth} every time.
     */
    private boolean saveHealth;

    @Override
    public List<Reward> getRewards() {
        return rewards;
    }

}
