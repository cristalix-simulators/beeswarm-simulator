package dev.matswuuu.simulator.beeswarm;

import com.google.gson.JsonObject;
import dev.matswuuu.message.JsonUtils;
import dev.matswuuu.simulator.SimulatorMod;
import dev.matswuuu.simulator.SimulatorTexture;
import dev.matswuuu.simulator.aura.Aura;
import dev.matswuuu.simulator.aura.AuraDefinition;
import dev.matswuuu.simulator.aura.AuraPage;
import dev.matswuuu.simulator.beeswarm.antpass.AntPass;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenuManager;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkZoneData;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkZoneManager;
import dev.matswuuu.simulator.beeswarm.bee.ability.electricfield.ElectricFieldRenderer;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.PulseRenderer;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryPage;
import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.Sprinkler;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerData;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerManager;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterMenuManager;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotData;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotManager;
import dev.matswuuu.simulator.beeswarm.buff.BuffHudManager;
import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.beeswarm.inventory.BeeSwarmOtherItemsPage;
import dev.matswuuu.simulator.beeswarm.inventory.EquipmentPage;
import dev.matswuuu.simulator.beeswarm.inventory.HiveItemsPage;
import dev.matswuuu.simulator.beeswarm.line.LineRenderer;
import dev.matswuuu.simulator.beeswarm.mob.MobManager;
import dev.matswuuu.simulator.beeswarm.field.FieldBoostData;
import dev.matswuuu.simulator.beeswarm.field.FieldBoostManager;
import dev.matswuuu.simulator.beeswarm.field.FieldWorldEntity;
import dev.matswuuu.simulator.beeswarm.mob.MobWorldEntity;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.beeswarm.mob.MobRespawnTextData;
import dev.matswuuu.simulator.beeswarm.mob.glossary.MobGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.mob.glossary.MobGlossaryPage;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.settings.BeeSwarmSettingsPage;
import dev.matswuuu.simulator.beeswarm.shop.ToolShopInfoElement;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryPage;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.beeswarm.ticket.Ticket;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.element.HudService;
import dev.matswuuu.simulator.glossary.GlossaryMenuManager;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.ExternalPage;
import dev.matswuuu.simulator.player.InventoryMenu;
import dev.matswuuu.simulator.player.InventoryMenuManager;
import dev.matswuuu.simulator.player.hud.*;
import dev.matswuuu.simulator.player.notification.NotificationHistoryPage;
import dev.matswuuu.simulator.settings.KeyBind;
import dev.matswuuu.simulator.shop.ShopMenuManager;
import dev.matswuuu.simulator.tutorial.TutorialSequence;
import dev.matswuuu.simulator.tutorial.TutorialService;
import dev.matswuuu.simulator.tutorial.handler.UITutorialHintHandler;
import dev.matswuuu.simulator.tutorial.hint.UIHintElement;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObjectService;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.render.context.type.Overlay;
import org.lwjgl.input.Keyboard;

public class BeeSwarmSimulatorMod extends SimulatorMod {

    public static KeyBind PLACE_SPRINKLER;

    @Override
    public String getBindCategory() {
        return "BeeSwarm";
    }

