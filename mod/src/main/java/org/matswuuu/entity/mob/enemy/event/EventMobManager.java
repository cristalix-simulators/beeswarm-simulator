package org.matswuuu.entity.mob.enemy.event;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, EventMob> eventMobs = new HashMap<>();
    WorldsManager worldsManager;
    EnemyMobManager enemyMobManager;

    public EventMobManager(WorldsManager worldsManager, EnemyMobManager enemyMobManager) {
        this.worldsManager = worldsManager;
        this.enemyMobManager = enemyMobManager;

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val e : eventMobs.entrySet()) {
                val mob = e.getValue();
                val damage = mob.getDoneDamage();
                if (damage == 0) continue;

                new ModTransfer()
                        .writeUUID(e.getKey())
                        .writeInt(damage)
                        .send("bss:event_damage");

                mob.setDoneDamage(0);
            }
        }, 0, 1, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:spawn_event_mob", this::spawnEventMob);
        ModTransfer.registerChannel("bss:remove_event_mob", this::removeEventMob);
        ModTransfer.registerChannel("bss:event_add_target", this::addTargetLocation);
        ModTransfer.registerChannel("bss:event_health", this::updateEventMobHealth);
    }

    private void spawnEventMob(ModTransfer data) {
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

    public void removeEventMob(ModTransfer data) {
        val uuid = data.readUUID();
        val mob = eventMobs.remove(uuid);

        enemyMobManager.removeEntity(mob);
    }

    private void addTargetLocation(ModTransfer data) {
        val uuid = data.readUUID();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();

        val mob = eventMobs.get(uuid);
        if (mob != null) mob.getTargets().add(new V3(x, y, z));
    }

    private void updateEventMobHealth(ModTransfer data) {
        val uuid = data.readUUID();
        val health = data.readInt();

        val mob = eventMobs.get(uuid);
        if (mob != null) mob.setHealth(health);
    }
}
