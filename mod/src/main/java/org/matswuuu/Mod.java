package org.matswuuu;


import dev.xdark.clientapi.render.OverlayRenderer;
import gg.cristalix.particle.system.ParticleSystem;
import lombok.val;
import org.matswuuu.amulet.AmuletManager;
import org.matswuuu.antchallenge.AntChallengeManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.badges.BadgeElement;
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
import org.matswuuu.worlditem.TokenManager;
import ru.cristalix.clientapi.JavaMod;

import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;

public class Mod extends JavaMod {
    @Override
    public void onLoad() {}

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        val tokenManager = new TokenManager();
        val worldsManager = new WorldsManager();
        val beeManager = new BeeManager(worldsManager);
        val enemyMobManager = new EnemyMobManager(beeManager);
        new FieldMobManager(worldsManager, beeManager, enemyMobManager);
        new AntChallengeManager(beeManager, enemyMobManager);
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
        Overlay.add(new BadgeElement("123", "123", new ArrayList<Integer>(){{
            add(1);
            add(2);
            add(3);
            add(4);
            add(5);
        }}));
        ModTransfer.registerChannel("bss:shop_open", Shop::new);
        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        new ModTransfer().send("bss:loaded");
    }
}