    @Override
    protected void registerBinds() {
        super.registerBinds();
        PLACE_SPRINKLER = KeyBind.of(
                "Поставить поливалку",
                Keyboard.KEY_R,
                () -> Enginex.getChat().sendChatMessage("/place-sprinkler")
        );
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
        // Before any bean spawns particles: the pool every particle system draws from.
        ParticleSystem.initialize(this);
        GameObject.REGISTRY.registerSubtype(Aura.TYPE, Aura.class);
        GameObject.REGISTRY.registerSubtype(Bee.TYPE, Bee.class);
        GameObject.REGISTRY.registerSubtype(Apparel.TYPE, Apparel.class);
        GameObject.REGISTRY.registerSubtype(Tool.TYPE, Tool.class);
        GameObject.REGISTRY.registerSubtype(Sprinkler.TYPE, Sprinkler.class);
        GameObject.REGISTRY.registerSubtype(SpecificBeeEgg.TYPE, SpecificBeeEgg.class);
        GameObject.REGISTRY.registerSubtype(RandomBeeEgg.TYPE, RandomBeeEgg.class);
        GameObject.REGISTRY.registerSubtype(Treat.TYPE, Treat.class);
        GameObject.REGISTRY.registerSubtype(RoyalJelly.TYPE, RoyalJelly.class);
        GameObject.REGISTRY.registerSubtype(SproutBean.TYPE, SproutBean.class);
        GameObject.REGISTRY.registerSubtype(BuffItem.TYPE, BuffItem.class);
        GameObject.REGISTRY.registerSubtype(Glitter.TYPE, Glitter.class);
        GameObject.REGISTRY.registerSubtype(Dice.TYPE, Dice.class);
        GameObject.REGISTRY.registerSubtype(Gumdrop.TYPE, Gumdrop.class);
        GameObject.REGISTRY.registerSubtype(AntPass.TYPE, AntPass.class);
        GameObject.REGISTRY.registerSubtype(Ticket.TYPE, Ticket.class);
        GameObject.REGISTRY.registerSubtype(InstantConverter.TYPE, InstantConverter.class);
        WorldEntity.REGISTRY.registerSubtype(FieldWorldEntity.TYPE, FieldWorldEntity.class);
        WorldEntity.REGISTRY.registerSubtype(MobWorldEntity.TYPE, MobWorldEntity.class);
        MessageUtils.registerDeserializer(CollectPattern.REGISTRY);
        MessageUtils.registerDeserializer(PassiveAbility.REGISTRY);

        GameObjectDefinition.REGISTRY.registerSubtype(Aura.TYPE, AuraDefinition.class);

        HiveSlotManager hiveSlotManager = registerBean(new HiveSlotManager());
        BeeSwarmService beeSwarmService = registerBean(new BeeSwarmService());
        MarkZoneManager markZoneManager = registerBean(new MarkZoneManager());
        SprinklerManager sprinklerManager = registerBean(new SprinklerManager());
        MobManager mobManager = registerBean(new MobManager());
        registerBean(new LineRenderer());
        registerBean(new PulseRenderer(beeSwarmService));
        registerBean(new ElectricFieldRenderer());
        FieldBoostManager fieldBoostManager = registerBean(new FieldBoostManager());
        registerBean(new BuffHudManager());
        registerBean(new ScalingTextService());
        registerBean(new InstantConverterMenuManager());
        registerBean(new BlenderMenuManager());

        getBean(GlossaryMenuManager.class).getMenu().registerPage(
                BeeGlossaryMenuPayload.CATEGORY, BeeGlossaryPage::new);
        getBean(GlossaryMenuManager.class).getMenu().registerPage(
                SproutGlossaryMenuPayload.CATEGORY, SproutGlossaryPage::new);
        getBean(GlossaryMenuManager.class).getMenu().registerPage(
                MobGlossaryMenuPayload.CATEGORY, MobGlossaryPage::new);
        getBean(ShopMenuManager.class).getMenu().registerInfoElement(Tool.TYPE, new ToolShopInfoElement());

        VisualObjectService visualObjectService = getBean(VisualObjectService.class);
        visualObjectService.registerVisualType(HiveSlotData.TYPE, HiveSlotData.class);
        visualObjectService.registerManager(hiveSlotManager);
        visualObjectService.registerVisualType(MarkZoneData.TYPE, MarkZoneData.class);
        visualObjectService.registerManager(markZoneManager);
        visualObjectService.registerVisualType(FieldBoostData.TYPE, FieldBoostData.class);
        visualObjectService.registerManager(fieldBoostManager);
        visualObjectService.registerVisualType(SprinklerData.TYPE, SprinklerData.class);
        visualObjectService.registerManager(sprinklerManager);
        visualObjectService.registerVisualType(MobRespawnTextData.TYPE, MobRespawnTextData.class);
        visualObjectService.registerManager(mobManager);
    }

    @Override
    public void init() {
        super.init();
        HudService hudService = getBean(HudService.class);
        TutorialService tutorialService = getBean(TutorialService.class);
        initMainHud(hudService, tutorialService);
        initTopHud(hudService);
        initInventory();
    }

