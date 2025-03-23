package dev.matswuuu.beeswarm.mod.data.entity;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.element.entity.enemy.InfoTag;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TexturedEntity implements ClientEntity {

    Entity entity;
    InfoTag infoTag;
    AxisAlignedBB boundingBox;

    public TexturedEntity(Entity entity) {
        this.entity = entity;

        val nbt = entity.getCustomNbt();

        val texture = ResourceLocation.of(nbt.getString(NBTKey.TEXTURE));
        entity.setRenderTexture(texture);

        if (nbt.hasKey(NBTKey.SCALE)) {
            val scale = nbt.getDouble(NBTKey.SCALE);
            entity.scale(scale, scale, scale);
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

        this.infoTag = new InfoTag(this);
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
