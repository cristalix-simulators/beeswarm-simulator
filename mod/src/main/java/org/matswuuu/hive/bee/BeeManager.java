package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.WorldsManager;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BeeManager implements EntityManager {
    final EntityPlayerSP player = Enginex.getPlayer();
    final List<Integer> POLLEN_ID = Arrays.asList(2, 35);
    final List<V3> possiblePositions = new ArrayList<>();
    final Map<BeeEntity, V3> bees = new HashMap<>();
    final WorldsManager worldsManager;
    final EntityManagerImpl entityManager;

    boolean converting;

    public BeeManager(WorldsManager worldsManager, EntityManagerImpl entityManager) {
        this.worldsManager = worldsManager;
        this.entityManager = entityManager;

        for (int x = -5; x < 5; x++) {
            for (int z = -5; z < 5; z++)
                possiblePositions.add(new V3(x, 0, z));
        }

        Enginex.registerEvent(GameLoop.class, event -> {
            val entries = bees.entrySet();
            for (val e : entries) {
                val bee = e.getKey();

                if (converting) convert(bee);
                else if (bee.getGatheringBlock() != null) gather(bee);
                else followPlayer(bee, e.getValue());
            }
        });

        val syncExecutorService = Enginex.getClientApi().syncExecutorService();
        syncExecutorService.scheduleAtFixedRate(this::shufflePositions, 0, 3, TimeUnit.SECONDS);
        syncExecutorService.scheduleAtFixedRate(this::gather, 0, 3, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:create_bee", this::createEntity);
        ModTransfer.registerChannel("bss:convert", data -> converting = data.readBoolean());
    }

    @Override
    public void createEntity(ModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();

        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        val entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setSize(2f, 2f);
        entity.teleport(player.getX(), player.getY(), player.getZ());
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);

        val bee = new BeeEntity(entity, uuid);
        bees.put(bee, new V3(0, 0, 0));
        entityManager.spawnEntity(bee);
    }

    public BeeEntity getBee(UUID uuid) {
        return bees.keySet().stream()
                .filter(b -> b.getUuid().equals(uuid))
                .findFirst()
                .get();
    }

    private void shufflePositions() {
        val positions = new ArrayList<>(possiblePositions);
        Collections.shuffle(positions);

        val iterator = new ArrayList<>(bees.keySet()).listIterator();
        while (iterator.hasNext()) {
            val bee = iterator.next();
            val loc = getEntityV3(bee);
            val targetV3 = getEntityV3(player);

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
        } else if (block.squaredDistance(getEntityV3(entity)) > 0.25) {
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

    private void convert(BeeEntity bee) {
        val entity = (EntityArmorStand) bee.getEntity();
        val uuid = bee.getUuid();

        val bLoc = getEntityV3(entity);
        val pLoc = getEntityV3(player);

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
        val targetV3 = getEntityV3(player).add(beeV3);
        moveTo(bee, targetV3);
    }

    private void moveTo(BeeEntity bee, V3 targetV3) {
        val entity = (EntityArmorStand) bee.getEntity();
        val loc = getEntityV3(entity);

        val yaw = getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(targetV3) < 0.01) return;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-bee.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    private void moveTo(BeeEntity bee, V3 targetV3, AxisAlignedBB bb) {
        val entity = (EntityArmorStand) bee.getEntity();
        val loc = getEntityV3(entity);

        val yaw = getYaw(loc, targetV3);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val beeBb = bee.getEntity().getEntityBoundingBox();
        if (bb.intersects(beeBb)) return;

        val vector = loc.clone().subtract(targetV3).normalize().multiply(-bee.getSpeed());
        vector.add(loc);
        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }
}
