package org.matswuuu.entity.mob.enemy.event;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.Mod;
import org.matswuuu.entity.EntityManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.sql.Time;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, EventMob> eventMobs = new HashMap<>();
    EntityManager entityManager;

    public EventMobManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val e : eventMobs.entrySet()) {
                val uuid = e.getKey();
                val mob = e.getValue();

                new ModTransfer()
                        .writeUUID(uuid)
                        .writeInt(mob.getDoneDamage())
                        .send("bss:event_damage");
            }
        }, 0, 1, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:spawn_event_mob", this::spawnEventMob);
        ModTransfer.registerChannel("bss:event_add_target", this::addTargetLocation);
        ModTransfer.registerChannel("bss:event_health", this::updateEventMobHealth);
    }

    public void removeMob(ModTransfer data) {
        val uuid = data.readUUID();
        val mob = eventMobs.get(uuid);

        eventMobs.remove(uuid);
        entityManager.removeEntity(mob);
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

        val mob = new EventMob(uuid, world, speed, texture, width, height, new V3(x, y, z),
                despawnRadius, maxHealth);

        eventMobs.put(uuid, mob);
        entityManager.addEntity(mob);
    }

    private void addTargetLocation(ModTransfer data) {
        val uuid = data.readUUID();
        val x = data.readInt();
        val y = data.readInt();
        val z = data.readInt();

        val mob = eventMobs.get(uuid);
        mob.getTargets().add(new V3(x, y, z));
    }

    private void updateEventMobHealth(ModTransfer data) {
        val uuid = data.readUUID();
        val health = data.readInt();

        eventMobs.get(uuid).setHealth(health);
    }
}
