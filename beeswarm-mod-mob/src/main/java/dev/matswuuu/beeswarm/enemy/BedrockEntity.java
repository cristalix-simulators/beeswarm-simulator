package dev.matswuuu.beeswarm.enemy;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.element.EntityInfoTag;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BedrockEntity extends WorldBedrockModel implements ClientEntity {

    // Entity#setInvisible не работает
    private static final Entity HIDDEN_ENTITY;

    static {
        HIDDEN_ENTITY = Enginex.getClientApi().entityProvider()
                .newEntity(EntityProvider.ARMOR_STAND, Enginex.getWorld());
        HIDDEN_ENTITY.setInvisible(true);
    }

    @Getter
    Entity entity;
    EntityInfoTag infoTag;
    AxisAlignedBB boundingBox;

    public BedrockEntity(Entity entity) {
        super(entity.getCustomNbt().getString("bss-model"));
        this.entity = entity;
        this.infoTag = new EntityInfoTag(this);
        this.animation = "idle";

        entity.setRenderingEntity(HIDDEN_ENTITY);

        val nbt = entity.getCustomNbt();

        if (nbt.hasKey(NBTKey.SCALE)) {
            val scale = nbt.getDouble(NBTKey.SCALE);
            setScale(scale);
        }

        if (nbt.hasKey(NBTKey.BOUNDING_BOX_X_MIN)) {
            val minX = nbt.getDouble(NBTKey.BOUNDING_BOX_X_MIN);
            val minY = nbt.getDouble(NBTKey.BOUNDING_BOX_Y_MIN);
            val minZ = nbt.getDouble(NBTKey.BOUNDING_BOX_Z_MIN);
            val maxX = nbt.getDouble(NBTKey.BOUNDING_BOX_X_MAX);
            val maxY = nbt.getDouble(NBTKey.BOUNDING_BOX_Y_MAX);
            val maxZ = nbt.getDouble(NBTKey.BOUNDING_BOX_Z_MAX);
            boundingBox = AxisAlignedBB.of(minX, minY, minZ, maxX, maxY, maxZ);
        } else {
            boundingBox = null;
        }

        setWorldRenderDistance(-1);
        setFrustumCulling(false);
        setOrigin(new V3(0.5, 0, 0.5));

        WorldContext.add(this, infoTag);
    }

    private double interpolate(double current, double last) {
        return (current - last) * Enginex.getRenderPartialTicks() + last;
    }

    protected void registerEvents() {
        super.registerEvents();

        registerEvent(PreRenderEvent.class, event -> {
            val x = interpolate(entity.getX(), entity.getLastX());
            val y = interpolate(entity.getY(), entity.getLastY());
            val z = interpolate(entity.getZ(), entity.getLastZ());
            setPos(x, y, z);
            setRotation(0, entity.getRotationYaw(), 0);
        });
        registerEvent(PreTickEvent.class, event -> {
            val nbt = entity.getCustomNbt();
            if (!nbt.hasKey(NBTKey.ANIMATION)) return;

            val animation = nbt.getString(NBTKey.ANIMATION);
            if (!animation.equals(this.animation)) {
                setAnimation(animation);
            }
        });
    }

    @Override
    public void remove() {
        WorldContext.remove(this, infoTag);
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        var entityBB = entity.getEntityBoundingBox();
        if (boundingBox == null) {
            return entityBB;
        } else {
            val entityX = entity.getX();
            val entityY = entity.getY();
            val entityZ = entity.getZ();
            val minX = boundingBox.getMinX() + entityX;
            val minY = boundingBox.getMinY() + entityY;
            val minZ = boundingBox.getMinZ() + entityZ;
            val maxX = boundingBox.getMaxX() + entityX;
            val maxY = boundingBox.getMaxY() + entityY;
            val maxZ = boundingBox.getMaxZ() + entityZ;
            return AxisAlignedBB.of(minX, minY, minZ, maxX, maxY, maxZ);
        }
    }

}
