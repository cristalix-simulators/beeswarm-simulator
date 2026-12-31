package dev.matswuuu.simulator.beeswarm.event.viciousbee.config;

import dev.matswuuu.simulator.beeswarm.mob.config.MobDefinition;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class ViciousBeeConfig {

    @NotBlank
    private String displayName;
    /**
     * A bee of a lower level cannot damage the vicious bee: its strikes miss.
     */
    @Min(1)
    private int level = 1;
    @Positive
    private double maxHealth;
    /**
     * Network id of the vanilla living entity type the vicious bee is sent to clients as.
     */
    @Positive
    private int entityTypeId;
    @Positive
    private float width;
    @Positive
    private float height;
    @Valid
    @NotNull
    private EntityModelDisplay modelDisplay;
    /**
     * The point the vicious bee spawns at and flies around.
     */
    @NotBlank
    private String spawnPoint = "vicious-bee-spawn";
    /**
     * How long after the vicious bee is killed the event ends.
     */
    @NotNull
    private Duration endDelay = Duration.ofSeconds(5);

    @Valid
    @NotNull
    private FlightSettings flight = new FlightSettings();
    @Valid
    @NotNull
    private SpikeSettings spike;
    @Valid
    @NotNull
    private GroundSpikeSettings groundSpikes = new GroundSpikeSettings();
    @Valid
    @NotNull
    private ThrownSpikeSettings thrownSpikes = new ThrownSpikeSettings();

    @AssertTrue(message = "entityTypeId must be the id of a living entity type")
    public boolean isLivingEntityType() {
        try {
            MobDefinition.requireType(entityTypeId);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Where and how fast the vicious bee flies: from one random point to the next around its spawn
     * point, hovering for a moment at each.
     */
    @Data
    public static class FlightSettings {

        /**
         * In blocks per second.
         */
        @Positive
        private double speed = 3;
        /**
         * How far from the spawn point, horizontally, the vicious bee flies.
         */
        @Positive
        private double radius = 10;
        /**
         * How far above the spawn point the vicious bee flies at least.
         */
        private double minHeight = 2;
        /**
         * How far above the spawn point the vicious bee flies at most.
         */
        private double maxHeight = 5;
        @NotNull
        private Duration hoverDuration = Duration.ofSeconds(1);

        @AssertTrue(message = "maxHeight must not be below minHeight")
        public boolean isHeightRangeValid() {
            return maxHeight >= minHeight;
        }

    }

    /**
     * What a spike is and does, whether it grows out of the ground or was thrown.
     */
    @Data
    public static class SpikeSettings {

        @Valid
        @NotNull
        private ModelDisplay modelDisplay;
        /**
         * How long a spike stays once it is out, hurting whoever stands at it.
         */
        @NotNull
        @DurationMin(millis = 50)
        private Duration duration = Duration.ofSeconds(2);
        /**
         * Damage a spike deals to a player, once per spike field, in vanilla health points.
         */
        @PositiveOrZero
        private double damage;
        @NotNull
        @DurationMin(millis = 50)
        private Duration poisonDuration = Duration.ofSeconds(4);
        /**
         * {@code 0} is Poison I.
         */
        @Min(0)
        private int poisonAmplifier;

    }

    /**
     * Red circles that fill up on the ground, at every player and at random points around the spawn
     * point, and then spikes growing out of them.
     */
    @Data
    public static class GroundSpikeSettings {

        /**
         * From the start of the fight to the first circles.
         */
        @NotNull
        private Duration firstDelay = Duration.ofSeconds(5);
        /**
         * From one appearance of the circles to the next.
         */
        @NotNull
        @DurationMin(millis = 50)
        private Duration cooldown = Duration.ofSeconds(10);
        /**
         * How long a circle fills up before the spikes come out of it.
         */
        @NotNull
        @DurationMin(millis = 50)
        private Duration warningDuration = Duration.ofSeconds(3);
        @Positive
        private double radius = 2.5;
        /**
         * Circles at random points within the flight radius, besides one at every player.
         */
        @Min(0)
        private int randomCircles = 2;
        /**
         * Spikes drawn in a circle, one in the middle and the rest around it.
         */
        @Min(1)
        private int spikesPerCircle = 5;

    }

    /**
     * Spikes the vicious bee throws around itself every {@link #healthStep} of damage it takes. Each
     * lands at a random point, marked by a red circle while it flies, and then hurts like a spike out
     * of the ground.
     */
    @Data
    public static class ThrownSpikeSettings {

        @Positive
        private double healthStep = 500;
        @Positive
        private int count = 8;
        /**
         * How far from the vicious bee, horizontally, a spike lands at least.
         */
        @PositiveOrZero
        private double minDistance = 3;
        /**
         * How far from the vicious bee, horizontally, a spike lands at most.
         */
        @Positive
        private double maxDistance = 9;
        @NotNull
        @DurationMin(millis = 50)
        private Duration flightDuration = Duration.ofSeconds(1);
        /**
         * How far above the higher of its two ends the arc of a spike peaks, in blocks.
         */
        @PositiveOrZero
        private double arcHeight = 3;
        @Positive
        private double radius = 1.5;

        @AssertTrue(message = "maxDistance must not be below minDistance")
        public boolean isDistanceRangeValid() {
            return maxDistance >= minDistance;
        }

    }

}
