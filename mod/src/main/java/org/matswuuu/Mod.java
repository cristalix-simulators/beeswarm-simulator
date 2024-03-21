package org.matswuuu;


import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.abilities.TokenManager;
import org.matswuuu.hive.bee.abilities.mark.MarkManager;
import org.matswuuu.hive.convertplace.PlaceManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.hud.*;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.particle.Particle;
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
        // todo: remove later
        Enginex.getTextureManager().loadTextureFromUrl(
                "https://storage.c7x.dev/falmer/test_ui/image0.png",
                "textures/test_ui/image0.png",
                "c891ae3deae19b95e50ad0200341ccd2b131d47b"
        );

        val worldsManager = new WorldsManager();
        val inventoryManager = new InventoryManager();
        new BindManager(inventoryManager);
        new SlotManager(inventoryManager);

        new HealthBar();
        new Statics();
        new EffectsManager();
        new ClickManager();
        new StructureManager();
        new FieldBoost();
        new PlaceManager();

        val entityManager = new EntityManagerImpl(worldsManager);
        val beeManager = new BeeManager(worldsManager, entityManager);
        val tokenManager = new TokenManager(entityManager, beeManager);



      //  MarkManager.initialize();

        ParticleSystem.initialize();

        new AmuletConfirmation();

        ModTransfer.registerChannel("bss:shop_open", Shop::new);

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);


        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        ModTransfer.registerChannel("bss:particle_s", Particle::spawnParticle);


        new ModTransfer().send("bss:loaded");
    }
}
