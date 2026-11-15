package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutAnimation;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityStatus;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import ru.cristalix.core.model.BedrockModelParameters;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A {@link Mob} spawned for a single player: only its owner can see it. The client draws its name,
 * level and health over it from its {@link MobNbt custom NBT} and health.
 */
@Getter
public class MobEntity extends SimpleFakeLivingEntity {

    /**
     * The entity status that plays the hurt animation.
     */
    private static final byte STATUS_HURT = 2;
    /**
     * The entity animation that swings the main arm.
     */
    private static final int ANIMATION_SWING = 0;

    private final Mob mob;
    private final UUID ownerId;
    private boolean hurt;
    private boolean swing;
    /** The server tick the mob may strike its owner again from. */
    @Setter
    private int nextAttackTick;
    /** The server tick the mob may look for a new path to its owner from. */
    @Setter
    private int nextPathTick;
    /** Where the owner stood when the mob last set off for them, {@code null} until it does. */
    @Setter
    private Location pathTarget;
    /** The server tick the mob's attack animation ends at, {@code 0} until it first strikes. */
    private int attackAnimationEndTick;
    /** The animation the mob plays right now, {@code null} for the model's own. */
    private String animation;

    public MobEntity(FakeEntityAPI api, Mob mob, UUID ownerId, Location location) {
        super(api, BaseMobDefinition.requireType(mob.getEntityTypeId()), location);
        this.mob = mob;
        this.ownerId = ownerId;

        setVisibility(player -> ownerId.equals(player.getUniqueId()));
        setSilent(true);
        setMovementType(mob.getMovementType());
        setSpeed(mob.getSpeed());
        setMaxHealth((float) mob.getMaxHealth());
        setDimensions(mob.getWidth(), mob.getHeight());
        setHeadYaw(location.getYaw());
        ModelDisplayUtils.applyModel(this, mob.getModelDisplay());
        writeInfo();
        updateHealth();
    }

    /**
     * Writes the mob's name, level and maximum health to its custom NBT, which the client draws its
     * health bar from, see {@link MobNbt}. Called before the entity spawns, so the spawn packet
     * carries it.
     */
    private void writeInfo() {
        updateCustomNBT(nbt -> {
            nbt.setString(MobNbt.DISPLAY_NAME, mob.getDisplayName());
            nbt.setInt(MobNbt.LEVEL, mob.getLevel());
            nbt.setDouble(MobNbt.MAX_HEALTH, mob.getMaxHealth());
            return nbt;
        });
    }

    /**
     * Shows the mob's current health in the entity's health, which its health bar shows.
     */
    public void updateHealth() {
        setHealth((float) mob.getHealth());
    }

    /**
     * Plays the hurt animation with the next update.
     */
    public void playHurt() {
        hurt = true;
    }

    /**
     * Swings the mob's arm with the next update.
     */
    public void playSwing() {
        swing = true;
    }

    /**
     * Plays the mob's attack animation from {@code tick} for its attack animation duration, see
     * {@link #updateAnimation}.
     */
    public void playAttack(int tick) {
        attackAnimationEndTick = tick + BeeSwarm.animationTicks(mob.getAttackAnimationDuration());
    }

    /**
     * Shows the animation the mob should play at {@code tick}: its attack animation until that ends,
     * then its walk animation while it walks, and the model's own animation otherwise. A mob without
     * the attack or walk animation plays the next one down instead. Clients hear of it only when the
     * animation changes.
     */
    public void updateAnimation(int tick) {
        String next = null;
        if (tick < attackAnimationEndTick && StringUtils.isNotBlank(mob.getAttackAnimation())) {
            next = mob.getAttackAnimation();
        } else if (getNavigator().isActive() && StringUtils.isNotBlank(mob.getWalkAnimation())) {
            next = mob.getWalkAnimation();
        }
        if (Objects.equals(next, animation)) return;

        animation = next;
        String shown = next != null ? next : mob.getModelDisplay().getAnimation();
        updateCustomNBT(nbt -> {
            if (StringUtils.isNotBlank(shown)) {
                nbt.setString(BedrockModelParameters.ANIMATION, shown);
            } else {
                nbt.remove(BedrockModelParameters.ANIMATION);
            }
            return nbt;
        });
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
        if (swing) {
            PacketPlayOutAnimation animation = new PacketPlayOutAnimation();
            animation.a = getEntityId();
            animation.b = ANIMATION_SWING;
            packets.add(animation);
            swing = false;
        }
    }

}
