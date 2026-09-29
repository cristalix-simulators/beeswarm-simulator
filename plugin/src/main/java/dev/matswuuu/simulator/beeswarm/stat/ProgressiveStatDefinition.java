package dev.matswuuu.simulator.beeswarm.stat;

import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.config.StatDefinition;

/**
 * Binds {@code type: progressive} in {@code simulator.stat} to a {@link ProgressiveStat}.
 *
 * <p><b>Not yet reachable from YAML.</b> {@code StatDefinitionMixin} carries a hardcoded
 * {@code @JsonSubTypes} list of {@code FlatStatDefinition} and {@code PercentStatDefinition};
 * unlike {@code GameObject} and {@code StatDocument}, the stat registries are not consulted
 * when Jackson builds the mapper, and {@code ObjectMapperModule} does not register
 * subtypes from them. A {@code type: progressive} entry in {@code stat.yml} therefore fails
 * with an unresolved type id until the platform adds the registration. Declaring one today
 * would break {@code ConfigResourcesTest}, so {@code stat.yml} uses {@code flat} and
 * {@code percent} throughout.
 */
public class ProgressiveStatDefinition extends StatDefinition {

    /**
     * {@code defaultValue} is the starting {@code value} only; see
     * {@link ProgressiveStat} for why it has to be zero.
     */
    @Override
    public Stat createStat() {
        ProgressiveStat stat = new ProgressiveStat();
        stat.setName(getName());
        stat.setDisplayName(getDisplayName());
        stat.setTextureDisplay(getTextureDisplay());
        stat.setValue(getDefaultValue());
        return stat;
    }

}
