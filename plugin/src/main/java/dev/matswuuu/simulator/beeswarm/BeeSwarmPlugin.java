package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorPlugin;
import dev.matswuuu.simulator.beeswarm.antpass.AntPass;
import dev.matswuuu.simulator.beeswarm.antpass.config.AntPassDefinition;
import dev.matswuuu.simulator.beeswarm.antpass.persistent.AntPassDocument;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm.BeamStormAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm.BeamStormAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.electricfield.ElectricFieldAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.electricfield.ElectricFieldAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.glob.GlobAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.glob.GlobAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage.GumdropBarrageAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage.GumdropBarrageAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.bomb.BombAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.bomb.BombAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.buff.BuffAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.buff.BuffAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike.LightningStrikeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike.LightningStrikeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.tornado.TornadoAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.tornado.TornadoAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.BluePulseAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.BluePulseAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.RedPulseAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.pulse.RedPulseAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink.TokenLinkAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink.TokenLinkAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.ability.mark.MarkZoneData;
import dev.matswuuu.simulator.beeswarm.bee.persistent.BeeDocument;
import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
import dev.matswuuu.simulator.beeswarm.buffitem.config.BuffItemDefinition;
import dev.matswuuu.simulator.beeswarm.buffitem.persistent.BuffItemDocument;
import dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule;
import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.config.RandomBeeEggDefinition;
import dev.matswuuu.simulator.beeswarm.egg.config.SpecificBeeEggDefinition;
import dev.matswuuu.simulator.beeswarm.egg.persistent.RandomBeeEggDocument;
import dev.matswuuu.simulator.beeswarm.egg.persistent.SpecificBeeEggDocument;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.config.ApparelDefinition;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.persistent.ApparelDocument;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.Sprinkler;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.SprinklerData;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.config.SprinklerDefinition;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.persistent.SprinklerDocument;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.beeswarm.equipment.tool.config.ToolDefinition;
import dev.matswuuu.simulator.beeswarm.equipment.tool.persistent.ToolDocument;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeMetadata;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeePlayerMetadata;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeProperties;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.beeswarm.flower.pattern.StaticCollectPattern;
import dev.matswuuu.simulator.beeswarm.flower.pattern.config.CollectPatternMixin;
import dev.matswuuu.simulator.beeswarm.flower.pattern.config.StaticCollectPatternDeserializer;
import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.beeswarm.passive.config.PassiveAbilityMixin;
import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.beeswarm.field.FieldBoostData;
import dev.matswuuu.simulator.beeswarm.dice.config.DiceDefinition;
import dev.matswuuu.simulator.beeswarm.dice.persistent.DiceDocument;
import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.beeswarm.glitter.config.GlitterDefinition;
import dev.matswuuu.simulator.beeswarm.glitter.persistent.GlitterDocument;
import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.beeswarm.gumdrop.config.GumdropDefinition;
import dev.matswuuu.simulator.beeswarm.gumdrop.persistent.GumdropDocument;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterDefinition;
import dev.matswuuu.simulator.beeswarm.instantconverter.persistent.InstantConverterDocument;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotData;
import dev.matswuuu.simulator.beeswarm.field.FieldWorldEntity;
import dev.matswuuu.simulator.beeswarm.mob.MobWorldEntity;
import dev.matswuuu.simulator.beeswarm.mob.MobRespawnTextData;
import dev.matswuuu.simulator.beeswarm.player.persistent.BeeSwarmPlayerSettingsDocument;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectBeeAbilityRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.CollectPollenRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.FeedBeeRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.KillMobRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.DestroySproutRequirement;
import dev.matswuuu.simulator.beeswarm.requirement.config.MakeHoneyRequirement;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJelly;
import dev.matswuuu.simulator.beeswarm.royaljelly.config.RoyalJellyDefinition;
import dev.matswuuu.simulator.beeswarm.royaljelly.persistent.RoyalJellyDocument;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.config.SproutBeanDefinition;
import dev.matswuuu.simulator.beeswarm.sproutbean.persistent.SproutBeanDocument;
import dev.matswuuu.simulator.beeswarm.ticket.Ticket;
import dev.matswuuu.simulator.beeswarm.ticket.config.TicketDefinition;
import dev.matswuuu.simulator.beeswarm.ticket.persistent.TicketDocument;
import dev.matswuuu.simulator.beeswarm.treat.Treat;
import dev.matswuuu.simulator.beeswarm.treat.config.TreatDefinition;
import dev.matswuuu.simulator.beeswarm.treat.persistent.TreatDocument;
import dev.matswuuu.simulator.database.MongoModule;
import dev.matswuuu.simulator.jackson.ObjectMapperModule;
import dev.matswuuu.simulator.wada.WadaModule;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.jsontype.NamedType;
import tools.jackson.databind.module.SimpleModule;

