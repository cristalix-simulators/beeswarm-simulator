package dev.matswuuu.beeswarm.mod.hive.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.entity.bee.Bee;
import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.event.entity.EntityChangeWorldEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntityTickEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.BlockUtils;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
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

    public static final List<Integer> POLLEN_ID = Arrays.asList(38, 3154);

    List<Bee> bees = new ArrayList<>(Collections.nCopies(50, null));
    List<EnemyMob> targetMobs = new ArrayList<>();
    Map<Bee, Ability> tokens = new HashMap<>();

    @AutowiredBean
    HiveSlotService hiveSlotService;
    @AutowiredBean
    SettingsService settingsService;

    List<V3> possiblePositions = new ArrayList<>();
    @NonFinal
    boolean converting;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityChangeWorldEvent.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof Bee)) return;

            val bee = (Bee) entity;
            bee.setGatheringBlock(null);
            targetMobs.clear();
            tokens.clear();
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Bee) bees.set(bees.indexOf((Bee) entity), null);
        });
        eventManager.registerEventHandler(EntityTickEvent.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof Bee)) return;

            if (settingsService.getBoolean("hide-bees")) {
                entity.getEntity().teleport(0, 0, 0);
                return;
            }

            val bee = (Bee) entity;
            val token = tokens.get(bee);

            if (converting) convert(bee);
            else if (token != null) {
                if (bee.moveTo(token.getLocation().getV3())) {
                    tokens.remove(bee);
                    token.setTimeCreated(System.currentTimeMillis());
                    ModTransferManager.get().send(
                            ModTransferChannel.HIVE_BEE_TOKEN_AVAILABLE_FOR_COLLECTION, token.getUuid());
                    new EntitySpawnEvent<>(token).call();
                }
            } else if (!targetMobs.isEmpty()) attackMob(bee);
            else if (bee.getGatheringBlock() != null) gather(bee);
            else bee.followPlayer();
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_BEE_CREATE,
                Bee.class, this::createBee
        );
        modTransferManager.registerChannel(
                ModTransferChannel.HIVE_CONVERT,
                boolean.class, this::setConverting
        );
    }

    @Override
    public void initialize() {
        val radius = (int) Math.sqrt(bees.size() / 2D);
        for (int x = -radius; x < radius; x++)
            for (int z = -radius; z < radius; z++)
                possiblePositions.add(new V3(x, 0, z));

        val syncExecutorService = Enginex.getClientApi().syncExecutorService();
        syncExecutorService.scheduleAtFixedRate(this::shufflePositions, 0, 3, TimeUnit.SECONDS);
        syncExecutorService.scheduleAtFixedRate(this::gather, 0, 3, TimeUnit.SECONDS);
    }

    private void createBee(Bee bee) {
        val index = bee.getIndex();
        val oldBee = bees.get(index);
        if (oldBee != null) new EntityDieEvent<>(oldBee).call();

        bees.set(index, bee);
        new EntitySpawnEvent<>(bee).call();
    }

    private void setConverting(boolean state) {
        converting = state;
        for (val bee : bees)
            if (bee != null) bee.setGatheringBlock(null);
    }

    public Bee getBee(int index) {
        return bees.get(index);
    }

    private void shufflePositions() {
        val positions = new ArrayList<>(possiblePositions);
        Collections.shuffle(positions);

        for (int i = 0; i < bees.size(); i++) {
            val bee = bees.get(i);
            if (bee != null && bee.getLocation().squaredDistance(EntityUtil.getPlayerV3()) < 64)
                bee.setPosition(positions.get(i));
        }
    }

    private void gather() {
        val iterator = getBlocks().iterator();

        for (val bee : bees) {
            if (!iterator.hasNext()) return;
            if (bee != null) {
                bee.setGatheringBlock(iterator.next());
                iterator.remove();
            }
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

        var blockId = BlockUtils.getBlockId(px, py, pz);
        while ((blockId == 0) && (py > 0) && (player.getY() - py < 10)) {
            py--;
            blockId = BlockUtils.getBlockId(px, py, pz);
        }

        val radius = 7;
        val blocks = new ArrayList<V3>();
        for (var x = px - radius; x <= px + radius; x++)
            for (var z = pz - radius; z <= pz + radius; z++)
                if (POLLEN_ID.contains(BlockUtils.getBlockId(x, py, z))) blocks.add(new V3(x, py, z));

        Collections.shuffle(blocks);
        return blocks;
    }

    private void attackMob(Bee bee) {
        targetMobs.sort(Comparator.comparing(mob ->
                EntityUtil.getEntityV3(mob.getOriginalEntity()).squaredDistance(EntityUtil.getPlayerV3())
        ));

        val mobEntity = targetMobs.get(0).getRenderEntity();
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

        val yawBee = (yaw + 205 - (25 * bees.size()) + 50 * bee.getIndex()) % 360;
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
        val index = bee.getIndex();
        val beeLocation = bee.getLocation();
        val playerLocation = EntityUtil.getPlayerV3();

        if (bee.isMovingToPlayer()) {
            bee.moveTo(playerLocation);
            if (beeLocation.squaredDistance(playerLocation) < 0.01) {
                ModTransferManager.get().send(ModTransferChannel.HIVE_BEE_CONVERTED_HONEY, index);
                bee.setMovingToPlayer(false);
            }
            return;
        }

        val slotLocation = hiveSlotService.getHiveSlot(index).getMid();
        if (beeLocation.squaredDistance(slotLocation) <= 0.01) {
            val entity = bee.getEntity();
            val yaw = entity.getPrevRotationYaw();

            if (yaw >= 360 * 2) bee.setMovingToPlayer(true);
            else entity.setYaw(yaw + 20);
        } else {
            bee.moveTo(slotLocation);
        }
    }

}
