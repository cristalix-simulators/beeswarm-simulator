package dev.matswuuu.beeswarm.mod.service.world;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldService implements Manager {
    
    String worldName = "";

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.CHANGE_WORLD,
                String.class, this::changeWorld
        );
    }

    private void changeWorld(String currentWorldName) {
        new WorldChangeEvent(worldName, currentWorldName).call();
        worldName = currentWorldName;
    }

}
