package dev.matswuuu.beeswarm.mod.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

@UtilityClass
public class V3Util {

    public V3 getMax(V3... values) {
        if (values.length == 0) return null;

        V3 max = values[0];
        for (V3 value : values) {
            double o1 = max.getX() + max.getY() + max.getZ();
            double o2 = value.getX() + value.getY() + value.getZ();
            if (o2 > o1) max = value;
        }

        return max;
    }

}
