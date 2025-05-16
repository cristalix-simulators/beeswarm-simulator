package dev.matswuuu.beeswarm.mod.entity;

import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import gg.cristalix.enginex.Enginex;

import java.util.*;

@SuperBuilder(toBuilder = true)
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
@AllArgsConstructor
public abstract class AbstractEntity<T extends AbstractEntity<T, E>, E extends Entity> implements ClientEntity {

    public static final ItemStack NULL = ItemStack.of(Item.of(0), 1, 0);

    @SuppressWarnings("unchecked")
    final T genericThis = (T) this;
    @Builder.Default
    final UUID uuid = UUID.randomUUID();

    E entity;

    @Builder.Default
    float width = 1;
    @Builder.Default
    float height = 1;
    @Builder.Default
    ItemStack texture = NULL;
    @Builder.Default
    Location location = new Location();

    @Setter(AccessLevel.NONE)
    boolean alive;

    protected abstract int getEntityTypeId();

    public abstract ItemStack getTexture();

    public abstract T setTexture(ItemStack texture);

    @SuppressWarnings("unchecked")
    public void create() {
        val world = Enginex.getWorld();
        if (entity != null) world.removeEntity(entity);

        val entityProvider = Enginex.getClientApi().entityProvider();
        entity = (E) entityProvider.newEntity(getEntityTypeId(), world);
        entity.setNoGravity(false);
        entity.setUniqueId(uuid);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        rescale();
        setTexture(texture);
        setLocation(location);

        world.spawnEntity(entity);
        alive = true;
    }

    protected void rescale() {
        entity.setSize(width, height);
    }

    public T setSize(float width, float height) {
        this.width = width;
        this.height = height;
        rescale();
        return genericThis;
    }

    public T setScale(double x, double y, double z) {
        entity.scale(x, y, z);
        rescale();
        return genericThis;
    }

    public T setScale(double scale) {
        return setScale(scale, scale, scale);
    }

    @Override
    public Location getLocation() {
        return location == null ? new Location(EntityUtil.getEntityV3(entity)) : location;
    }

    public T setLocation(Location location) {
        if (location == null) return genericThis;
        this.location = location;

        entity.teleport(location.getX(), location.getY(), location.getZ());
        entity.setAngle(location.getYaw(), location.getPitch());

        return genericThis;
    }

    public NBTTagCompound getNbt() {
        return entity == null ? NBTTagCompound.of() : entity.getCustomNbt();
    }

    @Override
    public void remove() {
        entity.teleport(0, 0, 0);
        Enginex.getWorld().removeEntity(entity);
        alive = false;
    }

}
