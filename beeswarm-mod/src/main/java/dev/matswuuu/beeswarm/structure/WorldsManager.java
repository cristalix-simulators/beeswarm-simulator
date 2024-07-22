package dev.matswuuu.beeswarm.structure;

import dev.xdark.clientapi.world.World;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldsManager implements InitializableManager {
    
    final Set<BiConsumer<String, String>> onWorldChangesConsumers = new HashSet<>();

    World world = Enginex.getWorld();
    String worldName = "";

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:change_world", this::changeWorld);
    }

    private void changeWorld(AdvancedModTransfer data) {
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
