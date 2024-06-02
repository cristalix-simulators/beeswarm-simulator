package org.matswuuu.hud.world;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelectionManager implements InitializableManager {

    WorldSelection worldSelection = new WorldSelection();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_worlds_gui", this::loadWorlds);
        AdvancedModTransfer.registerChannel("bss:unlock_worlds", this::unlockWorlds);
    }

    private void loadWorlds(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val description = data.readString();

            worldSelection.addWorld(worldName, description);
        }
    }

    private void unlockWorlds(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val worldName = data.readString();
            val available = data.readBoolean();

            worldSelection.unlock(worldName, available);
        }

        worldSelection.open();
    }

}
