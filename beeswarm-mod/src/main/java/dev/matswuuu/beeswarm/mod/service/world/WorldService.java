package dev.matswuuu.beeswarm.mod.service.world;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.Enginex;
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
                MessageChannel.CHANGE_WORLD,
                String.class, this::changeWorld
        );
    }

    private void changeWorld(String currentWorldName) {
        Enginex.getComponentManager().fireComponentEvent(new dev.matswuuu.beeswarm.mod.event.WorldChangeEvent(worldName, currentWorldName));
        new WorldChangeEvent(worldName, currentWorldName).call();
        worldName = currentWorldName;
    }

}
