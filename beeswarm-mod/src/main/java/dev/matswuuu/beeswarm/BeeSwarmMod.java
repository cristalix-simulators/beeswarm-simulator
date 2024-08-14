package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.bytebuf.handlers.entity.*;
import dev.matswuuu.beeswarm.bytebuf.handlers.hud.PassiveAbilityReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.bytebuf.handlers.screen.*;
import dev.matswuuu.beeswarm.bytebuf.handlers.slot.HiveSlotReader;
import dev.matswuuu.beeswarm.entity.EntityManager;
import dev.matswuuu.beeswarm.entity.amulet.AmuletManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge.AntChallengeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.RogueViciousBeeManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.SpikeCircle;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.field.FieldMobManager;
import dev.matswuuu.beeswarm.entity.mob.publicmob.firefly.FireflyManager;
import dev.matswuuu.beeswarm.entity.token.TokenManager;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.screen.shop.Screen;
import dev.matswuuu.beeswarm.screen.shop.ShopScreen;
import dev.matswuuu.beeswarm.settings.HideManager;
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
import dev.matswuuu.beeswarm.screen.slot.HiveSlotMenuManager;
import dev.matswuuu.beeswarm.screen.stats.StatsManager;
import dev.matswuuu.beeswarm.screen.world.WorldScreenManager;
import dev.matswuuu.beeswarm.particle.field.FieldBoostManager;
import dev.matswuuu.beeswarm.particle.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.shop.base.ShopManager;
import dev.matswuuu.beeswarm.shop.singleshop.SingleShopManager;
import dev.matswuuu.beeswarm.structure.WorldManager;
import dev.matswuuu.beeswarm.structure.blender.BlenderManager;
import dev.matswuuu.beeswarm.utils.Triple;
import dev.matswuuu.beeswarm.utils.notification.NotificationManager;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.matswuuu.sprukkit.mod.util.FileUtil;
import dev.xdark.clientapi.block.Block;
import dev.xdark.clientapi.block.handler.BlockPlacedHandler;
import dev.xdark.clientapi.block.handler.BlockPlacementCheckHandler;
import dev.xdark.clientapi.block.handler.BlockStateCreator;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.entity.*;
import dev.xdark.clientapi.event.network.PacketReceive;
import dev.xdark.clientapi.event.network.PluginMessage;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.realm.RealmInfo;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import org.lwjgl.opengl.GL11;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

public class BeeSwarmMod extends AbstractSprukkitMod {

    @Override
    public void asyncOnLoad() {
        super.asyncOnLoad();
        registerBinds();

        val renderEngine = Enginex.getClientApi().renderEngine();
        val minecraft = Enginex.getMinecraft();
        try {
            val image = ImageIO.read(FileUtil.load("", Paths.get("cache/sprukkit/textures/"), "shop"));
            val texture = renderEngine.newImageTexture(image, false, false);
            minecraft.execute(() ->
                    renderEngine.loadTexture(ResourceLocation.of("shop"), texture));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            val image = ImageIO.read(FileUtil.load("", Paths.get("cache/sprukkit/textures/"), "shop_sign"));
            val texture = renderEngine.newImageTexture(image, false, false);
            minecraft.execute(() ->
                    renderEngine.loadTexture(ResourceLocation.of("shop_sign"), texture));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//        Enginex.registerEvent(ChatSend.class, event -> new Screen().open());

//        Enginex.registerEvent(ChatSend.class, event -> {
//            new AmuletConfirmationScreen().open();
//        });

        Enginex.registerEvent(EntitySpawn.class, event -> {
            System.out.println(event.getEntity().getName());
        });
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
                new BadgeReader(),
                new QuestReader(),
                new BeeSlotScreenReader(),
                new EmptySlotScreenReader(),
                new HiveSlotReader(),
                new DonateGroupReader()
        );
    }

    @Override
    protected void registerManagers(ManagerInjector managerInjector) {
        managerInjector.register(
                new CancellableRenderManager(),
                new WorldManager(),
                new BadgeManager(),
                new QuestManager(),
                new DonateScreenManager(),
                new BeeGlossaryManager(),
                new ItemManager(),
                new AmuletManager(),
                new ShopManager(),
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
        managerInjector.register(new InventoryScreenManager(managerInjector.get(ItemManager.class)));
        managerInjector.register(new HiveSlotMenuManager(managerInjector.get(ItemManager.class)));
        managerInjector.register(new BeeManager(managerInjector.get(HiveSlotManager.class)));
        managerInjector.register(new EnemyMobManager(managerInjector.get(EntityManager.class), managerInjector.get(BeeManager.class)));
        managerInjector.register(new BottomRightManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new HotBarManager(managerInjector.get(BindManager.class)));
        managerInjector.register(new EventMobManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new SprinklerManager(managerInjector.get(WorldManager.class)));
        managerInjector.register(new AbilityManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new ImpaleManager(managerInjector.get(BeeManager.class)));
        managerInjector.register(new TokenLinkManager(managerInjector.get(EntityManager.class)));
        managerInjector.register(new RogueViciousBeeManager(managerInjector.get(WorldManager.class)));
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
