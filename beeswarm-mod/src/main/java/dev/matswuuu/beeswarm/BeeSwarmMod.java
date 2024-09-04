package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.bytebuf.handlers.entity.*;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.enemy.AntReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.enemy.AreaMobReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.enemy.EventMobReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.enemy.LawnmowerReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.token.AbilityReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.hud.PassiveAbilityReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.screen.*;
import dev.matswuuu.beeswarm.bytebuf.handlers.entity.slot.HiveSlotReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.screen.shop.LargeShopReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.screen.shop.SmallShopReader;
import dev.matswuuu.beeswarm.configuration.ConfigurationManager;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.ServerSideEntityManager;
import dev.matswuuu.beeswarm.entity.amulet.AmuletManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge.AntChallengeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMobManager;
import dev.matswuuu.beeswarm.entity.mob.publicmob.firefly.FireflyManager;
import dev.matswuuu.beeswarm.entity.token.TokenManager;
import dev.matswuuu.beeswarm.hud.hide.HideManager;
import dev.matswuuu.beeswarm.nametag.NameTagManager;
import dev.matswuuu.beeswarm.screen.amulet.AmuletConfirmationScreenManager;
import dev.matswuuu.beeswarm.screen.blender.BlenderScreenManager;
import dev.matswuuu.beeswarm.screen.shop.ShopService;
import dev.matswuuu.beeswarm.screen.shop.large.LargeShopScreenManager;
import dev.matswuuu.beeswarm.screen.shop.small.SmallShopScreenManager;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.beeswarm.hive.bee.ability.AbilityManager;
import dev.matswuuu.beeswarm.hive.bee.ability.beamstorm.BeamStormManager;
import dev.matswuuu.beeswarm.hive.bee.ability.impale.ImpaleManager;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLinkManager;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotManager;
import dev.matswuuu.beeswarm.hud.CancellableRenderManager;
import dev.matswuuu.beeswarm.input.bind.Bind;
import dev.matswuuu.beeswarm.input.bind.BindManager;
import dev.matswuuu.beeswarm.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.hud.bind.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.hud.effects.EffectsManager;
import dev.matswuuu.beeswarm.hud.healthbar.HealthBarManager;
import dev.matswuuu.beeswarm.hud.passiveabilities.PassiveAbilitiesManager;
import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.input.mouse.MouseManager;
import dev.matswuuu.beeswarm.screen.badge.BadgeManager;
import dev.matswuuu.beeswarm.screen.donate.DonateScreenManager;
import dev.matswuuu.beeswarm.screen.glossary.bee.BeeGlossaryManager;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.beeswarm.screen.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.screen.quest.QuestManager;
import dev.matswuuu.beeswarm.screen.shop.small.VerticalScalableScroll;
import dev.matswuuu.beeswarm.screen.slot.HiveSlotScreenManager;
import dev.matswuuu.beeswarm.screen.stats.StatsManager;
import dev.matswuuu.beeswarm.screen.world.WorldScreenManager;
import dev.matswuuu.beeswarm.particle.field.FieldBoostManager;
import dev.matswuuu.beeswarm.particle.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.world.WorldManager;
import dev.matswuuu.beeswarm.structure.blender.BlenderManager;
import dev.matswuuu.beeswarm.utils.notification.NotificationManager;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        super.asyncOnLoad();
        registerBinds();
        postRegister();

        val a = new CarvedRectangle()
                .setSize(new V3(400, 400))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(new VerticalScalableScroll(CollectionUtils.listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)).setOriginAndAlign(Relative.CENTER).setSize(new V3(150, 150)));

        Enginex.registerEvent(ChatSend.class, event -> {
            new GuiScreen().addChild(a).open();
        });
    }

    @Override
    protected void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(
                new AbilityReader(),
                new BeeReader(),
                new FireflyReader(),
                new TokenReader(),
                new PassiveAbilityReader(),
                new InventoryItemReader(),
                new BadgeReader(),
                new QuestReader(),
                new HiveSlotReader(),
                new DonateGroupReader(),
                new LargeShopReader(),
                new SmallShopReader(),
                new BlenderItemReader(),
                new AmuletConfirmationScreenReader()
        );
    }

    @Override
    protected void registerManagers(ManagerInjector managerInjector) {
        managerInjector.register(
                new ConfigurationManager(),
                new CancellableRenderManager(),
                new NameTagManager(),
                new WorldManager(),
                new BadgeManager(),
                new QuestManager(),
                new DonateScreenManager(),
                new BeeGlossaryManager(),
                new ItemManager(),
                new AmuletManager(),
                new EffectsManager(),
                new PassiveAbilitiesManager(),
                new MouseManager(),
                new FieldBoostManager(),
                new BlenderManager(),
                new TopBarManager(),
                new NotificationManager(),
                new WorldScreenManager(),
                new HealthBarManager(),
                new StatsManager(),
                new TokenManager(),
                new BindManager(),
                new BeamStormManager(),
                new FireflyManager(),
                new HiveSlotManager(),
                new AmuletConfirmationScreenManager()
        );

        managerInjector.register(new HideManager(managerInjector.get(ConfigurationManager.class)));
        managerInjector.register(new EntityManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new InventoryScreenManager(managerInjector.get(ItemManager.class)));
        managerInjector.register(new HiveSlotScreenManager(managerInjector.get(ItemManager.class)));
        managerInjector.register(new BeeManager(managerInjector.get(HiveSlotManager.class)));
        managerInjector.register(new ServerSideEntityManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new EnemyMobManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new AreaMobManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new EventMobManager(managerInjector.get(EntityManager.class), managerInjector.get(BeeManager.class)));
        managerInjector.register(new BottomRightManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new HotBarManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new SprinklerManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new AbilityManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new ImpaleManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new TokenLinkManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new RogueViciousBeeManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new AntChallengeManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new ShopService(managerInjector.get(ItemManager.class), managerInjector.get(TopBarManager.class)));
        managerInjector.register(new LargeShopScreenManager(managerInjector.get(ShopService.class)));
        managerInjector.register(new SmallShopScreenManager(managerInjector.get(ShopService.class)));
        managerInjector.register(new BlenderScreenManager(managerInjector.get(ItemManager.class)));
    }

    private void registerBinds() {
        managerInjector.get(BindManager.class)
                .register(managerInjector.getAll(Bind.class));
        managerInjector.get(HotBarManager.class)
                .register(managerInjector.getAll(HotBarBind.class));
        managerInjector.get(BottomRightManager.class)
                .register(managerInjector.getAll(BottomRightBind.class));
    }

    private void postRegister() {
        managerInjector.get(ByteBufHandlerService.class).registerHandlers(
                new BeeSlotScreenReader(managerInjector.get(HiveSlotScreenManager.class)),

                new AreaMobReader(managerInjector.get(WorldManager.class)),
                new EventMobReader(managerInjector.get(WorldManager.class)),
                new AntReader(managerInjector.get(WorldManager.class)),
                new LawnmowerReader(managerInjector.get(WorldManager.class))
        );
    }

}
