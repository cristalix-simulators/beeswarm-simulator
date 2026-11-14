package dev.matswuuu.simulator.beeswarm.event.viciousbee.boss;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.fakeentity.tracking.VisibilityFilter;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.config.ViciousBeeConfig;
import dev.matswuuu.simulator.beeswarm.mob.MobNbt;
import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityStatus;
import org.bukkit.Location;

import java.util.List;

/**
 * The vicious bee as the players of its arena see it. The client draws its health bar the way it does
 * a mob's, from its {@link MobNbt custom NBT} and health.
 */
public class ViciousBeeEntity extends SimpleFakeLivingEntity {

    /**
     * The entity status that plays the hurt animation.
     */
    private static final byte STATUS_HURT = 2;

    private boolean hurt;

    public ViciousBeeEntity(FakeEntityAPI api, ViciousBeeConfig config, Location location, VisibilityFilter visibility) {
        super(api, MobDefinition.requireType(config.getEntityTypeId()), location);
        setVisibility(visibility);
        setSilent(true);
        setNoGravity(true);
        setMaxHealth((float) config.getMaxHealth());
        setHealth((float) config.getMaxHealth());
        setDimensions(config.getWidth(), config.getHeight());
        setHeadYaw(location.getYaw());
        ModelDisplayUtils.applyModel(this, config.getModelDisplay());
        updateCustomNBT(nbt -> {
            nbt.setString(MobNbt.DISPLAY_NAME, config.getDisplayName());
            nbt.setInt(MobNbt.LEVEL, config.getLevel());
            nbt.setDouble(MobNbt.MAX_HEALTH, config.getMaxHealth());
            return nbt;
        });
    }

    /**
     * Moves the vicious bee to the location, facing its yaw, with the next update.
     */
    public void flyTo(Location location) {
        setLocation(location);
        setHeadYaw(location.getYaw());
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
