package dev.matswuuu.beeswarm.shop.singleshop;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class PreLoadedSingleShop {

    String name;
    AxisAlignedBB aabb;

}
