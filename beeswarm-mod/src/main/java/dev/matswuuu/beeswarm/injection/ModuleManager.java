package dev.matswuuu.beeswarm.injection;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.BeeSwarmMod;
import dev.matswuuu.sprukkit.badge.BadgeManager;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.entity.amulet.AmuletManager;
import dev.matswuuu.sprukkit.entity.cloud.CloudManager;
import dev.matswuuu.sprukkit.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.sprukkit.entity.mob.enemy.antchallenge.AntChallengeManager;
import dev.matswuuu.sprukkit.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.sprukkit.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.sprukkit.entity.mob.enemy.area.field.FieldMobManager;
import dev.matswuuu.sprukkit.entity.mob.publicmob.firefly.FireflyManager;
import dev.matswuuu.sprukkit.entity.token.TokenManager;
import dev.matswuuu.sprukkit.glossary.bee.BeeGlossaryManager;
import dev.matswuuu.sprukkit.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.hive.bee.ability.AbilityManager;
import dev.matswuuu.sprukkit.hive.bee.ability.beamstorm.BeamStormManager;
import dev.matswuuu.sprukkit.hive.bee.ability.impale.ImpaleManager;
import dev.matswuuu.sprukkit.hive.bee.ability.tokenlink.TokenLinkManager;
import dev.matswuuu.sprukkit.hive.slot.SlotManager;
import dev.matswuuu.sprukkit.hud.HealthBarManager;
import dev.matswuuu.sprukkit.input.bind.overlay.HudManager;
import dev.matswuuu.sprukkit.hud.OverlayManager;
import dev.matswuuu.sprukkit.entity.amulet.AmuletConfirmation;
import dev.matswuuu.sprukkit.input.bind.BindManager;
import dev.matswuuu.sprukkit.hud.effects.EffectsManager;
import dev.matswuuu.sprukkit.hud.passiveabilities.PassiveAbilitiesManager;
import dev.matswuuu.sprukkit.hud.stats.StatsManager;
import dev.matswuuu.sprukkit.hud.world.WorldSelectionManager;
import dev.matswuuu.sprukkit.inventory.InventoryManager;
import dev.matswuuu.sprukkit.invoice.InvoiceManager;
import dev.matswuuu.sprukkit.input.mouse.MouseManager;
import dev.matswuuu.sprukkit.particle.field.FieldBoostManager;
import dev.matswuuu.sprukkit.particle.sprinkler.SprinklerManager;
import dev.matswuuu.sprukkit.quest.QuestManager;
import dev.matswuuu.sprukkit.shop.base.ShopManager;
import dev.matswuuu.sprukkit.shop.singleshop.SingleShopManager;
import dev.matswuuu.sprukkit.structure.WorldsManager;
import dev.matswuuu.sprukkit.structure.blender.BlenderManager;
import dev.matswuuu.sprukkit.utils.notification.NotificationManager;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ModuleManager {

    Map<Class<?>, Manager> modules = new HashMap<>();
    BeeSwarmMod beeSwarm;

    public void loadModules() {
        new AmuletConfirmation();

        val worldsManager = new WorldsManager();
        val badgeManager = new BadgeManager();
        val questManager = new QuestManager();
        val invoiceManager = new InvoiceManager();
        val beeGlossary = new BeeGlossaryManager();
        val inventoryManager = new InventoryManager();
        val entityManager = new EntityManager(worldsManager);
        val tokenManager = new TokenManager(entityManager);
        val slotManager = new SlotManager(entityManager, inventoryManager);
        val beeManager = new BeeManager(worldsManager, entityManager, slotManager, tokenManager);
        val enemyMobManager = new EnemyMobManager(entityManager, beeManager);
        val singleShopManager = new SingleShopManager(worldsManager);
        val bindManager = new BindManager(inventoryManager, singleShopManager, badgeManager, questManager);
        val hudManager = new HudManager(bindManager, invoiceManager, beeGlossary);

        registerModules(
                worldsManager,
                inventoryManager,
                badgeManager,
                questManager,
                invoiceManager,
                beeGlossary,
                entityManager,
                tokenManager,
                slotManager,
                beeManager,
                enemyMobManager,
                singleShopManager,
                bindManager,
                hudManager,
                new EventMobManager(enemyMobManager),
                new FieldMobManager(enemyMobManager),
                new AntChallengeManager(entityManager, enemyMobManager),
                new SprinklerManager(worldsManager),
                new AbilityManager(entityManager, beeManager),
                new BeamStormManager(),
                new ImpaleManager(entityManager, beeManager),
                new TokenLinkManager(entityManager),
                new CloudManager(entityManager),
                new FireflyManager(entityManager),
                new RogueViciousBeeManager(worldsManager, entityManager),
                new AmuletManager(entityManager),
                new ShopManager(),
                new EffectsManager(),
                new PassiveAbilitiesManager(),
                new MouseManager(),
                new FieldBoostManager(),
                new BlenderManager(),
                new OverlayManager(),
                new NotificationManager(),
                new WorldSelectionManager(),
                new HealthBarManager(),
                new StatsManager()
        );
    }

    public void initializeModules() {
        for (val module : modules.values())
            if (module instanceof InitializableManager) ((InitializableManager) module).initialize();
    }

    public void registerModules(Manager... modules) {
        for (val module : modules)
            this.modules.put(module.getClass(), module);
    }

}
