package org.matswuuu.worlditem;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldItemManager {
    Map<UUID, WorldItem> entities = new HashMap<>();
    Set<Consumer<WorldItem>> onPlayerCollectWorldItemConsumers = new HashSet<>();

    public WorldItemManager() {
        Enginex.registerEvent(GameLoop.class, (event) -> {
            val pAabb = Enginex.getPlayer().getEntityBoundingBox();

            for (val token : entities.values()) {
                token.rotate();

                if (token.getEntity().getEntityBoundingBox().intersects(pAabb)) {
                    remove(token);

                    val loc = token.getLoc();
                    new ModTransfer()
                            .writeUUID(token.getUuid())
                            .writeUUID(token.getBeeUuid())
                            .writeDouble(loc.getX())
                            .writeDouble(loc.getY())
                            .writeDouble(loc.getZ())
                            .send("bss:collect_token");
                }
            }
        });

        ModTransfer.registerChannel("bss:create_token", this::createEntity);
    }

    public void onPlayerCollectWorldItem(Consumer<WorldItem> consumer) {
        onPlayerCollectWorldItemConsumers.add(consumer);
    }
}
