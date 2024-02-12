package org.matswuuu;


import dev.xdark.clientapi.opengl.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Sphere;
import org.matswuuu.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;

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
