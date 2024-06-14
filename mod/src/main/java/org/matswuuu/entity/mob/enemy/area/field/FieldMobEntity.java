package org.matswuuu.entity.mob.enemy.area.field;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.mob.enemy.area.AreaMob;
import ru.cristalix.enginex.util.V3;

import java.util.Random;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FieldMobEntity extends AreaMob {

    final double scale;
    V3 randomLocation = new V3(getRandomValue(), 0, getRandomValue());

    public FieldMobEntity(UUID uuid, double speed, ItemStack texture, float width, float height,
                          V3 spawnLoc, int maxHealth, double scale) {
        super(uuid, null, speed, texture, width, height, spawnLoc, maxHealth);
        this.scale = scale;

        onEntityMove(e -> move());
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.scale(scale, scale, scale);
    }

    public void move() {
        val loc = getEntityV3();

        val targetYaw = getYaw(V3.playerPos);
        entity.setYaw(targetYaw);
        entity.setRotationYawHead(targetYaw);

        val targetV3 = V3.playerPos.add(randomLocation);
        if (loc.squaredDistance(targetV3) < 0.5) {
            randomLocation = new V3(getRandomValue(), 0, getRandomValue());

            attack();
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    private double getRandomValue() {
        val random = new Random();
        val number = random.nextDouble();

        return random.nextBoolean() ? number : -number;
    }

}
