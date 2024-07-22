package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Lawnmower extends AbstractEntity {

    long timeCreated = System.currentTimeMillis();
    V3 targetDoor;
    int x;
    int y;
    int z;

    @NonFinal
    boolean arrived;
    @NonFinal
    long lastAttack;

    public Lawnmower(double speed, ItemStack texture, float width, float height,
                     int x, int y, int z, V3 targetDoor) {
        super(UUID.randomUUID(), null, speed, texture, width, height);
        this.x = x;
        this.y = y;
        this.z = z;
        this.targetDoor = targetDoor.add(0.5, -1, 0.5);

        onEntityMove(e -> {
            if (timeCreated > System.currentTimeMillis() - 3_000) return;

            if (arrived) {
                entityDie();

                new ModTransfer()
                        .writeUUID(uuid)
                        .send("bss:lawnmower_arrive");
            } else move();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x + 0.5, y, z + 0.5);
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
                        .send("bss:mobattack_player");
            }
        }

        val vector = loc.clone().subtract(targetDoor).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

}
