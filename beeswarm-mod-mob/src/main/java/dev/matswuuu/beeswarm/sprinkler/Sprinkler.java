package dev.matswuuu.beeswarm.sprinkler;

import dev.matswuuu.beeswarm.Restorable;
import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.util.TimeUtil;
import gg.cristalix.particle.system.values.IDoubleValue;
import gg.cristalix.particle.system.values.IIntValue;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractArmorStandEntity<Sprinkler> implements Restorable {

    int hashId;

    IDoubleValue velocity;
    IIntValue lifeTicks;
    long rate;

    @NonFinal
    long next;

    @Override
    public void create() {
        super.create();
        entity.setSmall(false);
        rescale();
    }

    public void updateTime() {
        next = TimeUtil.millis() + rate;
    }

    @Override
    public void restore(String worldName) {
        if (worldName.equals(location.getWorld())) {
            create();
        }
    }

}
