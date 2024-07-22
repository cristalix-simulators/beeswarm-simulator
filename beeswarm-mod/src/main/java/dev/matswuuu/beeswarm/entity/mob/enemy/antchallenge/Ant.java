package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityUtil;
import dev.matswuuu.sprukkit.entity.mob.enemy.EnemyMob;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public class Ant extends EnemyMob {

    public Ant(UUID uuid, double speed, ItemStack texture, float width, float height, V3 spawnLoc, int maxHealth) {
        super(uuid, null, speed, texture, width, height, spawnLoc, maxHealth);

        onEntityMove(e -> attack());
    }

    @Override
    public void attack() {
        val loc = getEntityV3();
        val targetV3 = EntityUtil.getEntityV3(Enginex.getPlayer());

        val yaw = getYaw(targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val antBb = entity.getEntityBoundingBox();
        val pBb = Enginex.getPlayer().getEntityBoundingBox();
        if (pBb.intersects(antBb)) {
            new AdvancedModTransfer().send("bss:spike_damage");
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-speed).add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

}
