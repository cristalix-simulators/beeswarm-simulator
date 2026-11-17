package dev.matswuuu.simulator.beeswarm.dice;

import dev.matswuuu.simulator.beeswarm.dice.config.DiceDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Builds the stats of a dice from {@code stat.yml}, so they have the type and display of the
 * player's own stats. A stat missing from {@code stat.yml} is skipped.
 */
@Slf4j
public class DiceFactory implements GameObjectFactory<DiceDefinition, Dice> {

    private final StatService statService;

    public DiceFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return DiceDefinition.class;
    }

    @Override
    public Dice create(DiceDefinition definition) {
        Dice dice = new Dice();
        dice.setName(definition.getName());
        dice.setQuantity(new BigNumber(0));
        normalize(definition, dice);
        return dice;
    }

    @Override
    public void normalize(DiceDefinition definition, Dice dice) {
        if (definition.supports(dice)) {
            dice.setDisplayName(definition.getDisplayName());
            dice.setDescription(definition.getDescription());
            dice.setTextureDisplay(definition.getTextureDisplay());
            dice.setRawStats(createStats(definition));
            dice.setDuration(definition.getDuration());
            dice.setFieldAmount(definition.getFieldAmount());
        }
    }

    private Set<Stat> createStats(DiceDefinition definition) {
        Set<Stat> stats = new LinkedHashSet<>();
        for (Map.Entry<String, Double> entry : definition.getStats().entrySet()) {
            statService.getStatDefinition(entry.getKey()).ifPresentOrElse(
                    statDefinition -> {
                        Stat stat = statDefinition.createStat();
                        stat.setValue(entry.getValue());
                        stats.add(stat);
                    },
                    () -> log.warn("No stat found for dice. item={}, stat={}",
                            definition.getName(), entry.getKey())
            );
        }
        return stats;
    }

}
