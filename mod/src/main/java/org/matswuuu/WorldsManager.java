package org.matswuuu;

import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldsManager {
    final Set<BiConsumer<World, World>> onWorldChangeConsumers = new HashSet<>();

    @Setter
    World world;
    String worldName;

    public WorldsManager() {
        ModTransfer.registerChannel("bss:change_world", data -> {
            val currentWorld = Enginex.getWorld();

            for (val consumer : onWorldChangeConsumers)
                consumer.accept(world, currentWorld);

            world = currentWorld;
            worldName = data.readString();
        });
    }

    public void onWorldChange(BiConsumer<World, World> consumer) {
        onWorldChangeConsumers.add(consumer);
    }
}
