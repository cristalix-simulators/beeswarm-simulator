package org.matswuuu.entity;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.TriConsumer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractEntity {
    final UUID uuid;
    final String world;
    final double speed;
    final Set<Consumer<AbstractEntity>> entityMovesConsumers = new HashSet<>();
    final Set<Consumer<AbstractEntity>> entityDiesConsumers = new HashSet<>();
    final Set<BiConsumer<AbstractEntity, Boolean>> onCollisionChangesConsumers = new HashSet<>();
    final Set<TriConsumer<AbstractEntity, String, String>> onWorldChangeConsumers = new HashSet<>();

    ItemStack texture;
    float width;
    float height;
    EntityArmorStand entity;

    boolean alive;
    boolean wasIntersected;

    protected AbstractEntity(UUID uuid, String world, double speed, ItemStack texture, float width, float height) {
        this.uuid = uuid;
        this.world = world;
        this.speed = speed;
        this.texture = texture;
        this.width = width;
        this.height = height;

        createEntity();
    }

    public void remove() {
        Enginex.getWorld().removeEntity(entity);
        alive = false;
    }

    public V3 getEntityV3() {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
    }

    public void createEntity() {
        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
//        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
        entity.setSize(width, height);

        Enginex.getWorld().spawnEntity(entity);
        alive = true;
    }

    public float getYaw(V3 loc) {
        val dx = entity.getX() - loc.getX();
        val dz = entity.getZ() - loc.getZ();

        return (float) (Math.atan2(dx, -dz) / Math.PI * 180.0);
    }

    public boolean intersectsPlayer() {
        val bb = entity.getEntityBoundingBox();
        val pBb = Enginex.getPlayer().getEntityBoundingBox();

        return pBb.intersects(bb);
    }

    public void die() {
        for (val consumer : entityDiesConsumers)
            consumer.accept(this);
    }

    public void onEntityMoves(Consumer<AbstractEntity> consumer) {
        entityMovesConsumers.add(consumer);
    }

    public void onEntityDies(Consumer<AbstractEntity> consumer) {
        entityDiesConsumers.add(consumer);
    }

    public void onCollisionChanges(BiConsumer<AbstractEntity, Boolean> consumer) {
        onCollisionChangesConsumers.add(consumer);
    }

    public void onWorldChanges(TriConsumer<AbstractEntity, String, String> consumer) {
        onWorldChangeConsumers.add(consumer);
    }
}
