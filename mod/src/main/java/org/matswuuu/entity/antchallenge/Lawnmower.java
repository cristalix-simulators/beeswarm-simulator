package org.matswuuu.entity.antchallenge;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.EntityUtil;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class Lawnmower extends AbstractEntity {
    final long timeCreated = System.currentTimeMillis();
    final V3 targetDoor;

    boolean arrived;
    long lastAttack = 0;

    public Lawnmower(UUID uuid, double speed, ItemStack texture, float width, float height,
                     int x, int y, int z, V3 targetDoor) {
        super(uuid, speed, texture, width, height);
        this.targetDoor = targetDoor.add(0.5, -1, 0.5);

        entity.teleport(x + 0.5, y, z + 0.5);
    }

    @Override
    public void remove() {
        super.remove();

        new ModTransfer()
                .writeUUID(uuid)
                .send("bss:remove_enemy_mob");
    }

    public void move() {
        val loc = EntityUtil.getEntityV3(entity);

        val yaw = EntityUtil.getYaw(loc, targetDoor);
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
                        .send("bss:mobattack_player");
            }
        }

        val vector = loc.clone().subtract(targetDoor).normalize().multiply(-speed);
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
