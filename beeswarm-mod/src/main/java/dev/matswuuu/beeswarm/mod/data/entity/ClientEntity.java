package dev.matswuuu.beeswarm.mod.data.entity;

import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.val;

import java.util.UUID;

public interface ClientEntity {

    Entity getEntity();

    default UUID getEntityId() {
        return getEntity().getUniqueID();
    }

    default AxisAlignedBB getBoundingBox() {
        return getEntity().getEntityBoundingBox();
    }

    void remove();

    default Location getLocation() {
        val entity = getEntity();
        return new Location(entity.getX(), entity.getY(), entity.getZ());
    }

}
