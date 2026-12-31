package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorModule;
import dev.matswuuu.simulator.beeswarm.antchallenge.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.antchallenge.listener.PlayerFlexibleNpcInteractAntChallengeListener;
import dev.matswuuu.simulator.beeswarm.antpass.AntPass;
import dev.matswuuu.simulator.beeswarm.antpass.AntPassFactory;
import dev.matswuuu.simulator.beeswarm.antpass.persistent.AntPassDocument;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeFactory;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.blender.BlenderService;
import dev.matswuuu.simulator.beeswarm.blender.listener.BlenderCancelPayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.listener.BlenderClaimPayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.listener.BlenderCraftPayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.listener.BlenderSpeedupPayloadListener;
import dev.matswuuu.simulator.beeswarm.blender.listener.PlayerZoneCollisionBlenderListener;
import dev.matswuuu.simulator.beeswarm.bee.ability.AttackingAbilityStateProvider;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.bee.ability.GatheringAbilityStateProvider;
import dev.matswuuu.simulator.beeswarm.bee.ability.IdlingAbilityStateProvider;
import dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm.BeamStormAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm.BeamStormAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.bomb.BombAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.bomb.BombAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.electricfield.ElectricFieldAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.electricfield.ElectricFieldAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.glob.GlobAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.glob.GlobAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage.GumdropBarrageAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage.GumdropBarrageAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.buff.BuffAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.buff.BuffAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike.LightningStrikeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike.LightningStrikeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.tornado.TornadoAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.tornado.TornadoAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.BluePulseAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.PulseAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.RedPulseAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink.TokenLinkAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink.TokenLinkAbilityHandler;
import dev.matswuuu.simulator.beeswarm.buff.BuffHudPayload;
import dev.matswuuu.simulator.beeswarm.buff.BuffService;
import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.beeswarm.buffitem.BuffItemFactory;
import dev.matswuuu.simulator.beeswarm.buffitem.UseBuffItemHandler;
import dev.matswuuu.simulator.beeswarm.buffitem.persistent.BuffItemDocument;
import dev.matswuuu.simulator.beeswarm.bee.ability.command.SpawnBeeAbilityCommand;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryItemsPayloadListener;
import dev.matswuuu.simulator.beeswarm.bee.glossary.BeeGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.bee.persistent.BeeDocument;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.egg.*;
import dev.matswuuu.simulator.beeswarm.egg.config.SpecificBeeEggProvider;
import dev.matswuuu.simulator.beeswarm.egg.persistent.RandomBeeEggDocument;
import dev.matswuuu.simulator.beeswarm.egg.persistent.SpecificBeeEggDocument;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentService;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentShopHandler;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.ApparelFactory;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.persistent.ApparelDocument;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.Sprinkler;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerEquipmentListener;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerFactory;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerService;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.command.PlaceSprinklerCommand;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.persistent.SprinklerDocument;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.beeswarm.equipment.tool.ToolEquipmentListener;
import dev.matswuuu.simulator.beeswarm.equipment.tool.ToolFactory;
import dev.matswuuu.simulator.beeswarm.equipment.tool.ToolService;
import dev.matswuuu.simulator.beeswarm.equipment.tool.persistent.ToolDocument;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeePlayerMetadataProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldEntityProvider;
import dev.matswuuu.simulator.beeswarm.field.FieldPollenGatheringService;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FieldWorldEntity;
import dev.matswuuu.simulator.world.WorldEntity;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooFlowerState;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooFlowerStateHandler;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooService;
import dev.matswuuu.simulator.beeswarm.passive.listener.GatherWalkPassiveAbilityListener;
import dev.matswuuu.simulator.beeswarm.passive.listener.GooTrailPassiveAbilityListener;
import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.beeswarm.field.boost.FieldBoostService;
import dev.matswuuu.simulator.beeswarm.dice.DiceFactory;
import dev.matswuuu.simulator.beeswarm.dice.DiceUseItemHandler;
import dev.matswuuu.simulator.beeswarm.dice.persistent.DiceDocument;
import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.beeswarm.glitter.GlitterFactory;
import dev.matswuuu.simulator.beeswarm.glitter.GlitterUseItemHandler;
import dev.matswuuu.simulator.beeswarm.glitter.persistent.GlitterDocument;
import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.beeswarm.gumdrop.GumdropFactory;
import dev.matswuuu.simulator.beeswarm.gumdrop.GumdropUseItemHandler;
import dev.matswuuu.simulator.beeswarm.gumdrop.persistent.GumdropDocument;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterFactory;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterMenu;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterService;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterUseItemHandler;
import dev.matswuuu.simulator.beeswarm.instantconverter.listener.InstantConvertPayloadListener;
import dev.matswuuu.simulator.beeswarm.instantconverter.listener.PlayerZoneCollisionInstantConverterListener;
import dev.matswuuu.simulator.beeswarm.instantconverter.persistent.InstantConverterDocument;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenu;
import dev.matswuuu.simulator.beeswarm.hive.HivePollenConversionService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.beeswarm.hive.listener.ApplyEggPayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.listener.ClickHiveSlotPayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.listener.FeedTreatPayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.listener.RollRoyalJellyPayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.listener.RoyalJellyPreviewPayloadListener;
import dev.matswuuu.simulator.beeswarm.hive.listener.TreatPreviewPayloadListener;
import dev.matswuuu.simulator.beeswarm.mob.MobCombatService;
import dev.matswuuu.simulator.beeswarm.mob.MobEntityProvider;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.mob.MobWorldEntity;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.mob.glossary.MobGlossaryItemsPayloadListener;
import dev.matswuuu.simulator.beeswarm.mob.glossary.MobGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerSettings;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.listener.EquipmentSelectableItemUpdateListener;
import dev.matswuuu.simulator.beeswarm.player.listener.RequestLoadEquipmentPayloadListener;
import dev.matswuuu.simulator.beeswarm.player.listener.RequestLoadHiveItemsPayloadListener;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.requirement.handler.CollectBeeAbilityRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.handler.CollectPollenRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.handler.FeedBeeRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.handler.KillMobRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.handler.DestroySproutRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.handler.MakeHoneyRequirementHandler;
import dev.matswuuu.simulator.beeswarm.requirement.listener.CollectBeeAbilityRequirementListener;
import dev.matswuuu.simulator.beeswarm.requirement.listener.CollectPollenRequirementListener;
import dev.matswuuu.simulator.beeswarm.requirement.listener.FeedBeeRequirementListener;
import dev.matswuuu.simulator.beeswarm.requirement.listener.KillMobRequirementListener;
import dev.matswuuu.simulator.beeswarm.requirement.listener.DestroySproutRequirementListener;
import dev.matswuuu.simulator.beeswarm.requirement.listener.MakeHoneyRequirementListener;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyFactory;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyService;
import dev.matswuuu.simulator.beeswarm.royaljelly.persistent.RoyalJellyDocument;
import dev.matswuuu.simulator.beeswarm.shop.CountableItemShopHandler;
import dev.matswuuu.simulator.beeswarm.sprout.SproutService;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryItemsPayloadListener;
import dev.matswuuu.simulator.beeswarm.sprout.glossary.SproutGlossaryMenuPayload;
import dev.matswuuu.simulator.beeswarm.sprout.listener.PlayerInteractSproutEventListener;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBeanFactory;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBeanUseItemHandler;
import dev.matswuuu.simulator.beeswarm.sproutbean.persistent.SproutBeanDocument;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmSettingsHandler;
import dev.matswuuu.simulator.beeswarm.swarm.command.BeeSwarmDebugCommand;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.beeswarm.ticket.Ticket;
import dev.matswuuu.simulator.beeswarm.ticket.TicketFactory;
import dev.matswuuu.simulator.beeswarm.ticket.persistent.TicketDocument;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.beeswarm.treat.TreatFactory;
import dev.matswuuu.simulator.beeswarm.treat.TreatService;
import dev.matswuuu.simulator.beeswarm.treat.persistent.TreatDocument;
import dev.matswuuu.simulator.battlepass.BattlePassRequirementContext;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.glossary.GlossaryCategory;
import dev.matswuuu.simulator.guide.GuideRequirementContext;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.player.statistics.StatisticsKey;
import dev.matswuuu.simulator.quest.QuestRequirementContext;
import dev.matswuuu.simulator.rank.RankRequirementContext;
import dev.matswuuu.simulator.settings.listener.PlayerSettingsUpdatePayloadListener;
import dev.matswuuu.simulator.util.TimeUtils;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.commander.IBukkitCommanderService;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class BeeSwarmModule extends SimulatorModule<BeeSwarmConfigModule> {

    private HiveSlotService hiveSlotService;
    private BeeService beeService;
    private BeeSwarmService beeSwarmService;
    private FieldService fieldService;
    private HivePollenConversionService hivePollenConversionService;
    private BeeAbilityService beeAbilityService;
    private TreatService treatService;
    private RoyalJellyService royalJellyService;
    private EquipmentService equipmentService;
    private BuffService buffService;
    private SproutService sproutService;
    private EggService eggService;
    private GooService gooService;
    private MobService mobService;
    private AntChallengeService antChallengeService;
    private SprinklerService sprinklerService;
    private FieldBoostService fieldBoostService;
    private InstantConverterService instantConverterService;
    private BlenderService blenderService;

    private HiveSlotMenu hiveSlotMenu;
    private InstantConverterMenu instantConverterMenu;
    private BlenderMenu blenderMenu;

    public BeeSwarmModule(Plugin plugin,
                          ObjectMapper objectMapper,
                          BeeSwarmConfigModule configModule) {
        super(plugin, objectMapper, configModule);
    }

    @Override
    protected SimulatorPlayerFactory<?> getPlayerFactory() {
        return new BeeSwarmPlayerFactory();
    }

    @Override
    protected SimulatorPlayerInitializer<?> getPlayerInitializer() {
        return new BeeSwarmPlayerInitializer(
                worldService,
                playerService,
                resourcePackService,
                statService,
                gameObjectService,
                auraService,
                petService,
                perkService,
                eventService,
                settingsService,
                notificationService,
                visualObjectService,
                configModule.getGameResourceConfig(),
                guideService,
                battlePassService,
                questService,
                boosterService,
                rebirthService,
                talentService,
                vipService,
                chatService,
                leaderboardService,
                rankService,
                hiveSlotService,
                beeService,
                beeSwarmService,
                hivePollenConversionService,
                beeAbilityService,
                mobService,
                antChallengeService,
                equipmentService,
                configModule.getEquipmentConfig()
        );
    }

    @Override
    protected SimulatorPlayerService<?> getPlayerService() {
        return new BeeSwarmPlayerService(donateService, configModule.getPlayerConfig());
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();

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
        GameObjectDocument.REGISTRY.registerSubtype(Bee.TYPE, BeeDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Apparel.TYPE, ApparelDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Tool.TYPE, ToolDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Sprinkler.TYPE, SprinklerDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(SpecificBeeEgg.TYPE, SpecificBeeEggDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(RandomBeeEgg.TYPE, RandomBeeEggDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Treat.TYPE, TreatDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(RoyalJelly.TYPE, RoyalJellyDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(SproutBean.TYPE, SproutBeanDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(BuffItem.TYPE, BuffItemDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Glitter.TYPE, GlitterDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Dice.TYPE, DiceDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Gumdrop.TYPE, GumdropDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(AntPass.TYPE, AntPassDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(Ticket.TYPE, TicketDocument.class);
        GameObjectDocument.REGISTRY.registerSubtype(InstantConverter.TYPE, InstantConverterDocument.class);
        WorldEntity.REGISTRY.registerSubtype(FieldWorldEntity.TYPE, FieldWorldEntity.class);
        WorldEntity.REGISTRY.registerSubtype(MobWorldEntity.TYPE, MobWorldEntity.class);

        this.beeSwarmService = new BeeSwarmService(messageService);
        settingsService.registerUpdateHandler(new BeeSwarmSettingsHandler(beeSwarmService));
        Bukkit.getPluginManager().registerEvents(beeSwarmService, plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, beeSwarmService::tick,
                BeeSwarmService.TICKS_INTERVAL, BeeSwarmService.TICKS_INTERVAL);

        this.beeAbilityService = new BeeAbilityService(
                configModule.getBeeConfig(), beeSwarmService, zoneIntersectionService, visualObjectService,
                requirementService);
        beeAbilityService.registerStateProvider(new GatheringAbilityStateProvider());
        beeAbilityService.registerStateProvider(new IdlingAbilityStateProvider());
        Bukkit.getScheduler().runTaskTimer(plugin, beeAbilityService::tick,
                BeeAbilityService.TICKS_INTERVAL, BeeAbilityService.TICKS_INTERVAL);

        this.buffService = new BuffService();
        Bukkit.getScheduler().runTaskTimer(plugin, buffService::tick,
                BuffService.TICKS_INTERVAL, BuffService.TICKS_INTERVAL);
        beeAbilityService.registerHandler(BuffAbility.class, new BuffAbilityHandler(statService, buffService));

        gameObjectService.registerConfig(configModule.getBeeConfig());
        registerStatConfig(configModule.getEquipmentConfig());
        gameObjectService.registerConfig(configModule.getBeeEggConfig());
        gameObjectService.registerProvider(new SpecificBeeEggProvider(
                configModule.getBeeConfig(), configModule.getBeeEggConfig()));
        gameObjectService.registerConfig(configModule.getTreatConfig());
        gameObjectService.registerConfig(configModule.getRoyalJellyConfig());
        gameObjectService.registerConfig(configModule.getSproutBeanConfig());
        gameObjectService.registerConfig(configModule.getBuffItemConfig());
        gameObjectService.registerConfig(configModule.getGlitterConfig());
        gameObjectService.registerConfig(configModule.getDiceConfig());
        gameObjectService.registerConfig(configModule.getGooConfig());
        gameObjectService.registerConfig(configModule.getAntPassConfig());
        gameObjectService.registerConfig(configModule.getTicketConfig());
        gameObjectService.registerConfig(configModule.getInstantConverterConfig());
        gameObjectService.registerFactory(new BeeFactory(beeAbilityService));
        gameObjectService.registerFactory(new ApparelFactory(statService));
        gameObjectService.registerFactory(new ToolFactory(statService));
        gameObjectService.registerFactory(new SprinklerFactory());
        gameObjectService.registerFactory(new SpecificBeeEggFactory(gameObjectService));
        gameObjectService.registerFactory(new RandomBeeEggFactory());
        gameObjectService.registerFactory(new TreatFactory());
        gameObjectService.registerFactory(new RoyalJellyFactory());
        gameObjectService.registerFactory(new SproutBeanFactory());
        gameObjectService.registerFactory(new BuffItemFactory(statService));
        gameObjectService.registerFactory(new GlitterFactory(statService));
        gameObjectService.registerFactory(new DiceFactory(statService));
        gameObjectService.registerFactory(new GumdropFactory());
        gameObjectService.registerFactory(new AntPassFactory());
        gameObjectService.registerFactory(new TicketFactory());
        gameObjectService.registerFactory(new InstantConverterFactory());

        this.equipmentService = new EquipmentService();
        equipmentService.registerListener(new ToolEquipmentListener());
        shopService.registerShopHandler(new EquipmentShopHandler((BeeSwarmPlayerService) playerService, gameObjectService, equipmentService));
        shopService.registerShopHandler(new CountableItemShopHandler(
                (BeeSwarmPlayerService) playerService,
                gameObjectService,
                Set.of(
                        AntPass.class,
                        Ticket.class,
                        BeeEgg.class,
                        Treat.class,
                        SproutBean.class,
                        RoyalJelly.class,
                        Glitter.class,
                        Dice.class
                )
        ));

        ScalingTextService scalingTextService = new ScalingTextService(messageService);
        Bukkit.getScheduler().runTaskTimer(plugin, scalingTextService::tick,
                ScalingTextService.TICKS_INTERVAL, ScalingTextService.TICKS_INTERVAL);
        PollenService pollenService = new PollenService(configModule.getGooConfig(), requirementService, scalingTextService);
        FlowerService flowerService = new FlowerService(configModule.getFlowerConfig(), pollenService);
        flowerService.registerStateHandler(GooFlowerState.class,
                new GooFlowerStateHandler(configModule.getGooConfig()));
        Bukkit.getScheduler().runTaskTimer(plugin, flowerService::tickStates,
                FlowerService.STATE_TICKS_INTERVAL, FlowerService.STATE_TICKS_INTERVAL);
        this.fieldService = new FieldService(worldService, flowerService, configModule.getFieldConfig());
        Bukkit.getScheduler().runTaskTimer(plugin, fieldService::respawnFlowers,
                FieldService.RESPAWN_TICKS_INTERVAL, FieldService.RESPAWN_TICKS_INTERVAL);
        worldService.registerEntityProvider(new FieldEntityProvider(fieldService));
        worldService.registerEntityProvider(new MobEntityProvider(configModule.getMobConfig(), worldService));

        this.fieldBoostService = new FieldBoostService(visualObjectService);
        Bukkit.getScheduler().runTaskTimer(plugin, fieldBoostService::tick,
                FieldBoostService.TICKS_INTERVAL, FieldBoostService.TICKS_INTERVAL);

        ToolService toolService = new ToolService(fieldService, flowerService);
        this.sprinklerService = new SprinklerService(fieldService, flowerService, visualObjectService);
        equipmentService.registerListener(new SprinklerEquipmentListener(sprinklerService));
        Bukkit.getScheduler().runTaskTimer(plugin, sprinklerService::tick,
                SprinklerService.TICKS_INTERVAL, SprinklerService.TICKS_INTERVAL);
        beeAbilityService.registerHandler(BombAbility.class, new BombAbilityHandler(fieldService, flowerService));
        beeAbilityService.registerHandler(BeamStormAbility.class,
                new BeamStormAbilityHandler(plugin, fieldService, flowerService));
        MarkAbilityHandler markAbilityHandler = new MarkAbilityHandler(fieldService, statService, visualObjectService);
        beeAbilityService.registerHandler(MarkAbility.class, markAbilityHandler);
        Bukkit.getScheduler().runTaskTimer(plugin, markAbilityHandler::tick,
                MarkAbilityHandler.TICKS_INTERVAL, MarkAbilityHandler.TICKS_INTERVAL);
        beeAbilityService.registerHandler(TokenLinkAbility.class,
                new TokenLinkAbilityHandler(beeAbilityService, messageService));
        beeAbilityService.registerHandler(RedPulseAbility.class,
                new PulseAbilityHandler<>(plugin, beeSwarmService, fieldService, flowerService, messageService));
        beeAbilityService.registerHandler(BluePulseAbility.class,
                new PulseAbilityHandler<>(plugin, beeSwarmService, fieldService, flowerService, messageService));
        beeAbilityService.registerHandler(LightningStrikeAbility.class,
                new LightningStrikeAbilityHandler(fieldService, flowerService));
        ElectricFieldAbilityHandler electricFieldAbilityHandler =
                new ElectricFieldAbilityHandler(beeAbilityService, messageService, statService, buffService);
        beeAbilityService.registerHandler(ElectricFieldAbility.class, electricFieldAbilityHandler);
        Bukkit.getScheduler().runTaskTimer(plugin, electricFieldAbilityHandler::tick,
                ElectricFieldAbilityHandler.TICKS_INTERVAL, ElectricFieldAbilityHandler.TICKS_INTERVAL);
        TornadoAbilityHandler tornadoAbilityHandler =
                new TornadoAbilityHandler(fieldService, flowerService, beeAbilityService);
        beeAbilityService.registerHandler(TornadoAbility.class, tornadoAbilityHandler);
        Bukkit.getScheduler().runTaskTimer(plugin, tornadoAbilityHandler::tick,
                TornadoAbilityHandler.TICKS_INTERVAL, TornadoAbilityHandler.TICKS_INTERVAL);
        this.gooService = new GooService(plugin, flowerService);
        beeAbilityService.registerHandler(GlobAbility.class, new GlobAbilityHandler(fieldService, gooService));
        beeAbilityService.registerHandler(GumdropBarrageAbility.class,
                new GumdropBarrageAbilityHandler(fieldService, gooService));
        Bukkit.getPluginManager().registerEvents(
                new GatherWalkPassiveAbilityListener(fieldService, flowerService), plugin);
        Bukkit.getPluginManager().registerEvents(
                new GooTrailPassiveAbilityListener(fieldService, gooService), plugin);

        this.eggService = new EggService((BeeSwarmPlayerService) playerService, gameObjectService);
        SproutService sproutService = new SproutService(configModule.getSproutConfig(), worldService, fieldService,
                (BeeSwarmPlayerService) playerService, gameObjectService, zoneIntersectionService, requirementService);
        this.sproutService = sproutService;
        pollenService.register(sproutService);
        Bukkit.getScheduler().runTaskTimer(plugin, sproutService::tick,
                SproutService.TICKS_INTERVAL, SproutService.TICKS_INTERVAL);
        enrichRewards(configModule.getMobConfig(), MobConfig::getMobs);
        this.mobService = new MobService(configModule.getMobConfig(), worldService, zoneIntersectionService,
                rewardService, gameObjectService, hudService, requirementService, visualObjectService,
                scalingTextService);
        MobCombatService mobCombatService = new MobCombatService(beeSwarmService, mobService);
        Bukkit.getScheduler().runTaskTimer(plugin, mobCombatService::tick,
                MobCombatService.TICKS_INTERVAL, MobCombatService.TICKS_INTERVAL);
        beeAbilityService.registerStateProvider(new AttackingAbilityStateProvider(mobCombatService));
        Bukkit.getScheduler().runTaskTimer(plugin, mobService::tick,
                MobService.TICKS_INTERVAL, MobService.TICKS_INTERVAL);
        Bukkit.getPluginManager().registerEvents(mobService, plugin);
        enrichRewards(configModule.getAntChallengeConfig(), AntChallengeConfig::getRewards);
        this.antChallengeService = new AntChallengeService(configModule.getAntChallengeConfig(), worldService,
                fieldService, mobService, (BeeSwarmPlayerService) playerService, rewardService);
        pollenService.register(antChallengeService);
        mobService.registerKillListener(antChallengeService);
        Bukkit.getScheduler().runTaskTimer(plugin, antChallengeService::tick,
                AntChallengeService.TICKS_INTERVAL, AntChallengeService.TICKS_INTERVAL);
        eventService.registerMetadataProvider(ViciousBeeMetadata.TYPE, new ViciousBeePlayerMetadataProvider());
        glossaryService.addCategory(new GlossaryCategory(BeeGlossaryMenuPayload.CATEGORY, "Пчёлы", null));
        glossaryService.addCategory(new GlossaryCategory(SproutGlossaryMenuPayload.CATEGORY, "Ростки", null));
        glossaryService.addCategory(new GlossaryCategory(MobGlossaryMenuPayload.CATEGORY, "Мобы", null));
        this.beeService = new BeeService();
        this.treatService = new TreatService((BeeSwarmPlayerService) playerService, beeService, requirementService);
        this.royalJellyService = new RoyalJellyService((BeeSwarmPlayerService) playerService, gameObjectService);

        this.hiveSlotService = new HiveSlotService(visualObjectService, worldService, gameObjectService, configModule.getHiveSlotConfig());
        this.hiveSlotMenu = new HiveSlotMenu(messageService, beeService);

        PollenConversionService pollenConversionService = new PollenConversionService(pollenService, requirementService);
        this.instantConverterService = new InstantConverterService((BeeSwarmPlayerService) playerService,
                gameObjectService, pollenConversionService, requirementService,
                configModule.getInstantConverterConfig());
        this.instantConverterMenu = new InstantConverterMenu(messageService, instantConverterService);
        this.blenderService = new BlenderService((BeeSwarmPlayerService) playerService, gameObjectService,
                configModule.getBlenderConfig());
        this.blenderMenu = new BlenderMenu(messageService, blenderService);
        this.hivePollenConversionService = new HivePollenConversionService(
                worldService, beeSwarmService, hiveSlotService, pollenConversionService, hudService,
                configModule.getHiveSlotConfig());
        Bukkit.getScheduler().runTaskTimer(plugin, hivePollenConversionService::tick,
                HivePollenConversionService.TICKS_INTERVAL, HivePollenConversionService.TICKS_INTERVAL);

        FieldPollenGatheringService fieldPollenGatheringService =
                new FieldPollenGatheringService(fieldService, beeSwarmService, flowerService, pollenService, mobService);
        Bukkit.getScheduler().runTaskTimer(plugin, fieldPollenGatheringService::tick,
                FieldPollenGatheringService.TICKS_INTERVAL, FieldPollenGatheringService.TICKS_INTERVAL);

        registerRequirements();

        hudService.<BeeSwarmPlayer>registerDataProvider("pollen", simulatorPlayer -> Map.of(
                "value", simulatorPlayer.getResource("pollen")
                        .map(GameResource::getValue)
                        .orElse(BigNumber.ZERO),
                "capacity", pollenService.getCapacity(simulatorPlayer)
        ));
        hudService.<BeeSwarmPlayer>registerDataProvider("honey", simulatorPlayer ->
                simulatorPlayer.getResource("honey")
                        .map(GameResource::getValue)
                        .orElse(BigNumber.ZERO));
        hudService.<BeeSwarmPlayer>registerDataProvider(BuffHudPayload.KEY, buffService::createHudPayload);
        hudService.registerDataProvider("top", simulatorPlayer ->
                leaderboardService.getLeaderboard("lb-total-honey")
                        .map(leaderboard -> "#" + (leaderboard.getPlayerRank(simulatorPlayer.getId()) + 1))
                        .orElse("#?")
        );
        hudService.registerDataProvider(StatisticsKey.PLAYTIME, simulatorPlayer ->
                TimeUtils.formatDuration(TimeUnit.MILLISECONDS,
                        simulatorPlayer.getStatistic(StatisticsKey.PLAYTIME).toLong())
        );
        hudService.registerDataProvider("location",
                simulatorPlayer -> simulatorPlayer.getCurrentWorld().getDisplayName());
    }

    private void registerRequirements() {
        requirementService.registerHandler(new CollectPollenRequirementHandler(fieldService) {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});
        requirementService.registerHandler(new MakeHoneyRequirementHandler() {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});
        requirementService.registerHandler(new CollectBeeAbilityRequirementHandler(beeAbilityService) {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});
        requirementService.registerHandler(new FeedBeeRequirementHandler(configModule.getTreatConfig()) {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});
        requirementService.registerHandler(new KillMobRequirementHandler(mobService) {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});
        requirementService.registerHandler(new DestroySproutRequirementHandler(configModule.getSproutConfig()) {{
            addDelegate(QuestRequirementContext.HANDLER);
            addDelegate(GuideRequirementContext.HANDLER);
            addDelegate(BattlePassRequirementContext.HANDLER);
            addDelegate(RankRequirementContext.HANDLER);
        }});

        requirementService.registerListener(new CollectPollenRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
        requirementService.registerListener(new MakeHoneyRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
        requirementService.registerListener(new CollectBeeAbilityRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
        requirementService.registerListener(new FeedBeeRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
        requirementService.registerListener(new KillMobRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
        requirementService.registerListener(new DestroySproutRequirementListener(requirementService) {{
            addDelegate(questRequirementDelegateListener);
            addDelegate(battlePassRequirementDelegateListener);
            addDelegate(guideRequirementDelegateListener);
            addDelegate(rankRequirementDelegateListener);
        }});
    }

    @Override
    protected void registerEventListeners() {
        super.registerEventListeners();
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new PlayerInteractSproutEventListener(sproutService, glossaryMenu), plugin);
        pluginManager.registerEvents(new PlayerFlexibleNpcInteractAntChallengeListener(antChallengeService), plugin);
        pluginManager.registerEvents(new PlayerZoneCollisionInstantConverterListener(instantConverterMenu), plugin);
        pluginManager.registerEvents(new PlayerZoneCollisionBlenderListener(blenderMenu), plugin);
    }

    @Override
    protected void registerMessageListeners() {
        super.registerMessageListeners();
        messageService.registerListener(new ClickHiveSlotPayloadListener(hiveSlotMenu));
        messageService.registerListener(new TreatPreviewPayloadListener(messageService, beeService, treatService));
        messageService.registerListener(new FeedTreatPayloadListener(treatService, hiveSlotMenu, hiveSlotService));
        messageService.registerListener(new ApplyEggPayloadListener(eggService, hiveSlotMenu, hiveSlotService));
        messageService.registerListener(new RoyalJellyPreviewPayloadListener(messageService, royalJellyService));
        messageService.registerListener(new RollRoyalJellyPayloadListener(royalJellyService, hiveSlotMenu, hiveSlotService));
        messageService.registerListener(new BeeGlossaryItemsPayloadListener(messageService, configModule.getBeeConfig(), beeAbilityService));
        messageService.registerListener(new SproutGlossaryItemsPayloadListener(messageService, configModule.getSproutConfig(), fieldService, gameObjectService));
        messageService.registerListener(new MobGlossaryItemsPayloadListener(messageService, configModule.getMobConfig(), gameObjectService, worldService));
        messageService.registerListener(new PlayerSettingsUpdatePayloadListener<>(settingsService, BeeSwarmPlayerSettings.class));
        messageService.registerListener(new RequestLoadHiveItemsPayloadListener(inventoryMenu));
        messageService.registerListener(new RequestLoadEquipmentPayloadListener(inventoryMenu));
        messageService.registerListener(new EquipmentSelectableItemUpdateListener(equipmentService));
        messageService.registerListener(new UseBuffItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, buffService, gameObjectService));
        messageService.registerListener(new GlitterUseItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, buffService, fieldService,
                fieldBoostService));
        messageService.registerListener(new DiceUseItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, buffService, fieldService,
                fieldBoostService));
        messageService.registerListener(new SproutBeanUseItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, sproutService, fieldService));
        messageService.registerListener(new GumdropUseItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, gooService, fieldService));
        messageService.registerListener(new InstantConverterUseItemHandler(
                (BeeSwarmPlayerService) playerService, messageService, requirementService, instantConverterMenu));
        messageService.registerListener(new InstantConvertPayloadListener(instantConverterService));
        messageService.registerListener(new BlenderCraftPayloadListener(blenderService, blenderMenu));
        messageService.registerListener(new BlenderSpeedupPayloadListener(blenderService, blenderMenu));
        messageService.registerListener(new BlenderClaimPayloadListener(blenderService, blenderMenu));
        messageService.registerListener(new BlenderCancelPayloadListener(blenderService, blenderMenu));
    }

    @Override
    protected void registerCommands() {
        super.registerCommands();
        IBukkitCommanderService commanderService = CoreApi.get().getService(IBukkitCommanderService.class);
        commanderService.registerCommand(new BeeSwarmDebugCommand(beeSwarmService));
        commanderService.registerCommand(new SpawnBeeAbilityCommand(beeSwarmService, beeAbilityService));
        commanderService.registerCommand(new PlaceSprinklerCommand(sprinklerService));
    }

}
