package dev.matswuuu.beeswarm.particle.field;

import dev.matswuuu.sprukkit.mod.util.Location;
import gg.cristalix.particle.system.zone.IParticleZone;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class FieldParticleData {

    Location location;
    IParticleZone particleZone;

    @NonFinal
    int boostsAmount = 1;

}
