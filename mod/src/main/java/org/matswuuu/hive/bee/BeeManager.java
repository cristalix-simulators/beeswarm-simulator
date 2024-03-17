package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.Getter;
import lombok.val;
import lombok.var;
import org.matswuuu.hive.bee.token.BeeToken;
import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.TimeUnit;

public class BeeManager {
    private static final List<Integer> POLLEN_ID = Arrays.asList(2, 35);
    @Getter
    private static final List<BeeEntity> bees = new LinkedList<>();
    @Getter
    private static final Set<BeeToken> tokens = new CopyOnWriteArraySet<>();
    @Getter
    private static final List<V3> blocks = new CopyOnWriteArrayList<>();

    private static boolean converting = false;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val player = Enginex.getPlayer();
            val bId = getBlockId(player.getX(), player.getY() - 1, player.getZ());

            for (val b : bees) {
                if (converting) b.convert();
                else if (POLLEN_ID.contains(bId)) b.gather();
                else {
                    if (b.stopGather()) b.gather();
                    else b.follow();
                }
            }

            for (val t : tokens) {
                t.rotate();

                if (t.getEntity().getEntityBoundingBox().intersects(player.getEntityBoundingBox()))
                    t.onCollision();
            }
        });

        // получаем блоки в радиусе, чтобы потом посадить на них пчел
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            for (val b : bees) {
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
                val loc1 = new V3(px + radius, py, pz + radius);
                val loc2 = new V3(px - radius, py, pz - radius);

                val topX = Math.max(loc1.getX(), loc2.getX());
                val botX = Math.min(loc1.getX(), loc2.getX());

                val topZ = Math.max(loc1.getZ(), loc2.getZ());
                val botZ = Math.min(loc1.getZ(), loc2.getZ());

                blocks.clear();
                for (double x = botX; x <= topX; x++) {
                    for (double z = botZ; z <= topZ; z++) {
                        if (POLLEN_ID.contains(getBlockId(x, py, z))) blocks.add(new V3(x, py, z));
                    }
                }
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    public static void setConverting(ModTransfer data) {
        converting = data.readBoolean();

        // постепенно возращаем всех пчел на свои места
        if (!converting)
            for (val b: bees)
                b.setMovingBack(true);
    }

    public static void createToken(ModTransfer data) {
        val uuid = data.readUUID();
        val bee = bees.stream()
                .filter(b -> b.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);

        bee.createToken(data.readString());
    }

    private static int getBlockId(double x, double y, double z) {
        return Enginex.getWorld().getBlockState(x, y, z).getBlock().getId();
    }

    public void follow() {
        val partialTicks = Enginex.getRenderPartialTicks();

        val player = Enginex.getPlayer();
        val prevX = player.getPrevX();
        val prevY = player.getPrevY();
        val prevZ = player.getPrevZ();

        val totalYaw = player.getRotationYawHead();
        val prevYaw = player.getPrevRotationYawHead();

        val x = (player.getX() - prevX) * partialTicks + prevX;
        val y = (player.getY() - prevY) * partialTicks + prevY;
        val z = (player.getZ() - prevZ) * partialTicks + prevZ;

        val rotationYaw = (totalYaw - prevYaw) * partialTicks + prevYaw;
        var yaw = rotationYaw % 360;

        if (yaw > 180) yaw -= 360;
        else if (yaw < -180) yaw += 360;

        val index = BeeManager.getBees().indexOf(this);
        val yawBee = Math.round((yaw - 65 - 25 * (index % 10)) % 360);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;

        val beeY = -Math.sin(Math.toRadians(0));
        val cosPitch = Math.cos(Math.toRadians(0));
        val beeX = -cosPitch * Math.sin(Math.toRadians(yawBee));
        val beeZ = cosPitch * Math.cos(Math.toRadians(yawBee));

        val sideOffset = new V3(beeX, beeY, beeZ).multiply(1.65 + index / 10);
        val currentX = x + sideOffset.getX();
        val currentY = y + sideOffset.getY() + 0.7 + Math.sin(animationStep / 3) * 0.5;
        val currentZ = z + sideOffset.getZ();

        // если расстояние большое - постепенно двигаем
        if (movingBack) {
            V3 currentLoc = new V3(currentX, currentY, currentZ);
            if (moveTo(currentLoc)) movingBack = false;
            return;
        }

        entity.teleport(currentX, currentY, currentZ);
        entity.setYaw(yaw);
        animationStep += 0.01;
    }

    public void convert() {
        if (movingToPlayer) {
            // если пчела прилетела к игроку
            if (moveTo(Enginex.getPlayer())) {
                movingToPlayer = false;

                new ModTransfer()
                        .writeUUID(uuid)
                        .send("beeswarm:f_convert");
            }

            return;
        }

        val sLoc = SlotManager.getSlots().get(uuid).getMidV3();

        val sBox = AxisAlignedBB.of(
                sLoc.getX() - 0.5, sLoc.getY() - 0.5, sLoc.getZ() - 0.5,
                sLoc.getX(), sLoc.getY(), sLoc.getZ()
        );

        loc = getEntityV3(entity);

        val vector = loc.clone().subtract(sLoc).normalize().multiply(-0.01);
        vector.add(loc);

        if (entity.getEntityBoundingBox().intersects(sBox)) {
            if (entity.getPrevRotationYaw() >= 360 * 2) movingToPlayer = true;
            else entity.setYaw(entity.getPrevRotationYaw() + 20);

            return;
        }

        val yaw = getYaw(loc, sLoc);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        entity.teleport(vector.getX(), vector.getY(), vector.getZ());
    }

    public void gather() {
        if (gathering) {
            if (entity.getPrevRotationYaw() >= 360 * 5) {
                new ModTransfer()
                        .writeUUID(uuid)
                        .writeDouble(currentPollen.getX())
                        .writeDouble(currentPollen.getY())
                        .writeDouble(currentPollen.getZ())
                        .send("beeswarm:bee_gather");

                gathering = false;
                movingBack = true;
                entity.setYaw(0);
            } else if (currentPollen.squaredDistance(getEntityV3(entity)) > 0.25) {
                moveTo(currentPollen);
            } else {
                entity.setYaw(entity.getPrevRotationYaw() + 20);
            }

            return;
        }

        val blocks = BeeManager.getBlocks();
        if (blocks.isEmpty()) return;

        Collections.shuffle(blocks);
        currentPollen = blocks.get(0);
        gathering = true;
        untilStop = System.currentTimeMillis();
    }

    public boolean stopGather() {
        if (!gathering) return false;

        val current = System.currentTimeMillis();
        if (untilStop <= current - 1_000 * 5) {
            untilStop = 0;
            gathering = false;
            movingBack = true;
            currentPollen = null;

            return false;
        } else {
            untilStop = current;

            return true;
        }
    }

    public void createToken(String name) {
        new BeeToken(uuid, name, getEntityV3(entity));
    }
}
