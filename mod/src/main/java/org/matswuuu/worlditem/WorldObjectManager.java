package org.matswuuu.worlditem;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldObjectManager {
    Map<UUID, WorldObject> objects = new HashMap<>();
    Set<Consumer<WorldObject>> onPlayerCollectWorldObjectConsumers = new HashSet<>();

    public WorldObjectManager() {
        Enginex.registerEvent(GameLoop.class, (event) -> {
            val pAabb = Enginex.getPlayer().getEntityBoundingBox();

            for (val o : objects.values()) {
                o.rotate();

                if (o.getEntity().getEntityBoundingBox().intersects(pAabb)) {
                    o.remove();

                    for (val consumer : onPlayerCollectWorldObjectConsumers)
                        consumer.accept(o);
                }
            }
        });
    }

    public void add(WorldObject worldObject) {
        objects.put(worldObject.getUuid(), worldObject);
    }

    public void onPlayerCollectWorldObject(Consumer<WorldObject> consumer) {
        onPlayerCollectWorldObjectConsumers.add(consumer);
    }
}
