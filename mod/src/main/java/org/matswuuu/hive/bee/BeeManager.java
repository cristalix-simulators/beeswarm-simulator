package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import org.matswuuu.entity.token.Token;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeManager {
    List<Integer> POLLEN_ID = Arrays.asList(2, 35);
    List<V3> possiblePositions = new ArrayList<>();
    Map<BeeEntity, V3> bees = new HashMap<>();
    List<EnemyMob> targetMobs = new ArrayList<>();
    Collection<AbstractEntity> tokens = new HashSet<>();
    WorldsManager worldsManager;
    EntityManager entityManager;
    SlotManager slotManager;
    TokenManager tokenManager;

    @NonFinal
    boolean converting;
    @NonFinal
    double damageMultiplier = 1;

    public BeeManager(WorldsManager worldsManager, EntityManager entityManager,
                      SlotManager slotManager, TokenManager tokenManager) {
        this.worldsManager = worldsManager;
        this.entityManager = entityManager;
        this.slotManager = slotManager;
        this.tokenManager = tokenManager;

        for (int x = -5; x < 5; x++)
            for (int z = -5; z < 5; z++)
                possiblePositions.add(new V3(x, 0, z));

        val syncExecutorService = Enginex.getClientApi().syncExecutorService();
        syncExecutorService.scheduleAtFixedRate(this::shufflePositions, 0, 3, TimeUnit.SECONDS);
        syncExecutorService.scheduleAtFixedRate(this::gather, 0, 3, TimeUnit.SECONDS);

        ModTransfer.registerChannel("bss:create_bee", this::createBee);
        ModTransfer.registerChannel("bss:convert", data ->
                converting = data.readBoolean());
        ModTransfer.registerChannel("bss:dmg_multiplier", data ->
                damageMultiplier = data.readDouble());
        ModTransfer.registerChannel("bss:spawn_bee_token", this::createToken);
        ModTransfer.registerChannel("bss:token_link", this::tokenLink);
    }

    public void createBee(ModTransfer data) {
        val uuid = data.readUUID();
        val index = data.readInt();
        val damage = data.readInt();
        val texture = data.readItem();

        val bee = new BeeEntity(uuid, texture, index, damage);
        bee.onEntityMoves(e -> {
            if (converting) convert(bee);
            else if (!targetMobs.isEmpty()) attackMob(bee);
            else if (bee.getGatheringBlock() != null) gather(bee);
            else bee.followPlayer(bees.get(bee));
        });

        entityManager.addEntity(bee);
        bees.put(bee, new V3(0, 0, 0));
    }

    public BeeEntity getBee(UUID beeUuid) {
        return bees.keySet().stream()
                .filter(b -> b.getUuid().equals(beeUuid))
                .findFirst()
                .orElse(null);
    }

    private void shufflePositions() {
        val positions = new ArrayList<>(possiblePositions);
        Collections.shuffle(positions);

        val iterator = new ArrayList<>(bees.keySet()).listIterator();
        while (iterator.hasNext()) {
            val bee = iterator.next();
            val loc = bee.getEntityV3();
            if (loc.squaredDistance(V3.playerPos) > 64) continue;

            bees.replace(bee, positions.get(iterator.nextIndex()));
        }
    }

    private void gather() {
        val iterator = getBlocks().iterator();

        for (val bee : bees.keySet()) {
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
                    .writeInt(bee.getIndex())
                    .writeString(worldsManager.getWorldName())
                    .writeDouble(block.getX())
                    .writeDouble(block.getY())
                    .writeDouble(block.getZ())
                    .send("bss:gather");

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

        bee.moveTo(new V3(currentX, currentY, currentZ), mEntity.getEntityBoundingBox());

        val bEntity = (EntityArmorStand) bee.getEntity();
        val bAabb = bEntity.getEntityBoundingBox().copy().grow(0.1, 0.1, 0.1);
        if (bAabb.intersects(mEntity.getEntityBoundingBox())) {
            val current = System.currentTimeMillis();

            if (bee.getLastAttack() < current - 1_000) {
                bee.setLastAttack(current);

                val damage = (int) (bee.getDamage() * damageMultiplier);
                mob.setHealth(mob.getHealth() - damage);
                mob.setDoneDamage(mob.getDoneDamage() + damage);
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
        val index = bee.getIndex();

        val bLoc = bee.getEntityV3();
        val pLoc = EntityUtil.getEntityV3(player);

        if (bee.isMovingToPlayer()) {
            bee.moveTo(pLoc);

            if (bLoc.squaredDistance(pLoc) < 0.01) {
                bee.setMovingToPlayer(false);

                new ModTransfer()
                        .writeInt(index)
                        .send("bss:produce");
            }

            return;
        }

        val slot = slotManager.getSlot(index);
        val sLoc = slot.getMid();

        if (bLoc.squaredDistance(sLoc) <= 0.01) {
            val entity = (EntityArmorStand) bee.getEntity();
            val yaw = entity.getPrevRotationYaw();

            if (yaw >= 360 * 2)
                bee.setMovingToPlayer(true);
            else
                entity.setYaw(yaw + 20);
        } else
            bee.moveTo(sLoc);
    }

    private void createToken(ModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val beeUuid = data.readUUID();
        val playerUuid = Enginex.getPlayer().getUniqueID();
        val bee = getBee(beeUuid);
        val loc = bee.getEntityV3();

        val token = tokenManager.spawnToken(tokenUuid, world, texture, playerUuid,
                loc.getX(), V3.playerPos.getY() - 1, loc.getZ());
        token.onEntityDies(tokens::remove);

        tokens.add(token);
    }

    private void tokenLink(ModTransfer data) {
        for (val t : new HashSet<>(tokens))
            t.collisionStateChanges(true);
    }
}
