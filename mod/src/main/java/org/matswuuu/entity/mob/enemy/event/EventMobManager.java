package org.matswuuu.entity.mob.enemy.event;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements InitializableManager {
    
    Map<UUID, EventMob> eventMobs = new HashMap<>();
    WorldsManager worldsManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:spawn_event_mob", this::spawnEventMob);
        AdvancedModTransfer.registerChannel("bss:remove_event_mob", this::removeEventMob);
        AdvancedModTransfer.registerChannel("bss:event_add_target", this::addTargetLocation);
        AdvancedModTransfer.registerChannel("bss:event_health", this::updateEventMobHealth);  
    }

    private void spawnEventMob(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val maxHealth = data.readInt();
        val despawnRadius = data.readInt();
        val speed = data.readDouble();
        val width = data.readFloat();
        val height = data.readFloat();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();
        val gifted = data.readBoolean();

        val mob = new EventMob(uuid, world, speed, texture, width, height, new V3(x, y, z),
                despawnRadius, maxHealth, gifted);
        mob.onEntityMoves(e -> {
            if (worldsManager.getWorldName().equals(world)) mob.move();
        });
        mob.onVisibilityStateChanges((e, state) -> {
            if (state) mob.createEntity();
            else mob.removeEntity();
        });

        eventMobs.put(uuid, mob);
        enemyMobManager.addEntity(mob);
    }

    public void removeEventMob(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val mob = eventMobs.remove(uuid);
        if (mob == null) return;

        enemyMobManager.removeEntity(mob);
    }

    private void addTargetLocation(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();

        val mob = eventMobs.get(uuid);
        if (mob != null) mob.getTargets().add(new V3(x, y, z));
    }

    private void updateEventMobHealth(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val health = data.readInt();

        val mob = eventMobs.get(uuid);
        if (mob != null) mob.setHealth(health);
    }
    
}
