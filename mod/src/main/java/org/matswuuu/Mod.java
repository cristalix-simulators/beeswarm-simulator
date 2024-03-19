package org.matswuuu;


import dev.xdark.clientapi.entity.EntityProvider;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.token.mark.MarkManager;
import org.matswuuu.hive.convertplace.PlaceManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.InventoryScreen;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.particle.Particle;
import org.matswuuu.shop.Shop;
import org.matswuuu.utils.Utils;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        // todo: remove later
        Enginex.getTextureManager().loadTextureFromUrl(
                "https://storage.c7x.dev/falmer/test_ui/image0.png",
                "textures/test_ui/image0.png",
                "c891ae3deae19b95e50ad0200341ccd2b131d47b"
        );


        val inventoryManager = new InventoryManager();

        new HealthBar();
        new Statics();
        new EffectsManager();

        new BindManager(inventoryManager);
        new ClickManager();

        new StructureManager();
        new EntityManagerImpl();
        new FieldBoost();
        new PlaceManager();
        new SlotManager(inventoryManager);

        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        val entity = ep.newEntity(EntityProvider.ZOMBIE, world);
        entity.teleport(0, 101, 0);

        world.spawnEntity(entity);

//        SlotManager.initialize();
//        BeeManager.initialize();
      //  MarkManager.initialize();

        ParticleSystem.initialize();

        new AmuletConfirmation();

//        ModTransfer.registerChannel("bss:create_bee", BeeEntity::new);
//        ModTransfer.registerChannel("bss:create_t", BeeManager::createToken);
//       // ModTransfer.registerChannel("bss:update_bee", BeeManager::updateBee);
//        ModTransfer.registerChannel("bss:convert", BeeManager::setConverting);

        ModTransfer.registerChannel("bss:shop_open", Shop::new);

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        ModTransfer.registerChannel("bss:particle_s", Particle::spawnParticle);

        ModTransfer.registerChannel("bss:create_mark", MarkManager::createMark);

        new ModTransfer().send("bss:loaded");
    }
}
