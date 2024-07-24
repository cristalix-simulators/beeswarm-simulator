package dev.matswuuu.beeswarm.token;

import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class WorldObject {

    AxisAlignedBB aabb;

    public WorldObject() {

    }

    public WorldObject(AxisAlignedBB aabb) {
        this.aabb = aabb;
    }

}
