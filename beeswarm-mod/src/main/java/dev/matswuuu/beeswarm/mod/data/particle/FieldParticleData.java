package dev.matswuuu.beeswarm.mod.data.particle;

import gg.cristalix.particle.system.ParticleSystem;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldParticleData {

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
