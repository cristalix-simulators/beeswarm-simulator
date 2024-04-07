package org.matswuuu.structure;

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

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldsManager {
    final Set<BiConsumer<World, World>> onWorldChangeConsumers = new HashSet<>();
    final Set<BiConsumer<String, String>> onWorldChangeByByNameConsumers = new HashSet<>();

    @Setter
    World world;
    String worldName;

    public WorldsManager() {
        ModTransfer.registerChannel("bss:change_world", data -> {
            val currentWorld = Enginex.getWorld();
            val currentWorldName = data.readString();

            for (val consumer : onWorldChangeConsumers)
                consumer.accept(world, currentWorld);

            for (val consumer : onWorldChangeByByNameConsumers)
                consumer.accept(worldName, currentWorldName);

            world = currentWorld;
            worldName = currentWorldName;
        });
    }

    public void onWorldChange(BiConsumer<World, World> consumer) {
        onWorldChangeConsumers.add(consumer);
    }

    public void onWorldChangeByName(BiConsumer<String, String> consumer) {
        onWorldChangeByByNameConsumers.add(consumer);
    }
}
