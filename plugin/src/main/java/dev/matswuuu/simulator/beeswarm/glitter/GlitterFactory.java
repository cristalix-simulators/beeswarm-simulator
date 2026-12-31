package dev.matswuuu.simulator.beeswarm.glitter;

import dev.matswuuu.simulator.beeswarm.glitter.config.GlitterDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import lombok.extern.slf4j.Slf4j;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Builds the stats of a glitter from {@code stat.yml}, so they have the type and display of the
 * player's own stats. A stat missing from {@code stat.yml} is skipped.
 */
@Slf4j
public class GlitterFactory implements GameObjectFactory<GlitterDefinition, Glitter> {

    private final StatService statService;

    public GlitterFactory(StatService statService) {
        this.statService = statService;
    }

    @Override
    public Class<?> getDefinitionType() {
        return GlitterDefinition.class;
    }

    @Override
    public Glitter create(GlitterDefinition definition) {
        Glitter glitter = new Glitter();
        glitter.setName(definition.getName());
        glitter.setQuantity(new BigNumber(0));
        normalize(definition, glitter);
        return glitter;
    }

    @Override
    public void normalize(GlitterDefinition definition, Glitter glitter) {
        if (definition.supports(glitter)) {
            glitter.setDisplayName(definition.getDisplayName());
            glitter.setDescription(definition.getDescription());
            glitter.setTextureDisplay(definition.getTextureDisplay());
            glitter.setRawStats(createStats(definition));
            glitter.setDuration(definition.getDuration());
        }
    }

    private Set<Stat> createStats(GlitterDefinition definition) {
        Set<Stat> stats = new LinkedHashSet<>();
        for (Map.Entry<String, Double> entry : definition.getStats().entrySet()) {
            statService.getStatDefinition(entry.getKey()).ifPresentOrElse(
                    statDefinition -> {
                        Stat stat = statDefinition.createStat();
                        stat.setValue(entry.getValue());
                        stats.add(stat);
                    },
                    () -> log.warn("No stat found for glitter. item={}, stat={}",
                            definition.getName(), entry.getKey())
            );
        }
        return stats;
    }

}
