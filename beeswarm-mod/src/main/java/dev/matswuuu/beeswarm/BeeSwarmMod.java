package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.bytebuf.handlers.entity.*;
import dev.matswuuu.beeswarm.bytebuf.handlers.hud.PassiveAbilityReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.menu.AmuletConfirmationScreenReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.menu.BadgeReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.menu.QuestReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.menu.BeeSlotScreenReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.menu.EmptySlotScreenReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.slot.HiveSlotReader;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.EntityUtil;
import dev.matswuuu.beeswarm.entity.amulet.AmuletManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge.AntChallengeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.field.FieldMobManager;
import dev.matswuuu.beeswarm.entity.mob.publicmob.firefly.FireflyManager;
import dev.matswuuu.beeswarm.entity.token.TokenManager;
import dev.matswuuu.beeswarm.hide.HideManager;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityManager;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStormManager;
import dev.matswuuu.beeswarm.hive.bee.ability.impale.ImpaleManager;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLinkManager;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotManager;
import dev.matswuuu.beeswarm.hud.bind.Bind;
import dev.matswuuu.beeswarm.hud.bind.BindManager;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.hud.effects.EffectsManager;
import dev.matswuuu.beeswarm.hud.healthbar.HealthBarManager;
import dev.matswuuu.beeswarm.hud.passiveabilities.PassiveAbilitiesManager;
import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.input.mouse.MouseManager;
import dev.matswuuu.beeswarm.screen.badge.BadgeManager;
import dev.matswuuu.beeswarm.screen.donate.InvoiceManager;
import dev.matswuuu.beeswarm.screen.glossary.bee.BeeGlossaryManager;
import dev.matswuuu.beeswarm.screen.inventory.InventoryManager;
import dev.matswuuu.beeswarm.screen.quest.QuestManager;
import dev.matswuuu.beeswarm.screen.slot.HiveSlotMenuManager;
import dev.matswuuu.beeswarm.screen.stats.StatsManager;
import dev.matswuuu.beeswarm.screen.world.WorldSelectionManager;
import dev.matswuuu.beeswarm.particle.field.FieldBoostManager;
import dev.matswuuu.beeswarm.particle.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.shop.base.ShopManager;
import dev.matswuuu.beeswarm.shop.singleshop.SingleShopManager;
import dev.matswuuu.beeswarm.structure.WorldManager;
import dev.matswuuu.beeswarm.structure.blender.BlenderManager;
import dev.matswuuu.beeswarm.utils.AxisAlignedBBDrawer;
import dev.matswuuu.beeswarm.utils.notification.NotificationManager;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityItem;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        super.asyncOnLoad();
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
        registerBinds();
    }

    @Override
    protected void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(
                new AbilityReader(),
                new BeeReader(),
                new EventMobReader(),
                new FieldMobReader(),
                new FireflyReader(),
                new LawnmowerReader(),
                new TokenReader(),
                new PassiveAbilityReader(),
                new InventoryItemReader(),
                new AmuletConfirmationScreenReader(),
                new BadgeReader(),
                new QuestReader(),
                new BeeSlotScreenReader(),
                new EmptySlotScreenReader(),
                new HiveSlotReader()
        );
    }

    @Override
    protected void registerManagers(ManagerInjector managerInjector) {
        managerInjector.register(
                new WorldManager(),
                new BadgeManager(),
                new QuestManager(),
                new InvoiceManager(),
                new BeeGlossaryManager(),
                new InventoryManager(),
                new AmuletManager(),
                new ShopManager(),
                new EffectsManager(),
                new PassiveAbilitiesManager(),
                new MouseManager(),
                new FieldBoostManager(),
                new BlenderManager(),
                new TopBarManager(),
                new NotificationManager(),
                new WorldSelectionManager(),
                new HealthBarManager(),
                new StatsManager(),
                new TokenManager(),
                new SingleShopManager(),
                new BindManager(),
                new FieldMobManager(),
                new AntChallengeManager(),
                new BeamStormManager(),
                new FireflyManager(),
                new HideManager(),
                new HiveSlotManager()
        );

        managerInjector.register(new EntityManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new HiveSlotMenuManager(managerInjector.get(InventoryManager.class)));
        managerInjector.register(new BeeManager(managerInjector.get(HiveSlotManager.class)));
        managerInjector.register(new EnemyMobManager(managerInjector.get(EntityManager.class), managerInjector.get(BeeManager.class)));
        managerInjector.register(new BottomRightManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new HotBarManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new EventMobManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new SprinklerManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new AbilityManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new ImpaleManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new TokenLinkManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new RogueViciousBeeManager(managerInjector.get(WorldManager.class), managerInjector.get(EntityManager.class)));
    }

    private void registerBinds() {
        managerInjector.get(BindManager.class)
                .register(managerInjector.getAll(Bind.class));
        managerInjector.get(HotBarManager.class)
                .register(managerInjector.getAll(HotBarBind.class));
        managerInjector.get(BottomRightManager.class)
                .register(managerInjector.getAll(BottomRightBind.class));
    }

}
