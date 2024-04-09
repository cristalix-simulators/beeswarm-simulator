package org.matswuuu.entity.mob.enemy.field;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobManager {
    EntityManager entityManager;
    BeeManager beeManager;
    EnemyMobManager enemyMobManager;

    public FieldMobManager(EntityManager entityManager, BeeManager beeManager,
                           EnemyMobManager enemyMobManager) {
        this.entityManager = entityManager;
        this.beeManager = beeManager;
        this.enemyMobManager = enemyMobManager;

        ModTransfer.registerChannel("bss:create_field_mob", this::createEntity);
        ModTransfer.registerChannel("bss:remove_field_mob", data ->
                entityManager.getEntity(data.readUUID()).die());
    }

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
        mob.onEntityDies(e -> enemyMobManager.removeMob(mob));

        entityManager.addEntity(mob);
        beeManager.getTargetMobs().add(mob);
    }
}
