package org.matswuuu.entity.mob.enemy.field;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.item.ItemStack;
import lombok.Getter;
import lombok.Setter;
import lombok.val;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class FieldMobEntity extends EnemyMob {
    public FieldMobEntity(UUID uuid, double speed, ItemStack texture, float width, float height, V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, null, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);

        onEntityMoves(e -> attackPlayer());
        onWorldChanges((e, previousWorldName, currentWorldName) -> die());
    }

    private void attackPlayer() {
        val player = Enginex.getPlayer();
        val loc = getEntityV3();
        val targetV3 = EntityUtil.getEntityV3(player);

        val yaw = getYaw(targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(spawnLoc) > Math.pow(despawnRadius, 2) ||
                (targetV3.squaredDistance(loc) > 256)) {
            die();
            return;
        }

        if (loc.squaredDistance(targetV3) < 0.5) {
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
