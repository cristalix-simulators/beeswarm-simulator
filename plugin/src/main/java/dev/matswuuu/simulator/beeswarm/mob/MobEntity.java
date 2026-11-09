package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import lombok.Getter;
import org.bukkit.Location;

import java.util.UUID;

/**
 * A {@link Mob} spawned for a single player: only its owner can see it.
 */
@Getter
public class MobEntity extends SimpleFakeLivingEntity {

    private final Mob mob;
    private final UUID ownerId;

    public MobEntity(FakeEntityAPI api, Mob mob, UUID ownerId, Location location) {
        super(api, MobDefinition.requireType(mob.getEntityTypeId()), location);
        this.mob = mob;
        this.ownerId = ownerId;

        setVisibility(player -> ownerId.equals(player.getUniqueId()));
        setCustomName("%s §7Ур. %d".formatted(mob.getDisplayName(), mob.getLevel()));
        setCustomNameVisible(true);
        setSilent(true);
        setSpeed(mob.getSpeed());
        setMaxHealth((float) mob.getMaxHealth());
        setHealth((float) mob.getHealth());
        setDimensions(mob.getWidth(), mob.getHeight());
        setHeadYaw(location.getYaw());
        ModelDisplayUtils.applyModel(this, mob.getModelDisplay());
    }

}
