package org.matswuuu;


import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.amulet.AmuletManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.hud.selection.Selection;
import org.matswuuu.inventory.Inventory;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.hive.bee.BeeEntity;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.token.mark.MarkManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.particle.Particle;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.LinkedList;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        new HealthBar();
        new Statics();
        new BindManager();
        new StructureManager();
        new AmuletManager();
        new ClickManager();
        new EffectsManager();
        new FieldBoost();

        SlotManager.initialize();
        BeeManager.initialize();
      //  MarkManager.initialize();

        ParticleSystem.initialize();

        new AmuletConfirmation();

        ModTransfer.registerChannel("bss:create_slot", SlotManager::createSlot);
        ModTransfer.registerChannel("bss:slot_control", SlotManager::control);
        ModTransfer.registerChannel("bss:open_slot", SlotManager::openSlot);
        ModTransfer.registerChannel("bss:empty_slot", SlotManager::emptySlot);

        ModTransfer.registerChannel("bss:create_bee", BeeEntity::new);
        ModTransfer.registerChannel("bss:create_t", BeeManager::createToken);
       // ModTransfer.registerChannel("bss:update_bee", BeeManager::updateBee);
        ModTransfer.registerChannel("bss:convert", BeeManager::setConverting);

        ModTransfer.registerChannel("bss:shop_open", Shop::new);

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        ModTransfer.registerChannel("bss:particle_s", Particle::spawnParticle);

        ModTransfer.registerChannel("bss:create_mark", MarkManager::createMark);

        ModTransfer.registerChannel("bss:inventory_open",
                data -> new Inventory(data).open());

        new ModTransfer().send("bss:loaded");
    }
}
