package org.matswuuu.structure;

import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.Getter;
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
    final Set<BiConsumer<String, String>> onWorldChangesConsumers = new HashSet<>();

    World world = Enginex.getWorld();
    String worldName = "";

    public WorldsManager() {
        ModTransfer.registerChannel("bss:change_world", this::changeWorld);
    }

    private void changeWorld(ModTransfer data) {
        val currentWorld = Enginex.getWorld();
        val currentWorldName = data.readString();

        for (val consumer : onWorldChangesConsumers)
            consumer.accept(worldName, currentWorldName);

        world = currentWorld;
        worldName = currentWorldName;
    }

    public void onWorldChanges(BiConsumer<String, String> consumer) {
        onWorldChangesConsumers.add(consumer);
    }
}
