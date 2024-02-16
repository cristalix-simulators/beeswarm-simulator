package org.matswuuu.hive.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.Getter;
import org.matswuuu.hive.bee.token.BeeToken;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class BeeManager {
    private static final int POLLEN_ID = 35;
    @Getter
    private static final ArrayList<BeeEntity> bees = new ArrayList<>();
    @Getter
    private static final HashSet<BeeToken> tokens = new HashSet<>();
    @Getter
    private static final ArrayList<V3> blocks = new ArrayList<>();

    private static boolean converting = false;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            EntityPlayerSP player = Enginex.getPlayer();
            int bId = getBlockId(player.getX(), player.getY() - 1, player.getZ());

            bees.forEach(b -> {
                if (converting) b.convert();
                else if (bId == POLLEN_ID) b.gather();
                else {
                    if (b.stopGather()) b.gather();
                    else b.follow();
                }
            });

            tokens.forEach(t -> {
                t.rotate();

                if (t.getEntity().getEntityBoundingBox().intersects(player.getEntityBoundingBox())) {
                    t.onCollision();
                }
            });
        });

        // получаем блоки в радиусе, чтобы потом посадить на них пчел
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            bees.forEach(b -> {
                EntityPlayerSP player = Enginex.getPlayer();
                double px = player.getX();
                double py = player.getY();
                double pz = player.getZ();

                int bId = getBlockId(px, py, pz);
                while (bId == 0) {
                    py--;
                    bId = getBlockId(px, py, pz);
                }

                int radius = 5;
                V3 loc1 = new V3(px + radius, py, pz + radius);
                V3 loc2 = new V3(px - radius, py, pz - radius);

                double topX = Math.max(loc1.getX(), loc2.getX());
                double botX = Math.min(loc1.getX(), loc2.getX());

                double topZ = Math.max(loc1.getZ(), loc2.getZ());
                double botZ = Math.min(loc1.getZ(), loc2.getZ());

                blocks.clear();
                for (double x = botX; x <= topX; x++) {
                    for (double z = botZ; z <= topZ; z++) {
                        if (getBlockId(x, py, z) == POLLEN_ID) blocks.add(new V3(x, py, z));
                    }
                }
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    public static void setConverting(ModTransfer data) {
        converting = data.readBoolean();

        // постепенно возращаем всех пчел на свои места
        if (!converting) bees.forEach(b -> b.setMovingBack(true));
    }

    public static void createToken(ModTransfer data) {
        UUID uuid = data.readUUID();
        BeeEntity bee = bees.stream()
                .filter(b -> b.getUuid() == uuid)
                .findFirst()
                .orElseGet(null);

        bee.createToken(data.readString());
    }

    private static int getBlockId(double x, double y, double z) {
        return Enginex.getWorld().getBlockState(x, y, z).getBlock().getId();
    }
}
