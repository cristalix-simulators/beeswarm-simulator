package org.matswuuu.entity.mob.enemy.event;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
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
    final List<V3> targets = new ArrayList<>();

    V3 lastLoc;

    public EventMob(UUID uuid, String world, double speed, ItemStack texture, float width, float height,
                    V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, world, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);

        onEntityMoves(e -> move());
        onCollisionChanges((e, state) -> {
//            if ((targets.size() > 3) || day) return;
//
//            new ModTransfer()
//                    .writeUUID(uuid)
//                    .writeBoolean(state)
//                    .send("bss:bb_intersects");
        });
        onWorldChanges((e, previousWorldName, currentWorldName) -> {
            if (currentWorldName.equals(world))
                createEntity();
            else {
                 new ModTransfer()
                         .writeUUID(uuid)
                         .send("bss:remove_attacker");
                remove();
            }
        });
    }

    public void move() {
        if (targets.isEmpty()) return;

        val originalTarget = targets.get(0);
        System.out.println(originalTarget);
        val target = originalTarget.clone().add(0, 3, 0);
        val loc = getEntityV3();

        val yaw = getYaw(target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(target) < 0.01) {
            targets.remove(0);

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeInt((int) originalTarget.getX())
                    .writeInt((int) originalTarget.getY())
                    .writeInt((int) originalTarget.getZ())
                    .send("bss:event_rem_target");
            return;
        }

        val vector = loc.clone().subtract(target).normalize().multiply(-speed).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);
        lastLoc = new V3(x, y, z);
    }
}
