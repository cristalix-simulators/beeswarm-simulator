package org.matswuuu.structure;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Structure {
    AxisAlignedBB aabb;
    String channel;
}
