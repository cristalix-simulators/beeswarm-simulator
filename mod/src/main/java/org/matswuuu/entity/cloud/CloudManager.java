package org.matswuuu.entity.cloud;

import dev.xdark.clientapi.util.ParticleType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.Random;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CloudManager {
    EntityManager entityManager;

    public CloudManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:create_cloud", this::createCloud);
    }

    private void createCloud(ModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();
        val duration = data.readInt();
        val y = data.readInt();

        val locs = new ArrayList<V3>();
        while (data.isReadable()) {
            val x = data.readInt();
            val z = data.readInt();

            locs.add(new V3(x, y, z));
        }

        val cloud = new Cloud(uuid, texture, duration, locs)
                .onEntityMove(e -> move((Cloud) e));

        val spawnLoc = locs.get(0);
        cloud.getEntity().teleport(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ());
        entityManager.addEntity(cloud);
    }

    public void move(Cloud cloud) {
        if (cloud.getCreated() < System.currentTimeMillis() - cloud.getDuration()) {
            entityManager.removeEntity(cloud);
            return;
        }

        val random = new Random();
        if (cloud.getTarget() == null) {
            val locs = cloud.getLocs();
            cloud.setTarget(locs.get(random.nextInt(locs.size())));
        }

        val entity = cloud.getEntity();
        val target = cloud.getTarget();
        val loc = EntityUtil.getEntityV3(entity);

        val yaw = EntityUtil.getYaw(loc, target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(target) < 0.01) {
            cloud.setTarget(null);
            return;
        }

        val bb = entity.getEntityBoundingBox();
        val uuid = cloud.getUuid();
        val pBb = Enginex.getPlayer().getEntityBoundingBox();
        val intersects = pBb.intersects(bb);
        val intersected = cloud.isIntersected();

        if (intersects && !intersected) {
            cloud.setIntersected(true);

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeBoolean(true)
                    .send("bss:bb_intersects");
        } else if (!intersects && intersected) {
            cloud.setIntersected(false);

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeBoolean(false)
                    .send("bss:bb_intersects");
        }

        val vector = loc.clone().subtract(target).normalize().multiply(-cloud.getSpeed()).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);

        val particleX = x + random.nextDouble();
        val particleY = y + random.nextDouble() + 5;
        val particleZ = z + random.nextDouble();

        Enginex.getMinecraft().getParticleManager().spawnEffectParticle(
                ParticleType.CLOUD, particleX, particleY, particleZ, 0, 0, 0);
    }
}
