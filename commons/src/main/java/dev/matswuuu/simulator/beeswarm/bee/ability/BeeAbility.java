package dev.matswuuu.simulator.beeswarm.bee.ability;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

/**
 * An ability of one bee: the properties of its definition plus the bee's own properties of it.
 *
 * <p>Concrete abilities are built by their definition and are told apart by class, so each kind of
 * ability has its own subclass.
 */
@Data
public abstract class BeeAbility {

    private String name;
    private String displayName;
    /**
     * The model the ability's token is drawn with.
     */
    private ModelDisplay modelDisplay;
    /**
     * How long a token stays before it despawns uncollected.
     */
    private Duration tokenLifetime;
    /**
     * The bee activities during which this ability may spawn.
     */
    private Set<AbilitySpawnType> spawnTypes = Collections.emptySet();
    /**
     * The chance of spawning the ability, from 0 to 1.
     */
    private double probability;
    /**
     * The least time between two spawns of the ability by the same bee.
     */
    private Duration spawnCooldown;

}
