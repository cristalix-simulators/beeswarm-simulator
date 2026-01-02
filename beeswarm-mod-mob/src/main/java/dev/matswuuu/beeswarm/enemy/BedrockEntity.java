package dev.matswuuu.beeswarm.enemy;

import dev.matswuuu.beeswarm.ClientEntity;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.element.EntityInfoTag;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.math.AxisAlignedBB;
import gg.cristalix.enginex.element.Container;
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
public class BedrockEntity implements ClientEntity {

    @Getter
    Entity entity;
    EntityInfoTag infoTag;
    AxisAlignedBB boundingBox;

    public BedrockEntity(Entity entity) {
        this.entity = entity;
        this.infoTag = new EntityInfoTag(this);

        val nbt = entity.getCustomNbt();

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

        WorldContext.add(infoTag);
    }

    @Override
    public void remove() {
        WorldContext.remove(infoTag);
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
