package dev.matswuuu.beeswarm.hive.bee.ability.impale;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ImpaleSpike extends AbstractArmorStandEntity<ImpaleSpike> {

    long timeCreated = System.currentTimeMillis();

    public ImpaleSpike(Location location, ItemStack texture) {
        this.location = location;
        this.texture = texture;
        this.width = 2;
        this.height = 5;
    }

    @Override
    public void create() {
        super.create();
        entity.scale(1, 5, 1);
    }

}
