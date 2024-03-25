package org.matswuuu;


import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.abilities.TokenManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.mob.enemy.field.FieldMobManager;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.shop.Shop;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val worldsManager = new WorldsManager();
        val entityManager = new EntityManagerImpl(worldsManager);
        val beeManager = new BeeManager(worldsManager, entityManager);
        val fieldMobManager = new FieldMobManager(worldsManager, entityManager, beeManager);

        new StructureManager(worldsManager);
        new TokenManager(entityManager, beeManager);

        val inventoryManager = new InventoryManager();

        new BindManager(inventoryManager);
        new SlotManager(inventoryManager);

        new HealthBar();
        new Statics();
        new EffectsManager();
        new ClickManager();
        new FieldBoost();
        new AmuletConfirmation();

        ModTransfer.registerChannel("bss:shop_open", Shop::new);
        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        new ModTransfer().send("bss:loaded");
    }
}
