package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.Getter;
import lombok.val;
import lombok.var;
import org.matswuuu.hive.bee.token.BeeToken;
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
}
