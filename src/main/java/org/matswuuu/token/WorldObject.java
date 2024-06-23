package org.matswuuu.token;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.AxisAlignedBB;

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
