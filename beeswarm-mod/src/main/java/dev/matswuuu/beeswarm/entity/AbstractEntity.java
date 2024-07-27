package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractEntity<T extends AbstractEntity<T>> {

    @SuppressWarnings("unchecked")
    final T genericThis = (T) this;
    final UUID uuid;

    double speed;
    float width;
    float height;
    ItemStack texture;
    EntityArmorStand entity;
    Location location;

    @Setter(AccessLevel.NONE)
    boolean alive;
    boolean wasIntersected;

    public AbstractEntity(UUID uuid) {
        this.uuid = uuid;
    }

    public AbstractEntity() {
        this(UUID.randomUUID());
    }

    public void create() {
        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        entity.setSmall(true);
        rescale();
        setLocation(location);
        setTexture(texture);

        world.spawnEntity(entity);
        alive = true;
    }

    private void rescale() {
        entity.setSize(width, height);
    }

    public T setWidth(float width) {
        this.width = width;
        rescale();
        return genericThis;
    }

    public T setHeight(float height) {
        this.height = height;
        rescale();
        return genericThis;
    }

    public T setSize(float width, float height) {
        this.width = width;
        this.height = height;
        rescale();
        return genericThis;
    }

    public String getWorld() {
        return location.getWorld();
    }

    public Location getLocation() {
        if (location == null) location = new Location();
        return location;
    }

    public T setLocation(Location location) {
        if (location == null) return genericThis;
        this.location = location;
        entity.teleport(location.getX(), location.getY(), location.getZ());
        entity.setYaw(location.getYaw());
        entity.setPitch(location.getPitch());
        return genericThis;
    }

    public ItemStack getTexture() {
        return entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
    }

    public T setTexture(ItemStack texture) {
        this.texture = texture;
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
        return genericThis;
    }

    public void remove() {
        Enginex.getWorld().removeEntity(entity);
        alive = false;
    }

    public float getYaw(V3 loc) {
        val dx = location.getX() - loc.getX();
        val dz = location.getZ() - loc.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180D);
    }

}
