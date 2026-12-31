package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.bukkit.Material;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

/**
 * The lawnmower of the ant challenge and the warning its doors give. From {@link #activationRound}
 * on, a door picked at random blinks red for {@link #warningDuration}, faster the higher the round,
 * then a lawnmower drives out of it straight across the field and hurts the player if it runs into
 * them. The doors then rest for a cooldown between {@link #minCooldown} and {@link #maxCooldown}.
 */
@Data
public class LawnmowerDefinition {

    /**
     * Network id of the vanilla living entity type the lawnmower is sent to clients as.
     */
    @Positive
    private int entityTypeId;
    @Valid
    @NotNull
    private EntityModelDisplay modelDisplay;
    /** Size of the lawnmower across the way it drives, in blocks. */
    @Positive
    private double width = 1;
    /** Size of the lawnmower along the way it drives, in blocks. */
    @Positive
    private double length = 1;
    @Positive
    private double height = 1;
    /**
     * The first round the doors open in, all of them at once. From then on, a door picked at random
     * lets the lawnmower out each time the cooldown is over.
     */
    @Min(1)
    private int activationRound = 1;
    /** Damage the lawnmower deals to a player it runs into, once per drive, in vanilla health points. */
    @Min(0)
    private double damage;
    /** How fast the lawnmower drives in a round, in blocks per second. */
    @Valid
    @NotNull
    private RoundScaling speed;
    /** How long a door blinks before its lawnmower drives out. */
    @NotNull
    @DurationMin(millis = 50)
    private Duration warningDuration = Duration.ofSeconds(2);
    /** Ticks between two changes of a blinking door in a round, rounded and never below {@code 1}. */
    @Valid
    @NotNull
    private RoundScaling blinkInterval;
    /** What a blinking door turns into while it is lit. */
    @NotNull
    private Material blinkMaterial = Material.STAINED_CLAY;
    /** The block data of {@link #blinkMaterial}: {@code 14} is red for stained clay and wool. */
    @Min(0)
    private int blinkData = 14;
    /** The least time the doors rest after a lawnmower is gone, or after they open. */
    @NotNull
    private Duration minCooldown = Duration.ofSeconds(3);
    /** The most time the doors rest after a lawnmower is gone, or after they open. */
    @NotNull
    private Duration maxCooldown = Duration.ofSeconds(8);

    public double getSpeed(int round) {
        return Math.max(0, speed.get(round));
    }

    public int getBlinkIntervalTicks(int round) {
        return Math.max(1, (int) Math.round(blinkInterval.get(round)));
    }

    @AssertTrue(message = "entityTypeId must be the id of a living entity type")
    public boolean isLivingEntityType() {
        try {
            BaseMobDefinition.requireType(entityTypeId);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @AssertTrue(message = "minCooldown must not be negative or greater than maxCooldown")
    public boolean isCooldownOrdered() {
        return minCooldown == null || maxCooldown == null
                || (!minCooldown.isNegative() && minCooldown.compareTo(maxCooldown) <= 0);
    }

    @AssertTrue(message = "blinkData must fit in a byte")
    public boolean isBlinkDataByte() {
        return blinkData <= Byte.MAX_VALUE;
    }

}
