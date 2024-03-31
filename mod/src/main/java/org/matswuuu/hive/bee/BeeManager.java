package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import dev.xdark.clientapi.world.World;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.mob.enemy.EnemyMob;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeManager implements EntityManager {
    List<Integer> POLLEN_ID = Arrays.asList(2, 35);
    List<V3> possiblePositions = new ArrayList<>();
    Map<BeeEntity, V3> bees = new HashMap<>();
    List<EnemyMob> targetMobs = new ArrayList<>();
    WorldsManager worldsManager;

    @NonFinal
    boolean converting;
    @NonFinal
    double damageMultiplier = 1;

    public BeeManager(WorldsManager worldsManager) {
        this.worldsManager = worldsManager;

        for (int x = -5; x < 5; x++) {
            for (int z = -5; z < 5; z++)
                possiblePositions.add(new V3(x, 0, z));
        }

        Enginex.registerEvent(GameLoop.class, event -> {
            val entries = bees.entrySet();
            for (val e : entries) {
                val bee = e.getKey();

                if (converting) convert(bee);
                else if (!targetMobs.isEmpty()) attackMob(bee);
                else if (bee.getGatheringBlock() != null) gather(bee);
                else followPlayer(bee, e.getValue());
            }
        });

        val syncExecutorService = Enginex.getClientApi().syncExecutorService();
        syncExecutorService.scheduleAtFixedRate(this::shufflePositions, 0, 3, TimeUnit.SECONDS);
        syncExecutorService.scheduleAtFixedRate(this::gather, 0, 3, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:create_bee", this::createEntity);
        ModTransfer.registerChannel("bss:convert", data -> converting = data.readBoolean());
        ModTransfer.registerChannel("bss:dmg_multiplier", data ->
                damageMultiplier = data.readDouble());

        worldsManager.onWorldChange(this::changeWorld);
    }

    private void changeWorld(World previousWorld, World currentWorld) {
        for (val bee : bees.keySet())
            bee.createEntity();

        shufflePositions();
    }

    @Override
    public void createEntity(ModTransfer data) {
        val uuid = data.readUUID();
        val damage = data.readInt();
        val texture = data.readItem();

        val bee = new BeeEntity(uuid, texture, damage);
        bees.put(bee, new V3(0, 0, 0));
    }

    public BeeEntity getBee(UUID uuid) {
        return bees.keySet().stream()
                .filter(b -> b.getUuid().equals(uuid))
                .findFirst()
                .get();
    }

    private void shufflePositions() {
        val player = Enginex.getPlayer();
        val positions = new ArrayList<>(possiblePositions);
        Collections.shuffle(positions);

        val iterator = new ArrayList<>(bees.keySet()).listIterator();
        while (iterator.hasNext()) {
            val bee = iterator.next();
            val loc = EntityUtil.getEntityV3(bee);
            val targetV3 = EntityUtil.getEntityV3(player);

            if (loc.squaredDistance(targetV3) > 64) continue;

            bees.replace(bee, positions.get(iterator.nextIndex()));
        }
    }

    private void gather() {
        val iterator = getBlocks().iterator();
        val keys = bees.keySet();

        for (val bee : keys) {
            if (!iterator.hasNext()) return;

            val block = iterator.next();
            bee.setGatheringBlock(block);

            iterator.remove();
        }
    }

    private void gather(BeeEntity bee) {
        val block = bee.getGatheringBlock();
        val entity = bee.getEntity();
        val rotations = bee.getRotations();

        if (rotations == 10) {
            new ModTransfer()
                    .writeUUID(bee.getUuid())
                    .writeString(worldsManager.getWorldName())
                    .writeDouble(block.getX())
                    .writeDouble(block.getY())
                    .writeDouble(block.getZ())
                    .send("bss:gather");

            bee.setGatheringBlock(null);
            bee.setRotations(0);
        } else if (block.squaredDistance(EntityUtil.getEntityV3(entity)) > 0.25) {
            moveTo(bee, block);
        } else {
            val yaw = entity.getPrevRotationYaw();
            entity.setYaw(yaw + 20);

            if (yaw >= 360) {
                entity.setYaw(0);
                bee.setRotations(rotations + 1);
            }
        }
    }

    private List<V3> getBlocks() {
        val player = Enginex.getPlayer();
        val px = player.getX();
        var py = player.getY();
        val pz = player.getZ();

        var bId = getBlockId(px, py, pz);
        while (bId == 0) {
            py--;
            bId = getBlockId(px, py, pz);
        }

        val radius = 5;
        val blocks = new ArrayList<V3>();

        for (double x = px - radius; x <= px + radius; x++) {
            for (double z = pz - radius; z <= pz + radius; z++) {
                if (POLLEN_ID.contains(getBlockId(x, py, z)))
                    blocks.add(new V3(x, py, z));
            }
        }

        Collections.shuffle(blocks);
        return blocks;
    }

    private int getBlockId(double x, double y, double z) {
        return Enginex.getWorld().getBlockState(x, y, z).getBlock().getId();
    }

    private void attackMob(BeeEntity bee) {
        val mob = targetMobs.get(0);
        val mEntity = mob.getEntity();

        val partialTicks = Enginex.getRenderPartialTicks();
        val prevX = mEntity.getPrevX();
        val prevY = mEntity.getPrevY();
        val prevZ = mEntity.getPrevZ();

        val totalYaw = mEntity.getRotationYaw();
        val prevYaw = mEntity.getPrevRotationYaw();

        val x = (mEntity.getX() - prevX) * partialTicks + prevX;
        val y = (mEntity.getY() - prevY) * partialTicks + prevY;
        val z = (mEntity.getZ() - prevZ) * partialTicks + prevZ;
        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val beesList = new ArrayList<>(bees.keySet());
        val size = bees.size();
        val index = beesList.indexOf(bee);
        val yawBee = (yaw + 205 - (25 * size) + 50 * index) % 360;

        val sideOffset = multiply(yawBee, Math.random() * (0.7) + 0.3);
        val currentX = x + sideOffset.getX();
        val currentY = y + sideOffset.getY();
        val currentZ = z + sideOffset.getZ();

        moveTo(bee, new V3(currentX, currentY, currentZ), mEntity.getEntityBoundingBox());

        val bEntity = (EntityArmorStand) bee.getEntity();
        val bAabb = bEntity.getEntityBoundingBox().copy().grow(0.1, 0.1, 0.1);
        if (bAabb.intersects(mEntity.getEntityBoundingBox())) {
            val current = System.currentTimeMillis();

            if (bee.getLastAttack() < current - 1_000) {
                bee.setLastAttack(current);
                mob.setHealth((long) (mob.getHealth() - bee.getDamage() * damageMultiplier));
            }
        }
    }

    public V3 multiply(float yaw, double m) {
        val radians = Math.toRadians(yaw);
        val x = -Math.sin(radians);
        val z = Math.cos(radians);

        return new V3(x, 0, z).multiply(m);
    }

    private void convert(BeeEntity bee) {
        val player = Enginex.getPlayer();
        val entity = (EntityArmorStand) bee.getEntity();
        val uuid = bee.getUuid();

        val bLoc = EntityUtil.getEntityV3(entity);
        val pLoc = EntityUtil.getEntityV3(player);

        if (bee.isMovingToPlayer()) {
            moveTo(bee, pLoc);

            if (bLoc.squaredDistance(pLoc) < 0.01) {
                bee.setMovingToPlayer(false);

                new ModTransfer()
                        .writeUUID(uuid)
                        .send("bss:produce");
            }

            return;
        }

        val slotManager = SlotManager.getSlotManager();
        val slot = slotManager.getSlot(uuid);
        val sLoc = slot.getMidV3();
        val mid = slot.getMid();

        if (entity.getEntityBoundingBox().intersects(mid)) {
            val yaw = entity.getPrevRotationYaw();

            if (yaw >= 360 * 2)
                bee.setMovingToPlayer(true);
            else
                entity.setYaw(entity.getPrevRotationYaw() + 20);
        } else
            moveTo(bee, sLoc, mid);
    }


    private void followPlayer(BeeEntity bee, V3 beeV3) {
        val player = Enginex.getPlayer();
        val targetV3 = EntityUtil.getEntityV3(player).add(beeV3);
        moveTo(bee, targetV3);
    }

    private void moveTo(BeeEntity bee, V3 targetV3) {
        val entity = (EntityArmorStand) bee.getEntity();
        val loc = EntityUtil.getEntityV3(entity);

        val yaw = EntityUtil.getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(targetV3) < 0.01) return;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-bee.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    private void moveTo(BeeEntity bee, V3 targetV3, AxisAlignedBB bb) {
        val entity = (EntityArmorStand) bee.getEntity();
        val loc = EntityUtil.getEntityV3(entity);

        val yaw = EntityUtil.getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val beeBb = entity.getEntityBoundingBox();
        if (bb.intersects(beeBb)) return;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-bee.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
