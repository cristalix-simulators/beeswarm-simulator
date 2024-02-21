package org.matswuuu;


import dev.xdark.clientapi.event.input.KeyPress;
import org.checkerframework.checker.units.qual.Length;
import org.matswuuu.hive.bee.BeeEntity;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.token.mark.MarkManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.Effects;
import org.matswuuu.particle.Particle;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        HealthBar.initialize();
        Statics.initialize();
        Bind.initialize();
        ClickManager.initialize();
        SlotManager.initialize();
        BeeManager.initialize();
      //  MarkManager.initialize();

        ModTransfer.registerChannel("beeswarm:create_slot", SlotManager::createSlot);
        ModTransfer.registerChannel("beeswarm:show_all", SlotManager::showAll);
        ModTransfer.registerChannel("beeswarm:hide_all", SlotManager::hideAll);
        ModTransfer.registerChannel("beeswarm:open_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:empty_slot", SlotManager::emptySlot);

        ModTransfer.registerChannel("beeswarm:update_honey", Statics::updateHoney);
        ModTransfer.registerChannel("beeswarm:update_pollen", Statics::updatePollen);

        ModTransfer.registerChannel("beeswarm:update_cd", ClickManager::updateCooldown);

        ModTransfer.registerChannel("beeswarm:create_bee", BeeEntity::new);
        ModTransfer.registerChannel("beeswarm:create_t", BeeManager::createToken);
       // ModTransfer.registerChannel("beeswarm:update_bee", BeeManager::updateBee);
        ModTransfer.registerChannel("beeswarm:convert", BeeManager::setConverting);

        ModTransfer.registerChannel("beeswarm:shop_open", Shop::new);

        ModTransfer.registerChannel("beeswarm:particle_s", Particle::spawnParticle);

        ModTransfer.registerChannel("beeswarm:add_effect", Effects::addEffect);

        ModTransfer.registerChannel("beeswarm:create_mark", MarkManager::createMark);

        new ModTransfer().send("beeswarm:loaded");
    }
}
