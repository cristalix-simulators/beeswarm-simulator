package dev.matswuuu.simulator.beeswarm.mob.config;

import dev.matswuuu.fakeentity.entity.FakeEntityType;
import dev.matswuuu.simulator.reward.HasRewards;
import dev.matswuuu.simulator.reward.config.Reward;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.bukkit.entity.EntityType;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Data
public class MobDefinition implements HasRewards {

    /**
     * Network id of the vanilla living entity type the mob is sent to clients as.
     */
    @Positive
    private int entityTypeId;
    @NotBlank
    private String id;
    @NotBlank
    private String displayName;
    /** Movement speed in blocks per second. */
    @Min(0)
    private double speed;
    @Positive
    private float width;
    @Positive
    private float height;
    @Positive
    private double maxHealth;
    /** Damage a strike deals to the player, in vanilla health points: {@code 2} is one heart. */
    @Min(0)
    private double damage;
    @Valid
    @NotNull
    private EntityModelDisplay modelDisplay;
    /**
     * The animation of {@link #modelDisplay} the mob plays while it walks towards the player. A mob
     * without one keeps playing the model's own animation while it walks.
     */
    private String walkAnimation;
    /**
     * The animation of {@link #modelDisplay} the mob plays when it strikes the player. A mob without
     * one keeps playing the model's own animation while it strikes.
     */
    private String attackAnimation;
    /**
     * How long the mob plays {@link #attackAnimation} after each strike before it goes back to the
     * model's own animation, or to {@link #walkAnimation} if it is walking by then. It is also the
     * time between two strikes of the mob at the player.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration attackAnimationDuration = Duration.ofSeconds(1);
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
     * instead of spawning with {@link #maxHealth} every time.
     */
    private boolean saveHealth;

    @Override
    public List<Reward> getRewards() {
        return rewards;
    }

    @AssertTrue(message = "entityTypeId must be the id of a living entity type")
    public boolean isLivingEntityType() {
        try {
            requireType(entityTypeId);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * The fake entity type sent to clients for the network entity type id.
     *
     * @throws IllegalArgumentException if no living entity type has the id
     */
    @SuppressWarnings("deprecation")
    public static FakeEntityType requireType(int entityTypeId) {
        EntityType entityType = EntityType.fromId(entityTypeId);
        if (entityType == null) {
            throw new IllegalArgumentException("Unknown entity type id: %d".formatted(entityTypeId));
        }
        return FakeEntityType.of(entityType);
    }

}
