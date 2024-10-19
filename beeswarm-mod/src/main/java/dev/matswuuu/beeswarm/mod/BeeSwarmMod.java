package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.BeeReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.FireflyReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.enemy.*;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.*;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.AbilityReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.hud.PassiveAbilityReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.shop.LargeShopReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.shop.SmallShopReader;
import dev.matswuuu.beeswarm.mod.configuration.ConfigurationManager;
import dev.matswuuu.beeswarm.mod.entity.EntityManager;
import dev.matswuuu.beeswarm.mod.entity.ServerSideEntityManager;
import dev.matswuuu.beeswarm.mod.entity.amulet.AmuletManager;
import dev.matswuuu.beeswarm.mod.entity.gumdrop.GumdropManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.antchallenge.AntChallengeManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.event.EventMobManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.event.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.area.AreaMobManager;
import dev.matswuuu.beeswarm.mod.entity.mob.publicmob.firefly.FireflyManager;
import dev.matswuuu.beeswarm.mod.entity.token.TokenManager;
import dev.matswuuu.beeswarm.mod.hud.cursor.CursorMessageManager;
import dev.matswuuu.beeswarm.mod.hud.hide.HideManager;
import dev.matswuuu.beeswarm.mod.nametag.NameTagManager;
import dev.matswuuu.beeswarm.mod.nametag.PlayerNameTagManager;
import dev.matswuuu.beeswarm.mod.screen.amulet.AmuletConfirmationScreenManager;
import dev.matswuuu.beeswarm.mod.screen.blender.BlenderScreenManager;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopService;
import dev.matswuuu.beeswarm.mod.screen.shop.large.LargeShopScreenManager;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShopScreenManager;
import dev.matswuuu.beeswarm.mod.hive.bee.BeeManager;
import dev.matswuuu.beeswarm.mod.hive.bee.ability.AbilityManager;
import dev.matswuuu.beeswarm.mod.hive.bee.ability.beamstorm.BeamStormManager;
import dev.matswuuu.beeswarm.mod.hive.bee.ability.impale.ImpaleManager;
import dev.matswuuu.beeswarm.mod.hive.bee.ability.tokenlink.TokenLinkManager;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotManager;
import dev.matswuuu.beeswarm.mod.hud.CancellableRenderManager;
import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarManager;
import dev.matswuuu.beeswarm.mod.hud.bind.bottomright.BottomRightManager;
import dev.matswuuu.beeswarm.mod.hud.effects.EffectsManager;
import dev.matswuuu.beeswarm.mod.hud.healthbar.HealthBarManager;
import dev.matswuuu.beeswarm.mod.hud.passiveabilities.PassiveAbilitiesManager;
import dev.matswuuu.beeswarm.mod.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.mod.input.mouse.MouseManager;
import dev.matswuuu.beeswarm.mod.screen.badge.BadgeManager;
import dev.matswuuu.beeswarm.mod.screen.donate.DonateScreenManager;
import dev.matswuuu.beeswarm.mod.screen.glossary.bee.GlossaryBeeManager;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.beeswarm.mod.screen.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.mod.screen.quest.QuestManager;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreenManager;
import dev.matswuuu.beeswarm.mod.screen.stats.StatsManager;
import dev.matswuuu.beeswarm.mod.screen.world.WorldScreenManager;
import dev.matswuuu.beeswarm.mod.particle.field.FieldBoostManager;
import dev.matswuuu.beeswarm.mod.particle.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.mod.world.WorldManager;
import dev.matswuuu.beeswarm.mod.hud.notification.NotificationManager;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.resource.ResourceLoader;
import dev.matswuuu.sprukkit.mod.resource.sound.SoundManager;
import dev.matswuuu.sprukkit.mod.resource.texture.TextureManager;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        super.asyncOnLoad();
        registerBinds();
        lateInit();

        beanInjector.get(ResourceLoader.class).loadFromResources();
    }

    @Override
    protected void registerBeans(BeanInjector beanInjector) {
        beanInjector.register(new ResourceLoader());
        beanInjector.register(new TextureManager());
        beanInjector.register(new SoundManager());

        beanInjector.register(new PlayerNameTagManager());
        beanInjector.register(new ConfigurationManager());
        beanInjector.register(new CancellableRenderManager());
        beanInjector.register(new NameTagManager());
        beanInjector.register(new WorldManager());
        beanInjector.register(new BadgeManager());
        beanInjector.register(new QuestManager());
        beanInjector.register(new DonateScreenManager());
        beanInjector.register(new GlossaryBeeManager());
        beanInjector.register(new ItemManager());
        beanInjector.register(new AmuletManager());
        beanInjector.register(new EffectsManager());
        beanInjector.register(new PassiveAbilitiesManager());
        beanInjector.register(new MouseManager());
        beanInjector.register(new FieldBoostManager());
        beanInjector.register(new TopBarManager());
        beanInjector.register(new NotificationManager());
        beanInjector.register(new WorldScreenManager());
        beanInjector.register(new HealthBarManager());
        beanInjector.register(new StatsManager());
        beanInjector.register(new TokenManager());
        beanInjector.register(new BindManager());
        beanInjector.register(new BeamStormManager());
        beanInjector.register(new FireflyManager());
        beanInjector.register(new HiveSlotManager());
        beanInjector.register(new AmuletConfirmationScreenManager());
        beanInjector.register(new BlenderScreenManager());
        beanInjector.register(new InventoryScreenManager());
        beanInjector.register(new HiveSlotScreenManager());
        beanInjector.register(new GumdropManager());
        beanInjector.register(new CursorMessageManager());

        beanInjector.register(new HideManager(beanInjector.get(ConfigurationManager.class)));
        beanInjector.register(new EntityManager(beanInjector.get(WorldManager.class)));
        beanInjector.register(new BeeManager(beanInjector.get(HiveSlotManager.class)));
        beanInjector.register(new ServerSideEntityManager(beanInjector.get(EntityManager.class)));
        beanInjector.register(new EnemyMobManager(beanInjector.get(BeeManager.class)));
        beanInjector.register(new AreaMobManager(beanInjector.get(BeeManager.class)));
        beanInjector.register(new EventMobManager(beanInjector.get(EntityManager.class), beanInjector.get(BeeManager.class)));
        beanInjector.register(new BottomRightManager(beanInjector.get(BindManager.class)));
        beanInjector.register(new HotBarManager(beanInjector.get(BindManager.class)));
        beanInjector.register(new SprinklerManager(beanInjector.get(WorldManager.class)));
        beanInjector.register(new AbilityManager(beanInjector.get(BeeManager.class)));
        beanInjector.register(new ImpaleManager(beanInjector.get(BeeManager.class)));
        beanInjector.register(new TokenLinkManager(beanInjector.get(EntityManager.class)));
        beanInjector.register(new RogueViciousBeeManager(beanInjector.get(WorldManager.class)));
        beanInjector.register(new AntChallengeManager(beanInjector.get(BeeManager.class)));
        beanInjector.register(new ShopService(beanInjector.get(TopBarManager.class)));
        beanInjector.register(new LargeShopScreenManager(beanInjector.get(ShopService.class)));
        beanInjector.register(new SmallShopScreenManager(beanInjector.get(TopBarManager.class), beanInjector.get(ShopService.class)));
    }

    private void registerBinds() {
        beanInjector.get(BindManager.class)
                .register(beanInjector.getAll(Bind.class));
        beanInjector.get(HotBarManager.class)
                .register(beanInjector.getAll(HotBarBind.class));
        beanInjector.get(BottomRightManager.class)
                .register(beanInjector.getAll(BottomRightBind.class));
    }

    private void lateInit() {
        beanInjector.get(ByteBufHandlerService.class).registerHandlers(
                new BeeSlotScreenReader(beanInjector.get(HiveSlotScreenManager.class)),

                new AreaMobReader(beanInjector.get(WorldManager.class)),
                new EventMobReader(beanInjector.get(WorldManager.class)),
                new AntReader(beanInjector.get(WorldManager.class)),
                new LawnmowerReader(beanInjector.get(WorldManager.class))
        );
    }

}
