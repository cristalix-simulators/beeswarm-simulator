package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.hud.bind.BindConfiguration;
import dev.matswuuu.beeswarm.hud.bind.element.HotBarBindElement;
import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldScreenManager implements Manager {

    final WorldScreen worldScreen;

    List<String> names;
    List<String> localizedNames;
    List<String> descriptionNames;

    public WorldScreenManager(BindConfiguration bindConfiguration) {
        worldScreen = new WorldScreen(bindConfiguration.getWorldsBind());
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.WORLDS_LOAD,
                this::loadWorldsNames
        );
        modTransferManager.registerChannel(
                MessageChannel.WORLD_SCREEN_OPEN,
                this::open
        );
    }

    private void loadWorldsNames(AdvancedByteBuf data) {
        worldScreen.setTotal(data.readInt());
        names = data.readStringList();
        localizedNames = data.readStringList();
        descriptionNames = data.readStringList();
    }

    private void open(AdvancedByteBuf data) {
        val unlocked = data.readLong();
        val states = data.readBooleanList();

        worldScreen.open();
        worldScreen.setUnlocked(unlocked);
        for (int i = 0; i < states.size(); i++)
            worldScreen.addWorld(states.get(i), names.get(i),
                    localizedNames.get(i), descriptionNames.get(i));
    }

}
