package org.matswuuu.entity.mob.enemy.area;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class AreaMob extends EnemyMob {

    public AreaMob(UUID uuid, String world, double speed, ItemStack texture, float width, float height,
                   V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, world, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);
    }

}
