package org.matswuuu;


import gg.cristalix.particle.system.ParticleSystem;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.amulet.AmuletManager;
import org.matswuuu.entity.antchallenge.AntChallengeManager;
import org.matswuuu.entity.cloud.CloudManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.BindManager;
import org.matswuuu.hud.ClickManager;
import org.matswuuu.hud.HealthBar;
import org.matswuuu.hud.Statics;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.stats.StatsManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.entity.mob.enemy.field.FieldMobManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.shop.Shop;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import org.matswuuu.entity.token.TokenManager;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.util.ModTransfer;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        new TokenManager();
        val worldsManager = new WorldsManager();
        val beeManager = new BeeManager(worldsManager);
        val enemyMobManager = new EnemyMobManager(beeManager);
        val entityManager = new EntityManager(worldsManager);
        new FieldMobManager(worldsManager, entityManager, beeManager, enemyMobManager);
        new AntChallengeManager(beeManager, enemyMobManager);
        new AmuletManager(worldsManager);
        val statsManager = new StatsManager();
        val inventoryManager = new InventoryManager(statsManager);
        val structureManager = new StructureManager(worldsManager);
        new BindManager(inventoryManager, structureManager);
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