    private void initInventory() {
        InventoryMenu inventoryMenu = getBean(InventoryMenuManager.class).getInventoryMenu();
        inventoryMenu.addPage(new HiveItemsPage(inventoryMenu));
        inventoryMenu.addPage(new EquipmentPage(inventoryMenu));
        inventoryMenu.addPage(new AuraPage(inventoryMenu));
        inventoryMenu.addPage(new BeeSwarmOtherItemsPage(inventoryMenu));
        inventoryMenu.addPage(new NotificationHistoryPage(inventoryMenu));
        inventoryMenu.addPage(new BeeSwarmSettingsPage(inventoryMenu));
        inventoryMenu.addPage(ExternalPage.RANK.apply(inventoryMenu));
        inventoryMenu.addPage(ExternalPage.BATTLE_PASS.apply(inventoryMenu));
    }

    private void initMainHud(HudService hudService, TutorialService tutorialService) {
        ValueElement<Object> pollenElement = new ProgressValueElement<>("pollen", "\uE3C7", "Пыльца / Емкость");
        ValueElement<Object> honeyElement = new StaticValueElement<>("honey", "\uE32B", "Мед");

        MainHud mainHud = hudService.getMainHud()
                .addBindElement(OPEN_WORLD_TELEPORT, SimulatorTexture.WORLD_BIND)
                .addBindElement(OPEN_INVENTORY, SimulatorTexture.INVENTORY_BIND)
                .addHealthBar()
                .addValueElement(1, pollenElement)
                .addValueElement(1, honeyElement);

        UIHintElement pollenHint = new UIHintElement("ethereum")
                .setText("todo: setText")
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP)
                .follow(pollenElement.asElement());
        UIHintElement honeyHint = new UIHintElement("money")
                .setText("todo: setText")
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP)
                .follow(honeyElement.asElement());
        UIHintElement inventoryBindHint = new UIHintElement("inventory-bind")
                .setText("todo: setText")
                .setTextOriginAndAlign(Relative.LEFT, Relative.RIGHT)
                .follow(mainHud.getBind2());
        UIHintElement worldBindHint = new UIHintElement("world-bind")
                .setText("todo: setText")
                .setTextOriginAndAlign(Relative.RIGHT, Relative.LEFT)
                .follow(mainHud.getBind1());
        Overlay.add(pollenHint, honeyHint, inventoryBindHint, worldBindHint);

        TutorialSequence sequence = new TutorialSequence("bee-swarm.main-hud");
        sequence.addHint(pollenHint, honeyHint, inventoryBindHint, worldBindHint);
        mainHud.addTutorialSequence(sequence);

        tutorialService.registerHintHandler("main-hud", new UITutorialHintHandler(hudService::getMainHud));

        hudService.registerHudUpdater("pollen", JsonObject.class, data -> {
            BigNumber value = JsonUtils.GSON.fromJson(data.get("value"), BigNumber.class);
            BigNumber capacity = JsonUtils.GSON.fromJson(data.get("capacity"), BigNumber.class);
            mainHud.getValueElement("pollen")
                    .map(element -> (ProgressValueElement<?>) element)
                    .ifPresent(element -> {
                        double progress = capacity.lessThanOrEqual(0) ? 0 : value.divide(capacity).toDouble();
                        element.setProgressInstant(progress);
                        element.getBar().setColor(progress >= 1 ? Palette.RED : Palette.BLUE);
                        element.updateValue(ValueElement.NUMBER.apply(value) + " из " + ValueElement.NUMBER.apply(capacity));
                    });
        });
        hudService.registerHudUpdater("honey", BigNumber.class,
                data -> mainHud.updateText("honey", data, ValueElement.NUMBER, ValueElement.NUMBER_DIFF));
    }

    private void initTopHud(HudService hudService) {
        TopHud topHud = hudService.getTopHud()
                .addValueElements(
                        new StaticValueElement<>("playtime", "\uE0C3", "AlienI18n.HUD_PLAYTIME", true),
                        new StaticValueElement<>("top", "\uE120", "todo: setText", true)
                )
                .addValueElements(
                        new StaticValueElement<>("location", "\uE1F0", "todo: setText", true)
                );

        hudService.registerHudUpdater("playtime", String.class, data -> topHud.updateText("playtime", data));
        hudService.registerHudUpdater("top", String.class, data -> topHud.updateText("top", data));
        hudService.registerHudUpdater("location", String.class, data -> topHud.updateText("location", data));
    }

}
