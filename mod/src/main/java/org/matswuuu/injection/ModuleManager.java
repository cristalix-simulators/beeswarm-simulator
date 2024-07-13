package org.matswuuu.injection;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.BeeSwarmMod;
import org.matswuuu.badge.BadgeManager;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.amulet.AmuletManager;
import org.matswuuu.entity.cloud.CloudManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.entity.mob.enemy.antchallenge.AntChallengeManager;
import org.matswuuu.entity.mob.enemy.area.event.EventMobManager;
import org.matswuuu.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBeeManager;
import org.matswuuu.entity.mob.enemy.area.field.FieldMobManager;
import org.matswuuu.entity.mob.publicmob.firefly.FireflyManager;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.glossary.bee.BeeGlossaryManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.ability.AbilityManager;
import org.matswuuu.hive.bee.ability.beamstorm.BeamStormManager;
import org.matswuuu.hive.bee.ability.impale.ImpaleManager;
import org.matswuuu.hive.bee.ability.tokenlink.TokenLinkManager;
import org.matswuuu.hive.slot.SlotManager;
import org.matswuuu.hud.HealthBarManager;
import org.matswuuu.hud.overlay.HudManager;
import org.matswuuu.hud.OverlayManager;
import org.matswuuu.entity.amulet.AmuletConfirmation;
import org.matswuuu.bind.BindManager;
import org.matswuuu.hud.effects.EffectsManager;
import org.matswuuu.hud.passiveabilities.PassiveAbilitiesManager;
import org.matswuuu.hud.stats.StatsManager;
import org.matswuuu.hud.world.WorldSelectionManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.invoice.InvoiceManager;
import org.matswuuu.mouse.MouseManager;
import org.matswuuu.particle.field.FieldBoostManager;
import org.matswuuu.particle.sprinkler.SprinklerManager;
import org.matswuuu.quest.QuestManager;
import org.matswuuu.shop.base.ShopManager;
import org.matswuuu.shop.singleshop.SingleShopManager;
import org.matswuuu.structure.WorldsManager;
import org.matswuuu.structure.blender.BlenderManager;
import org.matswuuu.utils.notification.NotificationManager;
import ru.cristalix.enginex.Enginex;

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
