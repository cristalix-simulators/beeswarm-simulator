package dev.matswuuu.simulator.beeswarm.sprout;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig;
import dev.matswuuu.simulator.beeswarm.sprout.config.SproutDefinition;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutBean;
import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import jakarta.validation.Valid;
import lombok.NonNull;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class SproutService {

    private final ConfigSupplier<SproutConfig> sproutConfig;

    public SproutService(ConfigSupplier<SproutConfig> sproutConfig) {
        this.sproutConfig = sproutConfig;
    }

    public Optional<SproutDefinition> getSproutDefinition(String name) {
        return sproutConfig.get().getSprouts().stream()
                .filter(definition -> definition.getName().equals(name))
                .findFirst();
    }

    public SproutDefinition requireSproutDefinition(String name) {
        return getSproutDefinition(name)
                .orElseThrow(() -> new IllegalStateException("Unknown sprout: %s".formatted(name)));
    }

    /**
     * Spawns a sprout for the field, planted from the sprout bean. The definition is picked at random
     * with {@link SproutDefinition#getSpawnProbability()} as its weight.
     */
    public Sprout spawnSprout(SproutBean bean, Field field) {
        var picker = new WeightedRandomPicker<>(
                sproutConfig.get().getSprouts(), SproutDefinition::getSpawnProbability);
        SproutDefinition definition = picker.pick();
        return generate(definition, field);
    }

    /**
     * Generates a random sprout from the definition, rolled for the field.
     *
     * <p>The health is drawn from the definition's {@code health} range and the field's rewards from
     * {@link SproutDefinition#getFieldRewards()} are merged on top of the shared rewards.
     */
    public Sprout generate(SproutDefinition definition, Field field) {
        Sprout sprout = new Sprout();
        sprout.setHealth(definition.getHealth().random());
        sprout.setRemoveTimeMillis(System.currentTimeMillis() + definition.getLifetime().toMillis());

        Set<SproutReward> rewards = new HashSet<>(definition.getRewards());
        Set<SproutReward> fieldRewards = definition.getFieldRewards().get(field.getName());
        if (fieldRewards != null) {
            rewards.addAll(fieldRewards);
        }
        sprout.setRewards(rewards);
        return sprout;
    }

}
