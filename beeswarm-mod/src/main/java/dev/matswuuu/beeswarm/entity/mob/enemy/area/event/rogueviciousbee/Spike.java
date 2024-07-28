package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;

public class Spike extends AbstractArmorStandEntity<Spike> {

    public Spike(Location location) {
        this.width = 2;
        this.height = 3;
        this.location = location;
        setTexture(ItemBuilder.builder(Item.of(337))
                .tagCompound("beeswarm", "spike")
                .get());
    }

}
