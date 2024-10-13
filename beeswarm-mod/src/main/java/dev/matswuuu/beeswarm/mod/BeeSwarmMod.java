package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.BeeReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.FireflyReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.enemy.*;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.*;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.AbilityReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.hud.PassiveAbilityReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee.BeeAbilityElementReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.glossary.bee.BeeElementReader;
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
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.matswuuu.sprukkit.mod.resource.ResourceLoader;
import dev.matswuuu.sprukkit.mod.resource.sound.SoundManager;
import dev.matswuuu.sprukkit.mod.resource.texture.TextureManager;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.AbstractLayout;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        super.asyncOnLoad();
        registerBinds();
        lateInit();

        managerInjector.get(ResourceLoader.class).loadFromResources();

        Enginex.registerEvent(ChatSend.class, e -> {
//            new CursorMessageManager().send("123");
//            new CursorMessageManager().send("123");
//            new CursorMessageManager().send("123");
//            new CursorMessageManager().send("123");
//            new CursorMessageManager().send("123");
        });
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(
                new AbilityReader(),
                new BeeReader(),
                new FireflyReader(),
                new TokenReader(),
                new PassiveAbilityReader(),
                new InventoryItemReader(),
                new BadgeReader(),
                new QuestReader(),
                new DonateGroupReader(),
                new LargeShopReader(),
                new SmallShopReader(),
                new BlenderItemReader(),
                new AmuletConfirmationScreenReader(),
                new RespawnTextReader()
        );
    }

    @Override
    protected void registerManagers(ManagerInjector managerInjector) {
        managerInjector.register(new ResourceLoader());
        managerInjector.register(new TextureManager());
        managerInjector.register(new SoundManager());

        managerInjector.register(new PlayerNameTagManager());
        managerInjector.register(new ConfigurationManager());
        managerInjector.register(new CancellableRenderManager());
        managerInjector.register(new NameTagManager());
        managerInjector.register(new WorldManager());
        managerInjector.register(new BadgeManager());
        managerInjector.register(new QuestManager());
        managerInjector.register(new DonateScreenManager());
        managerInjector.register(new GlossaryBeeManager());
        managerInjector.register(new ItemManager());
        managerInjector.register(new AmuletManager());
        managerInjector.register(new EffectsManager());
        managerInjector.register(new PassiveAbilitiesManager());
        managerInjector.register(new MouseManager());
        managerInjector.register(new FieldBoostManager());
        managerInjector.register(new TopBarManager());
        managerInjector.register(new NotificationManager());
        managerInjector.register(new WorldScreenManager());
        managerInjector.register(new HealthBarManager());
        managerInjector.register(new StatsManager());
        managerInjector.register(new TokenManager());
        managerInjector.register(new BindManager());
        managerInjector.register(new BeamStormManager());
        managerInjector.register(new FireflyManager());
        managerInjector.register(new HiveSlotManager());
        managerInjector.register(new AmuletConfirmationScreenManager());
        managerInjector.register(new BlenderScreenManager());
        managerInjector.register(new InventoryScreenManager());
        managerInjector.register(new HiveSlotScreenManager());
        managerInjector.register(new GumdropManager());
        managerInjector.register(new CursorMessageManager());

        managerInjector.register(new HideManager(managerInjector.get(ConfigurationManager.class)));
        managerInjector.register(new EntityManager(managerInjector.get(WorldManager.class)));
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
        managerInjector.register(new ShopService(managerInjector.get(TopBarManager.class)));
        managerInjector.register(new LargeShopScreenManager(managerInjector.get(ShopService.class)));
        managerInjector.register(new SmallShopScreenManager(managerInjector.get(TopBarManager.class), managerInjector.get(ShopService.class)));
    }

    private void registerBinds() {
        managerInjector.get(BindManager.class)
                .register(managerInjector.getAll(Bind.class));
        managerInjector.get(HotBarManager.class)
                .register(managerInjector.getAll(HotBarBind.class));
        managerInjector.get(BottomRightManager.class)
                .register(managerInjector.getAll(BottomRightBind.class));
    }

    private void lateInit() {
        managerInjector.get(ByteBufHandlerService.class).registerHandlers(
                new BeeSlotScreenReader(managerInjector.get(HiveSlotScreenManager.class)),

                new AreaMobReader(managerInjector.get(WorldManager.class)),
                new EventMobReader(managerInjector.get(WorldManager.class)),
                new AntReader(managerInjector.get(WorldManager.class)),
                new LawnmowerReader(managerInjector.get(WorldManager.class))
        );
    }

}
