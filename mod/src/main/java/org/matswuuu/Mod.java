package org.matswuuu;


import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.entity.mob.enemy.antchallenge.AntChallengeManager;
import org.matswuuu.entity.mob.enemy.event.EventMobManager;
import org.matswuuu.entity.mob.enemy.field.FieldMobManager;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.ClickManager;
import org.matswuuu.hud.HealthBar;
import org.matswuuu.hud.Statics;
import org.matswuuu.hud.amulet.AmuletConfirmation;
import org.matswuuu.hud.bind.BindManager;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.inventory.stats.StatsManager;
import org.matswuuu.particle.field.FieldBoost;
import org.matswuuu.particle.sprinkler.SprinklerManager;
import org.matswuuu.shop.Shop;
import org.matswuuu.shop.ShopManager;
import org.matswuuu.shop.singleshop.SingleShopManager;
import org.matswuuu.structure.StructureManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.structure.blender.BlenderCraft;
import org.matswuuu.structure.blender.BlenderStart;
import ru.cristalix.clientapi.JavaMod;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Mod extends JavaMod {

    @Getter
    private static Mod instance;

    boolean guideEnabled;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void asyncOnLoad() {
        ParticleSystem.initialize();

        new HealthBar();
        val worldsManager = new WorldsManager();
        val statsManager = new StatsManager();
        val inventoryManager = new InventoryManager(statsManager);
        val entityManager = new EntityManager(worldsManager);
        val slotManager = new SlotManager(entityManager, inventoryManager);
        val tokenManager = new TokenManager(entityManager);
        val beeManager = new BeeManager(worldsManager, entityManager, slotManager, tokenManager);
        val enemyMobManager = new EnemyMobManager(entityManager, beeManager);
        new EventMobManager(worldsManager, enemyMobManager);
        new FieldMobManager(entityManager, enemyMobManager);
        new AntChallengeManager(entityManager, enemyMobManager);
        val structureManager = new StructureManager(worldsManager);
        new BindManager(inventoryManager, structureManager);
        new Statics();
        new EffectsManager();
        new ClickManager();
        new FieldBoost();
        new AmuletConfirmation();
        new SprinklerManager(worldsManager);
        new SingleShopManager();
        new ShopManager();

//        ParticleTextures.GLOW

        ModTransfer.registerChannel("bss:blender_start", BlenderStart::new);
        ModTransfer.registerChannel("bss:blender_craft", BlenderCraft::new);

        ModTransfer.registerChannel("bss:guide", data ->
                guideEnabled = data.readBoolean());

        new ModTransfer().send("bss:loaded");
    }

}
