package dev.matswuuu.beeswarm.entity.mob.enemy.area.field;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldMobManager implements InitializableManager {

    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:create_field_mob", this::spawnEntity);
    }

    public void spawnEntity(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val maxHealth = data.readInt();
        val speed = data.readDouble();
        val width = data.readFloat();
        val height = data.readFloat();
        val scale = data.readDouble();
        val mob = new FieldMobEntity(uuid, speed, texture, width, height, new V3(x, y, z), maxHealth, scale);

        enemyMobManager.addEntity(mob);
    }
    
}
