package dev.matswuuu.simulator.beeswarm.antchallenge.config;

import dev.matswuuu.fakeentity.pathfinding.MovementType;
import dev.matswuuu.simulator.beeswarm.mob.MobBehavior;
import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * An ant of the ant challenge. The waves of the challenge summon ants for the player on the field,
 * and each one the player's bees kill is worth {@link #points}.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class AntDefinition extends BaseMobDefinition {

    /**
     * {@link MobBehavior#WANDER Wandering} ants roam the field and strike a player they run into;
     * {@link MobBehavior#CHASE chasing} ones go after the player.
     */
    @NotNull
    private MobBehavior behavior = MobBehavior.CHASE;
    @NotNull
    private MovementType movementType = MovementType.GROUND;
    /**
     * The level of an ant summoned in a round, rounded down and never below {@code 1}. A bee of a
     * lower level misses it.
     */
    @Valid
    @NotNull
    private RoundScaling level = defaultLevel();
    /** Points the player scores for killing the ant. */
    @Min(0)
    private int points = 1;
    /** The fire the ant leaves behind, {@code null} for none. */
    @Valid
    private AntFireTrailDefinition fireTrail;

    public int getLevel(int round) {
        return Math.max(1, (int) Math.floor(level.get(round)));
    }

    /**
     * One level more every three rounds, as in the original challenge.
     */
    private static RoundScaling defaultLevel() {
        RoundScaling scaling = new RoundScaling();
        scaling.setBase(1);
        scaling.setPerRound(1.0 / 3);
        return scaling;
    }

}
