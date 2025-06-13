package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.MessageChannel;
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
        Enginex.getComponentManager().fireComponentEvent(new ElementWorldChangeEvent(worldName, currentWorldName));
        new dev.matswuuu.beeswarm.world.event.WorldChangeEvent(worldName, currentWorldName).call();
        worldName = currentWorldName;
    }

}
