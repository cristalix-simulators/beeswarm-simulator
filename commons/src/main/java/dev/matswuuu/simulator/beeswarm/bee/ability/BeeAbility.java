package dev.matswuuu.simulator.beeswarm.bee.ability;

import com.google.gson.annotations.SerializedName;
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

    @SerializedName("name")
    private String name;
    @SerializedName("displayName")
    private String displayName;
    /**
     * The model the ability's token is drawn with.
     */
    @SerializedName("modelDisplay")
    private ModelDisplay modelDisplay;
    /**
     * How long a token stays before it despawns uncollected.
     */
    @SerializedName("tokenLifetime")
    private Duration tokenLifetime;
    /**
     * The bee activities during which this ability may spawn.
     */
    @SerializedName("spawnTypes")
    private Set<AbilitySpawnType> spawnTypes = Collections.emptySet();
    /**
     * The chance of spawning the ability, from 0 to 1.
     */
    @SerializedName("probability")
    private double probability;
    /**
     * The least time between two spawns of the ability by the same bee.
     */
    @SerializedName("spawnCooldown")
    private Duration spawnCooldown;

}
