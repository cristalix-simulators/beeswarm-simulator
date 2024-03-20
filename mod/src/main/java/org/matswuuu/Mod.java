package org.matswuuu;


import com.google.common.reflect.ClassPath;
import dev.xdark.clientapi.entity.DataParameter;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.world.World;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.token.BeeTokenManager;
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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Ref;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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

        val worldManager = new WorldsManager();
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

        val entityManager = new EntityManagerImpl(worldManager);
        val beeManager = new BeeManager(entityManager);
        val tokenManager = new BeeTokenManager(entityManager, beeManager);



      //  MarkManager.initialize();

        ParticleSystem.initialize();

        new AmuletConfirmation();

        ModTransfer.registerChannel("bss:shop_open", Shop::new);

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);


        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        ModTransfer.registerChannel("bss:particle_s", Particle::spawnParticle);

        ModTransfer.registerChannel("bss:create_mark", MarkManager::createMark);

        new ModTransfer().send("bss:loaded");
    }
}
