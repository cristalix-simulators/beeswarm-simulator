package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

public class Ant extends EnemyMob<Ant> implements Moving {

    public Ant(UUID uuid, int maxHealth, Location location,
               double speed, float width, float height, ItemStack texture) {
        super(uuid, maxHealth, location, speed, width, height, texture);
    }

    @Override
    public void move() {
        val playerV3 = EntityUtil.getPlayerV3();
        val targetYaw = getYaw(playerV3);
        val loc = location.clone().subtract(playerV3).normalize().multiply(-speed).add(location);

        setLocation(loc.setYaw(targetYaw));
    }

}
