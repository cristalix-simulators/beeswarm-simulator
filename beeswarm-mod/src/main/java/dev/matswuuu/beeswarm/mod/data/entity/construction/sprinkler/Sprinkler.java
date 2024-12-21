package dev.matswuuu.beeswarm.mod.data.entity.construction.sprinkler;

import dev.matswuuu.beeswarm.mod.data.particle.SprinklerParticleData;
import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractArmorStandEntity<Sprinkler> {

    SprinklerParticleData particleData;

    @Override
    public void create() {
        super.create();
        entity.setSmall(false);
        rescale();
    }

}
