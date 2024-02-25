package org.matswuuu;


import dev.xdark.clientapi.block.Block;
import dev.xdark.clientapi.block.state.BlockState;
import dev.xdark.clientapi.event.render.RenderTickPre;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.val;
import org.matswuuu.blender.Blender;
import org.matswuuu.blender.BlenderCraft;
import org.matswuuu.blender.BlenderStart;
import org.matswuuu.hive.bee.BeeEntity;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.token.mark.MarkManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.Effects;
import org.matswuuu.particle.FieldBoost;
import org.matswuuu.particle.Particle;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.util.ModTransfer;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        HealthBar.initialize();
        Statics.initialize();
        BindManager.initialize();
        ClickManager.initialize();
        SlotManager.initialize();
        BeeManager.initialize();
        Blender.initialize();
        FieldBoost.initialize();
      //  MarkManager.initialize();

        ParticleSystem.initialize();

        ModTransfer.registerChannel("beeswarm:create_slot", SlotManager::createSlot);
        ModTransfer.registerChannel("bss:slot_control", SlotManager::control);
        ModTransfer.registerChannel("beeswarm:open_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("beeswarm:empty_slot", SlotManager::emptySlot);

        ModTransfer.registerChannel("beeswarm:update_honey", Statics::updateHoney);
        ModTransfer.registerChannel("beeswarm:update_pollen", Statics::updatePollen);
        ModTransfer.registerChannel("beeswarm:update_stats", Statics::updateStats);

        ModTransfer.registerChannel("beeswarm:update_cd", ClickManager::updateCooldown);

        ModTransfer.registerChannel("beeswarm:create_bee", BeeEntity::new);
        ModTransfer.registerChannel("beeswarm:create_t", BeeManager::createToken);
       // ModTransfer.registerChannel("beeswarm:update_bee", BeeManager::updateBee);
        ModTransfer.registerChannel("beeswarm:convert", BeeManager::setConverting);

        ModTransfer.registerChannel("beeswarm:shop_open", Shop::new);

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);
        ModTransfer.registerChannel("bss:blender_control", Blender::control);

        ModTransfer.registerChannel("beeswarm:particle_s", Particle::spawnParticle);

        ModTransfer.registerChannel("beeswarm:add_effect", Effects::addEffect);
        ModTransfer.registerChannel("beeswarm:rem_effect", Effects::removeEffect);

        ModTransfer.registerChannel("beeswarm:create_mark", MarkManager::createMark);

        ModTransfer.registerChannel("beeswarm:inventory", Inventory::new);

        ModTransfer.registerChannel("bss:field_boost_add", FieldBoost::add);
        ModTransfer.registerChannel("bss:field_boost_rem", FieldBoost::remove);

        new ModTransfer().send("beeswarm:loaded");
    }
}
