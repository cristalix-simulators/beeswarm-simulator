package dev.matswuuu.beeswarm.mod.particle.field;

import gg.cristalix.particle.system.RandomUtils;
import gg.cristalix.particle.system.zone.IParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.MutableV3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class WorldCircleParticleZone implements IParticleZone {

    double radius;

    public void generatePos(MutableV3 v3) {
        val angle = RandomUtils.getRandomDouble(0, 360);
        val radians = Math.toRadians(angle);
        val x = Math.sin(radians);
        val z = Math.cos(radians);
        val randomRadius = RandomUtils.getRandomDouble(0, this.radius);
        v3.set(x * randomRadius, 0, z * randomRadius);
    }

}
