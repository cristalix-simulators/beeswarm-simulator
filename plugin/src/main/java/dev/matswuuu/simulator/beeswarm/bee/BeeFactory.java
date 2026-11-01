package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.Stats;

public class BeeFactory implements GameObjectFactory<BeeDefinition, Bee> {

    private final StatService statService;

    public BeeFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return BeeDefinition.class;
    }

    @Override
    public Bee create(BeeDefinition definition) {
        return create(definition, null);
    }

    @Override
    public Bee create(BeeDefinition definition, SimulatorPlayer simulatorPlayer) {
        double luck = simulatorPlayer == null
                ? 0
                : simulatorPlayer.getStatValue(Stats.LUCK, BigNumber.ZERO).toDouble();

        Bee bee = new Bee();
        bee.setName(definition.getName());
        bee.setXp(BigNumber.ZERO);
        bee.setLevel(1);
        bee.setRawStats(definition.getStats().random(luck));
        normalize(definition, bee);
        return bee;
    }

    @Override
    public void normalize(BeeDefinition definition, Bee bee) {
        if (definition.supports(bee)) {
            bee.setDisplayName(definition.getDisplayName());
            bee.setModelDisplay(definition.getModelDisplay());
            bee.setGatherAnimation(definition.getGatherAnimation());
            bee.setRarity(definition.getRarity());
            bee.setGatherAmount(definition.getGatherAmount());
            bee.setConversionAmount(definition.getConversionAmount());
            bee.setDamage(definition.getDamage());
            statService.normalize(bee, definition.getStats());
        }
    }

}
