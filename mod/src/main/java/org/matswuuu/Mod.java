package org.matswuuu;


import org.matswuuu.hive.slot.SlotManager;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.util.ModTransfer;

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

        new ModTransfer().send("beeswarm:loaded");
    }
}