public class BeeSwarmPlugin extends SimulatorPlugin {

    @Override
    public void init() {
        ObjectMapperModule mapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> {
                    SimpleModule module = new SimpleModule();
                    module.addDeserializer(StaticCollectPattern.class, new StaticCollectPatternDeserializer());
                    builder.addModule(module);

                    builder.addMixIn(CollectPattern.class, CollectPatternMixin.class);
                    builder.addMixIn(PassiveAbility.class, PassiveAbilityMixin.class);

                    builder.registerSubtypes(
                            new NamedType(BeeSwarmPlayerSettingsDocument.class, "beeswarm"),

                            new NamedType(HiveSlotData.class, HiveSlotData.TYPE),
                            new NamedType(MarkZoneData.class, MarkZoneData.TYPE),
                            new NamedType(FieldBoostData.class, FieldBoostData.TYPE),
                            new NamedType(SprinklerData.class, SprinklerData.TYPE),
                            new NamedType(MobRespawnTextData.class, MobRespawnTextData.TYPE),

                            new NamedType(FieldWorldEntity.class, FieldWorldEntity.TYPE),
                            new NamedType(MobWorldEntity.class, MobWorldEntity.TYPE),

                            new NamedType(Bee.class, Bee.TYPE),
                            new NamedType(Apparel.class, Apparel.TYPE),
                            new NamedType(Tool.class, Tool.TYPE),
                            new NamedType(Sprinkler.class, Sprinkler.TYPE),
                            new NamedType(SpecificBeeEgg.class, SpecificBeeEgg.TYPE),
                            new NamedType(RandomBeeEgg.class, RandomBeeEgg.TYPE),
                            new NamedType(Treat.class, Treat.TYPE),
                            new NamedType(RoyalJelly.class, RoyalJelly.TYPE),
                            new NamedType(SproutBean.class, SproutBean.TYPE),
                            new NamedType(BuffItem.class, BuffItem.TYPE),
                            new NamedType(Glitter.class, Glitter.TYPE),
                            new NamedType(Dice.class, Dice.TYPE),
                            new NamedType(Gumdrop.class, Gumdrop.TYPE),
                            new NamedType(AntPass.class, AntPass.TYPE),
                            new NamedType(Ticket.class, Ticket.TYPE),
                            new NamedType(InstantConverter.class, InstantConverter.TYPE),

                            new NamedType(ApparelDefinition.class, Apparel.TYPE),
                            new NamedType(ToolDefinition.class, Tool.TYPE),
                            new NamedType(SprinklerDefinition.class, Sprinkler.TYPE),
                            new NamedType(SpecificBeeEggDefinition.class, SpecificBeeEgg.TYPE),
                            new NamedType(RandomBeeEggDefinition.class, RandomBeeEgg.TYPE),
                            new NamedType(TreatDefinition.class, Treat.TYPE),
                            new NamedType(RoyalJellyDefinition.class, RoyalJelly.TYPE),
                            new NamedType(SproutBeanDefinition.class, SproutBean.TYPE),
                            new NamedType(BuffItemDefinition.class, BuffItem.TYPE),
                            new NamedType(GlitterDefinition.class, Glitter.TYPE),
                            new NamedType(DiceDefinition.class, Dice.TYPE),
                            new NamedType(GumdropDefinition.class, Gumdrop.TYPE),
                            new NamedType(AntPassDefinition.class, AntPass.TYPE),
                            new NamedType(TicketDefinition.class, Ticket.TYPE),
                            new NamedType(InstantConverterDefinition.class, InstantConverter.TYPE),

                            new NamedType(BombAbilityDefinition.class, BombAbility.TYPE),
                            new NamedType(BuffAbilityDefinition.class, BuffAbility.TYPE),
                            new NamedType(BeamStormAbilityDefinition.class, BeamStormAbility.TYPE),
                            new NamedType(MarkAbilityDefinition.class, MarkAbility.TYPE),
                            new NamedType(TokenLinkAbilityDefinition.class, TokenLinkAbility.TYPE),
                            new NamedType(GlobAbilityDefinition.class, GlobAbility.TYPE),
                            new NamedType(GumdropBarrageAbilityDefinition.class, GumdropBarrageAbility.TYPE),
                            new NamedType(RedPulseAbilityDefinition.class, RedPulseAbility.TYPE),
                            new NamedType(BluePulseAbilityDefinition.class, BluePulseAbility.TYPE),
                            new NamedType(LightningStrikeAbilityDefinition.class, LightningStrikeAbility.TYPE),
                            new NamedType(ElectricFieldAbilityDefinition.class, ElectricFieldAbility.TYPE),
                            new NamedType(TornadoAbilityDefinition.class, TornadoAbility.TYPE),

                            new NamedType(BeeDocument.class, Bee.TYPE),
                            new NamedType(ApparelDocument.class, Apparel.TYPE),
                            new NamedType(ToolDocument.class, Tool.TYPE),
                            new NamedType(SprinklerDocument.class, Sprinkler.TYPE),
                            new NamedType(SpecificBeeEggDocument.class, SpecificBeeEgg.TYPE),
                            new NamedType(RandomBeeEggDocument.class, RandomBeeEgg.TYPE),
                            new NamedType(TreatDocument.class, Treat.TYPE),
                            new NamedType(RoyalJellyDocument.class, RoyalJelly.TYPE),
                            new NamedType(SproutBeanDocument.class, SproutBean.TYPE),
                            new NamedType(BuffItemDocument.class, BuffItem.TYPE),
                            new NamedType(GlitterDocument.class, Glitter.TYPE),
                            new NamedType(DiceDocument.class, Dice.TYPE),
                            new NamedType(GumdropDocument.class, Gumdrop.TYPE),
                            new NamedType(AntPassDocument.class, AntPass.TYPE),
                            new NamedType(TicketDocument.class, Ticket.TYPE),
                            new NamedType(InstantConverterDocument.class, InstantConverter.TYPE),

                            new NamedType(ViciousBeeProperties.class, ViciousBeeMetadata.TYPE),
                            new NamedType(ViciousBeePlayerMetadata.class, ViciousBeeMetadata.TYPE),

                            new NamedType(CollectPollenRequirement.class, "collect-pollen"),
                            new NamedType(MakeHoneyRequirement.class, "make-honey"),
                            new NamedType(CollectBeeAbilityRequirement.class, "collect-bee-ability"),
                            new NamedType(FeedBeeRequirement.class, "feed-bee"),
                            new NamedType(KillMobRequirement.class, "kill-mob"),
                            new NamedType(DestroySproutRequirement.class, "destroy-sprout")
                    );
                });
        ObjectMapper objectMapper = mapperModule.buildMapper();

        BeeSwarmConfigModule configModule = registerModule(new BeeSwarmConfigModule(objectMapper));

        registerModule(new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this, true));
        registerModule(new BeeSwarmModule(this, objectMapper, configModule));
    }

}
