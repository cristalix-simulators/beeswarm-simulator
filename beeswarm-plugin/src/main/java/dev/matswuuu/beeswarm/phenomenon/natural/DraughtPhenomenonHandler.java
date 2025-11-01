package dev.matswuuu.beeswarm.phenomenon.natural;

import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.field.flower.state.FlowerIceStateService;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.flame.FlameService;
import dev.matswuuu.beeswarm.item.sprinkler.SprinklerScheduled;
import dev.matswuuu.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.PhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.beeswarm.utils.BiomeUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.Biome;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@EnableConfigurationProperties(DraughtPhenomenon.class)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DraughtPhenomenonHandler extends BasePhenomenonHandler<DraughtPhenomenon> {

    private static final int X = 250;
    private static final int Z = 250;

    GameWorldService gameWorldService;
    EffectService effectService;
    FlameService flameService;
    FlowerWaterStateService waterStateService;
    FlowerIceStateService iceStateService;

    protected DraughtPhenomenonHandler(DraughtPhenomenon phenomenon,
                                       GameWorldService gameWorldService,
                                       EffectService effectService,
                                       FlameService flameService,
                                       FlowerWaterStateService waterStateService,
                                       FlowerIceStateService iceStateService) {
        super(phenomenon);
        this.gameWorldService = gameWorldService;
        this.effectService = effectService;
        this.flameService = flameService;
        this.waterStateService = waterStateService;
        this.iceStateService = iceStateService;
    }

    @Override
    public String getId() {
        return "draught";
    }

    @Override
    public Set<String> getConflictingPhenomenons() {
        return phenomenon.getConflictingPhenomenons();
    }

    @Override
    public void start() {
        super.start();

        waterStateService.setEnabled(false);
        iceStateService.setEnabled(false);
        flameService.setLifetimeMultiplier(phenomenon.getFlameLifetimeMultiplier());

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            BiomeUtil.changeBiome(world, Biome.DESERT, -X, X, -Z, Z);
        }

        var effect = phenomenon.getEffect().getEffectContainer();
        effectService.startGlobalEffect(effect);
    }

    @Override
    public void stop() {
        super.stop();

        waterStateService.setEnabled(true);
        iceStateService.setEnabled(true);
        flameService.setLifetimeMultiplier(1);

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            BiomeUtil.changeBiome(world, Biome.PLAINS, -X, X, -Z, Z);
        }
    }

}
