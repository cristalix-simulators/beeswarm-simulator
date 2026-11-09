package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import lombok.Getter;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityStatus;
import org.bukkit.Location;

import java.util.List;
import java.util.UUID;

/**
 * A {@link Mob} spawned for a single player: only its owner can see it.
 */
@Getter
public class MobEntity extends SimpleFakeLivingEntity {

    /**
     * The entity status that plays the hurt animation.
     */
    private static final byte STATUS_HURT = 2;

    private final Mob mob;
    private final UUID ownerId;
    private boolean hurt;

    public MobEntity(FakeEntityAPI api, Mob mob, UUID ownerId, Location location) {
        super(api, MobDefinition.requireType(mob.getEntityTypeId()), location);
        this.mob = mob;
        this.ownerId = ownerId;

        setVisibility(player -> ownerId.equals(player.getUniqueId()));
        setCustomNameVisible(true);
        setSilent(true);
        setSpeed(mob.getSpeed());
        setMaxHealth((float) mob.getMaxHealth());
        setDimensions(mob.getWidth(), mob.getHeight());
        setHeadYaw(location.getYaw());
        ModelDisplayUtils.applyModel(this, mob.getModelDisplay());
        updateHealth();
    }

    /**
     * Shows the mob's current health in its health and name.
     */
    public void updateHealth() {
        setHealth((float) mob.getHealth());
        String health = new BigNumber(Math.ceil(mob.getHealth())).getFormatted();
        setCustomName("%s §7Ур. %d §c%s❤".formatted(mob.getDisplayName(), mob.getLevel(), health));
    }

    /**
     * Plays the hurt animation with the next update.
     */
    public void playHurt() {
        hurt = true;
    }

    @Override
    protected void appendUpdatePackets(List<Packet<?>> packets) {
        super.appendUpdatePackets(packets);
        if (hurt) {
            PacketPlayOutEntityStatus status = new PacketPlayOutEntityStatus();
            status.a = getEntityId();
            status.b = STATUS_HURT;
            packets.add(status);
            hurt = false;
        }
    }

}
