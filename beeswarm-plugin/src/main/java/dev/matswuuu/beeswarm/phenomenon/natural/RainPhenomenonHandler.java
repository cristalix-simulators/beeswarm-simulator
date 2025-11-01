package dev.matswuuu.beeswarm.phenomenon.natural;

import dev.matswuuu.beeswarm.bubble.BubbleService;
import dev.matswuuu.beeswarm.data.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.data.WaterStateData;
import dev.matswuuu.beeswarm.field.flower.state.FlowerWaterStateService;
import dev.matswuuu.beeswarm.phenomenon.BasePhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.PhenomenonHandler;
import dev.matswuuu.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@EnableConfigurationProperties(RainPhenomenon.class)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RainPhenomenonHandler extends BasePhenomenonHandler<RainPhenomenon> {

    GameWorldService gameWorldService;
    EffectService effectService;
    FieldService fieldService;
    BubbleService bubbleService;
    FlowerWaterStateService waterStateService;

    protected RainPhenomenonHandler(RainPhenomenon phenomenon,
                                    GameWorldService gameWorldService,
                                    EffectService effectService,
                                    FieldService fieldService,
                                    BubbleService bubbleService,
                                    FlowerWaterStateService waterStateService) {
        super(phenomenon);
        this.gameWorldService = gameWorldService;
        this.effectService = effectService;
        this.fieldService = fieldService;
        this.bubbleService = bubbleService;
        this.waterStateService = waterStateService;
    }

    @Override
    public String getId() {
        return "rain";
    }

    @Override
    public Set<String> getConflictingPhenomenons() {
        return phenomenon.getConflictingPhenomenons();
    }

    @Override
    public void start() {
        super.start();

        bubbleService.setSpawnProbabilityMultiplier(phenomenon.getBubbleSpawnProbabilityMultiplier());

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            world.setStorm(true);
        }

        var duration = phenomenon.getDuration().toMillis();
        for (var flowerBlock : fieldService.getFlowerBlocks()) {
            waterStateService.water(flowerBlock, duration);
        }

        var effect = phenomenon.getEffect().getEffectContainer();
        effectService.startGlobalEffect(effect);
    }

    @Override
    public void stop() {
        super.stop();

        bubbleService.setSpawnProbabilityMultiplier(1);

        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            var world = gameWorld.getWorld();
            world.setStorm(false);
        }
    }

}
