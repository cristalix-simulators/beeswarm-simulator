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
    final Set<BiConsumer<World, World>> onWorldChangesConsumers = new HashSet<>();
    final Set<BiConsumer<String, String>> onWorldChangesByByNameConsumers = new HashSet<>();

    @Setter
    World world;
    String worldName;

    public WorldsManager() {
        ModTransfer.registerChannel("bss:change_world", data -> {
            val currentWorld = Enginex.getWorld();
            val currentWorldName = data.readString();

            for (val consumer : onWorldChangesConsumers)
                consumer.accept(world, currentWorld);

            for (val consumer : onWorldChangesByByNameConsumers)
                consumer.accept(worldName, currentWorldName);

            world = currentWorld;
            worldName = currentWorldName;
        });
    }

    public void onWorldChanges(BiConsumer<World, World> consumer) {
        onWorldChangesConsumers.add(consumer);
    }

    public void onWorldChangesByName(BiConsumer<String, String> consumer) {
        onWorldChangesByByNameConsumers.add(consumer);
    }
}
