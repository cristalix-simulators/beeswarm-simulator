package dev.matswuuu.simulator.beeswarm.buffitem;

import dev.matswuuu.simulator.beeswarm.buffitem.config.BuffItemDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Builds the stats of a buff item from {@code stat.yml}, so they have the type and display of the
 * player's own stats. A stat missing from {@code stat.yml} is skipped.
 */
@Slf4j
public class BuffItemFactory implements GameObjectFactory<BuffItemDefinition, BuffItem> {

    private final StatService statService;

    public BuffItemFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return BuffItemDefinition.class;
    }

    @Override
    public BuffItem create(BuffItemDefinition definition) {
        BuffItem buffItem = new BuffItem();
        buffItem.setName(definition.getName());
        buffItem.setQuantity(new BigNumber(0));
        normalize(definition, buffItem);
        return buffItem;
    }

    @Override
    public void normalize(BuffItemDefinition definition, BuffItem buffItem) {
        if (definition.supports(buffItem)) {
            buffItem.setDisplayName(definition.getDisplayName());
            buffItem.setDescription(definition.getDescription());
            buffItem.setTextureDisplay(definition.getTextureDisplay());
            buffItem.setRawStats(createStats(definition));
            buffItem.setDuration(definition.getDuration());
            buffItem.setMaxStacks(definition.getMaxStacks());
            buffItem.setUnusable(List.copyOf(definition.getUnusable()));
        }
    }

    private Set<Stat> createStats(BuffItemDefinition definition) {
        Set<Stat> stats = new LinkedHashSet<>();
        for (Map.Entry<String, Double> entry : definition.getStats().entrySet()) {
            statService.getStatDefinition(entry.getKey()).ifPresentOrElse(
                    statDefinition -> {
                        Stat stat = statDefinition.createStat();
                        stat.setValue(entry.getValue());
                        stats.add(stat);
                    },
                    () -> log.warn("No stat found for buff item. item={}, stat={}",
                            definition.getName(), entry.getKey())
            );
        }
        return stats;
    }

}
