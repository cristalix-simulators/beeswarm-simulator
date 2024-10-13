package dev.matswuuu.beeswarm.mod.particle.field;

import gg.cristalix.particle.system.ParticleSystem;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldParticle {

    ParticleSystem particleSystem;

    @NonFinal
    int amount = 1;

    public void increaseAmount() {
        amount++;
    }

    public void decreaseAmount() {
        amount--;
    }

}
