package org.matswuuu.entity.mob.enemy.antchallenge;

import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class Ant extends EnemyMob {
    public Ant(UUID uuid, double speed, ItemStack texture, float width, float height, V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, null, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);

        onEntityMoves(e -> attack());
    }

    public void attack() {
        val loc = getEntityV3();
        val targetV3 = EntityUtil.getEntityV3(Enginex.getPlayer());

        val yaw = getYaw(targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val antBb = entity.getEntityBoundingBox();
        val pBb = Enginex.getPlayer().getEntityBoundingBox();
        if (pBb.intersects(antBb)) {
            val current = System.currentTimeMillis();

            if (lastAttack < current - 1_000) {
                lastAttack = current;
                new ModTransfer()
                        .writeUUID(uuid)
                        .send("bss:mobattack_player");
            }
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
