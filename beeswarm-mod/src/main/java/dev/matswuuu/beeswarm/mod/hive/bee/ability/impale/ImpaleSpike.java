package dev.matswuuu.beeswarm.mod.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.entity.Ticking;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ImpaleSpike extends AbstractArmorStandEntity<ImpaleSpike> implements Ticking {

    @Builder.Default
    long timeCreated = System.currentTimeMillis();

    @Override
    public void create() {
        super.create();
        setScale(1, 3, 1);
    }

    @Override
    public void tick() {
        if (timeCreated < System.currentTimeMillis() - 2_000)
            new EntityDieEvent<>(this).call();
    }

}
