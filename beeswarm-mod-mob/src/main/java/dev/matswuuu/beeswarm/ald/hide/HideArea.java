package dev.matswuuu.beeswarm.ald.hide;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.Value;

@Value
public class HideArea {

    String worldName;
    AxisAlignedBB bb;

    public boolean isInArea(double x, double y, double z) {
        return bb.contains(x, y, z);
    }

}
