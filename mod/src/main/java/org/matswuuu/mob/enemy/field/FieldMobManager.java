package org.matswuuu.mob.enemy.field;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.mob.enemy.EnemyMob;
import org.matswuuu.mob.enemy.EnemyMobManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobManager implements EntityManager {
    Map<UUID, FieldMobEntity> mobs = new HashMap<>();
    BeeManager beeManager;
    EnemyMobManager enemyMobManager;

    public FieldMobManager(WorldsManager worldsManager, BeeManager beeManager,
                           EnemyMobManager enemyMobManager) {
        this.beeManager = beeManager;
        this.enemyMobManager = enemyMobManager;

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val mob : mobs.values())
                attackPlayer(mob);
        });

        ModTransfer.registerChannel("bss:create_field_mob", this::createEntity);
        ModTransfer.registerChannel("bss:remove_field_mob", data ->
                removeMob(mobs.get(data.readUUID())));

        worldsManager.onWorldChange(this::changeWorld);
        enemyMobManager.onBeeDealDamage(mob -> {
            if (mob.getHealth() <= 0) removeMob(mob);
        });
    }

    private void changeWorld(World previousWorld, World currentWorld) {
        for (val mob : mobs.values())
            removeMob(mob);
    }

    private void removeMob(EnemyMob mob) {
        enemyMobManager.removeMob(mob);
        mobs.entrySet().removeIf(e -> e.getValue().equals(mob));
    }

    @Override
    public void createEntity(ModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val maxHealth = data.readInt();
        val despawnRadius = data.readInt();
        val speed = data.readDouble();
        val width = data.readFloat();
        val height = data.readFloat();

        val mob = new FieldMobEntity(uuid, speed, texture, width, height, new V3(x, y, z), despawnRadius, maxHealth);
        mobs.put(uuid, mob);
        enemyMobManager.addMob(mob);

        val targetMobs = beeManager.getTargetMobs();
        targetMobs.add(mob);
    }

    private void attackPlayer(FieldMobEntity mob) {
        val player = Enginex.getPlayer();
        val entity = (EntityArmorStand) mob.getEntity();
        val loc = EntityUtil.getEntityV3(entity);
        val targetV3 = EntityUtil.getEntityV3(player);

        val yaw = EntityUtil.getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(mob.getSpawnLoc()) > Math.pow(mob.getDespawnRadius(), 2) ||
                (targetV3.squaredDistance(loc) > 100)) {
            removeMob(mob);

            new ModTransfer()
                    .writeUUID(mob.getUuid())
                    .send("bss:remove_mob");
            return;
        }

        if (loc.squaredDistance(targetV3) < 0.5) {
            val current = System.currentTimeMillis();

            if (mob.getLastAttack() < current - 1_000) {
                mob.setLastAttack(current);
                new ModTransfer()
                        .writeUUID(mob.getUuid())
                        .send("bss:mobattack_player");
            }
            return;
        }

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-mob.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
