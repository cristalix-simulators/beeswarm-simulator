package org.matswuuu.entity.mob.enemy.event;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.Mod;
import org.matswuuu.entity.EntityManager;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager {
    Map<UUID, EventMob> eventMobs = new HashMap<>();
    EntityManager entityManager;

    public EventMobManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:spawn_event_mob", this::spawnEventMob);
        ModTransfer.registerChannel("bss:event_add_target", this::addTargetLocation);
    }

    public void addMob(EventMob mob) {
        eventMobs.put(mob.getUuid(), mob);
    }

    public void removeMob(EventMob mob) {
        eventMobs.remove(mob.getUuid());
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
}
