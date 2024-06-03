package org.matswuuu.entity.mob.enemy.area.field;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.mob.enemy.area.AreaMob;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobEntity extends AreaMob {

    public FieldMobEntity(UUID uuid, double speed, ItemStack texture, float width, float height,
                          V3 spawnLoc, int maxHealth) {
        super(uuid, null, speed, texture, width, height, spawnLoc, maxHealth);

        onEntityMove(e -> move());
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.scale(1.2, 1.2, 1.2);
    }

    public void move() {
        val loc = getEntityV3();
        val targetV3 = V3.playerPos;

        val targetYaw = getYaw(targetV3);
        entity.setYaw(targetYaw);
        entity.setRotationYawHead(targetYaw);

        if (loc.squaredDistance(targetV3) < 0.5) {
            attack();
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

}
