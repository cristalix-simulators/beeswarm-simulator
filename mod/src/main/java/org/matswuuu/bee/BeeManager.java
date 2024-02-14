package org.matswuuu.bee;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.Getter;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;

public class BeeManager {
    private static final int POLLEN_ID = 35;
    @Getter
    private static final ArrayList<EntityBee> bees = new ArrayList<>();

    private static final HashSet<V3> blocks = new HashSet<>();


    private static boolean converting = false;

    public static void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            bees.forEach(b -> {
                //EntityPlayerSP player = Enginex.getPlayer();
                //int bId = Enginex.getWorld().getBlockState(player.getX(), player.getY() - 1, pz).getId();

                if (converting) b.convert();
                else b.follow();
            });
        });

        // получаем блоки в радиусе, чтобы потом посадить на них пчел
        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            bees.forEach(b -> {
                EntityPlayerSP player = Enginex.getPlayer();
                double px = player.getX();
                double py = player.getY();
                double pz = player.getZ();

                int bId = Enginex.getWorld().getBlockState(px, py, pz).getId();
                while (bId == 0) {
                    py--;
                    bId = Enginex.getWorld().getBlockState(px, py, pz).getId();
                }

                int radius = 5;
                V3 loc1 = new V3(px + radius, py, pz + radius);
                V3 loc2 = new V3(px - radius, py, pz - radius);

                double topX = Math.max(loc1.getX(), loc2.getX());
                double botX = Math.min(loc1.getX(), loc2.getX());

                double topZ = Math.max(loc1.getZ(), loc2.getZ());
                double botZ = Math.min(loc1.getZ(), loc2.getZ());

                for (double x = botX; x <= topX; x++) {
                    for (double z = botZ; z <= topZ; z++) {
                        int id = Enginex.getWorld().getBlockState(x, py, z).getId();
                        if (id == POLLEN_ID) blocks.add(new V3(x, py, z));
                    }
                }
            });
        }, 0, 1, TimeUnit.SECONDS);
    }

    public static void createBee(ModTransfer data) {
        EntityBee bee = new EntityBee(data.readUUID(), data.readItem());

        bees.add(bee);
    }

    public static void setConverting(ModTransfer data) {
        converting = data.readBoolean();

        // постепенно возращаем всех пчел на свои места
        if (!converting) bees.forEach(b -> b.setMovingBack(true));
    }
}
