package dev.matswuuu.beeswarm.screen.world;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorldScreenManager implements Manager, HotBarBind {

    @Getter
    final OverlayBindElement element =
            new HotBarBindElement(1, Keyboard.KEY_1, "beeswarm.bind.world-screen", "worlds");

    final WorldScreen worldScreen = new WorldScreen(getKey());

    List<String> names;
    List<String> localizedNames;
    List<String> descriptionNames;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:load-worlds", this::loadWorldsNames);
        modTransferManager.registerChannel("bss:open-world-screen", this::open);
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

    @Override
    public void onPress() {
        ModTransferManager.get().send("bss:update-worlds");
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        HotBarBind.super.onKeyBindingChange(newKey);
        worldScreen.setKey(newKey);
    }

}
