package org.matswuuu.particle.field;

import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.zone.CubeParticleZone;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Field {
    ParticleSystem particleSystem;
    CubeParticleZone zone;
    V3 mid;
    int amount;
}
