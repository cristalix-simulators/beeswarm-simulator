package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.render.bedrock.BedrockModel;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractEntity<T extends AbstractEntity<T, E>, E extends Entity> extends AbstractElement<T> {

    @SuppressWarnings("unchecked")
    final T genericThis = (T) this;
    final UUID uuid;

    E entity;
    BedrockModel model;

    double speed;
    float width;
    float height;
    ItemStack texture;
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

    protected abstract int getEntityId();

    public abstract ItemStack getTexture();

    public abstract T setTexture(ItemStack texture);

    @SuppressWarnings("unchecked")
    public void create() {
        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (E) ep.newEntity(getEntityId(), world);
        entity.setNoGravity(false);
        entity.setUniqueId(uuid);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        rescale();
        setLocation(location);
        setTexture(texture);

        WorldContext.add(this);
        world.spawnEntity(entity);
        alive = true;
    }

    @SneakyThrows
    public T setModel(String resourceLocation) {
        var bedrockModelManager = Enginex.getClientApi().bedrockModelManager();
        model = bedrockModelManager.parse(ResourceLocation.of(resourceLocation));
        return genericThis;
    }

    protected void rescale() {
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

    public T setScale(double x, double y, double z) {
        entity.scale(x, y, z);
        rescale();
        return genericThis;
    }

    public T setScale(double scale) {
        return setScale(scale, scale, scale);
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

//        val x = location.getX();
//        val y = location.getY();
//        val z = location.getZ();
//        val w = width / 2D;
//        boundingBox = AxisAlignedBB.of(x - w, y, z - w, x + w, y + height, z + w);

        return genericThis;
    }

    public void remove() {
        WorldContext.remove(this);
        Enginex.getWorld().removeEntity(entity);
        alive = false;
    }

    public float getTargetYaw(V3 loc) {
        val dx = location.getX() - loc.getX();
        val dz = location.getZ() - loc.getZ();
        return (float) (Math.atan2(dx, -dz) / Math.PI * 180D);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        if (model != null) model.render(uuid, (float) partialTicks);
    }

}
