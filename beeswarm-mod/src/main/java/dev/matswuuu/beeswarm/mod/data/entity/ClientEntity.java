package dev.matswuuu.beeswarm.mod.data.entity;

import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.entity.Entity;
import lombok.val;

public interface ClientEntity {

    Entity getEntity();

    void remove();

    default Location getLocation() {
        val entity = getEntity();
        return new Location(entity.getX(), entity.getY(), entity.getZ());
    }

}
