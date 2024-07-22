package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import dev.matswuuu.sprukkit.utils.consumer.TriConsumer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractEntity {

    String world;
    double speed;
    float width;
    float height;

    Set<Consumer<AbstractEntity>> entityMoveListeners = new HashSet<>();
    Set<Consumer<AbstractEntity>> entityDieListeners = new HashSet<>();
    Set<BiConsumer<AbstractEntity, Boolean>> collisionStateChangeListeners = new HashSet<>();
    Set<BiConsumer<AbstractEntity, Boolean>> visibilityStateChangeListeners = new HashSet<>();
    Set<TriConsumer<AbstractEntity, String, String>> worldChangeListeners = new HashSet<>();

    @NonFinal
    UUID uuid;

    @NonFinal
    ItemStack texture;
    @NonFinal
    EntityArmorStand entity;

    @NonFinal
    boolean alive;
    @NonFinal
    boolean wasIntersected;

    protected AbstractEntity(String world, double speed, ItemStack texture, float width, float height) {
        this.world = world;
        this.speed = speed;
        this.texture = texture;
        this.width = width;
        this.height = height;
    }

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
        entity.setInvisible(true);
        entity.setSmall(true);
        setTexture(texture);
        entity.setSize(width, height);

        world.spawnEntity(entity);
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

    public void onEntityMove(Consumer<AbstractEntity> consumer) {
        entityMoveListeners.add(consumer);
    }

    public void onEntityDie(Consumer<AbstractEntity> consumer) {
        entityDieListeners.add(consumer);
    }

    public void onCollisionStateChange(BiConsumer<AbstractEntity, Boolean> consumer) {
        collisionStateChangeListeners.add(consumer);
    }

    public void onVisibilityStateChange(BiConsumer<AbstractEntity, Boolean> consumer) {
        visibilityStateChangeListeners.add(consumer);
    }

    public void onWorldChange(TriConsumer<AbstractEntity, String, String> consumer) {
        worldChangeListeners.add(consumer);
    }

    public void entityMove() {
        for (val consumer : entityMoveListeners)
            consumer.accept(this);
    }

    public void entityDie() {
        for (val consumer : entityDieListeners)
            consumer.accept(this);
    }

    public void collisionStateChange(boolean state) {
        wasIntersected = state;

        for (val consumer : collisionStateChangeListeners)
            consumer.accept(this, state);
    }

    public void visibilityStateChange(boolean state) {
        alive = state;

        for (val consumer : visibilityStateChangeListeners)
            consumer.accept(this, state);
    }

    public void worldChange(String previousWorldName, String currentWorldName) {
        for (val consumer : worldChangeListeners)
            consumer.accept(this, previousWorldName, currentWorldName);
    }

}
