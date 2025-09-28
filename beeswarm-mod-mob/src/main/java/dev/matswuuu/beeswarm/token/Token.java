package dev.matswuuu.beeswarm.token;

import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.math.AxisAlignedBB;
import gg.cristalix.enginex.Enginex;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.V3;
import lombok.experimental.SuperBuilder;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Token {

    public static final String PATH = "bedrock/token/%s.zip";

    Collection<UUID> availablePlayers = new HashSet<>();
    String bedrockModel;
    UUID uuid;
    double lifetime;
    V3 pos;

    @NonFinal
    EntityArmorStand entity;
    @Builder.Default
    @NonFinal
    long spawnTime = -1;

    public Token(String name, UUID uuid, double lifetime, V3 pos) {
        this.bedrockModel = String.format(PATH, name);
        this.uuid = uuid;
        this.lifetime = lifetime;
        this.pos = pos;
    }

    public void setAvailablePlayers(Collection<UUID> players) {
        availablePlayers.clear();
        availablePlayers.addAll(players);
    }

    public void spawn() {
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) Enginex.getClientApi().entityProvider()
                .newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(true);

        val x = pos.getX();
        val y = pos.getY();
        val z = pos.getZ();
        entity.teleport(x, y, z);

        val size = new V3(0.5, 0.5, 0.5);
        val newBB = AxisAlignedBB.of(
                x - size.getX(), y, z - size.getZ(),
                x + size.getX(), y + size.getY() * 2, z + size.getZ()
        );
        entity.setEntityBoundingBox(newBB);

        world.spawnEntity(entity);

        val nbt = entity.getCustomNbt();
        nbt.put("bedrockModel2", bedrockModel);
        nbt.put("animation", "idle");
    }

    public void remove() {
        if (entity != null) {
            val world = Enginex.getWorld();
            world.removeEntity(entity);
        }
    }

    public boolean isExpired() {
        return spawnTime != -1 && System.currentTimeMillis() - spawnTime > lifetime;
    }

    public boolean intersects(EntityPlayer player) {
        if (entity == null) return false;

        var playerId = player.getUniqueID();
        if (!availablePlayers.isEmpty() && !availablePlayers.contains(playerId)) return false;

        val playerBB = player.getEntityBoundingBox();
        val tokenBB = entity.getEntityBoundingBox();
        return playerBB.intersects(tokenBB);
    }

    public void onCollect(EntityPlayer player) {
        if (entity == null) return;

        val animate = BeanInjector.getInstance().get(SettingsServiceImpl.class)
                .getBoolean(Settings.ENABLE_TOKEN_COLLECT_ANIMATION);
        if (animate) {
            val nbt = entity.getCustomNbt();
            nbt.put("animation", "collect");
            Enginex.getTimerManager().after(1.5, self -> remove());
        } else {
            remove();
        }
    }

}
