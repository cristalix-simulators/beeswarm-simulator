package org.matswuuu.entity.mob.publicmob.firefly;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FireflyManager {
    Map<UUID, Firefly> fireflies = new HashMap<>();
    WorldsManager worldsManager;
    EntityManager entityManager;

    public FireflyManager(WorldsManager worldsManager, EntityManager entityManager) {
        this.worldsManager = worldsManager;
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:spawn_fireflies", this::spawnFireflies);
        ModTransfer.registerChannel("bss:move_firefly", this::moveFirefly);
        ModTransfer.registerChannel("bss:remove_fireflies", this::removeFireflies);
    }

    private void spawnFireflies(ModTransfer data) {
        val world = data.readString();
        val texture = data.readItem();

        while (data.isReadable()) {
            val uuid = data.readUUID();
            val x = data.readInt();
            val y = data.readInt() + 0.5;
            val z = data.readInt();

            val firefly = new Firefly(uuid, world, texture);
            firefly.onEntityDies(entityManager::removeEntity);
            firefly.getTargets().add(new V3(x, y, z));

            if (!world.equals(worldsManager.getWorldName()))
                firefly.remove();

            fireflies.put(uuid, firefly);
            entityManager.addEntity(firefly);
        }
    }

    private void moveFirefly(ModTransfer data) {
        val uuid = data.readUUID();
        val firefly = fireflies.get(uuid);

        while (data.isReadable()) {
            val x = data.readInt();
            val y = data.readInt() + 0.5;
            val z = data.readInt();

            firefly.getTargets().add(new V3(x, y, z));
        }
    }

    private void removeFireflies(ModTransfer data) {
        for (val e : fireflies.values()) {
            e.setDay(true);

            val targets = e.getTargets();
            targets.clear();
            targets.add(new V3(0, 150, 0));
        }

        fireflies.clear();
    }
}
