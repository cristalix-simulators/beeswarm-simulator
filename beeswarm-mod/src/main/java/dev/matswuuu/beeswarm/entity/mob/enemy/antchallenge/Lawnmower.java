package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.beeswarm.entity.Moving;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Lawnmower extends AbstractArmorStandEntity<Lawnmower> implements Moving {

    long timeCreated = System.currentTimeMillis();
    V3 targetDoor;

    @NonFinal
    boolean arrived;

    public Lawnmower(Location location, double speed, float width,
                     float height, ItemStack texture, V3 targetDoor) {
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.texture = texture;
        this.targetDoor = targetDoor.add(0.5, -1, 0.5);
        setLocation(location.add(0.5, 0, 0.5));
    }

    @Override
    public void move() {
        if (timeCreated > System.currentTimeMillis() - 3_000) return;

        if (arrived) {
            ModTransferManager.get().send("bss:lawnmower_arrive", uuid);
            return;
        }

        if (location.squaredDistance(targetDoor) < 0.01) {
            arrived = true;
            return;
        }

        val yaw = getYaw(targetDoor);
        val loc = location.clone().subtract(targetDoor).normalize().multiply(-speed).add(location);
        setLocation(loc.setYaw(yaw));
    }

}
