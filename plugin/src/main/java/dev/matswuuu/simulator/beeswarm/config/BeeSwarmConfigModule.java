package dev.matswuuu.simulator.beeswarm.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntChallengeConfig;
import dev.matswuuu.simulator.beeswarm.antpass.config.AntPassConfig;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeConfig;
import dev.matswuuu.simulator.beeswarm.blender.config.BlenderConfig;
import dev.matswuuu.simulator.beeswarm.buffitem.config.BuffItemConfig;
import dev.matswuuu.simulator.beeswarm.egg.config.BeeEggConfig;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentConfig;
import dev.matswuuu.simulator.beeswarm.field.config.FieldConfig;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerConfig;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.config.GooConfig;
import dev.matswuuu.simulator.beeswarm.dice.config.DiceConfig;
import dev.matswuuu.simulator.beeswarm.glitter.config.GlitterConfig;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotConfig;
import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterConfig;
import dev.matswuuu.simulator.beeswarm.mob.config.MobConfig;
import dev.matswuuu.simulator.beeswarm.royaljelly.config.RoyalJellyConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sproutbean.config.SproutBeanConfig;
import dev.matswuuu.simulator.beeswarm.ticket.config.TicketConfig;
import dev.matswuuu.simulator.beeswarm.treat.config.TreatConfig;
import dev.matswuuu.simulator.config.ConfigDirectory;
import dev.matswuuu.simulator.config.ConfigModule;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.function.Predicate;

@Getter
public class BeeSwarmConfigModule extends ConfigModule {

    private final Predicate<Path> filter;

    private ConfigSupplier<BeeConfig> beeConfig;
    private ConfigSupplier<EquipmentConfig> equipmentConfig;
    private ConfigSupplier<BeeEggConfig> beeEggConfig;
    private ConfigSupplier<TreatConfig> treatConfig;
    private ConfigSupplier<RoyalJellyConfig> royalJellyConfig;
    private ConfigSupplier<SproutBeanConfig> sproutBeanConfig;
    private ConfigSupplier<BuffItemConfig> buffItemConfig;
    private ConfigSupplier<GlitterConfig> glitterConfig;
    private ConfigSupplier<DiceConfig> diceConfig;
    private ConfigSupplier<AntPassConfig> antPassConfig;
    private ConfigSupplier<TicketConfig> ticketConfig;
    private ConfigSupplier<InstantConverterConfig> instantConverterConfig;
    private ConfigSupplier<BlenderConfig> blenderConfig;
    private ConfigSupplier<SproutConfig> sproutConfig;
    private ConfigSupplier<FlowerConfig> flowerConfig;
    private ConfigSupplier<GooConfig> gooConfig;
    private ConfigSupplier<FieldConfig> fieldConfig;
    private ConfigSupplier<HiveSlotConfig> hiveSlotConfig;
    private ConfigSupplier<MobConfig> mobConfig;
    private ConfigSupplier<AntChallengeConfig> antChallengeConfig;

    public BeeSwarmConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
        String configDir = ConfigDirectory.require();
        PathMatcher configDirMatcher = ConfigDirectory.matcher(configDir);
        PathMatcher eventMatcher = ConfigDirectory.matcher(configDir, "event/**");
        this.filter = path -> ConfigDirectory.rootMatcher().matches(path)
                || (configDirMatcher.matches(path) && !eventMatcher.matches(path));
    }

    @Override
    public Predicate<Path> getConfigFilter() {
        return filter;
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        this.beeConfig = service.registerConfig(BeeConfig.class, "simulator.beeswarm.bee");
        this.equipmentConfig = service.registerConfig(EquipmentConfig.class, "simulator.beeswarm.equipment");
        this.beeEggConfig = service.registerConfig(BeeEggConfig.class, "simulator.beeswarm.egg");
        this.treatConfig = service.registerConfig(TreatConfig.class, "simulator.beeswarm.treat");
        this.royalJellyConfig = service.registerConfig(RoyalJellyConfig.class, "simulator.beeswarm.royal-jelly");
        this.sproutBeanConfig = service.registerConfig(SproutBeanConfig.class, "simulator.beeswarm.sprout-bean");
        this.buffItemConfig = service.registerConfig(BuffItemConfig.class, "simulator.beeswarm.buff-item");
        this.glitterConfig = service.registerConfig(GlitterConfig.class, "simulator.beeswarm.glitter");
        this.diceConfig = service.registerConfig(DiceConfig.class, "simulator.beeswarm.dice");
        this.antPassConfig = service.registerConfig(AntPassConfig.class, "simulator.beeswarm.ant-pass");
        this.ticketConfig = service.registerConfig(TicketConfig.class, "simulator.beeswarm.ticket");
        this.instantConverterConfig = service.registerConfig(InstantConverterConfig.class, "simulator.beeswarm.instant-converter");
        this.blenderConfig = service.registerConfig(BlenderConfig.class, "simulator.beeswarm.blender");
        this.sproutConfig = service.registerConfig(SproutConfig.class, "simulator.beeswarm.sprout");
        this.flowerConfig = service.registerConfig(FlowerConfig.class, "simulator.beeswarm.flower");
        this.gooConfig = service.registerConfig(GooConfig.class, "simulator.beeswarm.goo");
        this.fieldConfig = service.registerConfig(FieldConfig.class, "simulator.beeswarm.field");
        this.hiveSlotConfig = service.registerConfig(HiveSlotConfig.class, "simulator.beeswarm.hive");
        this.mobConfig = service.registerConfig(MobConfig.class, "simulator.beeswarm.mob");
        this.antChallengeConfig = service.registerConfig(AntChallengeConfig.class, "simulator.beeswarm.ant-challenge");
    }

}
