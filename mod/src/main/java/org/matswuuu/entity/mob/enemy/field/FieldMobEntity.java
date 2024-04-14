package org.matswuuu.entity.mob.enemy.field;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.Random;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobEntity extends EnemyMob {
    V3 pos = new V3(getRandom(), 0, getRandom());

    public FieldMobEntity(UUID uuid, double speed, ItemStack texture, float width, float height, V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, null, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);

        onEntityMoves(e -> attackPlayer());
        onVisibilityStateChanges((e, state) -> {
            if (!state) despawn();
        });
        onWorldChanges((e, previousWorldName, currentWorldName) -> despawn());
    }

    private void despawn() {
        entityDies();

        new ModTransfer()
                .writeUUID(uuid)
                .writeInt(health)
                .send("bss:mob_despawn");
    }

    private void attackPlayer() {
        val player = Enginex.getPlayer();
        val loc = getEntityV3();
        val playerV3 = EntityUtil.getEntityV3(player);
        val targetV3 = playerV3.clone().add(pos);

        val yaw = getYaw(playerV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(spawnLoc) > despawnRadius) {
            visibilityStateChanges(false);
            return;
        }

        if (loc.squaredDistance(targetV3) < 0.5) {
            attack();
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    private double getRandom() {
        val bound = 2;
        val random = new Random();
        return random.nextInt(bound * 2) - (bound + random.nextDouble());
    }
}
