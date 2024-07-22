package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.xdark.clientapi.item.ItemStack;
import dev.matswuuu.sprukkit.entity.mob.enemy.EnemyMob;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class AreaMob extends EnemyMob {

    public AreaMob(UUID uuid, String world, double speed, ItemStack texture, float width, float height,
                   V3 spawnLoc, int maxHealth) {
        super(uuid, world, speed, texture, width, height, spawnLoc, maxHealth);
    }

}
