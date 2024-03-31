package org.matswuuu;


import dev.xdark.clientapi.entity.Entity;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.amulet.AmuletManager;
import org.matswuuu.antchallenge.AntChallengeManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.abilities.TokenManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.quest.QuestManager;
import org.matswuuu.inventory.stats.StatsManager;
import org.matswuuu.mob.enemy.EnemyMobManager;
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
import ru.cristalix.enginex.model.ResourceModel;
import ru.cristalix.enginex.util.ModTransfer;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val worldsManager = new WorldsManager();
        val beeManager = new BeeManager(worldsManager);
        val enemyMobManager = new EnemyMobManager(beeManager);
        val fieldMobManager = new FieldMobManager(worldsManager, beeManager, enemyMobManager);

        new AntChallengeManager(beeManager, enemyMobManager);
        new TokenManager(beeManager);
        new AmuletManager(worldsManager);

        val questManager = new QuestManager();
        val statsManager = new StatsManager();
        val inventoryManager = new InventoryManager(questManager, statsManager);

        val bindManager = new BindManager(inventoryManager);
        new SlotManager(inventoryManager);
        new StructureManager(worldsManager, bindManager);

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
