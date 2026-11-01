package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Getter;

import java.util.Set;

@Getter
public abstract class BeeAbility {

    private final String name;
    private final String displayName;
    private final ModelDisplay modelDisplay;

    protected BeeAbility(String name, String displayName, ModelDisplay modelDisplay) {
        this.name = name;
        this.displayName = displayName;
        this.modelDisplay = modelDisplay;
    }

    /**
     * The bee activities during which this ability may spawn.
     */
    public abstract Set<AbilitySpawnType> getSpawnTypes();

}
