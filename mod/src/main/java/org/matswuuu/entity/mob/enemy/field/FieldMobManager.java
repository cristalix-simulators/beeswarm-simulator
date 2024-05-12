package org.matswuuu.entity.mob.enemy.field;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldMobManager implements InitializableManager {
    
    EntityManager entityManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:create_field_mob", this::spawnEntity);
        AdvancedModTransfer.registerChannel("bss:remove_field_mob", data ->
                entityManager.getEntity(data.readUUID()).entityDies());
    }

    public void spawnEntity(AdvancedModTransfer data) {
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
        mob.onEntityDies(e -> enemyMobManager.removeEntity(mob));

        enemyMobManager.addEntity(mob);
    }
    
}
