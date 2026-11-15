package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

/**
 * The fire an ant leaves on the flowers it walks over. A player standing in it burns.
 */
@Data
public class AntFireTrailDefinition {

    /** How long a flower the ant walked over burns. */
    @NotNull
    @DurationMin(millis = 50)
    private Duration duration = Duration.ofSeconds(4);
    /** Damage the fire deals to a player standing in it, in vanilla health points. */
    @Min(0)
    private double damage = 5;
    /** The least time between two burns of the same player. */
    @NotNull
    @DurationMin(millis = 50)
    private Duration damageInterval = Duration.ofMillis(500);

}
