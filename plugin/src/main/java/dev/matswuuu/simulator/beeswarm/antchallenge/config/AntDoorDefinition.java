package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.bukkit.block.BlockFace;

/**
 * A door of the ant challenge: the lawnmower drives out of it. All doors open in the same round,
 * {@link LawnmowerDefinition#getActivationRound()}, and from then on a door picked at random blinks
 * red and lets a lawnmower out each time the doors' cooldown is over.
 */
@Data
public class AntDoorDefinition {

    /**
     * The map zone of the door. Its solid blocks blink, and the lawnmower drives out of its center.
     */
    @NotBlank
    private String zone;
    /**
     * Which way the lawnmower drives out of the door: one of {@code NORTH}, {@code SOUTH},
     * {@code EAST} or {@code WEST}. The field must lie that way of the door, and the lawnmower drives
     * until it has crossed all of it.
     */
    @NotNull
    private BlockFace direction;

    @AssertTrue(message = "direction must be NORTH, SOUTH, EAST or WEST")
    public boolean isCardinalDirection() {
        return direction == null || switch (direction) {
            case NORTH, SOUTH, EAST, WEST -> true;
            default -> false;
        };
    }

}
