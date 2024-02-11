package org.matswuuu;


import dev.xdark.clientapi.block.Block;
import dev.xdark.clientapi.resource.ResourceLocation;
import org.matswuuu.bee.Bee;
import org.matswuuu.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ResourceBundle;
import java.util.UUID;

import static ru.cristalix.enginex.test.mod.TestUI.get;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {

    }

    @Override
    public void asyncOnLoad() {
        SlotManager.initialize();
        BeeManager.initialize();
        Hud.initialize();
        Click.initialize();

//
//        Block block = Block.Builder.builder().blockColor()
//        ResourceLocation loc = ResourceLocation.of("assets/json/slot/slot.obj");
//        Enginex.getClientApi().blockRegistry().register(3112, loc, block);
//
        ModTransfer.registerChannel("beeswarm:create_slot", SlotManager::createSlot);
        ModTransfer.registerChannel("beeswarm:show_all", SlotManager::showAll);
        ModTransfer.registerChannel("beeswarm:hide_all", SlotManager::hideAll);
        ModTransfer.registerChannel("beeswarm:open_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:empty_slot", SlotManager::emptySlot);

        ModTransfer.registerChannel("beeswarm:update_honey", Hud::updateHoney);
        ModTransfer.registerChannel("beeswarm:update_pollen", Hud::updatePollen);

        ModTransfer.registerChannel("beeswarm:update_cd", Click::updateCooldown);

        ModTransfer.registerChannel("beeswarm:create_bee", BeeManager::createBee);
        ModTransfer.registerChannel("beeswarm:update_bee", BeeManager::updateBee);
        ModTransfer.registerChannel("beeswarm:convert", BeeManager::convert);

        ModTransfer.registerChannel("beeswarm:shop_open", Shop::new);


        new ModTransfer().send("beeswarm:loaded");
    }
}
