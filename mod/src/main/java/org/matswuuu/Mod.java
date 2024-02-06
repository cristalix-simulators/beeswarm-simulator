package org.matswuuu;


import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;

import static ru.cristalix.enginex.test.mod.TestUI.get;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {

    }

    @Override
    public void asyncOnLoad() {
        SlotManager.initialize();
        Hud.initialize();

        ModTransfer.registerChannel("beeswarm:create_slot", SlotManager::createSlot);
        ModTransfer.registerChannel("beeswarm:showAll", SlotManager::showAll);
        ModTransfer.registerChannel("beeswarm:hideAll", SlotManager::hideAll);
        ModTransfer.registerChannel("beeswarm:open_slot", SlotManager::openSlot);

        ModTransfer.registerChannel("beeswarm:update_honey", Hud::updateHoney);
        ModTransfer.registerChannel("beeswarm:update_honey", Hud::updatePollen);

        new ModTransfer().send("beeswarm:loaded");
    }
}
