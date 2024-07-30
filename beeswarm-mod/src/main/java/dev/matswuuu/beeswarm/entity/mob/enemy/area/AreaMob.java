package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.xdark.clientapi.item.ItemStack;

import java.util.UUID;

public abstract class AreaMob<T extends AreaMob<T>> extends EnemyMob<T> implements Moving {

    public AreaMob(UUID uuid, int maxHealth, Location location,
                   double speed, float width, float height, ItemStack texture) {
        super(uuid, maxHealth, location, speed, width, height, texture);
    }

}
