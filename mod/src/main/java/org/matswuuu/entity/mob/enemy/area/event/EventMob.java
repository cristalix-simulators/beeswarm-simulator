package org.matswuuu.entity.mob.enemy.area.event;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EventMob extends EnemyMob {

    final boolean gifted;

    V3 target;

    public EventMob(UUID uuid, double speed, ItemStack texture, float width, float height,
                    V3 spawnLoc, int despawnRadius, int maxHealth, boolean gifted) {
        super(uuid, null, speed, texture, width, height, spawnLoc.add(0, 3, 0), despawnRadius, maxHealth);
        this.gifted = gifted;

        onCollisionStateChange((e, state) -> {
            if (state) attack();
        });
        onEntityMove(e -> move());
    }

    public void setTarget(V3 target) {
        this.target = target.add(0, 3, 0);
    }

    public void move() {
        val loc = getEntityV3();
        if (loc.squaredDistance(target) < 0.01) {
            val yaw = entity.getPrevRotationYaw() + 20;
            entity.setYaw(yaw);
            entity.setRotationYawHead(yaw);

            return;
        }

        val yaw = getYaw(target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val vector = loc.clone().subtract(target).normalize().multiply(-speed).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);
    }

}
