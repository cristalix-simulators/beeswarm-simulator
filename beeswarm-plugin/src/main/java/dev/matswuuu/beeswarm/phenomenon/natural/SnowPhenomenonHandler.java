package dev.matswuuu.beeswarm.phenomenon.natural;

import dev.matswuuu.beeswarm.bubble.BubbleService;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.beeswarm.phenomenon.configuration.SnowPhenomenon;
import dev.matswuuu.beeswarm.utils.BiomeUtil;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.block.Biome;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@EnableConfigurationProperties(SnowPhenomenon.class)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SnowPhenomenonHandler extends BasePhenomenonHandler<SnowPhenomenon> {

    private static final int X = 250;
    private static final int Z = 250;

    GameWorldService gameWorldService;
    EffectService effectService;
    FieldService fieldService;

    protected SnowPhenomenonHandler(SnowPhenomenon phenomenon,
                                    GameWorldService gameWorldService,
                                    EffectService effectService,
                                    FieldService fieldService) {
        super(phenomenon);
        this.gameWorldService = gameWorldService;
        this.effectService = effectService;
        this.fieldService = fieldService;
    }

    @Override
    public String getId() {
        return "snow";
    }

    @Override
    public Set<String> getConflictingPhenomenons() {
        return phenomenon.getConflictingPhenomenons();
    }

    @Override
    public void start() {
        super.start();

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            world.setStorm(true);
            BiomeUtil.changeBiome(world, Biome.TAIGA_COLD, -X, X, -Z, Z);
        }

        var duration = phenomenon.getDuration().toMillis();
        for (var flowerBlock : fieldService.getFlowerBlocks()) {
//            waterStateService.water(flowerBlock, duration);
        }

        var effect = phenomenon.getEffect().getEffectContainer();
        effectService.startGlobalEffect(effect);
    }

    @Override
    public void stop() {
        super.stop();

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            world.setStorm(false);
            BiomeUtil.changeBiome(world, Biome.PLAINS, -X, X, -Z, Z);
        }
    }

}
