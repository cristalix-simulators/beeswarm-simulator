package dev.matswuuu.beeswarm.screen.world;

import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelectionManager implements Manager, HotBarBind {

    WorldSelection screen = new WorldSelection();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:load_worlds_gui", this::loadWorlds);
        modTransferManager.registerChannel("bss:unlock_worlds", this::unlockWorlds);
    }

    private void loadWorlds(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val description = data.readString();
            screen.addWorld(worldName, description);
        }
    }

    private void unlockWorlds(AdvancedByteBuf data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val available = data.readBoolean();
            screen.unlock(worldName, available);
        }

        screen.open();
    }

    @Override
    public HotBarBindElement getElement() {
        return new HotBarBindElement(1, "1", "worlds");
    }

    @Override
    public int getKey() {
        return screen.getKey();
    }

    @Override
    public void onPress() {
        ModTransferManager.get().send("bss:update_worlds");
    }

}
