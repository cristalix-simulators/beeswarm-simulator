package dev.matswuuu.beeswarm.entity.mob.publicmob.firefly;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FireflyManager implements InitializableManager {
    
    Map<UUID, Firefly> fireflies = new HashMap<>();
    EntityManager entityManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:spawn_fireflies", this::spawnFireflies);
        AdvancedModTransfer.registerChannel("bss:move_firefly", this::moveFirefly);
        AdvancedModTransfer.registerChannel("bss:remove_fireflies", this::removeFireflies);
    }

    private void spawnFireflies(AdvancedModTransfer data) {
        val world = data.readString();
        val texture = data.readItem();

        while (data.isReadable()) {
            val uuid = data.readUUID();
            val x = data.readInt();
            val y = data.readInt() + 0.5;
            val z = data.readInt();

            val firefly = new Firefly(uuid, world, texture);
            firefly.onEntityDie(entityManager::removeEntity);
            firefly.getTargets().add(new V3(x, y, z));

            fireflies.put(uuid, firefly);
            entityManager.addEntity(firefly);

        }
    }

    private void moveFirefly(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val firefly = fireflies.get(uuid);

        while (data.isReadable()) {
            val x = data.readInt();
            val y = data.readInt() + 0.5;
            val z = data.readInt();

            firefly.getTargets().add(new V3(x, y, z));
        }
    }

    private void removeFireflies(AdvancedModTransfer data) {
        for (val e : fireflies.values()) {
            e.setDay(true);

            val targets = e.getTargets();
            targets.clear();
            targets.add(new V3(0, 150, 0));
        }

        fireflies.clear();
    }
}
