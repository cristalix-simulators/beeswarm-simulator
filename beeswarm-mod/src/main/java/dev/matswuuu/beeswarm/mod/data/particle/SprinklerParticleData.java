package dev.matswuuu.beeswarm.mod.data.particle;

import dev.matswuuu.beeswarm.util.TimeUtil;
import gg.cristalix.particle.system.values.number.NumberValue;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class SprinklerParticleData {

    String world;
    V3 pos;
    NumberValue velocity;
    NumberValue lifeTicks;
    long rate;

    @NonFinal
    long next;

    public void updateTime() {
        next = TimeUtil.millis() + rate;
    }

}
