package org.matswuuu.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.consumer.TriConsumer;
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
    final float width;
    final float height;

    final Set<Consumer<AbstractEntity>> entityMovesListeners = new HashSet<>();
    final Set<Consumer<AbstractEntity>> entityDiesListeners = new HashSet<>();
    final Set<BiConsumer<AbstractEntity, Boolean>> collisionStateChangesListeners = new HashSet<>();
    final Set<BiConsumer<AbstractEntity, Boolean>> visibilityStateChangesListeners = new HashSet<>();
    final Set<TriConsumer<AbstractEntity, String, String>> worldChangesListeners = new HashSet<>();

    ItemStack texture;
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

    public void setTexture(ItemStack texture) {
        this.texture = texture;
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
    }

    public void removeEntity() {
        Enginex.getWorld().removeEntity(entity);
        alive = false;
    }

    public V3 getEntityV3() {
        return new V3(entity.getX(), entity.getY(), entity.getZ());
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

    public void onEntityMoves(Consumer<AbstractEntity> consumer) {
        entityMovesListeners.add(consumer);
    }

    public void onEntityDies(Consumer<AbstractEntity> consumer) {
        entityDiesListeners.add(consumer);
    }

    public void onCollisionStateChanges(BiConsumer<AbstractEntity, Boolean> consumer) {
        collisionStateChangesListeners.add(consumer);
    }

    public void onVisibilityStateChanges(BiConsumer<AbstractEntity, Boolean> consumer) {
        visibilityStateChangesListeners.add(consumer);
    }

    public void onWorldChanges(TriConsumer<AbstractEntity, String, String> consumer) {
        worldChangesListeners.add(consumer);
    }

    public void entityMoves() {
        for (val consumer : entityMovesListeners)
            consumer.accept(this);
    }

    public void entityDies() {
        for (val consumer : entityDiesListeners)
            consumer.accept(this);
    }

    public void collisionStateChanges(boolean state) {
        wasIntersected = state;

        for (val consumer : collisionStateChangesListeners)
            consumer.accept(this, state);
    }

    public void visibilityStateChanges(boolean state) {
        alive = state;

        for (val consumer : visibilityStateChangesListeners)
            consumer.accept(this, state);
    }

    public void worldChanges(String previousWorldName, String currentWorldName) {
        for (val consumer : worldChangesListeners)
            consumer.accept(this, previousWorldName, currentWorldName);
    }

}
