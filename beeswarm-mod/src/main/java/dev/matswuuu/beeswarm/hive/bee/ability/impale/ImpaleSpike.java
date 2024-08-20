package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ImpaleSpike extends AbstractArmorStandEntity<ImpaleSpike> {

    @Builder.Default
    long timeCreated = System.currentTimeMillis();

    @Override
    public void create() {
        super.create();
        setScale(1, 5, 1);
    }

}
