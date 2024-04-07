package org.matswuuu.entity.publicmob.firefly;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.structure.WorldsManager;
import ru.cristalix.enginex.Enginex;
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

    @NonFinal
    String world = "";

    public FireflyManager(WorldsManager worldsManager, EntityManager entityManager) {
        this.worldsManager = worldsManager;
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:spawn_fireflies", this::spawnFireflies);
        ModTransfer.registerChannel("bss:move_firefly", this::moveFirefly);
        ModTransfer.registerChannel("bss:remove_fireflies", this::removeFireflies);

        worldsManager.onWorldChangeByName(this::changeWorld);
    }

    private void changeWorld(String previousWorldName, String currentWorldName) {
        if (currentWorldName.equals(world)) {
            for (val e : fireflies.values())
                e.createEntity();
        } else {
            for (val e : fireflies.values())
                e.remove();
        }
    }

    private void spawnFireflies(ModTransfer data) {
        world = data.readString();
        val texture = data.readItem();

        while (data.isReadable()) {
            val uuid = data.readUUID();
            val x = data.readInt();
            val y = data.readInt() + 0.5;
            val z = data.readInt();

            val firefly = new Firefly(uuid, texture);
            firefly.onEntityMove(e -> move((Firefly) e));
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

    public void move(Firefly firefly) {
        if (!firefly.isAlive()) return;

        val entity = firefly.getEntity();
        val day = firefly.isDay();
        val targets = firefly.getTargets();
        val target = targets.get(0);
        val loc = EntityUtil.getEntityV3(entity);

        val uuid = firefly.getUuid();
        val intersects = firefly.playerIntersects();
        val intersected = firefly.isIntersected();

        if ((targets.size() < 3) && !day) {
            if (intersects && !intersected) {
                firefly.setIntersected(true);

                new ModTransfer()
                        .writeUUID(uuid)
                        .writeBoolean(true)
                        .send("bss:bb_intersects");
            } else if (!intersects && intersected) {
                firefly.setIntersected(false);

                new ModTransfer()
                        .writeUUID(uuid)
                        .writeBoolean(false)
                        .send("bss:bb_intersects");
            }
        }

        if (loc.squaredDistance(target) < 0.01) {
            if (targets.size() > 1)
                targets.remove(0);

            if (day)
                entityManager.removeEntity(firefly);

            entity.setYaw(entity.getPrevRotationYaw() + 5);
            return;
        }

        val yaw = EntityUtil.getYaw(loc, target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val vector = loc.clone().subtract(target).normalize().multiply(-firefly.getSpeed()).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);
        firefly.setLastLoc(new V3(x, y, z));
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
