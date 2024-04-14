package org.matswuuu.entity.mob.enemy.antchallenge;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class Lawnmower extends AbstractEntity {
    final long timeCreated = System.currentTimeMillis();
    final V3 targetDoor;
    final int x;
    final int y;
    final int z;

    boolean arrived;
    long lastAttack = 0;

    public Lawnmower(UUID uuid, double speed, ItemStack texture, float width, float height,
                     int x, int y, int z, V3 targetDoor) {
        super(uuid, null, speed, texture, width, height);
        this.x = x;
        this.y = y;
        this.z = z;
        this.targetDoor = targetDoor.add(0.5, -1, 0.5);

        onEntityMoves(e -> {
            if (timeCreated > System.currentTimeMillis() - 3_000) return;

            if (arrived) {
                removeEntity();

                new ModTransfer()
                        .writeUUID(uuid)
                        .send("bss:lawnmower_arrive");
            } else
                move();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x + 0.5, y, z + 0.5);
    }

    @Override
    public void removeEntity() {
        super.removeEntity();

        new ModTransfer()
                .writeUUID(uuid)
                .send("bss:remove_enemy_mob");
    }

    public void move() {
        val loc = getEntityV3();

        val yaw = getYaw(targetDoor);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(targetDoor) < 0.01) {
            arrived = true;
            return;
        }

        val bb = entity.getEntityBoundingBox();
        val pBb = Enginex.getPlayer().getEntityBoundingBox();
        if (pBb.intersects(bb)) {
            val current = System.currentTimeMillis();

            if (lastAttack < current - 2_000) {
                lastAttack = current;
                new ModTransfer()
                        .writeUUID(uuid)
                        .writeInt(0)
                        .send("bss:lawnmower_attack");
            }
        }

        val vector = loc.clone().subtract(targetDoor).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
