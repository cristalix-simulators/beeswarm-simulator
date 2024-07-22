package dev.matswuuu.beeswarm.hive.bee;

import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.event.EventManager;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.module.Manager;
import dev.xdark.clientapi.entity.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeManager implements Manager {

    private static final List<Integer> POLLEN_ID = Collections.singletonList(38);

    List<V3> possiblePositions = new ArrayList<>();
    Map<Bee, V3> bees = new HashMap<>();
    List<EnemyMob<?>> targetMobs = new ArrayList<>();
    Map<Bee, Ability> tokens = new HashMap<>();
    WorldsManager worldsManager;
    SlotManager slotManager;
    TokenManager tokenManager;

    @NonFinal
    boolean converting;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Bee) ((Bee) entity).setGatheringBlock(null);
        });
        eventManager.registerEventHandler(EntityMoveEvent.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof Bee)) return;

            val bee = (Bee) entity;
            val token = tokens.get(bee);

            if (converting) convert(bee);
            else if (token != null) {
                if (bee.moveTo(token.getLocation())) {
                    tokens.remove(bee);
                    token.setTimeCreated(System.currentTimeMillis());
                    new EntitySpawnEvent(token).call();
                }
            } else if (!targetMobs.isEmpty()) attackMob(bee);
            else if (bee.getGatheringBlock() != null) gather(bee);
            else bee.followPlayer(bees.get(bee));
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:create_bee", Bee.class, this::createBee);

    }

    @Override
    public void initialize() {
        for (int x = -5; x < 5; x++)
            for (int z = -5; z < 5; z++)
                possiblePositions.add(new V3(x, 0, z));

        val syncExecutorService = Enginex.getClientApi().syncExecutorService();
        syncExecutorService.scheduleAtFixedRate(this::shufflePositions, 0, 3, TimeUnit.SECONDS);
        syncExecutorService.scheduleAtFixedRate(this::gather, 0, 3, TimeUnit.SECONDS);
    }

    private void createBee(Bee bee) {

        bee.onEntityMove(e -> {
            val token = tokens.get(bee);

            if (converting) convert(bee);
            else if (token != null) {
                if (bee.moveTo(token.getEntityV3())) {
                    tokens.remove(bee);

                    token.setTimeCreated(System.currentTimeMillis());
                    entityManager.addEntity(token);
                }
            } else if (!targetMobs.isEmpty()) attackMob(bee);
            else if (bee.getGatheringBlock() != null) gather(bee);
            else bee.followPlayer(bees.get(bee));
        });
        bee.onEntityDie(e -> {
            bees.remove(bee);
            entityManager.removeEntity(bee);
        });

        new EntitySpawnEvent(bee).call();
        bees.put(bee, EntityUtil.getPlayerV3());
    }

    private void shufflePositions() {
        val positions = new ArrayList<>(possiblePositions);
        Collections.shuffle(positions);

        val iterator = new ArrayList<>(bees.keySet()).listIterator();
        while (iterator.hasNext()) {
            val bee = iterator.next();
            val loc = bee.getLocation();
            if (loc.squaredDistance(EntityUtil.getPlayerV3()) < 64)
                bees.replace(bee, positions.get(iterator.nextIndex()));
        }
    }

    private void gather() {
        val iterator = getBlocks().iterator();

        for (val bee : bees.keySet()) {
            if (!iterator.hasNext()) return;
            bee.setGatheringBlock(iterator.next());
            iterator.remove();
        }
    }

    private void gather(Bee bee) {
        val block = bee.getGatheringBlock();
        val entity = bee.getEntity();
        val rotations = bee.getRotations();

        if (rotations == 10) {
            bee.setGatheringBlock(null);
            bee.setRotations(0);
        } else if (block.squaredDistance(EntityUtil.getEntityV3(entity)) > 0.25) {
            bee.moveTo(block);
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

        var blockId = getBlockId(px, py, pz);
        while ((blockId == 0) && (py > 0) && (player.getY() - py < 10)) {
            py--;
            blockId = getBlockId(px, py, pz);
        }

        val radius = 5;
        val blocks = new ArrayList<V3>();
        for (var x = px - radius; x <= px + radius; x++)
            for (var z = pz - radius; z <= pz + radius; z++)
                if (POLLEN_ID.contains(getBlockId(x, py, z))) blocks.add(new V3(x, py, z));

        Collections.shuffle(blocks);
        return blocks;
    }

    private int getBlockId(double x, double y, double z) {
        return Enginex.getWorld().getBlockState(x, y, z).getBlock().getId();
    }

    private void attackMob(Bee bee) {
        val mobEntity = targetMobs.get(0).getEntity();

        val prevX = mobEntity.getPrevX();
        val prevY = mobEntity.getPrevY();
        val prevZ = mobEntity.getPrevZ();

        val totalYaw = mobEntity.getRotationYaw();
        val prevYaw = mobEntity.getPrevRotationYaw();

        val partialTicks = Enginex.getRenderPartialTicks();
        val x = (mobEntity.getX() - prevX) * partialTicks + prevX;
        val y = (mobEntity.getY() - prevY) * partialTicks + prevY;
        val z = (mobEntity.getZ() - prevZ) * partialTicks + prevZ;
        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val beesList = new ArrayList<>(bees.keySet());
        val index = beesList.indexOf(bee);
        val size = bees.size();
        val yawBee = (yaw + 205 - (25 * size) + 50 * index) % 360;

        val sideOffset = multiply(yawBee, Math.random() * (0.7) + 0.3);
        val currentX = x + sideOffset.getX();
        val currentY = y + sideOffset.getY() + Math.random();
        val currentZ = z + sideOffset.getZ();

        bee.moveTo(new V3(currentX, currentY, currentZ), mobEntity.getEntityBoundingBox());
    }

    public V3 multiply(float yaw, double m) {
        val radians = Math.toRadians(yaw);
        val x = -Math.sin(radians);
        val z = Math.cos(radians);

        return new V3(x, 0, z).multiply(m);
    }

    private void convert(Bee bee) {
        val player = Enginex.getPlayer();
        val index = bee.getIndex();

        val bLoc = bee.getEntityV3();
        val pLoc = EntityUtil.getEntityV3(player);

        if (bee.isMovingToPlayer()) {
            bee.moveTo(pLoc);
            if (bLoc.squaredDistance(pLoc) < 0.01) bee.setMovingToPlayer(false);

            return;
        }

        val slot = slotManager.getSlot(index);
        val sLoc = slot.getMid();

        if (bLoc.squaredDistance(sLoc) <= 0.01) {
            val entity = (EntityArmorStand) bee.getEntity();
            val yaw = entity.getPrevRotationYaw();

            if (yaw >= 360 * 2) bee.setMovingToPlayer(true);
            else entity.setYaw(yaw + 20);
        } else
            bee.moveTo(sLoc);
    }

}
